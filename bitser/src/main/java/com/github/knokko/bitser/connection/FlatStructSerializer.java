package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.io.BitOutputStream;

import java.util.ArrayList;

class FlatStructSerializer {

	private final BitServerControllerMapping controllerMapping;
	private final ArrayList<StructJob> structJobs = new ArrayList<>();

	FlatStructSerializer(BitServerControllerMapping controllerMapping, Object rootStruct, BitFlatClassView rootView) {
		this.controllerMapping = controllerMapping;
		var rootController = controllerMapping.getControllerByTarget(rootStruct);
		structJobs.add(new StructJob(rootStruct, rootView, (BitServerStructController<?>) rootController));
	}

	public void serialize(BitOutputStream output) throws Throwable {
		while (!structJobs.isEmpty()) {
			var nextJob = structJobs.removeLast();
			var view = nextJob.view.choose(nextJob.structObject, output);

			for (int fieldID = 0; fieldID < view.protocol.getNumFields(); fieldID++) {
				if (!view.isUsed(fieldID)) continue;

				Object fieldValue;
				if (nextJob.controller != null) nextJob.controller.lock.readLock().lock();
				try {
					fieldValue = view.protocol.getFieldValue(nextJob.structObject, fieldID);
				} finally {
					if (nextJob.controller != null) nextJob.controller.lock.readLock().unlock();
				}

				if (view.isSimple(fieldID)) {
					view.protocol.serializeFlatFieldValue(fieldID, output, nextJob.structObject, fieldValue);
				}

				var childView = view.getStructOrNull(fieldID);
				if (childView != null) {
					if (view.protocol.isFieldOptional(fieldID)) output.write(fieldValue != null);
					if (fieldValue != null) {
						var childController = controllerMapping.getControllerByTargetOrNull(fieldValue);
						structJobs.add(new StructJob(fieldValue, childView, (BitServerStructController<?>) childController));
					}
				}
			}
		}
	}

	private record StructJob(Object structObject, BitFlatClassView view, BitServerStructController<?> controller) {}
}
