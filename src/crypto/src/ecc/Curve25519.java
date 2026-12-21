package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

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

}
