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
 exception statement from your version. */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Segmentation;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.WindowConstants;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.DataProvider.*;
import javax.swing.event.ChangeEvent;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.system.main.VisNow;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.GlobalParams;
import pl.edu.icm.visnow.lib.utils.painting.Brush;
import pl.edu.icm.visnow.lib.utils.painting.PaintingDevice;
import pl.edu.icm.visnow.lib.utils.painting.PaintingDeviceListener;
import pl.edu.icm.visnow.lib.utils.painting.PaintingDevices;

/**
 *
 * @author Piotr Regulski (regulski@icm.edu.pl)
 * <p>
 * Interdisciplinary Centre for Mathematical and Computational Modelling,
 * <p>
 * University of Warsaw Dental & Maxillofacial Radiology Dept. Medical University of Warsaw
 */
public class SegmentationUI extends javax.swing.JPanel implements SegmentationProviderListener, PaintingDeviceListener
{

    private RegularField field = null;
    private DataProvider dataProvider = null;
    private DataProviderParams dataProviderParams = null;
    private SegmentationProviderParams segmentationProviderParams = null;
    private boolean silent = false;
    private boolean simple = (VisNow.guiLevel == VisNow.SIMPLE_GUI);
    private int mode = GlobalParams.MODE_INDEXEDSLICES;
    private ArrayList<String> componentsNames = new ArrayList<>();
//    private DataProvider dataProvider;
    private SegmentationProvider sp;

    private ButtonGroup bg1 = new ButtonGroup()
    {
        @Override
        public void setSelected(ButtonModel model, boolean selected)
        {
            if (selected) {
                super.setSelected(model, selected);
            } else {
                clearSelection();
            }
        }
    };

    /**
     * Creates new form SegmentationUI
     */
    public SegmentationUI()
    {
        initComponents();

        enableComponents(segmentationToolsPanel, false);
        enableComponents(editMaskPanel, false);
        enableComponents(overlayPanel, false);
        enableComponents(undoRedoPanel, false);
        componentSelector1.setEnabled(true);
        componentsNames.add("null");
        createComboModel();
        historySpinner.setValue(3);
    }

    public void updateGUI()
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {

            @Override
            public void run()
            {
                silent = true;
                if (dataProviderParams == null || segmentationProviderParams == null) {
                    return;
                }

                if (segmentationProviderParams.isUndo()) {
                    undoButton.setEnabled(segmentationProviderParams.getHisotryCount() - 1 > 0);
                    redoButton.setEnabled(segmentationProviderParams.getHisotryRedoCount() + 1 > 0);
                } else if (segmentationProviderParams.isRedo()) {
                    undoButton.setEnabled(segmentationProviderParams.getHisotryCount() > 0);
                    redoButton.setEnabled(segmentationProviderParams.getHisotryRedoCount() - 1 > 0);
                } else {
                    undoButton.setEnabled(segmentationProviderParams.getHisotryCount() > 0);
                    redoButton.setEnabled(segmentationProviderParams.getHisotryRedoCount() > 0);
                }

                overlaySlider.setValue((int) (overlaySlider.getMaximum() * dataProviderParams.getOverlayOpacity()));

//                componentColormappingPanel1.updateGUI();
                silent = false;

            }
        });
    }

    public void setDataProvider(DataProvider dp)
    {
        dataProvider = dp;
        dataProviderParams = dataProvider.getParams();
        dataProviderParams.getDataMappingParams().setActive(true);
//        componentColormappingPanel1.setMap(dataProviderParams.getDataMappingParams().getColorMap0());
//        dataProviderParams.addDataProviderParamsListener(this);
        updateGUI();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
        java.awt.GridBagConstraints gridBagConstraints;

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        overlayPanel = new javax.swing.JPanel();
        componentSelector1 = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        overlaySlider = new javax.swing.JSlider();
        invertOverlayCB = new javax.swing.JCheckBox();
        maskOverlayCB = new javax.swing.JCheckBox();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        overlayColorEditor = new pl.edu.icm.visnow.gui.widgets.ColorEditor();
        segmentationToolsPanel = new javax.swing.JPanel();
        brushButton = new javax.swing.JToggleButton();
        polylineButton = new javax.swing.JToggleButton();
        freehandButton = new javax.swing.JToggleButton();
        rubberButton4 = new javax.swing.JToggleButton();
        sizeSpinner = new javax.swing.JSpinner();
        undoRedoPanel = new javax.swing.JPanel();
        undoButton = new javax.swing.JButton();
        redoButton = new javax.swing.JButton();
        historySpinner = new javax.swing.JSpinner();
        editMaskPanel = new javax.swing.JPanel();
        dilatePanel = new javax.swing.JPanel();
        dilateButton = new javax.swing.JButton();
        dilatateSpinner = new javax.swing.JSpinner();
        erodePanel = new javax.swing.JPanel();
        erodeButton = new javax.swing.JButton();
        erodeSpinner = new javax.swing.JSpinner();
        closePanel = new javax.swing.JPanel();
        closeButton = new javax.swing.JButton();
        closeSpinner = new javax.swing.JSpinner();
        openPanel = new javax.swing.JPanel();
        openButton = new javax.swing.JButton();
        openSpinner = new javax.swing.JSpinner();
        blurPanel = new javax.swing.JPanel();
        blurButton = new javax.swing.JButton();
        blurSpinner = new javax.swing.JSpinner();
        copyPanel = new javax.swing.JPanel();
        iButton = new javax.swing.JRadioButton();
        jButton = new javax.swing.JRadioButton();
        kButton = new javax.swing.JRadioButton();
        copyButton = new javax.swing.JButton();
        prevButton = new javax.swing.JRadioButton();
        nextButton = new javax.swing.JRadioButton();
        jPanel1 = new javax.swing.JPanel();
        outputResultsButton = new javax.swing.JButton();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 32767));

        setMinimumSize(new java.awt.Dimension(200, 700));
        setPreferredSize(new java.awt.Dimension(200, 800));
        setLayout(new java.awt.GridBagLayout());

        overlayPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("overlay"));
        overlayPanel.setLayout(new java.awt.GridBagLayout());

        componentSelector1.setEditable(true);
        componentSelector1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        componentSelector1.setToolTipText("only byte components");
        componentSelector1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "select component", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        componentSelector1.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                componentSelector1ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        overlayPanel.add(componentSelector1, gridBagConstraints);

        jLabel1.setText("overlay opacity");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 0, 0, 0);
        overlayPanel.add(jLabel1, gridBagConstraints);

        overlaySlider.setMaximumSize(new java.awt.Dimension(32767, 20));
        overlaySlider.setMinimumSize(new java.awt.Dimension(100, 20));
        overlaySlider.setPreferredSize(new java.awt.Dimension(200, 20));
        overlaySlider.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                overlaySliderStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 0, 0, 0);
        overlayPanel.add(overlaySlider, gridBagConstraints);

        invertOverlayCB.setText("invert");
        invertOverlayCB.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                invertOverlayCBActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        overlayPanel.add(invertOverlayCB, gridBagConstraints);

        maskOverlayCB.setText("mask data");
        maskOverlayCB.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                maskOverlayCBActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        overlayPanel.add(maskOverlayCB, gridBagConstraints);

        jPanel3.setLayout(new java.awt.GridBagLayout());

        jLabel2.setText("Overlay color:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 2, 0);
        jPanel3.add(jLabel2, gridBagConstraints);

        overlayColorEditor.setTitle("");
        overlayColorEditor.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                overlayColorEditorStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 5, 2, 5);
        jPanel3.add(overlayColorEditor, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        overlayPanel.add(jPanel3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        add(overlayPanel, gridBagConstraints);

        segmentationToolsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "segmentation tools", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        segmentationToolsPanel.setLayout(new java.awt.GridBagLayout());

        bg1.add(brushButton);
        brushButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pl/edu/icm/visnow/lib/utils/painting/brush32.png"))); // NOI18N
        brushButton.setToolTipText("brush");
        brushButton.setMargin(new java.awt.Insets(2, 10, 2, 10));
        brushButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                brushButtonActionPerformed(evt);
            }
        });
        segmentationToolsPanel.add(brushButton, new java.awt.GridBagConstraints());

        bg1.add(polylineButton);
        polylineButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pl/edu/icm/visnow/gui/icons/tools/icon_tool_polyline_32.png"))); // NOI18N
        polylineButton.setToolTipText("polyline");
        polylineButton.setMargin(new java.awt.Insets(2, 10, 2, 10));
        polylineButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                polylineButtonActionPerformed(evt);
            }
        });
        segmentationToolsPanel.add(polylineButton, new java.awt.GridBagConstraints());

        bg1.add(freehandButton);
        freehandButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pl/edu/icm/visnow/lib/utils/painting/crayon32.gif"))); // NOI18N
        freehandButton.setToolTipText("freehand");
        freehandButton.setMargin(new java.awt.Insets(2, 19, 2, 18));
        freehandButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                freehandButtonActionPerformed(evt);
            }
        });
        segmentationToolsPanel.add(freehandButton, new java.awt.GridBagConstraints());

        rubberButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pl/edu/icm/visnow/lib/utils/painting/rubber32.png"))); // NOI18N
        rubberButton4.setToolTipText("rubber");
        rubberButton4.setMargin(new java.awt.Insets(2, 10, 2, 10));
        rubberButton4.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rubberButton4ActionPerformed(evt);
            }
        });
        segmentationToolsPanel.add(rubberButton4, new java.awt.GridBagConstraints());

        sizeSpinner.setModel(new javax.swing.SpinnerNumberModel(9, 1, null, 1));
        sizeSpinner.setToolTipText("size");
        sizeSpinner.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        sizeSpinner.setValue(new Integer(9));
        sizeSpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                sizeSpinnerStateChanged(evt);
            }
        });
        segmentationToolsPanel.add(sizeSpinner, new java.awt.GridBagConstraints());

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        add(segmentationToolsPanel, gridBagConstraints);

        undoRedoPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(" "));
        undoRedoPanel.setLayout(new java.awt.GridBagLayout());

        undoButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pl/edu/icm/visnow/gui/icons/small/undo.png"))); // NOI18N
        undoButton.setToolTipText("undo");
        undoButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                undoButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.weightx = 1.0;
        undoRedoPanel.add(undoButton, gridBagConstraints);

        redoButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pl/edu/icm/visnow/gui/icons/small/redo.png"))); // NOI18N
        redoButton.setToolTipText("redo");
        redoButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                redoButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        undoRedoPanel.add(redoButton, gridBagConstraints);

        historySpinner.setModel(new javax.swing.SpinnerNumberModel(3, null, null, 1));
        historySpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                historySpinnerStateChanged(evt);
            }
        });
        undoRedoPanel.add(historySpinner, new java.awt.GridBagConstraints());

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        add(undoRedoPanel, gridBagConstraints);

        editMaskPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "mask edit", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        editMaskPanel.setLayout(new java.awt.GridBagLayout());

        dilatePanel.setLayout(new java.awt.GridBagLayout());

        dilateButton.setText("Dilate   ");
        dilateButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                dilateButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        dilatePanel.add(dilateButton, gridBagConstraints);

        dilatateSpinner.setMinimumSize(new java.awt.Dimension(30, 20));
        dilatateSpinner.setPreferredSize(new java.awt.Dimension(30, 20));
        dilatateSpinner.setValue(new Integer(1));
        dilatateSpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                dilatateSpinnerStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        dilatePanel.add(dilatateSpinner, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 0, 0);
        editMaskPanel.add(dilatePanel, gridBagConstraints);

        erodePanel.setLayout(new java.awt.GridBagLayout());

        erodeButton.setText("Erode");
        erodeButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                erodeButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        erodePanel.add(erodeButton, gridBagConstraints);

        erodeSpinner.setMinimumSize(new java.awt.Dimension(30, 20));
        erodeSpinner.setPreferredSize(new java.awt.Dimension(30, 20));
        erodeSpinner.setValue(new Integer(1));
        erodeSpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                erodeSpinnerStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        erodePanel.add(erodeSpinner, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 0, 0);
        editMaskPanel.add(erodePanel, gridBagConstraints);

        closePanel.setLayout(new java.awt.GridBagLayout());

        closeButton.setText("Close   ");
        closeButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                closeButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        closePanel.add(closeButton, gridBagConstraints);

        closeSpinner.setMinimumSize(new java.awt.Dimension(30, 20));
        closeSpinner.setPreferredSize(new java.awt.Dimension(30, 20));
        closeSpinner.setValue(new Integer(1));
        closeSpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                closeSpinnerStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        closePanel.add(closeSpinner, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 0, 0);
        editMaskPanel.add(closePanel, gridBagConstraints);

        openPanel.setLayout(new java.awt.GridBagLayout());

        openButton.setText("Open ");
        openButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                openButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        openPanel.add(openButton, gridBagConstraints);

        openSpinner.setMinimumSize(new java.awt.Dimension(30, 20));
        openSpinner.setPreferredSize(new java.awt.Dimension(30, 20));
        openSpinner.setValue(new Integer(1));
        openSpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                openSpinnerStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        openPanel.add(openSpinner, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 0, 0);
        editMaskPanel.add(openPanel, gridBagConstraints);

        blurPanel.setLayout(new java.awt.GridBagLayout());

        blurButton.setText("Smooth");
        blurButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                blurButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        blurPanel.add(blurButton, gridBagConstraints);

        blurSpinner.setMinimumSize(new java.awt.Dimension(30, 20));
        blurSpinner.setPreferredSize(new java.awt.Dimension(30, 20));
        blurSpinner.setValue(new Integer(1));
        blurSpinner.addChangeListener(new javax.swing.event.ChangeListener()
        {
            public void stateChanged(javax.swing.event.ChangeEvent evt)
            {
                blurSpinnerStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        blurPanel.add(blurSpinner, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 0, 0);
        editMaskPanel.add(blurPanel, gridBagConstraints);

        copyPanel.setLayout(new java.awt.GridBagLayout());

        buttonGroup1.add(iButton);
        iButton.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        iButton.setForeground(new java.awt.Color(255, 0, 0));
        iButton.setText("i");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        copyPanel.add(iButton, gridBagConstraints);

        buttonGroup1.add(jButton);
        jButton.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jButton.setForeground(new java.awt.Color(0, 153, 0));
        jButton.setText("j");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        copyPanel.add(jButton, gridBagConstraints);

        buttonGroup1.add(kButton);
        kButton.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        kButton.setForeground(new java.awt.Color(0, 0, 204));
        kButton.setSelected(true);
        kButton.setText("k");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        copyPanel.add(kButton, gridBagConstraints);

        copyButton.setText("copy");
        copyButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                copyButtonActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        copyPanel.add(copyButton, gridBagConstraints);

        buttonGroup2.add(prevButton);
        prevButton.setSelected(true);
        prevButton.setText("prev");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        copyPanel.add(prevButton, gridBagConstraints);

        buttonGroup2.add(nextButton);
        nextButton.setText("next");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        copyPanel.add(nextButton, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 0, 0);
        editMaskPanel.add(copyPanel, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        add(editMaskPanel, gridBagConstraints);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "output segmented data", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Dialog", 0, 10))); // NOI18N
        jPanel1.setLayout(new java.awt.GridBagLayout());

        outputResultsButton.setText("output field");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 13;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 0);
        jPanel1.add(outputResultsButton, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        add(jPanel1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.weighty = 1.0;
        add(filler1, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void overlaySliderStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_overlaySliderStateChanged
    {//GEN-HEADEREND:event_overlaySliderStateChanged
        if (dataProviderParams == null) {
            return;
        }

        dataProviderParams.setOverlayOpacity((float) overlaySlider.getValue() / (float) overlaySlider.getMaximum());
    }//GEN-LAST:event_overlaySliderStateChanged

    private void invertOverlayCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_invertOverlayCBActionPerformed
        segmentationProviderParams.setInvert(invertOverlayCB.isSelected());
        dataProviderParams.setSimpleOverlayInvert(invertOverlayCB.isSelected());
    }//GEN-LAST:event_invertOverlayCBActionPerformed

    private void maskOverlayCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_maskOverlayCBActionPerformed
        segmentationProviderParams.setMaskedData(maskOverlayCB.isSelected());
        dataProviderParams.setSimpleOverlayMask(maskOverlayCB.isSelected());
        if (maskOverlayCB.isSelected()) {
            overlaySlider.setValue(overlaySlider.getMinimum());
//            overlaySlider.setValue(overlaySlider.getMaximum());
        }
    }//GEN-LAST:event_maskOverlayCBActionPerformed

    private void overlayColorEditorStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_overlayColorEditorStateChanged
//        if (!silent) {
//            dataProviderParams.setSimpleOverlayColor(overlayColorEditor.getColor());
//        }
        segmentationProviderParams.setOverlayColor(overlayColorEditor.getColor());
    }//GEN-LAST:event_overlayColorEditorStateChanged

    private void componentSelector1ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_componentSelector1ActionPerformed
    {//GEN-HEADEREND:event_componentSelector1ActionPerformed
        if (evt.getActionCommand().equals("comboBoxEdited")) {
            String nameCopySelectedComponent = (String) componentSelector1.getSelectedItem();
            if (!componentsNames.contains(nameCopySelectedComponent)) {
                componentsNames.add(nameCopySelectedComponent);
                componentSelector1.insertItemAt(nameCopySelectedComponent, 0);
            }
        }
        boolean isEnabled = !((String) componentSelector1.getSelectedItem()).equals("null");
        enableComponents(segmentationToolsPanel, isEnabled);
        enableComponents(editMaskPanel, isEnabled);
        enableComponents(overlayPanel, isEnabled);
        enableComponents(undoRedoPanel, isEnabled);
        bg1.clearSelection();
        segmentationProviderParams.setPaintingDevice(null);
        componentSelector1.setEnabled(true);
        segmentationProviderParams.setComponentName((String) componentSelector1.getSelectedItem());
//        if (!silent) {
//            silent = true;
//            int c = componentSelector1.getSelectedIndex();
////                    overlayRange.setData(field.getComponent(c));
////                    overlayRange.setLowUp((float)field.getComponent(c).getPreferredMinValue(), (float)field.getComponent(c).getPreferredMaxValue());
//            silent = false;
//            dataProviderParams.setSimpleOverlayLowUp((float) field.getComponent(c).getPreferredMinValue(), (float) field.getComponent(c).getPreferredMaxValue());
//            dataProviderParams.setSimpleOverlayComponent(c);
//        }
    }//GEN-LAST:event_componentSelector1ActionPerformed

    private void dilateButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_dilateButtonActionPerformed
    {//GEN-HEADEREND:event_dilateButtonActionPerformed
        segmentationProviderParams.setMorphology("d", (int) dilatateSpinner.getValue());
    }//GEN-LAST:event_dilateButtonActionPerformed

    private void dilatateSpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_dilatateSpinnerStateChanged
    {//GEN-HEADEREND:event_dilatateSpinnerStateChanged
        if ((Integer) dilatateSpinner.getValue() < 1)
            dilatateSpinner.setValue(1);
    }//GEN-LAST:event_dilatateSpinnerStateChanged

    private void erodeButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_erodeButtonActionPerformed
    {//GEN-HEADEREND:event_erodeButtonActionPerformed
        segmentationProviderParams.setMorphology("e", (int) erodeSpinner.getValue());
    }//GEN-LAST:event_erodeButtonActionPerformed

    private void erodeSpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_erodeSpinnerStateChanged
    {//GEN-HEADEREND:event_erodeSpinnerStateChanged
        if ((Integer) erodeSpinner.getValue() < 1)
            erodeSpinner.setValue(1);
    }//GEN-LAST:event_erodeSpinnerStateChanged

    private void closeButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_closeButtonActionPerformed
    {//GEN-HEADEREND:event_closeButtonActionPerformed
        segmentationProviderParams.setMorphology("de", (int) closeSpinner.getValue());
    }//GEN-LAST:event_closeButtonActionPerformed

    private void closeSpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_closeSpinnerStateChanged
    {//GEN-HEADEREND:event_closeSpinnerStateChanged
        if ((Integer) closeSpinner.getValue() < 1)
            closeSpinner.setValue(1);
    }//GEN-LAST:event_closeSpinnerStateChanged

    private void openButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_openButtonActionPerformed
    {//GEN-HEADEREND:event_openButtonActionPerformed
        segmentationProviderParams.setMorphology("ed", (int) openSpinner.getValue());
    }//GEN-LAST:event_openButtonActionPerformed

    private void openSpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_openSpinnerStateChanged
    {//GEN-HEADEREND:event_openSpinnerStateChanged
        if ((Integer) openSpinner.getValue() < 1)
            openSpinner.setValue(1);
    }//GEN-LAST:event_openSpinnerStateChanged

    private void blurButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_blurButtonActionPerformed
    {//GEN-HEADEREND:event_blurButtonActionPerformed
        segmentationProviderParams.setMorphology("b", (int) blurSpinner.getValue());
    }//GEN-LAST:event_blurButtonActionPerformed

    private void blurSpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_blurSpinnerStateChanged
    {//GEN-HEADEREND:event_blurSpinnerStateChanged
        if ((Integer) blurSpinner.getValue() < 1)
            blurSpinner.setValue(1);
    }//GEN-LAST:event_blurSpinnerStateChanged

    private void copyButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_copyButtonActionPerformed
    {//GEN-HEADEREND:event_copyButtonActionPerformed
//        segmentationProviderParams.setCopyParams()
        if (prevButton.isSelected()) {
            if (iButton.isSelected())
                segmentationProviderParams.setCopyParams(0, -1);
            if (jButton.isSelected())
                segmentationProviderParams.setCopyParams(1, -1);
            if (kButton.isSelected())
                segmentationProviderParams.setCopyParams(2, -1);
        } else {
            if (iButton.isSelected())
                segmentationProviderParams.setCopyParams(0, 1);
            if (jButton.isSelected())
                segmentationProviderParams.setCopyParams(1, 1);
            if (kButton.isSelected())
                segmentationProviderParams.setCopyParams(2, 1);
        }
    }//GEN-LAST:event_copyButtonActionPerformed

    private void brushButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_brushButtonActionPerformed
    {//GEN-HEADEREND:event_brushButtonActionPerformed
        if (brushButton.isSelected()) {
            sizeSpinner.setEnabled(true);
            segmentationProviderParams.setPaintingDeviceType(PaintingDevices.DEVICE_BRUSH);
            segmentationProviderParams.getPaintingDevice().setRubber(rubberButton4.isSelected());
            segmentationProviderParams.getPaintingDevice().addChangeListener(this);
            ((Brush) segmentationProviderParams.getPaintingDevice()).setSize((int) sizeSpinner.getValue());
        } else {
            brushButton.setSelected(brushButton.isSelected());
            if (segmentationProviderParams.getPaintingDevice() != null)
                segmentationProviderParams.getPaintingDevice().removeAllListeners();
            segmentationProviderParams.setPaintingDevice(null);
            sizeSpinner.setEnabled(false);
        }
    }//GEN-LAST:event_brushButtonActionPerformed

    private void polylineButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_polylineButtonActionPerformed
    {//GEN-HEADEREND:event_polylineButtonActionPerformed
        if (polylineButton.isSelected()) {
            sizeSpinner.setEnabled(false);
            segmentationProviderParams.setPaintingDeviceType(PaintingDevices.DEVICE_LINES);
            segmentationProviderParams.getPaintingDevice().setRubber(rubberButton4.isSelected());
            segmentationProviderParams.getPaintingDevice().addChangeListener(this);
        } else {
            polylineButton.setSelected(polylineButton.isSelected());
            if (segmentationProviderParams.getPaintingDevice() != null)
                segmentationProviderParams.getPaintingDevice().removeAllListeners();
            segmentationProviderParams.setPaintingDevice(null);
            sizeSpinner.setEnabled(brushButton.isSelected());
        }
    }//GEN-LAST:event_polylineButtonActionPerformed

    private void freehandButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_freehandButtonActionPerformed
    {//GEN-HEADEREND:event_freehandButtonActionPerformed
        if (freehandButton.isSelected()) {
            sizeSpinner.setEnabled(false);
            segmentationProviderParams.setPaintingDeviceType(PaintingDevices.DEVICE_FREEHAND);
            segmentationProviderParams.getPaintingDevice().setRubber(rubberButton4.isSelected());
            segmentationProviderParams.getPaintingDevice().addChangeListener(this);
        } else {
            freehandButton.setSelected(freehandButton.isSelected());
            if (segmentationProviderParams.getPaintingDevice() != null)
                segmentationProviderParams.getPaintingDevice().removeAllListeners();
            segmentationProviderParams.setPaintingDevice(null);
            sizeSpinner.setEnabled(brushButton.isSelected());
        }
    }//GEN-LAST:event_freehandButtonActionPerformed

    private void rubberButton4ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rubberButton4ActionPerformed
    {//GEN-HEADEREND:event_rubberButton4ActionPerformed
//        sizeSpinner.setEnabled(true);
        PaintingDevice paintingDevice = segmentationProviderParams.getPaintingDevice();
        if (paintingDevice != null) {
            paintingDevice.setRubber(rubberButton4.isSelected());
        }
    }//GEN-LAST:event_rubberButton4ActionPerformed

    private void sizeSpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_sizeSpinnerStateChanged
    {//GEN-HEADEREND:event_sizeSpinnerStateChanged
        segmentationProviderParams.setPaintingDeviceSize((int) sizeSpinner.getValue());
    }//GEN-LAST:event_sizeSpinnerStateChanged

    private void undoButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_undoButtonActionPerformed
    {//GEN-HEADEREND:event_undoButtonActionPerformed
        segmentationProviderParams.setUndo(true);
    }//GEN-LAST:event_undoButtonActionPerformed

    private void redoButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_redoButtonActionPerformed
    {//GEN-HEADEREND:event_redoButtonActionPerformed
        segmentationProviderParams.setRedo(true);
    }//GEN-LAST:event_redoButtonActionPerformed

    private void historySpinnerStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_historySpinnerStateChanged
    {//GEN-HEADEREND:event_historySpinnerStateChanged
        segmentationProviderParams.setHistoryMax((int) historySpinner.getValue());
    }//GEN-LAST:event_historySpinnerStateChanged

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton blurButton;
    private javax.swing.JPanel blurPanel;
    private javax.swing.JSpinner blurSpinner;
    private javax.swing.JToggleButton brushButton;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JButton closeButton;
    private javax.swing.JPanel closePanel;
    private javax.swing.JSpinner closeSpinner;
    private javax.swing.JComboBox<String> componentSelector1;
    private javax.swing.JButton copyButton;
    private javax.swing.JPanel copyPanel;
    private javax.swing.JSpinner dilatateSpinner;
    private javax.swing.JButton dilateButton;
    private javax.swing.JPanel dilatePanel;
    private javax.swing.JPanel editMaskPanel;
    private javax.swing.JButton erodeButton;
    private javax.swing.JPanel erodePanel;
    private javax.swing.JSpinner erodeSpinner;
    private javax.swing.Box.Filler filler1;
    private javax.swing.JToggleButton freehandButton;
    private javax.swing.JSpinner historySpinner;
    private javax.swing.JRadioButton iButton;
    private javax.swing.JCheckBox invertOverlayCB;
    private javax.swing.JRadioButton jButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JRadioButton kButton;
    private javax.swing.JCheckBox maskOverlayCB;
    private javax.swing.JRadioButton nextButton;
    private javax.swing.JButton openButton;
    private javax.swing.JPanel openPanel;
    private javax.swing.JSpinner openSpinner;
    private javax.swing.JButton outputResultsButton;
    private pl.edu.icm.visnow.gui.widgets.ColorEditor overlayColorEditor;
    private javax.swing.JPanel overlayPanel;
    private javax.swing.JSlider overlaySlider;
    private javax.swing.JToggleButton polylineButton;
    private javax.swing.JRadioButton prevButton;
    private javax.swing.JButton redoButton;
    private javax.swing.JToggleButton rubberButton4;
    private javax.swing.JPanel segmentationToolsPanel;
    private javax.swing.JSpinner sizeSpinner;
    private javax.swing.JButton undoButton;
    private javax.swing.JPanel undoRedoPanel;
    // End of variables declaration//GEN-END:variables

    public void setSimpleGUI(boolean simpleGUI)
    {
        this.simple = simpleGUI;
        updateGUI();
    }

    /**
     * @param mode the mode to set
     */
    public void setMode(int mode)
    {
        this.mode = mode;
        updateGUI();
    }

    public static void main(String[] args)
    {
        JFrame f = new JFrame();
        f.add(new SegmentationUI());
        f.pack();
        f.setVisible(true);
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    }

    private void createComboModel()
    {
        componentSelector1.setModel(new DefaultComboBoxModel<>(componentsNames.toArray(new String[]{""})));

    }

    public void setField(final RegularField outField, final boolean resetFully)
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                if (resetFully) {
                    componentsNames.clear();
                    componentsNames.add("null");
                    componentsNames.addAll(Arrays.asList(outField.getComponentNames()));
                    createComboModel();

                } else {
                    componentsNames.clear();
                    componentsNames.add("null");
                    componentsNames.addAll(Arrays.asList(outField.getComponentNames()));
                    createComboModel();
                    componentSelector1.setSelectedItem(segmentationProviderParams.getComponentName());
                }
            }
        });
    }

    public JButton getOutputPointsButton()
    {
        return outputResultsButton;
    }

    public void setSegmentationProvider(SegmentationProvider sp)
    {
        this.sp = sp;
        this.dataProvider = sp.getDataProvider();
        if (dataProvider != null) {
            this.dataProviderParams = dataProvider.getParams();
//            dataProviderParams.addDataProviderParamsListener(this);
        }
        this.segmentationProviderParams = sp.getParams();
        segmentationProviderParams.addSegmentationProviderParamsListener(this);
//        segmentationProviderParams.getPaintingDevice().addChangeListener(this);

        segmentationProviderParams.setSilent(true);
        overlayColorEditor.setColor(segmentationProviderParams.getOverlayColor());
        segmentationProviderParams.setSilent(false);
    }

    /**
     * Enables or disables all components and subcomoponents in given container.
     *
     * @param container parament container
     * @param enable    enables components
     */
    public static void enableComponents(Container container, boolean enable)
    {
        Component[] components = container.getComponents();
        for (Component component : components) {
            component.setEnabled(enable);
            if (component instanceof Container) {
                enableComponents((Container) component, enable);
            }
        }
    }

    @Override
    public void onComponentChanged(SegmentationProviderParamsEvent e)
    {
        updateGUI();
    }

    @Override
    public void onOverlayColorChanged(SegmentationProviderParamsEvent e)
    {

    }

    @Override
    public void onPaintingDeviceParamsChanged(SegmentationProviderParamsEvent e)
    {

    }

    @Override
    public void onOverlayInvertChanged(SegmentationProviderParamsEvent e)
    {

    }

    @Override
    public void onHistoryChanged(SegmentationProviderParamsEvent e)
    {
        updateGUI();
    }

    @Override
    public void onPaintingDeviceStateChanged(ChangeEvent e)
    {
        updateGUI();
    }

    @Override
    public void onPaintingDeviceRepaintNeeded()
    {
    }

    @Override
    public void onPaintingDeviceDataProviderChanged()
    {
    }

    @Override
    public void onMaskedDataChanged(SegmentationProviderParamsEvent e)
    {
        if (dataProviderParams == null) {
            return;
        }
        if (!segmentationProviderParams.isMaskedData())
            dataProviderParams.setOverlayOpacity(0.5f);
        updateGUI();
    }

    @Override
    public void onCopyChanged(SegmentationProviderParamsEvent e)
    {
    }

    @Override
    public void onCMorphologyChanged(SegmentationProviderMorphologyEvent e)
    {
    }
}
