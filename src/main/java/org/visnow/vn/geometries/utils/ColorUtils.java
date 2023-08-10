//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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

package org.visnow.vn.geometries.utils;

import java.awt.Color;
import org.jogamp.vecmath.Color3f;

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

    /**
     * used to check if background is dark and white/light gray should be used
     * @param c a color (usually background color of a canvas3D
     * @return true if the color c is visually dark and light palette should be 
     * used for better visibility e.g. of texts and graphs; return value false suggests
     * that the dark palette should be used
     */
    public static boolean isDark(Color c)
    {
        float[] v = new float[3];
        Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), v);
        return v[2] < .5;
    }
    
    /**
     * converts a hsv byte color to an (approximately) equivalent rgb color
     * @param colors byte values of hue/saturation/value color components
     * @return  AWT color with the given hue/saturation/value
     */
    public static Color hsvtorgb(byte[] colors)
    {
        float hue, sat, val, f, p, q, t;
        int m;
        hue = (0xff & colors[0]) / 42.6f;
        sat = (0xff & colors[1]) / 255f;
        val = (0xff & colors[2]) / 255f;
        m = (int) (Math.floor(hue));
        f = hue - m;
        p = val * (1 - sat);
        q = val * (1 - (sat * f));
        t = val * (1 - (sat * (1 - f)));
        switch (m) {
            case 0:
                return new Color((byte) (0xff & (int) (255 * val)),
                                 (byte) (0xff & (int) (255 * t)),
                                 (byte) (0xff & (int) (255 * p)));
            case 1:
                return new Color((byte) (0xff & (int) (255 * q)),
                                 (byte) (0xff & (int) (255 * val)),
                                 (byte) (0xff & (int) (255 * p)));
            case 2:
                return new Color((byte) (0xff & (int) (255 * p)),
                                 (byte) (0xff & (int) (255 * val)),
                                 (byte) (0xff & (int) (255 * t)));
            case 3:
                return new Color((byte) (0xff & (int) (255 * p)),
                                 (byte) (0xff & (int) (255 * q)),
                                 (byte) (0xff & (int) (255 * val)));
            case 4:
                return new Color((byte) (0xff & (int) (255 * t)),
                                 (byte) (0xff & (int) (255 * p)),
                                 (byte) (0xff & (int) (255 * val)));
           default:
                return new Color((byte) (0xff & (int) (255 * val)),
                                 (byte) (0xff & (int) (255 * p)),
                                 (byte) (0xff & (int) (255 * q)));
        }
    }
    
    /**
     * darkens a given color
     * @param c an AWT color
     * @return an AWT color with the same hue and saturation but with reduced brightness
     */
    public static Color darken(Color c)
    {
        if (isDark(c))
            return c;
        float[] v = new float[3];
        Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), v);
        return Color.getHSBColor(v[0], v[1], v[2] - .4f); 
    }
    
    /**
     * brightens a given color
     * @param c an AWT color
     * @return an AWT color with the same hue and saturation but with increased brightness
     */
    public static Color brighten(Color c)
    {
        if (!isDark(c))
            return c;
        float[] v = new float[3];
        Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), v);
        return Color.getHSBColor(v[0], v[1], Math.min(1, v[2] + .4f)); 
    }
}
