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

package org.visnow.vn.geometries.objects.generics;

import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedGeometryArray;

/**
 *
 * @author know
 */

public class ObjectCapabilities
{
    private ObjectCapabilities()
    {
    }
    
    public static void setStandardCapabilities(GeometryArray arr)
    {
        arr.setCapability(GeometryArray.ALLOW_REF_DATA_READ);
        arr.setCapability(GeometryArray.ALLOW_REF_DATA_WRITE);
        arr.setCapability(GeometryArray.ALLOW_COORDINATE_READ);
        arr.setCapability(GeometryArray.ALLOW_COORDINATE_WRITE);
        arr.setCapability(GeometryArray.ALLOW_COLOR_READ);
        arr.setCapability(GeometryArray.ALLOW_COLOR_WRITE);
        arr.setCapability(GeometryArray.ALLOW_NORMAL_READ);
        arr.setCapability(GeometryArray.ALLOW_NORMAL_WRITE);
        arr.setCapability(GeometryArray.ALLOW_TEXCOORD_READ);
        arr.setCapability(GeometryArray.ALLOW_TEXCOORD_WRITE);
    }

    public static void setIndexingCapabilities(IndexedGeometryArray arr)
    {
        arr.setCapability(IndexedGeometryArray.ALLOW_COLOR_INDEX_READ);
        arr.setCapability(IndexedGeometryArray.ALLOW_COLOR_INDEX_WRITE);
        arr.setCapability(IndexedGeometryArray.ALLOW_COORDINATE_INDEX_READ);
        arr.setCapability(IndexedGeometryArray.ALLOW_COORDINATE_INDEX_WRITE);
        arr.setCapability(IndexedGeometryArray.ALLOW_NORMAL_INDEX_READ);
        arr.setCapability(IndexedGeometryArray.ALLOW_NORMAL_INDEX_WRITE);
    }

}
