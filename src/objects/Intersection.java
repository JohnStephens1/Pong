package objects;

import util.Procedure;

public class Intersection {
	public int x;
	public int y;
	private double vectorFactor;
	private Procedure callback;
	public boolean isHit;
	public Paddle paddle;

	public void registerCandidate(int x, int y, double vectorFactor, Procedure callback) {
		if(!isHit || this.vectorFactor > vectorFactor) {
			this.x = x;
			this.y = y;
			this.vectorFactor = vectorFactor;
			this.callback = callback;
		}
		isHit = true;
	}

	public void evaluate() {
		if(isHit) {
			callback.run();
		}
	}

	public void reset() {
		isHit = false;
	}
}
