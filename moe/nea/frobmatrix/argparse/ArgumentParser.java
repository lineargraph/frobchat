package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

public sealed interface ArgumentParser<T>
	permits ArgumentFlagParser, ArgumentValueParser {
	Class<T> getArgumentType();

	default @Nullable T createDefault() {
		return null;
	}
}
