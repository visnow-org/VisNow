//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser;

import pl.edu.icm.visnow.engine.core.ParameterName;

import pl.edu.icm.visnow.gui.widgets.RunButton;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.NO_RUN;
import pl.edu.icm.visnow.engine.core.Parameter;
import static pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.Resource.*;
import static pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.Method.*;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 * 
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl), University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */

public class AnisotropicDenoiserShared
{
    enum Resource
    {
        CPU("CPU"),
        GPU_CUDA("GPU (Nvidia CUDA)");

        private String name;

        private Resource(String name)
        {
            this.name = name;
        }

        @Override
        public String toString()
        {
            return name;
        }
    };
    
    enum Method {
        AVERAGE("weighted average"),
        MEDIAN("weighted median");
        
        private String name;

        private Method(String name)
        {
            this.name = name;
        }

        @Override
        public String toString()
        {
            return name;
        }
    };

    public static final ParameterName<Boolean>  BY_SLICE = new ParameterName<>("By slice");
    
    public static final ParameterName<Resource> RESOURCE = new ParameterName<>("Resource");
    public static final ParameterName<Method>   METHOD = new ParameterName<>("Method");

    public static final ParameterName<Boolean>  PRESMOOTH = new ParameterName<>("Presmooth");
    public static final ParameterName<Method>   PRESMOOTH_METHOD = new ParameterName<>("Presmooth method");
    public static final ParameterName<Integer>  PRESMOOTH_RADIUS = new ParameterName<>("Radius (presmooth)");

    public static final ParameterName<Integer>  RADIUS = new ParameterName<>("Radius (actual denoise)"); // TODO. Change to float.
    public static final ParameterName<Float>    SLOPE = new ParameterName<>("Slope (alpha)");
    public static final ParameterName<Float>    SLOPE1 = new ParameterName<>("Slope1 (beta)");
    public static final ParameterName<Integer>  ITERATIONS = new ParameterName<>("Iterations");
   
    public static final ParameterName<int[][]>  COMPONENTS = new ParameterName<>("Components (input and anisotropy)");

    public static final ParameterName<Boolean>  COMPUTE_WEIGHTS = new ParameterName<>("Output weights");
    public static final ParameterName<Boolean>  COMPUTE_ONLY_WEIGHTS = new ParameterName<>("Output weights only");
    
    public static final ParameterName<RunButton.RunState> RUNNING_MESSAGE = new ParameterName<>("Running message");
    
    // Meta-parameters, needed by GUI to set up.
    public static final ParameterName<String[]> META_INPUT_FIELD_COMPONENT_NAMES = new ParameterName<>("(META) Input component names (all)");
    public static final ParameterName<String[]> META_ANISOTROPY_FIELD_COMPONENT_NAMES = new ParameterName<>("(META) Anisotropy component names (all)");
    
    public static final ParameterName<String[]> META_INPUT_FIELD_SCALAR_COMPONENT_NAMES = new ParameterName<>("(META) Input scalar component names");
    public static final ParameterName<String[]> META_ANISOTROPY_FIELD_SCALAR_COMPONENT_NAMES = new ParameterName<>("(META) Anisotropy scalar component names");
    
    public static final ParameterName<double[][]> META_COMPONENT_EXTENTS = new ParameterName<>("(META) Components extents");
    
    
    public static Parameter[] getDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(BY_SLICE, false),
            new Parameter<>(RESOURCE, VisNow.hasCudaDevice() ? GPU_CUDA : CPU),
            new Parameter<>(METHOD, AVERAGE),
            new Parameter<>(PRESMOOTH, false),
            new Parameter<>(PRESMOOTH_METHOD, AVERAGE),
            new Parameter<>(PRESMOOTH_RADIUS, 5),
            new Parameter<>(RADIUS, 3),
            new Parameter<>(SLOPE, 3.0f),
            new Parameter<>(SLOPE1, 1.0f),
            new Parameter<>(ITERATIONS, 1),
            new Parameter<>(COMPONENTS, new int[][]{{0, 0}}),
            new Parameter<>(COMPUTE_WEIGHTS, false),
            new Parameter<>(COMPUTE_ONLY_WEIGHTS, false),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN),
            new Parameter<>(META_INPUT_FIELD_COMPONENT_NAMES, new String[]{"component1"}),
            new Parameter<>(META_ANISOTROPY_FIELD_COMPONENT_NAMES, new String[]{"anisotropy1"}),
            new Parameter<>(META_INPUT_FIELD_SCALAR_COMPONENT_NAMES, new String[]{"component1"}),
            new Parameter<>(META_ANISOTROPY_FIELD_SCALAR_COMPONENT_NAMES, new String[]{"anisotropy1"}),
            new Parameter<>(META_COMPONENT_EXTENTS, new double[][]{{1.0, 0.0}})
        };
    }
    
}
