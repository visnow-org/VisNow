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

package org.visnow.vn.lib.utils.statistics;


import java.util.Arrays;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArray;


/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class HistogramsData
{
    protected Field inField = null;
    protected DataArray currentDataArray = null;
    protected CategoryDescription[] items = null;
    protected float time = 0;
    protected boolean zeroFirst = false;
    protected float[][] currentData = null;
    protected float[]   firstDataItem = null;
    
    protected float[] currentMaxByNodes = null;
    protected float[] currentMinByNodes = null;
    protected float[] timeMaxByNode = null;
    protected float[] timeMinByNode = null;
    protected float currentMin, currentMax;
    protected float globalMin,  globalMax;
    protected int nNodes;
    protected int nBoxes;

    public void setInField(Field inField)
    {
        this.inField = inField;
        nNodes = (int)inField.getNNodes();
        for (DataArray component : inField.getComponents()) 
            if (component.isCumulatedCategoryArray()){
                setComponent(component);
                return;
            }
    }

    public void setZeroFirst(boolean zeroFirst)
    {
        this.zeroFirst = zeroFirst;
        updateCurrentData();
    }

    public void setTime(float time)
    {
        this.time = time;
        updateCurrentData();
    }
    
    public void setComponentName(String name)
    {
        if (inField == null)
            return;
        currentDataArray = inField.getComponent(name);
        if (currentDataArray == null || !currentDataArray.isCumulatedCategoryArray())
            return;
        setComponent(currentDataArray);
    }
    
    private void setComponent(DataArray component)
    {
        if (inField == null)
            return;
        if (currentData == null || currentData.length != nNodes)
            currentData = new float[nNodes][];
        if (currentMaxByNodes == null || currentMaxByNodes.length != nNodes) {
            currentMaxByNodes = new float[nNodes];
            currentMinByNodes = new float[nNodes];
            timeMaxByNode =     new float[nNodes];
            timeMinByNode =     new float[nNodes];
        }
        currentDataArray = component.cloneShallow();
        if (currentDataArray == null || !currentDataArray.isCumulatedCategoryArray())
            return;
        time = 0;
        nBoxes = currentDataArray.getVectorLength();
        items =  currentDataArray.getItems();
        for (int i = 0; i < nNodes; i++) {
            timeMaxByNode[i] = -Float.MAX_VALUE;
            timeMinByNode[i] =  Float.MAX_VALUE;
        }
        TimeData tData = currentDataArray.getTimeData();
        for (LargeArray value : tData.getValues()) {
            for (int i = 0; i < nNodes; i++) {
                for (int j = 0; j < nBoxes; j++) {
                    float v = value.getFloat(nBoxes * i + j);
                    if (v > timeMaxByNode[i])
                        timeMaxByNode[i] = v;
                    if (v < timeMinByNode[i])
                        timeMinByNode[i] = v;
                }
            }
        }
        globalMin =  Float.MAX_VALUE;
        globalMax = -Float.MAX_VALUE;
        for (int i = 0; i < nNodes; i++) {
            if (timeMaxByNode[i] > globalMax)
                globalMax = timeMaxByNode[i];
            if (timeMinByNode[i] < globalMin)
                globalMin = timeMinByNode[i];
        }
        updateCurrentData();
    }
    
    private void updateCurrentData()
    {
        currentDataArray.setCurrentTime(time);
        Arrays.fill(currentMaxByNodes, -Float.MAX_VALUE);
        Arrays.fill(currentMinByNodes,  Float.MAX_VALUE);
        currentMax = -Float.MAX_VALUE;
        currentMin =  Float.MAX_VALUE;
        for (int i = 0; i < currentData.length; i++) {
            currentData[i] = currentDataArray.getPhysicalFloatElement(i);
            if (zeroFirst)
                currentData[i][0] = 0;
            for (int j = 0; j < currentData[i].length; j++) {
                if (currentData[i][j] < currentMinByNodes[i])
                    currentMinByNodes[i] = currentData[i][j];
                if (currentData[i][j] > currentMaxByNodes[i])
                    currentMaxByNodes[i] = currentData[i][j];
            }
            if (currentMinByNodes[i] < currentMin)
                currentMin = currentMinByNodes[i];
            if (currentMaxByNodes[i] > currentMax)
                currentMax = currentMaxByNodes[i];
        }
    }

    public CategoryDescription[] getItems()
    {
        return items;
    }

    public float getTime()
    {
        return time;
    }

    public float[][] getGlobalData()
    {
        return currentData;
    }

    public int getnBoxes()
    {
        return nBoxes;
    }

    public float[] getMaxByNodes()
    {
        return currentMaxByNodes;
    }

    public float[] getMinByNodes()
    {
        return currentMinByNodes;
    }

    public float getGlobalMin()
    {
        return currentMin;
    }

    public float getGlobalMax()
    {
        return currentMax;
    }

    public int getnNodes()
    {
        return nNodes;
    }
    
    
}
