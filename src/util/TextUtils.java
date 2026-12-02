package util;

import java.awt.*;
import java.awt.font.FontRenderContext;

public class TextUtils {

	public static int getAscent(Graphics g) {
		final char[] textContainingM = {'M'};
		final FontRenderContext frc = g.getFontMetrics().getFontRenderContext();
		return (int)
				g.getFont().layoutGlyphVector(
						frc,
						textContainingM,
					0,
						textContainingM.length,
						Font.LAYOUT_LEFT_TO_RIGHT
				).getPixelBounds(frc, 0, 0).getHeight();
	}
}
