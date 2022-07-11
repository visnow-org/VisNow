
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
 
package org.visnow.vn.geometries.viewer3d;

/**
 *
 * @author Krzysztof S. Nowinski
 */
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.system.main.VisNow;
    
public class Viewer3DShared 
{
    private static String decodeArray(String s)
    {
        if (s != null)
            try {
                String[] items = s.split(",");
                return items[0] + " " + items[1] + " " + items[2] + " " + items[3];
            } catch (Exception e) {
            }
        return "";
    }
    
//general panel variables
    
    public static final String DISPLAY_DIMENSIONS_STRING  = "display dimensions";
    
    public static final String TRANSFORM_MODE_STRING      = "transform mode";
    
    public static final String PERSPECTIVE_MODE_STRING    = "perspective mode";
    
    public static final String PICK3D_MODE_STRING         = "pick 3d mode";
    
    public static final String STEREO_MODE_STRING         = "stereo mode";
    public static final String STEREO_SEPARATION_STRING   = "stereo separation";
    
    public static final String CAMERA_CLIP_STRING         = "camera clip";
    public static final String CAMERA_CLIP_RANGE_STRING   = "camera clip range";
    
    public static final String DEPTH_CUE_STRING           = "sdepth cue";
    public static final String DEPTH_CUE_RANGE_STRING     = "sdepth cue range";
    
    public static final String FIELD_OF_VIEW_STRING       = "field of view";

    public static final String VIEW_LOCKED_STRING         = "view locked";
    
    public static final String BACKGROUND_MODE_STRING     = "background mode";
    public static final String BACKGROUND_COLOR_STRING    = "background color";
    public static final String BACKGROUND_GRADIENT_STRING = "background gradient";
    
    public static final String FULL_SCREEN_STRING         = "full screen";
    
    public static final String TRANSFORM_STRING           = "transform"; 
    public static final String SCENE_CENTER_STRING        = "display center"; 
    public static final String CAMERA_TRANSFORM_STRING    = "camera transform"; 
    
    public static final String AMBIENT_LIGHT_STRING       = "ambient light";
    public static final String DIRECTIONAL_LIGHTS_STRING  = "directional lights";
    public static final String POINT_LIGHTS_STRING        = "point lights";
    
//general panel variables
    
    public static final ParameterName<String>   DISPLAY_DIMENSIONS  = new ParameterName<>(DISPLAY_DIMENSIONS_STRING);
    
    public static final ParameterName<Integer> TRANSFORM_MODE      = new ParameterName<>(TRANSFORM_MODE_STRING);
    
    public static final ParameterName<Boolean> PERSPECTIVE_MODE    = new ParameterName<>(PERSPECTIVE_MODE_STRING);
    
    public static final ParameterName<Boolean> PICK3D_MODE         = new ParameterName<>(PICK3D_MODE_STRING);
    
    public static final ParameterName<Boolean> STEREO_MODE         = new ParameterName<>(STEREO_MODE_STRING);
    public static final ParameterName<Float>   STEREO_SEPARATION   = new ParameterName<>(STEREO_SEPARATION_STRING);
    
    public static final ParameterName<Boolean> CAMERA_CLIP         = new ParameterName<>(CAMERA_CLIP_STRING);
    public static final ParameterName<float[]> CAMERA_CLIP_RANGE   = new ParameterName<>(CAMERA_CLIP_RANGE_STRING);
    
    public static final ParameterName<Boolean> DEPTH_CUE           = new ParameterName<>(DEPTH_CUE_STRING);
    public static final ParameterName<float[]> DEPTH_CUE_RANGE     = new ParameterName<>(DEPTH_CUE_RANGE_STRING);
    
    public static final ParameterName<Integer> FIELD_OF_VIEW       = new ParameterName<>(FIELD_OF_VIEW_STRING);
    
    public static final ParameterName<Boolean> VIEW_LOCKED         = new ParameterName<>(VIEW_LOCKED_STRING);
    
    public static final ParameterName<Integer> BACKGROUND_MODE     = new ParameterName<>(BACKGROUND_MODE_STRING);
    public static final ParameterName<String>  BACKGROUND_COLOR    = new ParameterName<>(BACKGROUND_COLOR_STRING);
    public static final ParameterName<String>  BACKGROUND_GRADIENT = new ParameterName<>(BACKGROUND_GRADIENT_STRING);
    
    public static final ParameterName<Boolean> FULL_SCREEN         = new ParameterName<>(FULL_SCREEN_STRING);
    
    // root object transform
    
    static final ParameterName<String> TRANSFORM                   = new ParameterName<>(TRANSFORM_STRING);
    static final ParameterName<String> SCENE_CENTER                = new ParameterName<>(SCENE_CENTER_STRING);
    static final ParameterName<String> CAMERA_TRANSFORM            = new ParameterName<>(CAMERA_TRANSFORM_STRING);
    
    // lights

    static final ParameterName<String> AMBIENT_LIGHT              = new ParameterName<>(AMBIENT_LIGHT_STRING);
    static final ParameterName<String[]> DIRECTIONAL_LIGHTS       = new ParameterName<>(DIRECTIONAL_LIGHTS_STRING);
    static final ParameterName<String[]> POINT_LIGHTS             = new ParameterName<>(POINT_LIGHTS_STRING);

    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]
        {
    
//general panel variables
    
            new Parameter<>(DISPLAY_DIMENSIONS, decodeArray(VisNow.get().getMainConfig().getViewer3DWindowBounds())),

            new Parameter<>(TRANSFORM_MODE,    Display3DPanel.TRANSFORMED_OBJECT),

            new Parameter<>(PERSPECTIVE_MODE,  true),

            new Parameter<>(PICK3D_MODE,       false),

            new Parameter<>(STEREO_MODE,       false),
            new Parameter<>(STEREO_SEPARATION, .5f),

            new Parameter<>(CAMERA_CLIP,        false),
            new Parameter<>(CAMERA_CLIP_RANGE,  new float[]{.0f, .5f}),

            new Parameter<>(DEPTH_CUE,          false),
            new Parameter<>(DEPTH_CUE_RANGE,    new float[]{.5f, 1.5f}),

            new Parameter<>(FIELD_OF_VIEW,      50),
                
            new Parameter<>(VIEW_LOCKED,        false),
            
            new Parameter<>(BACKGROUND_MODE,    0),
            new Parameter<>(BACKGROUND_COLOR,   "color: 0, 0, 0"),
            new Parameter<>(BACKGROUND_GRADIENT,"color0: 0, 0, 0; color1: 0, 0, 0; color2: 0, 0, 0"),
            new Parameter<>(FULL_SCREEN,        false),
            
            new Parameter<>(TRANSFORM,          ""),
            new Parameter<>(SCENE_CENTER,       ""),
            new Parameter<>(CAMERA_TRANSFORM,   ""),
            
            new Parameter<>(AMBIENT_LIGHT,      "color: .4, .4, .4"),
            new Parameter<>(DIRECTIONAL_LIGHTS, new String[] {"color: .4, .4, .4; direction: 0, 0, -1"}),
            new Parameter<>(POINT_LIGHTS,       new String[]{"color: .4, .4, .4; position: 0, 0, 0; attenuation: 1,1,1"})
        };
    }
    
    
}
