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
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class AnimatedStreamParams extends Parameters
{

    public static final int FORWARD = 1;
    public static final int STOP = 0;
    public static final int BACK = -1;
    
    
    protected static final String SEGMENT_LENGTH = "segment length";
    protected static final String SEGMENT_GAP    = "segment gap";
    protected static final String LINE_WIDTH     = "line width";
    protected static final String COMET          = "comet";
    protected static final String DELAY          = "delay";
    protected static final String ANIMATE        = "animate";

    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>(SEGMENT_LENGTH, ParameterType.dependent, 5),
        new ParameterEgg<Integer>(SEGMENT_GAP, ParameterType.dependent, 1),
        new ParameterEgg<Float>(LINE_WIDTH, ParameterType.dependent, 1.f),
        new ParameterEgg<Boolean>(COMET, ParameterType.independent, true),
        new ParameterEgg<Integer>(DELAY, ParameterType.independent, 0),
        new ParameterEgg<Integer>(ANIMATE, ParameterType.independent, STOP)
    };

    public AnimatedStreamParams()
    {
        super(eggs);
    }

    public int getGap()
    {
        return (Integer) getValue(SEGMENT_GAP);
    }

    public void setGap(int val)
    {
        if (val < 0)
            return;
        setValue(SEGMENT_GAP, val);
        fireParameterChanged(SEGMENT_GAP);
    }

    public int getAnimate()
    {
        return (Integer) getValue(ANIMATE);
    }

    public void setAnimate(int animate)
    {
        setValue(ANIMATE, animate);
        fireParameterChanged(ANIMATE);
    }

    public int getDelay()
    {
        return (Integer) getValue(DELAY);
    }

    public void setDelay(int delay)
    {
        setValue(DELAY, delay);
        fireParameterChanged(DELAY);
    }

    public int getSegmentLength()
    {
        return (Integer) getValue(SEGMENT_LENGTH);
    }

    public void setSegmentLength(int segmentLength)
    {
        if (segmentLength < 3)
            return;
        setValue(SEGMENT_LENGTH, segmentLength);
        fireParameterChanged(SEGMENT_LENGTH);
    }
    
    public boolean isCometEffect()
    {
        return (Boolean)getValue(COMET);
    }
    
    public void setCometEffect(boolean val)
    {
        setValue(COMET, val);
        fireParameterChanged(COMET);
    }
    
    public float getLineWidth()
    {
        return (Float)getValue(LINE_WIDTH);
    }
    
    public void setLineWidth(float val)
    {
        setValue(LINE_WIDTH, val);
        fireParameterChanged(LINE_WIDTH);
    }
    
}
