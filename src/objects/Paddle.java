package objects;

import code.Main;
import util.Collisions2D;

import java.awt.*;

public class Paddle {
	public final static int BALL_PINCH_AMPLIFICATION = 25;

	public Point pos;
	public Dimension dimensions;
	public Color color = Color.WHITE;
	public int currentVelocity;

	private final int initialPosX, initialPosY;

	public Paddle(int initialPosX, int initialPosY, int width, int height) {
		this.initialPosX = initialPosX;
		this.initialPosY = initialPosY;

		pos = new Point(initialPosX, initialPosY);
		dimensions = new Dimension(width, height);
	}

	public void draw(Graphics2D g) {
		g.setColor(color);
		g.fillRect(pos.x, pos.y, dimensions.width, dimensions.height);
	}

	public void onTick(boolean shouldMoveUp, boolean shouldMoveDown) {
		if (shouldMoveDown == shouldMoveUp) {
			currentVelocity = 0;
			return;
		}
		if (shouldMoveDown) {
			currentVelocity = Math.min(Main.container.innerBottom - (pos.y + dimensions.height + Main.PADDLE_TO_CONTAINER_MARGIN),
					Main.PADDLE_STEPSIZE);
		} else {
			currentVelocity = Math.max(Main.container.innerTop - pos.y + Main.PADDLE_TO_CONTAINER_MARGIN,
					-Main.PADDLE_STEPSIZE);
		}
		pos.y += currentVelocity;
		if (shouldMoveDown) {
			if (intersectsWithBall(Main.ball)) {
				Main.ball.pos.y = pos.y + dimensions.height + Main.ball.radius;
				Main.ball.changeVelocityOnPaddleCollision(this);
			}
		} else {
			if (intersectsWithBall(Main.ball)) {
				Main.ball.pos.y = pos.y - Main.ball.radius;
				Main.ball.changeVelocityOnPaddleCollision(this);
			}
		}
		// Pinch logic
		final boolean
				isPinchingTop = Main.ball.pos.y - Main.ball.radius < Main.container.innerTop,
				isPinchingBottom = Main.ball.pos.y + Main.ball.radius > Main.container.innerBottom;
		if(isPinchingTop || isPinchingBottom) {
			Main.ball.pos.x = pos.x + (this == Main.player1.paddle ? dimensions.width + Main.ball.radius : -Main.ball.radius);
			Main.ball.pos.y = isPinchingTop ? Main.container.innerTop + Main.ball.radius : Main.container.innerBottom - Main.ball.radius;
			Main.ball.xVelocity = -Main.ball.xVelocity;
			Main.ball.yVelocity = Math.abs(Main.ball.yVelocity) * BALL_PINCH_AMPLIFICATION * (isPinchingTop ? 1 : -1);
		}
	}

	public boolean intersectsWithBall(Ball ball) {
		return Collisions2D.pointIntersectsHitBox(ball.pos.x, ball.pos.y, pos.x - ball.radius, pos.x + dimensions.width + ball.radius, pos.y, pos.y + dimensions.height)
			|| Collisions2D.pointIntersectsHitBox(ball.pos.x, ball.pos.y, pos.x, pos.x + dimensions.width, pos.y - ball.radius, pos.y + dimensions.height + ball.radius)
			|| Collisions2D.pointIntersectsHitCircle(ball.pos.x, ball.pos.y, pos.x, pos.y, ball.radius)
			|| Collisions2D.pointIntersectsHitCircle(ball.pos.x, ball.pos.y, pos.x + dimensions.width, pos.y, ball.radius)
			|| Collisions2D.pointIntersectsHitCircle(ball.pos.x, ball.pos.y, pos.x, pos.y + dimensions.height, ball.radius)
			|| Collisions2D.pointIntersectsHitCircle(ball.pos.x, ball.pos.y, pos.x + dimensions.width, pos.y + dimensions.height, ball.radius);

	}

	public void reset() {
		pos.x = initialPosX;
		pos.y = initialPosY;
	}

	public void paddleSideCollisionHandler() {
		Main.ball.paddleSideCollisionHandler(this);
	}

	public void paddleTopCollisionHandler() {
		Main.ball.paddleTopCollisionHandler(this);
	}

	public void paddleBotCollisionHandler() {
		Main.ball.paddleBotCollisionHandler(this);
	}
}