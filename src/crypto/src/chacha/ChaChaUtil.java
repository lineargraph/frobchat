package moe.nea.frobchat.crypto.chacha;

import moe.nea.frobmatrix.crypto.util.BlockGeneratorInputStream;
import moe.nea.frobmatrix.crypto.util.XorGeneratorInputStream;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

import static java.lang.Integer.rotateLeft;

public class ChaChaUtil {

	public static void quarterRound(int[] array) {
		quarterRound(IntBuffer.wrap(array), 0, 1, 2, 3);
	}

	public static void quarterRound(IntBuffer buffer, int aIdx, int bIdx, int cIdx, int dIdx) {
		int a = buffer.get(aIdx);
		int b = buffer.get(bIdx);
		int c = buffer.get(cIdx);
		int d = buffer.get(dIdx);

		a += b;
		d ^= a;
		d = rotateLeft(d, 16);

		c += d;
		b ^= c;
		b = rotateLeft(b, 12);

		a += b;
		d ^= a;
		d = rotateLeft(d, 8);

		c += d;
		b ^= c;
		b = rotateLeft(b, 7);

		buffer.put(aIdx, a);
		buffer.put(bIdx, b);
		buffer.put(cIdx, c);
		buffer.put(dIdx, d);
	}

	static final IntBuffer MAGIC = IntBuffer.allocate(4)
		.put(0x61707865)
		.put(0x3320646e)
		.put(0x79622d32)
		.put(0x6b206574)
		.flip();

	static final int
		MAGIC_POS = 0,
		MAGIC_LEN = 4,
		KEY_POS = MAGIC_POS + MAGIC_LEN,
		KEY_LEN = 8,
		COUNTER_POS = KEY_POS + KEY_LEN,
		COUNTER_LEN = 1,
		NONCE_POS = COUNTER_POS + COUNTER_LEN,
		NONCE_COUNT = 3,
		STATE_END = NONCE_POS + NONCE_COUNT;

	static {
		//noinspection ConstantValue
		assert STATE_END == 16;
	}

	public static void prepareState(
		IntBuffer buffer,
		ByteBuffer key,
		int blockCounter,
		ByteBuffer nonce
	) {
		assert buffer.capacity() >= 16;
		buffer.put(MAGIC.slice());
		buffer.put(key.slice().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer());
		buffer.put(blockCounter);
		buffer.put(nonce.slice().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer());
		buffer.flip();
		assert buffer.limit() == 16;
	}

	/// Preserves state, clobbers buffer. Expects state to be set up using [#prepareState] already
	public static void executeChaChaIteration(
		IntBuffer state, IntBuffer buffer
	) {
		assert state.capacity() == 16;
		assert buffer.capacity() == 16;
		buffer.put(0, state, 0, 16);
		for (int i = 0; i < 10; i++)
			innerBlock(buffer);
		for (int i = 0; i < 16; i++)
			buffer.put(i, buffer.get(i) + state.get(i));
	}

	public static void chaChaBlock(IntBuffer intBuf, ByteBuffer key, int counter, ByteBuffer nonce) {
		prepareState(intBuf, key, counter, nonce);
		int[] backup = new int[16];
		intBuf.get(0, backup);
		for (int i = 0; i < 10; i++) {
			innerBlock(intBuf);
		}
		for (int i = 0; i < backup.length; i++) {
			intBuf.put(i, intBuf.get(i) + backup[i]);
		}
		intBuf.flip();
	}

	public static void innerBlock(IntBuffer buffer) {
		quarterRound(buffer, 0, 4, 8, 12);
		quarterRound(buffer, 1, 5, 9, 13);
		quarterRound(buffer, 2, 6, 10, 14);
		quarterRound(buffer, 3, 7, 11, 15);
		quarterRound(buffer, 0, 5, 10, 15);
		quarterRound(buffer, 1, 6, 11, 12);
		quarterRound(buffer, 2, 7, 8, 13);
		quarterRound(buffer, 3, 4, 9, 14);
	}

	public static InputStream createCryptStream(InputStream stream, ChaChaBlockGenerator blockGenerator) {
		return new XorGeneratorInputStream(stream, blockGenerator);
	}

	public static InputStream createCryptStream(InputStream stream, ByteBuffer key, ByteBuffer nonce, int initialBlockCounter) {
		return createCryptStream(stream, new ChaChaBlockGenerator(key, nonce, initialBlockCounter));
	}

	public static InputStream createRandomStream(ByteBuffer key, ByteBuffer nonce, int initialBlockCounter) {
		return new BlockGeneratorInputStream(new ChaChaBlockGenerator(key, nonce, initialBlockCounter));
	}
}
