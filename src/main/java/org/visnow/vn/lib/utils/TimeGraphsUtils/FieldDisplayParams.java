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

package org.visnow.vn.lib.utils.TimeGraphsUtils;

import java.awt.Color;
import java.util.Arrays;
import org.visnow.jscic.Field;
import static org.visnow.jscic.cells.CellType.POINT;
import org.visnow.jscic.dataarrays.DataArray;
import static org.visnow.vn.lib.utils.TimeGraphs.GraphParams.NormalizationRange.CURRENT;

/**
 *
 * @author know
 */
public class FieldDisplayParams
{
    protected static Color[] lightColors = new Color[]{
        new Color(1.f, .7f, .5f), new Color(1.f, 1.f, .5f), new Color(.5f, 1.f, .5f),
        new Color(.5f, 1.f, 1.f), new Color(.7f, .7f, 1.f), new Color(1.f, .5f, 1.f),
        new Color(.8f, .8f, .8f)};
    
    protected static Color[] darkColors = new Color[]{
        new Color(.5f, 0, 0), new Color(.4f, .4f, 0), new Color(0, .5f, 0),
        new Color(0, .5f, .5f), new Color(0f, 0f, .7f), new Color(.5f, 0, .5f),
        new Color(.2f, .2f, .2f)};
    
    protected Color[] defaultColors = lightColors;
    
    public final ComponentDisplayParams[] dynamicParams;
    public final ComponentDisplayParams[] staticParams;
    
    public boolean commonRange = false;
    
    public float[] physMin, physMax;
    public float[] realVarMin, realVarMax;
    public float[] timeExtent = new float[2];
    
    public FieldDisplayParams(Field in)
    {
        timeExtent[0] = in.getStartTime();
        timeExtent[1] = in.getEndTime();
        
        int ns = 0, nd = 0;
        for (DataArray cmp : in.getComponents()) {
            if (cmp.isNumeric() && cmp.isTimeDependant())
                nd += cmp.isCumulatedCategoryArray() ? cmp.getVectorLength() : 1;
            if (!cmp.isTimeDependant())
                ns += cmp.isCumulatedCategoryArray() ? cmp.getVectorLength() : 1;
        }
        dynamicParams = new ComponentDisplayParams[nd];
        staticParams =  new ComponentDisplayParams[ns];
        
        nd = ns = 0;
        for (DataArray cmp : in.getComponents()) {
            if (cmp.isNumeric() && cmp.isTimeDependant()) {
                if (cmp.isCumulatedCategoryArray()) {
                    for (int i = 0; i < cmp.getVectorLength(); i++) {
                        DataArray catCmp = cmp.getSubcomponent(i);
                        dynamicParams[nd] = new ComponentDisplayParams(catCmp, cmp.getName(), cmp.getItems()[i].name);
                        dynamicParams[nd].setColor(cmp.getItems()[i].color);
                        dynamicParams[nd].setStroke((nd / defaultColors.length) % ComponentDisplayParams.STROKES.length);
                        nd += 1;
                    }
                }
                else {
                    dynamicParams[nd] = new ComponentDisplayParams(cmp);
                    dynamicParams[nd].setColor(defaultColors[nd % defaultColors.length]);
                    dynamicParams[nd].setStroke((nd / defaultColors.length) % ComponentDisplayParams.STROKES.length);
                    nd += 1;
                }
            }
            if (!cmp.isTimeDependant()) {
                if (cmp.isCumulatedCategoryArray()) {
                    for (int i = 0; i < cmp.getVectorLength(); i++) {
                        DataArray catCmp = cmp.getSubcomponent(i);
                        staticParams[ns] = new ComponentDisplayParams(catCmp, cmp.getName(), cmp.getItems()[i].name);
                        staticParams[ns].setColor(cmp.getItems()[i].color);
                        ns += 1;
                    }
                }
                else {
                    staticParams[ns] = new ComponentDisplayParams(cmp);
                    staticParams[ns].setColor(defaultColors[ns % defaultColors.length]);
                    ns += 1;
                }
            }
        }
        prepareValRanges(in);
        updateColors(true);
    }
    
    void prepareValRanges(Field in)
    {
        int nGraphs = (int)in.getNNodes();
        int nDyn = dynamicParams.length;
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
            ComponentDisplayParams mode = dynamicParams[iVar];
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
    public final void updateColors(boolean darkBgr)
    {
        defaultColors = darkBgr ? lightColors : darkColors;
        int nd = 0;
        for (ComponentDisplayParams par : dynamicParams) 
            par.setColor(defaultColors[nd++ % defaultColors.length]);
        for (ComponentDisplayParams par : staticParams) 
            par.setColor(defaultColors[nd++ % defaultColors.length]);
    }
    
}
