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

package org.visnow.vn.lib.basic.mappers.Tubes;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import static org.visnow.vn.lib.basic.utilities.FieldStats.FieldStatsShared.META_SCHEMA;
import org.visnow.vn.lib.gui.ComponentBasedUI.scale.ComponentScale;

/**
 *
 * @author pregulski
 */
public class TubesShared
{
    public static final String BACKGROUND_STRING = "Background";
    public static final String SCALE_STRING = "scale";
    public static final String LEVEL_OF_DETAILS_STRING = "Level of details";
    
    public static final ParameterName<Boolean> BACKGROUND = new ParameterName(BACKGROUND_STRING);
    public static final ParameterName<ComponentScale> SCALE = new ParameterName(SCALE_STRING);
    public static final ParameterName<Integer> LEVEL_OF_DETAILS = new ParameterName(LEVEL_OF_DETAILS_STRING);

    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(BACKGROUND, false),
            new Parameter<>(SCALE, new ComponentScale(sch -> sch.isRealNumeric(), true, true, true)),
            new Parameter<>(LEVEL_OF_DETAILS, 10),
            new Parameter<>(META_SCHEMA, null),
        };
    }
}
