package moe.nea.frobmatrix.crypto.tool;

import moe.nea.frobchat.crypto.chacha.ChaChaUtil;
import moe.nea.frobmatrix.argparse.Command;
import moe.nea.frobmatrix.argparse.CommandInvocation;
import moe.nea.frobmatrix.argparse.Option;
import moe.nea.frobmatrix.argparse.Options;
import moe.nea.frobmatrix.crypto.util.FrobArrays;
import moe.nea.frobmatrix.util.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

class ChaChaCommand extends Command {
	private static final Logger log = LoggerFactory.getLogger(ChaChaCommand.class);
	Option<ByteBuffer> key = option('k', "key", CryptoOptions.byteVector(32));
	Option<ByteBuffer> nonce = option('n', "nonce", CryptoOptions.byteVector(12));
	Option<Boolean> randomizeNonce = option('r', "random-nonce", Options.flag());
	Option<Integer> initialBlockCounter = option('i', "initial-block-counter", Options.integer(),
		opt -> opt.withDefault(0));
	Option<Boolean> randomStream = longOption("random-stream", Options.flag());

	@Override public void execute(CommandInvocation invocation) {
		var key = invocation.getOption(this.key);
		var nonce =
			invocation.getOption(this.randomizeNonce)
				? FrobArrays.secureRandomArray(12)
				: invocation.getOption(this.nonce);
		var initialBlockCounter = invocation.getOption(this.initialBlockCounter);
		var cryptStream =
			invocation.getOption(randomStream)
				? ChaChaUtil.createRandomStream(key, nonce, initialBlockCounter)
				: ChaChaUtil.createCryptStream(
				new FileInputStream(FileDescriptor.in),
				key, nonce, initialBlockCounter);
		log.info("Nonce: " + FrobArrays.byteVectorToString(nonce));
		try (var out = new FileOutputStream(FileDescriptor.out)) {
			IOUtils.pipe(cryptStream, out);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
