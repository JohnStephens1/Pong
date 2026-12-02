package code;

import objects.Bot;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class BotSocket extends Thread {
	public final static int PORT = 6499;

	private final ServerSocket server;
	public Bot bot1, bot2;

	public BotSocket() throws IOException {
		server = new ServerSocket(PORT);
	}

	@Override
	public void run() {
		while(!server.isClosed()) {
			try {
				final Socket socket = server.accept();
				System.out.println("Bot connected.");
				if(bot1 == null)
					bot1 = new Bot(socket, Main.player1);
				else if(bot2 == null)
					bot2 = new Bot(socket, Main.player2);
				else
					System.err.println("WARNING: All sockets occupied.");
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public void removeBot(Bot bot) {
		if(bot == bot1)
			bot1 = null;
		else if (bot == bot2)
			bot2 = null;
	}

	public void close() {
		if(server != null) {
			try {
				server.close();
			} catch (IOException ignore) {
			}
		}
	}

	public void onTick() {
		if(bot1 != null) {
			bot1.sendMessageAsync(bot1.getTickData());
		}
		if(bot2 != null) {
			bot2.sendMessageAsync(bot2.getTickData());
		}
	}

	public void onWin() {
		if(bot1 != null) {
			bot1.sendMessageAsync(bot1.getWinData());
		}
		if(bot2 != null) {
			bot2.sendMessageAsync(bot2.getWinData());
		}
	}
}
