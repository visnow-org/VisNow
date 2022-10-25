/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package org.visnow.vn.lib.basic.filters.ThresholdCategorization;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import static java.awt.image.BufferedImage.TYPE_INT_RGB;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.gui.widgets.ColorEditor;
import static org.visnow.vn.lib.basic.filters.ThresholdCategorization.ThresholdCategorizationShared.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI;

/**
 *
 * @author know
 */
public class GUI extends javax.swing.JPanel 
{
    private final Class[] colClasses = {String.class, String.class, Color.class, String.class};
    private final int COLOR_COLUMN_WIDTH = 40;
    private final int THR_COLUMN_WIDTH = 65;
    
    public class CategoryTableModel extends DefaultTableModel
    {
        protected int columns = 5;
        protected int selectedRow = -1;
        protected int selectedColumn = -1;

        public CategoryTableModel()
        {
            super(new String[]{"low", "up", "color", "category"}, 0);
        }

        @Override
        public Class getColumnClass(int c)
        {
            return colClasses[c];
        }

        @Override
        public boolean isCellEditable(int row, int col)
        {
            return col != 2;
        }

        public void setSelectedRow(int selectedRow) {
            this.selectedRow = selectedRow;
        }
        
        public void updateFromParams()
        {
            this.setRowCount(0);
            if (params == null)
                return;
            for (int i = 0; i < params.get(CATEGORIES).size(); i++)
                addRow(new Object[] {String.format("%6.2f", thresholds.get(i)), 
                                     String.format("%6.2f", thresholds.get(i + 1)),
                                     categories.get(i).color, 
                                     categories.get(i).name});
        }
    }
    
    private final CategoryTableModel categoryTableModel = new CategoryTableModel();

    class ComponentRenderer extends DefaultTableCellRenderer
    {
        JLabel lbl = new JLabel();
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            Color col = (Color)value;
            BufferedImage im = new BufferedImage(COLOR_COLUMN_WIDTH, ROW_HEIGHT, TYPE_INT_RGB);
            int[] raster = new int[COLOR_COLUMN_WIDTH * ROW_HEIGHT];
            float t = col.getAlpha() / 255f;
            for (int i = 0, l = 0; i < ROW_HEIGHT; i++)
                for (int j = 0; j < COLOR_COLUMN_WIDTH; j++, l++) {
                    int g = (i / 4 + j / 4) % 2 == 0 ? 0 : 255;
                    raster[l] = ( 255 << 24) |
                                ((int)(t * col.getRed()   + (1 -t) * g) << 16) |
                                ((int)(t * col.getGreen() + (1 -t) * g) << 8) |
                                 (int)(t * col.getBlue()  + (1 -t) * g);
                }
            im.setRGB(0, 0, COLOR_COLUMN_WIDTH, ROW_HEIGHT, raster, 0, COLOR_COLUMN_WIDTH);
            lbl.setIcon(new ImageIcon(im));
            return lbl;
        }
    }
    
    private final int ROW_HEIGHT = 20;
    private Parameters params;
    private DataArraySchema dataSchema;
    
    private Vector<CategoryDescription> categories;
    private Vector<Double> thresholds;
    
    /**
     * Creates new form GUI
     */
    public GUI() {
        initComponents();
        runButton.addActionListener(evt -> params.set(RUN, true));
        categoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryTableModel.addRow(new Object[]{-1000, 1000, Color.GREEN, "all"});
        setTableLAF();
        categoryTable.getSelectionModel().addListSelectionListener(e -> {
                colorEditor.setColor(categories.get(e.getFirstIndex()).color);
                transparencySlder.setValue(categories.get(e.getFirstIndex()).color.getAlpha());
        });
        colorEditor.addChangeListener(evt -> updateSelectedColor());
        transparencySlder.addChangeListener(evt -> updateSelectedColor());
        thrField.addActionListener(evt -> addThreshold());
    }

    private void setTableLAF()
    {
        categoryTable.setFont(new java.awt.Font("Dialog", 0, 12));
        categoryTable.setAutoscrolls(false);
        categoryTable.setGridColor(new java.awt.Color(200, 200, 200));
        categoryTable.setSelectionBackground(new java.awt.Color(200, 200, 200));
        TableColumnModel colModel = categoryTable.getColumnModel();
        colModel.getColumn(0).setPreferredWidth(THR_COLUMN_WIDTH);
        colModel.getColumn(0).setMaxWidth(2 * THR_COLUMN_WIDTH);
        colModel.getColumn(1).setPreferredWidth(THR_COLUMN_WIDTH);
        colModel.getColumn(1).setMaxWidth(2 * THR_COLUMN_WIDTH);
        colModel.getColumn(2).setCellRenderer(new ComponentRenderer());
        colModel.getColumn(2).setPreferredWidth(COLOR_COLUMN_WIDTH);
        colModel.getColumn(2).setMaxWidth(COLOR_COLUMN_WIDTH);
//        categoryTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        categoryTableModel.addTableModelListener(evt -> tableModelChanged(evt));
    }

    private void updateSelectedColor()
    {
        if (colorEditor.isAdjusting() || transparencySlder.getValueIsAdjusting() || 
            categoryTable.getSelectedRow() < 0  || 
            categoryTable.getSelectedRow() >= categoryTableModel.getRowCount())
            return;
        Color opaqueColor = colorEditor.getColor();
        Color finalColor = new Color(opaqueColor.getRed(),
                                     opaqueColor.getGreen(),
                                     opaqueColor.getBlue(),
                                     transparencySlder.getValue());
        categoryTableModel.setValueAt(finalColor, categoryTable.getSelectedRow(), 2);
        categories.get(categoryTable.getSelectedRow()).setColor(finalColor);
        categoryTable.repaint();
        params.fireStateChanged();
    }
    
    private void tableModelChanged(TableModelEvent evt)
    {
        int row = evt.getFirstRow();
        int col = evt.getColumn();
        switch (col) {
        case 0:
            if (row < 1)
                break;
            try {
                double d = Double.parseDouble((String)categoryTable.getValueAt(row, col));
                if (d > thresholds.get(row - 1) && d < thresholds.get(row + 1)) {
                    thresholds.remove(row);
                    thresholds.add(row, d);
                    categoryTableModel.updateFromParams();
                }
            } catch (NumberFormatException e) {
            }
            break;

        case 1:
            if (row == categories.size() - 1)
                break;
            try {
                double d = Double.parseDouble((String)categoryTable.getValueAt(row, col));
                if (d > thresholds.get(row) && d < thresholds.get(row + 2)) {
                    thresholds.remove(row + 1);
                    thresholds.add(row + 1, d);
                    categoryTableModel.updateFromParams();
                }
            } catch (NumberFormatException e) {
            }
            break;

        case 3:
            CategoryDescription cD = categories.get(row);
            categories.remove(row);
            categories.add(new CategoryDescription(0, (String)categoryTable.getValueAt(row, col), cD.color));
            break;
        }
    }
    
    private void splitInterval()
    {
        int k = categoryTable.getSelectedRow();
        if (k < 0 || k >= categoryTable.getRowCount())
            return;
        Double d = (thresholds.get(k) + thresholds.get(k + 1)) / 2;
        categories.add(k + 1, 
                       new CategoryDescription(0, "new category", 
                                               new Color((float)Math.random(),
                                                         (float)Math.random(),
                                                         (float)Math.random(), 1f)));
        thresholds.add(k + 1, d);
        categoryTableModel.updateFromParams();
    }
    
    private void addThreshold()
    {
        try {
            double v = Double.parseDouble(thrField.getText());
            int low = 0 , up = thresholds.size() - 1;
            if (v <= low || v >= thresholds.get(up))
                return;
            while (up - low > 1) {
                int mid = (low + up) / 2;
                if (v < thresholds.get(mid))
                    up = mid;
                else
                    low = mid;
            }
            categories.add(low + 1, 
                       new CategoryDescription(0, "new category", 
                                               new Color((float)Math.random(),
                                                         (float)Math.random(),
                                                         (float)Math.random(), 1f)));
            thresholds.add(low + 1, v);
            categoryTableModel.updateFromParams();
        } catch (NumberFormatException e) {
        }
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

        componentChooser = new ComponentFeatureUI(false);
        runButton = new JButton();
        filler1 = new Box.Filler(new Dimension(0, 0), new Dimension(0, 0), new Dimension(0, 32767));
        jPanel1 = new JPanel();
        jScrollPane1 = new JScrollPane();
        categoryTable = new JTable();
        jPanel3 = new JPanel();
        colorEditor = new ColorEditor();
        transparencySlder = new JSlider();
        jLabel9 = new JLabel();
        jLabel10 = new JLabel();
        jLabel1 = new JLabel();
        thrField = new JTextField();

        setLayout(new GridBagLayout());
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(componentChooser, gridBagConstraints);

        runButton.setText("run");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(runButton, gridBagConstraints);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.weighty = 1.0;
        add(filler1, gridBagConstraints);

        jPanel1.setBorder(BorderFactory.createEtchedBorder());
        jPanel1.setMinimumSize(new Dimension(199, 350));
        jPanel1.setPreferredSize(new Dimension(288, 400));
        jPanel1.setLayout(new GridBagLayout());

        categoryTable.setFont(new Font("Dialog", 0, 16)); // NOI18N
        categoryTable.setModel(categoryTableModel);
        categoryTable.setRowHeight(ROW_HEIGHT);
        categoryTable.setRowSelectionAllowed(false);
        jScrollPane1.setViewportView(categoryTable);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        jPanel1.add(jScrollPane1, gridBagConstraints);

        jPanel3.setBorder(BorderFactory.createEtchedBorder());
        jPanel3.setLayout(new GridBagLayout());
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weighty = 1.0;
        jPanel3.add(colorEditor, gridBagConstraints);

        transparencySlder.setMaximum(255);
        transparencySlder.setValue(255);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new Insets(9, 0, 9, 0);
        jPanel3.add(transparencySlder, gridBagConstraints);

        jLabel9.setText("color");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new Insets(0, 10, 0, 10);
        jPanel3.add(jLabel9, gridBagConstraints);

        jLabel10.setText("opacity");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new Insets(0, 10, 0, 10);
        jPanel3.add(jLabel10, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        jPanel1.add(jPanel3, gridBagConstraints);

        jLabel1.setText("add threshold");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        jPanel1.add(jLabel1, gridBagConstraints);

        thrField.setText("0");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new Insets(2, 26, 2, 0);
        jPanel1.add(thrField, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        add(jPanel1, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    public void setComponent()
    {
        dataSchema = params.get(COMPONENT).getComponentSchema();
        thresholds.clear();
        thresholds.add(dataSchema.getPreferredPhysMinValue());
        thresholds.add(dataSchema.getPreferredPhysMaxValue());
        categories.clear();
        categories.add(new CategoryDescription(0, "bgr", new Color(0f,0f,0f,0f)));
        categoryTableModel.updateFromParams();
    }
    
    public void setParams(Parameters params)
    {
        this.params = params;
        componentChooser.setComponentFeature(params.get(COMPONENT));
        categories = params.get(CATEGORIES);
        thresholds = params.get(THRESHOLDS);
        params.get(COMPONENT).addChangeListener(ch -> setComponent());
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JTable categoryTable;
    private ColorEditor colorEditor;
    private ComponentFeatureUI componentChooser;
    private Box.Filler filler1;
    private JLabel jLabel1;
    private JLabel jLabel10;
    private JLabel jLabel9;
    private JPanel jPanel1;
    private JPanel jPanel3;
    private JScrollPane jScrollPane1;
    private JButton runButton;
    private JTextField thrField;
    private JSlider transparencySlder;
    // End of variables declaration//GEN-END:variables
}
