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
import pl.edu.icm.visnow.lib.utils.field.ArraySmoothingInPlace;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class AnisotropyComponent
{
    public static enum AnisotropyType {NO_PRESMOOTH, AVERAGE, MEDIAN};
    
    public final int            radius;
    public final int            margin;
    public final int[]          dims;
    public final int            vlen;
    public final LargeArray     data;
    public final AnisotropyType type;
    private final float         sigma;
    private final int sliceSize;
    private SoftReference<float[]>[] chunks;
    private int[][] chunkBounds;
    private int nChunks;

    public AnisotropyComponent(int radius, int margin, int[] dims, int vlen, LargeArray data, AnisotropyType type, float sigma)
    {
        this.radius = radius;
        this.margin = margin;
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
        long chunkSize = Math.min(graphFreeMem, VisNow.getMemoryFree()) / 15;
        int  chunkWidth = (int)(chunkSize / sliceSize) - 2 * margin;
        nChunks = (dims[2] + chunkWidth - 1) / chunkWidth;
        chunks = new SoftReference[nChunks];
        chunkBounds = new int[nChunks][2];
        for (int iChunk = 0; iChunk < nChunks; iChunk++) {
            chunkBounds[iChunk][0] =  (iChunk       * dims[2]) / nChunks;
            chunkBounds[iChunk][1] =  ((iChunk + 1) * dims[2]) / nChunks;
        }
    }

    public int getnChunks() {
        return nChunks;
    }

    public int[][] getChunkBounds() {
        return chunkBounds;
    }
    
    public float[] getChunk(int iChunk)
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
        System.arraycopy(dims, 0, chunkDims, 0, 3);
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
            ArraySmoothingInPlace.smoothArray(chunkDims, chunk, sigma);
        }
        chunks[iChunk] = new SoftReference<>(chunk);
        return chunk;
    }
    
    public static void main(String[] args)
    {
        int[] dims = {2000,2000,2000};
        long n = 1;
        for (int i = 0; i < dims.length; i++)
            n *= dims[i];
        FloatLargeArray data = new FloatLargeArray(n);
        AnisotropyComponent cmp = new AnisotropyComponent(5, 10, dims, 1, data, AnisotropyType.AVERAGE, 3.f);
        cmp.initChunks();
        System.out.println(""+cmp.getnChunks());
        for (int i = 0; i < cmp.getnChunks(); i++) 
            System.out.printf("%5d %5d %n", cmp.getChunkBounds()[i][0], cmp.getChunkBounds()[i][1]);
    }
    
}
