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
 * The template is rotated in a coarse series of steps, then refined with a
 * fine series of steps around the best coarse angle, and the angle with the
 * highest match peak is kept. Angles are in radians, counterclockwise as seen
 * on screen (the usual math convention with y up), relative to the
 * orientation of the unrotated template.
 *
 * @author Douglas Brown
 */
public class RotatedTemplateSearch {

	/** Coarse angle step in degrees */
	public static final double COARSE_STEP = 2;
	/** Fine angle step in degrees */
	public static final double FINE_STEP = 0.25;

	/** The best match angle in radians (0 if no match found) */
	public double angle;
	/** The best match location (top left of the rotated template), or null */
	public TPoint location;
	/** The peak width and height of the best match */
	public double[] widthAndHeight;

	private TemplateMatcher matcher;
	private BufferedImage template, image;
	private Rectangle searchRect;
	private double pivotX, pivotY;
	private double bestHeight = Double.NEGATIVE_INFINITY;
	private double bestDegrees;

	/**
	 * Searches for the best match over a range of template rotation angles.
	 *
	 * @param matcher    the template matcher
	 * @param template   the (unrotated) template image with transparent pixels
	 *                   outside the mask
	 * @param pivotX     the x position of the rotation pivot in template pixels
	 * @param pivotY     the y position of the rotation pivot in template pixels
	 * @param image      the image to search
	 * @param searchRect the search rectangle
	 * @param maxDegrees the maximum rotation angle (degrees) either side of zero
	 * @return the search result, with a null location if no match was found
	 */
	public static RotatedTemplateSearch search(TemplateMatcher matcher, BufferedImage template, double pivotX,
			double pivotY, BufferedImage image, Rectangle searchRect, double maxDegrees) {
		RotatedTemplateSearch s = new RotatedTemplateSearch();
		s.matcher = matcher;
		s.template = template;
		s.image = image;
		s.searchRect = searchRect;
		s.pivotX = pivotX;
		s.pivotY = pivotY;
		s.run(Math.max(0, maxDegrees));
		return s;
	}

	private void run(double maxDegrees) {
		// coarse search, nearest to zero first so that ties favor small angles
		int steps = (int) Math.floor(maxDegrees / COARSE_STEP);
		evaluate(0);
		for (int i = 1; i <= steps; i++) {
			evaluate(i * COARSE_STEP);
			evaluate(-i * COARSE_STEP);
		}
		if (maxDegrees > steps * COARSE_STEP) { // include the exact limits
			evaluate(maxDegrees);
			evaluate(-maxDegrees);
		}
		// fine search around the best coarse angle (skipped for a perfect match)
		if (!Double.isInfinite(bestHeight)) {
			double center = bestDegrees;
			for (double d = center - COARSE_STEP + FINE_STEP; d < center + COARSE_STEP; d += FINE_STEP) {
				if (Math.abs(d) <= maxDegrees)
					evaluate(d);
			}
		}
		// restore matcher state (match image, peak data) to the best angle
		if (bestHeight > Double.NEGATIVE_INFINITY) {
			bestHeight = Double.NEGATIVE_INFINITY;
			double best = bestDegrees;
			evaluate(best);
			angle = Math.toRadians(best);
		}
		// leave the matcher holding the unrotated template (match results are unaffected)
		matcher.setTemplate(template);
	}

	private void evaluate(double degrees) {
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
