//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
//</editor-fold>
package org.visnow.vn.lib.basic.filters.AreaStatistics;

import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import org.visnow.vn.gui.swingwrappers.UserActionListener;
import org.visnow.vn.gui.swingwrappers.UserEvent;
import org.visnow.vn.gui.widgets.RunButton;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.gui.widgets.RunButton.RunState;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.Statistics.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI;
import org.visnow.vn.lib.gui.FloatArrayEditor;
import org.visnow.vn.lib.utils.Range;

/**
 *
 * @author know
 */
public class GUI extends javax.swing.JPanel
{

    protected Parameters parameters = null;
    protected DataArray[] components;
    protected boolean tableActive = false;  // this flag is necessary to distinguish user action on jTable from setter actions.


    protected final static Statistics[] STATS_COLUMN_ORDER =
         {null, BASE_STATS, BOX_PLOT_DATA, HISTOGRAM};
    protected final static String[] STATS_TOOLTIPS = {
        null, "base statistics (min, max, avf, sigma", "box plot data (min, max, median, quartiles)", "histogram"};
    protected final static int[] STATS_COLUMN_WIDTHS = new int[]{110, 30, 30, 30};
    protected final static Class[] TYPES = new Class[]{
            java.lang.String.class, java.lang.Boolean.class, java.lang.Boolean.class, java.lang.Boolean.class
        };
    protected final static boolean[] CAN_EDIT = new boolean[] {false, true, true, true};

    protected DefaultTableModel statsTableModel =
            new DefaultTableModel(new Object[][]{{null,   null,   null,  null}},
                                  new String[]   {"name", "base", "quantiles", "histo"})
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
            if (operationsTable.getModel().getRowCount() == parameters.get(META_COMPONENTS).length) {
                if (tableActive) runButton.setPendingIfNoAuto();
            }
        }
    };

    protected String[] internalMapNames;
    protected String[] mapNames;
    
    protected int currentVarIndex = -1;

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
        operationsTable.addMouseListener(new java.awt.event.MouseAdapter()
        {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                if (operationsTable.columnAtPoint(evt.getPoint()) == 0) {
                    currentVarIndex = operationsTable.rowAtPoint(evt.getPoint());
                    DataArraySchema sch = parameters.get(META_COMPONENTS)[currentVarIndex];
                    histogramThresholdsEditor.setMinMax((float)sch.getPreferredPhysMinValue(), 
                                                        (float)sch.getPreferredPhysMaxValue());
                    if (parameters.get(HISTOGRAM_THRS)[currentVarIndex] == null || parameters.get(HISTOGRAM_THRS)[currentVarIndex].length < 2) {
                        Range rg = new Range(10, (float)sch.getPreferredPhysMinValue(), 
                                                 (float)sch.getPreferredPhysMaxValue());
                        parameters.get(HISTOGRAM_THRS)[currentVarIndex] = rg.getThresholds();
                    }
                    histogramThresholdsEditor.setThresholds(parameters.get(HISTOGRAM_THRS)[currentVarIndex]);
                    histogramEditor.setBounds(evt.getXOnScreen(), evt.getYOnScreen(), 300, 500);
                    histogramEditor.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
                    histogramEditor.setVisible(true);
                }
            }
        });
        histogramThresholdsEditor.addChangeListener(evt -> {
            float[] thr = histogramThresholdsEditor.getThresholds();
            if (currentVarIndex >= 0 && thr != null) {
                float[][] thresholds = parameters.get(HISTOGRAM_THRS);
                thresholds[currentVarIndex] = Arrays.copyOf(thr, thr.length);
                parameters.set(HISTOGRAM_THRS, thresholds);
            }
        });
        JPanel scalarComponentTablePanel = new JPanel();
        scalarComponentTablePanel.setLayout(new BorderLayout());
        scalarComponentTablePanel.add(operationsTable, BorderLayout.CENTER);
        scalarComponentTablePanel.add(createScalarTableHeader() , BorderLayout.NORTH);
        jScrollPane1.getViewport().add(scalarComponentTablePanel);
        exactStatsButton.addActionListener(evt -> parameters.set(EXACT_MEDIAN, exactStatsButton.isSelected()));
        currentTimeOnlyButton.addActionListener(evt -> parameters.set(COMPUTE_FULLY, allTimeStepsButton.isSelected()));
        allTimeStepsButton.addActionListener(evt ->  parameters.set(COMPUTE_FULLY, allTimeStepsButton.isSelected()));
        useInternalMapBox.addActionListener(evt ->  parameters.set(USE_INTERNAL_MAP, useInternalMapBox.isSelected()));
        runButton.setPendingIfNoAuto();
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

        buttonGroup1 = new ButtonGroup();
        histogramEditor = new JFrame();
        histogramThresholdsEditor = new FloatArrayEditor();
        internalMapGUI = new ComponentFeatureUI();
        mapGUI = new ComponentFeatureUI();
        useInternalMapBox = new JCheckBox();
        jScrollPane1 = new JScrollPane();
        jPanel1 = new JPanel();
        exactStatsButton = new JCheckBox();
        currentTimeOnlyButton = new JRadioButton();
        allTimeStepsButton = new JRadioButton();
        runButton = new RunButton();
        filler1 = new Box.Filler(new Dimension(0, 0), new Dimension(0, 1000), new Dimension(0, 32767));

        histogramEditor.getContentPane().add(histogramThresholdsEditor, BorderLayout.CENTER);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(internalMapGUI);
        add(mapGUI);

        useInternalMapBox.setText("use internal map");
        add(useInternalMapBox);

        jScrollPane1.setMinimumSize(new Dimension(150, 100));
        jScrollPane1.setPreferredSize(new Dimension(200, 200));
        add(jScrollPane1);

        jPanel1.setLayout(new GridLayout(4, 1));

        exactStatsButton.setText("compute exact median");
        exactStatsButton.setToolTipText("");
        exactStatsButton.setHorizontalAlignment(SwingConstants.LEFT);
        exactStatsButton.setMinimumSize(new Dimension(150, 30));
        jPanel1.add(exactStatsButton);

        buttonGroup1.add(currentTimeOnlyButton);
        currentTimeOnlyButton.setText("compute for current time only");
        jPanel1.add(currentTimeOnlyButton);

        buttonGroup1.add(allTimeStepsButton);
        allTimeStepsButton.setSelected(true);
        allTimeStepsButton.setText("compute for all time steps");
        jPanel1.add(allTimeStepsButton);

        add(jPanel1);

        runButton.addUserActionListener(new UserActionListener()
        {
            public void userAction(UserEvent evt)
            {
            }
            public void userChangeAction(UserEvent evt)
            {
                runButtonUserChangeAction(evt);
            }
        });
        add(runButton);
        add(filler1);
    }// </editor-fold>//GEN-END:initComponents

    private void runButtonUserChangeAction(UserEvent evt)//GEN-FIRST:event_runButtonUserChangeAction
    {//GEN-HEADEREND:event_runButtonUserChangeAction

        if (operationsTable.getModel().getRowCount() == parameters.get(META_COMPONENTS).length)
        {
            boolean[][] statistics = new boolean[parameters.get(META_COMPONENTS).length][4];
            for (int row = 0; row < statistics.length; row++)
                for (int column = 1; column < STATS_COLUMN_ORDER.length; column++)
                    statistics[row][column - 1] = (Boolean) operationsTable.getModel().getValueAt(row, column);
            parameters.set(STATISTICS, statistics);
        }
        parameters.set(RUNNING_MESSAGE, (RunState) evt.getEventData());
    }//GEN-LAST:event_runButtonUserChangeAction

    /**
     * @param p cloned parameters
     */
    void updateGUI()
    {

        tableActive = false;
        internalMapGUI.setComponentFeature(parameters.get(INTERNAL_MAP));
        mapGUI.setComponentFeature(parameters.get(MAP));

        DefaultTableModel scalarComponentTableModel =
                (DefaultTableModel) operationsTable.getModel();
        scalarComponentTableModel.setRowCount(0);

        for (int i = 0; i < parameters.get(META_COMPONENTS).length; i++) {
            String componentName = parameters.get(META_COMPONENTS)[i].getName();
            boolean[] stats = parameters.get(STATISTICS)[i];
            Object[] row = new Object[STATS_COLUMN_ORDER.length];
            row[0] = componentName;
            for (int j = 0; j < stats.length; j++)
                row[j + 1] = stats[j];
            scalarComponentTableModel.addRow(row);
        }

        runButton.setVisible(parameters.get(META_COMPONENTS).length != 0);
        tableActive = true;

        runButton.updateAutoState(parameters.get(RUNNING_MESSAGE));
        runButton.updatePendingState(true);
    }

    public void setParameters(Parameters parameters)
    {
        this.parameters = parameters;
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JRadioButton allTimeStepsButton;
    private ButtonGroup buttonGroup1;
    private JRadioButton currentTimeOnlyButton;
    private JCheckBox exactStatsButton;
    private Box.Filler filler1;
    private JFrame histogramEditor;
    private FloatArrayEditor histogramThresholdsEditor;
    private ComponentFeatureUI internalMapGUI;
    private JPanel jPanel1;
    private JScrollPane jScrollPane1;
    private ComponentFeatureUI mapGUI;
    private RunButton runButton;
    private JCheckBox useInternalMapBox;
    // End of variables declaration//GEN-END:variables
}
