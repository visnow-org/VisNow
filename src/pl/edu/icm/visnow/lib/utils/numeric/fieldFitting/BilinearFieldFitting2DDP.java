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

package pl.edu.icm.visnow.lib.utils.numeric.fieldFitting;

import java.util.Arrays;
import pl.edu.icm.visnow.lib.utils.numeric.splines.SplineValueGradientDP;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class BilinearFieldFitting2DDP extends FieldFittingDP
{

    public BilinearFieldFitting2DDP(int[] srcDims, double[] source, 
                                    int[] trgDims, double[] target, 
                                    int nThreads, double deformationWeight)
    {
        super(new int[]{2, 2}, new double[8],
              srcDims, source, trgDims, target,
              null, nThreads, deformationWeight, 1, 1);
        Arrays.fill(ctrlCoords, 0);
            ctrlCoords[2] = ctrlCoords[6] = trgDims[0] - 1;
            ctrlCoords[5] = ctrlCoords[7] = trgDims[1] - 1;
        correctInput = true;
    }

    @Override
    public double[] getDisplacedCoords(double[] coords)
    {
        double[] dispCoords = new double[2 * source.length];

        for (int j = 0, l = 0; j < srcDims[1]; j++) {
            double u = j / (srcDims[1] - 1.0);
            for (int k = 0; k < srcDims[0]; k++, l++) {
                double v = k / (srcDims[0] - 1.0);
                for (int m = 0; m < 2; m++) {
                    dispCoords[2 * l + m] = ((1 - u) * ((1 - v) * coords[m] + v * coords[2 + m]) +
                        u * ((1 - v) * coords[4 + m] + v * coords[6 + m]));
                }
            }
        }
        return dispCoords;
    }

    @Override
    public void setSpatialWeights(float[] weights)
    {
    }

    private class ComputeValGrad implements Runnable
    {

        private double[] coords;
        private double[] matchGradient;
        private int iThread = 0;
        private int nThreads = 1;
        private double matchValue = 0;

        ComputeValGrad(double[] coords, int nThreads, int iThread)
        {
            this.coords = coords;
            this.iThread = iThread;
            this.nThreads = nThreads;
            matchGradient = new double[coords.length];
            Arrays.fill(matchGradient, 0);
        }

        public double[] getMatchGradient()
        {
            return matchGradient;
        }

        public double getMatchValue()
        {
            return matchValue;
        }

        @Override
        public void run()
        {
            double[] pcoord = new double[2];
            double[] splineGradient = new double[2];

            for (int j = (iThread * srcDims[1]) / nThreads; j < ((iThread + 1) * srcDims[1]) / nThreads; j++) {
                double u = j / (srcDims[1] - 1.0);
                for (int k = 0; k < srcDims[0]; k++) {
                    double v = k / (srcDims[0] - 1.0);
                    for (int m = 0; m < 2; m++) {
                        pcoord[m] = ((1 - u) * ((1 - v) * coords[m]     + v * coords[2 + m]) +
                                           u * ((1 - v) * coords[4 + m] + v * coords[6 + m]));
                    }
                    double splineVal = SplineValueGradientDP.getSplineValueGradient2D(
                            target, trgDims, pcoord, splineGradient);
                    double dif = splineVal - source[j * srcDims[0] + k];
                    matchValue += dif * dif;
                    for (int m = 0; m < 2; m++) {
                        double s = splineGradient[m] * dif;
                        matchGradient[m]     += (1 - u) * (1 - v) * s;
                        matchGradient[m + 2] += (1 - u) *      v  * s;
                        matchGradient[m + 4] +=      u  * (1 - v) * s;
                        matchGradient[m + 6] +=      u  *      v  * s;
                    }
                }
            }
        }
    }

    /**
     * computes energy (sum over source points of (t(F(x)-s(x))^2)) and energy gradient with respect to control points
     * <p>
     * @param ctrlCoords - target coordinates for control points in target index space
     *                   (ctrlCoords.length = 3*srcDims[0]*srcDims[1]*srcDims[2]) - independent variables
     * @param gradient   - array for storing gradient - must be preallocated of length ctrlCoords.length.
     * <p>
     * @return energy value (if negative - wrong input data)
     */
    private double computeDeformationValGrad(double[] point, double[] gradient)
    {
        if (deformationWeight == 0) {
            return 0;
        }
        double[] w = new double[2];
        double sw;
        double dw = deformationWeight / (double) nCtrl;
        double smoothEnergy = 0;

        double wnorm = 0;
        /* 
         * 
         *      + ======-
         *      |       |
         *      |       |
         *      |       |
         *      +=======-
         */
        for (int j = 0; j < 2; j++) {
            w[j] = point[6 + j] - point[4 + j] - point[2 + j] + point[j];
            wnorm += w[j] * w[j];
        }
        sw = 2;
        if (spatialWeights != null) {
            sw = 2 * spatialWeights[0];
        }
        smoothEnergy += sw * wnorm;
        sw *= 2;
        for (int j = 0; j < 2; j++) {
            gradient[6 + j] += sw * w[j] * dw;
            gradient[4 + j] -= sw * w[j] * dw;
            gradient[2 + j] -= sw * w[j] * dw;
            gradient[j] += sw * w[j] * dw;
        }

        smoothEnergy *= dw;
        return smoothEnergy;
    }

    @Override
    public double computeValGrad(double[] point, double[] gradient)
    {
        ctrlCoords = point; 
        long t0 = System.currentTimeMillis();
        matchEnergy = 0;
        Arrays.fill(gradient,0);
        Arrays.fill(deformationGradient,0);

//        ComputeValGrad cVG = new ComputeValGrad(point, 1, 0);
//        cVG.run();
//        matchEnergy = cVG.getMatchValue() / nSrc;
//        matchGradient = cVG.getMatchGradient();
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
            matchEnergy += computeThreads[iThread].getMatchValue();
            double[] thrGr = computeThreads[iThread].getMatchGradient();
            for (int i = 0; i < thrGr.length; i++) {
                matchGradient[i] += thrGr[i];
            }
        }
        matchEnergy /= nSrc;
        deformationEnergy = computeDeformationValGrad(point, deformationGradient);

        for (int i = 0; i < gradient.length; i++) {
            matchGradient[i] /= nSrc;
            gradient[i] = deformationGradient[i] + matchGradient[i];
        }

        //System.out.printf("  matchEnergy = %8.3f   deformationEnergy = %8.3f    volumeEnergy = %8.3f     total energy = %8.3f%n",
        //                 matchEnergy, deformationEnergy, volumeEnergy, matchEnergy + deformationEnergy + volumeEnergy);
        evaluations += 1;
        totalMillis += System.currentTimeMillis() - t0;
        return matchEnergy + deformationEnergy;
    }

}
