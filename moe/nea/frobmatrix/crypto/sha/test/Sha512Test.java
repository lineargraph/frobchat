package moe.nea.frobmatrix.crypto.sha.test;

import moe.nea.frobmatrix.crypto.util.FrobArrays;
import moe.nea.frobmatrix.crypto.sha.Sha;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;

public class Sha512Test {
	@Test void testSha412() {
		assertThat(
			Sha.SHA512.hash("meow"),
			Matchers.equalTo(FrobArrays.byteVector("e88348269bad036160f0d9558b7c5de68163b50e1a6ce46e85ee64692eba074529a4a2b48db4d5c36496e845001e13e6d07c585eacd564defcbf719ec9033e17"))
		);
	}

	@Test void test512Empty() {
		assertThat(
			Sha.SHA512.hash(""),
			Matchers.equalTo(FrobArrays.byteVector("cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e"))
		);
	}

}
