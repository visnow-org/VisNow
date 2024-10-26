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

package org.visnow.vn.lib.basic.mappers.Histograms;

import org.visnow.vn.lib.utils.statistics.HistogramsShared;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;

import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.StringDataArray;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindow;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphs.MAX_GRAPHS;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.FIELD_DOWNSIZE;
import org.visnow.vn.lib.templates.visualization.modules.SubwindowsVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.field.subset.FieldSample;
import org.visnow.vn.lib.utils.statistics.HistogramContent;
import org.visnow.vn.lib.utils.statistics.HistogramLegendContent;
import org.visnow.vn.lib.utils.statistics.HistogramsData;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Histograms extends SubwindowsVisualizationModule
 //implements RenderWindowListeningModule
{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI = null;
    private Field inField = null;
    private Field graphedField = null;
    private HistogramsData histogramsData = new HistogramsData();
    private StringDataArray titleData;

    public Histograms()
    {
        super();
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParameters(parameters);
            subwindowsModuleUI.addComputeGUI(computeUI);
        });
        parameters.addParameterChangelistener((String name) -> {
            switch (name) {
            case TIME_STRING:
            case COUNT_INTERPRETATION_STRING:
                histogramsData.setTime(parameters.get(TIME));
                break;
            case ZERO_FIRST_STRING:
                histogramsData.setZeroFirst(parameters.get(ZERO_FIRST));
                break;
            }
            for (CanvasSubWindow window : multiWindows.getWindows()) 
                ((HistogramContent)window.getContent()).updatePlottedVals();
            refresh();
        });
        multiWindows.getParams().getTitleComponent().addChangeListener(evt -> {
            if (inField != null) {
                titleData = (StringDataArray)inField.getComponent(multiWindows.getParams().getTitleComponenntName());
                multiWindows.setTitles(titleData.getRawArray().getData());
            }
        });
        parameters.get(META_COMPONENTS).addChangeListener(e -> refreshGraphs());
        parameters.get(DOWNSIZE).addChangeListener(e -> refreshGraphs());
    }

    private void refresh()
    {
        if (multiWindows.getParams().isBanners())
            multiWindows.refreshBanners();
        if (outObj.getCurrentViewer() != null)
            outObj.getCurrentViewer().refresh();
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return HistogramsShared.createDefaultParameters();
    }

    @Override
    public void onInitFinishedLocal()
    {
        outObj.setName("histograms");
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        setOutputValue("outObj", new VNGeometryObject(outObj));
    }
    

    public void refreshGraphs()
    {
        if (inField == null || histogramsData.getGlobalData() == null)
            return;
        multiWindows.clear();
        float[] inFldCoords = graphedField.hasCoords() ? 
                              graphedField.getCurrentCoords().getData() : 
                              ((RegularField)graphedField).getCoordsFromAffine().getData();
        for (int i = 0; i < graphedField.getNNodes(); i++) {
            float[] crd = new float[3];
            System.arraycopy(inFldCoords, 3 * i, crd, 0, 3);
            histogramsData.setComponentName(parameters.get(META_COMPONENTS).getComponentName());
            HistogramContent currentWindowContent = 
                new HistogramContent(multiWindows.getParams(), parameters,
                                     histogramsData, i);
            CanvasSubWindow currentWindow = 
                new CanvasSubWindow(multiWindows, currentWindowContent, i, crd);
            multiWindows.addCanvasSubWindow(currentWindow);
        }
        HistogramLegendContent legendContent = 
                new HistogramLegendContent(multiWindows.getParams(), parameters, histogramsData);
        CanvasSubWindow legendWindow = 
            new CanvasSubWindow(multiWindows, legendContent, -1, "", -1, -20);
        multiWindows.addCanvasSubWindow(legendWindow);
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null ||
            ((VNField) getInputFirstValue("inField")).getField() == null)
            return;
        parameters.setActive(false);
        if (((VNField) getInputFirstValue("inField")).getField() != inField) {
            inField = ((VNField) getInputFirstValue("inField")).getField();
            if (inField.getNNodes() > MAX_GRAPHS)
                try {
                    graphedField = FieldSample.sample(inField, parameters.get(FIELD_DOWNSIZE));
                } catch (Exception e) {
                }
            else
                graphedField = inField;
            parameters.get(META_COMPONENTS).setContainer(inField);
            histogramsData.setInField(graphedField);
            histogramsData.setComponentName(parameters.get(META_COMPONENTS).getComponentName());
            parameters.get(DOWNSIZE).setFieldData(inField.getNNodes(),
                                                  inField instanceof RegularField ?
                                                  ((RegularField)inField).getDims() : null);
        }
        if (getInputFirstValue("currentTime") != null &&
            (Float)getInputFirstValue("currentTime") != parameters.get(TIME)) {
            parameters.set(TIME, (Float)getInputFirstValue("currentTime"));
        }
        parameters.setActive(true);
        computeUI.updateComponent();
        histogramsData.setInField(inField);
        histogramsData.setComponentName(parameters.get(META_COMPONENTS).getComponentName());
        refreshGraphs();
    }
}
