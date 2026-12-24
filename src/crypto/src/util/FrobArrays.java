package moe.nea.frobmatrix.crypto.util;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class FrobArrays {
	public static void reverse(byte[] bytes) {
		reverse(bytes, 0, bytes.length);
	}

	public static void reverse(byte[] bytes, int off, int len) {
		for (int i = 0; i < len / 2; i++) {
			var leftIndex = off + i;
			var rightIndex = off + len - i - 1;
			var temp = bytes[leftIndex];
			bytes[leftIndex] = bytes[rightIndex];
			bytes[rightIndex] = temp;
		}
	}

	public static BigInteger toBigIntegerLE(byte[] bytes) {
		reverse(bytes);
		return new BigInteger(1, bytes);
	}

	public static String hexChars = "0123456789abcdef";

	public static String toHexString(byte[] bytes) {
		var sb = new StringBuilder(bytes.length * 2);
		for (byte b : bytes) {
			int idx = Byte.toUnsignedInt(b);
			sb.append(hexChars.charAt(idx / 16))
				.append(hexChars.charAt(idx % 16));
		}
		return sb.toString();
	}

	public static byte[] fromHexString(String hexString) {
		assert hexString.length() % 2 == 0;
		int length = hexString.length() / 2;
		byte[] bytes = new byte[length];
		for (int i = 0; i < length; i++) {
			bytes[i] = (byte) Integer.parseInt(hexString.substring(i * 2, i * 2 + 2), 16);
		}
		return bytes;
	}

	public static BigInteger integerLEFromHexString(String hexString) {
		return toBigIntegerLE(fromHexString(hexString));
	}

	public static ByteBuffer secureRandomArray(int size) {
		try {
			byte[] bytes = new byte[size];
			SecureRandom.getInstanceStrong()
				.nextBytes(bytes);
			return ByteBuffer.wrap(bytes);
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
	}

	public static ByteBuffer byteVector(String text) {
		return ByteBuffer.wrap(fromHexString(text.replace(":", "")));
	}

	public static String byteVectorToString(ByteBuffer buffer) {
		buffer = buffer.duplicate();
		var sb = new StringBuilder(buffer.remaining() * 3 - 1);
		while (buffer.hasRemaining()) {
			int idx = Byte.toUnsignedInt(buffer.get());
			if (!sb.isEmpty())
				sb.append(':');
			sb.append(hexChars.charAt(idx / 16))
				.append(hexChars.charAt(idx % 16));
		}
		return sb.toString();

	}
}
