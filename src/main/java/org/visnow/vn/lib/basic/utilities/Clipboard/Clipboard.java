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

package org.visnow.vn.lib.basic.utilities.Clipboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.IntLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.lib.basic.utilities.Clipboard.ClipboardShared.*;
import org.visnow.vn.lib.types.VNPointField;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Clipboard extends OutFieldVisualizationModule
{

    private static final Map<String, Field> clipboard = new HashMap<>();
    private static List<GUI> guis = new ArrayList<>();
    private GUI computeUI = null;
    private String lastSel = null;

    public Clipboard()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                String sel = parameters.get(SELECTED_FIELD_NAME);
                if (name.equals(SELECTED_FIELD_NAME.getName()) && sel != null && !sel.isEmpty() && !sel.equals(lastSel)) {
                    lastSel = sel;
                    startAction();
                } else if (name.equals(REMOVE.getName()) && sel != null && !sel.isEmpty()) {
                    clipboard.remove(sel);
                    if (sel.equals(lastSel)) {
                        lastSel = null;
                    }
                    updateGUIs();
                    startAction();
                } else if (name.equals(CLEAR.getName())) {
                    clipboard.clear();
                    lastSel = null;
                    updateGUIs();
                    startAction();
                } else if (name.equals(CREATE_GEOMETRIES.getName())) {
                    startAction();
                }
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                guis.add(computeUI);
                ui.addComputeGUI(computeUI);
                setPanel(ui);
                computeUI.setParameters(parameters);
                computeUI.setClipboard(clipboard);
            }
        });
    }

    @Override
    public void onDelete()
    {
        guis.remove(computeUI);
    }

    private static void updateGUIs()
    {
        for (GUI gui : guis)
            gui.updateList();
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return ClipboardShared.createDefaultParameters();
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    public static final void add(String name, Field field)
    {
        int i = 0;
        String fieldname = name;
        while (clipboard.containsKey(fieldname)) {
            i++;
            fieldname = name + "(" + Integer.toString(i) + ")";
        }
        Field shallowCopy = field.cloneShallow();
        shallowCopy.setName(fieldname);
        clipboard.put(fieldname, shallowCopy);
        updateGUIs();
    }

    public static final void add(String name, Object array, long[] dims, boolean coords)
    {
        if (dims == null || dims.length < 1 || dims.length > 3) 
            throw new IllegalArgumentException("dims == null || dims.length < 1 || dims.length > 3");
        long nNodes = 1;
        for (long dim : dims) 
            nNodes *= dim;
        RegularField field = null;
        if (array instanceof FloatLargeArray && ((FloatLargeArray)array).length() == 3 * nNodes) {
            field = new RegularField(dims);
            field.setCoords((FloatLargeArray)array, 0);
            LongLargeArray ind = new LongLargeArray(nNodes);
            for (long i = 0; i < nNodes; i++) 
                ind.set(i, i);
            field.addComponent(DataArray.create(ind, 1, "indices"));
        }
        else if (array instanceof float[] && ((float[])array).length == 3 * nNodes) {
            field = new RegularField(dims);
            field.setCoords(new FloatLargeArray((float[])array), 0);
            LongLargeArray ind = new LongLargeArray(nNodes);
            for (long i = 0; i < nNodes; i++) 
                ind.set(i, i);
            field.addComponent(DataArray.create(ind, 1, "indices"));
        }
        else
            throw new IllegalArgumentException("wrong array type or length");
        add(name, field);
    }
    
    public static final void add(String name, Object array, long[] dims, int vlen)
    {
        if (dims == null || dims.length < 1 || dims.length > 3 || vlen < 1) {
            throw new IllegalArgumentException("dims == null || dims.length < 1 || dims.length > 3 || vlen < 1");
        }
        RegularField field = new RegularField(dims);
        DataArray da = DataArray.create(array, vlen, name, "", null);
        field.addComponent(da);
        add(name, field);
    }
    
    public static final void add(String name, Object array, int[] dims, int vlen)
    {
        if (dims == null || dims.length < 1 || dims.length > 3 || vlen < 1) {
            throw new IllegalArgumentException("dims == null || dims.length < 1 || dims.length > 3 || vlen < 1");
        }
        RegularField field = new RegularField(dims);
        DataArray da = DataArray.create(array, vlen, name, "", null);
        field.addComponent(da);
        add(name, field);
    }
    
    
    public static final void add(String name, Object array, boolean coords)
    {
        PointField field = null;
        if (array instanceof float[]) {
            float[] crd = (float[])array;
            if (crd.length % 3 == 0) {
                int nNodes = crd.length / 3;
                field = new PointField(nNodes);
                field.setCoords(new FloatLargeArray(crd), 0);
                LongLargeArray ind = new LongLargeArray(nNodes);
                for (long i = 0; i < nNodes; i++) 
                    ind.set(i, i);
                field.addComponent(DataArray.create(ind, 1, "indices"));
            }
        }
        else if (array instanceof FloatLargeArray) {
            FloatLargeArray crd = (FloatLargeArray)array;
            if (crd.length() % 3 == 0) {
                long nNodes = crd.length() / 3;
                field = new PointField(nNodes);
                field.setCoords(crd, 0);
                LongLargeArray ind = new LongLargeArray(nNodes);
                for (long i = 0; i < nNodes; i++) 
                    ind.set(i, i);
                field.addComponent(DataArray.create(ind, 1, "indices"));
            }
        }
        if (field == null)
            throw new IllegalArgumentException("array of wrong type or length");
        add(name, field);
    }

    public static final void add(String name, Object array, int vlen)
    {
        long nData = 0;
        if (array instanceof byte[])
            nData = ((byte[]) array).length;
        else if (array instanceof short[])
            nData = ((short[]) array).length;
        else if (array instanceof int[])
            nData = ((int[]) array).length;
        else if (array instanceof long[])
            nData = ((long[]) array).length;
        else if (array instanceof float[])
            nData = ((float[]) array).length;
        else if (array instanceof double[])
            nData = ((double[]) array).length;
        else if (array instanceof String[])
            nData = ((String[]) array).length;
        else if (array instanceof LargeArray)
            nData = ((LargeArray) array).length();
        if (nData % vlen == 0) 
            add(name, array, new long[]{nData / vlen}, vlen);
        else 
            throw new IllegalArgumentException("Invalid array type.");
    }

    public static final void add(String name, Object array)
    {
        add(name, array, 1);
    }

    public static final void add(String name, Object array, long[] dims)
    {
        add(name, array, dims, 1);
    }
    
    public static final void add(String name, Object array, int[] dims)
    {
        add(name, array, dims, 1);
    }

    public static final Field get(String name)
    {
        return clipboard.get(name);
    }

    @Override
    public void onActive()
    {
        Parameters p = parameters.getReadOnlyClone();
        notifyGUIs(p, false, false);
        Field tmpField = get(p.get(SELECTED_FIELD_NAME));
        outField = null;
        outRegularField = null;
        outIrregularField = null;
        outPointField = null;
        if (tmpField == null || tmpField.getNComponents() < 1) {            
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
            setOutputValue("outPointField", null);
        } else {
            if (p.get(CREATE_GEOMETRIES)) {
                outField = tmpField;                
            }
            if (tmpField instanceof RegularField) {
                setOutputValue("outRegularField", new VNRegularField((RegularField) tmpField));
                setOutputValue("outIrregularField", null);
                setOutputValue("outPointField", null);
            } else if (tmpField instanceof IrregularField) {
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", new VNIrregularField((IrregularField) tmpField));
                setOutputValue("outPointField", null);
            } else if (tmpField instanceof PointField) {
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", null);
                setOutputValue("outPointField", new VNPointField((PointField) tmpField));
            }
        }
        prepareOutputGeometry();
        show();
    }

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

}
