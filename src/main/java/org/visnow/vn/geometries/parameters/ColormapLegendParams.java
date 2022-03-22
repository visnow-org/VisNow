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

package org.visnow.vn.geometries.parameters;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class ColormapLegendParams extends LegendParams
{
    protected ComponentColorMap colorMap = null;
    protected int[] colorMapLookup;
    protected String thrComponent = "";
    protected float[] thrTable = null;
    
    /**
     * For a discrete set of values (for isolines and multi-isosurfaces allows for discrete data legend (lines instead of rectangle)
     * @return  Array of discrete data values (e.g. isolines thresholds)
     */
    public float[] getThrTable() {
        return thrTable;
    }

    /**
     * For a discrete set of values (for isolines and multi-isosurfaces allows for discrete data legend (lines instead of rectangle)
     * @return name of the discrete data array
     */
    public String getThrComponent() {
        return thrComponent;
    }
    
    
    /**
     * For a discrete set of values (for isolines and multi-isosurfaces allows for discrete data legend (lines instead of rectangle)
     * @param thrTable Array of discrete data values (e.g. isolines thresholds)
     */
    public void setThrData(String thrComponent, float[] thrTable)
    {
        this.thrComponent = thrComponent;
        this.thrTable = thrTable;
    }

    public ColormapLegendParams()
    {

    }

    public float getColormapLow()
    {
        if (colorMap == null)
            return 0;
        return colorMap.getComponentRange().getPhysicalLow();
    }

    public float getColormapUp()
    {
        if (colorMap == null)
            return 1;
        return colorMap.getComponentRange().getUp();
    }

    public ComponentColorMap getColormap()
    {
        return colorMap;
    }

    public void setColorMap(ComponentColorMap colorMap)
    {
        this.colorMap = colorMap;
    }

    public String getName()
    {
        if (colorMap.getComponentRange().getComponentSchema() == null)
            return "";
        return colorMap.getComponentRange().getComponentSchema().getName();
    }

    public String getUnit()
    {
        if (colorMap.getComponentRange().getComponentSchema() == null)
            return "";
        return colorMap.getComponentRange().getComponentSchema().getUnit();
    }

    public int[] getColorMapLookup()
    {
        return colorMap.getARGBColorTable();
    }

    public void setColorMapLookup(int[] colorMapLookup)
    {
        this.colorMapLookup = colorMapLookup;
    }
}
