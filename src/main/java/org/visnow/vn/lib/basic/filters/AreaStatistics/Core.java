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
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.jscic.utils.LargeArrayMath;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.engine.core.ProgressAgent;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author know
 */
public class Core
{
    private static final int COUNT = 0;
    private static final int MIN =   1;
    private static final int MAX =   2;
    private static final int AVG =   3;
    private static final int STD =   4;
    private static final int MED =   5;
    private static final int Q1 =    6;
    private static final int Q3 =    7;
    private static final int HIST =  8;

    private final Parameters parameters;
    private final boolean internalMap;
    private final Field inField;
    private final FloatLargeArray inCoords;

    private DataArray mapComponent = null;
    private LargeArray mapData;
    private String[] mapLabels = null;
    private int[] mapDictionary;


    private Field outField;

    private final int   nTmpOutData;
    private final int   nOutData;
    private final float glMin = 0, glMax = 0;
    private final float histStep = 1;

    private long[] counts;
    private long countG = 0;

    private LargeArray      in = null;

    private ProgressAgent progressAgent;

    public Core(Parameters parameters, Field inField, RegularField inMap, ProgressAgent progressAgent)
    {
        this.parameters = parameters;
        this.progressAgent = progressAgent;
        internalMap = parameters.get(INTERNAL_MAP);

        this.inField =    inField;
        if (inField.hasCoords())
            inCoords = inField.getCurrentCoords();
        else
            inCoords = ((RegularField)inField).getCoordsFromAffine();

        if (internalMap) {
            mapComponent = inField.getComponent(parameters.get(MAP));
            mapData = mapComponent.getRawArray();
            mapDictionary = mapComponent.getValIndex();
            mapLabels = new String[mapComponent.getNCategories()];
            CategoryDescription[] categories = mapComponent.getItems();
            for (int i = 0; i < categories.length; i++)
                mapLabels[i] = categories[i].name;
        }
        else
            createMap(inCoords, parameters, inMap);
        nTmpOutData = mapComponent.getValIndex().length;
        nOutData = mapLabels.length;
    }

    private void createMap(FloatLargeArray inCoords, Parameters parameters, RegularField inMap)
    {
        DataArray tmpMapComponent = inMap.getComponent(parameters.get(MAP));

        CategoryDescription[] categories = tmpMapComponent.getItems();
        mapLabels = new String[tmpMapComponent.getNCategories()];
        for (int i = 0; i < categories.length; i++)
            mapLabels[i] = categories[i].name;

        LargeArray tmpMapData = tmpMapComponent.getRawArray();
        mapDictionary = tmpMapComponent.getValIndex();
        int[] dims =          inMap.getDims();
        float[] orig =        inMap.getAffine()[3];
        float[][] invAffine = inMap.getInvAffine();
        long nNodes = inField.getNNodes();
        mapData = LargeArrayUtils.create(tmpMapData.getType(), nNodes);
        for (long node = 0; node < nNodes; node++) {
            float[] p = new float[3], q = new float[3];
            for (int i = 0; i < 3; i++) {
                p[i] = inCoords.getFloat(3 * node + i) - orig[i];
                q[i] = 0;
            }
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    q[i] += invAffine[i][j] * p[j];
            long l = 0;
            for (int i = dims.length - 1; i >= 0; i--) {
                int k = (int)(q[i] + .5);
                if (k < 0 || k >= dims[i]) {
                    l = -1;
                    break;
                }
                l = l * dims[i] + k;
            }
            if (l < 0)
                mapData.setInt(node, -1);
            else
                mapData.setInt(node, tmpMapData.getInt(l));
        }
        mapComponent = DataArray.create(mapData, 1, "map").
                                 userData(tmpMapComponent.getUserData());
    }

    private float thresholdLoc(int outNode, long[] hist, float thr, int nBins)
    {
        long cumul = 0;
        float thrV = nBins;
        for (int iBin = 0; iBin < nBins; iBin++) {
            if (cumul + hist[iBin]> thr) {
                if (parameters.get(EXACT_MEDIAN)) {
                    int j = 0;
                    float[] locVals = new float[(int)hist[iBin]];
                    for (long node = 0; node < inField.getNNodes(); node++) {
                        int ar = mapData.getInt(node);
                        if (ar != outNode && outNode >= 0)
                            continue;
                        float val = in.getFloat(node);
                        int k = (int)((val - glMin) * histStep);
                        if (k == iBin) {
                            try {
                            locVals[j] = val;
                            } catch (Exception e) {
                                continue;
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


    private TimeData[] initOutputTimeData(DataArray component, boolean[] operations)
    {
        TimeData[] outTimeData = new TimeData[9];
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

    class ComputeCategoryTimestep implements Runnable
    {
        private final int from;
        private final int to;
        private final DataArray component;
        private final int nBins;
        private final TimeData inTD;
        private final long[][] outTimeData;
        private final long n;
        private final int vLen;

        public ComputeCategoryTimestep(int nThreads, int iThread, DataArray component, long[][] outHistograms)
        {
            this.component = component;
            nBins = component.getNCategories();
            this.outTimeData = outHistograms;
            int nFrames = component.getNFrames();
            from = (nFrames * iThread) / nThreads;
            to = (nFrames * (iThread + 1)) / nThreads;
            n =   component.getNElements();
            vLen = component.getVectorLength();
            inTD = component.getTimeData();
        }

        @Override
        public void run()
        {
            for (int timestep = from; timestep < to; timestep++) {
                progressAgent.setProgress(((double)timestep - from) / (to - from));
                float t =  component.getTime(timestep);
                LargeArray in = vLen == 1 ?
                                inTD.getValue(t) :
                                LargeArrayMath.vectorNorms(inTD.getValue(t), vLen);

                long[]  tmpHistG  =   new long[nBins];

                long[]  tmpCounts = new long[nTmpOutData];
                long[]  tmpHist   = new long[nTmpOutData * nBins];

                for (long node = 0; node < n; node++) {
                    int ar = mapData.getInt(node);
                    if (ar < 0)
                        continue;
                    tmpCounts[ar] += 1;
                    int val = in.getInt(node);
                    if (val >= 0 && val < nBins) {
                        tmpHistG[val] += 1;
                        tmpHist[ar * nBins + val] += 1;
                    }
                }

                long[] hist   = new long[nOutData * nBins];
                for (int i = 0; i < nTmpOutData; i++)
                    if (mapDictionary[i] >= 0)
                        for (int j = 0; j < nBins; j++)
                            hist[nBins * mapDictionary[i] + j] = tmpHist[nBins * i + j];
                outTimeData[timestep] = hist;
            }
        }
    }

    class ComputeTimestep implements Runnable
    {
        private final int from;
        private final int to;
        private final DataArray component;
        private final boolean isCategory;
        private final int nBins;
        private final boolean[] operations;
        private final TimeData[] outTimeData;

        public ComputeTimestep(int nThreads, int iThread, DataArray component, boolean operations[], TimeData outTimeData[])
        {
            isCategory = component.isCategoryArray();
            nBins = isCategory ?
                    component.getNCategories() :
                    parameters.get(HISTOGRAM_BINS);
            this.component = component;
            this.operations = operations;
            this.outTimeData = outTimeData;
            int nFrames = component.getNFrames();
            from = (nFrames * iThread) / nThreads;
            to = (nFrames * (iThread + 1)) / nThreads;
        }

        @Override
        public void run()
        {
            for (int timestep = from; timestep < to; timestep++) {
                progressAgent.setProgress(((double)timestep - from) / (to - from));
                long n =   component.getNElements();
                int vLen = component.getVectorLength();
                float t =  component.getTime(timestep);
                LargeArray tmp = component.getTimeData().getValue(t);
                LargeArray in = vLen == 1 ? tmp : LargeArrayMath.vectorNorms(tmp, vLen);

                long[]  tmpHistG  =   new long[nBins];

                float[] tmpMinV   = new float[nTmpOutData],
                        tmpMaxV   = new float[nTmpOutData];

                float[] tmpAvg    = new float[nTmpOutData],
                        tmpStdDev = new float[nTmpOutData];

                float[] tmpMed    = new float[nTmpOutData],
                        tmpQ1     = new float[nTmpOutData],
                        tmpQ3     = new float[nTmpOutData];

                long[]  tmpCounts = new long[nTmpOutData];
                long[]  tmpHist   = new long[nTmpOutData * nBins];

                for (long node = 0; node < n; node++) {
                    int ar = mapData.getInt(node);
                    if (ar < 0)
                        continue;
                    tmpCounts[ar] += 1;
                    float val = in.getFloat(node);
                    if (val < tmpMinV[ar]) tmpMinV[ar] = val;
                    if (val < minG) minG = val;
                    if (val > tmpMaxV[ar]) tmpMaxV[ar] = val;
                    if (val > maxG) maxG = val;
                    if (tmpAvg != null)
                        tmpAvg[ar] += val;
                    avgG += val;
                    if (tmpStdDev != null)
                        tmpStdDev[ar] += val * val;
                    stdDevG += val * val;
                    int k = (int)((val - glMin) * histStep);
                    if (k >= 0 && (!operations[3] || k > 0) && k < nBins) {
                        tmpHistG[k] += 1;
                        if (tmpHist != null)
                            tmpHist[ar * nBins + k] += 1;
                    }
                }
                if (component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
                    for (int i = 0; i < nOutData; i++) {
                        tmpMed[i] =  tmpAvg[i] / tmpCounts[i];
                        tmpMinV[i] = tmpQ1[i] = 0;
                        tmpMaxV[i] = tmpQ3[i] = 1;
                    }
                    medG = avgG / countG;
                }
                if (tmpAvg != null) {
                    for (int i = 0; i < nOutData; i++) {
                        tmpAvg[i] /= tmpCounts[i];
                        tmpStdDev[i] = (float)(Math.sqrt(tmpStdDev[i] / tmpCounts[i] - tmpAvg[i] * tmpAvg[i]));
                    }
                    avgG /= countG;
                    stdDevG = (float)(Math.sqrt(stdDevG / countG - avgG * avgG));
                }
                if (operations[1]) {
                    long[] lhist = new long[nBins + 1];
                    for (int i = 0; i < nOutData; i++) {
                        System.arraycopy(tmpHist, i * nBins, lhist, 0, nBins);
                        lhist[nBins] = countG;               //buffer position
                        tmpQ1[i] =  thresholdLoc(i, lhist, (float)(.25 * tmpCounts[i]), nBins);
                        tmpMed[i] = thresholdLoc(i, lhist, (float)(.5 * tmpCounts[i]),  nBins);
                        tmpQ3[i] =  thresholdLoc(i, lhist, (float)(.75 * tmpCounts[i]), nBins);
                        if (!parameters.get(EXACT_MEDIAN)) { // convert approximate median position to value
                            tmpQ1[i] =  Math.max(glMin + tmpQ1[i]  / histStep, tmpMinV[i]);
                            tmpMed[i] =          glMin + tmpMed[i] / histStep;
                            tmpQ3[i] =  Math.min(glMin + tmpQ3[i]  / histStep, tmpMaxV[i]);
                        }
                    }
                    q1G =  thresholdLoc(-1, tmpHistG, .25f * countG, nBins);
                    medG = thresholdLoc(-1, tmpHistG, .5f * countG, nBins);
                    q3G =  thresholdLoc(-1, tmpHistG, .75f * countG, nBins);
                    if (!parameters.get(EXACT_MEDIAN)) {  // convert approximate median position to value
                        q1G =  Math.max(glMin + q1G  / histStep, glMin);
                        medG =          glMin + medG / histStep;
                        q3G =  Math.min(glMin + q3G  / histStep, glMax);
                    }
                }

                long[] counts = new long[nOutData];
                for (int i = 0; i < tmpCounts.length; i++)
                    if (mapDictionary[i] >= 0)
                        counts[mapDictionary[i]] = tmpCounts[i];
                outTimeData[COUNT].setValue(new LongLargeArray(counts), t);

                float[] minV = new float[nOutData];
                for (int i = 0; i < tmpCounts.length; i++)
                    if (mapDictionary[i] >= 0)
                        minV[mapDictionary[i]] = tmpMinV[i];
                outTimeData[MIN].setValue(new FloatLargeArray(minV), t);
                float[] maxV = new float[nOutData];
                for (int i = 0; i < tmpCounts.length; i++)
                    if (mapDictionary[i] >= 0)
                        maxV[mapDictionary[i]] = tmpMaxV[i];
                outTimeData[MAX].setValue(new FloatLargeArray(maxV), t);

                if (operations[0] || component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
                    float[] avg = new float[nOutData];
                    for (int i = 0; i < tmpCounts.length; i++)
                        if (mapDictionary[i] >= 0)
                            avg[mapDictionary[i]] = tmpAvg[i];
                    outTimeData[AVG].setValue(new FloatLargeArray(avg), t);
                    float[] stdDev = new float[nOutData];
                    for (int i = 0; i < tmpCounts.length; i++)
                        if (mapDictionary[i] >= 0)
                            stdDev[mapDictionary[i]] = tmpStdDev[i];
                    outTimeData[STD].setValue(new FloatLargeArray(stdDev), t);
                }

                if (operations[1] || component.getType() == DataArrayType.FIELD_DATA_LOGIC) {
                    float[] med = new float[nOutData];
                    for (int i = 0; i < tmpCounts.length; i++)
                        if (mapDictionary[i] >= 0)
                            med[mapDictionary[i]] = tmpMed[i];
                    outTimeData[MED].setValue(new FloatLargeArray(med), t);
                    float[] q1 = new float[nOutData];
                    for (int i = 0; i < tmpCounts.length; i++)
                        if (mapDictionary[i] >= 0)
                            q1[mapDictionary[i]] = tmpQ1[i];
                    outTimeData[Q1].setValue(new FloatLargeArray(q1), t);
                    float[] q3 = new float[nOutData];
                    for (int i = 0; i < tmpCounts.length; i++)
                        if (mapDictionary[i] >= 0)
                            q3[mapDictionary[i]] = tmpQ3[i];
                    outTimeData[Q3].setValue(new FloatLargeArray(q3), t);
                }

                if (operations[1] || operations[2]) {
                    long[] hist   = new long[nOutData * nBins];
                    for (int i = 0; i < nTmpOutData; i++)
                        if (mapDictionary[i] >= 0)
                            for (int j = 0; j < nBins; j++)
                                hist[nBins * mapDictionary[i] + j] = tmpHist[nBins * i + j];
                    outTimeData[HIST].setValue(new LongLargeArray(hist), t);
                }
            }
        }
    }

    private void computeTimeComponent(DataArray component, boolean[] operations)
    {

        if (component.isCategoryArray()) {
            long[][] tD = new long[component.getNFrames()][];
            TimeData outTimeData = new TimeData(DataArrayType.FIELD_DATA_LONG);
            if (parameters.get(COMPUTE_FULLY)) {
                int nThreads = VisNow.availableProcessors();
                Thread[] workThreads = new Thread[nThreads];
                for (int iThread = 0; iThread < workThreads.length; iThread++) {
                    workThreads[iThread] = new Thread(new ComputeCategoryTimestep(nThreads, iThread, component, tD));
                    workThreads[iThread].start();
                }
                for (Thread workThread : workThreads)
                    try {
                        workThread.join();
                    }catch (InterruptedException e) {
                    }
            }
            else
                new ComputeCategoryTimestep(1, 0, component, tD).run();
            for (int i = 0; i < tD.length; i++)
                outTimeData.setValue(new LongLargeArray(tD[i]), component.getTime(i));
            outField.addComponent(DataArray.create(outTimeData, component.getNCategories(),
                                                   component.getName() + "_histogram").
                                                   userData(component.getUserData()));
            }
        else {

        int nBins = parameters.get(HISTOGRAM_BINS);
        TimeData[] outTimeData = initOutputTimeData(component, operations);
            long[][] tD = new long[component.getNFrames()][];
        if (parameters.get(COMPUTE_FULLY)) {
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = new Thread(new ComputeTimestep(nThreads, iThread, component, operations, outTimeData));
                workThreads[iThread].start();
            }
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                }catch (InterruptedException e) {
                }
        }
        else
            new ComputeTimestep(1, 0, component, operations, outTimeData).run();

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
                                        userData(component.getUserData()));
        }

    }

    private void prepareOutfield()
    {
        outField = new PointField(nOutData);

        countG = 0;
        long[] tmpCounts  = new long[nTmpOutData];
        counts = new long[nOutData];
        Arrays.fill(tmpCounts, 0);
        double[] crds = new double[3 * nTmpOutData];
        float[] outCoords = new float[3 * nOutData];

        for (long node = 0; node  < inField.getNNodes(); node++) {
            int ar = mapData.getInt(node);
            if (ar >= 0) {
                countG += 1;
                tmpCounts[ar] += 1;
                for (int j = 0; j < 3; j++)
                    crds[3 * ar + j] += inCoords.getFloat(3 * node + j);
            }
        }

        for (int i = 0; i < nTmpOutData; i++) {
            int m = mapDictionary[i];
            if (m >= 0) {
                counts[m] = tmpCounts[i];
                for (int j = 0; j < 3; j++)
                    outCoords[3 * m + j] = (float)(crds[3 * i + j] / tmpCounts[i]);
            }
        }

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

            DataArray component = inField.getComponent(name);
            if (component!= null) {
                if (component.isCategoryArray()) {
                    operations[0] = operations[1] = false;
                    operations[2] = true;
                }

                computeTimeComponent(component, operations);
            }
        }
        return outField;
    }
}
