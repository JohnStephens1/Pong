package code;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferStrategy;

public class Frame extends JFrame {
	public static final int THICK_PADDING = 31;
	public static final int THIN_PADDING = 8;

	private BufferStrategy bs;

	public void init() {
		createBufferStrategy(2);
		bs = getBufferStrategy();
		final Graphics g = bs.getDrawGraphics();
		Main.onGraphicsInit((Graphics2D) g);
		g.dispose();
	}

	public void refresh() {
		draw(bs.getDrawGraphics());
		bs.show();
	}

	public void draw(Graphics graphics) {
		final Graphics2D g = (Graphics2D) graphics;
		g.translate(THIN_PADDING, THICK_PADDING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Background
		g.fillRect(0, 0, getWidth(), getHeight());
		Main.onDraw(g);
		g.dispose();
	}

	public int getCanvasWidth() {
		int width = getWidth();
		width -= 2*THIN_PADDING;
		return width;
	}

	public int getCanvasHeight() {
		int height = getHeight();
		height -= THIN_PADDING + THICK_PADDING;
		return height;
	}
}
