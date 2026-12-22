package moe.nea.frobmatrix.argparse;

public non-sealed interface ArgumentValueParser<T> extends ArgumentParser<T> {
	T fromString(String value);
}
