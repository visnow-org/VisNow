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

import java.util.Vector;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.PointField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.gui.widgets.RunButton.RunState.*;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.utils.field.subset.maps.MapComponent;
import org.visnow.vn.lib.utils.field.subset.maps.MapComponents;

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
    protected RegularField inMap = null;
    protected FloatLargeArray inCoords = null;
    Vector<MapComponent> mapComponents = null;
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
    LargeArray in = null;
    private float   glMin = 0;
    private float   histStep = 1;
    private int     nBins = 100;
    private float[] minV, maxV;
    private float[] avg, stdDev;
    private float[] med, q1, q3;
    private long[]  hist;


    public AreaStatistics()
    {
        parameters.addParameterChangelistener((String name) -> {
            if (inField == null || inMap == null)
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
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);

        if (parameters.get(RUNNING_MESSAGE) == RUN_ONCE)
            parameters.set(RUNNING_MESSAGE, NO_RUN);

        String[] mapComponentNames = new String[mapComponents.size()];
        for (int i = 0; i < mapComponentNames.length; i++)
            mapComponentNames[i] = mapComponents.get(i).schema.getName();
        parameters.set(META_MAPS, mapComponents);

        int nNumericComponents = 0;
        for (DataArray da : inField.getComponents()) {
            if (!da.isNumeric()) continue;
            nNumericComponents += 1;
        }
        String[] newComponentNames = new String[nNumericComponents];
        int l = 0;
        for (DataArray da : inField.getComponents())
            if (da.isNumeric()) {
                newComponentNames[l] = da.getName();
                l += 1;
            }

        boolean[][] newStats = new boolean[newComponentNames.length][3];

//try to restore vector/scalar operations (based on component names)
        if (!resetParameters) {
            String[] componentNames = parameters.get(META_COMPONENT_NAMES);
            boolean[][] stats = parameters.get(STATISTICS);
            //if just only one component then use the same operations
            if (newComponentNames.length == 1 && componentNames.length == 1)
                newStats = stats;
            //otherwise restore by component name
            else {
                for (int i = 0; i < newComponentNames.length; i++) {
                    String componentName = newComponentNames[i];
                    for (int j = 0; j < componentNames.length; j++)
                        if (componentNames[j].equals(componentName))
                            System.arraycopy(stats[j], 0, newStats[i], 0, 3);
                }
            }
        }

        parameters.set(STATISTICS, newStats);
        parameters.set(META_COMPONENT_NAMES, newComponentNames);
        parameters.setParameterActive(true);
    }

    @Override
    public void onActive()
    {
        boolean newInput = false;
        if (!fromGUI) {
            if (getInputFirstValue("inField") == null || getInputFirstValue("map") == null)
                return;
            Field field = ((VNField) getInputFirstValue("inField")).getField();
            if (field == null)
                return;
            if (inField != field) {
                inField = field;
                trueDim = inField.getTrueNSpace();
                newInput = true;
            }
            RegularField map = ((VNRegularField) getInputFirstValue("map")).getField();
            if (map == null || trueDim > map.getTrueNSpace() || map.hasCoords())
                return;
            if (inMap != map) {
                inMap = map;
                mapComponents = MapComponents.findMapComponents(map);
                if (mapComponents == null || mapComponents.isEmpty())
                    return;
                newInput = true;
            }

            Parameters p;

            synchronized (parameters) {
                validateParamsAndSetSmart(newInput);
                p = parameters.getReadOnlyClone();
            }

            notifyGUIs(p, isFromVNA(), isFromVNA() || newInput);
        }
        if (runQueue > 0 || parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {
            runQueue = Math.max(runQueue - 1, 0); //can be run (-> decreased) in run dynamically mode on input attach or new inField data

            if (parameters.get(MAP) == null || inMap.getComponent(parameters.get(MAP).toString()) == null)
                return;

            Core currentCore = new Core(parameters, inField, inMap);
            outField = currentCore.computeOutField();

            setOutputValue("statisticsField", new VNPointField((PointField)outField));
            prepareOutputGeometry();
            show();
        }
    }
}
