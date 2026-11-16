package moe.nea.frobmatrix.event.types.message;

import moe.nea.frobmatrix.api.ResponseHelpers;
import moe.nea.frobmatrix.test.JsonMatchers;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;

class TextMessageTest {
	@Test
	void testUnspecifiedFormat() {
		var textMessage = new TextMessage();
		textMessage.setBody("Hello, World!");
		assertThat(
			ResponseHelpers.toJsonValue(textMessage),
			Matchers.allOf(
				JsonMatchers.hasProperty("/body", JsonMatchers.hasString(Matchers.equalTo("Hello, World!"))),
				JsonMatchers.hasProperty("/msgtype", JsonMatchers.hasString(Matchers.equalTo("m.text"))),
				JsonMatchers.hasProperty("/format", Matchers.not(JsonMatchers.nodeExists()))
			)
		);
	}
}
