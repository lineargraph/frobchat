package moe.nea.frobchat.crypto.chacha;

import moe.nea.frobmatrix.crypto.util.BlockGenerator;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public class ChaChaBlockGenerator implements BlockGenerator {
	private final IntBuffer state = IntBuffer.allocate(ChaChaUtil.STATE_END);
	private final ByteBuffer result = ByteBuffer.allocate(ChaChaUtil.STATE_END * 4).order(ByteOrder.LITTLE_ENDIAN);
	private boolean dirty = true;

	public ChaChaBlockGenerator() {
		state.put(ChaChaUtil.MAGIC_POS, ChaChaUtil.MAGIC, 0, ChaChaUtil.MAGIC.capacity());
		state.position(0).limit(ChaChaUtil.STATE_END);
		result.position(0).limit(0);
	}

	public ChaChaBlockGenerator(ByteBuffer key, ByteBuffer nonce, int initialBlockCounter) {
		this();
		setKey(key);
		setNonce(nonce);
		setBlockCounter(initialBlockCounter);
	}

	public void setDirty() {
		dirty = true;
	}

	public void setNonce(ByteBuffer nonce) {
		state.put(ChaChaUtil.NONCE_POS, nonce.slice().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer(), 0, ChaChaUtil.NONCE_COUNT);
		setDirty();
	}

	public void setKey(ByteBuffer key) {
		state.put(ChaChaUtil.KEY_POS, key.slice().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer(), 0, ChaChaUtil.KEY_LEN);
		setDirty();
	}

	public void setBlockCounter(int blockCounter) {
		state.put(ChaChaUtil.COUNTER_POS, blockCounter);
		setDirty();
	}

	public void incrementBlockCounter() {
		setBlockCounter(getBlockCounter() + 1);
	}

	public int getBlockCounter() {
		return state.get(ChaChaUtil.COUNTER_POS);
	}

	public IntBuffer getPreparedState() {
		return state.asReadOnlyBuffer();
	}

	public void recalculateBlock() {
		result.position(0).limit(64);
		var intBuf = result.asIntBuffer();
		ChaChaUtil.executeChaChaIteration(state, intBuf);
		result.position(0).limit(64);
		dirty = false;
	}

	public ByteBuffer getBlock() {
		if (dirty)
			recalculateBlock();
		return result;
	}

	@Override public ByteBuffer nextBlock() {
		var state = getBlock();
		incrementBlockCounter();
		return state;
	}
}
