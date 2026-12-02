package objects;

import code.Main;
import util.TextUtils;

import java.awt.*;
import java.util.TimerTask;

public class Timer {
	public int posX, posY;
	public Font font = Main.staatlichesFont.deriveFont(400f);
	public volatile boolean visible;
	public volatile int currentCount;
	java.util.Timer waiter = new java.util.Timer();

	public void onGraphicsInit(Graphics2D g) {
		g.setFont(font);
		posX = Main.container.getCenterX();
		posY = Main.container.getCenterY() + TextUtils.getAscent(g) / 2;
	}

	public void countDown() {
		visible = true;
		Main.running = false;
		currentCount = 3;
		for (int i = 2; i >= 0; i--) {
			final int g = i;
			waiter.schedule(new TimerTask() {
				@Override
				public void run() {
					currentCount = g;
					if(g == 0) {
						Main.running = true;
						visible = false;
						Main.roundStartTime = System.currentTimeMillis();
					}
				}
			}, (3 - i) * 500L);
		}
	}

	public void draw(Graphics2D g) {
		if(visible) {
			g.setColor(Color.WHITE);
			g.setFont(font);
			g.drawString(String.valueOf(currentCount), posX - getStringWidth(g, currentCount), posY);
		}
	}

	public int getStringWidth(Graphics2D g, int i) {
		return g.getFontMetrics().stringWidth(String.valueOf(i))/2;
	}
}
