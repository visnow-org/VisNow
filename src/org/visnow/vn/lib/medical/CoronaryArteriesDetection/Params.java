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

package org.visnow.vn.lib.medical.CoronaryArteriesDetection;

import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;

/**
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Params extends Parameters
{

    private static final String VMIN = "vmin";
    private static final String VMAX = "vmax";
    private static final String RADIUS = "radius";
    private static final String COMPONENT = "component";
    private static final String OUTPUT_MASK = "output mask";

    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>(COMPONENT, ParameterType.independent, 0),
        new ParameterEgg<Float>(VMIN, ParameterType.independent, -200f),
        new ParameterEgg<Float>(VMAX, ParameterType.independent, 125f),
        new ParameterEgg<Integer>(RADIUS, ParameterType.independent, 7),
        new ParameterEgg<Boolean>(OUTPUT_MASK, ParameterType.independent, false)
    };

    public Params()
    {
        super(eggs);
    }

    public int getComponent()
    {
        return (Integer) getValue(COMPONENT);
    }

    public void setComponent(int component)
    {
        setValue(COMPONENT, component);
    }

    public float getVMin()
    {
        return (Float) getValue(VMIN);
    }

    public void setVMin(float vmin)
    {
        setValue(VMIN, vmin);
    }

    public float getVMax()
    {
        return (Float) getValue(VMAX);
    }

    public void setVMax(float vmax)
    {
        setValue(VMAX, vmax);
    }

    public int getRadius()
    {
        return (Integer) getValue(RADIUS);
    }

    public void setRadius(int radius)
    {
        setValue(RADIUS, radius);
    }

    public boolean outputMask()
    {
        return (Boolean) getValue(OUTPUT_MASK);
    }

    public void setOutputMask(boolean mask)
    {
        setValue(OUTPUT_MASK, mask);
    }
}
