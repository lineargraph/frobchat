package moe.nea.frobmatrix.crypto;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public interface HashAlgorithm {
	Hasher newHasher();

	default ByteBuffer hash(ByteBuffer data) {
		var hasher = newHasher();
		hasher.update(data);
		return hasher.finish();
	}

	default ByteBuffer hash(String text) {
		return hash(ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8)));
	}
}
