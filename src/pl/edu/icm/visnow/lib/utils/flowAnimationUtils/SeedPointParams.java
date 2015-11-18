//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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


package pl.edu.icm.visnow.lib.utils.flowAnimationUtils;


import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class SeedPointParams extends Parameters 
{

    public enum SeedPointsType {INPUT_FIELD, AUX_FIELD, PLANE_SLICE, LINE_SLICE, POINT};
    
    public static final String TYPE   = "type";
    public static final String AXIS   = "axis";
    public static final String SLICE   = "slice";
    public static final String LINE_AXIS   = "line axis";
    public static final String COORDS = "coords";
    public static final String LINE_COORDS = "line coords";
    
    
    protected static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<SeedPointsType>(TYPE, ParameterType.dependent, SeedPointsType.INPUT_FIELD),
        new ParameterEgg<Integer>(AXIS, ParameterType.independent, 0),
        new ParameterEgg<Integer>(SLICE, ParameterType.independent, 0),
        new ParameterEgg<Integer>(LINE_AXIS, ParameterType.independent, 0),
        new ParameterEgg<int[]>(COORDS, ParameterType.dependent, new int[] {0, 0, 0}),
        new ParameterEgg<int[]>(LINE_COORDS, ParameterType.dependent, new int[] {0, 0, 0})};
    
    public SeedPointParams()
    {
        super(eggs);
        setValue(COORDS, new int[]{5, 5, 5});
        setValue(LINE_COORDS, new int[]{5, 5, 5});
    }

    public SeedPointsType getSeedPointsType()
    {
        return (SeedPointsType)getValue(TYPE);
    }
    
    public void setSeedPointsType(SeedPointsType type)
    {
        setValue(TYPE, type);
        fireParameterChanged(TYPE);
    }
    
    public int getAxis()
    {
        return (Integer)getValue(AXIS);
    }
    
    public void setAxis(int val)
    {
        setValue(AXIS, val);
        fireParameterChanged(AXIS);
    }
    
    public int getSlice()
    {
        return (Integer)getValue(SLICE);
    }
    
    public void setSlice(int val)
    {
        setValue(SLICE, val);
        fireParameterChanged(SLICE);
    }
    
    public int getLineAxis()
    {
        return (Integer)getValue(LINE_AXIS);
    }
    
    public void setLineAxis(int val)
    {
        setValue(LINE_AXIS, val);
        fireParameterChanged(LINE_AXIS);
    }

    public int[] getPointCoords()
    {
        return (int[])getValue(COORDS);
    }
   
    public int[] getLineCoords()
    {
        return (int[])getValue(LINE_COORDS);
    }
   

}
