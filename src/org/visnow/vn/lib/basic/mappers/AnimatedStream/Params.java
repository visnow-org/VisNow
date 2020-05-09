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

package org.visnow.vn.lib.basic.mappers.AnimatedStream;

import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.ComponentColorMap;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Params extends Parameters
{

    public static final int FORWARD = 1;
    public static final int STOP = 0;
    public static final int BACK = -1;

    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>("segmentLength", ParameterType.dependent, 5),
        new ParameterEgg<Integer>("segmentGap", ParameterType.dependent, 1),
        new ParameterEgg<Float>("lineWidth", ParameterType.dependent, 1.f),
        new ParameterEgg<Boolean>("comet", ParameterType.independent, true),
        new ParameterEgg<Integer>("delay", ParameterType.independent, 0),
        new ParameterEgg<Integer>("animate", ParameterType.independent, STOP),
        new ParameterEgg<ComponentColorMap>("map", ParameterType.independent, new ComponentColorMap())
    };

    public Params()
    {
        super(eggs);
    }

    public int getGap()
    {
        return (Integer) getValue("segmentGap");
    }

    public void setGap(int val)
    {
        if (val < 0)
            return;
        setValue("segmentGap", val);
        fireStateChanged();
    }

    public int getDelay()
    {
        return (Integer) getValue("delay");
    }

    public void setDelay(int delay)
    {
        setValue("delay", delay);
    }

    public int getSegmentLength()
    {
        return (Integer) getValue("segmentLength");
    }

    public void setSegmentLength(int segmentLength)
    {
        if (segmentLength < 3)
            return;
        setValue("segmentLength", segmentLength);
        fireStateChanged();
    }

    public int getAnimate()
    {
        return (Integer) getValue("animate");
    }

    public void setAnimate(int animate)
    {
        setValue("animate", animate);
        fireStateChanged();
    }
    
    public boolean isCometEffect()
    {
        return (Boolean)getValue("comet");
    }
    
    public void setCometEffect(boolean val)
    {
        setValue("comet", val);
        fireStateChanged();
    }
    
    public float getLineWidth()
    {
        return (Float)getValue("lineWidth");
    }
    
    public void setLineWidth(float val)
    {
        setValue("lineWidth", val);
        fireStateChanged();
    }
    public ComponentColorMap getMap()
    {
        return (ComponentColorMap)getValue("map");
    }
}
