//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.basic.mappers.Isovolume;

import javax.swing.event.ChangeEvent;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import static org.visnow.vn.gui.widgets.RunButton.RunState.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.field.subset.subvolume.IrregularFieldSplitter;
import org.visnow.vn.lib.utils.field.subset.subvolume.RegularFieldSplitter;
import static org.visnow.vn.lib.basic.mappers.Isovolume.IsovolumeShared.*;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class Isovolume extends OutFieldVisualizationModule {

    /**
     *
     * inField - a 3D field to create isovolume; at least one scalar data
     * component must be present.
     * <p>
     * outField - isovolume field will be created by update method - can be
     * void, can contain no node data (geometry only)
     *
     */
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field inField;

    protected IrregularField irregularInField;

    protected RegularField regularInField;
    protected GUI computeUI = null;
    protected boolean fromGUI = false;
    protected boolean debug = true;
    protected boolean ignoreUI = false;
    private int runQueue = 0;

    public Isovolume() {
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParams(parameters);
            ui.addComputeGUI(computeUI);
        });
        outObj.setName("isovolume");
        parameters.addParameterChangelistener((String name) -> {
            if (!parameters.isParameterActive())
                return;
            if (name != null && name.equals(RUNNING_MESSAGE.getName()) && parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                runQueue++;
                startAction();
            } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                startAction();
        });
        setPanel(ui);
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
        return IsovolumeShared.createDefaultParametersAsList();
    }

    @Override
    public void onActive() {
        if (getInputFirstValue("inField") != null) {
            if (!fromGUI) {
                ignoreUI = true;
                VNField inFld = (VNField) getInputFirstValue("inField");
                if (inFld != null) {
                    Field newInField = inFld.getField();
                    if (newInField == null || newInField.getNComponents() < 1) {
                        ignoreUI = false;
                        return;
                    }
                    if (inField == null || inField != newInField) {
                        inField = newInField;
                        parameters.get(THRESHOLD).setContainer(inField);
                        outField = outIrregularField = null;
                        if (parameters.get(RUNNING_MESSAGE) == NO_RUN) {
                            prepareOutputGeometry();
                            show();
                        }
                    }
                    ignoreUI = false;
                }
            }
            fromGUI = false;
            if (parameters.get(RUNNING_MESSAGE) == NO_RUN)
                return;
            parameters.set(RUNNING_MESSAGE, NO_RUN);

            DataArray isoDataArray = inField.getComponent(parameters.get(THRESHOLD).getComponentName());
            float thr = parameters.get(THRESHOLD).getValue();
            if (inField instanceof IrregularField)
                outIrregularField = IrregularFieldSplitter.splitField((IrregularField)inField, isoDataArray.getRawFloatArray(), isoDataArray.getVectorLength(),
                                                                      thr, parameters.get(ABOVE));
            else
                outIrregularField = RegularFieldSplitter.splitField((RegularField)inField, isoDataArray.getRawFloatArray(), isoDataArray.getVectorLength(),
                                                                     thr, parameters.get(ABOVE));
            if (outIrregularField != null) {
                setOutputValue("outField", new VNIrregularField(outIrregularField));
            } else {
                setOutputValue("outField", null);
            }
            outField = outIrregularField;
            prepareOutputGeometry();
            show();
        }
    }
}
