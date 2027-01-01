/*
 * The tracker package defines a set of video/image analysis tools
 * built on the Open Source Physics framework by Wolfgang Christian.
 *
 * Copyright (c) 2027 Douglas Brown, Wolfgang Christian, Robert M. Hanson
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

import java.awt.Component;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.BitSet;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.opensourcephysics.controls.OSPLog;
import org.opensourcephysics.display.DataTable;

/**
 * An abstract JScrollPane subclass that displays a single track and maintains a
 * minimim amount of information common to both of its subsclasses,
 * PlotTrackView and TableTrackView.
 * 
 * Primary services provided here for subclasses include:
 * 
 * -Providing a scrollable element
 * 
 * -Handling notifications of property changes within Tracker
 *
 * @author Douglas Brown
 */
@SuppressWarnings("serial")
public abstract class TrackView extends JScrollPane implements PropertyChangeListener {

	private static final String[] panelProps = { //
			TrackerPanel.PROPERTY_TRACKERPANEL_LOADED, //
			TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDPOINT, //
			TrackerPanel.PROPERTY_TRACKERPANEL_UNITS, //
	};

	///// for debugging only:

	private static int TVID = 0;
	@SuppressWarnings("unused")
	private final int myID;
	@SuppressWarnings("unused")
	private final int myType;

	///// set for the life of the object

	private final int trackID;
	protected final Integer panelID;

	/** essencially final */
	protected TFrame frame;

	/**
	 * the TViewChooser that owns (displays) this track view; may be null if this
	 * JScrollPane has not been connected yet; either a TableTView or a PlotTView
	 */
	protected TrackChooserTView viewParent;

	///// common to both PlotTrackView and TableTrackView

	final protected ArrayList<Component> toolbarComponents = new ArrayList<Component>();

	/**
	 * set when needed; never changed; essentially final
	 */
	protected Icon trackIcon;

	// modifiable

	/**
	 * indicates which FRAMES have highlighted data points (usually just one);
	 * this corresponds to a row. 
	 */
	final protected BitSet highlightFrames = new BitSet();
	
	// status flags

	protected boolean clipAdjusting;
	protected boolean forceRefresh;
	protected boolean highlightVisible = true;

	// dataset-related

	protected int myDatasetIndex = -1;
	protected int prevDatasetIndex;

	protected TrackView(TTrack track, TrackerPanel panel, TrackChooserTView chooserView, int myType) {
		trackID = track.getID();
		myID = ++TVID;
		this.myType = myType;
		frame = panel.getTFrame();
		panelID = panel.getID();

		panel.addListeners(panelProps, this);
		viewParent = chooserView;
	}

	protected void dispose() {
		for (TTrack t : TTrack.getValues()) {
			t.removeStepListener(this);
		}
		frame.getTrackerPanelForID(panelID).removeListeners(panelProps, this);
		frame = null;
		viewParent = null;
	}

	abstract void refresh(int frameNumber, int mode);

	abstract void refreshGUI();

	abstract boolean isCustomState();

	abstract JButton getViewButton();

	@Override
	public String getName() {
		return getTrack().getName();
	}

	public Icon getIcon() {
		if (trackIcon == null)
			trackIcon = getTrack().getIcon(21, 16, "point");
		return trackIcon;
	}

	TTrack getTrack() {
		return TTrack.getTrack(trackID);
	}

	public void setDatasetIndex(int index) {
		myDatasetIndex = index;
	}

	/**
	 * Gets the TViewChooser that owns (displays) this track view.
	 * 
	 * @return the TViewChooser. May return null if this JScrollPane is not
	 *         displayed
	 */
	protected TViewChooser getOwner() {
		TViewChooser[] choosers = frame.getViewChoosers(panelID);
		for (int i = 0; i < choosers.length; i++) {
			TView tview = (choosers[i] == null ? null : choosers[i].getSelectedView());
			if (tview == viewParent && viewParent.getTrackView(viewParent.getSelectedTrack()) == this) {
				return choosers[i];
			}
		}
		return null;
	}

	/**
	 * Gets toolbar components for toolbar of parent view
	 *
	 * @return an ArrayList of components to be added to a toolbar
	 */
	public ArrayList<Component> getToolBarComponents() {
		return toolbarComponents;
	}

	/**
	 * Responds to property change events. TrackView receives the following events:
	 * "step" or "steps" from the track.
	 *
	 * @param e the property change event
	 */
	@Override
	public void propertyChange(PropertyChangeEvent e) {
		int stepNumber = Integer.MIN_VALUE;
		int mode = 0;
		TrackerPanel trackerPanel = frame.getTrackerPanelForID(panelID);
		switch (e.getPropertyName()) {
		case TTrack.PROPERTY_TTRACK_STEP:
			stepNumber = (Integer) e.getNewValue();
			mode = (e.getOldValue() == TTrack.HINT_STEP_ADDED_OR_REMOVED ? DataTable.MODE_APPEND_ROW
					: DataTable.MODE_TRACK_STEP);
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDPOINT:
			Step step = trackerPanel.getSelectedStep();
			TTrack track = getTrack();
			if (step != null && trackerPanel.getSelectedTrack() == track) {
				stepNumber = step.getFrameNumber();
			}
			mode = DataTable.MODE_TRACK_SELECTEDPOINT;
			break;
		case TTrack.PROPERTY_TTRACK_STEPS:
			mode = TTrack.HINT_STEPS_SELECTED == e.getOldValue() ? DataTable.MODE_TRACK_SELECTEDPOINT
					: DataTable.MODE_TRACK_STEPS;
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_LOADED:
			mode = DataTable.MODE_TRACK_LOADED;
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_TRACK:
			mode = DataTable.MODE_TRACK_NEW;
			break;
		}
		refresh(stepNumber == Integer.MIN_VALUE ? trackerPanel.getFrameNumber() : stepNumber, mode);
	}

	protected boolean isRefreshEnabled() {
		return frame.isPaintable() && frame.getTrackerPanelForID(panelID).isAutoRefresh()
				&& viewParent.isTrackViewDisplayed(getTrack());
	}

	/**
	 * The user is adjusting the clip using the carets under the VideoPlayer slider.
	 * Minimize the amount of updates.
	 * 
	 * @param frameNo
	 * @param adjusting
	 */
	public void setClipAdjusting(int frameNo, boolean adjusting) {
		clipAdjusting = adjusting;
		if (!adjusting) {
			// Columns will not have changed, but we need a full rewrite of the rows.
			// Give the sytem a chance to propagate all the property changes
			// before updating.
			SwingUtilities.invokeLater(() -> {
				refresh(frameNo, DataTable.MODE_UPDATE_ROWS);
			});
		}
	}

	boolean isClipAdjusting() {
		return clipAdjusting;
	}

	/**
	 * While this is sufficient for PlotTrackView, TableTrackView will still have to
	 * convert this to row numbers;
	 * 
	 * @param frameNumber
	 */
	public void highlightFrames(int frameNumber) {
		highlightFrames.clear();
		StepSet steps = frame.getTrackerPanelForID(panelID).selectedSteps;
		if (steps.size() > 0) {
			for (Step step : steps) {
				if (step.getTrack() != this.getTrack())
					continue;
				highlightFrames.set(step.getFrameNumber());
			}
		} else {
			highlightFrames.set(frameNumber);
		}
	}

	@Override
	public String toString() {
		return "[" + getClass().getSimpleName() + " " + getTrack().getName() + " " + viewParent + " ]";
	}

	@Override
	public void finalize() {
		OSPLog.finalized(this);
	}

}
