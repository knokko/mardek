package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.io.ByteArrayOutputStream;

public class ConnectionHelper {

	/**
	 * This negative controller ID indicates that the corresponding controller/value is <b>null</b>.
	 */
	public static final long NULL_CONTROLLER_ID = -1L;

	/**
	 * This negative controller ID is invalid, and is typically used to indicate that the real controller ID hasn't
	 * been fetched from the server yet.
	 */
	public static final long INVALID_CONTROLLER_ID = -2L;

	@FunctionalInterface
	public interface BitWriter {

		void write(BitOutputStream output) throws Throwable;
	}

	@FunctionalInterface
	public interface BitReader {

		void read(BitInputStream input) throws Throwable;
	}

	static byte[] capture(BitWriter writer) throws Throwable {
		var rememberBytes = new ByteArrayOutputStream();
		var bitOutput = new BitOutputStream(rememberBytes);
		writer.write(bitOutput);
		bitOutput.finish();
		return rememberBytes.toByteArray();
	}

	static byte[] captureUnchecked(BitWriter writer) {
		try {
			return capture(writer);
		} catch (Throwable failed) {
			throw new RuntimeException(failed);
		}
	}
}
