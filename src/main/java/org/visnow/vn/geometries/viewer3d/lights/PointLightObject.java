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
import org.jogamp.vecmath.Point3f;
import org.jogamp.vecmath.Vector3d;
import org.visnow.vn.geometries.objects.generics.OpenTransformGroup;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class PointLightObject extends LightObject
{
    private final OpenTransformGroup lightTransformGroup = new OpenTransformGroup();
    private final LightIndicator glyph;
    private Vector3d sceneCenter = new Vector3d(0, 0, 0);
    private float radius = 1;
    private float attenuationCoefficient = 1;

    public PointLightObject(EditablePointLight light)
    {
        super(light);
        this.glyph = new LightIndicator((EditablePointLight)light);
        glyph.setVisible(false);
        lightGroup.addChild(light.getLight());
        lightGroup.addChild(glyph);
        lightTransformGroup.addChild(lightGroup);
        addChild(lightTransformGroup);
    }

    public void updateTransform(Transform3D transform)
    {
        lightTransformGroup.setTransform(transform);
    }

    public EditablePointLight getLight()
    {
        return (EditablePointLight)light;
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

    public Transform3D getTransform()
    {
        Transform3D tr = new Transform3D();
        lightTransformGroup.getTransform(tr);
        return tr;
    }

    public OpenTransformGroup getLightTransformGroup()
    {
        return lightTransformGroup;
    }

    public void setVisible(boolean visible)
    {
        glyph.setVisible(visible);
    }

    public void updateScale(float radius, Vector3d sceneCenter)
    {
        this.radius = radius;
        this.sceneCenter = new Vector3d(-sceneCenter.getX(), -sceneCenter.getY(), -sceneCenter.getZ());
        glyph.updateScale(radius);
        float u = attenuationCoefficient / radius;
        ((EditablePointLight)light).setAttenuation(new Point3f(1, u, u * u));
    }

    public float getAttenuationCoefficient()
    {
        return attenuationCoefficient;
    }

    public void setAttenuationCoefficient(float attenuationCoefficient)
    {
        this.attenuationCoefficient = attenuationCoefficient;
        float u = attenuationCoefficient / radius;
        ((EditablePointLight)light).setAttenuation(new Point3f(1, u, u * u));
    }

    public void reset()
    {
        ((EditablePointLight)light).reset();
        glyph.updateLight();
        Transform3D tr = new Transform3D();
        tr.setTranslation(sceneCenter);
        lightTransformGroup.setTransform(tr);
    }
}
