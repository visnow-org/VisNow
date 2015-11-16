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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.basic.mappers.Graph;

import pl.edu.icm.visnow.lib.utils.graphing.DisplayedData;
import pl.edu.icm.visnow.lib.utils.graphing.Params;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.AbstractCellEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JTable;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumnModel;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.system.main.VisNow;
import static org.apache.commons.math3.util.FastMath.*;

/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class GUI extends javax.swing.JPanel
{

    class ComponentTableModel extends DefaultTableModel
    {

        protected int columns = 6;
        protected int selectedRow = -1;
        protected int selectedColumn = -1;

        public ComponentTableModel()
        {
            super(new String[]{
                "component", "show", " ", "min", "avg", "max", "<html>\u03c3</html>"
            }, 0);
        }

        @Override
        public Class getColumnClass(int c)
        {
            switch (c) {
                case 0:
                    return String.class;
                case 1:
                    return Boolean.class;
                case 2:
                    return Color.class;
                default:
                    return String.class;
            }
        }

        @Override
        public boolean isCellEditable(int row, int col)
        {
            return col == 2 || col == 1;
        }
    }

    class ColorIcon implements Icon
    {

        int w;
        int h;
        Color color;

        public ColorIcon(int w, int h, Color color)
        {
            this.w = w;
            this.h = h;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y)
        {
            g.setColor(color);
            g.fillRect(x, y, w, h);
        }

        @Override
        public int getIconWidth()
        {
            return w;
        }

        @Override
        public int getIconHeight()
        {
            return h;
        }
    }

    class ColorRenderer extends DefaultTableCellRenderer
    {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(CENTER);
            setVerticalAlignment(CENTER);
            setText(null);
            Color col = (Color) value;
            setIcon(new ColorIcon(table.getColumnModel().getColumn(column).getWidth() - 6, table.getRowHeight(row) - 6, col));
            setToolTipText("RGB value: " + col.getRed() + ", " + col.getGreen() + ", " + col.getBlue());
            return this;
        }
    }

    class ComponentRenderer extends DefaultTableCellRenderer
    {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(LEFT);
            setVerticalAlignment(CENTER);
            setForeground((Color) (table.getValueAt(row, column + 2)));
            setBackground(Color.DARK_GRAY);
            setText(value.toString());
            return this;
        }
    }

    class ColorEditor
        extends AbstractCellEditor
        implements TableCellEditor,
        ActionListener
    {

        private int r = -1;
        Color currentColor;
        JButton button;
        JColorChooser colorChooser;
        JDialog dialog;
        protected static final String EDIT = "edit";

        public ColorEditor()
        {
            //Set up the editor (from the table's point of view),
            //which is a button.
            //This button brings up the color chooser dialog,
            //which is the editor from the user's point of view.
            button = new JButton();
            button.setActionCommand(EDIT);
            button.addActionListener(this);
            button.setBorderPainted(false);

            //Set up the dialog that the button brings up.
            colorChooser = new JColorChooser();
            dialog = JColorChooser.createDialog(button, "Pick a Color", true,
                                                colorChooser, this, null);
            dialog.getOwner().setIconImage(new ImageIcon(getClass().getResource(VisNow.getIconPath())).getImage());
        }

        /**
         * Handles events from the editor button and from
         * the dialog's OK button.
         */
        public void actionPerformed(ActionEvent e)
        {
            if (EDIT.equals(e.getActionCommand())) {
                //The user has clicked the cell, so
                //bring up the dialog.
                button.setBackground(currentColor);
                colorChooser.setColor(currentColor);
                dialog.setVisible(true);
                fireEditingStopped();
            } else //User pressed dialog's "OK" button.
            {
                currentColor = colorChooser.getColor();
            }
        }

        //Implement the one CellEditor method that AbstractCellEditor doesn't.
        @Override
        public Object getCellEditorValue()
        {
            return currentColor;
        }

        //Implement the one method defined by TableCellEditor.
        @Override
        public Component getTableCellEditorComponent(JTable table,
                                                     Object value,
                                                     boolean isSelected,
                                                     int row,
                                                     int column)
        {
            r = row;
            currentColor = (Color) value;
            return button;
        }
    }

    protected ComponentTableModel componentTableModel = new ComponentTableModel();
    protected RegularField inField = null;
    protected Params params = null;
    protected int[] indices = null;
    protected Color[] defaultColors = new Color[]{
        new Color(1.f, 0.f, 0.f), new Color(0.f, 1.f, 0.f), new Color(0.f, 0.f, 1.f),
        new Color(1.f, .5f, .5f), new Color(.5f, 1.f, .5f), new Color(.5f, .5f, 1.f),
        new Color(.5f, 0.f, 0.f), new Color(.5f, 1.f, 0.f), new Color(.5f, 0.f, 1.f),};

    /**
     * Creates new form GUI
     */
    public GUI()
    {
        initComponents();
        componentTable.setFont(new java.awt.Font("Dialog", 0, 10));
        componentTable.setAutoscrolls(false);
        componentTable.setGridColor(new java.awt.Color(200, 200, 200));
        TableColumnModel colModel = componentTable.getColumnModel();
        colModel.getColumn(0).setCellRenderer(new ComponentRenderer());
        colModel.getColumn(0).setPreferredWidth(100);
        colModel.getColumn(1).setPreferredWidth(10);
        colModel.getColumn(2).setPreferredWidth(10);
        colModel.getColumn(2).setCellRenderer(new ColorRenderer());
        colModel.getColumn(2).setCellEditor(new ColorEditor());
        colModel.getColumn(2).setPreferredWidth(10);
        colModel.getColumn(3).setPreferredWidth(35);
        colModel.getColumn(4).setPreferredWidth(35);
        colModel.getColumn(5).setPreferredWidth(35);
        colModel.getColumn(6).setPreferredWidth(35);
        bgrColorEditor.setVisible(false);
    }
    
    private float cnvToPhysVal(DataArray da, float v)
    {
        double r = (v - da.getPreferredMinValue()) / (da.getPreferredMaxValue() - da.getPreferredMinValue());
        return (float)(da.getPreferredPhysMinValue() + r * (da.getPreferredPhysMaxValue() - da.getPreferredPhysMinValue()));
    }

    public void setInField(RegularField inField)
    {
        if (inField != null && this.inField != null && 
            this.inField.isDataCompatibleWith(inField))
        {
            this.inField = inField;
            return;
        }
        params.setActive(false);
        this.inField = inField;
        ArrayList<DataArray> inData = inField.getComponents();
        indices = new int[inData.size()];
        componentTableModel = new ComponentTableModel();
        int n = 0;
        for (int i = 0; i < inData.size(); i++) {
            DataArray dta = inData.get(i);
            if (!dta.isNumeric() || dta.getVectorLength() != 1)
                continue;
            float avg = 0, s = 0;
            for (int j = 0; j < dta.getNElements(); j++) {
                float x = dta.getFloatElement(j)[0];
                avg += x;
                s += x * x;
            }
            avg /= dta.getNElements();
            s = (float) (sqrt(s / dta.getNElements() - avg * avg));
            s *= (dta.getPreferredPhysMaxValue() - dta.getPreferredPhysMinValue()) /
                 (dta.getPreferredMaxValue()     - dta.getPreferredMinValue());
            indices[n] = i;
            if (n == 0)
                componentTableModel.addRow(new Object[]{dta.getName(), true, defaultColors[0],
                                                        String.format("%5.1f", dta.getPreferredPhysMinValue()),
                                                        String.format("%5.1f", cnvToPhysVal(dta, avg)),
                                                        String.format("%5.1f", dta.getPreferredPhysMaxValue()),
                                                        String.format("%5.1f", s)});
            else
                componentTableModel.addRow(new Object[]{dta.getName(), false, defaultColors[n % 9],
                                                        String.format("%5.1f", dta.getPreferredPhysMinValue()),
                                                        String.format("%5.1f", cnvToPhysVal(dta, avg)),
                                                        String.format("%5.1f", dta.getPreferredPhysMaxValue()),
                                                        String.format("%5.1f", s)});
            n += 1;
        }
        DisplayedData[] data = new DisplayedData[n];
        for (int i = 0; i < n; i++)
            data[i] = new DisplayedData(indices[i], i == 0, (Color) (componentTableModel.getValueAt(i, 2)));
        params.setDisplayedData(data);
        componentTableModel.addTableModelListener(new TableModelListener()
        {
            public void tableChanged(TableModelEvent e)
            {
                fire();
            }
        });
        componentTable.setModel(componentTableModel);
        componentTable.setValueAt(true, 0, 1);
        TableColumnModel colModel = componentTable.getColumnModel();
        colModel.getColumn(0).setCellRenderer(new ComponentRenderer());
        colModel.getColumn(0).setPreferredWidth(100);
        colModel.getColumn(1).setPreferredWidth(10);
        colModel.getColumn(2).setPreferredWidth(10);
        colModel.getColumn(2).setCellRenderer(new ColorRenderer());
        colModel.getColumn(2).setCellEditor(new ColorEditor());
        colModel.getColumn(2).setPreferredWidth(10);
        colModel.getColumn(3).setPreferredWidth(35);
        colModel.getColumn(4).setPreferredWidth(35);
        colModel.getColumn(5).setPreferredWidth(35);
        colModel.getColumn(6).setPreferredWidth(35);
        ArrayList<String> argNames = new ArrayList<>();
        argNames.add("index");
        if (inField.hasCoords()) {
            argNames.add("x");
            argNames.add("y");
            argNames.add("z");
        }
        for (int i = 0; i < inData.size(); i++) {
            DataArray dta = inData.get(i);
            if (dta.isNumeric() && dta.getVectorLength() == 1)
                argNames.add(dta.getName());
        }
        argumentSelector.setModel(new DefaultComboBoxModel(argNames.toArray()));
        params.setActive(true);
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

    private void fire()
    {
        if (params == null)
            return;
        DisplayedData[] data = params.getDisplayedData();
        for (int i = 0; i < componentTable.getRowCount(); i++) {
            data[i].setColor((Color) componentTable.getValueAt(i, 2));
            data[i].setDisplayed((Boolean) componentTable.getValueAt(i, 1));
        }
        params.updateTable();
    }

    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        buttonGroup1 = new javax.swing.ButtonGroup();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel5 = new javax.swing.JPanel();
        argumentRangeSlider = new pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider();
        valueRangeSlider = new pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider();
        argumentSelector = new javax.swing.JComboBox();
        jLabel3 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        componentTable = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        xRangeSlider = new pl.edu.icm.visnow.gui.widgets.SubRangeSlider.SubRangeSlider();
        yRangeSlider = new pl.edu.icm.visnow.gui.widgets.SubRangeSlider.SubRangeSlider();
        jumpBox = new javax.swing.JCheckBox();
        dragAreaButton = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        orientationCheckBox = new javax.swing.JCheckBox();
        jPanel6 = new javax.swing.JPanel();
        fontSizeSlider = new javax.swing.JSlider();
        jLabel1 = new javax.swing.JLabel();
        xLabelField = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        yLabelField = new javax.swing.JTextField();
        lineWidthSlider = new pl.edu.icm.visnow.gui.widgets.FloatSlider();
        legendBox = new javax.swing.JCheckBox();
        frameBox = new javax.swing.JCheckBox();
        fillBox = new javax.swing.JCheckBox();
        fgrColorEditor = new pl.edu.icm.visnow.gui.widgets.ColorEditor();
        jPanel1 = new javax.swing.JPanel();
        bgrColorEditor = new pl.edu.icm.visnow.gui.widgets.ColorEditor();
        jLabel4 = new javax.swing.JLabel();
        windowBbgrButton = new javax.swing.JRadioButton();
        userBgrButton = new javax.swing.JRadioButton();
        jPanel2 = new javax.swing.JPanel();
        titleField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        refreshButton = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();

        setMinimumSize(new java.awt.Dimension(180, 500));
        setPreferredSize(new java.awt.Dimension(230, 600));
        setLayout(new java.awt.GridBagLayout());

        jTabbedPane1.setName("jTabbedPane1"); // NOI18N

        jPanel5.setName("jPanel5"); // NOI18N
        jPanel5.setLayout(new java.awt.GridBagLayout());

        argumentRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder("argument range"));
        argumentRangeSlider.setName("argumentRangeSlider"); // NOI18N
        argumentRangeSlider.setPaintLabels(true);
        argumentRangeSlider.setPaintTicks(true);
        argumentRangeSlider.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                argumentRangeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        jPanel5.add(argumentRangeSlider, gridBagConstraints);

        valueRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder("value range"));
        valueRangeSlider.setName("valueRangeSlider"); // NOI18N
        valueRangeSlider.setPaintLabels(true);
        valueRangeSlider.setPaintTicks(true);
        valueRangeSlider.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                valueRangeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel5.add(valueRangeSlider, gridBagConstraints);

        argumentSelector.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "index", "x", "y", "z" }));
        argumentSelector.setName("argumentSelector"); // NOI18N
        argumentSelector.addItemListener(new java.awt.event.ItemListener()
        {
            public void itemStateChanged(java.awt.event.ItemEvent evt)
            {
                argumentSelectorItemStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel5.add(argumentSelector, gridBagConstraints);

        jLabel3.setText("argument axis");
        jLabel3.setName("jLabel3"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        jPanel5.add(jLabel3, gridBagConstraints);

        jPanel8.setName("jPanel8"); // NOI18N

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        jPanel5.add(jPanel8, gridBagConstraints);

        jScrollPane1.setMinimumSize(new java.awt.Dimension(180, 100));
        jScrollPane1.setName("jScrollPane1"); // NOI18N
        jScrollPane1.setPreferredSize(new java.awt.Dimension(220, 150));

        componentTable.setModel(componentTableModel);
        componentTable.setName("componentTable"); // NOI18N
        jScrollPane1.setViewportView(componentTable);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        jPanel5.add(jScrollPane1, gridBagConstraints);

        jTabbedPane1.addTab("data", jPanel5);

        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        jPanel4.setName("jPanel4"); // NOI18N
        jPanel4.setLayout(new java.awt.GridBagLayout());

        xRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "horizontal position", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        xRangeSlider.setBottomValue(30);
        xRangeSlider.setFont(new java.awt.Font("Dialog", 0, 10)); // NOI18N
        xRangeSlider.setMinimumSize(new java.awt.Dimension(60, 55));
        xRangeSlider.setName("xRangeSlider"); // NOI18N
        xRangeSlider.setPaintLabels(true);
        xRangeSlider.setPaintTicks(true);
        xRangeSlider.setPreferredSize(new java.awt.Dimension(200, 60));
        xRangeSlider.setTopValue(90);
        xRangeSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                xRangeSliderStateChanged(evt);
            }
        });

        javax.swing.GroupLayout xRangeSliderLayout = new javax.swing.GroupLayout(xRangeSlider);
        xRangeSlider.setLayout(xRangeSliderLayout);
        xRangeSliderLayout.setHorizontalGroup(
            xRangeSliderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 280, Short.MAX_VALUE)
        );
        xRangeSliderLayout.setVerticalGroup(
            xRangeSliderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 54, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel4.add(xRangeSlider, gridBagConstraints);

        yRangeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "vertical position", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        yRangeSlider.setBottomValue(75);
        yRangeSlider.setFont(new java.awt.Font("Dialog", 0, 10)); // NOI18N
        yRangeSlider.setMinimumSize(new java.awt.Dimension(60, 55));
        yRangeSlider.setName("yRangeSlider"); // NOI18N
        yRangeSlider.setPaintLabels(true);
        yRangeSlider.setPaintTicks(true);
        yRangeSlider.setPreferredSize(new java.awt.Dimension(200, 60));
        yRangeSlider.setTopValue(97);
        yRangeSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                yRangeSliderStateChanged(evt);
            }
        });

        javax.swing.GroupLayout yRangeSliderLayout = new javax.swing.GroupLayout(yRangeSlider);
        yRangeSlider.setLayout(yRangeSliderLayout);
        yRangeSliderLayout.setHorizontalGroup(
            yRangeSliderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 280, Short.MAX_VALUE)
        );
        yRangeSliderLayout.setVerticalGroup(
            yRangeSliderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 54, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel4.add(yRangeSlider, gridBagConstraints);

        jumpBox.setText("anchor origin");
        jumpBox.setToolTipText("click in 3D window to position graph origin");
        jumpBox.setName("jumpBox"); // NOI18N
        jumpBox.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jumpBoxActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        jPanel4.add(jumpBox, gridBagConstraints);

        dragAreaButton.setText("drag area");
        dragAreaButton.setToolTipText("shift-drag graph area in 3D window");
        dragAreaButton.setName("dragAreaButton"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        jPanel4.add(dragAreaButton, gridBagConstraints);

        jPanel7.setName("jPanel7"); // NOI18N

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 286, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        jPanel4.add(jPanel7, gridBagConstraints);

        orientationCheckBox.setText("vertical orientation");
        orientationCheckBox.setName("orientationCheckBox"); // NOI18N
        orientationCheckBox.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                orientationCheckBoxActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = -53;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel4.add(orientationCheckBox, gridBagConstraints);

        jTabbedPane1.addTab("position", jPanel4);

        jPanel6.setName("jPanel6"); // NOI18N
        jPanel6.setLayout(new java.awt.GridBagLayout());

        fontSizeSlider.setFont(new java.awt.Font("Dialog", 0, 10)); // NOI18N
        fontSizeSlider.setMajorTickSpacing(5);
        fontSizeSlider.setMaximum(40);
        fontSizeSlider.setMinimum(10);
        fontSizeSlider.setMinorTickSpacing(1);
        fontSizeSlider.setPaintLabels(true);
        fontSizeSlider.setPaintTicks(true);
        fontSizeSlider.setValue(15);
        fontSizeSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "font size", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        fontSizeSlider.setName("fontSizeSlider"); // NOI18N
        fontSizeSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                fontSizeSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel6.add(fontSizeSlider, gridBagConstraints);

        jLabel1.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        jLabel1.setText("x axis label");
        jLabel1.setName("jLabel1"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.ipadx = -68;
        gridBagConstraints.ipady = -15;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel6.add(jLabel1, gridBagConstraints);

        xLabelField.setText("x");
        xLabelField.setName("xLabelField"); // NOI18N
        xLabelField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                xLabelFieldActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel6.add(xLabelField, gridBagConstraints);

        jLabel2.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        jLabel2.setText("y axis label");
        jLabel2.setName("jLabel2"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.ipadx = -68;
        gridBagConstraints.ipady = -15;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel6.add(jLabel2, gridBagConstraints);

        yLabelField.setText("y");
        yLabelField.setName("yLabelField"); // NOI18N
        yLabelField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                yLabelFieldActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel6.add(yLabelField, gridBagConstraints);

        lineWidthSlider.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "line width", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        lineWidthSlider.setMax(6.0F);
        lineWidthSlider.setMinimumSize(new java.awt.Dimension(90, 58));
        lineWidthSlider.setName("lineWidthSlider"); // NOI18N
        lineWidthSlider.setPreferredSize(new java.awt.Dimension(200, 61));
        lineWidthSlider.setShowingFields(false);
        lineWidthSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                lineWidthSliderStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        jPanel6.add(lineWidthSlider, gridBagConstraints);

        legendBox.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        legendBox.setText("show color legend");
        legendBox.setName("legendBox"); // NOI18N
        legendBox.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                legendBoxActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel6.add(legendBox, gridBagConstraints);

        frameBox.setText("draw frame");
        frameBox.setName("frameBox"); // NOI18N
        frameBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                frameBoxActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        jPanel6.add(frameBox, gridBagConstraints);

        fillBox.setText("fill area");
        fillBox.setName("fillBox"); // NOI18N
        fillBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fillBoxActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        jPanel6.add(fillBox, gridBagConstraints);

        fgrColorEditor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        fgrColorEditor.setBrightness(100);
        fgrColorEditor.setName("fgrColorEditor"); // NOI18N
        fgrColorEditor.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                fgrColorEditorStateChanged(evt);
            }
        });

        javax.swing.GroupLayout fgrColorEditorLayout = new javax.swing.GroupLayout(fgrColorEditor);
        fgrColorEditor.setLayout(fgrColorEditorLayout);
        fgrColorEditorLayout.setHorizontalGroup(
            fgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 108, Short.MAX_VALUE)
        );
        fgrColorEditorLayout.setVerticalGroup(
            fgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 22, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 2, 0);
        jPanel6.add(fgrColorEditor, gridBagConstraints);

        jPanel1.setName("jPanel1"); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        jPanel6.add(jPanel1, gridBagConstraints);

        bgrColorEditor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        bgrColorEditor.setBrightness(0);
        bgrColorEditor.setName("bgrColorEditor"); // NOI18N
        bgrColorEditor.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                bgrColorEditorStateChanged(evt);
            }
        });

        javax.swing.GroupLayout bgrColorEditorLayout = new javax.swing.GroupLayout(bgrColorEditor);
        bgrColorEditor.setLayout(bgrColorEditorLayout);
        bgrColorEditorLayout.setHorizontalGroup(
            bgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 108, Short.MAX_VALUE)
        );
        bgrColorEditorLayout.setVerticalGroup(
            bgrColorEditorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 19, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 2, 0);
        jPanel6.add(bgrColorEditor, gridBagConstraints);

        jLabel4.setText("<html>foreground<p>color</html>");
        jLabel4.setName("jLabel4"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        jPanel6.add(jLabel4, gridBagConstraints);

        buttonGroup1.add(windowBbgrButton);
        windowBbgrButton.setSelected(true);
        windowBbgrButton.setText("window background");
        windowBbgrButton.setName("windowBbgrButton"); // NOI18N
        windowBbgrButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                windowBbgrButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel6.add(windowBbgrButton, gridBagConstraints);

        buttonGroup1.add(userBgrButton);
        userBgrButton.setText("background color");
        userBgrButton.setName("userBgrButton"); // NOI18N
        userBgrButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                userBgrButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel6.add(userBgrButton, gridBagConstraints);

        jPanel2.setName("jPanel2"); // NOI18N
        jPanel2.setLayout(new java.awt.GridBagLayout());

        titleField.setName("titleField"); // NOI18N
        titleField.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                titleFieldActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 283;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        jPanel2.add(titleField, gridBagConstraints);

        jLabel5.setText("title");
        jLabel5.setName("jLabel5"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 6, 2, 6);
        jPanel2.add(jLabel5, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 2;
        jPanel6.add(jPanel2, gridBagConstraints);

        jTabbedPane1.addTab("presentation", jPanel6);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(jTabbedPane1, gridBagConstraints);

        refreshButton.setText("refresh");
        refreshButton.setName("refreshButton"); // NOI18N
        refreshButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                refreshButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        add(refreshButton, gridBagConstraints);

        jPanel9.setName("jPanel9"); // NOI18N

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 293, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(jPanel9, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void fgrColorEditorStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_fgrColorEditorStateChanged
    {//GEN-HEADEREND:event_fgrColorEditorStateChanged
        if (params != null)
            params.setColor(fgrColorEditor.getColor());
    }//GEN-LAST:event_fgrColorEditorStateChanged

    private void xRangeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_xRangeSliderStateChanged
    {//GEN-HEADEREND:event_xRangeSliderStateChanged
        if (params != null && !xRangeSlider.isAdjusting())
            params.setHorizontalExtents(xRangeSlider.getBottomValue(), xRangeSlider.getTopValue());
    }//GEN-LAST:event_xRangeSliderStateChanged

    private void yRangeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_yRangeSliderStateChanged
    {//GEN-HEADEREND:event_yRangeSliderStateChanged
        if (params != null && !yRangeSlider.isAdjusting())
            params.setVerticalExtents(yRangeSlider.getBottomValue(), yRangeSlider.getTopValue());
    }//GEN-LAST:event_yRangeSliderStateChanged

    private void xLabelFieldActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_xLabelFieldActionPerformed
    {//GEN-HEADEREND:event_xLabelFieldActionPerformed
        if (params == null)
            return;
        params.getAxesLabels()[0] = xLabelField.getText();
        params.fireStateChanged();
    }//GEN-LAST:event_xLabelFieldActionPerformed

    private void yLabelFieldActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_yLabelFieldActionPerformed
    {//GEN-HEADEREND:event_yLabelFieldActionPerformed
        if (params == null)
            return;
        params.getAxesLabels()[1] = yLabelField.getText();
        params.fireStateChanged();
    }//GEN-LAST:event_yLabelFieldActionPerformed

    private void fontSizeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_fontSizeSliderStateChanged
    {//GEN-HEADEREND:event_fontSizeSliderStateChanged
        if (params != null && !fontSizeSlider.getValueIsAdjusting())
            params.setFontSize(fontSizeSlider.getValue() / 1000.f);
    }//GEN-LAST:event_fontSizeSliderStateChanged

    private void lineWidthSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_lineWidthSliderStateChanged
    {//GEN-HEADEREND:event_lineWidthSliderStateChanged
        if (params != null && !lineWidthSlider.isAdjusting())
            params.setLineWidth(lineWidthSlider.getVal());
    }//GEN-LAST:event_lineWidthSliderStateChanged

    private void titleFieldActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_titleFieldActionPerformed
    {//GEN-HEADEREND:event_titleFieldActionPerformed
        if (params != null)
            params.setTitle(titleField.getText());
    }//GEN-LAST:event_titleFieldActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_refreshButtonActionPerformed
    {//GEN-HEADEREND:event_refreshButtonActionPerformed
        if (params != null)
            params.setRefresh(true);
    }//GEN-LAST:event_refreshButtonActionPerformed

    private void legendBoxActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_legendBoxActionPerformed
    {//GEN-HEADEREND:event_legendBoxActionPerformed
        if (params != null)
            params.setColorLegend(legendBox.isSelected());
    }//GEN-LAST:event_legendBoxActionPerformed

    private void orientationCheckBoxActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_orientationCheckBoxActionPerformed
    {//GEN-HEADEREND:event_orientationCheckBoxActionPerformed
        if (params != null)
            params.setVertical(orientationCheckBox.isSelected());
    }//GEN-LAST:event_orientationCheckBoxActionPerformed

    private void argumentSelectorItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_argumentSelectorItemStateChanged
    {//GEN-HEADEREND:event_argumentSelectorItemStateChanged
        if (params != null)
            params.setArgument((String)argumentSelector.getSelectedItem());
    }//GEN-LAST:event_argumentSelectorItemStateChanged

    private void argumentRangeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_argumentRangeSliderStateChanged
    {//GEN-HEADEREND:event_argumentRangeSliderStateChanged
        if (params != null && !argumentRangeSlider.isAdjusting())
            params.setArgumentRange(argumentRangeSlider.getBottomValue(), argumentRangeSlider.getTopValue());
    }//GEN-LAST:event_argumentRangeSliderStateChanged

    private void valueRangeSliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_valueRangeSliderStateChanged
    {//GEN-HEADEREND:event_valueRangeSliderStateChanged
        if (params != null && !valueRangeSlider.isAdjusting())
            params.setValueRange(valueRangeSlider.getBottomValue(), valueRangeSlider.getTopValue());
    }//GEN-LAST:event_valueRangeSliderStateChanged

    private void frameBoxActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_frameBoxActionPerformed
    {//GEN-HEADEREND:event_frameBoxActionPerformed
        if (params != null)
            params.setDrawFrame(frameBox.isSelected());
    }//GEN-LAST:event_frameBoxActionPerformed

    private void fillBoxActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_fillBoxActionPerformed
    {//GEN-HEADEREND:event_fillBoxActionPerformed
        if (params != null)
            params.setFillRect(fillBox.isSelected());
    }//GEN-LAST:event_fillBoxActionPerformed

    private void jumpBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jumpBoxActionPerformed
        if (params != null)
            params.setUpdateOrigin(jumpBox.isSelected());
    }//GEN-LAST:event_jumpBoxActionPerformed

    private void bgrColorEditorStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_bgrColorEditorStateChanged
        if (params != null)
            params.setBgrColor(bgrColorEditor.getColor());
    }//GEN-LAST:event_bgrColorEditorStateChanged

    private void bgrSelect()
    {
        if (params != null)
            {          
                params.setAutoBgr(windowBbgrButton.isSelected());
                windowBbgrButton.setVisible(userBgrButton.isSelected());
                userBgrButton.setVisible(!userBgrButton.isSelected());
                bgrColorEditor.setVisible(userBgrButton.isSelected());
            }
    }
    
    private void windowBbgrButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_windowBbgrButtonActionPerformed
        bgrSelect();
    }//GEN-LAST:event_windowBbgrButtonActionPerformed

    private void userBgrButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_userBgrButtonActionPerformed
        bgrSelect();
    }//GEN-LAST:event_userBgrButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider argumentRangeSlider;
    private javax.swing.JComboBox argumentSelector;
    private pl.edu.icm.visnow.gui.widgets.ColorEditor bgrColorEditor;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JTable componentTable;
    private javax.swing.JButton dragAreaButton;
    private pl.edu.icm.visnow.gui.widgets.ColorEditor fgrColorEditor;
    private javax.swing.JCheckBox fillBox;
    private javax.swing.JSlider fontSizeSlider;
    private javax.swing.JCheckBox frameBox;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JCheckBox jumpBox;
    private javax.swing.JCheckBox legendBox;
    private pl.edu.icm.visnow.gui.widgets.FloatSlider lineWidthSlider;
    private javax.swing.JCheckBox orientationCheckBox;
    private javax.swing.JButton refreshButton;
    private javax.swing.JTextField titleField;
    private javax.swing.JRadioButton userBgrButton;
    private pl.edu.icm.visnow.gui.widgets.FloatSubRangeSlider.FloatSubRangeSlider valueRangeSlider;
    private javax.swing.JRadioButton windowBbgrButton;
    private javax.swing.JTextField xLabelField;
    private pl.edu.icm.visnow.gui.widgets.SubRangeSlider.SubRangeSlider xRangeSlider;
    private javax.swing.JTextField yLabelField;
    private pl.edu.icm.visnow.gui.widgets.SubRangeSlider.SubRangeSlider yRangeSlider;
    // End of variables declaration//GEN-END:variables
}
