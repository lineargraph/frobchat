package moe.nea.frobmatrix.crypto.test.chacha;

import moe.nea.frobchat.crypto.chacha.ChaChaBlockGenerator;
import moe.nea.frobmatrix.crypto.util.FrobArrays;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.hamcrest.MatcherAssert.assertThat;

public class ChaChaBlockGeneratorTest {


	/// 2.3.2.  Test Vector for the ChaCha20 Block Function
	@Test void chaChaTestBlockPrepare() {
		var key = ByteBuffer.wrap(FrobArrays.fromHexString("000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f"));
		var nonce = ByteBuffer.wrap(FrobArrays.fromHexString("000000090000004a00000000"));
		var generator = new ChaChaBlockGenerator();
		generator.setBlockCounter(1);
		generator.setNonce(nonce);
		generator.setKey(key);
		assertThat(
			generator.getPreparedState(),
			Matchers.equalTo(IntBuffer.wrap(new int[]{
				0x61707865, 0x3320646e, 0x79622d32, 0x6b206574,
				0x03020100, 0x07060504, 0x0b0a0908, 0x0f0e0d0c,
				0x13121110, 0x17161514, 0x1b1a1918, 0x1f1e1d1c,
				0x00000001, 0x09000000, 0x4a000000, 0x00000000
			}))
		);

	}

	/// 2.3.2.  Test Vector for the ChaCha20 Block Function
	@Test void chaChaTestBlock() {
		var key = ByteBuffer.wrap(FrobArrays.fromHexString("000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f"));
		var nonce = ByteBuffer.wrap(FrobArrays.fromHexString("000000090000004a00000000"));
		var generator = new ChaChaBlockGenerator();
		generator.getBlock();
		generator.getPreparedState();
		generator.setBlockCounter(1);
		generator.setNonce(nonce);
		generator.setKey(key);
		assertThat(
			generator.getBlock(),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("10f1e7e4d13b5915500fdd1fa32071c4c7d1f4c733c068030422aa9ac3d46c4ed2826446079faa0914c2d705d98b02a2b5129cd1de164eb9cbd083e8a2503c4e")))
		);
	}
}
