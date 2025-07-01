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

package org.visnow.vn.lib.utils.statistics;

import java.awt.Color;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;

/**
 *
 * @author Piotr Wendykier, University of Warsaw, ICM
 */
public class BoxPlotShared
{
    public enum Orientation {VERTICAL, HORIZONTAL};
    public enum CountInterpretation {LINEAR, LOGARITHMIC, CONSTANT};

    public static final String COMPONENT_STRING =            "component";
    public static final String DOWNSIZE_STRING =             "downsize";
    public static final String SCALE_STRING =                "scale";
    public static final String HSCALE_STRING =               "horizontal scale";
    public static final String COUNT_INTERPRETATION_STRING = "width by count log";
    public static final String ZERO_BASED_STRING =           "zeroBased";
    public static final String COLOR_STRING =                "color";
    public static final String FILL_COLOR_STRING =           "fill color";
    public static final String FONT_PARAMS_STRING =          "font params";
    public static final String DRAW_VALS_STRING =            "draw values";
    public static final String ORIENTATION_STRING =          "orientation";
    public static final String LINE_WIDTH_STRING =           "line width";
    public static final String FORMAT_STRING =               "format";
    public static final String FONT_SIZE_STRING =            "font size";
    public static final String UPDATING_STRING =             "updating";
    public static final String ADJUSTING_STRING =            "adjusting";
    public static final String META_COMPONENTS_STRING =      "components";

    public static final ParameterName<Integer> COMPONENT =                        new ParameterName<>(COMPONENT_STRING);
    public static final ParameterName<DownsizeParams> DOWNSIZE =                  new ParameterName<>(DOWNSIZE_STRING);
    public static final ParameterName<Float> SCALE =                              new ParameterName<>(SCALE_STRING);
    public static final ParameterName<Float> HSCALE =                             new ParameterName<>(HSCALE_STRING);
    public static final ParameterName<CountInterpretation> COUNT_INTERPRETATION = new ParameterName<>(COUNT_INTERPRETATION_STRING);
    public static final ParameterName<Boolean> ZERO_BASED =                       new ParameterName<>(ZERO_BASED_STRING);
    public static final ParameterName<Color> BOX_COLOR =                          new ParameterName<>(COLOR_STRING);
    public static final ParameterName<Color> FILL_COLOR =                         new ParameterName<>(FILL_COLOR_STRING);
    public static final ParameterName<FontParams> FONT_PARAMS =                   new ParameterName<>(FONT_PARAMS_STRING);
    public static final ParameterName<Boolean> DRAW_VALS =                        new ParameterName<>(DRAW_VALS_STRING);
    public static final ParameterName<Orientation> ORIENTATION =                  new ParameterName<>(ORIENTATION_STRING);
    public static final ParameterName<Float> LINE_WIDTH =                         new ParameterName<>(LINE_WIDTH_STRING);
    public static final ParameterName<String> FORMAT =                            new ParameterName<>(FORMAT_STRING);
    public static final ParameterName<Float>FONT_SIZE  =                          new ParameterName<>(FONT_SIZE_STRING);
    public static final ParameterName<Boolean> ADJUSTING =                        new ParameterName<>(ADJUSTING_STRING);
    public static final ParameterName<Boolean> UPDATING =                         new ParameterName<>(UPDATING_STRING);
    public static final ParameterName<String[][]> META_COMPONENTS =               new ParameterName<>(META_COMPONENTS_STRING);


    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]
        {
            new Parameter<>(COMPONENT, -1),
            new Parameter<>(DOWNSIZE, new DownsizeParams(1, 1000, true)),
            new Parameter<>(SCALE, .1f),
            new Parameter<>(HSCALE_STRING, .005f),
            new Parameter<>(COUNT_INTERPRETATION, CountInterpretation.LINEAR),
            new Parameter<>(ZERO_BASED, true),
            new Parameter<>(BOX_COLOR, Color.WHITE),
            new Parameter<>(FILL_COLOR, Color.LIGHT_GRAY),
            new Parameter<>(FONT_PARAMS, new FontParams()),
            new Parameter<>(DRAW_VALS, true),
            new Parameter<>(ORIENTATION, Orientation.VERTICAL),
            new Parameter<>(LINE_WIDTH, 1f),
            new Parameter<>(FORMAT, "%4.1f"),
            new Parameter<>(FONT_SIZE, .015f),
            new Parameter<>(ADJUSTING, false),
            new Parameter<>(UPDATING, false),
            new Parameter<>(META_COMPONENTS, new String[][] {{}})
        };
    }
}
