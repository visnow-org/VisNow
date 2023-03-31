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

package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.Color;
import org.visnow.jscic.DataContainer;
import org.visnow.jscic.dataarrays.DataArray;

/**
 *
 * @author know
 */
public class FieldDisplayParams
{
    
    protected static Color[] defaultColors = new Color[]{
        new Color(1.f, .5f, .5f), new Color(1.f, 1.f, .5f), new Color(.5f, 1.f, .5f),
        new Color(.5f, 1.f, 1.f), new Color(.5f, .5f, 1.f), new Color(1.f, .5f, 1.f),
        new Color(.8f, .8f, .8f)};
    
    public final ComponentDisplayParams[] dynamicParams;
    public final ComponentDisplayParams[] staticParams;
    
    public FieldDisplayParams(DataContainer in)
    {
        int ns = 0, nd = 0;
        for (DataArray cmp : in.getComponents()) 
            if (cmp.isNumeric()) {
                if (cmp.isTimeDependant())
                    nd += 1;
                else
                    ns += 1;
            }
        dynamicParams = new ComponentDisplayParams[nd];
        staticParams =  new ComponentDisplayParams[ns];
        
        nd = ns = 0;
        for (DataArray cmp : in.getComponents()) {
            if (cmp.isNumeric() && cmp.isTimeDependant()) {
                dynamicParams[nd] = new ComponentDisplayParams(cmp);
                dynamicParams[nd].setColor(defaultColors[nd % defaultColors.length]);
                nd += 1;
            }
            if (cmp.isNumeric() && !cmp.isTimeDependant()) {
                staticParams[ns] = new ComponentDisplayParams(cmp);
                staticParams[ns].setColor(defaultColors[ns % defaultColors.length]);
                ns += 1;
            }
        }
    }
    
}
