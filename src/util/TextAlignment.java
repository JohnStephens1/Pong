package util;

import java.awt.*;

public enum TextAlignment {
	LEFT, CENTER, RIGHT;

	public int getLeft(Graphics2D g, String text, int x) {
		return switch (this) {
			case LEFT -> x;
			case CENTER -> x - g.getFontMetrics().stringWidth(text)/2;
			case RIGHT -> x - g.getFontMetrics().stringWidth(text);
		};
	}
}
