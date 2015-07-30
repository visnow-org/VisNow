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

package pl.edu.icm.visnow.applications.neurosurgery;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.geometries.viewer3d.Display3DPanel;
import pl.edu.icm.visnow.gui.events.IntValueModificationEvent;
import pl.edu.icm.visnow.gui.events.IntValueModificationListener;
import pl.edu.icm.visnow.lib.basic.filters.VolumeSegmentation.VolumeSegmentation;
import pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer.FieldPick.FieldPickEvent;
import pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer.FieldPick.FieldPickListener;
import pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer.VolumeRenderer;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.DataProvider.DataProvider;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.DataProvider.DataProviderParams;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.FieldDisplay3DFrame;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.GUI;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.CalculableParams;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.GeometryParams;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.Glypher;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.GeometryToolsStorage;
import pl.edu.icm.visnow.applications.neurosurgery.ReadDICOM.Params;
import pl.edu.icm.visnow.applications.neurosurgery.ReadDICOM.ReadDICOMCore;
import pl.edu.icm.visnow.applications.neurosurgery.ReadDICOM.ReadProgressDialog;

import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class HydrocephalitisApplication
{

    private static VolumeSegmentation volumeSegmentation;
    private static FieldDisplay3DFrame display3DFrame;
    private static VolumeRenderer volumeRenderer;
    private static RegularField currentField;
    private static GUI ui;
    private static DataProvider dataProvider;
    private static GeometryParams gparams;
    private static Glypher glypher;
    private static WorkflowPanel workPanel = new WorkflowPanel();
    private static pl.edu.icm.visnow.applications.neurosurgery.ReadDICOM.GUI dicomui;
    private static Params dicomParams;
    private static ReadDICOMCore dicomCore;
    private static ReadProgressDialog dicomReadProgressDialog;
    private static CalculableParams cparams = new CalculableParams();
    private static int[] segTransparency = {
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17,
        17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17,
        17, 17, 17, 17, 17, 17, 17, 17, 1, 1, 1, 1, 1, 1, 1, 1,
        1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
        1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
        1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
        1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
        1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 17, 17, 17,
        17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17,};
    private static int[] dataTransparency = new int[]{
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2,
        2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 4, 4, 4, 4, 4,
        4, 4, 5, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 7,
        7, 7, 7, 7, 7, 7, 8, 8, 8, 8, 8, 8, 8, 9, 9, 9,
        9, 9, 9, 9, 10, 10, 10, 10, 10, 10, 11, 11, 11, 11, 11, 11,
        11, 12, 12, 12, 12, 12, 12, 12, 13, 13, 13, 13, 13, 13, 14, 14,
        14, 14, 14, 14, 14, 15, 15, 15, 15, 15, 15, 15, 16, 16, 16, 16,
        16, 16, 17, 17, 17, 17, 17, 17, 17, 18, 18, 18, 18, 18, 18, 18,
        19, 19, 19, 19, 19, 19, 19, 20, 20, 20, 20, 20, 20, 21, 21, 21,
        21, 21, 21, 21, 22, 22, 22, 22, 22, 22, 22, 23, 23, 23, 23, 23,
        23, 24, 24, 24, 24, 24, 24, 24, 25, 25, 25, 25, 25, 25, 25, 26,
        26, 26, 26, 26, 26, 27, 27, 27, 27, 27, 27, 27, 27, 28, 28, 28,
        28, 28, 28, 28, 28, 29, 3, 3, 3, 3, 3, 3, 2, 2, 2, 2,
        2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
        2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
        2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
    };
    private static float[] segTransparencyMap = new float[segTransparency.length];
    private static float[] dataTransparencyMap = new float[segTransparency.length];

    private static int operation = 0;

    private static ChangeListener selectionDoneListener = new ChangeListener()
    {
        @Override
        public void stateChanged(ChangeEvent e)
        {
            workPanel.done(operation);
        }
    };

    private static IntValueModificationListener workListener
        = new IntValueModificationListener()
        {
            @Override
            public void intValueChanged(IntValueModificationEvent e)
            {
                switch (e.getVal()) {
                    case 0:
                        dicomui.openDICOMDir();
                        break;
                    case 1:
                        operation = 1;
                        volumeSegmentation.getSegUI().setSetName("intracranial volume");
                        break;
                    case 2:
                        operation = 2;
                        volumeSegmentation.getSegUI().setSetName("brain");
                        volumeSegmentation.getSegUI().setSetAllowed(new int[]{0, 2});
                        break;
                    case 3:
                        operation = 3;
                        volumeSegmentation.getSegUI().setSetName("ventricles");
                        volumeSegmentation.getSegUI().setSetAllowed(new int[]{0, 2});
                        break;
                    case 4:
                        operation = 4;
                        volumeSegmentation.getSegUI().outputVolumes();
                        break;
                }
            }
        };

    public static void main(final String args[])
    {
        java.awt.EventQueue.invokeLater(
            new Runnable()
            {
                @Override
                public void run()
                {
                    for (int i = 0; i < segTransparencyMap.length; i++) {
                        segTransparencyMap[i]  = segTransparency[i] / 255.f;
                        dataTransparencyMap[i] = dataTransparency[i] / 255.f;
                    }
                    VisNow.mainBlocking(args, false);
                    volumeSegmentation = new VolumeSegmentation(false)
                    {
                        @Override
                        public void renderVolume(int vol)
                        {
                            switch (vol) {
                                case 0:
                                    if (inField != null)
                                        volRender.setInField(inField);
                                    volRender.getParams().getDataMappingParams().getTransparencyParams().setPrototypeMap(dataTransparencyMap);
                                    break;
                                case 1:
                                    if (distField != null)
                                        volRender.setInField(distField);
                                    break;
                                case 2:
                                    if (outField != null)
                                        volRender.setInField(outField);
                                    volRender.getParams().getDataMappingParams().getTransparencyParams().setPrototypeMap(segTransparencyMap);
                                    break;
                                default:
                                    if (inField != null)
                                        volRender.setInField(inField);
                                    volRender.getParams().getDataMappingParams().getTransparencyParams().setPrototypeMap(dataTransparencyMap);
                            }
                        }
                    };
                    display3DFrame = volumeSegmentation.getDisplay3DFrame();
                    display3DFrame.getDisplayToolbar().setVisible(false);
                    display3DFrame.getStatusBar().setVisible(false);
                    display3DFrame.getGraphicToolbar().setVisible(false);
                    workPanel.addChangeListener(workListener);
                    display3DFrame.getOperationPanel().add(workPanel, BorderLayout.CENTER);
                    volumeRenderer = volumeSegmentation.getVolRender();
                    volumeRenderer.getParams().getDataMappingParams().getTransparencyParams().setPrototypeMap(dataTransparencyMap);
                    dataProvider = volumeSegmentation.getDp();
                    volumeSegmentation.getSegUI().addSelectionDoneListener(selectionDoneListener);
                    volumeSegmentation.getSegUI().setDenoise(1);
                    volumeSegmentation.getSegUI().setPresentation(true);
                    volumeSegmentation.getSegUI().setVisible(false);
                    gparams = volumeSegmentation.getGparams();
                    currentField = null;
                    ui = new GUI();

                    glypher = new Glypher();
                    dicomParams = new Params();
                    dicomParams.setReadAs(Params.READ_AS_BYTES);
                    dicomParams.setLow(0);
                    dicomParams.setHigh(64);
                    dicomParams.setInpaintMissingSlices(true);
                    dicomParams.setInterpolateData(true);
                    dicomParams.setInterpolateDataVoxelSizeFrom(Params.VOXELSIZE_FROM_MANUALVALUE);
                    dicomParams.setInterpolateDataVoxelSizeManualValue(1);
                    dicomParams.setLengthUnit(Params.UNIT_CM);
                    DataProviderParams dpParams = dataProvider.getParams();

                    dicomui = new pl.edu.icm.visnow.applications.neurosurgery.ReadDICOM.GUI();
                    dicomui.setParams(dicomParams);
                    dicomCore = new ReadDICOMCore();
                    dicomCore.setParams(dicomParams);

                    dicomReadProgressDialog = new pl.edu.icm.visnow.applications.neurosurgery.ReadDICOM.ReadProgressDialog(display3DFrame, true, dicomCore);

                    dicomParams.addChangeListener(new ChangeListener()
                        {
                            @Override
                            public void stateChanged(ChangeEvent e)
                            {
                                if (dicomParams.getFileList().length < 1)
                                    return;

                                dicomReadProgressDialog.setVisible(true);

                                currentField = dicomCore.getOutField();
                                if (currentField == null)
                                    return;
                                float[][] affine = currentField.getAffine();
                                    for (int i = 0; i < 4; i++) 
                                        for (int j = 0; j < 3; j++) 
                                            affine[i][j] /= 10.0;
                                currentField.updateExtents(true);
                                dataProvider.setInField(currentField);
                                dataProvider.centerSlices();

                                volumeSegmentation.setInField(currentField);
                                display3DFrame.locateDividers();
                                display3DFrame.getDisplay3DPanel().reset();
                                display3DFrame.getDisplay3DPanel().setReperType(Display3DPanel.ReperType.MEDICAL);

                                gparams.setInField(currentField);
                                gparams.setInfoString(dicomParams.getInfoString());
                                gparams.setPatientString(dicomParams.getPatientName());

                                DataProviderParams dpParams = dataProvider.getParams();
                                dpParams.setSimpleOverlay(true);
                                dpParams.setSimpleOverlayColor(new Color(150, 150, 255));
                                dpParams.setSimpleOverlayLowUp(2, 200);
                                dpParams.setSimpleOverlayComponent(0);
                                dpParams.setSimpleOverlayInvert(true);
                                volumeSegmentation.setBackgroundThresholdRange(2, 200, true);
                                volumeSegmentation.getSegUI().setVisible(true);
                                workPanel.done(0);
                            }
                    });

                    display3DFrame.setTitle("Volume segmentation");
                    display3DFrame.setLocation(100, 100);
                    display3DFrame.setDataProvider(dataProvider);

                    display3DFrame.setVisible(true);
                    display3DFrame.getDisplay3DPanel().setPick3DActive(false);
                    display3DFrame.getParams().setSelectedGeometryTool(GeometryToolsStorage.GEOMETRY_TOOL_POINT, true);
                    display3DFrame.getParams().setPlanes3DVisible(false);

                    glypher.setParams(gparams);
                    display3DFrame.setGeometryParams(gparams);
                    display3DFrame.setCalculableParams(cparams);
                    display3DFrame.getDisplay3DPanel().addChild(glypher.getGlyphsObject());
                    display3DFrame.addWindowListener(new WindowAdapter()
                        {
                            public void windowClosing(WindowEvent e)
                            {
//                                VisNow.get().backup();
                                System.exit(0);
                            }
                    });

                    glypher.addChangeListener(new ChangeListener()
                        {
                            public void stateChanged(ChangeEvent e)
                            {
                                display3DFrame.getDisplay3DPanel().repaint();
                            }
                    });

                    volumeRenderer.addPick3DListener(new FieldPickListener()
                        {
                            @Override
                            public void handlePick3D(FieldPickEvent e)
                            {
                                gparams.addPoint(e.getIndices());
                            }
                    });

                    ui.addChangeListener(new ChangeListener()
                        {
                            @Override
                            public void stateChanged(ChangeEvent evt)
                            {
                                display3DFrame.setVisible(true);
                            }
                    });

                    //            display3DFrame.insertUI(dicomui, "DICOM");
                    display3DFrame.getDisplay3DPanel().setPick3DActive(false);
                    display3DFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                    display3DFrame.setExtendedState(Frame.MAXIMIZED_BOTH);
                    display3DFrame.setVisible(true);
                }
            });
    }

    HydrocephalitisApplication()
    {
    }
}
