package org.opensourcephysics.cabrillo.tracker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import org.opensourcephysics.display.DrawingPanel;
import org.opensourcephysics.display.Interactive;
import org.opensourcephysics.media.core.TPoint;

/**
 * A class to nudge selected TPoints in a TrackerPanel.
 * 
 * @author Doug Brown
 */
public class Nudger extends TPoint implements PropertyChangeListener {

	private static Path2D nudgeTriangle;
	private static int nudgeR = 25;
	private static final int UP=0, RIGHT=1, DOWN=2, LEFT=3;
	protected static Color fillColor;
	protected static Stroke stroke = new BasicStroke(0.7f);
	
	static {
    nudgeTriangle = new Path2D.Double();
    // nudgeV is at origin, points up
    nudgeTriangle.moveTo(0,  0);
    nudgeTriangle.lineTo(-nudgeR/2, nudgeR/2);
    nudgeTriangle.lineTo(nudgeR/2, nudgeR/2);
    nudgeTriangle.closePath();
    fillColor = new Color(150, 150, 150, 200);
	}
	
	private int panelID;
	private TFrame frame;
	private boolean available, isTrackMarking;
	private MyMouseListener myMouseListener;
	private int distFromPoint = 40, circleRadius = 15;
	private Ellipse2D.Double upCircle, rightCircle, downCircle, leftCircle;
	protected Color strokeColor;
	
	public Nudger(TrackerPanel panel) {
		panelID = panel.getID();
		frame = panel.getTFrame();
    myMouseListener = new MyMouseListener();
		upCircle = new Ellipse2D.Double();
		rightCircle = new Ellipse2D.Double();
		downCircle = new Ellipse2D.Double();
		leftCircle = new Ellipse2D.Double();		
    panel.addPropertyChangeListener(TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDTRACK, this);
    TTrack track = panel.getSelectedTrack();
    strokeColor = track==null? Color.WHITE: track.getColor();
	}
	
	private void nudge(int direction) {
		TrackerPanel panel = panel();
		TPoint pt = panel.getSelectedPoint();
		if (pt == null) return;
		double z = panel.getMagnification();	
		switch(direction) {
		case UP:
			pt.setXY(pt.getX(), pt.getY() - 1/z);
			break;
		case RIGHT:
			pt.setXY(pt.getX() + 1/z, pt.getY());
			break;
		case DOWN:
			pt.setXY(pt.getX(), pt.getY() + 1/z);
			break;
		case LEFT:
			pt.setXY(pt.getX() - 1/z, pt.getY());			
		}
		TFrame.repaintT(panel);
	}
	
	private boolean isNudgeable(TrackerPanel tp) {
		if (tp instanceof WorldTView.WorldPanel)
			return false;
		TTrack track = tp.getSelectedTrack();
		if (track == null || track.isDependent() || track.isLocked())
			return false;
		TPoint pt = tp.getSelectedPoint();
		if (pt == null)
			return false;
		if (Crosshair.isControl(pt))
			return false;
		return true;
	}
	
	private TrackerPanel panel() {
		return frame.getTrackerPanelForID(panelID);		
	}
	
	@Override
	public void draw(DrawingPanel panel, Graphics g) {
		if (!isAvailable() || isTrackMarking) return;
		TrackerPanel tp = (TrackerPanel)panel;
		if (!isNudgeable(tp)) return;
		
    Point p = tp.getSelectedPoint().getScreenPosition(tp);
    
		upCircle.setFrameFromCenter(p.x, p.y-2*circleRadius, p.x-circleRadius, p.y-3*circleRadius);
		rightCircle.setFrameFromCenter(p.x+2*circleRadius, p.y, p.x+circleRadius, p.y-circleRadius);
		downCircle.setFrameFromCenter(p.x, p.y+2*circleRadius, p.x-circleRadius, p.y+circleRadius);
		leftCircle.setFrameFromCenter(p.x-2*circleRadius, p.y, p.x-3*circleRadius, p.y-circleRadius);

    Graphics2D g2d = (Graphics2D) g;
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    AffineTransform transform = g2d.getTransform();
    Color mycolor = g2d.getColor();
    Stroke mystroke = g2d.getStroke();
    
    g2d.setStroke(stroke);
		
  	g2d.translate(p.getX(), p.getY()-distFromPoint);
  	g2d.setColor(fillColor);
    g2d.fill(nudgeTriangle);	 
  	g2d.setColor(strokeColor);
    g2d.draw(nudgeTriangle);	 
    
  	g2d.setTransform(transform);
  	g2d.translate(p.getX()+distFromPoint, p.getY());
  	g2d.rotate(Math.PI/2);
  	g2d.setColor(fillColor);
    g2d.fill(nudgeTriangle);	 
  	g2d.setColor(strokeColor);
    g2d.draw(nudgeTriangle);	 
    
  	g2d.setTransform(transform);
  	g2d.translate(p.getX(), p.getY()+distFromPoint);
  	g2d.rotate(Math.PI);
  	g2d.setColor(fillColor);
    g2d.fill(nudgeTriangle);	 
  	g2d.setColor(strokeColor);
    g2d.draw(nudgeTriangle);	 
    
  	g2d.setTransform(transform);
  	g2d.translate(p.getX()-distFromPoint, p.getY());
  	g2d.rotate(1.5*Math.PI);
  	g2d.setColor(fillColor);
    g2d.fill(nudgeTriangle);
  	g2d.setColor(strokeColor);
    g2d.draw(nudgeTriangle);	 
    
    // restore color, stroke and transform
  	g2d.setTransform(transform); 	
    g2d.setColor(mycolor);
    g2d.setStroke(mystroke);
	}	
	
	@Override
	public Interactive findInteractive(DrawingPanel panel, int xpix, int ypix) {
		TrackerPanel tp = (TrackerPanel)panel;
		if (!isAvailable() || !isNudgeable(tp)) return null;

		if (upCircle.contains(xpix, ypix)
				|| rightCircle.contains(xpix, ypix)
				|| downCircle.contains(xpix, ypix)
				|| leftCircle.contains(xpix, ypix)) {
			return this;			
		}
		return null;
	}

	public void setAvailable(boolean on) {
		available = on;
		TrackerPanel panel = panel();
		if (on) {
			// add myMouseListener before other mouseListeners
			MouseListener[] existing = panel.getMouseListeners();
	    for (MouseListener l : existing) {
	      panel.removeMouseListener(l);
	    }
	    panel.addMouseListener(myMouseListener);
	    for (MouseListener l : existing) {
	      panel.addMouseListener(l);
	    }			
			// add myMouseListener before other mouseMotionListeners
			MouseMotionListener[] others = panel.getMouseMotionListeners();
	    for (MouseMotionListener l : others) {
	      panel.removeMouseMotionListener(l);
	    }
	    panel.addMouseMotionListener(myMouseListener);
	    for (MouseMotionListener l : others) {
	      panel.addMouseMotionListener(l);
	    }			
			panel.addDrawable(this);
		}
		else {
			panel.removeMouseListener(myMouseListener);
			panel.removeMouseMotionListener(myMouseListener);
			panel.removeDrawable(this);
			panel.setMessage("");
		}
		TFrame.repaintT(panel);
	}
	
	public boolean isAvailable() {
		return available;
	}
	
	private class MyMouseListener extends MouseAdapter {
		
		@Override
		public void mousePressed(MouseEvent e) {
			TrackerPanel panel = panel();
			TTrack track = panel.getSelectedTrack();
			isTrackMarking = track != null && track.isMarking();
			if (isTrackMarking) return;
			
			TMouseHandler handler = panel.mouseHandler;
			if (panel.getSelectedPoint() == null
					|| handler == null) 
				return;
			
			if (upCircle.contains(e.getPoint())) {
				handler.ignoreMouseEvent = true;
				nudge(UP);
			}
			else if (rightCircle.contains(e.getPoint())) {
				handler.ignoreMouseEvent = true;
				nudge(RIGHT);
			}
			else if (downCircle.contains(e.getPoint())) {
				handler.ignoreMouseEvent = true;
				nudge(DOWN);
			}
			else if (leftCircle.contains(e.getPoint())) {
				handler.ignoreMouseEvent = true;
				nudge(LEFT);
			}
		}
		
		@Override
		public void mouseReleased(MouseEvent e) {
			isTrackMarking = false;
		}
		
		@Override
		public void mouseDragged(MouseEvent e) {
			if (isTrackMarking) return;
			TMouseHandler handler = panel().mouseHandler;
			Interactive iad = panel().getCurrentDraggable();
			if (handler != null && iad != panel().getSelectedPoint()) {
				handler.ignoreMouseEvent = true;
			}
		}

	}

	@Override
	public void propertyChange(PropertyChangeEvent e) {
		TTrack track = panel().getSelectedTrack();
		strokeColor = track==null? Color.WHITE: track.getColor();		
	}
	
}
