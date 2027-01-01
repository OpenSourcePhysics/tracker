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

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
//import java.awt.Frame;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JSeparator;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;

import org.opensourcephysics.cabrillo.tracker.PageTView.TabView;
import org.opensourcephysics.controls.OSPLog;
import org.opensourcephysics.controls.XML;
import org.opensourcephysics.controls.XMLControl;
import org.opensourcephysics.desktop.OSPDesktop;
import org.opensourcephysics.display.DataTable;
import org.opensourcephysics.display.OSPRuntime;
import org.opensourcephysics.display.OSPRuntime.Disposable;
import org.opensourcephysics.display.ResizableIcon;
import org.opensourcephysics.media.core.ClipInspector;
import org.opensourcephysics.media.core.MediaRes;
import org.opensourcephysics.media.core.TPoint;
import org.opensourcephysics.media.core.VideoClip;
import org.opensourcephysics.tools.FontSizer;
import org.opensourcephysics.tools.ResourceLoader;

/**
 * This is the main toolbar for Tracker.
 *
 * @author Douglas Brown
 */
public class TToolBar extends JToolBar implements Disposable, PropertyChangeListener {

	// static fields
	final protected static int[] trailLengths = { 1, 4, 15, 0 };
	final protected static String[] trailLengthNames = { "none", "short", "long", "full" }; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
	final protected static Icon newTrackIcon, pointmassOffIcon, pointmassOnIcon;
	final protected static Icon trackControlIcon, trackControlOnIcon, trackControlDisabledIcon;
	final protected static Icon zoomIcon;
	final protected static Icon clipOffIcon, clipOnIcon;
	final protected static Icon axesOffIcon, axesOnIcon;
	final protected static Icon calibrationToolsOffIcon, calibrationToolsOnIcon;
	final protected static Icon calibrationOnlyIcon, rulerOnlyIcon;
	final protected static Icon calibrationToolsOffRolloverIcon, calibrationToolsOnRolloverIcon;
	final protected static Icon eyeIcon, rulerIcon, rulerOnIcon;
	final protected static Icon rulerRolloverIcon, rulerOnRolloverIcon;
	final protected static Icon pointsOffIcon, pointsOnIcon;
	final protected static Icon velocOffIcon, velocOnIcon;
	final protected static Icon accelOffIcon, accelOnIcon;
	final protected static Icon traceOffIcon, traceOnIcon;
	final protected static Icon labelsOffIcon, labelsOnIcon;
	final protected static Icon stretchOffIcon, stretchOnIcon;
	final protected static Icon xmassOffIcon, xmassOnIcon;
	final protected static ResizableIcon mobileEditIcon, mobileHelpIcon, mobileTrackIcon;
	final protected static ResizableIcon mobileFolderIcon, mobileCoordsIcon, mobileVideoIcon;
	final protected static ResizableIcon mobileViewIcon, mobileMoreIcon;
	final protected static Icon fontSizeIcon;
	final protected static Icon memoryIcon, redMemoryIcon;
	final protected static Icon autotrackerOffIcon, autotrackerOnIcon;
	final protected static Icon infoIcon, infoOnIcon, refreshIcon, htmlIcon, htmlDisabledIcon;
	final protected static Icon[] trailIcons = new Icon[4];
	final protected static int[] stretchValues = new int[] { 1, 2, 3, 4, 6, 8, 12, 16, 24, 32 };
	final protected static Icon separatorIcon;
//	final protected static Icon checkboxOffIcon, checkboxOnIcon;
//	final protected static Icon checkboxOnDisabledIcon;
	final protected static Icon pencilOffIcon, pencilOnIcon, pencilOffRolloverIcon, pencilOnRolloverIcon;
	final protected static Icon pencilIcon;
	final protected static Icon libraryIcon, openBrowserIcon, overflowIcon, cameraIcon;
	final protected static NumberFormat zoomFormat = NumberFormat.getNumberInstance();
	// numbers below will require changing if wide button icons change
	final protected static int wideIconWidth = 28;
	final protected static int wideIconDivider = 18;
	
	public static final String REFRESH_PAGETVIEW_TABS = "PageTView.tabs";
	public static final String REFRESH_PAGETVIEW_TITLE = "PageTView.title";
	public static final String REFRESH_PAGETVIEW_URL = "PageTView.url";
	public static final String REFRESH_LINEPROFILE = "LineProfile";
	public static final String REFRESH_TFRAME_LOCALE = "TFrame.locale";
	public static final String REFRESH_TFRAME_LOCALE2 = "TFrame.locale2 ??";
	protected static final String REFRESH__CLIP_SETTINGS_HIDDEN = "clip settings hidden";
	protected static final String REFRESH__CLIP_SETTINGS_SHOWN = "clip settings shown";
	private static final String REFRESH__PROPERTY_VIDEO = "property video";
	private static final String REFRESH__PROPERTY_SELECTED_TRACK = "property selected track";
	protected static final String REFRESH__NEW_VERSION = "new version";

	public static final String REFRESH_PREFS_TRUE = "PrefsDialog";
	public static final String REFRESH_TFRAME_REFRESH_TRUE = "TFrame.refresh";
	protected static final String REFRESH__REFRESH_ACTION_TRUE = "refresh action";
	protected static final String REFRESH__TRAIL_BUTTON_ACTION_TRUE = "trail button action";
	protected static final String REFRESH__VSTRETCH_ACTION_TRUE = "vstretch action";
	protected static final String REFRESH__ASTRETCH_ACTION_TRUE = "astretch action";
	protected static final String REFRESH__STRETCHOFF_ACTION_TRUE = "stretchoff action";
	private static final String REFRESH__CREATE_GUI_TRUE = "create gui";
	private static final String REFRESH__PROPERTY_TRACK_TRUE = "property track";
	private static final String REFRESH__PROPERTY_CLEAR_TRUE = "property track clear";
	
	private static final String BUTTON_OPEN = "Open";
	private static final String BUTTON_SAVE = "Save";
	private static final String BUTTON_CLIP = "ClipSettings";
	private static final String BUTTON_CALIBRATION = "CalibrationTools";
	private static final String BUTTON_AXES = "Axes";
	private static final String BUTTON_MEASURE = "MeasuringTools";
	private static final String BUTTON_TRACK_CONTROL = "TrackControl";
	private static final String BUTTON_AUTOTRACKER = "Autotracker";
	private static final String BUTTON_TRACK_DISPLAY = "TrackDisplay";
	private static final String BUTTON_ZOOM = "Zoom";
	private static final String BUTTON_DRAWINGS = "Drawings";
	private static final String BUTTON_NOTES = "Notes";
	private static final String BUTTON_CAPTURE = "Capture";
	private static final String BUTTON_MEMORY = "Memory";
	private static final String BUTTON_REFRESH = "Refresh";
	private static final String BUTTON_DESKTOP = "SupportDocs";
	private static final String BUTTON_MAXIMIZE = "Maximize";
	
	// instance fields
	/** effectively final */
	//protected TrackerPanel trackerPanel; // manages & displays track data

	final protected WindowListener infoListener;
//	final protected JButton openButton, openBrowserButton, saveButton, saveZipButton;
	final protected CalibrationButton calibrationButton;
	final protected MeasureButton measureButton;
	final protected DrawingButton drawingButton;
	final protected TButton newTrackButton;
	final protected TButton axesButton, zoomButton, autotrackerButton;
	final protected TButton eyeButton;
	final protected TButton traceVisButton, pVisButton, vVisButton, aVisButton;
	final protected TButton xMassButton, trailButton, labelsButton, stretchButton;
	final protected TButton overflowButton;
	
	final protected Component toolbarFiller;
	final protected JPopupMenu newPopup = new JPopupMenu();
	final protected JPopupMenu selectPopup = new JPopupMenu();
	final protected JPopupMenu eyePopup = new JPopupMenu();
	final protected JPopupMenu zoomPopup = new JPopupMenu();
	final protected JPopupMenu overflowPopup = new JPopupMenu();
	final protected JMenu cloneMenu;
	final protected JMenu vStretchMenu, aStretchMenu;
	final protected JMenuItem showTrackControlItem, selectNoneItem, stretchOffItem;
	final protected JButton notesButton, refreshButton, desktopButton, memoryButton;
	final protected JButton maximizeButton, captureButton;
	final protected JButton fontSizeButton;
	final protected JButton openButton, saveButton;
	final protected JButton trackControlButton, clipSettingsButton;
	final protected ArrayList<PageTView.TabData> pageViewTabs = new ArrayList<PageTView.TabData>();
	final protected ArrayList<JButton> overflowButtons;

	protected ButtonGroup vGroup, aGroup;
	protected JMenu measureMenu, refreshMenu, memoryMenu, desktopMenu;
	protected JMenu zoomMenu, drawingMenu, calibrationMenu, eyeMenu;
	protected JMenu openMenu, saveMenu;
	protected JMenu trailsMenu, stretchMenu;
	protected JCheckBoxMenuItem trackControlCheckbox, notesCheckbox, maximizeCheckbox;
	protected JCheckBoxMenuItem axesCheckbox, autotrackerCheckbox, clipCheckbox;
	protected JCheckBoxMenuItem drawingControlCheckbox;
	protected JMenuItem captureVideoItem;
	protected JMenuItem pathVisMenuItem, pVisMenuItem, vVisMenuItem, aVisMenuItem;
	protected JMenuItem xMassMenuItem, labelsMenuItem;

	
	protected int overflowIndex = -1;
	protected boolean refreshing; // true when refreshing toolbar
	protected boolean useEyeButton = true;
	protected boolean notYetCalibrated = true;
	protected int vStretch = 1, aStretch = 1;
	protected int trailLengthIndex = Tracker.preferredTrailLengthIndex;
	protected int toolbarComponentHeight;

	private final static boolean noButtonIcons = false;	
	private boolean refreshingTracks;
	private AbstractAction zoomAction;
	TFrame frame;
	private Integer panelID;
	protected Mobile mobile;

	static {
		mobileCoordsIcon = (ResizableIcon)Tracker.getResourceIcon("coords.gif", true); //$NON-NLS-1$
		mobileFolderIcon = (ResizableIcon)Tracker.getResourceIcon("whitefolder.gif", true); //$NON-NLS-1$
		mobileEditIcon = (ResizableIcon)Tracker.getResourceIcon("edit.gif", true); //$NON-NLS-1$
		mobileHelpIcon = (ResizableIcon)Tracker.getResourceIcon("help.gif", true); //$NON-NLS-1$
		mobileTrackIcon = (ResizableIcon)Tracker.getResourceIcon("track_off.gif", true); //$NON-NLS-1$
		mobileVideoIcon = (ResizableIcon)Tracker.getResourceIcon("video_film.gif", true); //$NON-NLS-1$
		mobileViewIcon = (ResizableIcon)Tracker.getResourceIcon("views.gif", true); //$NON-NLS-1$ ;
		mobileMoreIcon = (ResizableIcon)Tracker.getResourceIcon("overflow.gif", true); //$NON-NLS-1$ ;
		newTrackIcon = Tracker.getResourceIcon("poof.gif", true); //$NON-NLS-1$
		pointmassOffIcon = Tracker.getResourceIcon("track_off.gif", true); //$NON-NLS-1$
		pointmassOnIcon = Tracker.getResourceIcon("track_on.gif", true); //$NON-NLS-1$
		trackControlIcon = Tracker.getResourceIcon("track_control.gif", true); //$NON-NLS-1$
		trackControlOnIcon = Tracker.getResourceIcon("track_control_on.gif", true); //$NON-NLS-1$
		trackControlDisabledIcon = Tracker.getResourceIcon("track_control_disabled.gif", true); //$NON-NLS-1$
		zoomIcon = Tracker.getResourceIcon("zoom.gif", true); //$NON-NLS-1$
		clipOffIcon = Tracker.getResourceIcon("clip_off.gif", true); //$NON-NLS-1$
		clipOnIcon = Tracker.getResourceIcon("clip_on.gif", true); //$NON-NLS-1$
		axesOffIcon = Tracker.getResourceIcon("axes.gif", true); //$NON-NLS-1$
		axesOnIcon = Tracker.getResourceIcon("axes_on.gif", true); //$NON-NLS-1$
		calibrationOnlyIcon = Tracker.getResourceIcon("calibration_tool_alone.gif", true); //$NON-NLS-1$
		calibrationToolsOffIcon = Tracker.getResourceIcon("calibration_tool.gif", true); //$NON-NLS-1$
		calibrationToolsOnIcon = Tracker.getResourceIcon("calibration_tool_on.gif", true); //$NON-NLS-1$
		calibrationToolsOffRolloverIcon = Tracker.getResourceIcon("calibration_tool_rollover.gif", true); //$NON-NLS-1$
		calibrationToolsOnRolloverIcon = Tracker.getResourceIcon("calibration_tool_on_rollover.gif", true); //$NON-NLS-1$
		eyeIcon = Tracker.getResourceIcon("eye.gif", true); //$NON-NLS-1$
		rulerOnlyIcon = Tracker.getResourceIcon("ruler_alone.gif", true); //$NON-NLS-1$
		rulerIcon = Tracker.getResourceIcon("ruler.gif", true); //$NON-NLS-1$
		rulerOnIcon = Tracker.getResourceIcon("ruler_on.gif", true); //$NON-NLS-1$
		rulerRolloverIcon = Tracker.getResourceIcon("ruler_rollover.gif", true); //$NON-NLS-1$
		rulerOnRolloverIcon = Tracker.getResourceIcon("ruler_on_rollover.gif", true); //$NON-NLS-1$
		pointsOffIcon = Tracker.getResourceIcon("positions.gif", true); //$NON-NLS-1$
		pointsOnIcon = Tracker.getResourceIcon("positions_on.gif", true); //$NON-NLS-1$
		velocOffIcon = Tracker.getResourceIcon("velocities.gif", true); //$NON-NLS-1$
		velocOnIcon = Tracker.getResourceIcon("velocities_on.gif", true); //$NON-NLS-1$
		accelOffIcon = Tracker.getResourceIcon("accel.gif", true); //$NON-NLS-1$
		accelOnIcon = Tracker.getResourceIcon("accel_on.gif", true); //$NON-NLS-1$
		traceOffIcon = Tracker.getResourceIcon("trace.gif", true); //$NON-NLS-1$
		traceOnIcon = Tracker.getResourceIcon("trace_on.gif", true); //$NON-NLS-1$
		labelsOffIcon = Tracker.getResourceIcon("labels.gif", true); //$NON-NLS-1$
		labelsOnIcon = Tracker.getResourceIcon("labels_on.gif", true); //$NON-NLS-1$
		stretchOffIcon = Tracker.getResourceIcon("stretch.gif", true); //$NON-NLS-1$
		stretchOnIcon = Tracker.getResourceIcon("stretch_on.gif", true); //$NON-NLS-1$
		xmassOffIcon = Tracker.getResourceIcon("x_mass.gif", true); //$NON-NLS-1$
		xmassOnIcon = Tracker.getResourceIcon("x_mass_on.gif", true); //$NON-NLS-1$
		fontSizeIcon = Tracker.getResourceIcon("font_size.gif", true); //$NON-NLS-1$
		autotrackerOffIcon = Tracker.getResourceIcon("autotrack_off.gif", true); //$NON-NLS-1$
		autotrackerOnIcon = Tracker.getResourceIcon("autotrack_on.gif", true); //$NON-NLS-1$
		infoIcon = Tracker.getResourceIcon("info.gif", true); //$NON-NLS-1$
		infoOnIcon = Tracker.getResourceIcon("info_on.gif", true); //$NON-NLS-1$
		refreshIcon = Tracker.getResourceIcon("refresh.gif", true); //$NON-NLS-1$
		memoryIcon = Tracker.getResourceIcon("memory.gif", true); //$NON-NLS-1$
		redMemoryIcon = Tracker.getResourceIcon("memory_red.gif", true); //$NON-NLS-1$
		// oops refreshIcon = new
		// ResizableIcon(Tracker.getClassResource("resources/images/refresh.gif"));
		// //$NON-NLS-1$
		htmlIcon = Tracker.getResourceIcon("html.gif", true); //$NON-NLS-1$
		htmlDisabledIcon = Tracker.getResourceIcon("html_disabled.gif", true); //$NON-NLS-1$
		trailIcons[0] = Tracker.getResourceIcon("trails_off.gif", true); //$NON-NLS-1$
		trailIcons[1] = Tracker.getResourceIcon("trails_1.gif", true); //$NON-NLS-1$
		trailIcons[2] = Tracker.getResourceIcon("trails_2.gif", true); //$NON-NLS-1$
		trailIcons[3] = Tracker.getResourceIcon("trails_on.gif", true); //$NON-NLS-1$
		separatorIcon = Tracker.getResourceIcon("separator.gif", true); //$NON-NLS-1$
		pencilIcon = Tracker.getResourceIcon("pencil_only.gif", true); //$NON-NLS-1$
		pencilOffIcon = Tracker.getResourceIcon("pencil_off.gif", true); //$NON-NLS-1$
		pencilOnIcon = Tracker.getResourceIcon("pencil_on.gif", true); //$NON-NLS-1$
		pencilOffRolloverIcon = Tracker.getResourceIcon("pencil_off_rollover.gif", true); //$NON-NLS-1$
		pencilOnRolloverIcon = Tracker.getResourceIcon("pencil_on_rollover.gif", true); //$NON-NLS-1$
		zoomFormat.setMaximumFractionDigits(0);
		libraryIcon = Tracker.getResourceIcon("library.gif", true); //$NON-NLS-1$
		openBrowserIcon = Tracker.getResourceIcon("open_catalog.gif", true); //$NON-NLS-1$
		overflowIcon = Tracker.getResourceIcon("overflow.gif", true); //$NON-NLS-1$
		cameraIcon = Tracker.getResourceIcon("camera.gif", true); //$NON-NLS-1$
	}

	private static final String[] panelProps = new String[] { 
			TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDPOINT,
			TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDTRACK, 
			TrackerPanel.PROPERTY_TRACKERPANEL_TRACK,
			TrackerPanel.PROPERTY_TRACKERPANEL_CLEAR, 
			TrackerPanel.PROPERTY_TRACKERPANEL_VIDEO,
			TrackerPanel.PROPERTY_TRACKERPANEL_MAGNIFICATION,
	};


	/**
	 * TToolBar constructor.
	 *
	 * @param panel the tracker panel
	 */
	TToolBar(TrackerPanel panel) {
		this.frame = panel.getTFrame();
		this.panelID = panel.getID();
		panel.addListeners(panelProps, this);
		setFloatable(false);
		addComponentListener(new ComponentAdapter() {
			private int lastMobileWidth = -1;

	    @Override
			public void componentResized(ComponentEvent componentEvent) {
				if (OSPRuntime.isJS && OSPRuntime.isMobile()) {
					int width = getWidth();
					if (width == lastMobileWidth)
						return;
					lastMobileWidth = width;
				} else {
					lastMobileWidth = -1;
				}
  			rebuild(-1);
	    }
		});
		overflowButtons = new ArrayList<JButton>();
		// create buttons
		Map<String, AbstractAction> actions = panel.getActions();
		// open and save buttons
//		openButton = new TButton(actions.get("open")); //$NON-NLS-1$
		openButton = new TButton() {
			@Override
			protected JPopupMenu getPopup() {
				return refreshOpenPopup(null);
			}
		}; //$NON-NLS-1$
		openButton.setIcon(Tracker.getResourceIcon("open.gif", true));
		openButton.setName(BUTTON_OPEN);
		
//		openBrowserButton = new TButton(actions.get("openBrowser")); //$NON-NLS-1$
//		saveButton = new TButton(actions.get("save")); //$NON-NLS-1$
		saveButton = new TButton() {
			@Override
			protected JPopupMenu getPopup() {
				return refreshSavePopup(null);
			}
		}; //$NON-NLS-1$
		saveButton.setIcon(Tracker.getResourceIcon("save.gif", true));
		saveButton.setName(BUTTON_SAVE);

		saveButton.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseEntered(MouseEvent e) {
				String fileName = panel().getTitle();
				String extension = XML.getExtension(fileName);
				if (extension == null || !extension.equals("trk")) //$NON-NLS-1$
					fileName = XML.stripExtension(fileName) + ".trk"; //$NON-NLS-1$
				saveButton.setToolTipText(TrackerRes.getString("TToolBar.Button.Save.Tooltip")); //$NON-NLS-1$
			}
		});
		// clip settings button
		clipSettingsButton = new TButton(clipOffIcon, clipOnIcon);
		clipSettingsButton.addActionListener((e) -> {
				panel().setClipSettingsVisible(null); // toggles visibility
		});
		clipSettingsButton.setName(BUTTON_CLIP);
		
		// axes button
		axesButton = new TButton(axesOffIcon, axesOnIcon);
		axesButton.addActionListener(actions.get("axesVisible")); //$NON-NLS-1$
		axesButton.setName(BUTTON_AXES);
		
		// calibration button
		calibrationButton = new CalibrationButton(this);
		calibrationButton.setName(BUTTON_CALIBRATION);

		// zoom button
		zoomAction = new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				doZoomAction(e.getActionCommand());
			}
		};

		zoomButton = new TButton(zoomIcon) {

			@Override
			protected JPopupMenu getPopup() {
				return refreshZoomPopup(zoomPopup);
			}
		};
		zoomButton.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					panel().setMagnification(-1);
					JPopupMenu p = zoomPopup;
					if (p != null)
						p.setVisible(false);
				}
			}
		});
		zoomButton.setName(BUTTON_ZOOM);

		// new track button--no longer used, now use trackControlButton
		newTrackButton = new TButton(pointmassOffIcon) {

			@Override
			protected JPopupMenu getPopup() {
				TMenuBar.refreshPopup(panel(), TMenuBar.POPUPMENU_TTOOLBAR_TRACKS, newPopup);
				return newPopup;
			}
		};
		// track control button
		trackControlButton = new TButton(pointmassOffIcon, pointmassOnIcon);
		trackControlButton.addActionListener((e) -> {
			doTrackControlAction();
		});
		trackControlButton.setName(BUTTON_TRACK_CONTROL);
		
		// autotracker button
		autotrackerButton = new TButton(autotrackerOffIcon, autotrackerOnIcon);
		autotrackerButton.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseEntered(MouseEvent e) {
				requestFocus(); // workaround--shouldn't need this...
			}
		});
		autotrackerButton.addActionListener((e) -> {
			doAutoTrackAction();
		});
		autotrackerButton.setName(BUTTON_AUTOTRACKER);
		
		final Action refreshAction = new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				JButton button = (JButton) e.getSource();
				button.setSelected(!button.isSelected());
				if (useEyeButton)
					refreshTracks(); // no need to refresh toolbar, only tracks
				else
					refresh(TToolBar.REFRESH__REFRESH_ACTION_TRUE);
			}
		};
		// p visible button
		pVisButton = new TButton(pointsOffIcon, pointsOnIcon);
		pVisButton.setSelected(true);
		pVisButton.addActionListener(refreshAction);
		// v visible button
		vVisButton = new TButton(velocOffIcon, velocOnIcon);
		vVisButton.addActionListener(refreshAction);
		// a visible button
		aVisButton = new TButton(accelOffIcon, accelOnIcon);
		aVisButton.addActionListener(refreshAction);
		// trace visible button
		traceVisButton = new TButton(traceOffIcon, traceOnIcon);
		traceVisButton.addActionListener(refreshAction);
		// trail button
		trailButton = new TButton() {

			@Override
			protected JPopupMenu getPopup() {
				return doGetPopup();
			}
		};
		trailButton.setSelected(true);

		// labels visible button
		labelsButton = new TButton(labelsOffIcon, labelsOnIcon);
		labelsButton.setSelected(!Tracker.hideLabels);
		labelsButton.addActionListener(refreshAction);
		// x mass button
		xMassButton = new TButton(xmassOffIcon, xmassOnIcon);
		xMassButton.addActionListener((e) -> {
				refreshAction.actionPerformed(e);
				TTrack track = panel().getSelectedTrack();
				if (track != null && track.ttype == TTrack.TYPE_POINTMASS) {
					panel().refreshTrackBar();
				}
		});
		// stretch button
		vStretchMenu = new JMenu();
		vStretchMenu.addMenuListener(new MenuListener() {

			@Override
			public void menuSelected(MenuEvent e) {
				if (vGroup != null)
					return;
				vGroup = new ButtonGroup();
				for (int i = 0; i < stretchValues.length; i++) {
					String s = String.valueOf(stretchValues[i]);
					JMenuItem item = new JRadioButtonMenuItem("x" + s); //$NON-NLS-1$
					if (i == 0)
						item.setText(TrackerRes.getString("TrackControl.StretchVectors.None")); //$NON-NLS-1$
					item.setActionCommand(s);
					item.setSelected(vStretch == stretchValues[i]);
					item.addActionListener((ae) -> {

						{
							int n = Integer.parseInt(ae.getActionCommand());
							panel().setSelectedPoint(null);
							panel().selectedSteps.clear();
							vStretch = n;
							refresh(REFRESH__VSTRETCH_ACTION_TRUE);
						}
					});
					vGroup.add(item);
					vStretchMenu.add(item);
					FontSizer.setMenuFonts(vStretchMenu);
				}
			}

			@Override
			public void menuDeselected(MenuEvent e) {
			}

			@Override
			public void menuCanceled(MenuEvent e) {
			}

		});
		aStretchMenu = new JMenu();
		aStretchMenu.addMenuListener(new MenuListener() {

			@Override
			public void menuSelected(MenuEvent e) {
				doMenuSelected();
			}

			@Override
			public void menuDeselected(MenuEvent e) {
			}

			@Override
			public void menuCanceled(MenuEvent e) {
			}

		});
		stretchOffItem = new JMenuItem();
		stretchOffItem.addActionListener((e) -> {
				vStretch = 1;
				aStretch = 1;
				refresh(REFRESH__STRETCHOFF_ACTION_TRUE);
		});

		stretchButton = new TButton(stretchOffIcon, stretchOnIcon) {

			@Override
			protected JPopupMenu getPopup() {
				JPopupMenu popup = new JPopupMenu();
				popup.add(vStretchMenu);
				popup.add(aStretchMenu);
				popup.addSeparator();
				popup.add(stretchOffItem);
				FontSizer.setFonts(popup, FontSizer.getLevel());
				return popup;
			}
		};

		// eye button
		eyeButton = new TButton(eyeIcon) {

			@Override
			protected JPopupMenu getPopup() {
				return refreshEyePopup(eyePopup);
			}
		};
		eyeButton.setName(BUTTON_TRACK_DISPLAY);
		
		// measure button
		measureButton = new MeasureButton(this);
		measureButton.setName(BUTTON_MEASURE);
		
		// font size button
		fontSizeButton = new TButton(fontSizeIcon) {
			@Override
			protected JPopupMenu getPopup() {
				return doGetFontPopup();
			}

		};

		// horizontal glue for right end of toolbar
		toolbarFiller = Box.createHorizontalGlue();
		// info button
		infoListener = new WindowAdapter() {

			@Override
			public void windowClosing(WindowEvent e) {
				notesButton.setSelected(false);
			}
		};
		drawingButton = new DrawingButton(this);
		drawingButton.setName(BUTTON_DRAWINGS);
		
		notesButton = new TButton(infoIcon, infoOnIcon);
		notesButton.addActionListener((e) -> {
				doNotesAction();
		});
		notesButton.setName(BUTTON_NOTES);
		
		captureButton = new TButton(cameraIcon);
		captureButton.addActionListener(actions.get("captureVideo")); //$NON-NLS-1$
		captureButton.setName(BUTTON_CAPTURE);
		
		/**
		 * Java only; transpiler may ignore
		 * 
		 * @j2sIgnore
		 * 
		 */
		{
			memoryButton = new TButton(memoryIcon) {
				@Override
				public JPopupMenu getPopup() {
					return refreshMemoryPopup(new JPopupMenu());
				}
			};
			Font font = memoryButton.getFont();
			memoryButton.setFont(font.deriveFont(Font.PLAIN, font.getSize() - 1));
			memoryButton.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					refreshMemoryButton();
				}
			});
			memoryButton.setName(BUTTON_MEMORY);
		}

		
		refreshButton = new TButton(refreshIcon) {

			@Override
			protected JPopupMenu getPopup() {
				return refreshRefreshPopup(null);
			}

		};
		refreshButton.setName(BUTTON_REFRESH);
		
		desktopButton = new TButton(htmlIcon) {

			@Override
			protected JPopupMenu getPopup() {
				return refreshDesktopPopup(null);
			}

		};
		desktopButton.setDisabledIcon(htmlDisabledIcon);
		desktopButton.setName(BUTTON_DESKTOP);
		
		maximizeButton = new TButton(TViewChooser.MAXIMIZE_ICON, TViewChooser.RESTORE_ICON);
		maximizeButton.setName(BUTTON_MAXIMIZE);
		maximizeButton.setToolTipText(TrackerRes.getString("TFrame.Maximize.Tooltip")); //$NON-NLS-1$
		refreshMaximizeButton(frame);
		maximizeButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				frame.toggleMaximized();
				refreshMaximizeButton(frame);
			}
		});
		
		overflowButton = new TButton() {
			@Override
			protected JPopupMenu getPopup() {
				refreshOverflowComponents();
				FontSizer.setFonts(overflowPopup);
				return overflowPopup;
			}
		}; //$NON-NLS-1$
//		overflowButton.setText(TrackerRes.getString("TToolBar.Button.More.Text"));
		overflowButton.alwaysShowBorder(true);
		overflowButton.setIcon(overflowIcon);
		overflowButton.alignPopup = TButton.RIGHT;
//		overflowButton.setHorizontalTextPosition(JButton.LEADING);
//		overflowButton.setIconTextGap(3);
		
		if (OSPRuntime.isMobile()) {
			mobile = new Mobile(this);
		}
		// create menu items
		cloneMenu = new JMenu();
		showTrackControlItem = new JCheckBoxMenuItem();
		showTrackControlItem.addActionListener((e) -> {
				TrackControl tc = TrackControl.getControl(panel());
				tc.setVisible(showTrackControlItem.isSelected());
		});
		selectNoneItem = new JMenuItem();
		selectNoneItem.addActionListener((e) -> {
				panel().setSelectedTrack(null);
		});
		frame.clearHoldPainting();
		refresh(REFRESH__CREATE_GUI_TRUE);
		validate();
	}

	protected JPopupMenu doGetFontPopup() {
		JPopupMenu popup = new JPopupMenu();
		for (int i = 0; i <= Tracker.maxFontLevel; i++) {
			String s = TrackerRes.getString("TMenuBar.MenuItem.Font");
			ResizableIcon icon = (ResizableIcon) Tracker.getResourceIcon("zoom.gif", true); //$NON-NLS-1$
			icon.setFixedSizeFactor(FontSizer.getIntegerFactor(i));
			JMenuItem item = new JMenuItem(s, icon);
			FontSizer.setFonts(item, i);
			int n = i;
			item.addActionListener((e) -> {
				// FontSizer rebuilds much of the Swing UI. On touch devices,
				// doing that while this popup is still dispatching its action can
				// leave SwingJS's popup/input-blocking layer active. Close the
				// popup first and resize fonts on the next event-loop pass.
				popup.setVisible(false);
				SwingUtilities.invokeLater(() -> FontSizer.setLevel(n));
			});
			popup.add(item);
			if (i == FontSizer.getLevel()) {
				item.setForeground(Color.green.darker());
			}
		}
		return popup;
	}

	protected void doMenuSelected() {
		if (aGroup != null)
			return;
		aGroup = new ButtonGroup();
		for (int i = 0; i < stretchValues.length; i++) {
			String s = String.valueOf(stretchValues[i]);
			JMenuItem item = new JRadioButtonMenuItem("x" + s); //$NON-NLS-1$
			if (i == 0)
				item.setText(TrackerRes.getString("TrackControl.StretchVectors.None")); //$NON-NLS-1$
			item.setActionCommand(s);
			item.setSelected(aStretch == stretchValues[i]);
			item.addActionListener((ae) -> {

				{
					int n = Integer.parseInt(ae.getActionCommand());
					panel().setSelectedPoint(null);
					panel().selectedSteps.clear();
					aStretch = n;
					refresh(REFRESH__ASTRETCH_ACTION_TRUE);
				}
			});
			aGroup.add(item);
			aStretchMenu.add(item);
			FontSizer.setMenuFonts(aStretchMenu);
		}
	}

	protected JPopupMenu doGetPopup() {
		JPopupMenu popup = new JPopupMenu();
		ActionListener listener = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				trailLengthIndex = Integer.parseInt(e.getActionCommand());
				trailButton.setSelected(trailLengthIndex != 0);
				refresh(REFRESH__TRAIL_BUTTON_ACTION_TRUE);
				TFrame.repaintT(panel());
			}
		};
		ButtonGroup group = new ButtonGroup();
		JMenuItem item = new JRadioButtonMenuItem(TrackerRes.getString("TrackControl.TrailMenu.NoTrail")); //$NON-NLS-1$
		item.setSelected(trailLengthIndex == 0);
		item.setActionCommand(String.valueOf(0));
		item.addActionListener(listener);
		popup.add(item);
		group.add(item);
		item = new JRadioButtonMenuItem(TrackerRes.getString("TrackControl.TrailMenu.ShortTrail")); //$NON-NLS-1$
		item.setSelected(trailLengthIndex == 1);
		item.setActionCommand(String.valueOf(1));
		item.addActionListener(listener);
		popup.add(item);
		group.add(item);
		item = new JRadioButtonMenuItem(TrackerRes.getString("TrackControl.TrailMenu.LongTrail")); //$NON-NLS-1$
		item.setSelected(trailLengthIndex == 2);
		item.setActionCommand(String.valueOf(2));
		item.addActionListener(listener);
		popup.add(item);
		group.add(item);
		item = new JRadioButtonMenuItem(TrackerRes.getString("TrackControl.TrailMenu.FullTrail")); //$NON-NLS-1$
		item.setSelected(trailLengthIndex == 3);
		item.setActionCommand(String.valueOf(3));
		item.addActionListener(listener);
		popup.add(item);
		group.add(item);
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	private void doAutoTrackAction() {
		autotrackerButton.setSelected(!autotrackerButton.isSelected());
		AutoTracker autoTracker = panel().getAutoTracker(true);
		if (autotrackerButton.isSelected()) {
			autoTracker.getWizard().setFontLevel(FontSizer.getLevel());
		}
		autoTracker.getWizard().setVisible(autotrackerButton.isSelected());
		TFrame.repaintT(panel());
	}

	private void doTrackControlAction() {
		TrackControl tc = TrackControl.getControl(panel());
		boolean vis = !tc.isVisible();
		if (!tc.positioned) {
			try {
				Point p = trackControlButton.getLocationOnScreen();
				tc.setLocation(p.x, p.y + trackControlButton.getHeight());
			} catch (Exception e1) {
				Point p = panel().getLocationOnScreen();
				tc.setLocation(p.x + 4, p.y + 4);
			}
			tc.positioned = true;
		}
		tc.setVisible(vis);
	}

	protected void doZoomAction(String name) {
		// set zoom center to center of current viewport
		TrackerPanel p = panel();
		Rectangle rect = p.scrollPane.getViewport().getViewRect();
		MainTView mainView = frame.getMainView(panel());
		mainView.setZoomCenter(rect.x + rect.width / 2, rect.y + rect.height / 2);
		if (name.equals("auto")) { //$NON-NLS-1$
			panel().setMagnification(-1);
		} else {
			double mag = Double.parseDouble(name);
			panel().setMagnification(mag / 100);
		}
		if (OSPRuntime.isCompact(p.getTFrame())
				&& mobile != null) {
			mobile.mobileVideoButton.popup = null;
		}
	}

	protected JPopupMenu refreshOpenPopup(JPopupMenu popup) {
		boolean isButton = popup == null;
		if (popup == null)
			popup = new JPopupMenu();
		popup.removeAll();
		Map<String, AbstractAction> actions = panel().getActions();
		JMenuItem openfile = new JMenuItem(actions.get("open"));
		if (!OSPRuntime.isMobile())
			openfile.setIcon(null);
		popup.add(openfile);
		JMenuItem openbrowser = new JMenuItem(actions.get("openBrowser"));
		if (OSPRuntime.isMobile())
			openbrowser.setIcon(openBrowserIcon);
		boolean showbrowser = (panel().isEnabled("file.library") //$NON-NLS-1$
				&& panel().isEnabled("file.open"));
		if (showbrowser)
			popup.add(openbrowser);
		if (isButton || OSPRuntime.isMobile()) {
			openfile.setText(TrackerRes.getString("TActions.Action.Open"));
			openbrowser.setText(TrackerRes.getString("TActions.Action.OpenBrowser"));
			if (OSPRuntime.isMobile()) {
				
			}
		}
		else {
			openfile.setText(TrackerRes.getString("TMenuBar.MenuItem.FileChooser")+"...");
			openbrowser.setText(TrackerRes.getString("TMenuBar.MenuItem.LibraryBrowser")+"...");
		}
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	protected JPopupMenu refreshSavePopup(JPopupMenu popup) {
		boolean isButton = popup == null;
		if (popup == null)
			popup = new JPopupMenu();
		popup.removeAll();
		Map<String, AbstractAction> actions = panel().getActions();
		JMenuItem savetab = new JMenuItem(actions.get("save"));
		if (!OSPRuntime.isMobile())
			savetab.setIcon(null);
		File file = panel().getDataFile();
		String path = file == null? "...": " \"" + file.getName() + "\"";
		savetab.setText(TrackerRes.getString(isButton || OSPRuntime.isMobile()?
				"TActions.Action.Save": "TMenuBar.MenuItem.Tab")+path);
		popup.add(savetab);				
		JMenuItem saveproject = new JMenuItem(actions.get("saveZip"));
		if (!OSPRuntime.isMobile())
			saveproject.setIcon(null);
		saveproject.setText(TrackerRes.getString(isButton || OSPRuntime.isMobile()?
				"TActions.Action.SaveZip": "TMenuBar.MenuItem.Project")+"...");
		popup.add(saveproject);
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	protected JPopupMenu refreshMeasurePopup(JPopupMenu popup) {
		popup.removeAll();
		for (TTrack track : panel().measuringTools) {
			JCheckBoxMenuItem checkbox = new JCheckBoxMenuItem(track.getName());
			checkbox.setSelected(track.isVisible());
			checkbox.addActionListener((e) -> {
				track.setVisible(checkbox.isSelected());
			});
			popup.add(checkbox);
		}
		JMenu newToolsMenu = new JMenu(TrackerRes.getString("TMenuBar.MenuItem.NewTrack")); //$NON-NLS-1$
		TMenuBar.refreshMeasuringToolsMenu(panel(), newToolsMenu);
		if (newToolsMenu.getItemCount() > 0) {
			if (!panel().measuringTools.isEmpty())
				popup.addSeparator();
			if (OSPRuntime.isMobile()) {
				// Touch users must be able to select a tool without opening another
				// submenu
//				JMenuItem heading = new JMenuItem(newToolsMenu.getText());
//				heading.setEnabled(false);
//				popup.add(heading);
				for (Component item : newToolsMenu.getMenuComponents()) {
					popup.add(item);
				}
			} else {
				popup.add(newToolsMenu);
			}
		}
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	protected JPopupMenu refreshZoomPopup(JPopupMenu popup) {
		popup.removeAll();
		JMenuItem item = new JMenuItem(TrackerRes.getString("MainTView.Popup.MenuItem.ToFit")); //$NON-NLS-1$
		item.setActionCommand("auto"); //$NON-NLS-1$
		item.addActionListener(zoomAction);
		popup.add(item);
		popup.addSeparator();
		for (int i = 0, nz = TrackerPanel.ZOOM_LEVELS.length; i < nz; i++) {
			int n = (int) (100 * TrackerPanel.ZOOM_LEVELS[i]);
			String m = String.valueOf(n);
			item = new JMenuItem(m + "%"); //$NON-NLS-1$
			item.setActionCommand(m);
			item.addActionListener(zoomAction);
			popup.add(item);
		}
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	protected JPopupMenu refreshDesktopPopup(JPopupMenu popup) {
		TrackerPanel panel = panel();
		if (popup == null)
			popup = new JPopupMenu();
		popup.removeAll();
		if (!panel.supplementalFilePaths.isEmpty()) {
			JMenu fileMenu = new JMenu(TrackerRes.getString("TToolbar.Button.Desktop.Menu.OpenFile")); //$NON-NLS-1$
			popup.add(fileMenu);
			for (String next : panel.supplementalFilePaths) {
				String title = XML.getName(next);
				String path = ResourceLoader.getNonURIPath(next, null);
				JMenuItem item = new JMenuItem(title);
				fileMenu.add(item);
				item.setActionCommand(path);
				item.addActionListener((e) -> {
					OSPDesktop.displayURL(e.getActionCommand());
				});				
			}
		}
		if (!pageViewTabs.isEmpty()) {
			JMenu pageMenu = new JMenu(TrackerRes.getString("TToolbar.Button.Desktop.Menu.OpenPage")); //$NON-NLS-1$
			popup.add(pageMenu);
			for (PageTView.TabData next : pageViewTabs) {
				if (next.url == null)
					continue;
				String title = next.title;
				String path = panel.pageViewFilePaths.get(next.text);
				if (path == null) {
					path = next.url.toExternalForm();
				}
				JMenuItem item = new JMenuItem(title);
				item.setActionCommand(path);
				item.setToolTipText(path);
				item.addActionListener((e) -> {
					OSPDesktop.displayURL(e.getActionCommand());
				});
				pageMenu.add(item);
			}
		}
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}
	
	private JPopupMenu refreshMemoryPopup(JPopupMenu popup) {
		popup.removeAll();
		JMenuItem memoryItem = new JMenuItem(TrackerRes.getString("TTrackBar.Memory.Menu.SetSize")); //$NON-NLS-1$
		popup.add(memoryItem);
		memoryItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Tracker.askToSetMemory((TFrame) memoryButton.getTopLevelAncestor());
			}
		});
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}


	protected JPopupMenu refreshRefreshPopup(JPopupMenu popup) {
		if (popup == null)
			popup = new JPopupMenu();
		popup.removeAll();
		JMenuItem item = new JMenuItem(TrackerRes.getString("TToolbar.Button.Refresh.Popup.RefreshNow")); //$NON-NLS-1$
		item.addActionListener((e) -> {
			doRefreshPopup();
		});
		popup.add(item);
		popup.addSeparator();
		item = new JCheckBoxMenuItem(TrackerRes.getString("TToolbar.Button.Refresh.Popup.AutoRefresh")); //$NON-NLS-1$
		item.setSelected(panel().isAutoRefresh());
		item.addActionListener((e) -> {
			TrackerPanel panel = panel();
				panel.setAutoRefresh(((JCheckBoxMenuItem) e.getSource()).isSelected());
				if (panel.isAutoRefresh()) {
					panel.refreshTrackData(DataTable.MODE_REFRESH);
					panel.eraseAll();
					panel.repaintDirtyRegion();
				}
		});
		popup.add(item);
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	protected void doRefreshPopup() {
		TrackerPanel panel = panel();
		// offer to clear RGBRegion data that are valid and visible in a view
		ArrayList<RGBRegion> regions = panel.getDrawablesTemp(RGBRegion.class);
		ArrayList<RGBRegion> regionsToClear = new ArrayList<RGBRegion>();
		if (!regions.isEmpty()) {
			for (RGBRegion next : regions) {
				if (panel.isTrackViewDisplayed(next) && next.dataValid) {
					regionsToClear.add(next);
				}
			}
		}
		regions.clear();
		if (!regionsToClear.isEmpty()) {
			// get user confirmation
			String list = " "; //$NON-NLS-1$
			for (RGBRegion next : regionsToClear) {
				list += next.getName() + ", "; //$NON-NLS-1$
			}
			list = list.substring(0, list.length() - 2);
			int i = JOptionPane.showConfirmDialog(panel.getTopLevelAncestor(),
					TrackerRes.getString("TToolBar.Dialog.ClearRGB.Message1") + "\n" + //$NON-NLS-1$ //$NON-NLS-2$
			TrackerRes.getString("TToolBar.Dialog.ClearRGB.Message2"), //$NON-NLS-1$
					TrackerRes.getString("TToolBar.Dialog.ClearRGB.Title") + list, //$NON-NLS-1$
					JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (i == JOptionPane.YES_OPTION) {
				for (RGBRegion next : regionsToClear) {
					next.clearData();
				}
			}
		}
		panel.refreshTrackData(DataTable.MODE_REFRESH);
		panel.eraseAll();
		panel.repaintDirtyRegion();
	}

	protected void doNotesAction() {
		if (frame != null && frame.getSelectedPanel() == panel()) {
			notesButton.setSelected(!notesButton.isSelected());
			if (notesButton.isSelected())
				frame.setNotesDialog(panel(), infoListener);
			else
				frame.setNotesVisible(false);
		}
	}
	
	private String getLocalizedName(JButton button) {
		return TrackerRes.getString("TToolBar.Overflow."+button.getName());
	}
	
	private JMenuItem getOverflowComponent(JButton button) {
		switch(button.getName()) {
		case BUTTON_OPEN:
			if (openMenu == null) {
				openMenu = new JMenu();
				openMenu.setIcon(button.getIcon());
			}
			openMenu.setText(getLocalizedName(button));
			return openMenu;
		case BUTTON_SAVE:
			if (saveMenu == null) {
				saveMenu = new JMenu();
				saveMenu.setIcon(button.getIcon());
			}
			saveMenu.setText(getLocalizedName(button));
			return saveMenu;
		case BUTTON_CLIP:
			if (clipCheckbox == null) {
				clipCheckbox = new JCheckBoxMenuItem("", button.getIcon());
	 			clipCheckbox.addActionListener((e) -> {
					button.doClick(0);
				});
			}
			clipCheckbox.setText(getLocalizedName(button));
			return clipCheckbox;
		case BUTTON_CALIBRATION:
			if (calibrationMenu == null) {
				calibrationMenu = new JMenu();
				calibrationMenu.setIcon(calibrationOnlyIcon);
			}
			calibrationMenu.setText(getLocalizedName(button));
			return calibrationMenu;
		case BUTTON_AXES:
			if (axesCheckbox == null) {
				axesCheckbox = new JCheckBoxMenuItem("", button.getIcon());
				axesCheckbox.addActionListener((e) -> {
					button.doClick(0);
				});
			}
			axesCheckbox.setText(getLocalizedName(button));
			return axesCheckbox;
		case BUTTON_MEASURE:
			if (measureMenu == null) {
				measureMenu = new JMenu();
				measureMenu.setIcon(rulerOnlyIcon);
			}
			measureMenu.setText(getLocalizedName(button));
			return measureMenu;
		case BUTTON_TRACK_CONTROL:
			if (trackControlCheckbox == null) {
				trackControlCheckbox = new JCheckBoxMenuItem("", button.getIcon());
				trackControlCheckbox.addActionListener((e) -> {
					button.doClick(0);
				});
			}
			trackControlCheckbox.setText(getLocalizedName(button));
			return trackControlCheckbox;
		case BUTTON_AUTOTRACKER:
			if (autotrackerCheckbox == null) {
				autotrackerCheckbox = new JCheckBoxMenuItem("", button.getIcon());
				autotrackerCheckbox.addActionListener((e) -> {
					button.doClick(0);
				});
			}
			autotrackerCheckbox.setText(getLocalizedName(button));
			return autotrackerCheckbox;
		case BUTTON_TRACK_DISPLAY:
			if (eyeMenu == null) {
				eyeMenu = new JMenu();
				eyeMenu.setIcon(button.getIcon());
			}
			eyeMenu.setText(getLocalizedName(button));
			return eyeMenu;
		case BUTTON_ZOOM:
			if (zoomMenu == null) {
				zoomMenu = new JMenu();
				zoomMenu.setIcon(button.getIcon());
			}
			zoomMenu.setText(getLocalizedName(button));
			return zoomMenu;
		case BUTTON_DRAWINGS:
			if (drawingMenu == null) {
				drawingMenu = new JMenu();
				drawingMenu.setIcon(pencilIcon);
				drawingControlCheckbox = new JCheckBoxMenuItem();
				drawingControlCheckbox.addActionListener((e) -> {
					drawingButton.showPopup = false;
					button.doClick();
				});
				drawingMenu.add(drawingControlCheckbox);
			}
			drawingMenu.setText(getLocalizedName(button));
			return drawingMenu;
		case BUTTON_CAPTURE:
			if (captureVideoItem == null) {
				captureVideoItem = new JMenuItem("", button.getIcon());
				captureVideoItem.addActionListener(panel().getActions().get("captureVideo")); //$NON-NLS-1$
				captureVideoItem.setIcon(cameraIcon);
			}
			captureVideoItem.setToolTipText(button.getToolTipText());
			captureVideoItem.setText(getLocalizedName(button));
			return captureVideoItem;
		case BUTTON_NOTES:
			if (notesCheckbox == null) {
				notesCheckbox = new JCheckBoxMenuItem("", button.getIcon());
				notesCheckbox.addActionListener((e) -> {
					button.doClick(0);
				});
			}
			notesCheckbox.setText(getLocalizedName(button));
			return notesCheckbox;
		case BUTTON_DESKTOP:
			if (desktopMenu == null) {
				desktopMenu = new JMenu();
				desktopMenu.setIcon(button.getIcon());
			}
			desktopMenu.setText(getLocalizedName(button));
			return desktopMenu;
		case BUTTON_MEMORY:
			if (memoryMenu == null) {
				memoryMenu = new JMenu();
				memoryMenu.setIcon(button.getIcon());
			}
			memoryMenu.setText(getLocalizedName(button));
			return memoryMenu;
		case BUTTON_REFRESH:
			if (refreshMenu == null) {
				refreshMenu = new JMenu();
				refreshMenu.setIcon(button.getIcon());
			}
			refreshMenu.setText(getLocalizedName(button));
			return refreshMenu;
		case BUTTON_MAXIMIZE:
			if (maximizeCheckbox == null) {
				maximizeCheckbox = new JCheckBoxMenuItem("", button.getIcon());
				maximizeCheckbox.addActionListener((e) -> {
					button.doClick(0);
				});
			}
			maximizeCheckbox.setText(getLocalizedName(button));
			return maximizeCheckbox;
		default:
			JMenu menu = new JMenu(getLocalizedName(button));
			menu.setIcon(button.getIcon());
			return menu;
		}
	}
	
	protected void refreshOverflowComponents() {
		if (OSPRuntime.isMobile()) {
			mobile.rebuildMobileOverflowPopup();
			return;
		}
		
		for (int i = 0; i < overflowButtons.size(); i++) {
			JButton button = overflowButtons.get(i);
			switch(button.getName()) {
			case BUTTON_OPEN:
				refreshOpenPopup(openMenu.getPopupMenu());
				break;
			case BUTTON_SAVE:
				refreshSavePopup(saveMenu.getPopupMenu());
				break;
			case BUTTON_CLIP:
				clipCheckbox.setSelected(clipSettingsButton.isSelected());
				break;
			case BUTTON_CALIBRATION:
				refreshCalibrationPopup(calibrationMenu.getPopupMenu());
				break;
			case BUTTON_AXES:
				axesCheckbox.setSelected(axesButton.isSelected());
				break;
			case BUTTON_MEASURE:
				refreshMeasurePopup(measureMenu.getPopupMenu());
				break;
			case BUTTON_TRACK_CONTROL:
				trackControlCheckbox.setSelected(trackControlButton.isSelected());
				break;
			case BUTTON_AUTOTRACKER:
				AutoTracker autoTracker = panel().getAutoTracker(true);
				autotrackerCheckbox.setSelected(autoTracker.getWizard().isVisible());
				break;
			case BUTTON_TRACK_DISPLAY:
				refreshEyePopup(eyeMenu.getPopupMenu());
				break;
			case BUTTON_ZOOM:
				refreshZoomPopup(zoomMenu.getPopupMenu());
				break;
			case BUTTON_DRAWINGS:
				drawingButton.drawingVisibleCheckbox.setText(TrackerRes.getString("TTrack.MenuItem.Visible"));				
				PencilDrawer drawer = PencilDrawer.getDrawer(panel());
				drawingButton.drawingVisibleCheckbox.setSelected(drawer.areDrawingsVisible());
				drawingButton.drawingVisibleCheckbox.setEnabled(
						PencilDrawer.hasDrawings(panel()) && !PencilDrawer.isDrawing(panel()));
				drawingControlCheckbox.setText(TrackerRes.getString("TToolBar.Checkbox.DrawingControl"));				
				drawingControlCheckbox.setSelected(drawingButton.isSelected());
				drawingMenu.removeAll();
				if (PencilDrawer.hasDrawings(panel()))
					drawingMenu.add(drawingButton.drawingVisibleCheckbox);
				drawingMenu.add(drawingControlCheckbox);
				break;
			case BUTTON_NOTES:
				notesCheckbox.setSelected(notesButton.isSelected());
				break;
			case BUTTON_MEMORY:
				refreshMemoryPopup(memoryMenu.getPopupMenu());
				break;
			case BUTTON_REFRESH:
				refreshRefreshPopup(refreshMenu.getPopupMenu());
				Component comp = refreshMenu.getMenuComponent(0);
				((JMenuItem)comp).setText(TrackerRes.getString("TToolBar.MenuItem.RefreshNow"));
				break;
			case BUTTON_MAXIMIZE:
				maximizeCheckbox.setSelected(maximizeButton.isSelected());
				break;
			case BUTTON_DESKTOP:
				refreshDesktopPopup(desktopMenu.getPopupMenu());
			}
		}
	}
	
	protected JPopupMenu refreshCalibrationPopup(JPopupMenu popup) {
		if (popup == null)
			popup = new JPopupMenu();
		popup.removeAll();
		for (TTrack track : panel().calibrationTools) {
			JMenuItem item = new JCheckBoxMenuItem(track.getName());
			item.setSelected(track.isVisible());
			item.setActionCommand(track.getName());
			item.addActionListener(calibrationButton);
			popup.add(item);
		}
		// new tools menu
		JMenu newToolsMenu = calibrationButton.getCalibrationToolsMenu();
		if (newToolsMenu.getItemCount() > 0) {
			if (!panel().calibrationTools.isEmpty())
				popup.addSeparator();
			if (OSPRuntime.isMobile()) {
				// Touch users must be able to select a tool without opening another
				// submenu
//				JMenuItem heading = new JMenuItem(newToolsMenu.getText());
//				heading.setEnabled(false);
//				popup.add(heading);
				for (Component item : newToolsMenu.getMenuComponents()) {
					popup.add(item);
				}
			} else {
				popup.add(newToolsMenu);
			}
		}
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}

	/** Synchronizes the maximize arrow, tooltip, and overflow item with the frame. */
	void refreshMaximizeButton(TFrame frame) {
		boolean isMaximized = frame.isMaximized();
		maximizeButton.setSelected(isMaximized);
		if (OSPRuntime.isJS) {
			maximizeButton.setIcon(isMaximized ? TViewChooser.RESTORE_ICON : TViewChooser.MAXIMIZE_ICON);
		}
		maximizeButton.setToolTipText(TrackerRes.getString(isMaximized
				? "TFrame.Restore.Tooltip" : "TFrame.Maximize.Tooltip")); //$NON-NLS-1$ //$NON-NLS-2$
		if (maximizeCheckbox != null) maximizeCheckbox.setSelected(isMaximized);
	}

	protected void refreshZoomButton() {
		double zoom = panel().getMagnification() * 100;
		zoomButton.setText(zoomFormat.format(zoom) + "%"); //$NON-NLS-1$
	}
	
	/**
	 * Refreshes the memory button for a trackerPanel().
	 */
	protected static void refreshMemoryButton(TrackerPanel trackerPanel) {
		if (OSPRuntime.isJS)
			return;
		if (trackerPanel == null)
			return;
		Integer panelID = trackerPanel.getID();
		TFrame frame = trackerPanel.getTFrame();
		System.gc();
		SwingUtilities.invokeLater(() -> {
			TrackerPanel panel = frame.getTrackerPanelForID(panelID);
			if (panel != null && panel.hasToolBar())
				panel.getToolBar(true).refreshMemoryButton();
		});
	}
	
	/**
	 * Refreshes the memory button. Java only, not JavaScript
	 */
	private void refreshMemoryButton() {
		System.gc();
		long[] memory = OSPRuntime.getMemory();
		if (OSPRuntime.outOfMemory && TTrackBar.showOutOfMemoryDialog) {
			OSPRuntime.outOfMemory = false;
			TTrackBar.showOutOfMemoryDialog = false;
			memory[0] = memory[1];
			JOptionPane.showMessageDialog(memoryButton,
					TrackerRes.getString("Tracker.Dialog.OutOfMemory.Message1") + "\n" //$NON-NLS-1$ //$NON-NLS-2$
							+ TrackerRes.getString("Tracker.Dialog.OutOfMemory.Message2"), //$NON-NLS-1$
					TrackerRes.getString("Tracker.Dialog.OutOfMemory.Title"), //$NON-NLS-1$
					JOptionPane.WARNING_MESSAGE);
		}
		String mem = TrackerRes.getString("TTrackBar.Button.Memory") + " "; //$NON-NLS-1$ //$NON-NLS-2$
		String of = TrackerRes.getString("DynamicSystem.Parameter.Of") + " "; //$NON-NLS-1$ //$NON-NLS-2$
		memoryButton.setToolTipText(mem + memory[0] + "MB " + of + memory[1] + "MB"); //$NON-NLS-1$ //$NON-NLS-2$
//		memoryButton.setToolTipText(TrackerRes.getString("TTrackBar.Button.Memory.Tooltip")); //$NON-NLS-1$
		double used = ((double) memory[0]) / memory[1];
		memoryButton.setIcon(used > 0.8 ? redMemoryIcon : memoryIcon);
	}

	protected JPopupMenu refreshEyePopup(JPopupMenu popup) {
		popup.removeAll();
		if (pathVisMenuItem == null) {
			int gap = 6;
			
			pathVisMenuItem = new JCheckBoxMenuItem(traceOffIcon);
			pathVisMenuItem.addActionListener((e) -> {
				traceVisButton.setSelected(!traceVisButton.isSelected());
				refresh(TToolBar.REFRESH__REFRESH_ACTION_TRUE);
			});
			pathVisMenuItem.setIconTextGap(gap);
			
			pVisMenuItem = new JCheckBoxMenuItem(pointsOffIcon);
			pVisMenuItem.addActionListener((e) -> {
				pVisButton.setSelected(!pVisButton.isSelected());
				refresh(TToolBar.REFRESH__REFRESH_ACTION_TRUE);
			});
			pVisMenuItem.setIconTextGap(gap);
			
			vVisMenuItem = new JCheckBoxMenuItem(velocOffIcon);
			vVisMenuItem.addActionListener((e) -> {
				vVisButton.setSelected(!vVisButton.isSelected());
				refresh(TToolBar.REFRESH__REFRESH_ACTION_TRUE);
			});
			vVisMenuItem.setIconTextGap(gap);
			
			aVisMenuItem = new JCheckBoxMenuItem(accelOffIcon);
			aVisMenuItem.addActionListener((e) -> {
				aVisButton.setSelected(!aVisButton.isSelected());
				refresh(TToolBar.REFRESH__REFRESH_ACTION_TRUE);
			});
			aVisMenuItem.setIconTextGap(gap);

			trailsMenu = new JMenu();
			trailsMenu.setIconTextGap(gap);
			JPopupMenu trailPopup = trailButton.getPopup();
			int n = trailPopup.getComponentCount();
			for (int i = 0; i < n; i++) {
				trailsMenu.add(trailPopup.getComponent(0));				
			}
			
			labelsMenuItem = new JCheckBoxMenuItem(labelsOffIcon);
			labelsMenuItem.addActionListener((e) -> {
				labelsButton.setSelected(!labelsButton.isSelected());
				refresh(TToolBar.REFRESH__REFRESH_ACTION_TRUE);
			});
			labelsMenuItem.setIconTextGap(gap);
			
			stretchMenu = new JMenu();
			stretchMenu.setIcon(stretchOffIcon);
			stretchMenu.setIconTextGap(gap);
			
			xMassMenuItem = new JCheckBoxMenuItem(xmassOffIcon);
			xMassMenuItem.addActionListener((e) -> {
				xMassButton.setSelected(!xMassButton.isSelected());
				// no need to refresh toolbar, only tracks
				refreshTracks();
				TrackerPanel panel = panel(); 
				TTrack track = panel.getSelectedTrack();
				if (track != null && track.ttype == TTrack.TYPE_POINTMASS) {
					TPoint p = panel.getSelectedPoint();
					p.showCoordinates(panel);
					panel.refreshTrackBar();
				}
			});
			xMassMenuItem.setIconTextGap(gap);
		}
		
		if (panel().isEnabled("button.path") //$NON-NLS-1$
				|| panel().isEnabled("button.x") //$NON-NLS-1$
				|| panel().isEnabled("button.v") //$NON-NLS-1$
				|| panel().isEnabled("button.a")) {//$NON-NLS-1$
			if (panel().isEnabled("button.path")) //$NON-NLS-1$
				popup.add(pathVisMenuItem);
			if (panel().isEnabled("button.x")) //$NON-NLS-1$
				popup.add(pVisMenuItem);
			if (panel().isEnabled("button.v")) //$NON-NLS-1$
				popup.add(vVisMenuItem);
			if (panel().isEnabled("button.a")) //$NON-NLS-1$
				popup.add(aVisMenuItem);
			popup.addSeparator();
		}
			
		if (panel().isEnabled("button.trails") //$NON-NLS-1$
				|| panel().isEnabled("button.labels")) { //$NON-NLS-1$
			if (panel().isEnabled("button.trails")) //$NON-NLS-1$
				popup.add(trailsMenu);
			if (panel().isEnabled("button.labels")) //$NON-NLS-1$
				popup.add(labelsMenuItem);			
			popup.addSeparator();
		}

		if (panel().isEnabled("button.stretch") //$NON-NLS-1$
			|| panel().isEnabled("button.xMass")) { //$NON-NLS-1$
			if (panel().isEnabled("button.stretch")) //$NON-NLS-1$
				popup.add(stretchMenu);
			if (panel().isEnabled("button.xMass")) //$NON-NLS-1$
				popup.add(xMassMenuItem);			
		}

		// remove dangling separator
		int n = popup.getComponentCount();
		if (n > 0 && popup.getComponent(n - 1) instanceof JSeparator) {
			popup.remove(n - 1);
		}
		
		// refresh text strings
		pathVisMenuItem.setText(TrackerRes.getString("TToolBar.Menuitem.Paths.Text"));
		pVisMenuItem.setText(TrackerRes.getString("TToolBar.Menuitem.Positions.Text"));
		vVisMenuItem.setText(xMassButton.isSelected()?
				TrackerRes.getString("TToolBar.Menuitem.Veloc.Text.P"):
				TrackerRes.getString("TToolBar.Menuitem.Veloc.Text.V"));
		aVisMenuItem.setText(xMassButton.isSelected()?
				TrackerRes.getString("TToolBar.Menuitem.Accel.Text.F"):
				TrackerRes.getString("TToolBar.Menuitem.Accel.Text.A"));
		trailsMenu.setText(TrackerRes.getString("TToolBar.Menu.Trails.Text"));
		labelsMenuItem.setText(TrackerRes.getString("TToolBar.Menuitem.Labels.Text"));
		stretchMenu.setText(TrackerRes.getString("TToolBar.Menu.Stretch.Text"));
		xMassMenuItem.setText(TrackerRes.getString("TToolBar.Menuitem.Xmass.Text"));
		
		// refresh stretch and trails menus
		if (stretchMenu.getItemCount() != 4) {
			stretchMenu.removeAll();
			stretchMenu.add(vStretchMenu);
			stretchMenu.add(aStretchMenu);
			stretchMenu.addSeparator();
			stretchMenu.add(stretchOffItem);
		}
		trailsMenu.setIcon(trailIcons[trailLengthIndex]);
		
		// refresh selection state to match buttons
		pathVisMenuItem.setSelected(traceVisButton.isSelected());
		pVisMenuItem.setSelected(pVisButton.isSelected());
		vVisMenuItem.setSelected(vVisButton.isSelected());
		aVisMenuItem.setSelected(aVisButton.isSelected());
		labelsMenuItem.setSelected(labelsButton.isSelected());
		xMassMenuItem.setSelected(xMassButton.isSelected());
		
		FontSizer.setFonts(popup, FontSizer.getLevel());
		return popup;
	}


	private Timer refreshTimer;

	private boolean disposed;

	private int enabledCount;
	private boolean allowRebuild = true;

	@Override
	protected void paintChildren(Graphics g) {
		/** @j2sIgnore */
		{
			super.paintChildren(g);
		}
	}

	/**
	 * Refreshes the GUI using a private singleton timer.
	 * 
	 * @param refreshTrackProperties true to refresh the track display properties
	 */
	protected synchronized void refresh(String whereFrom) {
		if (disposed || frame.hasPaintHold() || !Tracker.allowToolbarRefresh)
			return;
		boolean doRefresh = false;
		switch (whereFrom) {
		case REFRESH_TFRAME_LOCALE:
		case REFRESH_TFRAME_LOCALE2:
			doRefresh = true;
			aGroup = vGroup = null;
			enabledCount = -1; // forces rebuild in case buttons overflow as menu items
			break;
		case REFRESH_PREFS_TRUE:
		case REFRESH_TFRAME_REFRESH_TRUE:
		case REFRESH__REFRESH_ACTION_TRUE:
		case REFRESH__TRAIL_BUTTON_ACTION_TRUE:
		case REFRESH__VSTRETCH_ACTION_TRUE:
		case REFRESH__ASTRETCH_ACTION_TRUE:
		case REFRESH__STRETCHOFF_ACTION_TRUE:
		case REFRESH__CREATE_GUI_TRUE:
		case REFRESH__PROPERTY_TRACK_TRUE:
		case REFRESH__PROPERTY_CLEAR_TRUE:
			doRefresh = true;
			break;
		}

		refreshingTracks = refreshingTracks || doRefresh;
		if (refreshTimer != null) {
			refreshTimer.stop();
		}
		refreshTimer = OSPRuntime.trigger(200, (e) -> {
			if (!disposed) {
				refreshAsync(refreshingTracks);
				refreshingTracks = false;
			}
			refreshTimer = null;
		});
	}

	/**
	 * Not while playing
	 * 
	 * @param b
	 */
	public void setAllowRefresh(boolean b) {
		allowRebuild = b;
	}

	protected void refreshAsync(boolean refreshTrackProperties) {
		
//		long t0 = Performance.now(0);
		//OSPLog.debug(Performance.timeCheckStr("TToolBar refreshAsync", Performance.TIME_MARK));
		refreshing = true; // signals listeners that items are being refreshed (not implemented)
		int enabledCount = panel().getEnabledCount();
		boolean trackerPanelTainted = (enabledCount != this.enabledCount);
		this.enabledCount = enabledCount;
		if (trackerPanelTainted && allowRebuild) {
			rebuild(-1);
		}
		checkEnabled(refreshTrackProperties);
		refreshing = false;
		//OSPLog.debug("!!! " + Performance.now(t0) + " TToolBar refresh async");
	}
	
	private void add(int index, Component comp) {
		if (overflowIndex < 0 || overflowIndex > index) {
			add(comp);
		}
		else {
			if (comp instanceof JButton) {			
				JButton button = (JButton)comp;
				String name = button.getName();
				if (name == null)
					overflowPopup.addSeparator();
				else {
					Component c = getOverflowComponent(button);
					FontSizer.setFont(c);
					overflowPopup.add(c);
					overflowButtons.add(button);
				}
			}
		}
		if (index == overflowIndex) {
			add(overflowButton);
			add(toolbarFiller);
		}
	}
	
	private JMenuItem add(Component comp, JPopupMenu popup) {
		if (comp instanceof JButton) {			
			JButton button = (JButton)comp;
			String name = button.getName();
			if (name == null) {
				popup.addSeparator();
			}
			else {
				JMenuItem item = getOverflowComponent(button);
				FontSizer.setFont(item);
				popup.add(item);
				overflowButtons.add(button);
				return item;
			}
		}
		return null;
	}
	
	private int getLastVisibleComponentIndex() {
  	// step backwards through buttons to find last fully visible one
  	int n = getComponentCount();
  	int w = getWidth();
  	for (int i = n - 1; i > -1; i--) {
  		Component c = getComponent(i);
  		int end = c.getLocation().x + c.getWidth();
  		if (i < n-1)
  			end += overflowButton.getWidth()/2;
  		if (w > end
  			&& c instanceof JButton
  			&& ((JButton)c).getName() != null) {
  			return i;
  		}
  	}
  	return n-1;
	}
	
	private void rebuild(int overflow) {
		
		if (OSPRuntime.isMobile()) {
			if (mobile == null)
				mobile = new Mobile(this);
			mobile.rebuildForMobile();
			return;
		}
		
		// assemble buttons
		removeAll();
		overflowPopup.removeAll();
		overflowIndex = overflow;
		overflowButtons.clear();
		int index = 0;
		//if (!OSPRuntime.isApplet) {
			if (panel().isEnabled("file.open")) { //$NON-NLS-1$
				add(index++, openButton);
			}
			if (panel().isEnabled("file.save")) { //$NON-NLS-1$
				add(index++, saveButton);
			}
			if (getComponentCount() > 0)
				add(index++, getSeparator());
//			if (panel().isEnabled("file.library")) { //$NON-NLS-1$
//				add(openBrowserButton);
//				if (panel().isEnabled("file.save")) { //$NON-NLS-1$
//					add(saveZipButton);
//				}
//			}
//			if (getComponentCount() > 0)
//				add(getSeparator());
		//}
		boolean addSeparator = false;
		
		if (panel().isEnabled("button.clipSettings")) {//$NON-NLS-1$
			add(index++, clipSettingsButton);
			addSeparator = true;
		}
		if (panel().isEnabled("calibration.stick") //$NON-NLS-1$
				|| panel().isEnabled("calibration.tape") //$NON-NLS-1$
				|| panel().isEnabled("calibration.points") //$NON-NLS-1$
				|| panel().isEnabled("calibration.offsetOrigin")) { //$NON-NLS-1$
			add(index++, calibrationButton);
			addSeparator = true;
		}
		if (panel().isEnabled("button.axes")) {//$NON-NLS-1$
			add(index++, axesButton);
			addSeparator = true;
		}
		
		boolean newTracksEnabled = false;
		boolean measuringToolsEnabled = false;
		boolean eyeEnabled = false;
		String[] fullconfig = Tracker.getFullConfig().toArray(new String[0]);
		
		for (int i = 0; i < fullconfig.length; i++) {
			if (fullconfig[i].startsWith("new.") && !fullconfig[i].endsWith("clone")) {
				if (panel().isEnabled(fullconfig[i])) {
					if (fullconfig[i].endsWith("tapeMeasure")
							|| fullconfig[i].endsWith("protractor")
							|| fullconfig[i].endsWith("circleFitter"))
						measuringToolsEnabled = true;
					else
						newTracksEnabled = true;						
				}
			}
			else if (fullconfig[i].startsWith("button.")
					&& !fullconfig[i].endsWith("clipSettings")
					&& !fullconfig[i].endsWith("axes")
					&& !fullconfig[i].endsWith("drawing")) {
				if (panel().isEnabled(fullconfig[i])) {
					eyeEnabled = true;
				}
			}
		}

		if (measuringToolsEnabled) {
			add(index++, measureButton);
			addSeparator = true;
		}
		
		if (addSeparator) {
			add(index++, getSeparator());
		}
		if (panel().isCreateTracksEnabled()) {
//			add(newTrackButton);
		}

		if (newTracksEnabled) {
			FontSizer.setFonts(trackControlButton);
			add(index++, trackControlButton);
		}
		if (panel().isEnabled("track.autotrack")) //$NON-NLS-1$
			add(index++, autotrackerButton);
		else {
			// if not enabled, close autotracker if visible
			AutoTracker autoTracker = panel().getAutoTracker(false);
			if (autoTracker != null)
				autoTracker.getWizard().setVisible(false);
		}
		
		add(index++, getSeparator());
		
		if (useEyeButton) {
			if (eyeEnabled)
				add(index++, eyeButton);
		}
		else {
			if (panel().isEnabled("button.trails") //$NON-NLS-1$
					|| panel().isEnabled("button.labels")) { //$NON-NLS-1$
				if (panel().isEnabled("button.trails")) //$NON-NLS-1$
					add(trailButton);
				if (panel().isEnabled("button.labels")) //$NON-NLS-1$
					add(labelsButton);
				add(getSeparator());
			}
			if (panel().isEnabled("button.path") //$NON-NLS-1$
					|| panel().isEnabled("button.x") //$NON-NLS-1$
					|| panel().isEnabled("button.v") //$NON-NLS-1$
					|| panel().isEnabled("button.a")) {//$NON-NLS-1$
				if (panel().isEnabled("button.path")) //$NON-NLS-1$
					add(traceVisButton);
				if (panel().isEnabled("button.x")) //$NON-NLS-1$
					add(pVisButton);
				if (panel().isEnabled("button.v")) //$NON-NLS-1$
					add(vVisButton);
				if (panel().isEnabled("button.a")) //$NON-NLS-1$
					add(aVisButton);
				add(getSeparator());
			}
			if (panel().isEnabled("button.stretch") //$NON-NLS-1$
					|| panel().isEnabled("button.xMass")) { //$NON-NLS-1$
				if (panel().isEnabled("button.stretch")) //$NON-NLS-1$
					add(stretchButton);
				if (panel().isEnabled("button.xMass")) //$NON-NLS-1$
					add(xMassButton);
				add(getSeparator());
			}
//			add(rulerButton);
		}
//		add(getSeparator());
		FontSizer.setFonts(zoomButton);
		add(index++, zoomButton);
		add(index++, getSeparator());
//		add(fontSizeButton);
//		add(getSeparator());
		add(index++, toolbarFiller);
//		add(index++, toolbarFiller);
		if (Tracker.newerVersion != null) {
			String s = TrackerRes.getString("TTrackBar.Button.Version"); //$NON-NLS-1$
			TTrackBar.newVersionButton.setText(s + " " + Tracker.newerVersion); //$NON-NLS-1$
			add(TTrackBar.newVersionButton);
		}
		add(index++, captureButton);
		
		if (panel().isEnabled("button.drawing")) //$NON-NLS-1$
			add(index++, drawingButton);
		
		if (desktopButton.isEnabled()) {
			add(index++, desktopButton);
		}
		
		add(index++, notesButton);
		/** @j2sIgnore */
		{
			add(index++, getSeparator());
			add(index++, memoryButton);
		}
		add(index++, refreshButton);
		
		if (TFrame.isLayoutAdaptive && !OSPRuntime.isSmallScreen(panel().getTFrame()))
			add(index++, maximizeButton);

//		if (TTrackBar.testButton != null)
//			add(index++, TTrackBar.testButton);

		//OSPLog.debug(Performance.timeCheckStr("TToolBar rebuild", Performance.TIME_MARK));
		
		int i = getLastVisibleComponentIndex();
		if (overflow == -1 && i < getComponentCount()-1)
			rebuild(i);
		//OSPLog.debug(Performance.timeCheckStr("TToolBar rebuild validate", Performance.TIME_MARK));

		else {
			FontSizer.setFont(overflowButton);
			TFrame.repaintT(this);
		}
	}

	private void checkEnabled(boolean refreshTracks) {
		refreshZoomButton();
		calibrationButton.refresh();
		measureButton.refresh();
		drawingButton.refresh();
		stretchButton.setSelected(vStretch > 1 || aStretch > 1);
		stretchOffItem.setText(TrackerRes.getString("TToolBar.MenuItem.StretchOff")); //$NON-NLS-1$
		stretchOffItem.setEnabled(vStretch > 1 || aStretch > 1);
		setMenuText();
		if (panel().getPlayer() != null) {
			VideoClip clip = panel().getPlayer().getVideoClip();
			ClipInspector inspector = clip.getClipInspector();
			clipSettingsButton.setSelected(inspector != null && inspector.isVisible());
		}
		CoordAxes axes = panel().getAxes();
		if (axes != null) {
			axesButton.setSelected(axes.isVisible());
			axes.updateListenerVisible(this);
		}
//		ArrayList<TTrack> tracks = trackerPanel().getUserTracks();
//		trackControlButton.setEnabled(!tracks.isEmpty());
		trackControlButton.setEnabled(true);
//		autotrackerButton.setEnabled(trackerPanel().getVideo() != null);
		// refresh all tracks
		if (refreshTracks) {
			refreshTracks();
		}
		// OSPLog.debug(Performance.timeCheckStr("TToolBar refreshAsync tracks",
		// Performance.TIME_MARK));
		TPoint pt = panel().getSelectedPoint();
		if (pt != null)
			pt.showCoordinates(panel());

		// set trails icon
		if (trailIcons[trailLengthIndex] != trailButton.getIcon()) {
			trailButton.setIcon(trailIcons[trailLengthIndex]);
			FontSizer.setFont(trailButton);
		}

		// refresh pageViewTabs list
		pageViewTabs.clear();
		if (frame != null) {
			List<TView> views = frame.getTViews(panelID, TView.VIEW_PAGE, null);
			for (int i = 0; i < views.size(); i++) {
				PageTView page = (PageTView) views.get(i);
				for (TabView tab : page.tabs) {
					if (tab.data.url != null) {
						pageViewTabs.add(tab.data);
					}
				}
			}
			sortPageViewTabs();
		}
		// OSPLog.debug(Performance.timeCheckStr("TToolBar refreshAsync sortPageView",
		// Performance.TIME_MARK));

		boolean hasPageURLs = !pageViewTabs.isEmpty();
		desktopButton.setEnabled(hasPageURLs || !panel().supplementalFilePaths.isEmpty());
		if (desktopButton.isEnabled() && desktopButton.getParent() == null)
			rebuild(-1);
		else if (!desktopButton.isEnabled())
			remove(desktopButton);
	}

	private void refreshTracks() {
		TrackerPanel panel = panel();
		ArrayList<TTrack> tracks = panel.getTracks();
		double totalMass = 0;
		int massCount = 0;
		for (TTrack track : tracks) {
			if (track.ttype == TTrack.TYPE_POINTMASS && !(track instanceof CenterOfMass) && !(track instanceof DynamicSystem)) {
				PointMass p = (PointMass) track;
				totalMass += p.getMass();
				massCount++;
			}
		}
		boolean doRepaint = false;
		for (TTrack track : tracks) {
			track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_LOCKED, this); // $NON-NLS-1$
			track.addPropertyChangeListener(TTrack.PROPERTY_TTRACK_LOCKED, this); // $NON-NLS-1$
			// refresh track display properties from current button states
			track.setTrailLength(trailLengths[trailLengthIndex]);
			track.setTrailVisible(trailButton.isSelected());
			if (track.ttype == TTrack.TYPE_POINTMASS) {
				PointMass p = (PointMass) track;
				p.setTraceVisible(traceVisButton.isSelected());
				p.setPositionVisible(panel, pVisButton.isSelected());
				p.setVVisible(panel, vVisButton.isSelected());
				p.setAVisible(panel, aVisButton.isSelected());
				p.setLabelsVisible(panel, labelsButton.isSelected());
				Footprint[] footprints = p.getVelocityFootprints();
				for (int i = 0; i < footprints.length; i++) {
					if (footprints[i] instanceof ArrowFootprint) {
						ArrowFootprint arrow = (ArrowFootprint) footprints[i];
						if (xMassButton.isSelected()) {
							arrow.setStretch(vStretch * massCount * p.getMass() / totalMass);
							arrow.setSolidHead(false);
						} else {
							arrow.setStretch(vStretch);
							arrow.setSolidHead(false);
						}
					}
				}
				footprints = p.getAccelerationFootprints();
				for (int i = 0; i < footprints.length; i++) {
					if (footprints[i] instanceof ArrowFootprint) {
						ArrowFootprint arrow = (ArrowFootprint) footprints[i];
						if (xMassButton.isSelected()) {
							arrow.setStretch(aStretch * massCount * p.getMass() / totalMass);
							arrow.setSolidHead(true);
						} else {
							arrow.setStretch(aStretch);
							arrow.setSolidHead(true);
						}
					}
				}
				doRepaint = true;
				track.erase();
//				if (false)
//					p.repaint();
			} else if (track.ttype == TTrack.TYPE_VECTOR) {
				Vector v = (Vector) track;
				v.setLabelsVisible(labelsButton.isSelected());
				doRepaint = true;
//				if (false)
//					v.repaint();
			}
		}
		if (doRepaint) {
			for (int i = 0; i < panel.andWorld.size(); i++) {
				frame.getTrackerPanelForID(panel.andWorld.get(i)).repaint();
			}
		}
	}
	
	@Override
	public void paint(Graphics g) {
		if (panel() == null || !panel().isPaintable() || getComponentCount() == 0)
			return;
		super.paint(g);
	}

	private void setMenuText() {
//		trackControlButton.setText(TrackerRes.getString("TrackControl.Button.NewTrack")); //$NON-NLS-1$
		trackControlButton.setText(TrackerRes.getString("Undo.Description.Track")); //$NON-NLS-1$
		vStretchMenu.setText(TrackerRes.getString("PointMass.MenuItem.Velocity")); //$NON-NLS-1$
		aStretchMenu.setText(TrackerRes.getString("PointMass.MenuItem.Acceleration")); //$NON-NLS-1$
		openButton.setToolTipText(TrackerRes.getString("TToolBar.Button.Open.Tooltip")); //$NON-NLS-1$
//		openBrowserButton.setToolTipText(TrackerRes.getString("TToolBar.Button.OpenBrowser.Tooltip")); //$NON-NLS-1$
//		saveZipButton.setToolTipText(TrackerRes.getString("TToolBar.Button.SaveZip.Tooltip")); //$NON-NLS-1$
		clipSettingsButton.setToolTipText(MediaRes.getString("VideoPlayer.Button.ClipSettings.ToolTip")); //$NON-NLS-1$
		axesButton.setToolTipText(TrackerRes.getString("TToolbar.Button.AxesVisible.Tooltip")); //$NON-NLS-1$
		zoomButton.setToolTipText(TrackerRes.getString("TToolBar.Button.Zoom.Tooltip")); //$NON-NLS-1$
		captureButton.setToolTipText(TrackerRes.getString("TToolBar.Button.Capture.Tooltip")); //$NON-NLS-1$
		notesButton.setToolTipText(TrackerRes.getString("TActions.Action.Description")); //$NON-NLS-1$
		refreshButton.setToolTipText(TrackerRes.getString("TToolbar.Button.Refresh.Tooltip")); //$NON-NLS-1$
		desktopButton.setToolTipText(TrackerRes.getString("TToolbar.Button.Desktop.Tooltip")); //$NON-NLS-1$
		pVisButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Positions.ToolTip")); //$NON-NLS-1$
		vVisButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Velocities.ToolTip")); //$NON-NLS-1$
		aVisButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Accelerations.ToolTip")); //$NON-NLS-1$
		xMassButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Xmass.ToolTip")); //$NON-NLS-1$
		trailButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Trails.ToolTip")); //$NON-NLS-1$
		labelsButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Labels.ToolTip")); //$NON-NLS-1$
		stretchButton.setToolTipText(TrackerRes.getString("TrackControl.Button.StretchVectors.ToolTip")); //$NON-NLS-1$
		traceVisButton.setToolTipText(TrackerRes.getString("TrackControl.Button.Trace.ToolTip")); //$NON-NLS-1$
		newTrackButton.setText(TrackerRes.getString("TrackControl.Button.NewTrack")); //$NON-NLS-1$
		newTrackButton.setToolTipText(TrackerRes.getString("TrackControl.Button.NewTrack.ToolTip")); //$NON-NLS-1$
		eyeButton.setToolTipText(TrackerRes.getString("TToolbar.Button.Eye.Tooltip")); //$NON-NLS-1$
		trackControlButton.setToolTipText(TrackerRes.getString("TToolBar.Button.TrackControl.Tooltip")); //$NON-NLS-1$
		autotrackerButton.setToolTipText(TrackerRes.getString("TToolBar.Button.AutoTracker.Tooltip")); //$NON-NLS-1$
		fontSizeButton.setToolTipText(TrackerRes.getString("TToolBar.Button.FontSize.ToolTip")); //$NON-NLS-1$
	}

	/**
	 * Disposes of this toolbar
	 */
	@Override
	public void dispose() {
		//System.out.println("TToolBar.dispose " + panelID);
		
		disposed = true;
		if (refreshTimer != null)
			refreshTimer.stop();
		refreshTimer = null;
		removeAll();
		panel().removeListeners(panelProps, this);
		for (TTrack track : TTrack.getValues()) {
			track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_LOCKED, this);
			track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_VISIBLE, this);
		}
		pageViewTabs.clear();
		panelID = null;
		frame = null;
	}

	@Override
	public void finalize() {
		OSPLog.finalized(this);
	}
	
	@Override
	public void setEnabled(boolean enable) {
		super.setEnabled(enable);
		Component[] comps = getComponents();
		for (int i = 0; i < comps.length; i++) {
			comps[i].setEnabled(enable);
		}
	}

	/**
	 * Responds to the property change events.
	 *
	 * @param e the property change event
	 */

	@Override
	public void propertyChange(PropertyChangeEvent e) {
		switch (e.getPropertyName()) {
		case TrackerPanel.PROPERTY_TRACKERPANEL_VIDEO:
		case TTrack.PROPERTY_TTRACK_LOCKED:
		case TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDPOINT:
			refresh(REFRESH__PROPERTY_VIDEO);
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_SELECTEDTRACK:
			// refresh info dialog if visible
			panel().refreshNotesDialog();
			refresh(REFRESH__PROPERTY_SELECTED_TRACK);
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_MAGNIFICATION:
//			refreshZoomButton();
			break;
		case TTrack.PROPERTY_TTRACK_VISIBLE:
			if (e.getSource() == panel().getAxes()) {
				axesButton.setSelected(panel().getAxes().isVisible());
			} else {
				calibrationButton.refresh();
				measureButton.refresh();
			}
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_TRACK:
			if (e.getOldValue() != null) { // track has been removed
				TTrack track = (TTrack) e.getOldValue();
				panel().calibrationTools.remove(track);
				panel().visibleCalibrationTools.remove(track);
				panel().measuringTools.remove(track);
				panel().visibleMeasuringTools.remove(track);
				track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_VISIBLE, this); // $NON-NLS-1$
				track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_LOCKED, this); // $NON-NLS-1$
				if (panel().visibleCalibrationTools.isEmpty()) {
					calibrationButton.setSelected(false);
				}
			}
			refresh(REFRESH__PROPERTY_TRACK_TRUE);
			measureButton.popup = null;
			calibrationButton.popup = null;
			break;
		case TrackerPanel.PROPERTY_TRACKERPANEL_CLEAR:
			for (TTrack track : TTrack.getValues()) {
				panel().calibrationTools.remove(track);
				panel().visibleCalibrationTools.remove(track);
				panel().measuringTools.remove(track);
				panel().visibleMeasuringTools.remove(track);
				track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_VISIBLE, this); // $NON-NLS-1$
				track.removePropertyChangeListener(TTrack.PROPERTY_TTRACK_LOCKED, this); // $NON-NLS-1$
			}
			calibrationButton.setSelected(false);
			refresh(REFRESH__PROPERTY_CLEAR_TRUE);
			break;
		}
	}

	public static JButton getSeparator() {
		JButton b = new JButton(separatorIcon);
		b.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
		b.setOpaque(false);
		b.setContentAreaFilled(false);
		return b;
	}

	private void sortPageViewTabs() {
		Collections.sort(pageViewTabs, new Comparator<PageTView.TabData>() {

			@Override
			public int compare(PageTView.TabData one, PageTView.TabData two) {
				return (one.title.toLowerCase().compareTo(two.title.toLowerCase()));
			}
		});
	}
	
	protected TrackerPanel panel() {
		return (frame == null ? null : frame.getTrackerPanelForID(panelID));
	}

	@Override
	public String toString() {
		return "[TToolBar " + panelID + "]";
	}


	////////////// subclasses //////////////
	
	/**
	 * Returns an XML.ObjectLoader to save and load object data.
	 *
	 * @return the XML.ObjectLoader
	 */
	public static XML.ObjectLoader getLoader() {
		return new Loader();
	}

	/**
	 * A class to save and load object data.
	 */
	static class Loader implements XML.ObjectLoader {

		/**
		 * Saves object data.
		 *
		 * @param control the control to save to
		 * @param obj     the TrackerPanel object to save
		 */

		@Override
		public void saveObject(XMLControl control, Object obj) {
			TToolBar toolbar = (TToolBar) obj;
			control.setValue("trace", toolbar.traceVisButton.isSelected()); //$NON-NLS-1$
			control.setValue("position", toolbar.pVisButton.isSelected()); //$NON-NLS-1$
			control.setValue("velocity", toolbar.vVisButton.isSelected()); //$NON-NLS-1$
			control.setValue("acceleration", toolbar.aVisButton.isSelected()); //$NON-NLS-1$
			control.setValue("labels", toolbar.labelsButton.isSelected()); //$NON-NLS-1$
			control.setValue("multiply_by_mass", toolbar.xMassButton.isSelected()); //$NON-NLS-1$
			control.setValue("trail_length", TToolBar.trailLengths[toolbar.trailLengthIndex]); //$NON-NLS-1$
			control.setValue("stretch", toolbar.vStretch); //$NON-NLS-1$
			control.setValue("stretch_acceleration", toolbar.aStretch); //$NON-NLS-1$
		}

		/**
		 * Creates an object.
		 *
		 * @param control the control
		 * @return the newly created object
		 */

		@Override
		public Object createObject(XMLControl control) {
			return null;
		}

		/**
		 * Loads an object with data from an XMLControl.
		 *
		 * @param control the control
		 * @param obj     the object
		 * @return the loaded object
		 */

		@Override
		public Object loadObject(XMLControl control, Object obj) {
			TToolBar toolbar = (TToolBar) obj;
			toolbar.traceVisButton.setSelected(control.getBoolean("trace")); //$NON-NLS-1$
			toolbar.pVisButton.setSelected(control.getBoolean("position")); //$NON-NLS-1$
			toolbar.vVisButton.setSelected(control.getBoolean("velocity")); //$NON-NLS-1$
			toolbar.aVisButton.setSelected(control.getBoolean("acceleration")); //$NON-NLS-1$
			toolbar.labelsButton.setSelected(control.getBoolean("labels")); //$NON-NLS-1$
			toolbar.xMassButton.setSelected(control.getBoolean("multiply_by_mass")); //$NON-NLS-1$
			toolbar.setTrailLength(control.getInt("trail_length")); //$NON-NLS-1$
			toolbar.vStretch = control.getInt("stretch"); //$NON-NLS-1$
			if (control.getPropertyNamesRaw().contains("stretch_acceleration")) { //$NON-NLS-1$
				toolbar.aStretch = control.getInt("stretch_acceleration"); //$NON-NLS-1$
			} else
				toolbar.aStretch = toolbar.vStretch;
			return obj;
		}
		
	}
	
	private void setTrailLength(int length) {
		if (length == Integer.MIN_VALUE) // may occur if no xml property
			return;
		//  { 1, 4, 15, 0 }
		if (length <= 0 || length > trailLengths[trailLengths.length - 2]) {
			trailLengthIndex = trailLengths.length - 1;
		}
		else for (int i = 0; i < trailLengths.length - 1; i++) {
			if (trailLengths[i] >= length) {
				trailLengthIndex = i;
				break;
			}
		}
	}

	/**
	 * A button to manage the creation and visibility of calibration tools.
	 */
	protected static class CalibrationButton extends TButton implements ActionListener {

		private TToolBar toolbar;

		/**
		 * Constructor.
		 */
		private CalibrationButton(TToolBar toolbar) {
			this.toolbar = toolbar;
			setIcons(calibrationOnlyIcon, calibrationOnlyIcon);
			addActionListener(this);
		}

		/**
		 * Overrides TButton method.
		 *
		 * @return the popup, or null if the right side of this button was clicked
		 */

		@Override
		protected JPopupMenu getPopup() {
			return toolbar.refreshCalibrationPopup(null);
		}

		protected JMenu getCalibrationToolsMenu() {
			// new tools menu
			JMenu newToolsMenu = new JMenu(TrackerRes.getString("TMenuBar.MenuItem.NewTrack")); //$NON-NLS-1$
			JMenuItem item;
			TrackerPanel panel = toolbar.panel();
			if (panel.isEnabled("calibration.stick")) { //$NON-NLS-1$
				item = new JMenuItem(TrackerRes.getString("Stick.Name")); //$NON-NLS-1$
				item.addActionListener((e) -> {
					toolbar.doCalibrationStickAction(panel);
				});
				newToolsMenu.add(item);
			}

			if (panel.isEnabled("calibration.points")) { //$NON-NLS-1$
				item = new JMenuItem(TrackerRes.getString("Calibration.Name")); //$NON-NLS-1$
				item.addActionListener((e) -> {
					toolbar.doCalibrationPointsAction(panel);
				});
				newToolsMenu.add(item);
			}

			if (panel.isEnabled("calibration.offsetOrigin")) { //$NON-NLS-1$
				item = new JMenuItem(TrackerRes.getString("OffsetOrigin.Name")); //$NON-NLS-1$
				item.addActionListener((e) -> {
					toolbar.doCalibrationOffsetAction(panel);
				});
				newToolsMenu.add(item);
			}
			return newToolsMenu;
		}

		/**
		 * Responds to action events from both this button and the popup items.
		 *
		 * @param e the action event
		 */

		@Override
		public void actionPerformed(ActionEvent e) {
			// see which item changed and show/hide corresponding tool
			TrackerPanel p = toolbar.panel();
			p.setSelectedPoint(null);
			p.selectedSteps.clear();
			AbstractButton source = (AbstractButton) e.getSource();
			for (TTrack track : p.calibrationTools) {
				if (e.getActionCommand().equals(track.getName())) {
					if (source.isSelected()) {
						p.visibleCalibrationTools.add(track);
						// show only tools in visibleTools
						for (TTrack next : p.visibleCalibrationTools) {
							toolbar.showCalibrationTool(next);
						}
						p.setSelectedTrack(track);
					} else {
						toolbar.hideCalibrationTool(track);
						p.visibleCalibrationTools.remove(track);
					}
				}
				refresh();
			}
		}

		/**
		 * Refreshes this button.
		 */
		void refresh() {
			setToolTipText(TrackerRes.getString("TToolbar.Button.TapeVisible.Tooltip")); //$NON-NLS-1$
			TrackerPanel p = toolbar.panel();
		// add PROPERTY_TTRACK_VISIBLE property change listeners to calibration tools
			for (TTrack track : p.calibrationTools) {
				track.updateListenerVisible(toolbar);
			}
			// check visibility of tools and state of menu items
			boolean toolsVisible = false;
			for (TTrack track : p.calibrationTools) {
				toolsVisible = toolsVisible || track.isVisible();
			}
			if (toolbar.notYetCalibrated && toolsVisible) {
				toolbar.notYetCalibrated = false;
			}
			setSelected(toolsVisible);
		}

	} // end calibration button
	
	/**
	 * A button to manage the creation and visibility of measuring tools.
	 */
	protected static class MeasureButton extends TButton implements ActionListener {

		private TToolBar toolbar;
		private TrackerPanel panel;

		/**
		 * Constructor.
		 */
		private MeasureButton(TToolBar toolbar) {
			this.toolbar = toolbar;
			this.panel = toolbar.panel();
			setIcons(rulerOnlyIcon, rulerOnlyIcon);
			addActionListener(this);
		}

		/**
		 * @return the popup, or null if the right side of this button was clicked
		 */

		@Override
		protected JPopupMenu getPopup() {
			JPopupMenu popup = new JPopupMenu();
			JMenuItem item;
			for (TTrack track : panel.measuringTools) {
				item = new JCheckBoxMenuItem(track.getName());
				item.setSelected(track.isVisible());				
				item.setActionCommand(track.getName());
				item.addActionListener(this);
				popup.add(item);
			}
			// new measuring tools menu
			JMenu newToolsMenu = new JMenu(TrackerRes.getString("TMenuBar.MenuItem.NewTrack")); //$NON-NLS-1$
			TMenuBar.refreshMeasuringToolsMenu(panel, newToolsMenu);
			if (newToolsMenu.getItemCount() > 0) {
				if (!panel.measuringTools.isEmpty())
					popup.addSeparator();
				popup.add(newToolsMenu);
			}
			FontSizer.setFonts(popup);
			return popup;
		}

		/**
		 * Responds to action events from both this button and the popup items.
		 *
		 * @param e the action event
		 */

		@Override
		public void actionPerformed(ActionEvent e) {
			// see which item changed and show/hide corresponding tool
			panel.setSelectedPoint(null);
			panel.selectedSteps.clear();
			AbstractButton source = (AbstractButton) e.getSource();
			for (TTrack track : panel.measuringTools) {
				if (e.getActionCommand().equals(track.getName())) {
					if (source.isSelected()) {
						panel.visibleMeasuringTools.add(track);
						// show only tools in visibleTools
						for (TTrack next : panel.visibleMeasuringTools) {
							showMeasuringTool(next);
						}
						panel.setSelectedTrack(track);
					} else {
						hideMeasuringTool(track);
						panel.visibleMeasuringTools.remove(track);
					}
				}
			}
			refresh();
		}

		/**
		 * Shows a measuring tool.
		 *
		 * @param track a measuring tool
		 */
		private void showMeasuringTool(TTrack track) {
			track.erase();
			track.setVisible(true);
			panel.setSelectedTrack(track);
		}

		/**
		 * Hides a measuring tool.
		 *
		 * @param track
		 */
		private void hideMeasuringTool(TTrack track) {
			track.setVisible(false);
			if (panel.getSelectedTrack() == track) {
				panel.setSelectedTrack(null);
			}
		}

		/**
		 * Refreshes this button.
		 */
		void refresh() {
			setToolTipText(TrackerRes.getString("TToolbar.Button.RulerVisible.Tooltip")); //$NON-NLS-1$
			// add PROPERTY_TTRACK_VISIBLE property change listeners to measuring tools
			for (TTrack track : panel.measuringTools) {
				track.updateListenerVisible(toolbar);
			}
			// check visibility of tools
			boolean toolsVisible = false;
			for (TTrack track : panel.measuringTools) {
				if (track.isVisible()) {
					panel.visibleMeasuringTools.add(track);
					toolsVisible = true;
				}
			}
			setSelected(toolsVisible);
		}

	} // end measuring button

	
	/**
	 * A button to manage the visibility of the pencil scenes and control dialog
	 */
	protected static class DrawingButton extends TButton implements ActionListener {

		boolean showPopup;
		JPopupMenu popup;
		JCheckBoxMenuItem drawingVisibleCheckbox;
		private TrackerPanel panel;

		/**
		 * Constructor.
		 */
		private DrawingButton(TToolBar toolbar) {
			panel = toolbar.panel();
			setIcons(pencilOffIcon, pencilOnIcon);
			setRolloverIcon(pencilOffRolloverIcon);
			setRolloverSelectedIcon(pencilOnRolloverIcon);
			addActionListener(this);

			// mouse listener to distinguish between popup and tool visibility actions
			addMouseListener(new MouseAdapter() {

				@Override
				public void mousePressed(MouseEvent e) {
					int wicon = getIcon().getIconWidth();
					int factor = wicon / wideIconWidth;
					int wbutton = getWidth();
					int limit = (wbutton - wicon)/2 + factor * wideIconDivider;					
					// show popup if right side of button clicked
					showPopup = e.getX() > limit;
				}
			});

			drawingVisibleCheckbox = new JCheckBoxMenuItem();
			drawingVisibleCheckbox.setSelected(true);
			drawingVisibleCheckbox.addActionListener((e) -> {
				TrackerPanel p = toolbar.panel();
				p.setSelectedPoint(null);
				p.selectedSteps.clear();
				PencilDrawer drawer = PencilDrawer.getDrawer(p);
				drawer.setDrawingsVisible(!drawer.areDrawingsVisible(), true);
				drawingVisibleCheckbox.setSelected(drawer.areDrawingsVisible());
				TFrame.repaintT(p);
			});
			popup = new JPopupMenu();
		}

		@Override
		protected JPopupMenu getPopup() {
			if (!showPopup)
				return null;
			refresh();
			FontSizer.setFonts(popup);
			return popup;
		}

		@Override
		public void actionPerformed(ActionEvent e) {
			if (showPopup)
				return;
			panel.setSelectedPoint(null);
			panel.selectedSteps.clear();
			panel.hideMouseBox();
			setSelected(!isSelected());
			PencilDrawer drawer = PencilDrawer.getDrawer(panel);
			drawer.getDrawingControl().setVisible(isSelected());
			if (isSelected()) {
				if (drawer.scenes.isEmpty()) {
					drawer.addNewScene();
				} else {	
					PencilScene scene = drawer.getSceneAtFrame(panel.getFrameNumber());
					drawer.getDrawingControl().setSelectedScene(scene);
				}
				drawer.setDrawingsVisible(true, true);
			}
		}

		/**
		 * Refreshes this button.
		 */
		void refresh() {
			setToolTipText(TrackerRes.getString("TToolBar.Button.Drawings.Tooltip")); //$NON-NLS-1$
			drawingVisibleCheckbox.setText(TrackerRes.getString("TToolBar.MenuItem.DrawingsVisible.Text")); //$NON-NLS-1$
			PencilDrawer drawer = PencilDrawer.getDrawer(panel);
			drawingVisibleCheckbox.setSelected(drawer.areDrawingsVisible());
			drawingVisibleCheckbox.setEnabled(
					PencilDrawer.hasDrawings(panel) && !PencilDrawer.isDrawing(panel));
			popup.add(drawingVisibleCheckbox);
		}

	}
	
	/**
	 * A class to consolidate everything mobile about the toolbar.
	 * 
	 */

	static class Mobile {
		
		/**
		 * A button that adjusts its width for mobile devices.
		 */
		protected static class MobileButton extends TButton {
			
			int iconTextGap = 4;
			int menuType;
			
			TToolBar toolbar;
			
			MobileButton(TToolBar toolbar, int type) {
				super();
				this.toolbar = toolbar;
//				alwaysShowBorder(true);
				setIconTextGap(iconTextGap);
			}
			
			@Override
			public int getHorizontalTextPosition() {
				return JButton.LEADING;
			}
			
			@Override
			public Dimension getPreferredSize() {
				Dimension dim = super.getPreferredSize();
				if (OSPRuntime.isMobile() || OSPRuntime.isSmallScreen(toolbar.frame)) {
					Dimension size = OSPRuntime.getHTMLPageSize();
					dim.width = size.width / 6;
					dim.width = Math.min(dim.width, super.getPreferredSize().width+12);
				}
				return dim;
			}
			
			@Override
			protected void placeAndShowPopup(JPopupMenu popup, int alignment) {
				if (alignment == CENTER && !(getParent() instanceof TToolBar))
					alignment = LEFT;
				if (alignment != CENTER) {
					super.placeAndShowPopup(popup, alignment);
					return;
				}
				
				TToolBar toolbar = (TToolBar)getParent();
				int x = this.getLocation().x;
				int popupWidth = popup.getPreferredSize().width;
				int toolbarWidth = toolbar.getSize().width;
				int offset = (toolbarWidth - popupWidth) / 2 - x;
				
				popup.show(this, offset, getHeight());
			}
			
			@Override
			protected void showPopup(MouseEvent e) {
				if (toolbar.frame.currentMenuBar != null
						&& toolbar.frame.currentMenuBar.isTainted(menuType)) {
					popup = null;
				}
				super.showPopup(e);
			}
			


		}
		
		// mobile buttons and popups
		final protected JPopupMenu mobileFilePopup, mobileEditPopup, mobileVideoPopup, mobileCoordsPopup; 
		final protected JPopupMenu mobileTrackPopup, mobileViewPopup, mobileHelpPopup; 
//		private final JMenu mobileEditMenu = new JMenu();
//		private final JMenu mobileHelpMenu = new JMenu();

		final protected MobileButton[] mobileButtons;
		final protected MobileButton mobileFileButton, mobileVideoButton;
		final protected MobileButton mobileCoordsButton, mobileTrackButton;
		final protected MobileButton mobileViewButton, mobileMoreButton;
		final protected MobileButton mobileEditButton, mobileHelpButton;
		private TToolBar toolbar;
		private TrackerPanel panel;
		private TFrame frame;
		private int menuSizeBoost = OSPRuntime.isMobile() && OSPRuntime.isJS? 1: 0;
		
		/**
		 * A Class to handle mobile fields and layout.
		 */
		Mobile(TToolBar toolbar) {
			this.toolbar = toolbar;
			frame = toolbar.frame;
			mobileMoreButton = new MobileButton(toolbar, TMenuBar.MENU_ALL) {
				@Override
				protected JPopupMenu getPopup() {
					return doGetMorePopup();
				}
			}; 
			mobileMoreButton.alignPopup = TButton.RIGHT;
			
			// create mobile popups and buttons
			mobileFilePopup = new JPopupMenu();
			mobileVideoPopup = new JPopupMenu();
			mobileCoordsPopup = new JPopupMenu();
			mobileTrackPopup = new JPopupMenu();
			mobileViewPopup = new JPopupMenu();
			mobileEditPopup = new JPopupMenu();
			mobileHelpPopup = new JPopupMenu();
			
			mobileFileButton = new MobileButton(toolbar, TMenuBar.MENU_FILE) {
				@Override
				protected JPopupMenu getPopup() {
					panel = toolbar.panel();
					rebuildMobileFilePopup();
					FontSizer.setBoost(menuSizeBoost);
					FontSizer.setFonts(mobileFilePopup);
					FontSizer.setBoost(0);
					return mobileFilePopup;
				}
			};
			
			mobileVideoButton = new MobileButton(toolbar, TMenuBar.MENU_VIDEO) {
				@Override
				protected JPopupMenu getPopup() {
					panel = toolbar.panel();
					rebuildMobileVideoPopup();
					FontSizer.setBoost(menuSizeBoost);
					FontSizer.setFonts(mobileVideoPopup);
					FontSizer.setBoost(0);
					return mobileVideoPopup;
				}
			};
			
			mobileCoordsButton = new MobileButton(toolbar, TMenuBar.MENU_COORDS) {
				@Override
				protected JPopupMenu getPopup() {
					return doGetCoordsPopup();
				}
			};
			
			mobileTrackButton = new MobileButton(toolbar, TMenuBar.MENU_TRACK) {
				@Override
				protected JPopupMenu getPopup() {
					panel = toolbar.panel();
					rebuildMobileTrackPopup();
					FontSizer.setBoost(menuSizeBoost);
					FontSizer.setFonts(mobileTrackPopup);
					FontSizer.setBoost(0);
					return mobileTrackPopup;
				}
			};

			mobileViewButton = new MobileButton(toolbar, TMenuBar.MENU_VIEW) {
				@Override
				protected JPopupMenu getPopup() {
					return doGetMobileViewPopup();
				}
			};
			
			if (OSPRuntime.isJS) {
				mobileViewButton.addActionListener(e -> {
					if (mobileViewPopup.isVisible()) {
						mobileViewPopup.setVisible(false);
					} else if (toolbar.frame.currentMenuBar != null) {
						mobileViewButton.popup = null;
						mobileViewButton.showPopup(null);
					}
				});
			}
			
			mobileEditButton = new MobileButton(toolbar, TMenuBar.MENU_EDIT) {
				@Override
				protected JPopupMenu getPopup() {
					panel = toolbar.panel();
					rebuildMobileEditPopup();
					FontSizer.setBoost(menuSizeBoost);
					FontSizer.setFonts(mobileEditPopup);
					FontSizer.setBoost(0);
					return mobileEditPopup;
				}
			}; //$NON-NLS-1$
			
			mobileHelpButton = new MobileButton(toolbar, TMenuBar.MENU_HELP) {
				@Override
				protected JPopupMenu getPopup() {
					panel = toolbar.panel();
					rebuildMobileHelpPopup();
					FontSizer.setBoost(menuSizeBoost);
					FontSizer.setFonts(mobileHelpPopup);
					FontSizer.setBoost(0);
					return mobileHelpPopup;
				}
			}; //$NON-NLS-1$
			
			mobileButtons = new MobileButton[] {mobileFileButton, mobileEditButton, mobileVideoButton, 
					mobileTrackButton, mobileCoordsButton, mobileViewButton, mobileHelpButton};

			double boost = 1.5;
			mobileCoordsIcon.setSizeBoost(boost);
			mobileFolderIcon.setSizeBoost(boost);
			mobileEditIcon.setSizeBoost(boost);
			mobileHelpIcon.setSizeBoost(boost);
			mobileTrackIcon.setSizeBoost(boost);
			mobileVideoIcon.setSizeBoost(boost);
			mobileViewIcon.setSizeBoost(boost);
			mobileMoreIcon.setSizeBoost(boost);

		}

		protected JPopupMenu doGetMobileViewPopup() {
			toolbar.refreshZoomPopup(toolbar.zoomMenu.getPopupMenu());
			panel = toolbar.panel();
			rebuildMobileViewPopup();
			FontSizer.setBoost(menuSizeBoost);
			FontSizer.setFonts(mobileViewPopup);
			FontSizer.setBoost(0);
			return mobileViewPopup;
		}

		protected JPopupMenu doGetCoordsPopup() {
			toolbar.axesCheckbox.setSelected(toolbar.axesButton.isSelected());
			toolbar.refreshCalibrationPopup(toolbar.calibrationMenu.getPopupMenu());
			if (toolbar.frame.currentMenuBar != null) {
				toolbar.frame.currentMenuBar.refreshCoordsMenu(true);
			}
			panel = toolbar.panel();
			rebuildMobileCoordsPopup();
			FontSizer.setBoost(menuSizeBoost);
			FontSizer.setFonts(mobileCoordsPopup);
			FontSizer.setBoost(0);
			return mobileCoordsPopup;
		}

		protected JPopupMenu doGetMorePopup() {
			toolbar.refreshOverflowComponents();
			FontSizer.setBoost(menuSizeBoost);
			FontSizer.setFonts(toolbar.overflowPopup);
			FontSizer.setBoost(0);
			return toolbar.overflowPopup;
		}

		private void rebuildForMobile() {	
			int small = OSPRuntime.getSmallScreenThreshold();
			boolean noButtonText = toolbar.frame.getSize().width < small || isTooShortFor(mobileHelpButton);
			// add and populate mobile buttons
			mobileFileButton.setIcon(noButtonIcons? null: mobileFolderIcon);
			mobileVideoButton.setIcon(noButtonIcons? null: mobileVideoIcon);
			mobileCoordsButton.setIcon(noButtonIcons? null: mobileCoordsIcon);
			mobileTrackButton.setIcon(noButtonIcons? null: mobileTrackIcon);
			mobileViewButton.setIcon(noButtonIcons? null: mobileViewIcon);
			mobileEditButton.setIcon(noButtonIcons? null: mobileEditIcon);
			mobileHelpButton.setIcon(noButtonIcons? null: mobileHelpIcon);
			mobileMoreButton.setIcon(noButtonIcons? null: mobileMoreIcon);

			mobileFileButton.setText(noButtonText? null: TrackerRes.getString("TMenuBar.Menu.File"));
			mobileVideoButton.setText(noButtonText? null: TrackerRes.getString("TMenuBar.Menu.Video"));
			mobileCoordsButton.setText(noButtonText? null: TrackerRes.getString("TToolBar.Button.Coords.Text"));
			mobileTrackButton.setText(noButtonText? null: TrackerRes.getString("TMenuBar.Menu.Tracks"));
			mobileViewButton.setText(noButtonText? null: TrackerRes.getString("TMenuBar.Menu.Window"));
			mobileEditButton.setText(noButtonText? null: TrackerRes.getString("TMenuBar.Menu.Edit"));
			mobileHelpButton.setText(noButtonText? null: TrackerRes.getString("TMenuBar.Menu.Help"));
			mobileMoreButton.setText(noButtonText? null: TrackerRes.getString("TToolBar.Button.More.Text"));

			mobileFileButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.File.Tooltip"));
			mobileVideoButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.Video.Tooltip"));
			mobileCoordsButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.Coords.Tooltip"));
			mobileTrackButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.Track.Tooltip"));
			mobileViewButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.View.Tooltip"));
			mobileEditButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.Edit.Tooltip"));
			mobileHelpButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.Help.Tooltip"));
			mobileMoreButton.setToolTipText(TrackerRes.getString("TToolBar.MobileButton.More.Tooltip"));

			
			mobileFileButton.alignPopup = noButtonText? TButton.CENTER: TButton.LEFT;
			mobileEditButton.alignPopup = noButtonText? TButton.CENTER: TButton.LEFT;
			mobileVideoButton.alignPopup = noButtonText? TButton.CENTER: TButton.LEFT;
			mobileTrackButton.alignPopup = noButtonText? TButton.CENTER: TButton.LEFT;
			mobileCoordsButton.alignPopup = noButtonText? TButton.CENTER: TButton.RIGHT;
			mobileViewButton.alignPopup = noButtonText? TButton.CENTER: TButton.RIGHT;
			mobileHelpButton.alignPopup = noButtonText? TButton.CENTER: TButton.RIGHT;
			mobileMoreButton.alignPopup = noButtonText? TButton.CENTER: TButton.RIGHT;

			panel = toolbar.panel();
			rebuildMobileFilePopup();
			rebuildMobileVideoPopup();
			rebuildMobileCoordsPopup();
			rebuildMobileTrackPopup();
			rebuildMobileViewPopup();
			rebuildMobileEditPopup();
			rebuildMobileHelpPopup();			
			
			toolbar.removeAll();
			toolbar.add(Box.createHorizontalGlue());
			int count = rebuildMobileOverflowPopup();
			for (int i = 0; i < count; i++) {
				toolbar.add(mobileButtons[i]);
			}
			if (count < mobileButtons.length)
				toolbar.add(mobileMoreButton);
			toolbar.add(Box.createHorizontalGlue());
		
			if (TFrame.isLayoutAdaptive && !OSPRuntime.isSmallScreen(toolbar.frame)) {
				toolbar.add(toolbar.maximizeButton);
			}
			
			FontSizer.setFonts(mobileButtons);
			TFrame.repaintT(toolbar);
		}

		private void rebuildMobileFilePopup() {
			mobileFilePopup.removeAll();
			if (frame.currentMenuBar == null) 
				return;			
			frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_VIEW, true);
			frame.currentMenuBar.refreshViewMenu(true);
			mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_newTabItem"));
			mobileFilePopup.addSeparator();
			if (panel.isEnabled("file.open")) { //$NON-NLS-1$
				toolbar.add(toolbar.openButton, mobileFilePopup);
				toolbar.refreshOpenPopup(toolbar.openMenu.getPopupMenu());
				// move items from openMenu to filePopup
				mobileFilePopup.add(toolbar.openMenu.getPopupMenu().getComponent(0));
				mobileFilePopup.add(toolbar.openMenu.getPopupMenu().getComponent(0));
				mobileFilePopup.remove(toolbar.openMenu);

				/** @j2sIgnore */
				{
					JMenu file_openRecentMenu = (JMenu)frame.currentMenuBar.getMenuItem("file_openRecentMenu");
					frame.refreshOpenRecentMenu(file_openRecentMenu);
					mobileFilePopup.add(file_openRecentMenu);
				}
			}
			mobileFilePopup.addSeparator();
			mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_closeItem"));
			mobileFilePopup.addSeparator();
			if (panel.isEnabled("file.save")) { //$NON-NLS-1$
				toolbar.add(toolbar.saveButton, mobileFilePopup);
				toolbar.refreshSavePopup(toolbar.saveMenu.getPopupMenu());
				// move items from saveMenu to filePopup
				mobileFilePopup.add(toolbar.saveMenu.getPopupMenu().getComponent(0));
				mobileFilePopup.add(toolbar.saveMenu.getPopupMenu().getComponent(0));
				mobileFilePopup.remove(toolbar.saveMenu);
				mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_saveTabAsItem"));
			}								
			mobileFilePopup.addSeparator();
			mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_importMenu"));
			mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_exportMenu"));
			mobileFilePopup.addSeparator();
			mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_printFrameItem"));
			mobileFilePopup.addSeparator();
			mobileFilePopup.add(frame.currentMenuBar.getMenuItem("file_propertiesItem"));
		}
		
		private void rebuildMobileVideoPopup() {
			mobileVideoPopup.removeAll();
			if (frame.currentMenuBar == null) {
				return;
			}
			frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_VIDEO, true);
			frame.currentMenuBar.refreshVideoMenu(true);

			boolean importEnabled = panel.isEnabled("video.import") //$NON-NLS-1$
					|| panel.isEnabled("video.open"); //$NON-NLS-1$
			if (importEnabled) {
				JMenuItem item = frame.currentMenuBar.getMenuItem("video_openVideoItem");
				item.setIcon(Tracker.getResourceIcon("open.gif", true)); //$NON-NLS-1$
				mobileVideoPopup.add(item);
				mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_captureItem"));
			}
			if (panel.getVideo() != null)
				mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_closeVideoItem"));
				
			mobileVideoPopup.addSeparator();
			if (panel.isEnabled("button.clipSettings")) {//$NON-NLS-1$
//				add(clipSettingsButton, videoPopup);
				mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_clipSettingsItem"));
				if (frame.currentMenuBar != null) {
					mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_goToItem"));
				}
			}
			
			if (panel.getVideo() != null) {
				mobileVideoPopup.addSeparator();
				mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_videoVisibleItem"));
				
				if (panel.isEnabled("video.filters")) { //$NON-NLS-1$
					mobileVideoPopup.addSeparator();
					frame.currentMenuBar.refreshVideoMenu(true);
					mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_filtersMenu"));
				}
				
				mobileVideoPopup.addSeparator();
				mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("video_aboutVideoItem"));
				
				mobileVideoPopup.addSeparator();
				mobileVideoPopup.add(frame.currentMenuBar.getMenuItem("file_saveVideoAsItem"));			
			}	
			if (!OSPRuntime.isJS) {
				JMenuItem item = frame.currentMenuBar.getMenuItem("video_pasteImageItem");
				if (item != null && item.isEnabled()) {
					mobileVideoPopup.addSeparator();
					mobileVideoPopup.add(item);								
				}
			}
			FontSizer.setFonts(mobileVideoPopup);
		}
		
		private void rebuildMobileCoordsPopup() {
			mobileCoordsPopup.removeAll();
			if (frame.currentMenuBar == null) 
				return;
			
			if (panel.isEnabled("button.axes")) {//$NON-NLS-1$
				toolbar.add(toolbar.axesButton, mobileCoordsPopup);
				mobileCoordsPopup.addSeparator();
			}
			if (panel.isEnabled("calibration.stick") //$NON-NLS-1$
					|| panel.isEnabled("calibration.tape") //$NON-NLS-1$
					|| panel.isEnabled("calibration.points") //$NON-NLS-1$
					|| panel.isEnabled("calibration.offsetOrigin")) { //$NON-NLS-1$
				toolbar.add(toolbar.calibrationButton, mobileCoordsPopup);
			}
			mobileCoordsPopup.addSeparator();
			mobileCoordsPopup.add(frame.currentMenuBar.getMenuItem("coords_fixedOriginItem"));
			mobileCoordsPopup.add(frame.currentMenuBar.getMenuItem("coords_fixedAngleItem"));
			mobileCoordsPopup.add(frame.currentMenuBar.getMenuItem("coords_fixedScaleItem"));
			mobileCoordsPopup.addSeparator();
			mobileCoordsPopup.add(frame.currentMenuBar.getMenuItem("coords_refFrameMenu"));
			mobileCoordsPopup.addSeparator();
			mobileCoordsPopup.add(frame.currentMenuBar.getMenuItem("coords_showUnitDialogItem"));
			mobileCoordsPopup.addSeparator();
			mobileCoordsPopup.add(frame.currentMenuBar.getMenuItem("coords_lockedCoordsItem"));
		}
		
		
		private void rebuildMobileTrackPopup() {
			mobileTrackPopup.removeAll();
			if (frame.currentMenuBar == null) 
				return;
			
			boolean measuringToolsEnabled = false;
			boolean eyeEnabled = false;
			String[] fullconfig = Tracker.getFullConfig().toArray(new String[0]);
			
			for (int i = 0; i < fullconfig.length; i++) {
				if (fullconfig[i].startsWith("new.") && !fullconfig[i].endsWith("clone")) {
					if (panel.isEnabled(fullconfig[i])) {
						if (fullconfig[i].endsWith("tapeMeasure")
								|| fullconfig[i].endsWith("protractor")
								|| fullconfig[i].endsWith("circleFitter"))
							measuringToolsEnabled = true;
					}
				}
				else if (fullconfig[i].startsWith("button.")
						&& !fullconfig[i].endsWith("clipSettings")
						&& !fullconfig[i].endsWith("axes")
						&& !fullconfig[i].endsWith("drawing")) {
					if (panel.isEnabled(fullconfig[i])) {
						eyeEnabled = true;
					}
				}
			}

			if (panel.isCreateTracksEnabled()) {
				JMenu newTrackMenu = new JMenu(TrackerRes.getString("TMenuBar.MenuItem.NewTrack"));
				TMenuBar.refreshPopup(panel, TMenuBar.POPUPMENU_MOBILE_TRACKS, newTrackMenu.getPopupMenu());
				FontSizer.setFont(newTrackMenu);
				mobileTrackPopup.add(newTrackMenu);
				mobileTrackPopup.addSeparator();
				if (OSPRuntime.isMobile() && OSPRuntime.isJS) {
					mobileTrackPopup.add(frame.currentMenuBar.getMenuItem("track_crosshairItem"));
				}
//				add(trackControlButton, mobileTrackPopup);
//				trackControlCheckbox.setSelected(trackControlButton.isSelected());
			}

			if (panel.isEnabled("track.autotrack")) { //$NON-NLS-1$
				toolbar.add(toolbar.autotrackerButton, mobileTrackPopup);
				toolbar.autotrackerCheckbox.setSelected(toolbar.autotrackerButton.isSelected());
			}
			else {
				// if not enabled, close autotracker if visible
				AutoTracker autoTracker = panel.getAutoTracker(false);
				if (autoTracker != null)
					autoTracker.getWizard().setVisible(false);
			}
			mobileTrackPopup.addSeparator();
			
			if (measuringToolsEnabled) {
				toolbar.add(toolbar.measureButton, mobileTrackPopup);
				toolbar.refreshMeasurePopup(toolbar.measureMenu.getPopupMenu());
			}	
			if (toolbar.useEyeButton) {
				if (eyeEnabled) {
					toolbar.add(toolbar.eyeButton, mobileTrackPopup);
					toolbar.refreshEyePopup(toolbar.eyeMenu.getPopupMenu());
				}
			}
			
			JMenu selectMenu = new JMenu(TrackerRes.getString("TToolBar.Menu.Select.Text"));
			TTrackBar trackbar = frame.getTrackBar(panel.getID(), true);
			trackbar.getSelectTrackPopup(selectMenu.getPopupMenu());
			mobileTrackPopup.addSeparator();
			mobileTrackPopup.add(selectMenu);
			FontSizer.setFonts(mobileTrackPopup);
		}
		
		private void rebuildMobileViewPopup() {
			mobileViewPopup.removeAll();
			if (frame.currentMenuBar == null) 
				return;
			
			frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_VIEW, true);
			frame.currentMenuBar.refreshViewMenu(true);
			JMenuItem item = toolbar.add(toolbar.zoomButton, mobileViewPopup);
			String text = item.getText();
			double zoom = panel.getMagnification() * 100;
			item.setText(text + " (" + zoomFormat.format(zoom) + "%)");
			mobileViewPopup.addSeparator();
			mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_singleViewMenu"));
			mobileViewPopup.addSeparator();


			boolean small = OSPRuntime.isSmallScreen(frame);
			if (!small) {
				if (panel.getMaximizedView() != TView.VIEW_UNSET) {
						mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_restoreItem"));
				} else {
					mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_rightPaneItem"));
					mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_bottomPaneItem"));
				}
				mobileViewPopup.addSeparator();
				mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_mobileLayoutItem"));
				mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_compactItem"));
				mobileViewPopup.addSeparator();
			}
			
			if (panel.isEnabled("data.builder") //$NON-NLS-1$
					|| panel.isEnabled("data.tool")) { //$NON-NLS-1$
				if (panel.isEnabled("data.builder")) //$NON-NLS-1$
					mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_dataBuilderItem"));
				if (panel.isEnabled("data.tool")) //$NON-NLS-1$					
					mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_dataToolItem"));
			}
			mobileViewPopup.addSeparator();
			mobileViewPopup.add(frame.currentMenuBar.getMenuItem("view_TabsMenu"));
		}
		
		private void rebuildMobileEditPopup() {
			if (frame.currentMenuBar != null) {
				mobileEditPopup.removeAll();
				TToolBar t = toolbar;
				if (panel.isEnabled("button.drawing")) { //$NON-NLS-1$
					t.drawingButton.drawingVisibleCheckbox.setText(TrackerRes.getString("TTrack.MenuItem.Visible"));				
					t.add(t.drawingButton, mobileEditPopup);
					PencilDrawer drawer = PencilDrawer.getDrawer(panel);
					t.drawingButton.drawingVisibleCheckbox.setSelected(drawer.areDrawingsVisible());
					t.drawingButton.drawingVisibleCheckbox.setEnabled(
							PencilDrawer.hasDrawings(panel) && !PencilDrawer.isDrawing(panel));
					t.drawingControlCheckbox.setText(TrackerRes.getString("TToolBar.Checkbox.DrawingControl"));				
					t.drawingControlCheckbox.setSelected(t.drawingButton.isSelected());
					t.drawingMenu.removeAll();
					if (PencilDrawer.hasDrawings(panel))
						t.drawingMenu.add(t.drawingButton.drawingVisibleCheckbox);
					t.drawingMenu.add(t.drawingControlCheckbox);
				}				
				t.add(t.notesButton, mobileEditPopup);			
				t.notesCheckbox.setSelected(t.notesButton.isSelected());
				mobileEditPopup.addSeparator();
				t.add(t.refreshButton, mobileEditPopup);				
				t.refreshRefreshPopup(t.refreshMenu.getPopupMenu());
				Component comp = t.refreshMenu.getMenuComponent(0);
				((JMenuItem)comp).setText(TrackerRes.getString("TToolBar.MenuItem.RefreshNow"));

				frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_EDIT, true);
				frame.currentMenuBar.refreshEditMenu(true);
				
				mobileEditPopup.addSeparator();
				JMenu menu = (JMenu)frame.currentMenuBar.getMenuItem("editMenu");
				for (Component item : menu.getMenuComponents()) {
					mobileEditPopup.add(item);
				}
				FontSizer.setFonts(mobileEditPopup, FontSizer.getLevel());
			}
		}
		
		
		private void rebuildMobileHelpPopup() {
			if (frame.currentMenuBar != null) {
				mobileHelpPopup.removeAll();
				frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_HELP, true);
				frame.currentMenuBar.refreshHelpMenu(true);			
				JMenu menu = (JMenu)frame.currentMenuBar.getMenuItem("helpMenu");
				for (Component item : menu.getMenuComponents()) {
					mobileHelpPopup.add(item);
				}
			}
		}

			
		/**
		 * Reuse the actions without moving a top-level JMenu into a popup. SwingJS
		 * gives top-level menus and submenus different DOM structures; changing that
		 * role during a layout switch can leave the menu UI without an outer node.
		 */
		@SuppressWarnings("unused")
		private void populateMobileMenu(JMenu source, JMenu target) {
			target.removeAll();
			target.setText(source.getText());
			target.setEnabled(source.isEnabled());
			for (Component item : source.getMenuComponents()) {
				target.add(item);
			}
		}

		private int rebuildMobileOverflowPopup() {
			int buttonCount = mobileButtons.length;
//			if (frame.currentMenuBar != null) {
//				overflowPopup.removeAll();
//				buttonCount = isTooShortFor(mobileHelpButton)? buttonCount-2: buttonCount;
//				if (buttonCount<mobileButtons.length-1) {
//					frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_EDIT, true);
//					frame.currentMenuBar.refreshEditMenu(true);
//					populateMobileMenu((JMenu) frame.currentMenuBar.getMenuItem("editMenu"), mobileEditMenu);
//					overflowPopup.add(mobileEditMenu);
//					if (buttonCount<mobileButtons.length)
//						overflowPopup.addSeparator();
//				}
//				if (buttonCount<mobileButtons.length) {
//					frame.currentMenuBar.setMenuTainted(TMenuBar.MENU_HELP, true);
//					frame.currentMenuBar.refreshHelpMenu(true);
//					populateMobileMenu((JMenu) frame.currentMenuBar.getMenuItem("helpMenu"), mobileHelpMenu);
//					overflowPopup.add(mobileHelpMenu);
//				}
//				
//				FontSizer.setFonts(overflowPopup, FontSizer.getLevel());
//			}
			return buttonCount;
		}
			
		/**
		 * Determines if this toolbar is too short to display the specified MobileButton
		 * 
		 * @param button the button
		 * @return true if too short
		 */
		private boolean isTooShortFor(MobileButton button) {
			int totalRequiredSize = 0;
			for (int i = 0; i < mobileButtons.length; i++) {
				MobileButton next = mobileButtons[i];
				if (next == button)
					break;
				Dimension prefSize = next.getPreferredSize();
				totalRequiredSize += prefSize.width;
			}
			Insets insets = toolbar.getInsets();
			totalRequiredSize += insets.left + insets.right;
			return toolbar.getWidth() < totalRequiredSize;
		}
		
	}

	public void doCalibrationOffsetAction(TrackerPanel panel) {
		OffsetOrigin track = new OffsetOrigin();
		// assign a default name
		String name = TrackerRes.getString("OffsetOrigin.New.Name"); //$NON-NLS-1$
		track.setName(panel.getNextName(name, " "));
		panel.addTrack(track);
		calibrationButton.setSelected(true);
		// show all tools in visibleTools list
		for (TTrack next : panel().visibleCalibrationTools) {
			showCalibrationTool(next);
		}
		panel.setSelectedTrack(track);
		panel.getAxes().setVisible(true);
	}
	
	public void doCalibrationPointsAction(TrackerPanel panel) {
		Calibration track = new Calibration();
		// assign a default name
		String name = TrackerRes.getString("Calibration.New.Name"); //$NON-NLS-1$
		track.setName(panel.getNextName(name, " "));

		panel.addTrack(track);
		calibrationButton.setSelected(true);
		// show all tools in visibleTools list
		for (TTrack next : panel.visibleCalibrationTools) {
			showCalibrationTool(next);
		}
		panel.setSelectedTrack(track);
		panel.getAxes().setVisible(true);
	}

	public void doCalibrationStickAction(TrackerPanel panel) {		
		TapeMeasure track = new TapeMeasure();
		track.setColor(Color.BLUE);
		track.setStickMode(true);
		double scale = panel.getCoords().getScaleX(0);
		boolean uncalibrated = panel.calibrationTools.isEmpty();
		track.setCalibrator(scale == 1.0 && uncalibrated ? 1.0 : null);
		// assign a default name
		String name = TrackerRes.getString("CalibrationStick.New.Name"); //$NON-NLS-1$
		track.setName(panel.getNextName(name, " "));
		panel.addTrack(track);
		calibrationButton.setSelected(true);

		// show all tools in visibleTools list
		for (TTrack next : panel.visibleCalibrationTools) {
			showCalibrationTool(next);
		}

		// mark immediately if preferred
		if (Tracker.centerCalibrationStick) {
			// place at center of viewport
			MainTView mainView = frame.getMainView(panel);
			Rectangle rect = mainView.scrollPane.getViewport().getViewRect();
			int xpix = rect.x + rect.width / 2;
			int ypix = rect.y + rect.height / 2;
			double x = panel.pixToX(xpix);
			double y = panel.pixToY(ypix);
			track.createStep(0, x - 100, y - 20, x + 100, y - 20); // length 200 image units
		}

		panel.setSelectedTrack(track);
	}

	/**
	 * Shows a calibration tool.
	 *
	 * @param track a calibration tool
	 */
	private void showCalibrationTool(TTrack track) {
		track.erase();
		track.setVisible(true);
		panel().setSelectedTrack(track);
	}

	/**
	 * Hides a calibration tool.
	 *
	 * @param track a calibration tool
	 */
	private void hideCalibrationTool(TTrack track) {
		track.setVisible(false);
		if (panel().getSelectedTrack() == track) {
			panel().setSelectedTrack(null);
		}
	}



}
