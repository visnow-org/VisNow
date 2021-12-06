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

import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.ShortDataArray;

/**
 * XxxxMapDataArray is a XxxxDataArray (Xxxx can be Byte or Short) withe the data interpreted as subset indices
 XxxxMapDataArray provides an array of subset CategoryDescription and an index to these description
 * @author know
 */
public class ShortMapDataArray extends ShortDataArray implements AbstractCategoryData
{
    private CategoryDescription[] items;
    private int[] valIndex;

    public ShortMapDataArray(ShortDataArray in) throws Exception
    {
        super(in.getTimeData().cloneShallow(), in.getSchema().cloneDeep());
        String[] mapData = in.getUserData();
        int n = 0;
        if (mapData != null && mapData.length > 1 &&
            mapData[0].toLowerCase().startsWith("cat")) {
            items = new CategoryDescription[mapData.length - 1];
            for (int i = 1; i < mapData.length; i++) {
                items[i - 1] = new CategoryDescription(mapData[i], i, mapData.length - 1);
                n += 1;
            }
        }
        if (items == null || n != items.length)
            throw new IllegalArgumentException(in.getName() + "cannot be converted to a category data array: bad user data");
        valIndex = CategoryDescription.createIndex(items);
    }

    @Override
    public CategoryDescription[] getItems()
    {
        return items;
    }

    @Override
    public int[] getValIndex()
    {
        return valIndex;
    }

    @Override
    public int getNCategories()
    {
        return items.length;
    }

    @Override
    public DataArray getData()
    {
        return this;
    }
}
