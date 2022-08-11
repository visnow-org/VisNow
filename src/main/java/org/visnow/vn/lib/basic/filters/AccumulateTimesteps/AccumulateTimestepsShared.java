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
package org.visnow.vn.lib.basic.filters.AccumulateTimesteps;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.lib.utils.field.MergeTimesteps.Action;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class AccumulateTimestepsShared
{

    public static final String RESET_STRING =          "reset";
    public static final String ACCUMULATE_STRING =     "accumulate";
    public static final String PAUSE_STRING =          "pause";
    public static final String TIME_INCREMENT_STRING = "time increment";
    public static final String ITEMS_STRING =          "items";
    public static final String ACTIONS_STRING =        "actions";
    public static final String TO_CLIPBOARD_STRING =   "copy to clipboard";

    public static final ParameterName<Boolean>  RESET =             new ParameterName<>(RESET_STRING);
    public static final ParameterName<Boolean>  ACCUMULATE_INPUTS = new ParameterName<>(ACCUMULATE_STRING);
    public static final ParameterName<Boolean>  PAUSE =             new ParameterName<>(PAUSE_STRING);
    public static final ParameterName<Float>    TIME_INCREMENT =    new ParameterName<>(TIME_INCREMENT_STRING);
    public static final ParameterName<String[]> ITEMS =             new ParameterName<>(ITEMS_STRING);
    public static final ParameterName<Action[]> ACTIONS =           new ParameterName<>(ACTIONS_STRING);
    public static final ParameterName<Boolean>  TO_CLIPBOARD =      new ParameterName<>(TO_CLIPBOARD_STRING);

    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]
        {
            new Parameter<>(RESET, false),
            new Parameter<>(ACCUMULATE_INPUTS, false),
            new Parameter<>(PAUSE, false),
            new Parameter<>(TIME_INCREMENT, 1f),
            new Parameter<>(ITEMS, new String[0]),
            new Parameter<>(ACTIONS, new Action[0]),
            new Parameter<>(TO_CLIPBOARD, false),
        };
    }

}
