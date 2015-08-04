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
package pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer;

import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class Params extends Parameters
{

    public static enum ShadingType {NO_SHADOW, TRANSPARENCY_GRADIENT, COMPONENT_GRADIENT};
    public static final String SHADING_TYPE      = "shading type";
    public static final String SHADING_COMPONENT = "shading component";
    public static final String SHADING_RANGE     = "shading range";
    public static final String SHADING_INTENSITY = "shading intensity";
    public static final String OUTPUT            = "output";
    private DataMappingParams dataMappingParams = null;

    @SuppressWarnings("unchecked")
    public Params()
    {
        super(eggs);
    }

    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<ShadingType>(SHADING_TYPE, ParameterType.dependent, ShadingType.NO_SHADOW),
        new ParameterEgg<String>(SHADING_COMPONENT, ParameterType.dependent, ""),
        new ParameterEgg<float[]>(SHADING_RANGE, ParameterType.dependent, new float[]{.2f,1}),
        new ParameterEgg<Float>(SHADING_INTENSITY, ParameterType.dependent, .3f),
        new ParameterEgg<Boolean>(OUTPUT, ParameterType.dependent, false)};


    public void setOutCroppedField()
    {
        fireParameterChanged(OUTPUT);
    }

    public DataMappingParams getDataMappingParams()
    {
        return dataMappingParams;
    }

    public void setDataMappingParams(DataMappingParams dataMappingParams)
    {
        this.dataMappingParams = dataMappingParams;
        dataMappingParams.getTransparencyParams().getComponentRange().setPrefereNull(false);
    }

    public ShadingType getShadingType()
    {
        return (ShadingType) getValue(SHADING_TYPE);
    }

    public void setShadingType(ShadingType shadow)
    {
        setValue(SHADING_TYPE, shadow);
        fireParameterChanged(SHADING_TYPE);
    }

    public String getShadingComponent()
    {
        return (String) getValue(SHADING_COMPONENT);
    }

    public void setShadingComponent(String shadow)
    {
        setValue(SHADING_COMPONENT, shadow);
        fireParameterChanged(SHADING_COMPONENT);
    }

    public float[] getShadingRange()
    {
        return (float[]) getValue(SHADING_RANGE);
    }

    public void setShadingRange(float[] shadowRange)
    {
        setValue(SHADING_RANGE, shadowRange);
        fireParameterChanged(SHADING_RANGE);
    }
    
    public float getShadingIntensity()
    {
        return (Float) getValue(SHADING_INTENSITY);
    }

    public void setShadingIntensity(float shadowIntensity)
    {
        setValue(SHADING_INTENSITY, shadowIntensity);
        fireParameterChanged(SHADING_INTENSITY);
    }
}
