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
    protected static final  Point3f DEFAULT_ATTENUATION = new Point3f(.25f, .5f, .5f);
    protected final Color3f DEFAULT_LIGHT_COLOR =         new Color3f(.3f, .3f, .3f);
    protected final Color3f stdLightCol;
    protected final Point3f stdAttenuation;
    protected Point3f position;
    protected Point3f attenuation;
    protected PointLight light;

    public EditablePointLight(Color3f lightColor, Bounds bounds, Point3f position, Point3f attenuation,
                              String name, boolean enabled)
    {
        type = POINT;
        lightName = name;
        if (lightColor != null)
            stdLightCol = lightColor;
        else
            stdLightCol = DEFAULT_LIGHT_COLOR;
        this.lightColor = stdLightCol;
        if (position != null)
            this.position = position;
        else
            this.position = new Point3f(0, 0, 0);
        if (attenuation != null)
            stdAttenuation = attenuation;
        else
            stdAttenuation = DEFAULT_ATTENUATION;
        this.attenuation = new Point3f(stdAttenuation);
        this.enabled = enabled;
        light = new PointLight(enabled, this.lightColor, this.position, this.attenuation);
        light.setCapability(Light.ALLOW_STATE_WRITE);
        light.setCapability(Light.ALLOW_COLOR_WRITE);
        light.setCapability(PointLight.ALLOW_ATTENUATION_WRITE);
        light.setCapability(PointLight.ALLOW_POSITION_WRITE);
        light.setInfluencingBounds(bounds);
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
        light.setEnable(enabled);
    }

    public void setLightColor(Color3f lightCol)
    {
        lightColor = lightCol;
        Color3f lc = new Color3f(lightColor);
        lc.scale(.5f);
        light.setColor(lc);
    }

    public void setAttenuation(float constant, float linear, float quadratic)
    {
        attenuation = new Point3f(constant, linear, quadratic);
        light.setAttenuation(attenuation);
    }

    public float[] getAttenuation()
    {
        float[] a = new float[3];
        a[0] = attenuation.x;
        a[1] = attenuation.y;
        a[2] = attenuation.z;
        return a;
    }

    public PointLight getLight()
    {
        return light;
    }

    public void reset()
    {
        attenuation = new Point3f(stdAttenuation);
        light.setAttenuation(attenuation);
        light.setColor(new Color3f(stdLightCol));
        light.setPosition(0, 0, 0);
    }

}
