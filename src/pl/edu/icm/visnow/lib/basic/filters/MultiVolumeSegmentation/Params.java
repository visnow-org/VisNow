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
package pl.edu.icm.visnow.lib.basic.filters.MultiVolumeSegmentation;

import pl.edu.icm.jscic.DataContainer;
import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.lib.gui.ComponentBasedUI.value.ComponentValue;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Params extends Parameters
{

    protected ComponentValue threshold = new ComponentValue();
    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>("label component", ParameterType.dependent, 0),
        new ParameterEgg<Integer>("min label", ParameterType.dependent, 0),
        new ParameterEgg<Integer>("max label", ParameterType.dependent, 0)
    };
    

    public Params()
    {
        super(eggs);
        threshold.addNull(false).
                  numericsOnly(true).
                  scalarsOnly(true).
                  continuousUpdate(false);
    }

    public void setContainer(DataContainer inField)
    {
        threshold.setContainer(inField);
    }

    public int getComponent()
    {
        return threshold.getComponentIndex();
    }
    
    public float getThr()
    {
        return threshold.getValue();
    }

    public ComponentValue getThreshold()
    {
        return threshold;
    }
    
    public int getLabelComponent()
    {
        return (Integer) getValue("label component");
    }

    public void setLabelComponent(int component)
    {
        setValue("label component", component);
    }
    
    public int getMinLabel()
    {
        return (Integer) getValue("min label");
    }

    public void setMinLabel(int m)
    {
        setValue("min label", m);
    }
    
    public int getMaxLabel()
    {
        return (Integer) getValue("max label");
    }

    public void setMaxLabel(int m)
    {
        setValue("max label", m);
    }
    
}
