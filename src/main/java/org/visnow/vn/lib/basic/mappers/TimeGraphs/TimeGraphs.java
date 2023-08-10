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

import java.awt.FontMetrics;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.HashSet;
import java.util.Set;
import javax.swing.event.ChangeEvent;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.StringDataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.geometries.events.ColorListener;
import static org.visnow.vn.geometries.utils.ColorUtils.isDark;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindow;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindowParams;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.geometries.viewer3d.subwindows.SubWindowContent;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule.ModuleIdData;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.events.MouseRestingEvent;
import org.visnow.vn.lib.utils.events.MouseRestingListener;
import static org.visnow.vn.lib.utils.StringUtils.*;
import org.visnow.vn.lib.utils.TimeGraphsUtils.ComponentDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.FieldDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.MultigraphData;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphContent;
import org.visnow.vn.lib.utils.field.subset.FieldSample;
/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class TimeGraphs extends OutFieldVisualizationModule
{
    public class TimeGraphLegendContent  extends SubWindowContent
    {

        private final ComponentDisplayParams[] dynamicModes;
        private final ComponentDisplayParams[] staticModes;
        private int nDisplayedData = 0;

        public final float[] graphedValRange = {-1, 1};

        private int fontHeight = 12;
        
        public TimeGraphLegendContent(CanvasSubWindowParams windowParams, 
                                      MultiWindows parent, FieldDisplayParams fieldParams)
        {
            super(windowParams);
            this.dynamicModes =       fieldParams.dynamicParams;
            this.staticModes =        fieldParams.staticParams;
        }

        @Override
        public void prepare(J3DGraphics2D gr)
        {
            nDisplayedData = 0;
            for (ComponentDisplayParams st : staticModes)
                if (st.isDisplayed()) 
                    nDisplayedData += 1;
            for (ComponentDisplayParams dyn : dynamicModes)
                if (dyn.isDisplayed()) 
                    nDisplayedData += 1;
        }

        @Override
        public int getWidth()
        {
            return windowParams.getAreaWidth();
        }

        @Override
        public int getHeight()
        {
            return (nDisplayedData + 1) * (fontHeight + 3) + 2;
        }
        
        public void drawColorLegend(J3DGraphics2D gr, int width, int height)
        {
            boolean darkBgr = isDark(graphParams.getBgrColor());
            FontMetrics fm = gr.getFontMetrics();
            int of = fm.stringWidth("#####");
            int w = 0;
            int h = fontHeight + 15;
            for (ComponentDisplayParams mode : dynamicModes)
                if (mode.isDisplayed()) {
                    h += fontHeight + 3;
                    if (mode.unit.isEmpty() || mode.unit.equals("1"))
                        w= Math.max(w, fm.stringWidth("     " + mode.name));
                    else
                        w= Math.max(w, fm.stringWidth("     " + mode.name + "[" + mode.unit + "]  "));
                }
            w += 50 - of;
            for (ComponentDisplayParams mode : staticModes)
                if (mode.isDisplayed()) {
                    h += fontHeight + 3;
                    if (mode.unit.isEmpty() || mode.unit.equals("1"))
                        w= Math.max(w, fm.stringWidth("     " + mode.name));
                    else
                        w= Math.max(w, fm.stringWidth("     " + mode.name + "[" + mode.unit + "]  "));
                }

            int legendX = width - w - of;
            int currentY = fontHeight + 4;
            for (ComponentDisplayParams mode : dynamicModes)
                if (mode.isDisplayed()) {
                    gr.setColor(mode.getColor(darkBgr));
                    gr.setStroke(mode.getStroke());
                    gr.drawLine(legendX+5,    currentY + fontHeight / 2, 
                                legendX + 45, currentY + fontHeight / 2);
                    if (mode.unit.isEmpty() || mode.unit.equals("1"))
                        gr.drawString("     " + mode.name, legendX + 50 - of, currentY + fontHeight);
                    else
                        gr.drawString("     " + mode.name + "[" + mode.unit + "] ", legendX + 50 - of, currentY + fontHeight);
                    currentY += fontHeight + 3;
                }
            for (ComponentDisplayParams mode : staticModes)
                if (mode.isDisplayed()) {
                    currentY += 2;
                    gr.setColor(mode.getColor(darkBgr));
                    if (mode.unit == null || mode.unit.isEmpty() || mode.unit.equals("1"))
                        gr.drawString(String.format("%4s %s", mode.getAlias(), mode.name), 
                                      legendX + 5, currentY + fontHeight);
                    else
                        gr.drawString(String.format("%4s %s [%s]", mode.getAlias(), mode.name, mode.unit), 
                                      legendX + 5, currentY + fontHeight);
                    currentY += fontHeight + 3;
                }
        }

        @Override
        public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
        {
            drawColorLegend(gr, width, height);
        }

        @Override
        public void drawPopUp(J3DGraphics2D gr, int[] orig, int width, int height, int ix, int iy)
        {}

    }

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private Field inField = null;
    private Field graphedField = null;
    private FontParams fontParams;
    private GUI computeUI = null;
    private MultiWindows graphWindows = new MultiWindows();
    private MultigraphData globalGraphData;
    private final CanvasSubWindowParams graphParams;
    private FieldDisplayParams fieldDisplayParams;
    private final Set<String> usedAliases = new HashSet<>();
    private StringDataArray titleData;
    
    public TimeGraphs()
    {
        outObj = graphWindows;
        fontParams = parameters.get(FONT_PARAMS);
        fontParams.setDecoration(FontParams.Decoration.NONE);
        fontParams.setPosition(FontParams.Position.N);
        graphParams = graphWindows.getParams();
        parameters.set(GRAPH_PARAMS, graphParams);
        outObj.setName("time graphs");
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParams(parameters);
            computeUI.setSubwindowParams(graphWindows.getParams());
            setPanel(computeUI);
        });
        parameters.addParameterChangelistener((String name) -> {
            switch (name) {
            case RESTORE_STRING:
                refreshGraphs();
                break;
            case TITLE_DATA_STRING:
                if (inField != null) {
                    titleData = (StringDataArray)inField.getComponent(parameters.get(TITLE_DATA).getComponentName());
                    graphWindows.setTitles(titleData.getRawArray().getData());
                }
                break;
            }
            graphWindows.refreshView();
        });
        parameters.get(FIELD_DOWNSIZE).addChangeListener(evt -> refreshGraphs());
        parameters.get(TITLE_DATA).addChangeListener(evt -> {
            if (inField != null) {
                titleData = (StringDataArray)inField.getComponent(parameters.get(TITLE_DATA).getComponentName());
                graphWindows.setTitles(titleData.getRawArray().getData());
                graphWindows.refreshView();
            }});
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
//            if (isSelected() && !graphWindows.isEmpty())
//                graphParams.setTooltipPosition(new int[]{e.getX(), e.getY()});
        }
        
        @Override
        public void stateChanged(ChangeEvent e)
        {
        }
    };
    
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
       return TimeGraphsShared.createDefaultParameters();
    }
    
    @Override
    public void onInitFinishedLocal()
    {
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        outObj2DStruct.setParentModulePort(this.getName() + ".out.outObj");
        setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
    }
    
    public void refreshGraphs()
    {
        if (inField == null)
            return;
        graphWindows.clear();
        globalGraphData.clear();
        if (inField.getNNodes() > 100)
            try {
                graphedField = FieldSample.sample(inField, parameters.get(FIELD_DOWNSIZE));
            } catch (Exception e) {
            }
        else
            graphedField = inField;
        graphWindows.setField(graphedField);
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
                new TimeGraphContent(graphWindows.getParams(), graphWindows,
                                     graphData, fieldDisplayParams);
            CanvasSubWindow currentWindow = 
                new CanvasSubWindow(graphWindows, currentWindowContent, i, 
                                    new float[] {.01f, .01f}, crd, false);
            graphWindows.addCanvasSubWindow(currentWindow);
        }
        globalGraphData.prepareValRanges(graphedField);
        TimeGraphLegendContent legendContent = 
                new TimeGraphLegendContent(graphWindows.getParams(), 
                                           graphWindows, fieldDisplayParams);
        CanvasSubWindow legendWindow = 
            new CanvasSubWindow(graphWindows, legendContent, -1, "", -1, -20, false);
        graphWindows.addCanvasSubWindow(legendWindow);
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
            globalGraphData = new MultigraphData(parameters, graphWindows);
            parameters.set(META_SMALL_FIELD, inField.getNNodes() <= 100);
            if (inField.getNNodes() > 100)
                parameters.get(FIELD_DOWNSIZE).setFieldData(inField.getNNodes(), 
                                                            inField instanceof RegularField ?
                                                            ((RegularField)inField).getDims() :
                                                            null);
            parameters.set(META_TIME_RANGE, new float[] {inField.getStartTime(), inField.getEndTime()});
            usedAliases.clear();
            for (ComponentDisplayParams mode : fieldDisplayParams.dynamicParams) 
                mode.setAlias(findSmartAlias(mode.name, usedAliases));
            for (ComponentDisplayParams mode : fieldDisplayParams.staticParams) 
                mode.setAlias(findSmartAlias(mode.name, usedAliases));
            parameters.get(TITLE_DATA).setContainerSchema(inField.getSchema());
            computeUI.updateField();
        }
        refreshGraphs();
        if (inField.getNNodes() > 0) {
            outField = inField;
            if (outField == null) 
                return;
            prepareOutputGeometry();
            outObj.getRenderingParams().setLineThickness(10);
            show();
        }
    }
}
