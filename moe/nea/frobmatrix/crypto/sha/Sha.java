package moe.nea.frobmatrix.crypto.sha;

import moe.nea.frobmatrix.crypto.HashAlgorithm;

public class Sha {
	public static final HashAlgorithm SHA512 = Sha512::new;
	public static final HashAlgorithm SHA256 = Sha256::new;
	public static final HashAlgorithm SHA224 = Sha224::new;
	public static final HashAlgorithm SHA1 = Sha1::new;
}
