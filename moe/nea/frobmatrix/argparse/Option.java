package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

public interface Option<T> {
	default Class<T> getArgumentType() {
		return parser().getArgumentType();
	}

	default T cast(Object object) {
		return getArgumentType().cast(object);
	}

	@Nullable String description();

	default @Nullable T createDefault() {
		return parser().createDefault();
	}

	ArgumentParser<T> parser();

	interface Builder<T> {
		Builder<T> withDescription(String description);

		Builder<T> withDefault(T defaultValue);
	}
}
