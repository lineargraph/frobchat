package moe.nea.frobmatrix.crypto.ecc;

public interface BasedEllipticCurve extends EllipticCurve {
	MontgomeryCurve.ProjectivePoint G();
}
