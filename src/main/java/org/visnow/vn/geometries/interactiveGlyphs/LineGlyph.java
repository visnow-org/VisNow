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

package org.visnow.vn.geometries.interactiveGlyphs;

import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedLineArray;
import static org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.LINE;
import static org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyphParams.*;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class LineGlyph extends Glyph
{
    protected float[] lineColors = { 0, .5f, .5f};

    public LineGlyph(InteractiveGlyphParams params)
    {
        this(params, false);
    }

    public LineGlyph(InteractiveGlyphParams params, boolean useRadius)
    {
        super(params, useRadius);
        type = LINE;
        setName("line glyph");
        visibleWidgets = useRadius ? U_ROT_VIS   | V_ROT_VIS   | W_ROT_VIS |
                                     U_TRANS_VIS | V_TRANS_VIS | W_TRANS_VIS |
                                     SCALE_VIS   | AXES_VIS  | RADIUS_VIS
                                   : U_ROT_VIS   | V_ROT_VIS   | W_ROT_VIS |
                                     U_TRANS_VIS | V_TRANS_VIS | W_TRANS_VIS |
                                     W_RANGE_VIS |
                                     SCALE_VIS   | AXES_VIS;
        params.setVisibleWidgets(visibleWidgets);
        glyphVerts = new float[] {0, 0, -1,  0, 0, 1};
        lines = new IndexedLineArray(2,  GeometryArray.COORDINATES | GeometryArray.COLOR_3, 2);
        lines.setCoordinateIndices(0, new int[] { 0,  1});
        lines.setColorIndices(0, new int[]      { 0,  0});
        lines.setCapability(GeometryArray.ALLOW_COORDINATE_READ);
        lines.setCapability(GeometryArray.ALLOW_COORDINATE_WRITE);
        lines.setCapability(GeometryArray.ALLOW_COLOR_READ);
        lines.setCapability(GeometryArray.ALLOW_COLOR_WRITE);
        lines.setCoordinates(0, glyphVerts);
        lines.setColors(0, lineColors);
        lineShape.addGeometry(lines);
        glyphGroup.addChild(lineShape);
        reper = new Reper3D(params);
        addChild(reper);
    }

    @Override
    public void updateColors()
    {
        reper.updateColors(currentColors);
    }

    @Override
    public void update()
    {
        for (int i = 0; i < 3; i++) {
            float c = params.center[i];
            float w0 = params.wRange[0] * params.w[i];
            float w1 = params.wRange[1] * params.w[i];
            glyphVerts[     i] = c + w0;
            glyphVerts[ 3 + i] = c + w1;
        }
        lines.setCoordinates(0, glyphVerts);
        float s = params.getScale();
        reper.update(new float[]{.3f * s, .3f * s, s});
    }

}
