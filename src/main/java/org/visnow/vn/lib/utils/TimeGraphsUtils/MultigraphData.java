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

import org.visnow.vn.lib.utils.WindowedGraphsUtils.ComponentDisplayParams;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.visnow.jscic.Field;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.*;
import org.visnow.vn.lib.utils.events.MessagedChangeEvent;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class MultigraphData 
{
    final MultiWindows parentObject;
    Field in;
    final Set<TimeGraphData> graphsData = new HashSet<>();
    final Parameters params;
    final FieldDisplayParams fieldDisplayParams;
    final ComponentDisplayParams[] dynamicModes; 
    final ComponentDisplayParams[] staticModes;
    public int nSteps;
    public float[]  timeSteps;
    public float[]  timeExtent = new float[2];
    private float[] physMin,    physMax;
    private float[] realVarMin, realVarMax;
    public float[] preferredExtent = new float[2];
    public float[] globalValExtent = new float[2];
    
    
    public MultigraphData(Parameters params, MultiWindows parentObject)
    {
        this.parentObject = parentObject;
        this.params = params;
        fieldDisplayParams = params.get(FIELD_DISPLAY_PARAMS);
        dynamicModes = fieldDisplayParams.dynamicParams;
        staticModes =  fieldDisplayParams.staticParams;
        params.addParameterChangelistener((String parName) -> {
            switch (parName) {
            case TIME_RANGE_STRING:
                this.timeExtent = params.get(TIME_RANGE);
                prepareValRanges(in);
                break;
            case NORMALIZATION_STRING:
                prepareValRanges(in);
                break;
            case COMMON_RANGE_STRING:
                prepareValRanges(in);
                break;
            }
        });
        fieldDisplayParams.addChangeListener(evt -> 
            {
                if (evt instanceof MessagedChangeEvent) {
                    if (((MessagedChangeEvent)evt).getMessage().equals("status"))
                        prepareValRanges(in);
                    else
                        parentObject.refreshView();
                }
            });
    }

    public void setInField(Field in)
    {
        this.in = in;
        timeSteps = in.getTimesteps();
        nSteps = timeSteps.length;
        timeExtent[0] = in.getStartTime();
        timeExtent[1] = in.getEndTime();
        prepareValRanges(in);
    }
    
    public void add(TimeGraphData graphData, boolean silent)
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
        graphsData.add(graphData);
        if (!silent)
            prepareValRanges(in);
    }
    
    public void clear()
    {
        graphsData.clear();
    }
    
    public int getNGraphs()
    {
        return graphsData.size();
    }
    
    public void prepareValRanges(Field in)
    {
        int nDyn = dynamicModes.length;
        physMin = new float[nDyn];
        realVarMin = new float[nDyn];
        physMax = new float[nDyn];
        realVarMax = new float[nDyn];
        Arrays.fill(physMin, Float.MAX_VALUE);
        Arrays.fill(realVarMin, Float.MAX_VALUE);
        Arrays.fill(physMax, -Float.MAX_VALUE);
        Arrays.fill(realVarMax, -Float.MAX_VALUE);
        for (int iVar = 0; iVar < nDyn; iVar++) {
            ComponentDisplayParams mode = dynamicModes[iVar];
            physMin[iVar] = mode.physMin;
            physMax[iVar] = mode.physMax;
        }
        for (TimeGraphData timeGraphData : graphsData) {
            if (params.get(COMMON_RANGE))
                for (int iVar = 0; iVar < nDyn; iVar++)
                    timeGraphData.normalizeComponent(iVar);
            timeGraphData.updateExtents();
            for (int iVar = 0; iVar < nDyn; iVar++) {
                realVarMin[iVar] = Math.min(realVarMin[iVar], timeGraphData.currentExtents[iVar][0]);
                realVarMax[iVar] = Math.max(realVarMax[iVar], timeGraphData.currentExtents[iVar][1]);
            }
        }
        setValRanges();
    }
     
    /**
     * selection of data ranges choice (called at data initialization
     * and on changes of chosen graphs, and graphed variables and normalization type
     */
    public void setValRanges()
    {
       for (TimeGraphData timeGraphData : graphsData) 
           timeGraphData.shiftData();
        
        preferredExtent[0] = globalValExtent[0] =  Float.MAX_VALUE;
        preferredExtent[1] = globalValExtent[1] = -Float.MAX_VALUE;
        for (int i = 0; i <  dynamicModes.length; i++) {
            ComponentDisplayParams var = dynamicModes[i];
            if (var.isDisplayed()) {
                preferredExtent[0] = Math.min(preferredExtent[0], physMin[i] + var.getShift());
                preferredExtent[1] = Math.max(preferredExtent[1], physMax[i] + var.getShift());
                globalValExtent[0] = Math.min(globalValExtent[0], realVarMin[i]);
                globalValExtent[1] = Math.max(globalValExtent[1], realVarMax[i]);
            }
        }
        parentObject.refreshView();
    }
}
