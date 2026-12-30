package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitOutputStream;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

class FlatStructSerializer {

	private final BitServerControllerMapping controllerMapping;
	private final ArrayList<AbstractJob> jobs = new ArrayList<>();

	FlatStructSerializer(BitServerControllerMapping controllerMapping, Object rootStruct, BitFlatClassView rootView) {
		this.controllerMapping = controllerMapping;
		var rootController = controllerMapping.getControllerByTarget(rootStruct);
		jobs.add(new StructJob(rootStruct, rootView, (BitServerStructController<?>) rootController));
	}

	public void serialize(BitOutputStream output) throws Throwable {
		while (!jobs.isEmpty()) {
			var nextJob = jobs.removeLast();
			if (nextJob instanceof StructJob structJob) {
				if (structJob.controller != null) {
					structJob.controller.lock.readLock().lock();
					try {
						serializeStructJob(structJob, output);
					} finally {
						structJob.controller.lock.readLock().unlock();
					}
				} else {
					serializeStructJob(structJob, output);
				}
			}
			if (nextJob instanceof StructListJob listJob) {
				if (listJob.controller != null) {
					synchronized (listJob.controller) {
						serializeStructListJob(listJob, output);
					}
				} else {
					serializeStructListJob(listJob, output);
				}
			}
		}
	}

	private void serializeStructJob(StructJob nextJob, BitOutputStream output) throws Throwable {
		var view = nextJob.view.choose(nextJob.structObject, output);

		for (int fieldID = 0; fieldID < view.protocol.getNumFields(); fieldID++) {
			if (!view.isUsed(fieldID)) continue;

			Object fieldValue = view.protocol.getFieldValue(nextJob.structObject, fieldID);
			if (view.isSimple(fieldID)) {
				view.protocol.serializeFlatFieldValue(fieldID, output, nextJob.structObject, fieldValue);
			}

			var childView = view.getStructOrNull(fieldID);
			if (childView != null) {
				if (view.protocol.isFieldOptional(fieldID)) output.write(fieldValue != null);
				if (fieldValue != null) {
					var childController = controllerMapping.getControllerByTargetOrNull(fieldValue);
					jobs.add(new StructJob(fieldValue, childView, (BitServerStructController<?>) childController));
				}
			}

			var listView = view.getStructListOrNull(fieldID);
			if (listView != null) {
				if (view.protocol.isFieldOptional(fieldID)) output.write(fieldValue != null);
				if (fieldValue != null) {
					var listController = controllerMapping.getControllerByTargetOrNull(fieldValue);
					if (fieldValue.getClass().isArray()) {
						IntegerBitser.encodeUnknownLength(Array.getLength(fieldValue), output);
					} else {
						IntegerBitser.encodeUnknownLength(((Collection<?>) fieldValue).size(), output);
					}
					jobs.add(new StructListJob(
							fieldValue, listView, false,
							(BitServerStructListController<?>) listController
					));
				}
			}
		}
	}

	private void serializeStructListJob(StructListJob nextJob, BitOutputStream output) throws Throwable {
		if (nextJob.rawList.getClass().isArray()) {
			int length = Array.getLength(nextJob.rawList);
			for (int index = 0; index < length; index++) {
				var element = Array.get(nextJob.rawList, index);
				if (nextJob.optionalElements) output.write(element != null);
				if (element != null) {
					var elementController = controllerMapping.getControllerByTargetOrNull(element);
					jobs.add(new StructJob(
							element, nextJob.elementsView, (BitServerStructController<?>) elementController
					));
				}
			}
		} else {
			var collection = (Collection<?>) nextJob.rawList;
			for (var element : collection) {
				if (nextJob.optionalElements) output.write(element != null);
				if (element != null) {
					var elementController = controllerMapping.getControllerByTargetOrNull(element);
					jobs.add(new StructJob(
							element, nextJob.elementsView, (BitServerStructController<?>) elementController
					));
				}
			}
		}
	}

	private static class AbstractJob {}

	private static class StructJob extends AbstractJob {

		final Object structObject;
		final BitFlatClassView view;
		final BitServerStructController<?> controller;

		StructJob(Object structObject, BitFlatClassView view, BitServerStructController<?> controller) {
			this.structObject = Objects.requireNonNull(structObject);
			this.view = Objects.requireNonNull(view);
			this.controller = controller;
		}
	}

	private static class StructListJob extends AbstractJob {

		final Object rawList;
		final BitFlatClassView elementsView;
		final boolean optionalElements;
		final BitServerStructListController<?> controller;

		StructListJob(
				Object rawList, BitFlatClassView elementsView, boolean optionalElements,
				BitServerStructListController<?> controller
		) {
			this.rawList = Objects.requireNonNull(rawList);
			this.elementsView = Objects.requireNonNull(elementsView);
			this.optionalElements = optionalElements;
			this.controller = controller;
		}
	}
}
