package moe.nea.frobmatrix.crypto.test.ecc;

import moe.nea.frobmatrix.crypto.ecc.MontgomeryCurve;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

public class CurveMatchers {
	public static Matcher<MontgomeryCurve.AffinePoint> isOnCurve(MontgomeryCurve curve) {
		return new TypeSafeMatcher<>() {
			@Override protected boolean matchesSafely(MontgomeryCurve.AffinePoint affinePoint) {
				return curve.isOnCurve(affinePoint);
			}

			@Override public void describeTo(Description description) {
				description.appendText("is on curve ").appendValue(curve);
			}
		};
	}

	public static Matcher<MontgomeryCurve.ProjectivePoint> isSamePoint(MontgomeryCurve curve, MontgomeryCurve.Point expectedPoint) {
		return new TypeSafeMatcher<>() {
			@Override protected boolean matchesSafely(MontgomeryCurve.ProjectivePoint point) {
				return curve.normalizeProjective(point).equals(curve.normalizeProjective(expectedPoint.asProjective()));
			}

			@Override public void describeTo(Description description) {
				description.appendText("is the same projective point as ").appendValue(expectedPoint);
			}
		};
	}
}
