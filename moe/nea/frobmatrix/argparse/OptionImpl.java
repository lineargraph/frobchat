package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

public class OptionImpl<T> implements Option<T>, Option.Builder<T> {
	private final ArgumentParser<T> argumentParser;
	private @Nullable String description;
	private T defaultValue;

	public OptionImpl(
		ArgumentParser<T> argumentParser
	) {
		this.argumentParser = argumentParser;
	}

	@Override public @Nullable T createDefault() {
		if (defaultValue != null)
			return defaultValue;
		return Option.super.createDefault();
	}

	@Override public @Nullable String description() {
		return description;
	}

	@Override public ArgumentParser<T> parser() {
		return argumentParser;
	}

	@Override public Builder<T> withDescription(String description) {
		this.description = description;
		return this;
	}

	@Override public Builder<T> withDefault(T defaultValue) {
		this.defaultValue = defaultValue;
		return this;
	}
}
