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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.field;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import static org.apache.commons.math3.util.FastMath.min;
import static org.apache.commons.math3.util.FastMath.sqrt;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;

/**
 *
 * @author know
 */
public class AverageVectorLength {
    
    public static double compute(LogicLargeArray pmask, DataArray vData)
    {
        final int vlen = vData.getVectorLength();
        final LogicLargeArray mask = pmask;
        double meanv = 0;
        Future<?>[] futures;
        int nthreads = ConcurrencyUtils.getNumberOfThreads();

        final LargeArray dta = vData.getRawArray();
        final long length = dta.length() / vlen;
        nthreads = (int) min(nthreads, length);
        futures = new Future[nthreads];
        for (int j = 0; j < nthreads; j++) {
            final long firstIdx = (j * length) / nthreads;
            final long lastIdx = ((j + 1) * length) / nthreads;
            futures[j] = ConcurrencyUtils.submit(new Callable<double[]>()
            {
                @Override
                public double[] call() throws Exception
                {
                    double mean2 = 0;
                    long l = 0;
                    for (long i = firstIdx; i < lastIdx; i ++) 
                        if (mask.get(i) != 0) {
                            double v = 0;
                            for (int j = 0; j < vlen; j++)
                                v += dta.getDouble(vlen * i + j) * dta.getDouble(vlen * i + j);
                            if (v > 0) {
                                mean2 += v;
                                l += 1;
                            }
                    }
                    return new double[]{mean2, (double) l};
                }
            });
        }
        double len = 0;
        try {
            for (int j = 0; j < nthreads; j++) {
                double[] res = (double[]) futures[j].get();
                meanv += res[0];
                len += res[1];
            }
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException(ex);
        }
        return sqrt(meanv / len);
    }

    public static double compute(DataArray vData)
    {
        final int vlen = vData.getVectorLength();
        double meanv = 0;
        Future<?>[] futures;
        int nthreads = ConcurrencyUtils.getNumberOfThreads();

        final LargeArray dta = vData.getRawArray();
        final long length = dta.length() / vlen;
        nthreads = (int) min(nthreads, length);
        futures = new Future[nthreads];
        for (int j = 0; j < nthreads; j++) {
            final long firstIdx = (j * length) / nthreads;
            final long lastIdx = ((j + 1) * length) / nthreads;
            futures[j] = ConcurrencyUtils.submit(new Callable<double[]>()
            {
                @Override
                public double[] call() throws Exception
                {
                    double mean2 = 0;
                    long l = 0;
                    for (long i = firstIdx; i < lastIdx; i ++) {
                        double v = 0;
                        for (int j = 0; j < vlen; j++)
                            v += dta.getDouble(vlen * i + j) * dta.getDouble(vlen * i + j);
                        if (v > 0) {
                            mean2 += v;
                            l += 1;
                        }
                    }
                    return new double[]{mean2, (double) l};
                }
            });
        }
        double len = 0;
        try {
            for (int j = 0; j < nthreads; j++) {
                double[] res = (double[]) futures[j].get();
                meanv += res[0];
                len += res[1];
            }
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException(ex);
        }
        return sqrt(meanv / len);
    }

    private AverageVectorLength()
    {
        
    }
}
