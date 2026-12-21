package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

/// Represents an elliptic curve of the form $E : By^2 = x^3 + A x^2 + x$ on a field $F_p$.
public abstract class MontgomeryCurve extends EllipticCurveBase implements FastEllipticExp {
	public static final BigInteger FOUR = BigInteger.valueOf(4);
	private final BigInteger APLUS2OVERFOUR = div(add(A(), BigInteger.TWO), FOUR);

	public MontgomeryCurve() {
		assert !sub(pow(A(), 2), mul(FOUR, B())).equals(BigInteger.ZERO);
		assert !A().equals(BigInteger.TWO);
		assert !A().add(BigInteger.TWO).mod(p()).equals(BigInteger.ZERO);
	}

	@Override public ProjectivePoint multiplyProjective(BigInteger multiplier, ProjectivePoint P) {
		var R0 = EllipticCurve.projectivePointAtInf();
		var R1 = P;
		for (int i = multiplier.bitLength(); --i >= 0; ) {
			var bit = multiplier.testBit(i);
			if (bit) {
				var temp = R0;
				R0 = R1;
				R1 = temp;
			}
			var A = add(R0.X(), R0.Z());
			var B = sub(R0.X(), R0.Z());
			var C = add(R1.X(), R1.Z());
			var D = sub(R1.X(), R1.Z());

			var U = mul(B, C);
			var V = mul(A, D);

			R1 = new ProjectivePoint(
				mul(P.Z(), pow(add(U, V), 2)),
				mul(P.X(), pow(sub(U, V), 2)));

			var S = pow(A, 2);
			var T = pow(B, 2);
			var E = sub(S, T);
			R0 = new ProjectivePoint(
				mul(S, T),
				mul(E, add(T, mul(APLUS2OVERFOUR, E)))
			);

			if (bit) {
				var temp = R0;
				R0 = R1;
				R1 = temp;
			}
		}
		return R0;
	}

	public ProjectivePoint doubleProjective(ProjectivePoint p) {
		var X = p.X();
		var Z = p.Z();
		var S = pow(add(X, Z), 2);
		var T = pow(sub(X, Z), 2);
		var E = sub(S, T);
		var X2P = mul(S, T);
		var Z2P = mul(E, add(T, mul(APLUS2OVERFOUR, E)));
		return new ProjectivePoint(X2P, Z2P);
	}

	public ProjectivePoint addProjective(ProjectivePoint P, ProjectivePoint Q, ProjectivePoint PmQ) {
		var X1 = P.X();
		var Z1 = P.Z();
		var X2 = Q.X();
		var Z2 = Q.Z();
		var X0 = PmQ.X();
		var Z0 = PmQ.Z();

		var U = mul(sub(X1, Z1), add(X2, Z2));
		var V = mul(add(X1, Z1), sub(X2, Z2));
		return new ProjectivePoint(
			mul(Z0, pow(add(U, V), 2)),
			mul(X0, pow(sub(U, V), 2))
		);
	}
}
