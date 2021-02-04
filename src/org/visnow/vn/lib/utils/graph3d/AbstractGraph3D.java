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

package org.visnow.vn.lib.utils.graph3d;

import org.visnow.jscic.RegularField;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.utils.MatrixMath;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import org.visnow.vn.lib.types.VNField;
import static org.visnow.vn.lib.basic.mappers.Graph3D.Graph3DShared.*;
import org.visnow.vn.lib.types.VNRegularField;
import static org.visnow.vn.lib.utils.field.GeometricOrientation.createBoundaryNodeNormals;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public abstract class AbstractGraph3D extends OutFieldVisualizationModule
{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field inField;
    protected DataArray plotDataArray;
    protected boolean newOutFieldStructure = true;

    protected float scale, base;
    protected float phMin, phMax;

    protected int fieldPlane = -1;
    protected float[] inCoords;
    protected float[] outCoords;
    protected float[] normals = null;
    protected float[] vals;
    protected float rMin, rMax;
    protected RegularField outBox = new RegularField(new int[]{2, 2, 2});
    protected float[][] extents = new float[2][3];

    public AbstractGraph3D()
    {
        parameters.addParameterChangelistener((String name) -> {
            switch (name) {
            case SCALE_STRING:
                newOutFieldStructure = false;
                if (parameters.get(ADJUSTING)) {
                    updateCoords();
                    if (outField instanceof RegularField)
                       regularFieldGeometry.updateCoords();
                    else
                       irregularFieldGeometry.updateCoords();
                }
                else
                    startAction();
                break;
            default:
                newOutFieldStructure = false;
                startAction();
                break;
            }
        });
        parameters.get(COMPONENT).addChangeListener((e) -> {
            startAction();
        });
        outBox.addComponent(DataArray.create(new int[]{0, 1, 2, 3, 4, 5, 6, 7}, 1, "dummy"));
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(COMPONENT,    new ComponentFeature(true, false, false, false, false, true)),
            new Parameter<>(SCALE,        .3f),
            new Parameter<>(GLOBAL_RANGE, false),
            new Parameter<>(ZERO_BASED,   true),
            new Parameter<>(ADJUSTING,    false),
            new Parameter<>(UPDATING,     false),
        };
    }

    protected void updateScale()
    {
        scale = (float)(parameters.get(SCALE) * inField.getDiameter());
        if (parameters.get(GLOBAL_RANGE))
            scale  /= (float)(plotDataArray.getPreferredMaxValue()     - plotDataArray.getPreferredMinValue());
        else
            scale  /= (float)(plotDataArray.getMaxValue()     - plotDataArray.getMinValue());
        if (Float.isInfinite(scale) || Float.isNaN(scale))
            scale = 1;
        base = parameters.get(ZERO_BASED)?
                     (float)(plotDataArray.getPreferredMinValue() -
                             plotDataArray.getPreferredPhysMinValue() *
                            (plotDataArray.getPreferredMaxValue()     - plotDataArray.getPreferredMinValue()) /
                            (plotDataArray.getPreferredPhysMaxValue() - plotDataArray.getPreferredPhysMinValue())):
                     (float) plotDataArray.getPreferredMinValue();
    }

    protected void createGraph3DData()
    {
        if (inField.hasCoords())
            inCoords = inField.getCurrentCoords().getData();
        else
            inCoords = ((RegularField)inField).getCoordsFromAffine().getData();
        plotDataArray = inField.getComponent(parameters.get(COMPONENT).getComponentName());

        vals = plotDataArray.getVectorLength() == 1 ?
                       plotDataArray.getRawFloatArray().getData() :
                       plotDataArray.getVectorNorms().getData();
        if (parameters.get(GLOBAL_RANGE)) {
            rMax = (float)plotDataArray.getPreferredMaxValue();
            rMin = (float)plotDataArray.getPreferredMinValue();
        }
        else {
            rMax = (float)plotDataArray.getMaxValue();
            rMin = (float)plotDataArray.getMinValue();
        }
        if (parameters.get(ZERO_BASED)) {
            double dataZero = plotDataArray.getSchema().dataPhysToRaw(0);
            if (rMin > dataZero)
                rMin = (float)dataZero;
            if (rMax < dataZero)
                rMax = (float)dataZero;
        }
        phMin = (float)plotDataArray.getSchema().dataRawToPhys(rMin);
        phMax = (float)plotDataArray.getSchema().dataRawToPhys(rMax);
        fieldPlane = inField.getPlaneOrientationAxis();
        if (fieldPlane >= 0) {
            normals = new float[3 * (int)inField.getNNodes()];
            for (int i = 0; i < normals.length; i += 3) {
                normals[i] = normals[i + 1] = normals[i + 2] = 0;
                normals[i + fieldPlane] = 1;
            }
        }
        else {
            if (inField.getNormals() == null && inField instanceof IrregularField)
                    createBoundaryNodeNormals((IrregularField)inField);
            normals = inField.getNormals().getData();
        }

        base = parameters.get(ZERO_BASED) ?
                     (float)(plotDataArray.getPreferredMinValue() -
                             plotDataArray.getPreferredPhysMinValue() *
                            (plotDataArray.getPreferredMaxValue()     - plotDataArray.getPreferredMinValue()) /
                            (plotDataArray.getPreferredPhysMaxValue() - plotDataArray.getPreferredPhysMinValue())):
                     (float) plotDataArray.getPreferredMinValue();
    }

    protected void updateOutBox()
    {
        String[] inCoordsUnits = inField.getCoordsUnits();
        String[] coordsUnits   = new String[3];
        String[] axesNames     = inField.getAxesNames();
        if (axesNames == null || axesNames.length < 3)
            axesNames = new String[] {"x", "y", "z"};
        System.arraycopy(inCoordsUnits, 0, coordsUnits, 0, 3);
        outField.updatePreferredExtents();
        outField.setCoordsUnits(coordsUnits);
        float[][] ext =   outField.getExtents();
        float[][] phExt = outField.getPhysicalExtents();
        if (fieldPlane >= 0) {
            phExt[0][fieldPlane] = phMin;
            phExt[1][fieldPlane] = phMax;
            outField.setPreferredExtents(ext, phExt);
            axesNames[fieldPlane] = plotDataArray.getName();
            coordsUnits[fieldPlane] = plotDataArray.getUnit();
        }
        outField.setAxesNames(axesNames);
        outField.setCoordsUnits(coordsUnits);
        outBox.setAffine(MatrixMath.computeAffineFromExtents(outBox.getDims(), ext));
        outBox.setPreferredExtents(outField.getExtents(), outField.getPhysicalExtents());
        //set axes names
        outBox.setAxesNames(axesNames);
        outBox.setCoordsUnits(coordsUnits);
    }

    abstract public void createOutField();

    abstract protected void updateCoords();

    abstract protected void updateOutputData();

    abstract protected void updateRenderingParams();

    protected void additionalParamsSetting(Field in)
    {
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null)
            return;
        Field in = ((VNField) getInputFirstValue("inField")).getField();
        if (in instanceof RegularField && ((RegularField)in).getDims().length == 3 ||
            in instanceof IrregularField && ((IrregularField)in).hasCells3D()) {
            outField = null;
            return;
        }
        newOutFieldStructure |= (inField == null || !in.isStructureCompatibleWith(inField));
        if (inField == null || !in.isDataCompatibleWith(inField)) {
            parameters.get(COMPONENT).setContainerSchema(in.getSchema());
            additionalParamsSetting(in);
        }
        inField = in;
        createGraph3DData();
        if (newOutFieldStructure)
            createOutField();
        else
            updateCoords();
        updateOutputData();
        outField.setCurrentCoords(new FloatLargeArray(outCoords));
        updateOutBox();
        setOutputValue("outField", new VNRegularField(outBox));
        if (newOutFieldStructure)
            prepareOutputGeometry();
        outObj.setExtents(extents);
        newOutFieldStructure = false;
        updateRenderingParams();
        show();
    }
}
