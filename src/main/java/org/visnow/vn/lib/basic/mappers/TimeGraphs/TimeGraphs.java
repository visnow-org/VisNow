// <editor-fold defaultstate="collapsed" desc="License"> 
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
 // </editor-fold> 

package org.visnow.vn.lib.basic.mappers.TimeGraphs;

import java.util.HashSet;
import java.util.Set;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.StringDataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindow;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModuleSubwindowCapable;
import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule.ModuleIdData;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNPointField;
import static org.visnow.vn.lib.utils.StringUtils.*;
import org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.FieldDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.MultigraphData;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphContent;
import org.visnow.vn.lib.utils.field.FldToPointFld;
import org.visnow.vn.lib.utils.field.subset.FieldSample;
/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class TimeGraphs extends OutFieldVisualizationModuleSubwindowCapable
{

    public static final int MAX_GRAPHS = 64;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private Field inField = null;
    private Field graphedField = null;
    private FontParams fontParams;
    private GUI computeUI = null;
    private MultigraphData globalGraphData;
    private FieldDisplayParams fieldDisplayParams;
    private final Set<String> usedAliases = new HashSet<>();
    private StringDataArray titleData;
    
    public TimeGraphs()
    {
        super();
        fontParams = parameters.get(FONT_PARAMS);
        fontParams.setDecoration(FontParams.Decoration.NONE);
        fontParams.setPosition(FontParams.Position.N);
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParams(parameters);
            computeUI.setSubwindowParams(multiWindows.getParams());
            setPanel(computeUI);
        });
        multiWindows.getParams().getTitleComponent().addChangeListener(evt -> {
            if (inField != null) {
                titleData = (StringDataArray)inField.getComponent(multiWindows.getParams().getTitleComponenntName());
                multiWindows.setTitles(titleData.getRawArray().getData());
            }
        });
        parameters.addParameterChangelistener((String name) -> {
            if (name.equals(RESTORE_STRING)) 
                refreshGraphs();
        });
        parameters.get(FIELD_DOWNSIZE).addChangeListener(evt -> refreshGraphs());
        setSubwindowsGUI();
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
       return TimeGraphsShared.createDefaultParameters();
    }
    
    @Override
    public void onInitFinishedLocal()
    {
        outObj.setName("time graphs");
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        outObj2DStruct.setParentModulePort(this.getName() + ".out.outObj");
        setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
    }
    
    public void refreshGraphs()
    {
        if (inField == null)
            return;
        multiWindows.clear();
        globalGraphData.clear();
        if (inField.getNNodes() > MAX_GRAPHS)
            try {
                graphedField = FieldSample.sample(inField, parameters.get(FIELD_DOWNSIZE));
            } catch (Exception e) {
            }
        else
            graphedField = inField;
        multiWindows.setField(graphedField);
        globalGraphData.setInField(graphedField);
        float[] inFldCoords = graphedField.hasCoords() ? 
                              graphedField.getCurrentCoords().getData() : 
                              ((RegularField)graphedField).getCoordsFromAffine().getData();
        for (int i = 0; i < graphedField.getNNodes(); i++) {
            float[] crd = new float[3];
            System.arraycopy(inFldCoords, 3 * i, crd, 0, 3);
            TimeGraphData graphData = new TimeGraphData(parameters, globalGraphData, graphedField, crd, i);
            globalGraphData.add(graphData, true);
            TimeGraphContent currentWindowContent = 
                new TimeGraphContent(multiWindows.getParams(), multiWindows,
                                     graphData, fieldDisplayParams);
            CanvasSubWindow currentWindow = 
                new CanvasSubWindow(multiWindows, currentWindowContent, i, 
                                    new float[] {.01f, .01f}, crd, false);
            multiWindows.addCanvasSubWindow(currentWindow);
        }
        globalGraphData.prepareValRanges(graphedField);
//        TimeGraphLegendContent legendContent = 
//                new TimeGraphLegendContent(multiWindows.getParams(), graphParams,
//                                           multiWindows, fieldDisplayParams);
//        CanvasSubWindow legendWindow = 
//            new CanvasSubWindow(multiWindows, legendContent, -1, "", -1, -20);
//        multiWindows.addCanvasSubWindow(legendWindow);
    }
    
    @Override
    public void onActive()
    {
        VNField vnInField = (VNField) getInputFirstValue("inField");
        if (vnInField == null || vnInField.getField() == null || 
            vnInField.getField().getNFrames() < 2) {
            inField = null;
            outField = null;
            outPointField = null;
            return;
        }
        Field newinField = vnInField.getField();
        if (inField == null || inField != newinField) {
            inField = newinField;
            fieldDisplayParams = new FieldDisplayParams(inField);
            parameters.set(FIELD_DISPLAY_PARAMS, fieldDisplayParams);
            globalGraphData = new MultigraphData(parameters, multiWindows);
            parameters.set(META_SMALL_FIELD, inField.getNNodes() <= MAX_GRAPHS);
            if (inField.getNNodes() > MAX_GRAPHS)
                parameters.get(FIELD_DOWNSIZE).setFieldData(inField.getNNodes(), 
                                                            inField instanceof RegularField ?
                                                            ((RegularField)inField).getDims() :
                                                            null);
            parameters.set(META_TIME_RANGE, new float[] {inField.getStartTime(), inField.getEndTime()});
            usedAliases.clear();
            for (ComponentDisplayParams mode : fieldDisplayParams.dynamicParams) {
                String name = mode.name;
                if (name.contains(":"))
                    mode.setAlias(findSmartAlias(name.substring(name.indexOf(":") + 1), usedAliases));
                else
                    mode.setAlias(findSmartAlias(mode.name, usedAliases));
            }
                
            for (ComponentDisplayParams mode : fieldDisplayParams.staticParams) {
                String name = mode.name;
                if (name.contains(":"))
                    mode.setAlias(findSmartAlias(name.substring(name.indexOf(":") + 1), usedAliases));
                else
                    mode.setAlias(findSmartAlias(mode.name, usedAliases));
            }
            multiWindows.getParams().setContainerSchema(inField.getSchema());
            computeUI.updateField();
        }
        refreshGraphs();
        if (inField.getNNodes() > 0) {
            if (inField instanceof PointField)
                outField = outPointField = ((PointField)inField).cloneShallow();
            else
                outField = outPointField = FldToPointFld.convert(inField);
            if (outField == null) 
                return;
            setOutputValue("outField", new VNPointField(outPointField));
            prepareOutputGeometry();
            outObj.getRenderingParams().setLineThickness(10);
            show();
        }
    }
}
