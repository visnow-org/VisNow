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

package org.visnow.vn.lib.basic.filters.AccumulateTimesteps;

import java.util.ArrayList;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.lib.basic.filters.AccumulateTimesteps.AccumulateTimestepsShared.*;
import static org.visnow.vn.lib.utils.field.MergeTimesteps.*;
import static org.visnow.vn.lib.utils.field.MergeTimesteps.Action.*;

/**
 *
 * @author Krzysztof S. Nowinski
 * Warsaw University, ICM
 */
public class AccumulateTimesteps extends OutFieldVisualizationModule

{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI = null;
    protected Field inField = null;
    protected boolean separate = false;

    public AccumulateTimesteps()
    {
        parameters.addParameterChangelistener((name) -> {
            if (name.equals(RESET_STRING) || name.equals(ACCUMULATE_TIMESTEPS_STRING))
                startAction();
        });
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParameterProxy(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
        outObj.setName("accumulated");
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return AccumulateTimestepsShared.createDefaultParameters();
    }

    private void reset()
    {
        outField = null;
        setOutputValue("regularOutField", null);
        setOutputValue("irregularOutField", null);
        outObj.clearAllGeometry();
    }

    public void setSchema(DataContainerSchema schema, boolean hasCoords, boolean hasTimeCoords, boolean hasMask, boolean hasTimeMask)
    {
        ArrayList<DataArraySchema> compSchemas = schema.getComponentSchemas();
        int nAdded = hasCoords ? 1 : 0;
        if (hasMask)
            nAdded += 1;
        int n = compSchemas.size() + nAdded;
        String[] itemNames = new String[n];
        Action[] itemActions = new Action[n];
        int l = 0;
        for (int i = 0; i < compSchemas.size(); i++, l++) {
            itemNames[l] = compSchemas.get(i).getName();
            if (compSchemas.get(i).getTimeDataSchema().getStartTime() == compSchemas.get(i).getTimeDataSchema().getEndTime())
                itemActions[l] = ACCUMULATE;
            else
                itemActions[l] = MERGE;
        }
        if (hasCoords) {
            itemNames[l] = "coordinates";
            itemActions[l] = hasTimeCoords ? MERGE : ACCUMULATE;
            l += 1;
        }
        if (hasMask) {
            itemNames[l] = "mask";
            itemActions[l] = hasTimeMask ? MERGE : ACCUMULATE;
            l += 1;
        }
        parameters.set(ITEMS, itemNames);
        parameters.set(ACTIONS, itemActions);
    }


    @Override
    public void onActive()
    {
        if (parameters.get(RESET)) {
            reset();
            parameters.set(RESET, false);
            return;
        }
        if (getInputFirstValue("inField") == null)
            return;
        VNField input = ((VNField) getInputFirstValue("inField"));
        inField = input.getField();
        if (inField != null && outField!= null &&
          (!inField.isStructureCompatibleWith(outField)))
            return;
        boolean timeDependentCoords =  inField.hasCoords() && inField.getCoords().getNSteps() > 1;
        boolean timeDependentMask   =  inField.hasMask() &&   inField.getMask().getNSteps() > 1;
        boolean newOutField = outField == null;
        if (outField == null) {
            setSchema(inField.getSchema(), inField.hasCoords(), timeDependentCoords, inField.hasMask(), timeDependentMask);
            if (computeUI != null)
                computeUI.updateGUI(parameters, newOutField);
        }
        if (!parameters.get(ACCUMULATE_TIMESTEPS))
            return;
        if (outField == null)
            outField = init(inField,  parameters.get(ITEMS), parameters.get(ACTIONS));
        else
            outField = mergeTimesteps(outField, inField,
                                      parameters.get(ITEMS), parameters.get(ACTIONS), parameters.get(TIME_INCREMENT));
        if (outField == null) {
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", null);
            return;
        }
        switch (outField.getType()) {
        case FIELD_REGULAR:
            setOutputValue("outRegularField", new VNRegularField((RegularField) outField));
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", null);
            break;
        case FIELD_IRREGULAR:
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", new VNIrregularField((IrregularField) outField));
            setOutputValue("outPointField", null);
            break;
        case FIELD_POINT:
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", new VNPointField((PointField) outField));
            break;
        }
        if (newOutField)
            prepareOutputGeometry();
        show();
    }
}
