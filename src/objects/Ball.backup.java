/*
package objects;

import code.Main;

import java.awt.*;

// Defining Balls
public class Ball {
	// Defining property types of balls, and if desired default values
	public Point pos;
	// this...
	public Color color = Color.WHITE;
	public int radius;
	public int xVelocity;
	public int yVelocity;

	// Defining constructor = "construction instructions"
	public Ball(int x, int y, int radius, int velocity) {
		// ... is basically treated as:
		// color = Color.WHITE

		System.out.println("Ball instantiated.");
		pos = new Point(x, y);
		this.radius = radius;
		xVelocity = yVelocity = (int) Math.round(Math.sqrt(Math.pow(velocity, 2) / 2));
		// nextBallEdge = new Point(x, y); fuck this
	}

	public void onTick() {
		move();
	}

	public void move() {
		*/
/*pos.x += xVelocity;
		pos.y += yVelocity;*//*

		int nextBallEdgeX = pos.x + radius * Integer.signum(xVelocity) + xVelocity;
		int nextBallEdgeY = pos.y + radius * Integer.signum(yVelocity) + yVelocity;
		if(nextBallEdgeY < Main.container.top || nextBallEdgeY > Main.container.bottom)
			yVelocity = -yVelocity;
		if(nextBallEdgeX < Main.container.left || nextBallEdgeX > Main.container.right)
			xVelocity = -xVelocity;
		// paddleCollisionCheck();
		// edge case - ball velocity thicc than paddle thiccness -> just moves through it
		*/
/*if(checkForPaddleCollision(Main.paddle1, nextBallEdgeX, nextBallEdgeY))
			xVelocity = -xVelocity;

		if(checkForPaddleCollision(Main.paddle2, nextBallEdgeX, nextBallEdgeY))
			xVelocity = -xVelocity;*//*


		// paddleIntersectionCheck(Main.paddle1);
		// paddleIntersectionCheck(Main.paddle2);
		System.out.println("tis pos of paddle " + Main.paddle1.pos.x);
		System.out.println("tis pos of paddle " + Main.paddle1.pos.x + Main.paddle1.dimensions.width);
		System.out.println("tis pos of paddle " + Main.paddle1.dimensions.width);

		int stepSizeX = Main.PADDLE_WIDTH * Integer.signum(xVelocity);
		int stepCount = (int) Math.ceil(Math.abs((double) xVelocity / stepSizeX));
		System.out.println("stepCount " + stepCount);

		if(stepIsValid(stepSizeX, stepCount, pos.x, pos.y)){
			// System.out.println("Step is valid");
			pos.x += xVelocity;
			pos.y += yVelocity;
		}
		else {
			System.out.println("STEP INVALID");
			xVelocity = -xVelocity;
			// modify adjustment of pos.x and pos.y by distance stuffs
		}
	}

	private void calculateNextBallPos(int nextBallPosX) {
		int ballStepX = nextBallPosX - pos.x;
		int ballStepY = Math.round(((float) ballStepX / xVelocity) * yVelocity);
		//update ball pos
		pos.x = nextBallPosX;
		pos.y += ballStepY;
	}

*/
/*	private void calculateNextBallPos() {
		// for p1
		int nextBallPosX = Main.paddle1.pos.x + Main.PADDLE_WIDTH + 1;
		int ballStepX = pos.x - nextBallPosX;
		int ballStepY = Math.round((float) xVelocity / ballStepX * yVelocity);
		//update ball pos
		pos.x = nextBallPosX;
		pos.y += ballStepY;
	}*//*


	private boolean stepIsValid(int stepSizeX, int stepCount, int posX, int posY) {
		int stepSizeY = Math.round((float) yVelocity / stepCount);
		for (int i = 0; i < stepCount; i++) {
			System.out.println("tis i " + i);
			System.out.println("tis stepSizeX " + stepSizeX);
			int nextBallEdgeX = posX + stepSizeX; //  + Integer.signum(xVelocity) * radius
			int nextBallEdgeY = posY + stepSizeY; //  + Integer.signum(yVelocity) * radius
			System.out.println("tis nextballedgex " + nextBallEdgeX);
			System.out.println("tis nextballedgey " + nextBallEdgeY);
			if (collidesWithPaddle(Main.paddle1, nextBallEdgeX, nextBallEdgeY)) {
				System.out.println("collides with wall = true");
				calculateNextBallPos(Main.paddle1.pos.x + Main.PADDLE_WIDTH + radius);
				return false;
			}
			else if(collidesWithPaddle(Main.paddle2, nextBallEdgeX, nextBallEdgeY)) {
				calculateNextBallPos(Main.paddle2.pos.x - radius);
				return false;
			}
			else {
				posX += stepSizeX;
				posY += stepSizeY;
			}
		}
		System.out.println("does not collide with wall");
		return true;
	}

	public boolean collidesWithPaddle(Paddle p, int nextBallEdgeX, int nextBallEdgeY) {
		if(p.pos.y < nextBallEdgeY && nextBallEdgeY < p.pos.y + p.dimensions.height) {
			System.out.println("y inside of paddle");
			if(p.pos.x < nextBallEdgeX && nextBallEdgeX < p.pos.x + p.dimensions.width) {
				System.out.println("x inside of paddle");
				return true;
			}
			else {
				System.out.println("x not inside of paddle");
				return false;
			}
		}
		System.out.println("y inside of paddle");
		return false;
	}


	//TODO
	// ADD BALL POS ON TOUCH GETS MOVED TO TOUCH LOCATION FOR 1 FRAME
	// SOMETHING PRODUCTIVE WIDA RECTANGLE 2


	public void draw(Graphics2D g) {
		g.setColor(color);
		g.fillOval(pos.x - radius, pos.y - radius, 2*radius, 2*radius);
	}
*/
/*	public void paddleCollisionCheck() {
		int stepSizeX = Main.PADDLE_WIDTH * Integer.signum(xVelocity);
		int stepCountX = Math.abs(xVelocity / stepSizeX);
		int stepSizeY = Main.PADDLE_HEIGHT * Integer.signum(yVelocity);
		int stepCountY = Math.abs(yVelocity / stepSizeY);

		boolean hasCollided = false;
		for(int i = 0; i < stepCountX; i++) {
			if(!tryStepX(stepSizeX)) {
				hasCollided = true;
				break;
			}
		}

		int distanceX = xVelocity - stepSizeX * stepCountX;
		int distanceY = yVelocity - stepSizeY * stepCountY;

		int nextBallEdgeX = pos.x + radius * xVelocity/Math.abs(xVelocity) + distanceX;
		int nextBallEdgeY = pos.y + radius * yVelocity/Math.abs(yVelocity) + distanceY;

		if(!hasCollided) {
			tryStep(pos.x, distanceX, nextBallEdgeX);
			tryStep();
		}
	}

	private boolean tryStepX(int distanceX, int distanceY) {
		int nextBallEdgeX = pos.x + radius * xVelocity/Math.abs(xVelocity) + distanceX;
		int nextBallEdgeY = pos.y + radius * yVelocity/Math.abs(yVelocity) + distanceY;
		if(checkForPaddleCollision(Main.paddle1, nextBallEdgeX, nextBallEdgeY)) {
			xVelocity = -xVelocity;
			return false;
		} else {
			pos.x += distanceX;
			pos.y += distanceY;
		}
		return true;
	}

	private boolean tryStepX(int position, int distance, int nextBallEdgeX, int nextBallEdgeY) {
		if(checkForPaddleCollision(Main.paddle1, nextBallEdgeX, nextBallEdgeY)) {
			xVelocity = -xVelocity;
			return false;
		}
		else {
			position += distance;
		}
		return true;
	}

	private boolean tryStepY(int distanceY) {
		int nextBallEdgeY = pos.y + radius * yVelocity/Math.abs(yVelocity) + distanceY;
		if(checkForPaddleCollision(Main.paddle1, nextBallEdgeX, nextBallEdgeY)) {
			xVelocity = -xVelocity;
			return false;
		} else {
			pos.y += distanceY;
		}
		return true;
	}*//*

}

//TODO:
// add panel detection to hitbox
// add panel movement capabilities*/
