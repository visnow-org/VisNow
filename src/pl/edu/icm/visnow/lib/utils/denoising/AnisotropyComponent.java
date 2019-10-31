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
import pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.Method;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class AnisotropyComponent
{
    public static enum Status         {EMPTY, PRESMOOTHED, FINISHED};
    public boolean                    active = true;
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
    
    private static void computeSmoothingKernel(float sigma, int radius, float[] kernel)
    {
        float s = 0;
        float rd = 4.f / (sigma * sigma);
        for (int i = 0; i <= radius; i++)
            kernel[radius + i] = kernel[radius - i] = (float) Math.exp(-i * i * rd);
        for (int i = 0; i < kernel.length; i++)
            s += kernel[i];
        for (int i = 0; i < kernel.length; i++) {
            kernel[i] /= s;   
            System.out.printf("%5.3f ", kernel[i]);
        }
        System.out.println("");
    }
    
    private static float computeSingleScalar(int n, float[] inSlice, int r, int i, float[] kernel)
    {
        float s = 0, s0 = 0;
        if (i < r) {
            for (int j = 0, k = r - i; j <= i + r; j++, k++) {
                s += inSlice[j] * kernel[k];
                s0 += kernel[k];
            }
            return s / s0;
        } 
        else if (i < n - r) {
            for (int j = 0, k = i - r; j < 2 * r + 1 && k < n; j++, k++)
                s += inSlice[k] * kernel[j];
            return s;
        } 
        else {
            for (int j = i - r, k = 0; j < n; j++, k++) {
                s += inSlice[j] * kernel[k];
                s0 += kernel[k];
            }
            return s / s0;
        } 
    }
    
    private static float[] smoothScalar(float[] inSlice, int low, int up, float[] kernel)
    {
        float[] outSlice = new float[up - low];
        int r = kernel.length / 2;
        int n = inSlice.length;
        for (int i = low; i < up; i++) 
            outSlice[i - low] = computeSingleScalar(n, inSlice, r, i, kernel);
        return outSlice;
    }
    
    private float[] getScalarLine(long start, int n)
    {
        float[] slice = new float[n];
        if (vlen == 1)
            for (int i = 0; i < n; i++)
                slice[i] = data.getFloat(start + i * sliceSize);
        else
            for (int i = 0; i < n; i++) {
                double r = 0;
                for (int j = 0; j < vlen; j++) 
                    r += data.getFloat((start + i * sliceSize) * vlen + j) *
                         data.getFloat((start + i * sliceSize) * vlen + j);
                slice[i] = (float)Math.sqrt(r);
            }
        return slice;
    }
    
    public class DirectionalArraySmoothingInPlace implements Runnable
    {
        private final int direction;
        private final int[] dims;
        private final int nThreads;
        private final int iThread;
        private float[] inSlice;
        private float[] outSlice;
        private final float[] data;
        private final float[] kernel;
        
        public DirectionalArraySmoothingInPlace(int direction,  int[] dims, float[] data, 
                                                float[] kernel, int nThreads, int iThread)
        {
            this.direction  = direction;
            this.dims       = dims;
            this.nThreads   = nThreads;
            this.iThread    = iThread;
            this.data       = data;
            this.kernel     = kernel;
        }

        @Override
        public void run()
        {
            int start, step, nSlices;
            int nDims = dims.length;

            switch (direction) {
            case 0:
                inSlice = new float[dims[0]];
                nSlices = 1;
                if(nDims > 1)
                    nSlices = dims[1];
                if (nDims == 3)
                    nSlices *= dims[2];
                for (int iSlice = (iThread * nSlices) / nThreads; iSlice < ((iThread + 1) * nSlices) / nThreads; iSlice ++) {
                    System.arraycopy(data, iSlice * dims[0] , inSlice, 0, inSlice.length);
                    outSlice = smoothScalar(inSlice, 0, dims[0], kernel);
                    System.arraycopy(outSlice, 0, data, iSlice * dims[0], outSlice.length);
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
                        inSlice[j] = data[start + j * step];
                    outSlice = smoothScalar(inSlice, 0, dims[1], kernel);
                    if (nDims == 3)
                        start = p * dims[0] * dims[1] + q;
                    else
                        start = iSlice;
                    for (int j = 0; j < dims[1]; j++)
                        data[start + j * step] = outSlice[j];
                }
                break;
            }
        }
        
    }
    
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

    public int[][] getExtendedChunkBounds() {
        return extendedChunkBounds;
    }
    
    private class smoothVertically implements Runnable
    {
        private final int from, to;
        private final int low, up, xlow, xup, m;
        private final float[] kernel;
        private final float[] chunk;

        public smoothVertically(int iChunk, int from, int to, float[] kernel, float[] chunk) {
            this.from = from;
            this.to = to;
            this.kernel = kernel;
            this.chunk = chunk;
            low = extendedChunkBounds[iChunk][0];
            up  = extendedChunkBounds[iChunk][1];
            m = kernel.length / 2;
            xlow = Math.max(low - m, 0);
            xup  = Math.min(up + m, dims[dims.length - 1]);
        }

        @Override
        public void run() {
            
            long start = xlow * sliceSize + from;
            for (int i = from; i < to; i++, start++) {
                float[] inVLine = getScalarLine(start, xup - xlow);
                float[] outVLine = smoothScalar(inVLine, low - xlow, up - xlow, kernel);
                for (int j = 0, k = i; j < up - low; j++, k += sliceSize)
                    chunk[k] = outVLine[j];
            }
        }
    }
    
    private void fillChunk(int iChunk, float[] chunk)
    {
        int low = extendedChunkBounds[iChunk][0];
        int up  = extendedChunkBounds[iChunk][1];
        int[] chunkDims = new int[dims.length];
        for (int i = 0; i < chunkDims.length - 1; i++) 
            chunkDims[i] = dims[i];
        chunkDims[chunkDims.length - 1] = up - low;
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
            float[] kernelDist = new float[radius + 2];
            computeSmoothingKernel(sigma / cellDims[dims.length - 1] , radius, kernel);
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                        new Thread(new smoothVertically(iChunk, (iThread * sliceSize) / nThreads, 
                                                       ((iThread + 1) * sliceSize) / nThreads,           
                                                       kernel, chunk));
                workThreads[iThread].start();
            }
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                } catch (InterruptedException e) {
                }
            for (int direction = 0; direction < dims.length - 1; direction++) {
                int r = Math.max((int)(2 * sigma / cellDims[direction]), 1);
                kernel = new float[2 * r + 1];
                kernelDist = new float[r + 2];
                computeSmoothingKernel(sigma / cellDims[direction], r, kernel);
                workThreads = new Thread[nThreads];
                for (int iThread = 0; iThread < workThreads.length; iThread++) {
                    workThreads[iThread] = 
                            new Thread(new DirectionalArraySmoothingInPlace(direction, chunkDims, chunk, 
                                                                            kernel, nThreads, iThread));
                    workThreads[iThread].start();
                }
                for (Thread workThread : workThreads)
                    try {
                        workThread.join();
                    } catch (InterruptedException e) {
                    }
            }
       }
    }
    
    public synchronized float[] getChunk(int iChunk)
    {
        if (chunks[iChunk] != null && chunks[iChunk].get() != null)
            return chunks[iChunk].get();
        int low = chunkBounds[iChunk][0];
        int up  = chunkBounds[iChunk][1];
        if (low != 0)
            low -= margin;
        if (up < dims[2] - 1)
            up += margin;
        float[] chunk = new float[(up - low) * sliceSize];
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
    
    public synchronized void clearChunks()
    {
        for (int i = 0; i < nChunks; i++)
            chunks[i] = null;
    }
    
}
