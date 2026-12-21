package moe.nea.frobmatrix.crypto;

import moe.nea.frobmatrix.crypto.ecc.Curve25519;
import moe.nea.frobmatrix.crypto.ecc.EllipticCurve;
import moe.nea.frobmatrix.crypto.ecc.MontgomeryCurve;

import java.math.BigInteger;

public class FrobCrypto {
	static void main() {
		System.out.println("Nha!");
		var testCurve = new MontgomeryCurve() {
			@Override public BigInteger p() {
				return BigInteger.valueOf(83);
			}

			@Override public BigInteger A() {
				return BigInteger.valueOf(10);
			}

			@Override public BigInteger B() {
				return BigInteger.ONE;
			}
		};
		var testPointQ = EllipticCurve.affinePoint(BigInteger.valueOf(3), BigInteger.valueOf(28));
		System.out.println("IsOnCurve(Q): " + testCurve.isOnCurve(testPointQ));
		var testPointQ2 = testCurve.add(testPointQ, testPointQ);
		System.out.println("Q2: " + testPointQ2);
		System.out.println("IsOnCurve(Q2): " + testCurve.isOnCurve(testPointQ2));
		System.out.println("Proj(Q): " + testPointQ.asProjective());
		System.out.println("Proj(Q2): " + testCurve.normalizeProjective(testPointQ2.asProjective()));
		System.out.println("Proj(Q)2: " + testCurve.normalizeProjective(testCurve.doubleProjective(testPointQ.asProjective())));
		var proj2 = testCurve.doubleProjective(testPointQ.asProjective());
		var proj22 = testCurve.doubleProjective(proj2);
		System.out.println("Proj(Q)22: " + testCurve.normalizeProjective(proj22));
		var proj3 = testCurve.addProjective(proj2, testPointQ.asProjective(), testPointQ.asProjective());
		System.out.println("Proj(Q)3: " + proj3);
		var proj4 = testCurve.addProjective(proj3, testPointQ.asProjective(), proj2);
		System.out.println("Proj(Q)4: " + testCurve.normalizeProjective(proj4));
		System.out.println("Proj(Q)4D: " + testCurve.normalizeProjective(testCurve.multiplyProjective(new BigInteger("4"), testPointQ.asProjective())));

		var curve25519 = Curve25519.INSTANCE;
		var s = new BigInteger("4");
		var sQ = curve25519.multiplyProjective(s, curve25519.G());
		var x0sQ = curve25519.projectX0(sQ);
		var t = new BigInteger("5");
		var tQ = curve25519.multiplyProjective(t, curve25519.G());
		var x0tQ = curve25519.projectX0(tQ);
		var x0stQ = curve25519.projectX0(curve25519.multiplyProjective(s, new MontgomeryCurve.ProjectivePoint(x0tQ, BigInteger.ONE)));
		var x0tsQ = curve25519.projectX0(curve25519.multiplyProjective(t, new MontgomeryCurve.ProjectivePoint(x0sQ, BigInteger.ONE)));
		System.out.println(x0stQ);
		System.out.println(x0tsQ);
	}
}
