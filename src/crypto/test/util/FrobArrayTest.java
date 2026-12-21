
package moe.nea.frobmatrix.crypto.test.util;

import moe.nea.frobmatrix.crypto.util.FrobArrays;
import org.hamcrest.Matchers;
import org.hamcrest.collection.ArrayMatching;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.hamcrest.MatcherAssert.assertThat;

public class FrobArrayTest {
	@Test
	void testDoubleReverseOdd() {
		byte[] bytes = new byte[]{1, 2, 3, 4, 5};
		byte[] old = bytes.clone();
		FrobArrays.reverse(bytes);
		FrobArrays.reverse(bytes);
		assertThat(
			bytes,
			Matchers.equalTo(old)
		);
	}

	@Test
	void testDoubleReverseEven() {
		byte[] bytes = new byte[]{1, 2, 3, 4};
		byte[] old = bytes.clone();
		FrobArrays.reverse(bytes);
		FrobArrays.reverse(bytes);
		assertThat(
			bytes,
			Matchers.equalTo(old)
		);
	}

	@Test
	void testHexStringParsing() {
		assertThat(
			FrobArrays.fromHexString("01020304"),
			Matchers.equalTo(new byte[]{1, 2, 3, 4})
		);
	}

	@Test
	void testLEIntParsing() {
		assertThat(
			FrobArrays.toBigIntegerLE(new byte[]{0x23, 0x10}),
			Matchers.equalTo(BigInteger.valueOf(0x1023))
		);
	}
}
