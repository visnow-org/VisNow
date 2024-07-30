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

package org.visnow.vn.lib.basic.writers.ImageWriter;

import org.visnow.vn.engine.core.ParameterName;

/**
 *
 * @author Piotr Wendykier, University of Warsaw, ICM
 */
public class ImageWriterShared
{

    public static final ParameterName<String> FORMAT = new ParameterName("Format");
    public static final ParameterName<String> FILENAME = new ParameterName("File name");
    public static final ParameterName<Boolean> FLIP_I = new ParameterName("Flip I");
    public static final ParameterName<Boolean> FLIP_J = new ParameterName("Flip J");
    public static final ParameterName<Boolean> FLIP_K = new ParameterName("Flip K");
    public static final ParameterName<Integer> SLICE_AXIS = new ParameterName("Slice axis");
    public static final ParameterName<Boolean> WRITE = new ParameterName("Write");

    public static final ParameterName<Integer> META_FIELD_DIMENSION_LENGTH = new ParameterName("META dimension length");

}
