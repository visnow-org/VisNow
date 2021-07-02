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

import java.util.Arrays;
import org.jogamp.java3d.ColoringAttributes;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedGeometryStripArray;
import org.jogamp.java3d.IndexedTriangleStripArray;
import org.jogamp.vecmath.Color3f;
import org.jogamp.vecmath.Point3f;
import org.jogamp.vecmath.Vector3f;
import org.visnow.vn.geometries.geometryTemplates.Glyph;
import org.visnow.vn.geometries.geometryTemplates.ScalarGlyphTemplates;
import org.visnow.vn.geometries.geometryTemplates.VectorGlyphTemplates;
import org.visnow.vn.geometries.objects.generics.OpenAppearance;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.objects.generics.OpenLineAttributes;
import org.visnow.vn.geometries.objects.generics.OpenShape3D;

/**
 *
 * @author Know
 */
public class LightIndicator extends OpenBranchGroup
{

    protected float[] baseCoords = new float[] {0,0,0};
    protected float[] baseU = new float[] {1,0,0};
    protected float[] baseV = new float[] {0,1,0};
    protected float[] baseW = new float[] {0,0,1};
    protected float scale = 1;

    protected float[] verts = null;
    protected float[] normals = null;
    protected IndexedTriangleStripArray triangleStrips;

    protected EditableLight light;
    protected Glyph gt = null;

    protected IndexedGeometryStripArray surf = null;
    protected OpenBranchGroup glyph = new OpenBranchGroup();

    protected OpenShape3D surfaces = new OpenShape3D();
    protected OpenLineAttributes lattr = new OpenLineAttributes(2.f, OpenLineAttributes.PATTERN_SOLID, true);

    public LightIndicator()
    {
    }

    public LightIndicator(EditableLight light)
    {
        super(light.getLightName());
        this.light = light;
        setLight();
    }

    private void updateVerts()
    {
        float[] tVerts = gt.getVerts();
        float[] tNormals = gt.getNormals();
        verts = new float[tVerts.length];
        normals = new float[tVerts.length];
        for (int i = 0; i < tVerts.length; i += 3)
            for (int j = 0; j < 3; j++) {
                verts[i + j]   = baseCoords[j] + tVerts[i]     * scale * baseU[j] +
                                               tVerts[i + 1] * scale * baseV[j] +
                                               tVerts[i + 2] * scale * baseW[j];
                normals[i + j] =  tNormals[i]     * baseU[j] +
                                  tNormals[i + 1] * baseV[j] +
                                  tNormals[i + 2] * baseW[j];
            }
        triangleStrips.setCoordinates(0, verts);
        triangleStrips.setNormals(0, normals);
    }

    private Color3f bright(Color3f lightColor)
    {
        float[] clr = new float[3];
        lightColor.get(clr);
        float u = 0;
        for (int i = 0; i < clr.length; i++)
            if (clr[i] > u)
                u = clr[i];
        if (u > 0) {
            u = .5f / u + .5f;
            for (int i = 0; i < clr.length; i++)
                clr[i] *= u;
        }
        return new Color3f(clr);
    }

    public void setLight()
    {
        switch (light.getType()) {
            case EditableLight.AMBIENT:
                return;
            case EditableLight.DIRECTIONAL:
                EditableDirectionalLight dirLight = (EditableDirectionalLight)light;
                gt = VectorGlyphTemplates.glyph("arrow 3d", 0);
                Vector3f dirV = new Vector3f();
                dirLight.getLight().getDirection(dirV);
                dirV.get(baseW);
                updateReper();
                for (int i = 0; i < baseCoords.length; i++) {
                    baseCoords[i] = scale * baseW[i];
                    baseW[i] *= -1;
                }
                break;
            case EditableLight.POINT:
                EditablePointLight ptLight = (EditablePointLight)light;
                scale = .01f;
                gt = ScalarGlyphTemplates.glyph("sphere", 2);
                Point3f pos = new Point3f();
                ptLight.getLight().getPosition(pos);
                pos.get(baseCoords);
                break;
        }
        int[] strips = gt.getStrips();
        int[] pIndex = gt.getPntsIndex();
        triangleStrips = new IndexedTriangleStripArray(gt.getNverts(), GeometryArray.COORDINATES | GeometryArray.NORMALS, gt.getNinds(), strips);
        triangleStrips.setCoordinateIndices(0, pIndex);
        updateVerts();
        surfaces.addGeometry(triangleStrips);
        OpenAppearance app = new OpenAppearance();
        ColoringAttributes cAttr = new ColoringAttributes();
        cAttr.setColor(new Color3f(bright(light.getLightColor())));
        app.setColoringAttributes(cAttr);
        surfaces.setAppearance(app);
        glyph.addChild(surfaces);
    }

    public void updateLight()
    {
        this.removeAllChildren();
        if (!light.isEnabled())
            return;
        switch (light.getType()) {
            case EditableLight.AMBIENT:
                return;
            case EditableLight.DIRECTIONAL:
                EditableDirectionalLight dirLight = (EditableDirectionalLight)light;
                Vector3f dirV = new Vector3f();
                dirLight.getLight().getDirection(dirV);
                dirV.get(baseW);
                break;
            case EditableLight.POINT:
                EditablePointLight ptLight = (EditablePointLight)light;
                Point3f pos = new Point3f();
                ptLight.getLight().getPosition(pos);
                pos.get(baseCoords);
                break;
        }
        updateVerts();
        OpenAppearance app = new OpenAppearance();
        ColoringAttributes cAttr = new ColoringAttributes();
        cAttr.setColor(new Color3f(bright(light.getLightColor())));
        app.setColoringAttributes(cAttr);
        surfaces.setAppearance(app);
        addChild(glyph);
    }

    public void setVisible(boolean visible)
    {
        if (visible)
            updateLight();
        else
            this.removeAllChildren();
    }

    private void updateReper()
    {
        float wNorm = 0;
        for (int i = 0; i < baseW.length; i++)
            wNorm += baseW[i] * baseW[i];
        wNorm = (float)(1 / Math.sqrt(wNorm));
        int k = 0;
        float wMin = 0;
        for (int i = 0; i < baseW.length; i++) {
            baseW[i] *= -wNorm;
            if (Math.abs(baseW[i]) > Math.abs(wMin)) {
                wMin = baseW[i];
                k = i;
            }
        }
        k = (k + 1) % 3;
        Arrays.fill(baseV, 0);
        baseV[k] = 1;
        wMin = baseU[k];
        float vNorm = 0;
        for (int i = 0; i < baseW.length; i++) {
            baseV[i] -= wMin * baseW[i];
            vNorm += baseV[i] * baseV[i];
        }
        vNorm = (float)(1 / Math.sqrt(vNorm));
        for (int i = 0; i < baseU.length; i++)
            baseV[i] *= vNorm;
        baseU[0] = baseW[1] * baseV[2] - baseW[2] * baseV[1];
        baseU[1] = baseW[2] * baseV[0] - baseW[0] * baseV[2];
        baseU[2] = baseW[0] * baseV[1] - baseW[1] * baseV[0];
    }
}
