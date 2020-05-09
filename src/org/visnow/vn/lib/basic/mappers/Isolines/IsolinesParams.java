//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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

package org.visnow.vn.lib.basic.mappers.Isolines;

import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class IsolinesParams extends Parameters
{

    protected static final String COMPONENT = "component";
    protected static final String THRESHOLDS = "thresholds";
    protected static final String CELL_SETS = "activeCellSets";
    protected static final String BOUNDARY_ISOLINES = "boundaryIsolines";
    protected static final String QUALITY = "estimate quality";

    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>(COMPONENT, ParameterType.dependent, 0),
        new ParameterEgg<float[]>(THRESHOLDS, ParameterType.dependent, null),
        new ParameterEgg<boolean[]>(CELL_SETS, ParameterType.dependent, null),
        new ParameterEgg<Boolean>(BOUNDARY_ISOLINES, ParameterType.dependent, false),
        new ParameterEgg<Boolean>(QUALITY, ParameterType.dependent, false),};

    public IsolinesParams()
    {
        super(eggs);
        setValue(THRESHOLDS, new float[]{127});
        setValue(CELL_SETS, new boolean[]{true});
        setValue(QUALITY, false);
    }

    public int getComponent()
    {
        return (Integer) getValue(COMPONENT);
    }

    public void setComponent(int component)
    {
        setValue(COMPONENT, component);
        fireStateChanged();
    }

    public float[] getThresholds()
    {
        return (float[]) getValue(THRESHOLDS);
    }

    public void setThresholds(float[] thresholds)
    {
        setValue(THRESHOLDS, thresholds);
        fireStateChanged();
    }

    public boolean isActiveCellSet(int i)
    {
        boolean[] aCS = (boolean[]) getValue(CELL_SETS);
        if (i < 0 || aCS == null || i >= aCS.length)
            return false;
        return aCS[i];
    }

    public boolean[] getActiveCellSets()
    {
        return (boolean[]) getValue(CELL_SETS);
    }

    public void setActiveCellSets(boolean[] aCS)
    {
        setValue(CELL_SETS, aCS);
        fireStateChanged();
    }

    public boolean drawOnBoundary()
    {
        return (Boolean) getValue(BOUNDARY_ISOLINES);
    }
    
    public void setDrawOnBoundary(boolean bDraw)
    {
        setValue(BOUNDARY_ISOLINES, bDraw);
        fireStateChanged();
    }
    
    public boolean isEstimateQuality()
    {
        return ((Boolean) getValue(QUALITY));
    }
    
    public void setEstimateQuality(boolean quality)
    {
        setValue(QUALITY, quality);
        fireStateChanged();
    }
}
