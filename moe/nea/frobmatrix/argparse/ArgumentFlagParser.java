package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

public non-sealed interface ArgumentFlagParser<T> extends ArgumentParser<T> {
	T update(@Nullable T existingValue);
}
