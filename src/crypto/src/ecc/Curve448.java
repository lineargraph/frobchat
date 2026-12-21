package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public class Curve448 extends MontgomeryCurve implements BasedEllipticCurve {
	public static final BigInteger
		A = new BigInteger("156326"),
		p = BigInteger.TWO.pow(448).subtract(BigInteger.TWO.pow(224)).subtract(BigInteger.ONE),
		B = BigInteger.ONE;
	public static final ProjectivePoint
		G = EllipticCurve.projectivePoint(new BigInteger("5"));

	@Override public ProjectivePoint G() {
		return G;
	}

	@Override public BigInteger A() {
		return A;
	}

	@Override public BigInteger B() {
		return B;
	}

	@Override public BigInteger p() {
		return p;
	}
}
