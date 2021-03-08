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
 
package org.visnow.vn.system.config;

import java.awt.Rectangle;
import java.util.Hashtable;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import org.apache.log4j.Logger;
import org.visnow.jscic.utils.FloatingPointUtils;
import org.visnow.jscic.utils.InfinityAction;
import org.visnow.jscic.utils.NaNAction;
import org.visnow.vn.application.application.Application;
import org.visnow.vn.datamaps.ColorMapManager;
import org.visnow.vn.datamaps.widgets.ColorMapCellRenderer;
import org.visnow.vn.lib.basic.viewers.Viewer3D.Viewer3D;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author babor
 */
public class PropertiesServerPanel extends javax.swing.JPanel
{
    private static final Logger LOGGER = Logger.getLogger(PropertiesServerPanel.class);

    private String preferredMainWindowPosition = "";
    private String preferredViewer3DWindowPosition = "";

    private Hashtable<Integer, JLabel> labels = new Hashtable<Integer, JLabel>();
    private ColorMapCellRenderer comboBoxRenderer;

    /**
     * Creates new form PropertiesEditorPanel
     */
    public PropertiesServerPanel()
    {
        initComponents();
    }

    public void init()
    {
//        JLabel lowEndLabel = new JLabel("low end");
//        lowEndLabel.setFont(performanceSlider.getFont());
//        labels.put(0, lowEndLabel);
//        JLabel stdLabel = new JLabel("standard");
//        stdLabel.setFont(performanceSlider.getFont());
//        labels.put(2, stdLabel);
//        JLabel xtrLabel = new JLabel("extreme");
//        xtrLabel.setFont(performanceSlider.getFont());
//        labels.put(4, xtrLabel);
//        performanceSlider.setLabelTable(labels);
//        autoconnectViewerCB.setSelected(VisNow.get().getMainConfig().isAutoconnectViewer());
//
//        startupViewer2DCB.setSelected(VisNow.get().getMainConfig().isStartupViewer2D());
//        startupViewer3DCB.setSelected(VisNow.get().getMainConfig().isStartupViewer3D());
//        startupFieldViewer3DCB.setSelected(VisNow.get().getMainConfig().isStartupFieldViewer3D());
//        startupOrthoViewer3DCB.setSelected(VisNow.get().getMainConfig().isStartupOrthoViewer3D());
//        autoconnectOrthoViewer3DCB.setEnabled(startupOrthoViewer3DCB.isSelected());
//        
        serverURLTextField.setText(VisNow.get().getMainConfig().getDefaultApplicationsPath());
        String tmp = VisNow.get().getMainConfig().getUsableApplicationsPathType();
//        if (tmp.equalsIgnoreCase("last")) {
//            useAppDirCB.setSelectedItem("last");
//        } else if (tmp.equalsIgnoreCase("home")) {
//            useAppDirCB.setSelectedItem("home");
//        } else if (tmp.equalsIgnoreCase("default")) {
//            useAppDirCB.setSelectedItem("default");
//        }

        connectionPortTextField.setText(VisNow.get().getMainConfig().getDefaultDataPath());
        tmp = VisNow.get().getMainConfig().getUsableDataPathType();
//        if (tmp.equalsIgnoreCase("last")) {
//            useDatDirCB.setSelectedItem("last");
//        } else if (tmp.equalsIgnoreCase("home")) {
//            useDatDirCB.setSelectedItem("home");
//        } else if (tmp.equalsIgnoreCase("default")) {
//            useDatDirCB.setSelectedItem("default");
//        }
//        infCombo.setSelectedIndex(VisNow.get().getMainConfig().getInfAction());
//        nanCombo.setSelectedIndex(VisNow.get().getMainConfig().getNaNAction());
//        int nThreads = VisNow.availableProcessors();
//        if (nThreads >= Runtime.getRuntime().availableProcessors()) {
//            allThreadsRB.setSelected(true);
//            threadsSP.setEnabled(false);
//            threadsSP.setValue(nThreads);
//        } else {
//            limitedThreadsRB.setSelected(true);
//            threadsSP.setEnabled(true);
//            threadsSP.setValue(nThreads);
//        }
//        comboBoxRenderer = new ColorMapCellRenderer();
//        colorMapCombo.setRenderer(comboBoxRenderer);
//        colorMapCombo.setModel(ColorMapManager.getInstance().getColorMap1DListModel());
//        colorMapCombo.setSelectedIndex(VisNow.get().getMainConfig().getDefaultColorMap());

        preferredMainWindowPosition = VisNow.get().getMainConfig().getMainWindowBounds();
        if (preferredMainWindowPosition == null) preferredMainWindowPosition = "";
        preferredViewer3DWindowPosition = VisNow.get().getMainConfig().getViewer3DWindowBounds();
        if (preferredViewer3DWindowPosition == null) preferredViewer3DWindowPosition = "";

        mainWindowSizeBG.clearSelection();
        viewer3DWindowSizeBG.clearSelection();
//        mainWindowAutoButton.setSelected(preferredMainWindowPosition.equals(""));
//        mainWindowCurrentButton.setSelected(preferredMainWindowPosition.equals(getMainWindowBounds()));
//        viewer3DWindowAutoButton.setSelected(preferredViewer3DWindowPosition.equals(""));
//        viewer3DWindowCurrentButton.setSelected(preferredViewer3DWindowPosition.equals(getViewer3DBounds()));
//        
//        surfaceOffsetTF.setText(""+VisNow.get().getMainConfig().getRenderingSurfaceOffset());
//        outlineBox.setSelected(VisNow.get().getMainConfig().isDefaultOutline());
    }

    /**
     * This method is called from within the constructor to initialize the form. WARNING: Do NOT
     * modify this code. The content of this method is always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        mainWindowSizeBG = new javax.swing.ButtonGroup();
        viewer3DWindowSizeBG = new javax.swing.ButtonGroup();
        certificatePanel = new javax.swing.JPanel();
        certificateFileNameLabel = new javax.swing.JLabel();
        chooseCertificateFileButton = new javax.swing.JButton();
        serverURLPanel = new javax.swing.JPanel();
        serverURLLabel = new javax.swing.JLabel();
        serverURLTextField = new javax.swing.JTextField();
        connectionPortLabel = new javax.swing.JLabel();
        connectionPortTextField = new javax.swing.JTextField();
        connectionPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        testConnectionButton = new javax.swing.JButton();

        setLayout(new java.awt.GridBagLayout());

        certificatePanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Startup viewers"));
        certificatePanel.setName("certificatePanel"); // NOI18N
        certificatePanel.setLayout(new java.awt.GridBagLayout());

        certificateFileNameLabel.setText("No certificate");
        certificateFileNameLabel.setName("certificateFileNameLabel"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        certificatePanel.add(certificateFileNameLabel, gridBagConstraints);

        chooseCertificateFileButton.setText("Choose certificate file");
        chooseCertificateFileButton.setName("chooseCertificateFileButton"); // NOI18N
        chooseCertificateFileButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseCertificateFileButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        certificatePanel.add(chooseCertificateFileButton, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        add(certificatePanel, gridBagConstraints);

        serverURLPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("File choosers"));
        serverURLPanel.setToolTipText("");
        serverURLPanel.setName("serverURLPanel"); // NOI18N
        serverURLPanel.setLayout(new java.awt.GridBagLayout());

        serverURLLabel.setText("Server URL:");
        serverURLLabel.setName("serverURLLabel"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 10, 0, 0);
        serverURLPanel.add(serverURLLabel, gridBagConstraints);

        serverURLTextField.setName("serverURLTextField"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 3, 0, 0);
        serverURLPanel.add(serverURLTextField, gridBagConstraints);

        connectionPortLabel.setText("Connection port:");
        connectionPortLabel.setName("connectionPortLabel"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 10, 0, 0);
        serverURLPanel.add(connectionPortLabel, gridBagConstraints);

        connectionPortTextField.setName("connectionPortTextField"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 5, 0, 0);
        serverURLPanel.add(connectionPortTextField, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        add(serverURLPanel, gridBagConstraints);
        serverURLPanel.getAccessibleContext().setAccessibleName("Connection properties");

        connectionPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Window position on startup"));
        connectionPanel.setName("connectionPanel"); // NOI18N
        connectionPanel.setLayout(new java.awt.GridBagLayout());

        jLabel1.setText("No connection");
        jLabel1.setName("jLabel1"); // NOI18N
        connectionPanel.add(jLabel1, new java.awt.GridBagConstraints());

        jButton1.setText("Connect");
        jButton1.setName("jButton1"); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        connectionPanel.add(jButton1, new java.awt.GridBagConstraints());

        jButton2.setText("Disconnect");
        jButton2.setName("jButton2"); // NOI18N
        connectionPanel.add(jButton2, new java.awt.GridBagConstraints());

        testConnectionButton.setText("Test connection");
        testConnectionButton.setName("testConnectionButton"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        connectionPanel.add(testConnectionButton, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        add(connectionPanel, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void chooseCertificateFileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chooseCertificateFileButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chooseCertificateFileButtonActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private String getMainWindowBounds()
    {
        Rectangle bounds = VisNow.get().getMainWindow().getBounds();
        return bounds.x + "," + bounds.y + "," + bounds.width + "," + bounds.height;
    }

    private String getViewer3DBounds()
    {
        Application currentApplication = VisNow.get().getMainWindow().getApplicationsPanel().getCurrentApplication();
        if (currentApplication == null) return null;
        else {
            Viewer3D v = currentApplication.getViewer3D();
            if (v == null) return "";
            else {
                Rectangle bounds = v.getWindow().getBounds();
                return bounds.x + "," + bounds.y + "," + bounds.width + "," + bounds.height;
            }
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JLabel certificateFileNameLabel;
    private javax.swing.JPanel certificatePanel;
    private javax.swing.JButton chooseCertificateFileButton;
    private javax.swing.JPanel connectionPanel;
    private javax.swing.JLabel connectionPortLabel;
    private javax.swing.JTextField connectionPortTextField;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.ButtonGroup mainWindowSizeBG;
    private javax.swing.JLabel serverURLLabel;
    private javax.swing.JPanel serverURLPanel;
    private javax.swing.JTextField serverURLTextField;
    private javax.swing.JButton testConnectionButton;
    private javax.swing.ButtonGroup viewer3DWindowSizeBG;
    // End of variables declaration//GEN-END:variables
    public void apply()
    {

//        VisNow.get().getMainConfig().setStartupViewer2D(startupViewer2DCB.isSelected());
//        VisNow.get().getMainConfig().setStartupViewer3D(startupViewer3DCB.isSelected());
//        VisNow.get().getMainConfig().setStartupFieldViewer3D(startupFieldViewer3DCB.isSelected());
//        VisNow.get().getMainConfig().setAutoconnectViewer(autoconnectViewerCB.isSelected());
//        VisNow.get().getMainConfig().setStartupOrthoViewer3D(startupOrthoViewer3DCB.isSelected());
//        VisNow.get().getMainConfig().setAutoconnectOrthoViewer3D(autoconnectOrthoViewer3DCB.isSelected());
        VisNow.get().getMainConfig().setDefaultApplicationsPath(serverURLTextField.getText());
//        VisNow.get().getMainConfig().setUsableApplicationsPathType((String) useAppDirCB.getSelectedItem());
        VisNow.get().getMainConfig().setDefaultDataPath(connectionPortTextField.getText());
//        VisNow.get().getMainConfig().setUsableDataPathType((String) useDatDirCB.getSelectedItem());
//        VisNow.get().getMainConfig().setColorAdjustingLimit(1 << 4 * performanceSlider.getValue() + 13);
//        VisNow.get().getMainConfig().setInfAction(infCombo.getSelectedIndex());
//        VisNow.get().getMainConfig().setNaNAction(nanCombo.getSelectedIndex());
//        VisNow.get().getMainConfig().setDefaultLengthUnit((String) lengthUnitCombo.getSelectedItem());
//        VisNow.get().getMainConfig().setDefaultTimeUnit((String) timeUnitCombo.getSelectedItem());
//        VisNow.get().getMainConfig().setDefaultVelocityUnit((String) velocityUnitCombo.getSelectedItem());
//        VisNow.get().getMainConfig().setNAvailableThreads(allThreadsRB.isSelected()
//                ? Runtime.getRuntime().availableProcessors()
//                : (Integer) threadsSP.getValue());
//        VisNow.get().getMainConfig().setPerformance(performanceSlider.getValue());
//        VisNow.get().getMainConfig().setDefaultColorMap(colorMapCombo.getSelectedIndex());
//        VisNow.get().getMainConfig().setRenderingSurfaceOffset(Integer.parseInt(surfaceOffsetTF.getText()));
//
//        if (mainWindowAutoButton.isSelected()) VisNow.get().getMainConfig().setMainWindowBounds("");
//        else if (mainWindowCurrentButton.isSelected()) VisNow.get().getMainConfig().setMainWindowBounds(getMainWindowBounds());
//        if (viewer3DWindowAutoButton.isSelected()) VisNow.get().getMainConfig().setViewer3DWindowBounds("");
//        else if (viewer3DWindowCurrentButton.isSelected() && getViewer3DBounds() != null) VisNow.get().getMainConfig().setViewer3DWindowBounds(getViewer3DBounds());
//        VisNow.get().getMainConfig().setOutlineDefault(outlineBox.isSelected());
        VisNow.get().getMainConfig().saveConfig();

    }
}
