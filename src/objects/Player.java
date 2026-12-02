package objects;

import util.Side;

import java.awt.*;

public class Player {
	public final Paddle paddle;
	public Score score;
	public Side side;
	public boolean won;

	public Player(Paddle paddle, Side side) {
		this.paddle = paddle;
		this.side = side;
		score = new Score(side);
	}

	public void onTick(boolean shouldMoveUp, boolean shouldMoveDown) {
		paddle.onTick(shouldMoveUp, shouldMoveDown);
	}

	public void draw(Graphics2D g) {
		paddle.draw(g);
		score.draw(g);
	}

	public void onGoal() {
		score.increment();
		won = true;
		System.out.println("Score: " + score.count);
	}

	public void reset() {
		paddle.reset();
		won = false;
	}
}
