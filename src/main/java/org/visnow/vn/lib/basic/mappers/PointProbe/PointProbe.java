// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */
 // </editor-fold> 

package org.visnow.vn.lib.basic.mappers.PointProbe;

import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.HashSet;
import java.util.Set;
import javax.swing.event.ChangeEvent;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.StringDataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickType;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindow;
import org.visnow.vn.geometries.viewer3d.subwindows.Params;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule.ModuleIdData;
import org.visnow.vn.lib.types.VNField;
import static org.visnow.vn.lib.utils.StringUtils.*;
import org.visnow.vn.lib.utils.field.FieldInterpolateToMesh;
import org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.FieldDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.MultigraphData;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.*;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphContent;
import org.visnow.vn.lib.utils.events.MouseRestingEvent;
import org.visnow.vn.lib.utils.events.MouseRestingListener;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class PointProbe extends OutFieldVisualizationModule
{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private Field inField = null;
    private Field graphedField = null;
    private FontParams fontParams;
    private GUI computeUI = null;
    private MultiWindows graphWindows = new MultiWindows();
    private MultigraphData globalGraphData;
    private final Params graphParams;
    private FieldDisplayParams fieldDisplayParams;
    private final Set<String> usedAliases = new HashSet<>();
    private StringDataArray titleData;
    private Pick3DEvent lastEvt = null;
    private boolean fromGUI = false;
    
    public PointProbe()
    {
        outObj = graphWindows;
        fontParams = parameters.get(FONT_PARAMS);
        fontParams.setDecoration(FontParams.Decoration.NONE);
        fontParams.setPosition(FontParams.Position.N);
        graphParams = graphWindows.getParams();
        parameters.set(GRAPH_PARAMS, graphParams);
        outObj.setName("point probe");
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            setPanel(computeUI);
            computeUI.setParams(parameters);
        });
        parameters.addParameterChangelistener((String name) -> {
            fromGUI = true;
            switch (name) {
            case OUTPUT_STRING:
                if (!parameters.get(OUTPUT))
                    return;
                startAction();
                parameters.set(OUTPUT, false);
                break;
            case CLEAR_PROBES_STRING:
                if (!parameters.get(CLEAR_PROBES))
                    return;
                graphWindows.clear();
                outField = outPointField = null;
                parameters.set(CLEAR_PROBES, false);
                break;
            case TITLE_DATA_STRING:
                if (inField != null) {
                    titleData = (StringDataArray)inField.getComponent(parameters.get(TITLE_DATA).getComponentName());
                    graphWindows.setTitles(titleData.getRawArray().getData());
                }
                break;
            }
            parameters.get(TITLE_DATA).addChangeListener(evt -> {
                if (inField != null) {
                    titleData = (StringDataArray)inField.getComponent(parameters.get(TITLE_DATA).getComponentName());
                    graphWindows.setTitles(titleData.getRawArray().getData());
                    graphWindows.refreshView();
                }});
            graphWindows.refreshView();
        });
    }
    
    @Override
    public ColorListener getBackgroundColorListener()
    {
        return graphWindows.getBackgroundColorListener();
    };
    
    @Override
    public MouseListener getMouseListener()
    {
        return graphWindows.getMouseListener();
    }
    
    @Override
    public MouseRestingListener getMouseRestingListener()
    {
        return graphWindows.getMouseRestingListener();
    }
    
    @Override
    public MouseMotionListener getMouseMotionListener()
    {
        return graphWindows.getMouseMotionListener();
    }
    
    protected MouseRestingListener toolTipListener = new MouseRestingListener()
    {
        @Override
        public void mouseResting(MouseRestingEvent e)
        {
//            if (!isSelected() || multiGraphObj.getNGraphs() < 1)
//                return;
//            graphParams.setTooltipPosition(new int[]{e.getX(), e.getY()});
        }
        @Override
        public void stateChanged(ChangeEvent e)
        {
        }
    };

    @Override
    public Pick3DListener getPick3DListener() {
        return new Pick3DListener(PickType.POINT)
        {
            @Override
            public void handlePick3D(Pick3DEvent e)
            {   
                TimeGraphData graphData;
                if (isSelected() && e.getEvt().isShiftDown() && e != lastEvt) {
                    lastEvt = e;
                    float[] x = new float[3];
                    System.arraycopy(e.getPoint(), 0, x, 0, 3); // x will always be not-null
                    double d = Double.MAX_VALUE;
                    int s = 0;
                    if (inField.getTrueNSpace() == 2) {
                        x[2] = 0;
                    }
                    if (inField.getTrueNSpace() < 2) {
                        float[] crds = inField.hasCoords() ? 
                                       inField.getCurrentCoords().getData() :
                                       ((RegularField)inField).getCoordsFromAffine().getData();
                        for (int i = 0; i < inField.getNNodes(); i++) {
                            double t = (x[0] - crds[3 * i]) *     (x[0] - crds[3 * i]) +
                                       (x[1] - crds[3 * i + 1]) * (x[1] - crds[3 * i + 1]) +
                                       (x[2] - crds[3 * i + 2]) * (x[2] - crds[3 * i + 2]);
                            if (t < d) {
                                d = t;
                                s = i;
                            }
                        }
                        graphData = new TimeGraphData(parameters, globalGraphData, inField, x, s);
                    }
                    else {
                        Field probe = FieldInterpolateToMesh.interpolate(inField, x);
                        graphData = new TimeGraphData(parameters, globalGraphData, probe, x, 0);
                    }
                    globalGraphData.add(graphData, true);
                    TimeGraphContent currentWindowContent = 
                        new TimeGraphContent(graphWindows.getParams(), graphWindows,
                                             graphData, fieldDisplayParams);
                    CanvasSubWindow currentWindow = 
                    new CanvasSubWindow(graphWindows, currentWindowContent, graphWindows.size(), 
                                        new float[] {.01f, .01f}, x);
                    graphWindows.addCanvasSubWindow(currentWindow);
                }
            }
        };
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
       return PointProbeShared.createDefaultParameters();
    }
    
    @Override
    public void onInitFinishedLocal()
    {
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        outObj2DStruct.setParentModulePort(this.getName() + ".out.outObj");
        setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
    }
    
    @Override
    public void onDelete()
    {
        
    }

    @Override
    public void onActive()
    {
        if (!fromGUI) {
            VNField vnInField = (VNField) getInputFirstValue("inField");
            if (vnInField == null || vnInField.getField() == null) {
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
                globalGraphData = new MultigraphData(parameters, graphWindows);
                usedAliases.clear();
                for (ComponentDisplayParams mode : fieldDisplayParams.dynamicParams) 
                    mode.setAlias(findSmartAlias(mode.name, usedAliases));
                for (ComponentDisplayParams mode : fieldDisplayParams.staticParams) 
                    mode.setAlias(findSmartAlias(mode.name, usedAliases));
                parameters.set(META_TIME_RANGE, new float[] {inField.getStartTime(), inField.getEndTime()});
                parameters.set(TIME_RANGE, new float[] {inField.getStartTime(), inField.getEndTime()});
                parameters.get(TITLE_DATA).setContainerSchema(inField.getSchema());
                computeUI.updateField();
            }
            
            graphWindows.clear();
            return;
        }
        fromGUI = false;
//        if (graphWindows.size() > 0) {
//            PointField tmpField = new PointField(graphWindows.size());
//            tmpField.setCurrentCoords(new FloatLargeArray(graphWindows.getCoords()));
//            outField = outPointField = (PointField)FieldInterpolateToMesh.interpolate(inField, tmpField);
//            if (outField == null) {
//                setOutputValue("annotationsField", null);
//                return;
//            }
//            setOutputValue("annotationsField", new VNPointField(outPointField));
//            prepareOutputGeometry();
//            outObj.getRenderingParams().setLineThickness(5);
//            show();
//        }
    }


}
