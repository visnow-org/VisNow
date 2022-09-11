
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


package org.visnow.vn.lib.utils.field;

import java.util.Arrays;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;

/**
 *
 * @author know
 */
public class FieldStructureCompatible 
{
    public static boolean isCellSetCompatible(CellSet s1, CellSet s2)
    {
        if (s1.getNCells() != s2.getNCells())
            return false;
        for (int i = 0; i < s1.getCellArrays().length; i++) {
            CellArray ca1 = s1.getCellArrays()[i];
            CellArray ca2 = s2.getCellArrays()[i];
            if (ca1 == null && ca2 == null)
                continue;
            if (ca1 == null && ca2 != null || ca1 != null && ca2 == null)
                return false;
            int[] na1 = ca1.getNodes();
            int[] na2 = ca2.getNodes();
            if (na1 == null && na2 == null)
                continue;
            if (na1 == null && na2 != null || na1 != null && na2 == null)
                return false;
            if (!Arrays.equals(na1, na2))
                return false;
        }
        return true;
    }
    
    public static boolean isStructureCompatible(Field f1, Field f2)
    {
        if (f1 == null && f2 == null)
            return true;
        if (f1 == null || f2 == null)
            return false;
        if (f1.getType() != f2.getType() || f1.getNNodes() != f2.getNNodes())
            return false;
        switch (f1.getType()) {
            case FIELD_POINT:
                return true;
            case FIELD_REGULAR:
                return Arrays.equals(((RegularField)f1).getDims(), 
                                     ((RegularField)f2).getDims());
            case FIELD_IRREGULAR:
                IrregularField irf1 = (IrregularField)f1; 
                IrregularField irf2 = (IrregularField)f2; 
                if (irf1.getNCellSets() != irf2.getNCellSets())
                    return false;
                for (int i = 0; i < irf1.getNCellSets(); i++)
                    if (!isCellSetCompatible(irf1.getCellSet(i), irf2.getCellSet(i)))
                        return false;
                return true;
        }
        return false;
    }

    private FieldStructureCompatible() 
    {
    }
    
}
