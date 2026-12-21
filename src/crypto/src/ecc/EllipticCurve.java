package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

/// Represents an elliptic curve of the form $E : By^2 = x^3 + A x^2 + x$ on a field $F_p$.
public interface EllipticCurve {
	BigInteger p();

	BigInteger A();

	BigInteger B();
}
