package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.Bitser;
import com.github.knokko.bitser.io.BitCountStream;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class BitStructProtocol {

	public enum FieldType {
		SIMPLE,
		STRUCT,
		STRUCT_LIST,
		COLLECTION,
		REFERENCE,
		REFERENCE_COLLECTION
	}

	@FunctionalInterface
	public interface Serializer {

		void serialize(BitOutputStream output, Object parent, Object value) throws Throwable;
	}

	@FunctionalInterface
	public interface Deserializer {

		Object deserialize(BitInputStream input) throws Throwable;
	}

	@FunctionalInterface
	public interface PartialObjectFactory {

		Object createPartialInstance(Map<Field, Object> fieldValues) throws Throwable;
	}

	private record FieldKey(Class<?> declaringClass, String fieldName) {}

	private record FieldInfo(
			int id,
			boolean isOptional,
			FieldType type,
			String referenceLabel,
			String referenceTargetLabel,
			String elementsReferenceLabel,
			String elementsReferenceTargetLabel,
			Field classField,
			Serializer flatSerializer, Deserializer flatDeserializer,
			Function<Object, Object> getFieldValue,
			BiConsumer<Object, Object> setFieldValue
	) {}

	final Class<?> objectClass;
	private final Bitser bitser;
	private final Map<FieldKey, FieldInfo> mapping = new HashMap<>();
	final PartialObjectFactory createPartialInstance;
	private FieldInfo[] idToInfo;

	private int numFields;
	private boolean finishedRegistration;

	public BitStructProtocol(Class<?> objectClass, Bitser bitser, PartialObjectFactory createPartialInstance) {
		this.objectClass = objectClass;
		this.bitser = bitser;
		this.createPartialInstance = createPartialInstance;
	}

	@Override
	public String toString() {
		return "BitStructProtocol(" + objectClass + ")";
	}

	public void addField(
			Field field, boolean isOptional, FieldType type,
			String referenceLabel, String referenceTargetLabel,
			String elementsReferenceLabel, String elementsReferenceTargetLabel,
			Serializer flatSerializer, Deserializer flatDeserializer
	) {
		if (finishedRegistration) throw new IllegalStateException("Registration is finished");

		int fieldID = numFields;
		FieldInfo fieldInfo = new FieldInfo(
				fieldID, isOptional, type,
				referenceLabel, referenceTargetLabel,
				elementsReferenceLabel, elementsReferenceTargetLabel,
				field, flatSerializer, flatDeserializer,
				structInstance -> {
					try {
						return field.get(structInstance);
					} catch (Throwable failed) {
						throw new RuntimeException(failed);
					}
				},
				(structInstance, newValue) -> {
					try {
						field.set(structInstance, newValue);
					} catch (Throwable failed) {
						throw new RuntimeException(failed);
					}
				}
		);
		mapping.put(new FieldKey(field.getDeclaringClass(), field.getName()), fieldInfo);

		// If exactly one field has this name, the null key can be used.
		// If multiple fields have the same name, the null key is forbidden for that field name.
		FieldKey nullKey = new FieldKey(null, field.getName());
		if (mapping.containsKey(nullKey)) {
			mapping.put(nullKey, null);
		} else {
			mapping.put(nullKey, fieldInfo);
		}

		numFields += 1;
	}

	public void finishRegistration() {
		finishedRegistration = true;
		idToInfo = new FieldInfo[numFields];
		mapping.values().forEach(info -> idToInfo[info.id] = info);
	}

	public int getNumFields() {
		if (!finishedRegistration) throw new IllegalStateException("Registration is still open");
		return numFields;
	}

	public int getFieldId(Class<?> declaringClass, String fieldName) {
		if (!finishedRegistration) throw new IllegalStateException("Registration is still open");

		FieldKey key = new FieldKey(declaringClass, fieldName);
		FieldInfo fieldInfo = mapping.get(key);
		if (fieldInfo != null) return fieldInfo.id;

		if (mapping.containsKey(key)) {
			throw new UnsupportedOperationException("declaringClass must be non-null for ambiguous field " + fieldName);
		} else {
			throw new IllegalArgumentException("Unknown field " + fieldName);
		}
	}

	public Field getFieldByID(int fieldID) {
		return idToInfo[fieldID].classField;
	}

	public Object getFieldValue(Object structInstance, int fieldID) {
		return idToInfo[fieldID].getFieldValue.apply(structInstance);
	}

	public void setFieldValue(Object structInstance, int fieldID, Object newValue) {
		idToInfo[fieldID].setFieldValue.accept(structInstance, newValue);
	}

	FieldType getFieldType(int fieldID) {
		return idToInfo[fieldID].type;
	}

	String getFieldReferenceLabel(int fieldID) {
		return Objects.requireNonNull(idToInfo[fieldID].referenceLabel);
	}

	String getFieldReferenceTargetLabelOrNull(int fieldID) {
		return idToInfo[fieldID].referenceTargetLabel;
	}

	String getFieldElementsReferenceLabelOrNull(int fieldID) {
		return idToInfo[fieldID].elementsReferenceLabel;
	}

	String getFieldElementsReferenceTargetLabelOrNull(int fieldID) {
		return idToInfo[fieldID].elementsReferenceTargetLabel;
	}

	boolean isFieldOptional(int fieldID) {
		return idToInfo[fieldID].isOptional;
	}

	void serializeFlatFieldValue(int fieldID, BitOutputStream output, Object parent, Object value) throws Throwable {
		idToInfo[fieldID].flatSerializer.serialize(output, parent, value);
	}

	Object deserializeFlatFieldValue(int fieldID, BitInputStream input) throws Throwable {
		return idToInfo[fieldID].flatDeserializer.deserialize(input);
	}

	boolean areFlatValuesEqual(int fieldID, Object a, Object b) {
		var fieldInfo = idToInfo[fieldID];
		return switch (fieldInfo.type) {
			case SIMPLE -> Objects.equals(a, b);
			case STRUCT -> bitser.deepEquals(a, b);
			case STRUCT_LIST -> {
				if (a.getClass().isArray()) {
					int length = Array.getLength(a);
					if (length != Array.getLength(b)) yield false;
					for (int index = 0; index < length; index++) {
						var elementA = Array.get(a, index);
						var elementB = Array.get(b, index);
						if (!bitser.deepEquals(elementA, elementB)) yield false;
					}
					yield true;
				} else {
					var collectionA = (Collection<?>) a;
					var collectionB = (Collection<?>) b;
					var iteratorA = collectionA.iterator();
					var iteratorB = collectionB.iterator();
					while (iteratorA.hasNext() || iteratorB.hasNext()) {
						if (iteratorA.hasNext() != iteratorB.hasNext()) yield false;
						var elementA = iteratorA.next();
						var elementB = iteratorB.next();
						if (!bitser.deepEquals(elementA, elementB)) yield false;
					}
					yield true;
				}
			}
			default -> throw new IllegalArgumentException("Can't compare 'flat' " + a + " with " + b);
		};
	}

	boolean isFieldValueValid(int fieldID, Object value) {
		var fieldInfo = idToInfo[fieldID];
		if (value == null) return fieldInfo.isOptional;
		try {
			fieldInfo.flatSerializer.serialize(new BitCountStream(), null, value);
			return true;
		} catch (Throwable invalid) {
			return false;
		}
	}
}
