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

package pl.edu.icm.visnow.lib.basic.utilities.Clipboard;

import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.lib.basic.writers.FieldWriter.FieldWriterFileFormat;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.io.VisNowFieldWriter;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Clipboard extends OutFieldVisualizationModule
{
    private static final Map<String, Field> clipboard = new HashMap<>();
    private static Vector<Clipboard> clipboardModules = new Vector<>();
    private GUI computeUI = null;
    private Params params;
    private String lastSel = null;

    public Clipboard()
    {
        parameters = params = new Params();
        params.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            { 
                String sel = params.getFieldName();
                switch (name) {
                case "selected field":
                    if (sel != null && !sel.isEmpty() && !sel.equals(lastSel)) {
                        lastSel = sel;
                        startAction();
                    }
                    break;
                case "remove":
                    if (sel != null) {
                        clipboard.remove(sel);
                        updateClipboards();
                    }
                    break;
                case "clear":
                    clipboard.clear();
                    outField = null;
                    updateClipboards();
                    break;
                case "selected directory":
                    for (String string : params.getFieldNames()) {
                        try {
                            if (clipboard.get(string).getNNodes() < 1000)
                                VisNowFieldWriter.writeField(clipboard.get(string), params.getDirName() + "/" + string, FieldWriterFileFormat.VNF_ASCII, false);
                            else
                                VisNowFieldWriter.writeField(clipboard.get(string), params.getDirName() + "/" + string, FieldWriterFileFormat.VNF_BINARY, false);
                        } catch (Exception e) {
                        }
 
                    }
                    break;
                }
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            public void run()
            {
                computeUI = new GUI();
                computeUI.setParams(params);
                computeUI.setClipboard(clipboard);
                outObj.setName("clipboard");
                ui.addComputeGUI(computeUI);
                setPanel(ui);
            }
        });
    }
    
    @Override
    public void onInitFinishedLocal()
    {
        clipboardModules.add(this);
    }
    
    @Override
    public void onDelete()
    {
        super.onDelete();
        clipboardModules.remove(this);
    }
    
    private static void updateClipboards()
    {
        for (Clipboard clipboardModule : clipboardModules) {
            clipboardModule.update();
        }
    }
    
    protected void update()
    {
        if (clipboard.isEmpty()) {
            outField = null;
            outRegularField = null;
            outIrregularField = null;
            startAction();
        }
        computeUI.updateList();
        if (outField == null)
            ui.getPresentationGUI().setVisible(false);
    }
    
    public static final void add(String name, Field field)
    {
        clipboard.put(name, field.cloneShallow());
        updateClipboards();
    }
    
    public static final void add(String name, Object array, int[] dims, int vlen)
    {
        int n = vlen;
        for (int dim : dims) 
            n *= dim;
        DataArray da = null;
        if (array instanceof byte[]) {
            byte[] arr = (byte[]) array;
            if (n == arr.length)
               da = DataArray.create(arr, vlen, name, "", null);
        }
        else if (array instanceof short[]) {
            short[] arr = (short[]) array;
            if (n == arr.length)
               da = DataArray.create(arr, vlen, name, "", null);
        }
        else if (array instanceof int[]) {
            int[] arr = (int[]) array;
            if (n == arr.length)
               da = DataArray.create(arr, vlen, name, "", null);
        }
        else if (array instanceof float[]) {
            float[] arr = (float[]) array;
            if (n == arr.length)
               da = DataArray.create(arr, vlen, name, "", null);
        }
        else if (array instanceof double[]) {
            double[] arr = (double[]) array;
            if (n == arr.length)
               da = DataArray.create(arr, vlen, name, "", null);
        }
        else if (array instanceof LargeArray && ((LargeArray)array).length() == n)
            da = DataArray.create(array, vlen, name, "", null);
        if (da != null) {
            da.recomputeStatistics();
            RegularField field = new RegularField(dims);
            field.addComponent(da);
            add(name, field);
        }
    }
    
    public static final void add(String name, Object array, int vlen)
    {
        int[] dims = {0};
        if (array instanceof byte[])
            dims[0] = ((byte[]) array).length;
        else if (array instanceof short[]) 
            dims[0] = ((short[]) array).length;
        else if (array instanceof int[]) 
            dims[0] = ((int[]) array).length;
        else if (array instanceof float[]) 
            dims[0] = ((float[]) array).length;
        else if (array instanceof double[]) 
            dims[0] = ((double []) array).length;
        if (dims[0] > 0 && dims[0] % vlen == 0) {
            dims[0] /= vlen;
            add(name, array, dims, vlen);
        }
    }
    
    public static final void add(String name, Object array)
    {
        add(name, array, 1);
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
        if (clipboard.isEmpty()){
            outField = null;
            outRegularField = null;
            outIrregularField = null;
        }
        else
            outField = get(params.getFieldName());
        if (outField == null || outField.getNComponents() < 1) {
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
        }
        else if (outField instanceof RegularField) {
            setOutputValue("outRegularField", new VNRegularField((RegularField) outField));
            setOutputValue("outIrregularField", null);
        } else if (outField instanceof IrregularField) {
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", new VNIrregularField((IrregularField) outField));
        }
        if (params.showGeom()) {
            prepareOutputGeometry();
            show();
        }
    }

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

}
