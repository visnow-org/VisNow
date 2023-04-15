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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import static javax.swing.SwingConstants.CENTER;
import static javax.swing.SwingConstants.LEFT;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.plaf.basic.BasicComboPopup;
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


    class ComplexCellRenderer implements ListCellRenderer
    {

        protected DefaultListCellRenderer defaultRenderer = new DefaultListCellRenderer();

        @Override
        public Component getListCellRendererComponent(JList list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus)
        {
            Icon theIcon = null;
            String theText = null;
            JLabel renderer = (JLabel) defaultRenderer.getListCellRendererComponent(list, value, index,
                                                                                    isSelected, cellHasFocus);
            if (value instanceof IconString) {
                theIcon = ((IconString) value).getIcon();
                theText = ((IconString) value).getString();
            } else
                theText = "";
            if (theIcon != null)
                renderer.setIcon(theIcon);
            renderer.setText(theText);
            return renderer;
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

    /**
     * Creates new form componentDisplayController
     */
    public ComponentDisplayController() {
        initComponents();
        setTableLAF();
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
                    editComponent(evt.getXOnScreen(), evt.getYOnScreen());
                }
                else
                    fire();
            }
        });
        
        Object popup = strokeCombo.getUI().getAccessibleChild(strokeCombo, 0);
        if (popup instanceof BasicComboPopup) {
            BasicComboPopup strokePopup = (BasicComboPopup) popup;
            JList strokeList = strokePopup.getList();
            strokePopup.removeAll();
            strokeList.setCellRenderer(new ComplexCellRenderer());
            strokeList.setSize(200, 150);
            strokeList.setMinimumSize(new Dimension(180, 150));
            strokeList.setPreferredSize(new Dimension(180, 150));
            strokeList.setMaximumSize(new Dimension(180, 150));
            strokeList.setFixedCellHeight(24);
            strokePopup.setSize(200, 150);
            strokePopup.setMinimumSize(new Dimension(184, 150));
            strokePopup.setPreferredSize(new Dimension(184, 150));
            strokePopup.setMaximumSize(new Dimension(184, 150));
            strokePopup.add(strokeList, BorderLayout.CENTER);
        }
        statTableModel = (DefaultTableModel)statTable.getModel();
        shiftBox.addActionListener(evt -> shiftField.setVisible(shiftBox.isSelected()));
        okButton.addActionListener(evt -> {
            updateComponentDisplay();
            presentationFrame.setVisible(false);
        });
        
        cancelButton.addActionListener(evt -> presentationFrame.setVisible(false));
        
        applyButton.addActionListener(evt -> updateComponentDisplay());
        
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
    
    private void updateComponentDisplay()
    {
        if (updatedData != null) {
            updatedData.setColor(colorEditor.getColor());
            updatedData.setStroke(strokeCombo.getSelectedIndex());
            updatedData.setWidth(widthSlider.getValue() / 30f);
            try {
                String f = formatField.getText();
                String s = String.format(f, 35.5f);
                updatedData.setFormat(f);
            } catch (Exception e) {
                formatField.setText("%7.3f");
            }
            updatedData.setShiftString(shiftField.getText());
        }
        componentTable.repaint();
    }
    
    private void editComponent(int ix, int iy)
    {
        nameLabel.setText(updatedData.name);
        statTableModel.setRowCount(0);
        statTableModel.addRow(new Object[]{
                String.format("%7.3f", updatedData.physMin),
                String.format("%7.3f", updatedData.avg),
                String.format("%7.3f", updatedData.physMax),
                String.format("%7.3f", updatedData.sigma)});
        colorEditor.setColor(updatedData.getColor());
        widthSlider.setValue((int)(30 * updatedData.getWidth()));
        strokeCombo.setSelectedIndex(updatedData.getStrokeIndex());
        presentationFrame.setLocation(ix, iy);
        shiftField.setText(updatedData.getShiftString());
        shiftBox.setSelected(updatedData.getShift() != 0);
        presentationFrame.setVisible(true);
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

        presentationFrame = new javax.swing.JFrame();
        colorEditor = new org.visnow.vn.gui.widgets.ColorEditor();
        widthSlider = new javax.swing.JSlider();
        strokeCombo = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        formatField = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        okButton = new javax.swing.JButton();
        applyButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        nameLabel = new javax.swing.JLabel();
        shiftBox = new javax.swing.JCheckBox();
        shiftField = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        statTable = new javax.swing.JTable();
        jScrollPane1 = new javax.swing.JScrollPane();
        componentTable = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        selectAllButton = new javax.swing.JButton();
        clearAllButton = new javax.swing.JButton();

        presentationFrame.getContentPane().setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationFrame.getContentPane().add(colorEditor, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(9, 0, 9, 0);
        presentationFrame.getContentPane().add(widthSlider, gridBagConstraints);

        strokeCombo.setModel(new DefaultComboBoxModel(STROKE_SAMPLES)
        );
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        presentationFrame.getContentPane().add(strokeCombo, gridBagConstraints);

        jLabel9.setText("color");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        presentationFrame.getContentPane().add(jLabel9, gridBagConstraints);

        jLabel10.setText("width");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        presentationFrame.getContentPane().add(jLabel10, gridBagConstraints);

        jLabel11.setText("stroke");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 0.1;
        presentationFrame.getContentPane().add(jLabel11, gridBagConstraints);

        jLabel2.setText("format");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(1, 1, 1, 5);
        presentationFrame.getContentPane().add(jLabel2, gridBagConstraints);

        formatField.setText("%7.3f");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationFrame.getContentPane().add(formatField, gridBagConstraints);

        jPanel1.setLayout(new java.awt.GridLayout(1, 0));

        okButton.setText("OK");
        jPanel1.add(okButton);

        applyButton.setText("Apply");
        jPanel1.add(applyButton);

        cancelButton.setText("Cancel");
        jPanel1.add(cancelButton);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationFrame.getContentPane().add(jPanel1, gridBagConstraints);

        nameLabel.setText("name");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        presentationFrame.getContentPane().add(nameLabel, gridBagConstraints);

        shiftBox.setText("shift");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationFrame.getContentPane().add(shiftBox, gridBagConstraints);

        shiftField.setText("0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationFrame.getContentPane().add(shiftField, gridBagConstraints);

        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        jScrollPane2.setMinimumSize(new java.awt.Dimension(100, 50));
        jScrollPane2.setPreferredSize(new java.awt.Dimension(200, 65));

        statTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
                {null, null, null, null}
            },
            new String []
            {
                "min", "avg", "max", "σ"
            }
        )
        {
            Class[] types = new Class []
            {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean []
            {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex)
            {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return canEdit [columnIndex];
            }
        });
        statTable.setMaximumSize(new java.awt.Dimension(2147483647, 45));
        statTable.setMinimumSize(new java.awt.Dimension(200, 45));
        statTable.setPreferredSize(new java.awt.Dimension(300, 50));
        jScrollPane2.setViewportView(statTable);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        presentationFrame.getContentPane().add(jScrollPane2, gridBagConstraints);

        setLayout(new java.awt.GridBagLayout());

        jScrollPane1.setMinimumSize(new java.awt.Dimension(180, 100));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(220, 150));

        componentTable.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N
        componentTable.setModel(componentTableModel);
        jScrollPane1.setViewportView(componentTable);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        add(jScrollPane1, gridBagConstraints);

        jLabel1.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N
        jLabel1.setText("<html>select component(s) to graph<p>right click to change graph/text properties</html>");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(jLabel1, gridBagConstraints);

        selectAllButton.setText("select all");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(selectAllButton, gridBagConstraints);

        clearAllButton.setText("clear all");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(clearAllButton, gridBagConstraints);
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
    private javax.swing.JButton applyButton;
    private javax.swing.JButton cancelButton;
    private javax.swing.JButton clearAllButton;
    private org.visnow.vn.gui.widgets.ColorEditor colorEditor;
    private javax.swing.JTable componentTable;
    private javax.swing.JTextField formatField;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JButton okButton;
    private javax.swing.JFrame presentationFrame;
    private javax.swing.JButton selectAllButton;
    private javax.swing.JCheckBox shiftBox;
    private javax.swing.JTextField shiftField;
    private javax.swing.JTable statTable;
    private javax.swing.JComboBox<String> strokeCombo;
    private javax.swing.JSlider widthSlider;
    // End of variables declaration//GEN-END:variables
}
