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
package org.visnow.vn.lib.basic.testdata.DevelopmentTestRegularField;

import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.lib.basic.testdata.DevelopmentTestRegularField.Geometries.AffineOrthogonal;

/* Default geometry */
/**
 *
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl), Warsaw University, ICM
 */
public final class Params extends Parameters
{

    private static final ParameterEgg[] eggs = new ParameterEgg[]{
        /* "dimensions" parameter is used to pass dims[]. */
        new ParameterEgg<int[]>("dims", ParameterType.independent, null),
        /* Order of components will be important in the resulting field. */
        new ParameterEgg<String[]>("componentsClassNames", ParameterType.independent, null),
        new ParameterEgg<String>("geometryClassName", ParameterType.independent, null),
        new ParameterEgg<Boolean>("maskSetting", ParameterType.independent, null)
    };

    public Params()
    {
        super(eggs);

        /* Default values. */
        this.setValue("dims", new int[]{120, 95, 135});

        this.setValue("componentsClassNames", DevelopmentTestRegularField.getComponentsClassNames());
        this.setValue("geometryClassName", AffineOrthogonal.class.getSimpleName());

        this.setValue("maskSetting", Boolean.FALSE);
    }

    public void setDims(int[] dataDimensions)
    {
        if (dataDimensions != null) {
            int[] dims = new int[dataDimensions.length];
            for (int i = 0; i < dataDimensions.length; i++) {
                dims[i] = Math.max(1, dataDimensions[i]);
            }
            this.setValue("dims", dims);
        }
    }

    public int[] getDims()
    {
        return (int[]) this.getValue("dims");
    }

    public void setComponentsClassNames(String[] dataComponentClassNames)
    {
        this.setValue("componentsClassNames", dataComponentClassNames);
    }

    public String[] getComponentsClassNames()
    {
        return (String[]) this.getValue("componentsClassNames");
    }

    public void setGeometryClassName(String geometryClassName)
    {
        this.setValue("geometryClassName", geometryClassName);
    }

    public String getGeometryClassName()
    {
        return (String) this.getValue("geometryClassName");
    }

    public void setMaskSetting(Boolean flag)
    {
        this.setValue("maskSetting", flag);
    }

    public Boolean getMaskSetting()
    {
        return (Boolean) this.getValue("maskSetting");
    }
}
