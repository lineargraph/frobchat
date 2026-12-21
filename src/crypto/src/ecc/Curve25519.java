package moe.nea.frobmatrix.crypto.ecc;

import moe.nea.frobmatrix.crypto.util.FrobArrays;

import java.math.BigInteger;
import java.util.random.RandomGenerator;

public class Curve25519 extends MontgomeryCurve implements BasedEllipticCurve {
	public static final BigInteger
		p = BigInteger.TWO.pow(255).subtract(BigInteger.valueOf(19)),
		A = BigInteger.valueOf(486662),
		B = BigInteger.ONE,
		G = BigInteger.valueOf(9);
	public static final Curve25519 INSTANCE = new Curve25519();

	public ProjectivePoint G() {
		return new ProjectivePoint(G, BigInteger.ONE);
	}

	@Override public BigInteger p() {
		return p;
	}

	@Override public BigInteger A() {
		return A;
	}

	@Override public BigInteger B() {
		return B;
	}

	public ECDHSecretKey<Curve25519> generateSecret(RandomGenerator random) {
		byte[] bytes = new byte[32];
		random.nextBytes(bytes);
		return decodeSecretLE(bytes);
	}

	public ECDHSecretKey<Curve25519> decodeSecretLE(byte[] bytes) {
		assert bytes.length == 32;
		bytes[0] &= (byte) 0b11111000;
		bytes[31] &= 0b01111111;
		bytes[31] |= 0b01000000;
		return new ECDHSecretKey<>(this, FrobArrays.toBigIntegerLE(bytes));
	}

	public ECDHPublicKey<Curve25519> decodePublicLE(byte[] bytes) {
		bytes[31] &= 0x7f;
		return new ECDHPublicKey<>(this, FrobArrays.toBigIntegerLE(bytes));
	}
}
