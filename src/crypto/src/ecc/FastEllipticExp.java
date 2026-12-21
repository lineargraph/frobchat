package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public interface FastEllipticExp extends EllipticCurve {
	EllipticCurve.ProjectivePoint multiplyProjective(BigInteger multiplier, EllipticCurve.ProjectivePoint point);
}
