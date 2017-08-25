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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.numeric.splines;
/**
 *
 * @author Krzysztof S. Nowinski
 * <p>
 * University of Warsaw, ICM
 */
public class SplineValueGradientDP
{

    private static double vCoeff(int i, double x)
    {
        switch (i) {
        case -1:
            return ((-.5 * x + 1.0) * x - .5) * x;
        case 0:
            return (1.5 * x - 2.5) * x * x + 1.;
        case 1:
            return ((-1.5 * x + 2.) * x + .5) * x;
        case 2:
            return (.5 * x - .5) * x * x;
        }
        return 0;
    }
    
    private static double gCoeff(int i, double x)
    {
        switch (i) {
        case -1:
            return (-1.5 * x + 2.0) * x - .5;
        case 0:
            return (4.5 * x - 5.0) * x;
        case 1:
            return (-4.5 * x + 4.) * x + .5;
        case 2:
            return (1.5 * x - 1.) * x;
        }
        return 0;
    }
    
    public static double getSplineValueGradient3D(double[] target, int[] tDims, 
                                                  double[] coords, double[] gradient)
    {
        int off1 = tDims[0];
        int off2 = tDims[0] * tDims[1];
        double u = coords[0];
        double v = coords[1];
        double w = coords[2];
        double val = 0;
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] = 0;
        }
        int i = Math.min(Math.max((int) u, 0), tDims[0] - 1);
        u -= i;
        int j = Math.min(Math.max((int) v, 0), tDims[1] - 1);
        v -= j;
        int k = Math.min(Math.max((int) w, 0), tDims[2] - 1);
        w -= k;
        double vu, vv, vw, du, dv, dw;
        for (int k1 = -1; k1 < 3; k1++) {
            vw = vCoeff(k1, w);
            dw = gCoeff(k1, w);
            for (int j1 = -1; j1 < 3; j1++) {
                vv = vCoeff(j1, v);
                dv = gCoeff(j1, v);
                for (int i1 = -1; i1 < 3; i1++) {
                    vu = vCoeff(i1, u);
                    du = gCoeff(i1, u);
                    double t = target[Math.max(0, Math.min(k + k1, tDims[2] - 1)) * off2 + 
                                      Math.max(0, Math.min(j + j1, tDims[1] - 1)) * off1 +
                                      Math.max(0, Math.min(i + i1, tDims[0] - 1))];
                    val += t * vu * vv * vw;
                    gradient[0] += 2.0 * t * du * vv * vw;
                    gradient[1] += 2.0 * t * vu * dv * vw;
                    gradient[2] += 2.0 * t * vu * vv * dw;
                }
            }
        }
        return val;
    }

    public static double getSplineValueGradient2D(double[] target, int[] tDims, 
                                                  double[] coords, double[] gradient)
    {
        double u = coords[0];
        double v = coords[1];
        double val = 0;
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] = 0;
        }
        int off1 = tDims[0];
        int i = Math.min(Math.max((int) u, 0), tDims[0] - 1);
        u -= i;
        int j = Math.min(Math.max((int) v, 0), tDims[1] - 1);
        v -= j;
        double vu, vv, du, dv;
        for (int j1 = -1; j1 < 3; j1++) {
            vv = vCoeff(j1, v);
            dv = gCoeff(j1, v);
            for (int i1 = -1; i1 < 3; i1++) {
                vu = vCoeff(i1, u);
                du = gCoeff(i1, u);
                double t = target[Math.max(0, Math.min(j + j1, tDims[1] - 1)) * off1 + 
                                  Math.max(0, Math.min(i + i1, tDims[0] - 1))];
                val += t * vu * vv;
                gradient[0] += 2.0 * t * du * vv;
                gradient[1] += 2.0 * t * vu * dv;
            }
        }
        return val;
    }

    public static double getSplineValueGradient1D(double[] target, int[] tDims, 
                                                  double coord, double[] gradient)
    {
        double u = coord;
        double val = 0;
        for (int i = 0; i < gradient.length; i++) {
            gradient[i] = 0;
        }
        int i = Math.min(Math.max((int) u, 0), tDims[0] - 1);
        u -= i;
        double vu = 0;
        double du = 0;
        for (int i1 = -1; i1 < 3; i1++) {
            vu = vCoeff(i1, u);
            du = gCoeff(i1, u);
            double t = target[Math.max(0, Math.min(i + i1, tDims[0] - 1))];
            val += t * vu;
            gradient[0] += 2.0 * t * du;
        }
        return val;
    }
    
    private SplineValueGradientDP()
    {
    }

}
