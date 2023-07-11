// <editor-fold defaultstate="collapsed" desc="License"> 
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
 // </editor-fold> 

package org.visnow.vn.lib.basic.mappers.TimeGraphs;

import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindowParams;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.*;
import org.visnow.vn.lib.utils.TimeGraphsUtils.GraphParams;
import static org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData.NormalizationRange.*;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class GUI extends javax.swing.JPanel
{

    public static class TextAreaRenderer extends JTextArea implements TableCellRenderer
    {

        public TextAreaRenderer()
        {
            setLineWrap(true);
            setWrapStyleWord(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable jTable,
                                                       Object obj, boolean isSelected, boolean hasFocus,
                                                       int row, int column)
        {
            setBackground(isSelected ? jTable.getSelectionBackground() : jTable.getBackground());
            setForeground(isSelected ? jTable.getSelectionForeground() : jTable.getForeground());
            setText((String)obj);
            return this;
        }
    }

    public static class TextAreaEditor extends AbstractCellEditor implements TableCellEditor
    {

        JComponent component = new JTextArea();

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected,
                                                     int rowIndex, int vColIndex)
        {
            ((JTextArea)component).setText((String) value);
            return component;
        }

        @Override
        public Object getCellEditorValue()
        {
            return ((JTextArea) component).getText();
        }
    }

    private Parameters params = null;
    private GraphParams graphParams;
    /**
     * Creates new form GUI
     */
    public GUI()
    {
        initComponents();
        
        normModeCombo.addActionListener(evt -> 
            {
                switch (normModeCombo.getSelectedIndex()) {
                case 0:
                    params.set(NORMALIZATION, PREFERRED);
                    break;
                case 1:
                    params.set(NORMALIZATION, CURRENT);
                    break;
                case 2:
                    params.set(NORMALIZATION, POINT);
                    break;
                }
            });
//        commonRangeBox.addActionListener(evt -> graphParams.setCommonRange(commonRangeBox.isSelected()));
        
        graphComponentController.addChangeListener(evt -> graphParams.fireStateChanged());
//        timeRangeSlider.addChangeListener(evt -> {
//                if (!timeRangeSlider.isAdjusting())
//                    graphParams.setArgRange(new float[] {timeRangeSlider.getLow(),
//                                                         timeRangeSlider.getUp()});
//            });
    }

    /**
     * This method is called from within the constructor to initialize the form. WARNING: Do NOT
     * modify this code. The content of this method is always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
        java.awt.GridBagConstraints gridBagConstraints;

        infoLabel = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        dynamicDataPanel = new javax.swing.JPanel();
        valuesPanel = new javax.swing.JPanel();
        commonRangeBox = new javax.swing.JCheckBox();
        graphComponentController = new org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayController();
        normModeCombo = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        timeRangeSlider = new org.visnow.vn.gui.widgets.FloatSubRangeSlider.ExtendedFloatSubRangeSlider();
        staticDataPanel = new javax.swing.JPanel();
        valuesDisplayController = new org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayController();
        propertiesPanel = new javax.swing.JPanel();
        subWindowsPropertiesPanel = new org.visnow.vn.geometries.viewer3d.subwindows.SubWindowsPropertiesPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        titleComponentSelector = new org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI(false);
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 2000), new java.awt.Dimension(0, 32767));
        jPanel3 = new javax.swing.JPanel();
        restoreButton = new javax.swing.JButton();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 32767));

        setOpaque(false);
        setLayout(new java.awt.GridBagLayout());

        infoLabel.setFont(new java.awt.Font("Dialog", 0, 16)); // NOI18N
        infoLabel.setForeground(new java.awt.Color(0, 0, 0));
        infoLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        infoLabel.setText("<html> ctrl-shift-click on any visible obiect<p>or use click-drag-shift-click point positioning</html> ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 8, 0);
        add(infoLabel, gridBagConstraints);

        jTabbedPane1.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N

        dynamicDataPanel.setMinimumSize(new java.awt.Dimension(200, 600));
        dynamicDataPanel.setPreferredSize(new java.awt.Dimension(220, 603));
        dynamicDataPanel.setLayout(new javax.swing.BoxLayout(dynamicDataPanel, javax.swing.BoxLayout.LINE_AXIS));

        valuesPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Values shown", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        valuesPanel.setMinimumSize(new java.awt.Dimension(180, 250));
        valuesPanel.setPreferredSize(new java.awt.Dimension(250, 330));
        valuesPanel.setLayout(new java.awt.GridBagLayout());

        commonRangeBox.setText("common range for all values");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        valuesPanel.add(commonRangeBox, gridBagConstraints);

        graphComponentController.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N
        graphComponentController.setMinimumSize(new java.awt.Dimension(180, 408));
        graphComponentController.setPreferredSize(new java.awt.Dimension(296, 450));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        valuesPanel.add(graphComponentController, gridBagConstraints);

        normModeCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "field global", "current", "per point" }));
        normModeCombo.setSelectedItem("global");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        valuesPanel.add(normModeCombo, gridBagConstraints);

        jLabel1.setText("normalize graphs  ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        valuesPanel.add(jLabel1, gridBagConstraints);

        timeRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Time range", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        valuesPanel.add(timeRangeSlider, gridBagConstraints);

        dynamicDataPanel.add(valuesPanel);

        jTabbedPane1.addTab("dynamic", dynamicDataPanel);

        staticDataPanel.setLayout(new java.awt.BorderLayout());
        staticDataPanel.add(valuesDisplayController, java.awt.BorderLayout.CENTER);

        jTabbedPane1.addTab("static ", staticDataPanel);

        propertiesPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        propertiesPanel.setPreferredSize(new java.awt.Dimension(288, 705));
        propertiesPanel.setLayout(new javax.swing.BoxLayout(propertiesPanel, javax.swing.BoxLayout.Y_AXIS));
        propertiesPanel.add(subWindowsPropertiesPanel);

        jPanel1.setLayout(new java.awt.BorderLayout());

        jLabel2.setText("graph titles from component");
        jPanel1.add(jLabel2, java.awt.BorderLayout.CENTER);

        propertiesPanel.add(jPanel1);
        propertiesPanel.add(titleComponentSelector);
        propertiesPanel.add(filler2);

        jTabbedPane1.addTab("properties", propertiesPanel);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(jTabbedPane1, gridBagConstraints);

        jPanel3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel3.setLayout(new java.awt.GridLayout(1, 0));

        restoreButton.setText("restore all graphs");
        jPanel3.add(restoreButton);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        add(jPanel3, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.weighty = 1.0;
        add(filler1, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    public void setParams(Parameters p)
    {
        this.params = p;
        graphParams = p.get(GRAPH_PARAMS);
        graphComponentController.setParams(params.get(GRAPH_PARAMS));
        valuesDisplayController.setParams(params.get(GRAPH_PARAMS));
        titleComponentSelector.setComponentFeature(params.get(TITLE_DATA));
    }
    
    public void setSubwindowParams(CanvasSubWindowParams subwindowParams)
    {
        subWindowsPropertiesPanel.setParams(subwindowParams);
    }

    public void setGraphParams(GraphParams graphParams)
    {
        this.graphParams = graphParams;
    }

    void updateGUI()
    {
        params.setActive(false);
        params.setActive(true);
    }
    
    void updateField()
    {
        params.setActive(false);
        graphComponentController.setDisplayParams(params.get(DYNAMIC_DATA));
        valuesDisplayController.setDisplayParams(params.get(STATIC_DATA));
        timeRangeSlider.setMinMax(params.get(META_TIME_RANGE)[0], params.get(META_TIME_RANGE)[1]);
        timeRangeSlider.setLowUp(params.get(META_TIME_RANGE)[0], params.get(META_TIME_RANGE)[1]);
        params.setActive(true);
    }

    public JTable getGraphComponentTable()
    {
        return graphComponentController.getComponentTable();
    }

    public JTable getValuesDisplayTable()
    {
        return valuesDisplayController.getComponentTable();
    }
    
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox commonRangeBox;
    private javax.swing.JPanel dynamicDataPanel;
    private javax.swing.Box.Filler filler1;
    private javax.swing.Box.Filler filler2;
    private org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayController graphComponentController;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JComboBox<String> normModeCombo;
    private javax.swing.JPanel propertiesPanel;
    private javax.swing.JButton restoreButton;
    private javax.swing.JPanel staticDataPanel;
    private org.visnow.vn.geometries.viewer3d.subwindows.SubWindowsPropertiesPanel subWindowsPropertiesPanel;
    private org.visnow.vn.gui.widgets.FloatSubRangeSlider.ExtendedFloatSubRangeSlider timeRangeSlider;
    private org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI titleComponentSelector;
    private org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayController valuesDisplayController;
    private javax.swing.JPanel valuesPanel;
    // End of variables declaration//GEN-END:variables
}
