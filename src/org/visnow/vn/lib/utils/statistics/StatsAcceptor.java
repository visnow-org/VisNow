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
package org.visnow.vn.lib.utils.statistics;

import java.util.function.Predicate;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.jscic.dataarrays.DataArrayType;

/**
 *
 * @author know
 */
public class StatsAcceptor
{
    public static Predicate<DataArraySchema> statsAcceptor =
        daSchema ->
        {
            if (!daSchema.isNumeric() || daSchema.getType() == DataArrayType.FIELD_DATA_COMPLEX)
                return false;
            String[] uData = daSchema.getUserData();
            if (uData == null|| uData.length < 3 || !uData[0].equalsIgnoreCase("statistics") ||
                daSchema.getVectorLength() < 2 || daSchema.getVectorLength() != uData.length - 1)
                return false;
            boolean minPos = false;
            boolean maxPos = false;
            boolean avgPos = false;
            boolean sigmaPos = false;
            boolean q1Pos = false;
            boolean medPos = false;
            boolean q3Pos = false;
            for (int i = 1; i < uData.length; i++)
                switch (uData[i]) {
                    case "min":
                        minPos   = true;
                        break;
                    case "max":
                        maxPos   = true;
                        break;
                    case "avg":
                        avgPos   = true;
                        break;
                    case "sigma":
                        sigmaPos = true;
                        break;
                    case "q1":
                        q1Pos    = true;
                        break;
                    case "med":
                        medPos   = true;
                        break;
                    case "q3":
                        q3Pos    = true;
                        break;
                }
            return minPos && maxPos && (avgPos && sigmaPos || q1Pos && medPos && q3Pos);
        };
}
