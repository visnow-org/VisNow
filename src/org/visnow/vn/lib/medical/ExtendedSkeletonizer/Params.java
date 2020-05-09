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

package org.visnow.vn.lib.medical.ExtendedSkeletonizer;

import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.lib.basic.mappers.Skeletonizer.SkeletonizerParams;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class Params extends Parameters
{
    
    protected SkeletonizerParams skeletonizerParams;
    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<int[]>("range", ParameterType.dependent, null),
        new ParameterEgg<Float>("init diameter", ParameterType.independent, 10.f),
        new ParameterEgg<Integer>("resolution", ParameterType.dependent, 20),
        new ParameterEgg<Integer>("smoothing", ParameterType.dependent, 400),
        new ParameterEgg<Float>("diameter", ParameterType.independent, 10.f),
        new ParameterEgg<Boolean>("interpolate", ParameterType.dependent, false)
    };

    public Params()
    {
        super(eggs);
        setValue("range", new int[2]);
        skeletonizerParams = new SkeletonizerParams();

    }

    public int[] getRange()
    {
        return (int[]) getValue("range");
    }

    public void setRange(int[] range)
    {
        setValue("range", range);
        fireStateChanged();
    }

    public int getResolution()
    {
        return (Integer) getValue("resolution");
    }

    public void setResolution(int resolution)
    {
        setValue("resolution", resolution);
        fireStateChanged();
    }

    public int getSmoothing()
    {
        return (Integer) getValue("smoothing");
    }

    public void setSmoothing(int smoothing)
    {
        setValue("smoothing", smoothing);
        fireStateChanged();
    }

    public float getDiameter()
    {
        return (Float) getValue("diameter");
    }

    public void setDiameter(float diameter)
    {
        setValue("diameter", diameter);
        fireStateChanged();
    }
    
    public float getInitDiameter()
    {
        return (Float) getValue("init diameter");
    }

    public void setInitDiameter(float diameter)
    {
        setValue("init diameter", diameter);
        fireStateChanged();
    }

    public boolean isInterpolate()
    {
        return (Boolean) getValue("interpolate");
    }

    public void setInterpolate(boolean interpolate)
    {
        setValue("interpolate", interpolate);
        fireStateChanged();

    }

    public SkeletonizerParams getSkeletonizerParams()
    {
        return skeletonizerParams;
    }

}
