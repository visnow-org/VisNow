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

package org.visnow.vn.lib.basic.filters.PeronaMalikDiffusion;

import org.visnow.vn.engine.core.ParameterName;

/**
 *
 * @author jnow
 */
public class PeronaMalikDiffusionShared
{
    // PARAMETERS
    static final ParameterName<Integer> ITERATION_NUMBER = new ParameterName("iterationNumber");
    static final ParameterName<Float> LAMBDA_FOR_ITERATION_SCHEME = new ParameterName("lambdaForIterationScheme");
    static final ParameterName<Float> PARAMETER_K = new ParameterName("parameterK");
    static final ParameterName<Float> NABLA_WEIGHT_INDEX_I = new ParameterName("nablaWeightIndexI");
    static final ParameterName<Float> NABLA_WEIGHT_INDEX_J = new ParameterName("nablaWeightIndexJ");
    static final ParameterName<Float> NABLA_WEIGHT_INDEX_K = new ParameterName("nablaWeightIndexK");

    //META PARAMETERS: (data that should be not set in GUI nor passed from GUI to logic)    
    //integer: 1,2 or 3
    static final ParameterName<Integer> META_NUMBER_OF_DIMENSIONS = new ParameterName("META Number of dimensions");

}
