//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.utils.denoising;

import java.util.Arrays;
import java.util.Map;

import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.system.main.VisNow;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayType;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import pl.edu.icm.visnow.lib.utils.numeric.HeapSort;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class CPUCompute
{

    private CPUCompute()
    {
    }

    public static synchronized RegularField computeStatic(RegularField inField, 
                                                          Map<String, AnisotropyComponent> anisotropies, 
                                                          AnisotropicDenoisingParams params)
    {
        return computeStatic(inField, anisotropies, params, ProgressAgent.getDummyAgent());
    }

    public static synchronized RegularField computeStatic(RegularField inField, 
                                                          Map<String, AnisotropyComponent> anisotropies, 
                                                          AnisotropicDenoisingParams params, 
                                                          ProgressAgent progressAgent)
    {
        if (inField == null)
            return null;

        int radius = params.getRadius();
        float slope = params.getSlope() * params.getSlope();
        float slope1 = params.getSlope1() * params.getSlope1();
        int[] dims = Arrays.copyOf(inField.getDims(), inField.getDims().length);
        int sliceSize = 1;
        for (int i = 0; i < dims.length - 1; i++)
            sliceSize *= dims[i];
        long outNdata = inField.getNNodes();
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        RegularField outField = new RegularField(dims);
        outField.setAffine(inField.getAffine());
        outField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());
        for (int nComponent = 0; nComponent < params.getComponentsNumber(); nComponent++) {
            String component = params.getComponent(nComponent);
            String anisotropyComponent = params.getAnisotropyComponent(nComponent);
            DataArray dataArr = inField.getComponent(component);
            int vlen = dataArr.getVectorLength();
            AnisotropyComponent anisoComponent = anisotropies.get(anisotropyComponent);
            DataArray typedOutput = null;
            LargeArray inData = dataArr.getRawArray();
            LargeArray outData = LargeArrayUtils.create(dataArr.getType().toLargeArrayType(), (long) outNdata * vlen);
            
            for (int iChunk = 0; iChunk < anisoComponent.getnChunks(); iChunk++) {
                int low = anisoComponent.getChunkBounds()[iChunk][0];
                int up  = anisoComponent.getChunkBounds()[iChunk][1];
                int bottomMargin = low - anisoComponent.getExtendedChunkBounds()[iChunk][0];
                int topMargin    = anisoComponent.getExtendedChunkBounds()[iChunk][1] - up;
                dims[dims.length - 1] = up - low;
                float[] inChunk = getRawDataArrayPart(dims, dataArr.getVectorLength(), radius, inData, low, up);
                float[] anisotropyChunk = anisoComponent.getChunk(iChunk);
                float[] outChunk = new float[vlen * sliceSize * (up - low)];
                for (int iThread = 0; iThread < workThreads.length; iThread++) {
                    workThreads[iThread] = new Thread(
                            new FilterArray(dims, vlen, nThreads, iThread, 
                                            inChunk, anisotropyChunk, outChunk,
                                            radius, bottomMargin, topMargin, 
                                            slope, slope1, 
                                            progressAgent, params.getMethod()));
                    workThreads[iThread].start();
                }
                for (Thread workThread : workThreads) 
                    try {
                        workThread.join();
                    } catch (InterruptedException e) {
                    }
                setOutputArrayPart(dims, vlen * sliceSize, outChunk, outData, low, up);
            }
            typedOutput = DataArray.create(outData, vlen, dataArr.getName());
            typedOutput.setPreferredRanges(dataArr.getPreferredMinValue(),
                                           dataArr.getPreferredMaxValue(),
                                           dataArr.getPreferredPhysMinValue(),
                                           dataArr.getPreferredPhysMaxValue());
            outField.addComponent(typedOutput);
                
        }

        if (outField.getNComponents() > 0)
            return outField;
        else
            return null;
    }

    static class FilterArray implements Runnable
    {
        private final int[] dims;
        private final int vlen;
        private final int nThreads;
        private final int iThread;
        private final float[] inData, anisotropy, outData;
        private final int radius;
        private final int bottomMargin;
        private final int topMargin;
        private final float slope;
        private final float slope1;
        private final ProgressAgent progressAgent;
        private final int method;
        private final float[] toMedian;

        public FilterArray(int[] dims, int vlen, 
                           int nThreads, int iThread, 
                           float[] inData, float[] anisotropy, float[] outData, 
                           int radius, int bottomMargin, int topMargin, float slope, float slope1,
                           ProgressAgent progressAgent, int method) {
            this.dims = dims;
            this.vlen = vlen;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.inData = inData;
            this.anisotropy = anisotropy;
            this.outData = outData;
            this.radius = radius;
            this.bottomMargin = bottomMargin;
            this.topMargin = topMargin;
            this.slope = slope;
            this.slope1 = slope1;
            this.progressAgent = progressAgent;
            this.method = method;
            if (method == AnisotropicDenoisingParams.MEDIAN) {
                int l = 2;
                for (int i = 0; i < dims.length; i++)
                    l *= (2 * radius + 1);
                toMedian = new float[l];
            }
            else
                toMedian = null;
        }

        private float computeAverage(int v,int n0, 
                                     int k0, int kl, int ku, 
                                     int j0, int jl, int ju, 
                                     int i0, int il, int iu)
        {
            float r = 0, sw = 0;
            for (int k = kl; k <= ku; k++)
                for (int j = jl; j <= ju; j++)
                    for (int i = il,
                            n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il,
                            p = k * k + j * j;
                            i <= iu;
                            i++, n++) {
                        float w = anisotropy[n0] - anisotropy[n];
                        float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                        r += inData[n * vlen + v] * weight;
                        sw += weight;
                    }
            return r / sw;
        }

        private float computeMedian(int v,int n0, 
                                    int k0, int kl, int ku, 
                                    int j0, int jl, int ju, 
                                    int i0, int il, int iu)
        {
            float sw = 0;
            for (int k = kl, iSort = 0; k <= ku; k++)
                for (int j = jl; j <= ju; j++)
                    for (int i = il,
                            n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il,
                            p = k * k + j * j;
                            i <= iu;
                            i++, n++, iSort += 2) {
                        float w = anisotropy[n0] - anisotropy[n];
                        float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                        toMedian[iSort] = inData[n * vlen + v];
                        toMedian[iSort + 1] = weight;
                        sw += weight;
                    }
            return median(toMedian, sw);
        }

        private float computeAverage(int v,int n0, 
                                     int j0, int jl, int ju, 
                                     int i0, int il, int iu)
        {
            float r = 0, sw = 0;
            for (int j = jl; j <= ju; j++)
                for (int i = il,
                        n = (j + j0) * dims[0] + i0 + il,
                        p = j * j;
                        i <= iu;
                        i++, n++) {
                    float w = anisotropy[n0] - anisotropy[n];
                    float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                    r += inData[n * vlen + v] * weight;
                    sw += weight;
                }
            return r / sw;
        }
        private float computeMedian(int v,int n0, 
                                    int j0, int jl, int ju, 
                                    int i0, int il, int iu)
        {
            float sw = 0;
            for (int j = jl, iSort = 0; j <= ju; j++)
                for (int i = il,
                        n = (j + j0) * dims[0] + i0 + il,
                        p = j * j;
                        i <= iu;
                        i++, n++, iSort += 2) {
                    float w = anisotropy[n0] - anisotropy[n];
                    float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                    toMedian[iSort] = inData[n * vlen + v];
                    toMedian[iSort + 1] = weight;
                    sw += weight;
                }
            return median(toMedian, sw);
        }

        private float computeAverage(int v,int n0, 
                                     int i0, int il, int iu)
        {
            float r = 0, sw = 0;
            for (int i = il,
                    n = i0 + il,
                    p = 0;
                    i <= iu;
                    i++, n++) {
                float w = anisotropy[n0] - anisotropy[n];
                float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                r += inData[n * vlen + v] * weight;
                sw += weight;
            }
            return r / sw;
        }

        private float computeMedian(int v,int n0, 
                                    int i0, int il, int iu)
        {
            float sw = 0;
            for (int i = il, iSort = 0,
                    n = i0 + il,
                    p = 0;
                    i <= iu;
                    i++, n++, iSort += 2) {
                float w = anisotropy[n0] - anisotropy[n];
                float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                toMedian[iSort] = inData[n * vlen + v];
                toMedian[iSort + 1] = weight;
                sw += weight;
            }
            return median(toMedian, sw);
        }

        @Override
        public void run()
        {
            int kl, ku, jl, ju, il, iu;
            int dk, kstart, kend;
            for (int v = 0; v < vlen; v++)
                switch (dims.length) {
                case 3:
                    dk = dims[2] / nThreads;
                    kstart = iThread * dk + min(iThread, dims[2] % nThreads);
                    kend = (iThread + 1) * dk + min(iThread + 1, dims[2] % nThreads);
                    for (int k0 = kstart, n0 = kstart * dims[1] * dims[0], m = n0 * vlen + v; k0 < kend; k0++) {
                        progressAgent.increase();
                        kl = -radius;
                        if (k0 < radius - bottomMargin)
                            kl = -k0;
                        ku = radius;
                        if (k0 >= dims[2] - radius + topMargin)
                            ku = dims[2] - k0 - 1;
                        for (int j0 = 0; j0 < dims[1]; j0++) {
                            jl = -radius;
                            if (j0 < radius)
                                jl = -j0;
                            ju = radius;
                            if (j0 >= dims[1] - radius)
                                ju = dims[1] - j0 - 1;
                            for (int i0 = 0; i0 < dims[0]; i0++, m += vlen, n0++) {
                                il = -radius;
                                if (i0 < radius)
                                    il = -i0;
                                iu = radius;
                                if (i0 >= dims[0] - radius)
                                    iu = dims[0] - i0 - 1;
                                if (method == AnisotropicDenoisingParams.MEDIAN) 
                                    outData[m] = 
                                            computeMedian(v, n0, k0, kl, ku, j0, jl, ju, i0, il, iu);
                                else
                                    outData[m] = 
                                           computeAverage(v, n0, k0, kl, ku, j0, jl, ju, i0, il, iu);
                            }
                        }
                    }
                    break;
                case 2:
                    dk = dims[1] / nThreads;
                    kstart = iThread * dk + min(iThread, dims[1] % nThreads);
                    kend = (iThread + 1) * dk + min(iThread + 1, dims[1] % nThreads);
                    for (int j0 = kstart, n0 = kstart * dims[0], m = n0 * vlen + v; j0 < kend; j0++) {
                        progressAgent.increase();
                        jl = -radius;
                        if (j0 < radius - bottomMargin)
                            jl = -j0;
                        ju = radius;
                        if (j0 >= dims[1] - radius + topMargin)
                            ju = dims[1] - j0 - 1;
                        for (int i0 = 0; i0 < dims[0]; i0++, m += vlen, n0++) {
                            il = -radius;
                            if (i0 < radius)
                                il = -i0;
                            iu = radius;
                            if (i0 >= dims[0] - radius)
                                iu = dims[0] - i0 - 1;
                            if (method == AnisotropicDenoisingParams.MEDIAN) 
                                    outData[m] = 
                                            computeMedian(v, n0, j0, jl, ju, i0, il, iu);
                                else
                                    outData[m] = 
                                           computeAverage(v, n0, j0, jl, ju, i0, il, iu);
                        }
                    }
                    break;

                case 1:
                    dk = dims[0] / nThreads;
                    kstart = iThread * dk + min(iThread, dims[0] % nThreads);
                    kend = (iThread + 1) * dk + min(iThread + 1, dims[0] % nThreads);
                    for (int i0 = kstart; i0 < kend; i0++) {
                        progressAgent.increase();
                        int m = i0;
                        il = -radius ;
                        if (il < radius - bottomMargin)
                            il = -i0;
                        iu = radius;
                        if (i0 >= dims[0] - radius + topMargin)
                            iu = dims[0] - i0 - 1;
                        if (method == AnisotropicDenoisingParams.MEDIAN) 
                                outData[m] = 
                                        computeMedian(v, i0, i0, il, iu);
                            else
                                outData[m] = 
                                       computeAverage(v, i0, i0, il, iu);
                    }
                    break;
                }
        }
        
        private float median(float[] r, float sw)
        {
            HeapSort.sort(r, r.length / 2, 2);
            float w = 0, v = 0;
            for (int l = 1; l < r.length; l += 2) {
                w += r[l];
                if (w > sw / 2) {
                    if (l > 1) {
                        v = (sw / 2 - v) / r[l];
                        return v * r[l - 1] + (1 - v) * r[l - 3];
                    } else
                        return r[l - 1];
                }
                v = w;
            }
            return r[r.length - 2];
        }
    }

    protected static float[] getRawDataArrayPart(int[] dims, int vlen, int radius, LargeArray data, int low, int up)
    {
        int sliceSize = vlen;
        for (int i = 0; i < dims.length - 1; i++)
            sliceSize *= dims[i];
        LargeArrayType type = data.getType();
        int width = up - low;
        if (low > 0)
            width += radius;
        if (up < dims[2])
            width += radius;
        float[] rawArray = new float[width * sliceSize];
        long start = low > 0 ? Math.max(0, low - radius) * sliceSize : 0;
        if (type == LargeArrayType.FLOAT) 
            LargeArrayUtils.arraycopy(data, start, rawArray, 0, rawArray.length);
        else
            for (int i = 0; i < rawArray.length; i++) 
                rawArray[i] = data.getFloat(start + i);
        return rawArray;
    }
    
    protected static void setOutputArrayPart(int[] dims, int sliceSize, float[] outChunk, LargeArray outData, int low, int up) {
        if (outData.getType() == LargeArrayType.FLOAT) {
            LargeArrayUtils.arraycopy(outChunk, 0, outData, (long)low * sliceSize, (up - low) * sliceSize);
            return;
        }
        long k = low * sliceSize;
        for (int l = 0; l < (up - low) * sliceSize; k++, l++)
            outData.setFloat(k, outChunk[l]);
    }
}
