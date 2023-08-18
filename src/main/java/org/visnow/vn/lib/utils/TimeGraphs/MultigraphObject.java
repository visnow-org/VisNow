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

package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JTable;
import org.jogamp.java3d.*;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import static org.visnow.vn.lib.basic.mappers.PointProbeOld.PointProbeShared.DYNAMIC_DATA;
import static org.visnow.vn.lib.basic.mappers.PointProbeOld.PointProbeShared.DYNAMIC_DATA_STRING;
import static org.visnow.vn.lib.basic.mappers.PointProbeOld.PointProbeShared.GRAPH_PARAMS;
import static org.visnow.vn.lib.basic.mappers.PointProbeOld.PointProbeShared.STATIC_DATA;
import static org.visnow.vn.lib.basic.mappers.PointProbeOld.PointProbeShared.STATIC_DATA_STRING;
import org.visnow.vn.lib.utils.Range;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class MultigraphObject extends DataMappedGeometryObject
{
    final Parameters params;
    final GraphParams graphParams;
    float tMin, tMax;
    final ArrayList<TimeGraphWorld> graphWorlds = new ArrayList<>();
    ComponentDisplayParams[] dynamicModes;
    ComponentDisplayParams[] staticModes;
    final CurrentGraphParams currentGraphParams = new CurrentGraphParams();
    private int nDyn;
    private float[] physMin, physMax;
    private float[][] realMin, realMax;
    private float[] realVarMin, realVarMax;
    private int legendX = 0;
    private int legendY = 0;
    private boolean legendDisplayed = false;
    private PresentationFrame presentationFrame = new PresentationFrame(null, null);
    private JTable graphComponentTable;
    private JTable valueComponentTable;
    
    public MultigraphObject(Parameters params)
    {
        name = "multigraphs";
        this.params = params;
        
        this.graphParams =  params.get(GRAPH_PARAMS);
        graphParams.addChangeListener(evt -> {
            if (!graphWorlds.isEmpty()){
                setValRanges();
                if (getCurrentViewer() != null)
                    getCurrentViewer().refresh();
            }});
        this.dynamicModes = params.get(DYNAMIC_DATA);
        this.staticModes =  params.get(STATIC_DATA);
        
        this.params.addParameterChangelistener((String parName) -> {
            switch (parName) {
            case DYNAMIC_DATA_STRING:
            case STATIC_DATA_STRING:
                graphWorlds.clear();
                this.dynamicModes = params.get(DYNAMIC_DATA);
                this.staticModes =  params.get(STATIC_DATA);
                break;
            }
        });
    }
    
    public void add(TimeGraphData graphData)
    {
        float[] crds = graphData.coords;
        for (TimeGraphWorld grw : graphWorlds) {
            float[] fs = grw.getCoords();
            boolean repeat = true;
            for (int i = 0; i < fs.length; i++)
                if (fs[i] != crds[i])
                    repeat = false;
            if (repeat)     // found graph with the same probe coordinates
                return;
        }
        graphWorlds.add(new TimeGraphWorld(this, graphData));
        tMin = graphData.getTMin();
        tMax = graphData.getTMax();
        prepareValRanges();
    }

    public void setComponentTables(JTable graphComponentTable, JTable valueComponentTable)
    {
        this.graphComponentTable = graphComponentTable;
        this.valueComponentTable = valueComponentTable;
    }
    
    public boolean processClick(MouseEvent e)
    {
        if (legendDisplayed && e.getX() > legendX && e.getY() > legendY) {
            int clickedRow = (int)((e.getY() - legendY) / (currentGraphParams.fontHeight + 3.));
            for (ComponentDisplayParams mode : dynamicModes)
                if (mode.isDisplayed()) {
                    if (clickedRow == 0) {
                        presentationFrame.setData(mode, graphComponentTable);
                        presentationFrame.editComponent(mode, e.getXOnScreen() - presentationFrame.getWidth(), 
                                                              e.getYOnScreen() - presentationFrame.getHeight());
                        return true;
                    }
                    clickedRow -= 1;
                }
            for (ComponentDisplayParams mode : staticModes)
                if (mode.isDisplayed()) {
                    if (clickedRow == 0){
                        presentationFrame.setData(mode, valueComponentTable);
                        presentationFrame.editComponent(mode, e.getXOnScreen() - presentationFrame.getWidth(), 
                                                              e.getYOnScreen() - presentationFrame.getHeight());
                        return true;
                    }
                    clickedRow -= 1;
                }
        }
        for (int i = 0; i < graphWorlds.size(); i++)
            if (graphWorlds.get(i).topBarClicked(e)) {
                if (graphWorlds.get(i).isRemoving()) {
                    graphWorlds.remove(i);
                    prepareValRanges();
                    return false;
                }
                return true;
            }
        return false;
    }
    
    public TimeGraphWorld selectPressed(MouseEvent evt)
    {
        for (int i = 0; i < graphWorlds.size(); i++) 
            if (graphWorlds.get(i).topBarPressed(evt)) {
                return graphWorlds.get(i);
            }
        return null;
    }
    
    public void clear()
    {
        graphWorlds.clear();
    }
    
    public int getNGraphs()
    {
        return graphWorlds.size();
    }
    
    public TimeGraphWorld getGraphWorld(int k)
    {
        if (k < 0 || k >= graphWorlds.size())
            return null;
        return graphWorlds.get(k);
    }
    
    public float[] getCoords()
    {
        float[] crds = new float[3 * graphWorlds.size()];
        for (int i = 0; i < graphWorlds.size(); i++) 
            System.arraycopy(graphWorlds.get(i).getCoords(), 0, crds, 3 * i, 3);
        return crds;
    }

    protected void drawBackground(J3DGraphics2D gr, int ix, int iy, int w, int h)
    {
        Color std = gr.getColor();
        float[] colCmp = new float[4];
        Color bgrColor = graphParams.autoBgr ? graphParams.windowBgrColor : graphParams.userBgrColor;
        bgrColor.getComponents(colCmp);
        gr.setColor(new Color(colCmp[0], colCmp[1], colCmp[2], graphParams.bgrTrans));
        if (graphParams.fillArea)
            gr.fillRect(ix, iy, w, h);
        gr.setStroke(new BasicStroke(graphParams.lineWidth));
        if (graphParams.drawFrame) {
            gr.setColor(graphParams.fgrColor);
            gr.drawRect(ix, iy, w, h);
        }
        gr.setColor(std);
    }
    
    public void drawColorLegend(J3DGraphics2D gr, int width, int height)
    {
        int h = 5;
        legendDisplayed = false;
        FontMetrics fm = gr.getFontMetrics();
        int of = fm.stringWidth("#####");
        int w = 0;
        for (ComponentDisplayParams mode : dynamicModes)
            if (mode.isDisplayed()) {
                h += currentGraphParams.fontHeight + 3;
                if (mode.unit.isEmpty() || mode.unit.equals("1"))
                    w= Math.max(w, fm.stringWidth("     " + mode.name));
                else
                    w= Math.max(w, fm.stringWidth("     " + mode.name + "[" + mode.unit + "]  "));
            }
        w += 50 - of;
        for (ComponentDisplayParams mode : staticModes)
            if (mode.isDisplayed()) {
                h += currentGraphParams.fontHeight + 3;
                if (mode.unit.isEmpty() || mode.unit.equals("1"))
                    w= Math.max(w, fm.stringWidth("     " + mode.name));
                else
                    w= Math.max(w, fm.stringWidth("     " + mode.name + "[" + mode.unit + "]  "));
            }
        
        legendX = width - w - of;
        int currentY = legendY = cornerY = height - h - 20;
        legendDisplayed = true;
        drawBackground(gr, legendX, currentY, w + of, h + 15);
        for (ComponentDisplayParams mode : dynamicModes)
            if (mode.isDisplayed()) {
                gr.setColor(mode.getColor());
                gr.setStroke(mode.getStroke());
                gr.drawLine(legendX+5,    currentY + currentGraphParams.fontHeight / 2, 
                            legendX + 45, currentY + currentGraphParams.fontHeight / 2);
                if (mode.unit.isEmpty() || mode.unit.equals("1"))
                    gr.drawString("     " + mode.name, legendX + 50 - of, currentY + currentGraphParams.fontHeight);
                else
                    gr.drawString("     " + mode.name + "[" + mode.unit + "] ", legendX + 50 - of, currentY + currentGraphParams.fontHeight);
                currentY += currentGraphParams.fontHeight + 3;
            }
        for (ComponentDisplayParams mode : staticModes)
            if (mode.isDisplayed()) {
                currentY += 2;
                gr.setColor(mode.getColor());
                if (mode.unit == null || mode.unit.isEmpty() || mode.unit.equals("1"))
                    gr.drawString(String.format("%4s %s", mode.getAlias(), mode.name), 
                                  legendX + 5, currentY + currentGraphParams.fontHeight);
                else
                    gr.drawString(String.format("%4s %s [%s]", mode.getAlias(), mode.name, mode.unit), 
                                  legendX + 5, currentY + currentGraphParams.fontHeight);
                currentY += currentGraphParams.fontHeight + 3;
            }
    }
    
    void prepareValRanges()
    {
        int nGraphs = graphWorlds.size();
        nDyn = dynamicModes.length;
        physMin = new float[nDyn];
        realMin = new float[nGraphs][nDyn];
        realVarMin = new float[nDyn];
        physMax = new float[nDyn];
        realMax = new float[nGraphs][nDyn];
        realVarMax = new float[nDyn];
        Arrays.fill(physMin, Float.MAX_VALUE);
        Arrays.fill(realVarMin, Float.MAX_VALUE);
        Arrays.fill(physMax, -Float.MAX_VALUE);
        Arrays.fill(realVarMax, -Float.MAX_VALUE);
        for (int i = 0; i < nGraphs; i++) {
            Arrays.fill(realMin[i], Float.MAX_VALUE);
            Arrays.fill(realMax[i], -Float.MAX_VALUE);
        }
        for (int iVar = 0; iVar < nDyn; iVar++) {
            ComponentDisplayParams mode = dynamicModes[iVar];
            physMin[iVar] = mode.physMin;
            physMax[iVar] = mode.physMax;
            for (int iGraph = 0; iGraph < nGraphs; iGraph++) {
                float[] vals = graphWorlds.get(iGraph).getDynamicValues()[iVar];
                for (int i = 0; i < vals.length; i++) {
                    float val = vals[i];
                    if (val < realMin[iGraph][iVar])
                        realMin[iGraph][iVar] = val;
                    if (val > realMax[iGraph][iVar])
                        realMax[iGraph][iVar] = val;
                }
                if (realMin[iGraph][iVar] < realVarMin[iVar])
                    realVarMin[iVar] = realMin[iGraph][iVar];
                if (realMax[iGraph][iVar] > realVarMax[iVar])
                    realVarMax[iVar] = realMax[iGraph][iVar];
            }
            float vMax = Math.max(Math.abs(realVarMax[iVar]), Math.abs(realVarMin[iVar]));
            mode.setExponent((int)(Math.floor(Math.log10(vMax))) - 1);
            mode.setRealMin(realVarMin[iVar]);
            mode.setRealMax(realVarMax[iVar]);
        }
        setValRanges();
    }
     
    private float graphVMin;
    private float graphVMax;
    /**
     * selection of data ranges choice (called at data initialization
     * and on changes of chosen graphs, and graphed variables and normalization type
     */
    public void setValRanges()
    {
        graphVMin =  Float.MAX_VALUE;
        graphVMax = -Float.MAX_VALUE;
        switch (graphParams.normalizationRange) {
        case PREFERRED:
            for (int i = 0; i <  nDyn; i++) {
                ComponentDisplayParams var = dynamicModes[i];
                if (var.isDisplayed()) {
                    if (physMax[i] + var.getShift() > graphVMax)
                        graphVMax = physMax[i] + var.getShift();
                    if (physMin[i]  + var.getShift()< graphVMin)
                        graphVMin = physMin[i] + var.getShift();
                }
            }
            for (TimeGraphWorld graphWorld : graphWorlds) {
                graphWorld.graphedValRange[0] = graphVMin;
                graphWorld.graphedValRange[1] = graphVMax;
            }
            break;
        case CURRENT:
            for (int i = 0; i <  nDyn; i++) {
                ComponentDisplayParams var = dynamicModes[i];
                if (var.isDisplayed()) {
                    if (realVarMax[i] + var.getShift() > graphVMax)
                        graphVMax = realVarMax[i] + var.getShift();
                    if (realVarMin[i] + var.getShift() < graphVMin)
                        graphVMin = realVarMin[i] + var.getShift();
                }
            }
            for (TimeGraphWorld graphWorld : graphWorlds) {
                graphWorld.graphedValRange[0] = graphVMin;
                graphWorld.graphedValRange[1] = graphVMax;
            }
            break;
        case POINT:
            for (int iGraph = 0; iGraph < graphWorlds.size(); iGraph++) {
                TimeGraphWorld graphWorld = graphWorlds.get(iGraph);
                graphVMin =  Float.MAX_VALUE;
                graphVMax = -Float.MAX_VALUE;
                for (int iVar = 0; iVar <  nDyn; iVar++) {
                    ComponentDisplayParams var = dynamicModes[iVar];
                    if (var.isDisplayed()) {
                        if (realMax[iGraph][iVar] + var.getShift() > graphVMax)
                            graphVMax = realMax[iGraph][iVar] + var.getShift();
                        if (realMin[iGraph][iVar] + var.getShift() < graphVMin)
                            graphVMin = realMin[iGraph][iVar] + var.getShift();
                    }
                }
                graphWorld.graphedValRange[0] = graphVMin;
                graphWorld.graphedValRange[1] = graphVMax;
            }
            break;
        }
        
    }
    
    void prepareGraphs(J3DGraphics2D gr, int width, int height)
    {
        int nDisplayedStaticVars = 0;
        for (ComponentDisplayParams st : staticModes) 
            if (st.isDisplayed())
                nDisplayedStaticVars += 1;
        int nDisplayedDynamicVars = 0;
        for (ComponentDisplayParams st : dynamicModes) 
            if (st.isDisplayed())
                nDisplayedDynamicVars += 1;
        currentGraphParams.updateParams(gr, graphParams.argRange, 
                                        width, height, graphParams.graphWidth, graphParams.graphHeight, 
                                        nDisplayedStaticVars, nDisplayedDynamicVars, graphParams.fontSize);
        gr.setFont(new Font(Font.MONOSPACED, Font.PLAIN, currentGraphParams.fontHeight));
        
        FontMetrics fm = gr.getFontMetrics();
        
        float tWidth = tMax - tMin;
        currentGraphParams.graphHMin = graphParams.argRange[0];
        currentGraphParams.graphHMax = graphParams.argRange[1];
        int xll = fm.stringWidth("##.###    ");
        currentGraphParams.hFormat = Range.formatString(currentGraphParams.graphHMin, currentGraphParams.graphHMax, 
                                                     currentGraphParams.graphWidth / xll, false);
        currentGraphParams.hLegendRange = new Range(currentGraphParams.graphWidth / xll , 
                                                 currentGraphParams.graphHMin, currentGraphParams.graphHMax, false);
        
        currentGraphParams.dh = currentGraphParams.graphWidth / (currentGraphParams.graphHMax - currentGraphParams.graphHMin);
        
    }
    
    public void setTitles(String[] titles)
    {
        for (int iGraph = 0; iGraph < graphWorlds.size(); iGraph++) 
            graphWorlds.get(iGraph).setTitle(titles[iGraph]);
    }

    private int cornerX, cornerY, cornerD;
    
    public boolean xClicked(int ix, int iy)
    {
        return cornerX < ix && ix < cornerX + cornerD &&
               cornerY < iy && iy < cornerY + cornerD;
    }
    
    public void windowResized(int width, int height)
    {
        currentGraphParams.windowWidth =  width;
        currentGraphParams.windowHeight = height;
        for (TimeGraphWorld graphWorld : graphWorlds) 
            graphWorld.resizingWindow();
    }
    
    public void refreshView()
    {
        if (getCurrentViewer() != null)
            getCurrentViewer().refresh();
    }
    
    @Override
    public void drawLocal2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        cornerD = (int)((3 * vGraphics.getFont().getSize()) / 2);
        cornerX = width - cornerD - 2;
        if (graphWorlds.isEmpty())
            return;
        prepareGraphs(vGraphics, width, height);
        drawColorLegend(vGraphics, width, height);
        for (TimeGraphWorld graphWorld : graphWorlds) 
            graphWorld.draw2D(vGraphics, ltw, width, height);
        TimeGraphWorld.drawOpSquare(vGraphics, TimeGraphWorld.DELETE, cornerX, cornerY, cornerD);
    }

}
