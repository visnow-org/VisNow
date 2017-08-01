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
package pl.edu.icm.visnow.lib.utils.numeric.fieldFitting;

import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.utils.numeric.splines.SplineValueGradientDP;
import static org.apache.commons.math3.util.FastMath.*;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class SplineFieldFitting2DDP extends FieldFittingDP
{

    /**
     * @param ctrlDims - dimensions of control points grid - length must be 2
     * @param ctrlCoords - control points grid
     * @param srcDims  - dimensions of source grid  - length must be 2
     * @param source   - scalar source data array
     * @param trgDims  - dimensions of target grid  - length must be 2
     * @param target   - target scalar data array
     * @param mask     - mask indicating valid points
     * @param nThreads - available thread pool size
     * @param deformationWeight - weight of ||D2Phi|| as regularization factor
     * @param volumeWeight      - weight of (det(DPhi) - vol0)^2 as regularization factor
     * @param vol0     -          optimal volume scale
     */
    public SplineFieldFitting2DDP(int[] ctrlDims, double[] ctrlCoords,
                                  int[] srcDims,  double[] source,
                                  int[] trgDims,  double[] target,
                                  DataArray mask, int nThreads,
                                  double deformationWeight, double volumeWeight, double vol0)
    {
        super(2, ctrlDims, ctrlCoords, srcDims, source, trgDims, target, mask, 
                 nThreads, deformationWeight, volumeWeight, vol0);

        coeffs = new double[4][density + 1];
        for (int j = 0; j <= density; j++) {
            double x = (double) j / density;
            coeffs[3][j] = (.5 * x - .5) * x * x;
            coeffs[2][j] = ((-1.5 * x + 2.) * x + .5) * x;
            coeffs[1][j] = (1.5 * x - 2.5) * x * x + 1.;
            coeffs[0][j] = ((-.5 * x + 1.0) * x - .5) * x;
        }
        correctInput = true;
    }
    
    /**
     * @param ctrlDims - dimensions of control points grid - length must be 2
     * @param ctrlCoords - control points grid
     * @param srcDims  - dimensions of source grid  - length must be 2
     * @param source   - scalar source data array
     * @param trgDims  - dimensions of target grid  - length must be 3
     * @param target   - target scalar data array
     * @param mask     - mask indicating valid points
     * @param nThreads - available thread pool size
     * @param deformationWeight - weight of ||D2Phi|| as regularization factor
     * @param volumeWeight      - weight of (det(DPhi) - 1)^2 as regularization factor
     */
    public SplineFieldFitting2DDP(int[] ctrlDims, double[] ctrlCoords,
                                  int[] srcDims,  double[] source,
                                  int[] trgDims,  double[] target,
                                  DataArray mask, int nThreads,
                                  double deformationWeight, double volumeWeight)
    {
        this(ctrlDims, ctrlCoords, srcDims, source, trgDims, target, mask, 
             nThreads, deformationWeight, volumeWeight, 1);
    }
    
    private class ComputeValGrad implements Runnable
    {

        private final double[] ctrlCoords;
        private final double[] matchGradient;
        private int iThread = 0;
        private double matchValue;

        ComputeValGrad(double[] ctrlCoords, int nThreads, int iThread)
        {
            this.ctrlCoords = ctrlCoords;
            this.iThread = iThread;
            matchGradient = new double[ctrlCoords.length];
        }

        double[] getMatchGradient()
        {
            return matchGradient;
        }

        double getMatchValue()
        {
            return matchValue;
        }

        @Override
        public void run()
        {
            double[] pcoord = new double[2];

            matchValue = 0;
            for (int i = 0; i < ctrlCoords.length; i++) {
                matchGradient[i] = 0;
            }

            int dj = (ctrlDims[1] - 1) / nThreads;
            int jstart = iThread * dj + Math.min(iThread, (ctrlDims[1] - 1) % nThreads);
            int jend = (iThread + 1) * dj + Math.min(iThread + 1, (ctrlDims[1] - 1) % nThreads);
            for (int j = jstart; j < jend; j++) {
                for (int k = 0; k < ctrlDims[0] - 1; k++) {
                    int qx = density;
                    if (j == ctrlDims[1] - 2) {
                        qx = density + 1;
                    }
                    int rx = density;
                    if (k == ctrlDims[0] - 2) {
                        rx = density + 1;
                    }
                    for (int q = 0; q < qx; q++) {
                        for (int r = 0, l = (density * j + q) * srcDims[0] + density * k; r < rx; r++, l++) {
                            if (mask[l] == 0) {
                                continue;
                            }
                            for (int m = 0; m < pcoord.length; m++) {
                                pcoord[m] = 0;
                            }
                            for (int jj = 0; jj < 4; jj++) {
                                int jx = j + jj - 1;
                                if (jx < 0) {
                                    jx = 0;
                                }
                                if (jx >= ctrlDims[1]) {
                                    jx = ctrlDims[1] - 1;
                                }
                                int isrc = jx * ctrlDims[0];
                                for (int kk = 0; kk < 4; kk++) {
                                    for (int v = 0; v < 2; v++) {
                                        int kx = k + kk - 1;
                                        if (kx < 0) {
                                            kx = 0;
                                        }
                                        if (kx >= ctrlDims[0]) {
                                            kx = ctrlDims[0] - 1;
                                        }
                                        pcoord[v] += ctrlCoords[2 * (isrc + kx) + v] * coeffs[jj][q] * coeffs[kk][r];
                                    }
                                }
                            }
                            double maskCoeff = mask[l] * shortNorm;
                            double[] splineGradient = new double[2];
                            double splineVal = SplineValueGradientDP.getSplineValueGradient2D(target, trgDims, pcoord, splineGradient);
                            double sV = source[l];
                            matchValue += (splineVal - sV) * (splineVal - sV);
                            for (int jj = 0; jj < 4; jj++) {
                                int jx = min(max(j + jj - 1, 0), ctrlDims[1] - 1);
                                int isrc = jx * ctrlDims[0];
                                for (int kk = 0; kk < 4; kk++) {
                                    for (int v = 0; v < 2; v++) {
                                        int kx = min(max(k + kk - 1, 0), ctrlDims[0] - 1);
                                        double c = maskCoeff * coeffs[jj][q] * coeffs[kk][r];
                                        matchGradient[2 * (isrc + kx) + v] += c * (splineVal - sV) * splineGradient[v];
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * computes energy (sum over source points of (t(F(x)-s(x))^2)) and energy gradient with respect to control points
     * <p>
     * @param ctrlCoords - target coordinates for control points in target index space
     *                   (ctrlCoords.length = 3*ctrlDims[0]*ctrlDims[1]*ctrlDims[2]) - independent variables
     * @param gradient   - array for storing gradient - must be preallocated of length ctrlCoords.length.
     * <p>
     * @return energy value (if negative - wrong input data)
     */
    private double computeDeformationValGrad(double[] point, double[] gradient)
    {
        if (deformationWeight == 0) {
            return 0;
        }
        double[] u = new double[2];
        double[] v = new double[2];
        double[] w = new double[2];
        int s0 = 2 * ctrlDims[0];
        double dw = deformationWeight / (double) nCtrl;
        double sw;
        double smoothEnergy = 0;

        // d2v/dx2
        for (int j = 0; j < ctrlDims[1]; j++) {
            for (int k = 1, l = (j * ctrlDims[0] + 1) * 2; k < ctrlDims[0] - 1; k++, l += 2) {
                double wnorm = 0;
                for (int m = 0; m < 2; m++) {
                    u[m] = point[l + m] - point[l - 2 + m];
                    v[m] = point[l + 2 + m] - point[l + m];
                    w[m] = v[m] - u[m];
                    wnorm += w[m] * w[m];
                }
                if (spatialWeights == null) {
                    smoothEnergy += wnorm;
                    for (int m = 0; m < 2; m++) {
                        gradient[l + 2 + m] += 2 * w[m] * dw;
                        gradient[l + m] -= 4 * w[m] * dw;
                        gradient[l - 2 + m] += 2 * w[m] * dw;
                    }
                } else {
                    sw = spatialWeights[j * ctrlDims[0] + k];
                    smoothEnergy += wnorm * sw;
                    for (int m = 0; m < 2; m++) {
                        gradient[l + 2 + m] += 2 * w[m] * sw * dw;
                        gradient[l + m] -= 4 * w[m] * sw * dw;
                        gradient[l - 2 + m] += 2 * w[m] * sw * dw;
                    }
                }
            }
        }
        // d2v/dxdy
        for (int j = 1; j < ctrlDims[1]; j++) {
            for (int k = 1, l = (j * ctrlDims[0] + 1) * 2; k < ctrlDims[0]; k++, l += 2) {
                double wnorm = 0;
                for (int m = 0; m < 2; m++) {
                    u[m] = point[l + m] - point[l - 2 + m];
                    v[m] = point[l - s0 + m] - point[l - s0 - 2 + m];
                    w[m] = v[m] - u[m];
                    wnorm += w[m] * w[m];
                }

                if (spatialWeights == null) {
                    smoothEnergy += 2 * wnorm;
                    for (int m = 0; m < 2; m++) {
                        gradient[l - s0 + m] += 4 * w[m] * dw;
                        gradient[l - s0 - 2 + m] -= 4 * w[m] * dw;
                        gradient[l + m] -= 4 * w[m] * dw;
                        gradient[l - 2 + m] += 4 * w[m] * dw;
                    }
                } else {
                    sw = spatialWeights[j * ctrlDims[0] + k];
                    smoothEnergy += 2 * wnorm * sw;
                    for (int m = 0; m < 2; m++) {
                        gradient[l - s0 + m] += 4 * w[m] * sw * dw;
                        gradient[l - s0 - 2 + m] -= 4 * w[m] * sw * dw;
                        gradient[l + m] -= 4 * w[m] * sw * dw;
                        gradient[l - 2 + m] += 4 * w[m] * sw * dw;
                    }
                }
            }
        }
        // d2v/dy2
        for (int j = 0; j < ctrlDims[0]; j++) {
            for (int k = 1, l = (ctrlDims[0] + j) * 2; k < ctrlDims[1] - 1; k++, l += s0) {
                double wnorm = 0;
                for (int m = 0; m < 2; m++) {
                    u[m] = point[l + m] - point[l - s0 + m];
                    v[m] = point[l + s0 + m] - point[l + m];
                    w[m] = v[m] - u[m];
                    wnorm += w[m] * w[m];
                }
                if (spatialWeights == null) {
                    smoothEnergy += wnorm;
                    for (int m = 0; m < 2; m++) {
                        gradient[l + s0 + m] += 2 * w[m] * dw;
                        gradient[l + m] -= 4 * w[m] * dw;
                        gradient[l - s0 + m] += 2 * w[m] * dw;
                    }
                } else {
                    sw = spatialWeights[k * ctrlDims[0] + j];
                    smoothEnergy += wnorm * sw;
                    for (int m = 0; m < 2; m++) {
                        gradient[l + s0 + m] += 2 * w[m] * sw * dw;
                        gradient[l + m] -= 4 * w[m] * sw * dw;
                        gradient[l - s0 + m] += 2 * w[m] * sw * dw;
                    }
                }
            }
        }

        return smoothEnergy * dw;
    }

    private double computeVolumeDeformationValGrad(double[] point, double[] gradient)
    {
        return 0;
    }

    @Override
    public double computeValGrad(double[] point, double[] gradient)
    {
        ctrlCoords = point; 
        long t0 = System.currentTimeMillis();
        matchEnergy = 0;
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] = 0;
        }
        ComputeValGrad[] computeThreads = new ComputeValGrad[nThreads];
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            computeThreads[iThread] = new ComputeValGrad(point, nThreads, iThread);
            workThreads[iThread] = new Thread(computeThreads[iThread]);
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads) {
            try {
                workThread.join();
            }catch (Exception e) {
            }
        }
        for (int iThread = 0; iThread < nThreads; iThread++) {
            matchEnergy += computeThreads[iThread].getMatchValue();
            double[] thrGr = computeThreads[iThread].getMatchGradient();
            for (int i = 0; i < thrGr.length; i++) {
                gradient[i] += thrGr[i];
            }
        }
        matchEnergy /= nSrc;
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] /= nSrc;
        }

        deformationEnergy = computeDeformationValGrad(point, gradient);
        volumeEnergy = computeVolumeDeformationValGrad(point, gradient);

        evaluations += 1;
        totalMillis += System.currentTimeMillis() - t0;
        return matchEnergy + deformationEnergy + volumeEnergy;
    }

    @Override
    public double[] getDisplacedCoords(double[] ctrlCoords)
    {
        double[] dispCoords = new double[2 * source.length];
        for (int i = 0; i < dispCoords.length; i++) {
            dispCoords[i] = 0;
        }
        double[] pcoord = new double[2];
        for (int j = 0; j < ctrlDims[1] - 1; j++) {
            for (int k = 0; k < ctrlDims[0] - 1; k++) {
                int qx = density;
                if (j == ctrlDims[1] - 2) {
                    qx = density + 1;
                }
                int rx = density;
                if (k == ctrlDims[0] - 2) {
                    rx = density + 1;
                }
                for (int q = 0; q < qx; q++) {
                    for (int r = 0, l = (density * j + q) * srcDims[0] + density * k; r < rx; r++, l++) {
                        for (int m = 0; m < pcoord.length; m++) {
                            pcoord[m] = 0;
                        }
                        for (int jj = 0; jj < 4; jj++) {
                            int jx = j + jj - 1;
                            if (jx < 0) {
                                jx = 0;
                            }
                            if (jx >= ctrlDims[1]) {
                                jx = ctrlDims[1] - 1;
                            }
                            int isrc = jx * ctrlDims[0];
                            for (int kk = 0; kk < 4; kk++) {
                                for (int v = 0; v < 2; v++) {
                                    int kx = k + kk - 1;
                                    if (kx < 0) {
                                        kx = 0;
                                    }
                                    if (kx >= ctrlDims[0]) {
                                        kx = ctrlDims[0] - 1;
                                    }
                                    pcoord[v] += ctrlCoords[2 * (isrc + kx) + v] * coeffs[jj][q] * coeffs[kk][r];
                                }
                            }
                        }
                        System.arraycopy(pcoord, 0, dispCoords, 2 * l, pcoord.length);
                    }
                }
            }
        }
        return dispCoords;
    }

    public byte[] getTransformedTarget(double[] ctrlCoords)
    {
        byte[] transTar = new byte[source.length];
        double[] pcoord = new double[2];
        double[] tGradient = new double[2];
        for (int i = 0; i < transTar.length; i++) {
            for (int j = 0; j < 2; j++) {
                pcoord[j] = ctrlCoords[2 * i + j];
            }
            double tV = SplineValueGradientDP.getSplineValueGradient2D(target, trgDims, pcoord, tGradient);
            transTar[i] = (byte) ((int) tV & 0xff);
        }
        return transTar;
    }
}
