package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.io.BitInputStream;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

class FlatStructDeserializer {

	private final ArrayList<StructJob> readStructJobs = new ArrayList<>();
	private final ArrayList<StructJob> constructStructJobs = new ArrayList<>();
	private final StructJob rootJob;

	FlatStructDeserializer(BitFlatStructView rootView) {
		rootJob = new StructJob(rootView, 0);
		readStructJobs.add(rootJob);
	}

	Object deserialize(BitInputStream input) throws Throwable {
		while (!readStructJobs.isEmpty()) {
			var nextJob = readStructJobs.removeLast();
			var protocol = nextJob.view.protocol;

			boolean hasChildStructs = false;

			for (int fieldID = 0; fieldID < protocol.getNumFields(); fieldID++) {
				if (!nextJob.view.isUsed(fieldID)) continue;
				var field = protocol.getFieldByID(fieldID);

				if (nextJob.view.isSimple(fieldID)) {
					var fieldValue = protocol.deserializeFlatFieldValue(fieldID, input);
					nextJob.fieldValues.put(field, fieldValue);
				}

				var childView = nextJob.view.getStructOrNull(fieldID);
				if (childView != null) {
					if (protocol.isFieldOptional(fieldID) && !input.read()) {
						nextJob.fieldValues.put(field, null);
					} else {
						hasChildStructs = true;
						var childJob = new StructJob(childView, nextJob.depth + 1);
						readStructJobs.add(childJob);
						nextJob.fieldValues.put(field, childJob);
					}
				}
			}

			if (hasChildStructs) {
				constructStructJobs.add(nextJob);
			} else {
				nextJob.result = protocol.createPartialInstance.createPartialInstance(nextJob.fieldValues);
			}
		}

		constructStructJobs.sort(null);
		for (var nextJob : constructStructJobs) {
			for (var key : nextJob.fieldValues.keySet()) {
				var oldValue = nextJob.fieldValues.get(key);
				if (oldValue instanceof StructJob oldJob) {
					nextJob.fieldValues.put(key, Objects.requireNonNull(oldJob.result));
				}
			}
			nextJob.result = nextJob.view.protocol.createPartialInstance.createPartialInstance(nextJob.fieldValues);
		}

		return rootJob.result;
	}

	private static class StructJob implements Comparable<StructJob> {

		final BitFlatStructView view;
		final int depth;
		final Map<Field, Object> fieldValues = new HashMap<>();
		Object result;

		StructJob(BitFlatStructView view, int depth) {
			this.view = view;
			this.depth = depth;
		}

		@Override
		public int compareTo(StructJob other) {
			return -Integer.compare(this.depth, other.depth);
		}
	}
}
