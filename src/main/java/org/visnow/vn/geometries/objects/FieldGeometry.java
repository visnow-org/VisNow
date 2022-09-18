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
 
package org.visnow.vn.geometries.objects;

import java.awt.Color;
import javax.swing.event.ChangeEvent;
import org.jogamp.java3d.Transform3D;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.objects.generics.OpenTransformGroup;
import org.visnow.vn.geometries.parameters.PresentationParams;
import org.visnow.vn.geometries.parameters.TransformParams;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski
 * <p>
 * University of Warsaw, ICM
 */
abstract public class FieldGeometry extends DataMappedGeometryObject
{

    protected Field field;

    protected OpenBranchGroup geometries = new OpenBranchGroup("field geometry");
    protected TransformParams transformParams = null;
    protected OpenTransformGroup transformedGeometries = new OpenTransformGroup("transformed field geometry");
    protected boolean ignoreUpdate = false;

    public FieldGeometry()
    {
        this("");
    }

    public FieldGeometry(String name)
    {
        this.name = name;
        debug = VisNow.isDebug();
    }

    public FieldGeometry(PresentationParams presentationParams)
    {
        this("", presentationParams);
    }

    public FieldGeometry(String name, PresentationParams presentationParams)
    {
        super(name, presentationParams.getDataMappingParams());
        transformParams = presentationParams.getTransformParams();
        transformParams.addChangeListener(
            evt -> updateFromTransformParams(evt));
        debug = VisNow.isDebug();
    }

    public void fireBgrColorChanged(Color color)
    {
        ColorEvent e = new ColorEvent(this, color);
        for (ColorListener colorListener : bgrColorListenerList)
            colorListener.colorChoosen(e);
    }

    abstract public void createGeometry(Field inField);

    abstract public OpenBranchGroup getGeometry(Field inField);

    abstract public void updateGeometry(Field inField);

    abstract public void updateCoords(boolean force);

    abstract public void updateCoords(FloatLargeArray coords);

    abstract public void updateCoords();

    abstract public void updateDataMap();

    abstract public OpenBranchGroup getGeometry();

    abstract public boolean setField(Field inField);

    abstract public Field getField();

    /**
     * @return the ignoreUpdate
     */
    public boolean isIgnoreUpdate()
    {
        return ignoreUpdate;
    }

    /**
     * @param ignoreUpdate the ignoreUpdate to set
     */
    public void setIgnoreUpdate(boolean ignoreUpdate)
    {
        this.ignoreUpdate = ignoreUpdate;
    }
    
    protected void updateFromTransformParams(ChangeEvent evt)
    {
        if (transformParams.isInternalize()) {
            float[][] mat = transformParams.getMatrix();
            if (field.hasCoords()) 
                for (long node = 0; node < field.getNNodes(); node++) {
                    float[] u = new float[3];
                    LargeArrayUtils.arraycopy(field.getCurrentCoords(), 3 * node, u, 0, 3);
                    float[] v = new float[3];
                    for (int i = 0; i < v.length; i++) {
                        v[i] = mat[i][3];
                        for (int j = 0; j < v.length; j++) 
                            v[i] += mat[i][j] * u[j];
                    }
                    LargeArrayUtils.arraycopy(v, 0, field.getCurrentCoords(), 3 * node, 3);    
                }
            else {
                float[][] inAffine =  ((RegularField)field).getAffine();
                float[][] outAffine = new float[4][3];
                for (int i = 0; i < outAffine.length; i++) {
                    float[] fs = outAffine[i];
                    if (i == 3)
                        for (int j = 0; j < fs.length; j++)
                            fs[j] = inAffine[3][j] + mat[j][3];
                    else
                        for (int j = 0; j < fs.length; j++) 
                            for (int k = 0; k < fs.length; k++)
                                fs[j] += inAffine[k][j] * mat[i][k];
                }
                for (int i = 0; i < 4; i++) 
                    System.arraycopy(outAffine[i], 0, inAffine[i], 0, 3);
            }    
            transformParams.setInternalize(false);
            transformParams.resetTransform();
            updateExtents();
        }
        transformedGeometries.setTransform(new Transform3D(transformParams.getTransform()));
    }

    
}
