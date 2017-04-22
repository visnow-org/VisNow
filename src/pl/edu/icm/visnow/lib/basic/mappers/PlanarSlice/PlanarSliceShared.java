//<editor-fold defaultstate="collapsed" desc=" License ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice;

import pl.edu.icm.visnow.engine.core.ParameterName;
import static pl.edu.icm.visnow.lib.utils.slicing.PlaneSliceUtils.SliceOperation;

/**
 *
 * @author Piotr Wendykier, University of Warsaw, ICM
 */
public class PlanarSliceShared
{
    
    public static enum PlanarSlicePosition {AT_POINT, TOP, RIGHT, BOTTOM, LEFT};
    public static final String TYPE = "Type"; 
    public static final String ADD_SLICE = "Add slice";
    public static final String DEL_SLICE = "Remove slice";
    public static final String CLEAR_SLICES = "Clear slices";
    public static final String SLICE_RESOLUTION = "resolution";
    public static final String SLICES_AS_BANNERS = "show slices as banners";
    public static final String SLICE_BANNERS_SCALE = "slice banners scale";
    public static final String SLICE_POSITION = "slice position";
    public static final String POINTER_LINE = "pointer line";
    public static final String ORDER_SLICES = "order slices";
    static final ParameterName<SliceOperation>       _TYPE = new ParameterName(TYPE); 
    static final ParameterName<Boolean>              _ADD_SLICE = new ParameterName(ADD_SLICE);
    static final ParameterName<Boolean>              _DEL_SLICE = new ParameterName(DEL_SLICE);
    static final ParameterName<Boolean>              _CLEAR_SLICES = new ParameterName(CLEAR_SLICES);
    static final ParameterName<Float>                _SLICE_RESOLUTION = new ParameterName(SLICE_RESOLUTION);
    static final ParameterName<Boolean>              _SLICES_AS_BANNERS = new ParameterName(SLICES_AS_BANNERS);
    static final ParameterName<Boolean>              _ORDER_SLICES = new ParameterName(ORDER_SLICES);
    static final ParameterName<Float>                _SLICE_BANNERS_SCALE = new ParameterName(SLICE_BANNERS_SCALE);
    static final ParameterName<PlanarSlicePosition>  _SLICE_POSITION = new ParameterName(SLICE_POSITION);
    static final ParameterName<Boolean>              _POINTER_LINE = new ParameterName(POINTER_LINE);
}
