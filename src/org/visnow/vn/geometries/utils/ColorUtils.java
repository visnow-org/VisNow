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
package org.visnow.vn.geometries.utils;

import java.awt.Color;
import org.jogamp.vecmath.Color3f;
import static org.apache.commons.math3.util.FastMath.*;

/**
 *
 * @author know
 */
public class ColorUtils
{
    /**
     * Converts awt Color to Java3d Color3f
     * @param c an awt.Color to be converted
     * @return  a Color3f corresponding to c
     */
    public static Color3f color3f(Color c)
    {
        float[] fc = new float[3];
        c.getComponents(fc);
        return new Color3f(fc);
    }


    public static void hsvtorgb(byte[] colors)
    {
        float hue, sat, val, f, p, q, t;
        int m;
        for (int i = 0; i < colors.length; i += 3) {
            hue = (0xff & colors[i]) / 42.6f;
            sat = (0xff & colors[i + 1]) / 255f;
            val = (0xff & colors[i + 2]) / 255f;
            m = (int) (floor(hue));
            f = hue - m;
            p = val * (1 - sat);
            q = val * (1 - (sat * f));
            t = val * (1 - (sat * (1 - f)));
            switch (m) {
                case 0:
                    colors[i] = (byte) (0xff & (int) (255 * val));
                    colors[i + 1] = (byte) (0xff & (int) (255 * t));
                    colors[i + 2] = (byte) (0xff & (int) (255 * p));
                    break;
                case 1:
                    colors[i] = (byte) (0xff & (int) (255 * q));
                    colors[i + 1] = (byte) (0xff & (int) (255 * val));
                    colors[i + 2] = (byte) (0xff & (int) (255 * p));
                    break;
                case 2:
                    colors[i] = (byte) (0xff & (int) (255 * p));
                    colors[i + 1] = (byte) (0xff & (int) (255 * val));
                    colors[i + 2] = (byte) (0xff & (int) (255 * t));
                    break;
                case 3:
                    colors[i] = (byte) (0xff & (int) (255 * p));
                    colors[i + 1] = (byte) (0xff & (int) (255 * q));
                    colors[i + 2] = (byte) (0xff & (int) (255 * val));
                    break;
                case 4:
                    colors[i] = (byte) (0xff & (int) (255 * t));
                    colors[i + 1] = (byte) (0xff & (int) (255 * p));
                    colors[i + 2] = (byte) (0xff & (int) (255 * val));
                    break;
                case 5:
                    colors[i] = (byte) (0xff & (int) (255 * val));
                    colors[i + 1] = (byte) (0xff & (int) (255 * p));
                    colors[i + 2] = (byte) (0xff & (int) (255 * q));
                    break;
            }
        }
    }
}
