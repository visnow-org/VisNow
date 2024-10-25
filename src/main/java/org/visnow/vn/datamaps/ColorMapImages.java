// <editor-fold defaultstate="collapsed" desc="License"> 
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
 // </editor-fold> 

package org.visnow.vn.datamaps;

import java.awt.image.BufferedImage;

/**
 *
 * @author know
 */
public class ColorMapImages
{

    public static final BufferedImage colormapImage(int[] rgbColorTable)
    {
        BufferedImage img = new BufferedImage(256, 1, BufferedImage.TYPE_INT_RGB);
        float d = rgbColorTable.length / 255f;
        int[] dpix = new int[256];
        for (int i = 0; i < 256; i++) {
            dpix[i] = rgbColorTable[Math.min(255, (int)(d * i))];
        }
        img.setRGB(0, 0, 255, 1, dpix, 0, 0);
        return img;
    }
    
    public static final BufferedImage colormapImage(int[] rgbColorTable, int[] rgbColorTable1, float t)
    {
        BufferedImage img = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        float d  = rgbColorTable.length / 255f;
        float d1 = rgbColorTable1.length / 255f;
        int[] dpix = new int[256 * 256];
        for (int i = 0; i < 256; i++) {
            int v0 = rgbColorTable[Math.min(255, (int)(d * i))];
                for (int j = 0; j < 256; j++) {
                int v1 = rgbColorTable1[Math.min(255, (int)(d1 * j))];
                for (int k = 0; k < 32; k += 8) {
                    float v = t * ((v0 >> k) & 0xff) + (1 - t) * ((v1 >> k) & 0xff);
                    dpix[256 * j + i] |= ((int)v << k);
                }
            }
        }
        img.setRGB(0, 0, 256, 256, dpix, 0, 256);
        return img;
    }
}
