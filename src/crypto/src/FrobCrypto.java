package moe.nea.frobmatrix.crypto;

import moe.nea.frobchat.crypto.chacha.ChaChaUtil;
import moe.nea.frobmatrix.crypto.util.FrobArrays;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class FrobCrypto {
	static void main(String[] args) throws IOException {
		var arrays = FrobArrays.fromHexString("6e2e359a2568f98041ba0728dd0d6981e97e7aec1d4360c20a27afccfd9fae0bf91b65c5524733ab8f593dabcd62b3571639d624e65152ab8f530c359f0861d807ca0dbf500d6a6156a38e088a22b65e52bc514d16ccf806818ce91ab77937365af90bbf74a35be6b40b8eedf2785e42874d");
		var key = ByteBuffer.allocate(32);
		key.put(0, FrobArrays.fromHexString("00:01:02:03:04:05:06:07:08:09:0a:0b:0c:0d:0e:0f:10:11:12:13:14:15:16:17:18:19:1a:1b:1c:1d:1e:1f".replace(":", "")));
		var nonce = ByteBuffer.allocate(12);
		nonce.put(0, (FrobArrays.fromHexString("00:00:00:00:00:00:00:4a:00:00:00:00".replace(":", ""))));
		var bais = new ByteArrayInputStream(arrays);
		var cryptStream = ChaChaUtil.createCryptStream(bais, key, nonce, 1);
		System.out.println(new String(cryptStream.readAllBytes()));
	}
}
