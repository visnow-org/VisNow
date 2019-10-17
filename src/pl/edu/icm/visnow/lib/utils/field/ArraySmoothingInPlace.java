///<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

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
 aint with GNU Classpath; see the file COPYING.  If not, write to the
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

package pl.edu.icm.visnow.lib.utils.field;

import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski
 * <p>
 * University of Warsaw, ICM
 */
public class ArraySmoothingInPlace
{
    
    private static void computeSmoothingKernel(float sigma, int radius, float[] kernel, float[] kernelDist)
    {
        kernel = new float[2 * radius + 1];
        kernelDist = new float[2 * radius + 1];
        float s = 0;
        float rd = 4.f / (sigma * sigma);
        for (int i = 0; i <= radius; i++)
            kernel[radius + i] = kernel[radius - i] = (float) exp(-i * i * rd);
        for (int i = 0; i < kernel.length; i++)
            s += kernel[i];
        s = 1 / s;
        for (int i = 0; i < kernel.length; i++) {
            kernel[i] *= s;
            if (i == 0)
                kernelDist[i] = 0;
            else
                kernelDist[i] = kernelDist[i - 1] + kernel[i - 1];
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
    
    public static class DirectionalArraySmoothingInPlace implements Runnable
    {
        private final int[] dims;
        private final float[] data;
        private final int vlen;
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
            this.dims = dims;
            this.data = data;
            this.direction = direction;
            this.nThreads = nThreads;
            this.iThread = iThread;
            int nData = dims[0];
            for (int i = 1; i < dims.length; i++)
                nData *= dims[i];
            vlen = (int)(data.length / nData);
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
                            System.out.printf("%4d %4d %4d %8d %12d  %n%4d      %4d          %12d%n", 
                                              dims[0], dims[1], dims[2], iSlice, data.length, q, p, start + j * step);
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
    private transient FloatValueModificationListener statusListener = null;

    public void addFloatValueModificationListener(FloatValueModificationListener listener)
    {
        if (statusListener == null)
            this.statusListener = listener;
        else
            System.out.println("" + this + ": only one status listener can be added");
    }

    private void fireStatusChanged(float status)
    {
        FloatValueModificationEvent e = new FloatValueModificationEvent(this, status, true);
        if (statusListener != null)
            statusListener.floatValueChanged(e);
    }
    
    public static final void smoothArray(int[] dims, float[] data, float sigma)
    {
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int direction = 0; direction < dims.length; direction++) {
            int radius = (int) (4 * sigma);
            if (radius >= dims[direction] / 2)
                radius = dims[direction] / 2 - 1;
            float[] kernel = new float[2 * radius + 1];
            float[] kernelDist = new float[2 * radius + 1];
            computeSmoothingKernel(sigma, radius, kernel, kernelDist);
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                    new Thread(
                         new DirectionalArraySmoothingInPlace(direction, dims, data, 
                                                              kernel, kernelDist, 
                                                              nThreads, iThread));
                workThreads[iThread].start();
            }
        
            for (Thread workThread : workThreads)
                try {
                    workThread.join();
                } catch (InterruptedException e) {
                }
        }
    }
    
    public static final void anisotropicallySmoothArray(int[] dims, float[] data, float[] sigma)
    {
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int direction = 0; direction < dims.length; direction++) {
            int radius = (int) (4 * sigma[direction]);
            if (radius >= dims[direction] / 2)
                radius = dims[direction] / 2 - 1;
            float[] kernel = new float[2 * radius + 1];
            float[] kernelDist = new float[2 * radius + 1];
            computeSmoothingKernel(sigma[direction], radius, kernel, kernelDist);
            for (int iThread = 0; iThread < workThreads.length; iThread++) {
                workThreads[iThread] = 
                        new Thread(new DirectionalArraySmoothingInPlace(direction, dims, data, 
                                                                        kernel, kernelDist, 
                                                                        nThreads, iThread));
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
