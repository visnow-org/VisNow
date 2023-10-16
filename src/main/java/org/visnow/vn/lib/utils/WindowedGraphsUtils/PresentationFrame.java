/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package org.visnow.vn.lib.utils.WindowedGraphsUtils;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ScrollPaneConstants;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.table.DefaultTableModel;
import org.visnow.vn.gui.icons.IconsContainer;
import org.visnow.vn.gui.widgets.ColorEditor;

/**
 *
 * @author know
 */
public class PresentationFrame extends javax.swing.JFrame implements ActionListener
{

    static class IconString
    {
        private final ImageIcon icon;
        private final String string;

        public IconString(ImageIcon icon, String string)
        {
            this.icon = icon;
            this.string = string;
        }

        public ImageIcon getIcon()
        {
            return icon;
        }

        public String getString()
        {
            return string;
        }

        @Override
        public String toString()
        {
            return string;
        }
    }
    
    class ComplexCellRenderer implements ListCellRenderer
    {

        protected DefaultListCellRenderer defaultRenderer = new DefaultListCellRenderer();

        @Override
        public Component getListCellRendererComponent(JList list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus)
        {
            Icon theIcon = null;
            String theText;
            JLabel renderer = (JLabel) defaultRenderer.getListCellRendererComponent(list, value, index,
                                                                                    isSelected, cellHasFocus);
            if (value instanceof IconString) {
                theIcon = ((IconString) value).getIcon();
                theText = ((IconString) value).getString();
            } else
                theText = "";
            if (theIcon != null)
                renderer.setIcon(theIcon);
            renderer.setText(theText);
            return renderer;
        }
    }

    private static final IconString[] STROKE_SAMPLES = {
        new IconString(new ImageIcon(IconsContainer.getCnt()),         "continuous"),
        new IconString(new ImageIcon(IconsContainer.getDashed()),      "dashed"),
        new IconString(new ImageIcon(IconsContainer.getDotted()),      "dotted"),
        new IconString(new ImageIcon(IconsContainer.getDashDotted()),  "dashdotted"),
        new IconString(new ImageIcon(IconsContainer.getDotDashDot()),  "dot-dash-dot"),
        new IconString(new ImageIcon(IconsContainer.getDashDashDot()), "dash-dash-dot")};
    
    protected ComponentDisplayParams updatedData;
    private javax.swing.JTable componentTable;
    protected DefaultTableModel statTableModel;
    
    /**
     * Creates new form PresentationFrame
     * 
     * @param updatedData
     * @param componentTable
     */
    public PresentationFrame(ComponentDisplayParams updatedData, javax.swing.JTable componentTable)
    {
        initComponents();
        Object popup = strokeCombo.getUI().getAccessibleChild(strokeCombo, 0);
        if (popup instanceof BasicComboPopup) {
            BasicComboPopup strokePopup = (BasicComboPopup) popup;
            JList strokeList = strokePopup.getList();
            strokePopup.removeAll();
            strokeList.setCellRenderer(new ComplexCellRenderer());
            strokeList.setSize(200, 150);
            strokeList.setMinimumSize(new Dimension(180, 150));
            strokeList.setPreferredSize(new Dimension(180, 150));
            strokeList.setMaximumSize(new Dimension(180, 150));
            strokeList.setFixedCellHeight(24);
            strokePopup.setSize(200, 150);
            strokePopup.setMinimumSize(new Dimension(184, 150));
            strokePopup.setPreferredSize(new Dimension(184, 150));
            strokePopup.setMaximumSize(new Dimension(184, 150));
            strokePopup.add(strokeList, BorderLayout.CENTER);
        }
        statTableModel = (DefaultTableModel)statTable.getModel();
        shiftBox.addActionListener(evt -> shiftField.setVisible(shiftBox.isSelected()));
        okButton.addActionListener(evt -> {
            updateComponentDisplay();
            setVisible(false);
        });
        
        cancelButton.addActionListener(evt -> setVisible(false));
        
        applyButton.addActionListener(evt -> updateComponentDisplay());
        
        setData(updatedData, componentTable);
    }
    
    final void setData(ComponentDisplayParams updatedData, javax.swing.JTable componentTable)
    {
        this.updatedData = updatedData;
        this.componentTable = componentTable;
    }

    void editComponent(ComponentDisplayParams updatedData, int ix, int iy)
    {
        this.updatedData = updatedData;
        nameLabel.setText(updatedData.name);
        aliasField.setText(updatedData.getAlias());
        statTableModel.setRowCount(0);
        statTableModel.addRow(new Object[]{
                String.format("%7.3f", updatedData.physMin),
                String.format("%7.3f", updatedData.avg),
                String.format("%7.3f", updatedData.physMax),
                String.format("%7.3f", updatedData.sigma)});
        colorEditor.setColor(updatedData.getColor(true));
        widthSlider.setValue((int)(30 * updatedData.getWidth()));
        strokeCombo.setSelectedIndex(updatedData.getStrokeIndex());
        if (!isVisible())
            setLocation(ix, iy);
        shiftField.setText(updatedData.getShiftString());
        shiftBox.setSelected(updatedData.getShift() != 0);
        setVisible(true);
    }

    private void updateComponentDisplay()
    {
        if (updatedData != null) {
            if (updatedData.getColor(true) != colorEditor.getColor())
                updatedData.setColor(colorEditor.getColor());
            if (updatedData.getStrokeIndex() != strokeCombo.getSelectedIndex())
                updatedData.setStroke(strokeCombo.getSelectedIndex());
            if (updatedData.getWidth() != widthSlider.getValue() / 30f)
                updatedData.setWidth(widthSlider.getValue() / 30f);
            try {
                String f = formatField.getText();
                String s = String.format(f, 35.5f);
                updatedData.setFormat(f);
            } catch (Exception e) {
                formatField.setText("%7.3f");
            }
            updatedData.setShiftString(shiftField.getText());
            if (!updatedData.getAlias().equals(aliasField.getText()))
                updatedData.setAlias(aliasField.getText());
        }
        componentTable.repaint();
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
        GridBagConstraints gridBagConstraints;

        colorEditor = new ColorEditor();
        widthSlider = new JSlider();
        strokeCombo = new JComboBox<>();
        jLabel9 = new JLabel();
        jLabel10 = new JLabel();
        jLabel11 = new JLabel();
        jLabel2 = new JLabel();
        formatField = new JTextField();
        jPanel1 = new JPanel();
        okButton = new JButton();
        applyButton = new JButton();
        cancelButton = new JButton();
        nameLabel = new JLabel();
        shiftBox = new JCheckBox();
        shiftField = new JTextField();
        jScrollPane2 = new JScrollPane();
        statTable = new JTable();
        jLabel1 = new JLabel();
        aliasField = new JTextField();

        getContentPane().setLayout(new GridBagLayout());
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(colorEditor, gridBagConstraints);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new Insets(9, 0, 9, 0);
        getContentPane().add(widthSlider, gridBagConstraints);

        strokeCombo.setModel(new DefaultComboBoxModel(STROKE_SAMPLES)
        );
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        getContentPane().add(strokeCombo, gridBagConstraints);

        jLabel9.setText("color");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        getContentPane().add(jLabel9, gridBagConstraints);

        jLabel10.setText("width");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        getContentPane().add(jLabel10, gridBagConstraints);

        jLabel11.setText("stroke");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 0.1;
        getContentPane().add(jLabel11, gridBagConstraints);

        jLabel2.setText("format");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new Insets(1, 1, 1, 5);
        getContentPane().add(jLabel2, gridBagConstraints);

        formatField.setText("%7.3f");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(formatField, gridBagConstraints);

        jPanel1.setLayout(new GridLayout(1, 0));

        okButton.setText("OK");
        jPanel1.add(okButton);

        applyButton.setText("Apply");
        jPanel1.add(applyButton);

        cancelButton.setText("Cancel");
        jPanel1.add(cancelButton);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(jPanel1, gridBagConstraints);

        nameLabel.setText("name");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        getContentPane().add(nameLabel, gridBagConstraints);

        shiftBox.setText("shift");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(shiftBox, gridBagConstraints);

        shiftField.setText("0");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(shiftField, gridBagConstraints);

        jScrollPane2.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        jScrollPane2.setMinimumSize(new Dimension(100, 50));
        jScrollPane2.setPreferredSize(new Dimension(200, 65));

        statTable.setModel(new DefaultTableModel(
            new Object [][]
            {
                {null, null, null, null}
            },
            new String []
            {
                "min", "avg", "max", "σ"
            }
        )
        {
            Class[] types = new Class []
            {
                String.class, String.class, String.class, String.class
            };
            boolean[] canEdit = new boolean []
            {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex)
            {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return canEdit [columnIndex];
            }
        });
        statTable.setMaximumSize(new Dimension(2147483647, 45));
        statTable.setMinimumSize(new Dimension(200, 45));
        statTable.setPreferredSize(new Dimension(300, 50));
        jScrollPane2.setViewportView(statTable);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        getContentPane().add(jScrollPane2, gridBagConstraints);

        jLabel1.setText("alias");
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = GridBagConstraints.LINE_START;
        getContentPane().add(jLabel1, gridBagConstraints);

        aliasField.setText("alias");
        aliasField.addActionListener(this);
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(aliasField, gridBagConstraints);

        pack();
    }

    // Code for dispatching events from components to event handlers.

    public void actionPerformed(ActionEvent evt)
    {
        if (evt.getSource() == aliasField)
        {
            PresentationFrame.this.aliasFieldActionPerformed(evt);
        }
    }// </editor-fold>//GEN-END:initComponents

    private void aliasFieldActionPerformed(ActionEvent evt)//GEN-FIRST:event_aliasFieldActionPerformed
    {//GEN-HEADEREND:event_aliasFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_aliasFieldActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JTextField aliasField;
    private JButton applyButton;
    private JButton cancelButton;
    private ColorEditor colorEditor;
    private JTextField formatField;
    private JLabel jLabel1;
    private JLabel jLabel10;
    private JLabel jLabel11;
    private JLabel jLabel2;
    private JLabel jLabel9;
    private JPanel jPanel1;
    private JScrollPane jScrollPane2;
    private JLabel nameLabel;
    private JButton okButton;
    private JCheckBox shiftBox;
    private JTextField shiftField;
    private JTable statTable;
    private JComboBox<String> strokeCombo;
    private JSlider widthSlider;
    // End of variables declaration//GEN-END:variables
}
