package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public class ECDHSecretKey<Curve extends FastEllipticExp & BasedEllipticCurve> extends ECDHPublicKey<Curve> {
	private final BigInteger secret;

	public BigInteger secret() {
		return secret;
	}

	public static BigInteger projectX0(EllipticCurve curve, EllipticCurve.ProjectivePoint q) {
		var f = FiniteFieldHelper.of(curve.p());
		return f.mul(q.X(), (q.Z().modPow(f.sub(curve.p(), BigInteger.TWO), curve.p())));
	}

	public BigInteger deriveSharedKey(ECDHPublicKey<Curve> publicKey) {
		return projectX0(curve(),
			curve().multiplyProjective(
				secret(),
				new MontgomeryCurve.ProjectivePoint(publicKey.publicKey(), BigInteger.ONE)));
	}

	public ECDHSecretKey(Curve curve, BigInteger secret) {
		super(curve, projectX0(curve, curve.multiplyProjective(secret, curve.G())));
		assert secret.mod(curve.p()).equals(secret);
		this.secret = secret;
	}
}
