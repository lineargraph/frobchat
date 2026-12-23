package moe.nea.frobmatrix.crypto.tool;

import moe.nea.frobchat.crypto.chacha.ChaChaUtil;
import moe.nea.frobmatrix.argparse.Command;
import moe.nea.frobmatrix.argparse.CommandInvocation;
import moe.nea.frobmatrix.argparse.Option;
import moe.nea.frobmatrix.argparse.Options;
import moe.nea.frobmatrix.util.IOUtils;

import java.io.IOException;
import java.nio.ByteBuffer;

class ChaChaCommand extends Command {
	Option<ByteBuffer> key = option('k', "key", CryptoOptions.byteVector(32));
	Option<ByteBuffer> nonce = option('n', "nonce", CryptoOptions.byteVector(12));
	Option<Integer> initialBlockCounter = option('i', "initial-block-counter", Options.integer(),
		opt -> opt.withDefault(0));
	Option<Boolean> randomStream = option('r', "random", Options.flag());

	@Override public void execute(CommandInvocation invocation) {
		var cryptStream =
			invocation.getOption(randomStream)
				? ChaChaUtil.createRandomStream(
				invocation.getOption(key),
				invocation.getOption(nonce),
				invocation.getOption(initialBlockCounter))
				: ChaChaUtil.createCryptStream(
				System.in,
				invocation.getOption(key),
				invocation.getOption(nonce),
				invocation.getOption(initialBlockCounter));
		try {
			IOUtils.pipe(cryptStream, System.out);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
