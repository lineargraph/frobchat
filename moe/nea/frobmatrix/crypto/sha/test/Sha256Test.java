package moe.nea.frobmatrix.crypto.sha.test;

import moe.nea.frobmatrix.crypto.util.FrobArrays;
import moe.nea.frobmatrix.crypto.sha.Sha256;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;

public class Sha256Test {
	@Test void testSha256() {
		assertThat(
			Sha256.hash("abcde").array(),
			Matchers.equalTo(FrobArrays.byteVector("36bbe50ed96841d10443bcb670d6554f0a34b761be67ec9c4a8ad2c0c44ca42c").array())
		);
		assertThat(
			Sha256.hash("meow").array(),
			Matchers.equalTo(FrobArrays.byteVector("404cdd7bc109c432f8cc2443b45bcfe95980f5107215c645236e577929ac3e52").array())
		);
	}
}
