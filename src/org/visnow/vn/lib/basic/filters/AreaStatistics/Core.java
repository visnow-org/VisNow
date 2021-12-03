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
import java.util.Vector;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;
import org.visnow.vn.lib.utils.field.subset.maps.MapComponent;

/**
 *
 * @author know
 */
public class Core
{
    protected Parameters parameters;

    protected Field inField;
    protected RegularField inMap;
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

    protected Field outField;

    protected int nOutData;
    protected long[] counts;
    protected long countG = 0;

    LargeArray      in = null;
    private float   glMin = 0, glMax = 0;
    private float   histStep = 1;
    private int     nBins = 100;

    public Core(Parameters parameters, Field inField, RegularField inMap)
    {
        this.parameters = parameters;
        this.inField = inField;
        this.inMap = inMap;

        mapComponent = inMap.getComponent(parameters.get(MAP).toString());
        mapData = mapComponent.getRawArray();
        mapLabels = new String[nOutData];
        int[] tmpDictionary = parameters.get(MAP).subsetVals;
        mapLabels = parameters.get(MAP).subsetNames;
        int tmpNOutData = (int)mapComponent.getMaxValue() + 1;
        areaDictionary = new int[tmpNOutData];
        Arrays.fill(areaDictionary, -1);
        for (int i = 0; i < tmpDictionary.length; i++)
            areaDictionary[tmpDictionary[i]] = i;

        nOutData = mapLabels.length;
        dims = inMap.getDims();
        invAffine = inMap.getInvAffine();
        orig = inMap.getAffine()[3];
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

    private float thresholdLoc(int outNode, long[] hist, float thr)
    {
        long cumul = 0;
        float thrV = nBins;
        for (int iBin = 0; iBin < nBins; iBin++) {
            if (cumul + hist[iBin]> thr) {
                if (parameters.get(EXACT_MEDIAN)) {
                    int j = 0;
                    float[] locVals = new float[(int)hist[iBin]];
                    float[] crd = new float[3];
                    for (long i = 0; i < inField.getNNodes(); i++) {
                        LargeArrayUtils.arraycopy(inCoords, 3 * i, crd, 0, 3);
                        int ar = area(crd);
                        if (ar != outNode && outNode >= 0)
                            continue;
                        float val = in.getFloat(i);
                        int k = (int)((val - glMin) * histStep);
                        if (k == iBin) {
                            try {
                            locVals[j] = val;
                            } catch (Exception e) {
                                System.out.printf("%3d %4d %6d %6d%n", outNode, iBin, hist[iBin], j);
                                break;
                            }
                            j += 1;
                        }
                    }
                    Arrays.sort(locVals);
                    thrV = locVals[(int)(thr - cumul)];
                }
                else
                    thrV = iBin + (thr - cumul) / hist[iBin];
                break;
            }
            cumul += hist[iBin];
        }
        return thrV;
    }

//    private void initOutputArrays(DataArray component, boolean[] operations)
//    {
//        nBins = parameters.get(HISTOGRAM_BINS);
//        counts = new long[nOutData];
//        minV = new float[nOutData];
//        maxV = new float[nOutData];
//        avg =     operations[0] || component.getType() == DataArrayType.FIELD_DATA_LOGIC ?
//                  new float[nOutData] : null;
//        stdDev =  operations[0] ? new float[nOutData] : null;
//        if (operations[1] || component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
//            med = new float[nOutData];
//            q1 =  new float[nOutData];
//            q3 =  new float[nOutData];
//        }
//        else {
//            med = null;
//            q1 =  null;
//            q3 =  null;
//        }
//        hist  =     operations[1] || operations[2] ? new long[nOutData * nBins] : null;
//        Arrays.fill(counts, 0);
//        Arrays.fill(minV,  Float.MAX_VALUE);
//        Arrays.fill(maxV, -Float.MAX_VALUE);
//        if (avg != null)
//            Arrays.fill(avg, 0);
//        if (stdDev != null)
//            Arrays.fill(stdDev, 0);
//        if (hist != null)
//            Arrays.fill(hist, 0);
//    }


    private static final int COUNT = 0;
    private static final int MIN =   1;
    private static final int MAX =   2;
    private static final int AVG =   3;
    private static final int STD =   4;
    private static final int MED =   5;
    private static final int Q1 =    6;
    private static final int Q3 =    7;
    private static final int HIST =  8;

    private TimeData[] initOutputTimeData(DataArray component, boolean[] operations)
    {
        TimeData[] outTimeData = new TimeData[9];
        nBins = parameters.get(HISTOGRAM_BINS);
        outTimeData[COUNT] = new TimeData(DataArrayType.FIELD_DATA_LONG);
        outTimeData[MIN] =   new TimeData(DataArrayType.FIELD_DATA_FLOAT);
        outTimeData[MAX] =   new TimeData(DataArrayType.FIELD_DATA_FLOAT);
        outTimeData[AVG] =   operations[0] || component.getType() == DataArrayType.FIELD_DATA_LOGIC ?
                             new TimeData(DataArrayType.FIELD_DATA_FLOAT) : null;
        outTimeData[STD] =   operations[0] ?
                             new TimeData(DataArrayType.FIELD_DATA_FLOAT) : null;
        if (operations[1] || component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
            outTimeData[MED] = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
            outTimeData[Q1] =  new TimeData(DataArrayType.FIELD_DATA_FLOAT);
            outTimeData[Q3] =  new TimeData(DataArrayType.FIELD_DATA_FLOAT);
        }
        else {
            outTimeData[MED] = null;
            outTimeData[Q1] =  null;
            outTimeData[Q3] =  null;
        }
        outTimeData[HIST]  = operations[1] || operations[2] ?
                             new TimeData(DataArrayType.FIELD_DATA_LONG) : null;
        return outTimeData;
    }

    private float minG = Float.MAX_VALUE, maxG = -Float.MAX_VALUE;
    private float avgG = 0, stdDevG = 0;
    private float q1G, medG, q3G;

    private void computeTimestep(DataArray component, float t, boolean[] operations, TimeData[] outTimeData)
    {
        int vLen = component.getVectorLength();
        LargeArray in = vLen == 1 ? component.getRawArray() : component.getVectorNorms();

        float[] crd = new float[3];
        long[] histG  =   new long[nBins];
        float[] minV   = new float[nOutData], maxV = new float[nOutData];
        float[] avg    = new float[nOutData], stdDev = new float[nOutData];
        float[] med    = new float[nOutData], q1 = new float[nOutData], q3 = new float[nOutData];
        long[]  counts = new long[nOutData];
        long[]  hist   = new long[nOutData * nBins];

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
            int k = (int)((val - glMin) * histStep);
            if (k >= 0 && (!operations[3] || k > 0) && k < nBins) {
                histG[k] += 1;
                if (hist != null)
                    hist[ar * nBins + k] += 1;
            }
        }
        if (component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
            for (int i = 0; i < nOutData; i++) {
                med[i] =  avg[i] / counts[i];
                minV[i] = q1[i] = 0;
                maxV[i] = q3[i] = 1;
            }
            medG = avgG / countG;
        }
        if (avg != null) {
            for (int i = 0; i < nOutData; i++) {
                avg[i] /= counts[i];
                stdDev[i] = (float)(Math.sqrt(stdDev[i] / counts[i] - avg[i] * avg[i]));
            }
            avgG /= countG;
            stdDevG = (float)(Math.sqrt(stdDevG / countG - avgG * avgG));
        }
        if (operations[1]) {
            long[] lhist = new long[nBins + 1];
            for (int i = 0; i < nOutData; i++) {
                System.arraycopy(hist, i * nBins, lhist, 0, nBins);
                lhist[nBins] = countG;               //buffer position
                q1[i] =  thresholdLoc(i, lhist, (float)(.25 * counts[i]));
                med[i] = thresholdLoc(i, lhist, (float)(.5 * counts[i]));
                q3[i] =  thresholdLoc(i, lhist, (float)(.75 * counts[i]));
                if (!parameters.get(EXACT_MEDIAN)) { // convert approximate median position to value
                    q1[i] =  Math.max(glMin + q1[i]  / histStep, minV[i]);
                    med[i] =          glMin + med[i] / histStep;
                    q3[i] =  Math.min(glMin + q3[i]  / histStep, maxV[i]);
                }
            }
            q1G =  thresholdLoc(-1, histG, .25f * countG);
            medG = thresholdLoc(-1, histG, .5f * countG);
            q3G =  thresholdLoc(-1, histG, .75f * countG);
            if (!parameters.get(EXACT_MEDIAN)) {  // convert approximate median position to value
                q1G =  Math.max(glMin + q1G  / histStep, glMin);
                medG =          glMin + medG / histStep;
                q3G =  Math.min(glMin + q3G  / histStep, glMax);
            }
        }
        outTimeData[COUNT].setValue(new LongLargeArray(counts), t);
        outTimeData[MIN].setValue(new FloatLargeArray(minV), t);
        outTimeData[MAX].setValue(new FloatLargeArray(maxV), t);
        if (operations[0] || component.getType() == DataArrayType.FIELD_DATA_LOGIC)
            outTimeData[AVG].setValue(new FloatLargeArray(avg), t);
        if (operations[0])
            outTimeData[STD].setValue(new FloatLargeArray(stdDev), t);
        if (operations[1] || component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
            outTimeData[MED].setValue(new FloatLargeArray(med), t);
            outTimeData[Q1].setValue(new FloatLargeArray(q1), t);
            outTimeData[Q3].setValue(new FloatLargeArray(q3), t);
        }
        if (operations[1] || operations[2])
            outTimeData[HIST].setValue(new LongLargeArray(hist), t);
    }

    private void computeTimeComponent(DataArray component, boolean[] operations)
    {
        TimeData in = component.getTimeData();
        TimeData[] outTimeData = initOutputTimeData(component, operations);
        if (parameters.get(COMPUTE_FULLY))
            for (int i = 0; i < in.getNSteps(); i++)
                computeTimestep(component, in.getTime(i), operations, outTimeData);
        else
            computeTimestep(component, inField.getCurrentTime(), operations, outTimeData);
        String name = component.getName();
        outField.addComponent(DataArray.create(outTimeData[MIN], 1, name + "_min").
                                        userData(new String[] {"global: " + minG}));
        outField.addComponent(DataArray.create(outTimeData[MAX], 1, name + "_max").
                                        userData(new String[] {"global: " + maxG}));
        if (outTimeData[Q1] != null)
            outField.addComponent(DataArray.create(outTimeData[Q1],  1, name + "_q1").
                                        userData(new String[] {"global: 0"}));
        if (outTimeData[MED] != null)
            outField.addComponent(DataArray.create(outTimeData[MED], 1, name + "_med").
                                        userData(new String[] {"global: " + medG}));
        if (outTimeData[Q3] != null)
            outField.addComponent(DataArray.create(outTimeData[Q3],  1, name + "_q3").
                                        userData(new String[] {"global: 1"}));
        if (outTimeData[AVG] != null)
            outField.addComponent(DataArray.create(outTimeData[AVG],    1, name + "_avg")).
                                        userData(new String[] {"global: " + avgG});
        if (outTimeData[STD] != null)
            outField.addComponent(DataArray.create(outTimeData[STD], 1, name + "_stdDev").
                                        userData(new String[] {"global: " + stdDevG}));
        if (outTimeData[HIST] != null)
            outField.addComponent(DataArray.create(outTimeData[HIST], nBins, name + "_histogram").
                                        userData(new String[] {"min: " + component.getPhysMinValue(),
                                                               "max: " + component.getPhysMaxValue()}));
    }
//
//    private void computeComponent(DataArray component, boolean[] operations)
//    {
//        initOutputArrays(component, operations);
//        glMin = (float)component.getMinValue();
//        glMax = (float)component.getMaxValue();
//        histStep = (float)(nBins / (component.getMaxValue() - component.getMinValue()));
//
//        int vLen = component.getVectorLength();
//        in = vLen == 1 ? component.getRawArray() : component.getVectorNorms();
//        float[] crd = new float[3];
//        float minG = Float.MAX_VALUE, maxG = -Float.MAX_VALUE;
//        float avgG = 0, stdDevG = 0;
//        float q1G, medG, q3G;
//        long[] histG  =   new long[nBins];
//        for (long i = 0; i < component.getNElements(); i++) {
//            LargeArrayUtils.arraycopy(inCoords, 3 * i, crd, 0, 3);
//            int ar = area(crd);
//            if (ar < 0)
//                continue;
//            counts[ar] += 1;
//            float val = in.getFloat(i);
//            if (val < minV[ar]) minV[ar] = val;
//            if (val < minG) minG = val;
//            if (val > maxV[ar]) maxV[ar] = val;
//            if (val > maxG) maxG = val;
//            if (avg != null)
//                avg[ar] += val;
//            avgG += val;
//            if (stdDev != null)
//                stdDev[ar] += val * val;
//            stdDevG += val * val;
//            int k = (int)((val - glMin) * histStep);
//            if (k >= 0 && k < nBins) {
//                histG[k] += 1;
//                if (hist != null)
//                    hist[ar * nBins + k] += 1;
//            }
//        }
//        String name = component.getName();
//        outField.addComponent(DataArray.create(minV, 1, name + "_min").
//                                        userData(new String[] {"global: " + minG}));
//        outField.addComponent(DataArray.create(maxV, 1, name + "_max").
//                                        userData(new String[] {"global: " + maxG}));
//        if (component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
//            for (int i = 0; i < nOutData; i++) {
//                med[i] =  avg[i] / counts[i];
//                minV[i] = q1[i] = 0;
//                maxV[i] = q3[i] = 1;
//            }
//            medG = avgG / countG;
//            outField.addComponent(DataArray.create(q1,  1, name + "_q1").
//                                        userData(new String[] {"global: 0"}));
//            outField.addComponent(DataArray.create(med, 1, name + "_med").
//                                        userData(new String[] {"global: " + medG}));
//            outField.addComponent(DataArray.create(q3,  1, name + "_q3").
//                                        userData(new String[] {"global: 1"}));
//            return;
//        }
//
//        if (avg != null) {
//            for (int i = 0; i < nOutData; i++) {
//                avg[i] /= counts[i];
//                stdDev[i] = (float)(Math.sqrt(stdDev[i] / counts[i] - avg[i] * avg[i]));
//            }
//            avgG /= countG;
//            stdDevG = (float)(Math.sqrt(stdDevG / countG - avgG * avgG));
//            outField.addComponent(DataArray.create(avg,    1, name + "_avg")).
//                                        userData(new String[] {"global: " + avgG});
//            outField.addComponent(DataArray.create(stdDev, 1, name + "_stdDev").
//                                        userData(new String[] {"global: " + stdDevG}));
//        }
//        if (operations[2])
//            outField.addComponent(DataArray.create(hist, nBins, name + "_histogram").
//                                        userData(new String[] {"min: " + component.getPhysMinValue(),
//                                                               "max: " + component.getPhysMaxValue()}));
//
//        if (operations[1]) {
//            long[] lhist = new long[nBins + 1];
//            for (int i = 0; i < nOutData; i++) {
//                System.arraycopy(hist, i * nBins, lhist, 0, nBins);
//                lhist[nBins] = countG;               //buffer position
//                q1[i] =  thresholdLoc(i, lhist, (float)(.25 * counts[i]));
//                med[i] = thresholdLoc(i, lhist, (float)(.5 * counts[i]));
//                q3[i] =  thresholdLoc(i, lhist, (float)(.75 * counts[i]));
//                if (!parameters.get(EXACT_MEDIAN)) { // convert approximate median position to value
//                    q1[i] =  Math.max(glMin + q1[i]  / histStep, minV[i]);
//                    med[i] =          glMin + med[i] / histStep;
//                    q3[i] =  Math.min(glMin + q3[i]  / histStep, maxV[i]);
//                }
//            }
//            q1G =  thresholdLoc(-1, histG, .25f * countG);
//            medG = thresholdLoc(-1, histG, .5f * countG);
//            q3G =  thresholdLoc(-1, histG, .75f * countG);
//            if (!parameters.get(EXACT_MEDIAN)) {  // convert approximate median position to value
//                q1G =  Math.max(glMin + q1G  / histStep, glMin);
//                medG =          glMin + medG / histStep;
//                q3G =  Math.min(glMin + q3G  / histStep, glMax);
//            }
//            outField.addComponent(DataArray.create(q1,  1, name + "_q1").
//                                        userData(new String[] {"global: " + q1G}));
//            outField.addComponent(DataArray.create(med, 1, name + "_med").
//                                        userData(new String[] {"global: " + medG}));
//            outField.addComponent(DataArray.create(q3,  1, name + "_q3").
//                                        userData(new String[] {"global: " + q3G}));
//        }
//    }

    protected void prepareOutfield()
    {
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

    }

    public Field computeOutField()
    {
        prepareOutfield();

        for (int i = 0; i < parameters.get(META_COMPONENT_NAMES).length; i++) {
            String name =   parameters.get(META_COMPONENT_NAMES)[i];
            boolean[] operations = parameters.get(STATISTICS)[i];
            if (!(operations[0] || operations[1] || operations[2]))
                continue;
            for (DataArray component : inField.getComponents())
                if (component.getName().equals(name))
                    computeTimeComponent(component, operations);
        }
        return outField;
    }
}
