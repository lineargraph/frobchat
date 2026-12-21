package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;
import java.util.Optional;

/// Represents an elliptic curve of the form $E : By^2 = x^3 + A x^2 + x$ on a field $F_p$.
public abstract class MontgomeryCurve extends FiniteFieldHelper implements EllipticCurve {

	public MontgomeryCurve() {
		assert !bASquaredMinus4().equals(BigInteger.ZERO);
		assert !A().equals(BigInteger.TWO);
		assert !A().add(BigInteger.TWO).mod(p()).equals(BigInteger.ZERO);
//		assert B().equals(BigInteger.ONE) : "I am bad, and do not know how to do other curves";
	}

	public boolean isOnCurve(GenericAffinePoint p) {
		if (!(p instanceof AffinePoint(BigInteger x, BigInteger y))) return true;
		return eq(
			mul(B(), pow(y, 2)),
			add(pow(x, 3), add(mul(A(), pow(x, 2)), x))
		);
	}

	private BigInteger bASquaredMinus4() {
		return A().modPow(BigInteger.TWO, p()).subtract(BigInteger.valueOf(4)).multiply(B()).mod(p());
	}

	public BigInteger projectX0(ProjectivePoint q) {
		return mul(q.X(), (q.Z().modPow(sub(p(), BigInteger.TWO), p())));
	}

	public abstract BigInteger A();

	public abstract BigInteger B();

	public GenericAffinePoint inverse(GenericAffinePoint p) {
		return switch (p) {
			case AffinePointAtInfinity inf -> inf;
			case AffinePoint(BigInteger x, BigInteger y) -> EllipticCurve.affinePoint(x, y.negate());
		};
	}

	public static final BigInteger FOUR = BigInteger.valueOf(4);
	private final BigInteger FOUR_B = mul(FOUR, B());
	private final BigInteger APLUS2OVERFOUR = div(add(A(), BigInteger.TWO), FOUR);

	public ProjectivePoint multiplyProjective(BigInteger multiplier, ProjectivePoint P) {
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

	public GenericAffinePoint add(GenericAffinePoint p0, GenericAffinePoint q0) {
		if (!(p0 instanceof AffinePoint(BigInteger x1, BigInteger y1))) return q0;
		if (!(q0 instanceof AffinePoint(BigInteger x2, BigInteger y2))) return p0;
		if (eq(y1, BigInteger.ZERO) && eq(x1, BigInteger.ZERO)) return EllipticCurve.affinePointAtInf();
		BigInteger slope;
		if (eq(x1, x2)) {
			if (eq(y1, y2)) {
				// pY = qY != 0
				slope = div(
					add(
						mul(
							BigInteger.valueOf(3),
							pow(x1, 2)),
						mul(
							BigInteger.TWO,
							mul(A(), x1)),
						BigInteger.ONE),
					mul(BigInteger.TWO,
						mul(B(), y1))
				);
			} else {
				return EllipticCurve.affinePointAtInf();
			}
		} else {
			// pX != pY
			slope = div(
				sub(y2, y1),
				sub(x2, x1));
		}
		var bSlopeSq = mul(B(), pow(slope, 2));
		BigInteger x3 = sub(sub(sub(bSlopeSq, A()), x1), x2);
		BigInteger y3 = sub(mul(sub(add(add(mul(x1, BigInteger.TWO), x2), A()), bSlopeSq), slope), y1);
		return EllipticCurve.affinePoint(x3, y3);
	}


	public Optional<BigInteger> normalizeProjective(ProjectivePoint point) {
		if (eq(point.Z(), BigInteger.ZERO)) return Optional.empty();
		return Optional.of(div(point.X(), point.Z()));
	}
}
