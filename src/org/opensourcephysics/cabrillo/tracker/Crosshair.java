package org.opensourcephysics.cabrillo.tracker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.Timer;

import org.opensourcephysics.display.DrawingPanel;
import org.opensourcephysics.display.Interactive;
import org.opensourcephysics.media.core.TPoint;
import org.opensourcephysics.tools.ResourceLoader;

/**
 * This is a marking tool that applies mouse or touch track-marking actions to a
 * crosshair at the center of an adjustable magnifier.
 * 
 * @author Doug Brown
 */
public class Crosshair extends TPoint implements PropertyChangeListener {

	private static Color paleBody, body, paleWhite, moreWhite, paleGray, darkGray;
	private static int outerR = 90, innerR = 30;
	private static int dialRadialWidth = 20, dialDegreeWidth = 90;
	private static int nudgeW = 25, nudgeR = 18, nudgeOffset = 1, centerR = 4, markerR = 16;
	private static Path2D nudgeTriangle;
	private static Image autoTrackImage;
	static {
		paleBody = new Color(200, 200, 200, 40);
		body = new Color(200, 200, 200, 80);
		paleWhite = new Color(255, 255, 255, 100);
		moreWhite = new Color(255, 255, 255, 150);
		paleGray = new Color(180, 180, 180, 100);
		darkGray = new Color(50, 50, 50, 200);
		nudgeTriangle = new Path2D.Double();
		// nudgeTriangle is at origin, points up
		nudgeTriangle.moveTo(0, 0);
		nudgeTriangle.lineTo(-nudgeW / 2, nudgeW / 2);
		nudgeTriangle.lineTo(nudgeW / 2, nudgeW / 2);
		nudgeTriangle.closePath();
		String imageFile = "/org/opensourcephysics/cabrillo/tracker/resources/images/autotrack_off.gif"; //$NON-NLS-1$
		autoTrackImage = ResourceLoader.getImage(imageFile);
	}
	private static final double TO_RADIANS = Math.PI / 180;
	private static final int UP = 0, RIGHT = 1, DOWN = 2, LEFT = 3;

	protected boolean nudging;
	protected Handle handle;
	protected Control marker;
	protected boolean refreshing, isMarking;

	private Ellipse2D.Double outerCircle, innerCircle, markerCircle;
	private Arc2D.Double innerArc, outerArc;
	private Ellipse2D.Double upCircle, rightCircle, downCircle, leftCircle;
	private int panelID;
	private TFrame frame;
	private ZoomControl zoomControl;
	private TPoint markedPoint;
	private Step markedStep;
	private boolean visible, wasOn, isOn;
	private double currentDialAngle; // ccw from +horizontal
	private Path2D dialSector, ringPath;
	private Stroke width1, width2, width3;
	private Point2D screenPt2D;
	private MyMouseListener myMouseListener;
	private double zoomFactor = 1, zoomPowerMax = 2, zoomPowerMin = 0;
	private Timer wasOnTimer;
	private String hint, selectedName;
	private JPopupMenu popup;
	private JMenuItem closeItem;
	private Timer noDragTimer;
	protected boolean noDragging;
	private Image markerImage;

	public Crosshair(TrackerPanel panel) {
		panelID = panel.getID();
		frame = panel.getTFrame();
		outerCircle = new Ellipse2D.Double();
		innerCircle = new Ellipse2D.Double();
		markerCircle = new Ellipse2D.Double();
		innerArc = new Arc2D.Double();
		outerArc = new Arc2D.Double();
		upCircle = new Ellipse2D.Double();
		rightCircle = new Ellipse2D.Double();
		downCircle = new Ellipse2D.Double();
		leftCircle = new Ellipse2D.Double();
		handle = new Handle();
		zoomControl = new ZoomControl();
		marker = new Control();
		screenPt2D = new Point2D.Double();
		ringPath = new Path2D.Double(Path2D.WIND_EVEN_ODD);
		dialSector = new Path2D.Double(Path2D.WIND_EVEN_ODD);
		width1 = new BasicStroke(1.0f);
		width2 = new BasicStroke(2.0f);
		width3 = new BasicStroke(3.0f);
		panel.addPropertyChangeListener(TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDTRACK, this);
		panel.addPropertyChangeListener(TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDPOINT, this);
		panel.addPropertyChangeListener(TrackerPanel.PROPERTY_TRACKERPANEL_STEPNUMBER, this);
		myMouseListener = new MyMouseListener();
		setZoomFactor(Math.pow(2, (zoomPowerMax - zoomPowerMin) / 2));

		wasOnTimer = new Timer(300, e -> {
			wasOn = false;
		});
		noDragTimer = new Timer(300, e -> {
			noDragging = false;
		});
		popup = new JPopupMenu();
		// Touch devices can create the crosshair while loading tracks, before
		// initialize() has added the background mat to the panel.
		TMat mat = panel.getMat();
		Rectangle rect = mat == null ? null : mat.getBounds();
		setXY((rect == null ? panel.getImageWidth() : rect.getWidth()) / 2,
				(rect == null ? panel.getImageHeight() : rect.getHeight()) / 2);
		closeItem = new JMenuItem();
		closeItem.addActionListener((e) -> {
			setVisible(false);
		});
	}

	@Override
	public void propertyChange(PropertyChangeEvent e) {
		if (!isVisible())
			return;
		TrackerPanel tp = panel();
		// typical sequence of selected points when marking:
		// handle-marker-markedPoint-null
		switch (e.getPropertyName()) {
		case TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDPOINT:
			Object selectedPoint = e.getNewValue();
			Object previousPoint = e.getOldValue();

			boolean wasActive = isActive(previousPoint);
			boolean wasMarkedPoint = (previousPoint != null && previousPoint == markedPoint);
			boolean wasSelected = (wasActive || wasMarkedPoint);

			boolean isActive = isActive(selectedPoint);
			boolean isMarkedPoint = (selectedPoint != null && selectedPoint == markedPoint);
			boolean isSelected = (isActive || isMarkedPoint);

			boolean isUnselected = wasActive && !isActive;

			wasOn = wasSelected;
			isOn = !isUnselected && (wasSelected || isSelected);

			if (wasSelected && isUnselected) { 
				// see if selected track is polygon RGBRegion,
				// and, if so, checkPolygonEditing()
				TTrack track = tp.getSelectedTrack();
				if (track != null && track.ttype == TTrack.TYPE_RGBREGION) {
					RGBRegion reg = (RGBRegion) track;
					if (reg.shapeType == RGBRegion.SHAPE_POLYGON) {
						RGBStep step = (RGBStep) reg.getStep(tp.getFrameNumber());
						if (step != null && !step.isPolygonClosed()) {
							reg.checkPolygonEditing();
						}
					}
				}
			}
			// set wasOn so this can be reselected when stepping quickly to new frame
			// but start timer to set wasOn false after short time so NOT reselected if not
			// on
			wasOnTimer.restart();
			if (selectedPoint != zoomControl) {
				TFrame.repaintT(tp);
			}
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_STEPNUMBER:
			// reselect the handle if this was on previously (a short time ago)
			if (wasOn) {
				tp.setSelectedPoint(handle);
			}
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDTRACK:
			setMarkedPoint(null);
			// if newly selected track is markable, turn on
			TTrack track = tp.getSelectedTrack();
			if (track != null) {
				isOn = true;
			}
		}
	}

	@Override
	public void draw(DrawingPanel panel, Graphics g) {
		if (!isVisible())
			return;
		if (panel instanceof WorldTView.WorldPanel)
			return;
		TrackerPanel tp = (TrackerPanel) panel;

		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		AffineTransform transform = g2d.getTransform();
		Color mycolor = g2d.getColor();
		Stroke mystroke = g2d.getStroke();

		TTrack track = tp.getSelectedTrack();
		Color strokeColor = track == null ? Color.WHITE : track.getColor();
		Point p = getScreenPosition(tp);
		AutoTracker at = tp.getAutoTracker(false);
		markerImage = at != null && at.getWizard().isVisible()? autoTrackImage: null;

		// refresh ring path and fill it
		outerCircle.setFrameFromCenter(p.x, p.y, p.x - outerR, p.y - outerR);
		innerCircle.setFrameFromCenter(p.x, p.y, p.x - innerR, p.y - innerR);
		ringPath.reset();
		ringPath.append(outerCircle, false);
		ringPath.append(innerCircle, false);

		g2d.setColor(isOn ? body : paleBody);
		g2d.fill(ringPath);

		if (isOn) {
			// draw marker circle and target if track is selected
			if (track != null && !track.isDependent() && !track.isLocked()) {
				markerCircle.setFrameFromCenter(p.x, p.y + innerR + markerR + 2, p.x - markerR,
						p.y + innerR + 2 * markerR + 2);
				g2d.setColor(paleGray);
				g2d.fill(markerCircle);
				g2d.setColor(strokeColor);
				g2d.setStroke(width1);
				g2d.setStroke(Nudger.stroke);
				g2d.draw(markerCircle);
				
        // if autotrack image is not null, paint it centered in markerCircle
        if (markerImage != null) {
            int imgW = markerImage.getWidth(null);
            int imgH = markerImage.getHeight(null);
            if (imgW > 0 && imgH > 0) {
                int imgX = (int) Math.round(markerCircle.getCenterX() - imgW / 2.0);
                int imgY = (int) Math.round(markerCircle.getCenterY() - imgH / 2.0);
                g2d.drawImage(markerImage, imgX, imgY, null);
            }
        }

			}

			// draw dial and video if video is not null and visible
			if (tp.getVideo() != null && tp.getVideo().isVisible()) {
				int ang = (180 - dialDegreeWidth) / 2;
				refreshSector(dialSector, p, ang, dialDegreeWidth, dialRadialWidth);
				g2d.setColor(paleGray);
				g2d.fill(dialSector);
				g2d.setColor(Color.WHITE);
				g2d.setStroke(width1);
				g2d.draw(dialSector);

				// draw dial indicator
				int x1 = (int) (p.getX() + (innerR + 3) * Math.cos(currentDialAngle));
				int y1 = (int) (p.getY() - (innerR + 3) * Math.sin(currentDialAngle));
				int x2 = (int) (p.getX() + (innerR + dialRadialWidth - 3) * Math.cos(currentDialAngle));
				int y2 = (int) (p.getY() - (innerR + dialRadialWidth - 3) * Math.sin(currentDialAngle));
				g2d.setColor(darkGray);
				g2d.setStroke(width3);
				g2d.drawLine(x1, y1, x2, y2);
				g2d.setColor(Color.WHITE);
				g2d.setStroke(width1);
				g2d.drawLine(x1, y1, x2, y2);

				// draw the magnified video image
				BufferedImage image = tp.getVideo().getImage();
				// get a new Graphics2D for the lens
				Graphics2D lensG2d = (Graphics2D) g2d.create();

				// apply the circular clip
				lensG2d.setClip(innerCircle);

				// set up the transformation matrix
				toScreen.transform(this, screenPt2D);
				lensG2d.translate(screenPt2D.getX(), screenPt2D.getY());
				double scale = getZoomFactor() * tp.getMagnification();
				lensG2d.scale(scale, scale);
				lensG2d.translate(-this.x, -this.y);

				// draw the image
				lensG2d.drawImage(image, 0, 0, null);
				lensG2d.dispose();
			}

			// draw crosshair with light outline
			g2d.setColor(moreWhite);
			g2d.setStroke(width2);
			g2d.drawLine(p.x - innerR + 2, p.y, p.x - centerR - 2, p.y);
			g2d.drawLine(p.x + centerR + 2, p.y, p.x + innerR - 2, p.y);
			g2d.drawLine(p.x, p.y + innerR - 2, p.x, p.y + centerR + 2);
			g2d.drawLine(p.x, p.y - centerR - 2, p.x, p.y - innerR + 2);
			g2d.setColor(darkGray);
			g2d.setStroke(width1);
			g2d.drawLine(p.x - innerR, p.y, p.x - centerR, p.y);
			g2d.drawLine(p.x + centerR, p.y, p.x + innerR, p.y);
			g2d.drawLine(p.x, p.y + innerR, p.x, p.y + centerR);
			g2d.drawLine(p.x, p.y - centerR, p.x, p.y - innerR);

			// set up nudging circles
			upCircle.setFrameFromCenter(p.x, p.y - outerR + nudgeOffset + 4, p.x - nudgeR,
					p.y - outerR - nudgeR + nudgeOffset + 4);
			rightCircle.setFrameFromCenter(p.x + outerR - nudgeOffset - 4, p.y, p.x + outerR - nudgeOffset - nudgeR - 4,
					p.y - nudgeR);
			downCircle.setFrameFromCenter(p.x, p.y + outerR - nudgeOffset - 4, p.x - nudgeR,
					p.y + outerR - nudgeOffset - nudgeR - 4);
			leftCircle.setFrameFromCenter(p.x - outerR + nudgeOffset + 4, p.y, p.x - outerR + nudgeOffset - nudgeR + 4,
					p.y - nudgeR);

			g2d.setStroke(Nudger.stroke);

			g2d.translate(upCircle.getCenterX(), upCircle.getCenterY() - 4);
			g2d.setColor(Nudger.fillColor);
			g2d.fill(nudgeTriangle);
			g2d.setColor(strokeColor);
			g2d.draw(nudgeTriangle);

			g2d.setTransform(transform);
			g2d.translate(rightCircle.getCenterX() + 4, rightCircle.getCenterY());
			g2d.rotate(Math.PI / 2);
			g2d.setColor(Nudger.fillColor);
			g2d.fill(nudgeTriangle);
			g2d.setColor(strokeColor);
			g2d.draw(nudgeTriangle);

			g2d.setTransform(transform);
			g2d.translate(downCircle.getCenterX(), downCircle.getCenterY() + 4);
			g2d.rotate(Math.PI);
			g2d.setColor(Nudger.fillColor);
			g2d.fill(nudgeTriangle);
			g2d.setColor(strokeColor);
			g2d.draw(nudgeTriangle);

			g2d.setTransform(transform);
			g2d.translate(leftCircle.getCenterX() - 4, leftCircle.getCenterY());
			g2d.rotate(1.5 * Math.PI);
			g2d.setColor(Nudger.fillColor);
			g2d.fill(nudgeTriangle);
			g2d.setColor(strokeColor);
			g2d.draw(nudgeTriangle);
		}

		// restore transform, clip
		g2d.setTransform(transform);
		g2d.setClip(null);

		// draw inner/outer edges
		g2d.setColor(isOn ? Color.WHITE : paleWhite);
		g2d.draw(outerCircle);
		g2d.draw(innerCircle);

		// restore color, stroke
		g2d.setColor(mycolor);
		g2d.setStroke(mystroke);

		// draw marked step last
		if (markedStep != null) {
			markedStep.draw(panel, g2d);
		}
	}

	@Override
	public double getXMin() {
		return outerCircle.getMinX();
	}

	@Override
	public double getXMax() {
		return outerCircle.getMaxX();
	}

	@Override
	public double getYMin() {
		return outerCircle.getMinY();
	}

	@Override
	public double getYMax() {
		return outerCircle.getMaxY();
	}

	@Override
	public Interactive findInteractive(DrawingPanel panel, int xpix, int ypix) {
		if (!isVisible())
			return null;
		setNudging(false);
		TrackerPanel tp = (TrackerPanel) panel;
		if (isOn && markerCircle.contains(xpix, ypix) && tp.getSelectedTrack() != null
				&& !tp.getSelectedTrack().isDependent()) {
			refreshing = false;
			hint = TrackerRes.getString("Crosshair.Marker.Hint");
			selectedName = " " + TrackerRes.getString("Crosshair.Marker.Name");
			return marker;
		}

		if (dialSector.contains(xpix, ypix)) {
			refreshing = true;
			zoomControl.setScreenPosition(xpix, ypix, tp);
			refreshing = false;
			hint = isOn ? TrackerRes.getString("Crosshair.Zoom.Hint") : TrackerRes.getString("Crosshair.Handle.Hint");
			selectedName = isOn ? " " + TrackerRes.getString("Crosshair.Zoom.Name") : "";
			return zoomControl;
		}

		boolean isIncompleteTape = tp.getSelectedTrack() != null
				&& tp.getSelectedTrack().ttype == TTrack.TYPE_TAPEMEASURE;
		if (isIncompleteTape) {
			TapeMeasure tape = (TapeMeasure) tp.getSelectedTrack();
			isIncompleteTape = tape.isIncomplete;
		}

		if (upCircle.contains(xpix, ypix) || rightCircle.contains(xpix, ypix) || downCircle.contains(xpix, ypix)
				|| leftCircle.contains(xpix, ypix)) {
			refreshing = true;
			handle.setScreenPosition(xpix, ypix, tp);
			refreshing = false;
			setNudging(true);
			hint = isOn ? TrackerRes.getString("Crosshair.Nudge.Hint") : TrackerRes.getString("Crosshair.Handle.Hint");
			selectedName = isOn ? " " + TrackerRes.getString("Crosshair.Nudge.Name") : "";
			return handle;
		}

		if (outerCircle.contains(xpix, ypix) && !isIncompleteTape) {
			refreshing = true;
			handle.setScreenPosition(xpix, ypix, tp);
			refreshing = false;
			hint = tp.getSelectedTrack() != null ? TrackerRes.getString("Crosshair.Handle.Hint")
					: TrackerRes.getString("Crosshair.NoSelectedTrack.Hint");
			selectedName = "";
			return handle;
		}
		return null;
	}

	private static boolean isControl(Interactive p) {
		return (p instanceof Control);
	}

	static void handle(TPoint selectedPoint, InputEvent e, double dx, double dy) {
		((Crosshair.Handle)selectedPoint).getCrosshair().handle(e, dx, dy);
	}

	static Crosshair getCrosshair(Interactive p) {
		return (isControl(p) ? ((Control) p).getCrosshair() : null);
	}

	static String getMessage(Interactive p) {
		Crosshair c = getCrosshair(p);
		return (c == null ? null : c.getMessage());
	}

	static JPopupMenu getPopop(Interactive p) {
		Crosshair c = getCrosshair(p);
		return (c == null ? null : c.getPopup());
	}

	static boolean isOn(Interactive p) {
		Crosshair c = getCrosshair(p);
		return (c != null && c.isOn());
	}

	/**
	 * assumes p has been checked to be a Control
	 * 
	 * @param p
	 * @return  marked point
	 */
	static TPoint getMarkedPoint(Interactive p) {
		return getCrosshair(p).getMarkedPoint();
	}

	boolean contains(MouseEvent e) {
		return outerCircle.contains(e.getX(), e.getY());
	}

	boolean isNudging() {
		return nudging;
	}

	void setVisible(boolean vis) {
		visible = vis;
		TrackerPanel tp = panel();
		if (vis) {
			tp.addMouseListener(myMouseListener);
			tp.addMouseMotionListener(myMouseListener);
			tp.addDrawable(this);
			isOn = true;
			tp.setSelectedPoint(handle);
		} else {
			tp.removeMouseListener(myMouseListener);
			tp.removeMouseMotionListener(myMouseListener);
			tp.removeDrawable(this);
			tp.setMessage("");
			isOn = false;
			TPoint p = tp.getSelectedPoint();
			if (p == handle || p == marker)
				tp.setSelectedPoint(null);
			markedPoint = null;
			isMarking = false;
			noDragging = false;
		}
		TFrame.repaintT(tp);
	}

	boolean isVisible() {
		return visible;
	}

	boolean isMarking() {
		return isMarking;
	}

	boolean isOn() {
		return isOn;
	}

	void setMarkedPoint(TPoint p) {
		if (p == markedPoint)
			return;
		markedPoint = p;
		markedStep = null;
		TrackerPanel tp = panel();
		if (p != null) {
			tp.setSelectedPoint(p);
			TTrack track = tp.getSelectedTrack();
			if (track != null) {
				markedStep = track.getStep(p, tp);
			}
		}
		frame.getTrackBar(panelID, true).refresh();
		TFrame.repaintT(tp);
	}

	private void setNudging(boolean isNudging) {
		if (isNudging != nudging) {
			nudging = isNudging;
			TFrame.repaintT(panel());
		}
	}

	private void startNoDrag() {
		noDragging = true;
		noDragTimer.restart();
	}

	private TrackerPanel panel() {
		return frame.getTrackerPanelForID(panelID);
	}

	private boolean isActive(Object o) {
		return (o == marker || o == handle || o == zoomControl);
	}

	private JPopupMenu getPopup() {
		popup.removeAll();
		// add items
		closeItem.setText(TrackerRes.getString("Crosshair.Popup.Menuitem.Hide")); //$NON-NLS-1$
		popup.add(closeItem);
		return popup;
	}

	private String getMessage() {
		return (isVisible() ? TrackerRes.getString("TMenuBar.MenuItem.Crosshair") + selectedName + " (" + hint + ")" : "");
	}

	private TPoint getMarkedPoint() {
		return markedPoint;
	}

	/**
	 * Refreshes the path for a dial or marking sector.
	 *
	 * @param path   the path to refresh
	 * @param center screen position of center
	 * @param start  the start angle in degrees ccw from horizontal right
	 * @param ang    the sweep angle in degrees
	 */
	private void refreshSector(Path2D path, Point center, double start, double ang, int radialW) {
		outerArc.setArcByCenter(center.x, center.y, innerR + radialW, start, ang, Arc2D.OPEN);
		innerArc.setArcByCenter(center.x, center.y, innerR, start + ang, -ang, Arc2D.OPEN);
		path.reset();
		path.append(outerArc, true);
		path.append(innerArc, true);
		path.closePath();
	}

	private void nudge(TPoint pt, int direction) {
		TrackerPanel tp = panel();
		double z = tp.getMagnification();
		z *= tp.getVideo() != null && tp.getVideo().isVisible() ? getZoomFactor() : 1;
		switch (direction) {
		case UP:
			pt.setXY(pt.getX(), pt.getY() - 1 / z);
			break;
		case RIGHT:
			pt.setXY(pt.getX() + 1 / z, pt.getY());
			break;
		case DOWN:
			pt.setXY(pt.getX(), pt.getY() + 1 / z);
			break;
		case LEFT:
			pt.setXY(pt.getX() - 1 / z, pt.getY());
		}
		setMarkedPoint(null);
		TFrame.repaintT(tp);
	}

	private double getZoomFactor() {
		return zoomFactor;
	}

	protected double getZoomFactor(double dialAngle) {
		double dialDegrees = dialAngle / TO_RADIANS;
		double dialStartDegrees = (180 + dialDegreeWidth) / 2;
		double powerFraction = (dialStartDegrees - dialDegrees) / dialDegreeWidth;
		double power = powerFraction * (zoomPowerMax - zoomPowerMin);
		power = Math.max(Math.min(power, zoomPowerMax), zoomPowerMin);
		return Math.pow(2, power);
	}

	protected void setZoomFactor(double zoom) {
		zoomFactor = Math.max(zoom, Math.pow(2, zoomPowerMin));
		zoomFactor = Math.min(zoomFactor, Math.pow(2, zoomPowerMax));
		// set dial angle
		double powerFraction = (Math.log(zoomFactor) / (Math.log(2)) / (zoomPowerMax - zoomPowerMin));
		double dialStartDegrees = (180 + dialDegreeWidth) / 2;
		double dialAngleDegrees = dialStartDegrees - powerFraction * dialDegreeWidth;
		currentDialAngle = dialAngleDegrees * TO_RADIANS;
		TFrame.repaintT(panel());
	}

	protected class Control extends TPoint {

		Crosshair getCrosshair() {
			return Crosshair.this;
		}
		
		@Override
		public String toString() {
			String s = this == marker ? "marker " : this == handle ? "handle " : "zoom ";
			return s + super.toString();
		}

	}

	/**
	 * 
	 * @author hanso
	 *
	 */
	protected class Handle extends Control {

		/**
		 * Overrides TPoint setXY method to move the target.
		 *
		 * @param x the x coordinate
		 * @param y the y coordinate
		 */
		@Override
		public void setXY(double x, double y) {
			// first move this handle
			double dx = x - getX();
			double dy = y - getY();
			setLocation(x, y);
			// move the target and markedPoint unless refreshing
			if (!refreshing && !nudging)
				setMarkedPointPositionRelative(dx, dy);
		}
	}

	protected class ZoomControl extends Control {

		/**
		 * Overrides TPoint setXY method to set the zoomFactor.
		 *
		 * @param x the x coordinate
		 * @param y the y coordinate
		 */
		@Override
		public void setXY(double x, double y) {
			setLocation(x, y);
			if (!refreshing) {
				// change the zoomFactor
				// get dial angle from TPoints, but subtract from pi to flip y-axis
				double ang = Math.PI - angle(Crosshair.this);
				if (ang > 3 * Math.PI / 2)
					ang = 0;
				setZoomFactor(getZoomFactor(ang));
			}
		}

	}

	protected class MyMouseListener extends MouseAdapter {

		@Override
		public void mousePressed(MouseEvent e) {
			doMousePressed(e);
		}

		@Override
		public void mouseReleased(MouseEvent e) {
			isMarking = false;
			noDragging = false;
		}

		@Override
		public void mouseMoved(MouseEvent e) {
			doMouseMoved(e.getX(), e.getY());
		}

		@Override
		public void mouseDragged(MouseEvent e) {
			doMouseDragged();
		}

	}

	private MouseEvent getTranslatedEvent(MouseEvent e) {
		// return a copy of the event with target screen position
		Point p = getScreenPosition(panel());
		e = new MouseEvent(panel(), e.getID(), e.getWhen(), e.getModifiersEx(), p.x, // target x position
				p.y, // target y position
				e.getClickCount(), e.isPopupTrigger(), e.getButton());
 		return e;
	}

	protected void setMarkedPointPositionRelative(double dx, double dy) {
		TrackerPanel tp = panel();
		setXY(getX() + dx, getY() + dy);
		// move the markedPoint if marking
		if (!isMarking) {
			setMarkedPoint(null);
			return;
		}
		if (markedPoint == null)
			return;
		if (tp.getSelectedTrack() != null && tp.getSelectedTrack().ttype == TTrack.TYPE_TAPEMEASURE) {
			TapeMeasure tape = (TapeMeasure) tp.getSelectedTrack();
			TapeStep step = (TapeStep) tape.getStep(tp.getFrameNumber());
			if (step != null) {
				markedPoint = step.getEnd2();
			}
		}
		markedPoint.setLocation(this);
	}

	protected void doMouseDragged() {
		// this runs AFTER TMouseHandler
		if (markedPoint != null && !noDragging) {
			// markedPoint may have been dragged by TMouseHandler
			markedPoint.setXY(getX(), getY());
			markedPoint.showCoordinates(panel());
		}
	}

	protected void doMouseMoved(int ex, int ey) {
		TrackerPanel tp = panel();
		// set end position of incomplete TapeMeasure
		if (tp.getSelectedTrack() != null && tp.getSelectedTrack().ttype == TTrack.TYPE_TAPEMEASURE) {
			TapeMeasure tape = (TapeMeasure) tp.getSelectedTrack();
			if (tape.isIncomplete) {
				// move the handle to mouse (also moves target), move end2 to (this) target
				// this call refreshes the position of end2 but leaves tape incomplete
				double x = tp.getMouseX();
				double y = tp.getMouseY();
				handle.setXY(x, y);
				tape.createStep(tp.getFrameNumber(), 0, 0, ex, ey);
			}
		}
	}

	protected void doMousePressed(MouseEvent e) {
		TrackerPanel tp = panel();
		if (isMarking) {
			// this runs AFTER TMouseHandler has marked a point
			if (markedPoint != null) {
				startNoDrag();
				if (tp.getSelectedTrack() != null && tp.getSelectedTrack().ttype == TTrack.TYPE_TAPEMEASURE) {
					if (markedStep != null) {
						markedPoint = ((TapeStep) markedStep).getEnd2();
					}
				}
				markedPoint.setXY(getX(), getY());
				markedPoint.showCoordinates(tp);
			}
			return;
		}

		// reset markedPoint
		setMarkedPoint(null);
		if (dialSector.contains(e.getX(), e.getY())) {
			zoomControl.setXY(zoomControl.getX(), zoomControl.getY());
			return;
		} 
		if (tp.getSelectedPoint() == marker && markerCircle.contains(e.getX(), e.getY())) {
			// set marking true and dispatch a new translated event
			try {
				isMarking = true;
				tp.dispatchEvent(getTranslatedEvent(e)); // sets trackerPanel.mouseHandler.crosshair to null
			} finally {
				// refresh handle and select it
				refreshing = true;
				handle.setScreenPosition(e.getX(), e.getY(), tp);
				refreshing = false;
				tp.setSelectedPoint(handle);
			}
			return;
		} 
		doNudge(this, e.getX(), e.getY());
	}

	protected void doNudge(Crosshair crosshair, int x, int y) {
		if (upCircle.contains(x, y)) {
			nudge(crosshair, UP);
		} else if (rightCircle.contains(x, y)) {
			nudge(crosshair, RIGHT);
		} else if (downCircle.contains(x, y)) {
			nudge(crosshair, DOWN);
		} else if (leftCircle.contains(x, y)) {
			nudge(crosshair, LEFT);
		}
	}

	protected void handle(InputEvent e, double dx, double dy) {		
		Point p = getScreenPosition(panel());	
		double xt = getX();
		double yt = getY();
		double z = getZoomFactor();
		p.setLocation(p.x + dx, p.y + dy);
		setScreenPosition(p.x, p.y, panel(), e);
		double diffx = getX() - xt;
		double diffy = getY() - yt;
		setLocation(xt + diffx/z, yt + diffy/z);
	}

	@Override
	public String toString() {
		return "Crosshair";
	}
}
