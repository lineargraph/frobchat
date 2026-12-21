package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public class ECDHPublicKey<Curve extends MontgomeryCurve & BasedEllipticCurve> {
	private final Curve curve;
	private final BigInteger publicKey;

	public Curve curve() {
		return curve;
	}

	public BigInteger publicKey() {
		return publicKey;
	}

	public ECDHPublicKey(Curve curve, BigInteger publicKey) {
		assert publicKey.mod(curve.p()).equals(publicKey);
		this.curve = curve;
		this.publicKey = publicKey;
	}
}
