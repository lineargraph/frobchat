package moe.nea.frobmatrix.crypto.test.ecc;

import moe.nea.frobmatrix.crypto.ecc.Curve25519;
import moe.nea.frobmatrix.crypto.ecc.ECDHSecretKey;
import moe.nea.frobmatrix.crypto.util.FrobArrays;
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


	@Test void RFC7748IterTest() {
		var curve = Curve25519.INSTANCE;
		var inputScalar = FrobArrays.fromHexString("0900000000000000000000000000000000000000000000000000000000000000");
		var oneIter = curve.decodeSecretLE(inputScalar).deriveSharedKey(curve.decodePublicLE(FrobArrays.fromHexString("0900000000000000000000000000000000000000000000000000000000000000")));
		assertThat(
			oneIter,
			Matchers.equalTo(FrobArrays.integerLEFromHexString("422c8e7a6227d7bca1350b3e2bb7279f7897b87bb6854b783c60e80311ae3079"))
		);
		// TODO: unsure how to iterate this
	}

	@Test
	void RFC7748TestVectors() {
		var curve = Curve25519.INSTANCE;
		var inputScalar = FrobArrays.fromHexString("a546e36bf0527c9d3b16154b82465edd62144c0ac1fc5a18506a2244ba449ac4");
		assert inputScalar.length == 32;
		var secret = curve.decodeSecretLE(inputScalar);
		assertThat(
			secret.secret(),
			Matchers.equalTo(new BigInteger("31029842492115040904895560451863089656472772604678260265531221036453811406496"))
		);
		var inputUCoordinate = FrobArrays.fromHexString("e6db6867583030db3594c1a424b15f7c726624ec26b3353b10a903a6d0ab1c4c");
		var publicKey = curve.decodePublicLE(inputUCoordinate);
		assertThat(
			publicKey.publicKey(),
			Matchers.equalTo(new BigInteger("34426434033919594451155107781188821651316167215306631574996226621102155684838"))
		);
		var derivedKey = secret.deriveSharedKey(publicKey);
		assertThat(
			derivedKey,
			Matchers.equalTo(FrobArrays.integerLEFromHexString("c3da55379de9c6908e94ea4df28d084f32eccf03491c71f754b4075577a28552"))
		);
	}

	@Test
	void RFC7748TestVectors2() {
		var curve = Curve25519.INSTANCE;
		var inputScalar = FrobArrays.fromHexString("4b66e9d4d1b4673c5ad22691957d6af5c11b6421e0ea01d42ca4169e7918ba0d");
		assert inputScalar.length == 32;
		var secret = curve.decodeSecretLE(inputScalar);
		assertThat(
			secret.secret(),
			Matchers.equalTo(new BigInteger("35156891815674817266734212754503633747128614016119564763269015315466259359304"))
		);
		var inputUCoordinate = FrobArrays.fromHexString("e5210f12786811d3f4b7959d0538ae2c31dbe7106fc03c3efc4cd549c715a493");
		var publicKey = curve.decodePublicLE(inputUCoordinate);
		assertThat(
			publicKey.publicKey(),
			Matchers.equalTo(new BigInteger("8883857351183929894090759386610649319417338800022198945255395922347792736741"))
		);
		var derivedKey = secret.deriveSharedKey(publicKey);
		assertThat(
			derivedKey,
			Matchers.equalTo(FrobArrays.integerLEFromHexString("95cbde9476e8907d7aade45cb4b873f88b595a68799fa152e6f8f7647aac7957"))
		);
	}
}
