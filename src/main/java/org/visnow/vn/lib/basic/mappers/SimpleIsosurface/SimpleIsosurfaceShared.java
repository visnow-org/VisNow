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

package org.visnow.vn.lib.basic.mappers.SimpleIsosurface;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.lib.gui.ComponentBasedUI.value.ComponentValue;

/**
 *
 * @author know
 */
public class SimpleIsosurfaceShared
{
    public static final String THRESHOLD_STRING = "Threshold";
    public static final String TIME_STRING      = "Time";
    public static final String DOWNSIZED_STRING = "Downsized";

    static final ParameterName<ComponentValue> THRESHOLD    = new ParameterName<>(THRESHOLD_STRING);
    static final ParameterName<Float> TIME                  = new ParameterName<>(TIME_STRING);
    static final ParameterName<Integer> DOWNSIZED           = new ParameterName<>(DOWNSIZED_STRING);

    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]
        {
             new Parameter<>(THRESHOLD, new ComponentValue()),
             new Parameter<>(TIME, 0f),
             new Parameter<>(DOWNSIZED, 1000000),
        };
    }
}
