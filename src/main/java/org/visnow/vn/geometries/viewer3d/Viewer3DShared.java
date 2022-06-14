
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
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.ArrayTypePermission;
import com.thoughtworks.xstream.security.NoTypePermission;
import com.thoughtworks.xstream.security.NullPermission;
import com.thoughtworks.xstream.security.PrimitiveTypePermission;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
    
public class Viewer3DShared 
{
    private static int[] decodeIntArray(String s)
    {
        int[] bds = new int[] {0, 0, 1000, 1000};
        if (s != null)
            try {
                String[] items = s.split(",");
                for (int i = 0; i < bds.length; i++) 
                    bds[i] = Integer.parseInt(items[i]);
            } catch (Exception e) {
            }
        return bds;
    }
    
//general panel variables
    
    public static final String DISPLAY_DIMENSIONS_STRING      = "display dimensions";

    public static final String MOUSE_ROT_SENSITIVITY_STRING   = "mouse rot sensitivity";
    public static final String MOUSE_TRANS_SENSITIVITY_STRING = "mouse trans sensitivity";
    public static final String MOUSE_WHEEL_SENSITIVITY_STRING = "mouse wheel sensitivity";
    
    public static final String TRANSFORM_MODE_STRING          = "transform mode";
    
    public static final String PERSPECTIVE_MODE_STRING        = "perspective mode";
    
    public static final String PICK3D_MODE_STRING             = "pick 3d mode";
    
    public static final String STEREO_MODE_STRING             = "stereo mode";
    public static final String STEREO_SEPARATION_STRING       = "stereo separation";
    
    public static final String CAMERA_CLIP_STRING             = "camera clip";
    public static final String CAMERA_CLIP_RANGE_STRING       = "camera clip range";
    
    public static final String DEPTH_CUE_STRING               = "sdepth cue";
    public static final String DEPTH_CUE_RANGE_STRING         = "sdepth cue range";
    
    public static final String FIELD_OF_VIEW_STRING           = "field of view";

    public static final String VIEW_LOCKED_STRING             = "view locked";
    
    public static final String BACKGROUND_COLOR_STRING        = "background color";
    public static final String BACKGROUND_COLOR_1_STRING      = "background color 1";
    public static final String BACKGROUND_COLOR_2_STRING      = "background color 2";
    
    public static final String FULL_SCREEN_STRING             = "full screen";
    
//general panel variables
    
    public static final ParameterName<int[]>   DISPLAY_DIMENSIONS       = new ParameterName<>(DISPLAY_DIMENSIONS_STRING);

    public static final ParameterName<Integer> MOUSE_ROT_SENSITIVITY    = new ParameterName<>(MOUSE_ROT_SENSITIVITY_STRING);
    public static final ParameterName<Integer> MOUSE_TRANS_SENSITIVITY  = new ParameterName<>(MOUSE_TRANS_SENSITIVITY_STRING);
    public static final ParameterName<Integer> MOUSE_WHEEL_SENSITIVITY  = new ParameterName<>(MOUSE_WHEEL_SENSITIVITY_STRING);
    
    public static final ParameterName<Integer> TRANSFORM_MODE           = new ParameterName<>(TRANSFORM_MODE_STRING);
    
    public static final ParameterName<Boolean> PERSPECTIVE_MODE         = new ParameterName<>(PERSPECTIVE_MODE_STRING);
    
    public static final ParameterName<Boolean> PICK3D_MODE              = new ParameterName<>(PICK3D_MODE_STRING);
    
    public static final ParameterName<Boolean> STEREO_MODE              = new ParameterName<>(STEREO_MODE_STRING);
    public static final ParameterName<Float>   STEREO_SEPARATION        = new ParameterName<>(STEREO_SEPARATION_STRING);
    
    public static final ParameterName<Boolean> CAMERA_CLIP              = new ParameterName<>(CAMERA_CLIP_STRING);
    public static final ParameterName<float[]> CAMERA_CLIP_RANGE        = new ParameterName<>(CAMERA_CLIP_RANGE_STRING);
    
    public static final ParameterName<Boolean> DEPTH_CUE                = new ParameterName<>(DEPTH_CUE_STRING);
    public static final ParameterName<float[]> DEPTH_CUE_RANGE          = new ParameterName<>(DEPTH_CUE_RANGE_STRING);
    
    public static final ParameterName<Integer> FIELD_OF_VIEW            = new ParameterName<>(FIELD_OF_VIEW_STRING);
    
    public static final ParameterName<Boolean> VIEW_LOCKED              = new ParameterName<>(VIEW_LOCKED_STRING);
    
    public static final ParameterName<float[]> BACKGROUND_COLOR         = new ParameterName<>(BACKGROUND_COLOR_STRING);
    public static final ParameterName<float[]> BACKGROUND_COLOR_1       = new ParameterName<>(BACKGROUND_COLOR_1_STRING);
    public static final ParameterName<float[]> BACKGROUND_COLOR_2       = new ParameterName<>(BACKGROUND_COLOR_2_STRING);
    
    public static final ParameterName<Boolean> FULL_SCREEN             = new ParameterName<>(FULL_SCREEN_STRING);

    public static Parameter[] createDefaultParameters()
    {
        return new Parameter[]
        {
    
//general panel variables
    
            new Parameter<>(DISPLAY_DIMENSIONS, 
                        new int[]{100,100,1000,1000}),
//                  decodeIntArray(VisNow.get().getMainConfig().getViewer3DWindowBounds())),

            new Parameter<>(MOUSE_ROT_SENSITIVITY, 30),
            new Parameter<>(MOUSE_TRANS_SENSITIVITY, 60),
            new Parameter<>(MOUSE_WHEEL_SENSITIVITY, 60),

            new Parameter<>(TRANSFORM_MODE, Display3DPanel.TRANSFORMED_OBJECT),

            new Parameter<>(PERSPECTIVE_MODE, true),

            new Parameter<>(PICK3D_MODE, false),

            new Parameter<>(STEREO_MODE, false),
            new Parameter<>(STEREO_SEPARATION, .5f),

            new Parameter<>(CAMERA_CLIP, false),
            new Parameter<>(CAMERA_CLIP_RANGE, new float[]{.0f, .5f}),

            new Parameter<>(DEPTH_CUE, false),
            new Parameter<>(DEPTH_CUE_RANGE, new float[]{.5f, 1.5f}),

            new Parameter<>(FIELD_OF_VIEW, 50),
                
            new Parameter<>(VIEW_LOCKED, false),
            new Parameter<>(BACKGROUND_COLOR, new float[] {0, 0, 0}),
            new Parameter<>(BACKGROUND_COLOR_1, new float[] {.5f, .5f, .5f}),
            new Parameter<>(BACKGROUND_COLOR_2, new float[] {0, 0, 0}),
            new Parameter<>(FULL_SCREEN, false),
        };
    }
    
    public static void main(String[] args) {
        XStream xstream = new XStream();
//        XStream xstream = new XStream(new JettisonMappedXmlDriver());
        xstream .addPermission(NoTypePermission.NONE); //forbid everything
        xstream .addPermission(NullPermission.NULL);   // allow "null"
        xstream .addPermission(PrimitiveTypePermission.PRIMITIVES); // allow primitive types
        xstream .addPermission(ArrayTypePermission.ARRAYS);
        xstream.allowTypes(new Class[] {
            org.visnow.vn.engine.core.Parameter.class
        });

        xstream.alias("param", Parameter.class);
        Parameter[] p = createDefaultParameters();
        for (Parameter parameter : p) {
            String s = xstream.toXML(parameter).replaceAll("\\n", " ");
            System.out.println(s);
            Parameter pr = (Parameter)xstream.fromXML(s);
        }
    }
    
}
