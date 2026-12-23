package moe.nea.frobmatrix.argparse;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CommandInvocation {
	private final Map<Option<?>, Object> values = new HashMap<>();
	private Command command;
	private Command rootCommand;

	public CommandInvocation(Command command) {
		this.command = command;
		this.rootCommand = command;
	}

	public void setCommand(Command command) {
		this.command = command;
	}

	public Command getCommand() {
		return command;
	}

	public Command getRootCommand() {
		return rootCommand;
	}

	public <T> void setOption(Option<T> option, T value) {
		values.put(option, value);
	}

	public <T> T getOption(Option<T> option) {
		var value = values.get(option);
		if (value == null) {
			value = option.createDefault();
			values.put(option, value);
		}
		return option.cast(value);
	}

	public void execute() {
		Objects.requireNonNull(getCommand().getExecutor(), "subcommand has no executor").accept(this);
	}
}
