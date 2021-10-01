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
package org.visnow.vn.lib.utils.field.subset.maps;

import java.util.Arrays;
import java.util.Vector;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArrayType;

/**
 *
 * @author know
 */


public class MapComponents
{

    public static final MapComponent subsetNames(DataArray component)
    {
        if (component.getType() != DataArrayType.FIELD_DATA_BYTE &&
            component.getType() != DataArrayType.FIELD_DATA_SHORT)
            return null;
        if (component.getUserData() != null && component.getUserData().length > 1 &&
           (component.getUserData(0).toLowerCase().startsWith("map") ||
            component.getUserData(0).toLowerCase().startsWith("subset"))) {
            String[] mapUData = component.getUserData();
            int tmpNOutData = (int)component.getMaxValue();
            String[] tmpMapLabels = new String[tmpNOutData];
            int[] tmpMapVals =      new int[tmpNOutData];
            for (int i = 0; i < tmpNOutData; i++) {
                tmpMapVals[i] = -1;
                tmpMapLabels[i] = "";
            }
            int nOutData = 0;
            for (int i = 1; i < mapUData.length; i++) {
                String[] valLabel = mapUData[i].split(": *");
                if (valLabel.length >= 2)
                    try {
                        int k = Integer.parseInt(valLabel[0].trim());
                        if (k >= 0 && k <= tmpNOutData) {
                            tmpMapLabels[nOutData] = valLabel[1].trim();
                            tmpMapVals[nOutData] = k;
                            nOutData += 1;
                        }
                    } catch (NumberFormatException e) {
                        System.out.printf("%10s %40s%n", valLabel[0], valLabel[1]);
                    }
            }
            if (nOutData > 1) {
                String[] mapLabels = new String[nOutData];
                int[] mapVals =      new int[nOutData];
                System.arraycopy(tmpMapLabels, 0, mapLabels, 0, nOutData);
                System.arraycopy(tmpMapVals, 0, mapVals, 0, nOutData);
                return new MapComponent(component.getSchema(), mapVals, mapLabels);
            }
        }
        else if ((component.getName().toLowerCase().startsWith("subset")
                || component.getName().toLowerCase().startsWith("map"))
                && component.getUserData() != null
                && component.getUserData().length > 1) {
            int nOutData = component.getUserData().length;
            int[] mapVals = new int[nOutData];
            for (int i = 0; i < mapVals.length; i++)
                mapVals[i] = i;
            return new MapComponent(component.getSchema(), mapVals, component.getUserData());
        }
        else if (component.getVectorLength() == 1){
            int tmpNOutData = (int)(component.getMaxValue() - component.getMaxValue() + 1);
            boolean[] isVal = new boolean[tmpNOutData];
            Arrays.fill(isVal, false);
            LargeArray vals = component.getRawArray();
            for (long i = 0; i < vals.length(); i++)
                isVal[(int)vals.getInt(i)] = true;
            int nOutData = 0;
            for (int i = 0; i < isVal.length; i++)
                if (isVal[i])
                    nOutData += 1;
            String[] mapLabels = new String[nOutData];
            int[] mapVals =      new int[nOutData];

            for (int i = 0, l = 0; i < isVal.length; i++)
                if (isVal[i]) {
                    mapVals[l] = i;
                    mapLabels[l] = "subset" + i;
                }
            return new MapComponent(component.getSchema(), mapVals, mapLabels);
        }
        return null;
    }

    public static Vector<MapComponent> findMapComponents(Field inMap)
    {
        Vector<MapComponent> maps = new Vector<>();
        for (DataArray component : inMap.getComponents()) {
            MapComponent map = subsetNames(component);
            if (map != null)
                maps.add(map);
        }
        return maps;
    }
}
