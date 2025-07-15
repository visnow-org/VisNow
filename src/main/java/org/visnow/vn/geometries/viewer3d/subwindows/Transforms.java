/// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */
// </editor-fold> 
package org.visnow.vn.geometries.viewer3d.subwindows;

import java.awt.geom.AffineTransform;

/**
 *
 * @author know
 */
/**
 * some types of the content (mainly images) could be displayed rotated and/or
 * mirrored
 *
 */
public enum Transforms
{
    ROT_0("↑", new int[]{1, 0, 0, 1, 0, 0}, false, true), // unrotated
    ROT_1("←", new int[]{0, -1, 1, 0, 0, 3}, true, true), // rotated 90 deg anticlockwise
    ROT_2("↓", new int[]{-1, 0, 0, -1, 2, 3}, false, true), // rotated 180 deg 
    ROT_3("→", new int[]{0, 1, -1, 0, 2, 0}, true, true), // rotated 90 deg clockwise
    ROT_0_SWITCH("⤡", new int[]{0, -1, -1, 0, 2, 3}, true, false), // switched x and y axes 
    ROT_1_SWITCH("↔", new int[]{-1, 0, 0, 1, 2, 0}, false, false), // mirrored horizontally
    ROT_2_SWITCH("⤢", new int[]{0, 1, 1, 0, 0, 0}, true, false), // mirroted antidiagonally
    ROT_3_SWITCH("↕", new int[]{1, 0, 0, -1, 0, 3}, false, false); // mirrored vertically

    public final String symbol;
    private final int[] mat;
    public final boolean reverse;
    public final boolean positive;

    private Transforms(String symbol, int[] mat, boolean reverse, boolean positive)
    {
        this.symbol = symbol;
        this.mat = mat;
        this.reverse = reverse;
        this.positive = positive;
    }

    public static final Transforms[] TRANSFORMS = {
        ROT_0, ROT_1, ROT_2, ROT_3,
        ROT_0_SWITCH, ROT_1_SWITCH, ROT_2_SWITCH, ROT_3_SWITCH};
    
    /**
     * returns a valid affine transform scaling by an user defined scale value, rotating/mirroring
     * according to the description and translating so that the content will be placed within the 0..wx0..h window
     * 
     * alternatively, it is scaling and rotation/mirroring with the canter of the tectangle as the origin
     * @param s scale of the transform
     * @param w window width
     * @param h window height
     * @return 
     */
    public AffineTransform getTransform(float s, int w, int h)
    {
        
        float[] m = new float[6];
        for (int i = 0; i < m.length; i++)
            switch (mat[i]) {
            case 1:
                m[i] = s;
                break;
            case -1:
                m[i] = -s;
                break;
            case 2:
                m[i] = w;
                break;
            case 3:
                m[i] = h;
                break;
            default:
                m[i] = 0;
            }
        return new AffineTransform(m);
    }
}
