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

import org.jogamp.java3d.ColoringAttributes;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedTriangleStripArray;
import org.jogamp.java3d.Material;
import org.jogamp.java3d.PolygonAttributes;
import org.jogamp.vecmath.Color3f;
import org.visnow.vn.geometries.geometryTemplates.Glyph;
import org.visnow.vn.geometries.geometryTemplates.ScalarGlyphTemplates;
import org.visnow.vn.geometries.geometryTemplates.VectorGlyphTemplates;
import org.visnow.vn.geometries.objects.generics.OpenAppearance;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.objects.generics.OpenColoringAttributes;
import org.visnow.vn.geometries.objects.generics.OpenLineAttributes;
import org.visnow.vn.geometries.objects.generics.OpenMaterial;
import org.visnow.vn.geometries.objects.generics.OpenPolygonAttributes;
import org.visnow.vn.geometries.objects.generics.OpenShape3D;

/**
 *
 * @author Know
 */
public class LightIndicator extends OpenBranchGroup
{

    protected EditableLight light;

    protected IndexedTriangleStripArray triangleStrips;

    protected OpenAppearance appearance = new OpenAppearance();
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
        glyph.addChild(surfaces);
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
        surfaces.removeAllGeometries();
        if (light.getType() != EditableLight.DIRECTIONAL && light.getType() != EditableLight.POINT)
            return;
        Glyph gt = light.getType() == EditableLight.DIRECTIONAL ?
                   VectorGlyphTemplates.glyph("arrow 3d", 2) :
                   ScalarGlyphTemplates.glyph("sphere", 3);
        int nTVerts = gt.getNverts(), nVerts;
        int nTInds =  gt.getNinds(), nInds;
        float[] tVerts = gt.getVerts(), tNormals = gt.getNormals();
        int[] tStrips =  gt.getStrips();
        float[] verts,                   normals;
        int[] strips;
        switch (light.getType()) {
            case EditableLight.DIRECTIONAL:
                if (((EditableDirectionalLight)light).isBiDirectional()) {
                    nTVerts = gt.getNverts();
                    nVerts = 2 * nTVerts;
                    nInds  = 2 * nTInds;
                    int off = 3 * nTVerts;
                    verts =   new float[3 * nVerts];
                    normals = new float[3 * nVerts];
                    strips = new int[2 * tStrips.length];
                    for (int i = 0; i < tStrips.length; i++)
                        strips[i] = strips[i + tStrips.length] = tStrips[i];
                    for (int i = 0; i < 3 * nTVerts; i += 3) {
                        verts[i]    =  .05f * tVerts[i];
                        verts[i + 1]=  .05f * tVerts[i + 1];
                        verts[i + 2]=  1 -    tVerts[i + 2];
                        normals[i] =      tNormals[i];
                        normals[i + 1] =  tNormals[i + 1];
                        normals[i + 2] = -tNormals[i + 2];
                        verts[off + i]    =  .05f * tVerts[i];
                        verts[off + i + 1]=  .05f * tVerts[i + 1];
                        verts[off + i + 2]=         tVerts[i + 2] - 1;
                        normals[off + i] =      tNormals[i];
                        normals[off + i + 1] =  tNormals[i + 1];
                        normals[off + i + 2] =  tNormals[i + 2];
                    }
                }
                else
                {
                    nVerts = nTVerts;
                    nInds  = nTInds;
                    strips = tStrips;
                    verts =   new float[3 * nVerts];
                    normals = new float[3 * nVerts];
                    for (int i = 0; i < 3 * nVerts; i += 3) {
                            verts[i]    =  .05f * tVerts[i];
                            verts[i + 1]=  .05f * tVerts[i + 1];
                            verts[i + 2]=  1 -    tVerts[i + 2];
                            normals[i] =      tNormals[i];
                            normals[i + 1] =  tNormals[i + 1];
                            normals[i + 2] = -tNormals[i + 2];
                    }
                }
                break;
            case EditableLight.POINT:
                nVerts = nTVerts;nInds  = nTInds;
                strips = tStrips;
                verts = new float[3 * nVerts];
                normals = new float[3 * nVerts];
                for (int i = 0; i < 3 * nVerts; i += 3)
                    for (int j = 0; j < 3; j++) {
                        verts[i + j]   =  .02f * tVerts[i + j];
                        normals[i + j] =  tNormals[i + j];
                    }
                break;
            default:
                return;
        }
        triangleStrips = new IndexedTriangleStripArray(nVerts,
                                                       GeometryArray.COORDINATES | GeometryArray.NORMALS,
                                                       nInds, strips);
        triangleStrips.setCoordinateIndices(0, gt.getPntsIndex());
        triangleStrips.setCoordinates(0, verts);
        triangleStrips.setNormals(0, normals);
        surfaces.addGeometry(triangleStrips);
        appearance.setUserData(this);
        Color3f color = light.getLightColor();
        OpenColoringAttributes colorAttributes =
                new OpenColoringAttributes(color);
        appearance.setColoringAttributes(colorAttributes);
        OpenPolygonAttributes polygonAttributes =
                new OpenPolygonAttributes(PolygonAttributes.POLYGON_FILL,
                                          PolygonAttributes.CULL_NONE, 0, true, 0);
        appearance.setPolygonAttributes(polygonAttributes);
        OpenMaterial material =
                new OpenMaterial(color, color, color, color, .1f, Material.AMBIENT_AND_DIFFUSE);
        appearance.setMaterial(material);
        surfaces.setAppearance(appearance);
    }

    public void updateLight()
    {
        Color3f color = light.getLightColor();
        OpenColoringAttributes colorAttributes =
                new OpenColoringAttributes(color);
        appearance.setColoringAttributes(colorAttributes);
    }

    public void setVisible(boolean visible)
    {
        removeAllChildren();
        if (visible && light.isEnabled())
           addChild(glyph);
    }
}
