package moe.nea.frobmatrix.crypto.util;

import org.jetbrains.annotations.NotNull;

import java.io.InputStream;
import java.nio.ByteBuffer;

public class BlockGeneratorInputStream extends InputStream {
	private final BlockGenerator right;
	private ByteBuffer currentBlock;

	public BlockGeneratorInputStream(BlockGenerator right) {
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

	@Override public void close() {
	}

	@Override public int read() {
		return Byte.toUnsignedInt(getBlock().get());
	}

	@Override public int read(byte @NotNull [] b, int off, int len) {
		for (int i = 0; i < len; i++)
			b[off + i] = getBlock().get();
		return len;
	}

}
