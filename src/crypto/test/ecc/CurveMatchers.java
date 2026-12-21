package moe.nea.frobmatrix.crypto.test.ecc;

import moe.nea.frobmatrix.crypto.ecc.EllipticCurve;
import moe.nea.frobmatrix.crypto.ecc.MontgomeryCurve;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

public class CurveMatchers {
	public static Matcher<EllipticCurve.GenericAffinePoint> isOnCurve(MontgomeryCurve curve) {
		return new TypeSafeMatcher<>() {
			@Override protected boolean matchesSafely(EllipticCurve.GenericAffinePoint affinePoint) {
				return curve.isOnCurve(affinePoint);
			}

			@Override public void describeTo(Description description) {
				description.appendText("is on curve ").appendValue(curve);
			}
		};
	}

	public static Matcher<EllipticCurve.ProjectivePoint> isSamePoint(MontgomeryCurve curve, EllipticCurve.Point expectedPoint) {
		return new TypeSafeMatcher<>() {
			@Override protected boolean matchesSafely(EllipticCurve.ProjectivePoint point) {
				return curve.normalizeProjective(point).equals(curve.normalizeProjective(expectedPoint.asProjective()));
			}

			@Override public void describeTo(Description description) {
				description.appendText("is the same projective point as ").appendValue(expectedPoint);
			}
		};
	}
}
