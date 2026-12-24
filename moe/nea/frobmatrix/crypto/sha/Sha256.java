package moe.nea.frobmatrix.crypto.sha;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class Sha256 extends Sha2Like {
	protected final int[] H = new int[8];
	@Override protected int bufferSizeBytes() {
		return 64;
	}


	public Sha256() {
		H[0] = 0x6a09e667;
		H[1] = 0xbb67ae85;
		H[2] = 0x3c6ef372;
		H[3] = 0xa54ff53a;
		H[4] = 0x510e527f;
		H[5] = 0x9b05688c;
		H[6] = 0x1f83d9ab;
		H[7] = 0x5be0cd19;
	}

	public static ByteBuffer hash(String strings) {
		var hash = new Sha256();
		hash.update(ByteBuffer.wrap(strings.getBytes(StandardCharsets.UTF_8)));
		return hash.finish();
	}

	@Override protected void updateBlock(ByteBuffer block) {
		assert block.remaining() == 16 * 4;
		int[] W = new int[64];
		block.asIntBuffer().get(W, 0, 16);
		for (int i = 16; i < 64; i++) {
			W[i] = SSIG1(W[i - 2]) + W[i - 7] + SSIG0(W[i - 15]) + W[i - 16];
		}
		int a = H[0],
			b = H[1],
			c = H[2],
			d = H[3],
			e = H[4],
			f = H[5],
			g = H[6],
			h = H[7];
		for (int i = 0; i < 64; i++) {
			var t1 = h + BSIG1(e) + CH(e, f, g) + K[i] + W[i];
			var t2 = BSIG0(a) + MAJ(a, b, c);
			h = g;
			g = f;
			f = e;
			e = d + t1;
			d = c;
			c = b;
			b = a;
			a = t1 + t2;
		}
		H[0] += a;
		H[1] += b;
		H[2] += c;
		H[3] += d;
		H[4] += e;
		H[5] += f;
		H[6] += g;
		H[7] += h;
	}

	@Override protected ByteBuffer getHash() {
		var buffer = ByteBuffer.allocate(32);
		buffer.asIntBuffer().put(H, 0, 8);
		return buffer;
	}
}
