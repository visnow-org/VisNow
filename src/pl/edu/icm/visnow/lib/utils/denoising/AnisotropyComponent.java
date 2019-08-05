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
import pl.edu.icm.visnow.lib.utils.field.DirectionalArraySmoothingInPlace;
import pl.edu.icm.visnow.lib.utils.field.DirectionalLargeArraySmoothingInPlace;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class AnisotropyComponent
{
    public static enum AnisotropyType {NO_PRESMOOTH, AVERAGE, MEDIAN};
    
    public final int            radius;
    public final int[]          dims;
    public final int            vlen;
    public final LargeArray     data;
    public final AnisotropyType type;
    private final float         sigma;
    private final int sliceSize;
    private SoftReference<float[]>[] chunks;
    private int nChunks;

    public AnisotropyComponent(int radius, int[] dims, int vlen, LargeArray data, AnisotropyType type, float sigma)
    {
        this.radius = radius;
        this.dims   = dims;
        this.vlen   = vlen;
        this.data   = data;
        this.type   = type;
        sliceSize   = vlen * dims[0] * dims[1];
        this.sigma  = sigma;
        initChunks();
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
                }catch (IOException | InterruptedException e) {
                }
            else
                graphFreeMem = free[0];
        }
        // due to limited RAM and GPU RAM resources data will be processed in chunks.
        // compute cycle requires 3 float arrays (data, anisotropy, results)
        long chunkSize = Math.min(graphFreeMem / 15, VisNow.getMemoryFree() / 15);
        int  chunkWidth = (int)(chunkSize / sliceSize);
        nChunks = (dims[2] + chunkWidth - 1) / chunkWidth;
        chunks = new SoftReference[nChunks];
    }
    
    public float[] getChunk(int iChunk)
    {
        float[] chunk = chunks[iChunk].get();
        if (chunk != null)
            return chunk;
        int low = (iChunk       * dims[2]) / nChunks;
        int up  = ((iChunk + 1) * dims[2]) / nChunks;
        chunk = new float[(up - low) * sliceSize];
        long start = low * sliceSize;
        if (data instanceof FloatLargeArray)
            LargeArrayUtils.arraycopy(data, start, chunk, 0, chunk.length);
        else
            for (int j = 0; j < chunk.length; j++)
                chunk[j] = data.getFloat(start + j);
        switch (type) {
        case NO_PRESMOOTH:
            break;
        case AVERAGE:
            int nThreads = VisNow.availableProcessors();
            Thread[] workThreads = new Thread[nThreads];
            for (int iDir = 0; iDir < 3; iDir++) {
                for (int iThread = 0; iThread < workThreads.length; iThread++) {
                    workThreads[iThread]
                            = new Thread(new DirectionalArraySmoothingInPlace(iDir, dims, chunk, sigma, nThreads, iThread));
                    workThreads[iThread].start();
                }
                for (Thread workThread : workThreads)
                    try {
                        workThread.join();
                    } catch (InterruptedException e) {
                    }
            }
        }
        chunks[iChunk] = new SoftReference<>(chunk);
        return chunk;
    }
}
