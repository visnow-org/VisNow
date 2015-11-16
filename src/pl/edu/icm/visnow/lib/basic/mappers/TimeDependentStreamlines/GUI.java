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
package pl.edu.icm.visnow.lib.basic.mappers.TimeDependentStreamlines;

import java.awt.CardLayout;
import java.util.Hashtable;
import javax.swing.JLabel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.gui.widgets.RunButton;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;



/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class GUI extends javax.swing.JPanel
{

    private Params params = null;
    private Field inField;
    private DataArray vField = null;
    private float diam = 1, maxVn = 1;
    private Hashtable<Integer, JLabel> downLabels = new Hashtable<Integer, JLabel>();
    private int[] down
        = {
            1, 2, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000, 10000, 20000, 50000, 100000
        };
    private int downIndex = down.length - 1;
    private String[] downTexts
        = {
            "1", "", "", "10", "", "", "100", "", "", "1000", "", "", "1e4", "", "", "1e5"
        };
    private int[] downsize;
    private int downBy = 1;

    /**
     * Creates new form GUI
     */
    public GUI()
    {
        initComponents();
        for (int i = 0; i < downTexts.length; i++) {
            downLabels.put(i, new JLabel(downTexts[i]));
            downLabels.get(i).setFont(new java.awt.Font("Dialog", 0, 8));
        }
        downsizeSlider.setLabelTable(downLabels);
        vectorComponentSelector.setTitle("vector component");
        vectorComponentSelector.setVectorComponentsOnly(true);
        regularFieldDownsizeUI.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            {
                params.setActive(false);
                params.setDown(regularFieldDownsizeUI.getDownsize());
                params.setActive(true);
            }
        });
        for (int i = 0; i < downTexts.length; i++) {
            downLabels.put(i, new JLabel(downTexts[i]));
            downLabels.get(i).setFont(new java.awt.Font("Dialog", 0, 8));
        }
        downsizeSlider.setLabelTable(downLabels);
    }

    private void startAction()
    {
        if (params == null || inField == null || vField == null)
            return;
        params.setActive(false);
        params.setVectorComponent(vectorComponentSelector.getComponent());
        params.setVelocityCoeff(Float.parseFloat(velocityCoeffField.getText()));
        params.setStartTime(timeRangeSlider.getLow());
        params.setEndTime(timeRangeSlider.getUp());
        params.setNTimeSteps((int) startMomentsSlider.getValue()+ 1);
        params.setNIntegrationSteps((int) stepsSlider.getValue()+ 1);
        params.setStartTrajectoriesTime(startTrajectoriesTimeSlider.getVal());
        params.setNewTrajectoriesOnly(true);
        params.setActive(true);
    }

    public void setInField(Field inFld)
    {
        inField = inFld;
        diam = inField.getDiameter();
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            public void run()
            {
                vectorComponentSelector.setDataSchema(inField.getSchema());
                if (vectorComponentSelector.getnItems() >= 1) {
                    vectorComponentSelector.setSelectedIndex(0);
                    vField = inField.getComponent(0);
                    setTimeMinMax();
                }
            }
        });
    }

    private void setTimeMinMax()
    {
        float max = 1;
        if (vField == null)
            return;
        float tMin = vField.getStartTime();
        float tMax = vField.getEndTime();
        if (tMin == tMax) {
            tMin -= .5f;
            tMax += .5f;
        }
        timeRangeSlider.setParams(tMin, tMax, tMin, tMax);
    }

    public void setInPts(Field pts)
    {
        if (pts instanceof RegularField) {
            downsize = params.getDown();
            SwingInstancer.swingRunAndWait(new Runnable()
            {
                public void run()
                {
                    CardLayout cl = (CardLayout) (jPanel5.getLayout());
                    downsize = params.getDown();
                    regularFieldDownsizeUI.setDownsize(downsize);
                    regularFieldDownsizeUI.setVisible(true);
                    downsizeSlider.setVisible(false);
                    cl.show(jPanel5, "regularFieldDownsizeUI");
                }
            });
        } else {
            downBy = down[down.length - 1];
            for (int i = 0; i < down.length; i++)
                if (down[i] >= params.getDownsize()) {
                    downIndex = i;
                    downBy = down[i];
                    break;
                }
            SwingInstancer.swingRunAndWait(new Runnable()
            {
                public void run()
                {
                    CardLayout cl = (CardLayout) (jPanel5.getLayout());
                    downsizeSlider.setValue(downIndex);
                    regularFieldDownsizeUI.setVisible(false);
                    downsizeSlider.setVisible(true);
                    params.setDownsize(downBy);
                    cl.show(jPanel5, "downsizeSlider");
                }
            });
        }
    }

    /**
     * Get the value of params
     *
     * @return the value of params
     */
    public Params getParams()
    {
        return params;
    }

    /**
     * Set the value of params
     *
     * @param params new value of params
     */
    public void setParams(Params params)
    {
        this.params = params;
    }

    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
        java.awt.GridBagConstraints gridBagConstraints;

        vectorComponentSelector = new pl.edu.icm.visnow.lib.gui.DataComponentSelector();
        jPanel1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        downsizeSlider = new javax.swing.JSlider();
        regularFieldDownsizeUI = new pl.edu.icm.visnow.lib.gui.DownsizeUI();
        stepsSlider = new pl.edu.icm.visnow.gui.widgets.ExtendedSlider();
        startMomentsSlider = new pl.edu.icm.visnow.gui.widgets.ExtendedSlider();
        jLabel1 = new javax.swing.JLabel();
        velocityCoeffField = new pl.edu.icm.visnow.gui.components.FloatFormattedTextField();
        timeRangeSlider = new pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.ExtendedFloatSubRangeSlider();
        startTrajectoriesTimeSlider = new pl.edu.icm.visnow.gui.widgets.FloatSlider();
        runButton = new pl.edu.icm.visnow.gui.widgets.RunButton();

        setMinimumSize(new java.awt.Dimension(180, 512));
        setPreferredSize(new java.awt.Dimension(220, 550));
        setLayout(new java.awt.GridBagLayout());

        vectorComponentSelector.setMaximumSize(new java.awt.Dimension(220, 46));
        vectorComponentSelector.setMinimumSize(new java.awt.Dimension(100, 36));
        vectorComponentSelector.setPreferredSize(new java.awt.Dimension(150, 40));
        vectorComponentSelector.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                vectorComponentSelectorStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(vectorComponentSelector, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(jPanel1, gridBagConstraints);

        jPanel5.setMinimumSize(new java.awt.Dimension(10, 65));
        jPanel5.setOpaque(false);
        jPanel5.setLayout(new java.awt.CardLayout());

        downsizeSlider.setFont(new java.awt.Font("Dialog", 0, 8)); // NOI18N
        downsizeSlider.setMajorTickSpacing(1);
        downsizeSlider.setMaximum(15);
        downsizeSlider.setMinorTickSpacing(1);
        downsizeSlider.setPaintLabels(true);
        downsizeSlider.setPaintTicks(true);
        downsizeSlider.setSnapToTicks(true);
        downsizeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "downsize init points set", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        downsizeSlider.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                downsizeSliderStateChanged(evt);
            }
        });
        jPanel5.add(downsizeSlider, "downsizeSlider");

        regularFieldDownsizeUI.setPreferredSize(new java.awt.Dimension(200, 70));
        regularFieldDownsizeUI.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                regularFieldDownsizeUIStateChanged(evt);
            }
        });
        jPanel5.add(regularFieldDownsizeUI, "regularFieldDownsizeUI");

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        add(jPanel5, gridBagConstraints);

        stepsSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "integration steps per start time step", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        stepsSlider.setFieldType(pl.edu.icm.visnow.gui.components.NumericTextField.FieldType.INT);
        stepsSlider.setMax(10);
        stepsSlider.setScaleType(pl.edu.icm.visnow.gui.widgets.ExtendedSlider.ScaleType.LOGARITHMIC);
        stepsSlider.setSubmitOnAdjusting(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(stepsSlider, gridBagConstraints);

        startMomentsSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "start moments", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        startMomentsSlider.setFieldType(pl.edu.icm.visnow.gui.components.NumericTextField.FieldType.INT);
        startMomentsSlider.setMax(1000);
        startMomentsSlider.setMin(10);
        startMomentsSlider.setScaleType(pl.edu.icm.visnow.gui.widgets.ExtendedSlider.ScaleType.LOGARITHMIC);
        startMomentsSlider.setSubmitOnAdjusting(false);
        startMomentsSlider.setValue(100);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(startMomentsSlider, gridBagConstraints);

        jLabel1.setText("<html>velocity  unit conversion: <p>set the value of <p>(field geometry unit)/(timestep unit) <p> divided by <p>velocity vector field unit </html>");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(7, 4, 0, 4);
        add(jLabel1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(1, 3, 6, 3);
        add(velocityCoeffField, gridBagConstraints);

        timeRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder("time range for trajectories"));
        timeRangeSlider.setMax(1.0F);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(timeRangeSlider, gridBagConstraints);

        startTrajectoriesTimeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "display trajectories starting at time moment", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        startTrajectoriesTimeSlider.setShowingFields(false);
        startTrajectoriesTimeSlider.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                startTrajectoriesTimeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(startTrajectoriesTimeSlider, gridBagConstraints);

        runButton.setAutoCB(true);
        runButton.addUserActionListener(new pl.edu.icm.visnow.gui.swingwrappers.UserActionListener()
        {
            public void userChangeAction(pl.edu.icm.visnow.gui.swingwrappers.UserEvent evt)
            {
                runButtonUserChangeAction(evt);
            }
            public void userAction(pl.edu.icm.visnow.gui.swingwrappers.UserEvent evt)
            {
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        add(runButton, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void vectorComponentSelectorStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_vectorComponentSelectorStateChanged
    {//GEN-HEADEREND:event_vectorComponentSelectorStateChanged
        vField = inField.getComponent(vectorComponentSelector.getComponent());
        setTimeMinMax();
    }//GEN-LAST:event_vectorComponentSelectorStateChanged

    private void downsizeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_downsizeSliderStateChanged
    {//GEN-HEADEREND:event_downsizeSliderStateChanged
        if (!downsizeSlider.getValueIsAdjusting())
            params.setDownsize(down[downsizeSlider.getValue()]);
    }//GEN-LAST:event_downsizeSliderStateChanged

    private void regularFieldDownsizeUIStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_regularFieldDownsizeUIStateChanged
    {//GEN-HEADEREND:event_regularFieldDownsizeUIStateChanged
        params.setDowsizeChanged(true);
    }//GEN-LAST:event_regularFieldDownsizeUIStateChanged

    private void startTrajectoriesTimeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_startTrajectoriesTimeSliderStateChanged
    {//GEN-HEADEREND:event_startTrajectoriesTimeSliderStateChanged

        params.setStartTrajectoriesTime(startTrajectoriesTimeSlider.getVal());
    }//GEN-LAST:event_startTrajectoriesTimeSliderStateChanged

    private void runButtonUserChangeAction(pl.edu.icm.visnow.gui.swingwrappers.UserEvent evt)//GEN-FIRST:event_runButtonUserChangeAction
    {//GEN-HEADEREND:event_runButtonUserChangeAction
       
    }//GEN-LAST:event_runButtonUserChangeAction

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JSlider downsizeSlider;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel5;
    private pl.edu.icm.visnow.lib.gui.DownsizeUI regularFieldDownsizeUI;
    private pl.edu.icm.visnow.gui.widgets.RunButton runButton;
    private pl.edu.icm.visnow.gui.widgets.ExtendedSlider startMomentsSlider;
    private pl.edu.icm.visnow.gui.widgets.FloatSlider startTrajectoriesTimeSlider;
    private pl.edu.icm.visnow.gui.widgets.ExtendedSlider stepsSlider;
    private pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.ExtendedFloatSubRangeSlider timeRangeSlider;
    private pl.edu.icm.visnow.lib.gui.DataComponentSelector vectorComponentSelector;
    private pl.edu.icm.visnow.gui.components.FloatFormattedTextField velocityCoeffField;
    // End of variables declaration//GEN-END:variables
}
