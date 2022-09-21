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

package org.visnow.vn.lib.basic.filters.AreaStatistics;

import java.util.Vector;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.gui.widgets.RunButton.RunState;
import static org.visnow.vn.gui.widgets.RunButton.RunState.NO_RUN;

/**
 *
 * @author Marcin Szpak, University of Warsaw, ICM
 */
public class AreaStatisticsShared
{
    public enum Statistics {BASE_STATS, BOX_PLOT_DATA, HISTOGRAM, SKIP_FIRST_BIN};

    public static final String MAP_STRING =                  "map componennt";
    public static final String INTERNALMAP_STRING =          "internal map componennt";
    public static final String STATISTICS_STRING =           "computed component statistics";
    public static final String COMPUTE_FULLY_STRING =        "compute all timesteps";
    public static final String HISTOGRAM_BINS_STRING =       "histogram bins";
    public static final String EXACT_MEDIAN_STRING =         "exact median";
    public static final String RUNNING_MESSAGE_STRING =      "Running message";
    public static final String META_MAPS_STRING =            "META map names";
    public static final String META_INTERNAL_MAPS_STRING =   "META internal map names";
    public static final String META_COMPONENT_NAMES_STRING = "META component names";

    //Parameter names + specification
    public static final ParameterName<String>         MAP =                         new ParameterName<>(MAP_STRING);
    public static final ParameterName<Boolean>        INTERNAL_MAP =                new ParameterName<>(INTERNALMAP_STRING);
    public static final ParameterName<Boolean>        COMPUTE_FULLY =               new ParameterName<>(COMPUTE_FULLY_STRING);
    public static final ParameterName<boolean[][]>    STATISTICS =                  new ParameterName<>(STATISTICS_STRING);
    public static final ParameterName<Integer>        HISTOGRAM_BINS =              new ParameterName<>(HISTOGRAM_BINS_STRING);
    public static final ParameterName<Boolean>        EXACT_MEDIAN =                new ParameterName<>(EXACT_MEDIAN_STRING);
    public static final ParameterName<RunState>       RUNNING_MESSAGE =             new ParameterName<>(RUNNING_MESSAGE_STRING);
    public static final ParameterName<Vector<DataArraySchema>> META_MAPS =          new ParameterName<>(META_MAPS_STRING);
    public static final ParameterName<Vector<DataArraySchema>> META_INTERNAL_MAPS = new ParameterName<>(META_INTERNAL_MAPS_STRING);
    public static final ParameterName<String[]>       META_COMPONENT_NAMES =        new ParameterName<>(META_COMPONENT_NAMES_STRING);

    public static final Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(META_MAPS, new Vector<>()),
            new Parameter<>(META_INTERNAL_MAPS, new Vector<>()),
            new Parameter<>(META_COMPONENT_NAMES, new String[]{}),
            new Parameter<>(MAP, null),
            new Parameter<>(INTERNAL_MAP, false),
            new Parameter<>(STATISTICS, new boolean[][]{}),
            new Parameter<>(HISTOGRAM_BINS, 10),
            new Parameter<>(COMPUTE_FULLY, true),
            new Parameter<>(EXACT_MEDIAN, false),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN)
        };
    }
}
