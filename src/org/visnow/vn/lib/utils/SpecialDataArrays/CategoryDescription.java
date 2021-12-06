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
package org.visnow.vn.lib.utils.SpecialDataArrays;

import java.awt.Color;
import java.util.Arrays;

/**
 *
 * @author know

 CategoryDescription of data items in the map and category data
 Contains value to be found in the data array, map area/category name and a color for this area/category
 */
public class CategoryDescription
{
    public final int    value;
    public final String name;
    public final Color  color;

    public CategoryDescription(int value, String name, Color color)
    {
        this.value = value;
        this.name = name;
        this.color = color;
    }

    private static Color iColor(int i, int n)
    {
        int k = (int)(255 * i / Math.max(1., n));
        return new Color(k, k, k, 255);
    }

    public CategoryDescription(String valLabelItem, int i, int n) throws Exception
    {
        String[] valLabel = valLabelItem.trim().split(": *");
        if (valLabel.length < 2)
            throw new IllegalArgumentException("bad label item " + valLabelItem);
        value = Integer.parseInt(valLabel[0].trim());
        name  = valLabel[1];
        if (valLabel.length <= 2)
            color = iColor(i, n);
        else {
            String[] colorDescription = valLabel[2].trim().split(" +");
            if (colorDescription.length < 3)
                color = iColor(i, n);
            else {
                int r, g, b, a;
                try {
                    r = Integer.parseInt(colorDescription[0].trim());
                    g = Integer.parseInt(colorDescription[1].trim());
                    b = Integer.parseInt(colorDescription[2].trim());
                    if (colorDescription.length < 4) {
                        a = Integer.parseInt(colorDescription[0].trim());
                        color = new Color(r, g, b, a);
                    }
                    else
                        color = new Color(r, g, b);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("bad label item" + valLabelItem);
                }
            }
        }
    }

    public static int[] createIndex(CategoryDescription[] ds)
    {
        int[] valIndex;
        int maxInd = 0;
        for (CategoryDescription d : ds)
            if (d.value > maxInd)
                maxInd = d.value;
        valIndex = new int[maxInd];
        Arrays.fill(valIndex, -1);
        for (int i = 0; i < ds.length; i++)
            valIndex[ds[i].value] = i;
        return valIndex;
    }
}
