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
import org.jogamp.java3d.DirectionalLight;
import org.jogamp.java3d.Light;
import org.jogamp.vecmath.Color3f;
import org.jogamp.vecmath.Vector3f;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class EditableDirectionalLight extends EditableLight
{
    private static final Vector3f DEF_DIRECTION = new Vector3f(0, 0, -1);
    private static final Vector3f DEF_BACK_DIRECTION = new Vector3f(0, 0, 1);

    protected final Color3f stdLightCol;
    protected Vector3f lightDirection =    new Vector3f(DEF_DIRECTION);
    protected Vector3f backDirection =     new Vector3f(DEF_BACK_DIRECTION);
    protected DirectionalLight backLight = new DirectionalLight(lightColor, backDirection);
    private LightIndicator glyph;
    protected boolean biDirectional = false;

    public EditableDirectionalLight(Color3f lightCol, Bounds bounds,
                                    String name, boolean enabled, boolean biDirectional)
    {
        type = LightType.DIRECTIONAL;
        stdLightCol = lightColor == null ? new Color3f(DEFAULT_LIGHT_COLOR) : lightColor;
        this.lightColor = stdLightCol;
        light = new DirectionalLight(lightColor, lightDirection);
        lightName = name;
        light.setCapability(Light.ALLOW_STATE_WRITE);
        light.setCapability(Light.ALLOW_COLOR_WRITE);
        light.setCapability(DirectionalLight.ALLOW_DIRECTION_WRITE);
        backLight.setCapability(Light.ALLOW_STATE_WRITE);
        backLight.setCapability(Light.ALLOW_COLOR_WRITE);
        backLight.setCapability(DirectionalLight.ALLOW_DIRECTION_WRITE);
        setLightColor(lightCol);
        light.setInfluencingBounds(bounds);
        backLight.setInfluencingBounds(bounds);
        setEnabled(enabled);
        backLight.setEnable(biDirectional && enabled);
        setBiDirectional(biDirectional);
    }

    public EditableDirectionalLight(Bounds bounds, String name)
    {
        this(new Color3f(new Color3f(DEFAULT_LIGHT_COLOR)), bounds, name, true, false);
    }

    public final void setBiDirectional(boolean biDirectional)
    {
        this.biDirectional = biDirectional;
        if (enabled)
            backLight.setEnable(biDirectional);
    }

    public final void setLightColor(Color3f lightCol)
    {
        lightColor = lightCol;
        Color3f lc = new Color3f(lightColor);
        lc.scale(.5f);
        light.setColor(lc);
        backLight.setColor(lc);
    }

    public final void setLightDirection(Vector3f lightDir)
    {
        lightDirection = lightDir;
        Vector3f backDir = new Vector3f(lightDir);
        backDir.scale(-1);
        ((DirectionalLight)light).setDirection(lightDirection);
        backLight.setDirection(backDir);
    }
      
    public final float[] getLightDirection()
    {
        return new float[] {lightDirection.x, lightDirection.y, lightDirection.z};
    }
    
    public final void setLightDirection(float[] lightDir)
    {
        setLightDirection(new Vector3f(lightDir));
    }

    public DirectionalLight getBackLight()
    {
        return backLight;
    }

    public DirectionalLight getLight()
    {
        return (DirectionalLight)light;
    }

    public boolean isBiDirectional()
    {
        return biDirectional;
    }

    public int getState()
    {
        if (enabled && biDirectional)
            return 2;
        if (enabled)
            return 1;
        return 0;
    }

    public void setState(int state)
    {
        setEnabled(state > 0);
        setBiDirectional(state == 2);
        if (glyph != null)
            glyph.updateLight();
    }

    /**
     * Get the value of glyph
     *
     * @return the value of glyph
     */
    public LightIndicator getGlyph()
    {
        return glyph;
    }

    /**
     * Set the value of glyph
     *
     * @param glyph new value of glyph
     */
    public void setGlyph(LightIndicator glyph)
    {
        this.glyph = glyph;
    }

    @Override
    public void reset()
    {
        setLightColor(new Color3f(stdLightCol));
        setLightDirection(DEF_DIRECTION);
        setBiDirectional(false);
    }
}
