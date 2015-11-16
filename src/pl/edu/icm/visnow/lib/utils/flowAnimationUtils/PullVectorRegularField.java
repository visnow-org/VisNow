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
package pl.edu.icm.visnow.lib.utils.flowAnimationUtils;

import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import static pl.edu.icm.jscic.utils.MatrixMath.invert;
import static pl.edu.icm.jscic.utils.MatrixMath.lsolve;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling)
 */
public class PullVectorRegularField implements Runnable {

    int iThread;
    int nThreads;
    int[] dims;
    FloatLargeArray coords;
    LargeArray vec;
    FloatLargeArray pullVec;
/**
 * pulls back a part of vector field defined on regular grid with nontrivial geometry to
 * index grid
 * @param iThread  number of thread from the pool
 * @param nThreads number of available threads
 * @param dims     dimensions of the field
 * @param coords   coordinates of the field
 * @param vec      vector field in coord space
 * @param pullVec  vector field in index space J(coords)pullVec = vec
 */
    public PullVectorRegularField(int iThread, int nThreads,
            int[] dims, FloatLargeArray coords,
            LargeArray vec, FloatLargeArray pullVec) {
        this.iThread = iThread;
        this.nThreads = nThreads;
        this.dims = dims;
        this.coords = coords;
        this.vec = vec;
        this.pullVec = pullVec;
    }

    @Override
    public void run() {
        if (dims.length == 3) {
            float[][] jacobi = new float[3][3];
            int len = dims[0];
            int slc = dims[0] * dims[1];
            int m = (iThread * dims[2]) / nThreads;
            m *= slc;
            for (int i = (iThread * dims[2]) / nThreads;
                    i < ((iThread + 1) * dims[2]) / nThreads;
                    i++) {
                for (int j = 0; j < dims[1]; j++) {
                    for (int k = 0; k < dims[0]; k++, m++) {
                        for (int l = 0; l < 3; l++) {
                            if (k == 0) {
                                jacobi[l][0] = coords.get(3 * (m + 1) + l) - coords.get(3 * m + l);
                            } else if (k == dims[0] - 1) {
                                jacobi[l][0] = coords.get(3 * m + l) - coords.get(3 * (m - 1) + l);
                            } else {
                                jacobi[l][0] = .5f * (coords.get(3 * (m + 1) + l) - coords.get(3 * (m - 1) + l));
                            }
                            if (j == 0) {
                                jacobi[l][1] = coords.get(3 * (m + len) + l) - coords.get(3 * m + l);
                            } else if (j == dims[1] - 1) {
                                jacobi[l][1] = coords.get(3 * m + l) - coords.get(3 * (m - len) + l);
                            } else {
                                jacobi[l][1] = .5f * (coords.get(3 * (m + len) + l) - coords.get(3 * (m - len) + l));
                            }
                            if (i == 0) {
                                jacobi[l][2] = coords.get(3 * (m + slc) + l) - coords.get(3 * m + l);
                            } else if (i == dims[2] - 1) {
                                jacobi[l][2] = coords.get(3 * m + l) - coords.get(3 * (m - slc) + l);
                            } else {
                                jacobi[l][2] = .5f * (coords.get(3 * (m + slc) + l) - coords.get(3 * (m - slc) + l));
                            }
                        }
                        float[] v = new float[3];
                        for (int l = 0; l < v.length; l++) {
                            v[l] = vec.getFloat(3 * m + l);
                        }
                        float[] w = null;
                        try {
                            w = lsolve(jacobi, v);
                        } catch (IllegalArgumentException e) {

                        }
                        if (w != null) {
                            for (int l = 0; l < w.length; l++) {
                                pullVec.set(3 * m + l, w[l]);
                            }
                        }
                    }
                }

            }
        } else if (dims.length == 2) {
            float[][] jacobi = new float[2][2];
            float[][] invJacobi = new float[2][2];
            float[] v = new float[2];
            int len = dims[0];
            int m = (iThread * dims[1]) / nThreads;
            m *= len;
            for (int j = 0; j < dims[1]; j++) {
                for (int k = 0; k < dims[0]; k++, m++) {
                    for (int l = 0; l < 2; l++) {
                        if (k == 0) {
                            jacobi[l][0] = coords.get(2 * (m + 1) + l) - coords.get(2 * m + l);
                        } else if (k == dims[0] - 1) {
                            jacobi[l][0] = coords.get(2 * m + l) - coords.get(2 * (m - 1) + l);
                        } else {
                            jacobi[l][0] = .5f * (coords.get(2 * (m + 1) + l) - coords.get(2 * (m - 1) + l));
                        }
                        if (j == 0) {
                            jacobi[l][1] = coords.get(2 * (m + len) + l) - coords.get(2 * m + l);
                        } else if (j == dims[1] - 1) {
                            jacobi[l][1] = coords.get(2 * m + l) - coords.get(2 * (m - len) + l);
                        } else {
                            jacobi[1][l] = .5f * (coords.get(2 * (m + len) + l) - coords.get(2 * (m - len) + l));
                        }
                    }
                    if (invert(jacobi, invJacobi)) {
                        for (int l = 0; l < 2; l++) {
                            v[l] = 0;
                            for (int n = 0; n < 2; n++) {
                                v[l] += invJacobi[l][n] * vec.getFloat(2 * m + n);
                            }
                        }
                        if (v != null) {
                            for (int l = 0; l < v.length; l++) {
                                pullVec.set(2 * m + l, v[l]);
                            }
                        }
                    }
                }
            }

        }
    }
}
