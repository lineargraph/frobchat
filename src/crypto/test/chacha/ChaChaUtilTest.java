package moe.nea.frobmatrix.crypto.test.chacha;

import moe.nea.frobchat.crypto.chacha.ChaChaUtil;
import moe.nea.frobmatrix.crypto.util.FrobArrays;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

import static org.hamcrest.MatcherAssert.assertThat;

public class ChaChaUtilTest {

	static int[] sampleState() {
		return new int[]{
			0x879531e0, 0xc5ecf37d, 0x516461b1, 0xc9a62f8a,
			0x44c20ef3, 0x3390af7f, 0xd9fc690b, 0x2a5f714c,
			0x53372767, 0xb00a5631, 0x974c541a, 0x359e9963,
			0x5c971061, 0x3d631689, 0x2098d9d6, 0x91dbd320,
		};
	}



	/// 2.3.2.  Test Vector for the ChaCha20 Block Function
	@Test void chaChaTestBlockPrepare() {
		var key = ByteBuffer.wrap(FrobArrays.fromHexString("000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f"));
		var nonce = ByteBuffer.wrap(FrobArrays.fromHexString("000000090000004a00000000"));
		int blockCounter = 1;
		var buffer = ByteBuffer.allocate(64);
		ChaChaUtil.prepareState(
			buffer.asIntBuffer(), key, blockCounter, nonce
		);
		assertThat(
			buffer.array(),
			Matchers.equalTo(FrobArrays.fromHexString(
				"617078653320646e79622d326b206574" +
					"03020100070605040b0a09080f0e0d0c" +
					"13121110171615141b1a19181f1e1d1c" +
					"00000001090000004a00000000000000"))
		);

	}
	/// 2.3.2.  Test Vector for the ChaCha20 Block Function
	@Test void chaChaTestBlock() {
		var key = ByteBuffer.wrap(FrobArrays.fromHexString("000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f"));
		var nonce = ByteBuffer.wrap(FrobArrays.fromHexString("000000090000004a00000000"));
		int blockCounter = 1;
		var buffer = ByteBuffer.allocate(64);
		ChaChaUtil.chaChaBlock(
			buffer.asIntBuffer(), key, blockCounter, nonce
		);
		assertThat(
			buffer.array(),
			Matchers.equalTo(FrobArrays.fromHexString(
				"e4e7f11015593bd11fdd0f50c47120a3" +
					"c7f4d1c70368c0339aaa22044e6cd4c3" +
					"466482d209aa9f0705d7c214a2028bd9" +
					"d19c12b5b94e16dee883d0cb4e3c50a2"))
		);
	}

	/// 2.2.1.  Test Vector for the Quarter Round on the ChaCha State
	@Test void chaChaTestStateQuarterRound() {
		int[] state = sampleState();
		ChaChaUtil.quarterRound(IntBuffer.wrap(state), 2, 7, 8, 13);
		assertThat(
			state,
			Matchers.equalTo(new int[]{
				0x879531e0, 0xc5ecf37d, 0xbdb886dc, 0xc9a62f8a,
				0x44c20ef3, 0x3390af7f, 0xd9fc690b, 0xcfacafd2,
				0xe46bea80, 0xb00a5631, 0x974c541a, 0x359e9963,
				0x5c971061, 0xccc07c79, 0x2098d9d6, 0x91dbd320,
			})
		);
	}

	/// 2.1.1.  Test Vector for the ChaCha Quarter Round
	@Test void chaChaTestVectorQuarterRound() {
		int[] testVec = {0x11111111, 0x01020304, 0x9b8d6f43, 0x01234567};
		ChaChaUtil.quarterRound(testVec);
		assertThat(
			testVec,
			Matchers.equalTo(new int[]{
				0xea2a92f4, 0xcb1cf8ce, 0x4581472e, 0x5881c4bb
			})
		);
	}
}
