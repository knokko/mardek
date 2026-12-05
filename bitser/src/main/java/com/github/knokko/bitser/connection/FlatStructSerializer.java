package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.exceptions.InvalidBitValueException;
import com.github.knokko.bitser.io.BitOutputStream;

import java.util.ArrayList;
import java.util.Objects;

class FlatStructSerializer {

	private final BitServerControllerMapping controllerMapping;
	private final ArrayList<StructJob> structJobs = new ArrayList<>();

	FlatStructSerializer(BitServerControllerMapping controllerMapping, Object rootStruct, BitFlatStructView rootView) {
		this.controllerMapping = controllerMapping;
		var rootController = Objects.requireNonNull(controllerMapping.getControllerByTarget(rootStruct));
		structJobs.add(new StructJob(rootStruct, rootView, (BitServerStructController<?>) rootController));
	}

	public void serialize(BitOutputStream output) throws Throwable {
		while (!structJobs.isEmpty()) {
			var nextJob = structJobs.removeLast();
			var protocol = nextJob.view.protocol;

			for (int fieldID = 0; fieldID < protocol.getNumFields(); fieldID++) {
				if (!nextJob.view.isUsed(fieldID)) continue;

				Object fieldValue;
				nextJob.controller.lock.readLock().lock();
				try {
					fieldValue = protocol.getFieldValue(nextJob.structObject, fieldID);
				} finally {
					nextJob.controller.lock.readLock().unlock();
				}

				if (nextJob.view.isSimple(fieldID)) {
					protocol.serializeFlatFieldValue(fieldID, output, fieldValue);
				}

				var childView = nextJob.view.getStructOrNull(fieldID);
				if (childView != null) {
					if (protocol.isFieldOptional(fieldID)) output.write(fieldValue != null);
					if (fieldValue != null) {
						var childController = controllerMapping.getControllerByTarget(fieldValue);
						if (childController == null) {
							throw new InvalidBitValueException("Can't find controller for " + fieldValue);
						}
						structJobs.add(new StructJob(fieldValue, childView, (BitServerStructController<?>) childController));
					}
				}
			}
		}
	}

	private record StructJob(Object structObject, BitFlatStructView view, BitServerStructController<?> controller) {}
}
