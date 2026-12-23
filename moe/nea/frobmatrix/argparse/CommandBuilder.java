package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class CommandBuilder {
	private Command command = new Command(null);

	public CommandBuilder() {
	}

	public Command build() {
		return command;
	}

	public <T> Option<T> option(char ch, String name, ArgumentParser<T> argumentParser) {
		return option(ch, name, argumentParser, null);
	}

	public <T> Option<T> option(char ch, String name, ArgumentParser<T> argumentParser, @Nullable Consumer<Option.Builder<T>> init) {
		return shortOption(ch, longOption(name, argumentParser, init));
	}

	public <T> Option<T> longOption(String name, ArgumentParser<T> argumentParser) {
		return longOption(name, argumentParser, null);
	}

	public <T> Option<T> longOption(String name, ArgumentParser<T> argumentParser, @Nullable Consumer<Option.Builder<T>> init) {
		var option = new OptionImpl<>(argumentParser);
		if (init != null)
			init.accept(option);
		return command.addLongOption(name, option);
	}

	public <T> Option<T> longOption(String name, Option<T> option) {
		return command.addLongOption(name, option);
	}

	public <T> Option<T> shortOption(char ch, ArgumentParser<T> argumentParser) {
		return shortOption(ch, argumentParser, null);
	}

	public <T> Option<T> shortOption(char ch, ArgumentParser<T> argumentParser, @Nullable Consumer<Option.Builder<T>> init) {
		var option = new OptionImpl<>(argumentParser);
		if (init != null)
			init.accept(option);
		return command.addShortOption(ch, option);
	}

	public <T> Option<T> shortOption(char ch, Option<T> option) {
		return command.addShortOption(ch, option);
	}

}
