package com.github.knokko.bitser.exceptions;

/**
 * Indicates an exception that should <b>not</b> be thrown. If bitser throws it anyway, it is either a bug in bitser,
 * or the input stream is invalid/corrupted.
 */
public class UnexpectedBitserException extends BitserException {

	/**
	 * Indicates an exception that should <b>not</b> be thrown. If bitser throws it anyway, it is either a bug in bitser,
	 * or the input stream is invalid/corrupted.
	 */
	public UnexpectedBitserException(String message) {
		super(message);
	}
}
