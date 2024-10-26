/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.utils.WindowedGraphsUtils;

import java.awt.Color;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.lib.utils.graphing.DisplayedData;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class WindowedGraphShared extends Parameters
{
    public static final  Color[] DEFAULT_COLORS = new Color[]{
        new Color(1.f, .5f, .5f), new Color(1.f, 1.f, .5f), new Color(.5f, 1.f, .5f),
        new Color(.5f, 1.f, 1.f), new Color(.5f, .5f, 1.f), new Color(1.f, .5f, 1.f),
        new Color(.8f, .8f, .8f)};

    public static final String EXTENTS_STRING =               "extents";
    public static final String KEEP_PREFERRED_RANGES_STRING = "keep preferred ranges";
    public static final String TITLE_STRING =                 "title";
    public static final String SHOW_TITLE_IN_FRAME_STRING =   "show title in frame";
    public static final String DATA_STRING =                  "data";
    public static final String COMMON_RANGE_STRING =          "common range";
    public static final String REFRESH_STRING =               "refresh";
    public static final String ORIENTATION_STRING =           "orientation";
    public static final String ARGUMENT_STRING =              "argument";
    public static final String ARGUMENT_RANGE_STRING =        "argument range";
    public static final String VALUE_RANGE_STRING =           "value range";
    public static final String TIME_STRING =                  "time";
    public static final String POINT_CLOUD_STRING =           "point cloud";
    
    

    public static final  ParameterName<String>          TITLE =                 new ParameterName<>(TITLE_STRING);
    public static final  ParameterName<Boolean>         SHOW_TITLE_IN_FRAME =   new ParameterName<>(SHOW_TITLE_IN_FRAME_STRING);
    public static final  ParameterName<String>          ARGUMENT =              new ParameterName<>(ARGUMENT_STRING);
    public static final  ParameterName<float[]>         ARGUMENT_RANGE =        new ParameterName<>(ARGUMENT_RANGE_STRING);
    public static final  ParameterName<DisplayedData[]> DATA =                  new ParameterName<>(DATA_STRING);
    public static final  ParameterName<Boolean>         COMMON_RANGE =          new ParameterName<>(COMMON_RANGE_STRING);
    public static final  ParameterName<Boolean>         KEEP_PREFERRED_RANGES = new ParameterName<>(KEEP_PREFERRED_RANGES_STRING);
    public static final  ParameterName<float[]>         VALUE_RANGE =           new ParameterName<>(VALUE_RANGE_STRING);
    public static final  ParameterName<Float>           TIME =                  new ParameterName<>(TIME_STRING);
    public static final  ParameterName<Boolean>         POINT_CLOUD =           new ParameterName<>(POINT_CLOUD_STRING);
    public static final  ParameterName<Boolean>         ORIENTATION =           new ParameterName<>(ORIENTATION_STRING);
    public static final  ParameterName<Boolean>         REFRESH =               new ParameterName<>(REFRESH_STRING);

    public static Parameter[] createDefaultParameters()
        {
        return  new Parameter[]{
                new Parameter<>(TITLE, ""),
                new Parameter<>(SHOW_TITLE_IN_FRAME, false),
                new Parameter<>(ARGUMENT, ""),
                new Parameter<>(ARGUMENT_RANGE, new float[2]),
                new Parameter<>(DATA, new DisplayedData[0]),
                new Parameter<>(COMMON_RANGE, false),
                new Parameter<>(KEEP_PREFERRED_RANGES, false),
                new Parameter<>(VALUE_RANGE, new float[2]),
                new Parameter<>(TIME, 0f),
                new Parameter<>(POINT_CLOUD, false),
                new Parameter<>(ORIENTATION, false),
                new Parameter<>(REFRESH, false)
            };
        }
}
























