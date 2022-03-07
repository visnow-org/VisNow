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

package org.visnow.vn.geometries.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.MouseInfo;
import java.awt.image.BufferedImage;
import static java.awt.image.BufferedImage.TYPE_INT_RGB;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.datamaps.ColorMapManager;
import org.visnow.vn.datamaps.widgets.ColorMapCellRenderer;
import org.visnow.vn.geometries.parameters.ComponentColorMap;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.visnow.vn.datamaps.colormap1d.RGBChannelColorMap1D;
import org.visnow.vn.datamaps.colormap1d.RGBChannelColorMap1D.ColorKnot;
import org.visnow.vn.geometries.parameters.CategoryMappingParams;
import org.visnow.vn.lib.basic.writers.WriteSTL.WriteSTL;
import org.visnow.vn.system.main.VisNow;
import org.visnow.vn.system.swing.filechooser.VNFileChooser;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class CategoryMappingPanel extends javax.swing.JPanel
{

    private final int COLOR_COLUMN_WIDTH = 60;
    private final int ROW_HEIGHT = 20;
    private String path = null;
    private String lastPath = null;
    private CategoryMappingParams params;

    private CategoryDescription[] content;
    private CategoryDescription updatedData;
    private CategoryTableModel componentTableModel = new CategoryTableModel();
    private final Class[] colClasses = {Color.class, String.class};

    private ComponentColorMap map = new ComponentColorMap();
    private int currentMapIndex = -1;

    private ColorMapCellRenderer comboBoxRenderer = new ColorMapCellRenderer();

    public class CategoryTableModel extends DefaultTableModel
    {
        protected int columns = 2;
        protected int selectedRow = -1;
        protected int selectedColumn = -1;

        public CategoryTableModel()
        {
            super(new String[]{"color", "category"}, 0);
        }

        @Override
        public Class getColumnClass(int c)
        {
            return colClasses[c];
        }

        @Override
        public boolean isCellEditable(int row, int col)
        {
            return false;
        }

        public void setSelectedRow(int selectedRow) {
            this.selectedRow = selectedRow;
        }
    }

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

    /**
     * Creates new form ComponentColormappingPanel
     */
    public CategoryMappingPanel()
    {
        initComponents();
        colorMapCombo.setRenderer(comboBoxRenderer);
        colorMapCombo.setModel(ColorMapManager.getInstance().getColorMap1DListModel());
        categoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryTable.getColumnModel().getColumn(0).setCellRenderer(new ComponentRenderer());
        categoryTable.getSelectionModel().addListSelectionListener((ListSelectionEvent lse) -> {
            if (categoryTable.getSelectedRow() >= 0 && categoryTable.getSelectedRow() < content.length) {
                updatedData = content[categoryTable.getSelectedRow()];
                colorEditor.setColor(updatedData.getColor());
                transparencySlder.setValue(updatedData.getColor().getAlpha());

                presentationFrame.setBounds(MouseInfo.getPointerInfo().getLocation().x + 100,
                                            MouseInfo.getPointerInfo().getLocation().y, 260, 100);
                presentationFrame.setVisible(true);
            }
        });
    }

    private void setTableLAF()
    {
        categoryTable.setFont(new java.awt.Font("Dialog", 0, 10));
        categoryTable.setAutoscrolls(false);
        categoryTable.setGridColor(new java.awt.Color(200, 200, 200));
        TableColumnModel colModel = categoryTable.getColumnModel();
        colModel.getColumn(0).setCellRenderer(new ComponentRenderer());
        colModel.getColumn(0).setPreferredWidth(COLOR_COLUMN_WIDTH);
        colModel.getColumn(0).setMaxWidth(COLOR_COLUMN_WIDTH);
        categoryTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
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

        presentationFrame = new javax.swing.JFrame();
        colorEditor = new org.visnow.vn.gui.widgets.ColorEditor();
        transparencySlder = new javax.swing.JSlider();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        okButton = new javax.swing.JButton();
        applyButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        fileChooser = new javax.swing.JFileChooser();
        jScrollPane1 = new javax.swing.JScrollPane();
        categoryTable = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        colorMapCombo = new javax.swing.JComboBox();
        saveButton = new javax.swing.JButton();
        loadButton = new javax.swing.JButton();
        categoryComponentUI = new org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI(false);

        presentationFrame.getContentPane().setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weighty = 1.0;
        presentationFrame.getContentPane().add(colorEditor, gridBagConstraints);

        transparencySlder.setMaximum(255);
        transparencySlder.setValue(255);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(9, 0, 9, 0);
        presentationFrame.getContentPane().add(transparencySlder, gridBagConstraints);

        jLabel9.setText("color");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 10);
        presentationFrame.getContentPane().add(jLabel9, gridBagConstraints);

        jLabel10.setText("opacity");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 10);
        presentationFrame.getContentPane().add(jLabel10, gridBagConstraints);

        jPanel1.setMinimumSize(new java.awt.Dimension(267, 28));
        jPanel1.setPreferredSize(new java.awt.Dimension(267, 30));
        jPanel1.setLayout(new java.awt.GridLayout(1, 0));

        okButton.setText("OK");
        okButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                okButtonActionPerformed(evt);
            }
        });
        jPanel1.add(okButton);

        applyButton.setText("Apply");
        applyButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                applyButtonActionPerformed(evt);
            }
        });
        jPanel1.add(applyButton);

        cancelButton.setText("Cancel");
        cancelButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cancelButtonActionPerformed(evt);
            }
        });
        jPanel1.add(cancelButton);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        presentationFrame.getContentPane().add(jPanel1, gridBagConstraints);

        setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        setMinimumSize(new java.awt.Dimension(160, 200));
        setPreferredSize(new java.awt.Dimension(220, 320));
        setLayout(new java.awt.BorderLayout());

        categoryTable.setFont(new java.awt.Font("Dialog", 0, 16)); // NOI18N
        categoryTable.setModel(componentTableModel);
        categoryTable.setRowHeight(ROW_HEIGHT);
        categoryTable.setRowSelectionAllowed(false);
        jScrollPane1.setViewportView(categoryTable);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setLayout(new java.awt.GridLayout(2, 0, 2, 0));

        jLabel1.setText("global color map");
        jPanel2.add(jLabel1);

        colorMapCombo.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        colorMapCombo.setSelectedIndex(-1);
        colorMapCombo.addItemListener(new java.awt.event.ItemListener()
        {
            public void itemStateChanged(java.awt.event.ItemEvent evt)
            {
                colorMapComboItemStateChanged(evt);
            }
        });
        jPanel2.add(colorMapCombo);

        saveButton.setText("save");
        saveButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                saveButtonActionPerformed(evt);
            }
        });
        jPanel2.add(saveButton);

        loadButton.setText("load");
        loadButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                loadButtonActionPerformed(evt);
            }
        });
        jPanel2.add(loadButton);

        add(jPanel2, java.awt.BorderLayout.SOUTH);
        add(categoryComponentUI, java.awt.BorderLayout.PAGE_START);

        getAccessibleContext().setAccessibleName("");
    }// </editor-fold>//GEN-END:initComponents

    private void updateSelectedColor()
    {
        Color opaqueColor = colorEditor.getColor();
        Color finalColor = new Color(opaqueColor.getRed(),
                                     opaqueColor.getGreen(),
                                     opaqueColor.getBlue(),
                                     transparencySlder.getValue());
        updatedData.setColor(finalColor);
        if (categoryTable.getSelectedRow() >= 0 && categoryTable.getSelectedRow() < componentTableModel.getRowCount()) {
        componentTableModel.setValueAt(finalColor, categoryTable.getSelectedRow(), 0);
            categoryTable.repaint();
            params.fireStateChanged();
        }
    }

    private void okButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_okButtonActionPerformed
    {//GEN-HEADEREND:event_okButtonActionPerformed
        updateSelectedColor();
        presentationFrame.setVisible(false);
    }//GEN-LAST:event_okButtonActionPerformed

    private void applyButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_applyButtonActionPerformed
    {//GEN-HEADEREND:event_applyButtonActionPerformed
        updateSelectedColor();
    }//GEN-LAST:event_applyButtonActionPerformed

    private void cancelButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_cancelButtonActionPerformed
    {//GEN-HEADEREND:event_cancelButtonActionPerformed
        presentationFrame.setVisible(false);
    }//GEN-LAST:event_cancelButtonActionPerformed

    private void colorMapComboItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_colorMapComboItemStateChanged
    {//GEN-HEADEREND:event_colorMapComboItemStateChanged
        int k = colorMapCombo.getSelectedIndex();
        if (k == currentMapIndex)
            return;
        currentMapIndex = k;
        map.setMapIndex(k);
        if (map.getMap() instanceof RGBChannelColorMap1D) {
            List<ColorKnot> knots = ((RGBChannelColorMap1D)map.getMap()).getColorKnots();
            if (knots.size() >= content.length) {
                Color[] mapColors = new Color[knots.size()];
                for (int i = 0; i < mapColors.length; i++)
                    mapColors[i] = new Color(knots.get(i).getColor());
                if (content[0].name.toLowerCase().startsWith("back") || content[0].name.toLowerCase().startsWith("bgr"))
                    for (int i = 1; i < content.length; i++) {
                        content[i].setColor(mapColors[(i - 1) % mapColors.length]);
                        componentTableModel.setValueAt(content[i].color, i, 0);
                    }
                else
                    for (int i = 0; i < content.length; i++) {
                        content[i].setColor(mapColors[i % mapColors.length]);
                        componentTableModel.setValueAt(content[i].color, i, 0);
                    }
                categoryTable.repaint();
                params.fireStateChanged();
                return;
            }
        }
        int[] argbTable = map.getARGBColorTable();
        if (content == null || content.length < 1)
            return;
        if (content[0].name.toLowerCase().startsWith("back") || content[0].name.toLowerCase().startsWith("bgr"))
            for (int i = 1; i < content.length; i++) {
                int j = argbTable[(int)((argbTable.length - 1f) * (i - 1f) / (content.length - 1f))];
                Color c = new Color(j, true);
                content[i].setColor(c);
                componentTableModel.setValueAt(c, i, 0);
            }
        else
            for (int i = 0; i < content.length; i++) {
                int j = argbTable[(int)(((argbTable.length - 1) * i / (float)content.length))];
                Color c = new Color(j, true);
                content[i].setColor(c);
                componentTableModel.setValueAt(c, i, 0);
            }
        categoryTable.repaint();
        params.fireStateChanged();
    }//GEN-LAST:event_colorMapComboItemStateChanged

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_saveButtonActionPerformed
    {//GEN-HEADEREND:event_saveButtonActionPerformed
        if (lastPath != null)
            fileChooser.setCurrentDirectory(new File(lastPath));
        else if (VisNow.get() != null && VisNow.get().getMainConfig() != null)
            fileChooser.setCurrentDirectory(new File(VisNow.get().getMainConfig().
                        getUsableDataPath(CategoryMappingPanel.class)));
        FileNameExtensionFilter stlExtensionFilter = new FileNameExtensionFilter("MAP", "map");
        fileChooser.setFileFilter(stlExtensionFilter);
        int returnVal = fileChooser.showDialog(this, "Select");
        if (returnVal == JFileChooser.APPROVE_OPTION &&
            fileChooser.getSelectedFile() != null) {
            path = VNFileChooser.filenameWithExtenstionAddedIfNecessary(fileChooser.getSelectedFile(), stlExtensionFilter);
            lastPath = path.substring(0, path.lastIndexOf(File.separator));
            if (VisNow.get() != null && VisNow.get().getMainConfig() != null)
                VisNow.get().getMainConfig().setLastDataPath(lastPath, WriteSTL.class);
        }
        try {
            PrintWriter contentWriter = new PrintWriter(new FileOutputStream(path));
            for (CategoryDescription item : content)
                contentWriter.printf("%5d:%30s: %3d %3d %3d %3d%n",
                        item.value, item.name,
                        item.color.getRed(), item.color.getGreen(), item.color.getBlue(), item.color.getAlpha());
            contentWriter.print("user:\"category\";");
            for (CategoryDescription item : content)
                contentWriter.printf("\"%d:%s:%d %d %d %d\";",
                        item.value, item.name,
                        item.color.getRed(), item.color.getGreen(), item.color.getBlue(), item.color.getAlpha());
            contentWriter.println();
            contentWriter.close();
        } catch (Exception e) {
        }
    }//GEN-LAST:event_saveButtonActionPerformed

    private void loadButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_loadButtonActionPerformed
    {//GEN-HEADEREND:event_loadButtonActionPerformed
        if (lastPath != null)
            fileChooser.setCurrentDirectory(new File(lastPath));
        else if (VisNow.get() != null && VisNow.get().getMainConfig() != null)
            fileChooser.setCurrentDirectory(new File(VisNow.get().getMainConfig().
                        getUsableDataPath(CategoryMappingPanel.class)));
        FileNameExtensionFilter stlExtensionFilter = new FileNameExtensionFilter("MAP", "map");
        fileChooser.setFileFilter(stlExtensionFilter);
        int returnVal = fileChooser.showDialog(this, "Select");
        if (returnVal == JFileChooser.APPROVE_OPTION &&
            fileChooser.getSelectedFile() != null) {
            path = VNFileChooser.filenameWithExtenstionAddedIfNecessary(fileChooser.getSelectedFile(), stlExtensionFilter);
            lastPath = path.substring(0, path.lastIndexOf(File.separator));
            if (VisNow.get() != null && VisNow.get().getMainConfig() != null)
                VisNow.get().getMainConfig().setLastDataPath(lastPath, WriteSTL.class);
            Vector<CategoryDescription> inDescriptions = new Vector<>();
            try {
                LineNumberReader contentReader = new LineNumberReader(new FileReader(fileChooser.getSelectedFile()));
                String line = contentReader.readLine();
                while (line != null && !line.isEmpty() && !line.startsWith("user:")) {
                    String[] in = line.split(":");
                    if (in.length < 2 )
                        continue;
                    int k = Integer.parseInt(in[0].trim());
                    String s = in[1].trim();
                    if (in.length > 2) {
                        String[] c = in[2].split(" +");
                        int[]col = new int[4];
                        Arrays.fill(col, 255);
                        for (int i = 0; i < c.length; i++)
                            try {
                                col[i] = Integer.parseInt(c[i].trim());
                            }
                            catch (Exception e) {
                            }
                        inDescriptions.add(new CategoryDescription(k, s, new Color(col[0], col[1], col[2], col[3])));
                    }
                    line = contentReader.readLine();
                }
                contentReader.close();
            } catch (IOException e) {
            }
            for (CategoryDescription item : inDescriptions)
                System.out.println(item.toString());
        }
    }//GEN-LAST:event_loadButtonActionPerformed

    public void setParams(CategoryMappingParams params)
    {
        this.params = params;
        categoryComponentUI.setComponentFeature(params.getCategoryComponent());
        params.setUI(this);
    }

    public void setContent(CategoryDescription[] content)
    {
        this.content = content;
        componentTableModel.setRowCount(0);
        for (CategoryDescription item : content)
            componentTableModel.addRow(new Object[]{item.color, item.name});
        categoryTable.setModel(componentTableModel);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton applyButton;
    private javax.swing.JButton cancelButton;
    private org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeatureUI categoryComponentUI;
    private javax.swing.JTable categoryTable;
    private org.visnow.vn.gui.widgets.ColorEditor colorEditor;
    private javax.swing.JComboBox colorMapCombo;
    private javax.swing.JFileChooser fileChooser;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton loadButton;
    private javax.swing.JButton okButton;
    private javax.swing.JFrame presentationFrame;
    private javax.swing.JButton saveButton;
    private javax.swing.JSlider transparencySlder;
    // End of variables declaration//GEN-END:variables


    public static void main(String[] args)
    {
        CategoryDescription[] ds = new CategoryDescription[]
        {
            CategoryDescription.fromString("-1: bgr: 255 255 255 0"),
            CategoryDescription.fromString(" 2: Dolnośląskie"),
            CategoryDescription.fromString(" 4: Kujawsko-Pomorskie"),
            CategoryDescription.fromString(" 6: Lubelskie"),
            CategoryDescription.fromString(" 8: Lubuskie"),
            CategoryDescription.fromString("10: Łódzkie"),
            CategoryDescription.fromString("12: Małopolskie"),
            CategoryDescription.fromString("14: Mazowieckie"),
            CategoryDescription.fromString("16: Opolskie"),
            CategoryDescription.fromString("18: Podkarpackie"),
            CategoryDescription.fromString("20: Podlaskie"),
            CategoryDescription.fromString("22: Pomorskie"),
            CategoryDescription.fromString("24: Śląskie"),
            CategoryDescription.fromString("26: Świętokrzyskie"),
            CategoryDescription.fromString("28: Warmińsko-Mazurskie"),
            CategoryDescription.fromString("30: Wielkopolskie"),
            CategoryDescription.fromString("32: Zachodniopomorskie")
        };
        JFrame f = new JFrame();

        CategoryMappingPanel catPanel = new CategoryMappingPanel();
        catPanel.setContent(ds);
        f.add(catPanel);
        CategoryTableModel mod = catPanel.componentTableModel;
        System.out.println(""+mod.getValueAt(0, 0));
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);

    }
}
