//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
//</editor-fold>

package org.visnow.vn.lib.basic.filters.ThresholdCategorization;

import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.ShortLargeArray;
import org.visnow.jlargearrays.UnsignedByteLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.lib.basic.filters.ThresholdCategorization.ThresholdCategorizationShared.*;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ThresholdCategorization extends OutFieldVisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI = null;

    protected Field inField = null;
    private boolean fromGUI = false;


    public ThresholdCategorization()
    {
        parameters.addParameterChangelistener((String name) -> {
            if (inField == null)
                return;
            fromGUI = true;
            if (name.equals(RUN_STRING))
                startAction();
        });
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParams(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return ThresholdCategorizationShared.createDefaultParameters();
    }
    
    private int seg(double v, double[] thr)
    {
        int low = 0 , up = thr.length - 1;
        while (up - low > 1) {
            int mid = (low + up) / 2;
            if (v < thr[mid])
                up = mid;
            else
                low = mid;
        }
        return low;
    }

    @Override
    public void onActive()
    {
        if (!fromGUI) {
            if (getInputFirstValue("inField") == null)
                return;
            inField = ((VNField) getInputFirstValue("inField")).getField();
            if (inField == null)
                return;
            parameters.get(COMPONENT).setContainer(inField);
            computeUI.setComponent();
        }
        else {
            outField = inField.cloneShallow();
            DataArray inDa = inField.getComponent(parameters.get(COMPONENT).getComponentName());
            LargeArray data = inDa.getRawArray();
            double[] thresholds = new double[parameters.get(THRESHOLDS).size()];
            double[] coeffs = inDa.getPhysicalMappingCoefficients();
            for (int i = 0; i < thresholds.length; i++) 
                thresholds[i] = (parameters.get(THRESHOLDS).get(i) - coeffs[1]) / coeffs[0];
            CategoryDescription[] desc = new CategoryDescription[parameters.get(CATEGORIES).size()];
            for (int i = 0; i < desc.length; i++) {
                CategoryDescription d = parameters.get(CATEGORIES).get(i);
                desc[i] = new CategoryDescription(i, d.name, d.color);
            }
            long n = data.length();
            LargeArray cat = desc.length < 255 ? new UnsignedByteLargeArray(n) : new ShortLargeArray(n);
            for (long i = 0; i < n; i++) 
                cat.setInt(i, seg(data.getDouble(i), thresholds));
            String[] uData = new String[desc.length + 1];
            uData[0] = "category";
            for (int i = 0; i < desc.length; i++) 
                uData[i + 1] = desc[i].toString();
            outField.addComponent(DataArray.create(cat, 1, parameters.get(COMPONENT).getComponentName() + "_categories").
                                  userData(uData));
            fromGUI = false;
            if (outField == null) {
                setOutputValue("pointField", null);
                setOutputValue("regularField", null);
                setOutputValue("irregularField", null);
            }
            else if (outField instanceof PointField) {
                setOutputValue("pointField", new VNPointField((PointField)outField));
                setOutputValue("regularField", null);
                setOutputValue("irregularField", null);
            }
            else if (outField instanceof RegularField) {
                setOutputValue("pointField", null);
                setOutputValue("regularField", new VNRegularField((RegularField)outField));
                setOutputValue("irregularField", null);
            }
            else if (outField instanceof IrregularField) {
                setOutputValue("pointField", null);
                setOutputValue("regularField", null);
                setOutputValue("irregularField", new VNIrregularField((IrregularField)outField));
            }
            prepareOutputGeometry();
            show();
        }
    }
}
