package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class Options {
	public static ArgumentFlagParser<Boolean> flag() {
		return new ArgumentFlagParser<>() {
			@Override public Boolean update(@Nullable Boolean existingValue) {
				return true;
			}

			@Override public Class<Boolean> getArgumentType() {
				return Boolean.class;
			}

			@Override public @NonNull Boolean createDefault() {
				return false;
			}
		};
	}

	public static ArgumentValueParser<String> string() {
		return new ArgumentValueParser<>() {
			@Override public String fromString(String value) {
				return value;
			}

			@Override public Class<String> getArgumentType() {
				return String.class;
			}
		};
	}

	public static ArgumentValueParser<Integer> integer() {
		return new ArgumentValueParser<>() {
			@Override public Integer fromString(String value) {
				try {
					return Integer.parseInt(value);
				} catch (NumberFormatException e) {
					throw new ArgumentParsingException("should be a number", e);
				}
			}

			@Override public Class<Integer> getArgumentType() {
				return Integer.class;
			}
		};
	}
}
