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

package org.visnow.vn.lib.basic.mappers.CityPlot;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class Params extends Parameters
{

    private static final ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>("component", ParameterType.dependent, 0),
        new ParameterEgg<Float>("scale", ParameterType.dependent, 1.f),
        new ParameterEgg<Boolean>("zeroBased", ParameterType.independent, true),
        new ParameterEgg<Boolean>("adjusting", ParameterType.independent, false),
        new ParameterEgg<float[]>("xRange", ParameterType.independent, null),
        new ParameterEgg<float[]>("yRange", ParameterType.independent, null),
    };
    private final ComponentFeature xComponent = new ComponentFeature(true, false, false, true, true, false);
    private final ComponentFeature yComponent = new ComponentFeature(true, false, false, true, true, false);
    private final ChangeListener xyListener = new ChangeListener()
    {
        @Override
        public void stateChanged(ChangeEvent e)
        {
            fireStateChanged();
        }
    };

    public Params()
    {
        super(eggs);
        xComponent.addChangeListener(xyListener);
        yComponent.addChangeListener(xyListener);
        setValue("xRange", new float[]{0, 1});
        setValue("yRange", new float[]{0, 1});
    }

    public int getComponent()
    {
        return (Integer) getValue("component");
    }

    public void setComponent(int component)
    {
        setValue("component", component);
    }

    public int getType()
    {
        return (Integer) getValue("type");
    }

    public void setType(int type)
    {
        setValue("type", type);
    }

    public ComponentFeature getxComponent()
    {
        return xComponent;
    }

    public ComponentFeature getyComponent()
    {
        return yComponent;
    }

    public float getScale()
    {
        return (Float) getValue("scale");
    }

    public void setScale(float scale)
    {
        setValue("scale", scale);
    }

    public float[] getXRange()
    {
        return (float[]) getValue("xRange");
    }

    public void setXRange(float[] xRange)
    {
        setValue("xRange", xRange);
        fireStateChanged();
    }

    public float[] getYRange()
    {
        return (float[]) getValue("yRange");
    }

    public void setYRange(float[] yRange)
    {
        setValue("yRange", yRange);
        fireStateChanged();
    }

    public void setZeroBased(boolean zeroBased)
    {
        setValue("zeroBased", zeroBased);
    }

    public boolean isZeroBased()
    {
        return (Boolean) getValue("zeroBased");
    }

    public boolean isAdjusting()
    {
        return (Boolean) getValue("adjusting");
    }

    public void setAdjusting(boolean adjusting)
    {
        setValue("adjusting", adjusting);
    }
}
