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
import java.util.HashMap;
import java.util.Map;
import org.visnow.jscic.dataarrays.ByteDataArray;

/**
 *
 * @author know
 */
public class CategoryDataArray extends ByteDataArray
{
    Map<Integer, String> names = new HashMap<>();
    Map<String, Integer> vals  = new HashMap<>();
    Map<Integer, Color> colors = new HashMap<>();

    public CategoryDataArray(ByteDataArray in) throws Exception
    {
        super(in.getTimeData().cloneShallow(), in.getSchema().cloneDeep());
        String[] mapData = in.getUserData();
        if (mapData != null && mapData.length > 1 &&
            mapData[0].toLowerCase().startsWith("cat")) {
            for (int i = 1; i < mapData.length; i++) {
                Color col = Color.BLACK;
                String[] valLabel = mapData[i].split(": *");
                if (valLabel.length >= 2)
                    try {
                        int k = Integer.parseInt(valLabel[0].trim());
                        names.put(k, valLabel[1].trim());
                        vals.put(valLabel[1].trim(), k);
                        if (valLabel.length > 2) {
                            String[] colorDescription = valLabel[2].trim().split(" +");
                            if (colorDescription.length < 3)
                                continue;
                            int r, g, b, a;
                            try {
                                r = Integer.parseInt(colorDescription[0].trim());
                                g = Integer.parseInt(colorDescription[1].trim());
                                b = Integer.parseInt(colorDescription[2].trim());
                            } catch (NumberFormatException e) {
                                continue;
                            }
                            if (colorDescription.length < 4)
                                try {
                                    a = Integer.parseInt(colorDescription[0].trim());
                                    col = new Color(r, g, b, a);
                                } catch (NumberFormatException e) {
                                    col = new Color(r, g, b);
                                }
                        }
                        colors.put(k, col);
                    } catch (NumberFormatException e) {
                    }
            }
        }
        if (names.isEmpty())
            throw new IllegalArgumentException(in.getName() + "cannot be converted to a map data array: bad user data");
    }


}
