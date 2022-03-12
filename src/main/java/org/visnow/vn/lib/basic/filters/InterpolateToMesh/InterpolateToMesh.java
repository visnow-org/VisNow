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

package org.visnow.vn.lib.basic.filters.InterpolateToMesh;

import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.PointField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.field.FieldInterpolateToMesh;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class InterpolateToMesh extends OutFieldVisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    protected Field inField = null;
    protected RegularField inRegularField = null;
    protected Field inMesh = null;
    protected int trueDim;
    protected int nThreads = 1;
    protected int nMeshNodes = 0;
    protected float[] meshCoords;
    protected LogicLargeArray valid = null;
    protected int[] vLens;
    protected String[] names;
    protected DataArray[] inData;
    protected LargeArray[] outData;

    public InterpolateToMesh()
    {
        setPanel(ui);
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null || getInputFirstValue("inMesh") == null)
            return;
        Field field = ((VNField) getInputFirstValue("inField")).getField();
        if (field == null)
            return;
        if (inField != field) {
            inField = field;
            trueDim = inField.getTrueNSpace();
        }
        Field mesh = ((VNField) getInputFirstValue("inMesh")).getField();
        if (mesh == null || trueDim < mesh.getTrueNSpace())
            return;
        if (inMesh != mesh)
            inMesh = mesh;
        nMeshNodes = (int) inMesh.getNNodes();

        if (inField.hasCoords()) {
            outField = new FieldInterpolateToMesh(inField, inMesh).interpolate();
        } else {
            outField = inMesh.cloneShallow();
            if (inMesh.hasCoords())
                meshCoords = inMesh.getCurrentCoords().getData();
            else if (inMesh instanceof RegularField)
                meshCoords = ((RegularField) inMesh).getCoordsFromAffine().getData();
            else
            return;
            inRegularField = (RegularField) inField;
            org.visnow.vn.lib.utils.InterpolateToMesh.updateOutField(inRegularField, outField);
        }

        setOutputValue("outPointField", null);
        setOutputValue("outRegularField", null);
        setOutputValue("outIrregularField", null);
        if (outField instanceof RegularField)
            setOutputValue("outRegularField", new VNRegularField((RegularField)outField));
        else if (outField instanceof IrregularField)
            setOutputValue("outIrregularField", new VNIrregularField((IrregularField)outField));
        else if (outField instanceof PointField)
            setOutputValue("outPointField", new VNPointField((PointField)outField));
        prepareOutputGeometry();
        show();
    }
}
