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

package org.visnow.vn.lib.utils.flowVisualizationUtils;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;

/**
 *
 * @author pregulski
 */
public class AnimatedStreamShared
{

    public static enum Animation {FORWARD, STOP, BACK};
    
    public static final String SEGMENT_LENGTH_STRING = "segment length";
    public static final String SEGMENT_GAP_STRING    = "segment gap";
    public static final String LINE_WIDTH_STRING     = "line width";
    public static final String DELAY_STRING          = "delay";
    public static final String ANIMATE_STRING        = "animate";
    
    public static final ParameterName<Animation> ANIMATE =      new ParameterName(ANIMATE_STRING);
    public static final ParameterName<Integer> SEGMENT_LENGTH = new ParameterName(SEGMENT_LENGTH_STRING);
    public static final ParameterName<Float> SEGMENT_GAP =      new ParameterName(SEGMENT_GAP_STRING);
    public static final ParameterName<Float> LINE_WIDTH =       new ParameterName(LINE_WIDTH_STRING);
    public static final ParameterName<Integer> DELAY =          new ParameterName(DELAY_STRING);
    
    
    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(ANIMATE, Animation.STOP),
            new Parameter<>(SEGMENT_LENGTH, 50),
            new Parameter<>(SEGMENT_GAP, .5f),
            new Parameter<>(LINE_WIDTH, 1f),
            new Parameter<>(DELAY, 0)};
    }
}