package moe.nea.frobmatrix.crypto.tool;

import moe.nea.frobmatrix.argparse.ArgumentParsingException;
import moe.nea.frobmatrix.argparse.ArgumentValueParser;
import moe.nea.frobmatrix.crypto.util.FrobArrays;

import java.nio.ByteBuffer;

public class CryptoOptions {
	public static ArgumentValueParser<ByteBuffer> byteVector(long size) {
		return new ArgumentValueParser<>() {
			@Override public ByteBuffer fromString(String value) {
				var bytes = (FrobArrays.fromHexString(value.replace(":", "")));
				if (bytes.length != size)
					throw new ArgumentParsingException("should be exactly " + size + " bytes");
				return ByteBuffer.wrap(bytes);
			}

			@Override public Class<ByteBuffer> getArgumentType() {
				return ByteBuffer.class;
			}
		};
	}

}
