//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
//</editor-fold>

package org.visnow.vn.lib.basic.filters.DifferentialOperations;

import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.gui.widgets.RunButton.RunState;

/**
 *
 * @author Marcin Szpak, University of Warsaw, ICM
 */
public class DifferentialOperationsShared
{
    public enum ScalarOperation
    {
        GRADIENT, GRADIENT_NORM, GRADIENT_COMPONENTS, NORMALIZED_GRADIENT, 
        LAPLACIAN, HESSIAN, HESSIAN_EIGEN
    };

    public enum VectorOperation
    {
        DERIV, DERIV_COMPONENTS, DIV, ROT
    };
    

    public enum TimeOperation
    {
        D_DT, D2_DT2
    };
    
    //Parameter names + specification. SPECIFICATION CONSTRAINTS ARE NOT TESTED IN LOGIC!
    //Specification:
    //
    //not null array of arrays
    //length == META_SCALAR_COMPONENT_NAMES.length
    //each element is not null array of unique values
    static final ParameterName<ScalarOperation[][]> SCALAR_OPERATIONS = 
            new ParameterName<>("Operations for every scalar component");
    //not null array of arrays
    //length == META_VECTOR_COMPONENT_NAMES.length
    //each element is not null array of unique values
    static final ParameterName<VectorOperation[][]> VECTOR_OPERATIONS = 
            new ParameterName<>("Operations for every vector component");
    //not null array of arrays
    //length == META_VECTOR_COMPONENT_NAMES.length
    //each element is not null array of unique values
    static final ParameterName<TimeOperation[][]> TIME_OPERATIONS = 
            new ParameterName<>("Time derivatives of components");

    static final ParameterName<RunState> RUNNING_MESSAGE = new ParameterName<>("Running message");
    
    //META PARAMETERS: (data that should be not set in GUI nor passed from GUI to logic)    
    //not null array of Strings, may be empty
    static final ParameterName<String[]> META_SCALAR_COMPONENT_NAMES = new ParameterName("META scalar component names");
    //not null array of Strings, may be empty
    static final ParameterName<String[]> META_VECTOR_COMPONENT_NAMES = new ParameterName("META vector component names");
    //not null array of Strings, may be empty
    static final ParameterName<String[]> META_TIME_COMPONENT_NAMES = new ParameterName("META time component names");
    static final ParameterName<Boolean> COMPUTE_FULLY = new ParameterName("compute all timesteps");  
}
