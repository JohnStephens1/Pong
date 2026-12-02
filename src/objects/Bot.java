package objects;

import code.BotSocket;
import code.Main;
import org.json.JSONObject;
import util.NetworkingUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Queue;
import java.util.concurrent.LinkedTransferQueue;

public class Bot extends Thread {
	public static final int DOWN = -1;
	public static final int UP = 1;
	public static final int STILL = 0;
	private final Socket socket;
	private final InputStream in;
	private final OutputStream out;
	private final Player player;
	private final Thread sendingLoop;
	public final Queue<JSONObject> outgoingMessageQueue = new LinkedTransferQueue<>();

	private boolean connected = true;
	public boolean shouldMoveUp;
	public boolean shouldMoveDown;

	public Bot(Socket socket, Player player) throws IOException {
		this.socket = socket;
		in = socket.getInputStream();
		out = socket.getOutputStream();
		this.player = player;
		// Thread to send messages from the queue
		sendingLoop = new Thread(() -> {
			try {
				while(connected) {
					final JSONObject message;
					// Make sure the queue is only accessed atomically
					synchronized (outgoingMessageQueue) {
						// Wait for message
						if(outgoingMessageQueue.isEmpty()) {
							try {
								outgoingMessageQueue.wait();
							} catch (InterruptedException ignore) {
								continue;
							}
						}
						// Get the oldest message
						message = outgoingMessageQueue.poll();
					}
					if(message == null)
						continue;
					// Send message
						sendMessage(message);
				}
			} catch (IOException e) {
				onDisconnect();
			}
		});
		start();
	}

	@Override
	public void run() {
		try {
			sendMessage(getInitialData());
			sendingLoop.start();
			while(connected) {
				final JSONObject msg = readMessage();
				// e.g.: {"type": "movement"}
				System.out.println("Received message of type: " + msg.getString("type"));
				switch(msg.getString("type")) {
					case "movement" -> {
						switch(msg.getInt("movement")) {
							case DOWN -> {
								shouldMoveDown = true;
								shouldMoveUp = false;
							}
							case STILL -> {
								shouldMoveDown = false;
								shouldMoveUp = false;
							}
							case UP -> {
								shouldMoveDown = false;
								shouldMoveUp = true;
							}
						}
					}
					default ->
						System.err.println("WARNING: Received unknown message type!");
				}
			}
		} catch (IOException ignore) {
			onDisconnect();
			sendingLoop.interrupt();
		}
	}

	private void onDisconnect() {
		connected = false;
		System.out.println("Bot disconnected.");
		Main.botSocket.removeBot(this);
	}

	public JSONObject getInitialData() {
		final JSONObject paddle = new JSONObject();
		paddle.put("height", Main.PADDLE_HEIGHT);
		paddle.put("width", Main.PADDLE_WIDTH);
		paddle.put("speed", Main.PADDLE_STEPSIZE);

		final JSONObject ball = new JSONObject();
		ball.put("radius", Main.ball.radius);

		final JSONObject container = new JSONObject();
		container.put("left", Main.container.innerLeft);
		container.put("right", Main.container.innerRight);
		container.put("top", Main.container.innerTop);
		container.put("bottom", Main.container.innerBottom);

		final JSONObject msg = new JSONObject();
		msg.put("paddle", paddle);
		msg.put("ball", ball);
		msg.put("container", container);

		return msg;
	}

	public JSONObject getTickData() {
		final JSONObject paddle = new JSONObject();
		JSONObject pos = new JSONObject();
		pos.put("x", player.paddle.pos.x);
		pos.put("y", player.paddle.pos.y);
		paddle.put("pos", pos);

		final JSONObject ball = new JSONObject();
		pos = new JSONObject();
		pos.put("x", Main.ball.pos.x);
		pos.put("y", Main.ball.pos.y);
		JSONObject velocity = new JSONObject();
		velocity.put("x", Main.ball.xVelocity);
		velocity.put("y", Main.ball.yVelocity);
		ball.put("pos", pos);
		ball.put("velocity", velocity);

		final JSONObject timer = new JSONObject();
		timer.put("isVisible", Main.timer.visible);

		final JSONObject msg = new JSONObject();
		msg.put("paddle", paddle);
		msg.put("ball", ball);
		msg.put("timer", timer);

		return msg;
	}

	public JSONObject getWinData() {
		final JSONObject win = new JSONObject();
		win.put("won", player.won);
		win.put("duration", Main.roundEndTime - Main.roundStartTime);

		return win;
	}

	private JSONObject readMessage() throws IOException {
		return new JSONObject(NetworkingUtils.readString(in));
	}

	public void sendMessage(JSONObject message) throws IOException {
		NetworkingUtils.sendString(out, message.toString());
	}

	public void sendMessageAsync(JSONObject message) {
		synchronized (outgoingMessageQueue) {
			outgoingMessageQueue.add(message);
			outgoingMessageQueue.notify();
		}
	}
}
