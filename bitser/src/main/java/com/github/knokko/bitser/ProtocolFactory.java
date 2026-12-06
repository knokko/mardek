package com.github.knokko.bitser;

import com.github.knokko.bitser.connection.BitStructProtocol;
import com.github.knokko.bitser.field.FunctionContext;

import java.util.Collections;
import java.util.List;

class ProtocolFactory {

	private static final Class<?>[] STRUCT_FIELD_CLASSES = {
			StructFieldWrapper.class,
			SimpleLazyFieldWrapper.class,
			ReferenceFieldWrapper.class
	};

	static BitStructProtocol createProtocol(Bitser bitser, BitStructWrapper<?> bitStruct, Class<?> objectClass) {
		var protocol = new BitStructProtocol(objectClass, bitser, fieldValues -> {
			var structInstance = bitStruct.mutator.createEmptyInstance.get();
			for (var structClass : bitStruct.classHierarchy) {
				var session = structClass.mutator.createSession.apply(structInstance);
				for (var entry : fieldValues.entrySet()) {
					var field = entry.getKey();
					if (field.getDeclaringClass() == structClass.myClass) {
						session.set(field, entry.getValue());
					}
				}
				session.finish();
			}
			return structInstance;
		});

		for (var bitClass : bitStruct.classHierarchy) {
			for (var field : bitClass.fields) {
				SingleClassWrapper.FunctionWrapper readFunction = null;
				if (field.readsMethodResult()) {
					//noinspection OptionalGetWithoutIsPresent
					readFunction = bitClass.functions.stream().filter(
							candidate -> candidate.id() == field.id()
					).findAny().get();
				}

				var finalReadFunction = readFunction;

				BitStructProtocol.FieldType fieldType = BitStructProtocol.FieldType.SIMPLE;
				for (var structFieldClass : STRUCT_FIELD_CLASSES) {
					if (field.bitField().getClass() == structFieldClass) {
						fieldType = BitStructProtocol.FieldType.STRUCT;
						break;
					}
				}

				String elementsReferenceTargetLabel = null;
				if (field.bitField() instanceof BitCollectionFieldWrapper collectionField) {
					fieldType = BitStructProtocol.FieldType.COLLECTION;

					if (List.class.isAssignableFrom(field.classField().getType())) {
						var elementsWrapper = collectionField.valuesWrapper;
						if (elementsWrapper instanceof StructFieldWrapper) {
							fieldType = BitStructProtocol.FieldType.STRUCT_LIST;
						}
					}

					elementsReferenceTargetLabel = collectionField.valuesWrapper.field.referenceTargetLabel;
				}

				String referenceLabel = null;
				if (field.bitField() instanceof ReferenceFieldWrapper referenceField) {
					fieldType = BitStructProtocol.FieldType.REFERENCE;
					referenceLabel = referenceField.label;
				}

				protocol.addField(
						field.classField(), field.bitField().field.optional, fieldType,
						referenceLabel, field.bitField().field.referenceTargetLabel, elementsReferenceTargetLabel,
						(output, parentObject, value) -> {
							if (finalReadFunction != null) {
								var functionContext = new FunctionContext(
										bitser, false, Collections.emptyMap()
								);
								value = finalReadFunction.computeValue(parentObject, functionContext);
							}
							field.bitField().writeFlat(bitser, output, value);
						},
						input -> field.bitField().readFlat(bitser, input)
				);
			}
		}

		protocol.finishRegistration();
		return protocol;
	}
}
