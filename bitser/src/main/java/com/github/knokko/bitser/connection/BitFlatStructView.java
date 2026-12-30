package com.github.knokko.bitser.connection;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class BitFlatStructView {

	public final BitStructProtocol protocol;
	private final boolean[] simpleFields;
	private final BitFlatClassView[] structFields;
	private final BitFlatClassView[] structListFields;
	private final Set<Class<?>> involvedClasses = new HashSet<>();
	private final Set<Class<?>> involvedCollectionClasses = new HashSet<>();

	private boolean finishedRegistration;

	public BitFlatStructView(BitStructProtocol protocol) {
		this.protocol = protocol;
		this.simpleFields = new boolean[protocol.getNumFields()];
		this.structFields = new BitFlatClassView[protocol.getNumFields()];
		this.structListFields = new BitFlatClassView[protocol.getNumFields()];
		involvedClasses.add(protocol.objectClass);
	}

	@Override
	public String toString() {
		return "BitFlatStructView(" + protocol + ")";
	}

	private void assertRegistrationIsOpen() {
		if (finishedRegistration) throw new IllegalStateException("Registration is already closed");
	}

	public void markStructField(Class<?> declaringClass, String fieldName, BitFlatClassView childView) {
		assertRegistrationIsOpen();

		int fieldID = protocol.getFieldId(declaringClass, fieldName);
		var fieldType = protocol.getFieldType(fieldID);
		if (fieldType != BitStructProtocol.FieldType.STRUCT && fieldType != BitStructProtocol.FieldType.REFERENCE) {
			throw new IllegalArgumentException(fieldName + " of " + declaringClass + " is not a struct field");
		}
		if (structFields[fieldID] != null) {
			throw new IllegalStateException("Field " + fieldName + " is already a child");
		}
		structFields[fieldID] = childView;

		involvedClasses.addAll(childView.getInvolvedClasses());
	}

	public void markStructField(Class<?> declaringClass, String fieldName, BitFlatStructView childView) {
		markStructField(declaringClass, fieldName, new BitFlatClassView(childView.protocol.objectClass, childView));
	}

	public void markStructListField(Class<?> declaringClass, String fieldName, BitFlatClassView childView) {
		assertRegistrationIsOpen();

		int fieldID = protocol.getFieldId(declaringClass, fieldName);
		var fieldType = protocol.getFieldType(fieldID);
		if (fieldType != BitStructProtocol.FieldType.STRUCT_LIST) {
			throw new IllegalArgumentException(fieldName + " of " + declaringClass + " is not a struct list field");
		}
		if (structListFields[fieldID] != null) {
			throw new IllegalStateException("Field " + fieldName + " is already a struct list");
		}
		structListFields[fieldID] = childView;

		involvedClasses.addAll(childView.getInvolvedClasses());
		involvedCollectionClasses.add(childView.baseClass);
		involvedCollectionClasses.addAll(childView.getInvolvedCollectionClasses());
	}

	public void markStructListField(Class<?> declaringClass, String fieldName, BitFlatStructView childView) {
		markStructListField(declaringClass, fieldName, new BitFlatClassView(childView.protocol.objectClass, childView));
	}

	public void markAllSimpleFields() {
		assertRegistrationIsOpen();

		for (int fieldID = 0; fieldID < protocol.getNumFields(); fieldID++) {
			if (protocol.getFieldType(fieldID) == BitStructProtocol.FieldType.SIMPLE) {
				simpleFields[fieldID] = true;
			}
		}
	}

	public void markSimpleField(Class<?> declaringClass, String fieldName) {
		int fieldID = protocol.getFieldId(declaringClass, fieldName);
		var fieldType = protocol.getFieldType(fieldID);
		if (fieldType != BitStructProtocol.FieldType.SIMPLE) {
			throw new IllegalArgumentException(fieldName + " of " + declaringClass + " is not simple");
		}

		simpleFields[fieldID] = true;
	}

	public void finishRegistration() {
		assertRegistrationIsOpen();
		finishedRegistration = true;
	}

	private void assertRegistrationIsClosed() {
		if (!finishedRegistration) throw new IllegalStateException("Registration is still open");
	}

	public boolean isUsed(int fieldID) {
		return isSimple(fieldID) || getStructOrNull(fieldID) != null || getStructListOrNull(fieldID) != null;
	}

	public boolean isSimple(int fieldID) {
		assertRegistrationIsClosed();
		return simpleFields[fieldID];
	}

	public BitFlatClassView getStructOrNull(int fieldID) {
		assertRegistrationIsClosed();
		return structFields[fieldID];
	}

	public BitFlatClassView getStructListOrNull(int fieldID) {
		assertRegistrationIsClosed();
		return structListFields[fieldID];
	}

	public Set<Class<?>> getInvolvedClasses() {
		assertRegistrationIsClosed();
		return Collections.unmodifiableSet(involvedClasses);
	}

	public Set<Class<?>> getInvolvedCollectionClasses() {
		assertRegistrationIsClosed();
		return Collections.unmodifiableSet(involvedCollectionClasses);
	}
}
