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
 
package org.visnow.vn.lib.utils.flowVisualizationUtils;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;

import org.visnow.vn.gui.widgets.RunButton;
import static org.visnow.vn.gui.widgets.RunButton.RunState.RUN_DYNAMICALLY;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl),
 * Warsaw University, Interdisciplinary Centre for Mathematical and Computational Modelling
 */

public class StreamlinesShared
{
    
    public static final int NO_ANIMATION     = 0;
    public static final int STREAM_ANIMATION = 1;
    public static final int GLYPH_ANIMATION  = 2;
    // Specifications for parameters:
    
    public static final String COMPONENT_STRING           = "Component (vector)"; 
    public static final String STEP_STRING                = "Step"; 
    public static final String STEPS_FORWARD_STRING       = "Steps forward"; 
    public static final String STEPS_BACKWARD_STRING      = "Steps backward"; 
    public static final String RUNNING_MESSAGE_STRING     = "Running message"; 
    public static final String ANIMATION_TYPE_STRING      = "animation type"; 
    public static final String COMPUTE_PERIODICITY_STRING = "compute periodicity index"; 
    public static final String SETTING_SEED_POINTS_STRING = "setting seed points";
    
    public static final ParameterName<ComponentFeature> COMPONENT = new ParameterName<>(COMPONENT_STRING);
    public static final ParameterName<Float> STEP = new ParameterName<>(STEP_STRING);
    public static final ParameterName<Integer> NUM_STEPS_FORWARD = new ParameterName<>(STEPS_FORWARD_STRING);
    public static final ParameterName<Integer> NUM_STEPS_BACKWARD = new ParameterName<>(STEPS_BACKWARD_STRING);
    public static final ParameterName<RunButton.RunState> RUNNING_MESSAGE = new ParameterName<>(RUNNING_MESSAGE_STRING);
    public static final ParameterName<Integer> ANIMATION_TYPE = new ParameterName<>(ANIMATION_TYPE_STRING);
    public static final ParameterName<Boolean> COMPUTE_PERIODICITY = new ParameterName<>(COMPUTE_PERIODICITY_STRING);
    public static final ParameterName<Boolean> SETTING_SEED_POINTS = new ParameterName<>(SETTING_SEED_POINTS_STRING);

    public static Parameter[] createDefaultParameters()
    {
       return  new Parameter[]{
            new Parameter<>(COMPONENT, new ComponentFeature(sch -> true)),
            new Parameter<>(STEP, 0.002f),
            new Parameter<>(NUM_STEPS_FORWARD, 200),
            new Parameter<>(NUM_STEPS_BACKWARD, 0),
            new Parameter<>(RUNNING_MESSAGE, RUN_DYNAMICALLY),
            new Parameter<>(COMPUTE_PERIODICITY, false),
            new Parameter<>(SETTING_SEED_POINTS, true),
            new Parameter<>(ANIMATION_TYPE, 0)
        };
    }// Meta-parameters:
    
    //not-empty array of unique, non-empty strings
//    public static final ParameterName<float[]> META_PREFERRED_STEPS = new ParameterName<>("(META) Preferred steps");
}
