package objects;

import code.Main;

import java.awt.*;
import java.awt.geom.AffineTransform;

public class CenterLine {
	public final static int STROKE_WIDTH = 3;
	public final static int DASH_LENGTH = 10;

	private final Stroke dashed;

	public CenterLine() {
		final float padding = ((Main.container.getInnerHeight() - DASH_LENGTH) % (2 * DASH_LENGTH)) / 2f;
		dashed = new BasicStroke(STROKE_WIDTH, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{DASH_LENGTH}, 2 * DASH_LENGTH - padding);
	}

	public void draw(Graphics2D g) {
		g.setStroke(dashed);
		final AffineTransform transform = g.getTransform();
		//noinspection ConstantConditions
		if(STROKE_WIDTH % 2 == 1)
			g.translate(-0.5, 0);
		g.drawLine(Main.container.getCenterX(), Main.container.innerTop, Main.container.getCenterX(), Main.container.innerBottom);
		g.setTransform(transform);
	}
}
