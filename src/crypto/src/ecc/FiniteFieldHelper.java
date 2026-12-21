package moe.nea.frobmatrix.crypto.ecc;

import java.math.BigInteger;

public abstract class FiniteFieldHelper {
	public abstract BigInteger p();

	protected BigInteger pow(BigInteger base, long exp) {
		return base.modPow(BigInteger.valueOf(exp), p());
	}

	protected boolean eq(BigInteger lhs, BigInteger rhs) {
		return lhs.mod(p()).equals(rhs.mod(p()));
	}

	protected BigInteger sub(BigInteger a, BigInteger b) {
		return a.subtract(b).mod(p());
	}

	protected BigInteger add(BigInteger a, BigInteger b) {
		return a.add(b).mod(p());
	}

	protected BigInteger add(BigInteger a, BigInteger b, BigInteger c) {
		return a.add(b).add(c).mod(p());
	}

	protected BigInteger mul(BigInteger a, BigInteger b) {
		return a.multiply(b).mod(p());
	}

	protected BigInteger div(BigInteger num, BigInteger denom) {
		return mul(num, denom.modInverse(p()));
	}
}
