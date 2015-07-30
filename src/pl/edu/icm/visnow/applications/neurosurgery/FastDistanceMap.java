//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
package pl.edu.icm.visnow.applications.neurosurgery;


/**
 * @author Bartosz Borucki (babor@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 * 08 May 2014
 */
public class FastDistanceMap
{
    public static float[] computeDistanceMap(byte[] start, int[] dims, float maxR)
    {
        return computeDistanceMap(start, dims, maxR, Runtime.getRuntime().availableProcessors());
    }
    
    public static float[] computeDistanceMap(byte[] start, int[] dims, float maxR, int nThreads)
    {
        int[] raw = null;
        switch (dims.length) {
            case 3:
                raw = separable_distance3D(start, dims, maxR, nThreads);
                break;
            case 2:
                raw = separable_distance2D(start, dims, maxR, nThreads);
                break;
            case 1:
                raw = separable_distance1D(start, dims, maxR);
                break;
        }
        if (raw == null)
            return null;
        float[] out = new float[start.length];
        for (int i = 0; i < out.length; i++) 
            out[i] = (float)Math.sqrt(raw[i]);
        return out;
    }
    
    public static boolean[] dilate(byte[] start, int[] dims, float maxR, int nThreads)
    {
        int[] raw = null;
        switch (dims.length) {
            case 3:
                raw = separable_distance3D(start, dims, maxR, nThreads);
                break;
            case 2:
                raw = separable_distance2D(start, dims, maxR, nThreads);
                break;
            case 1:
                raw = separable_distance1D(start, dims, maxR);
                break;
        }
        if (raw == null)
            return null;
        boolean[] out = new boolean[start.length];
        int maxRSq = Integer.MAX_VALUE;
        if (maxR > 0)
            maxRSq = (int)(maxR * maxR + .5);
        for (int i = 0; i < out.length; i++) 
            out[i] = raw[i] < maxRSq;
        return out;
    }
    
    private static int[] separable_distance1D(byte[] start, int[] dims, float maxR)
    {
        int maxRSq = Integer.MAX_VALUE;
        if (maxR > 0)
            maxRSq = (int)(maxR * maxR + .5);
        
        int[] out = new int[start.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = maxRSq;
        }

        int pi = -1;
        //go to first point from left
        for (int i = 0; i < dims[0]; i++) {
            if (start[i] == 0)
                continue;
            pi = i;
            out[i] = 0;
            break;
        }

        if (pi == -1) //nothing in this col
            return out;

        //continue counting
        for (int i = pi + 1; i < dims[0]; i++) {
            if (start[i] != 0) {
                pi = i;
                out[i] = 0;
                continue;
            }
            out[i] = i - pi;
        }

        //pi is last point, now go back
        int tmp;
        for (int i = pi - 1; i >= 0; i--) {
            if (start[i] != 0) {
                pi = i;
                continue;
            }
            tmp = pi - i;
            if (tmp < out[i])
                out[i] = tmp;
        }
        return out;
    }
    
    private static int[] separable_distance2D(byte[] start, int[] dims, float maxR, int nThreads)
    {
        int maxRSq = Integer.MAX_VALUE;
        if (maxR > 0)
            maxRSq = (int)(maxR * maxR + .5);
        int[] iOut = new int[start.length];
        for (int i = 0; i < iOut.length; i++) {
            iOut[i] = maxRSq;
        }
        int[] cols = new int[start.length];
        for (int i = 0; i < cols.length; i++) {
            cols[i] = maxRSq;
        }

        Thread[] workers = new Thread[nThreads];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new SeparableDistance2DColumnsWorker(i, nThreads, dims, start, cols);
            workers[i].start();
        }
        try {
            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InterruptedException ex) {
        }

        for (int i = 0; i < workers.length; i++) {
            workers[i] = new SeparableDistance2DWorker(i, nThreads, dims, cols, iOut);
            workers[i].start();
        }
        try {
            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InterruptedException ex) {
        }
        return iOut;
    }

    private static class SeparableDistance2DColumnsWorker extends Thread
    {

        int iThread;
        int nThreads;
        int[] dims;
        byte[] start;
        int[] cols;
        
        public SeparableDistance2DColumnsWorker(int iThread, int nThreads, int[] dims, byte[] start, int[] cols)
        {
            this.iThread = iThread;
            this.nThreads = nThreads;
            this.dims = dims;
            this.start = start;
            this.cols = cols;
        }

        @Override
        public void run()
        {
            //find distances in columns
            int off, pj;
            for (int i = iThread; i < dims[0]; i += nThreads) {
                //search i-th column
                pj = -1;
                //go to first point from left
                for (int j = 0; j < dims[1]; j++) {
                    off = j * dims[0] + i;
                    if (start[off] == 0)
                        continue;
                    pj = j;
                    cols[off] = 0;
                    break;
                }

                if (pj == -1) //nothing in this col
                    continue;

                //continue counting
                for (int j = pj + 1; j < dims[1]; j++) {
                    off = j * dims[0] + i;
                    if (start[off] != 0) {
                        pj = j;
                        cols[off] = 0;
                        continue;
                    }
                    cols[off] = (j - pj)*(j - pj);
                }

                //pj is last point, now go back
                int tmp;
                for (int j = pj - 1; j >= 0; j--) {
                    off = j * dims[0] + i;
                    if (start[off] != 0) {
                        pj = j;
                        continue;
                    }
                    tmp = (pj - j)*(pj - j);
                    if (tmp < cols[off])
                        cols[off] = tmp;
                }
            }

        }

    }

    private static class SeparableDistance2DWorker extends Thread
    {

        int iThread;
        int nThreads;
        int[] dims;
        int[] cols;
        int[] iOut;

        public SeparableDistance2DWorker(int iThread, int nThreads, int[] dims, int[] cols, int[] iOut)
        {
            this.iThread = iThread;
            this.nThreads = nThreads;
            this.dims = dims;
            this.cols = cols;
            this.iOut = iOut;
        }

        @Override
        public void run()
        {
            //find distances in rows
            int off;
            int off_up, off_dn, ii_up, ii_dn, didimax, di, didi;
            for (int j = iThread; j < dims[1]; j += nThreads) {
                for (int i = 0; i < dims[0]; i++) {
                    off = j * dims[0] + i;
                    if (cols[off] == 0) {
                        iOut[off] = 0;
                        continue;
                    }

                    if (cols[off] == Integer.MAX_VALUE) {
                        didimax = dims[0]*dims[0];
                    } else {
                        iOut[off] = cols[off];
                        didimax = cols[off];
                    }

                    di = 1;
                    didi = 1;
                    while(didi < didimax) {
                        ii_up = i + di;
                        ii_dn = i - di;

                        if (ii_up < dims[0]) {
                            off_up = j * dims[0] + ii_up;
                            if (cols[off_up] == 0 && didi < iOut[off]) {
                                iOut[off] = didi;
                                break;
                            } else if (cols[off_up] != Integer.MAX_VALUE) {
                                didimax = didi + cols[off_up];
                                if (didimax < iOut[off])
                                    iOut[off] = didimax;
                            }
                        }

                        if (ii_dn >= 0) {
                            off_dn = j * dims[0] + ii_dn;
                            if (cols[off_dn] == 0 && didi < iOut[off]) {
                                iOut[off] = didi;
                                break;
                            } else if (cols[off_dn] != Integer.MAX_VALUE) {
                                didimax = didi + cols[off_dn];
                                if (didimax < iOut[off])
                                    iOut[off] = didimax;
                            }
                        }
                        
                        di++;
                        didi = di*di;
                    }
                }
            }
        }
    }

    private static int[] separable_distance3D(byte[] start, int[] dims, float maxR, int nThreads)
    {
        int maxRSq = Integer.MAX_VALUE;
        if (maxR > 0)
            maxRSq = (int)(maxR * maxR + .5);
        int[] iOut = new int[start.length];
        for (int i = 0; i < iOut.length; i++) {
            iOut[i] = maxRSq;
        }
        int[] slices = new int[start.length];
        for (int i = 0; i < slices.length; i++) {
            slices[i] = maxRSq;
        }
        
        Thread[] workers = new Thread[nThreads];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new SeparableDistance3DSliceWorker(i, nThreads, dims, start, slices);
            workers[i].start();
        }
        try {
            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InterruptedException ex) {
        }

        for (int i = 0; i < workers.length; i++) {
            workers[i] = new SeparableDistance3DWorker(i, nThreads, dims, slices, iOut);
            workers[i].start();
        }
        try {
            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InterruptedException ex) {
        }
        return iOut;
    }

    private static class SeparableDistance3DSliceWorker extends Thread
    {

        int iThread;
        int nThreads;
        int[] dims;
        byte[] start;
        int[] slices;

        public SeparableDistance3DSliceWorker(int iThread, int nThreads, int[] dims, byte[] start, int[] slices)
        {
            this.iThread = iThread;
            this.nThreads = nThreads;
            this.dims = dims;
            this.start = start;
            this.slices = slices;
        }

        @Override
        public void run()
        {
            int d10 = dims[0] * dims[1];
            int[] cols = new int[d10];
            int tmp;
            
            for (int k = iThread; k < dims[2]; k+=nThreads) {
                
                for (int i = 0; i < cols.length; i++) {
                    cols[i] = Integer.MAX_VALUE;
                }

                //find distances in columns
                int off, pj, coff;
                for (int i = 0; i < dims[0]; i++) {
                    //search i-th column
                    pj = -1;
                    //go to first point from left
                    for (int j = 0; j < dims[1]; j++) {
                        coff = j * dims[0] + i;
                        off = k * d10 + coff;
                        if (start[off] == 0)
                            continue;
                        pj = j;
                        cols[coff] = 0;
                        break;
                    }

                    if (pj == -1) //nothing in this col
                        continue;

                    //continue counting
                    for (int j = pj + 1; j < dims[1]; j++) {
                        coff = j * dims[0] + i;
                        off = k * d10 + coff;
                        if (start[off] != 0) {
                            pj = j;
                            cols[coff] = 0;
                            continue;
                        }
                        cols[coff] = (j-pj)*(j-pj);
                    }

                    //pj is last point, now go back
                    for (int j = pj - 1; j >= 0; j--) {
                        coff = j * dims[0] + i;
                        off = k * d10 + coff;
                        if (start[off] != 0) {
                            pj = j;
                            continue;
                        }
                        tmp = (pj - j)*(pj - j);
                        if (tmp < cols[coff])
                            cols[coff] = tmp;
                    }
                }

                //find distances in rows
                int ii_up, ii_dn, didimax, coff_up, coff_dn;
                int di, didi;
                for (int j = 0; j < dims[1]; j++) {
                    for (int i = 0; i < dims[0]; i++) {
                        coff = j * dims[0] + i;
                        off = k * d10 + coff;
                        if (cols[coff] == 0) {
                            slices[off] = 0;
                            continue;
                        }

                        if (cols[coff] == Integer.MAX_VALUE) {
                            didimax = dims[0]*dims[0];
                        } else {
                            slices[off] = cols[coff];
                            didimax = cols[coff];
                        }

                        di = 1;
                        didi = 1;
                        while(didi < didimax) {
                            ii_up = i + di;
                            ii_dn = i - di;

                            if (ii_up < dims[0]) {
                                coff_up = j * dims[0] + ii_up;
                                if (cols[coff_up] == 0 && didi < slices[off]) {
                                    slices[off] = didi;
                                    break;
                                } else if (cols[coff_up] != Integer.MAX_VALUE) {
                                    didimax = didi + cols[coff_up];
                                    if (didimax < slices[off])
                                        slices[off] = didimax;
                                }
                            }

                            if (ii_dn >= 0) {
                                coff_dn = j * dims[0] + ii_dn;
                                if (cols[coff_dn] == 0 && didi < slices[off]) {
                                    slices[off] = didi;
                                    break;
                                } else if (cols[coff_dn] != Integer.MAX_VALUE) {
                                    didimax = didi + cols[coff_dn];
                                    if (didimax < slices[off])
                                        slices[off] = didimax;
                                }
                            }                            
                            
                            di++;
                            didi = di*di;                            
                        } //end didi while
                    }
                }
            }
        }
        
        
    }

    private static class SeparableDistance3DWorker extends Thread
    {

        int iThread;
        int nThreads;
        int[] dims;
        int[] slices;
        int[] iOut;

        public SeparableDistance3DWorker(int iThread, int nThreads, int[] dims, int[] slices, int[] iOut)
        {
            this.iThread = iThread;
            this.nThreads = nThreads;
            this.dims = dims;
            this.slices = slices;
            this.iOut = iOut;
        }

        @Override
        public void run()
        {
            int d10 = dims[0] * dims[1];
            int off, off_up, off_dn, kk_up, kk_dn, dkdkmax, dk, dkdk;
            
            for (int k = iThread; k < dims[2]; k+=nThreads) {                
                for (int j = 0; j < dims[1]; j++) {
                    for (int i = 0; i < dims[0]; i++) {

                        off = k * d10 + j * dims[0] + i;
                        if (slices[off] == 0) {
                            iOut[off] = 0;
                            continue;
                        }

                        if (slices[off] == Integer.MAX_VALUE) {
                            dkdkmax = dims[2]*dims[2];
                        } else {
                            iOut[off] = slices[off];
                            dkdkmax = slices[off];
                        }

                        dk=1;
                        dkdk = 1;
                        while(dkdk < dkdkmax) {
                            kk_up = k + dk;
                            kk_dn = k - dk;

                            if (kk_up < dims[2]) {
                                off_up = kk_up * d10 + j * dims[0] + i;
                                if (slices[off_up] == 0 && dkdk < iOut[off]) {
                                    iOut[off] = dkdk;
                                    break;
                                } else if (slices[off_up] != Integer.MAX_VALUE) {
                                    dkdkmax = dkdk + slices[off_up];
                                    if (dkdkmax < iOut[off])
                                        iOut[off] = dkdkmax;
                                }
                            }

                            if (kk_dn >= 0) {
                                off_dn = kk_dn * d10 + j * dims[0] + i;
                                if (slices[off_dn] == 0 && dkdk < iOut[off]) {
                                    iOut[off] = dkdk;
                                    break;
                                } else if (slices[off_dn] != Integer.MAX_VALUE) {
                                    dkdkmax = dkdk + slices[off_dn];
                                    if (dkdkmax < iOut[off])
                                        iOut[off] = dkdkmax;
                                }
                            }

                            dk++;
                            dkdk = dk*dk;
                        }
                    }
                }
            }
        }
    }
    
}
