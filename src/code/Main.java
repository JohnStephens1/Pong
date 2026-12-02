package code;

import objects.*;
import objects.Container;
import util.Side;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.Objects;

public class Main {
	public final static boolean BOUNCE_MODE = false;
	private final static int FPS = 30;
	public final static int BALL_RADIUS = 7;
	public final static int BALL_BASE_VELOCITY = 20;
	public final static int PADDLE_WIDTH = 50;
	public final static int PADDLE_HEIGHT = 80;
	public final static int PADDLE_STEPSIZE = 20;
	public final static int CONTAINER_THICCNESS = 5;
	public final static int PADDLE_TO_CONTAINER_MARGIN = 2;

	public static BotSocket botSocket;
	private static Frame frame;
	public static Font staatlichesFont;

	public static CenterLine centerLine;
	public static Ball ball;
	public static Player player1, player2;
	public static Container container;
	public static Timer timer;

	public static boolean isPressed_S = false;
	public static boolean isPressed_W = false;
	public static boolean isPressed_L = false;
	public static boolean isPressed_O = false;

	public static boolean running = true;
	public static long roundStartTime;
	public static long roundEndTime;

	public static void main(String[] args) {
		System.out.println("Starting...");

		// Send close to all clients when the game exits
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			if(botSocket != null)
				botSocket.close();
		}));

		try {
			staatlichesFont = Font.createFont(Font.TRUETYPE_FONT, Objects.requireNonNull(Main.class.getResourceAsStream("/resources/Staatliches-Regular.ttf")));
		} catch (Exception e) {
			System.err.println("Failed to load font, exiting...");
			e.printStackTrace();
			return;
		}

		try {
			botSocket = new BotSocket();
		} catch (IOException e) {
			System.err.println("WARNING: Failed create bot server socket!");
			e.printStackTrace();
		}
		botSocket.start();

		frame = new Frame();
		frame.setDefaultCloseOperation(Frame.EXIT_ON_CLOSE);
		// Window starting size
		frame.setSize(1200, 800);
		// Window middle
		frame.setLocationRelativeTo(null);
		// Title
		frame.setTitle("hiisgudyeehs");
		init();
		frame.setVisible(true);
		frame.init();
		timer.countDown();

		runGame();
	}

	public static void init() {
		final Paddle paddle1 = new Paddle(frame.getCanvasWidth()/10 - PADDLE_WIDTH, frame.getCanvasHeight()/2 - PADDLE_HEIGHT/2, PADDLE_WIDTH, PADDLE_HEIGHT);
		final Paddle paddle2 = new Paddle(frame.getCanvasWidth() - frame.getCanvasWidth()/10, frame.getCanvasHeight()/2 - PADDLE_HEIGHT/2, PADDLE_WIDTH, PADDLE_HEIGHT);
		container = new Container(10, 10, frame.getCanvasWidth() - 20, frame.getCanvasHeight() - 20);
		ball = new Ball(container.getCenterX(), frame.getCanvasHeight()/2, BALL_RADIUS, BALL_BASE_VELOCITY);
		player1 = new Player(paddle1, Side.LEFT);
		player2 = new Player(paddle2, Side.RIGHT);
		centerLine = new CenterLine();
		timer = new Timer();

		frame.addKeyListener(new KeyListener() {
			@Override
			public void keyTyped(KeyEvent e) {}

			@Override
			public void keyPressed(KeyEvent e) {
				switch (e.getKeyCode()) {
					case KeyEvent.VK_S -> isPressed_S = true;
					case KeyEvent.VK_W -> isPressed_W = true;
					case KeyEvent.VK_L -> isPressed_L = true;
					case KeyEvent.VK_O -> isPressed_O = true;
				}
			}

			@Override
			public void keyReleased(KeyEvent e) {
				switch (e.getKeyCode()) {
					case KeyEvent.VK_S -> isPressed_S = false;
					case KeyEvent.VK_W -> isPressed_W = false;
					case KeyEvent.VK_L -> isPressed_L = false;
					case KeyEvent.VK_O -> isPressed_O = false;
				}
			}
		});
	}

	public static void onGraphicsInit(Graphics2D g) {
		Score.onGraphicsInit(g);
		timer.onGraphicsInit(g);
	}

	private static void runGame() {
		final long sleepDuration = 1000 / FPS;
		//noinspection InfiniteLoopStatement
		while(true) {
			if(running)
				onTick();
			frame.refresh();
			try {
				//noinspection BusyWait
				Thread.sleep(sleepDuration);
			} catch (InterruptedException ignore) {
			}
		}
	}

	private static void onTick() {
		if(botSocket.bot1 == null)
			player1.onTick(isPressed_W, isPressed_S);
		else
			player1.onTick(botSocket.bot1.shouldMoveUp, botSocket.bot1.shouldMoveDown);
		if(botSocket.bot2 == null)
			player2.onTick(isPressed_O, isPressed_L);
		else
			player2.onTick(botSocket.bot2.shouldMoveUp, botSocket.bot2.shouldMoveDown);

		ball.onTick();
		botSocket.onTick();

		if(player1.won || player2.won) {
			reset();
		}
	}

	public static void onDraw(Graphics2D g) {
		ball.draw(g);
		player1.draw(g);
		player2.draw(g);
		container.draw(g);
		centerLine.draw(g);
		timer.draw(g);
	}

	public static void reset() {
		roundEndTime = System.currentTimeMillis();

		botSocket.onWin();

		ball.reset();
		player1.reset();
		player2.reset();
		timer.countDown();
	}
}

//TODO
// Count round tick instead of time