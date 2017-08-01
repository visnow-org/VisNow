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

import java.util.Arrays;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.utils.numeric.splines.SplineValueGradient;
import static org.apache.commons.math3.util.FastMath.*;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class SplineFieldFitting3D extends FieldFitting
{
    protected int[][][] mBoxOff = new int[][][]{{{0, 2, 4, 6}, {1, 3, 5, 7}}, 
                                                {{0, 1, 4, 5}, {2, 3, 6, 7}}, 
                                                {{0, 1, 2, 3}, {4, 5, 6, 7}}};
    protected int[][][] boxOff = new int[3][2][4];
    private boolean useNative = false;


    /**
     * @param ctrlDims - dimensions of control points grid - must be of length 3
     * @param ctrlCoords - control points grid
     * @param srcDims  - dimensions of source grid - must be of length 3
     * @param source   - scalar source data array
     * @param trgDims  - dimensions of target grid - must be of length 
     * @param target   - target scalar data array
     * @param mask     - mask array for invalid source data
     * @param nThreads - number of available threads
     * @param deformationWeight - weight of ||D2Phi|| as regularization factor
     * @param volumeWeight      - weight of (det(DPhi) - 1)^2 as regularization factor
     * @param vol0      - weight of (det(DPhi) - vol0)^2 as regularization factor
     * @param useNative - true if native implementation of match energy gradient is used
     */
    public SplineFieldFitting3D(int[] ctrlDims, float[] ctrlCoords,
                                  int[] srcDims,  float[] source,
                                  int[] trgDims,  float[] target,
                                  DataArray mask, int nThreads,
                                  float deformationWeight, float volumeWeight, 
                                  float vol0, boolean useNative)
    {
        super(3, ctrlDims, ctrlCoords, srcDims, source, trgDims, target, mask, 
                 nThreads, deformationWeight, volumeWeight, vol0);
        coeffs = new float[4][density + 1];
        for (int j = 0; j <= density; j++) {
            float x = (float) j / density;
            coeffs[3][j] = (.5f * x - .5f) * x * x;
            coeffs[2][j] = ((-1.5f * x + 2.f) * x + .5f) * x;
            coeffs[1][j] = (1.5f * x - 2.5f) * x * x + 1.f;
            coeffs[0][j] = ((-.5f * x + 1.0f) * x - .5f) * x;
        }

        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 2; j++)
                for (int k = 0; k < 4; k++) {
                    boxOff[i][j][k] = 0;
                    if ((mBoxOff[i][j][k] & 1) != 0)
                        boxOff[i][j][k] += 3;
                    if ((mBoxOff[i][j][k] & 2) != 0)
                        boxOff[i][j][k] += 3 * ctrlDims[0];
                    if ((mBoxOff[i][j][k] & 4) != 0)
                        boxOff[i][j][k] += 3 * ctrlDims[0] * ctrlDims[1];
                }
        this.useNative = useNative;
        correctInput = true;
    }

    /**
     * @param ctrlDims - dimensions of control points grid - must be of length 3
     * @param ctrlCoords - control points grid
     * @param srcDims  - dimensions of source grid - must be of length 3
     * @param source   - scalar source data array
     * @param tDims    - dimensions of target grid - must be of length 
     * @param target   - target scalar data array
     * @param mask     - mask array for invalid source data
     * @param nThreads - number of available threads
     * @param deformationWeight - weight of ||D2Phi|| as regularization factor
     * @param volumeWeight      - weight of (det(DPhi) - 1)^2 as regularization factor
     */
    public SplineFieldFitting3D(int[] ctrlDims, float[] ctrlCoords,
                                  int[] srcDims, float[] source,
                                  int[] tDims, float[] target,
                                  DataArray mask, int nThreads,
                                  float deformationWeight, float volumeWeight)
    {
        this(ctrlDims, ctrlCoords, srcDims, source, tDims, target, mask, 
             nThreads, deformationWeight, volumeWeight, 1, false);
    }
    
    /**
     * @param ctrlDims - dimensions of control points grid - must be of length 3
     * @param srcDims  - dimensions of source grid - must be of length 3
     * @param source   - scalar source data array
     * @param tDims    - dimensions of target grid - must be of length 
     * @param target   - target scalar data array
     * @param mask     - mask array for invalid source data
     * @param nThreads - number of available threads
     * @param deformationWeight - weight of ||D2Phi|| as regularization factor
     * @param volumeWeight      - weight of (det(DPhi) - vol0)^2 as regularization factor
     * @param vol0              - init volume factor
     */
    public SplineFieldFitting3D(int[] ctrlDims, float[] ctrlCoords,
                                  int[] srcDims, float[] source,
                                  int[] tDims, float[] target,
                                  DataArray mask, int nThreads,
                                  float deformationWeight, float volumeWeight, 
                                  float vol0)
    {
        this(ctrlDims, ctrlCoords, srcDims, source, tDims, target, mask, 
             nThreads, deformationWeight, volumeWeight, vol0, false);
    }

    
    /**
     * @param ctrlDims - dimensions of control points grid - must be of length 3
     * @param ctrlCoords - control points grid
     * @param srcDims  - dimensions of source grid - must be of length 3
     * @param source   - scalar source data array
     * @param tDims    - dimensions of target grid - must be of length 
     * @param target   - target scalar data array
     * @param mask     - mask array for invalid source data
     * @param nThreads - number of available threads
     * @param deformationWeight - weight of ||D2Phi|| as regularization factor
     * @param volumeWeight      - weight of (det(DPhi) - vol0)^2 as regularization factor
     * @param useNative
     */
    public SplineFieldFitting3D(int[] ctrlDims, float[] ctrlCoords,
                                  int[] srcDims, float[] source,
                                  int[] tDims, float[] target,
                                  DataArray mask, int nThreads,
                                  float deformationWeight, float volumeWeight,
                                  boolean useNative)
    {
        this(ctrlDims, ctrlCoords, srcDims, source, tDims, target, mask, 
             nThreads, deformationWeight, volumeWeight, 1, useNative);
    }

    private class ComputeValGrad implements Runnable
    {

        private final float[] ctrlCoords;
        private final float[] matchGradient;
        private int iThread = 0;
        private float matchValue;

        ComputeValGrad(float[] ctrlCoords, int nThreads, int iThread)
        {
            this.ctrlCoords = ctrlCoords;
            this.iThread = iThread;
            matchGradient = new float[ctrlCoords.length];
        }

        public float[] getMatchGradient()
        {
            return matchGradient;
        }

        public float getMatchValue()
        {
            return matchValue;
        }

        @Override
        public void run()
        {
            float[] pcoord = new float[3];
            boolean debug = false;

            matchValue = 0;
            for (int i = 0; i < ctrlCoords.length; i++)
                matchGradient[i] = 0;

            int dk = (ctrlDims[2] - 1) / nThreads;
            int kstart = iThread * dk + Math.min(iThread, (ctrlDims[2] - 1) % nThreads);
            int kend = (iThread + 1) * dk + Math.min(iThread + 1, (ctrlDims[2] - 1) % nThreads);
            for (int i = kstart; i < kend; i++)
                for (int j = 0; j < ctrlDims[1] - 1; j++)
                    for (int k = 0; k < ctrlDims[0] - 1; k++) {
                        debug = i >= ctrlDims[2] - 2 && (j < 2 || j >= ctrlDims[1] - 2) && (k < 2 || k >= ctrlDims[0] - 2);
                        debug = debug && gdebug;
                        int px = density;
                        if (i == ctrlDims[2] - 2)
                            px = density + 1;
                        int qx = density;
                        if (j == ctrlDims[1] - 2)
                            qx = density + 1;
                        int rx = density;
                        if (k == ctrlDims[0] - 2)
                            rx = density + 1;
                        for (int p = 0; p < px; p++)
                            for (int q = 0; q < qx; q++)
                                for (int r = 0, l = ((density * i + p) * srcDims[1] + density * j + q) * srcDims[0] + density * k; r < rx; r++, l++) {
                                    if (mask[l] == 0)
                                        continue;
                                    for (int m = 0; m < pcoord.length; m++)
                                        pcoord[m] = 0;
                                    for (int ii = 0; ii < 4; ii++) {
                                        int ix = i + ii - 1;
                                        if (ix < 0)
                                            ix = 0;
                                        if (ix >= ctrlDims[2])
                                            ix = ctrlDims[2] - 1;
                                        for (int jj = 0; jj < 4; jj++) {
                                            int jx = j + jj - 1;
                                            if (jx < 0)
                                                jx = 0;
                                            if (jx >= ctrlDims[1])
                                                jx = ctrlDims[1] - 1;
                                            int isrc = (ix * ctrlDims[1] + jx) * ctrlDims[0];
                                            for (int kk = 0; kk < 4; kk++) {
                                                for (int v = 0; v < 3; v++) {
                                                    int kx = k + kk - 1;
                                                    if (kx < 0)
                                                        kx = 0;
                                                    if (kx >= ctrlDims[0])
                                                        kx = ctrlDims[0] - 1;
                                                    pcoord[v] += ctrlCoords[3 * (isrc + kx) + v] * coeffs[ii][p] * coeffs[jj][q] * coeffs[kk][r];
                                                }
                                            }
                                        }
                                    }
                                    float maskCoeff = mask[l] * shortNorm;
                                    float[] splineGradient = new float[3];
                                    float splineVal = SplineValueGradient.getSplineValueGradient(target, trgDims, pcoord, splineGradient);
                                    float sV = source[l];
                                    matchValue += (splineVal - sV) * (splineVal - sV);
                                    for (int ii = 0; ii < 4; ii++) {
                                        int ix = min(max(i + ii - 1, 0), ctrlDims[2] - 1);
                                        for (int jj = 0; jj < 4; jj++) {
                                            int jx = min(max(j + jj - 1, 0), ctrlDims[1] - 1);
                                            int isrc = (ix * ctrlDims[1] + jx) * ctrlDims[0];
                                            for (int kk = 0; kk < 4; kk++) {
                                                for (int v = 0; v < 3; v++) {
                                                    int kx = min(max(k + kk - 1, 0), ctrlDims[0] - 1);
                                                    float c = maskCoeff * coeffs[ii][p] * coeffs[jj][q] * coeffs[kk][r];
                                                    matchGradient[3 * (isrc + kx) + v] += c * (splineVal - sV) * splineGradient[v];
                                                }
                                            }
                                        }
                                    }
                                }
                    }
        }
    }

    private float computeConformalValGrad(float[] point, float[] gradient)
    {
        if (cnfWeight == 0)
            return 0;
        float en = 0;
        float[][] d = new float[3][3];
        float[][] v = new float[3][3];
        float[][] w = new float[3][3];
        for (int i = 0; i < ctrlDims[2] - 1; i++)
            for (int j = 0; j < ctrlDims[1] - 1; j++)
                for (int k = 0; k < ctrlDims[0] - 1; k++) {
                    int k0 = 3 * ((i * ctrlDims[1] + j) * ctrlDims[0] + k);
                    for (int l = 0; l < 3; l++) {
                        for (int m = 0; m < 3; m++)
                            v[m][l] = d[m][l] = 0;
                        for (int m = 0; m < 4; m++)
                            for (int n = 0; n < 3; n++)
                                v[n][l] += point[k0 + boxOff[n][1][m] + l] - point[k0 + boxOff[n][0][m] + l];
                        for (int n = 0; n < 3; n++)
                            v[n][l] *= .25f;
                    }
                    // v[n]  is the averaged n-th cell axis             

                    for (int l = 0; l < 3; l++)
                        for (int m = 0; m < 3; m++)
                            w[l][m] = v[l][0] * v[m][0] + v[l][1] * v[m][1] + v[l][2] * v[m][2];
                    // w is the metric form                

                    en += 2 * (w[1][0] * w[1][0] + w[2][0] * w[2][0] + w[2][1] * w[2][1]);
                    // penalty for nondiagonality of the metric form                
                    for (int l = 0; l < 3; l++) {
                        d[0][l] += 4 * (w[1][0] * v[1][l] + w[2][0] * v[2][l]);
                        d[1][l] += 4 * (w[2][1] * v[2][l] + w[0][1] * v[0][l]);
                        d[2][l] += 4 * (w[0][2] * v[0][l] + w[1][2] * v[1][l]);
                    }

                    en += (w[0][0] - w[1][1]) * (w[0][0] - w[1][1]) +
                        (w[1][1] - w[2][2]) * (w[1][1] - w[2][2]) +
                        (w[2][2] - w[0][0]) * (w[2][2] - w[0][0]);
                    // penelty for different diagonal entries               
                    for (int l = 0; l < 3; l++) {
                        d[0][l] += 2 * (2 * w[0][0] - w[1][1] - w[2][2]) * v[0][l];
                        d[1][l] += 2 * (2 * w[1][1] - w[2][2] - w[0][0]) * v[1][l];
                        d[2][l] += 2 * (2 * w[2][2] - w[0][0] - w[1][1]) * v[2][l];
                    }

                    float dif = .25f * cnfWeight / nCtrl;
                    for (int l = 0; l < 3; l++)
                        for (int m = 0; m < 4; m++)
                            for (int n = 0; n < 3; n++) {
                                gradient[k0 + boxOff[l][1][m] + n] += dif * d[l][n];
                                gradient[k0 + boxOff[l][0][m] + n] -= dif * d[l][n];
                            }
                }
        return cnfWeight * en / nCtrl;
    }

    private float computeConformalValGrad(float[] point, float[] gradient, float r0)
    {
        if (cnfWeight == 0)
            return 0;
        float en = 0;
        float[][] d = new float[3][3];
        float[][] v = new float[3][3];
        float[][] w = new float[3][3];
        for (int i = 0; i < ctrlDims[2] - 1; i++)
            for (int j = 0; j < ctrlDims[1] - 1; j++)
                for (int k = 0; k < ctrlDims[0] - 1; k++) {
                    int k0 = 3 * ((i * ctrlDims[1] + j) * ctrlDims[0] + k);
                    for (int l = 0; l < 3; l++) {
                        for (int m = 0; m < 3; m++)
                            v[m][l] = d[m][l] = 0;
                        for (int m = 0; m < 4; m++)
                            for (int n = 0; n < 3; n++)
                                v[n][l] += point[k0 + boxOff[n][1][m] + l] - point[k0 + boxOff[n][0][m] + l];
                        for (int n = 0; n < 3; n++)
                            v[n][l] *= .25;
                    }
                    // v[n]  is the averaged n-th cell axis             

                    for (int l = 0; l < 3; l++)
                        for (int m = 0; m < 3; m++)
                            w[l][m] = v[l][0] * v[m][0] + v[l][1] * v[m][1] + v[l][2] * v[m][2];
                    // w is the metric form                

                    en += 2 * (w[1][0] * w[1][0] + w[2][0] * w[2][0] + w[2][1] * w[2][1]);
                    // penalty for nondiagonality of the metric form                
                    for (int l = 0; l < 3; l++) {
                        d[0][l] += 4 * (w[1][0] * v[1][l] + w[2][0] * v[2][l]);
                        d[1][l] += 4 * (w[2][1] * v[2][l] + w[0][1] * v[0][l]);
                        d[2][l] += 4 * (w[0][2] * v[0][l] + w[1][2] * v[1][l]);
                    }

                    en += (w[0][0] - r0) * (w[0][0] - r0) +
                        (w[1][1] - r0) * (w[1][1] - r0) +
                        (w[2][2] - r0) * (w[2][2] - r0);
                    // penelty for diagonal entries               
                    for (int l = 0; l < 3; l++) {
                        d[0][l] += 2 * (w[0][0] - r0) * v[0][l];
                        d[1][l] += 2 * (w[1][1] - r0) * v[1][l];
                        d[2][l] += 2 * (w[2][2] - r0) * v[2][l];
                    }

                    float dif = .25f * cnfWeight / nCtrl;
                    for (int l = 0; l < 3; l++)
                        for (int m = 0; m < 4; m++)
                            for (int n = 0; n < 3; n++) {
                                gradient[k0 + boxOff[l][1][m] + n] += dif * d[l][n];
                                gradient[k0 + boxOff[l][0][m] + n] -= dif * d[l][n];
                            }
                }
        return cnfWeight * en / nCtrl;
    }

    @Override
    public double computeValGrad(float[] point, float[] gradient)
    {
        ctrlCoords = point; 
        float[] coeffsTmp = new float[4 * (density + 1)];
        for (int i = 0, l = 0; i < 4; i++) {
            for (int j = 0; j < (density + 1); j++, l++) {
                coeffsTmp[l] = coeffs[i][j];
            }
        }

        int[] boxOffTmp = new int[3 * 2 * 4];
        for (int i = 0, c = 0; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                for (int k = 0; k < 4; k++, c++) {
                    boxOffTmp[c] = boxOff[i][j][k];
                }
            }
        }

        long t0 = System.currentTimeMillis();
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] = 0;
        }

        float[] energies = new float[]{0.0f, 0.0f, 0.0f};
        
        if (useNative)
            native_doCompute(this.nThreads, energies, point, gradient, 
                             ctrlDims,
                             source, srcDims, target, trgDims,
                             coeffsTmp, mask, shortNorm, density,
                             deformationWeight, spatialWeights,
                             volumeWeight, boxOffTmp, vol0);
        else
            java_doCompute(this.nThreads, energies, point, gradient, ctrlDims,
                           source, srcDims, target, trgDims,
                           coeffsTmp, mask, shortNorm, density,
                           deformationWeight, spatialWeights,
                           volumeWeight, boxOffTmp, vol0);

        matchEnergy = energies[0];
        deformationEnergy = energies[1];
        volumeEnergy = energies[2];

        evaluations += 1;
        totalMillis += System.currentTimeMillis() - t0;
        return matchEnergy + deformationEnergy + volumeEnergy;
    }
    
    @Override
    public float[] getDisplacedCoords(float[] ctrlCoords)
    {
        float[] dispCoords = new float[3 * source.length];
        Arrays.fill(dispCoords, 0);
        float[] pcoord = new float[3];
        for (int i = 0; i < ctrlDims[2] - 1; i++)
            for (int j = 0; j < ctrlDims[1] - 1; j++)
                for (int k = 0; k < ctrlDims[0] - 1; k++) {      // filling dispCoords in the (i:i+1)(j:j+1)(k:k+1) box
                    int px = i == ctrlDims[2] - 2 ? density + 1 : density;
                    int qx = j == ctrlDims[1] - 2 ? density + 1 : density;
                    int rx = k == ctrlDims[0] - 2 ? density + 1 : density;   // max indices within the box
                    for (int p = 0; p < px; p++)
                        for (int q = 0; q < qx; q++)
                            for (int r = 0, l = ((density * i + p) * srcDims[1] + density * j + q) * srcDims[0] + density * k; r < rx; r++, l++) {
                                Arrays.fill(pcoord, 0);
                                for (int ii = 0; ii < 4; ii++) {  //neighboor z control points
                                    int ix = i + ii - 1;
                                    if (ix < 0)
                                        ix = 0;
                                    if (ix >= ctrlDims[2])
                                        ix = ctrlDims[2] - 1;
                                    for (int jj = 0; jj < 4; jj++) {  //neighboor y control points
                                        int jx = j + jj - 1;
                                        if (jx < 0)
                                            jx = 0;
                                        if (jx >= ctrlDims[1])
                                            jx = ctrlDims[1] - 1;
                                        int iCtrlPoint = (ix * ctrlDims[1] + jx) * ctrlDims[0];
                                        for (int kk = 0; kk < 4; kk++) {  //neighboor x control points
                                            for (int v = 0; v < 3; v++) {
                                                int kx = k + kk - 1;
                                                if (kx < 0)
                                                    kx = 0;
                                                if (kx >= ctrlDims[0])
                                                    kx = ctrlDims[0] - 1;
                                                try {
                                                    pcoord[v] += ctrlCoords[3 * (iCtrlPoint + kx) + v] * coeffs[ii][p] * coeffs[jj][q] * coeffs[kk][r];
                                                } catch (Exception e) {
                                                    System.out.printf("%3d %3d %3d %6d %6d%n",ix, jx, kx, iCtrlPoint + kx, ctrlCoords.length / 3);
                                                }
                                                
                                            }
                                        }
                                    }
                                }
                                System.arraycopy(pcoord, 0, dispCoords, 3 * l, pcoord.length);
                            }
                }
        return dispCoords;
    }

    public byte[] getTransformedTarget(float[] ctrlCoords)
    {
        byte[] transTar = new byte[source.length];
        float[] pcoord = new float[3];
        float[] tGradient = new float[3];
        for (int i = 0; i < transTar.length; i++) {
            for (int j = 0; j < 3; j++)
                pcoord[j] = ctrlCoords[3 * i + j];
            float tV = SplineValueGradient.getSplineValueGradient(target, trgDims, pcoord, tGradient);
            transTar[i] = (byte) ((int) tV & 0xff);
        }
        return transTar;
    }

    private void java_doCompute(int nThreads, float[] energies, float[] point, float[] gradient, int[] ctrlDims,
                                float[] source, int[] srcDims, float[] target, int[] tDims,
                                float[] coeffsTmp, short[] mask, float shortNorm, int density,
                                float deformationWeight, float[] spatialWeights,
                                float volumeWeight, int[] boxOffTmp, float vol0)
    {

        energies[0] = java_computeMatchValGradDP(nThreads, point, gradient, ctrlDims, source, srcDims, target, tDims, mask, shortNorm, coeffsTmp, density);
        if (deformationWeight != 0)
            energies[1] = java_computeDeformationValGrad(point, gradient, deformationWeight, ctrlDims, spatialWeights);
        if (volumeWeight != 0)
            energies[2] = java_computeVolumeDeformationValGrad(point, gradient, volumeWeight, ctrlDims, boxOffTmp, vol0);
    }

    private float java_computeMatchValGradDP(int nThreads, float[] point, float[] matchGradient, int[] ctrlDims, float[] source, int[] srcDims, float[] target, int[] tDims, short[] mask, float shortNorm, float[] coeffsTmp, int density)
    {
        float out = 0;
        for (int i = 0; i < matchGradient.length; i++) {
            matchGradient[i] = 0;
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
            }catch (InterruptedException e) {
            }
        }
        for (int iThread = 0; iThread < nThreads; iThread++) {
            out += computeThreads[iThread].getMatchValue();
            float[] thrGr = computeThreads[iThread].getMatchGradient();
            for (int i = 0; i < thrGr.length; i++) {
                matchGradient[i] += thrGr[i];
            }
        }
        out /= nSrc;
        for (int i = 0; i < matchGradient.length; i++) {
            matchGradient[i] /= nSrc;
        }

        return out;
    }

    public float java_calculateSplineValueGradient(float[] coords, float[] gradient)
    {
        float u = coords[0];
        float v = coords[1];
        float w = coords[2];
        float val = 0;
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] = 0;
        }
        int off1 = trgDims[0];
        int off2 = trgDims[0] * trgDims[1];
        int i = min(max((int) u, 0), trgDims[0] - 1);
        u -= i;
        int j = min(max((int) v, 0), trgDims[1] - 1);
        v -= j;
        int k = min(max((int) w, 0), trgDims[2] - 1);
        w -= k;
        int il = -1;// if (i == 0) il = 0;
        int jl = -1;// if (j == 0) jl = 0;
        int kl = -1;// if (k == 0) kl = 0;
        int iu = 3;// if (i + iu > trgDims[0])  iu = trgDims[0] - i;
        int ju = 3;// if (j + ju > trgDims[1])  ju = trgDims[1] - j;
        int ku = 3;// if (k + ku > trgDims[2])  ku = trgDims[2] - k;
        float vu = 0, vv = 0, vw = 0;
        float du = 0, dv = 0, dw = 0;
        for (int k1 = kl; k1 < ku; k1++) {
            switch (k1) {
                case -1:
                    vw = ((-.5f * w + 1.0f) * w - .5f) * w;
                    dw = (-1.5f * w + 2.0f) * w - .5f;
                    break;
                case 0:
                    vw = (1.5f * w - 2.5f) * w * w + 1.f;
                    dw = (4.5f * w - 5.0f) * w;
                    break;
                case 1:
                    vw = ((-1.5f * w + 2.f) * w + .5f) * w;
                    dw = (-4.5f * w + 4.f) * w + .5f;
                    break;
                case 2:
                    vw = (.5f * w - .5f) * w * w;
                    dw = (1.5f * w - 1.f) * w;
                    break;
            }
            for (int j1 = jl; j1 < ju; j1++) {
                switch (j1) {
                    case -1:
                        vv = ((-.5f * v + 1.0f) * v - .5f) * v;
                        dv = (-1.5f * v + 2.0f) * v - .5f;
                        break;
                    case 0:
                        vv = (1.5f * v - 2.5f) * v * v + 1.f;
                        dv = (4.5f * v - 5.0f) * v;
                        break;
                    case 1:
                        vv = ((-1.5f * v + 2.f) * v + .5f) * v;
                        dv = (-4.5f * v + 4.f) * v + .5f;
                        break;
                    case 2:
                        vv = (.5f * v - .5f) * v * v;
                        dv = (1.5f * v - 1.f) * v;
                        break;
                }
                for (int i1 = il; i1 < iu; i1++) {
                    switch (i1) {
                        case -1:
                            vu = ((-.5f * u + 1.0f) * u - .5f) * u;
                            du = (-1.5f * u + 2.0f) * u - .5f;
                            break;
                        case 0:
                            vu = (1.5f * u - 2.5f) * u * u + 1.f;
                            du = (4.5f * u - 5.0f) * u;
                            break;
                        case 1:
                            vu = ((-1.5f * u + 2.f) * u + .5f) * u;
                            du = (-4.5f * u + 4.f) * u + .5f;
                            break;
                        case 2:
                            vu = (.5f * u - .5f) * u * u;
                            du = (1.5f * u - 1.f) * u;
                            break;
                    }
                    float t = target[max(0, min(k + k1, trgDims[2] - 1)) * off2 + 
                                      max(0, min(j + j1, trgDims[1] - 1)) * off1 + 
                                      max(0, min(i + i1, trgDims[0] - 1))];
                    val += (t * (vu * (vv * vw)));
                    gradient[0] += (2.0 * (t * (du * (vv * vw))));
                    gradient[1] += (2.0 * (t * (vu * (dv * vw))));
                    gradient[2] += (2.0 * (t * (vu * (vv * dw))));
                }
            }
        }
        return val;
    }

    private static float java_computeDeformationValGrad(float[] point, float[] gradient, float deformationWeight, int[] ctrlDims, float[] spatialWeights)
    {
        if (deformationWeight == 0) {
            return 0;
        }
        float[] u = new float[3];
        float[] v = new float[3];
        float[] w = new float[3];
        int s0 = 3 * ctrlDims[0];
        int s1 = 3 * ctrlDims[0] * ctrlDims[1];
        float sw;
        float smoothEnergy = 0;
        int nCtrls = ctrlDims[0] * ctrlDims[1] * ctrlDims[2];
        float dw = (float) deformationWeight / (float) nCtrls;

        // d2v/dx2
        for (int i = 0; i < ctrlDims[2]; i++) {
            for (int j = 0; j < ctrlDims[1]; j++) {
                for (int k = 1, l = ((i * ctrlDims[1] + j) * ctrlDims[0] + 1) * 3; k < ctrlDims[0] - 1; k++, l += 3) {
                    float wnorm = 0;
                    for (int m = 0; m < 3; m++) {
                        u[m] = point[l + m] - point[l - 3 + m];
                        v[m] = point[l + 3 + m] - point[l + m];
                        w[m] = v[m] - u[m];
                        wnorm += w[m] * w[m];
                    }
                    if (spatialWeights == null) {
                        smoothEnergy += wnorm;
                        for (int m = 0; m < 3; m++) {
                            gradient[l + 3 + m] += 2 * w[m] * dw;
                            gradient[l + m] -= 4 * w[m] * dw;
                            gradient[l - 3 + m] += 2 * w[m] * dw;
                        }
                    } else {
                        sw = (float) spatialWeights[i * ctrlDims[0] * ctrlDims[1] + j * ctrlDims[0] + k];
                        smoothEnergy += wnorm * sw;
                        for (int m = 0; m < 3; m++) {
                            gradient[l + 3 + m] += 2 * w[m] * sw * dw;
                            gradient[l + m] -= 4 * w[m] * sw * dw;
                            gradient[l - 3 + m] += 2 * w[m] * sw * dw;
                        }
                    }
                }
            }
        }
        // d2v/dxdy
        for (int i = 0; i < ctrlDims[2]; i++) {
            for (int j = 1; j < ctrlDims[1]; j++) {
                for (int k = 1, l = ((i * ctrlDims[1] + j) * ctrlDims[0] + 1) * 3; k < ctrlDims[0]; k++, l += 3) {
                    float wnorm = 0;
                    for (int m = 0; m < 3; m++) {
                        u[m] = point[l + m] - point[l - 3 + m];
                        v[m] = point[l - s0 + m] - point[l - s0 - 3 + m];
                        w[m] = v[m] - u[m];
                        wnorm += w[m] * w[m];
                    }

                    if (spatialWeights == null) {
                        smoothEnergy += 2 * wnorm;
                        for (int m = 0; m < 3; m++) {
                            gradient[l - s0 + m] += 4 * w[m] * dw;
                            gradient[l - s0 - 3 + m] -= 4 * w[m] * dw;
                            gradient[l + m] -= 4 * w[m] * dw;
                            gradient[l - 3 + m] += 4 * w[m] * dw;
                        }
                    } else {
                        sw = (float) spatialWeights[i * ctrlDims[0] * ctrlDims[1] + j * ctrlDims[0] + k];
                        smoothEnergy += 2 * wnorm * sw;
                        for (int m = 0; m < 3; m++) {
                            gradient[l - s0 + m] += 4 * w[m] * sw * dw;
                            gradient[l - s0 - 3 + m] -= 4 * w[m] * sw * dw;
                            gradient[l + m] -= 4 * w[m] * sw * dw;
                            gradient[l - 3 + m] += 4 * w[m] * sw * dw;
                        }
                    }
                }
            }
        }
        // d2v/dxdz
        for (int i = 1; i < ctrlDims[2]; i++) {
            for (int j = 0; j < ctrlDims[1]; j++) {
                for (int k = 1, l = ((i * ctrlDims[1] + j) * ctrlDims[0] + 1) * 3; k < ctrlDims[0]; k++, l += 3) {
                    float wnorm = 0;
                    for (int m = 0; m < 3; m++) {
                        u[m] = point[l + m] - point[l - 3 + m];
                        v[m] = point[l - s1 + m] - point[l - s1 - 3 + m];
                        w[m] = v[m] - u[m];
                        wnorm += w[m] * w[m];
                    }

                    if (spatialWeights == null) {
                        smoothEnergy += 2 * wnorm;
                        for (int m = 0; m < 3; m++) {
                            gradient[l - s1 + m] += 4 * w[m] * dw;
                            gradient[l - s1 - 3 + m] -= 4 * w[m] * dw;
                            gradient[l + m] -= 4 * w[m] * dw;
                            gradient[l - 3 + m] += 4 * w[m] * dw;
                        }
                    } else {
                        sw = (float) spatialWeights[i * ctrlDims[0] * ctrlDims[1] + j * ctrlDims[0] + k];
                        smoothEnergy += 2 * wnorm * sw;
                        for (int m = 0; m < 3; m++) {
                            gradient[l - s1 + m] += 4 * w[m] * sw * dw;
                            gradient[l - s1 - 3 + m] -= 4 * w[m] * sw * dw;
                            gradient[l + m] -= 4 * w[m] * sw * dw;
                            gradient[l - 3 + m] += 4 * w[m] * sw * dw;
                        }
                    }
                }
            }
        }
        // d2v/dy2
        for (int i = 0; i < ctrlDims[2]; i++) {
            for (int j = 0; j < ctrlDims[0]; j++) {
                for (int k = 1, l = ((i * ctrlDims[1] + 1) * ctrlDims[0] + j) * 3; k < ctrlDims[1] - 1; k++, l += s0) {
                    float wnorm = 0;
                    for (int m = 0; m < 3; m++) {
                        u[m] = point[l + m] - point[l - s0 + m];
                        v[m] = point[l + s0 + m] - point[l + m];
                        w[m] = v[m] - u[m];
                        wnorm += w[m] * w[m];
                    }
                    if (spatialWeights == null) {
                        smoothEnergy += wnorm;
                        for (int m = 0; m < 3; m++) {
                            gradient[l + s0 + m] += 2 * w[m] * dw;
                            gradient[l + m] -= 4 * w[m] * dw;
                            gradient[l - s0 + m] += 2 * w[m] * dw;
                        }
                    } else {
                        sw = (float) spatialWeights[i * ctrlDims[0] * ctrlDims[1] + k * ctrlDims[0] + j];
                        smoothEnergy += wnorm * sw;
                        for (int m = 0; m < 3; m++) {
                            gradient[l + s0 + m] += 2 * w[m] * sw * dw;
                            gradient[l + m] -= 4 * w[m] * sw * dw;
                            gradient[l - s0 + m] += 2 * w[m] * sw * dw;
                        }
                    }
                }
            }
        }
        // d2v/dydz
        for (int i = 1; i < ctrlDims[2]; i++) {
            for (int j = 0; j < ctrlDims[0]; j++) {
                for (int k = 1, l = ((i * ctrlDims[1] + 1) * ctrlDims[0] + j) * 3; k < ctrlDims[1]; k++, l += s0) {
                    float wnorm = 0;
                    for (int m = 0; m < 3; m++) {
                        u[m] = point[l + m] - point[l - s1 + m];
                        v[m] = point[l - 3 + m] - point[l - s1 - 3 + m];
                        w[m] = v[m] - u[m];
                        wnorm += w[m] * w[m];
                    }
                    if (spatialWeights == null) {
                        smoothEnergy += 2 * wnorm;
                        for (int m = 0; m < 3; m++) {
                            gradient[l - 3 + m] += 4 * w[m] * dw;
                            gradient[l - s1 - 3 + m] -= 4 * w[m] * dw;
                            gradient[l + m] -= 4 * w[m] * dw;
                            gradient[l - s1 + m] += 4 * w[m] * dw;
                        }
                    } else {
                        sw = (float) spatialWeights[i * ctrlDims[0] * ctrlDims[1] + k * ctrlDims[0] + j];
                        smoothEnergy += 2 * wnorm * sw;
                        for (int m = 0; m < 3; m++) {
                            gradient[l - 3 + m] += 4 * w[m] * sw * dw;
                            gradient[l - s1 - 3 + m] -= 4 * w[m] * sw * dw;
                            gradient[l + m] -= 4 * w[m] * sw * dw;
                            gradient[l - s1 + m] += 4 * w[m] * sw * dw;
                        }
                    }
                }
            }
        }

        // d2v/dz2
        for (int i = 0; i < ctrlDims[1]; i++) {
            for (int j = 0; j < ctrlDims[0]; j++) {
                for (int k = 1, l = ((i + ctrlDims[1]) * ctrlDims[0] + j) * 3; k < ctrlDims[2] - 1; k++, l += s1) {
                    float wnorm = 0;
                    for (int m = 0; m < 3; m++) {
                        u[m] = point[l + m] - point[l - s1 + m];
                        v[m] = point[l + s1 + m] - point[l + m];
                        w[m] = v[m] - u[m];
                        wnorm += w[m] * w[m];
                    }
                    if (spatialWeights == null) {
                        smoothEnergy += wnorm;
                        for (int m = 0; m < 3; m++) {
                            gradient[l + s1 + m] += 2 * w[m] * dw;
                            gradient[l + m] -= 4 * w[m] * dw;
                            gradient[l - s1 + m] += 2 * w[m] * dw;
                        }
                    } else {
                        sw = (float) spatialWeights[k * ctrlDims[0] * ctrlDims[1] + i * ctrlDims[0] + j];
                        smoothEnergy += wnorm * sw;
                        for (int m = 0; m < 3; m++) {
                            gradient[l + s1 + m] += 2 * w[m] * sw * dw;
                            gradient[l + m] -= 4 * w[m] * sw * dw;
                            gradient[l - s1 + m] += 2 * w[m] * sw * dw;
                        }
                    }
                }
            }
        }

        return smoothEnergy * dw;
    }

    private static float java_computeVolumeDeformationValGrad(float[] point, float[] gradient, float volumeWeight, int[] ctrlDims, int[] boxOffTmp, float vol0)
    {
        if (volumeWeight == 0) {
            return 0;
        }

        int[][][] boxOff = new int[3][2][4];
        for (int i = 0, c = 0; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                for (int k = 0; k < 4; k++, c++) {
                    boxOff[i][j][k] = boxOffTmp[c];
                }
            }
        }

        float en = 0;
        float[] v0 = new float[3], v1 = new float[3], v2 = new float[3];
        float[] w0 = new float[3], w1 = new float[3], w2 = new float[3];
        int nCtrls = ctrlDims[0] * ctrlDims[1] * ctrlDims[2];
        for (int i = 0; i < ctrlDims[2] - 1; i++) {
            for (int j = 0; j < ctrlDims[1] - 1; j++) {
                for (int k = 0; k < ctrlDims[0] - 1; k++) {
                    int k0 = 3 * ((i * ctrlDims[1] + j) * ctrlDims[0] + k);
                    for (int l = 0; l < 3; l++) {
                        v0[l] = v1[l] = v2[l] = 0;
                        for (int m = 0; m < 4; m++) {
                            v0[l] += point[k0 + boxOff[0][1][m] + l] - point[k0 + boxOff[0][0][m] + l];
                            v1[l] += point[k0 + boxOff[1][1][m] + l] - point[k0 + boxOff[1][0][m] + l];
                            v2[l] += point[k0 + boxOff[2][1][m] + l] - point[k0 + boxOff[2][0][m] + l];
                        }
                        v0[l] *= .25;
                        v1[l] *= .25;
                        v2[l] *= .25;
                    }
                    w0[0] = v1[1] * v2[2] - v1[2] * v2[1];
                    w0[1] = v1[2] * v2[0] - v1[0] * v2[2];
                    w0[2] = v1[0] * v2[1] - v1[1] * v2[0];
                    w1[0] = v2[1] * v0[2] - v2[2] * v0[1];
                    w1[1] = v2[2] * v0[0] - v2[0] * v0[2];
                    w1[2] = v2[0] * v0[1] - v2[1] * v0[0];
                    w2[0] = v0[1] * v1[2] - v0[2] * v1[1];
                    w2[1] = v0[2] * v1[0] - v0[0] * v1[2];
                    w2[2] = v0[0] * v1[1] - v0[1] * v1[0];
                    float v = v0[0] * w0[0] + v0[1] * w0[1] + v0[2] * w0[2];
                    en += (v - vol0) * (v - vol0);
                    float dif = .5f * volumeWeight * (v - vol0) / nCtrls;
                    for (int l = 0; l < 3; l++) {
                        for (int m = 0; m < 4; m++) {
                            gradient[k0 + boxOff[0][1][m] + l] += dif * w0[l];
                            gradient[k0 + boxOff[0][0][m] + l] -= dif * w0[l];
                            gradient[k0 + boxOff[1][1][m] + l] += dif * w1[l];
                            gradient[k0 + boxOff[1][0][m] + l] -= dif * w1[l];
                            gradient[k0 + boxOff[2][1][m] + l] += dif * w2[l];
                            gradient[k0 + boxOff[2][0][m] + l] -= dif * w2[l];
                        }
                    }
                }
            }
        }
        return volumeWeight * en / (float) nCtrls;
    }
    
    private static native void native_doCompute(int nThreads, float[] energies, float[] point, float[] gradient, int[] ctrlDims,
                                                float[] source, int[] srcDims, float[] target, int[] tDims,
                                                float[] coeffsTmp, short[] mask, float shortNorm, int density,
                                                float deformationWeight, float[] spatialWeights,
                                                float volumeWeight, int[] boxOffTmp, float vol0);


}
