package moe.nea.frobmatrix.crypto.util;

import java.nio.ByteBuffer;

public interface BlockGenerator {
	ByteBuffer nextBlock();
}
