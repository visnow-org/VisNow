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


import org.jogamp.java3d.BoundingSphere;
import org.jogamp.java3d.Transform3D;
import org.jogamp.vecmath.AxisAngle4f;
import org.jogamp.vecmath.Color3f;
import org.jogamp.vecmath.Vector3f;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class DirectionalLightsFactory
{
    private static final Color3f[] DIRECTIONAL_LIGHTS_COLORS = new Color3f[]
            {new Color3f(0.7f, 0.7f, 0.7f),
             new Color3f(0.3f, 0.25f, 0.2f),
             new Color3f(0.23f, 0.2f, 0.25f),
             new Color3f(0.1f, 0.1f, 0.15f)};
    private static final Vector3f INIT_LIGHT_DIRECTION = new Vector3f(0, 0, -1);
    private static final Vector3f[] LIGHT_DIRECTIONS = new Vector3f[]
            {new Vector3f(.1f, .08f, -.5f),
             new Vector3f(-1.f, -0.4f, -.5f),
             new Vector3f(0.f, 0.6f, -1.f),
             new Vector3f(0.f, -0.6f, -1.f)};
    public static final DirectionalLightObject createLight(int i, BoundingSphere bounds)
    {

            if (i >= 4)
                return new DirectionalLightObject(
                           new EditableDirectionalLight(bounds,
                                                     "directional light " + i),
                           new Transform3D());
            else {
                Vector3f axis = new Vector3f();
                float angle = (float)LIGHT_DIRECTIONS[i].angle(INIT_LIGHT_DIRECTION);
                axis.cross(LIGHT_DIRECTIONS[i],INIT_LIGHT_DIRECTION);
                AxisAngle4f rotationAngle = new AxisAngle4f(axis.x, axis.y, axis.z, angle);
                Transform3D transform = new Transform3D();
                transform.setRotation(rotationAngle);
                EditableDirectionalLight light = new EditableDirectionalLight(bounds,
                                                              "directional light " + i);
                light.setLightColor(DIRECTIONAL_LIGHTS_COLORS[i]);
                return new DirectionalLightObject(light, transform);
            }
    }

}
