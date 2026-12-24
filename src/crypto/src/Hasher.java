package moe.nea.frobmatrix.crypto;

import java.nio.ByteBuffer;

public interface Hasher {
	/// Updates this hasher with data from `data.position()` to `data.limit()` and leaves the entire limit consumed.
	void update(ByteBuffer data);

	/// Finish up this hashing operation and return the finished hashed bytes
	ByteBuffer finish();
}
