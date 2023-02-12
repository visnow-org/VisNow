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

package org.visnow.vn.lib.basic.readers.ExtendedReadGADGET2;

import org.visnow.vn.engine.core.ParameterName;

/**
 *
 * @author Piotr Wendykier, University of Warsaw, ICM
 */
public class ExtendedGadgetReaderShared
{

    static final ParameterName<String[]> FILE_PATHS = new ParameterName("File paths");

    static final ParameterName<Boolean> READ_VELOCITY = new ParameterName("Read velocity");

    static final ParameterName<Boolean> READ_ID = new ParameterName("Read ID");

    static final ParameterName<Boolean> READ_TYPE = new ParameterName("Read type");

    static final ParameterName<Boolean> READ_MASS = new ParameterName("Read mass");

    static final ParameterName<Boolean> READ_ENERGY = new ParameterName("Read energy");

    static final ParameterName<Boolean> READ_DENSITY = new ParameterName("Read density");

    static final ParameterName<Boolean> READ_TEMPERATURE = new ParameterName("Read temperature");

    static final ParameterName<Integer> DOWNSIZE = new ParameterName("Downsize");

    static final ParameterName<Boolean> SHOW = new ParameterName("Show");

    static final ParameterName<int[]> DENSITY_FIELD_DIMS = new ParameterName("Density field dims");

    static final ParameterName<Boolean> DENSITY_FIELD_LOG = new ParameterName("Density field log");

}
