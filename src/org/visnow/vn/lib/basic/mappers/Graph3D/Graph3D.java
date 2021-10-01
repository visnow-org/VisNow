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

package org.visnow.vn.lib.basic.mappers.Graph3D;

import org.visnow.jscic.RegularField;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.parameters.RenderingParams;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.graph3d.AbstractGraph3D;
import org.visnow.vn.lib.utils.graph3d.GenericGraph3DGUI;
import static org.visnow.vn.lib.utils.graph3d.GenericGraph3DShared.ADJUSTING;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Graph3D extends AbstractGraph3D
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    GenericGraph3DGUI computeUI;
    public Graph3D()
    {
        outObj.setName("graph3D");
        parameters.addParameterChangelistener((String name) -> {
            if (parameters.get(ADJUSTING)) {
                newOutFieldStructure = false;
                updateCoords();
                if (irregularFieldGeometry != null)
                    irregularFieldGeometry.updateCoords();
                if (regularFieldGeometry != null)
                    regularFieldGeometry.updateCoords();
            } else {
                newOutFieldStructure = true;
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(() -> {
            genericGUI = computeUI = new GenericGraph3DGUI();
            computeUI.setParameters(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
    }

    @Override
    protected void updateCoords()
    {
        updateScale();
        for (int i = 0, l = 0; i < inField.getNNodes(); i++) {
            float v = scale * (vals[i] - base);
            for (int j = 0; j < 3; j++, l++)
                outCoords[l] = inCoords[l] + v * normals[l];
        }
        outField.setCurrentCoords(new FloatLargeArray(outCoords));
    }

    @Override
    protected void updateOutputData()
    {
        outField.getComponents().clear();
        for (DataArray dta : inField.getComponents()) {
            DataArray out = dta.cloneShallow();
            dta.setCurrentTime(lastTime);
            outField.addComponent(out);
        }
    }

    @Override
    public void createOutField()
    {
        if (inField instanceof RegularField) {
            outField = outRegularField = ((RegularField)inField).cloneShallow();
            outIrregularField = null;
        }
        else {
            outField = outIrregularField = ((IrregularField)inField).cloneShallow();
            outRegularField = null;
        }
        createGraph3DData();
        outCoords = new float[3 * (int)inField.getNNodes()];
        updateCoords();
    }

    @Override
    protected void updateRenderingParams()
    {
        renderingParams.setShadingMode(RenderingParams.GOURAUD_SHADED);
    }

    @Override
    public void onActive()
    {
        super.onActive();
        if (outField == null) {
            setOutputValue("irregularGraphField", null);
            setOutputValue("regularGraphField", null);
            return;
        }
        if (inField instanceof RegularField) {
            setOutputValue("regularGraphField", new VNRegularField((RegularField)outField));
            setOutputValue("irregularGraphField", null);
        }
        else {
            setOutputValue("irregularGraphField", new VNIrregularField((IrregularField)outField));
            setOutputValue("regularGraphField", null);
        }
    }

}
