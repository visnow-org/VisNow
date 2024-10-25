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
import java.util.HashMap;
import java.util.Map;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArray;
import static org.visnow.jscic.dataarrays.DataArrayType.*;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.engine.core.ProgressAgent;
import static org.visnow.vn.lib.basic.filters.AreaStatistics.AreaStatisticsShared.*;
import static org.visnow.vn.lib.utils.statistics.AreaStatisticsUtils.*;
import org.visnow.vn.system.Pair;
import org.visnow.vn.system.Triple;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author know
 */
public class Core
{
    
    static class ComputeCategoryTimestep implements Runnable
    {
        private final int from;
        private final int to;
        private final DataArray component;
        private final LargeArray mapData;
        private final DataArray outComponent;
        private final int nBins;
        private final int nAreas;

        public ComputeCategoryTimestep(int nThreads, int iThread, 
                                       DataArray component, LargeArray mapData, int nAreas,
                                       DataArray outComponent)
        {
            this.component = component;
            this.mapData =   mapData;
            nBins = component.getNCategories();
            int nFrames = component.getNFrames();
            from = (nFrames * iThread) / nThreads;
            to = (nFrames * (iThread + 1)) / nThreads;
            this.outComponent = outComponent;
            this.nAreas = nAreas;
        }

        @Override
        public void run()
        {
            for (int timestep = from; timestep < to; timestep++) {
                float t =  component.getTime(timestep);
                Pair<long[], Map<String, String[]>> res = 
                        categoryHistograms(component.getRawArray(t), mapData, nBins, nAreas);
                synchronized(outComponent) {
                    outComponent.addTimestepData(new LongLargeArray(res.e), res.f, t);
                }
            }
        }
    }
    
    static class ComputeBaseStatisticsTimestep implements Runnable
    {
        private final int from;
        private final int to;
        private final DataArray component;
        private final LargeArray mapData;
        private final DataArray countComponent;
        private final DataArray statComponent;
        private final int nAreas;

        public ComputeBaseStatisticsTimestep(int nThreads, int iThread, 
                                     DataArray component, LargeArray mapData, int nAreas,
                                     DataArray countComponent, DataArray statComponent)
        {
            this.component = component;
            this.mapData =   mapData;
            int nFrames = component.getNFrames();
            from = (nFrames * iThread) / nThreads;
            to = (nFrames * (iThread + 1)) / nThreads;
            this.countComponent = countComponent;
            this.statComponent =  statComponent;
            this.nAreas = nAreas;
        }

        @Override
        public void run()
        {
            for (int timestep = from; timestep < to; timestep++) {
                float t =  component.getTime(timestep);
                float[] baseStats = new float[4 * nAreas];
                Triple<long[], double[][], Map<String, String[]>> res =
                        baseStats(component.getRawArray(t), mapData, nAreas);
                countComponent.addRawArray(new LongLargeArray(res.e), t);
                for (int i = 0, l = 0; i < nAreas; i++) 
                    for (int j = 0; j < 4; j++, l++) 
                        baseStats[l] = (float)res.f[j][i];
                synchronized(statComponent) {
                    statComponent.addTimestepData(new FloatLargeArray(baseStats), res.g, t);
                }
            }
        }
    }
    
    static class ComputeHistogramTimestep implements Runnable
    {
        private final int from;
        private final int to;
        private final DataArray component;
        private final LargeArray mapData;
        private final float[] thrs;
        private final DataArray outComponent;
        private final int nAreas;

        public ComputeHistogramTimestep(int nThreads, int iThread, 
                                        DataArray component, LargeArray mapData, int nAreas, float[] thrs,
                                        DataArray outComponent)
        {
            this.component = component;
            this.mapData =   mapData;
            this.thrs = thrs;
            int nFrames = component.getNFrames();
            from = (nFrames * iThread) / nThreads;
            to = (nFrames * (iThread + 1)) / nThreads;
            this.outComponent = outComponent;
            this.nAreas = nAreas;
        }

        @Override
        public void run()
        {
            for (int timestep = from; timestep < to; timestep++) {
                float t =  component.getTime(timestep);
                Pair<long[], Map<String, String[]>> res =
                        histograms(component.getRawArray(t), mapData, nAreas, thrs);
                synchronized(outComponent) {
                    outComponent.addTimestepData(new LongLargeArray(res.e), res.f, t);
                }
            }
        }
    }
        
    static class ComputeQuantilesTimestep implements Runnable
    {
        private final int from;
        private final int to;
        private final DataArray component;
        private final LargeArray mapData;
        private final boolean exact;
        private final DataArray outComponent;
        private final int nAreas;
        private final int nQuantiles;

        public ComputeQuantilesTimestep(int nThreads, int iThread, 
                                        DataArray component, LargeArray mapData, int nAreas, int nQuantiles,
                                        boolean exact, DataArray outComponent)
        {
            this.component = component;
            this.mapData =   mapData;
            this.exact = exact;
            this.nQuantiles = nQuantiles;
            int nFrames = component.getNFrames();
            from = (nFrames * iThread) / nThreads;
            to = (nFrames * (iThread + 1)) / nThreads;
            this.outComponent = outComponent;
            this.nAreas = nAreas;
        }

        @Override
        public void run()
        {
            for (int timestep = from; timestep < to; timestep++) {
                float t =  component.getTime(timestep);
                Pair<float[], Map<String, String[]>> res =
                        quantiles(component.getRawArray(t), mapData,
                                  nAreas, nQuantiles, exact, false);
                synchronized(outComponent) {
                    outComponent.addTimestepData(new FloatLargeArray(res.e), res.f, t);
                }
            }
        }
    }
    
    private static DataArray[] processBaseStatistics(DataArray component, LargeArray mapData, 
                                                     int nAreas, boolean allTimesteps)
    {
        DataArray count =
                DataArray.create(FIELD_DATA_LONG,  nAreas, 1).
                                 name(component.getName() + "_counts").
                                 userData(component.getUserDataMap());
        DataArray baseStat = 
                DataArray.create(FIELD_DATA_FLOAT, nAreas, 4).
                                 name(component.getName() + "_base").
                                 userData(component.getUserDataMap());
                              
        if (allTimesteps) {
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                        new Thread(new ComputeBaseStatisticsTimestep(nThreads, iThread, 
                                                                     component, mapData, nAreas, 
                                                                     count, baseStat));
                workThreads[iThread].start();
            }
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                }catch (InterruptedException e) {
                }
        }
        else
            new ComputeBaseStatisticsTimestep(1, 0, component, mapData, nAreas, count, baseStat).run();
        return new DataArray[] {count, baseStat};
    }
    
    private static DataArray computeNumericHistograms(DataArray component, LargeArray mapData, int nAreas, float[] thrs,
                                                      boolean allTimesteps)
    {
        Map <String, String[]> uData = new HashMap<>();
        String[] uVals = new String[thrs.length + 1];
        uVals[0] = "0 : min";
        int step = 1;
        if (uVals.length > 10)
            step = 5;
        if (uVals.length > 50)
            step = 10;
        if (uVals.length > 100)
            step = 20;
        for (int i = 1; i < uVals.length; i++) {
            if (i % step == 0)
                uVals[i] = String.format("%3d : %6.2f", i, thrs[i - 1]);
            else
                uVals[i] = String.format("%3d : . ", i);
            }
        uData.put("category", uVals);
        DataArray out = DataArray.create(FIELD_DATA_LONG, nAreas, thrs.length + 1).
                                         name(component.getName() + "_histogram").
                                         userData(uData);
        if (allTimesteps) {
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                        new Thread(new ComputeHistogramTimestep(nThreads, iThread,
                                                                component, mapData, nAreas, thrs, out));
                workThreads[iThread].start();
            }
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                }catch (InterruptedException e) {
                }
        }
        else
            new ComputeHistogramTimestep(1, 0, component, mapData, nAreas, thrs, out).run();
        return out;
    }
    
    private static DataArray computeQuantiles(DataArray component, LargeArray mapData, int nAreas, int nQuantiles,
                                              boolean exact, boolean allTimesteps)
    {
        Map <String, String[]> uData = new HashMap<>();
        String[] uVals = new String[nQuantiles + 1];
        uVals[0] = "0 : min";
        for (int i = 1; i < nQuantiles; i++) 
            uVals[i] = "" + i + ": q" + i;
        uVals[nQuantiles] = ""  + nQuantiles + " : max";
        uData.put("category", uVals);
        DataArray out = DataArray.create(FIELD_DATA_FLOAT, nAreas, nQuantiles + 1).
                                         name(component.getName() + "_quantiles").
                                         userData(uData);
        if (allTimesteps) {
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = new Thread(
                        new ComputeQuantilesTimestep(nThreads, iThread, 
                                                     component, mapData, nAreas, nQuantiles,
                                                     exact, out));
                workThreads[iThread].start();
            }
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                }catch (InterruptedException e) {
                }
        }
        else
            new ComputeQuantilesTimestep(1, 0, component, mapData, nAreas, nQuantiles, exact, out).run();
        return out;
    }
    
    private static DataArray processCategoryData(DataArray component, LargeArray mapData, int nAreas, 
                                                           boolean allTimesteps)
    {
        DataArray out = DataArray.create(FIELD_DATA_LONG, nAreas, component.getNCategories()).
                                         name(component.getName() + "_histogram").
                                         userData(component.getUserDataMap());
                              
        if (allTimesteps) {
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                        new Thread(new ComputeCategoryTimestep(nThreads, iThread,
                                                               component, mapData, nAreas, out));
                workThreads[iThread].start();
            }
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                }catch (InterruptedException e) {
                }
        }
        else
            new ComputeCategoryTimestep(1, 0, component, mapData,  nAreas, out).run();
        return out;
    }
    
    private static void prepareOutfield(PointField outField, long nInNodes, 
                                        DataArray mapComponent, FloatLargeArray inCoords)
    {
        LargeArray mapData = mapComponent.getRawArray();
        int nAreas = mapComponent.getNCategories();
        int nOutNodes = (int)outField.getNNodes();
        long[] counts  = new long[nOutNodes];
        String[] labels = new String[nOutNodes];
        float[][] glExtent = new float[][] {{ Float.MAX_VALUE,  Float.MAX_VALUE,  Float.MAX_VALUE},
                                            {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
        Arrays.fill(counts, 0);
        double[] crds = new double[3 * nOutNodes];
        float[] outCoords = new float[3 * nOutNodes];

        for (long node = 0; node  < nInNodes; node++) {
            int area = mapData.getInt(node);
            if (area >= 0) {
                counts[area] += 1;
                for (int j = 0; j < 3; j++) 
                    crds[3 * area + j] += inCoords.getFloat(3 * node + j);
            }
        }

        for (int i = 0; i < nAreas; i++) {
            for (int j = 0; j < 3; j++) {
                outCoords[3 * i + j] = (float)(crds[3 * i + j] / counts[i]);
                if (glExtent[0][j] > outCoords[3 * i + j] )
                    glExtent[0][j] = outCoords[3 * i + j];
                if (glExtent[1][j] < outCoords[3 * i + j] )
                    glExtent[1][j] = outCoords[3 * i + j];
            }
            labels[i] = mapComponent.getItems()[i].name;
        }
        outField.setCoords(new FloatLargeArray(outCoords), 0);
        outField.addComponent(DataArray.create(counts, 1, "counts"));
        outField.addComponent(DataArray.create(labels, 1, "labels"));
    }

    private static DataArray createMap(Field inField, Parameters parameters, RegularField inMap)
    {
        DataArray externMapComponent = inMap.getComponent(parameters.get(MAP).getComponentName());

        CategoryDescription[] categories = externMapComponent.getItems();
        String[] mapLabels = new String[externMapComponent.getNCategories()];
        for (int i = 0; i < categories.length; i++)
            mapLabels[i] = categories[i].name;

        LargeArray tmpMapData = externMapComponent.getRawArray();
        int[] dims =          inMap.getDims();
        float[] orig =        inMap.getAffine()[3];
        float[][] invAffine = inMap.getInvAffine();
        long nNodes = inField.getNNodes();
        
        FloatLargeArray inCoords = inField.hasCoords() ?
                                   inField.getCurrentCoords() :
                                   ((RegularField)inField).getCoordsFromAffine();
        LargeArray mapData = LargeArrayUtils.create(tmpMapData.getType(), nNodes);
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
        DataArray map = DataArray.create(mapData, 1, "map").
                                userData(externMapComponent.getUserDataMap());
        map.getSchema().unpackCategoryData();
        return map;
    }

    public static Field computeOutField(Parameters parameters, Field inField, RegularField inMap, ProgressAgent progressAgent)
    {
        boolean internalMap = parameters.get(USE_INTERNAL_MAP);
        DataArray mapComponent   = internalMap ?
                                   inField.getComponent(parameters.get(INTERNAL_MAP).getComponentName()) :
                                   createMap(inField, parameters, inMap);
        boolean allTime = parameters.get(COMPUTE_FULLY);
        
        int nAreas = mapComponent.getNCategories();
        int nOutNodes = nAreas;
        
        PointField outField = new PointField(nOutNodes);
        prepareOutfield(outField, inField.getNNodes(), 
                        mapComponent, inField.getCurrentCoords());
        LargeArray map = mapComponent.getRawArray();
        for (int i = 0; i < parameters.get(META_COMPONENTS).length; i++) {
            String name =   parameters.get(META_COMPONENTS)[i].getName();
            boolean[] operations = parameters.get(STATISTICS)[i];
            DataArray component = inField.getComponent(name);
            if (component!= null) {
                if (component.isCategoryArray() && operations[2]) 
                    outField.addComponent(processCategoryData(component, map, nAreas, allTime));
                else {
                    DataArray[] base =    processBaseStatistics(component, map, nAreas, allTime);
                    outField.addComponent(base[0]);
                    outField.addComponent(base[1]);
                    if (operations[1])
                        outField.addComponent(computeQuantiles(component, map, nAreas, 4,
                                              parameters.get(EXACT_MEDIAN), allTime));
                    if (operations[2])
                        outField.addComponent(computeNumericHistograms(component, map, nAreas, 
                                                                       parameters.get(HISTOGRAM_THRS)[i],
                                                                       allTime));   
                }
            }
        }
        for (DataArray comp : outField.getComponents()) 
            comp.recomputeStatistics();
        return outField;
    }
}
