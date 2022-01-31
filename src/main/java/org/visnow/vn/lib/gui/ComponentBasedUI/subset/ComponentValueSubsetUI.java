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

package org.visnow.vn.lib.gui.ComponentBasedUI.subset;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.ChangeEvent;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import org.visnow.vn.gui.components.NumericTextField;
import org.visnow.vn.gui.events.BooleanArrayModificationEvent;
import org.visnow.vn.gui.events.BooleanArrayModificationListener;
import org.visnow.vn.gui.events.FloatPairModificationEvent;
import org.visnow.vn.gui.events.FloatPairModificationListener;
import org.visnow.vn.gui.swingwrappers.UserActionAdapter;
import org.visnow.vn.gui.swingwrappers.UserEvent;
import org.visnow.vn.gui.widgets.ExtendedSlider;
import org.visnow.vn.gui.widgets.FloatSubRangeSlider.ExtendedFloatSubRangeSlider;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ComponentValueSubsetUI extends ComponentFeatureUI
{

    protected static final String RANGE = "range";
    protected static final String SYM_RANGE = "symmetric range";
    protected ExtendedFloatSubRangeSlider rangeSlider = new ExtendedFloatSubRangeSlider();
    protected ExtendedSlider symmetricRangeSlider = new ExtendedSlider();
    protected JPanel switchPanel = new JPanel();
    protected JPanel sliderPanel = new JPanel(new CardLayout());
    protected JCheckBox symmetricBox = new JCheckBox();
    protected JCheckBox logBox = new JCheckBox();
    protected ComponentValueSubset params;
    private JPanel rangeSelectionPanel;
    private JPanel categorySelectionPanel;
    private JScrollPane catScrollPane;
    private JTable selectionTable;
    private boolean[] subset;


    public ComponentValueSubsetUI()
    {
        super();
        rangeSelectionPanel = new JPanel();
        symmetricRangeSlider.setFieldType(NumericTextField.FieldType.FLOAT);
        symmetricRangeSlider.addUserActionListener(new UserActionAdapter()
        {
            @Override
            public void userChangeAction(UserEvent event)
            {
                rangeChanged();
            }
        });
        symmetricRangeSlider.setVisible(false);
        rangeSlider.addChangeListener((ChangeEvent e) -> {
            rangeChanged();
        });

        sliderPanel.setSize(200, 60);
        sliderPanel.add(rangeSlider, RANGE);
        sliderPanel.add(symmetricRangeSlider, SYM_RANGE);
        rangeSelectionPanel.add(sliderPanel, BorderLayout.CENTER);
        symmetricBox.setText("Symmetric");
        symmetricBox.addActionListener((ActionEvent evt) -> {
            updateSymmetricUI();
        });
        logBox.setText("Logarithmic");
        logBox.addActionListener((ActionEvent evt) -> {
            updateLogUI();
        });
        switchPanel.setLayout(new java.awt.GridLayout(1, 0));
        switchPanel.add(symmetricBox);
        switchPanel.add(logBox);
        rangeSelectionPanel.add(switchPanel, BorderLayout.SOUTH);
        rangeSelectionPanel.setSize(200, 100);
        categorySelectionPanel = new JPanel();
        catScrollPane = new JScrollPane();
        selectionTable = new JTable();
        selectionTable.setModel(new DefaultTableModel(new Object [][]{}, new String [] {"value", "sel"})
            {
                Class[] types = new Class [] {String.class, Boolean.class};
                boolean[] canEdit = new boolean [] {false, true};

                @Override
                public Class getColumnClass(int columnIndex)
                {
                    return types [columnIndex];
                }

                @Override
                public boolean isCellEditable(int rowIndex, int columnIndex)
                {
                    return canEdit [columnIndex];
                }
            });
        selectionTable.getModel().addTableModelListener((TableModelEvent e) -> {
            if (userUpdate) {
                subset = params.getSubset();
                for (int i = 0; i < subset.length; i++)
                    subset[i] = (Boolean)selectionTable.getValueAt(i, 1);
            }
        });
        categorySelectionPanel.setMinimumSize(new Dimension(150, 100));
        categorySelectionPanel.setPreferredSize(new Dimension(250, 200));
        categorySelectionPanel.setLayout(new BorderLayout());
        catScrollPane.setViewportView(selectionTable);
        categorySelectionPanel.add(catScrollPane, BorderLayout.CENTER);
        add(rangeSelectionPanel, BorderLayout.CENTER);
        add(categorySelectionPanel, BorderLayout.CENTER);
        categorySelectionPanel.setVisible(false);
        rangeSelectionPanel.setVisible(true);
    }

    private void updateLogUI()
    {
        if (logBox.isSelected()) {
            float max = (Float) symmetricRangeSlider.getMax();
            float val = (Float) symmetricRangeSlider.getValue();
            symmetricRangeSlider.setScaleType(ExtendedSlider.ScaleType.LOGARITHMIC);
            symmetricRangeSlider.setAll(max/1000, max, val);
        }
        else {
            float max = (Float) symmetricRangeSlider.getMax();
            float val = (Float) symmetricRangeSlider.getValue();
            symmetricRangeSlider.setScaleType(ExtendedSlider.ScaleType.LINEAR);
            symmetricRangeSlider.setAll(0, max, val);
        }
    }

    private void updateSymmetricUI()
    {
        if (symmetricBox.isSelected()) {
            logBox.setSelected(false);
            logBox.setEnabled(true);
            float maxV = Math.max(Math.abs(rangeSlider.getMin()), Math.abs(rangeSlider.getMax()));
            symmetricRangeSlider.setAll(0, maxV, maxV);
        } else {
            logBox.setEnabled(false);
            logBox.setSelected(false);
            float bdr = (Float) symmetricRangeSlider.getMax();
            float val = (Float) symmetricRangeSlider.getValue();
            rangeSlider.setMinMax(-bdr, bdr);
            rangeSlider.setLow(-val);
            rangeSlider.setUp(val);
        }
        CardLayout cl = (CardLayout) (sliderPanel.getLayout());
        cl.show(sliderPanel, symmetricBox.isSelected() ? SYM_RANGE : RANGE);
        rangeChanged();
    }

    public void setComponentValue(ComponentValueSubset params)
    {
        this.params = params;
        super.setComponentFeature(params);
        userUpdate = false;
        params.setUI(this);
        updateRange();
        updateSubrange();
        updateList();
        userUpdate = true;
    }

    @Override
    protected void updateUIToNewComponent(boolean isNull)
    {
        if (isNull) {
            rangeSelectionPanel.setVisible(false);
            categorySelectionPanel.setVisible(false);
        }
        else if (params.getComponentSchema().isCategoryArraySchema()) {
            updateList();
            rangeSelectionPanel.setVisible(false);
            categorySelectionPanel.setVisible(true);
        }
        else {
            rangeSlider.setEnabled(true);
            symmetricRangeSlider.setEnabled(true);
            symmetricBox.setEnabled(true);
            logBox.setEnabled(true);
            rangeSelectionPanel.setVisible(true);
            categorySelectionPanel.setVisible(false);
        }
    }

    public boolean isAdjusting()
    {
        return rangeSlider.isAdjusting() || symmetricRangeSlider.isAdjusting();
    }

    void setRange(float min, float max)
    {
        userUpdate = false;
        rangeSlider.setMinMax(min, max);
        float maxV = Math.max(Math.abs(min), Math.abs(max));
        symmetricRangeSlider.setMax(maxV);
        if (logBox.isSelected())
            symmetricRangeSlider.setMin(maxV / 1000);
        else
            symmetricRangeSlider.setMin(0);
        userUpdate = true;
    }

    public void updateRange()
    {
        userUpdate = false;
        if (params != null) {
            symmetricBox.setSelected(false);
            updateSymmetricUI();
            rangeSlider.setMinMax(params.getComponentPhysMin(), params.getComponentPhysMax());
            float maxV = Math.max(Math.abs(rangeSlider.getMin()), Math.abs(rangeSlider.getMin()));
            symmetricRangeSlider.setMax(maxV);
            if (logBox.isSelected())
                symmetricRangeSlider.setMin(maxV / 1e-4f);
            else
                symmetricRangeSlider.setMin(0);
        }
        userUpdate = true;
    }

    public void updateSubrange()
    {
        userUpdate = false;

        if (symmetricBox.isSelected()) {
            float maxV = Math.max(Math.abs(params.getPhysicalLow()), Math.abs(params.getPhysicalUp()));
            symmetricRangeSlider.setValue(maxV);
            rangeSlider.setLow(Math.max(-maxV, rangeSlider.getMin()));
            rangeSlider.setUp(Math.min(maxV, rangeSlider.getMax()));
        } else {
            rangeSlider.setLow(params.getPhysicalLow());
            rangeSlider.setUp(params.getPhysicalUp());
        }
        rangeSelectionPanel.setVisible(true);
        categorySelectionPanel.setVisible(false);
        userUpdate = true;
    }

    public void updateList()
    {
        userUpdate = false;
        String[] vals = params.getValues();
        DefaultTableModel model = (DefaultTableModel) selectionTable.getModel();
        model.getDataVector().clear();
        for (int i = 0; i < vals.length; i++)
            model.addRow(new Object[]{vals[i], true});
        selectionTable.repaint();
        rangeSelectionPanel.setVisible(false);
        categorySelectionPanel.setVisible(true);
        userUpdate = true;
    }

    FloatPairModificationListener listener = null;

    public void setListener(FloatPairModificationListener listener)
    {
        this.listener = listener;
    }

    public void clearListener()
    {
        listener = null;
    }

    private void rangeChanged()
    {
        if (listener != null && userUpdate) {
            float low = symmetricBox.isSelected() ? -(Float) symmetricRangeSlider.getValue() : rangeSlider.getLow();
            float up  = symmetricBox.isSelected() ?  (Float) symmetricRangeSlider.getValue() : rangeSlider.getUp();
            listener.floatPairValueChanged(new FloatPairModificationEvent(this, low, up, rangeSlider.isAdjusting()));
        }
    }

    BooleanArrayModificationListener subsetListener = null;

    public void setSubsetListener(BooleanArrayModificationListener listener)
    {
        this.subsetListener = listener;
    }

    public void clearSubsetListener()
    {
        subsetListener = null;
    }

    private void subsetChanged()
    {
        if (subsetListener != null && userUpdate) {
            subsetListener.booleanArrayChanged(new BooleanArrayModificationEvent(this, subset));
        }
    }
}
