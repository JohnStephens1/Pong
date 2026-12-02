package objects;

import code.Main;
import util.Collisions2D;
import util.Procedure;

import java.awt.*;

// Defining Balls
public class Ball {
	private final static double VELOCITY_DECAY = 0.3;
	private final static double PADDLE_VELOCITY_AMPLIFICATION = 0.7;
	public static final double VERTICAL_BOUNCE_FACTOR = PADDLE_VELOCITY_AMPLIFICATION*1.5;

	// Defining property types of balls, and if desired default values
	public Point pos;
	// this...
	public Color color = Color.WHITE;
	public int radius;
	public int xVelocity;
	public int yVelocity;
	public int yBaseVelocity;

	private final int initialPosX, initialPosY, initialVelocity;

	private final Intersection intersection = new Intersection();

	// Defining constructor = "construction instructions"
	public Ball(int initialPosX, int initialPosY, int radius, int initialVelocity) {
		// ... is basically treated as:
		// color = Color.WHITE

		this.initialPosX = initialPosX;
		this.initialPosY = initialPosY;
		this.initialVelocity = initialVelocity;

		System.out.println("Ball instantiated.");
		pos = new Point();
		this.radius = radius;
		reset();
	}

	public void onTick() {
		move();
	}

	public void move() {
		intersection.reset();
		// Horizontal collision check
		leftContainerCheck();
		rightContainerCheck();
		// Vertical collision check
		topContainerCheck();
		bottomContainerCheck();
		// Paddle collision check
		paddleCollisionCheck(Main.player1.paddle);
		paddleCollisionCheck(Main.player2.paddle);
		intersection.evaluate();
		if(!intersection.isHit) {
			// Actually move forwards
			pos.x += xVelocity;
			pos.y += yVelocity;
		}
	}

	// Container collision detections
	private void leftContainerCheck() {
		linesIntersect(Main.container.innerLeft + radius, Main.container.innerTop + radius,
				Main.container.innerLeft + radius, Main.container.innerBottom - radius,
				this::leftContainerHandler, intersection);
	}

	private void rightContainerCheck() {
		linesIntersect(Main.container.innerRight - radius, Main.container.innerTop + radius,
				Main.container.innerRight - radius, Main.container.innerBottom - radius,
				this::rightContainerHandler, intersection);
	}

	private void topContainerCheck() {
		linesIntersect(Main.container.innerLeft + radius, Main.container.innerTop + radius,
				Main.container.innerRight - radius, Main.container.innerTop + radius,
				this::verticalContainerHandler, intersection);
	}

	private void bottomContainerCheck() {
		linesIntersect(Main.container.innerLeft + radius, Main.container.innerBottom - radius,
				Main.container.innerRight - radius, Main.container.innerBottom - radius,
				this::verticalContainerHandler, intersection);
	}

	private void horizontalContainerBounceHandler(boolean onlyApplyEffects) {
		if(!onlyApplyEffects) {
			pos.x = intersection.x;
			pos.y = intersection.y;
			// Check if we are hitting the corner, if yes also handle the vertical hit
			if (Main.container.innerTop + radius == pos.y || pos.y == Main.container.innerBottom - radius)
				verticalContainerHandler(true);
		}
		xVelocity = -xVelocity;
	}

	private void leftContainerHandler() {
		leftContainerHandler(false);
	}

	private void leftContainerHandler(boolean onlyApplyEffects) {
		if(Main.BOUNCE_MODE) {
			horizontalContainerBounceHandler(onlyApplyEffects);
		} else {
			Main.player2.onGoal();
		}
	}

	private void rightContainerHandler() {
		rightContainerHandler(false);
	}

	private void rightContainerHandler(boolean onlyApplyEffects) {
		if(Main.BOUNCE_MODE) {
			horizontalContainerBounceHandler(onlyApplyEffects);
		} else {
			Main.player1.onGoal();
		}
	}

	private void verticalContainerHandler() {
		verticalContainerHandler(false);
	}

	private void verticalContainerHandler(boolean onlyApplyEffects) {
		if(!onlyApplyEffects) {
			pos.x = intersection.x;
			pos.y = intersection.y;
			// Check if we are hitting the corner, if yes also handle the horizontal hit
			if (Main.container.innerLeft + radius == pos.x)
				leftContainerHandler(true);
			if(pos.x == Main.container.innerRight - radius)
				rightContainerHandler(true);
		}
		yVelocity = -yVelocity;
		// Normalize yVelocity
		if (Math.abs(yVelocity) > yBaseVelocity)
			yVelocity -= yVelocity*VELOCITY_DECAY;
	}

	public void paddleCollisionCheck(Paddle paddle) {
		paddleLeftCollisionCheck(paddle);
		paddleRightCollisionCheck(paddle);
		paddleTopCollisionCheck(paddle);
		paddleBotCollisionCheck(paddle);
	}

	// paddle collision detections
	private void paddleLeftCollisionCheck(Paddle paddle) {
		linesIntersect(paddle.pos.x - radius, paddle.pos.y - radius, paddle.pos.x - radius,
				paddle.pos.y + paddle.dimensions.height + radius,
				paddle::paddleSideCollisionHandler, intersection);
	}

	private void paddleRightCollisionCheck(Paddle paddle) {
		linesIntersect(paddle.pos.x + paddle.dimensions.width + radius, paddle.pos.y - radius,
				paddle.pos.x + paddle.dimensions.width + radius, paddle.pos.y + paddle.dimensions.height + radius,
				paddle::paddleSideCollisionHandler, intersection);
	}

	private void paddleTopCollisionCheck(Paddle paddle) {
		linesIntersect(paddle.pos.x - radius, paddle.pos.y - radius,
				paddle.pos.x + paddle.dimensions.width + radius, paddle.pos.y - radius,
				paddle::paddleTopCollisionHandler, intersection);
	}

	private void paddleBotCollisionCheck(Paddle paddle) {
		linesIntersect(paddle.pos.x - radius, paddle.pos.y + paddle.dimensions.height + radius,
				paddle.pos.x + paddle.dimensions.width + radius, paddle.pos.y + paddle.dimensions.height + radius,
				paddle::paddleBotCollisionHandler, intersection);
	}

	public void paddleBotCollisionHandler(Paddle paddle) {
		pos.x = intersection.x;
		pos.y = intersection.y;
		changeVelocityOnPaddleCollision(paddle);
	}

	public void paddleSideCollisionHandler(Paddle paddle) {
		pos.x = intersection.x;
		pos.y = intersection.y;
		xVelocity = -xVelocity;
		yVelocity = yVelocity + (int) (paddle.currentVelocity*PADDLE_VELOCITY_AMPLIFICATION);
	}

	public void paddleTopCollisionHandler(Paddle paddle) {
		pos.x = intersection.x;
		pos.y = intersection.y;
		changeVelocityOnPaddleCollision(paddle);
	}

	public void changeVelocityOnPaddleCollision(Paddle paddle) {
		// Check if ball and paddle are moving in the same direction
		if (Integer.signum(yVelocity) == Integer.signum(paddle.currentVelocity)) {
			// Check if the ball should bounce off or the paddle pushes the ball
			if (Integer.signum(yVelocity)*pos.y < Integer.signum(yVelocity)*paddle.pos.y)
				yVelocity = -yVelocity;
		} else {
			yVelocity = -yVelocity;
		}
		// Check if the ball got hit on the edge of the paddle that's currently facing forwards (vertically)
		if (Integer.signum(yVelocity) == Integer.signum(paddle.currentVelocity))
			yVelocity += paddle.currentVelocity*VERTICAL_BOUNCE_FACTOR;
	}

	private void linesIntersect(
			double startBX, double startBY,
			double endBX, double endBY,
			Procedure callback,
			Intersection intersection) {
		Collisions2D.getLineIntersection(
				pos.x, pos.y,
				pos.x + xVelocity, pos.y + yVelocity,
				startBX, startBY, endBX, endBY, callback, intersection
		);
	}

	public void reset() {
		pos.x = initialPosX;
		pos.y = initialPosY;
		yBaseVelocity = xVelocity = yVelocity = (int) Math.round(Math.sqrt(Math.pow(initialVelocity, 2)/2));
		xVelocity *= (Math.random() < 0.5 ? -1 : 1);
		yVelocity *= (1 + Math.random()*4)*(Math.random() < 0.5 ? -1 : 1);
	}

	public void draw(Graphics2D g) {
		g.setColor(color);
		g.fillOval(pos.x - radius, pos.y - radius, 2*radius, 2*radius);
	}
}
