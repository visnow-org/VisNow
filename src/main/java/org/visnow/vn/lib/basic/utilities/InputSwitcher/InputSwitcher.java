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

package org.visnow.vn.lib.basic.utilities.InputSwitcher;

import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;
import static org.visnow.vn.lib.basic.utilities.InputSwitcher.InputSwitcherShared.*;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 *
 * @author Krzysztof S. Nowinski
 * Warsaw University, ICM
 */
public class InputSwitcher extends OutFieldVisualizationModule
{
    public static final int N_PORTS = 5;
    public static final String[] PORT_NAMES = 
        {"inField0", "inField", "inField2", "inField3", "inField4", };

    public static InputEgg[]  inputEggs  = null;
    public static OutputEgg[] outputEggs = null;
    
    protected Field[] fields     = new Field[N_PORTS];
    protected Field[] lastFields = new Field[N_PORTS];
    
    protected int nIn = 0;
    
    protected Field[]  inFields;
    protected String[] inputFieldNames;
    
    int lastIndex = -1;
    protected GUI computeUI =    null;
    protected boolean fromGUI =  false;
    
    

    public InputSwitcher()
    {
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParams(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
        parameters.addParameterChangelistener((String name) -> {
            if (nIn == 0 || 
                name.equals(META_INPUT_FIELDS_STRING) ||
                parameters.get(SELECTED_FIELD) == lastIndex) {
                fromGUI = false;
                return;
            }
            lastIndex = parameters.get(SELECTED_FIELD);
            fromGUI = true;
            startAction();
        });
        setPanel(ui);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
       return InputSwitcherShared.createDefaultParameters();
    }
  
    @Override
    public void onActive()
    {
        if (!fromGUI) {
            int nChanged = 0;
            nIn = 0;
            for (int i = 0; i < N_PORTS; i++) {
                if (getInputFirstValue(PORT_NAMES[i]) == null) {
                    fields[i] = null;
                    if (lastFields[i] != null)
                       nChanged += 1; 
                }
                else {
                    fields[i] = ((VNField)getInputFirstValue(PORT_NAMES[i])).getField();
                    if (lastFields[i] == null || lastFields[i] != fields[i])
                       nChanged += 1; 
                    nIn += 1;
                }
            }
            if (nIn == 0 || nChanged == 0)
                return;
            inFields = new Field[nIn];
            inputFieldNames = new String[nIn];
            for (int i = 0, j = 0; i < N_PORTS; i++) 
                if (fields[i] != null) {
                    inFields[j] = fields[i];
                    inputFieldNames[j] = "" + j + ": " + inFields[j].getName() + " " + inFields[j].getType();
                    j += 1;
            }
            parameters.set(META_INPUT_FIELDS, inputFieldNames);
            computeUI.updateList();
        }
        fromGUI = false;
        if (parameters.get(SELECTED_FIELD) >= 0 && parameters.get(SELECTED_FIELD) < nIn)
            outField = inFields[parameters.get(SELECTED_FIELD)];
        if (outField == null)
            return;
        if (outField != null && outField instanceof RegularField) {
            setOutputValue("outRegularField", new VNRegularField((RegularField) outField));
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", null);
        } else if (outField != null && outField instanceof IrregularField) {
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", new VNIrregularField((IrregularField) outField));
            setOutputValue("outPointField", null);
        } else if (outField != null && outField instanceof PointField) {
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", new VNPointField((PointField) outField));
        } else {
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", null);
        }
        prepareOutputGeometry();
        show();
    }
}
