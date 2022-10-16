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

package org.visnow.vn.geometries.utils;

import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.vn.datamaps.ColorMapManager;
import org.visnow.vn.geometries.parameters.ComponentColorMap;
import static org.visnow.vn.geometries.utils.ColorMapper.getVal;

/**
 *
 * @author know
 */
public class ModifyColors {
    public static byte[] modByteColorSaturationValue(float[] data, float low, float mlow, float mup, float d, boolean modSat, byte[] color)
    {
        byte[] colors = new byte[4];
        colors[3] = (byte) 0xff;
        double u;
        int vl = data.length;
        if (vl == 1)
            u = data[0] - low;
        else {
            u = 0;
            for (int j = 0; j < vl; j++)
                u += data[j] * data[j];
            u = mlow + d * sqrt(u);
        }
        u = max(mlow, min(mup, u));

        int[] c = new int[]{0xff & color[0], 0xff & color[1], 0xff & color[2]};
        if (modSat) {
            int m = 0;
            for (int i = 0; i < 3; i++)
                if (m < c[i])
                    m = c[i];
            for (int i = 0; i < 3; i++)
                colors[i] = (byte) (0xff & (int) (m - u * (m - c[i])));
        } else if (u <= 1)
            for (int i = 0; i < 3; i++)
                colors[i] = (byte) (0xff & (int) (u * c[i]));
        else {
            double w = Math.min(1, Math.max(0, 2 - u));
            for (int i = 0; i < 3; i++)
                colors[i] = (byte) (0xff & (int) (255 - w * (255 - c[i])));
        }
        return colors;
    }

    public static int modIntColorSaturationValue(float[] data, float low, float mlow, float mup, float d, boolean modSat, int intColor)
    {
        byte[] bc0 = new byte[]{(byte) (0xff & (intColor >> 16)),
                                (byte) (0xff & (intColor >> 8)),
                                (byte) (0xff & intColor),
                                (byte) 0xff};
        byte[] bc = modByteColorSaturationValue(data, low, mlow, mup, d, modSat, bc0);
        return bc[0] << 16 | bc[1] << 8 | bc[2] | 0x7f << 24;
    }

    public static byte[] blendColors(float[] data, ComponentColorMap cMap, byte[] col, float blendRatio)
    {
        byte[] colorMapLUT = cMap.getRGBByteColorTable();
        int nColors = ColorMapManager.SAMPLING_TABLE - 1;
        float low = cMap.getDataMin();
        float d = nColors / (cMap.getDataMax() - low);
        double v = getVal(data);
        int cIndex = cMap.isWrap() ?
                     3 * (((int) (d * (v - low) + 1000 * nColors)) % nColors) :
                     max(0, min(3 * nColors, 3 * (int) (d * (v - low))));
        byte[] colors = new byte[4];
        for (int j = 0; j < 3; j++)
            colors[j] = (byte) (0xff & (int) ((1 - blendRatio) * (0xff & col[j]) +
                blendRatio * (0xff & colorMapLUT[cIndex + j])));
        colors[3] = (byte) 0xff;
        return colors;
    }

    private ModifyColors() {
    }
    
    
}
