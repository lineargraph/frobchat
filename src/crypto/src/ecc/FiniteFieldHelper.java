package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public abstract class FiniteFieldHelper {
	public abstract BigInteger p();

	public static FiniteFieldHelper of(BigInteger p) {
		return new FiniteFieldHelper() {
			@Override public BigInteger p() {
				return p;
			}
		};
	}

	public BigInteger pow(BigInteger base, long exp) {
		return base.modPow(BigInteger.valueOf(exp), p());
	}

	public boolean eq(BigInteger lhs, BigInteger rhs) {
		return lhs.mod(p()).equals(rhs.mod(p()));
	}

	public BigInteger sub(BigInteger a, BigInteger b) {
		return a.subtract(b).mod(p());
	}

	public BigInteger add(BigInteger a, BigInteger b) {
		return a.add(b).mod(p());
	}

	public BigInteger add(BigInteger a, BigInteger b, BigInteger c) {
		return a.add(b).add(c).mod(p());
	}

	public BigInteger mul(BigInteger a, BigInteger b) {
		return a.multiply(b).mod(p());
	}

	public BigInteger div(BigInteger num, BigInteger denom) {
		return mul(num, denom.modInverse(p()));
	}
}
