package moe.nea.frobmatrix.crypto.util;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public class XorGeneratorInputStream extends InputStream {
	private final InputStream left;
	private final BlockGenerator right;
	private ByteBuffer currentBlock;

	public XorGeneratorInputStream(InputStream left, BlockGenerator right) {
		this.left = left;
		this.right = right;

	}

	public ByteBuffer getBlock() {
		if (currentBlock == null || !currentBlock.hasRemaining()) {
			currentBlock = right.nextBlock();
			assert currentBlock.position() == 0 && currentBlock.limit() == 64;
			assert currentBlock.hasRemaining() : "Generator generated empty block";
		}
		return currentBlock;
	}

	@Override public void close() throws IOException {
		left.close();
	}

	@Override public int read() throws IOException {
		return left.read() ^ Byte.toUnsignedInt(getBlock().get());
	}

	@Override public int read(byte @NotNull [] b, int off, int len) throws IOException {
		int readCount = left.read(b, off, len);
		for (int i = 0; i < readCount; i++) {
			b[off + i] ^= getBlock().get();
		}
		return readCount;
	}

}
