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

package org.visnow.vn.lib.utils.TimeGraphsUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.visnow.jscic.Field;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.*;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData.NormalizationRange;
import static org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData.NormalizationRange.*;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class MultigraphData 
{
    
    NormalizationRange normalizationRange = PREFERRED;
    Set<TimeGraphData> graphsData = new HashSet<>();
    final Parameters params;
    final GraphParams graphParams;
    float tMin, tMax;
    ComponentDisplayParams[] dynamicModes; 
    ComponentDisplayParams[] staticModes;
    private int nDyn;
    private float[]   physMin, physMax;
    private float[][] realMin, realMax;
    private float[]   realVarMin, realVarMax;
    
    public MultigraphData(Parameters params)
    {
        this.params = params;
        
        this.graphParams =  params.get(GRAPH_PARAMS);
        this.dynamicModes = params.get(DYNAMIC_DATA);
        this.staticModes =  params.get(STATIC_DATA);
        this.params.addParameterChangelistener((String parName) -> {
            switch (parName) {
            case DYNAMIC_DATA_STRING:
            case STATIC_DATA_STRING:
                graphsData.clear();
                this.dynamicModes = params.get(DYNAMIC_DATA);
                this.staticModes =  params.get(STATIC_DATA);
                break;
            }
        });
    }
    
    public void add(TimeGraphData graphData)
    {
        float[] crds = graphData.coords;
        for (TimeGraphData grD : graphsData) {
            float[] fs = grD.coords;
            boolean repeat = true;
            for (int i = 0; i < fs.length; i++)
                if (fs[i] != crds[i])
                    repeat = false;
            if (repeat)     // found graph with the same probe coordinates
                return;
        }
        tMin = graphData.getTMin();
        tMax = graphData.getTMax();
    }
    
    public void clear()
    {
        graphsData.clear();
    }
    
    public int getNGraphs()
    {
        return graphsData.size();
    }
    
    public float[] getCoords()
    {
        float[] crds = new float[3 * graphsData.size()];
        for (int i = 0; i < graphsData.size(); i++) 
            System.arraycopy(graphsData.get(i).coords, 0, crds, 3 * i, 3);
        return crds;
    }

    public void setTitles(String[] titles)
    {
        for (int iGraph = 0; iGraph < graphsData.size(); iGraph++) 
            graphsData.get(iGraph).setTitle(titles[iGraph]);
    }
    
    
    public void prepareValRanges(Field in)
    {
        int nGraphs = (int)in.getNNodes();
        int nDyn = dynamicModes.length;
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
                float[] vals = graphDatasets.get(iGraph).dynamicData[iVar];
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
        switch (normalizationRange) {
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
            break;
        case POINT:
            for (int iGraph = 0; iGraph < graphDatasets.size(); iGraph++) {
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
            }
            break;
        }
        
    }
}
