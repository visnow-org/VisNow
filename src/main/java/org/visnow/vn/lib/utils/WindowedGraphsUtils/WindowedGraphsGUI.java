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

package org.visnow.vn.lib.utils.WindowedGraphsUtils;

import java.awt.Color;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.lib.utils.interpolation.SubsetGeometryComponents.*;
import static org.visnow.vn.lib.utils.WindowedGraphsUtils.WindowedGraphShared.*;

/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling)
 */
public class WindowedGraphsGUI extends javax.swing.JPanel
{
    protected DataContainerSchema lastFieldSchema = null;
    protected DataContainerSchema inFieldSchema = null;
    protected Parameters params = null;
    protected int[] indices = null;
    protected Color bgrColor = Color.BLACK;
    protected Color[] defaultColors = new Color[]{
        new Color(1.f, .5f, .5f), new Color(1.f, 1.f, .5f), new Color(.5f, 1.f, .5f),
        new Color(.5f, 1.f, 1.f), new Color(.5f, .5f, 1.f), new Color(1.f, .5f, 1.f),
        new Color(.8f, .8f, .8f)};
    protected String[] selectedComponents = new String[] {};

    /**
     * Creates new form GUI
     */
    public WindowedGraphsGUI()
    {
        initComponents();
        refreshButton.addChangeListener(evt -> {            
            if (params != null)
                params.set(REFRESH, true);
        });
        timeSlider.addChangeListener(evt -> {    
            if (params != null)
                params.set(TIME, timeSlider.getVal());
        });
        argumentRangeSlider.addChangeListener(evt -> {  
            if (params != null && !argumentRangeSlider.isAdjusting()) {
                float t0 = argumentRangeSlider.getBottomValue();
                float t1 = argumentRangeSlider.getTopValue();
                float v = (float).01 * (argumentRangeSlider.getMaximum() - argumentRangeSlider.getMinimum());
                if (t1 - t0 < .01 * v)
                {
                    float t = t0 + t1;
                    t1 = (t + v) / 2;
                    t0 = (t - v) / 2;
                }
                params.set(ARGUMENT_RANGE, new float[] {t0, t1});
            }   
        });          
        argumentSelector.addActionListener(evt -> {                                                      
            if (params != null)
                 params.set(ARGUMENT, (String) argumentSelector.getSelectedItem());
        });     
        pointCloudsBox.addActionListener(evt -> {      
            if (params != null)
                params.set(POINT_CLOUD, pointCloudsBox.isSelected());
        });     
    }

    private boolean skip(DataArraySchema da)
    {
        if (!da.isNumeric())
            return true;
        String name = da.getName();
        return (name.equalsIgnoreCase(NODE_POSITIONS) ||
                name.equalsIgnoreCase(INDEX_COORDS));
    }

    public void setInField(Field inField)
    {
        inFieldSchema = inField.getSchema();
        params.setActive(false);
        ArrayList<String> argNames = new ArrayList<>();
        argNames.add("index");
        int trueNSpace = inField.getTrueNSpace();
        if (!inField.hasCoords()) {
            float[][] affine = ((RegularField)inField).getAffine();
            int[] dims = ((RegularField)inField).getDims();
            boolean[] essential = {false, false, false};
            for (int i = 0; i < dims.length; i++)
                for (int j = 0; j < 3; j++)
                    essential[j] |= (affine[i][j] != 0);
            for (int i = 0; i < essential.length; i++)
                if (essential[i])
                    argNames.add(inField.getAxesNames()[i]);
        }
        else {
            argNames.add("x");
            if (trueNSpace < 0 || trueNSpace > 1)
                argNames.add("y");
            if (trueNSpace < 0 || trueNSpace > 2)
                argNames.add("z");
        }
        if (lastFieldSchema == null || inFieldSchema == null ||
            !inFieldSchema.isCompatibleWith(lastFieldSchema, true)) {
            if (inField instanceof RegularField && ((RegularField)inField).getDimNum() > 1 ||
                inField instanceof IrregularField && !((IrregularField)inField).hasCells1D())
                pointCloudsBox.setSelected(true);
            for (int i = 0; i < inFieldSchema.getNComponents(); i++) {
                DataArraySchema dta = inFieldSchema.getComponentSchema(i);
                if (!skip(dta) && dta.getVectorLength() == 1)
                    argNames.add(dta.getName());
            }
            String[] argNamesArray = new String[argNames.size()];
            int lineCoord = -1;
            int previousArg = -1;
            for (int i = 0; i < argNames.size(); i++) {
                String argName = argNamesArray[i] = argNames.get(i);
                if (argName.equalsIgnoreCase(LINE_SLICE_COORDS))
                    lineCoord = i;
                if (argName.equalsIgnoreCase(params.get(ARGUMENT)))
                     previousArg = i;
            }

            argumentSelector.setModel(new DefaultComboBoxModel(argNamesArray));
            if (previousArg >= 0)
                argumentSelector.setSelectedIndex(previousArg);
            else if (lineCoord >= 0)
                argumentSelector.setSelectedIndex(lineCoord);
            else
                argumentSelector.setSelectedIndex(0);
            params.set(ARGUMENT, argNamesArray[argumentSelector.getSelectedIndex()]);
            
//            componentDisplayController.setDisplayParams(inField);
//            float[] timeRange = componentDisplayController.getTimeRange();
//            setTimeRange(timeRange[0], timeRange[1]);
        }
        params.setActive(true);
    }

    /**
     * Set the value of params
     *
     * @param params new value of params
     */
    public void setParams(Parameters params)
    {
        this.params = params;
//        componentDisplayController.setDisplayParams(params.get(DATA));
    }


    public void requestArgument(String str)
    {
        argumentSelector.setSelectedItem(str);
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

        buttonGroup1 = new javax.swing.ButtonGroup();
        componentDisplayController = new org.visnow.vn.lib.utils.WindowedGraphsUtils.ComponentDisplayController();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        argumentSelector = new javax.swing.JComboBox();
        argumentRangeSlider = new org.visnow.vn.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider();
        pointCloudsBox = new javax.swing.JCheckBox();
        timeSlider = new org.visnow.vn.gui.widgets.FloatSlider();
        refreshButton = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();

        setBackground(new java.awt.Color(204, 204, 204));
        setMinimumSize(new java.awt.Dimension(180, 600));
        setPreferredSize(new java.awt.Dimension(230, 700));
        setLayout(new java.awt.GridBagLayout());

        componentDisplayController.setName("componentDisplayController"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.0;
        add(componentDisplayController, gridBagConstraints);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("argument (x-axis)"));
        jPanel1.setMinimumSize(new java.awt.Dimension(200, 80));
        jPanel1.setName("jPanel1"); // NOI18N
        jPanel1.setPreferredSize(new java.awt.Dimension(250, 85));
        jPanel1.setRequestFocusEnabled(false);
        jPanel1.setLayout(new java.awt.GridBagLayout());

        jLabel3.setText("variable"); // NOI18N
        jLabel3.setName("jLabel3"); // NOI18N
        jPanel1.add(jLabel3, new java.awt.GridBagConstraints());

        argumentSelector.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "index", "x", "y", "z" }));
        argumentSelector.setName("argumentSelector"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel1.add(argumentSelector, gridBagConstraints);

        argumentRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "displayed argument range", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif.plain", 0, 14))); // NOI18N
        argumentRangeSlider.setFont(new java.awt.Font("SansSerif.plain", 0, 16)); // NOI18N
        argumentRangeSlider.setMinimumSize(new java.awt.Dimension(60, 60));
        argumentRangeSlider.setName("argumentRangeSlider"); // NOI18N
        argumentRangeSlider.setPaintLabels(true);
        argumentRangeSlider.setPaintTicks(true);
        argumentRangeSlider.setPreferredSize(new java.awt.Dimension(200, 85));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        jPanel1.add(argumentRangeSlider, gridBagConstraints);

        pointCloudsBox.setText("show data as point clouds");
        pointCloudsBox.setName("pointCloudsBox"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(0, 1, 0, 0);
        jPanel1.add(pointCloudsBox, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(jPanel1, gridBagConstraints);

        timeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder("time"));
        timeSlider.setMaximumSize(new java.awt.Dimension(300, 80));
        timeSlider.setMinimumSize(new java.awt.Dimension(170, 64));
        timeSlider.setName("timeSlider"); // NOI18N
        timeSlider.setPreferredSize(new java.awt.Dimension(200, 64));
        timeSlider.setShowingFields(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(timeSlider, gridBagConstraints);

        refreshButton.setText("refresh");
        refreshButton.setName("refreshButton"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        add(refreshButton, gridBagConstraints);

        jPanel2.setName("jPanel2"); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 3.0;
        add(jPanel2, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents


    private void updateComponentTable()
    {
//        if (params != null)
//            params.set(DATA, componentDisplayController.getDisplayedData());
//        float[] timeRange = componentDisplayController.getTimeRange();
//        setTimeRange(timeRange[0], timeRange[1]);
    }

    public void setTimeRange(float startTime, float endTime)
    {
        if (startTime < endTime) {
            timeSlider.setEnabled(true);
            timeSlider.setMinMax(startTime, endTime);
        }
        else
            timeSlider.setEnabled(false);
    }

    public void updateEffectiveBgrColor()
    {
        componentDisplayController.repaint();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private org.visnow.vn.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider argumentRangeSlider;
    private javax.swing.JComboBox argumentSelector;
    private javax.swing.ButtonGroup buttonGroup1;
    private org.visnow.vn.lib.utils.WindowedGraphsUtils.ComponentDisplayController componentDisplayController;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JCheckBox pointCloudsBox;
    private javax.swing.JButton refreshButton;
    private org.visnow.vn.gui.widgets.FloatSlider timeSlider;
    // End of variables declaration//GEN-END:variables
}
