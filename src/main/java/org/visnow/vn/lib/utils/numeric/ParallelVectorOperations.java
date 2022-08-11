
//<editor-fold defaultstate="collapsed" desc=" license ">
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


package org.visnow.vn.lib.utils.numeric;

import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class ParallelVectorOperations 
{
    
    private abstract static class Compute implements Runnable
    {
        protected final int nThreads;
        protected final int iThread;
        protected final long nData;
        protected final int vLen;
        protected final FloatLargeArray in;
        protected final FloatLargeArray out; 
        protected final long start;
        protected final long end;

        public Compute(int nThreads, int iThread, long nData, int vLen, FloatLargeArray in, FloatLargeArray out) 
        {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.nData = nData;
            this.vLen = vLen;
            this.in = in;
            this.out = out;
            start = (iThread       * nData) / nThreads;
            end =   ((iThread + 1) * nData) / nThreads;
        }

    }

    private static class VectorNormsPart extends Compute
    { 
        public VectorNormsPart(int nThreads, int iThread, long nData, int vLen, FloatLargeArray in, FloatLargeArray out)
        {
            super(nThreads, iThread, nData, vLen, in, out);
        }
        
        @Override
        public void run()
        {
            for (long k = start, l = start * vLen; k < end; k++) {
                double s = 0;
                for (int m = 0; m < vLen; m++, l++)
                    s += in.getFloat(l) * in.getFloat(l);
                out.setFloat(k,(float)Math.sqrt(s));
            }
        }
    }
    
    public static final FloatLargeArray vectorNorms(int vLen, FloatLargeArray in, FloatLargeArray out)
    {
        long nData = in.length() / vLen;
        if (in.length() != nData * vLen)
            return null;
        if (out == null || out.length() != nData)
            out = new FloatLargeArray(nData);
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new VectorNormsPart(nThreads, iThread, nData, vLen, in, out));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        return out;
    }

    private static class VectorNormalizePart extends Compute
    { 
        private final FloatLargeArray inNorm;
        
        public VectorNormalizePart(int nThreads, int iThread, long nData, int vLen, FloatLargeArray in, FloatLargeArray inNorm, FloatLargeArray out)
        {
            super(nThreads, iThread, nData, vLen, in, out);
            this.inNorm = inNorm;
        }
        
        public VectorNormalizePart(int nThreads, int iThread, long nData, int vLen, FloatLargeArray in, FloatLargeArray out)
        {
            super(nThreads, iThread, nData, vLen, in, out);
            this.inNorm = null;
        }
        
        @Override
        public void run()
        {
            if (inNorm != null)
                for (long k = start, l = start * vLen; k < end; k++)
                    for (int m = 0; m < vLen; m++, l++)
                        out.setFloat(l, in.getFloat(l) / inNorm.getFloat(k));
            else
                for (long k = start, l = start * vLen; k < end; k++) {
                    double s = 0;
                    for (int m = 0; m < vLen; m++, l++)
                        s += in.getFloat(l) * in.getFloat(l);
                    s = 1 / (float)Math.sqrt(s);
                    l -= vLen;
                    for (int m = 0; m < vLen; m++, l++)
                        out.setFloat(l, in.getFloat(l) / (float)s);
                }
        }
    }
    
    public static final FloatLargeArray vectorNormalize(int vLen, FloatLargeArray in, FloatLargeArray out)
    {
        long nData = in.length() / vLen;
        if (in.length() != nData * vLen)
            return null;
        if (out == null || out.length() != nData * vLen)
            out = new FloatLargeArray(nData * vLen);
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new VectorNormalizePart(nThreads, iThread, nData, vLen, in, out));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        return out;
    }

    public static final FloatLargeArray vectorNormalize(int vLen, FloatLargeArray in, FloatLargeArray inNorm, FloatLargeArray out)
    {
        long nData = in.length() / vLen;
        if (in.length() != nData * vLen)
            return null;
        if (inNorm.length() != nData)
            inNorm = null;
        if (out == null || out.length() != nData * vLen)
            out = new FloatLargeArray(nData * vLen);
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new VectorNormalizePart(nThreads, iThread, nData, vLen, in, inNorm, out));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        return out;
    }

    private ParallelVectorOperations() {}
}
