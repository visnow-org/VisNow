/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
 
package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import static javax.swing.SwingConstants.CENTER;
import static javax.swing.SwingConstants.LEFT;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import org.visnow.vn.gui.icons.IconsContainer;

/**
 *
 * @author know
 */

public class ComponentDisplayController extends javax.swing.JPanel 
{

    static class IconString
    {
        private final ImageIcon icon;
        private final String string;

        public IconString(ImageIcon icon, String string)
        {
            this.icon = icon;
            this.string = string;
        }

        public ImageIcon getIcon()
        {
            return icon;
        }

        public String getString()
        {
            return string;
        }

        @Override
        public String toString()
        {
            return string;
        }
    }
    

    public static final IconString[] STROKE_SAMPLES = {
        new IconString(new ImageIcon(IconsContainer.getCnt()), "continuous"),
        new IconString(new ImageIcon(IconsContainer.getDashed()), "dashed"),
        new IconString(new ImageIcon(IconsContainer.getDotted()), "dotted"),
        new IconString(new ImageIcon(IconsContainer.getDashDotted()), "dashdotted"),
        new IconString(new ImageIcon(IconsContainer.getDotDashDot()), "dot-dash-dot"),
        new IconString(new ImageIcon(IconsContainer.getDashDashDot()), "dash-dash-dot")};
    
    class ComponentTableModel extends DefaultTableModel
    {

        private static final long serialVersionUID = -5065823568201214687L;
        protected int columns = 2;
        protected Class[] columnClasses = {String.class, Boolean.class};
        protected int selectedRow = -1;
        protected int selectedColumn = -1;

        public ComponentTableModel()
        {
            super(new String[]{
                "component","show"
            }, 0);
        }

        @Override
        public Class getColumnClass(int c)
        {
            return columnClasses[c];
        }

        @Override
        public boolean isCellEditable(int row, int col)
        {
            return col == 1;
        }

        public void setSelectedRow(int selectedRow) {
            this.selectedRow = selectedRow;
        }
    }

    class ComponentRenderer extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                                                       boolean isSelected, boolean hasFocus, 
                                                       int row, int column)
        {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(LEFT);
            setVerticalAlignment(CENTER);
            setForeground(componentDisplayParams[row].getColor());
            setBackground(globalParams.getOpaqueBgrColor());
            setText(value.toString());
            return this;
        }
    }

    
    protected ComponentTableModel componentTableModel = new ComponentTableModel();
    protected DefaultTableModel statTableModel;
    protected GraphParams globalParams = null;
    protected int[] indices = null;
    protected ComponentDisplayParams[] componentDisplayParams;
    protected float[][] timeRanges;
    protected float[] timeRange = new  float[2];
    protected boolean active = true;
    protected ComponentDisplayParams updatedData;

    protected int clickedRow = -1;
    protected String[] selectedComponents = new String[] {};
    
    protected PresentationFrame presentationFrame; 

    /**
     * Creates new form componentDisplayController
     */
    public ComponentDisplayController() {
        initComponents();
        setTableLAF();
        presentationFrame = new PresentationFrame(updatedData, componentTable);
        Dimension dim = new Dimension(280, 280);
        presentationFrame.setSize(dim);
        presentationFrame.setPreferredSize(dim);
        componentTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        componentTable.getColumnModel().getColumn(1).setPreferredWidth(30);
        componentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        componentTable.setRowSelectionAllowed(false);
        componentTable.addMouseListener(new java.awt.event.MouseAdapter()
        {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                if (componentTable.columnAtPoint(evt.getPoint()) == 0) {
                    updatedData = componentDisplayParams[componentTable.rowAtPoint(evt.getPoint())];
                    presentationFrame.editComponent(updatedData, evt.getXOnScreen(), evt.getYOnScreen());
                }
                else
                    fire();
            }
        });
        
        selectAllButton.addActionListener(evt -> {
            for (int i = 0; i < componentTable.getRowCount(); i++) 
                componentTable.setValueAt(true, i, 1);
            fire();
        });
        
        clearAllButton.addActionListener(evt -> {
            for (int i = 0; i < componentTable.getRowCount(); i++) 
                componentTable.setValueAt(false, i, 1);
            fire();
        });
    }
    
    private void setTableLAF()
    {
        componentTable.setFont(new java.awt.Font("Dialog", 0, 16));
        componentTable.setRowHeight(20);
        componentTable.setAutoscrolls(false);
        componentTable.setGridColor(new java.awt.Color(200, 200, 200));
        TableColumnModel colModel = componentTable.getColumnModel();
        colModel.getColumn(0).setCellRenderer(new ComponentRenderer());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
        java.awt.GridBagConstraints gridBagConstraints;

        jScrollPane1 = new javax.swing.JScrollPane();
        componentTable = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        selectAllButton = new javax.swing.JButton();
        clearAllButton = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        jScrollPane1.setMinimumSize(new java.awt.Dimension(180, 100));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(220, 150));

        componentTable.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N
        componentTable.setModel(componentTableModel);
        componentTable.setToolTipText("<html>select component(s) to graph<p>click name to change display properties</html>");
        jScrollPane1.setViewportView(componentTable);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setLayout(new java.awt.GridLayout());

        selectAllButton.setText("select all");
        jPanel2.add(selectAllButton);

        clearAllButton.setText("clear all");
        jPanel2.add(clearAllButton);

        add(jPanel2, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents


    public void setDisplayParams(ComponentDisplayParams[] params)
    {
        this.componentDisplayParams = params;
        if (params == null || params.length < 1) {
            componentTableModel.setRowCount(0);
            return;
        }
            
        int nData = params.length;
        active =false;
        indices = new int[params.length];
        componentTableModel.setRowCount(0);
        for (int i = 0; i < nData; i++) {
            ComponentDisplayParams dta = params[i];
            componentTableModel.addRow(new Object[]{dta.name, i == 0});
            for (String selectedComponent : selectedComponents)
                if (dta.name.equalsIgnoreCase(selectedComponent)) 
                    componentTableModel.setValueAt(true, i, 1);
        }
        updatedData = null;
        active =true;
        fire();
    }

    /**
     * Set the value of params
     *
     * @param params new value of params
     */
    public void setParams(GraphParams params)
    {
        this.globalParams = params;
    }

    private void fire()
    {
        if (globalParams == null || !active)
            return;
        for (int i = 0; i < componentTable.getRowCount(); i++) 
            componentDisplayParams[i].setDisplayed((Boolean)componentTable.getValueAt(i, 1));
        fireStateChanged();
    }


    public ComponentDisplayParams[] getDisplayedData() {
        return componentDisplayParams;
    }

    public int getNDisplayedData()
    {
        int n = 0;
        for (ComponentDisplayParams displayedData : componentDisplayParams)
            if (displayedData.isDisplayed())
                n += 1;
        return n;
    }

    public JTable getComponentTable()
    {
        return componentTable;
    }


    /**
     * Utility field holding list of global ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<>();

    /**
     * Registers ChangeListener to receive events.
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Clears ChangeListenerList.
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
        ChangeEvent e = new ChangeEvent(this);
        for (int i = 0; i < changeListenerList.size(); i++) {
            changeListenerList.get(i).stateChanged(e);
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton clearAllButton;
    private javax.swing.JTable componentTable;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton selectAllButton;
    // End of variables declaration//GEN-END:variables
}
