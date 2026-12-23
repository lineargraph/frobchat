package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class CommandBuilder {
	private Command command;

	public CommandBuilder(Command command) {
		setCommand(command);
	}

	public CommandBuilder() {
		this(new Command(null));
	}

	public Command build() {
		return command;
	}

	private void setCommand(Command command) {
		this.command = command;
		command.setExecutor(this::execute);
	}

	public void execute(CommandInvocation invocation) {
		throw new RuntimeException("");
	}

	public <T extends CommandBuilder> T subCommand(String name, Function<Command, T> constructor) {
		// TODO: it would be a lot nicer if i could mount the parent here later on and not need to weave things together
		var subCommand = new Command(command);
		command.addSubCommand(name, subCommand);
		var subCommandBuilder = constructor.apply(subCommand);
		((CommandBuilder) subCommandBuilder).command = subCommand;
		return subCommandBuilder;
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
