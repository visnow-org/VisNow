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

package org.visnow.vn.geometries.viewer3d.lights;

import org.jogamp.java3d.Bounds;
import org.jogamp.java3d.Light;
import org.jogamp.java3d.PointLight;
import org.jogamp.vecmath.Color3f;
import org.jogamp.vecmath.Point3f;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class EditablePointLight extends EditableLight
{
    protected static final Point3f DEFAULT_ATTENUATION = new Point3f(1, 1, 1);
    protected final Color3f stdLightCol;
    protected Point3f position;

    public EditablePointLight(Color3f lightColor, Bounds bounds, Point3f position,
                              String name, boolean enabled)
    {
        type = LightType.POINT;
        lightName = name;
        stdLightCol = lightColor == null ? new Color3f(DEFAULT_LIGHT_COLOR) : lightColor;
        this.lightColor = stdLightCol;
        if (position != null)
            this.position = position;
        else
            this.position = new Point3f(0, 0, 0);
        this.enabled = enabled;
        light = new PointLight(enabled, this.lightColor, this.position, DEFAULT_ATTENUATION);
        light.setCapability(Light.ALLOW_STATE_WRITE);
        light.setCapability(Light.ALLOW_COLOR_WRITE);
        light.setCapability(PointLight.ALLOW_ATTENUATION_WRITE);
        light.setCapability(PointLight.ALLOW_POSITION_WRITE);
        light.setInfluencingBounds(bounds);
    }

    public EditablePointLight(Bounds bounds, String name)
    {
        this(DEFAULT_LIGHT_COLOR, bounds, new Point3f(), name, true);
    }

    public final float[] getLightPosition()
    {
        return new float[] {position.x, position.y, position.z};
    }
    
    public final void setLightPosition(float[] lightPos)
    {
        position = new Point3f(lightPos);
    }
    
    public final float[] getAttenuation()
    {
        Point3f attenuation = new Point3f();
        ((PointLight)light).getAttenuation(attenuation);
        return new float[] {attenuation.x, attenuation.y, attenuation.z};
    }
    
    public void setAttenuation(float[] attenuation)
    {
        ((PointLight)light).setAttenuation(new Point3f(attenuation));
    }

    public void setAttenuation(Point3f attenuation)
    {
        ((PointLight)light).setAttenuation(attenuation);
    }

    public PointLight getLight()
    {
        return (PointLight)light;
    }

    @Override
    public void reset()
    {
        ((PointLight)light).setAttenuation(DEFAULT_ATTENUATION);
        setLightColor(new Color3f(stdLightCol));
        ((PointLight)light).setPosition(0, 0, 0);
    }
}
