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

package org.visnow.vn.lib.basic.mappers.PointProbe;

import java.awt.Component;
import java.util.ArrayList;
import javax.swing.AbstractCellEditor;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.*;
import org.visnow.vn.lib.utils.TimeGraphs.GraphParams;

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
    private ArrayList<String[]> texts = new ArrayList<>();
    /**
     * Creates new form GUI
     */
    public GUI()
    {
        initComponents();

        clearButton.addActionListener(evt -> {
            params.set(CLEAR_PROBES, true);
            texts.clear();
            updateGUI();
            infoLabel.setVisible(true);
        });
        
        normModeCombo.addActionListener(evt -> 
            {
                switch (normModeCombo.getSelectedIndex()) {
                case 0:
                    graphParams.setNormalization(GraphParams.NormalizationRange.PREFERRED);
                    break;
                case 1:
                    graphParams.setNormalization(GraphParams.NormalizationRange.CURRENT);
                    break;
                case 2:
                    graphParams.setNormalization(GraphParams.NormalizationRange.POINT);
                    break;
                }
                valueRangeSlider.setVisible(normModeCombo.getSelectedIndex() == 0);
            });
        commonRangeBox.addActionListener(evt -> graphParams.setCommonRange(commonRangeBox.isSelected()));
        
        valueRangeSlider.addChangeListener(evt -> {
                if (!valueRangeSlider.isAdjusting())
                    graphParams.setValRange(new float[] {valueRangeSlider.getBottomValue() / 100,
                                                         valueRangeSlider.getTopValue() / 100});
            });
        graphComponentController.addChangeListener(evt -> graphParams.fireStateChanged());
        timeRangeSlider.addChangeListener(evt -> {
                if (!timeRangeSlider.isAdjusting())
                    graphParams.setValRange(new float[] {timeRangeSlider.getBottomValue() / 100,
                                                         timeRangeSlider.getTopValue() / 100});
            });
        
        graphWidthSlider.addChangeListener(evt -> {
                if (!graphWidthSlider.getValueIsAdjusting())
                    graphParams.setGraphWidth(graphWidthSlider.getValue() / 1000f);
            });
        graphHeightSlider.addChangeListener(evt -> {
                if (!graphHeightSlider.getValueIsAdjusting())
                    graphParams.setGraphHeight(graphHeightSlider.getValue() / 2000f);
            });
        
        fontSizeSlider.addChangeListener(evt -> {
                if (!fontSizeSlider.getValueIsAdjusting())
                    graphParams.setFontSize(fontSizeSlider.getValue() / 3000f);
                });
        lineWidthSlider.addChangeListener(evt -> {
                if (!lineWidthSlider.getValueIsAdjusting())
                    graphParams.setLineWidth(lineWidthSlider.getValue() / 10000f);
        });
        
        fgrColorEditor.addChangeListener(evt -> graphParams.setFgrColor(fgrColorEditor.getColor()));
        autoColorBox.addActionListener(evt -> 
            {
                graphParams.setAutoColor(autoColorBox.isSelected());
                fgrColorEditor.setVisible(!autoColorBox.isSelected());
            });
        
        fillBox.addActionListener(evt -> graphParams.setFillArea(fillBox.isSelected()));
        frameBox.addActionListener(evt -> graphParams.setDrawFrame(frameBox.isSelected()));
        
        autoBgrBox.addActionListener(evt -> 
            {
                graphParams.setAutoBgrColor(autoBgrBox.isSelected());
                bgrColorEditor.setVisible(!autoBgrBox.isSelected());
            });
        bgrColorEditor.addChangeListener(evt -> graphParams.setUserBgr(bgrColorEditor.getColor()));
        bgrTransparencySlider.addChangeListener(evt -> graphParams.setBgrTrans(bgrTransparencySlider.getValue() / 100f));
        
        outButton.addActionListener(evt -> params.set(OUTPUT, true));
        
        fgrColorEditor.setVisible(false);
        bgrColorEditor.setVisible(false);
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
        valueRangeSlider = new org.visnow.vn.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider();
        commonRangeBox = new javax.swing.JCheckBox();
        timeRangeSlider = new org.visnow.vn.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider();
        graphComponentController = new org.visnow.vn.lib.utils.TimeGraphs.ComponentDisplayController();
        normModeCombo = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        staticDataPanel = new javax.swing.JPanel();
        valuesDisplayController = new org.visnow.vn.lib.utils.TimeGraphs.ComponentDisplayController();
        propertiesPanel = new javax.swing.JPanel();
        graphWidthSlider = new javax.swing.JSlider();
        graphHeightSlider = new javax.swing.JSlider();
        presentationPanel = new javax.swing.JPanel();
        fgrColorEditor = new org.visnow.vn.gui.widgets.ColorEditor();
        autoColorBox = new javax.swing.JCheckBox();
        bgrColorEditor = new org.visnow.vn.gui.widgets.ColorEditor();
        bgrTransparencySlider = new javax.swing.JSlider();
        frameBox = new javax.swing.JCheckBox();
        fillBox = new javax.swing.JCheckBox();
        lineWidthSlider = new javax.swing.JSlider();
        fontSizeSlider = new javax.swing.JSlider();
        autoBgrBox = new javax.swing.JCheckBox();
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 2000), new java.awt.Dimension(0, 32767));
        jPanel3 = new javax.swing.JPanel();
        clearButton = new javax.swing.JButton();
        outButton = new javax.swing.JButton();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 32767));

        setOpaque(false);
        setLayout(new java.awt.GridBagLayout());

        infoLabel.setFont(new java.awt.Font("Dialog", 0, 16)); // NOI18N
        infoLabel.setForeground(new java.awt.Color(0, 0, 0));
        infoLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        infoLabel.setText("<html> Select point to annotate by ctrl-shift-click on any visible obiect<p>or use click-drag-shift-click point positioning</html> ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 8, 0);
        add(infoLabel, gridBagConstraints);

        jTabbedPane1.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N

        dynamicDataPanel.setPreferredSize(new java.awt.Dimension(220, 503));
        dynamicDataPanel.setLayout(new javax.swing.BoxLayout(dynamicDataPanel, javax.swing.BoxLayout.LINE_AXIS));

        valuesPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Values shown", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        valuesPanel.setMinimumSize(new java.awt.Dimension(180, 250));
        valuesPanel.setPreferredSize(new java.awt.Dimension(250, 330));
        valuesPanel.setLayout(new java.awt.GridBagLayout());

        valueRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "value range", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        valueRangeSlider.setPaintLabels(true);
        valueRangeSlider.setPaintTicks(true);
        valueRangeSlider.setPreferredSize(new java.awt.Dimension(200, 60));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        valuesPanel.add(valueRangeSlider, gridBagConstraints);

        commonRangeBox.setText("common range for all values");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        valuesPanel.add(commonRangeBox, gridBagConstraints);

        timeRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "time range", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        timeRangeSlider.setMinimumSize(new java.awt.Dimension(300, 55));
        timeRangeSlider.setPaintLabels(true);
        timeRangeSlider.setPaintTicks(true);
        timeRangeSlider.setPreferredSize(new java.awt.Dimension(300, 55));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.ipadx = 287;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.BASELINE_LEADING;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 0, 0);
        valuesPanel.add(timeRangeSlider, gridBagConstraints);

        graphComponentController.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N
        graphComponentController.setMinimumSize(new java.awt.Dimension(180, 248));
        graphComponentController.setPreferredSize(new java.awt.Dimension(296, 298));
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

        dynamicDataPanel.add(valuesPanel);

        jTabbedPane1.addTab("dynamic", dynamicDataPanel);

        staticDataPanel.setLayout(new java.awt.BorderLayout());
        staticDataPanel.add(valuesDisplayController, java.awt.BorderLayout.CENTER);

        jTabbedPane1.addTab("static ", staticDataPanel);

        propertiesPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        propertiesPanel.setPreferredSize(new java.awt.Dimension(288, 505));
        propertiesPanel.setLayout(new javax.swing.BoxLayout(propertiesPanel, javax.swing.BoxLayout.Y_AXIS));

        graphWidthSlider.setFont(new java.awt.Font("SansSerif.plain", 0, 14)); // NOI18N
        graphWidthSlider.setMajorTickSpacing(50);
        graphWidthSlider.setMaximum(200);
        graphWidthSlider.setMinimum(50);
        graphWidthSlider.setMinorTickSpacing(5);
        graphWidthSlider.setPaintTicks(true);
        graphWidthSlider.setValue(100);
        graphWidthSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "relative graph width", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        propertiesPanel.add(graphWidthSlider);

        graphHeightSlider.setFont(new java.awt.Font("SansSerif.plain", 0, 14)); // NOI18N
        graphHeightSlider.setMajorTickSpacing(50);
        graphHeightSlider.setMaximum(200);
        graphHeightSlider.setMinimum(50);
        graphHeightSlider.setMinorTickSpacing(5);
        graphHeightSlider.setPaintTicks(true);
        graphHeightSlider.setValue(100);
        graphHeightSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "relative graph height", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        propertiesPanel.add(graphHeightSlider);

        presentationPanel.setLayout(new java.awt.GridBagLayout());

        fgrColorEditor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        fgrColorEditor.setBrightness(100);

        javax.swing.GroupLayout fgrColorEditorLayout = new javax.swing.GroupLayout(fgrColorEditor);
        fgrColorEditor.setLayout(fgrColorEditorLayout);
        fgrColorEditorLayout.setHorizontalGroup(
            fgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 158, Short.MAX_VALUE)
        );
        fgrColorEditorLayout.setVerticalGroup(
            fgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 19, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 104;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 11, 0, 10);
        presentationPanel.add(fgrColorEditor, gridBagConstraints);

        autoColorBox.setSelected(true);
        autoColorBox.setText("auto fgr color");
        autoColorBox.setPreferredSize(new java.awt.Dimension(120, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        presentationPanel.add(autoColorBox, gridBagConstraints);

        bgrColorEditor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        bgrColorEditor.setBrightness(0);

        javax.swing.GroupLayout bgrColorEditorLayout = new javax.swing.GroupLayout(bgrColorEditor);
        bgrColorEditor.setLayout(bgrColorEditorLayout);
        bgrColorEditorLayout.setHorizontalGroup(
            bgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 172, Short.MAX_VALUE)
        );
        bgrColorEditorLayout.setVerticalGroup(
            bgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 22, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 49;
        gridBagConstraints.ipady = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 7);
        presentationPanel.add(bgrColorEditor, gridBagConstraints);

        bgrTransparencySlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "opacity", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog.plain", 1, 12))); // NOI18N
        bgrTransparencySlider.setMaximumSize(new java.awt.Dimension(32767, 70));
        bgrTransparencySlider.setMinimumSize(new java.awt.Dimension(100, 55));
        bgrTransparencySlider.setPreferredSize(new java.awt.Dimension(250, 59));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 243;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 6);
        presentationPanel.add(bgrTransparencySlider, gridBagConstraints);

        frameBox.setText("draw frame");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        presentationPanel.add(frameBox, gridBagConstraints);

        fillBox.setSelected(true);
        fillBox.setText("fill area");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(0, 5, 0, 0);
        presentationPanel.add(fillBox, gridBagConstraints);

        lineWidthSlider.setMajorTickSpacing(10);
        lineWidthSlider.setMaximum(80);
        lineWidthSlider.setMinorTickSpacing(3);
        lineWidthSlider.setPaintTicks(true);
        lineWidthSlider.setValue(20);
        lineWidthSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "line width", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 14))); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationPanel.add(lineWidthSlider, gridBagConstraints);

        fontSizeSlider.setFont(new java.awt.Font("Dialog", 0, 10)); // NOI18N
        fontSizeSlider.setMajorTickSpacing(5);
        fontSizeSlider.setMaximum(50);
        fontSizeSlider.setMinimum(20);
        fontSizeSlider.setMinorTickSpacing(1);
        fontSizeSlider.setPaintTicks(true);
        fontSizeSlider.setValue(30);
        fontSizeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "font size", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 14))); // NOI18N
        fontSizeSlider.setMinimumSize(new java.awt.Dimension(100, 55));
        fontSizeSlider.setName(""); // NOI18N
        fontSizeSlider.setPreferredSize(new java.awt.Dimension(200, 59));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationPanel.add(fontSizeSlider, gridBagConstraints);

        autoBgrBox.setSelected(true);
        autoBgrBox.setText("auto bgr color");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        presentationPanel.add(autoBgrBox, gridBagConstraints);

        propertiesPanel.add(presentationPanel);
        propertiesPanel.add(filler2);

        jTabbedPane1.addTab("properties", propertiesPanel);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(jTabbedPane1, gridBagConstraints);

        jPanel3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel3.setLayout(new java.awt.GridLayout(1, 0));

        clearButton.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        clearButton.setText("clear graphs");
        jPanel3.add(clearButton);

        outButton.setText("output points");
        jPanel3.add(outButton);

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
    }

    public void setGraphParams(GraphParams graphParams)
    {
        this.graphParams = graphParams;
    }

    public void setTexts(ArrayList<String[]> texts)
    {
        this.texts = texts;
        updateGUI();
    }
    
    public void addText(String[] text)
    {
        texts.add(text);
        updateGUI();
    }
    
    void updateGUI()
    {
        params.setActive(false);
        String[][] dataVals = new String[texts.size()][1];
        for (int i = 0; i < texts.size(); i++) {
            StringBuilder bld = new StringBuilder();
            for (int j = 0; j < texts.get(i).length; j++) {
                if (j > 0)
                    bld.append("\n");
                bld.append(texts.get(i)[j]);
            }
            dataVals[i][0] = bld.toString();
        }
        params.setActive(true);
    }
    
    void updateField()
    {
        params.setActive(false);
        graphComponentController.setDisplayParams(params.get(DYNAMIC_DATA));
        valuesDisplayController.setDisplayParams(params.get(STATIC_DATA));
        params.setActive(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox autoBgrBox;
    private javax.swing.JCheckBox autoColorBox;
    private org.visnow.vn.gui.widgets.ColorEditor bgrColorEditor;
    private javax.swing.JSlider bgrTransparencySlider;
    private javax.swing.JButton clearButton;
    private javax.swing.JCheckBox commonRangeBox;
    private javax.swing.JPanel dynamicDataPanel;
    private org.visnow.vn.gui.widgets.ColorEditor fgrColorEditor;
    private javax.swing.JCheckBox fillBox;
    private javax.swing.Box.Filler filler1;
    private javax.swing.Box.Filler filler2;
    private javax.swing.JSlider fontSizeSlider;
    private javax.swing.JCheckBox frameBox;
    private org.visnow.vn.lib.utils.TimeGraphs.ComponentDisplayController graphComponentController;
    private javax.swing.JSlider graphHeightSlider;
    private javax.swing.JSlider graphWidthSlider;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JSlider lineWidthSlider;
    private javax.swing.JComboBox<String> normModeCombo;
    private javax.swing.JButton outButton;
    private javax.swing.JPanel presentationPanel;
    private javax.swing.JPanel propertiesPanel;
    private javax.swing.JPanel staticDataPanel;
    private org.visnow.vn.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider timeRangeSlider;
    private org.visnow.vn.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider valueRangeSlider;
    private org.visnow.vn.lib.utils.TimeGraphs.ComponentDisplayController valuesDisplayController;
    private javax.swing.JPanel valuesPanel;
    // End of variables declaration//GEN-END:variables
}
