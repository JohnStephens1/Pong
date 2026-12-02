package util;

import objects.Intersection;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class Collisions2DTest {

	@org.junit.jupiter.api.Test
	void getVectorIntersection() {
		final int asx = 0;
		final int asy = 1;
		final int aex = 3;
		final int aey = 2;
		final int adx = aex - asx;
		final int ady = aey - asy;

		final int bsx = 1;
		final int bsy = 2;
		final int bex = 2;
		final int bey = 0;
		final int bdx = bex - bsx;
		final int bdy = bey - bsy;

		final double eix = (double) 9 / 7;
		final double eiy = (double) 10 / 7;

		final Intersection intersection = new Intersection();
		Collisions2D.getVectorIntersection(
				asx, asy,
				adx, ady,
				bsx, bsy,
				bdx, bdy,
				() -> System.out.println("Callback triggered!"),
				intersection
		);
		System.out.println("Intersection actual: (" + intersection.x + "|" + intersection.y + ")");

		assertTrue(intersection.isHit, "Intersection should exist, but doesn't.");
		assertEquals((int) eix, intersection.x, "Intersection X is completely off.");
		assertEquals((int) eiy, intersection.y, "Intersection Y is completely off.");
	}
}