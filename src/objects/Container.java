package objects;

import code.Main;

import java.awt.*;

public class Container {
	private final Stroke stroke = new BasicStroke(Main.CONTAINER_THICCNESS);
	public Color color = Color.WHITE;
	public int left;
	public int right;
	public int top;
	public int bottom;
	public int width;
	public int height;

	public int innerTop;
	public int innerBottom;
	public int innerLeft;
	public int innerRight;

	public Container(int left, int top, int width, int height) {
		this.left = left;
		this.top = top;
		this.right = left + width;
		this.bottom = top + height;
		this.width = width;
		this.height = height;
		this.innerTop = top + (int) Math.round(Main.CONTAINER_THICCNESS / 2d);
		this.innerBottom = bottom - Main.CONTAINER_THICCNESS / 2;
		this.innerLeft = left + (int) Math.round(Main.CONTAINER_THICCNESS / 2d);
		this.innerRight = right - Main.CONTAINER_THICCNESS / 2;
	}

	public void draw(Graphics2D g) {
		g.setColor(color);
		g.setStroke(stroke);
		g.drawRect(left, top, width, height);
	}

	public int getInnerHeight() {
		return height - Main.CONTAINER_THICCNESS;
	}

	public int getCenterX() {
		return innerLeft + width / 2;
	}

	public int getCenterY() {
		return innerTop + height / 2;
	}
}