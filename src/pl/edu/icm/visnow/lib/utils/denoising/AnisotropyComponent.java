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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.ref.SoftReference;
import jcuda.runtime.JCuda;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared;
import pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.Method;
import pl.edu.icm.visnow.lib.utils.field.ArraySmoothingInPlace;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class AnisotropyComponent
{
    public static enum Status         {EMPTY, PRESMOOTHED, FINISHED};
    
    public final int                  margin;
    public final int                  radius;
    public final int[]                dims;
    private final float[]             cellDims;
    public final int                  nDims;
    public final int                  vlen;
    private final float               sigma;
    public final LargeArray           data;
    public final Method               type;
    private final int                 sliceSize;
    private int                       nChunks;
    private int[][]                   chunkBounds;
    private int[][]                   extendedChunkBounds;
    private SoftReference<float[]>[]  chunks;
/**
 * 
 * @param dims      dimensions of data
 * @param cellDims  data unit cell geometric dimensions
 * @param margin    chunk must be thickened by margin for using it in anisotropic denoising
 * @param vlen      data vector length
 * @param data      data array
 * @param type      if NO_PRESMOOTH, data chunks will be only converted to float norm, if AVERAGE, Gaussian averaging will be performed
 * @param sigma     Gaussian sigma for smoothing
 */
    public AnisotropyComponent(int[] dims, float[] cellDims, int margin, int vlen, LargeArray data, Method type, float sigma)
    {
        
        this.margin   = margin;
        this.dims     = dims;
        this.cellDims = cellDims;
        this.nDims    = dims.length;
        this.vlen     = vlen;
        this.data     = data;
        this.type     = type;
        int k = vlen;
        for (int i = 0; i < dims.length - 1; i++)
            k *= dims[i];
        sliceSize     = k;
        this.sigma    = sigma;
        radius = Math.max((int)(2 * sigma / cellDims[nDims - 1]), 1);
        initChunks();
    }
    
    private static void computeSmoothingKernel(float sigma, int radius, float[] kernel, float[] kernelDist)
    {
        kernel = new float[2 * radius + 1];
        kernelDist = new float[
                radius + 2];
        float s = 0, d = 0;
        float rd = 4.f / (sigma * sigma);
        for (int i = 0; i <= radius; i++)
            kernel[radius + i] = kernel[radius - i] = (float) Math.exp(-i * i * rd);
        for (int i = 0; i < kernel.length; i++)
            s += kernel[i];
        for (int i = 0; i < kernel.length; i++) {
            kernel[i] /= s;      // normalization
            d += kernel[i];
            if (i >= radius)
                kernelDist[i - radius] = d;
        }
    }
    
    
    private static void smooth(float[] inSlice, int vlen, float[] outSlice, float[] kernel, float[] kernelDist)
    {
        int r = kernel.length / 2;
        int n = inSlice.length / vlen;
        for (int m = 0; m < vlen; m++)
            for (int i = 0; i < n; i++) {
                float s = 0;
                if (i < r) {
                    int k = r - i;
                    for (int j = 0; j <= i + r; j++, k++)
                        s += inSlice[j * vlen + m] * kernel[k];
                    outSlice[i * vlen + m] = s / kernelDist[r + i + 1];
                } else if (i < n - r) {
                    int k = i - r;
                    for (int j = 0; j < 2 * r + 1 && k < n; j++, k++)
                        s += inSlice[k * vlen + m] * kernel[j];
                    outSlice[i * vlen + m] = s;
                } else {
                    int k = i - r;
                    for (int j = 0; k < n; j++, k++)
                        s += inSlice[k * vlen + m] * kernel[j];
                    outSlice[i * vlen + m] = s / kernelDist[r + n - i];
                }
            }
    }
    
    
    public class DirectionalArraySmoothingInPlace implements Runnable
    {
        private int direction = 0;
        private int nThreads = 1;
        private int iThread = 0;
        private float[] inSlice;
        private float[] outSlice;
        
        private float[] kernel;
        private float[] kernelDist;
        
        public DirectionalArraySmoothingInPlace(int direction, int[] dims, float[] data, 
                                                float[] kernel, float[] kernelDist,
                                                int nThreads, int iThread)
        {
            this.direction = direction;
            this.nThreads = nThreads;
            this.iThread = iThread;
        }

        @Override
        public void run()
        {
            int start, step, nSlices;
            int nDims = dims.length;

            switch (direction) {
            case 0:
                inSlice = new float[dims[0] * vlen];
                outSlice = new float[dims[0] * vlen];
                nSlices = 1;
                if(nDims > 1)
                    nSlices = dims[1];
                if (nDims == 3)
                    nSlices *= dims[2];
                for (int iSlice = (iThread * nSlices) / nThreads; iSlice < ((iThread + 1) * nSlices) / nThreads; iSlice ++) {
                    System.arraycopy(data, iSlice * dims[0] * vlen , inSlice, 0, inSlice.length);
                    smooth(inSlice, vlen, outSlice, kernel, kernelDist);
                    System.arraycopy(outSlice, 0, data, iSlice * dims[0] * vlen, outSlice.length);
                }
                break;
            case 1:
                step = dims[0];
                inSlice = new float[dims[1] * vlen];
                outSlice = new float[dims[1] * vlen];
                nSlices = dims[0];
                if (nDims == 3)
                    nSlices *= dims[2];
                sliceLoop:
                for (int iSlice = (iThread * nSlices) / nThreads; iSlice < ((iThread + 1) * nSlices) / nThreads; iSlice ++) {
                    int p = (int)(iSlice / dims[0]);
                    int q = (int)(iSlice % dims[0]);
                    if (nDims == 3)
                        start = p * dims[0] * dims[1] + q;
                    else
                        start = iSlice;
                    for (int j = 0; j < dims[1]; j++)
                        try {
                            System.arraycopy(data, (start + j * step) * vlen , inSlice, j * vlen, vlen);
                        } catch (Exception e) {
//                            System.out.printf("%4d %4d %4d %8d %12d  %n%4d      %4d          %12d%n", 
//                                              dims[0], dims[1], dims[2], iSlice, data.length, q, p, start + j * step);
                            continue sliceLoop;
                        }
                    smooth(inSlice, vlen, outSlice, kernel, kernelDist);
                    if (nDims == 3)
                        start = p * dims[0] * dims[1] + q;
                    else
                        start = iSlice;
                    for (int j = 0; j < dims[1]; j++)
                        System.arraycopy(outSlice, j * vlen, data, (start + j * step) * vlen, vlen);
                }
                break;
            case 2:
                inSlice = new float[dims[2] * vlen];
                outSlice = new float[dims[2] * vlen];
                nSlices = dims[0] * dims[1];
                for (int iSlice = (iThread * nSlices) / nThreads; iSlice < ((iThread + 1) * nSlices) / nThreads; iSlice ++) {
                    step = dims[0] * dims[1];
                    for (int j = 0, l = 0; j < dims[2]; j++)
                        System.arraycopy(data, (iSlice + j * step) * vlen , inSlice, j * vlen, vlen);
                    smooth(inSlice, vlen, outSlice, kernel, kernelDist);
                    for (int j = 0; j < dims[2]; j++)
                        System.arraycopy(outSlice, j * vlen, data, (iSlice + j * step) * vlen, vlen);
                }
                break;
            }
        }
        
    }
//    
//    public static final void smoothArray(int[] dims, float[] data, float sigma)
//    {
//        int nThreads = VisNow.availableProcessors();
//        Thread[] workThreads = new Thread[nThreads];
//        for (int direction = 0; direction < dims.length; direction++) {
//            int radius = (int) (4 * sigma);
//            if (radius >= dims[direction] / 2)
//                radius = dims[direction] / 2 - 1;
//            float[] kernel = new float[2 * radius + 1];
//            float[] kernelDist = new float[2 * radius + 1];
//            computeSmoothingKernel(sigma, radius, kernel, kernelDist);
//            for (int iThread = 0; iThread < workThreads.length; iThread++) {
//                workThreads[iThread] = 
//                    new Thread(
//                         new DirectionalArraySmoothingInPlace(direction, dims, data, 
//                                                              kernel, kernelDist, 
//                                                              nThreads, iThread));
//                workThreads[iThread].start();
//            }
//        
//            for (Thread workThread : workThreads)
//                try {
//                    workThread.join();
//                } catch (InterruptedException e) {
//                }
//        }
//    }
//    
//    public static final void anisotropicallySmoothArray(int[] dims, float[] data, float[] sigma)
//    {
//        int nThreads = VisNow.availableProcessors();
//        Thread[] workThreads = new Thread[nThreads];
//        for (int direction = 0; direction < dims.length; direction++) {
//            int radius = (int) (4 * sigma[direction]);
//            if (radius >= dims[direction] / 2)
//                radius = dims[direction] / 2 - 1;
//            float[] kernel = new float[2 * radius + 1];
//            float[] kernelDist = new float[2 * radius + 1];
//            computeSmoothingKernel(sigma[direction], radius, kernel, kernelDist);
//            for (int iThread = 0; iThread < workThreads.length; iThread++) {
//                workThreads[iThread] = 
//                        new Thread(new DirectionalArraySmoothingInPlace(direction, dims, data, 
//                                                                        kernel, kernelDist, 
//                                                                        nThreads, iThread));
//                workThreads[iThread].start();
//            }
//        
//            for (Thread workThread : workThreads)
//                try {
//                    workThread.join();
//                } catch (InterruptedException e) {
//                }
//        }
//    }
    
    private void initChunks()
    {
        long graphFreeMem = Long.MAX_VALUE;
        if (VisNow.hasCudaDevice()) {
            long[] free  = {0};
            long[] total = {0};
            JCuda.cudaMemGetInfo(free, total);
            if (free[0] == 0)
                try {
                    Process pr = Runtime.getRuntime().exec("glxinfo -B");
                    BufferedReader out = new BufferedReader(new InputStreamReader(pr.getInputStream())); 
                    String line;
                    while ((line = out.readLine()) != null) 
                        if (line.trim().startsWith("Currently")) {
                            String[] tokens = line.trim().split(" ");
                            for (String token : tokens) 
                                try {
                                    graphFreeMem = (long) Integer.parseInt(token) * 1024 * 1024;
                                } catch (NumberFormatException e) {
                                }
                            break;
                        }
                    pr.waitFor();
                } catch (IOException | InterruptedException e) {
                }
            else
                graphFreeMem = free[0];
        }
        // due to limited RAM and GPU RAM resources data will be processed in chunks.
        // compute cycle requires 3 float arrays (data, anisotropy, results)
        long chunkSize = Math.min(graphFreeMem, VisNow.getMemoryFree()) / 15;
        int  chunkWidth = (int)(chunkSize / sliceSize) - 2 * margin;
        nChunks = (dims[2] + chunkWidth - 1) / chunkWidth;
        chunks = new SoftReference[nChunks];
        chunkBounds = new int[nChunks][2];
        extendedChunkBounds = new int[nChunks][2];
        for (int iChunk = 0; iChunk < nChunks; iChunk++) {
            extendedChunkBounds[iChunk][0] = chunkBounds[iChunk][0] =  (iChunk      * dims[2]) / nChunks;
            extendedChunkBounds[iChunk][1] = chunkBounds[iChunk][1] = ((iChunk + 1) * dims[2]) / nChunks;
            if (iChunk > 0)
                extendedChunkBounds[iChunk][0] -= margin;
            if (iChunk < nChunks -1)
                extendedChunkBounds[iChunk][1] += margin;
        }
    }

    public int getnChunks() {
        return nChunks;
    }

    public int[][] getChunkBounds() {
        return chunkBounds;
    }
    
    private static float[] getVerticalSmoothedSlice(long start, int n, int skip, LargeArray data, int vlen, float[] kernel, float[] kernelDist)
    {
        float[] in = new float[n];
        float[] out = new float[n];
        long l = start * vlen;
        if (vlen == 1)
            for (int i = 0; i < n; i++, l += skip)
                in[i] = data.getFloat(l);
        else
            for (int i = 0; i < n; i++) {
                l = start + i * skip * vlen;
                float r = 0;
                for (int p = 0; p < vlen; p++, l++) 
                    r += data.getFloat(l) * data.getFloat(l);
                in[i] =  (float)Math.sqrt(r);
            }
        int r = kernel.length / 2;
        for (int i = 0; i < n; i++) {
            float s = 0;
            if (i < r) {
                int k = r - i;
                for (int j = 0; j <= i + r; j++, k++)
                    s += in[j] * kernel[k];
                out[i] = s / kernelDist[r + i + 1];
            } else if (i < n - r) {
                int k = i - r;
                for (int j = 0; j < 2 * r + 1 && k < n; j++, k++)
                    s += in[k] * kernel[j];
                out[i] = s;
            } else {
                int k = i - r;
                for (int j = 0; k < n; j++, k++)
                    s += in[k] * kernel[j];
                out[i] = s / kernelDist[r + n - i];
            }
        }
        return out;
    }
    
    
    private class smoothVertically implements Runnable
    {
        private final int from, to;
        private final int low, up, xlow, xup, m;
        private final float[] kernel, kernelDist;
        private final float[] chunk;

        public smoothVertically(int iChunk, int from, int to, float[] kernel, float[] kernelDist, float[] chunk) {
            this.from = from;
            this.to = to;
            this.kernel = kernel;
            this.kernelDist = kernelDist;
            this.chunk = chunk;
            low = chunkBounds[iChunk][0];
            up  = chunkBounds[iChunk][1];
            xlow = iChunk == 0           ? low : low - margin;
            xup  = iChunk == nChunks - 1 ? up  : up  + margin;
            m = kernel.length / 2;
        }

        @Override
        public void run() {
            if (vlen == 1) {
                long start = low * sliceSize + from;
                for (int i = from; i < to; i++, start++) {
                    for (int j = low; j < up; j++) {
                        int l = Math.max(j - m, xlow);
                        int u = Math.min(j + m, xup);
                        float s = 0;
                        long id = start + (l - j) * sliceSize;
                        for (int k = l; k < u; k++, id += sliceSize) 
                            s  += kernel[k - i + m] * data.getFloat(id);
                        int n = u - l;
                        if (n == 2 * m + 1)
                            chunk[(j - low) * sliceSize + i] = s;
                        else
                            chunk[(j - low) * sliceSize + i] = s / kernelDist[n - m];
                    }
                }
            }
            else {
                long start = low * sliceSize + from;
                for (int i = from; i < to; i++, start++) {
                    for (int j = low; j < up; j++) {
                        int l = Math.max(j - m, xlow);
                        int u = Math.min(j + m, xup);
                        float s = 0;
                        long id = start + (l - j) * sliceSize;
                        for (int k = l; k < u; k++, id += sliceSize) {
                            float r = 0;
                            for (int p = 0; p < vlen; p++) 
                                r += data.getFloat(vlen * id + p) * data.getFloat(vlen * id + p);
                            s  += kernel[k - i + m] * (float)Math.sqrt(r);
                        }
                        int n = u - l;
                        if (n == 2 * m + 1)
                            chunk[(j - low) * sliceSize + i] = s;
                        else
                            chunk[(j - low) * sliceSize + i] = s / kernelDist[n - m];
                    }
                }
            }
        }
    }
    
    private void fillChunk(int iChunk, float[] chunk)
    {
        int low = chunkBounds[iChunk][0];
        int up  = chunkBounds[iChunk][1];
        if (low != 0)
            low -= margin;
        if (up < dims[2] - 1)
            up += margin;
        long start = low * sliceSize;
        switch (type) {
        case NONE:
            if (data instanceof FloatLargeArray && vlen == 1)
                LargeArrayUtils.arraycopy(data, start, chunk, 0, chunk.length);
            else if (vlen == 1)
                for (int j = 0; j < chunk.length; j++)
                    chunk[j] = data.getFloat(start + j);
            else {
                long k = start * vlen;
                for (int j = 0; j < chunk.length; j++) {
                    double r = 0;
                    for (int i = 0; i < vlen; i++, k++) 
                        r += data.getFloat(k) * data.getFloat(k);
                    chunk[j] = (float)Math.sqrt(r);
                }
            }
            break;
        case AVERAGE:
            float[] kernel = new float[2 * radius + 1];
            float[] kernelDist = new float[2 * radius + 1];
            computeSmoothingKernel(sigma, radius, kernel, kernelDist);
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                        new Thread(new smoothVertically(iChunk, (iThread * sliceSize) / nThreads, 
                                                       ((iThread + 1) * sliceSize) / nThreads,           
                                                       kernel, kernelDist, chunk));
                workThreads[iThread].start();
            }
        
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                } catch (InterruptedException e) {
                }
            
       }
    }
    
    public synchronized float[] getChunk(int iChunk)
    {
        float[] chunk = chunks[iChunk].get();
        if (chunk != null)
            return chunk;
        int low = chunkBounds[iChunk][0];
        int up  = chunkBounds[iChunk][1];
        if (low != 0)
            low -= margin;
        if (up < dims[2] - 1)
            up += margin;
        chunk = new float[(up - low) * sliceSize];
        int[] chunkDims = new int[dims.length];
        System.arraycopy(dims, 0, chunkDims, 0, dims.length);
        chunkDims[dims.length - 1] = up - low;
        fillChunk(iChunk, chunk);
        switch (type) {
        case NONE:
            break;
        case AVERAGE:
            
        }
        chunks[iChunk] = new SoftReference<>(chunk);
       
        return chunk;
    }
    
}
