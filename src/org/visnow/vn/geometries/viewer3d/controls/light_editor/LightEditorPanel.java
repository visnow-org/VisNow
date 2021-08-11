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
package org.visnow.vn.geometries.viewer3d.controls.light_editor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.jogamp.vecmath.Color3f;
import org.visnow.vn.geometries.viewer3d.lights.LightObject;
import org.visnow.vn.geometries.viewer3d.lights.PointLightObject;
import org.visnow.vn.gui.icons.IconsContainer;
import org.visnow.vn.gui.widgets.SinglePanelColorEditor;

/**
 *
 * @author know
 */
public class LightEditorPanel extends javax.swing.JPanel
{

    private final LightEditor[] directionalLightEditors;
    private final LightEditor[] pointLightEditors;
    private final LightEditor[] ambientLightEditors;
    private final LightEditor[] lightEditors;
//    ButtonGroup editButtons = new ButtonGroup();
    private LightObject lightObject = null;
    private LightEditor selectedEditor = null;
    /**
     * Creates new form LightEditorPanel
     */
    public LightEditorPanel()
    {
        initComponents();
        ambientLightEditors=      new LightEditor[] {lightEditor1};
        directionalLightEditors = new LightEditor[] {lightEditor2, lightEditor3, lightEditor4, lightEditor5};
        pointLightEditors =       new LightEditor[] {lightEditor6, lightEditor7, lightEditor8};
        lightEditors =            new LightEditor[] {lightEditor1,
                                                     lightEditor2, lightEditor3, lightEditor4, lightEditor5,
                                                     lightEditor6, lightEditor7, lightEditor8};
        for (LightEditor lightEdit : lightEditors) {
            lightEdit.getEditButton().addChangeListener(new ChangeListener()
            {
                @Override
                public void stateChanged(ChangeEvent e)
                {
//                    if (lightEdit.getLightObject() == null || !lightEdit.getLightObject().getLight().isEnabled())
//                        return;
                    for (LightEditor lightEditor : lightEditors)
                        if (lightEditor != lightEdit)
                            lightEditor.getEditButton().setSelected(false);
                    if (!lightEdit.getEditButton().isSelected()) {
                        lightColorEditor.setVisible(false);
                        selectedEditor = null;
                        lightObject = null;
                    }
                    else {
                        selectedEditor = lightEdit;
                        lightColorEditor.setVisible(true);
                        lightObject = lightEdit.getLightObject();
                        if (lightObject != null) {
                            Color3f c = lightObject.getLightColor();
                            lightColorEditor.setColor(new Color(c.x, c.y, c.z));
                            if (lightObject instanceof PointLightObject) {

                            }
                        }
                    }
                }
            });
        }
        for (LightEditor directionalLightEditor : directionalLightEditors) {
            directionalLightEditor.getLightTypeButton().setIcons(
            new Icon[]{new ImageIcon(IconsContainer.getBallBlack()),
                       new ImageIcon(IconsContainer.getBallBlue1()),
                       new ImageIcon(IconsContainer.getBallBlue2())});
        }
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

        ambientEditorPanel = new JPanel();
        lightEditor1 = new LightEditor();
        directionalEditorPanel = new JPanel();
        lightEditor2 = new LightEditor();
        lightEditor3 = new LightEditor();
        lightEditor4 = new LightEditor();
        lightEditor5 = new LightEditor();
        pointEditorPanel = new JPanel();
        lightEditor6 = new LightEditor();
        lightEditor7 = new LightEditor();
        lightEditor8 = new LightEditor();
        currentEditorPanel = new JPanel();
        colorEditPanel = new JPanel();
        lightColorEditor = new SinglePanelColorEditor();
        attenuationPanel = new JPanel();

        setLayout(new GridBagLayout());

        ambientEditorPanel.setBorder(BorderFactory.createTitledBorder("Ambient light"));
        ambientEditorPanel.setLayout(new GridLayout(1, 0));
        ambientEditorPanel.add(lightEditor1);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        add(ambientEditorPanel, gridBagConstraints);

        directionalEditorPanel.setBorder(BorderFactory.createTitledBorder("Directional lights"));
        directionalEditorPanel.setLayout(new GridLayout(4, 0));
        directionalEditorPanel.add(lightEditor2);
        directionalEditorPanel.add(lightEditor3);
        directionalEditorPanel.add(lightEditor4);
        directionalEditorPanel.add(lightEditor5);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        add(directionalEditorPanel, gridBagConstraints);

        pointEditorPanel.setBorder(BorderFactory.createTitledBorder("Point lights"));
        pointEditorPanel.setLayout(new GridLayout(3, 0));
        pointEditorPanel.add(lightEditor6);
        pointEditorPanel.add(lightEditor7);
        pointEditorPanel.add(lightEditor8);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        add(pointEditorPanel, gridBagConstraints);

        currentEditorPanel.setLayout(new GridBagLayout());

        colorEditPanel.setLayout(new BorderLayout());

        lightColorEditor.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                lightColorEditorStateChanged(evt);
            }
        });
        colorEditPanel.add(lightColorEditor, BorderLayout.CENTER);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        currentEditorPanel.add(colorEditPanel, gridBagConstraints);

        attenuationPanel.setMinimumSize(new Dimension(100, 60));
        attenuationPanel.setPreferredSize(new Dimension(200, 65));
        attenuationPanel.setLayout(new BorderLayout());
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        currentEditorPanel.add(attenuationPanel, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        add(currentEditorPanel, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void lightColorEditorStateChanged(ChangeEvent evt)//GEN-FIRST:event_lightColorEditorStateChanged
    {//GEN-HEADEREND:event_lightColorEditorStateChanged
        if (selectedEditor != null)
            selectedEditor.setBackground(lightColorEditor.getColor());
        if (lightObject != null)
            lightObject.setLightColor(new Color3f(lightColorEditor.getColorComponents()));
    }//GEN-LAST:event_lightColorEditorStateChanged


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel ambientEditorPanel;
    private JPanel attenuationPanel;
    private JPanel colorEditPanel;
    private JPanel currentEditorPanel;
    private JPanel directionalEditorPanel;
    private SinglePanelColorEditor lightColorEditor;
    private LightEditor lightEditor1;
    private LightEditor lightEditor2;
    private LightEditor lightEditor3;
    private LightEditor lightEditor4;
    private LightEditor lightEditor5;
    private LightEditor lightEditor6;
    private LightEditor lightEditor7;
    private LightEditor lightEditor8;
    private JPanel pointEditorPanel;
    // End of variables declaration//GEN-END:variables

    public static void main(String[] args)
    {
        JFrame f = new JFrame();
        f.add(new LightEditorPanel());
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}
