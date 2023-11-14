
 // <editor-fold defaultstate="collapsed" desc="License"> 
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
 // </editor-fold> 

package org.visnow.vn.lib.basic.mappers.SegmentedSurfaces;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 *
 * @author know
 */
public class SegmentedSurfacesShared
{
    
    public static final String DOWNSIZE_STRING  = "downsize";
    public static final String LOW_STRING  = "low";
    public static final String UP_STRING  = "up";
    public static final String SMOOTH_STEPS_STRING  = "smoothSteps";
    public static final String MAP_COMPONENT_STRING  = "mapComponent";

    public static final ParameterName<int[]> DOWNSIZE   = new ParameterName<>(DOWNSIZE_STRING);
    public static final ParameterName<int[]> LOW   = new ParameterName<>(LOW_STRING);
    public static final ParameterName<int[]> UP   = new ParameterName<>(UP_STRING);
    public static final ParameterName<Integer> SMOOTH_STEPS   = new ParameterName<>(SMOOTH_STEPS_STRING);
    public static final ParameterName<ComponentFeature> MAP_COMPONENT   = new ParameterName<>(MAP_COMPONENT_STRING);

    public static Parameter[] createDefaultParameters()
        {
        return  new Parameter[]{
                new Parameter<>(DOWNSIZE, new int[] {1,1,1}),
                new Parameter<>(LOW, new int[] {0, 0, 0}),
                new Parameter<>(UP, new int[] {100, 100, 100}),
                new Parameter<>(SMOOTH_STEPS, 0),
                new Parameter<>(MAP_COMPONENT, new ComponentFeature(sch -> sch.isCategoryArraySchema())),
        };
    }
}
