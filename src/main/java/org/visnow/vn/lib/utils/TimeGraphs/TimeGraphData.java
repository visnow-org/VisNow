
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


package org.visnow.vn.lib.utils.TimeGraphs;

import java.util.ArrayList;
import java.util.Arrays;
import org.visnow.jscic.Field;
import org.visnow.jscic.dataarrays.DataArray;

/**
 *
 * @author know
 */
public class TimeGraphData
{
    public final FieldDisplayParams fieldDisplayParams;
    public final int nSteps;
    public final float[] timeSteps;
    public final float[] coords;
    public final float[][] dynamicData;
    public final float[][] staticData;

    public TimeGraphData(FieldDisplayParams fieldDisplayParams, Field in, int node)
    {
        this.fieldDisplayParams = fieldDisplayParams;
        timeSteps = in.getTimesteps();
        nSteps = timeSteps.length;
        this.coords = Arrays.copyOfRange(in.getCurrentCoords().getData(), 3 * node, 3 * (node + 1));
        dynamicData =  new float[fieldDisplayParams.dynamicParams.length][nSteps];
        staticData = new float[fieldDisplayParams.staticParams.length][];
        for (int iDyn = 0; iDyn < dynamicData.length; iDyn++) {
            DataArray cmp = in.getComponent(fieldDisplayParams.dynamicParams[iDyn].name);
            float[] coeffs = fieldDisplayParams.dynamicParams[iDyn].coeffs;
            int vLen = cmp.getVectorLength();
            for (int i = 0; i < timeSteps.length; i++) {
                float[] vals = Arrays.copyOfRange(cmp.getRawArray(timeSteps[i]).getFloatData(), vLen * node, vLen * (node + 1));
                if (vLen == 1) 
                    dynamicData[iDyn][i] = vals[0];
                else {
                    float val = 0;
                    for (int j = 0; j < vLen; j++)
                       val +=  vals[j] * vals[j];
                    dynamicData[iDyn][i] = (float)Math.sqrt(val);
                }
                dynamicData[iDyn][i] = coeffs[0] * dynamicData[iDyn][i] + coeffs[1];
            }
        }
         
        for (int iStat = 0; iStat < staticData.length; iStat++) {
            DataArray cmp = in.getComponent(fieldDisplayParams.staticParams[iStat].name);
            staticData[iStat] = cmp.getPhysicalFloatElement(node);
        }   
    }

    public final String[] toStrings()
    {
        String[] strings = new String[staticData.length + 1];
        strings[0] = String.format("at (%9.3f %9.3f %9.3f)", coords[0], coords[1], coords[2]);
        for (int iStat = 0, l = 1; iStat < staticData.length; iStat++) {
             String name = fieldDisplayParams.staticParams[iStat].name;
             StringBuilder bld = new StringBuilder(String.format("%4s ", name.substring(0, Math.min(4, name.length()))));
             bld.append("[");
             for (int j = 0; j < staticData[iStat].length; j++) 
                 bld.append(String.format("%8.4f ", staticData[iStat][j]));
             bld.append("]");
             strings[l] = bld.toString();
             l += 1;
        }
        return strings;
    }
    
    public float getTMin()
    {
        return timeSteps[0];
    }
    
    public float getTMax()
    {
        return timeSteps[nSteps - 1];
    }
    
    public static ArrayList<TimeGraphData> create(FieldDisplayParams schema, Field in)
    {
        if (in.isLarge())
            return null;
        ArrayList<TimeGraphData> out = new ArrayList<>();
        for (int i = 0; i < in.getNNodes(); i++) 
            out.add(new TimeGraphData(schema, in, i));
        return out;
    }
}
