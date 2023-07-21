
//<editor-fold defaultstate="collapsed" desc=" license ">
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
//</editor-fold>


package org.visnow.vn.lib.utils.TimeGraphsUtils;

import java.util.Arrays;
import org.visnow.jscic.Field;
import org.visnow.jscic.dataarrays.ComplexDataArray;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.lib.basic.mappers.TimeGraphs.TimeGraphsShared.*;
/**
 *
 * @author know
 */
public class TimeGraphData
{
    public enum NormalizationMode {POINT, CURRENT, PREFERRED};
    
    MultigraphData   parentData;
    
    Parameters params;
    
    final FieldDisplayParams fieldDisplayParams;
    
    int index = -1;
    final float[] coords;
    
    final int     nSteps;
    final float[] timeSteps;
    final int[]   timeStartEnd;
    
    final float[][] dynamicData;
    final float[][] processedData;
    
    float[][] preferredComponentExtents;
    float[][] currentPreferredComponentExtents;
    float[][] currentExtents;
    
    final String[] staticData;
    
    String title = "";
    
    final float[] localValExtents =    {0, 1};
    

    public TimeGraphData(Parameters params, MultigraphData parentData, Field in, int node)
    {
        index = node;
        this.params = params;
        fieldDisplayParams = params.get(FIELD_DISPLAY_PARAMS);
        this.parentData = parentData;
        timeSteps = in.getTimesteps();
        nSteps = timeSteps.length;
        timeStartEnd = new int[] {0, nSteps};
        this.coords = Arrays.copyOfRange(in.getCurrentCoords().getData(), 3 * node, 3 * (node + 1));
        if (in.getTrueNSpace() == 2)
            title = String.format(" at (%7.3f %7.3f)", coords[0], coords[1]);
        else
            title = String.format(" at (%7.3f %7.3f %7.3f)", coords[0], coords[1], coords[2]);
        
        dynamicData =                      new float[fieldDisplayParams.dynamicParams.length][nSteps];
        processedData =                    new float[fieldDisplayParams.dynamicParams.length][nSteps];
        preferredComponentExtents =        new float[dynamicData.length][2];
        currentPreferredComponentExtents = new float[dynamicData.length][2];
        currentExtents =                   new float[dynamicData.length][2];
        
        staticData = new String[fieldDisplayParams.staticParams.length];
        
        DataArray effCmp, cmp;
        for (int iDyn = 0; iDyn < dynamicData.length; iDyn++) {
            effCmp = cmp = in.getComponent(fieldDisplayParams.dynamicParams[iDyn].cmpName);
            if (cmp.isCumulatedCategoryArray()) {
                for (int i = 0; i < cmp.getNCategories(); i++)
                    if ((cmp.getName() + ":" + cmp.getItems()[i].name).equals(fieldDisplayParams.dynamicParams[iDyn].name)) {
                        effCmp = cmp.getSubcomponent(i);
                        break;
                    }
            }
            currentPreferredComponentExtents[iDyn][0] = preferredComponentExtents[iDyn][0] = (float)cmp.getPreferredPhysMinValue();
            currentPreferredComponentExtents[iDyn][1] = preferredComponentExtents[iDyn][1] = (float)cmp.getPreferredPhysMaxValue();
            float[] coeffs = fieldDisplayParams.dynamicParams[iDyn].coeffs;
            int vLen = effCmp.getVectorLength();
            for (int i = 0; i < timeSteps.length; i++) {
                float[] vals = Arrays.copyOfRange(effCmp.getRawArray(timeSteps[i]).getFloatData(), vLen * node, vLen * (node + 1));
                if (vLen == 1) 
                    dynamicData[iDyn][i] = vals[0];
                else {
                    float val = 0;
                    for (int j = 0; j < vLen; j++)
                       val +=  vals[j] * vals[j];
                    dynamicData[iDyn][i] = (float)Math.sqrt(val);
                }
                processedData[iDyn][i] = dynamicData[iDyn][i] = coeffs[0] * dynamicData[iDyn][i] + coeffs[1];
            }
        }
         
        for (int iStat = 0; iStat < staticData.length; iStat++) {
            effCmp = cmp = in.getComponent(fieldDisplayParams.staticParams[iStat].cmpName);
            if (cmp.isCumulatedCategoryArray()) {
                for (int i = 0; i < cmp.getNCategories(); i++)
                    if ((cmp.getName() + ":" + cmp.getItems()[i].name).equals(fieldDisplayParams.staticParams[iStat].name)) {
                        effCmp = cmp.getSubcomponent(i);
                        break;
                    }
            }
            int l = effCmp.getVectorLength();
            switch (effCmp.getType()) {
            case FIELD_DATA_BYTE:
            case FIELD_DATA_SHORT:
            case FIELD_DATA_INT:
            case FIELD_DATA_LONG:
                long[] val = effCmp.getLongElement(node);
                if (l == 1)
                    staticData[iStat] = String.format("%6d ", val[0]);
                else {
                    StringBuilder b = new StringBuilder("[");
                    for (int i = 0; i < val.length; i++) 
                        b.append(String.format("%d ", val[i]));
                    staticData[iStat] = b.toString() + "]";
                }
                break;
            case FIELD_DATA_FLOAT:
            case FIELD_DATA_DOUBLE:
                double[] dval = effCmp.getDoubleElement(node);
                if (l == 1)
                    staticData[iStat] = String.format("%9.4f ", dval[0]);
                else {
                    StringBuilder b = new StringBuilder("[");
                    for (int i = 0; i < dval.length; i++) 
                        b.append(String.format("%6.2f ", dval[i]));
                    staticData[iStat] = b.toString() + "]";
                }
                break;
            case FIELD_DATA_COMPLEX:
                double[][] cVal = ((ComplexDataArray)effCmp).getComplexDoubleElement(node);
                if (l == 1)
                    staticData[iStat] = String.format("%6.2f + %6.2fi ", cVal[0][0], cVal[0][1]);
                else {
                    StringBuilder b = new StringBuilder("[");
                    for (double[] cVal1 : cVal)
                        b.append(String.format("%6.2f + %6.2fi ", cVal1[0], cVal1[1]));
                    staticData[iStat] = b.toString() + "]";
                }
                break;
            default:
                staticData[iStat] = effCmp.getRawArray().get(node).toString();
            }
        }   
        shiftData();
    }

    
    public final void shiftData()
    {
        for (int i = 0; i < dynamicData.length; i++) {
            float shift = fieldDisplayParams.dynamicParams[i].getShift();
            if (shift != 0) {
                for (int j = 0; j < dynamicData[i].length; j++) 
                    processedData[i][j] = dynamicData[i][j] - shift;
                currentPreferredComponentExtents[i][0] = preferredComponentExtents[i][0]  - shift;
                currentPreferredComponentExtents[i][1] = preferredComponentExtents[i][1]  - shift;
            }
        }
        updateExtents();
    }
    
    void normalizeComponent(int cmp)
    {
        double exp = Math.log10(Math.max(Math.abs(currentExtents[cmp][0]), 
                                         Math.abs(currentExtents[cmp][1])));
        int iexp = (int)(exp + 1000) - 1000;
        float normCoeff = (float)(Math.pow(10., iexp - 1));
        for (int j = 0; j < dynamicData[cmp].length; j++) 
           processedData[cmp][j] /= normCoeff; 
        float shift = fieldDisplayParams.dynamicParams[cmp].getShift();
        currentPreferredComponentExtents[cmp][0] = (preferredComponentExtents[cmp][0]  - shift) / normCoeff;
        currentPreferredComponentExtents[cmp][1] = (preferredComponentExtents[cmp][1]  - shift) / normCoeff;
        currentExtents[cmp][0] /= normCoeff; 
        currentExtents[cmp][1] /= normCoeff; 
    }
    
    void updateExtents()
    {
        timeStartEnd[0] = 0;
        timeStartEnd[1] = timeSteps.length;
        for (int j = 0; j < timeSteps.length; j++) 
            if (timeSteps[j] >= parentData.timeExtent[0]){
                timeStartEnd[0] = j;
                break;
            }
        for (int j = 0; j < timeSteps.length; j++) 
            if (timeSteps[j] > parentData.timeExtent[1]){
                timeStartEnd[1] = j;
                break;
            }
        localValExtents[0] =  Float.MAX_VALUE;
        localValExtents[1] = -Float.MAX_VALUE;
        for (int cmp = 0; cmp < dynamicData.length; cmp++) {
            currentExtents[cmp][0] =  Float.MAX_VALUE;
            currentExtents[cmp][1] = -Float.MAX_VALUE;
            for (int j = timeStartEnd[0]; j < timeStartEnd[1]; j++) {
                float val = processedData[cmp][j];
                currentExtents[cmp][0] = Math.min(val, currentExtents[cmp][0]);
                currentExtents[cmp][1] = Math.max(val, currentExtents[cmp][1]);
            }
            if (params.get(COMMON_RANGE))
                normalizeComponent(cmp);
            boolean active = fieldDisplayParams.dynamicParams[cmp].isDisplayed();
            if (active) {
                localValExtents[0] = Math.min(localValExtents[0], currentExtents[cmp][0]);
                localValExtents[1] = Math.max(localValExtents[1], currentExtents[cmp][1]);
            }
        }
    }

    public float getTMin()
    {
        return timeSteps[0];
    }
    
    public float getTMax()
    {
        return timeSteps[nSteps - 1];
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public float[] getLocalValExtents()
    {
        return localValExtents;
    }
    
    public int getNDynamicData()
    {
        return fieldDisplayParams.getNDynamicData();
    }

    public float[] getValMinMax()
    {
        switch (params.get(NORMALIZATION)) {
            case PREFERRED:
                return parentData.preferredExtent;
            case CURRENT:
                return parentData.globalValExtent;
            default:
                return localValExtents;
        }
    }

}
