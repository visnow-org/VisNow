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

package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.Arrays;
import org.jogamp.java3d.*;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.DYNAMIC_DATA;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.DYNAMIC_DATA_STRING;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.GRAPH_PARAMS;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.STATIC_DATA;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.STATIC_DATA_STRING;
import org.visnow.vn.lib.utils.Range;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class MultigraphObject extends DataMappedGeometryObject
{
    public static class CurrentGraphParams
    {
        int fontHeight = 10;
        int graphWidth =  100;
        int graphHeight = 100;
        int areaWidth =  115;
        int areaHeight = 125;   
        float graphHMin, graphHMax, dh;
        Range hLegendRange;
        String hFormat; 
        
    }

    final Parameters params;
    final GraphParams graphParams;
    float tMin, tMax;
    final ArrayList<TimeGraphWorld> graphWorlds = new ArrayList<>();
    ComponentDisplayParams[] dynamicModes;
    ComponentDisplayParams[] staticModes;
    final CurrentGraphParams currentGrParams = new CurrentGraphParams();
    private int nDyn;
    private float[] physMin, physMax;
    private float[][] realMin, realMax;
    private float[] realVarMin, realVarMax;
    
    public MultigraphObject(Parameters params)
    {
        name = "text glyphs";
        this.params = params;
        this.graphParams =  params.get(GRAPH_PARAMS);
        this.dynamicModes = params.get(DYNAMIC_DATA);
        this.staticModes =  params.get(STATIC_DATA);
        this.params.addParameterChangelistener((String name) -> {
            switch (name) {
            case DYNAMIC_DATA_STRING:
            case STATIC_DATA_STRING:
                graphWorlds.clear();
                this.dynamicModes = params.get(DYNAMIC_DATA);
                this.staticModes =  params.get(STATIC_DATA);
                break;
            }
        });
    }
    
    public void add(String[] text, TimeGraphData graphData)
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
    
    public void selectAndRemove(int ix, int iy)
    {
        for (int i = 0; i < graphWorlds.size(); i++)
            if (graphWorlds.get(i).buttonClicked(ix, iy)) {
                graphWorlds.remove(i);
                prepareValRanges();
                return;
            }
    }
    
    public TimeGraphWorld selectPressed(int ix, int iy)
    {
        for (int i = 0; i < graphWorlds.size(); i++) 
            if (graphWorlds.get(i).pressed(ix, iy)) {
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
        Color bgrColor = graphParams.autoBgrColor ? graphParams.windowBgr : graphParams.userBgr;
        bgrColor.getComponents(colCmp);
        gr.setColor(new Color(colCmp[0], colCmp[1], colCmp[2], graphParams.bgrTrans));
        gr.fillRect(ix, iy, w, h);
        if (graphParams.drawFrame) {
            gr.setColor(graphParams.fgrColor);
            gr.drawRect(ix, iy, w, h);
        }
        gr.setColor(std);
    }
    
    public void drawColorLegend(J3DGraphics2D gr, int width, int height)
    {
        int h = 5;
        FontMetrics fm = gr.getFontMetrics();
        int of = fm.stringWidth("##");
        int w = 0;
        for (ComponentDisplayParams mode : dynamicModes)
            if (mode.isDisplayed()) {
                h += currentGrParams.fontHeight + 3;
                if (fm.stringWidth(mode.name) > w) 
                    w = fm.stringWidth(mode.name);
            }
        for (ComponentDisplayParams mode : staticModes){
                h += currentGrParams.fontHeight + 3;
                if (fm.stringWidth(mode.name) > w) 
                    w = fm.stringWidth(mode.name);
            }
        int ix = width - w - 5 * of - 10;
        int iy = cornerY = height - h - 20;
        drawBackground(gr, ix - 5, iy -5, w + 5 * of + 10, h + 15);
        for (ComponentDisplayParams mode : dynamicModes)
            if (mode.isDisplayed()) {
                gr.setColor(mode.getColor());
                gr.drawString("     " + mode.name, ix, iy + currentGrParams.fontHeight);
                iy += currentGrParams.fontHeight + 3;
            }
        for (ComponentDisplayParams mode : staticModes)
            if (mode.isDisplayed()) {
                iy += 2;
                gr.setColor(mode.getColor());
                gr.drawString(String.format("%4s %s", mode.getAlias(), mode.name), ix + 5, iy + currentGrParams.fontHeight);
                iy += currentGrParams.fontHeight + 3;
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
    
    /**
     * selection of data ranges choice (called at data initialization
     * and on changes of chosen graphs, and graphed variables and normalization type
     */
    public void setValRanges()
    {
        float graphVMin;
        float graphVMax;
        switch (graphParams.normalizationRange) {
        case PREFERRED:
            graphVMin =  Float.MAX_VALUE;
            graphVMax = -Float.MAX_VALUE;
            for (int i = 0; i <  nDyn; i++) {
                ComponentDisplayParams var = dynamicModes[i];
                if (var.isDisplayed()) {
                    if (physMax[i] > graphVMax)
                        graphVMax = physMax[i];
                    if (physMin[i] < graphVMin)
                        graphVMin = physMin[i];
                }
            }
            for (TimeGraphWorld graphWorld : graphWorlds) {
                graphWorld.graphedValRange[0] = graphVMin;
                graphWorld.graphedValRange[1] = graphVMax;
            }
            break;
        case CURRENT:
            graphVMin =  Float.MAX_VALUE;
            graphVMax = -Float.MAX_VALUE;
            for (int i = 0; i <  nDyn; i++) {
                ComponentDisplayParams var = dynamicModes[i];
                if (var.isDisplayed()) {
                    if (realVarMax[i] > graphVMax)
                        graphVMax = realVarMax[i];
                    if (realVarMin[i] < graphVMin)
                        graphVMin = realVarMin[i];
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
                        if (realMax[iGraph][iVar] > graphVMax)
                            graphVMax = realMax[iGraph][iVar];
                        if (realMin[iGraph][iVar] < graphVMin)
                            graphVMin = realMin[iGraph][iVar];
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
        int nVals = 0;
        for (ComponentDisplayParams st : staticModes) 
            if (st.isDisplayed())
                nVals += 1;
        
        currentGrParams.fontHeight = (int)(graphParams.fontSize * height);
        gr.setFont(new Font(Font.MONOSPACED, Font.PLAIN, currentGrParams.fontHeight));
        
        currentGrParams.graphWidth = (int)(graphParams.graphWidth * width);
        currentGrParams.graphHeight = (int)(graphParams.graphHeight * width);
        currentGrParams.areaWidth = currentGrParams.graphWidth + 3 * currentGrParams.fontHeight;
        currentGrParams.areaHeight = (nVals + 3) * (currentGrParams.fontHeight + 3);
        if (dynamicModes.length > 0) 
            currentGrParams.areaHeight += currentGrParams.graphHeight;
        
        FontMetrics fm = gr.getFontMetrics();
        
        float tWidth = tMax - tMin;
        currentGrParams.graphHMin = tMin + graphParams.argRange[0] * tWidth;
        currentGrParams.graphHMax = tMin + graphParams.argRange[1] * tWidth;
        int xll = fm.stringWidth("##.###    ");
        currentGrParams.hFormat = Range.formatString(currentGrParams.graphHMin, currentGrParams.graphHMax, 
                                                     currentGrParams.graphWidth / xll, false);
        currentGrParams.hLegendRange = new Range(currentGrParams.graphWidth / xll , 
                                                 currentGrParams.graphHMin, currentGrParams.graphHMax, false);
        currentGrParams.dh = currentGrParams.graphWidth / (currentGrParams.graphHMax - currentGrParams.graphHMin);
        
    }

    private int cornerX, cornerY, cornerD;
    
    public boolean xClicked(int ix, int iy)
    {
        return cornerX < ix && ix < cornerX + cornerD &&
               cornerY < iy && iy < cornerY + cornerD;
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
