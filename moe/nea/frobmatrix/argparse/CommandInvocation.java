package moe.nea.frobmatrix.argparse;

import java.util.HashMap;
import java.util.Map;

public class CommandInvocation {
	private final Map<Option<?>, Object> values = new HashMap<>();
	private final Command command;

	public CommandInvocation(Command command) {
		this.command = command;
	}

	public Command getCommand() {
		return command;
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

}
