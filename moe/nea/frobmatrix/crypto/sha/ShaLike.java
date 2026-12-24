package moe.nea.frobmatrix.crypto.sha;

import java.nio.ByteBuffer;

public abstract class ShaLike {
	private final ByteBuffer buffer = ByteBuffer.allocate(64);
	private long bc = 0;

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

	public ByteBuffer finish() {
		long messageLength = (bc * 64L + buffer.position()) * 8L;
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
