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
package pl.edu.icm.visnow.geometries.interactiveGlyphs;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams.*;
import pl.edu.icm.visnow.gui.widgets.FloatSlider;
import pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.ExtendedFloatSubRangeSlider;
import pl.edu.icm.visnow.gui.widgets.UnboundedRoller.UnboundedRoller;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;

/**
 *
 * @author know
 */
public class InteractiveGlyphGUI extends javax.swing.JPanel
{
    InteractiveGlyphParams params;
    protected int axis = 2;
    protected float scaleFactor = 1;
    protected float[][] colors = InteractiveGlyphParams.DARK_COLORS;
    protected Color wColor = new Color(colors[0][0], colors[0][1], colors[0][2]);
    protected Color uColor = new Color(colors[1][0], colors[1][1], colors[1][2]);
    protected Color vColor = new Color(colors[2][0], colors[2][1], colors[2][2]);
    /**
     * Creates new form SimplePlanarSliceGUI
     */
    public InteractiveGlyphGUI()
    {
        initComponents();
        uRoller.addFloatValueModificationListener(new FloatValueModificationListener()
        {
            @Override
            public void floatValueChanged(FloatValueModificationEvent e)
            {
                params.setAdjusting(uRoller.isAdjusting() ? 0 : -1);
                params.setRotation(new float[] {uRoller.getValue(), 
                                                vRoller.getValue(), 
                                                wRoller.getValue()});
            }
        });
        vRoller.addFloatValueModificationListener(new FloatValueModificationListener()
        {
            @Override
            public void floatValueChanged(FloatValueModificationEvent e)
            {
                params.setAdjusting(vRoller.isAdjusting() ? 1 : -1);
                params.setRotation(new float[] {uRoller.getValue(), 
                                                vRoller.getValue(), 
                                                wRoller.getValue()});
            }
        });
        wRoller.addFloatValueModificationListener(new FloatValueModificationListener()
        {
            @Override
            public void floatValueChanged(FloatValueModificationEvent e)
            {
                params.setAdjusting(wRoller.isAdjusting() ? 2 : -1);
                params.setRotation(new float[] {uRoller.getValue(), 
                                                vRoller.getValue(), 
                                                wRoller.getValue()});
            }
        });
        rangePanel.setVisible(false);
        Color bgr = this.getBackground();
        float[] bgrF = new float[4];
        colors = InteractiveGlyphParams.DARK_COLORS;
        bgr.getColorComponents(bgrF);
        if (bgrF[0] + bgrF[1] + bgrF[2] < 1.5)
            colors = InteractiveGlyphParams.LIGHT_COLORS;
        wColor = new Color(colors[0][0], colors[0][1], colors[0][2]);
        uColor = new Color(colors[1][0], colors[1][1], colors[1][2]);
        vColor = new Color(colors[2][0], colors[2][1], colors[2][2]);
        uRoller.setBackground(uColor);
        vRoller.setBackground(vColor);
        wRoller.setBackground(wColor);
        uSlider.setBorder(BorderFactory.createLineBorder(uColor, 2));
        vSlider.setBorder(BorderFactory.createLineBorder(vColor, 2));
        wSlider.setBorder(BorderFactory.createLineBorder(wColor, 2));
        uRSlider.setBorder(BorderFactory.createLineBorder(uColor, 2));
        vRSlider.setBorder(BorderFactory.createLineBorder(vColor, 2));
        wRSlider.setBorder(BorderFactory.createLineBorder(wColor, 2));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        GridBagConstraints gridBagConstraints;

        buttonGroup1 = new ButtonGroup();
        axesPanel = new JPanel();
        xButton = new JRadioButton();
        yButton = new JRadioButton();
        zButton = new JRadioButton();
        jPanel1 = new JPanel();
        uRoller = new UnboundedRoller();
        vRoller = new UnboundedRoller();
        wRoller = new UnboundedRoller();
        glyphScaleSlider = new JSlider();
        jTabbedPane1 = new JTabbedPane();
        centerPanel = new JPanel();
        jPanel3 = new JPanel();
        uSlider = new FloatSlider();
        vSlider = new FloatSlider();
        wSlider = new FloatSlider();
        radiusPanel = new JPanel();
        uRSlider = new FloatSlider();
        vRSlider = new FloatSlider();
        wRSlider = new FloatSlider();
        rangePanel = new JPanel();
        uRangeSlider = new ExtendedFloatSubRangeSlider();
        vRangeSlider = new ExtendedFloatSubRangeSlider();
        wRangeSlider = new ExtendedFloatSubRangeSlider();
        jPanel8 = new JPanel();
        resetButton = new JButton();
        hideGlyphBox = new JCheckBox();

        setPreferredSize(new Dimension(220, 844));
        setLayout(new GridBagLayout());

        axesPanel.setBorder(BorderFactory.createTitledBorder(null, "initial orientation", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", 0, 12))); // NOI18N
        axesPanel.setLayout(new GridLayout(1, 0));

        buttonGroup1.add(xButton);
        xButton.setText("x"); // NOI18N
        xButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                xButtonActionPerformed(evt);
            }
        });
        axesPanel.add(xButton);

        buttonGroup1.add(yButton);
        yButton.setText("y"); // NOI18N
        yButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                yButtonActionPerformed(evt);
            }
        });
        axesPanel.add(yButton);

        buttonGroup1.add(zButton);
        zButton.setSelected(true);
        zButton.setText("z"); // NOI18N
        zButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                zButtonActionPerformed(evt);
            }
        });
        axesPanel.add(zButton);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        add(axesPanel, gridBagConstraints);

        jPanel1.setBorder(BorderFactory.createTitledBorder(null, "rotations", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", 0, 12))); // NOI18N
        jPanel1.setMinimumSize(new Dimension(190, 37));
        jPanel1.setPreferredSize(new Dimension(610, 407));
        jPanel1.setLayout(new GridBagLayout());

        uRoller.setBackground(uColor);
        uRoller.setMinimumSize(new Dimension(60, 20));
        uRoller.setPreferredSize(new Dimension(200, 30));
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(1, 3, 1, 3);
        jPanel1.add(uRoller, gridBagConstraints);

        vRoller.setBackground(vColor);
        vRoller.setMinimumSize(new Dimension(60, 20));
        vRoller.setName(""); // NOI18N
        vRoller.setPreferredSize(new Dimension(200, 30));
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(1, 3, 1, 3);
        jPanel1.add(vRoller, gridBagConstraints);

        wRoller.setBackground(wColor);
        wRoller.setMinimumSize(new Dimension(60, 20));
        wRoller.setName(""); // NOI18N
        wRoller.setPreferredSize(new Dimension(200, 30));
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(1, 3, 1, 3);
        jPanel1.add(wRoller, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new Insets(4, 0, 4, 0);
        add(jPanel1, gridBagConstraints);

        glyphScaleSlider.setBorder(BorderFactory.createTitledBorder(null, "scaling", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", 0, 12))); // NOI18N
        glyphScaleSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                glyphScaleSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(glyphScaleSlider, gridBagConstraints);

        centerPanel.setLayout(new GridBagLayout());

        jPanel3.setBorder(BorderFactory.createTitledBorder(null, "translations", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", 0, 12))); // NOI18N
        jPanel3.setLayout(new GridBagLayout());

        uSlider.setBorder(BorderFactory.createLineBorder(uColor, 2));
        uSlider.setMin(-1.0F);
        uSlider.setShowingFields(false);
        uSlider.setVal(0.0F);
        uSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                uSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(2, 2, 2, 2);
        jPanel3.add(uSlider, gridBagConstraints);

        vSlider.setBorder(BorderFactory.createLineBorder(vColor, 2));
        vSlider.setMin(-1.0F);
        vSlider.setShowingFields(false);
        vSlider.setVal(0.0F);
        vSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                vSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(2, 2, 2, 2);
        jPanel3.add(vSlider, gridBagConstraints);

        wSlider.setBorder(BorderFactory.createLineBorder(wColor, 2));
        wSlider.setMin(-1.0F);
        wSlider.setShowingFields(false);
        wSlider.setVal(0.0F);
        wSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                wSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(2, 2, 2, 2);
        jPanel3.add(wSlider, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(0, 0, 4, 0);
        centerPanel.add(jPanel3, gridBagConstraints);

        radiusPanel.setBorder(BorderFactory.createTitledBorder(null, "axes scaling", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", 0, 12))); // NOI18N
        radiusPanel.setLayout(new GridBagLayout());

        uRSlider.setBorder(new LineBorder(uColor, 2, true));
        uRSlider.setShowingFields(false);
        uRSlider.setVal(0.0F);
        uRSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                uRSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(2, 2, 2, 2);
        radiusPanel.add(uRSlider, gridBagConstraints);

        vRSlider.setBorder(BorderFactory.createLineBorder(vColor, 2));
        vRSlider.setShowingFields(false);
        vRSlider.setVal(0.0F);
        vRSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                vRSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(2, 2, 2, 2);
        radiusPanel.add(vRSlider, gridBagConstraints);

        wRSlider.setBorder(new LineBorder(wColor, 2, true));
        wRSlider.setShowingFields(false);
        wRSlider.setVal(0.0F);
        wRSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                wRSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(2, 2, 2, 2);
        radiusPanel.add(wRSlider, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(radiusPanel, gridBagConstraints);

        jTabbedPane1.addTab("center/radius", centerPanel);

        rangePanel.setLayout(new GridBagLayout());

        uRangeSlider.setBorder(BorderFactory.createLineBorder(new Color(204, 0, 102)));
        uRangeSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                uRangeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        rangePanel.add(uRangeSlider, gridBagConstraints);

        vRangeSlider.setBorder(BorderFactory.createLineBorder(new Color(51, 102, 255)));
        vRangeSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                vRangeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new Insets(3, 0, 3, 0);
        rangePanel.add(vRangeSlider, gridBagConstraints);

        wRangeSlider.setBorder(BorderFactory.createLineBorder(new Color(0, 204, 0)));
        wRangeSlider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evt) {
                wRangeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        rangePanel.add(wRangeSlider, gridBagConstraints);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        rangePanel.add(jPanel8, gridBagConstraints);

        jTabbedPane1.addTab("range", rangePanel);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(jTabbedPane1, gridBagConstraints);
        jTabbedPane1.getAccessibleContext().setAccessibleName("center/radius");

        resetButton.setText("reset");
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                resetButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        add(resetButton, gridBagConstraints);

        hideGlyphBox.setText("hide glyph");
        hideGlyphBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                hideGlyphBoxActionPerformed(evt);
            }
        });
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(hideGlyphBox, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void xButtonActionPerformed(ActionEvent evt)//GEN-FIRST:event_xButtonActionPerformed
    {//GEN-HEADEREND:event_xButtonActionPerformed
        setAxis();
    }//GEN-LAST:event_xButtonActionPerformed

    private void yButtonActionPerformed(ActionEvent evt)//GEN-FIRST:event_yButtonActionPerformed
    {//GEN-HEADEREND:event_yButtonActionPerformed
        setAxis();
    }//GEN-LAST:event_yButtonActionPerformed

    private void zButtonActionPerformed(ActionEvent evt)//GEN-FIRST:event_zButtonActionPerformed
    {//GEN-HEADEREND:event_zButtonActionPerformed
        setAxis();
    }//GEN-LAST:event_zButtonActionPerformed

    private void wSliderStateChanged(ChangeEvent evt)//GEN-FIRST:event_wSliderStateChanged
    {//GEN-HEADEREND:event_wSliderStateChanged
        
        params.setAdjusting(wSlider.isAdjusting() ? 5 : -1);
        params.setShiftW(wSlider.getVal());
        if (wSlider.isAdjusting())
            return;
        float s = wSlider.getVal();
        wSlider.setMin(wSlider.getMin() - s);
        wSlider.setMax(wSlider.getMax() - s);
        wSlider.setVal(0);
    }//GEN-LAST:event_wSliderStateChanged

    private void glyphScaleSliderStateChanged(ChangeEvent evt)//GEN-FIRST:event_glyphScaleSliderStateChanged
    {//GEN-HEADEREND:event_glyphScaleSliderStateChanged
        params.setScale(scaleFactor * (float)Math.exp((glyphScaleSlider.getValue() - 60) / 20.f));
    }//GEN-LAST:event_glyphScaleSliderStateChanged

    private void uSliderStateChanged(ChangeEvent evt) {//GEN-FIRST:event_uSliderStateChanged
        params.setAdjusting(uSlider.isAdjusting() ? 3 : -1); 
        params.setShiftU(uSlider.getVal());
        if (uSlider.isAdjusting())
            return;
        float s = uSlider.getVal();
        uSlider.setMin(uSlider.getMin() - s);
        uSlider.setMax(uSlider.getMax() - s);
        uSlider.setVal(0);
    }//GEN-LAST:event_uSliderStateChanged

    private void vSliderStateChanged(ChangeEvent evt) {//GEN-FIRST:event_vSliderStateChanged
        params.setAdjusting(vSlider.isAdjusting() ? 4 : -1);
        params.setShiftV(vSlider.getVal());
        if (vSlider.isAdjusting())
            return;
        float s = vSlider.getVal();
        vSlider.setMin(vSlider.getMin() - s);
        vSlider.setMax(vSlider.getMax() - s);
        vSlider.setVal(0);
    }//GEN-LAST:event_vSliderStateChanged

    private void uRSliderStateChanged(ChangeEvent evt) {//GEN-FIRST:event_uRSliderStateChanged
        params.setAdjusting(uRSlider.isAdjusting() ? 6 : -1);
        params.setuScale(uRSlider.getVal());
    }//GEN-LAST:event_uRSliderStateChanged

    private void vRSliderStateChanged(ChangeEvent evt) {//GEN-FIRST:event_vRSliderStateChanged
        params.setAdjusting(vRSlider.isAdjusting() ? 7 : -1);
        params.setvScale(vRSlider.getVal());
    }//GEN-LAST:event_vRSliderStateChanged

    private void wRSliderStateChanged(ChangeEvent evt) {//GEN-FIRST:event_wRSliderStateChanged
        params.setAdjusting(wRSlider.isAdjusting() ? 8 : -1);
        params.setwScale(wRSlider.getVal());
    }//GEN-LAST:event_wRSliderStateChanged

    private void uRangeSliderStateChanged(ChangeEvent evt)//GEN-FIRST:event_uRangeSliderStateChanged
    {//GEN-HEADEREND:event_uRangeSliderStateChanged
        params.setAdjusting(uRangeSlider.isAdjusting() ? 3 : -1);
        params.setuScale((uRangeSlider.getUp() - uRangeSlider.getLow()) / 2);
        uRSlider.setVal(params.getuScale());
        params.setShiftU((uRangeSlider.getUp() + uRangeSlider.getLow()) / 2);
        params.setActive(true);
    }//GEN-LAST:event_uRangeSliderStateChanged

    private void vRangeSliderStateChanged(ChangeEvent evt)//GEN-FIRST:event_vRangeSliderStateChanged
    {//GEN-HEADEREND:event_vRangeSliderStateChanged
        params.setAdjusting(vRangeSlider.isAdjusting() ? 4 : -1);
        params.setvScale((vRangeSlider.getUp() - vRangeSlider.getLow()) / 2);
        vRSlider.setVal(params.getvScale());
        params.setShiftV((vRangeSlider.getUp() + vRangeSlider.getLow()) / 2);
        params.setActive(true);
    }//GEN-LAST:event_vRangeSliderStateChanged

    private void wRangeSliderStateChanged(ChangeEvent evt)//GEN-FIRST:event_wRangeSliderStateChanged
    {//GEN-HEADEREND:event_wRangeSliderStateChanged
        params.setAdjusting(wRangeSlider.isAdjusting() ? 5 : -1);
        params.setwScale((wRangeSlider.getUp() - wRangeSlider.getLow()) / 2);
        wRSlider.setVal(params.getwScale());
        params.setShiftW((wRangeSlider.getUp() + wRangeSlider.getLow()) / 2);
        params.setActive(true);
    }//GEN-LAST:event_wRangeSliderStateChanged

    private void hideGlyphBoxActionPerformed(ActionEvent evt) {//GEN-FIRST:event_hideGlyphBoxActionPerformed
        params.setShow(!hideGlyphBox.isSelected());
    }//GEN-LAST:event_hideGlyphBoxActionPerformed

    private void resetButtonActionPerformed(ActionEvent evt) {//GEN-FIRST:event_resetButtonActionPerformed
        params.reset();
    }//GEN-LAST:event_resetButtonActionPerformed

    private void updateSliderValues()
    {
        uRSlider.setVal(params.getuScale());
        vRSlider.setVal(params.getvScale());
        wRSlider.setVal(params.getwScale());
//        uRangeSlider.setLowUp(params.shiftU - params.getuScale() , params.shiftU + params.getuScale());
//        vRangeSlider.setLowUp(params.shiftU - params.getvScale() , params.shiftU + params.getvScale());
//        wRangeSlider.setLowUp(params.shiftU - params.getwScale() , params.shiftU + params.getwScale());
    }
    
    public void updateOrigSliderBounds(boolean resetVal)
    {
        uSlider.setMinMax(params.getuMinMax()[0], params.getuMinMax()[1]);
        vSlider.setMinMax(params.getvMinMax()[0], params.getvMinMax()[1]);
        wSlider.setMinMax(params.getwMinMax()[0], params.getwMinMax()[1]);
        uRSlider.setMinMax(0, Math.max(Math.abs(params.getuMinMax()[1]),Math.abs(params.getuMinMax()[1])));
        vRSlider.setMinMax(0, Math.max(Math.abs(params.getvMinMax()[1]),Math.abs(params.getvMinMax()[1])));
        wRSlider.setMinMax(0, Math.max(Math.abs(params.getwMinMax()[1]),Math.abs(params.getwMinMax()[1])));
//        uRangeSlider.setMinMax(params.getuMinMax()[0], params.getuMinMax()[1]);
//        vRangeSlider.setMinMax(params.getvMinMax()[0], params.getvMinMax()[1]);
//        wRangeSlider.setMinMax(params.getwMinMax()[0], params.getwMinMax()[1]);
        if (resetVal) {
            uSlider.setVal((params.getuMinMax()[0] + params.getuMinMax()[1]) / 2);
            vSlider.setVal((params.getvMinMax()[0] + params.getvMinMax()[1]) / 2);
            wSlider.setVal((params.getwMinMax()[0] + params.getwMinMax()[1]) / 2);
            uRSlider.setVal(uRSlider.getMax() / 2);
            vRSlider.setVal(vRSlider.getMax() / 2);
            wRSlider.setVal(wRSlider.getMax() / 2);
//            uRangeSlider.setLowUp(params.getuMinMax()[0], params.getuMinMax()[1]);
//            vRangeSlider.setLowUp(params.getvMinMax()[0], params.getvMinMax()[1]);
//            wRangeSlider.setLowUp(params.getwMinMax()[0], params.getwMinMax()[1]);
        }
        scaleFactor = (params.getuMinMax()[1] + params.getvMinMax()[1] + params.getwMinMax()[1]) / 3;
        glyphScaleSlider.setValue(60);
        params.setScale(scaleFactor);
    }
    
    public void clearRotationRollers()
    {
        uRoller.setValue(0);
        vRoller.setValue(0);
        wRoller.setValue(0);
    }

    private void setAxis()
    {
        if (xButton.isSelected())
            axis = 0;
        else if (yButton.isSelected())
            axis = 1;
        else if (zButton.isSelected())
            axis = 2;
        params.setActive(false);
        wSlider.setVal(0);
        updateOrigSliderBounds(true);
        clearRotationRollers();
        params.setActive(true);
        params.setAxis(axis);
    }

    public void setParams(InteractiveGlyphParams params)
    {
        this.params = params;
        params.setGUI(this);
        updateWidgetVisibility();
    }
    
    public void updateWidgetVisibility()
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                int dim = params.getDimension();
                int vis = params.getVisibleWidgets();
                uRoller.setVisible((vis & U_ROT_VIS) != 0 && dim == 3);
                vRoller.setVisible((vis & V_ROT_VIS) != 0 && dim == 3);
                wRoller.setVisible((vis & W_ROT_VIS) != 0);
                uSlider.setVisible((vis & U_TRANS_VIS) != 0);
                vSlider.setVisible((vis & V_TRANS_VIS) != 0);
                wSlider.setVisible((vis & W_TRANS_VIS) != 0 && dim == 3);
                uRSlider.setVisible((vis & U_RAD_VIS) != 0);
                vRSlider.setVisible((vis & V_RAD_VIS) != 0);
                wRSlider.setVisible((vis & W_RAD_VIS) != 0 && dim == 3);
                rangePanel.setVisible((vis & (U_RANGE_VIS | V_RANGE_VIS | W_RANGE_VIS)) != 0);
                uRangeSlider.setVisible((vis & U_RANGE_VIS) != 0);
                vRangeSlider.setVisible((vis & V_RANGE_VIS) != 0);
                wRangeSlider.setVisible((vis & W_RANGE_VIS) != 0 && dim == 3);
                glyphScaleSlider.setVisible((vis & SCALE_VIS) != 0);
                axesPanel.setVisible((vis & AXES_VIS) != 0);
                xButton.setVisible((vis & X_AXIS_VIS) != 0);
                yButton.setVisible((vis & Y_AXIS_VIS) != 0);
                zButton.setVisible(dim == 3 && (vis & Z_AXIS_VIS) != 0);
                radiusPanel.setVisible((vis & (U_RAD_VIS | V_RAD_VIS | W_RAD_VIS)) != 0);
                zButton.setVisible(dim == 3);
            }
        });
        int dim = params.getDimension();
        int vis = params.getVisibleWidgets();
        uRoller.setVisible((vis & U_ROT_VIS) != 0 && dim == 3);
        vRoller.setVisible((vis & V_ROT_VIS) != 0 && dim == 3);
        wRoller.setVisible((vis & W_ROT_VIS) != 0);
        uSlider.setVisible((vis & U_TRANS_VIS) != 0);
        vSlider.setVisible((vis & V_TRANS_VIS) != 0);
        wSlider.setVisible((vis & W_TRANS_VIS) != 0 && dim == 3);
        uRSlider.setVisible((vis & U_RAD_VIS) != 0);
        vRSlider.setVisible((vis & V_RAD_VIS) != 0);
        wRSlider.setVisible((vis & W_RAD_VIS) != 0 && dim == 3);
        rangePanel.setVisible((vis & (U_RANGE_VIS | V_RANGE_VIS | W_RANGE_VIS)) != 0);
        uRangeSlider.setVisible((vis & U_RANGE_VIS) != 0);
        vRangeSlider.setVisible((vis & V_RANGE_VIS) != 0);
        wRangeSlider.setVisible((vis & W_RANGE_VIS) != 0 && dim == 3);
        glyphScaleSlider.setVisible((vis & SCALE_VIS) != 0);
        axesPanel.setVisible((vis & AXES_VIS) != 0);
        xButton.setVisible((vis & X_AXIS_VIS) != 0);
        yButton.setVisible((vis & Y_AXIS_VIS) != 0);
        zButton.setVisible(dim == 3 && (vis & Z_AXIS_VIS) != 0);
        radiusPanel.setVisible((vis & (U_RAD_VIS | V_RAD_VIS | W_RAD_VIS)) != 0);
        zButton.setVisible(dim == 3);
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    protected JPanel axesPanel;
    protected ButtonGroup buttonGroup1;
    protected JPanel centerPanel;
    protected JSlider glyphScaleSlider;
    protected JCheckBox hideGlyphBox;
    protected JPanel jPanel1;
    protected JPanel jPanel3;
    protected JPanel jPanel8;
    protected JTabbedPane jTabbedPane1;
    protected JPanel radiusPanel;
    protected JPanel rangePanel;
    protected JButton resetButton;
    protected FloatSlider uRSlider;
    protected ExtendedFloatSubRangeSlider uRangeSlider;
    protected UnboundedRoller uRoller;
    protected FloatSlider uSlider;
    protected FloatSlider vRSlider;
    protected ExtendedFloatSubRangeSlider vRangeSlider;
    protected UnboundedRoller vRoller;
    protected FloatSlider vSlider;
    protected FloatSlider wRSlider;
    protected ExtendedFloatSubRangeSlider wRangeSlider;
    protected UnboundedRoller wRoller;
    protected FloatSlider wSlider;
    protected JRadioButton xButton;
    protected JRadioButton yButton;
    protected JRadioButton zButton;
    // End of variables declaration//GEN-END:variables
}
