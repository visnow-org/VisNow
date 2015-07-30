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
package pl.edu.icm.visnow.viscript.types;

/**
 * @author Michał Łyczek (lyczek@icm.edu.pl)
 * University of Warsaw, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class VNScriptRange
{

    public final VNScriptRangeType type;
    public final VNScriptExpr[] ranges;

    public VNScriptRange(VNScriptRangeType type, VNScriptExpr... ranges)
    {
        this.type = type;
        this.ranges = ranges;
    }

    public boolean isSingle()
    {
        return type == VNScriptRangeType.SINGLE;
    }

    public String getLeftRangeLimit()
    {
        return ranges[0].toString();
    }

    public String getRightRangeLimit()
    {
        String rightRange = "";

        if (type == VNScriptRangeType.LEFT) {
            rightRange = String.format("_$ident$_dims_$dim$ - %s", ranges[0].toString());
        } else if (type == VNScriptRangeType.BOTH) {
            rightRange = String.format("%s - %s", ranges[1].toString(), ranges[0].toString());
        } else if (type == VNScriptRangeType.RIGHT) {
            rightRange = String.format("%s", ranges[0].toString());
        } else if (type == VNScriptRangeType.ALL) {
            rightRange = String.format("_$ident$_dims_$dim$");
        }
        return rightRange;
    }
}
