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
package pl.edu.icm.visnow.lib.utils.numeric;

import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class SliceLookupTable
{
    /*
     * encode distribution of values of slice equation function as 3-base number 
     * with i-th digit 0 for zero value at i-th node, 1 for negative and 2 for positive value
     * the code will be used to look in the table of sections
     */

    public static int simplexCode(float[] v)
    {
        int code = 0;
        for (int i = 0, k = 1; i < v.length; i++, k *= 3)
            if (v[i] < 0)
                code += k;
            else if (v[i] > 0)
                code += 2 * k;
        return code;
    }

    /*
     * encode distribution of values of slice equation function as 3-base number 
     * if over,
     * i-th digit is 0 for zero value at i-th node, 1 for negative and 2 for positive value
     * else
     * i-th digit is 0 for zero value at i-th node, 1 for positive and 2 for negative value
     * the code will be used to look in the table of sections
     */
    public static int simplexCode(float[] v, boolean over)
    {
        int code = 0;
        if (over) {
            for (int i = 0, k = 1; i < v.length; i++, k *= 3)
                if (v[i] < 0)
                    code += k;
                else if (v[i] > 0)
                    code += 2 * k;
        } else {
            for (int i = 0, k = 1; i < v.length; i++, k *= 3)
                if (v[i] > 0)
                    code += k;
                else if (v[i] < 0)
                    code += 2 * k;
        }
        return code;
    }
    
    /*
    lookuptable for nodes of the slice/subset part odf the sliced simplex; an item {k,l} denotes a point on the [k,l] edge
    */

    public static final int[][][] ADDED_NODES
        = {
            {},
            {
                {}
            },
            {
                {}, {}, {0, 1}
            },
            {
                {}, {}, {}, {0, 1}, {0, 2}, {1, 2}
            },
            {
                {}, {}, {}, {}, {0, 1}, {0, 2}, {0, 3}, {1, 2}, {1, 3}, {2, 3}
            },};
    
    /*
    lookup table for vertices of slices for each slice code
    Original simplex vertices are followed by added nodes at simplex edges according to the addNodes lookup table
    */

    public static final int[][][] SLICE_VERTICES = {
            {
                {0}, {}, {}
            },
            { // node codes (0:0, 1:-, 2:+
                {0, 1}, {1}, {1}, //x0
                {0}, {}, {2}, //x1
                {0}, {2}, {} //x2
            },
            {
                {0, 1, 2}, {1, 2}, {1, 2}, //x00
                {0, 2}, {}, {2, 3}, //x10
                {0, 2}, {2, 3}, {}, //x20
                {0, 1}, {}, {1, 4}, //x01
                {}, {}, {3, 4}, //x11
                {0, 5}, {3, 5}, {4, 5}, //x21
                {0, 1}, {1, 4}, {}, //x02
                {0, 5}, {4, 5}, {3, 5}, //x12
                {}, {3, 4}, {}, //x22
            },
            {},
            {
                {}, {1, 2, 3}, {1, 2, 3}, //x000
                {0, 2, 3}, {}, {2, 3, 4}, //x100
                {0, 2, 3}, {2, 3, 4}, {}, //x200

                {0, 1, 3}, {}, {1, 3, 5}, //x010
                {}, {}, {3, 4, 5}, //x110
                {0, 3, 7}, {3, 4, 7}, {3, 5, 7}, //x210

                {0, 1, 3}, {1, 3, 5}, {}, //x020
                {0, 3, 7}, {3, 5, 7}, {3, 4, 7}, //x120
                {}, {3, 4, 5}, {}, //x220

                {0, 1, 2}, {}, {1, 2, 6}, //x001
                {}, {}, {2, 4, 6}, //x101
                {0, 2, 8}, {2, 4, 8}, {2, 6, 8}, //x201

                {}, {}, {1, 5, 6}, //x011
                {}, {}, {4, 5, 6}, //x111
                {0, 7, 8}, {4, 7, 8}, {5, 6, 8, 7}, //x211

                {0, 1, 9}, {1, 5, 9}, {0, 6, 9}, //x021
                {0, 7, 9}, {5, 7, 9}, {4, 6, 9, 7}, //x121
                {0, 8, 9}, {4, 5, 9, 8}, {6, 8, 9}, //x221

                {0, 1, 2}, {1, 2, 6}, {}, //x002
                {0, 2, 8}, {2, 6, 8}, {2, 4, 8}, //x102
                {}, {2, 4, 6}, {}, //x202

                {0, 1, 9}, {1, 6, 9}, {1, 5, 9}, //x012
                {0, 8, 9}, {6, 8, 9}, {4, 5, 9, 8}, //x112
                {0, 7, 9}, {4, 6, 9, 7}, {5, 7, 9}, //x212

                {}, {1, 5, 6}, {}, //x022
                {0, 7, 8}, {5, 6, 8, 7}, {4, 7, 8}, //x122
                {}, {4, 5, 6}, {} //x222
            }
        };

    public static final CellType[][] SLICE_TYPE
        = {
            {
                CellType.POINT, CellType.EMPTY, CellType.EMPTY
            },
            { // node codes (0:0, 1:-, 2:+
                // node codes (0:0, 1:-, 2:+
                CellType.SEGMENT, CellType.POINT, CellType.POINT, //x0
                CellType.POINT, CellType.EMPTY, CellType.POINT, //x1
                CellType.POINT, CellType.POINT, CellType.EMPTY //x2
            },
            {
                CellType.TRIANGLE, CellType.SEGMENT, CellType.SEGMENT, //x00
                CellType.SEGMENT, CellType.EMPTY, CellType.SEGMENT, //x10
                CellType.SEGMENT, CellType.SEGMENT, CellType.EMPTY, //x20
                CellType.SEGMENT, CellType.EMPTY, CellType.SEGMENT, //x01
                CellType.EMPTY, CellType.EMPTY, CellType.SEGMENT, //x11
                CellType.SEGMENT, CellType.SEGMENT, CellType.SEGMENT, //x21
                CellType.SEGMENT, CellType.SEGMENT, CellType.EMPTY, //x02
                CellType.SEGMENT, CellType.SEGMENT, CellType.SEGMENT, //x12
                CellType.EMPTY, CellType.SEGMENT, CellType.EMPTY, //x22
            },
            {},
            {
                CellType.EMPTY, CellType.TRIANGLE, CellType.TRIANGLE,//x000
                CellType.TRIANGLE, CellType.EMPTY, CellType.TRIANGLE,//x100
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.EMPTY, //x200

                CellType.TRIANGLE, CellType.EMPTY, CellType.TRIANGLE,//x010
                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE,//x110
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE,//x210

                CellType.TRIANGLE, CellType.TRIANGLE, CellType.EMPTY, //x020
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE,//x120
                CellType.EMPTY, CellType.TRIANGLE, CellType.EMPTY, //x220

                CellType.TRIANGLE, CellType.EMPTY, CellType.TRIANGLE, //x001
                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE, //x101
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE, //x201

                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE, //x011
                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE, //x111
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.QUAD, //x211

                CellType.TRIANGLE, CellType.TRIANGLE, CellType.QUAD, //x021
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.QUAD, //x121
                CellType.TRIANGLE, CellType.QUAD, CellType.TRIANGLE, //x221

                CellType.TRIANGLE, CellType.TRIANGLE, CellType.EMPTY, //x002
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE, //x102
                CellType.EMPTY, CellType.TRIANGLE, CellType.EMPTY, //x202

                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE, //x012
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.QUAD, //x112
                CellType.TRIANGLE, CellType.QUAD, CellType.TRIANGLE, //x212

                CellType.EMPTY, CellType.TRIANGLE, CellType.EMPTY, //x022
                CellType.TRIANGLE, CellType.QUAD, CellType.TRIANGLE, //x122
                CellType.EMPTY, CellType.TRIANGLE, CellType.EMPTY //x222
            }
        };

    
    public static final int[][][] PART_VERTICES
        = {
            {
                {0}, {}, {0}
            },
            { // node codes (0:0, 1:-, 2:+
                {0, 1}, {}, {0, 1}, //x0
                {}, {}, {0, 2}, //x1
                {0, 1}, {2, 1}, {0, 1} //x2
            },
            {
                {0, 1, 2}, {}, {0, 1, 2}, //x00
                {}, {}, {0, 2, 3}, //x10
                {0, 1, 2}, {1, 2, 3}, {0, 1, 2}, //x20
                {}, {}, {0, 1, 4}, //x01
                {}, {}, {0, 3, 4}, //x11
                {0, 1, 5}, {1, 3, 5}, {0, 1, 5, 4}, //x21
                {0, 1, 2}, {1, 2, 4}, {0, 1, 2}, //x02
                {0, 2, 5}, {2, 4, 5}, {0, 3, 5, 2}, //x12
                {0, 1, 2}, {1, 3, 4, 2}, {0, 1, 2}, //x22
            },
            {},
            {
                {0, 1, 2, 3}, {}, {0, 1, 2, 3}, //x000
                {}, {}, {0, 2, 3, 4}, //x100
                {0, 1, 2, 3}, {1, 2, 3, 4}, {0, 1, 2, 3}, //x200

                {}, {}, {0, 1, 3, 5}, //x010
                {}, {}, {0, 3, 4, 5}, //x110
                {0, 1, 3, 7}, {1, 3, 4, 7}, {0, 1, 7, 5, 3}, //x210

                {0, 1, 2, 3}, {1, 2, 3, 5}, {0, 1, 2, 3}, //x020
                {0, 2, 3, 7}, {2, 3, 5, 7}, {0, 2, 7, 4, 3}, //x120
                {0, 1, 2, 3}, {1, 2, 5, 4, 3}, {0, 1, 2, 3}, //x220

                {}, {}, {0, 1, 2, 6}, //x001
                {}, {}, {0, 2, 4, 6}, //x101
                {0, 1, 2, 8}, {1, 2, 4, 8}, {0, 1, 8, 6, 2}, //x201

                {}, {}, {0, 1, 5, 6}, //x011
                {}, {}, {0, 4, 5, 6}, //x111
                {0, 1, 7, 8}, {1, 4, 7, 8}, {0, 5, 6, 1, 7, 8}, //x211

                {0, 1, 2, 9}, {1, 2, 5, 9}, {0, 2, 9, 6, 1}, //x021
                {0, 2, 7, 9}, {2, 5, 7, 9}, {0, 4, 6, 2, 7, 9}, //x121
                {1, 2, 9, 8, 0}, {1, 4, 8, 2, 5, 9}, {0, 1, 2, 6, 8, 9}, //x221

                {0, 1, 2, 3}, {1, 2, 3, 6}, {0, 1, 2, 3}, //x002
                {0, 2, 3, 8}, {2, 3, 6, 8}, {0, 3, 8, 4, 2}, //x102
                {0, 1, 2, 3}, {1, 3, 6, 4, 2}, {0, 1, 2, 3}, //x202

                {0, 1, 3, 9}, {1, 3, 6, 9}, {0, 3, 9, 5, 1}, //x012
                {0, 3, 8, 9}, {3, 6, 8, 9}, {0, 4, 5, 3, 8, 9}, //x112
                {1, 3, 9, 7, 0}, {1, 4, 7, 3, 6, 9}, {0, 1, 3, 5, 7, 9}, //x212

                {0, 1, 2, 3}, {2, 3, 6, 5, 1}, {0, 1, 2, 3}, //x022
                {2, 3, 8, 7, 0}, {2, 5, 7, 3, 6, 8}, {0, 2, 3, 4, 7, 8}, //x122
                {0, 1, 2, 3}, {1, 2, 3, 4, 5, 6}, {0, 1, 2, 3} //x222
            }
        };

    public static final CellType[][] PART_TYPE
        = {
            {
                CellType.POINT, CellType.EMPTY, CellType.POINT
            },
            { // node codes (0:0, 1:-, 2:+
                // node codes (0:0, 1:-, 2:+
                CellType.SEGMENT, CellType.EMPTY, CellType.SEGMENT, //x0
                CellType.EMPTY, CellType.EMPTY, CellType.SEGMENT, //x1
                CellType.SEGMENT, CellType.SEGMENT, CellType.SEGMENT //x2
            },
            {
                CellType.TRIANGLE, CellType.EMPTY, CellType.TRIANGLE, //x00
                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE, //x10
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE, //x20
                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE, //x01
                CellType.EMPTY, CellType.EMPTY, CellType.TRIANGLE, //x11
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.QUAD, //x21
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.TRIANGLE, //x02
                CellType.TRIANGLE, CellType.TRIANGLE, CellType.QUAD, //x12
                CellType.TRIANGLE, CellType.QUAD, CellType.TRIANGLE, //x22
            },
            {},
            {
                CellType.TETRA, CellType.EMPTY, CellType.TETRA, //x000
                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x100
                CellType.TETRA, CellType.TETRA, CellType.TETRA, //x200

                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x010
                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x110
                CellType.TETRA, CellType.TETRA, CellType.PYRAMID,//x210

                CellType.TETRA, CellType.TETRA, CellType.TETRA, //x020
                CellType.TETRA, CellType.TETRA, CellType.PYRAMID,//x120
                CellType.TETRA, CellType.PYRAMID, CellType.TETRA, //x220

                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x001
                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x101
                CellType.TETRA, CellType.TETRA, CellType.PYRAMID,//x201

                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x011
                CellType.EMPTY, CellType.EMPTY, CellType.TETRA, //x111
                CellType.TETRA, CellType.TETRA, CellType.PRISM, //x211

                CellType.TETRA, CellType.TETRA, CellType.PYRAMID,//x021
                CellType.TETRA, CellType.TETRA, CellType.PRISM, //x121
                CellType.PYRAMID, CellType.PRISM, CellType.PRISM, //x221

                CellType.TETRA, CellType.TETRA, CellType.TETRA, //x002
                CellType.TETRA, CellType.TETRA, CellType.PYRAMID,//x102
                CellType.TETRA, CellType.PYRAMID, CellType.TETRA, //x202

                CellType.TETRA, CellType.TETRA, CellType.PYRAMID,//x012
                CellType.TETRA, CellType.TETRA, CellType.PRISM, //x112
                CellType.PYRAMID, CellType.PRISM, CellType.PRISM, //x212

                CellType.TETRA, CellType.PYRAMID, CellType.TETRA, //x022
                CellType.PYRAMID, CellType.PRISM, CellType.PRISM, //x122
                CellType.TETRA, CellType.PRISM, CellType.TETRA //x222
            }
        };

    public static CellType getSliceType(CellType cellType, float[] vals)
    {
        return SLICE_TYPE[cellType.getValue()][simplexCode(vals)];
    }

    public static int[] getSliceNodes(CellType cellType, float[] vals)
    {
        return SLICE_VERTICES[cellType.getValue()][simplexCode(vals)];
    }

    public static CellType getSubcellType(CellType cellType, float[] vals, boolean above)
    {
        return PART_TYPE[cellType.getValue()][simplexCode(vals, above)];
    }

    public static CellType getSubcellType(CellType cellType, float[] vals, int position)
    {
        return position == 0 ?
               SLICE_TYPE[cellType.getValue()][simplexCode(vals)] :
               PART_TYPE[cellType.getValue()][simplexCode(vals, position > 0)];
    }

    public static int[] getSubcellNodes(CellType cellType, float[] vals, boolean above)
    {
        return PART_VERTICES[cellType.getValue()][simplexCode(vals, above)];
    }

    public static int[] getSubcellNodes(CellType cellType, float[] vals, int position)
    {
        return position == 0 ?
               SLICE_VERTICES[cellType.getValue()][simplexCode(vals)] :
               PART_VERTICES[cellType.getValue()][simplexCode(vals, position > 0)];
    }
}