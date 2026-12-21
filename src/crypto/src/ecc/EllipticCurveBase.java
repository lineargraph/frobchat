package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;
import java.util.Optional;

public abstract class EllipticCurveBase
	extends FiniteFieldHelper
	implements EllipticCurve {
	@Override public boolean isOnCurve(GenericAffinePoint p) {
		if (!(p instanceof AffinePoint(BigInteger x, BigInteger y))) return true;
		return eq(
			mul(B(), pow(y, 2)),
			add(pow(x, 3), add(mul(A(), pow(x, 2)), x))
		);
	}

	public Optional<BigInteger> normalizeProjective(ProjectivePoint point) {
		if (eq(point.Z(), BigInteger.ZERO)) return Optional.empty();
		return Optional.of(div(point.X(), point.Z()));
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
}
