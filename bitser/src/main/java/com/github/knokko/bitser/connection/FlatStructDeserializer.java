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

	FlatStructDeserializer(BitFlatClassView rootView) {
		rootJob = new StructJob(rootView, 0);
		readStructJobs.add(rootJob);
	}

	Object deserialize(BitInputStream input) throws Throwable {
		while (!readStructJobs.isEmpty()) {
			var nextJob = readStructJobs.removeLast();
			var structView = nextJob.classView.get(input);

			boolean hasChildStructs = false;

			for (int fieldID = 0; fieldID < structView.protocol.getNumFields(); fieldID++) {
				if (!structView.isUsed(fieldID)) continue;
				var field = structView.protocol.getFieldByID(fieldID);

				if (structView.isSimple(fieldID)) {
					var fieldValue = structView.protocol.deserializeFlatFieldValue(fieldID, input);
					nextJob.fieldValues.put(field, fieldValue);
				}

				var childView = structView.getStructOrNull(fieldID);
				if (childView != null) {
					if (structView.protocol.isFieldOptional(fieldID) && !input.read()) {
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
				nextJob.structView = structView;
			} else {
				nextJob.result = structView.protocol.createPartialInstance.createPartialInstance(nextJob.fieldValues);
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
			nextJob.result = nextJob.structView.protocol.createPartialInstance.createPartialInstance(nextJob.fieldValues);
		}

		return rootJob.result;
	}

	private static class StructJob implements Comparable<StructJob> {

		final BitFlatClassView classView;
		final int depth;
		final Map<Field, Object> fieldValues = new HashMap<>();
		BitFlatStructView structView;
		Object result;

		StructJob(BitFlatClassView classView, int depth) {
			this.classView = classView;
			this.depth = depth;
		}

		@Override
		public int compareTo(StructJob other) {
			return -Integer.compare(this.depth, other.depth);
		}
	}
}
