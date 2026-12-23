package moe.nea.frobmatrix.crypto.sha.test;

import moe.nea.frobmatrix.crypto.util.FrobArrays;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;

import moe.nea.frobmatrix.crypto.sha.Sha1Util;

import java.nio.ByteBuffer;

public class Sha1UtilTest {
	@Test
	void testEmpty() {
		assertThat(
			Sha1Util.hash(ByteBuffer.allocate(0)).array(),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("da39a3ee5e6b4b0d3255bfef95601890afd80709")).array())
		);
	}

	@Test
	void testString() {
		assertThat(
			Sha1Util.hash("The quick brown fox jumps over the lazy cog").array(),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("de9f2c7fd25e1b3afad3e85a0bd17d9b100db4b3")).array())
		);
		assertThat(
			Sha1Util.hash("The quick brown fox jumps over the lazy dog").array(),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("2fd4e1c67a2d28fced849ee1bb76e7391b93eb12")).array())
		);
	}

	@Test
	void test62Chars() {
		assertThat(
			Sha1Util.hash("012345678901234567890123456789012345678901234567890123456789012"),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("984b0f2f6d78c24020f5a79d409f67ab99302891")))
		);
	}

	@Test
	void test63Chars() {
		assertThat(
			Sha1Util.hash("0123456789012345678901234567890123456789012345678901234567890123"),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("cf0800f7644ace3cb4c3fa33388d3ba0ea3c8b6e")))
		);
	}

	@Test
	void test64Chars() {
		assertThat(
			Sha1Util.hash("01234567890123456789012345678901234567890123456789012345678901234"),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("92de3a8444fe6d15268f0ba810aa43bc8b3a4ffe")))
		);
	}

	@Test
	void test511Chars() {
		assertThat(
			Sha1Util.hash(ByteBuffer.allocate(511)),
			Matchers.equalTo(ByteBuffer.wrap(FrobArrays.fromHexString("7fe50a4d03657c96c699ad893c375377891bb78f")))
		);
	}
}
