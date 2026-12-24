package moe.nea.frobmatrix.crypto.sha;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/// OID: iso(1) identified-organization(3) oiw(14) secsig(3) algorithms(2) 26
public class Sha1 extends ShaLike {
	private int
		h0 = 0x67452301,
		h1 = 0xEFCDAB89,
		h2 = 0x98BADCFE,
		h3 = 0x10325476,
		h4 = 0xC3D2E1F0;

	public static ByteBuffer hash(ByteBuffer buffer) {
		var sha1 = new Sha1();
		sha1.update(buffer);
		return sha1.finish();
	}

	public static ByteBuffer hash(String text) {
		return hash(ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8)));
	}

	@Override protected int bufferSizeBytes() {
		return 16 * 4;
	}

	protected void updateBlock(ByteBuffer block) {
		assert block.remaining() == 16 * 4;
		int[] w = new int[80];
		block.order(ByteOrder.BIG_ENDIAN).asIntBuffer().get(w, 0, 16);
		for (int i = 16; i < 80; i++) {
			w[i] = Integer.rotateLeft(w[i - 3] ^ w[i - 8] ^ w[i - 14] ^ w[i - 16], 1);
		}

		int a = h0,
			b = h1,
			c = h2,
			d = h3,
			e = h4;

		for (int i = 0; i < 80; i++) {
			int f;
			int k;
			switch (i / 20) {
				case 0 -> {
					f = CH(b, c, d);
					k = 0x5A827999;
				}
				case 1 -> {
					f = b ^ c ^ d;
					k = 0x6ED9EBA1;
				}
				case 2 -> {
					f = (b & c) | (b & d) | (c & d);
					k = 0x8F1BBCDC;
				}
				case 3 -> {
					f = b ^ c ^ d;
					k = 0xCA62C1D6;
				}
				default -> throw new IllegalStateException("Fell off the deep end");
			}

			int temp = Integer.rotateLeft(a, 5) + f + e + k + w[i];
			e = d;
			d = c;
			c = Integer.rotateLeft(b, 30);
			b = a;
			a = temp;
		}

		h0 = h0 + a;
		h1 = h1 + b;
		h2 = h2 + c;
		h3 = h3 + d;
		h4 = h4 + e;
	}

	protected ByteBuffer getHash() {
		var buffer = ByteBuffer.allocate(20);
		buffer.putInt(h0).putInt(h1).putInt(h2).putInt(h3).putInt(h4);
		return buffer.flip();
	}
}
