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
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import pl.edu.icm.visnow.lib.utils.numeric.HeapSort;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class CPUCompute extends AnisotropicDenoise
{

    private CPUCompute()
    {
    }

    public static RegularField computeStatic(RegularField inField, Map<String, AnisotropyComponent> anisotropies, AnisotropicDenoisingParams params, ProgressAgent progressAgent)
    {
        return new CPUCompute().compute(inField, anisotropies, params, progressAgent);
    }
    
    public synchronized RegularField compute(RegularField inField, Map<String, AnisotropyComponent> anisotropies, AnisotropicDenoisingParams params)
    {
        return compute(inField, anisotropies, params, ProgressAgent.getDummyAgent());
    }

    public static synchronized RegularField compute(RegularField inField, Map<String, AnisotropyComponent> anisotropies, AnisotropicDenoisingParams params, ProgressAgent progressAgent)
    {
        if (inField == null)
            return null;

        int radius = params.getRadius();
        float slope = params.getSlope() * params.getSlope();
        float slope1 = params.getSlope1() * params.getSlope1();
        int[] dims = Arrays.copyOf(inField.getDims(), inField.getDims().length);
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
                int margin = low - anisoComponent.getExtendedChunkBounds()[iChunk][0];
                int up = anisoComponent.getChunkBounds()[iChunk][1];
                dims[dims.length - 1] = up - low;
                float[] inChunk = getRawDataArrayPart(dims, dataArr.getVectorLength(), radius, inData, low, up);
                float[] anisotropyChunk = anisoComponent.getChunk(iChunk);
                float[] outChunk = new float[inChunk.length];
                for (int iThread = 0; iThread < workThreads.length; iThread++) {
                    workThreads[iThread] = new Thread(
                            new FilterArray(dims, vlen, nThreads, iThread, 
                                            inChunk, anisotropyChunk, outChunk,
                                            radius, margin, slope, slope1, 
                                            progressAgent, params.getMethod()));
                    workThreads[iThread].start();
                }
                for (Thread workThread : workThreads) 
                    try {
                        workThread.join();
                    } catch (InterruptedException e) {
                    }
                setOutputArrayPart(dims, vlen, radius, outChunk, outData, low, up);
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
        private final int margin;
        private final float slope;
        private final float slope1;
        private final ProgressAgent progressAgent;
        private final int method;
        private final float[] toMedian;

        public FilterArray(int[] dims, int vlen, 
                           int nThreads, int iThread, 
                           float[] inData, float[] anisotropy, float[] outData, 
                           int radius, int margin, float slope, float slope1,
                           ProgressAgent progressAgent, int method) {
            this.dims = dims;
            this.vlen = vlen;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.inData = inData;
            this.anisotropy = anisotropy;
            this.outData = outData;
            this.radius = radius;
            this.margin = margin;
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

        @Override
        public void run()
        {
            int kl, ku, jl, ju, il, iu;
            double r, w, sw;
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
                        if (k0 < radius)
                            kl = -k0;
                        ku = radius;
                        if (k0 >= dims[2] - radius)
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
                                r = sw = 0.f;
                                int iSort =0;
                                for (int k = kl; k <= ku; k++)
                                    for (int j = jl; j <= ju; j++)
                                        for (int i = il,
                                                n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il,
                                                p = k * k + j * j;
                                                i <= iu;
                                                i++, n++) {
                                            w = anisotropy[n0] - anisotropy[n];
                                            float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                            if (method == AnisotropicDenoisingParams.MEDIAN) {
                                                toMedian[iSort] = inData[n * vlen + v];
                                                toMedian[iSort + 1] = weight;
                                                iSort += 2;
                                            }
                                            else
                                                r += inData[n * vlen + v] * weight;
                                            sw += weight;
                                            }
                                if (method == AnisotropicDenoisingParams.MEDIAN) 
                                    outData[m] = getMedian(toMedian, toMedian.length / 2, (float)sw);
                                else
                                    outData[m] = (float) (r / sw);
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
                            r = sw = 0.f;
                            int iSort =0;
                            for (int j = jl; j <= ju; j++)
                                for (int i = il,
                                        n = (j + j0) * dims[0] + i0 + il,
                                        p = j * j;
                                        i <= iu;
                                        i++, n++) {
                                    w = anisotropy[n0] - anisotropy[n];
                                    float weight = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                    if (method == AnisotropicDenoisingParams.MEDIAN) {
                                        toMedian[iSort] = inData[n * vlen + v];
                                        toMedian[iSort + 1] = weight;
                                        iSort += 2;
                                    }
                                    else
                                        r += inData[n * vlen + v] * weight;
                                    sw += weight;
                                }
                            if (method == AnisotropicDenoisingParams.MEDIAN) 
                                outData[m] = getMedian(toMedian, toMedian.length / 2, (float)sw);
                            else
                                outData[m] = (float) (r / sw);                      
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
                        il = i0 - radius;
                        if (il < 0)
                            il = 0;
                        iu = i0 + radius;
                        if (i0 >= dims[0])
                            iu = dims[0] - 1;
                        r = sw = 0.f;
                        int iSort =0;
                        for (int i = il; i <= iu; i++) {
                            w = anisotropy[i] - anisotropy[i0];
                            float weight = (float) (exp(w * w / slope1 - (i - i0) * (i - i0) / slope));
                            if (method == AnisotropicDenoisingParams.MEDIAN) {
                                toMedian[iSort] = inData[i * vlen + v];
                                toMedian[iSort + 1] = weight;
                                iSort += 2;
                            }
                            else
                                r += inData[i * vlen + v] * weight;
                            sw += weight;
                        }
                        if (method == AnisotropicDenoisingParams.MEDIAN) 
                            outData[m] = getMedian(toMedian, toMedian.length / 2, (float)sw);
                        else
                        outData[m] = (float) (r / sw);
                    }
                    break;
                }
        }
        
        private float getMedian(float[] r, int n, float sw)
        {
            if (n == 0)
                return 0;
            HeapSort.sort(r, n, 2);
            float w = 0, v = 0;
            for (int l = 1; l < 2 * n; l += 2) {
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
            return r[2 * n - 2];
        }
    }

}
