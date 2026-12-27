/*
 * The tracker package defines a set of video/image analysis tools
 * built on the Open Source Physics framework by Wolfgang Christian.
 *
 * Copyright (c) 2026 Douglas Brown, Wolfgang Christian, Robert M. Hanson
 *
 * Tracker is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 *
 * Tracker is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Tracker; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston MA 02111-1307 USA
 * or view the license online at <http://www.gnu.org/copyleft/gpl.html>
 *
 * For additional Tracker information and documentation, please see
 * <https://opensourcephysics.github.io/tracker-website/>.
 */
package org.opensourcephysics.cabrillo.tracker;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import org.opensourcephysics.media.core.TPoint;
import org.opensourcephysics.media.core.TemplateMatcher;

/**
 * Finds the best match of a template that may be rotated about a pivot point.
 * Angles are searched within a range about a center angle (zero, or an angle
 * predicted from previous matches). The search starts with a coarse angle step
 * and repeatedly divides the step by {@link #REFINE_FACTOR} around the best angle
 * found so far, until the step is smaller than {@link #RESOLUTION}. The angle
 * with the highest match peak is kept. Angles are in radians, counterclockwise
 * as seen on screen (the usual math convention with y up), relative to the
 * orientation of the unrotated template.
 *
 * @author Douglas Brown
 */
public class RotatedTemplateSearch {

	/** Angle resolution limit in degrees: refinement stops below this step */
	public static final double RESOLUTION = 0.2;
	/** Factor by which the angle step is reduced at each refinement */
	public static final int REFINE_FACTOR = 5;
	/** Largest initial angle step in degrees */
	public static final double MAX_INITIAL_STEP = 5;
	/** Maximum number of angles in the initial (coarse) pass, each side of center */
	public static final int MAX_COARSE_STEPS = 30;

	/** The best match angle in radians (0 if no match found) */
	public double angle;
	/** The best match location (top left of the rotated template), or null */
	public TPoint location;
	/** The peak width and height of the best match */
	public double[] widthAndHeight;
	/** The number of angles evaluated */
	public int evaluations;

	private TemplateMatcher matcher;
	private BufferedImage template, image;
	private Rectangle searchRect;
	private double pivotX, pivotY;
	private double bestHeight = Double.NEGATIVE_INFINITY;
	private double bestDegrees;
	private double minDegrees, maxDegrees;

	/**
	 * Searches for the best match over a range of template rotation angles.
	 *
	 * @param matcher       the template matcher
	 * @param template      the (unrotated) template image with transparent pixels
	 *                      outside the mask
	 * @param pivotX        the x position of the rotation pivot in template pixels
	 * @param pivotY        the y position of the rotation pivot in template pixels
	 * @param image         the image to search
	 * @param searchRect    the search rectangle
	 * @param centerDegrees the center of the angle range (degrees), e.g. 0 or a
	 *                      predicted angle
	 * @param rangeDegrees  the angle range (degrees) either side of the center
	 * @return the search result, with a null location if no match was found
	 */
	public static RotatedTemplateSearch search(TemplateMatcher matcher, BufferedImage template, double pivotX,
			double pivotY, BufferedImage image, Rectangle searchRect, double centerDegrees, double rangeDegrees) {
		RotatedTemplateSearch s = new RotatedTemplateSearch();
		s.matcher = matcher;
		s.template = template;
		s.image = image;
		s.searchRect = searchRect;
		s.pivotX = pivotX;
		s.pivotY = pivotY;
		double range = Math.max(0, rangeDegrees);
		s.minDegrees = centerDegrees - range;
		s.maxDegrees = centerDegrees + range;
		s.run(centerDegrees, range);
		return s;
	}

	private void run(double center, double range) {
		// choose initial step: about one pixel of motion at the template edge,
		// but no more than MAX_INITIAL_STEP and no fewer than MAX_COARSE_STEPS per side
		double radius = Math.max(1, Math.max(template.getWidth(), template.getHeight()) / 2.0);
		double step = Math.toDegrees(1 / radius);
		step = Math.min(step, MAX_INITIAL_STEP);
		step = Math.max(step, range / MAX_COARSE_STEPS);
		step = Math.min(step, Math.max(range, RESOLUTION)); // never wider than the range itself
		// coarse pass, nearest to center first so that ties favor the center
		evaluate(center);
		int steps = (int) Math.floor(range / step);
		for (int i = 1; i <= steps; i++) {
			evaluate(center + i * step);
			evaluate(center - i * step);
		}
		if (range > steps * step) { // include the exact limits
			evaluate(maxDegrees);
			evaluate(minDegrees);
		}
		// refine around the best angle (skipped for a perfect match)
		while (!Double.isInfinite(bestHeight) && step > RESOLUTION && range > 0) {
			double prevStep = step;
			step /= REFINE_FACTOR;
			double mid = bestDegrees;
			for (int k = 1; k < REFINE_FACTOR; k++) {
				double d = k * step;
				if (d >= prevStep)
					break;
				evaluate(mid + d);
				evaluate(mid - d);
			}
		}
		// restore matcher state (match image, peak data) to the best angle
		if (bestHeight > Double.NEGATIVE_INFINITY) {
			double best = bestDegrees;
			bestHeight = Double.NEGATIVE_INFINITY;
			evaluate(best);
			angle = Math.toRadians(best);
		}
		// leave the matcher holding the unrotated template (match results are unaffected)
		matcher.setTemplate(template);
	}

	private void evaluate(double degrees) {
		if (degrees < minDegrees - 1e-9 || degrees > maxDegrees + 1e-9)
			return; // outside the allowed range
		evaluations++;
		matcher.setTemplate(rotate(template, Math.toRadians(degrees)));
		TPoint p = matcher.getMatchLocation(image, searchRect, null, 0, 0, 0);
		if (p == null)
			return;
		double[] wh = matcher.getMatchWidthAndHeight();
		if (wh != null && wh[1] > bestHeight) {
			bestHeight = wh[1];
			bestDegrees = degrees;
			location = p;
			widthAndHeight = wh;
		}
	}

	/**
	 * Rotates a template about the pivot. Pixels rotated in from outside the
	 * template are transparent, and partially transparent pixels along the edge
	 * are made fully opaque or fully transparent so that they are either
	 * ignored by the matcher or matched at full weight.
	 */
	private BufferedImage rotate(BufferedImage src, double radians) {
		if (radians == 0)
			return src;
		int w = src.getWidth(), h = src.getHeight();
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.rotate(-radians, pivotX, pivotY); // counterclockwise on screen
		g.drawImage(src, 0, 0, null);
		g.dispose();
		int[] pixels = out.getRGB(0, 0, w, h, null, 0, w);
		for (int i = 0; i < pixels.length; i++) {
			int alpha = (pixels[i] >>> 24) & 0xff;
			pixels[i] = alpha < 128 ? 0 : pixels[i] | 0xff000000;
		}
		out.setRGB(0, 0, w, h, pixels, 0, w);
		return out;
	}

}
