package net.lax1dude.eaglercraft.v1_8.netty;

public class DecoderException extends RuntimeException {

	public DecoderException() {
	}

	public DecoderException(String message) {
		super(message);
	}

	public DecoderException(String message, Throwable cause) {
		super(message, cause);
	}

	public DecoderException(Throwable cause) {
		super(cause);
	}

}
