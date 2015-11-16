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
import pl.edu.icm.jscic.RegularField;
import static pl.edu.icm.jscic.utils.MatrixMath.invert;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class InvertedJacobian 
{
    
    private class ComputeInvertedJacobian implements Runnable {

        int iThread;
        int nThreads;
        int[] dims;
        FloatLargeArray coords;
        FloatLargeArray invertedJacobian;

            public ComputeInvertedJacobian(int iThread, int nThreads, int[] dims, 
                                           FloatLargeArray coords, 
                                           FloatLargeArray invertedJacobian)
            {
                this.iThread = iThread;
                this.nThreads = nThreads;
                this.dims = dims;
                this.coords = coords;
                this.invertedJacobian = invertedJacobian;
            }

        @Override
        public void run() {
            float[][] jacobi;
            float[][] invJacobi;
            if (dims.length == 3) {
                jacobi = new float[3][3];
                invJacobi = new float[3][3];
                int len = dims[0];
                int slc = dims[0] * dims[1];
                long m = (iThread * dims[2]) / nThreads;
                m *= slc;
                long p = 9 * m;
                for (int i = (iThread * dims[2]) / nThreads;
                        i < ((iThread + 1) * dims[2]) / nThreads;
                        i++) {
                    for (int j = 0; j < dims[1]; j++) {
                        for (int k = 0; k < dims[0]; k++, m++) {
                            for (int l = 0; l < 3; l++) {
                                if (k == 0) 
                                    jacobi[l][0] = coords.get(3 * (m + 1) + l) - coords.get(3 * m + l);
                                 else if (k == dims[0] - 1) 
                                    jacobi[l][0] = coords.get(3 * m + l) - coords.get(3 * (m - 1) + l);
                                 else 
                                    jacobi[l][0] = .5f * (coords.get(3 * (m + 1) + l) - coords.get(3 * (m - 1) + l));
                                if (j == 0) 
                                    jacobi[l][1] = coords.get(3 * (m + len) + l) - coords.get(3 * m + l);
                                 else if (j == dims[1] - 1) 
                                    jacobi[l][1] = coords.get(3 * m + l) - coords.get(3 * (m - len) + l);
                                 else 
                                    jacobi[l][1] = .5f * (coords.get(3 * (m + len) + l) - coords.get(3 * (m - len) + l));
                                if (i == 0) 
                                    jacobi[l][2] = coords.get(3 * (m + slc) + l) - coords.get(3 * m + l);
                                 else if (i == dims[2] - 1) 
                                    jacobi[l][2] = coords.get(3 * m + l) - coords.get(3 * (m - slc) + l);
                                 else 
                                    jacobi[l][2] = .5f * (coords.get(3 * (m + slc) + l) - coords.get(3 * (m - slc) + l));
                            }
                            if (invert(jacobi, invJacobi)) 
                                for (int l = 0; l < 3; l++) 
                                    for (int n = 0; n < 3; n++, p++) 
                                        invertedJacobian.set(p, invJacobi[l][n]);
                        }
                    }

                }
            } else if (dims.length == 2) {
                jacobi = new float[2][2];
                invJacobi = new float[2][2];
                int len = dims[0];
                long m = (iThread * dims[1]) / nThreads;
                m *= len;
                long p = 4 * m;
                for (int j = 0; j < dims[1]; j++) {
                    for (int k = 0; k < dims[0]; k++, m++) {
                        for (int l = 0; l < 2; l++) {
                            if (k == 0) 
                                jacobi[l][0] = coords.get(2 * (m + 1) + l) - coords.get(2 * m + l);
                            else if (k == dims[0] - 1) 
                                jacobi[l][0] = coords.get(2 * m + l) - coords.get(2 * (m - 1) + l);
                            else 
                                jacobi[l][0] = .5f * (coords.get(2 * (m + 1) + l) - coords.get(2 * (m - 1) + l));
                            if (j == 0) 
                                jacobi[l][1] = coords.get(2 * (m + len) + l) - coords.get(2 * m + l);
                            else if (j == dims[1] - 1) 
                                jacobi[l][1] = coords.get(2 * m + l) - coords.get(2 * (m - len) + l);
                            else 
                                jacobi[1][l] = .5f * (coords.get(2 * (m + len) + l) - coords.get(2 * (m - len) + l));
                        }
                        if (invert(jacobi, invJacobi)) 
                                for (int l = 0; l < 2; l++) 
                                    for (int n = 0; n < 2; n++, p++) 
                                        invertedJacobian.set(p, invJacobi[l][n]);
                    }
                }
            }

        }
    }

    /**
     * Computes jacobian for a given coordinate function defined on a regular field of 
     * given dimensions and space dimension
     * @param dims   array of dimensions of data
     * @param nSpace space dimension, must be greater or equal to the length of dims
     * @param coords array of coordinates - must be of size nSpace * dims[0] * ...
     * @return jacobian of coords - a large array of the size 
     * dims.length * dims[0] * ...,
     * null if the coords.length() is wrong
     */
    public static final FloatLargeArray computeJacobian(int[] dims, int nSpace, FloatLargeArray coords) 
    {
        if (dims == null || dims.length < 1 || dims.length > nSpace || nSpace > 3)
            return null;
        long nOut = dims.length * nSpace;
        for (int dim : dims) 
            nOut *= dim;
        FloatLargeArray jacobian = new FloatLargeArray(nOut);
        
        return jacobian;
    }
    
    public static final FloatLargeArray computeJacobian(RegularField field)
    {
        if (!field.hasCoords())
            return null;
        return computeJacobian(field.getDims(), 
                               field.getTrueNSpace() != -1 ? field.getTrueNSpace() : 3,
                               field.getCurrentCoords());
    }
    
    
}
