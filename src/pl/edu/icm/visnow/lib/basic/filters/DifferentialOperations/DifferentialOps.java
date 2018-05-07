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

package pl.edu.icm.visnow.lib.basic.filters.DifferentialOperations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static java.lang.Math.*;
import org.apache.log4j.Logger;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.*;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import pl.edu.icm.visnow.lib.basic.filters.DifferentialOperations.DifferentialOperationsShared.*;
import static pl.edu.icm.visnow.lib.basic.filters.DifferentialOperations.DifferentialOperationsShared.ScalarOperation.*;
import static pl.edu.icm.visnow.lib.basic.filters.DifferentialOperations.DifferentialOperationsShared.VectorOperation.*;
import static pl.edu.icm.visnow.lib.basic.filters.DifferentialOperations.DifferentialOperationsShared.TimeOperation.*;
import static pl.edu.icm.visnow.lib.utils.numeric.FiniteDifferences.Derivatives.*;
import pl.edu.icm.visnow.lib.utils.numeric.FiniteDifferences.InvertedJacobian;
import pl.edu.icm.visnow.lib.utils.numeric.PointwiseLinearAlgebra2D;
import pl.edu.icm.visnow.lib.utils.numeric.PointwiseLinearAlgebra3D;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski
 * <p>
 * University of Warsaw, ICM
 */
public class DifferentialOps
{

    private static final Logger LOGGER = Logger.getLogger(DifferentialOps.class);

    private static void computeD_Dt(float[] times, float[][] dIn, float[][] dOut)
    {
        int nTimesteps = dIn.length;
        for (int timestep = 0; timestep < nTimesteps; timestep++) {
            int tstep0 = timestep;
            int tstep1 = timestep > 0 ? timestep - 1: timestep + 2;
            int tstep2 = timestep < nTimesteps - 1 ? timestep + 1 : timestep - 2;
            float t0 = times[tstep0];
            float t1 = times[tstep1];
            float t2 = times[tstep2];
            float[] v0 = dIn[tstep0];
            float[] v1 = dIn[tstep1];
            float[] v2 = dIn[tstep2];
            float[] dv = dOut[timestep];
            float a1 = 1 / ((t2 - t1) * (t1 - t0));
            float a2 = 1 / ((t2 - t1) * (t2 - t0));
            float b1 = (t2 + t0) / ((t1 - t2) * (t1 - t0));
            float b2 = (t1 + t0) / ((t1 - t2) * (t2 - t0));
            for (int j = 0; j < dv.length; j++) {
                float u1 = v1[j] - v0[j];
                float u2 = v2[j] - v0[j];
                float a = u2 * a2 - u1 * a1;
                float b = u2 * b2 - u1 * b1;
                dv[j] = 2 * a * t0 + b;
            }
        }
    }
    
    public static Field compute(Field inField,
            HashMap<String, ScalarOperation[]> scalarOps,
            HashMap<String, VectorOperation[]> vectorOps,
            HashMap<String, TimeOperation[]> timeOps,
            boolean computeFully, int nThreads)
    {
        return compute(inField, scalarOps, vectorOps, timeOps, computeFully, null, nThreads);
    }

    public static Field compute(Field inField,
            HashMap<String, ScalarOperation[]> scalarOps,
            HashMap<String, VectorOperation[]> vectorOps,
            HashMap<String, TimeOperation[]> timeOps,
            boolean computeFully, ProgressAgent progressAgent, int nThreads)
    {
        Field outField;

        int[] dims;
        int dim, nData;

        float[] invJacobian;


        outField = inField.cloneShallow();
        nData = (int)inField.getNNodes();
        if (inField instanceof RegularField) {
            RegularField regInField = (RegularField)inField;
            dims = regInField.getDims();
            dim = dims.length;
            invJacobian = InvertedJacobian.computeInvertedJacobian(VisNow.availableProcessors(), regInField);
            if (scalarOps != null) {
                for (Map.Entry<String, ScalarOperation[]> entry : scalarOps.entrySet()) {
                    DataArray outGrad = null, outGradNorm = null, outNormalizedGradient = null,
                            outHessian = null, outLaplacian = null;
                    DataArray[] outGradCmp       = new DataArray[dim];
                    DataArray[] outHessianEigval = new DataArray[dim];
                    DataArray[] outHessianEigvec = new DataArray[dim];
                    List<ScalarOperation> scalarOperations = Arrays.asList((ScalarOperation[]) entry.getValue());
                    if (scalarOperations.size() > 0) {
                        DataArray da = regInField.getComponent(entry.getKey());
                        if (scalarOperations.contains(GRADIENT))
                            outGrad = DataArray.create(FIELD_DATA_FLOAT, nData, dim,
                                    da.getName() + "_grad", da.getUnit() + "/m",
                                    da.getUserData());
        //                    System.out.println("GRADIENT"+scalarOperations.contains(GRADIENT) );
                        if (scalarOperations.contains(GRADIENT_NORM))
                            outGradNorm = DataArray.create(FIELD_DATA_FLOAT, nData, 1,
                                    da.getName() + "_gradNorm", da.getUnit() + "/m",
                                    da.getUserData());
        //                    System.out.println("GRADIENT_NORM"+scalarOperations.contains(GRADIENT_NORM) );
                        if (scalarOperations.contains(NORMALIZED_GRADIENT))
                            outNormalizedGradient = DataArray.create(FIELD_DATA_FLOAT, nData, dim,
                                    da.getName() + "_normGrad", da.getUnit() + "/m",
                                    da.getUserData());
        //                    System.out.println("NORMALIZED_GRADIENT"+scalarOperations.contains(NORMALIZED_GRADIENT) );
                        if (scalarOperations.contains(GRADIENT_COMPONENTS))
                            for (int coord = 0; coord < dim; coord++)
                                outGradCmp[coord] = DataArray.create(FIELD_DATA_FLOAT, nData, 1,
                                        da.getName() + "_d" + coord, da.getUnit() + "/m",
                                        da.getUserData());
        //                    System.out.println("GRADIENT_COMPONENTS"+scalarOperations.contains(GRADIENT_COMPONENTS));
                        if (scalarOperations.contains(LAPLACIAN))
                            outLaplacian = DataArray.create(FIELD_DATA_FLOAT, nData, 1,
                                    da.getName() + "_lap", da.getUnit() + "/m^2",
                                    da.getUserData());
        //                    System.out.println("GRADIENT_NORM"+scalarOperations.contains(GRADIENT_NORM) );
                        if (scalarOperations.contains(HESSIAN))
                            outHessian = DataArray.create(FIELD_DATA_FLOAT, nData,
                                    (dim * (dim + 1)) / 2, da.getName() + "_hessian",
                                    da.getUnit() + "/m^2", da.getUserData());
        //                    System.out.println("HESSIAN"+scalarOperations.contains(HESSIAN) );
                        if (scalarOperations.contains(HESSIAN_EIGEN))
                            for (int coord = 0; coord < dim; coord++) {
                                outHessianEigval[coord] = DataArray.create(FIELD_DATA_FLOAT, nData, 1,
                                        da.getName() + "_eigval" + coord, "",
                                        da.getUserData());
                                outHessianEigvec[coord] = DataArray.create(FIELD_DATA_FLOAT, nData, dim,
                                        da.getName() + "_eigvec" + coord, "",
                                        da.getUserData());
                            }
        //                    System.out.println("HESSIAN_EIGEN"+scalarOperations.contains(HESSIAN_EIGEN) );

                        int nTimesteps = computeFully ? da.getNFrames() : 1;
                        for (int timestep = 0; timestep < nTimesteps; timestep++) {
                            float time = da.getTime(timestep);
                            float[] fda = computeFully
                                    ? da.getRawArray(time).getFloatData()
                                    : da.getRawArray().getFloatData();

                            //first derivative must be computed and stored
                            float[] grad = computeDerivatives(nThreads, regInField.getDims(), fda, invJacobian);
                            if (progressAgent != null)
                                progressAgent.increase();
                            if (outGrad != null)
                                outGrad.addRawArray(new FloatLargeArray(grad), time);

                            if (outGradNorm != null) {
                                float[] gnorm = new float[nData];
                                for (int k = 0, l = 0; k < nData; k++) {
                                    double s = 0;
                                    for (int m = 0; m < dim; m++, l++)
                                        s += grad[l] * grad[l];
                                    gnorm[k] = (float) sqrt(s);
                                }
                                outGradNorm.addRawArray(new FloatLargeArray(gnorm), time);
                                if (progressAgent != null)
                                    progressAgent.increase();
                            }

                            if (outNormalizedGradient != null) {
                                float[] normg = new float[dim * nData];
                                for (int k = 0, l = 0, n = 0; k < nData; k++) {
                                    float s = 0;
                                    for (int m = 0; m < dim; m++, l++)
                                        s += grad[l] * grad[l];
                                    if (s == 0)
                                        for (int m = 0; m < dim; m++, n++)
                                            normg[n] = 0;
                                    else {
                                        s = 1 / (float) sqrt(s);
                                        for (int m = 0; m < dim; m++, n++)
                                            normg[n] = grad[n] * s;
                                    }
                                }
                                outNormalizedGradient.addRawArray(new FloatLargeArray(normg), time);
                                if (progressAgent != null)
                                    progressAgent.increase();
                            }

                            if (scalarOperations.contains(GRADIENT_COMPONENTS))
                                for (int coord = 0; coord < dim; coord++) {
                                    float[] cmp = new float[nData];
                                    for (int k = 0, l = coord; k < nData; k++, l += dim)
                                        cmp[k] = grad[l];
                                    if (outGradCmp[coord] != null)
                                        outGradCmp[coord].addRawArray(new FloatLargeArray(cmp), time);
                                    if (progressAgent != null)
                                        progressAgent.increase();
                                }

                            //second derivatives
                            if (scalarOperations.contains(LAPLACIAN)
                                    || scalarOperations.contains(HESSIAN)
                                    || scalarOperations.contains(HESSIAN_EIGEN)) {
                                float[] d2 = computeDerivatives(nThreads, regInField.getDims(), grad, invJacobian);
                                float[] h = symmetrize(dim, d2);

                                if (outLaplacian != null) {
                                    float[] lapl = new float[nData];
                                    if (dim == 3)
                                        for (int k = 0, l = 0; k < nData; k++, l += 6)
                                            lapl[k] = h[l] + h[l + 3] + h[l + 5];
                                    else if (dim == 2)
                                        for (int k = 0, l = 0; k < nData; k++, l += 3)
                                            lapl[k] = h[l] + h[l + 2];
                                    outLaplacian.addRawArray(new FloatLargeArray(lapl), time);
                                    if (progressAgent != null)
                                        progressAgent.increase();
                                }

                                if (outHessian != null) {
                                    outHessian.addRawArray(new FloatLargeArray(h), time);
                                    if (progressAgent != null)
                                        progressAgent.increase();
                                }

                                if (scalarOperations.contains(HESSIAN_EIGEN)) {
                                    float[][] hEigV = new float[dim][nData];
                                    float[][] hEigR = new float[dim][nData * dim];
                                    if (dim == 3)
                                        PointwiseLinearAlgebra3D.symEigen(nThreads, h, hEigV, hEigR);
                                    else
                                        PointwiseLinearAlgebra2D.symEigen(nThreads, h, hEigV, hEigR);
                                    for (int coord = 0; coord < dim; coord++) {
                                        if (outHessianEigval[coord] != null) {
                                            outHessianEigval[coord].addRawArray(new FloatLargeArray(hEigV[coord]), time);
                                            outHessianEigvec[coord].addRawArray(new FloatLargeArray(hEigR[coord]), time);
                                        }
                                        if (progressAgent != null)
                                            progressAgent.increase();
                                    }
                                }
                            }
                        }
                        if (outGrad != null)
                            outField.addComponent(outGrad);
                        if (outGradNorm != null)
                            outField.addComponent(outGradNorm);
                        if (outNormalizedGradient != null) 
                            outField.addComponent(outNormalizedGradient);
                        if (scalarOperations.contains(GRADIENT_COMPONENTS))
                            for (int coord = 0; coord < dim; coord++)
                                outField.addComponent(outGradCmp[coord]);
                        if (outLaplacian != null)
                            outField.addComponent(outLaplacian);
                        if (outHessian != null)
                            outField.addComponent(outHessian);
                        if (scalarOperations.contains(HESSIAN_EIGEN))
                            for (int coord = 0; coord < dim; coord++) {
                                outField.addComponent(outHessianEigval[coord]);
                                outField.addComponent(outHessianEigvec[coord]);
                            }
                    }
                }
            }

            if (vectorOps != null)
                for (Map.Entry<String, VectorOperation[]> entry : vectorOps.entrySet()) {
                    DataArray outDiv = null, outRot = null;
                    DataArray[] outDerivCmp = new DataArray[dim];
                    List<VectorOperation> vectorOperations = Arrays.asList((VectorOperation[]) entry.getValue());
                    if (vectorOperations.size() > 0) {
                        DataArray da = regInField.getComponent(entry.getKey());
                        int vLen = da.getVectorLength();
                        if (vLen != dim)
                            continue;
                        if (vectorOperations.contains(DERIV_COMPONENTS))
                            for (int coord = 0; coord < dim; coord++)
                                outDerivCmp[coord] = DataArray.create(FIELD_DATA_FLOAT, nData, dim,
                                        da.getName() + "_d" + coord, da.getUnit() + "/m",
                                        da.getUserData());
                        if (vectorOperations.contains(DIV))
                            outDiv = DataArray.create(FIELD_DATA_FLOAT, nData, 1,
                                    da.getName() + "_div", da.getUnit() + "/m",
                                    da.getUserData());
                        if (vectorOperations.contains(ROT))
                            if (dim == 3)
                                outRot = DataArray.create(FIELD_DATA_FLOAT, nData, dim,
                                        da.getName() + "_rot", da.getUnit() + "/m",
                                        da.getUserData());
                            else if (dim == 2)
                                outRot = DataArray.create(FIELD_DATA_FLOAT, nData, 1,
                                        da.getName() + "_rot", da.getUnit() + "/m",
                                        da.getUserData());
                        int nTimesteps = computeFully ? da.getNFrames() : 1;
                        for (int timestep = 0; timestep < nTimesteps; timestep++) {
                            float time = da.getTime(timestep);
                            float[] fda = computeFully
                                    ? da.getRawArray(time).getFloatData()
                                    : da.getRawArray().getFloatData();
                            float[] h = computeDerivatives(nThreads, regInField.getDims(), fda, invJacobian);
                            if (vectorOperations.contains(DERIV)) {
                                for (int k = 0; k < dim; k++) {
                                    float[] dta = new float[dim * nData];
                                    for (int l = 0, m = 0; l < nData; l++)
                                        for (int p = 0, n = dim * (dim * l + k); p < dim; p++, m++, n++)
                                            dta[m] = h[n];
                                    outDerivCmp[k].addRawArray(new FloatLargeArray(dta), time);
                                }
                                if (progressAgent != null)
                                    progressAgent.increase();
                            }

                            if (outDiv != null) {

                                float[] div = new float[nData];
                                for (int k = 0, l = 0; k < nData; k++, l += dim * dim) {
                                    float s = 0;
                                    for (int m = 0; m < dim; m++)
                                        s += h[l + m * (dim + 1)];
                                    div[k] = s;
                                }
                                outDiv.addRawArray(new FloatLargeArray(div), time);
                                if (progressAgent != null)
                                    progressAgent.increase();
                            }

                            if (outRot != null) {
                                float[] rot;
                                if (dim == 3) {
                                    rot = new float[dim * nData];
                                    for (int k = 0, l = 0, n = 0; k < nData; k++, l += 3, n += 9) {
                                        rot[l] = h[n + 7] - h[n + 5];
                                        rot[l + 1] = h[n + 2] - h[n + 6];
                                        rot[l + 2] = h[n + 3] - h[n + 1];
                                    }
                                } else {
                                    rot = new float[nData];
                                    for (int k = 0, n = 0; k < nData; k++, n += 4)
                                        rot[k] = h[n + 2] - h[n + 1];
                                }
                                outRot.addRawArray(new FloatLargeArray(rot), time);
                                if (progressAgent != null)
                                    progressAgent.increase();
                            }
                        }
                        if (vectorOperations.contains(DERIV_COMPONENTS))
                            for (int coord = 0; coord < dim; coord++)
                                outField.addComponent(outDerivCmp[coord]);
                        if (vectorOperations.contains(DIV))
                            outField.addComponent(outDiv);
                        if (vectorOperations.contains(ROT))
                            outField.addComponent(outRot);
                    }
                }
        }
        
        if (timeOps != null) {
            for (Map.Entry<String, TimeOperation[]> entry : timeOps.entrySet()) {
                List<TimeOperation> timeOperations = Arrays.asList((TimeOperation[]) entry.getValue());
                String name = entry.getKey();
                int vLen, nTimesteps;
                TimeData td;
                if (timeOperations.size() > 0) {
                    if (name.equals("coords")) {
                        td = inField.getCoords();
                        vLen = 3;
                        nTimesteps = td.getNSteps();
                    }
                    else {
                        DataArray da = inField.getComponent(entry.getKey());
                        td = da.getTimeData();
                        vLen = da.getVectorLength();
                        nTimesteps = da.getNFrames();
                    }
                    
                    if (nTimesteps < 2)
                        continue;
                    //first derivative must be computed and stored
                    float[][] dIn  = new float[nTimesteps][];
                    float[] times  = td.getTimesAsArray();
                    for (int i = 0; i < nTimesteps; i++) {
                        float time = times[i];
                        dIn[i] = td.getValue(time).getFloatData();
                    }
                    float[][] dOut = new float[nTimesteps][nData * vLen];
                    if (times.length > 2) // if three or more time moments are available, quadratic interpolation is used
                        computeD_Dt(times, dIn, dOut);
                    else {
                        float dt = times[1] - times[0];
                        for (int i = 0; i < dOut[0].length; i++) 
                            dOut[0][i] = dOut[1][i] = (dIn[1][i] - dIn[0][i]) / dt;
                    }
                    if (timeOperations.contains(D_DT)) {
                        DataArray d_dt = DataArray.create(FIELD_DATA_FLOAT, nData, vLen,
                                "d_" + name + "_dt", "", new String[] {});
                        for (int i = 0; i < dOut.length; i++) 
                            d_dt.addRawArray(new FloatLargeArray(dOut[i]), times[i]);
                        outField.addComponent(d_dt);
                    }
                    if (timeOperations.contains(D2_DT2)) {
                        DataArray d2_dt2 = DataArray.create(FIELD_DATA_FLOAT, nData, vLen,
                                "d2_" + name + "_dt2", "", new String[] {});
                        float[][] dOut2 = new float[nTimesteps][nData * vLen]; 
                        if (times.length > 2)
                            computeD_Dt(times, dOut, dOut2);   
                        else {
                            float dt = times[1] - times[0];
                            for (int i = 0; i < dOut[0].length; i++) 
                                dOut2[0][i] = dOut2[1][i] = (dOut[1][i] - dOut[0][i]) / dt;
                        }
                        for (int i = 0; i < dOut2.length; i++) 
                            d2_dt2.addRawArray(new FloatLargeArray(dOut2[i]), times[i]);
                        outField.addComponent(d2_dt2);
                    }
                }
            }
        }
        return outField;
    }

    public static void main(String[] args)
    {
        float[] t = {-2, -1, 0, 1, 2, 4, 8, 16};
        float[] v = {4, 1, 0, 1, 4, 16, 64, 256};
        for (int i = 0; i < t.length; i++) {
            float t0 = t[i];
            float t1 = i > 0 ? t[i - 1] : t[i + 2];
            float t2 = i < t.length - 1 ? t[i + 1] : t[i - 2];
            float v0 = v[i];
            float v1 = i > 0 ? v[i - 1] : v[i + 2];
            float v2 = i < t.length - 1 ? v[i + 1] : v[i - 2];
            float a1 = 1 / ((t2 - t1) * (t1 - t0));
            float a2 = 1 / ((t2 - t1) * (t2 - t0));
            float b1 = (t2 + t0) / ((t1 - t2) * (t1 - t0));
            float b2 = (t1 + t0) / ((t1 - t2) * (t2 - t0));
            float a = (v2 - v0) * a2 - (v1 - v0) * a1;
            float b = (v2 - v0) * b2 - (v1 - v0) * b1;
            System.out.printf("%5.1f %5.1f %5.1f   %5.1f %5.1f %5.1f  %5.1f %5.1f %10.5f%n",
                    t1, t0, t2, v1, v0, v2, a, b, 2 * a * t0 + b);
        }
    }
}
