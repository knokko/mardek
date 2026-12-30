package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.options.CollectionSizeLimit;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

class FlatStructDeserializer {

	private final ArrayList<AbstractJob> readJobs = new ArrayList<>();
	private final ArrayList<AbstractJob> constructJobs = new ArrayList<>();
	private final StructJob rootJob;

	FlatStructDeserializer(BitFlatClassView rootView) {
		rootJob = new StructJob(rootView, 0);
		readJobs.add(rootJob);
	}

	Object deserialize(BitInputStream input) throws Throwable {
		while (!readJobs.isEmpty()) {
			var nextJob = readJobs.removeLast();
			if (nextJob instanceof StructJob structJob) readStructJob(structJob, input);
			if (nextJob instanceof StructListJob listJob) readStructListJob(listJob, input);
		}

		constructJobs.sort(null);
		for (var nextJob : constructJobs) {
			if (nextJob instanceof StructJob structJob) constructStructJob(structJob);
			if (nextJob instanceof StructListJob listJob) constructListJob(listJob);
		}

		return rootJob.result;
	}

	private void readStructJob(StructJob nextJob, BitInputStream input) throws Throwable {
		var structView = nextJob.classView.get(input);

		boolean hasComplexChildren = false;

		for (int fieldID = 0; fieldID < structView.protocol.getNumFields(); fieldID++) {
			if (!structView.isUsed(fieldID)) continue;
			var field = structView.protocol.getFieldByID(fieldID);

			if (structView.isSimple(fieldID)) {
				var fieldValue = structView.protocol.deserializeFlatFieldValue(fieldID, input);
				nextJob.fieldValues.put(field, fieldValue);
			}

			var childView = structView.getStructOrNull(fieldID);
			var listView = structView.getStructListOrNull(fieldID);
			if (childView != null) {
				if (structView.protocol.isFieldOptional(fieldID) && !input.read()) {
					nextJob.fieldValues.put(field, null);
				} else {
					hasComplexChildren = true;
					var childJob = new StructJob(childView, nextJob.depth + 1);
					readJobs.add(childJob);
					nextJob.fieldValues.put(field, childJob);
				}
			}

			if (listView != null) {
				if (structView.protocol.isFieldOptional(fieldID) && !input.read()) {
					nextJob.fieldValues.put(field, null);
				} else {
					hasComplexChildren = true;
					var sizeLimit = new CollectionSizeLimit(1_000_000);
					int listSize = IntegerBitser.decodeUnknownLength(sizeLimit, "flat size", input);
					var listJob = new StructListJob(
							field.getType(), listView, false, nextJob.depth + 1, listSize
					);
					readJobs.add(listJob);
					nextJob.fieldValues.put(field, listJob);
				}
			}
		}

		if (hasComplexChildren) {
			constructJobs.add(nextJob);
			nextJob.structView = structView;
		} else {
			nextJob.result = structView.protocol.createPartialInstance.createPartialInstance(nextJob.fieldValues);
		}
	}

	private void readStructListJob(StructListJob nextJob, BitInputStream input) throws Throwable {
		for (int index = 0; index < nextJob.rawElements.length; index++) {
			if (nextJob.optionalElements && !input.read()) continue;
			var elementJob = new StructJob(nextJob.classView, nextJob.depth + 1);
			readJobs.add(elementJob);
			nextJob.rawElements[index] = elementJob;
		}
		constructJobs.add(nextJob);
	}

	private void constructStructJob(StructJob nextJob) throws Throwable {
		for (var key : nextJob.fieldValues.keySet()) {
			var oldValue = nextJob.fieldValues.get(key);
			if (oldValue instanceof AbstractJob oldJob) {
				nextJob.fieldValues.put(key, Objects.requireNonNull(oldJob.result));
			}
		}
		nextJob.result = nextJob.structView.protocol.createPartialInstance.createPartialInstance(nextJob.fieldValues);
	}

	private void constructListJob(StructListJob nextJob) throws Throwable {
		for (int index = 0; index < nextJob.rawElements.length; index++) {
			var oldElement = nextJob.rawElements[index];
			if (oldElement instanceof AbstractJob oldJob) {
				nextJob.rawElements[index] = Objects.requireNonNull(oldJob.result);
			}
		}

		if (nextJob.collectionFieldType.isArray()) {
			nextJob.result = Array.newInstance(
					nextJob.collectionFieldType.getComponentType(), nextJob.rawElements.length
			);
			for (int index = 0; index < nextJob.rawElements.length; index++) {
				Array.set(nextJob.result, index, nextJob.rawElements[index]);
			}
		} else {
			@SuppressWarnings("unchecked")
			var collection = (Collection<Object>) nextJob.collectionFieldType.getConstructor().newInstance();
			collection.addAll(Arrays.asList(nextJob.rawElements));
			nextJob.result = collection;
		}
	}

	private static abstract class AbstractJob implements Comparable<AbstractJob> {

		final int depth;
		Object result;

		AbstractJob(int depth) {
			this.depth = depth;
		}

		@Override
		public int compareTo(AbstractJob other) {
			return -Integer.compare(this.depth, other.depth);
		}
	}

	private static class StructJob extends AbstractJob {

		final BitFlatClassView classView;
		final Map<Field, Object> fieldValues = new HashMap<>();
		BitFlatStructView structView;

		StructJob(BitFlatClassView classView, int depth) {
			super(depth);
			this.classView = classView;
		}
	}

	private static class StructListJob extends AbstractJob {

		final Class<?> collectionFieldType;
		final BitFlatClassView classView;
		final boolean optionalElements;
		final Object[] rawElements;

		StructListJob(
				Class<?> collectionFieldType, BitFlatClassView classView,
				boolean optionalElements, int depth, int size
		) {
			super(depth);
			this.collectionFieldType = collectionFieldType;
			this.classView = classView;
			this.optionalElements = optionalElements;
			this.rawElements = new Object[size];
		}
	}
}
