// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */
 // </editor-fold> 

package org.visnow.vn.geometries.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import java.util.Hashtable;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import org.visnow.vn.geometries.viewer3d.subwindows.SubwindowPositioner;
import org.visnow.vn.gui.widgets.ColorEditor;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI;

/**
 *
 * @author know
 */
public class SubwindowsGUI extends javax.swing.JPanel
{
    private static final Hashtable<Integer, JLabel> aspectLabels = new Hashtable<>();

    protected SubwindowsParams params;
    
    static
    {
        aspectLabels.put(-40, new JLabel("4:1"));
        aspectLabels.put(-20, new JLabel("2:1"));
        aspectLabels.put(0, new JLabel("1:1"));
        aspectLabels.put(20, new JLabel("1:2"));
        aspectLabels.put(40, new JLabel("1:4"));
    }
    
    /**
     * Creates new form SubWindowsPropertiesPanel
     */
    public SubwindowsGUI()
    {
        initComponents();
        aspectSlider.setLabelTable(aspectLabels);
        sizeSlider.addChangeListener(evt -> {
            if (params != null && !sizeSlider.getValueIsAdjusting())
                params.setRelativeSize(sizeSlider.getValue() / 50f);
        });
        aspectSlider.addChangeListener(evt -> {
            if (params != null && !aspectSlider.getValueIsAdjusting())
                params.setAspect((float)Math.pow(2, aspectSlider.getValue() / 20f));
        });
        
        bannersBox.addActionListener(evt -> {
            if (params != null)
                params.setBanners(bannersBox.isSelected());
        });
        positioner.addDoubleValueModificationListener(evt -> {
            if (params != null) {
                params.getRelativeOffset()[0] = (float)evt.getValX();
                params.getRelativeOffset()[1] = (float)evt.getValY();
                params.fireStateChanged();
            }
        });
        fontSizeSlider.addChangeListener(evt -> {
            if (params != null && !fontSizeSlider.getValueIsAdjusting())
                params.setRelativeFontHeight(fontSizeSlider.getValue() / 500f);
        });
        fillBox.addActionListener(evt -> {
            if (params != null)
                params.setFillArea(fillBox.isSelected());
        });
        frameBox.addActionListener(evt -> {
            if (params != null)
                params.setDrawFrame(frameBox.isSelected());
        });
        topBarBox.addActionListener(evt -> {
            if (params != null)
                params.setDrawTopBar(topBarBox.isSelected());
        });
        autoColorBox.addActionListener(evt -> {
            if (params != null)
                params.setAutoColor(autoColorBox.isSelected());
            fgrColorEditor.setVisible(!autoColorBox.isSelected());
        });
        fgrColorEditor.addChangeListener(evt -> {
            if (params != null)
                params.setFgrColor(fgrColorEditor.getColor());
        });
        autoBgrBox.addActionListener(evt -> {
            if (params != null)
                params.setAutoBgr(autoBgrBox.isSelected());
            bgrColorEditor.setVisible(!autoBgrBox.isSelected());
        });
        bgrColorEditor.addChangeListener(evt -> {
            if (params != null)
                params.setUserBgr(bgrColorEditor.getColor());
        });
        bgrTransparencySlider.addChangeListener(evt -> {
            if (params != null && !bgrTransparencySlider.getValueIsAdjusting())
                params.setBgrOpacity(bgrTransparencySlider.getValue() / 100f);
        });
        resetButton.addActionListener(evt -> {
            if (params != null)
                params.reset();
        });
        lineWidthSlider.addChangeListener(evt -> {
            if (params != null && !lineWidthSlider.getValueIsAdjusting())
                params.setRelativeLineWidth(lineWidthSlider.getValue() / 5000f);
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
        java.awt.GridBagConstraints gridBagConstraints;

        sizeSlider = new javax.swing.JSlider();
        aspectSlider = new javax.swing.JSlider();
        bannersBox = new javax.swing.JCheckBox();
        jPanel1 = new javax.swing.JPanel();
        positioner = new org.visnow.vn.geometries.viewer3d.subwindows.SubwindowPositioner();
        resetButton = new javax.swing.JButton();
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
        topBarBox = new javax.swing.JCheckBox();
        titleComponentSelector = new org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI(false);
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 10), new java.awt.Dimension(0, 32767));

        setMinimumSize(new java.awt.Dimension(200, 631));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(255, 643));
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));

        sizeSlider.setMajorTickSpacing(5);
        sizeSlider.setMaximum(50);
        sizeSlider.setMinimum(5);
        sizeSlider.setMinorTickSpacing(1);
        sizeSlider.setPaintTicks(true);
        sizeSlider.setValue(15);
        sizeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "size", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("sansserif", 0, 16))); // NOI18N
        add(sizeSlider);

        aspectSlider.setFont(new java.awt.Font("sansserif", 0, 14)); // NOI18N
        aspectSlider.setMajorTickSpacing(20);
        aspectSlider.setMaximum(40);
        aspectSlider.setMinimum(-40);
        aspectSlider.setMinorTickSpacing(2);
        aspectSlider.setPaintLabels(true);
        aspectSlider.setPaintTicks(true);
        aspectSlider.setValue(25);
        aspectSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "aspect", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("sansserif", 0, 16))); // NOI18N
        add(aspectSlider);

        bannersBox.setText("show as 3D banners");
        bannersBox.setAlignmentX(1.0F);
        add(bannersBox);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "window position relative to the point", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        jPanel1.setLayout(new java.awt.BorderLayout());

        positioner.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "window position", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        positioner.setMinimumSize(new java.awt.Dimension(200, 150));
        positioner.setPreferredSize(new java.awt.Dimension(250, 180));
        jPanel1.add(positioner, java.awt.BorderLayout.CENTER);

        add(jPanel1);

        resetButton.setText("reset windows");
        resetButton.setAlignmentX(1.0F);
        resetButton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        resetButton.setMaximumSize(new java.awt.Dimension(250, 31));
        resetButton.setPreferredSize(new java.awt.Dimension(200, 31));
        add(resetButton);

        presentationPanel.setLayout(new java.awt.GridBagLayout());

        fgrColorEditor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        fgrColorEditor.setBrightness(100);

        javax.swing.GroupLayout fgrColorEditorLayout = new javax.swing.GroupLayout(fgrColorEditor);
        fgrColorEditor.setLayout(fgrColorEditorLayout);
        fgrColorEditorLayout.setHorizontalGroup(
            fgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 117, Short.MAX_VALUE)
        );
        fgrColorEditorLayout.setVerticalGroup(
            fgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 19, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 104;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 11, 0, 10);
        presentationPanel.add(fgrColorEditor, gridBagConstraints);

        autoColorBox.setSelected(true);
        autoColorBox.setText("auto fgr");
        autoColorBox.setPreferredSize(new java.awt.Dimension(120, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        presentationPanel.add(autoColorBox, gridBagConstraints);

        bgrColorEditor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        bgrColorEditor.setBrightness(0);

        javax.swing.GroupLayout bgrColorEditorLayout = new javax.swing.GroupLayout(bgrColorEditor);
        bgrColorEditor.setLayout(bgrColorEditorLayout);
        bgrColorEditorLayout.setHorizontalGroup(
            bgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 131, Short.MAX_VALUE)
        );
        bgrColorEditorLayout.setVerticalGroup(
            bgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 22, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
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
        presentationPanel.add(fillBox, gridBagConstraints);

        lineWidthSlider.setMajorTickSpacing(10);
        lineWidthSlider.setMaximum(60);
        lineWidthSlider.setMinorTickSpacing(5);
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
        fontSizeSlider.setMaximum(20);
        fontSizeSlider.setMinorTickSpacing(1);
        fontSizeSlider.setPaintTicks(true);
        fontSizeSlider.setValue(10);
        fontSizeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "font size", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 14))); // NOI18N
        fontSizeSlider.setMinimumSize(new java.awt.Dimension(100, 55));
        fontSizeSlider.setName(""); // NOI18N
        fontSizeSlider.setPreferredSize(new java.awt.Dimension(200, 59));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationPanel.add(fontSizeSlider, gridBagConstraints);

        autoBgrBox.setSelected(true);
        autoBgrBox.setText("auto bgr ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        presentationPanel.add(autoBgrBox, gridBagConstraints);

        topBarBox.setSelected(true);
        topBarBox.setText("draw top bar");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        presentationPanel.add(topBarBox, gridBagConstraints);

        add(presentationPanel);

        titleComponentSelector.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "window title from component", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 16))); // NOI18N
        add(titleComponentSelector);
        add(filler1);
    }// </editor-fold>//GEN-END:initComponents

    public void setParams(SubwindowsParams params)
    {
        autoBgrBox.setSelected(params.isAutoBgr());
        autoColorBox.setSelected(params.isAutoColor());
        bgrColorEditor.setColor(params.getBgrColor());
        bgrTransparencySlider.setValue((int)(100 * params.getBgrOpacity()));
        fgrColorEditor.setColor(params.getFgrColor());
        fillBox.setSelected(params.isFillArea());
        frameBox.setSelected(params.isDrawFrame());
        fontSizeSlider.setValue((int)(500 * params.getRelativeFontHeight()));
        sizeSlider.setValue((int)(100 * params.getRelativeSize()));
        aspectSlider.setValue((int)(20 * Math.log(params.getAspect()) / Math.log(2)) + 2);
        lineWidthSlider.setValue((int)(5000 * params.getRelativeLineWidth()));
        titleComponentSelector.setComponentFeature(params.getTitleComponent());
        this.params = params;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JSlider aspectSlider;
    private javax.swing.JCheckBox autoBgrBox;
    private javax.swing.JCheckBox autoColorBox;
    private javax.swing.JCheckBox bannersBox;
    private org.visnow.vn.gui.widgets.ColorEditor bgrColorEditor;
    private javax.swing.JSlider bgrTransparencySlider;
    private org.visnow.vn.gui.widgets.ColorEditor fgrColorEditor;
    private javax.swing.JCheckBox fillBox;
    private javax.swing.Box.Filler filler1;
    private javax.swing.JSlider fontSizeSlider;
    private javax.swing.JCheckBox frameBox;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JSlider lineWidthSlider;
    private org.visnow.vn.geometries.viewer3d.subwindows.SubwindowPositioner positioner;
    private javax.swing.JPanel presentationPanel;
    private javax.swing.JButton resetButton;
    private javax.swing.JSlider sizeSlider;
    private org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI titleComponentSelector;
    private javax.swing.JCheckBox topBarBox;
    // End of variables declaration//GEN-END:variables
}
