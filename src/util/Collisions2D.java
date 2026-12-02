package util;

import objects.Intersection;

public class Collisions2D {
	private final static double ERROR_THRESHOLD = 1d / 10_000;

	public static boolean getLineIntersection(
			//		X			Y
			// Line 1
			double startAX, double startAY, // Point 1 (Startpunkt)
			double endAX, double endAY, // Point 2 (Endpunkt)
			// Line 2
			double startBX, double startBY, // Point 2 (Startpunkt)
			double endBX, double endBY, // Point 2 (Endpunkt)
			Procedure callback,
			// Reference to point in which to save intersection if exists
			Intersection intersection) {
		return getVectorIntersection(
				startAX, startAY, endAX - startAX, endAY - startAY,
				startBX, startBY, endBX - startBX, endBY - startBY,
				callback, intersection
		);
	}

	public static boolean getVectorIntersection(double startAX, double startAY, double differenceAX, double differenceAY,
												double startBX, double startBY, double differenceBX, double differenceBY,
												Procedure callback,
												Intersection intersection) {
		return getVectorIntersection(startAX, startAY, differenceAX, differenceAY,
				startBX, startBY, differenceBX, differenceBY, callback, intersection, false);
	}

	public static boolean getVectorIntersection(
			//		X			Y
			// Line 1
			double startAX, double startAY, // Point 1 (Ortsvektor)
			double differenceAX, double differenceAY, // Point 2 (Richtungsvektor)
			// Line 2
			double startBX, double startBY, // Point 2 (Ortsvektor)
			double differenceBX, double differenceBY, // Point 2 (Richtungsvektor)
			Procedure callback,
			// Reference to point in which to save intersection if exists
			Intersection intersection,
			boolean swapped) {
		// return (bsy - asy + bdy * (asx - bsx) / bdx) / ((1 / ady) - (adx * bdy / bdx));
		// return (startBY - startAY + differenceBY * (startAX - startBX) / differenceBX) / ((1 / differenceAY) - (differenceAX * differenceBY / differenceBX));
		if(differenceAY == 0 && differenceBY == 0)
			return false;
		if(differenceBX == 0) {
			if(differenceAX == 0)
				return false;
			return getVectorIntersection(
					startBX, startBY,
					differenceBX, differenceBY,
					startAX, startAY,
					differenceAX, differenceAY,
					callback,
					intersection,
					true
			);
		}
		final double factorA = (((startAY - startBY) - (differenceBY / differenceBX) * (startAX - startBX)) / (-differenceAY + (differenceBY / differenceBX) * differenceAX));
		if (factorA <= 0 + ERROR_THRESHOLD || factorA > 1 + ERROR_THRESHOLD) {
			return false;
		}
		final double factorB = (startAX - startBX + factorA * differenceAX) / differenceBX;
		if (factorB <= 0 + ERROR_THRESHOLD || factorB > 1 + ERROR_THRESHOLD) {
			return false;
		}
		intersection.registerCandidate(
				(int) Math.round(startAX + factorA * differenceAX),
				(int) Math.round(startAY + factorA * differenceAY),
				swapped ? factorB : factorA,
				callback
		);
		return true;
	}

	public static boolean pointIntersectsHitBox(int pointX, int pointY, int left, int right, int top, int bottom) {
		return left < pointX && pointX < right && top < pointY && pointY < bottom;
	}

	public static boolean pointIntersectsHitCircle(int pointX, int pointY, int circleX, int circleY, int radius) {
		return Math.sqrt(Math.pow(pointX - circleX, 2) + Math.pow(pointY - circleY, 2)) < radius;
	}


	public static void passMethodReference() {
		methodReceiver(Collisions2D::methodToBeSend);
	}

	public static void methodReceiver(Procedure callback) {
		callback.run();
	}

	public static void methodToBeSend() {
		System.out.println("Hello!");
	}


}
