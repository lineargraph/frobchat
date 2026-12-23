package moe.nea.frobmatrix.crypto.tool;

import moe.nea.frobmatrix.argparse.Command;
import moe.nea.frobmatrix.argparse.CommandInvocation;
import moe.nea.frobmatrix.argparse.Option;
import moe.nea.frobmatrix.argparse.Options;

public class CryptoToolCommand extends Command {
	public static final String VERSION = "1.0.0";
	Option<Boolean> version = option('V', "version", Options.flag());
	ChaChaCommand chaChaCommand = subCommand("chacha20-crypt", new ChaChaCommand());

	static void main(String[] args) {
		var toolCommand = new CryptoToolCommand();
		var invocation = toolCommand.parse(args);
		invocation.execute();
	}

	@Override public void execute(CommandInvocation invocation) {
		if (invocation.getOption(version)) {
			System.out.println("FrobCrypto v" + VERSION + " by mx+b");
			return;
		}
		super.execute(invocation);
	}

}
