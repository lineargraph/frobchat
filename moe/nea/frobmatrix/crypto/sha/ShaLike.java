package moe.nea.frobmatrix.crypto.sha;

import moe.nea.frobmatrix.crypto.Hasher;

import java.nio.ByteBuffer;

import static java.lang.Integer.rotateRight;

public abstract class ShaLike implements Hasher {
	private final ByteBuffer buffer = ByteBuffer.allocate(bufferSizeBytes());
	private long bc = 0;

	protected abstract int bufferSizeBytes();

	protected abstract void updateBlock(ByteBuffer block);

	protected abstract ByteBuffer getHash();

	public void update(ByteBuffer data) {
		while (data.hasRemaining()) {
			int l = Math.min(data.remaining(), buffer.remaining());
			buffer.put(buffer.position(), data, data.position(), l);
			data.position(data.position() + l);
			buffer.position(buffer.position() + l);
			if (!buffer.hasRemaining()) {
				bc++;
				updateBlock(buffer.flip());
			}
		}
	}

	int CH(int x, int y, int z) {
		return (x & y) ^ (~x & z);
	}

	int MAJ(int x, int y, int z) {
		return (x & y) ^ (x & z) ^ (y & z);
	}

	int BSIG0(int x) {
		return rotateRight(x, 2) ^ rotateRight(x, 13) ^ rotateRight(x, 22);
	}

	int BSIG1(int x) {
		return rotateRight(x, 6) ^ rotateRight(x, 11) ^ rotateRight(x, 25);
	}

	int SSIG0(int x) {
		return rotateRight(x, 7) ^ rotateRight(x, 18) ^ (x >>> 3);
	}

	int SSIG1(int x) {
		return rotateRight(x, 17) ^ rotateRight(x, 19) ^ (x >>> 10);
	}

	public ByteBuffer finish() {
		long messageLength = (bc * bufferSizeBytes() + buffer.position()) * 8L;
		// TODO: allow for 128 bit message lengths
		update(ByteBuffer.wrap(new byte[]{(byte) 0x80}));
		if (buffer.remaining() < 8) {
			while (buffer.hasRemaining())
				buffer.put((byte) 0);
			updateBlock(buffer.flip());
		}
		while (buffer.remaining() > 8)
			buffer.put((byte) 0);
		buffer.putLong(messageLength);
		updateBlock(buffer.flip());
		return getHash();
	}
}
