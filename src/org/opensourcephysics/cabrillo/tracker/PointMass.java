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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.TreeSet;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.opensourcephysics.cabrillo.tracker.WorldTView.WorldPanel;
import org.opensourcephysics.controls.XML;
import org.opensourcephysics.controls.XMLControl;
import org.opensourcephysics.controls.XMLControlElement;
import org.opensourcephysics.display.DatasetManager;
import org.opensourcephysics.display.DrawingPanel;
import org.opensourcephysics.display.Interactive;
import org.opensourcephysics.display.OSPRuntime;
import org.opensourcephysics.display.TeXParser;
import org.opensourcephysics.media.core.DecimalField;
import org.opensourcephysics.media.core.ImageCoordSystem;
import org.opensourcephysics.media.core.NumberField;
import org.opensourcephysics.media.core.TPoint;
import org.opensourcephysics.media.core.Trackable;
import org.opensourcephysics.media.core.Video;
import org.opensourcephysics.media.core.VideoClip;
import org.opensourcephysics.media.core.VideoPlayer;
import org.opensourcephysics.tools.FontSizer;

/**
 * A PointMass tracks the position, velocity and acceleration of a point mass.
 *
 * @author Douglas Brown
 */
@SuppressWarnings("serial")
public class PointMass extends TTrack {

	@Override
	public String[] getFormatVariables() {
		return formatVariables;
	}

	@Override
	public Map<String, String[]> getFormatMap() {
		return formatMap;
	}

	@Override
	public Map<String, String> getFormatDescMap() {
		return formatDescriptionMap;
	}

	@Override
	public String getBaseType() {
		return "PointMass";
	}

	@Override
	public String getVarDimsImpl(String v) {
		String[] vars = dataVariables;
		String[] names = formatVariables;

		if (vars[26].equals(v) 
		//		|| names[0].equals(v) same as vars[26]
				) 
		{ // mass
			return "M"; //$NON-NLS-1$
		}
		if (vars[1].equals(v) || vars[2].equals(v) || vars[3].equals(v) 
				|| vars[24].equals(v) || names[2].equals(v)) { // position
			return "L"; //$NON-NLS-1$
		}
		// 4 THETA
		if (vars[5].equals(v) || vars[6].equals(v) || vars[7].equals(v) 
		//		|| names[3].equals(v) same as vars[7]
				) { // velocity
			return "L/T"; //$NON-NLS-1$
		}
		// 8 THETA
		if (vars[9].equals(v) || vars[10].equals(v) || vars[11].equals(v) 
		//		|| names[4].equals(v)  same as vars[11]
				) { // acceleration
			return "L/TT"; //$NON-NLS-1$
		}
		// 12, 13  THETA
		if (vars[14].equals(v) 
		//		|| names[8].equals(v)  same
				) { // omega
			return "A/T"; //$NON-NLS-1$
		}
		if (vars[15].equals(v)
		//		|| names[9].equals(v) same
				) { // alpha
			return "A/TT"; //$NON-NLS-1$
		}
		if (vars[16].equals(v) || vars[17].equals(v)) { // step and frame
			return "I"; //$NON-NLS-1$
		}
		if (vars[18].equals(v) || vars[19].equals(v) || vars[20].equals(v) 
		//		|| names[5].equals(v) same as vars[20]
				) { // momentum
			return "ML/T"; //$NON-NLS-1$
		}
		// 21  THETA
		if (vars[22].equals(v) || vars[23].equals(v) || names[10].equals(v)) { // pixel positions
			return "P"; //$NON-NLS-1$
		}
		// 24 see above
		if (vars[25].equals(v) 
		//		|| names[11].equals(v) same
				) { // KE
			return "MLL/TT"; //$NON-NLS-1$
		}
		if (names[6].equals(v) || (vars = getVariablesFromFormatterDisplayName(names[6]))[0].equals(v)
				|| vars[1].equals(v) || vars[2].equals(v) || names[6].equals(v)) { // net force
			return "ML/TT"; //$NON-NLS-1$
		}
		return null;
	}

	// static constants
	protected static final int FINITE_DIFF = 0;
	protected static final int BOUNCE_DETECT = 1;
	protected static final int FINITE_DIFF_VSPILL2 = 2;
	protected static final double MINIMUM_MASS = 1E-30;

	// static fields
	protected final static Derivative vDeriv = new FirstDerivative();
	protected final static Derivative aDeriv = new SecondDerivative();
	protected final static BounceDerivatives bounceDerivs = new BounceDerivatives();
	protected final static String[] dataVariables = new String[] { 
			"t", //$NON-NLS-1$ 0
			"x", //$NON-NLS-1$ 1
			"y", //$NON-NLS-1$ 2
			"r", //$NON-NLS-1$ 3
			Tracker.THETA + "_{r}", //$NON-NLS-1$ 4
			"v_{x}", //$NON-NLS-1$ 5
			"v_{y}", //$NON-NLS-1$ 6
			"v", //$NON-NLS-1$ 7
			Tracker.THETA + "_{v}", //$NON-NLS-1$ 8
			"a_{x}", //$NON-NLS-1$ 9
			"a_{y}", //$NON-NLS-1$ 10
			"a", //$NON-NLS-1$ 11
			Tracker.THETA + "_{a}", //$NON-NLS-1$ 12
			Tracker.THETA, // 13
			TeXParser.parseTeX("$\\omega$"), //$NON-NLS-1$ 14
			TeXParser.parseTeX("$\\alpha$"), //$NON-NLS-1$ 15
			"step", //$NON-NLS-1$ 16
			"frame", //$NON-NLS-1$ 17
			"p_{x}", //$NON-NLS-1$ 18
			"p_{y}", //$NON-NLS-1$ 19
			"p", //$NON-NLS-1$ 20
			Tracker.THETA + "_{p}", //$NON-NLS-1$ 21
			"pixel_{x}", //$NON-NLS-1$ 22
			"pixel_{y}", //$NON-NLS-1$ 23
			"L", //$NON-NLS-1$ 24
			"K", //$NON-NLS-1$ 25
			"m", //$NON-NLS-1$ 26

	}; // used for data, tables
	protected final static String[] fieldVariables = new String[] { 
			dataVariables[26], // 0
			dataVariables[0], // 1
			dataVariables[1], // 2
			dataVariables[2], // 3
			dataVariables[3], // 4
			dataVariables[4], // 5
			dataVariables[5], // 6
			dataVariables[6], // 7
			dataVariables[7], // 8
			dataVariables[8], // 9
			dataVariables[9], // 10
			dataVariables[10], // 11
			dataVariables[11], // 12
			dataVariables[12], // 13
			dataVariables[18], // 14
			dataVariables[19], // 15
			dataVariables[20], // 16
			dataVariables[21], // 17
			"ma_{x}", //$NON-NLS-1$ 18
			"ma_{y}", //$NON-NLS-1$ 19
			"ma", //$NON-NLS-1$ 20
			Tracker.THETA + "_{ma}", //$NON-NLS-1$ 21

	}; // associated with number fields
	protected final static String[] formatVariables = new String[] { 
			"m", //$NON-NLS-1$ 0
			"t", //$NON-NLS-1$ 1
			"xy", //$NON-NLS-1$ 2
			"v", //$NON-NLS-1$ 3
			"a", //$NON-NLS-1$ 4
			"p", //$NON-NLS-1$ 5
			"ma", //$NON-NLS-1$ 6
			Tracker.THETA, // 7
			TeXParser.parseTeX("$\\omega$"), //$NON-NLS-1$ 8
			TeXParser.parseTeX("$\\alpha$"), //$NON-NLS-1$ 9
			"pixel", //$NON-NLS-1$ 10
			"K", //$NON-NLS-1$ 11

	}; // used by NumberFormatSetter
	protected final static Map<String, String[]> formatMap;
	protected final static Map<String, String> formatDescriptionMap;
	protected final static String[] footprintNames = new String[] { "Footprint.Diamond", //$NON-NLS-1$
			"Footprint.Triangle", //$NON-NLS-1$
			"CircleFootprint.Circle", //$NON-NLS-1$
			"Footprint.VerticalLine", //$NON-NLS-1$
			"Footprint.HorizontalLine", //$NON-NLS-1$
			"Footprint.PositionVector", //$NON-NLS-1$
			"Footprint.Spot", //$NON-NLS-1$
			"Footprint.BoldDiamond", //$NON-NLS-1$
			"Footprint.BoldTriangle", //$NON-NLS-1$
			"Footprint.BoldVerticalLine", //$NON-NLS-1$
			"Footprint.BoldHorizontalLine", //$NON-NLS-1$
			"Footprint.BoldPositionVector" }; //$NON-NLS-1$

	static {
		// assemble format map
		formatMap = new HashMap<>();
		formatMap.put(formatVariables[0], new String[] { dataVariables[26] }); // m
		formatMap.put(formatVariables[1], new String[] { "t" });
		formatMap.put(formatVariables[2], new String[] { 
				dataVariables[1], // x
				dataVariables[2], // y
				dataVariables[3], // r
				dataVariables[24], // L pathlength

		}); // xy

		formatMap.put(formatVariables[3], new String[] { 
				dataVariables[5], // vx
				dataVariables[6], // vy
				dataVariables[7], // v

		}); // v

		formatMap.put(formatVariables[4], new String[] { 
				dataVariables[9], // ax
				dataVariables[10], // ay
				dataVariables[11], // a

		}); // a
		formatMap.put(formatVariables[5], new String[] { 
				dataVariables[18], // px
				dataVariables[19], // py
				dataVariables[20], // p

		}); // p
		formatMap.put(formatVariables[6], new String[] { 
				fieldVariables[18], // max
				fieldVariables[19], // may
				fieldVariables[20], // ma

		}); // ma

		formatMap.put(formatVariables[7], new String[] { 
				dataVariables[4], // theta r
				dataVariables[8], // theta v
				dataVariables[12], // theta a
				dataVariables[13], // theta (rotation)
				dataVariables[21], // theta p
				fieldVariables[21], // theta ma

		}); // theta

		formatMap.put(formatVariables[8], new String[] { 
				dataVariables[14], // omega

		}); // omega

		formatMap.put(formatVariables[9], new String[] { 
				dataVariables[14], // alpha
		}); // alpha

		formatMap.put(formatVariables[10], new String[] { 
				dataVariables[22], // pixelx
				dataVariables[23], // pixely
		}); // pixel

		formatMap.put(formatVariables[11], new String[] { 
				dataVariables[25], // K
		}); // K

		// assemble format description map
		formatDescriptionMap = new HashMap<String, String>();
		formatDescriptionMap.put(formatVariables[0], TrackerRes.getString("PointMass.Description.Mass")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[1], TrackerRes.getString("PointMass.Data.Description.0")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[2], TrackerRes.getString("PointMass.Position.Name")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[3], TrackerRes.getString("PointMass.Velocity.Name")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[4], TrackerRes.getString("PointMass.Acceleration.Name")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[5], TrackerRes.getString("PointMass.Description.Momentum")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[6], TrackerRes.getString("PointMass.Description.NetForce")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[7], TrackerRes.getString("Vector.Data.Description.4")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[8], TrackerRes.getString("PointMass.Data.Description.14")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[9], TrackerRes.getString("PointMass.Data.Description.15")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[10], TrackerRes.getString("PointMass.Description.Pixel")); //$NON-NLS-1$
		formatDescriptionMap.put(formatVariables[11], TrackerRes.getString("PointMass.Data.Description.22")); //$NON-NLS-1$

	}

	protected final static ArrayList<String> allVariables = createAllVariables(dataVariables, fieldVariables);
	
	
	
	protected static boolean isAutoKeyDown;

	// instance fields
	protected double mass;
	protected Footprint[] vFootprints;
	protected Footprint vFootprint = LineFootprint.getFootprint("Footprint.Arrow"); //$NON-NLS-1$
	protected Footprint[] aFootprints;
	protected Footprint aFootprint = LineFootprint.getFootprint("Footprint.Arrow"); //$NON-NLS-1$
	private ArrayList<Integer> tList = new ArrayList<>();
	private Map<Integer, StepArray> panelVMap // panel to StepArray
			= new IdentityHashMap<>();
	private Map<Integer, StepArray> panelAMap // panel to StepArray
			= new IdentityHashMap<>();
//	private Map<Integer, Boolean> panelXVisMap // panel to Boolean
//			= new IdentityHashMap<>();
//	private Map<Integer, Boolean> panelVVisMap // panel to Boolean
//			= new IdentityHashMap<>();
//	private Map<Integer, Boolean> panelAVisMap // panel to Boolean
//			= new IdentityHashMap<>();
	boolean xvis = true, vvis = false, avis = false;
	protected boolean xVisibleOnAll = false;
	protected boolean vVisibleOnAll = false;
	protected boolean aVisibleOnAll = false;
	protected boolean labelsVisible = !Tracker.hideLabels;
	// for derivatives
	protected int algorithm = FINITE_DIFF;
	protected int vDerivSpill = 1;
	protected int aDerivSpill = 2;
	protected int bounceDerivsSpill = 3;
	protected int[] params = new int[4];
	protected double[] xData = new double[5];
	protected double[] yData = new double[5];
	protected boolean[] validData = new boolean[5];
	protected Object[] derivData = new Object[] { params, xData, yData, validData };
	// identify skipped steps
	protected TreeSet<Integer> skippedSteps = new TreeSet<Integer>();
	protected boolean isAutofill = false;
	protected boolean showfilledSteps = Tracker.showGaps;

	// for GUI
	protected NumberField[][] vectorFields;
	protected JLabel massLabel;
	protected NumberField massField;
	protected Component mSeparator;

	protected JMenu velocityMenu;
	protected JMenu accelerationMenu;
	protected JMenuItem vColorItem;
	protected JMenuItem aColorItem;
	protected JMenu vFootprintMenu;
	protected JMenu aFootprintMenu;
	protected JMenuItem vTailsToOriginItem;
	protected JMenuItem vTailsToPositionItem;
	protected JMenuItem aTailsToOriginItem;
	protected JMenuItem aTailsToPositionItem;
	protected JMenuItem autotrackItem;
	protected JCheckBoxMenuItem vVisibleItem;
	protected JCheckBoxMenuItem aVisibleItem;
	protected JCheckBoxMenuItem showFilteredItem;

	protected boolean vAtOrigin, aAtOrigin;
	protected boolean traceVisible = false;
	protected GeneralPath trace = new GeneralPath();
	protected Stroke traceStroke = new BasicStroke(1);
	protected boolean drawsTrace; // ParticleModel
	protected boolean loading;
	
	// FilteredPointMass
	protected FilteredPointMass filteredPM = null;
	protected MotionFilter filter;
	protected int filteredColor;
	protected String filteredFootprintName;
	protected boolean filteredOpen;

	/**
	 * Constructs a PointMass with mass 1.0.
	 */
	public PointMass() {
		this(1);
	}

	/**
	 * Constructs a PointMass with specified mass.
	 *
	 * @param mass the mass
	 */
	public PointMass(double mass) {
		super(TYPE_POINTMASS);
		defaultColors = new Color[] { Color.red, Color.cyan, Color.magenta, new Color(153, 153, 255) };
		Footprint[] fp = new Footprint[footprintNames.length];
		for (int i = 0; i < fp.length; i++) {
			String name = footprintNames[i];
			if (name.equals("CircleFootprint.Circle")) { //$NON-NLS-1$
				fp[i] = CircleFootprint.getFootprint(name);
			} else {
				fp[i] = PointShapeFootprint.getFootprint(name);
			}
		}
		setFootprints(fp);
		if (Tracker.preferredPointMassFootprint != null) {
			setFootprint(Tracker.preferredPointMassFootprint);
		}
		defaultFootprint = getFootprint();
		setVelocityFootprints(new Footprint[] { LineFootprint.getFootprint("Footprint.Arrow"), //$NON-NLS-1$
				LineFootprint.getFootprint("Footprint.BoldArrow"), //$NON-NLS-1$
				LineFootprint.getFootprint("Footprint.BigArrow") }); //$NON-NLS-1$
		setAccelerationFootprints(new Footprint[] { LineFootprint.getFootprint("Footprint.Arrow"), //$NON-NLS-1$
				LineFootprint.getFootprint("Footprint.BoldArrow"), //$NON-NLS-1$
				LineFootprint.getFootprint("Footprint.BigArrow") }); //$NON-NLS-1$
		// assign a default name
		setName(TrackerRes.getString("PointMass.New.Name")); //$NON-NLS-1$
		// assign default plot variables
		setProperty("xVarPlot0", "t"); //$NON-NLS-1$ //$NON-NLS-2$
		setProperty("yVarPlot0", "x"); //$NON-NLS-1$ //$NON-NLS-2$
		setProperty("xVarPlot1", "t"); //$NON-NLS-1$ //$NON-NLS-2$
		setProperty("yVarPlot1", "y"); //$NON-NLS-1$ //$NON-NLS-2$
		// set the mass
		this.mass = Math.abs(mass);
		// make trail visible
		setTrailVisible(true);
		// turn on auto advance
		setAutoAdvance(true);
		hint = TrackerRes.getString("PointMass.Hint") //$NON-NLS-1$
				+ TrackerRes.getString("PointMass.Unmarked.Hint"); //$NON-NLS-1$
		// create GUI components
		createGUI();
	}

	/**
	 * Overrides TTrack setColor method.
	 *
	 * @param color the desired color
	 */
	@Override
	public void setColor(Color color) {
		setVelocityColor(color);
		setAccelerationColor(color);
		super.setColor(color);
	}

	/**
	 * Sets the velocity color.
	 *
	 * @param color the desired color
	 */
	public void setVelocityColor(Color color) {
		for (int i = 0; i < vFootprints.length; i++) {
			vFootprints[i].setColor(color);
		}
	}

	/**
	 * Sets the acceleration color.
	 *
	 * @param color the desired color
	 */
	public void setAccelerationColor(Color color) {
		for (int i = 0; i < aFootprints.length; i++) {
			aFootprints[i].setColor(color);
		}
	}

	/**
	 * Creates a new position step.
	 *
	 * @param n the frame number
	 * @param x the x coordinate in image space
	 * @param y the y coordinate in image space
	 * @return the new step
	 */
	@Override
	public Step createStep(int n, double x, double y) {
		if (isLocked())
			return null;
		boolean firstStep = steps.isEmpty();
		if (firstStep && tp != null) { // only true when first marked
			stepSizeWhenFirstMarked = tp.getPlayer().getVideoClip().getStepSize();
		}
		PositionStep step = (PositionStep) getStep(n);
		if (step == null) {
			step = new PositionStep(this, n, x, y);
			steps.setStep(n, step);
			step.setFootprint(getFootprint());
			if (!loading && isAutofill()) {
				markInterpolatedSteps(step, true);
			}
		} else if (x != step.getPosition().x || y != step.getPosition().y) {
			XMLControl state = new XMLControlElement(step);
			step.getPosition().setLocation(x, y);
			if (this.undoEnabled) {
				Undo.postStepEdit(step, state);
			}
			step.erase();
		}
		step.valid = true;
		if (!loading) {
			if (!autoTrackerMarking && tp != null && tp.isAutoRefresh()) {
				updateDerivatives(n);
			}
			firePropertyChange(PROPERTY_TTRACK_STEP, HINT_STEP_ADDED_OR_REMOVED, new Integer(n)); // $NON-NLS-1$
			// check independent point masses for skipped steps during marking
			if (Tracker.warnSkippedStep && steps.isPreceded(n) && tp != null && !isDependent()
					&& !AutoTracker.mayLeaveGaps()) {
				VideoClip clip = tp.getPlayer().getVideoClip();
				int stepNumber = clip.frameToStep(n);
				if (stepNumber > 0) {
					Step prev = getStep(clip.stepToFrame(stepNumber - 1));
					if (prev == null) {
						JDialog warning = getSkippedStepWarningDialog();
						if (warning != null)
							warning.setVisible(true);
					}
				}
			}
		}
		return step;
	}

	/**
	 * Overrides TTrack deleteStep method.
	 *
	 * @param n the frame number
	 * @return the deleted step
	 */
	@Override
	public Step deleteStep(int n) {
		Step step = super.deleteStep(n);
		keyFrames.remove(n); // keyFrames are manually or auto-marked steps
		if (step != null)
			updateDerivatives(n);
		deleteAutoTrackerStep(n);
		return step;
	}

	protected void deleteAutoTrackerStep(int n) {
		AutoTracker autoTracker = tp.getAutoTracker(false);
		if (autoTracker != null && autoTracker.getTrack() == this)
			autoTracker.delete(n);
	}
	
	@Override
	public void delete() {
		if (filteredPM != null) {
			filteredPM.delete();
		}
		super.delete(true);
	}
	
	@Override
	protected void delete(boolean postEdit) {
		if (filteredPM != null) {
			filteredPM.delete();
		}
		super.delete(postEdit);
	}
	
	
	/**
	 * Overrides TTrack getStep method.
	 *
	 * @param point        a TPoint
	 * @param panel the tracker panel
	 * @return the step containing the TPoint
	 */
	@Override
	public Step getStep(TPoint point, TrackerPanel panel) {
		if (point == null)
			return null;
		Step[] stepArray = null;
		Integer panelID = panel.getID();
		for (int n = 0; n < 3; n++) {
			switch (n) {
			case 0:
				stepArray = steps.array;
				break;
			case 1:
				stepArray = getVelocities(panelID);
				break;
			case 2:
			default:
				stepArray = getAccelerations(panelID);
				break;
			}
			for (int j = 0; j < stepArray.length; j++)
				if (stepArray[j] != null) {
					TPoint[] points = stepArray[j].getPoints();
					for (int i = 0; i < points.length; i++)
						if (points[i] == point)
							return stepArray[j];
				}
		}
		return null;
	}

	/**
	 * Gets next step after the specified step. May return null.
	 *
	 * @param step         the step
	 * @param panel the tracker panel
	 * @return the next step
	 */
	@Override
	public Step getNextVisibleStep(Step step, TrackerPanel panel) {
		Integer panelID = panel.getID();
		Step[] steps = getSteps();
		if (isVelocity(step))
			steps = getVelocities(panelID);
		if (isAcceleration(step))
			steps = getAccelerations(panelID);
		boolean found = false;
		for (int i = 0; i < steps.length; i++) {
			// return first step after found
			if (found && steps[i] != null && isStepVisible(steps[i], panel))
				return steps[i];
			// find specified step
			if (steps[i] == step)
				found = true;
		}
		// cycle back to beginning if next step not yet identified
		if (found) {
			for (int i = 0; i < steps.length; i++) {
				// return first visible step
				if (steps[i] != null && steps[i] != step && isStepVisible(steps[i], panel))
					return steps[i];
			}
		}
		return null;
	}

	/**
	 * Gets step before the specified step. May return null.
	 *
	 * @param step         the step
	 * @param panel the tracker panel
	 * @return the previous step
	 */
	@Override
	public Step getPreviousVisibleStep(Step step, TrackerPanel panel) {
		Step[] steps = getSteps();
		Integer panelID = panel.getID();
		if (isVelocity(step))
			steps = getVelocities(panelID);
		if (isAcceleration(step))
			steps = getAccelerations(panelID);
		boolean found = false;
		for (int i = steps.length - 1; i > -1; i--) {
			// return first step after found
			if (found && steps[i] != null && isStepVisible(steps[i], panel))
				return steps[i];
			// find specified step
			if (steps[i] == step)
				found = true;
		}
		// cycle back to beginning if next step not yet identified
		if (found) {
			for (int i = steps.length - 1; i > -1; i--) {
				// return first visible step
				if (steps[i] != null && steps[i] != step && isStepVisible(steps[i], panel))
					return steps[i];
			}
		}
		return null;
	}

	/**
	 * Gets the length of the steps created by this track.
	 *
	 * @return the footprint length
	 */
	@Override
	public int getStepLength() {
		return PositionStep.getLength();
	}

	/**
	 * Determines if any point in this track is autotrackable.
	 *
	 * @return true if autotrackable
	 */
	@Override
	protected boolean isAutoTrackable() {
		return true;
	}

	@Override
	public TPoint autoMarkAt(int n, double x, double y) {
		TPoint p = super.autoMarkAt(n, x, y);
		// keyFrames contain all manually or auto-marked steps
		keyFrames.add(n);
		return p;
	}

	/**
	 * Gets the length of the footprints required by this track.
	 *
	 * @return the footprint length
	 */
	@Override
	public int getFootprintLength() {
		return 1;
	}

	/**
	 * Gets the velocity footprint choices.
	 *
	 * @return the velocity footprint choices
	 */
	public Footprint[] getVelocityFootprints() {
		return vFootprints;
	}

	/**
	 * Sets the velocity footprint choices.
	 *
	 * @param choices the velocity footprint choices
	 */
	public void setVelocityFootprints(Footprint[] choices) {
		Collection<Footprint> valid = new ArrayList<Footprint>();
		for (int i = 0; i < choices.length; i++) {
			if (choices[i] != null && choices[i].getLength() == vFootprint.getLength()) {
				choices[i].setColor(vFootprint.getColor());
				valid.add(choices[i]);
			}
		}
		if (valid.size() > 0) {
			vFootprints = valid.toArray(new Footprint[0]);
			setVelocityFootprint(vFootprints[0].getName());
		}
	}

	/**
	 * Gets the current velocity footprint.
	 *
	 * @return the velocity footprint
	 */
	public Footprint getVelocityFootprint() {
		return vFootprint;
	}

	/**
	 * Sets the velocity footprint.
	 *
	 * @param name the name of the desired footprint
	 */
	public void setVelocityFootprint(String name) {
		for (int i = 0; i < vFootprints.length; i++)
			if (name.equals(vFootprints[i].getName())) {
				vFootprint = vFootprints[i];
				if (tp == null)
					return;
				for (int j = 0; j < tp.andWorld.size(); j++) {
					Integer panelID = tp.andWorld.get(j);
					Step[] stepArray = getVArray(panelID).array;
					for (int k = 0; k < stepArray.length; k++)
						if (stepArray[k] != null)
							stepArray[k].setFootprint(vFootprint);
				}
				firePropertyChange(PROPERTY_TTRACK_FOOTPRINT, null, vFootprint); // $NON-NLS-1$
				repaint();
				return;
			}
	}

	/**
	 * Gets the acceleration footprint choices.
	 *
	 * @return the acceleration footprint choices
	 */
	public Footprint[] getAccelerationFootprints() {
		return aFootprints;
	}

	/**
	 * Sets the acceleration footprint choices.
	 *
	 * @param choices the acceleration footprint choices
	 */
	public void setAccelerationFootprints(Footprint[] choices) {
		Collection<Footprint> valid = new ArrayList<Footprint>();
		for (int i = 0; i < choices.length; i++) {
			if (choices[i] != null && choices[i].getLength() == aFootprint.getLength()) {
				choices[i].setColor(aFootprint.getColor());
				valid.add(choices[i]);
			}
		}
		if (valid.size() > 0) {
			aFootprints = valid.toArray(new Footprint[0]);
			setAccelerationFootprint(aFootprints[0].getName());
		}
	}

	/**
	 * Gets the current acceleration footprint.
	 *
	 * @return the acceleration footprint
	 */
	public Footprint getAccelerationFootprint() {
		return aFootprint;
	}

	/**
	 * Sets the acceleration footprint.
	 *
	 * @param name the name of the desired footprint
	 */
	public void setAccelerationFootprint(String name) {
		for (int i = 0; i < aFootprints.length; i++)
			if (name.equals(aFootprints[i].getName())) {
				aFootprint = aFootprints[i];
				if (tp == null)
					return;
				for (int j = 0; j < tp.andWorld.size(); j++) {
					Integer panelID = tp.andWorld.get(j);
					Step[] stepArray = getAArray(panelID).array;
					for (int k = 0; k < stepArray.length; k++)
						if (stepArray[k] != null)
							stepArray[k].setFootprint(aFootprint);
				}
				repaint();
				firePropertyChange(PROPERTY_TTRACK_FOOTPRINT, null, aFootprint); // $NON-NLS-1$
				return;
			}
	}

	/**
	 * Gets the footprint choices. Overrides TTrack.
	 *
	 * @param step the step that identifies the step array
	 * @return the array of Footprints available
	 */
	@Override
	public Footprint[] getFootprints(Step step) {
		if (step == null)
			return getFootprints();
		else if (isVelocity(step))
			return getVelocityFootprints();
		else if (isAcceleration(step))
			return getAccelerationFootprints();
		return getFootprints();
	}

	/**
	 * Sets the footprint to the specified choice. Overrides TTrack.
	 *
	 * @param name the name of the desired footprint
	 * @param step the step that identifies the step array
	 */
	@Override
	public void setFootprint(String name, Step step) {
		if (step == null)
			setFootprint(name);
		else if (isVelocity(step))
			setVelocityFootprint(name);
		else if (isAcceleration(step))
			setAccelerationFootprint(name);
		else
			setFootprint(name);
	}

	/**
	 * Gets the current footprint of the specified step. Overrides TTrack.
	 *
	 * @param step the step that identifies the step array
	 * @return the footprint
	 */
	@Override
	public Footprint getFootprint(Step step) {
		if (step != null)
			return step.footprint;
		return getFootprint();
	}

	/**
	 * Sets the marking flag. Flag should be true when ready to be marked by user.
	 * 
	 * @param marking true when marking
	 */
	@Override
	protected void setMarking(boolean marking) {
		super.setMarking(marking);
		repaint(tp.getID());
	}

	/**
	 * Gets the mass.
	 *
	 * @return the mass
	 */
	public double getMass() {
		return mass;
	}

	/**
	 * Sets the mass.
	 *
	 * @param mass the mass
	 */
	public void setMass(double mass) {
		if (mass == this.mass)
			return;
		mass = Math.abs(mass);
		mass = Math.max(mass, MINIMUM_MASS);
		this.mass = mass;
		firePropertyChange(PROPERTY_TTRACK_MASS, null, Double.valueOf(mass)); // $NON-NLS-1$
		invalidateData(this);// to views
		// store the mass in the data properties
		if (datasetManager != null) {
			Double m = getMass();
			String desc = TrackerRes.getString("ParticleModel.Parameter.Mass.Description"); //$NON-NLS-1$
			datasetManager.setConstant("m", m, m.toString(), desc); //$NON-NLS-1$
		}
	}

	/**
	 * Sets the font level.
	 *
	 * @param level the desired font level
	 */
	@Override
	public void setFontLevel(int level) {
		super.setFontLevel(level);
		FontSizer.setFont(massLabel);
		FontSizer.setFont(massField);
	}

	/**
	 * Gets the world position for the specified frame number and panel. May return
	 * null;
	 *
	 * @param n            the frame number
	 * @param panel the tracker panel
	 * @return a Point2D containing the position components
	 */
	public Point2D getWorldPosition(int n, TrackerPanel panel) {
		PositionStep step = (PositionStep) getStep(n);
		if (step != null) {
			return step.getPosition().getWorldPosition(panel);
		}
		return null;
	}

	/**
	 * Gets the world velocity for the specified frame number and panel. May return
	 * null;
	 *
	 * @param n            the frame number
	 * @param panel the tracker panel
	 * @return a Point2D containing the velocity components
	 */
	public Point2D getWorldVelocity(int n, TrackerPanel panel) {
		ImageCoordSystem coords = panel.getCoords();
		double dt = panel.getPlayer().getMeanStepDuration() / 1000.0;
		VectorStep veloc = getVelocity(n, panel.getID());
		if (veloc != null) {
			double imageX = veloc.getXComponent();
			double imageY = veloc.getYComponent();
			double worldX = coords.imageToWorldXComponent(n, imageX, imageY) / dt;
			double worldY = coords.imageToWorldYComponent(n, imageX, imageY) / dt;
			return new Point2D.Double(worldX, worldY);
		}
		return null;
	}

	/**
	 * Gets the world acceleration for the specified frame number and panel. May
	 * return null.
	 *
	 * @param n            the frame number
	 * @param panelID TrackerPanel ID
	 * @return a Point2D containing the acceleration components
	 */
	public Point2D getWorldAcceleration(int n, Integer panelID) {
		TrackerPanel panel = panel(panelID);
		ImageCoordSystem coords = panel.getCoords();
		double dt = panel.getPlayer().getMeanStepDuration() / 1000.0;
		VectorStep accel = getAcceleration(n, panelID);
		if (accel != null) {
			double imageX = accel.getXComponent();
			double imageY = accel.getYComponent();
			double worldX = coords.imageToWorldXComponent(n, imageX, imageY) / (dt * dt);
			double worldY = coords.imageToWorldYComponent(n, imageX, imageY) / (dt * dt);
			return new Point2D.Double(worldX, worldY);
		}
		return null;
	}

	/**
	 * Sets the derivative algorithm type. Defined types: FINITE_DIFF, BOUNCE_DETECT
	 *
	 * @param type one of the defined algorithm types
	 */
	public void setAlgorithm(int type) {
		if (type == algorithm)
			return;
		if (type == FINITE_DIFF || type == BOUNCE_DETECT || type == FINITE_DIFF_VSPILL2) {
			algorithm = type;
			refreshDataLater = false;
			updateDerivatives();
			fireStepsChanged();
		}
	}

	/**
	 * Gets the autofill flag.
	 * 
	 * @return true if autofill is on
	 */
	public boolean isAutofill() {
		return Tracker.enableAutofill && isAutofill;
	}

	/**
	 * Sets the autofill flag.
	 * 
	 * @param autofill true to turn on autofill
	 */
	public void setAutoFill(boolean autofill) {
		isAutofill = autofill;
//		if (autofill) {
//			// fill unfilled gaps, but ask if more than one
//			int gapCount = getUnfilledGapCount(false);
//			if (gapCount > 1) {
//				int response = JOptionPane.showConfirmDialog(r.getTFrame(),
//						TrackerRes.getString("TableTrackView.Dialog.FillMultipleGaps.Message"), //$NON-NLS-1$
//						TrackerRes.getString("TableTrackView.Dialog.FillMultipleGaps.Title"), //$NON-NLS-1$
//						JOptionPane.YES_NO_OPTION);
//				if (response == JOptionPane.YES_OPTION) {
//					gapCount = 1;
//				}
//			}
//			if (gapCount == 1) {
//				markAllInterpolatedSteps();
//			}
//		}
//		else
			// empty all gaps
			markAllInterpolatedSteps();
	}

	/**
	 * Returns the number of gaps (filled or not) in the keyframes
	 * 
	 * @return the gap count
	 */
	public boolean hasGaps() {
		if (tp == null)
			return false;
		// older trk files and some track types don't define keyframes, 
		// so if none defined look at steps instead
		VideoClip clip = tp.getPlayer().getVideoClip();
		int prev = -1;
		if (keyFrames.isEmpty() && !steps.isEmpty()) {
			Step[] steps = getSteps();
			for (int i = 0; i < steps.length; i++) {
				if (steps[i] != null) {
					if (!clip.includesFrame(i))
						continue;
					if (prev == -1)
						prev = i;
					else {
						if (i - prev > clip.getStepSize())
							return true;
						prev = i;
					}
				}
			}
		}
		for (int n : keyFrames) {
			if (!clip.includesFrame(n))
				continue;
			if (prev == -1)
				prev = n;
			else {
				if (n - prev > clip.getStepSize())
					return true;
				prev = n;
			}
		}
		return false;
	}
		
//	/**
//	 * Returns the number of gaps (filled or not) in the keyframes
//	 * 
//	 * @return the gap count
//	 */
//	public int getGapCount() {
//		if (tp == null)
//			return 0;
//		// older trk files and some track types don't define keyframes, 
//		// so if none defined make every step a keyframe
//		if (keyFrames.isEmpty() && !steps.isEmpty()) {
//			Step[] steps = getSteps();
//			for (int i = 0; i < steps.length; i++) {
//				if (steps[i] != null) {
//					keyFrames.add(i);
//				}
//			}
//		}
//		int prev = -1;
//		int gapCount = 0;
//		VideoClip clip = tp.getPlayer().getVideoClip();
//		for (int n : keyFrames) {
//			if (!clip.includesFrame(n))
//				continue;
//			if (prev == -1)
//				prev = n;
//			else {
//				if (n - prev > clip.getStepSize())
//					gapCount++;
//				prev = n;
//			}
//		}
//		return gapCount;
//	}

	/**
	 * Returns the number of unfilled gaps in the keyframes
	 * 
	 * @return the unfilled gap count
	 */
	public int getUnfilledGapCount(boolean emptyGapsOnly) {
		int prev = -1;
		int gapCount = 0;
		for (int n : keyFrames) {
			if (prev == -1)
				prev = n;
			else {
				if (n - prev > 1) {
					// gap exists here, is it filled?
					boolean filled = true;
					boolean empty = true;
					for (int i = prev + 1; i < n; i++) {
						if (skippedSteps.contains(i)) {
							filled = false;
						}
						else {
							empty = false;
						}						
					}
					if (!emptyGapsOnly && !filled)
						gapCount++;
					else if (emptyGapsOnly && empty)
						gapCount++;
				}
				prev = n;
			}
		}
		return gapCount;
	}

	/**
	 * Marks all missing steps by linear interpolation.
	 */
	public void markAllInterpolatedSteps() {
		if (isLocked())
			return;
		// save state
		XMLControl control = new XMLControlElement(this);
		boolean changed = false;
		// go through all keyFrames and mark, move or delete steps in the gaps
		// keyFrames contain all manually or auto-marked steps
		// find non-null position steps in the videoclip
		VideoPlayer player = tp.getPlayer();
		VideoClip clip = player.getVideoClip();
		Step[] stepArray = getSteps();
		PositionStep curStep = null, prevNonNullStep = null;
		for (int n = 0; n < stepArray.length; n++) {
			boolean inFrame = clip.includesFrame(n);
			if (!inFrame)
				continue;
			curStep = (PositionStep) stepArray[n];
			if (curStep != null && keyFrames.contains(n)) {
				if (prevNonNullStep != null) {
					changed = markInterpolatedSteps(prevNonNullStep, curStep) || changed;
				}
				prevNonNullStep = curStep;
			}
		}
		refreshDataLater = false;
		updateDerivatives();
		fireStepsChanged();
		// post undoable edit if changes made
		if (changed) {
			Undo.postTrackEdit(this, control);
		}
	}

	/**
	 * Marks steps by linear interpolation on both sides of a given step.
	 * 
	 * @param step        the step
	 * @param refreshData true to update derivatives
	 */
	public void markInterpolatedSteps(PositionStep step, boolean refreshData) {
		if (isLocked() || tp == null)
			return;
		// keyFrames contain all manually or auto-marked steps
		if (!keyFrames.contains(step.n))
			return;
		XMLControl control = new XMLControlElement(this);
		boolean changed = false;
		VideoClip clip = tp.getPlayer().getVideoClip();
		// look for earlier and later steps
		int earlier = -1, later = -1;
		for (int keyframe : keyFrames) {
			boolean inFrame = clip.includesFrame(keyframe);
			if (!inFrame || keyframe == step.n)
				continue;
			if (keyframe < step.n) {
				earlier = keyframe;
			}
			if (later == -1 && keyframe > step.n) {
				later = keyframe;
			}
		}
		Step[] stepArray = getSteps();
		int firstStep = clip.frameToStep(step.n);
		int lastStep = firstStep;
		if (earlier > -1) {
			PositionStep start = (PositionStep) stepArray[earlier];
			if (start != null) {
				changed = markInterpolatedSteps(start, step);
				firstStep = clip.frameToStep(earlier);
			}
		}
		if (later > -1) {
			PositionStep end = (PositionStep) stepArray[later];
			if (end != null) {
				changed = markInterpolatedSteps(step, end) || changed;
				lastStep = clip.frameToStep(later);
			}
		}
		refreshDataLater = !refreshData;
		if (refreshData) {
	    int spill = Math.max(algorithm == BOUNCE_DETECT ? bounceDerivsSpill : 2, vDerivSpill);
	    int first = Math.max(firstStep - spill, 0);
	    int last = Math.min(lastStep + spill, clip.getStepCount() - 1);
	    updateDerivatives(clip.stepToFrame(first), last - first + 1);			
//	    updateDerivatives(firstStep, lastStep - firstStep);
		}
		fireStepsChanged();
		// post undoable edit if changes made
		if (changed) {
			Undo.postTrackEdit(this, control);
		}
	}

	/**
	 * Marks steps by linear interpolation between two existing steps.
	 * Removes steps if isAutofill is false.
	 * 
	 * @param startStep the start step
	 * @param endStep   the end step
	 * @return true if changed (step added or removed)
	 */
	public boolean markInterpolatedSteps(PositionStep startStep, PositionStep endStep) {
		if (isLocked())
			return false;
		VideoClip clip = tp.getPlayer().getVideoClip();
		int startStepNum = clip.frameToStep(startStep.n);
		int endStepNum = clip.frameToStep(endStep.n);
		int range = endStepNum - startStepNum;
		if (range < 2)
			return false;
		Step[] stepArray = getSteps();
		boolean changed = false;
		for (int i = startStepNum + 1; i < endStepNum; i++) {
			// mark new points or move existing points here
			double x1 = startStep.getPosition().getX();
			double y1 = startStep.getPosition().getY();
			double x2 = endStep.getPosition().getX();
			double y2 = endStep.getPosition().getY();
			double x = x1 + (x2 - x1) * (i - startStepNum) / range;
			double y = y1 + (y2 - y1) * (i - startStepNum) / range;
			int frameNum = clip.stepToFrame(i);
			PositionStep step = (PositionStep) stepArray[frameNum];
			if (isAutofill()) {
				if (step == null) {
					changed = true;
					step = new PositionStep(this, frameNum, x, y);
					steps.setStep(frameNum, step);
					step.setFootprint(getFootprint());
				} else {
					step.getPosition().setLocation(x, y); // triggers "location" property change for attachments
					step.erase();
				}
				step.valid = true;
			}
			else if (step != null) { // autofill is off
				// delete step without undo
				steps.setStep(step.n, null);
				changed = true;
			}
		}
		return changed;
	}

	@Override
	public void dispose() {
		//System.out.println("PointMasss.dispose");
		if (tp != null) {
			tp.removePointMassListeners(this);
		}
		super.dispose();
	}

	/**
	 * Returns a description of the point at a given index. Used by AutoTracker.
	 *
	 * @param pointIndex the points[] index
	 * @return the description
	 */
	@Override
	protected String getTargetDescription(int pointIndex) {
		return TrackerRes.getString("PointMass.Position.Name"); //$NON-NLS-1$
	}

	/**
	 * Refreshes the data.
	 *
	 * @param data         the DatasetManager
	 * @param panel the tracker panel
	 */
	@Override
	protected void refreshData(DatasetManager data, TrackerPanel panel) {
		if (refreshDataLater || panel == null || data == null)
			return;
		Integer panelID = panel.getID();
		int count = 24; // number of datasets
		if (!getClass().equals(CenterOfMass.class) && !getClass().equals(DynamicSystem.class)) {
			count = 25; // extra dataset for KE
		}
		// create preferred column order
		if (preferredColumnOrder == null) {
			if (count == 24)
				preferredColumnOrder = new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 17, 18, 19, 20, 12, 13, 14 };
			else
				preferredColumnOrder = new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 17, 18, 19, 20, 12, 13, 14, 24 };
		}
		// fill dataDescriptions array
		// get the rotational data
		Object[] rotationData = getRotationData();
		double[] theta_data = (double[]) rotationData[0];
		double[] omega_data = (double[]) rotationData[1];
		double[] alpha_data = (double[]) rotationData[2];
		// clear datasets
		dataFrames.clear();
		skippedSteps.clear();
		// get data at each non-null position step in the videoclip
		VideoPlayer player = panel.getPlayer();
		VideoClip clip = player.getVideoClip();
		ImageCoordSystem coords = panel.getCoords();
		Step[] stepArray = getSteps();
		Step curStep = null, prevNonNullStep = null;
		int len = stepArray.length;
		double[][] validData = new double[count + 1][len];
		int pt = 0;
		double ke = Double.NaN;
		Point2D prevPt = null;
		double pathlength = 0; // total path length
		for (int i = 0; i < len; i++) {
			curStep = stepArray[i];
			if (curStep == null) {
				keyFrames.remove(i);
				continue;
			}
			// if x or y are NaN, remove the step
			TPoint p = ((PositionStep) curStep).getPosition();
			Point2D wp = p.getWorldPosition(panel);
			double x = wp.getX(); // x
			double y = wp.getY(); // y
			if (Double.isNaN(x) || Double.isNaN(y)) {
				stepArray[i] = null;
				keyFrames.remove(i);
				continue;
			}
			
			boolean inFrame = clip.includesFrame(i);
			if (!inFrame)
				continue;

			int curStepNum = clip.frameToStep(i);
			if (prevNonNullStep != null) {
				int prevStepNum = clip.frameToStep(prevNonNullStep.n);
				for (int j = prevStepNum + 1; j < curStepNum; j++) {
					skippedSteps.add(j);
				}
			}
			prevNonNullStep = curStep;

			int stepNumber = clip.frameToStep(i);
			double t = player.getStepTime(stepNumber) / 1000.0;
			double tf = player.getStepTime(stepNumber + vDerivSpill) / 1000.0;
			double to = player.getStepTime(stepNumber - vDerivSpill) / 1000.0;
			double dt_v = (tf - to) / (2 * vDerivSpill);
			tf = player.getStepTime(stepNumber + aDerivSpill) / 1000.0;
			to = player.getStepTime(stepNumber - aDerivSpill) / 1000.0;
			double dt_a2 = (tf - to) * (tf - to) / (4 * aDerivSpill * aDerivSpill);
			// assemble the data values for this step
			// already got x, y above
			validData[0][pt] = x;
			validData[1][pt] = y;
			double r = validData[2][pt] = Math.sqrt(x * x + y * y); // mag
			double slope = validData[3][pt] = Math.atan2(y, x); // ang between +/-pi
			validData[12][pt] = theta_data[i]; // theta
			validData[13][pt] = omega_data[i] / dt_v; // omega
			validData[14][pt] = alpha_data[i] / dt_a2; // alpha
			validData[15][pt] = stepNumber; // step
			validData[16][pt] = i; // frame
			
			VectorStep veloc = getVelocity(i, panelID);
			if (veloc == null) {
				validData[4][pt] = Double.NaN; // vx
				validData[5][pt] = Double.NaN; // vy
				validData[6][pt] = Double.NaN; // vmag
				validData[7][pt] = Double.NaN; // vang
				validData[17][pt] = Double.NaN; // px
				validData[18][pt] = Double.NaN; // py
				validData[19][pt] = Double.NaN; // pmag
				validData[20][pt] = Double.NaN; // pang
				ke = Double.NaN; // kinetic energy
			} else {
				double imageX = veloc.getXComponent();
				double imageY = veloc.getYComponent();
				x = validData[4][pt] = coords.imageToWorldXComponent(i, imageX, imageY) / dt_v;
				y = validData[5][pt] = coords.imageToWorldYComponent(i, imageX, imageY) / dt_v;
			    double v2 = x * x + y * y;
			    r = validData[6][pt] = Math.sqrt(v2);
				slope = validData[7][pt] = Math.atan2(y, x);
				double mass = getMass();
				validData[17][pt] = mass * x;
				validData[18][pt] = mass * y;
				validData[19][pt] = mass * r;
				validData[20][pt] = slope;
				ke = 0.5 * mass * v2;
			}
			VectorStep accel = getAcceleration(i, panel.getID());
			if (accel == null) {
				validData[8][pt] = Double.NaN; // ax
				validData[9][pt] = Double.NaN; // ay
				validData[10][pt] = Double.NaN; // amag
				validData[11][pt] = Double.NaN; // aang
			} else {
				double imageX = accel.getXComponent();
				double imageY = accel.getYComponent();
				x = validData[8][pt] = coords.imageToWorldXComponent(i, imageX, imageY) / dt_a2;
				y = validData[9][pt] = coords.imageToWorldYComponent(i, imageX, imageY) / dt_a2;
				validData[10][pt] = Math.sqrt(x * x + y * y);
				validData[11][pt] = Math.atan2(y, x);
			}
			validData[21][pt] = p.x; // pixel x
			validData[22][pt] = p.y; // pixel y
			if (prevPt != null) {
				pathlength += prevPt.distance(wp);
			}
			prevPt = wp;
			validData[23][pt] = pathlength;
			if (count == 25)
				validData[24][pt] = ke;
			validData[count][pt] = t;
			dataFrames.add(i);
			pt++;
		}
		clearColumns(data, count, dataVariables, null, validData, pt);
		for (int i = count + 1; --i >= 0;) {
			String s;
			switch (i) {
			default:
				s = "PointMass.Data.Description." + i; //$NON-NLS-1$
			break;
			case 22:
				s = "PointMass.Data.Description.PixelX"; //$NON-NLS-1$
			break;
			case 23:
				s = "PointMass.Data.Description.PixelY"; //$NON-NLS-1$
				break;
			case 24:
				s = "PointMass.Data.Description.PathLength"; //$NON-NLS-1$
				break;
			case 25:
				s = "PointMass.Data.Description.22"; //$NON-NLS-1$
				break;
			}
			dataDescriptions[i] = TrackerRes.getString(s); //$NON-NLS-1$			
		}
		
		// store the mass in the data properties
		Double m = getMass();
		String desc = TrackerRes.getString("ParticleModel.Parameter.Mass.Description"); //$NON-NLS-1$
		data.setConstant("m", m, m.toString(), desc); //$NON-NLS-1$
	}

	/**
	 * Overrides TTrack draw method.
	 *
	 * @param dp the drawing panel requesting the drawing
	 * @param _g    the graphics context on which to draw
	 */
	@Override
	public void draw(DrawingPanel dp, Graphics _g) {
		if (!(dp instanceof TrackerPanel) || !visible)
			return;

		TrackerPanel panel = (TrackerPanel) dp;
		Graphics2D g = (Graphics2D) _g;
		VideoClip clip = panel.getPlayer().getVideoClip();
		int n = panel.getFrameNumber();
		Integer panelID = panel.getID();
		int stepSize = clip.getStepSize();
		if (trailVisible) {
			// trailVisible but length == 0 --> full trail from 0 to stepArray.length
			boolean shortTrail = getTrailLength() > 0;
			Step[] stepArray = steps.array;
			int i0 = (shortTrail ? Math.max(n - (getTrailLength() - 1) * stepSize, 0) : 0);
			n = (shortTrail ? Math.min(n + 1, stepArray.length) : stepArray.length);
//			OSPLog.debug("PointMass " + name + " n=" + n + " i0=" + i0 + " n=" + n);
			for (int i = i0; i < n; i++) {
				if (stepArray[i] != null) {
					if (isStepVisible(stepArray[i], panel)) {
						stepArray[i].draw(panel, g);
					}
					Step v = getVelocity(i, panelID);
					if (v != null && isStepVisible(v, panel)) {
						v.draw(panel, g);
					}
					Step a = getAcceleration(i, panelID);
					if (a != null && isStepVisible(a, panel)) {
						a.draw(panel, g);
					}
				}
			}
		} else {
			Step step = getStep(n);
			if (step != null) {
				if (isStepVisible(step, panel)) {
					step.draw(panel, g);
				}
				Step v = getVelocity(n, panelID);
				if (v != null && isStepVisible(v, panel)) {
					v.draw(panel, g);
				}
				Step a = getAcceleration(n, panelID);
				if (a != null && isStepVisible(a, panel)) {
					a.draw(panel, g);
				}
			}
		}
		if (!drawsTrace && isTraceVisible()) {
			Color c = g.getColor();
			Stroke s = g.getStroke();
			g.setColor(getColor());
			g.setStroke(traceStroke);
			if (OSPRuntime.setRenderingHints)
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
			trace.reset();
			int startFrame = clip.getStartFrameNumber();
			int endFrame = clip.getEndFrameNumber();
			boolean reset = true;
			for (int i = startFrame; i <= endFrame; i += stepSize) {
				PositionStep step = (PositionStep) getStep(i);
				if (step == null) {
					g.draw(trace);
					reset = true;
					continue;
				}
				Point p = step.getPosition().getScreenPosition(panel);
				if (reset) {
					trace.reset();
					trace.moveTo((float) p.getX(), (float) p.getY());
					reset = false;
				} else
					trace.lineTo((float) p.getX(), (float) p.getY());
			}
			g.draw(trace);
			g.setColor(c);
			g.setStroke(s);
		}
	}

	/**
	 * Overrides TTrack findInteractive method.
	 *
	 * @param dp the drawing panel
	 * @param xpix  the x pixel position on the panel
	 * @param ypix  the y pixel position on the panel
	 * @return the first step or motion vector that is hit
	 */
	@Override
	public Interactive findInteractive(DrawingPanel dp, int xpix, int ypix) {
		if (!(dp instanceof TrackerPanel) || !visible)
			return null;
		TrackerPanel panel = (TrackerPanel) dp;
		Integer panelID = panel.getID();
		Interactive iad = null;
		int n = panel.getFrameNumber();
		int stepSize = panel.getPlayer().getVideoClip().getStepSize();
		if (trailVisible) {
			boolean shortTrail = getTrailLength() > 0;
			Step[] stepArray = steps.array;
			for (int i = 0; i < stepArray.length; i++) {
				if (shortTrail && (n - i > (getTrailLength() - 1) * stepSize || i > n))
					continue;
				if (stepArray[i] != null) {
					if (isStepVisible(stepArray[i], panel)) {
						iad = stepArray[i].findInteractive(panel, xpix, ypix);
						if (iad != null) {
							partName = TrackerRes.getString("PointMass.Position.Name"); //$NON-NLS-1$
							hint = TrackerRes.getString("PointMass.Position.Hint"); //$NON-NLS-1$
							return iad;
						}
					}
					Step v = getVelocity(i, panelID);
					if (v != null && isStepVisible(v, panel)) {
						iad = v.findInteractive(panel, xpix, ypix);
						if (iad != null) {
							partName = TrackerRes.getString("PointMass.Velocity.Name"); //$NON-NLS-1$
							hint = TrackerRes.getString("PointMass.Vector.Hint"); //$NON-NLS-1$
							return iad;
						}
					}
					Step a = getAcceleration(i, panelID);
					if (a != null && isStepVisible(a, panel)) {
						iad = a.findInteractive(panel, xpix, ypix);
						if (iad != null) {
							partName = TrackerRes.getString("PointMass.Acceleration.Name"); //$NON-NLS-1$
							hint = TrackerRes.getString("PointMass.Vector.Hint"); //$NON-NLS-1$
							return iad;
						}
					}
				}
			}
		} else {
			Step step = getStep(n);
			if (step != null) {
				if (isStepVisible(step, panel)) {
					iad = step.findInteractive(panel, xpix, ypix);
					if (iad != null) {
						partName = TrackerRes.getString("PointMass.Position.Name"); //$NON-NLS-1$
						hint = TrackerRes.getString("PointMass.Position.Hint"); //$NON-NLS-1$
						return iad;
					}
				}
				Step v = getVelocity(n, panelID);
				if (v != null && isStepVisible(v, panel)) {
					iad = v.findInteractive(panel, xpix, ypix);
					if (iad != null) {
						partName = TrackerRes.getString("PointMass.Velocity.Name"); //$NON-NLS-1$
						hint = TrackerRes.getString("PointMass.Vector.Hint"); //$NON-NLS-1$
						return iad;
					}
				}
				Step a = getAcceleration(n, panelID);
				if (a != null && isStepVisible(a, panel)) {
					iad = a.findInteractive(panel, xpix, ypix);
					if (iad != null) {
						partName = TrackerRes.getString("PointMass.Acceleration.Name"); //$NON-NLS-1$
						hint = TrackerRes.getString("PointMass.Vector.Hint"); //$NON-NLS-1$
						return iad;
					}
				}
			}
		}
		// null iad case
		Step selectedStep = panel.getSelectedStep();
		if (selectedStep != null) {
			if (selectedStep instanceof PositionStep) {
				partName = TrackerRes.getString("PointMass.Position.Name"); //$NON-NLS-1$
				partName += " " + TrackerRes.getString("TTrack.Selected.Hint"); //$NON-NLS-1$ //$NON-NLS-2$
				hint = TrackerRes.getString("PointMass.PositionSelected.Hint"); //$NON-NLS-1$
			} else if (selectedStep instanceof VectorStep) {
				if (isVelocity(selectedStep))
					partName = TrackerRes.getString("PointMass.Velocity.Name"); //$NON-NLS-1$
				else
					partName = TrackerRes.getString("PointMass.Acceleration.Name"); //$NON-NLS-1$
				partName += " " + TrackerRes.getString("TTrack.Selected.Hint"); //$NON-NLS-1$ //$NON-NLS-2$
				hint = TrackerRes.getString("PointMass.VectorSelected.Hint"); //$NON-NLS-1$
			}
		} else {
			partName = TrackerRes.getString("TTrack.Selected.Hint"); //$NON-NLS-1$
			hint = TrackerRes.getString("PointMass.Hint"); //$NON-NLS-1$
			if (getStep(panel.getFrameNumber()) == null)
				hint += TrackerRes.getString("PointMass.Unmarked.Hint"); //$NON-NLS-1$
			else
				hint += TrackerRes.getString("PointMass.Remark.Hint"); //$NON-NLS-1$
		}
		return null;
	}

	/**
	 * Shows and hides this track.
	 *
	 * @param visible <code>true</code> to show this track
	 */
	@Override
	public void setVisible(boolean visible) {
		if (!visible) {
			for (Step step : getSteps()) {
				if (step != null && tp != null) {
					tp.selectedSteps.remove(step);
				}
			}
		}
		super.setVisible(visible);
	}

	/**
	 * Reports whether or not the specified step is visible.
	 *
	 * @param step         the step
	 * @param panel the tracker panel
	 * @return <code>true</code> if the step is visible
	 */
	@Override
	public boolean isStepVisible(Step step, TrackerPanel panel) {
		if (isPosition(step) && !isPositionVisible())
			return false;
		if (isVelocity(step) && !isVVisible())
			return false;
		if (isAcceleration(step) && !isAVisible())
			return false;
		return super.isStepVisible(step, panel);
	}

	/**
	 * Sets whether velocities are visible on all tracker panels.
	 *
	 * @param visible <code>true</code> to show velocities
	 */
	public void setVVisibleOnAll(boolean visible) {
		vVisibleOnAll = visible;
	}

	/**
	 * Shows and hides velocities on the specified panel.
	 *
	 * @param panel the tracker panel
	 * @param visible      <code>true</code> to show velocities
	 */
	public void setVVisible(TrackerPanel panel, boolean visible) {
		if (visible == isVVisible())
			return;
		vvis = visible;
		//panelVVisMap.put(panel.getID(), Boolean.valueOf(visible));
//    if (visible) updateDerivatives();
		if (!visible) {
			Step step = panel.getSelectedStep();
			if (step != null && isVelocity(step)) {
				panel.setSelectedPoint(null);
				panel.selectedSteps.clear();
			}
		}
	}

	/**
	 * Gets whether the velocities are visible on the specified panel.
	 *
	 * @return <code>true</code> if velocities are visible
	 */
	public boolean isVVisible() {//TrackerPanel panel) {
		return (vVisibleOnAll || vvis);
	}

	/**
	 * Sets whether positions are visible on all tracker panels.
	 *
	 * @param visible <code>true</code> to show positions
	 */
	public void setPositionVisibleOnAll(boolean visible) {
		xVisibleOnAll = visible;
	}

	/**
	 * Sets whether traces are visible.
	 *
	 * @param visible <code>true</code> to show traces
	 */
	public void setTraceVisible(boolean visible) {
		traceVisible = visible;
	}

	/**
	 * Gets trace visibility.
	 *
	 * @return <code>true</code> if traces are visible
	 */
	public boolean isTraceVisible() {
		return traceVisible;
	}

	/**
	 * Determines whether the specified step is a position step.
	 *
	 * @param step the step
	 * @return <code>true</code> if the step is a position
	 */
	public boolean isPosition(Step step) {
		return step instanceof PositionStep;
	}

	/**
	 * Shows and hides positions on the specified panel.
	 *
	 * @param panel the tracker panel
	 * @param visible      <code>true</code> to show positions
	 */
	public void setPositionVisible(TrackerPanel panel, boolean visible) {
		xvis = visible;
//		Boolean vis = panelXVisMap.get(panel.getID());
//		if (vis != null && vis.booleanValue() == visible)
//			return;
//		panelXVisMap.put(panel.getID(), Boolean.valueOf(visible));
		if (!visible) {
			Step step = panel.getSelectedStep();
			if (step != null && step == getStep(step.getFrameNumber())) {
				panel.setSelectedPoint(null);
				panel.selectedSteps.clear();
			}
		}
	}

	/**
	 * Gets whether the positions are visible on the specified panel.
	 *
	 * @return <code>true</code> if positions are visible
	 */
	public boolean isPositionVisible() {//TrackerPanel panel) {
		return (xVisibleOnAll || xvis);
	}

	/**
	 * Gets the velocity for the specified frame number and panel.
	 *
	 * @param n            the frame number
	 * @return the velocity
	 */
	public VectorStep getVelocity(int n, Integer panelID) {
		return (VectorStep) getVArray(panelID).getStep(n);
	}

	/**
	 * Gets the velocity step array for the specified panel.
	 *
	 * @param panelID TrackerPanel ID
	 * @return the velocity step array
	 */
	public Step[] getVelocities(Integer panelID) {
		return getVArray(panelID).array;
	}

	/**
	 * Determines whether the specified step is a velocity step for this point mass.
	 *
	 * @param step the step
	 * @return <code>true</code> if the step is a velocity VectorStep
	 */
	public boolean isVelocity(Step step) {
		return (step.type == Step.TYPE_VELOCITY && step.getTrack() == this);
	}

	/**
	 * Sets whether accelerations are visible on all tracker panels.
	 *
	 * @param visible <code>true</code> to show accelerations
	 */
	public void setAVisibleOnAll(boolean visible) {
		aVisibleOnAll = visible;
	}

	/**
	 * Shows and hides accelerations on the specified panel.
	 *
	 * @param panel the tracker panel
	 * @param visible      <code>true</code> to show accelerations
	 */
	public void setAVisible(TrackerPanel panel, boolean visible) {
		if (visible == isAVisible())
			return;
		avis = visible;
//		panelAVisMap.put(panel.getID(), Boolean.valueOf(visible));
		//if (visible) updateDerivatives();
		if (!visible) {
			Step step = panel.getSelectedStep();
			if (step != null && isAcceleration(step)) {
				panel.setSelectedPoint(null);
				panel.selectedSteps.clear();
			}
		}
	}

	/**
	 * Gets whether the accelerations are visible on the specified panel.
	 *
	 * @return <code>true</code> if accelerations are visible
	 */
	public boolean isAVisible() {//TrackerPanel panel) {
		if (aVisibleOnAll)
			return true;
		return avis;
//		panel = panel.getMainPanel();
//		Boolean vis = panelAVisMap.get(panel.getID());
//		if (vis == null) {
//			vis = Boolean.valueOf(false); // not visible by default
//			panelAVisMap.put(panel.getID(), vis);
//		}
//		return vis.booleanValue();
	}

	/**
	 * Gets the acceleration for the specified frame number and panel.
	 *
	 * @param n            the frame number
	 * @param panelID TrackerPanel ID
	 * @return the acceleration vector
	 */
	public VectorStep getAcceleration(int n, Integer panelID) {
		return (VectorStep) getAArray(panelID).getStep(n);
	}

	/**
	 * Gets the acceleration step array for the specified panel.
	 *
	 * @param panelID TrackerPanel ID
	 * @return the acceleration step array
	 */
	public Step[] getAccelerations(Integer panelID) {
		return getAArray(panelID).array;
	}

	/**
	 * Determines whether the specified step is an acceleration step for this point
	 * mass.
	 *
	 * @param step the step
	 * @return <code>true</code> if the step is an acceleration VectorStep
	 */
	public boolean isAcceleration(Step step) {
		return (step.type == Step.TYPE_ACCELERATION && step.getTrack() == this);
	}

	/**
	 * Sets the visibility of labels.
	 *
	 * @param panel   a tracker panel
	 * @param visible <code>true</code> to show all labels
	 */
	public void setLabelsVisible(TrackerPanel panel, boolean visible) {
		labelsVisible = visible;
		Integer panelID = panel.getID();
		Step[] steps = this.getSteps();
		for (int i = 0; i < steps.length; i++) {
			PositionStep step = (PositionStep) steps[i];
			if (step != null) {
				step.setLabelVisible(visible);
				step.setRolloverVisible(!visible);
			}
		}
		steps = getVelocities(panelID);
		for (int i = 0; i < steps.length; i++) {
			VectorStep step = (VectorStep) steps[i];
			if (step != null) {
				step.setLabelVisible(visible);
				step.setRolloverVisible(!visible);
			}
		}
		steps = this.getAccelerations(panelID);
		for (int i = 0; i < steps.length; i++) {
			VectorStep step = (VectorStep) steps[i];
			if (step != null) {
				step.setLabelVisible(visible);
				step.setRolloverVisible(!visible);
			}
		}
		for (int j = 0; j < tp.andWorld.size(); j++) {
			TrackerPanel next = panel(tp.andWorld.get(j));
			if (next.isWorldPanel()) {
				WorldPanel view = (WorldPanel) next;
				if (view.getMainPanel() == panel) {
					setLabelsVisible(view, visible);
				}
			}
		}
	}

	/**
	 * Gets the labels visibility.
	 *
	 * @param panel the tracker panel
	 * @return <code>true</code> if labels are visible
	 */
	public boolean isLabelsVisible(TrackerPanel panel) {
		Step[] steps = this.getSteps();
		for (int i = 0; i < steps.length; i++) {
			PositionStep step = (PositionStep) steps[i];
			if (step != null)
				return step.isLabelVisible();
		}
		return false;
	}

	@Override
	protected NumberField[] getNumberFieldsForStep(Step step) {
		NumberField[] fields;
		String var;
		boolean xMass = tp.getToolBar(true).xMassButton.isSelected();
		if (isVelocity(step)) {
			fields = xMass ? vectorFields[2] : vectorFields[0];
			var = xMass ? formatVariables[5] : formatVariables[3];
		} else if (isAcceleration(step)) {
			fields = xMass ? vectorFields[3] : vectorFields[1];
			var = xMass ? formatVariables[6] : formatVariables[4];
		} else {
			fields = super.getNumberFieldsForStep(step);
			var = formatVariables[2];
		}
		for (int i = 0; i < 3; i++) {
			fields[i].setUnits(tp.getUnits(this, var));
		}
		return fields;
	}

	@Override
	protected void setAnglesInRadians(boolean radians) {
		super.setAnglesInRadians(radians);
		for (int i = 0; i < 4; i++) {
			vectorFields[i][3].setUnits(radians ? null : Tracker.DEGREES);
			((DecimalField) vectorFields[i][3]).setDecimalPlaces(radians ? 3 : 1);
			vectorFields[i][3].setConversionFactor(radians ? 1.0 : 180 / Math.PI);
			vectorFields[i][3].setToolTipText(radians ? TrackerRes.getString("TTrack.AngleField.Radians.Tooltip") : //$NON-NLS-1$
					TrackerRes.getString("TTrack.AngleField.Degrees.Tooltip")); //$NON-NLS-1$
		}
	}

	/**
	 * Updates all velocity and acceleration steps on all TrackerPanels.
	 */
	protected void updateDerivatives() {
		if (isEmpty() || refreshDataLater)
			return;
		// for each panel, update entire current videoclip
		for (int i = tList.size(); --i >= 0;) {
			TrackerPanel tp = panel(tList.get(i));
			updatePanelDerivatives(tp);
		}
	}

	/**
	 * Updates velocity and acceleration steps for a specified start frame and step
	 * count.
	 * 
	 * @param startFrame the start frame
	 * @param stepCount  the step count
	 */
	protected void updateDerivatives(int startFrame, int stepCount) {
		if (isEmpty() || refreshDataLater)
			return;

//		OSPLog.debug(Performance.timeCheckStr(
//				"ParticleModel.updateDerivatives0 " + startFrame + " tList=" + tList.size() + " stepcount=" + stepCount,
//				Performance.TIME_MARK));

		if (Tracker.timeLogEnabled)
			Tracker.logTime(this.getClass().getSimpleName() + this.hashCode() + " update derivatives " + startFrame //$NON-NLS-1$
					+ " steps " + stepCount); //$NON-NLS-1$
		for (int i = tList.size(); --i >= 0;) {
			TrackerPanel tp = panel(tList.get(i));
			updateDerivatives(tp, startFrame, stepCount);
		}
//		OSPLog.debug(Performance.timeCheckStr(
//				"ParticleModel.updateDerivatives1 " + startFrame + " tList=" + tList.size() + " stepcount=" + stepCount,
//				Performance.TIME_MARK));
	}

	/**
	 * Updates velocity and acceleration steps around a give frame number.
	 * 
	 * @param frameNumber the frame number
	 */
	protected void updateDerivatives(int frameNumber) {
		if (isEmpty() || refreshDataLater)
			return;
		for (int i = tList.size(); --i >= 0;) {
			TrackerPanel tp = panel(tList.get(i));
			updateDerivatives(tp, frameNumber);
		}
	}

	/**
	 * Updates velocity and acceleration steps around a give frame number on a
	 * TrackerPanel.
	 * 
	 * @param panel the TrackerPanel
	 * @param frameNumber  the frame number
	 */
	protected void updateDerivatives(TrackerPanel panel, int frameNumber) {
    if (algorithm == BOUNCE_DETECT) { // bounce choices depend on neighbouring windows
      updatePanelDerivatives(panel);
      return;
	  }
	  VideoClip clip = panel.getPlayer().getVideoClip();
	  int spill = Math.max(algorithm == FINITE_DIFF_VSPILL2 ? 2 : vDerivSpill, aDerivSpill);
	  int startFrame = Math.max(frameNumber - spill * clip.getStepSize(), clip.getStartFrameNumber());
	  updateDerivatives(panel, startFrame, 2 * spill + 1);
	}

	/**
	 * Updates all velocity and acceleration steps on a TrackerPanel.
	 * 
	 * @param panel the TrackerPanel
	 */
	private void updatePanelDerivatives(TrackerPanel panel) {
		if (refreshDataLater)
			return;
		VideoClip clip = panel.getPlayer().getVideoClip();
		updateDerivatives(panel, clip.getStartFrameNumber(), clip.getStepCount());
	}

	/**
	 * Updates velocity and acceleration steps for a specified start frame and step
	 * count.
	 * 
	 * @param panel the TrackerPanel
	 * @param startFrame   the start frame
	 * @param stepCount    the step count
	 */
	protected void updateDerivatives(TrackerPanel panel, int startFrame, int stepCount) {
		if (panel.isWorldPanel() && !((WorldPanel) panel).isActive()) {
			return;
		}
		VideoClip clip = panel.getPlayer().getVideoClip();

//		OSPLog.debug("PointMass " + name + " updateDerivatives start " + startFrame + " for steps " + stepCount);

		// initialize data arrays
		if (derivData[2] == null)
			derivData[2] = yData;
		if (xData.length < steps.array.length) {
			derivData[1] = xData = new double[steps.array.length + 5];
			derivData[2] = yData = new double[steps.array.length + 5];
			derivData[3] = validData = new boolean[steps.array.length + 5];
		}
		// set up derivative parameters
		params[1] = startFrame;
		params[2] = clip.getStepSize();
		params[3] = stepCount;
		// set up position data
		for (int i = 0; i < validData.length; i++)
			validData[i] = false;
		Step[] stepArray = steps.array;
		for (int n = 0; n < stepArray.length; n++) {
			if (stepArray[n] != null && clip.includesFrame(n)) {
				PositionStep step = (PositionStep) stepArray[n];
				Point2D p = step.getPosition().getWorldPosition(panel);
				xData[n] = p.getX(); // worldspace position
				yData[n] = p.getY(); // worldspace position
				validData[n] = true;
			}
		}
		// unlock track while updating
		boolean isLocked = locked; // save for later restoration
		locked = false;
		boolean labelsVisible = isLabelsVisible(panel);

		// evaluate derivatives in worldspace coordinates
		double[] xDeriv1; // first deriv
		double[] yDeriv1; // first deriv
		double[] xDeriv2; // second deriv
		double[] yDeriv2; // second deriv
//    FINITE_DIFF = 0;
//  	protected static final int BOUNCE_DETECT = 1;
//  	protected static final int FINITE_DIFF_VSPREAD2
		if (algorithm == BOUNCE_DETECT) {
			params[0] = bounceDerivsSpill; // spill
			Object[] result = bounceDerivs.evaluate(derivData);
			xDeriv1 = (double[]) result[0];
			yDeriv1 = (double[]) result[1];
			xDeriv2 = (double[]) result[2];
			yDeriv2 = (double[]) result[3];
		} else {
			params[0] = algorithm == FINITE_DIFF_VSPILL2 ? 2 : vDerivSpill; // spill
			Object[] result = vDeriv.evaluate(derivData);
			xDeriv1 = (double[]) result[0];
			yDeriv1 = (double[]) result[1];
			params[0] = aDerivSpill; // spill
			result = aDeriv.evaluate(derivData);
			xDeriv2 = (double[]) result[2];
			yDeriv2 = (double[]) result[3];
		}
		// create, delete and/or set components of velocity vectors
		StepArray array = panelVMap.get(panel.getID());
		int endFrame = startFrame + (stepCount - 1) * clip.getStepSize();
		int end = Math.min(endFrame, xDeriv1.length - 1);
		for (int n = startFrame; n <= end; n++) {
			VectorStep v = (VectorStep) array.getStep(n);
			if ((Double.isNaN(xDeriv1[n]) || !validData[n]) && v == null)
				continue;
			if (!Double.isNaN(xDeriv1[n]) && validData[n]) {
				double x = panel.getCoords().worldToImageXComponent(n, xDeriv1[n], yDeriv1[n]);
				double y = panel.getCoords().worldToImageYComponent(n, xDeriv1[n], yDeriv1[n]);
				if (v == null) { // create new vector
					TPoint p = ((PositionStep) getStep(n)).getPosition();
					v = new VectorStep(this, n, p.getX(), p.getY(), x, y, Step.TYPE_VELOCITY);
					v.setTipEnabled(false);
					v.getHandle().setStepEditTrigger(true);
					v.setDefaultPointIndex(2); // handle
					v.setFootprint(vFootprint);
					v.setLabelVisible(labelsVisible);
					v.setRolloverVisible(!labelsVisible);
					v.attach(p);
					array.setStep(n, v);
					panel.addDirtyRegion(null);// v.getBounds(panel));
				} else if (v.getXComponent() != x
						|| v.getYComponent() != y) {
					panel.addDirtyRegion(null);// v.getBounds(panel));
					v.attach(v.getAttachmentPoint());
					v.setXYComponents(x, y);
					panel.addDirtyRegion(null);// v.getBounds(panel));
				} else
					v.attach(v.getAttachmentPoint());
			} else {
				array.setStep(n, null);
				panel.addDirtyRegion(null);// v.getBounds(panel));
			}
		}

		// create, delete and/or set components of accel vectors
		array = panelAMap.get(panel.getID());
		end = Math.min(endFrame, xDeriv2.length - 1);
		for (int n = startFrame; n <= end; n++) {
			VectorStep a = (VectorStep) array.getStep(n);
			if ((Double.isNaN(xDeriv2[n]) || !validData[n]) && a == null)
				continue;
			if (!Double.isNaN(xDeriv2[n]) && validData[n]) {
				double x = panel.getCoords().worldToImageXComponent(n, xDeriv2[n], yDeriv2[n]);
				double y = panel.getCoords().worldToImageYComponent(n, xDeriv2[n], yDeriv2[n]);
				if (a == null) {
					TPoint p = ((PositionStep) getStep(n)).getPosition();
					a = new VectorStep(this, n, p.getX(), p.getY(), x, y, Step.TYPE_ACCELERATION);
					a.getHandle().setStepEditTrigger(true);
					a.setTipEnabled(false);
					a.setDefaultPointIndex(2); // handle
					a.setFootprint(aFootprint);
					a.setLabelVisible(labelsVisible);
					a.setRolloverVisible(!labelsVisible);
					a.attach(p);
					array.setStep(n, a);
					panel.addDirtyRegion(null);// a.getBounds(panel));
				} else if ((int) (100 * a.getXComponent()) != (int) (100 * x)
						|| (int) (100 * a.getYComponent()) != (int) (100 * y)) {
					panel.addDirtyRegion(null);// a.getBounds(panel));
					a.attach(a.getAttachmentPoint());
					a.setXYComponents(x, y);
					panel.addDirtyRegion(null);// a.getBounds(panel));
				} else
					a.attach(a.getAttachmentPoint());
			} else {
				array.setStep(n, null);
				panel.addDirtyRegion(null);// a.getBounds(panel));
			}
		}
		// restore locked state
		locked = isLocked;
		// repaint dirty region
		panel.repaintDirtyRegion();
	}

	/**
	 * Gets the rotational data.
	 * 
	 * @return Object[] {theta, omega, alpha}
	 */
	protected Object[] getRotationData() {
		// initialize data arrays once, for all panels
		derivData[2] = null;
		if (xData.length < steps.array.length) {
			derivData[1] = xData = new double[steps.array.length + 5];
			yData = new double[steps.array.length + 5];
			derivData[3] = validData = new boolean[steps.array.length + 5];
		}
		for (int i = 0; i < steps.array.length; i++)
			validData[i] = false;
		// set up derivative parameters
		VideoClip clip = tp.getPlayer().getVideoClip();
		params[1] = clip.getStartFrameNumber();
		params[2] = clip.getStepSize();
		params[3] = clip.getStepCount();
		// set up angular position data
		Step[] stepArray = steps.array;
		double rotation = 0;
		double prevAngle = 0;
		for (int n = 0; n < stepArray.length; n++) {
			if (stepArray[n] != null && clip.includesFrame(n)) {
				PositionStep step = (PositionStep) stepArray[n];
				Point2D p = step.getPosition().getWorldPosition(tp);
				double angle = Math.atan2(p.getY(), p.getX()); // between +/-pi
				// determine the cumulative rotation angle
				double delta = angle - prevAngle;
				if (delta < -Math.PI)
					delta += 2 * Math.PI;
				else if (delta > Math.PI)
					delta -= 2 * Math.PI;
				rotation += delta;
				prevAngle = angle;
				xData[n] = rotation;
				validData[n] = true;
			} else
				xData[n] = Double.NaN;
		}
		// unlock track while updating
		boolean isLocked = locked; // save for later restoration
		locked = false;

		// evaluate first derivative
		params[0] = vDerivSpill; // spill
		Object[] result = vDeriv.evaluate(derivData);
		double[] omega = (double[]) result[0];

		// evaluate second derivative
		params[0] = aDerivSpill; // spill
		result = aDeriv.evaluate(derivData);
		double[] alpha = (double[]) result[2];

		// restore locked state
		locked = isLocked;
		return new Object[] { xData, omega, alpha };
	}

	/**
	 * Gets the rotational data for a range of frame numbers.
	 * 
	 * @param startFrame the start frame
	 * @param stepCount  the number of steps
	 * @return Object[] {theta, omega, alpha}
	 */
	protected Object[] getRotationData(int startFrame, int stepCount) {
		// initialize data arrays once, for all panels
		if (xData.length < steps.array.length) {
			derivData[1] = xData = new double[steps.array.length + 5];
			derivData[2] = yData = new double[steps.array.length + 5];
			derivData[3] = validData = new boolean[steps.array.length + 5];
		}
		for (int i = 0; i < steps.array.length; i++)
			validData[i] = false;
		// set up derivative parameters
		VideoClip clip = tp.getPlayer().getVideoClip();
		params[1] = startFrame;
		params[2] = clip.getStepSize();
		params[3] = stepCount;
		// set up angular position data
		Step[] stepArray = steps.array;
		double rotation = 0;
		double prevAngle = 0;
		for (int n = 0; n < stepArray.length; n++) {
			if (stepArray[n] != null && clip.includesFrame(n)) {
				PositionStep step = (PositionStep) stepArray[n];
				Point2D p = step.getPosition().getWorldPosition(tp);
				double angle = Math.atan2(p.getY(), p.getX()); // between +/-pi
				// determine the cumulative rotation angle
				double delta = angle - prevAngle;
				if (delta < -Math.PI)
					delta += 2 * Math.PI;
				else if (delta > Math.PI)
					delta -= 2 * Math.PI;
				rotation += delta;
				prevAngle = angle;
				xData[n] = rotation;
//				yData[n] = 0; // ignored
				validData[n] = true;
			} else
				xData[n] = Double.NaN;
		}
		// unlock track while updating
		boolean isLocked = locked; // save for later restoration
		locked = false;
		// evaluate first derivative
		params[0] = vDerivSpill; // spill
		Object[] result = vDeriv.evaluate(derivData);
		double[] omega = (double[]) result[0];
		boolean[] validDeriv = (boolean[]) result[2];
		for (int i = 0; i < omega.length; i++) {
			if (!validDeriv[i])
				omega[i] = Double.NaN;
		}
		// evaluate second derivative
		params[0] = aDerivSpill; // spill
		result = aDeriv.evaluate(derivData);
		double[] alpha = (double[]) result[2];
		// restore locked state
		locked = isLocked;
		return new Object[] { xData, omega, alpha };
	}

	/**
	 * Overrides TTrack erase method to include v and a.
	 */
	@Override
	public void erase() {
		if (tp == null)
			return;
		super.erase(); // erases all steps on all panels
		for (int j = 0; j < tp.andWorld.size(); j++) {
			Integer panelID = tp.andWorld.get(j);
			// erase velocity and acceleration steps
			if (panelVMap.get(panelID) != null) {
				Step[] stepArray = getVelocities(panelID);
				for (int i = 0; i < stepArray.length; i++)
					if (stepArray[i] != null)
						stepArray[i].erase(panelID);
				stepArray = getAccelerations(panelID);
				for (int i = 0; i < stepArray.length; i++)
					if (stepArray[i] != null)
						stepArray[i].erase(panelID);
			}
		}
	}

	/**
	 * Overrides TTrack remark method.
	 */
	@Override
	public void remark() {
		super.remark();
		for (int j = 0; j < tp.andWorld.size(); j++) {
			Integer panelID = tp.andWorld.get(j);
			Step[] stepArray = getVelocities(panelID);
			for (int i = 0; i < stepArray.length; i++)
				if (stepArray[i] != null) {
					stepArray[i].remark(panelID);
				}
			stepArray = getAccelerations(panelID);
			for (int i = 0; i < stepArray.length; i++)
				if (stepArray[i] != null)
					stepArray[i].remark(panelID);
		}
	}

	/**
	 * Overrides TTrack erase method.
	 *
	 * @param panelID TrackerPanel ID
	 */
	@Override
	public void erase(Integer panelID) {
		super.erase(panelID);
		Step[] stepArray = getVelocities(panelID);
		for (int i = 0; i < stepArray.length; i++)
			if (stepArray[i] != null)
				stepArray[i].erase(panelID);
		stepArray = getAccelerations(panelID);
		for (int j = 0; j < stepArray.length; j++)
			if (stepArray[j] != null)
				stepArray[j].erase(panelID);
	}

	/**
	 * Overrides TTrack remark method.
	 *
	 * @param panelID TrackerPanel ID
	 */
	@Override
	public void remark(Integer panelID) {
		super.remark(panelID);
		Step[] stepArray = getVelocities(panelID);
		for (int i = 0; i < stepArray.length; i++)
			if (stepArray[i] != null) {
				stepArray[i].remark(panelID);
			}
		stepArray = getAccelerations(panelID);
		for (int j = 0; j < stepArray.length; j++)
			if (stepArray[j] != null)
				stepArray[j].remark(panelID);
	}

	/**
	 * Adds events for TrackerPanel.
	 * 
	 * @param panel the new TrackerPanel
	 */
	@Override
	public void setTrackerPanel(TrackerPanel panel) {
		if (tp != null) {	
//			tp.removePropertyChangeListener(ImageCoordSystem.PROPERTY_COORDS_TRANSFORM, this);
			tp.removePropertyChangeListener(VideoClip.PROPERTY_VIDEOCLIP_STEPSIZE, this);
		}
		super.setTrackerPanel(panel);
		if (tp != null) {
//			tp.addPropertyChangeListener(ImageCoordSystem.PROPERTY_COORDS_TRANSFORM, this);
			tp.addPropertyChangeListener(VideoClip.PROPERTY_VIDEOCLIP_STEPSIZE, this);
		}
	}

	/**
	 * Responds to property change events.
	 *
	 * @param e the property change event
	 */
	@Override
	public void propertyChange(PropertyChangeEvent e) {
		if (e.getSource() instanceof TrackerPanel) {
			switch (e.getPropertyName()) {
			case Video.PROPERTY_VIDEO_COORDS:
				invalidateData(Boolean.FALSE);
				updateDerivatives();
				break;
			case ImageCoordSystem.PROPERTY_COORDS_TRANSFORM:
				invalidateData(Boolean.FALSE);
//				updateDerivatives();
				break;
			case VideoClip.PROPERTY_VIDEOCLIP_STEPSIZE:
				updateDerivatives();
				invalidateData(null);
				int stepSize = tp.getPlayer().getVideoClip().getStepSize();
				if (Tracker.warnSkippedStep && stepSizeWhenFirstMarked > 1 && stepSize != stepSizeWhenFirstMarked) {
					JDialog warning = getStepSizeWarningDialog();
					if (warning != null)
						warning.setVisible(true);
				}
				break;
			case Trackable.PROPERTY_ADJUSTING:
				refreshDataLater = (Boolean) e.getNewValue();
				if (!refreshDataLater) { // stopped adjusting
					updateDerivatives();
					fireDataButDontInvalidateIt();
				}
				break;
			}
			super.propertyChange(e);

		}
	}

	/**
	 * BH! Is this intentional ?
	 * 
	 * @param newObject
	 */
	private void fireDataButDontInvalidateIt() {
		// should this be invalidateData(null) ?
		firePropertyChange(PROPERTY_TTRACK_DATA, null, null); // $NON-NLS-1$
	}

	/**
	 * Returns a menu with items that control this track.
	 *
	 * @param panel the tracker panel
	 * @return a menu
	 */
	@Override
	public JMenu getMenu(TrackerPanel panel, JMenu menu0) {
		JMenu menu = super.getMenu(panel, menu0);
		if (menu0 == null)
			return menu;

		createMenuIfNecessary();

		// remove delete item from end and its separator
		removeDeleteTrackItem(menu); 

		// prepare vector footprint menus
		vFootprintMenu.setText(TrackerRes.getString("TTrack.MenuItem.Footprint")); //$NON-NLS-1$
		aFootprintMenu.setText(TrackerRes.getString("TTrack.MenuItem.Footprint")); //$NON-NLS-1$
		vFootprintMenu.removeAll();
		final ActionListener vFootprintListener = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String footprintName = e.getActionCommand();
				if (getVelocityFootprint().getName().equals(footprintName))
					return;
				XMLControl control = new XMLControlElement(PointMass.this);
				setVelocityFootprint(footprintName);
				Undo.postTrackEdit(PointMass.this, control);
			}
		};
		Footprint[] fp = getVelocityFootprints();
		JMenuItem item;
		for (int i = 0; i < fp.length; i++) {
			BasicStroke stroke = fp[i].getStroke();
			fp[i].setStroke(
					new BasicStroke(stroke.getLineWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 8, null, 0));
			item = new JMenuItem(fp[i].getDisplayName(), fp[i].getIcon(21, 16));
			if (fp[i] == vFootprint) {
				item.setBorder(BorderFactory.createLineBorder(item.getBackground().darker()));
			}
			item.setActionCommand(fp[i].getName());
			item.addActionListener(vFootprintListener);
			vFootprintMenu.add(item);
			fp[i].setStroke(stroke);
		}
		aFootprintMenu.removeAll();
		final ActionListener aFootprintListener = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String footprintName = e.getActionCommand();
				if (getAccelerationFootprint().getName().equals(footprintName))
					return;
				XMLControl control = new XMLControlElement(PointMass.this);
				setAccelerationFootprint(footprintName);
				Undo.postTrackEdit(PointMass.this, control);
			}
		};
		fp = getAccelerationFootprints();
		for (int i = 0; i < fp.length; i++) {
			BasicStroke stroke = fp[i].getStroke();
			fp[i].setStroke(
					new BasicStroke(stroke.getLineWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 8, null, 0));
			item = new JMenuItem(fp[i].getDisplayName(), fp[i].getIcon(21, 16));
			if (fp[i] == aFootprint) {
				item.setBorder(BorderFactory.createLineBorder(item.getBackground().darker()));
			}
			item.setActionCommand(fp[i].getName());
			item.addActionListener(aFootprintListener);
			aFootprintMenu.add(item);
			fp[i].setStroke(stroke);
		}
		// add showFiltered item for PointMass only
		if (this.getClass()==PointMass.class) { 
			TMenuBar.checkAddMenuSep(menu);
			showFilteredItem.setText(TrackerRes.getString("PointMass.MenuItem.Filter.Text")); //$NON-NLS-1$
			showFilteredItem.setSelected(filteredPM != null && filteredPM.isOpen());
			menu.add(showFilteredItem);
		}

		// if video is not null, add autotrack item just below filterItem 
		if (panel.isEnabled("track.autotrack") && !isDependent()) { //$NON-NLS-1$
			autotrackItem.setText(TrackerRes.getString("PointMass.MenuItem.Autotrack")); //$NON-NLS-1$
			autotrackItem.setEnabled(panel.getVideo() != null);
			boolean added = false;
			for (int i = 0; i < menu.getItemCount(); i++) {
				JMenuItem next = menu.getItem(i);
				if (next == showFilteredItem) {
					menu.insert(autotrackItem, i+1);
					added = true;
				}
			}
			if (!added)
				menu.add(autotrackItem); // just in case
		}

		// add autoAdvance and markByDefault items
		if (panel.isEnabled("track.autoAdvance") || //$NON-NLS-1$
				panel.isEnabled("track.markByDefault")) { //$NON-NLS-1$
			TMenuBar.checkAddMenuSep(menu);
			if (panel.isEnabled("track.autoAdvance")) //$NON-NLS-1$
				menu.add(autoAdvanceItem);
			if (panel.isEnabled("track.markByDefault")) //$NON-NLS-1$
				menu.add(markByDefaultItem);
		}
		// add velocity and accel menus
		TMenuBar.checkAddMenuSep(menu);
		velocityMenu.setText(TrackerRes.getString("PointMass.MenuItem.Velocity")); //$NON-NLS-1$
		accelerationMenu.setText(TrackerRes.getString("PointMass.MenuItem.Acceleration")); //$NON-NLS-1$
		vColorItem.setText(TrackerRes.getString("TTrack.MenuItem.Color")); //$NON-NLS-1$
		aColorItem.setText(TrackerRes.getString("TTrack.MenuItem.Color")); //$NON-NLS-1$
		vTailsToOriginItem.setText(TrackerRes.getString("Vector.MenuItem.ToOrigin")); //$NON-NLS-1$
		aTailsToOriginItem.setText(TrackerRes.getString("Vector.MenuItem.ToOrigin")); //$NON-NLS-1$
		vTailsToPositionItem.setText(TrackerRes.getString("PointMass.MenuItem.VectorsToPosition")); //$NON-NLS-1$
		aTailsToPositionItem.setText(TrackerRes.getString("PointMass.MenuItem.VectorsToPosition")); //$NON-NLS-1$
		vVisibleItem.setText(TrackerRes.getString("TTrack.MenuItem.Visible")); //$NON-NLS-1$
		aVisibleItem.setText(TrackerRes.getString("TTrack.MenuItem.Visible")); //$NON-NLS-1$
		menu.add(velocityMenu);
		menu.add(accelerationMenu);
		// replace delete item
		if (panel.isEnabled("track.delete")) { //$NON-NLS-1$
			TMenuBar.checkAddMenuSep(menu);
			menu.add(deleteStepItem);
			menu.add(clearStepsItem);
			menu.add(deleteTrackItem);
		}
		return menu;
	}

	/**
	 * Overrides TTrack getToolbarTrackComponents method.
	 *
	 * @param panel the tracker panel
	 * @return a list of components
	 */
	@Override
	public ArrayList<Component> getToolbarTrackComponents(TrackerPanel panel) {
		ArrayList<Component> list = super.getToolbarTrackComponents(panel);
		list.add(massLabel);
		massField.setEnabled(!isLocked());
		massField.setValue(getMass());
		massField.setUnits(panel.getUnits(this, dataVariables[26]));
		list.add(massField);
		list.add(mSeparator);
		return list;
	}

	/**
	 * Overrides TTrack getToolbarPointComponents method.
	 *
	 * @param panel the tracker panel
	 * @param point        the TPoint
	 * @return a list of components
	 */
	@Override
	public ArrayList<Component> getToolbarPointComponents(TrackerPanel panel, TPoint point) {
		Step step = getStep(point, panel);
		ArrayList<Component> list = super.getToolbarPointComponents(panel, point);
		if (step == null)
			return list;
		int n = step.getFrameNumber();
		n = panel.getPlayer().getVideoClip().frameToStep(n);
		NumberField[] fields = getNumberFieldsForStep(step);
		if (step instanceof VectorStep) {
			boolean xMass = panel.getToolBar(true).xMassButton.isSelected();
			if (isVelocity(step)) {
				if (xMass) {
					xLabel.setText(dataVariables[18]);
					yLabel.setText(dataVariables[19]);
					magLabel.setText(dataVariables[20]);
					angleLabel.setText(dataVariables[21]);
				} else {
					xLabel.setText(dataVariables[5]);
					yLabel.setText(dataVariables[6]);
					magLabel.setText(dataVariables[7]);
					angleLabel.setText(dataVariables[8]);
				}
			} else if (isAcceleration(step)) {
				if (xMass) {
					xLabel.setText(fieldVariables[18]);
					yLabel.setText(fieldVariables[19]);
					magLabel.setText(fieldVariables[20]);
					angleLabel.setText(fieldVariables[21]);
				} else {
					xLabel.setText(dataVariables[9]);
					yLabel.setText(dataVariables[10]);
					magLabel.setText(dataVariables[11]);
					angleLabel.setText(dataVariables[12]);
				}
			}
		} else {
			xLabel.setText(dataVariables[1]);
			yLabel.setText(dataVariables[2]);
			magLabel.setText(dataVariables[3]);
			angleLabel.setText(dataVariables[4]);
			for (NumberField f : fields) {
				f.setEnabled(!isLocked());
			}
		}

		list.add(stepLabel);
		list.add(stepValueLabel);
		list.add(tSeparator);
		list.add(xLabel);
		list.add(fields[0]);
		list.add(xSeparator);
		list.add(yLabel);
		list.add(fields[1]);
		list.add(ySeparator);
		list.add(magLabel);
		list.add(fields[2]);
		list.add(magSeparator);
		list.add(angleLabel);
		list.add(fields[3]);
		list.add(angleSeparator);
		return list;
	}
	
	@Override
	public Map<String, NumberField[]> getNumberFields() {
		if (numberFields.isEmpty()) {
			numberFields.put(fieldVariables[0], new NumberField[] { massField });
			numberFields.put(fieldVariables[1], new NumberField[] { tField });
			numberFields.put(fieldVariables[2], new NumberField[] { xField });
			numberFields.put(fieldVariables[3], new NumberField[] { yField });
			numberFields.put(fieldVariables[4], new NumberField[] { magField });
			numberFields.put(fieldVariables[5], new NumberField[] { angleField });
			numberFields.put(fieldVariables[6], new NumberField[] { vectorFields[0][0] });
			numberFields.put(fieldVariables[7], new NumberField[] { vectorFields[0][1] });
			numberFields.put(fieldVariables[8], new NumberField[] { vectorFields[0][2] });
			numberFields.put(fieldVariables[9], new NumberField[] { vectorFields[0][3] });
			numberFields.put(fieldVariables[10], new NumberField[] { vectorFields[1][0] });
			numberFields.put(fieldVariables[11], new NumberField[] { vectorFields[1][1] });
			numberFields.put(fieldVariables[12], new NumberField[] { vectorFields[1][2] });
			numberFields.put(fieldVariables[13], new NumberField[] { vectorFields[1][3] });
			numberFields.put(fieldVariables[14], new NumberField[] { vectorFields[2][0] });
			numberFields.put(fieldVariables[15], new NumberField[] { vectorFields[2][1] });
			numberFields.put(fieldVariables[16], new NumberField[] { vectorFields[2][2] });
			numberFields.put(fieldVariables[17], new NumberField[] { vectorFields[2][3] });
			numberFields.put(fieldVariables[18], new NumberField[] { vectorFields[3][0] });
			numberFields.put(fieldVariables[19], new NumberField[] { vectorFields[3][1] });
			numberFields.put(fieldVariables[20], new NumberField[] { vectorFields[3][2] });
			numberFields.put(fieldVariables[21], new NumberField[] { vectorFields[3][3] });
		}
		return numberFields;
	}

//__________________________ static methods ___________________________

	/**
	 * Returns an ObjectLoader to save and load data for this class.
	 *
	 * @return the object loader
	 */
	public static XML.ObjectLoader getLoader() {
		XML.setLoader(FrameData.class, new FrameDataLoader());
		return new Loader();
	}

	/**
	 * A class to save and load data for this class.
	 */
	static class Loader implements XML.ObjectLoader {

		@Override
		public void saveObject(XMLControl control, Object obj) {
			PointMass p = (PointMass) obj;
			// save mass
			control.setValue("mass", p.getMass()); //$NON-NLS-1$
			// save track data
			XML.getLoader(TTrack.class).saveObject(control, obj);
			// save velocity and acceleration footprint and color if not default
			Footprint fp = p.getVelocityFootprint();
			if (!fp.getColor().equals(p.getColor())) {
				control.setValue("velocity_color", fp.getColor()); //$NON-NLS-1$
			}
			if (!fp.getName().equals(p.getVelocityFootprints()[0].getName())) {
				control.setValue("velocity_footprint", fp.getName()); //$NON-NLS-1$
			}
			fp = p.getAccelerationFootprint();
			if (!fp.getColor().equals(p.getColor())) {
				control.setValue("acceleration_color", fp.getColor()); //$NON-NLS-1$
			}
			if (!fp.getName().equals(p.getAccelerationFootprints()[0].getName())) {
				control.setValue("acceleration_footprint", fp.getName()); //$NON-NLS-1$
			}
			// save step data if not dependent
			if (!p.isDependent()) {
				Step[] steps = p.getSteps();
				FrameData[] data = new FrameData[steps.length];
				for (int n = 0; n < steps.length; n++) {
					if (steps[n] == null)
						continue;
					data[n] = new FrameData((PositionStep) steps[n]);
				}
				control.setValue("framedata", data); //$NON-NLS-1$
			}
			// save keyFrames
			int[] keys = new int[p.keyFrames.size()];
			int i = 0;
			for (Integer n : p.keyFrames) {
				keys[i] = n;
				i++;
			}
			control.setValue("keyFrames", keys); //$NON-NLS-1$
			// save filteredPM if non-null with non-null filter
			if (p.filteredPM != null && p.filteredPM.filter != null) { 
				control.setValue("filtered_filter", p.filteredPM.filter); //$NON-NLS-1$
				control.setValue("filtered_colorRGB", p.filteredPM.getColor().getRGB()); //$NON-NLS-1$
				control.setValue("filtered_footprint", p.filteredPM.getFootprintName()); //$NON-NLS-1$
				control.setValue("filtered_open", p.filteredPM.isOpen()); //$NON-NLS-1$
			}
		}

		@Override
		public Object createObject(XMLControl control) {
			return new PointMass();
		}

		@Override
		public Object loadObject(XMLControl control, Object obj) {
			PointMass p = (PointMass) obj;
			// load track data
			XML.getLoader(TTrack.class).loadObject(control, obj);
			boolean locked = p.isLocked();
			p.setLocked(false);
			// load mass
			double m = control.getDouble("mass"); //$NON-NLS-1$
			if (!Double.isNaN(m)) {
				p.setMass(m);
			}
			// load velocity and acceleration footprint and color
			Color c = (Color) control.getObject("velocity_color"); //$NON-NLS-1$
			if (c != null)
				p.setVelocityColor(c);
			else
				p.setVelocityColor(p.getColor());
			String s = control.getString("velocity_footprint"); //$NON-NLS-1$
			if (s != null)
				p.setVelocityFootprint(s);
			else
				p.setVelocityFootprint(p.getVelocityFootprints()[0].getName());

			c = (Color) control.getObject("acceleration_color"); //$NON-NLS-1$
			if (c != null)
				p.setAccelerationColor(c);
			else
				p.setAccelerationColor(p.getColor());
			s = control.getString("acceleration_footprint"); //$NON-NLS-1$
			if (s != null)
				p.setAccelerationFootprint(s);
			else
				p.setAccelerationFootprint(p.getAccelerationFootprints()[0].getName());

			// load step and keyframe data
			FrameData[] data = (FrameData[]) control.getObject("framedata"); //$NON-NLS-1$
			if (data != null) {
				p.loading = true;
				for (int n = 0; n < data.length; n++) {
					if (data[n] == null) {
						p.steps.setStep(n, null);
						continue;
					}
					PositionStep step = (PositionStep) p.getStep(n);
					if (step != null) {
						step.getPosition().setLocation(data[n].x, data[n].y);
						step.erase();
					} else {
						p.createStep(n, data[n].x, data[n].y);
					}
				}
				
				if (!p.isDependent()) {
					// delete existing steps, if any, beyond the frame data length
					Step[] steps = p.getSteps();
					for (int n = data.length; n < steps.length; n++) {
						p.steps.setStep(n, null);
					}
				}

				p.updateDerivatives();
				// BH! don't set dataValid = false???
				p.fireDataButDontInvalidateIt();
				p.loading = false;
			}
			
			p.keyFrames.clear();
			// no keyframes in early pointmass xml, so for those treat all as keyframes 
			int[] keys = (int[]) control.getObject("keyFrames"); //$NON-NLS-1$

			// saved key frames use the same numbering as the saved "framedata" array,
			// so apply the same frameShift that getObject("framedata") applied
			// (p.tp is still null during load, so get the panel from the AsyncLoader)
			Object loaderData = ((XMLControlElement) control).getData();
			if (keys != null && loaderData instanceof TrackerIO.AsyncLoader) {
				int shift = ((TrackerIO.AsyncLoader) loaderData).panel().getPlayer().getVideoClip().frameShift;
				if (shift > 0) {
					int[] shifted = new int[keys.length];
					int count = 0;
					for (int k : keys) {
						if (k - shift >= 0)
							shifted[count++] = k - shift;
					}
					keys = java.util.Arrays.copyOf(shifted, count);
				}
			}
			
			if (keys != null && keys.length > 0) {
				for (int i : keys) {
					p.keyFrames.add(i);
				}
			}
			else {
				Step[] steps = p.getSteps();
				for (int i = 0; i < steps.length; i++) {
					if (steps[i] != null)
						p.keyFrames.add(i);
				}
			}

			//load filteredPointMass data if present (older files have no filter; default null)
			s = control.getString("filtered_footprint");
			if (s != null) {
				p.filter = (MotionFilter) control.getObject("filtered_filter");
				p.filteredColor = control.getInt("filtered_colorRGB");
				p.filteredFootprintName = s;
				p.filteredOpen = control.getBoolean("filtered_open");
			}

			p.setLocked(locked);
			return obj;
		}
	}

//__________________________ protected methods ___________________________

	/**
	 * Creates the GUI.
	 */
	protected void createGUI() {
		// create toolbar components
		// mass field
		massLabel = new JLabel(dataVariables[26]);
		massLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 2));
		massField = new TrackNumberField();
		massField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String rawText = massField.getText();
				setMass(massField.getValue());
				checkMassUnits(rawText);
				massField.setValue(getMass());
				massField.requestFocusInWindow();
			}
		});
		massField.addMouseListener(formatMouseListener);
		// add focus listener
		massField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				if (massField.getBackground().equals(Color.yellow)) {
					String rawText = massField.getText();
					setMass(massField.getValue());
					checkMassUnits(rawText);
					massField.setValue(getMass());
				}
			}
		});
		massField.setMinValue(MINIMUM_MASS);
		massField.setBorder(xField.getBorder());
		ChangeListener xyListener = new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				setXY();
			}
		};
		vectorFields = new NumberField[4][4];
		for (int i = 0; i < 4; i++) {
			for (int j = 0; j < 3; j++) {
				vectorFields[i][j] = new TrackNumberField();
				vectorFields[i][j].setEditable(false);
				vectorFields[i][j].setBorder(fieldBorder);
				vectorFields[i][j].addMouseListener(formatMouseListener);
			}
			vectorFields[i][3] = new TrackDecimalField(1);
			vectorFields[i][3].addMouseListener(formatAngleMouseListener);
			vectorFields[i][3].setEditable(false);
			vectorFields[i][3].setBorder(fieldBorder);
		}

		xSpinner.addChangeListener(xyListener);
		// xy action
		Action xyAction = new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setXY();
				((NumberField) e.getSource()).requestFocusInWindow();
			}
		};
		// xy focus listener
		FocusListener xyFocusListener = new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				setXY();
			}
		};
		// magAngle action
		Action magAngleAction = new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setMagAngle();
				((NumberField) e.getSource()).requestFocusInWindow();
			}
		};
		// magAngle focus listener
		FocusListener magAngleFocusListener = new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				setMagAngle();
			}
		};
		// add action and focus listeners
		xField.addActionListener(xyAction);
		yField.addActionListener(xyAction);
		xField.addFocusListener(xyFocusListener);
		yField.addFocusListener(xyFocusListener);
		magField.addActionListener(magAngleAction);
		angleField.addActionListener(magAngleAction);
		magField.addFocusListener(magAngleFocusListener);
		angleField.addFocusListener(magAngleFocusListener);
		mSeparator = Box.createRigidArea(new Dimension(4, 4));

		// createMenuItems();

	}

	protected void createMenuIfNecessary() {
		if (vFootprintMenu != null) {
			return;
		}
		autotrackItem = new JMenuItem(TrackerRes.getString("PointMass.MenuItem.Autotrack")); //$NON-NLS-1$
		autotrackItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				AutoTracker autotracker = tp.getAutoTracker(true);
				autotracker.setTrack(PointMass.this);
				autotracker.getWizard().setVisible(true);
				TFrame.repaintT(tp);
			}
		});
		vFootprintMenu = new JMenu();
		aFootprintMenu = new JMenu();
		velocityMenu = new JMenu();
		accelerationMenu = new JMenu();
		vColorItem = new JMenuItem();
		vColorItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// show color chooser dialog with color of velocity footprint
				Color c = getVelocityFootprint().getColor();
				OSPRuntime.chooseColor(c, TrackerRes.getString("Velocity.Dialog.Color.Title"), (newColor) -> {
					if (newColor != null) {
						XMLControl control = new XMLControlElement(PointMass.this);
						for (Footprint footprint : getVelocityFootprints()) {
							footprint.setColor(newColor);
						}
						Undo.postTrackEdit(PointMass.this, control);
						repaint();
					}
				}

				);
			}
		});
		aColorItem = new JMenuItem();
		aColorItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// show color chooser dialog with color of acceleration footprint
				Color c = getAccelerationFootprint().getColor();
				OSPRuntime.chooseColor(c, TrackerRes.getString("Acceleration.Dialog.Color.Title"), (newColor) -> {//$NON-NLS-1$
				if (newColor != null) {
					XMLControl control = new XMLControlElement(PointMass.this);
					for (Footprint footprint : getAccelerationFootprints()) {
						footprint.setColor(newColor);
					}
					Undo.postTrackEdit(PointMass.this, control);
					repaint();
				}
				});
			}
		});

		vTailsToOriginItem = new JMenuItem();
		aTailsToOriginItem = new JMenuItem();
		vTailsToPositionItem = new JMenuItem();
		aTailsToPositionItem = new JMenuItem();
		vVisibleItem = new JCheckBoxMenuItem();
		aVisibleItem = new JCheckBoxMenuItem();
		velocityMenu.add(vColorItem);
		velocityMenu.add(vFootprintMenu);
		velocityMenu.addSeparator();
		velocityMenu.add(vTailsToOriginItem);
		velocityMenu.add(vTailsToPositionItem);
		accelerationMenu.add(aColorItem);
		accelerationMenu.add(aFootprintMenu);
		accelerationMenu.addSeparator();
		accelerationMenu.add(aTailsToOriginItem);
		accelerationMenu.add(aTailsToPositionItem);
		vVisibleItem.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				// set velocity visibility on all panels that draw this
				for (int j = 0; j < tp.andWorld.size(); j++) {
					TrackerPanel panel = panel(tp.andWorld.get(j));
					setVVisible(panel, vVisibleItem.isSelected());
					panel.repaint();
				}
			}
		});
		aVisibleItem.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				// set accel visibility on all panels
				for (int j = 0; j < tp.andWorld.size(); j++) {
					TrackerPanel panel = panel(tp.andWorld.get(j));
					setAVisible(panel, aVisibleItem.isSelected());
					panel.repaint();
				}
			}
		});
		vTailsToOriginItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				snapToOrigin("v"); //$NON-NLS-1$
			}
		});
		aTailsToOriginItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				snapToOrigin("a"); //$NON-NLS-1$
			}
		});
		vTailsToPositionItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				snapToPosition("v"); //$NON-NLS-1$
			}
		});
		aTailsToPositionItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				snapToPosition("a"); //$NON-NLS-1$
			}
		});

		showFilteredItem = new JCheckBoxMenuItem();
		showFilteredItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (tp == null)
					return;
				if (showFilteredItem.isSelected()) {
					showFilteredPointMass(filter == null);
				}
				else {
					if (filteredPM == null)
						return;
					tp.removeTrack(filteredPM);
					tp.getFilterDialog().setVisible(false);
				}
			}
		});
	}
	
	protected void showFilteredPointMass(boolean showDialog) {
		if (filteredPM == null) {			
			filteredPM = new FilteredPointMass(PointMass.this, filter);
		}
		if (filteredFootprintName != null) {
			filteredPM.setFootprint(filteredFootprintName);
			filteredPM.setColor(new Color(filteredColor));
			filteredFootprintName = null;
		}
		filteredPM.setTrailLength(getTrailLength());
		filteredPM.setVisible(true);
		tp.addTrack(filteredPM);
		tp.setSelectedTrack(filteredPM);
		filteredPM.refreshPositions(true);
		filteredPM.updateDerivatives();
		filteredPM.fireStepsChanged();
		MotionFilterDialog dialog = tp.getFilterDialog();
		dialog.setTargetMass(filteredPM);
		if (showDialog)
			dialog.setVisible(true);
	}

	/**
	 * Gets the velocity StepArray for the specified panel.
	 *
	 * @param panelID TrackerPanel ID
	 * @return the velocity StepArray
	 */
	protected StepArray getVArray(Integer panelID) {
		StepArray v = panelVMap.get(panelID);
		return (v == null ? createMaps(panelID, Step.TYPE_VELOCITY) : v);
	}

	/**
	 * Gets the acceleration StepArray for the specified panel.
	 *
	 * @param panelID TrackerPanel ID
	 * @return the acceleration StepArray
	 */
	protected StepArray getAArray(Integer panelID) {
		StepArray a = panelAMap.get(panelID);
		return (a == null ? createMaps(panelID, Step.TYPE_ACCELERATION) : a);
	}

	/**
	 * JavaScript Maps using strings as keys are orders of magnitude faster than
	 * actual HashMaps.
	 * 
	 * @param panelID TrackerPanel ID
	 * @param retType
	 * @return velocity or acceleration array
	 */
	private StepArray createMaps(Integer panelID, int retType) {
		tList.add(panelID);
		StepArray v = new StepArray();
		panelVMap.put(panelID, v);
		StepArray a = new StepArray();
		panelAMap.put(panelID, a);
		updatePanelDerivatives(panel(panelID));
		return (retType == Step.TYPE_VELOCITY ? v : a);
	}

	/**
	 * Sets the position of the currently selected point based on the values in the
	 * x and y fields.
	 */
	private void setXY() {
		double xValue = xField.getValue();
		double yValue = yField.getValue();
		TPoint p = tp.getSelectedPoint();
		Step step = getStep(p, tp);
		if (step != null) {
			ImageCoordSystem coords = tp.getCoords();
			double x = coords.worldToImageX(tp.getFrameNumber(), xValue, yValue);
			double y = coords.worldToImageY(tp.getFrameNumber(), xValue, yValue);
			p.setXY(x, y);
			Point2D worldPt = p.getWorldPosition(tp);
			xField.setValue(worldPt.getX());
			yField.setValue(worldPt.getY());
			magField.setValue(worldPt.distance(0, 0));
			double theta = Math.atan2(worldPt.getY(), worldPt.getX());
			angleField.setValue(theta);
			p.showCoordinates(tp);
		}
	}

	/**
	 * Sets the position of the currently selected point based on the values in the
	 * magnitude and angle fields.
	 */
	private void setMagAngle() {
		double theta = angleField.getValue();
		double xval = magField.getValue() * Math.cos(theta);
		double yval = magField.getValue() * Math.sin(theta);
		TPoint p = tp.getSelectedPoint();
		Step step = getStep(p, tp);
		if (step != null) {
			ImageCoordSystem coords = tp.getCoords();
			double x = coords.worldToImageX(tp.getFrameNumber(), xval, yval);
			double y = coords.worldToImageY(tp.getFrameNumber(), xval, yval);
			p.setXY(x, y);
			Point2D worldPt = p.getWorldPosition(tp);
			xField.setValue(worldPt.getX());
			yField.setValue(worldPt.getY());
			magField.setValue(worldPt.distance(0, 0));
			theta = Math.atan2(worldPt.getY(), worldPt.getX());
			angleField.setValue(theta);
			p.showCoordinates(tp);
		}
	}

	private void checkMassUnits(String rawText) {
		String[] split = rawText.split(" "); //$NON-NLS-1$
		if (split.length > 1) {
			// find first character not ""
			for (int i = 1; i < split.length; i++) {
				if (!"".equals(split[i])) { //$NON-NLS-1$
					if (split[i].equals(tp.getMassUnit())) {
						tp.setUnitsVisible(true);
					} else {
						int response = JOptionPane.showConfirmDialog(tframe,
								TrackerRes.getString("PointMass.Dialog.ChangeMassUnit.Message") //$NON-NLS-1$
										+ " \"" + split[i] + "\" ?", //$NON-NLS-1$ //$NON-NLS-2$
								TrackerRes.getString("PointMass.Dialog.ChangeMassUnit.Title"), //$NON-NLS-1$
								JOptionPane.YES_NO_OPTION);
						if (response == JOptionPane.YES_OPTION) {
							tp.setMassUnit(split[i], true);
							tp.setUnitsVisible(true);
						}
					}
					break;
				}
			}
		}

	}

	/**
	 * Snaps vectors to the origin.
	 */
	private void snapToOrigin(String type) {
		// snap all vectors to the snapPoint at origin
		TPoint p = tp.getSnapPoint();
		Step[] steps = null;
		Integer panelID = tp.getID();
		if (type.equals("v")) //$NON-NLS-1$
			steps = PointMass.this.getVelocities(panelID);
		else
			steps = PointMass.this.getAccelerations(panelID);
		for (int i = 0; i < steps.length; i++) {
			if (steps[i] != null) {
				VectorStep a = (VectorStep) steps[i];
				if (a.chain != null)
					a.chain.clear();
				// detach any existing point
				a.attach(null);
				a.attach(p);
			}
		}
		repaintAll();
		if (type.equals("v")) //$NON-NLS-1$
			vAtOrigin = true;
		else
			aAtOrigin = true;
	}

	/**
	 * Snaps vectors to the origin.
	 */
	private void snapToPosition(String type) {
		// snap all vectors to the snapPoint
		Step[] steps = null;
		Integer panelID = tp.getID();
		if (type.equals("v")) //$NON-NLS-1$
			steps = PointMass.this.getVelocities(panelID);
		else
			steps = PointMass.this.getAccelerations(panelID);
		for (int i = 0; i < steps.length; i++) {
			if (steps[i] != null) {
				VectorStep v = (VectorStep) steps[i];
				PositionStep p = (PositionStep) getStep(v.n);
				if (v.chain != null)
					v.chain.clear();
				// detach any existing point
				v.attach(null);
				v.attach(p.getPosition());
			}
		}
		repaintAll();
		if (type.equals("v")) //$NON-NLS-1$
			vAtOrigin = false;
		else
			aAtOrigin = false;
	}

	/**
	 * Inner class containing the position data for a single frame number.
	 */
	public static class FrameData {
		double x, y;

		FrameData() {
			/** empty block */
		}

		FrameData(PositionStep p) {
			x = p.getPosition().getX();
			y = p.getPosition().getY();
		}
	}

	/**
	 * A class to save and load a FrameData.
	 */
	private static class FrameDataLoader implements XML.ObjectLoader {

		@Override
		public void saveObject(XMLControl control, Object obj) {
			FrameData data = (FrameData) obj;
			control.setValue("x", data.x); //$NON-NLS-1$
			control.setValue("y", data.y); //$NON-NLS-1$
		}

		@Override
		public Object createObject(XMLControl control) {
			return new FrameData();
		}

		@Override
		public Object loadObject(XMLControl control, Object obj) {
			FrameData data = (FrameData) obj;
			data.x = control.getDouble("x"); //$NON-NLS-1$
			data.y = control.getDouble("y"); //$NON-NLS-1$
			return obj;
		}
	}

}
