//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.graphing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.AbstractCellEditor;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumnModel;
import pl.edu.icm.jscic.DataContainer;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class ComponentDisplayController extends javax.swing.JPanel {

    class ComponentTableModel extends DefaultTableModel
    {

        private static final long serialVersionUID = -5065823568201214687L;
        protected int columns = 6;
        protected int selectedRow = -1;
        protected int selectedColumn = -1;

        public ComponentTableModel()
        {
            super(new String[]{
                "component", " ", "min", "avg", "max", "<html>\u03c3</html>"
            }, 0);
        }

        @Override
        public Class getColumnClass(int c)
        {
            switch (c) {
                case 0:
                    return String.class;
                case 1:
                    return Color.class;
                default:
                    return String.class;
            }
        }

        @Override
        public boolean isCellEditable(int row, int col)
        {
            return col == 1;
        }
    }

    class ColorIcon implements Icon
    {
        int w;
        int h;
        Color color;

        public ColorIcon(int w, int h, Color color)
        {
            this.w = w;
            this.h = h;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y)
        {
            g.setColor(color);
            g.fillRect(x, y, w, h);
        }

        @Override
        public int getIconWidth()
        {
            return w;
        }

        @Override
        public int getIconHeight()
        {
            return h;
        }
    }

    class ColorRenderer extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(CENTER);
            setVerticalAlignment(CENTER);
            setText(null);
            Color col = (Color) value;
            setIcon(new ColorIcon(table.getColumnModel().getColumn(column).getWidth() - 6, table.getRowHeight(row) - 6, col));
            setToolTipText("RGB value: " + col.getRed() + ", " + col.getGreen() + ", " + col.getBlue());
            return this;
        }
    }

    class ComponentRenderer extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(LEFT);
            setVerticalAlignment(CENTER);
            setForeground((Color) (table.getValueAt(row, 1)));
            setBackground(params.getBgrColor());
            setText(value.toString());
            return this;
        }
    }

    class ColorEditor
            extends AbstractCellEditor
            implements TableCellEditor,
            ActionListener
    {
        private static final long serialVersionUID = 1L;
        private int r = -1;
        Color currentColor;
        JButton button;
        JColorChooser colorChooser;
        JDialog dialog;
        protected static final String EDIT = "edit";

        public ColorEditor()
        {
            button = new JButton();
            button.setActionCommand(EDIT);
            button.addActionListener(this);
            button.setBorderPainted(false);

            //Set up the dialog that the button brings up.
            colorChooser = new JColorChooser();
            dialog = JColorChooser.createDialog(button, "Pick a Color", true,
                    colorChooser, this, null);
            dialog.getOwner().setIconImage(new ImageIcon(getClass().getResource(VisNow.getIconPath())).getImage());
        }

        /**
         * Handles events from the editor button and from the dialog's OK
         * button.
         */
        public void actionPerformed(ActionEvent e)
        {
            if (EDIT.equals(e.getActionCommand())) {
                //The user has clicked the cell, so
                //bring up the dialog.
                button.setBackground(currentColor);
                colorChooser.setColor(currentColor);
                dialog.setVisible(true);
                fireEditingStopped();
            } else //User pressed dialog's "OK" button.

                currentColor = colorChooser.getColor();
        }

        //Implement the one CellEditor method that AbstractCellEditor doesn't.
        @Override
        public Object getCellEditorValue()
        {
            return currentColor;
        }

        //Implement the one method defined by TableCellEditor.
        @Override
        public Component getTableCellEditorComponent(JTable table,
                Object value,
                boolean isSelected,
                int row,
                int column)
        {
            r = row;
            currentColor = (Color) value;
            return button;
        }
    }
    
    protected ComponentTableModel componentTableModel = new ComponentTableModel();
    protected DataContainer inField = null;
    protected GraphParams params = null;
    protected int[] indices = null;
    protected Color[] defaultColors = new Color[]{
        new Color(1.f, .5f, .5f), new Color(1.f, 1.f, .5f), new Color(.5f, 1.f, .5f),
        new Color(.5f, 1.f, 1.f), new Color(.5f, .5f, 1.f), new Color(1.f, .5f, 1.f),
        new Color(.8f, .8f, .8f)};
    protected String[] selectedComponents = new String[] {};
    protected DisplayedData[] data;
    protected boolean active = true;
    /**
     * Creates new form componentDisplayController
     */
    public ComponentDisplayController() {
        initComponents();
        setTableLAF();     
        componentTable.setRowSelectionAllowed(true);
        componentTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        componentTableModel.addTableModelListener(new TableModelListener()
        {
            @Override
            public void tableChanged(TableModelEvent e)
            {
                fire();
            }
        });
        componentTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent lse) {
                if (!lse.getValueIsAdjusting()) 
                    fire();
            }
        });
    }

    private void setTableLAF()
    {
        componentTable.setFont(new java.awt.Font("Dialog", 0, 10));
        componentTable.setAutoscrolls(false);
        componentTable.setGridColor(new java.awt.Color(200, 200, 200));
        TableColumnModel colModel = componentTable.getColumnModel();
        colModel.getColumn(0).setCellRenderer(new ComponentRenderer());
        colModel.getColumn(0).setPreferredWidth(100);
        colModel.getColumn(1).setPreferredWidth(10);
        colModel.getColumn(1).setCellRenderer(new ColorRenderer());
        colModel.getColumn(1).setCellEditor(new ColorEditor());
        colModel.getColumn(1).setPreferredWidth(10);
        colModel.getColumn(2).setPreferredWidth(35);
        colModel.getColumn(3).setPreferredWidth(35);
        colModel.getColumn(4).setPreferredWidth(35);
        colModel.getColumn(5).setPreferredWidth(35);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        componentTable = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jScrollPane1.setMinimumSize(new java.awt.Dimension(180, 100));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(220, 150));

        componentTable.setModel(componentTableModel);
        jScrollPane1.setViewportView(componentTable);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private float cnvToPhysVal(DataArray da, float v)
    {
        double r = (v - da.getPreferredMinValue()) / (da.getPreferredMaxValue() - da.getPreferredMinValue());
        return (float) (da.getPreferredPhysMinValue() + r * (da.getPreferredPhysMaxValue() - da.getPreferredPhysMinValue()));
    }

    public void setInField(DataContainer inField)
    {
        if (inField == null)
            return;
        if (this.inField != null
                && this.inField.isCompatibleWith(inField)) {
            this.inField = inField;
            return;
        }
        active =false;
        if (params != null)
            params.setActive(false);
        this.inField = inField;
        ArrayList<DataArray> inData = inField.getComponents();
        indices = new int[inData.size()];
        componentTableModel.setRowCount(0);
        int n = 0;
        boolean initSel = false;
        for (int i = 0; i < inData.size(); i++) {
            DataArray dta = inData.get(i);
            if (!dta.isNumeric())
                continue;
            indices[n] = i;
            for (String selectedComponent : selectedComponents)
                if (dta.getName().equalsIgnoreCase(selectedComponent))
                    initSel = true;
            componentTableModel.addRow(new Object[]{dta.getName(), initSel, defaultColors[n % defaultColors.length],
                String.format("%5.1f", dta.getPreferredPhysMinValue()),
                String.format("%5.1f", cnvToPhysVal(dta, (float)dta.getMeanValue())),
                String.format("%5.1f", dta.getPreferredPhysMaxValue()),
                String.format("%5.1f", cnvToPhysVal(dta, (float)dta.getMeanSquaredValue()))});
            n += 1;
        }
        if (n > 0 && !initSel) {
            componentTableModel.setRowCount(0);  
            n = 0;
            for (int i = 0; i < inData.size(); i++) {
                DataArray dta = inData.get(i);
                if (!dta.isNumeric())
                    continue;
                componentTableModel.addRow(new Object[]{dta.getName(), defaultColors[n % defaultColors.length],
                    String.format("%5.1f", dta.getPreferredPhysMinValue()),
                    String.format("%5.1f", cnvToPhysVal(dta, (float)dta.getMeanValue())),
                    String.format("%5.1f", dta.getPreferredPhysMaxValue()),
                    String.format("%5.1f", cnvToPhysVal(dta, (float)dta.getMeanSquaredValue()))});
                n += 1;
            }
        }
        data = new DisplayedData[n];
        for (int i = 0; i < n; i++) {
            data[i] = new DisplayedData(indices[i], (Color)(componentTableModel.getValueAt(i, 1)));
        }
        if (selectedComponents == null || selectedComponents.length == 0 && n > 0)
            data[0].setDisplayed(true);
        if (params != null)
            params.setDisplayedData(data);
        active =true;
        if (params != null)
            params.setActive(true);
    }

    /**
     * Set the value of params
     *
     * @param params new value of params
     */
    public void setParams(GraphParams params)
    {
        this.params = params;
        params.setDisplayedData(data);
    }

    private void fire()
    {
        if (params == null || !active) 
            return;
        for (int i = 0; i < componentTable.getRowCount(); i++) {
            data[i].setColor((Color) componentTable.getValueAt(i, 1));
            data[i].setDisplayed(componentTable.isRowSelected(i));
        }
        params.updateTable();
    }

    public DisplayedData[] getDisplayedData() {
        return data;
    }
    
    
    /**
     * Utility field holding list of global ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<ChangeListener>();

    /**
     * Registers ChangeListener to receive events.
     * <p/>
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     * <p/>
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Clears ChangeListenerList.
     * <p/>
     */
    public synchronized void clearChangeListeners()
    {
        changeListenerList.clear();
    }

    /**
     * Notifies all registered listeners about the event (calls
     * <code>stateChanged()</code> on each listener in
     * <code>changeListenerList</code>).
     */
    public void fireStateChanged()
    {
        for (int i = 0; i < componentTable.getRowCount(); i++) {
            data[i].setColor((Color) componentTable.getValueAt(i, 2));
            data[i].setDisplayed((Boolean) componentTable.getValueAt(i, 1));
        }
        ChangeEvent e = new ChangeEvent(this);
        for (int i = 0; i < changeListenerList.size(); i++) {
            changeListenerList.get(i).stateChanged(e);
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable componentTable;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
