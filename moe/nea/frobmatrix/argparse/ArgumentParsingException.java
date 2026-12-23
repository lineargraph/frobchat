package moe.nea.frobmatrix.argparse;

public class ArgumentParsingException extends RuntimeException {
	public ArgumentParsingException(String message) {
		super(message);
	}

	public ArgumentParsingException(String message, NumberFormatException cause) {
		super(message, cause);
	}
}
