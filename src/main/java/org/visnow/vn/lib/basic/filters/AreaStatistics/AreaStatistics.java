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

package org.visnow.vn.lib.basic.filters.AreaStatistics;

import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.jscic.utils.CategoryTypeTest;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.gui.widgets.RunButton.RunState.*;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class AreaStatistics extends OutFieldVisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI = null;

    protected Field inField = null;
    protected RegularField map = null;
    protected FloatLargeArray inCoords = null;
    protected DataArray mapComponent = null;
    protected LargeArray mapData = null;
    protected String[] mapLabels = null;
    protected int[] areaDictionary;

    protected int trueDim;
    protected int[] dims;
    protected float[][] invAffine;
    protected float[] orig;

    protected int nOutData;
    protected long[] counts;
    protected long countG = 0;

    private int runQueue = 0;

    private boolean fromGUI = false;


    public AreaStatistics()
    {
        parameters.addParameterChangelistener((String name) -> {
            if (inField == null)
                return;
            fromGUI = true;
            if (name.equals(RUNNING_MESSAGE.getName()) && parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                runQueue++;
                startAction();
            } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                startIfNotInQueue();
        });
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParameters(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return AreaStatisticsShared.createDefaultParameters();
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI();
    }


    @Override
    public void onActive()
    {
        boolean newInput = false;
        boolean internalMap = false;
        if (!fromGUI) {
            if (getInputFirstValue("inField") == null)
                return;
            Field field = ((VNField) getInputFirstValue("inField")).getField();
            if (field == null)
                return;
            if (inField != field) {
                inField = field;
                if (inField instanceof PointField) {
                    trueDim = 0;
                    FloatLargeArray inCrds = inField.getCurrentCoords();
                    for (long i = 0; i < inField.getNNodes(); i++) {
                        for (int j = 0; j < 3; j++) {
                            if (inCrds.getFloat(3 * i + j) != 0 && trueDim < j)
                                trueDim = j;
                            if (trueDim  == 3)
                                break;
                        }
                    }
                }
                else
                    trueDim = inField.getTrueNSpace();
                internalMap = CategoryTypeTest.hasMapData(inField);
                newInput = true;
            }
            if (getInputFirstValue("map") != null) {
                RegularField inMap = ((VNRegularField) getInputFirstValue("map")).getField();
                if (inMap != null && trueDim <= inMap.getTrueNSpace() && !inMap.hasCoords() &&
                    CategoryTypeTest.hasMapData(inMap) && inMap != map) {
                    map = inMap;
                    newInput = true;
                }
                else
                    map = null;
            }
            if (!internalMap && map == null)
                return;
            
            if (!internalMap && !CategoryTypeTest.hasMapData(map))
                return;

            parameters.setParameterActive(false);

            if (parameters.get(RUNNING_MESSAGE) == RUN_ONCE)
                parameters.set(RUNNING_MESSAGE, NO_RUN);

            parameters.get(INTERNAL_MAP).setContainerSchema(inField.getSchema());
            if (map != null)
                parameters.get(MAP).setContainerSchema(map.getSchema());

            int nNumericComponents = 0;
            for (DataArray da : inField.getComponents()) 
                if (da.isNumeric() && !CategoryTypeTest.isMapData(da))
                   nNumericComponents += 1;
            String[] newComponentNames = new String[nNumericComponents];
            boolean[][] newStats = new boolean[newComponentNames.length][];
            int l = 0;
            for (DataArray da : inField.getComponents()) {
                if (!da.isNumeric() || da.getType() == DataArrayType.FIELD_DATA_COMPLEX || 
                    CategoryTypeTest.isMapData(da) || !da.isCategoryArray() && da.getVectorLength() > 1)
                    continue;
                newComponentNames[l] = da.getName();
                if (da.isCategoryArray())
                    newStats[l] = new boolean[] {false, false, true};
                else
                    newStats[l] = new boolean[] {true, false, false};
                l += 1;
            }
            DataArraySchema[] components = new DataArraySchema[newComponentNames.length];
            for (int i = 0; i < newComponentNames.length; i++) 
                components[i] = inField.getComponent(newComponentNames[i]).getSchema();
            parameters.set(META_COMPONENTS, components);
            float[][] histogramsThrs = new float[newComponentNames.length][11];
            for (int i = 0; i < components.length; i++) {
                DataArraySchema component = components[i];
                float min = (float)component.getMinValue();
                float d = (float)(component.getMaxValue() - min) / 10;
                for (int j = 0; j <= 10; j++) 
                    histogramsThrs[i][j] = min + j * d;
            }
            parameters.set(HISTOGRAM_THRS, histogramsThrs);
            parameters.set(STATISTICS, newStats);
            parameters.setParameterActive(true);
            computeUI.updateGUI();

        }
        if (runQueue > 0 || parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {
            runQueue = Math.max(runQueue - 1, 0); //can be run (-> decreased) in run dynamically mode on input attach or new inField data
            if (parameters.get(MAP).getComponentName() == null && 
                parameters.get(INTERNAL_MAP).getComponentName() == null)
                return;
            if (parameters.get(MAP).getComponentName() == null)
                parameters.set(USE_INTERNAL_MAP, true);
            outField = Core.computeOutField(parameters, inField, map, null);
            setOutputValue("statisticsField", new VNPointField((PointField)outField));
            prepareOutputGeometry();
            show();
        }
    }
}
