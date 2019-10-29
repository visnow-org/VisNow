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

/**
 * 
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl), University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */

public class AnisotropicDenoiserShared
{
    public enum Resource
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
    
    public enum Method {
        NONE("no smoothing"),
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

    public static final String PRESMOOTH_METHOD_STRING = "Presmooth method";
    public static final String PRESMOOTH_SIGMA_STRING  = "Presmooth sigma";
    public static final String DENOISE_METHOD_STRING   = "Denoise method";
    public static final String DENOISE_PLATFORM_STRING = "Denoise platform";
    public static final String DENOISE_SIGMA_STRING    = "Denoise sigma";
    public static final String DENOISE_GRAD_STRING     = "Denoise gradient sigma"
            + "";
    public static final String ITERATIONS_STRING       = "Iterations";
    public static final String COMPONENTS_STRING       = "Components (input and anisotropy)";
    public static final String OUTPUT_WEIGHTS_STRING   = "Output weights";
    public static final String WEIGHTS_ONLY_STRING     = "Output weights only";
    public static final String RUNNING_MESSAGE_STRING  = "Running message";
    
    static final ParameterName<Boolean>  BY_SLICE = new ParameterName<>("By slice");
    
    static final ParameterName<Resource> RESOURCE                  = new ParameterName<>(DENOISE_PLATFORM_STRING);
    static final ParameterName<Method>   METHOD                    = new ParameterName<>(DENOISE_METHOD_STRING);

    static final ParameterName<Method>   PRESMOOTH_METHOD          = new ParameterName<>(PRESMOOTH_METHOD_STRING);
    static final ParameterName<Integer>  PRESMOOTH_SIGMA           = new ParameterName<>(PRESMOOTH_SIGMA_STRING);

    static final ParameterName<Float>    DENOISE_SIGMA             = new ParameterName<>(DENOISE_SIGMA_STRING);
    static final ParameterName<Float>    DENOISE_GRAD_SIGMA        = new ParameterName<>(DENOISE_GRAD_STRING);
    static final ParameterName<Integer>  ITERATIONS                = new ParameterName<>(ITERATIONS_STRING);
   
    static final ParameterName<String[][]>  COMPONENTS             = new ParameterName<>(COMPONENTS_STRING);

    static final ParameterName<Boolean>  COMPUTE_WEIGHTS           = new ParameterName<>(OUTPUT_WEIGHTS_STRING);
    static final ParameterName<Boolean>  COMPUTE_ONLY_WEIGHTS      = new ParameterName<>(WEIGHTS_ONLY_STRING);
    
    static final ParameterName<RunButton.RunState> RUNNING_MESSAGE = new ParameterName<>(RUNNING_MESSAGE_STRING);
    
    // Meta-parameters, needed by GUI to set up.
    static final ParameterName<String[]> META_INPUT_FIELD_COMPONENT_NAMES      = new ParameterName<>("(META) Input component names (all)");
    static final ParameterName<String[]> META_ANISOTROPY_FIELD_COMPONENT_NAMES = new ParameterName<>("(META) Anisotropy component names (all)");
    static final ParameterName<double[][]> META_COMPONENT_EXTENTS              = new ParameterName<>("(META) Components extents");
}
