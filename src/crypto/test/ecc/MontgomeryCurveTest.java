package moe.nea.frobmatrix.crypto.test.ecc;

import moe.nea.frobmatrix.crypto.ecc.EllipticCurve;
import moe.nea.frobmatrix.crypto.ecc.MontgomeryCurve;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.hamcrest.MatcherAssert.assertThat;

class MontgomeryCurveTest {
	MontgomeryCurve smallCurve = new MontgomeryCurve() {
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

	@Test
	void testSmallCurve() {
		var testPointQ = EllipticCurve.affinePoint(3, 28);
		assertThat(
			testPointQ,
			CurveMatchers.isOnCurve(smallCurve)
		);
		var testPointQ2 = smallCurve.add(testPointQ, testPointQ);
		assertThat(
			testPointQ2,
			Matchers.allOf(
				CurveMatchers.isOnCurve(smallCurve),
				Matchers.equalTo(EllipticCurve.affinePoint(61, 35))
			)
		);
		assertThat(
			smallCurve.add(testPointQ2, EllipticCurve.affinePointAtInf()),
			Matchers.allOf(
				CurveMatchers.isOnCurve(smallCurve),
				Matchers.equalTo(testPointQ2)
			)
		);
		assertThat(
			smallCurve.add(testPointQ2, smallCurve.inverse(testPointQ2)),
			Matchers.equalTo(EllipticCurve.affinePointAtInf())
		);
		assertThat(
			smallCurve.add(smallCurve.add(testPointQ, testPointQ2), smallCurve.inverse(testPointQ2)),
			Matchers.equalTo(testPointQ)
		);
	}

	@Test
	void testProjSmallCurve() {
		var testPointQ = EllipticCurve.affinePoint(3, 28);
		var projQ = testPointQ.asProjective();
		var proj2 = smallCurve.doubleProjective(projQ);
		assertThat(
			proj2,
			CurveMatchers.isSamePoint(smallCurve, smallCurve.add(testPointQ, testPointQ))
		);
		var proj3 = smallCurve.addProjective(proj2, projQ, projQ);
		assertThat(
			smallCurve.addProjective(proj3, projQ, proj2),
			CurveMatchers.isSamePoint(
				smallCurve,
				smallCurve.doubleProjective(smallCurve.doubleProjective(projQ))
			)
		);
		assertThat(
			smallCurve.multiplyProjective(BigInteger.ONE, projQ),
			CurveMatchers.isSamePoint(
				smallCurve,
				projQ
			)
		);
		assertThat(
			smallCurve.multiplyProjective(BigInteger.valueOf(3), projQ),
			CurveMatchers.isSamePoint(
				smallCurve,
				proj3
			)
		);
		assertThat(
			smallCurve.multiplyProjective(BigInteger.ZERO, projQ),
			CurveMatchers.isSamePoint(
				smallCurve,
				EllipticCurve.affinePointAtInf()
			)
		);
		assertThat(
			smallCurve.multiplyProjective(BigInteger.valueOf(4), projQ),
			CurveMatchers.isSamePoint(
				smallCurve,
				smallCurve.doubleProjective(smallCurve.doubleProjective(projQ))
			)
		);
	}
}
