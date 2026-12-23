package moe.nea.frobmatrix.crypto.tool;

import moe.nea.frobchat.crypto.chacha.ChaChaUtil;
import moe.nea.frobmatrix.argparse.Command;
import moe.nea.frobmatrix.argparse.CommandBuilder;
import moe.nea.frobmatrix.argparse.CommandInvocation;
import moe.nea.frobmatrix.argparse.Option;
import moe.nea.frobmatrix.argparse.Options;
import moe.nea.frobmatrix.util.IOUtils;

import java.io.IOException;
import java.nio.ByteBuffer;

public class CryptoToolCommand extends CommandBuilder {
	public static final String VERSION = "1.0.0";
	Option<Boolean> version = option('V', "version", Options.flag());

	public CryptoToolCommand() {
		super();
		subCommand("chacha20-crypt", ChaChaCommand::new);
	}

	static class ChaChaCommand extends CommandBuilder {
		public ChaChaCommand(Command command) {
			super(command);
		}

		Option<ByteBuffer> key = option('k', "key", CryptoOptions.byteVector(32));
		Option<ByteBuffer> nonce = option('n', "nonce", CryptoOptions.byteVector(12));
		Option<Integer> initialBlockCounter = option('i', "initial-block-counter", Options.integer(),
			opt -> opt.withDefault(0));

		@Override public void execute(CommandInvocation invocation) {

			var cryptStream = ChaChaUtil.createCryptStream(
				System.in,
				invocation.getOption(key),
				invocation.getOption(nonce),
				invocation.getOption(initialBlockCounter)
			);
			try {
				IOUtils.pipe(cryptStream, System.out);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
	}


	static void main(String[] args)  {
		var toolCommand = new CryptoToolCommand();
		var invocation = toolCommand.build().parse(args);
		invocation.execute();
	}

	@Override public void execute(CommandInvocation invocation) {
		if (invocation.getOption(version)) {
			System.out.println("FrobCrypto v" + VERSION + " by mx+b");
			return;
		}

	}

}
