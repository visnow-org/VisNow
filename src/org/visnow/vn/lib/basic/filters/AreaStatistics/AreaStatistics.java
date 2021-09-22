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

import java.util.Arrays;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.PointField;
import org.visnow.jscic.dataarrays.DataArrayType;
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

    private int area(float[] coords)
    {
        float[] p = new float[3], q = new float[3];
        for (int i = 0; i < 3; i++) {
            p[i] = coords[i] - orig[i];
            q[i] = 0;
        }
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                q[i] += invAffine[i][j] * p[j];
        long l = 0;
        for (int i = dims.length - 1; i >= 0; i--) {
            int k = (int)(q[i] + .5);
            if (k < 0 || k >= dims[i])
                return -1;
            l = l * dims[i] + k;
        }
        int m = mapData.getInt(l);
        if (m < 0)
            return -1;
        return areaDictionary[m];
    }

    private void thresholdLoc(int nBins, long[] hist, float coeff, float[] thrV)
    {
        for (int i = 0; i < nOutData; i++) {
            long cumul = 0;
            float medv = coeff * counts[i];
            thrV[i] = nBins;
            for (int j = 0; j < nBins; j++) {
                long lastc = cumul;
                cumul += hist[i * nBins + j];
                if (cumul > medv) {
                    thrV[i] = j - 1 + (medv - lastc) / (cumul - lastc);
                    break;
                }
            }
        }
    }

    private float thresholdLoc(int nBins, long[] hist, float coeff)
    {
        long cumul = 0;
        float medv = coeff * countG;
        float thrV = nBins;
        for (int j = 0; j < nBins; j++) {
            long lastc = cumul;
            cumul += hist[j];
            if (cumul > medv) {
                thrV = j - 1 + (medv - lastc) / (cumul - lastc);
                break;
            }
        }
        return thrV;
    }

    private int nBins = 100;
    private float[] minV;
    private float[] maxV;
    private float[] avg;
    private float[] stdDev;
    private float[] med;
    private float[] q1;
    private float[] q3;
    private long[] hist;

    private void initOutputArrays(DataArray component, boolean[] operations)
    {
        nBins = parameters.get(HISTOGRAM_BINS);
        counts = new long[nOutData];
        minV = new float[nOutData];
        maxV = new float[nOutData];
        avg =     operations[0] || component.getType() == DataArrayType.FIELD_DATA_LOGIC ?
                  new float[nOutData] : null;
        stdDev =  operations[0] ? new float[nOutData] : null;
        if (operations[1] || component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
            med = new float[nOutData];
            q1 =  new float[nOutData];
            q3 =  new float[nOutData];
        }
        else {
            med = null;
            q1 =  null;
            q3 =  null;
        }
        hist  =     operations[1] || operations[2] ? new long[nOutData * nBins] : null;
        Arrays.fill(counts, 0);
        Arrays.fill(minV,  Float.MAX_VALUE);
        Arrays.fill(maxV, -Float.MAX_VALUE);
        if (avg != null)
            Arrays.fill(avg, 0);
        if (stdDev != null)
            Arrays.fill(stdDev, 0);
        if (hist != null)
            Arrays.fill(hist, 0);
    }

    private void computeComponent(DataArray component, boolean[] operations)
    {
        initOutputArrays(component, operations);
        float glMin = (float)component.getMinValue();
        float glMax = (float)component.getMaxValue();
        float d =     (float)((nBins - 1) /
                              (component.getMaxValue() - component.getMinValue()));
        int vLen = component.getVectorLength();
        LargeArray in = vLen == 1 ? component.getRawArray() : component.getVectorNorms();
        float[] crd = new float[3];
        float minG = Float.MAX_VALUE, maxG = -Float.MAX_VALUE;
        float avgG = 0, stdDevG = 0;
        float q1G = 0, medG = 0, q3G;
        long[] histG  =   new long[nBins];
        for (long i = 0; i < component.getNElements(); i++) {
            LargeArrayUtils.arraycopy(inCoords, 3 * i, crd, 0, 3);
            int ar = area(crd);
            if (ar < 0)
                continue;
            counts[ar] += 1;
            float val = in.getFloat(i);
            if (val < minV[ar]) minV[ar] = val;
            if (val < minG) minG = val;
            if (val > maxV[ar]) maxV[ar] = val;
            if (val > maxG) maxG = val;
            if (avg != null)
                avg[ar] += val;
            avgG += val;
            if (stdDev != null)
                stdDev[ar] += val * val;
            stdDevG += val * val;
            int k = (int)((val - glMin) * d);
            if (k >= 0 && k < nBins) {
                histG[k] += 1;
                if (hist != null)
                    hist[ar * nBins + k] += 1;
            }
        }
        String name = component.getName();
        outField.addComponent(DataArray.create(minV, 1, name + "_min").
                                        userData(new String[] {"global: " + minG}));
        outField.addComponent(DataArray.create(maxV, 1, name + "_max").
                                        userData(new String[] {"global: " + maxG}));
        if (component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
            for (int i = 0; i < nOutData; i++) {
                med[i] =  avg[i] / counts[i];
                minV[i] = q1[i] = 0;
                maxV[i] = q3[i] = 1;
            }
            medG = avgG / countG;
            outField.addComponent(DataArray.create(q1,  1, name + "_q1").
                                        userData(new String[] {"global: 0"}));
            outField.addComponent(DataArray.create(med, 1, name + "_med").
                                        userData(new String[] {"global: " + medG}));
            outField.addComponent(DataArray.create(q3,  1, name + "_q3").
                                        userData(new String[] {"global: 1"}));
            return;
        }

        if (avg != null) {
            for (int i = 0; i < nOutData; i++) {
                avg[i] /= counts[i];
                stdDev[i] = (float)(Math.sqrt(stdDev[i] / counts[i] - avg[i] * avg[i]));
            }
            avgG /= countG;
            stdDevG = (float)(Math.sqrt(stdDevG / countG - avgG * avgG));
            outField.addComponent(DataArray.create(avg,    1, name + "_avg")).
                                        userData(new String[] {"global: " + avgG});
            outField.addComponent(DataArray.create(stdDev, 1, name + "_stdDev").
                                        userData(new String[] {"global: " + stdDevG}));
        }
        if (operations[2])
            outField.addComponent(DataArray.create(hist, nBins, name + "_histogram"));
        if (operations[1]) {
            thresholdLoc(nBins, hist, .25f, q1);
            thresholdLoc(nBins, hist, .5f, med);
            thresholdLoc(nBins, hist, .75f, q3);
            for (int i = 0; i < nOutData; i++) {
                q1[i] =  Math.max(glMin + q1[i] / d, minV[i]);
                med[i] = glMin + med[i] / d;
                q3[i] =  Math.min(glMin + q3[i] / d, maxV[i]);
            }
            q1G = thresholdLoc(nBins, histG, .25f);
            if (q1G < minG)
                q1G = minG;
            outField.addComponent(DataArray.create(q1,  1, name + "_q1").
                                        userData(new String[] {"global: " + q1G}));
            medG = thresholdLoc(nBins, histG, .5f);
            if (medG < minG)
                medG = minG;
            if (medG > maxG)
                medG = maxG;
            outField.addComponent(DataArray.create(med, 1, name + "_med").
                                        userData(new String[] {"global: " + medG}));
            q3G = thresholdLoc(nBins, histG, .75f);
            if (q3G > maxG)
                q3G = maxG;
            outField.addComponent(DataArray.create(q3,  1, name + "_q3").
                                        userData(new String[] {"global: " + q3G}));
        }
    }

    private boolean findMapComponent(RegularField inMap)
    {
        int tmpNOutData = 0;
        mainLoop:
        for (DataArray component : inMap.getComponents()) {
            if ((component.getType() == DataArrayType.FIELD_DATA_BYTE ||
                 component.getType() == DataArrayType.FIELD_DATA_SHORT) &&
                 component.getUserData() != null && component.getUserData().length > 1 &&
                 component.getUserData(0).toLowerCase().startsWith("map")){
                mapComponent = component;
                tmpNOutData = (int)mapComponent.getMaxValue() + 1;
                mapData = mapComponent.getRawArray();
                String[] mapUData = component.getUserData();
                String[] tmpMapLabels = new String[tmpNOutData];
                for (int i = 0; i < tmpNOutData; i++)
                    tmpMapLabels[i] = "";
                for (int i = 1; i < mapUData.length; i++) {
                    String[] valLabel = mapUData[i].split(": *");
                    if (valLabel.length >= 2)
                        try {
                            int l = Integer.parseInt(valLabel[0]);
                            if (l >= 0 && l < tmpNOutData)
                                tmpMapLabels[l] = valLabel[1].trim();
                        } catch (NumberFormatException e) {
                            continue mainLoop; // invalid map value format
                        }
                }
                nOutData = 0;
                for (int i = 0; i < tmpNOutData; i++)
                    if (!tmpMapLabels[i].isEmpty())
                        nOutData += 1;              // only areas with nonempty labels are accepted
                if (nOutData < 1)
                    continue;
                mapLabels = new String[nOutData];
                areaDictionary = new int[tmpNOutData];
                Arrays.fill(areaDictionary, -1);
                for (int i = 0, l = 0; i < tmpNOutData; i++)
                    if (!tmpMapLabels[i].isEmpty()){
                        areaDictionary[i] = l;
                        mapLabels[l] = tmpMapLabels[i];
                        l += 1;
                    }
                return true;
            }
        }
        return false;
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
                if (!findMapComponent(inMap)) {
                    inMap = null;
                    return;
                }
                newInput = true;
            }
            dims = inMap.getDims();
            invAffine = inMap.getInvAffine();
            orig = inMap.getAffine()[3];

            Parameters p;

            synchronized (parameters) {
                validateParamsAndSetSmart(newInput);
                p = parameters.getReadOnlyClone();
            }

            notifyGUIs(p, isFromVNA(), isFromVNA() || newInput);
        }
        if (runQueue > 0 || parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {
            runQueue = Math.max(runQueue - 1, 0); //can be run (-> decreased) in run dynamically mode on input attach or new inField data

            outField = new PointField(nOutData);

            countG = 0;
            counts = new long[nOutData];
            Arrays.fill(counts, 0);
            double[] crds = new double[3 * nOutData];

            inCoords = inField.hasCoords() ?
                       inField.getCurrentCoords() :
                       ((RegularField)inField).getCoordsFromAffine();

            float[] crd = new float[3];
            for (long i = 0; i < inField.getNNodes(); i++) {
                LargeArrayUtils.arraycopy(inCoords, 3 * i, crd, 0, 3);
                int ar = area(crd);
                if (ar < 0)
                    continue;
                countG += 1;
                counts[ar] += 1;
                for (int j = 0; j < crd.length; j++)
                    crds[3 * ar + j] += crd[j];
            }

            float[] outCoords = new float[3 * nOutData];
            for (int i = 0; i < nOutData; i++)
                for (int j = 0; j < 3; j++)
                    outCoords[3 * i + j] = (float)(crds[3 * i + j] / counts[i]);

            outField.setCoords(new FloatLargeArray(outCoords), 0);
            outField.addComponent(DataArray.create(mapLabels, 1, "labels"));
            outField.addComponent(DataArray.create(counts, 1, "counts").
                                        userData(new String[] {"global: " + countG}));
            for (int i = 0; i < parameters.get(META_COMPONENT_NAMES).length; i++) {
                String name =    parameters.get(META_COMPONENT_NAMES)[i];
                boolean[] operations = parameters.get(STATISTICS)[i];
                if (!(operations[0] || operations[1] || operations[2]))
                    continue;
                for (DataArray component : inField.getComponents())
                    if (component.getName().equals(name))
                        computeComponent(component, operations);
            }

            setOutputValue("statisticsField", new VNPointField((PointField)outField));
            prepareOutputGeometry();
            show();
        }
    }
}
