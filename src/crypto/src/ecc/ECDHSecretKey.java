package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public class ECDHSecretKey<Curve extends MontgomeryCurve & BasedEllipticCurve> extends ECDHPublicKey<Curve> {
	private final BigInteger secret;

	public BigInteger secret() {
		return secret;
	}

	public BigInteger deriveSharedKey(ECDHPublicKey<Curve> publicKey) {
		return curve().projectX0(
			curve().multiplyProjective(
				secret(),
				new MontgomeryCurve.ProjectivePoint(publicKey.publicKey(), BigInteger.ONE)));
	}

	public ECDHSecretKey(Curve curve, BigInteger secret) {
		super(curve, curve.projectX0(curve.multiplyProjective(secret, curve.G())));
		assert secret.mod(curve.p()).equals(secret);
		this.secret = secret;
	}
}
