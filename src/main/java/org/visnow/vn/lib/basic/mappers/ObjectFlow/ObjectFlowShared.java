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

package org.visnow.vn.lib.basic.mappers.ObjectFlow;

import java.awt.Color;
import java.awt.Font;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;

/**
 * This class defines parameters of the time select/animate module
 * <p>
 * @author Jędrzej M. Nowosielski (jnow@icm.edu.pl), University of Warsaw ICM
 */
public class ObjectFlowShared
{
    public static enum VerticalAlignment {TOP, BOTTOM};
    public static enum HorizontalAlignment {LEFT, CENTER, RIGHT};
    
    public static final String NUMBER_OF_FRAMES_STRING = "Number of frames";
    public static final String START_TIME_STRING = "startTime";
    public static final String END_TIME_STRING = "endTime";
    public static final String TIME_FRAME_STRING = "timeFrame";
    public static final String ADJUSTING_STRING = "adjusting";
    public static final String CONTINUOUS_UPDATE_STRING = "continuous update";
    public static final String FORMAT_STRING = "time mark format";
    public static final String COLOR_STRING = "time mark color";
    public static final String FONT_STRING = "time mark font";
    public static final String FONT_SIZE_STRING = "time mark font size";
    public static final String BOLD_STRING = "time mark bold";
    public static final String ITALIC_STRING = "time mark italic";
    public static final String HORIZONTAL_STRING = "time mark horizontal alignment";
    public static final String VERTICAL_STRING = "time mark vertical alignment";
    
    // PARAMETERS
    public static final ParameterName<Integer> NUMBER_OF_FRAMES =             new ParameterName(NUMBER_OF_FRAMES_STRING);
    public static final ParameterName<Float> START_TIME =                     new ParameterName(START_TIME_STRING);
    public static final ParameterName<Float> END_TIME =                       new ParameterName(END_TIME_STRING);
    public static final ParameterName<Float> TIME_FRAME =                     new ParameterName(TIME_FRAME_STRING);
    public static final ParameterName<Boolean> ADJUSTING =                    new ParameterName(ADJUSTING_STRING);
    public static final ParameterName<Boolean> CONTINUOUS_UPDATE =            new ParameterName(CONTINUOUS_UPDATE_STRING);
    public static final ParameterName<String> FORMAT =                        new ParameterName(FORMAT_STRING);
    public static final ParameterName<Color> COLOR =                          new ParameterName(COLOR_STRING);
    public static final ParameterName<String> FONT =                          new ParameterName(FONT_STRING);
    public static final ParameterName<Integer> FONT_SIZE =                    new ParameterName(FONT_SIZE_STRING);
    public static final ParameterName<Boolean> BOLD =                         new ParameterName(BOLD_STRING);
    public static final ParameterName<Boolean> ITALIC =                       new ParameterName(ITALIC_STRING);
    public static final ParameterName<HorizontalAlignment> HORIZONTAL_ALIGN = new ParameterName(HORIZONTAL_STRING);
    public static final ParameterName<VerticalAlignment> VERTICAL_ALIGN =     new ParameterName(VERTICAL_STRING);

    //META PARAMETERS: (data that should be not set in GUI nor passed from GUI to logic)
    static final ParameterName<String> META_TIME_UNIT = new ParameterName("META timeUnit");
    static final ParameterName<Float> META_START_TIME = new ParameterName("META startTime"); //defined by input field
    static final ParameterName<Float> META_END_TIME =   new ParameterName("META endTime");

    public static final Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(NUMBER_OF_FRAMES, 2),
            new Parameter<>(START_TIME, 0.0f),
            new Parameter<>(END_TIME, 1.0f),
            new Parameter<>(TIME_FRAME, 0.0f),
            new Parameter<>(CONTINUOUS_UPDATE, false),
            new Parameter<>(ADJUSTING, false),
            new Parameter<>(FORMAT, "t = %6.2f %s"),
            new Parameter<>(COLOR, Color.LIGHT_GRAY),
            new Parameter<>(FONT, Font.DIALOG),
            new Parameter<>(FONT_SIZE, 18),
            new Parameter<>(BOLD, false),
            new Parameter<>(ITALIC, false),
            new Parameter<>(HORIZONTAL_ALIGN, HorizontalAlignment.CENTER),
            new Parameter<>(VERTICAL_ALIGN, VerticalAlignment.BOTTOM),
            new Parameter<>(META_START_TIME, 0.0f),
            new Parameter<>(META_END_TIME, 1.0f),
            new Parameter<>(META_TIME_UNIT, "")

        };
    }
}
