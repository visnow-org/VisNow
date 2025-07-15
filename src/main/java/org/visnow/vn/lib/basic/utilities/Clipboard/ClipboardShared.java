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

package org.visnow.vn.lib.basic.utilities.Clipboard;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;

/**
 *
 * @author Piotr Wendykier, University of Warsaw, ICM
 */
public class ClipboardShared
{

    public static final String SELECTED_FIELD_NAME_STRING = "Selected field name";
    public static final String REMOVE_STRING =              "Remove";
    public static final String CLEAR_STRING =               "Clear";
    public static final String CREATE_GEOMETRIES_STRING =   "Create geometries";

    
    public static final ParameterName<String> SELECTED_FIELD_NAME = new ParameterName(SELECTED_FIELD_NAME_STRING);
    public static final ParameterName<Boolean> REMOVE = new ParameterName(REMOVE_STRING);
    public static final ParameterName<Boolean> CLEAR = new ParameterName(CLEAR_STRING);
    public static final ParameterName<Boolean> CREATE_GEOMETRIES = new ParameterName(CREATE_GEOMETRIES_STRING);

    public static  Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(SELECTED_FIELD_NAME, ""),
            new Parameter<>(REMOVE, false),
            new Parameter<>(CLEAR, false),
            new Parameter<>(CREATE_GEOMETRIES, true)};
    }
}


