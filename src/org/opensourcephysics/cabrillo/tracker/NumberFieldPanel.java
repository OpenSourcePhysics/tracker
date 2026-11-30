package org.opensourcephysics.cabrillo.tracker;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.opensourcephysics.cabrillo.tracker.TTrack.TextLineLabel;
import org.opensourcephysics.display.OSPRuntime;
import org.opensourcephysics.media.core.NumberField;
import org.opensourcephysics.tools.FontSizer;

public class NumberFieldPanel extends JPanel {

	private GridBagConstraints gbc = new GridBagConstraints();

	private ArrayList<Object[]> rowObjects = new ArrayList<Object[]>();
	private TFrame frame;
	private Component positionComp;
	private MouseListener myMouseListener;
	private ActionListener myActionListener;
	private NumberFieldPanel referenceEditor;

	NumberFieldPanel(TrackerPanel tp, NumberFieldPanel referenceEditor) {
		super(new GridBagLayout());
		frame = tp.getTFrame();
		this.referenceEditor = referenceEditor;
		createGUI();
		super.setVisible(false);
	}

	public void createGUI() {
		gbc.fill = GridBagConstraints.BOTH;
		gbc.ipady = 8; // vertical cell padding
		gbc.ipadx = 8; // horizontal cell padding
		setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
		setBackground(new Color(245, 245, 245));
		myMouseListener = new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (OSPRuntime.isPopupTrigger(e)) {
					if (e.getSource() instanceof NumberField) {
						NumberField field = (NumberField) e.getSource();
						if (field instanceof TTrack.hasTrack) {
							TTrack.hasTrack tnf = (TTrack.hasTrack) field;
							TTrack track = tnf.getTrack();
							track.showFormatPopup(field, null, null);
						}
					}
				}
			}
		};
		myActionListener = e -> {
			javax.swing.SwingUtilities.invokeLater(() -> {
				refreshFloatingBounds();
			});
		};
		frame.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				if (isVisible())
					refreshFloatingBounds();
			}
		});
	}

	@Override
	public void setVisible(boolean vis) {
		super.setVisible(vis);
		JLayeredPane lp = frame.getLayeredPane();
		if (vis && getParent() == null) {
			lp.add(this, JLayeredPane.PALETTE_LAYER);
			refreshFloatingBounds();
		} else if (vis) {
			refreshFloatingBounds();
		} else {
			lp.remove(this);
		}
	}

	public void addRow(JComponent label, JComponent comp) {
		if (label instanceof JLabel) {
			String text = ((JLabel) label).getText();
			label = new TextLineLabel(text);
		}
		if (label instanceof TextLineLabel) {
			if (comp instanceof JCheckBox) {
				((JCheckBox) comp).setText(null);
			}
			if (comp instanceof JComboBox) {
				((JComboBox<?>) comp).setBorder(BorderFactory.createEmptyBorder());
			}
			comp.addMouseListener(myMouseListener);
			if (comp instanceof NumberField) {
				((NumberField) comp).addActionListener(myActionListener);
			}
			int n = rowObjects.size();
			rowObjects.add(new Object[] { label, comp });
			addToGrid(n, label, comp);
		}
	}

	@Override
	public String toString() {
		String s = "";
		for (Object[] row : rowObjects) {
			s += "" + row[0];
		}
		return "[NFP " + s + "]";

	}

	protected void clear() {
		for (int row = 0; row < rowObjects.size(); row++) {
			Component comp = (Component) rowObjects.get(row)[1];
			comp.removeMouseListener(myMouseListener);
			if (comp instanceof NumberField) {
				((NumberField) comp).removeActionListener(myActionListener);
			}
		}
		rowObjects.clear();
		setPositionComponent(null);
		removeAll();
	}

	public void setPositionComponent(Component c) {
		positionComp = c;
	}

	public void refreshFloatingBounds() {
		// the parent is the JLayeredPane
		
		Component layeredPane = getParent();
		if (positionComp == null || !positionComp.isShowing() || layeredPane == null) {
			return;
		}
		FontSizer.setFonts(this);
		// remove any text on checkboxes
		for (int row = 0; row < rowObjects.size(); row++) {
			Object next = rowObjects.get(row)[1];
			if (next instanceof JCheckBox) {
				((JCheckBox) next).setText(null);
			}
		}

		// find bottom left corner of positionComp relative to the layeredPane
		Point p = new Point(0, positionComp.getParent().getHeight());
		Point pt = SwingUtilities.convertPoint(positionComp, p, layeredPane);
		Dimension dim = getPreferredSize();

		// make sure second panel stays to the right of first
		if (referenceEditor != null) {
			Rectangle rect = referenceEditor.getBounds();
			pt.x = Math.max(pt.x, rect.x + rect.width);
		}

		// set the location boundaries
		setBounds(pt.x, pt.y - 10, dim.width, dim.height);
		revalidate();
		repaint(); // required, or Java may reuse buffered image in painting
	}

	public Component getPositionComponent() {
		return positionComp;
	}

	public int getRowCount() {
		return rowObjects.size();
	}

	public void addToGrid(int row, JComponent label, JComponent comp) {
		// add label
		gbc.gridy = row;
		gbc.gridx = 0;
		gbc.weightx = 0; // column 0 stays fixed
		gbc.weighty = 1;
		add(label, gbc);

		// add component
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.BOTH;
		gbc.weightx = 1;
		add(comp, gbc);
	}

}
