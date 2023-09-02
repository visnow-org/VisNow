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

package org.visnow.vn.geometries.viewer3d.subwindows;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.border.TitledBorder;
import org.visnow.vn.gui.widgets.ColorEditor;
import org.visnow.vn.gui.widgets.FloatSlider;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI;

/**
 *
 * @author know
 */
public class SubwindowsGUI extends javax.swing.JPanel
{

    protected Params params;
    /**
     * Creates new form SubWindowsPropertiesPanel
     */
    public SubwindowsGUI()
    {
        initComponents();
        widthSlider.addChangeListener(evt -> {
            if (params != null && !widthSlider.getValueIsAdjusting()) {
                params.getRelativeAreaDims()[0] = widthSlider.getValue() / 100f;
                params.fireStateChanged();
            }
        });
        heightSlider.addChangeListener(evt -> {
            if (params != null && !heightSlider.getValueIsAdjusting()) {
                params.getRelativeAreaDims()[1] = heightSlider.getValue() / 100f;
                params.fireStateChanged();
            }
        });
        xOffsetSlider.addChangeListener(evt -> {
            if (params != null && !xOffsetSlider.isAdjusting()) {
                params.getRelativeOffset()[0] = (xOffsetSlider.getVal() / 100);
                params.fireStateChanged();
            }
        });
        yOffsetSlider.addChangeListener(evt -> {
            if (params != null && !yOffsetSlider.isAdjusting()) {
                params.getRelativeOffset()[1] = (-yOffsetSlider.getVal() / 100);
                params.fireStateChanged();
            }
        });
        fontSizeSlider.addChangeListener(evt -> {
            if (params != null && !fontSizeSlider.getValueIsAdjusting())
                params.setRelativeFontHeight(fontSizeSlider.getValue() / 1000f);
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
                params.setLineWidth(lineWidthSlider.getValue() / 30f);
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
        GridBagConstraints gridBagConstraints;

        widthSlider = new JSlider();
        heightSlider = new JSlider();
        presentationPanel = new JPanel();
        fgrColorEditor = new ColorEditor();
        autoColorBox = new JCheckBox();
        bgrColorEditor = new ColorEditor();
        bgrTransparencySlider = new JSlider();
        frameBox = new JCheckBox();
        fillBox = new JCheckBox();
        lineWidthSlider = new JSlider();
        fontSizeSlider = new JSlider();
        autoBgrBox = new JCheckBox();
        topBarBox = new JCheckBox();
        filler1 = new Box.Filler(new Dimension(0, 0), new Dimension(0, 10), new Dimension(0, 32767));
        resetButton = new JButton();
        xOffsetSlider = new FloatSlider();
        yOffsetSlider = new FloatSlider();
        titleComponentSelector = new ComponentFeatureUI(false);

        setMinimumSize(new Dimension(200, 631));
        setOpaque(false);
        setPreferredSize(new Dimension(255, 643));
        setLayout(new GridBagLayout());

        widthSlider.setFont(new Font("SansSerif.plain", 0, 14)); // NOI18N
        widthSlider.setMajorTickSpacing(10);
        widthSlider.setMaximum(50);
        widthSlider.setMinimum(10);
        widthSlider.setMinorTickSpacing(2);
        widthSlider.setPaintLabels(true);
        widthSlider.setPaintTicks(true);
        widthSlider.setBorder(BorderFactory.createTitledBorder(null, "relative window width ", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 14))); // NOI18N
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(widthSlider, gridBagConstraints);

        heightSlider.setFont(new Font("SansSerif.plain", 0, 14)); // NOI18N
        heightSlider.setMajorTickSpacing(10);
        heightSlider.setMaximum(50);
        heightSlider.setMinimum(10);
        heightSlider.setMinorTickSpacing(2);
        heightSlider.setPaintLabels(true);
        heightSlider.setPaintTicks(true);
        heightSlider.setBorder(BorderFactory.createTitledBorder(null, "relative window height", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 14))); // NOI18N
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(heightSlider, gridBagConstraints);

        presentationPanel.setLayout(new GridBagLayout());

        fgrColorEditor.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        fgrColorEditor.setBrightness(100);

        GroupLayout fgrColorEditorLayout = new GroupLayout(fgrColorEditor);
        fgrColorEditor.setLayout(fgrColorEditorLayout);
        fgrColorEditorLayout.setHorizontalGroup(fgrColorEditorLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 156, Short.MAX_VALUE)
        );
        fgrColorEditorLayout.setVerticalGroup(fgrColorEditorLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 19, Short.MAX_VALUE)
        );

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 104;
        gridBagConstraints.anchor = GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new Insets(0, 11, 0, 10);
        presentationPanel.add(fgrColorEditor, gridBagConstraints);

        autoColorBox.setSelected(true);
        autoColorBox.setText("auto fgr color");
        autoColorBox.setPreferredSize(new Dimension(120, 24));
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        presentationPanel.add(autoColorBox, gridBagConstraints);

        bgrColorEditor.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        bgrColorEditor.setBrightness(0);

        GroupLayout bgrColorEditorLayout = new GroupLayout(bgrColorEditor);
        bgrColorEditor.setLayout(bgrColorEditorLayout);
        bgrColorEditorLayout.setHorizontalGroup(bgrColorEditorLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 170, Short.MAX_VALUE)
        );
        bgrColorEditorLayout.setVerticalGroup(bgrColorEditorLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 22, Short.MAX_VALUE)
        );

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 49;
        gridBagConstraints.ipady = 3;
        gridBagConstraints.anchor = GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new Insets(2, 0, 0, 7);
        presentationPanel.add(bgrColorEditor, gridBagConstraints);

        bgrTransparencySlider.setBorder(BorderFactory.createTitledBorder(null, "opacity", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog.plain", 1, 12))); // NOI18N
        bgrTransparencySlider.setMaximumSize(new Dimension(32767, 70));
        bgrTransparencySlider.setMinimumSize(new Dimension(100, 55));
        bgrTransparencySlider.setPreferredSize(new Dimension(250, 59));
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 243;
        gridBagConstraints.anchor = GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(6, 6, 0, 6);
        presentationPanel.add(bgrTransparencySlider, gridBagConstraints);

        frameBox.setText("draw frame");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        presentationPanel.add(frameBox, gridBagConstraints);

        fillBox.setSelected(true);
        fillBox.setText("fill area");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        presentationPanel.add(fillBox, gridBagConstraints);

        lineWidthSlider.setMajorTickSpacing(10);
        lineWidthSlider.setMinorTickSpacing(5);
        lineWidthSlider.setPaintTicks(true);
        lineWidthSlider.setValue(20);
        lineWidthSlider.setBorder(BorderFactory.createTitledBorder(null, "line width", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 14))); // NOI18N
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        presentationPanel.add(lineWidthSlider, gridBagConstraints);

        fontSizeSlider.setFont(new Font("Dialog", 0, 10)); // NOI18N
        fontSizeSlider.setMajorTickSpacing(5);
        fontSizeSlider.setMaximum(25);
        fontSizeSlider.setMinorTickSpacing(1);
        fontSizeSlider.setPaintTicks(true);
        fontSizeSlider.setBorder(BorderFactory.createTitledBorder(null, "font size", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 14))); // NOI18N
        fontSizeSlider.setMinimumSize(new Dimension(100, 55));
        fontSizeSlider.setName(""); // NOI18N
        fontSizeSlider.setPreferredSize(new Dimension(200, 59));
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        presentationPanel.add(fontSizeSlider, gridBagConstraints);

        autoBgrBox.setSelected(true);
        autoBgrBox.setText("auto bgr color");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        presentationPanel.add(autoBgrBox, gridBagConstraints);

        topBarBox.setSelected(true);
        topBarBox.setText("draw top bar");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        presentationPanel.add(topBarBox, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(presentationPanel, gridBagConstraints);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.weighty = 0.6;
        add(filler1, gridBagConstraints);

        resetButton.setText("reset windows");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(resetButton, gridBagConstraints);

        xOffsetSlider.setBorder(BorderFactory.createTitledBorder(null, "x offset", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 16))); // NOI18N
        xOffsetSlider.setFont(new Font("Dialog", 0, 16)); // NOI18N
        xOffsetSlider.setMax(5.0F);
        xOffsetSlider.setMin(-5.0F);
        xOffsetSlider.setShowingFields(false);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(xOffsetSlider, gridBagConstraints);

        yOffsetSlider.setBorder(BorderFactory.createTitledBorder(null, "y offset", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 16))); // NOI18N
        yOffsetSlider.setFont(new Font("Dialog", 0, 16)); // NOI18N
        yOffsetSlider.setMax(5.0F);
        yOffsetSlider.setMin(-5.0F);
        yOffsetSlider.setShowingFields(false);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(yOffsetSlider, gridBagConstraints);

        titleComponentSelector.setBorder(BorderFactory.createTitledBorder(null, "window title from component", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("SansSerif.plain", 0, 16))); // NOI18N
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(titleComponentSelector, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    public void setParams(Params params)
    {
        autoBgrBox.setSelected(params.isAutoBgr());
        autoColorBox.setSelected(params.isAutoColor());
        bgrColorEditor.setColor(params.getBgrColor());
        bgrTransparencySlider.setValue((int)(100 * params.getBgrOpacity()));
        fgrColorEditor.setColor(params.getFgrColor());
        fillBox.setSelected(params.isFillArea());
        frameBox.setSelected(params.isDrawFrame());
        fontSizeSlider.setValue((int)(1000 * params.getRelativeFontHeight()));
        heightSlider.setValue((int)(100 * params.getRelativeAreaHeight()));
        widthSlider.setValue((int)(100 * params.getRelativeAreaWidth()));
        lineWidthSlider.setValue((int)(100 * params.getLineWidth()));
        this.params = params;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JCheckBox autoBgrBox;
    private JCheckBox autoColorBox;
    private ColorEditor bgrColorEditor;
    private JSlider bgrTransparencySlider;
    private ColorEditor fgrColorEditor;
    private JCheckBox fillBox;
    private Box.Filler filler1;
    private JSlider fontSizeSlider;
    private JCheckBox frameBox;
    private JSlider heightSlider;
    private JSlider lineWidthSlider;
    private JPanel presentationPanel;
    private JButton resetButton;
    private ComponentFeatureUI titleComponentSelector;
    private JCheckBox topBarBox;
    private JSlider widthSlider;
    private FloatSlider xOffsetSlider;
    private FloatSlider yOffsetSlider;
    // End of variables declaration//GEN-END:variables
}
