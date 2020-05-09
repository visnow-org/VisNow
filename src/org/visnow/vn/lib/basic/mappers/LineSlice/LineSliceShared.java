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

package org.visnow.vn.lib.basic.mappers.LineSlice;

import org.visnow.vn.engine.core.ParameterName;

/**
 *
 * @author Marcin Szpak, University of Warsaw, ICM
 */
public class LineSliceShared
{
    enum Axis
    {
        I, J, K
    }

    //Parameter names + specification. SPECIFICATION CONSTRAINTS ARE NOT TESTED IN LOGIC!
    //
    //Specification:
    //>=0 <META_FIELD_DIMENSION_LENGTHS[0]
    static final ParameterName<Integer> I_AXIS_VALUE = new ParameterName<>("I axis value");
    //>=0 <META_FIELD_DIMENSION_LENGTHS[1]
    static final ParameterName<Integer> J_AXIS_VALUE = new ParameterName<>("J axis value");
    //>=0 <META_FIELD_DIMENSION_LENGTHS[2]
    static final ParameterName<Integer> K_AXIS_VALUE = new ParameterName<>("K axis value");
    //>=0 <META_FIELD_DIMENSION_LENGTHS.length
    static final ParameterName<Axis> SELECTED_AXIS = new ParameterName<>("Selected axis");
    static final ParameterName<Boolean> RECALCULATE_MIN_MAX = new ParameterName<>("Recalculate min max");

    //META PARAMETERS: (data that should be not set in GUI nor passed from GUI to logic)    
    //array of integers, length: 2 or 3, values >=2
    static final ParameterName<int[]> META_FIELD_DIMENSION_LENGTHS = new ParameterName("META dimension lengths");
}
