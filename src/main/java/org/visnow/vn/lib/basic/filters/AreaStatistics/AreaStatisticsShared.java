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

package org.visnow.vn.lib.basic.filters.AreaStatistics;

import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.gui.widgets.RunButton.RunState;
import static org.visnow.vn.gui.widgets.RunButton.RunState.NO_RUN;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import org.visnow.jscic.utils.CategoryTypeTest;

/**
 *
 * @author Marcin Szpak, University of Warsaw, ICM
 */
public class AreaStatisticsShared
{
    public enum Statistics {BASE_STATS, BOX_PLOT_DATA, HISTOGRAM, SKIP_FIRST_BIN};

    public static final String MAP_STRING =                  "map";
    public static final String INTERNAL_MAP_STRING =         "internal map";
    public static final String USE_INTERNAL_MAP_STRING =     "use internal map";
    public static final String STATISTICS_STRING =           "computed component statistics";
    public static final String COMPUTE_FULLY_STRING =        "compute all timesteps";
    public static final String HISTOGRAM_THRS_STRING =       "histogram thresholds";
    public static final String EXACT_MEDIAN_STRING =         "exact median";
    public static final String RUNNING_MESSAGE_STRING =      "Running message";
    public static final String META_COMPONENTS_STRING =      "META components";

    //Parameter names + specification
    // chooser for map component from the map field
    public static final ParameterName<ComponentFeature>  MAP =                  new ParameterName<>(MAP_STRING);
    // chooser for map component from the data field
    public static final ParameterName<ComponentFeature>  INTERNAL_MAP =         new ParameterName<>(INTERNAL_MAP_STRING);
    // force map component from the data field even if valid map field is present
    public static final ParameterName<Boolean>           USE_INTERNAL_MAP =     new ParameterName<>(USE_INTERNAL_MAP_STRING);
    // compute for all timesteps
    public static final ParameterName<Boolean>           COMPUTE_FULLY =        new ParameterName<>(COMPUTE_FULLY_STRING);
    // compute extents for components (compute base statistics/compute quantiles/compute histogram
    public static final ParameterName<boolean[][]>       STATISTICS =           new ParameterName<>(STATISTICS_STRING);
    // histogram bin thresholds for components
    public static final ParameterName<float[][]>         HISTOGRAM_THRS =       new ParameterName<>(HISTOGRAM_THRS_STRING);
    // compute exact median (up to 2 * longer than approximate computation up to 1/1000 of values range
    public static final ParameterName<Boolean>           EXACT_MEDIAN =         new ParameterName<>(EXACT_MEDIAN_STRING);
    // run button activated
    public static final ParameterName<RunState>          RUNNING_MESSAGE =      new ParameterName<>(RUNNING_MESSAGE_STRING);
    // active components (scalar real numeric
    public static final ParameterName<DataArraySchema[]> META_COMPONENTS =      new ParameterName<>(META_COMPONENTS_STRING);

    public static final Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(MAP, new ComponentFeature(sch -> CategoryTypeTest.isMapDataSchema(sch))),
            new Parameter<>(INTERNAL_MAP, new ComponentFeature(sch -> CategoryTypeTest.isMapDataSchema(sch))),
            new Parameter<>(USE_INTERNAL_MAP, false),
            new Parameter<>(STATISTICS, new boolean[][]{}),
            new Parameter<>(HISTOGRAM_THRS, new float[][]{}),
            new Parameter<>(COMPUTE_FULLY, true),
            new Parameter<>(EXACT_MEDIAN, false),
            new Parameter<>(META_COMPONENTS, new DataArraySchema[]{}),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN)
        };
    }
}
