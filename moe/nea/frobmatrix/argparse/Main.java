package moe.nea.frobmatrix.argparse;

public class Main {
	static void main(String[] args) {
		var command = new CommandBuilder();
		var verbose = command.longOption("verbose", Options.flag());
		var string = command.longOption("string", Options.string());
		command.shortOption('s', string);
		var invocation = command.build().parse(args);
		System.out.println("Verbose: " + invocation.getOption(verbose));
		System.out.println("String: " + invocation.getOption(string));
	}
}
