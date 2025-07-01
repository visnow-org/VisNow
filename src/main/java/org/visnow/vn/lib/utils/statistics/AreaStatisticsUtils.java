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

package org.visnow.vn.lib.utils.statistics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.IntLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.ShortLargeArray;
import org.visnow.vn.system.Pair;
import org.visnow.vn.system.Triple;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author know
 */
public class AreaStatisticsUtils
{
    private static final int AUX_BINS = 10001;
    
    private static float[] select(LargeArray in, int n, float low, float up)
    {
        float[] sample = new float[n];
        int l = 0;
        for (long i = 0; i < in.length(); i++) {
            float f = in.getFloat(i);
            if (f >= low && f < up && l < n) {
                sample[l] = f;
                l += 1;
            }
        }
        return sample;
    }
    
    private static Map<String, String[]> map(long[] d)
    {
        Map<String, String[]> m = new HashMap<>();
        String[] v = new String[d.length];
        for (int i = 0; i < v.length; i++) 
            v[i] = String.format("%d", d[i]);
        m.put("global", v);
        return m;
    }
    
    private static Map<String, String[]> map(float[] d)
    {
        Map<String, String[]> m = new HashMap<>();
        String[] v = new String[d.length];
        for (int i = 0; i < v.length; i++) 
            v[i] = String.format("%.5e", d[i]);
        m.put("global", v);
        return m;
    }
    
    private static Map<String, String[]> map(long c, double[] d)
    {
        Map<String, String[]> m = new HashMap<>();
        String[] v = new String[d.length + 1];
        v[0] = String.format("%12d", c);
        for (int i = 0; i < d.length; i++) 
            v[i + 1] = String.format("%.5e", d[i]);
        m.put("global", v);
        return m;
    }
    
    public static final float[] quantiles(LargeArray in, int nQuantiles, boolean exact)
    {
        float[] quantiles = new float[nQuantiles + 1];
        long n = in.length();
        if (n < 100000) {
            float[] vals = in.getFloatData();
            Arrays.sort(vals);
            quantiles[0] = vals[0];
            quantiles[nQuantiles] = vals[(int)n - 1];
            for (int i = 1; i < nQuantiles; i++) {
                int k = (i * (int)n) / nQuantiles;
                int l = (i * (int)n) % nQuantiles;
                quantiles[i] = vals[k];
                if (l != 0)
                   quantiles[i] +=  (l * (vals[k + 1] - vals[k])) / nQuantiles;
            }
            return quantiles;
        }
        float vMin =  Float.MAX_VALUE;
        float vMax = -Float.MAX_VALUE;
        long[] h = new long[AUX_BINS];
        for (long i = 0; i < in.length(); i++) {
            float v = in.getFloat(i);
            if (v < vMin)
                vMin = v;
            if (v > vMax)
                vMax = v;
        }
        quantiles[0] =          vMin;
        quantiles[nQuantiles] = vMax;
        float d = (vMax - vMin) / (AUX_BINS - 1);
        for (long i = 0; i < in.length(); i++)
            h[(int)((in.getFloat(i) - vMin) / d)] += 1;
        for (int i = 1; i < nQuantiles; i++) {
            long qt = (i * in.length()) / nQuantiles;
            long l = 0;
            for (int j = 0; j < h.length; j++) {
                if (l == qt) {
                    quantiles[i] = in.getFloat(l);
                    break;
                }
                if (l <= qt && l + h[j] > qt) {
                    if (exact) {
                        float[] t = select(in, (int)h[j], vMin + j * d, vMin + (j + 1) * d);
                        Arrays.sort(t);
                        quantiles[i] = t[(int)(qt - l)];
                    }
                    else
                        quantiles[i] = ((qt - l) * d) / h[j] + vMin + j * d;
                    break;
                }
                l += h[j];
            }
        }
        return quantiles;
    }
    
    private static class ComputeNodeQuantiles implements Runnable
    {
        private final LargeArray in;
        private final LargeArray mapData;
        private final int nQuantiles;
        private final boolean exact;
        private final int from;        
        private final int to; 
        private final float[] quantiles;

        public ComputeNodeQuantiles(LargeArray in, LargeArray mapData, int outNNodes, 
                                    int nQuantiles, 
                                    boolean exact, 
                                    int from, int to, 
                                    float[] quantiles)
        {
            this.in = in;
            this.mapData = mapData;
            this.nQuantiles = nQuantiles;
            this.exact = exact;
            this.from = from;
            this.to = to;
            this.quantiles = quantiles;
        }
        
        @Override
        public void run()
        {
            LargeArray data;
            long nData;
            for (int outNode = from; outNode < to; outNode++) {
                nData = 0;
                for (long i = 0; i < in.length(); i++) 
                    if (mapData.getInt(i) == outNode)
                        nData += 1;
                if (nData == 0)
                    continue;
                data = new FloatLargeArray(nData);
                for (long i = 0, l = 0; i < in.length(); i++) 
                    if (mapData.getInt(i) == outNode) {
                        float v = in.getFloat(i);
                        data.setFloat(l, v);
                        l += 1;
                    }
                float[] q = quantiles(data, nQuantiles, exact);
                System.arraycopy(q, 0, quantiles, (nQuantiles + 1) * outNode, q.length);
            }
        }
    }


/**
 * 
 * @param in            large array of data
 * @param mapData       large array with the map indices of nodes
 * @param nAreas        number of areas in the map data
 * @param nQuantiles    number of quantile intervals (2 for median only, 4 for quartiles etc.)
 * @param exact         if true, exact quantiles (based on partial data sort) will be computed;
 *                      otherwise, only a large (10000 intervals) histogram will be created and
 *                      quantiles will be computedfrom linear interpolation with possible error ca .001
 *                      of the values range
 * @param multithread   if true, quantile computation will be parallelized over the areas
 * @return 
 */    
    public static final Pair<float[], Map<String, String[]>>  
                        quantiles(LargeArray in, LargeArray mapData,
                        int nAreas, int nQuantiles, 
                        boolean exact, boolean multithread)
    {
        float[] quantiles = new float[nAreas * (nQuantiles + 1)];
        float[] globalQnt = quantiles(in, nQuantiles, exact);
        
        if (multithread) {
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = 
                    new Thread(new ComputeNodeQuantiles(in, mapData, nAreas, nQuantiles, exact, 
                                                    (iThread * nAreas) / nThreads, ((iThread + 1) * nAreas) / nThreads, quantiles));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            }catch (InterruptedException e) {
            }
        }
        else 
            new ComputeNodeQuantiles(in, mapData, nAreas, nQuantiles, exact, 
                                     0, nAreas, quantiles).run();
        return new Pair<> (quantiles, map(globalQnt));
    }
    
    public static final Pair<long[], Map<String, String[]>> 
                        histograms(LargeArray in, LargeArray mapData, 
                        int nAreas, float[] histogramThrs)
    {
        int hLength = histogramThrs.length + 1;
        long[] histograms = new long[nAreas * hLength];
        long[] globalHistogram = new long[hLength];
        for (long i = 0; i < in.length(); i++) {
            float v = in.getFloat(i);
            int code = mapData.getInt(i);
            if (code < 0)
                continue;
            int k = Arrays.binarySearch(histogramThrs, v);
            if (k < 0)
                k = -(k + 1);
            if (k >= 0 && k <= histogramThrs.length) {
                histograms[hLength * code + k] += 1;
                globalHistogram[k] += 1;
            }
        }
        return new Pair(histograms, map(globalHistogram));
    }
    
    public static final Pair<long[], Map<String, String[]>>  
                        categoryHistograms(LargeArray in, LargeArray mapData, 
                        int nCategories, int nAreas)
    {
        long[] histograms = new long[nAreas  * nCategories];
        long[] globalHistogram = new long[nCategories];
        for (long i = 0; i < in.length(); i++) {
            int v = in.getInt(i);
            int code = mapData.getInt(i);
            if (v < 0 || v >= nCategories)
                continue;
            histograms[nCategories * code + v] += 1;
            globalHistogram[v] += 1;
        }
        return new Pair(histograms, map(globalHistogram));
    }
    
    
    
    public static final Triple<long[], double[][], Map<String, String[]>> 
                        baseStats(LargeArray in, LargeArray mapData, int nAreas)
    {
        double[][] baseStats = new double[4][nAreas];
        long[] counts = new long[nAreas];
        double[] globalStats = new double[] {Double.MAX_VALUE, 0, 0, -Double.MAX_VALUE};
        long globalCount = 0;
        Arrays.fill(baseStats[0],  Double.MAX_VALUE);
        Arrays.fill(baseStats[3], -Double.MAX_VALUE);
        for (long i = 0; i < in.length(); i++) {
            float v = in.getFloat(i);
            int code = mapData.getInt(i);
            if (code < 0) {
                System.out.printf("%9d %2d%n",i,code);
                continue;
            }
            counts[code] += 1;
            if (v < baseStats[0][code])
                baseStats[0][code] = v;
            if (v > baseStats[3][code])
                baseStats[3][code] = v;
            baseStats[1][code] += v;
            globalCount += 1;
            if (v < globalStats[0])
                globalStats[0] = v;
            if (v > globalStats[3])
                globalStats[3] = v;
            globalStats[1] += v;
        }
        for (int i = 0; i < nAreas; i++) 
            baseStats[1][i] /= counts[i];
        for (long i = 0; i < in.length(); i++) {
            float v = in.getFloat(i);
            int code = mapData.getInt(i);
            v -= baseStats[1][code];
            baseStats[2][code] += v * v;
            globalStats[2] += v * v;
        }
        
        for (int i = 0; i < nAreas; i++)
            baseStats[2][i] = Math.sqrt(baseStats[2][i] / counts[i]);
        globalStats[2] = Math.sqrt(globalStats[2] / globalCount);
        
        return new Triple(counts, baseStats,map(globalCount, globalStats));
    }
    
    public static void main(String[] args)
    {
        ArrayList<String> x = new ArrayList<>();
        for (int i = 0; i < 10; i++)
            x.add("");
        x.set(5,"aqq");
        System.out.println(""+x.size());
        long n = 100000l;
        int nAreas = 10;
        int nQuantiles = 4;
        long t = System.currentTimeMillis();
        LargeArray s = new FloatLargeArray(n);
        LargeArray map = new IntLargeArray(n);
        for (long i = 0; i < n; i++) {
            double v = Math.random();
            s.set(i, v * v * v);
            v = Math.random();
            map.set(i, Math.min((int)(nAreas * v * v), nAreas));
        }
        int[] dict = new int[nAreas];
        for (int i = 0; i < dict.length; i++) 
            dict[i] = i;
        float[] thrs = new float[21];
        for (int i = 0; i < thrs.length; i++)
            thrs[i] = (float)i / 20;
        System.out.println(    "init in " + (System.currentTimeMillis() - t));
        
        t = System.currentTimeMillis();
        Triple<long[], double[][], Map<String, String[]>> rr = baseStats(s, map, nAreas);
        System.out.println(    "base in " + (System.currentTimeMillis() - t));
        for (int i = 0; i < nAreas; i++) {
            System.out.printf("%12d ", rr.e[i]);
            for (int j = 0; j < 4; j++) 
                System.out.printf("%12.8f ", rr.f[j][i]);
            System.out.println("");
        }
        
        t = System.currentTimeMillis();
        Pair<long[], Map<String, String[]>> res = histograms(s, map, nAreas, thrs);
        long[] histos = res.e;
        System.out.println(    "hist in " + (System.currentTimeMillis() - t));
        for (int i = 0; i < histos.length; i += thrs.length + 1) {
            for (int j = 0; j <= thrs.length; j++) 
                System.out.printf("%12d ", histos[i + j]);
            System.out.println("");
        }
        String[] h = res.f.get("global");
        System.out.print("global   ");
        for (String h1 : h)
            System.out.print(h1 + " ");
        System.out.println("");
        
        t = System.currentTimeMillis();
        Pair<float[], Map<String, String[]>> q = 
                quantiles(s, map, nAreas, nQuantiles, true, true);
        System.out.println("quan in " + (System.currentTimeMillis() - t));
        for (int i = 0; i < q.e.length; i += nQuantiles + 1) {
            for (int j = 0; j < nQuantiles + 1; j++) 
                System.out.printf("%9.6f ", q.e[i + j]);
            System.out.println("");
        }
        

        int m = 10;
        LargeArray c = new ShortLargeArray(n);
        for (long i = 0; i < n; i++) {
            double v = Math.random();
            c.set(i, m * v * v * v);
        }
        
        t = System.currentTimeMillis();
        Pair<long[], Map<String, String[]>>  ch = categoryHistograms(c, map, m, nAreas);
        System.out.println("chis in " + (System.currentTimeMillis() - t));
        for (int i = 0; i < ch.e.length; i += m) {
            for (int j = 0; j < m; j++) 
                System.out.printf("%12d ", ch.e[i + j]);
            System.out.println("");
        }
    }
}
