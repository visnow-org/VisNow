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

package org.visnow.vn.lib.basic.filters.AreaStatistics;

import java.awt.BorderLayout;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import org.visnow.vn.engine.core.ParameterProxy;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.gui.widgets.RunButton.RunState;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.Statistics.*;
import org.visnow.vn.lib.utils.field.subset.maps.MapComponent;
import org.visnow.vn.system.swing.FixedGridBagLayoutPanel;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public final class GUI extends FixedGridBagLayoutPanel
{
    protected Parameters parameters = null;
    protected boolean tableActive = false;  // this flag is necessary to distinguish user action on jTable from setter actions.


    protected final static Statistics[] STATS_COLUMN_ORDER =
         {null, BASE_STATS, BOX_PLOT_DATA, HISTOGRAM, SKIP_FIRST_BIN};
    protected final static String[] STATS_TOOLTIPS = {
        null, "base statistics (min, max, avf, sigma", "box plot data (min, max, median, quartiles)", "histogram", "skip first histogram bin"};
    protected final static int[] STATS_COLUMN_WIDTHS = new int[]{110, 30, 30, 30, 30};
    protected final static Class[] TYPES = new Class[]{
            java.lang.String.class, java.lang.Boolean.class, java.lang.Boolean.class, java.lang.Boolean.class, java.lang.Boolean.class
        };
    protected final static boolean[] CAN_EDIT = new boolean[] {false, true, true, true, true};

    protected DefaultTableModel statsTableModel =
            new DefaultTableModel(new Object[][]{{null,   null,   null,  null,    null}},
                                  new String[]   {"name", "base", "box", "histo", "skip 0"})
    {
        @Override
        public Class getColumnClass(int columnIndex)
        {
            return TYPES[columnIndex];
        }
        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex)
        {
            return CAN_EDIT[columnIndex];
        }
    };
    protected javax.swing.JTable operationsTable;
    protected JTableHeader createScalarTableHeader() {
        return new JTableHeader(operationsTable.getColumnModel()) {
            @Override
            public String getToolTipText(MouseEvent e) {
                java.awt.Point p = e.getPoint();
                int index = columnModel.getColumnIndexAtX(p.x);
                int realIndex = columnModel.getColumn(index).getModelIndex();
                return STATS_TOOLTIPS[realIndex];
            }
        };
    };
    protected TableModelListener statsTableListener = new TableModelListener()
    {
        @Override
        public void tableChanged(TableModelEvent e)
        {
            if (operationsTable.getModel().getRowCount() == parameters.get(META_COMPONENT_NAMES).length) {
                if (tableActive) runButton.setPendingIfNoAuto();
            }
        }
    };

    /**
     * Creates new form GUI
     */
    public GUI()
    {
        initComponents();
        operationsTable = new javax.swing.JTable();
        operationsTable.setModel(statsTableModel);
        for (int i = 0; i < STATS_COLUMN_WIDTHS.length; i++)
            operationsTable.getColumnModel().getColumn(i).setPreferredWidth(STATS_COLUMN_WIDTHS[i]);
        operationsTable.getTableHeader().setReorderingAllowed(false);
        operationsTable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        ((DefaultTableModel)operationsTable.getModel()).addTableModelListener(statsTableListener);
        JPanel scalarComponentTablePanel = new JPanel();
        scalarComponentTablePanel.setLayout(new BorderLayout());
        scalarComponentTablePanel.add(operationsTable, BorderLayout.CENTER);
        scalarComponentTablePanel.add(createScalarTableHeader() , BorderLayout.NORTH);
        jScrollPane1.getViewport().add(scalarComponentTablePanel);


        runButton.setPendingIfNoAuto();
    }

    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
        java.awt.GridBagConstraints gridBagConstraints;

        buttonGroup1 = new javax.swing.ButtonGroup();
        jScrollPane1 = new javax.swing.JScrollPane();
        nBinsSlider = new org.visnow.vn.gui.widgets.ExtendedSlider();
        exactStatsButton = new javax.swing.JCheckBox();
        currentTimeOnlyButton = new javax.swing.JRadioButton();
        allTimeStepsButton = new javax.swing.JRadioButton();
        runButton = new org.visnow.vn.gui.widgets.RunButton();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 32767));
        mapCombo = new javax.swing.JComboBox<>();

        jScrollPane1.setMinimumSize(new java.awt.Dimension(150, 100));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(200, 200));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        add(jScrollPane1, gridBagConstraints);

        nBinsSlider.setFieldType(org.visnow.vn.gui.components.NumericTextField.FieldType.INT);
        nBinsSlider.setGlobalMax(1000);
        nBinsSlider.setGlobalMin(10);
        nBinsSlider.setMax(1000);
        nBinsSlider.setMin(10);
        nBinsSlider.setScaleType(org.visnow.vn.gui.widgets.ExtendedSlider.ScaleType.LOGARITHMIC);
        nBinsSlider.setValue(10);
        nBinsSlider.setBorder(javax.swing.BorderFactory.createTitledBorder("Number of histogram bins"));
        nBinsSlider.addUserActionListener(new org.visnow.vn.gui.swingwrappers.UserActionListener()
        {
            public void userChangeAction(org.visnow.vn.gui.swingwrappers.UserEvent evt)
            {
                nBinsSliderUserChangeAction(evt);
            }
            public void userAction(org.visnow.vn.gui.swingwrappers.UserEvent evt)
            {
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(nBinsSlider, gridBagConstraints);

        exactStatsButton.setText("compute exact median and quartiles");
        exactStatsButton.setToolTipText("");
        exactStatsButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                exactStatsButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(0, 7, 0, 0);
        add(exactStatsButton, gridBagConstraints);

        buttonGroup1.add(currentTimeOnlyButton);
        currentTimeOnlyButton.setSelected(true);
        currentTimeOnlyButton.setText("compute for current time only");
        currentTimeOnlyButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                currentTimeOnlyButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 0, 0);
        add(currentTimeOnlyButton, gridBagConstraints);

        buttonGroup1.add(allTimeStepsButton);
        allTimeStepsButton.setText("compute for all time steps");
        allTimeStepsButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                allTimeStepsButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 7, 0, 0);
        add(allTimeStepsButton, gridBagConstraints);

        runButton.addUserActionListener(new org.visnow.vn.gui.swingwrappers.UserActionListener()
        {
            public void userChangeAction(org.visnow.vn.gui.swingwrappers.UserEvent evt)
            {
                runButtonUserChangeAction(evt);
            }
            public void userAction(org.visnow.vn.gui.swingwrappers.UserEvent evt)
            {
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 4, 4, 4);
        add(runButton, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(filler1, gridBagConstraints);

        mapCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "map" }));
        mapCombo.setBorder(javax.swing.BorderFactory.createTitledBorder("map component"));
        mapCombo.setMinimumSize(new java.awt.Dimension(63, 54));
        mapCombo.setPreferredSize(new java.awt.Dimension(64, 54));
        mapCombo.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                mapComboActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        add(mapCombo, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void runButtonUserChangeAction(org.visnow.vn.gui.swingwrappers.UserEvent evt)//GEN-FIRST:event_runButtonUserChangeAction
    {//GEN-HEADEREND:event_runButtonUserChangeAction
        parameters.set(MAP, (MapComponent)mapCombo.getSelectedItem());
        if (operationsTable.getModel().getRowCount() == parameters.get(META_COMPONENT_NAMES).length) {
            boolean[][] statistics = new boolean[parameters.get(META_COMPONENT_NAMES).length][4];
            for (int row = 0; row < statistics.length; row++)
                for (int column = 1; column < STATS_COLUMN_ORDER.length; column++)
                    statistics[row][column - 1] = (Boolean) operationsTable.getModel().getValueAt(row, column);
            parameters.set(STATISTICS, statistics);
        }
        parameters.set(RUNNING_MESSAGE, (RunState) evt.getEventData());
    }//GEN-LAST:event_runButtonUserChangeAction

    private void currentTimeOnlyButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_currentTimeOnlyButtonActionPerformed
    {//GEN-HEADEREND:event_currentTimeOnlyButtonActionPerformed
        parameters.set(COMPUTE_FULLY, allTimeStepsButton.isSelected());
    }//GEN-LAST:event_currentTimeOnlyButtonActionPerformed

    private void allTimeStepsButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_allTimeStepsButtonActionPerformed
    {//GEN-HEADEREND:event_allTimeStepsButtonActionPerformed
        parameters.set(COMPUTE_FULLY, allTimeStepsButton.isSelected());
    }//GEN-LAST:event_allTimeStepsButtonActionPerformed

    private void nBinsSliderUserChangeAction(org.visnow.vn.gui.swingwrappers.UserEvent evt)//GEN-FIRST:event_nBinsSliderUserChangeAction
    {//GEN-HEADEREND:event_nBinsSliderUserChangeAction
        parameters.set(HISTOGRAM_BINS, nBinsSlider.getValue().intValue());
    }//GEN-LAST:event_nBinsSliderUserChangeAction

    private void exactStatsButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_exactStatsButtonActionPerformed
    {//GEN-HEADEREND:event_exactStatsButtonActionPerformed
        parameters.set(EXACT_MEDIAN, exactStatsButton.isSelected());
    }//GEN-LAST:event_exactStatsButtonActionPerformed

    private void mapComboActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_mapComboActionPerformed
    {//GEN-HEADEREND:event_mapComboActionPerformed
        parameters.set(MAP, (MapComponent)mapCombo.getSelectedItem());
    }//GEN-LAST:event_mapComboActionPerformed

    /**
     * @param p cloned parameters
     */
    void updateGUI(final ParameterProxy p, boolean resetFully, boolean setRunButtonPending)
    {

        tableActive = false;

        mapCombo.setModel(new DefaultComboBoxModel(p.get(META_MAPS)));

        DefaultTableModel scalarComponentTableModel =
                (DefaultTableModel) operationsTable.getModel();
        scalarComponentTableModel.setRowCount(0);


        for (String componentName : p.get(META_COMPONENT_NAMES)) {
        Object[] row = new Object[STATS_COLUMN_ORDER.length];
            Arrays.fill(row, Boolean.TRUE);
            row[0] = componentName;
            row[1] = row[3] = true;
            row[2] = row[4] = false;
            scalarComponentTableModel.addRow(row);
        }

        runButton.setVisible(p.get(META_COMPONENT_NAMES).length != 0);
        tableActive = true;

        runButton.updateAutoState(p.get(RUNNING_MESSAGE));
        runButton.updatePendingState(setRunButtonPending);
    }

    public void setParameters(Parameters parameters)
    {
        this.parameters = parameters;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton allTimeStepsButton;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JRadioButton currentTimeOnlyButton;
    private javax.swing.JCheckBox exactStatsButton;
    private javax.swing.Box.Filler filler1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<String> mapCombo;
    private org.visnow.vn.gui.widgets.ExtendedSlider nBinsSlider;
    private org.visnow.vn.gui.widgets.RunButton runButton;
    // End of variables declaration//GEN-END:variables

    public static void main(String[] args)
    {
        JFrame f = new JFrame();
        f.add(new GUI());
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}
