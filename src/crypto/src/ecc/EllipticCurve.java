package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

/// Represents an elliptic curve of the form $E : By^2 = x^3 + A x^2 + x$ on a field $F_p$.
public interface EllipticCurve {
	BigInteger p();

	BigInteger A();

	BigInteger B();

	boolean isOnCurve(GenericAffinePoint p);

	default GenericAffinePoint inverse(GenericAffinePoint p) {
		return switch (p) {
			case AffinePointAtInfinity inf -> inf;
			case AffinePoint(BigInteger x, BigInteger y) -> EllipticCurve.affinePoint(x, y.negate());
		};
	}

	static AffinePoint affinePoint(long x, long y) {
		return affinePoint(BigInteger.valueOf(x), BigInteger.valueOf(y));
	}

	static AffinePoint affinePoint(BigInteger x, BigInteger y) {
		return new AffinePoint(x, y);
	}

	static GenericAffinePoint affinePointAtInf() {
		return new AffinePointAtInfinity();
	}

	static ProjectivePoint projectivePoint(BigInteger x) {
		return new ProjectivePoint(x, BigInteger.ONE);
	}

	static ProjectivePoint projectivePointAtInf() {
		return new ProjectivePoint(BigInteger.ONE, BigInteger.ZERO);
	}

	sealed interface Point {
		ProjectivePoint asProjective();
	}

	sealed interface GenericAffinePoint extends Point {
	}

	record AffinePoint(BigInteger x, BigInteger y) implements GenericAffinePoint {
		@Override public ProjectivePoint asProjective() {
			return projectivePoint(x);
		}
	}

	record AffinePointAtInfinity() implements GenericAffinePoint {
		@Override public ProjectivePoint asProjective() {
			return projectivePointAtInf();
		}
	}

	/// Represents a point on a curve with `(X:Z)`, where `x = X/Z`, if `z != 0`. This loses information about a point, since we can no longer distinguish between `(x, y)` and `(x, -y)`.
	record ProjectivePoint(BigInteger X, BigInteger Z) implements Point {
		@Override public ProjectivePoint asProjective() {
			return this;
		}
	}
}
