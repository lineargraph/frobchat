package moe.nea.frobmatrix.crypto.sha;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class Sha224 extends Sha256 {
	public Sha224() {
		H[0] = 0xc1059ed8;
		H[1] = 0x367cd507;
		H[2] = 0x3070dd17;
		H[3] = 0xf70e5939;
		H[4] = 0xffc00b31;
		H[5] = 0x68581511;
		H[6] = 0x64f98fa7;
		H[7] = 0xbefa4fa4;
	}

	public static ByteBuffer hash(String strings) {
		var hash = new Sha224();
		hash.update(ByteBuffer.wrap(strings.getBytes(StandardCharsets.UTF_8)));
		return hash.finish();
	}

	@Override protected ByteBuffer getHash() {
		var buffer = ByteBuffer.allocate(28);
		buffer.asIntBuffer().put(H, 0, 7);
		return buffer;
	}
}
