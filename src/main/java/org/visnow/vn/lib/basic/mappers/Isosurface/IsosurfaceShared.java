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

package org.visnow.vn.lib.basic.mappers.Isosurface;

import java.util.ArrayList;
import java.util.List;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.gui.widgets.RunButton;
import static org.visnow.vn.gui.widgets.RunButton.RunState.RUN_DYNAMICALLY;
import org.visnow.vn.lib.gui.ComponentBasedUI.array.ComponentValuesArray;
import org.visnow.vn.lib.gui.DownsizeUIShared;
import org.visnow.vn.lib.gui.cropUI.CropUIShared;

/**
 *
 * @author Marcin Szpak, University of Warsaw, ICM
 */
public class IsosurfaceShared
{
    public static final String THRESHOLDS_STRING           = "Thresholds";
    public static final String CROP_STRING                 = "crop params";
    public static final String DOWN_STRING                 = "down params";
    public static final String SMOOTHING_STEP_COUNT_STRING = "mesh smoothing steps";
    public static final String COMPUTE_UNCERTAINTY_STRING  = "Uncertainty component generation";
    public static final String CELLSET_SEPARATION_STRING   = "Isosurfaces as separate cell sets";
    public static final String GRID_STRING                 = "Create grid lines";
    public static final String TIME_STRING                 = "Selected time";
    public static final String RUNNING_MESSAGE_STRING      = "Running message";
    public static final String REGULAR_INPUT_STRING        = "regular infield";
    public static final String INFIELD_TIME_RANGE_STRING   = "infield time range";


    public static final ParameterName<ComponentValuesArray> THRESHOLDS    = new ParameterName<>(THRESHOLDS_STRING);
    public static final ParameterName<Parameters> CROP_PARAMS             = new ParameterName<>(CROP_STRING);
    public static final ParameterName<Parameters> DOWN_PARAMS             = new ParameterName<>(DOWN_STRING);
    public static final ParameterName<Integer> SMOOTHING_STEP_COUNT       = new ParameterName<>(SMOOTHING_STEP_COUNT_STRING);
    public static final ParameterName<Boolean> COMPUTE_UNCERTAINTY        = new ParameterName<>(COMPUTE_UNCERTAINTY_STRING);
    public static final ParameterName<Boolean> CELLSET_SEPARATION         = new ParameterName<>(CELLSET_SEPARATION_STRING);
    public static final ParameterName<Boolean> GRID                       = new ParameterName<>(GRID_STRING);
    public static final ParameterName<Float> TIME                         = new ParameterName<>(TIME_STRING);
    public static final ParameterName<RunButton.RunState> RUNNING_MESSAGE = new ParameterName<>(RUNNING_MESSAGE_STRING);
    public static final ParameterName<Boolean> META_REGULAR_INPUT         = new ParameterName<>(REGULAR_INPUT_STRING);
    public static final ParameterName<float[]> META_TIME_RANGE            = new ParameterName<>(INFIELD_TIME_RANGE_STRING);

    public static List<Parameter> createDefaultParametersAsList()
    {
        return new ArrayList<Parameter>()
        {
            {
                add(new Parameter<>(THRESHOLDS, new ComponentValuesArray().preferredCount(1).startSingle(true)));
                add(new Parameter<>(CROP_PARAMS, new Parameters(CropUIShared.createDefaultParameters())));
                add(new Parameter<>(DOWN_PARAMS, new Parameters(DownsizeUIShared.createDefaultParameters())));
                add(new Parameter<>(SMOOTHING_STEP_COUNT, 0));
                add(new Parameter<>(COMPUTE_UNCERTAINTY, false));
                add(new Parameter<>(CELLSET_SEPARATION, false));
                add(new Parameter<>(GRID, false));
                add(new Parameter<>(TIME, 0f));
                add(new Parameter<>(RUNNING_MESSAGE, RUN_DYNAMICALLY));
                add(new Parameter<>(META_REGULAR_INPUT, true));
                add(new Parameter<>(META_TIME_RANGE, new float[]{0, 0}));
            }
        };
    }


    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]
        {
            new Parameter<>(THRESHOLDS, new ComponentValuesArray().preferredCount(1).startSingle(true)),
            new Parameter<>(CROP_PARAMS, new Parameters(CropUIShared.createDefaultParameters())),
            new Parameter<>(DOWN_PARAMS, new Parameters(DownsizeUIShared.createDefaultParameters())),
            new Parameter<>(SMOOTHING_STEP_COUNT, 0),
            new Parameter<>(COMPUTE_UNCERTAINTY, false),
            new Parameter<>(CELLSET_SEPARATION, false),
            new Parameter<>(GRID, false),
            new Parameter<>(TIME, 0f),
            new Parameter<>(RUNNING_MESSAGE, RUN_DYNAMICALLY),
            new Parameter<>(META_REGULAR_INPUT, true),
            new Parameter<>(META_TIME_RANGE, new float[]{0, 0}),
        };
    }
}
