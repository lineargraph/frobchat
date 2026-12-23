package moe.nea.frobmatrix.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class IOUtils {
	public static void pipe(InputStream inputStream, OutputStream outputStream) throws IOException {
		byte[] buf = new byte[0x10000];
		while (true) {
			int read = inputStream.read(buf);
			if (read < 0) break;
			outputStream.write(buf, 0, read);
		}
	}
}
