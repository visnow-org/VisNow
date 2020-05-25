//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>

 package pl.edu.icm.visnow.geometries.parameters;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author know
 */

public enum ColoringMode
{
    UNDEFINED  ("undefined",   0, new boolean[] {false, true,  true,  true,  true}),
    UNCOLORED  ("uncolored",   1, new boolean[] {true, false,  true,  true,  true}),
    COLORMAPPED("colormapped", 2, new boolean[] {true,  true, false, false,  true}),
    RGB        ("rgb",         3, new boolean[] {true,  true, false, false,  true}),
    UVTEXTURED ("uvtextured",  4, new boolean[] {true,  true,  true,  true, false});

    private final String    name;
    private final int       index;
    private final boolean[] needsNewGeometry;

    private static final Map<String, ColoringMode> COLORING_MODE_BY_NAME = new HashMap<>();
    static
    {
        for (ColoringMode value : ColoringMode.values())
            COLORING_MODE_BY_NAME.put(value.name, value);
    }

    private ColoringMode(String name, int index, boolean[] needsNewGeometry)
    {
        this.name = name;
        this.index = index;
        this.needsNewGeometry = needsNewGeometry;
    }

    public static final ColoringMode getColoringMode(String name)
    {
        return COLORING_MODE_BY_NAME.get(name);
    }

    @Override
    public String toString()
    {
        return name;
    }

    public int getIndex()
    {
        return index;
    }

    public boolean needsNewGeometry(ColoringMode old)
    {
        return needsNewGeometry[old.index];
    }

}
