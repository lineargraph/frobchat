package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public class Command {
	private @Nullable Command parent;
	private final Map<String, Option<?>> longOptions = new HashMap<>();
	private final Map<Character, Option<?>> shortOptions = new HashMap<>();
	private final Map<String, Command> children = new HashMap<>();
	private @Nullable Consumer<CommandInvocation> executor;

	public @Nullable Command getParent() {
		return parent;
	}

	public @Nullable Consumer<CommandInvocation> getExecutor() {
		return executor;
	}

	public void setExecutor(@NonNull Consumer<CommandInvocation> executor) {
		this.executor = executor;
	}

	public void execute(CommandInvocation invocation) {
		var executor = getExecutor();
		if (executor == null) {
			throw new RuntimeException("No Executor set; Subcommands: " + String.join(", ", children.keySet()));
		}
		executor.accept(invocation);
	}

	public <T extends Command> T subCommand(String name, T command) {
		children.put(name, command);
		((Command) command).parent = this;
		return command;
	}

	public @Nullable Command getSubCommand(String name) {
		return children.get(name);
	}

	public <O extends Option<?>> O addLongOption(String name, O option) {
		this.longOptions.put(name, option);
		return option;
	}

	public <O extends Option<?>> O addShortOption(char name, O option) {
		this.shortOptions.put(name, option);
		return option;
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
		return addLongOption(name, option);
	}

	public <T> Option<T> longOption(String name, Option<T> option) {
		return addLongOption(name, option);
	}

	public <T> Option<T> shortOption(char ch, ArgumentParser<T> argumentParser) {
		return shortOption(ch, argumentParser, null);
	}

	public <T> Option<T> shortOption(char ch, ArgumentParser<T> argumentParser, @Nullable Consumer<Option.Builder<T>> init) {
		var option = new OptionImpl<>(argumentParser);
		if (init != null)
			init.accept(option);
		return addShortOption(ch, option);
	}

	public <T> Option<T> shortOption(char ch, Option<T> option) {
		return addShortOption(ch, option);
	}

	public Option<?> getLongOption(String name) {
		var option = this.longOptions.get(name);
		if (option == null && getParent() != null)
			option = getParent().getLongOption(name);
		return option;
	}

	public Option<?> getShortOption(char name) {
		var option = this.shortOptions.get(name);
		if (option == null && getParent() != null)
			option = getParent().getShortOption(name);
		return option;
	}

	public CommandInvocation parse(List<String> args) {
		var parser = new CommandParser(this, args);
		parser.parseArguments();
		return parser.getInvocation();
	}

	public CommandInvocation parse(String[] args) {
		return parse(Arrays.asList(args));
	}
}
