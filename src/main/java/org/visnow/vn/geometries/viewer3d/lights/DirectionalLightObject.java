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
package org.visnow.vn.geometries.viewer3d.lights;
import org.jogamp.java3d.Transform3D;
import org.jogamp.vecmath.Color3f;
import org.visnow.vn.geometries.objects.generics.OpenTransformGroup;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class DirectionalLightObject extends LightObject
{
    private final LightIndicator glyph;
    private final Transform3D defTransform;

    public DirectionalLightObject(EditableDirectionalLight light, Transform3D transform)
    {
        super(light);
        defTransform = new Transform3D(transform);
        this.glyph = new LightIndicator((EditableDirectionalLight)light);
        lightGroup.addChild(light.getLight());
        glyph.setVisible(false);
        lightGroup.addChild(glyph);
        lightTransform.setTransform(new Transform3D(defTransform));
        lightTransform.addChild(lightGroup);
        transGroup.addChild(lightTransform);
        light.setGlyph(glyph);
        addChild(transGroup);
    }

    public final void setBiDirectional(boolean biDirectional)
    {
        ((EditableDirectionalLight)light).setBiDirectional(biDirectional);
        glyph.setLight();
    }

    public void updateTransform(Transform3D transform)
    {
        lightTransform.setTransform(transform);
    }

    public EditableDirectionalLight getLight()
    {
        return (EditableDirectionalLight)light;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
        light.setEnabled(enabled);
        glyph.updateEnabled();
    }

    public void setLightColor(Color3f lightCol)
    {
        light.setLightColor(lightCol);
        glyph.updateLight();
    }

    public LightIndicator getGlyph()
    {
        return glyph;
    }

    public OpenTransformGroup getTransformGroup()
    {
        return lightTransform;
    }

    public void setState(int state)
    {
        setEnabled(state > 0);
        setBiDirectional(state == 2);
        ((EditableDirectionalLight)light).setState(state);
        glyph.updateLight();
    }

    public void setVisible(boolean visible)
    {
        glyph.setVisible(visible);
    }

    public void reset()
    {
        light.reset();
        lightTransform.setTransform(new Transform3D(defTransform));
        glyph.updateLight();
    }
}
