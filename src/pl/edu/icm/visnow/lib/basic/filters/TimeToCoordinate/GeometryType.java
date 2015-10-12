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

package pl.edu.icm.visnow.lib.basic.filters.TimeToCoordinate;


    
/**
 *
 * @author know
 */


public enum GeometryType{
    NORMAL {
        
            public int getValue()
            {
                return 0;
            }

            @Override
            public String toString()
            {
                return "normal";
            }
        }, 
    X_AXIS_ABSOLUTE {
            public int getValue()
            {
                return 1;
            }

            @Override
            public String toString()
            {
                return "x absolute";
            }
        }, 
    X_AXIS_RELATIVE {
            public int getValue()
            {
                return 2;
            }

            @Override
            public String toString()
            {
                return "x relative";
            }
        },
    Y_AXIS_ABSOLUTE {
            public int getValue()
            {
                return 3;
            }

            @Override
            public String toString()
            {
                return "y absolute";
            }
        }, 
    Y_AXIS_RELATIVE {
            public int getValue()
            {
                return 4;
            }

            @Override
            public String toString()
            {
                return "y relative";
            }
        },
    Z_AXIS_ABSOLUTE {
            public int getValue()
            {
                return 5;
            }

            @Override
            public String toString()
            {
                return "z absolute";
            }
        }, 
    Z_AXIS_RELATIVE {
            public int getValue()
            {
                return 6;
            }

            @Override
            public String toString()
            {
                return "z relative";
            }
        };
    /**
     * Returns the array type corresponding to a given value.
     * <p>
     * @param value value of an array type.
     * <p>
     * @return array type corresponding to a given value
     */
    public static GeometryType getType(int value)
    {
        switch (value) {
            case 0:
                return NORMAL;
            case 1:
                return X_AXIS_ABSOLUTE;
            case 2:
                return X_AXIS_RELATIVE;
            case 3:
                return Y_AXIS_ABSOLUTE;
            case 4:
                return Y_AXIS_RELATIVE;
            case 5:
                return Z_AXIS_ABSOLUTE;
            case 6:
                return Z_AXIS_RELATIVE;
            default:
                return NORMAL;
        }
    }

}
