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

package org.visnow.vn.lib.basic.mappers.AreaBoundaries;

import java.util.Arrays;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.lib.basic.mappers.Isolines.IsolinesParams;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.field.MergeIrregularField;
import org.visnow.vn.lib.utils.isolines.RegularFieldIsolines;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University, Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public class AreaBoundaries extends OutFieldVisualizationModule
{


    /**
     *
     * inField - a 2D field with a map component
     */
    /**
     * outField - isolines representing the boundaries of selected areas
     *
     */
    protected RegularField inField;
    protected ComponentFeature params;
    protected DataArray mapArray;
    protected GUI computeUI = null;

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;


    public AreaBoundaries()
    {
        outObj.setName("area boundaries");
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
        });
        ui.addComputeGUI(computeUI);
        setPanel(ui);
    }


    public void update()
    {
        LargeArray map = mapArray.getRawArray();
        RegularField tmpInField = inField.cloneShallow();
        tmpInField.removeComponents();
        FloatLargeArray workArray = new FloatLargeArray(inField.getNNodes());
        DataArray tmpIn = DataArray.create(workArray, 1, "tmp");
        tmpInField.addComponent(tmpIn);
        IsolinesParams isoParams = new IsolinesParams();
        outIrregularField = null;
        CategoryDescription[] categories = mapArray.getItems();
        for (CategoryDescription category : categories) {
            int val = category.value;
            for (long i = 0; i < inField.getNNodes(); i++)
                workArray.setInt(i, val == map.getInt(i) ? 255 : 0);
            IrregularField tmpField = RegularFieldIsolines.create(tmpInField, isoParams);
            tmpField.removeComponents();
            short[] cats = new short[(int)tmpField.getNNodes()];
            Arrays.fill(cats, (short)category.value);
            tmpField.addComponent(DataArray.create(cats, 1, mapArray.getName()));
            outIrregularField = MergeIrregularField.merge(outIrregularField, tmpField, 0, false);
        }
        outField = outIrregularField;
        setOutputValue("isolineField" , new VNIrregularField(outIrregularField));
        prepareOutputGeometry();
        show();
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null) {
            VNRegularField input = ((VNRegularField) getInputFirstValue("inField"));
            if (input.getField() == null)
                return;
            if (inField == null || inField != input.getField()) {
                inField = input.getField();
                mapArray = null;
                for (DataArray component : inField.getComponents()) {
                    if (!component.isCategoryArray())
                        continue;
                    if (component.getUserData("map") != null ||
                        component.getUserData() != null &&
                        component.getUserData().length > 0 &&
                        component.getUserData()[0].equalsIgnoreCase("map")
                        ){
                        mapArray = component;
                        break;
                    }
                }
                if (mapArray == null)
                    return;
            }
        }
        if (inField != null)
            update();
    }
}
