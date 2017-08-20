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
public class TrilinearFieldFitting3DDP extends FieldFittingDP
{
    public TrilinearFieldFitting3DDP(int[] srcDims, double[] source, 
                                     int[] trgDims, double[] target, 
                                     int nThreads, double deformationWeight)
    {
        super(new int[]{2, 2, 2}, new double[24],
              srcDims, source, trgDims, target,
              null, nThreads, deformationWeight, 1, 1);
        
        for (int i = 0; i < ctrlCoords.length; i++)
            ctrlCoords[i] = 0;
        ctrlCoords[3]  = ctrlCoords[9]  = ctrlCoords[15] = ctrlCoords[21] = trgDims[0] - 1;
        ctrlCoords[7]  = ctrlCoords[10] = ctrlCoords[19] = ctrlCoords[22] = trgDims[1] - 1;
        ctrlCoords[14] = ctrlCoords[17] = ctrlCoords[20] = ctrlCoords[23] = trgDims[2] - 1;
        correctInput = true;
    }
    
    private double[] getDisplacedCoords(double[] coords, double t, double u, double v)
    {
        return new double[] {
            (1 - t) * ((1 - u) * ((1 - v) * coords[0]  + v * coords[3]) +
                            u  * ((1 - v) * coords[6]  + v * coords[9])) +
                 t  * ((1 - u) * ((1 - v) * coords[12] + v * coords[15]) +
                            u  * ((1 - v) * coords[18] + v * coords[21])),
            (1 - t) * ((1 - u) * ((1 - v) * coords[1]  + v * coords[4]) +
                            u  * ((1 - v) * coords[7]  + v * coords[10])) +
                 t  * ((1 - u) * ((1 - v) * coords[13] + v * coords[16]) +
                            u  * ((1 - v) * coords[19] + v * coords[22])),
            (1 - t) * ((1 - u) * ((1 - v) * coords[2]  + v * coords[5]) +
                            u  * ((1 - v) * coords[8]  + v * coords[11])) +
                 t  * ((1 - u) * ((1 - v) * coords[14] + v * coords[17]) +
                            u  * ((1 - v) * coords[20] + v * coords[23]))
        };
    }

    @Override
    public double[] getDisplacedCoords(double[] coords)
    {
        double[] dispCoords = new double[3 * source.length];
        for (int i = 0, l = 0; i < srcDims[2]; i++) {
            double t = i / (srcDims[2] - 1.0);
            for (int j = 0; j < srcDims[1]; j++) {
                double u = j / (srcDims[1] - 1.0);
                for (int k = 0; k < srcDims[0]; k++, l++) {
                    double v = k / (srcDims[0] - 1.0);
                    System.arraycopy(getDisplacedCoords(coords,t,u,v), 0, dispCoords, 3 * l, 3);
                }
            }
        }
        return dispCoords;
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
            double[] splineGradient = new double[3];

            for (int i = (iThread * srcDims[2]) / nThreads; i < ((iThread + 1) * srcDims[2]) / nThreads; i++) {
                double t = i / (srcDims[2] - 1.0);
                for (int j = 0; j < srcDims[1]; j++) {
                    double u = j / (srcDims[1] - 1.0);
                    for (int k = 0; k < srcDims[0]; k++) {
                        double v = k / (srcDims[0] - 1.0);
                        double[] pcoord = getDisplacedCoords(ctrlCoords,t,u,v);
                        double splineVal = SplineValueGradientDP.getSplineValueGradient3D(target, trgDims, pcoord, splineGradient);
                        double dif = splineVal - source[(i * srcDims[1] + j) * srcDims[0] + k];
                        matchValue += dif * dif;
                        for (int m = 0; m < 3; m++) {
                            double s = splineGradient[m] * dif;
                            matchGradient[m]      += (1 - t) * (1 - u) * (1 - v) * s;
                            matchGradient[m  + 3] += (1 - t) * (1 - u) *      v  * s;
                            matchGradient[m  + 6] += (1 - t) *      u  * (1 - v) * s;
                            matchGradient[m  + 9] += (1 - t) *      u  *      v  * s;
                            matchGradient[m + 12] +=      t  * (1 - u) * (1 - v) * s;
                            matchGradient[m + 15] +=      t  * (1 - u) *      v  * s;
                            matchGradient[m + 18] +=      t  *      u  * (1 - v) * s;
                            matchGradient[m + 21] +=      t  *      u  *      v  * s;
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
        double[] w = new double[3];
        double sw;
        double smoothEnergy = 0;

        for (int i = 0; i < 24; i += 12) {
            double wnorm = 0;
            /*          -======+
             *        //|    //|
             *      + ======-  |
             *      |   |   |  |
             *      |   -===|==+
             *      | //    |//
             *      +=======-
             */
            for (int j = 0; j < 3; j++) {
                w[j] = point[i + 9 + j] - point[i + 6 + j] - point[i + 3 + j] + point[i + j];
                wnorm += w[j] * w[j];
            }
            sw = 2;
            if (spatialWeights != null) {
                sw = 2 * spatialWeights[i / 3];
            }
            smoothEnergy += sw * wnorm;
            sw *= 2;
            for (int j = 0; j < 3; j++) {
                gradient[i + 9 + j] += sw * w[j];
                gradient[i + 6 + j] -= sw * w[j];
                gradient[i + 3 + j] -= sw * w[j];
                gradient[i + j]     += sw * w[j];
            }
        }
        /*         -======+
         *        / ||   / ||
         *      - ======+  ||
         *      ||  ||  || ||
         *      ||  +===||=-
         *      ||/     ||/
         *      +=======-
         */
        for (int i = 0; i < 12; i += 6) {
            double wnorm = 0;
            for (int j = 0; j < 3; j++) {
                w[j] = point[i + 15 + j] - point[i + 12 + j] - point[i + 3 + j] + point[i + j];
                wnorm += w[j] * w[j];
            }
            sw = 2;
            if (spatialWeights != null) {
                sw = 2 * spatialWeights[i / 3];
            }
            smoothEnergy += sw * wnorm;
            sw *= 2;
            for (int j = 0; j < 3; j++) {
                gradient[i + 15 + j] += sw * w[j];
                gradient[i + 12 + j] -= sw * w[j];
                gradient[i + 3 + j]  -= sw * w[j];
                gradient[i + j]      += sw * w[j];
            }
            /*         + ---- +
             *       //||    //||
             *      - ----- -  ||
             *      || ||   || ||
             *      ||  - --|| -
             *      ||//    ||//
             *      + ----- +
             */
        }
        for (int i = 0; i < 6; i += 3) {
            double wnorm = 0;
            for (int j = 0; j < 3; j++) {
                w[j] = point[i + 18 + j] - point[i + 12 + j] - point[i + 6 + j] + point[i + j];
                wnorm += w[j] * w[j];
            }
            sw = 2;
            if (spatialWeights != null) {
                sw = 2 * spatialWeights[i / 3];
            }
            smoothEnergy += sw * wnorm;
            sw *= 2;
            for (int j = 0; j < 3; j++) {
                gradient[i + 18 + j] += sw * w[j];
                gradient[i + 12 + j] -= sw * w[j];
                gradient[i + 6 + j]  -= sw * w[j];
                gradient[i + j]      += sw * w[j];
            }
        }

        for (int i = 0; i < gradient.length; i++) {
            gradient[i] *= deformationWeight / nCtrl;
        }
        smoothEnergy *= deformationWeight / nCtrl;
        return smoothEnergy;
    }

    @Override
    public double computeValGrad(double[] point, double[] gradient)
    {
        ctrlCoords = point;
        long t0 = System.currentTimeMillis();
        matchEnergy = 0;
        Arrays.fill(gradient,0);
        Arrays.fill(matchGradient,0);
        Arrays.fill(deformationGradient,0);
        ComputeValGrad cVG = new ComputeValGrad(point, 1, 0);
        cVG.run();
        matchEnergy = cVG.getMatchValue() /  nSrc;
        matchGradient = cVG.getMatchGradient();
        
//        ComputeValGrad[] computeThreads = new ComputeValGrad[nThreads];
//        Thread[] workThreads = new Thread[nThreads];
//        for (int iThread = 0; iThread < nThreads; iThread++) {
//            computeThreads[iThread] = new ComputeValGrad(point, nThreads, iThread);
//            workThreads[iThread] = new Thread(computeThreads[iThread]);
//            workThreads[iThread].start();
//        }
//        for (Thread workThread : workThreads) {
//            try {
//                workThread.join();
//            }catch (InterruptedException e) {
//            }
//        }
//        for (int iThread = 0; iThread < nThreads; iThread++) {
//            matchEnergy += computeThreads[iThread].getMatchValue();
//            double[] thrGr = computeThreads[iThread].getMatchGradient();
//            for (int i = 0; i < thrGr.length; i++) 
//                matchGradient[i] += thrGr[i];
//        }
        matchEnergy /= nSrc;
        deformationEnergy = computeDeformationValGrad(point, deformationGradient);

        for (int i = 0; i < gradient.length; i++) {
            matchGradient[i] /= nSrc;
            gradient[i] = deformationGradient[i] + matchGradient[i];
        }

//        System.out.printf("%8.3f %8.3f %8.3f",
//                         matchEnergy, deformationEnergy, matchEnergy + deformationEnergy + volumeEnergy);
        for (int i = 0; i < 8; i++) {
            System.out.printf(" %8.3f %8.3f %8.3f    ", 
                    point[3 * i], point[3 * i + 1], point[3 * i + 2]);
            System.out.printf(" %8.3f %8.3f %8.3f    ", 
                    matchGradient[3 * i], matchGradient[3 * i + 1], matchGradient[3 * i + 2]);
            System.out.printf(" %8.3f %8.3f %8.3f    ", 
                    deformationGradient[3 * i], deformationGradient[3 * i + 1], deformationGradient[3 * i + 2]);
            System.out.printf(" %8.3f %8.3f %8.3f %n", 
                    gradient[3 * i], gradient[3 * i + 1], gradient[3 * i + 2]);
        }
        evaluations += 1;
        totalMillis += System.currentTimeMillis() - t0;
        return matchEnergy + deformationEnergy;
    }

}
