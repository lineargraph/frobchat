package moe.nea.frobmatrix.crypto.sha.test;

import moe.nea.frobmatrix.crypto.sha.Sha224;
import moe.nea.frobmatrix.crypto.util.FrobArrays;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;

public class Sha224Test {
	@Test void testMeow() {
		assertThat(
			Sha224.hash("meow"),
			Matchers.equalTo(FrobArrays.byteVector("e28f8ee4dd8618b890df366b85a2d45d2506dd842e95272b9a598998"))
		);
	}
}
