package objects;

import code.Main;
import util.Side;
import util.TextAlignment;
import util.TextUtils;

import java.awt.*;

import static code.Main.staatlichesFont;

public class Score {
	private final static int MARGIN = 20;
	public static Font font;
	public static int fontAscent;

	public int count = 0;
	public Color color = Color.WHITE;
	public TextAlignment textAlignment;
	public int posX;
	public int posY;

	public Score(Side side) {
		this.posX = Main.container.getCenterX() - (CenterLine.STROKE_WIDTH / 2 + MARGIN) * (side == Side.LEFT ? 1 : -1);
		this.posY = Main.container.innerTop + MARGIN;
		textAlignment = side == Side.LEFT ? TextAlignment.RIGHT : TextAlignment.LEFT;
	}

	public static void onGraphicsInit(Graphics2D g) {
		font = staatlichesFont.deriveFont(54f);
		g.setFont(font);
		fontAscent = TextUtils.getAscent(g);
	}

	public void draw(Graphics2D g) {
		g.setColor(color);
		g.setFont(font);
		final String c = String.valueOf(count);
		g.drawString(c, textAlignment.getLeft(g, c, posX), posY + fontAscent);
	}

	public void increment() {
		count += 1;
	}
}
