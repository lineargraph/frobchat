package moe.nea.frobmatrix.crypto.test.ecc;

import moe.nea.frobmatrix.crypto.ecc.Curve25519;
import moe.nea.frobmatrix.crypto.ecc.ECDHSecretKey;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.hamcrest.MatcherAssert.assertThat;

public class ECDHSecretKeyTest {
	@Test
	void testCurve25519() {
		var curve = Curve25519.INSTANCE;
		var aliceSecret = new ECDHSecretKey<>(curve, BigInteger.valueOf(4));
		var bobSecret = new ECDHSecretKey<>(curve, BigInteger.valueOf(67));
		var aliceSharedSecret = aliceSecret.deriveSharedKey(bobSecret);
		var bobSharedSecret = bobSecret.deriveSharedKey(aliceSecret);
		assertThat(
			aliceSharedSecret,
			Matchers.equalTo(bobSharedSecret)
		);
	}
}
