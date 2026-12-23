package moe.nea.frobmatrix.argparse;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class CommandParser {
	private Command command;
	private final CommandInvocation invocation;
	private final List<String> arguments;
	private int index;
	private @Nullable String queuedArgument;

	public CommandParser(Command command, List<String> arguments) {
		this.command = command;
		this.invocation = new CommandInvocation(command);
		this.arguments = arguments;
	}

	public CommandInvocation getInvocation() {
		return invocation;
	}

	public boolean hasQueuedArgument() {
		return queuedArgument != null;
	}

	public boolean hasArgument() {
		return hasQueuedArgument() || index < arguments.size();
	}

	public String nextTextArgument() {
		if (queuedArgument != null) {
			var ret = queuedArgument;
			queuedArgument = null;
			return ret;
		}
		return arguments.get(index++);
	}

	public <T> void parseOption(Option<T> option) {
		switch (option.parser()) {
			case ArgumentFlagParser<T> v -> invocation.setOption(option, v.update(invocation.getOption(option)));
			case ArgumentValueParser<T> v -> invocation.setOption(option, v.fromString(nextTextArgument()));
		}
	}

	public void parseArguments() {
		while (index < arguments.size())
			parseSingleArgument();
	}

	public void parseSingleArgument() {
		String argument = nextTextArgument();
		if (argument.startsWith("--")) {
			argument = argument.substring(2);
			var eqIndex = argument.indexOf('=');
			if (eqIndex >= 0) {
				queuedArgument = argument.substring(eqIndex + 1);
				argument = argument.substring(0, eqIndex);
			}
			var option = command.getLongOption(argument);
			if (option == null)
				throw new RuntimeException("Unknown long option --" + argument);
			parseOption(option);
		} else if (argument.startsWith("-")) {
			for (int i = 1; i < argument.length(); i++) {
				char c = argument.charAt(i);
				var option = command.getShortOption(c);
				if (option == null)
					throw new RuntimeException("Unknown short option -" + c);
				parseOption(option);
			}
		} else {
			var subCommand = command.getSubCommand(argument);
			if (subCommand == null) {
				throw new RuntimeException("Unknown unnamed argument");
			}
			this.command = subCommand;
			invocation.setCommand(command);
		}
	}
}
