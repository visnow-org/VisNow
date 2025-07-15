
//<editor-fold defaultstate="collapsed" desc=" license ">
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


package org.visnow.vn.lib.utils.GeometryUtils;

import org.visnow.jscic.cells.*;
import static org.visnow.jscic.cells.CellType.*;

/**
 *
 * @author know
 */
public class CellUtils
{
    public static Cell extrude(Cell base, int offset)
    {
        if (base.getDim() > 2)
            return null;
        int[] baseNodes = base.getVertices();
        switch (base.getType()) {
        case POINT:
            return new Segment(baseNodes[0], baseNodes[0] + offset);
        case SEGMENT:
            return new Quad(baseNodes[0],          baseNodes[1], 
                            baseNodes[0] + offset, baseNodes[1] + offset);
        case TRIANGLE:
            return new Prism(baseNodes[0],          baseNodes[1],          baseNodes[2], 
                             baseNodes[0] + offset, baseNodes[1] + offset, baseNodes[2] + offset, 
                             base.getOrientation());
        case QUAD:
            return new Hex(baseNodes[0],          baseNodes[1],          baseNodes[2],          baseNodes[3], 
                           baseNodes[0] + offset, baseNodes[1] + offset, baseNodes[2] + offset, baseNodes[3] + offset, 
                           base.getOrientation());
        }
        return null;
    }
    
    public static CellType getExtrudedType(CellType type)
    {
        switch (type)
        {
        case POINT:
            return SEGMENT;
        case SEGMENT:
            return QUAD;
        case TRIANGLE:
            return PRISM;
        case QUAD:
            return HEXAHEDRON;
        }
        return EMPTY;
    }
}
