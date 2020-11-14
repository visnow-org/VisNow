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

package org.visnow.vn.lib.basic.mappers.CityPlot;

import org.visnow.jscic.RegularFieldSchema;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class CityPlotShared
{

    private static final String COMPONENT_STRING =     "component";
    private static final String SCALE_STRING =         "scale";
    private static final String X_COMPONENT_STRING =   "x box component";
    private static final String Y_COMPONENT_STRING =   "y box component";
    private static final String X_RANGE_STRING =       "x box range";
    private static final String Y_RANGE_STRING =       "y box range";
    private static final String ZERO_BASED_STRING =    "zeroBased";
    private static final String GLOBAL_RANGE_STRING =  "global";
    private static final String UPDATING_STRING =      "updating";
    private static final String ADJUSTING_STRING =     "adjusting";

    public static final ParameterName<ComponentFeature> COMPONENT =   new ParameterName<>(COMPONENT_STRING);
    public static final ParameterName<Float> SCALE =                  new ParameterName<>(SCALE_STRING);
    public static final ParameterName<ComponentFeature> X_COMPONENT = new ParameterName<>(X_COMPONENT_STRING);
    public static final ParameterName<float[]> X_RANGE =              new ParameterName<>(X_RANGE_STRING);
    public static final ParameterName<ComponentFeature> Y_COMPONENT = new ParameterName<>(Y_COMPONENT_STRING);
    public static final ParameterName<float[]> Y_RANGE =              new ParameterName<>(Y_RANGE_STRING);
    public static final ParameterName<Boolean> GLOBAL_RANGE =         new ParameterName<>(GLOBAL_RANGE_STRING);
    public static final ParameterName<Boolean> ZERO_BASED =           new ParameterName<>(ZERO_BASED_STRING);
    public static final ParameterName<Boolean> ADJUSTING =            new ParameterName<>(ADJUSTING_STRING);
    public static final ParameterName<Boolean> UPDATING =             new ParameterName<>(UPDATING_STRING);

    public static final ParameterName<RegularFieldSchema> META_FIELD_SCHEMA = new ParameterName("META field schema");

}
