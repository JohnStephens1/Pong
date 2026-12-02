package util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class NetworkingUtils {
	private final static int HEADER_SIZE = 4;

	public static String readString(InputStream in) throws IOException {
		// Read header (message length)
		int bytesRead = 0;
		int messageLength = 0;
		while(bytesRead < HEADER_SIZE) {
			messageLength += in.read() << (8 * (HEADER_SIZE - bytesRead - 1));
			bytesRead++;
		}
		// Read body (message content)
		bytesRead = 0;
		final byte[] messageData = new byte[messageLength];
		while(bytesRead < messageLength) {
			bytesRead += in.read(messageData, bytesRead, messageLength);
		}
		// Convert to String
		return new String(messageData);
	}

	public static void sendString(OutputStream out, String string) throws IOException {
		final byte[] messageData = string.getBytes(StandardCharsets.UTF_8);
		int bytesWritten = 0;
		while(bytesWritten < HEADER_SIZE) {
			out.write(messageData.length >> (8 * (HEADER_SIZE - bytesWritten - 1)));
			bytesWritten++;
		}
		out.write(messageData, 0, messageData.length);
		out.flush();
	}
}
