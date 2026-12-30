package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class BitFlatClassView {

	public final Class<?> baseClass;
	private final BitFlatStructView[] supportedStructs;

	public BitFlatClassView(Class<?> baseClass, BitFlatStructView... supportedStructs) {
		this.baseClass = Objects.requireNonNull(baseClass);
		this.supportedStructs = Arrays.copyOf(supportedStructs, supportedStructs.length);
	}

	public BitFlatStructView only() {
		if (supportedStructs.length != 1) {
			throw new UnsupportedOperationException("There are " + supportedStructs.length + " struct views");
		}
		return supportedStructs[0];
	}

	public BitFlatStructView get(BitInputStream input) throws Throwable {
		int index = (int) IntegerBitser.decodeUniformInteger(0L, supportedStructs.length - 1L, input);
		return supportedStructs[index];
	}

	public BitFlatStructView choose(Object structInstance, BitOutputStream output) throws Throwable {
		for (int index = 0; index < supportedStructs.length; index++) {
			if (supportedStructs[index].protocol.objectClass == structInstance.getClass()) {
				IntegerBitser.encodeUniformInteger(index, 0L, supportedStructs.length - 1L, output);
				return supportedStructs[index];
			}
		}

		throw new IllegalArgumentException("Unsupported object class " + structInstance.getClass());
	}

	public Set<Class<?>> getInvolvedClasses() {
		var involvedClasses = new HashSet<Class<?>>();
		for (var supported : supportedStructs) {
			involvedClasses.addAll(supported.getInvolvedClasses());
		}
		return involvedClasses;
	}

	public Set<Class<?>> getInvolvedCollectionClasses() {
		var involvedClasses = new HashSet<Class<?>>();
		for (var supported : supportedStructs) {
			involvedClasses.addAll(supported.getInvolvedCollectionClasses());
		}
		return involvedClasses;
	}
}
