/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.utils.field;

import java.util.ArrayList;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.SimplexPosition;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.PointField;
import org.visnow.jscic.TimeData;



public class FieldInterpolateToMesh
{

    private static class PartialAffineInterpolation implements Runnable
    {
        private final int nThreads;
        private final int iThread;
        
        private final int[] dims;
        private final int nDims;
        private final float[][] affine;
        private final float[][] invAffine;
        private final TimeData[] inData;
        private final int[] vLens;
        private final boolean[] isNumeric;
        
        private final long nMeshNodes;
        private final FloatLargeArray meshCoords;
        private final TimeData[] outData;
        private final LogicLargeArray valid;

        public PartialAffineInterpolation(int nThreads, int iThread, 
                                          RegularField inField, 
                                          TimeData[] inData, int[] vLens, boolean[] isNumeric,
                                          FloatLargeArray meshCoords, 
                                          TimeData[] outData, LogicLargeArray valid)
        {
            this.nThreads =   nThreads;
            this.iThread =    iThread;
            this.dims =       inField.getDims();
            this.nDims =      dims.length;
            this.affine =     inField.getAffine();
            this.invAffine =  inField.getInvAffine();
            
            this.inData =     inData;
            this.vLens =      vLens;
            this.isNumeric =  isNumeric;
            
            this.meshCoords = meshCoords;
            this.nMeshNodes = meshCoords.length() / 3;
            this.outData =    outData;
            this.valid =      valid;
        }

        
        @Override
        public void run()
        {
            long kstart = (iThread *      nMeshNodes) / nThreads;
            long kend =  ((iThread + 1) * nMeshNodes) / nThreads;
            nodeLoop:    
            for (long node = kstart; node < kend; node++) {
                try {
                    float[] p = new float[nDims];
                    float[] q = new float[nDims];
                    int inexact = 0;
                    int[] in = new int[nDims];
                    for (int i = 0; i < nDims; i++)
                        p[i] = meshCoords.get(3 * node + i) - affine[3][i];
                    for (int i = 0; i < nDims; i++) {
                        q[i] = 0;
                        for (int k = 0; k < nDims; k++)
                            q[i] += invAffine[k][i] * p[k];
                        if (q[i] < 0 || q[i] > dims[i] - 1) {
                            valid.setBoolean(node, false);
                            continue nodeLoop;
                        }
                        in[i] = (int)q[i];
                        q[i] -= in[i];
                        if (q[i] != 0)
                            inexact |= (1 << i);
                    }
                    long[] boxIndices;
                    float[] coeffs;
                    long ind = nDims == 3 ? 
                               ((long)in[2] * dims[1] + in[1]) * dims[0] + in[0] : 
                                (long)in[1] * dims[0] + in[0];
                    switch (inexact) {
                    case 0:
                        boxIndices = new long[] {ind};
                        coeffs = new float[]    {1};
                        break;
                    case 1:
                        boxIndices = new long[] {ind,      ind + 1};
                        coeffs = new float[]    {1 - q[0], q[0]};
                        break;
                    case 2:
                        boxIndices = new long[] {ind,      ind + dims[0]};
                        coeffs = new float[]    {1 - q[1], q[1]};
                        break;
                    case 3:
                        boxIndices = new long[] {ind,                               ind + 1,     ind + dims[0], ind + dims[0] + 1};
                        coeffs = new float[]    {(1 - q[1]) * (1 - q[0]), (1 - q[1]) * q[0], q[1] * (1 - q[0]),       q[1] * q[0]};
                        break;
                    case 4:
                        boxIndices = new long[] {ind,      ind + dims[0] * dims[1]};
                        coeffs = new float[]    {1 - q[2], q[2]};
                        break;
                    case 5:
                        boxIndices = new long[] {ind, ind + 1, ind + dims[0] * dims[1], ind + dims[0] * dims[1] + 1};
                        coeffs = new float[]    {(1 - q[2]) * (1 - q[0]), (1 - q[2]) * q[0], q[2] * (1 - q[0]), q[2] * q[0]};
                        break;
                    case 6:
                        boxIndices = new long[] {ind, ind + dims[0], ind + dims[0] * dims[1], ind + dims[0] * dims[1] + dims[0]};
                        coeffs = new float[]    {(1 - q[2]) * (1 - q[1]), (1 - q[2]) * q[1], q[2] * (1 - q[1]), q[2] * q[1]};
                        break;
                    case 7:
                        boxIndices = new long[] {ind,                                  ind + 1, 
                                                 ind + dims[0],                        ind + dims[0] + 1,
                                                 ind + dims[0] * dims[1],              ind + dims[0] * dims[1] + 1, 
                                                 ind + dims[0] * dims[1] + dims[0],    ind + dims[0] * dims[1] + dims[0] + 1};
                        coeffs = new float[]    {(1 - q[2]) * (1 - q[1]) * (1 - q[0]), (1 - q[2]) * (1 - q[1]) * q[0], 
                                                 (1 - q[2]) *      q[1]  * (1 - q[0]), (1 - q[2]) *      q[1]  * q[0],
                                                      q[2]  * (1 - q[1]) * (1 - q[0]),      q[2] *  (1 - q[1]) * q[0], 
                                                      q[2]  *      q[1]  * (1 - q[0]),      q[2] *       q[1] *  q[0]};
                        break;
                    default:
                        boxIndices = new long[] {ind};
                        coeffs = new float[]    {1};
                        break;    
                    }
                    for (int iData = 0; iData < inData.length; iData++) {
                        int vLen = vLens[iData];
                        for (int timeStep = 0; timeStep < inData[iData].getNSteps(); timeStep++){
                            float t = inData[iData].getTime(timeStep);
                            LargeArray inArr =  inData[iData].getValue(t);
                            LargeArray outArr = outData[iData].getValue(t);
                            float[] outv = new float[vLen];
                            for (int i = 0; i < coeffs.length; i++) 
                                for (int j = 0; j < outv.length; j++) 
                                    outv[j] += coeffs[i] * inArr.getFloat(vLen * boxIndices[i]);
                            for (int j = 0; j < outv.length; j++)
                                outArr.setFloat(vLen * node + j, outv[j]);
                        }
                    }
                    valid.setBoolean(node, true);
                } catch (Exception e) {
                    valid.setBoolean(node, false);
                }
            }
        }
    }
        
    private static void interpolateAffine(RegularField inField, FloatLargeArray meshCoords, 
                                          TimeData[] inData, int[] vLens,  boolean[] isNumeric,
                                          TimeData[] outData, LogicLargeArray valid)
    {  
        int nThreads = (int)Math.min(meshCoords.length() / 3, org.visnow.vn.system.main.VisNow.availableProcessors());
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = 
                    new Thread(new PartialAffineInterpolation(nThreads, iThread, 
                                                              inField, inData, vLens, isNumeric,
                                                              meshCoords, 
                                                              outData, valid));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
    } 
        
    private static void interpolateAffine(RegularField inField, float[] meshCoords, 
                                          TimeData[] inData, int[] vLens,  boolean[] isNumeric,
                                          TimeData[] outData, LogicLargeArray valid)
    {
        interpolateAffine(inField, new FloatLargeArray(meshCoords), 
                          inData, vLens, isNumeric, outData, valid);
    }

    private static class PartialInterpolation implements Runnable
    {
        private final int nThreads;
        private final int iThread;
        
        private final Field inField;
        private final int trueDim;
        private final TimeData[] inData;
        private final int[] vLens;
        private final boolean[] isNumeric;
                
        private final long nMeshNodes;
        private final FloatLargeArray meshCoords;
        private final TimeData[] outData;
        private final LogicLargeArray valid;

        public PartialInterpolation(int nThreads, int iThread, 
                                    Field inField, TimeData[] inData, int[] vLens, boolean[] isNumeric,
                                    long nMeshNodes, FloatLargeArray meshCoords, 
                                    TimeData[] outData, LogicLargeArray valid)
        {
            this.nThreads =   nThreads;
            this.iThread =    iThread;
            this.inField =    inField;
            this.inData =     inData;
            this.vLens =      vLens;
            this.isNumeric =  isNumeric;
            this.nMeshNodes = nMeshNodes;
            this.meshCoords = meshCoords;
            this.outData =    outData;
            this.valid =      valid;
            this.trueDim =    inField.getTrueNSpace();
        }
        
        @Override
        public void run()
        {
            float[] fs = new float[trueDim];
            long kstart = (iThread *      nMeshNodes) / nThreads;
            long kend =  ((iThread + 1) * nMeshNodes) / nThreads;
            for (long node = kstart; node < kend; node++) {
                try {
                    LargeArrayUtils.arraycopy(meshCoords, 3 * node, fs, 0, fs.length);
                    SimplexPosition interp = inField.getFieldCoords(fs);
                    if (interp != null) {
                        float[] coeffs = interp.getCoords();
                        float maxc = coeffs[0];
                        int nearNode = 0;
                        for (int i = 1; i < coeffs.length; i++) 
                            if (coeffs[i] > maxc) {
                                maxc = coeffs[i];
                                nearNode = i;
                            }
                        int[] verts = interp.getVertices();
                        for (int iData = 0; iData < inData.length; iData++) {
                            int vLen = vLens[iData];
                            for (int timeStep = 0; timeStep < inData[iData].getNSteps(); timeStep++){
                                float t = inData[iData].getTime(timeStep);
                                LargeArray inArr =  inData[iData].getValue(t);
                                LargeArray outArr = outData[iData].getValue(t);
                                if (isNumeric[iData]) {
                                    float[] out = new float[vLen];
                                    for (int i = 0; i < out.length; i++)
                                        out[i] = 0;
                                    for (int i = 0; i < verts.length; i++) {
                                        int iv = verts[i];
                                        float c = coeffs[i];
                                        for (int j = 0; j < out.length; j++)
                                            out[j] += c * inArr.getFloat(iv * vLen + j);
                                    }
                                    for (int j = 0; j < out.length; j++)
                                        outArr.setFloat(vLen * node + j, out[j]);
                                }
                                else {
                                    LargeArrayUtils.arraycopy(inArr,  vLen * verts[nearNode], 
                                                              outArr, vLen * node, vLen);
                                }
                            }
                        }
                        valid.setBoolean(node, true);
                    } else 
                        valid.setBoolean(node, false);
                } catch (Exception e) {
                }
            }
        }
    }
    
    private static void interpolate(Field inField, FloatLargeArray meshCoords, 
                                          TimeData inData[], int[] vLens, boolean[] isNumeric,
                                          TimeData outData[], LogicLargeArray valid)
    {
        long nMeshNodes = meshCoords.length() / 3;
        if (inField.getGeoTree() == null) {
            System.out.println("creating cell tree");
            long start = System.currentTimeMillis();
            inField.createGeoTree();
            System.out.println("cell tree created in " + ((float) (System.currentTimeMillis() - start)) / 1000 + "seconds");
        }
        int nThreads = (int)Math.min(nMeshNodes, org.visnow.vn.system.main.VisNow.availableProcessors());
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = 
                    new Thread(new PartialInterpolation(nThreads, iThread, 
                                                        inField, inData, vLens, isNumeric,
                                                        nMeshNodes, meshCoords, 
                                                        outData, valid));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
    }
    
    /**
     * 
     * @param inField a true 2-dim or true 3-dim field to be interpolated to inMesh
     * @param  meshCoords coordinates to interpolate inField values
     * @return an inMesh shallow copy with the interpolated components
     */
    public static Field interpolate(Field inField, float[] meshCoords)
    {
        if (inField.getTrueNSpace() < 2)
            return null;
        int meshNNodes = meshCoords.length / 3;
        LogicLargeArray valid = new LogicLargeArray(meshNNodes);
        TimeData[] inData = new TimeData[inField.getNComponents()];
        TimeData[] outData = new TimeData[inField.getNComponents()];
        int[] vLens = new int[inField.getNComponents()];
        String[] names = new String[inField.getNComponents()];
        boolean[] isNumeric = new boolean[inField.getNComponents()];
        
        for (int i = 0; i < inField.getNComponents(); i++)
            {
                inData[i] =    inField.getComponent(i).getTimeData();
                vLens[i] =     inField.getComponent(i).getVectorLength();
                names[i] =     inField.getComponent(i).getName();
                outData[i] =   new TimeData(inData[i].getType());
                isNumeric[i] = inField.getComponent(i).isNumeric();
                long n = meshNNodes * vLens[i];
                for (int k = 0; k < inData[i].getNSteps(); k++)
                    outData[i].setValue(LargeArrayUtils.create(inData[i].getType().toLargeArrayType(), n), 
                                        inData[i].getTime(k));
            }
        PointField outField = new PointField(meshNNodes);
        outField.setCurrentCoords(new FloatLargeArray(meshCoords));
        if (inField.hasCoords()) 
            interpolate(inField, new FloatLargeArray(meshCoords), inData, vLens, isNumeric, outData, valid);
        else 
            interpolateAffine((RegularField) inField, meshCoords, inData, vLens, isNumeric, outData, valid);
        outField.setCurrentMask(valid);
        for (int i = 0; i < outData.length; i++) {
            DataArray inD = inField.getComponent(names[i]);
            outField.addComponent(DataArray.create(outData[i], vLens[i], names[i], inD.getUnit(), inD.getUserData()).
                                                   preferredRanges(inD.getPreferredMinValue(),     inD.getPreferredMaxValue(), 
                                                                   inD.getPreferredPhysMinValue(), inD.getPreferredPhysMaxValue()));
        }
        return outField;
    }
    
    /**
     * 
     * @param inField a true 2-dim or true 3-dim field to be interpolated to inMesh
     * @param  meshCoords coordinates to interpolate inField values
     * @return an inMesh shallow copy with the interpolated components
     */
    public static Field interpolate(Field inField, FloatLargeArray meshCoords)
    {
        if (inField.getTrueNSpace() < 2)
            return null;
        long meshNNodes = meshCoords.length() / 3;
        LogicLargeArray valid = new LogicLargeArray(meshNNodes);
        TimeData[] inData = new TimeData[inField.getNComponents()];
        TimeData[] outData = new TimeData[inField.getNComponents()];
        int[] vLens = new int[inField.getNComponents()];
        String[] names = new String[inField.getNComponents()];
        boolean[] isNumeric = new boolean[inField.getNComponents()];
        
        for (int i = 0; i < inField.getNComponents(); i++)
            {
                inData[i] =    inField.getComponent(i).getTimeData();
                vLens[i] =     inField.getComponent(i).getVectorLength();
                names[i] =     inField.getComponent(i).getName();
                outData[i] =   new TimeData(inData[i].getType());
                isNumeric[i] = inField.getComponent(i).isNumeric();
                long n = meshNNodes * vLens[i];
                for (int k = 0; k < inData[i].getNSteps(); k++)
                    outData[i].setValue(LargeArrayUtils.create(inData[i].getType().toLargeArrayType(), n), 
                                        inData[i].getTime(k));
            }
        PointField outField = new PointField(meshNNodes);
        outField.setCurrentCoords(meshCoords);
        if (inField.hasCoords()) 
            interpolate(inField, meshCoords, inData, vLens, isNumeric, outData, valid);
        else 
            interpolateAffine((RegularField) inField, meshCoords, inData, vLens, isNumeric, outData, valid);
        outField.setCurrentMask(valid);
        for (int i = 0; i < outData.length; i++) {
            DataArray inD = inField.getComponent(names[i]);
            outField.addComponent(DataArray.create(outData[i], vLens[i], names[i], inD.getUnit(), inD.getUserData()).
                                                   preferredRanges(inD.getPreferredMinValue(),     inD.getPreferredMaxValue(), 
                                                                   inD.getPreferredPhysMinValue(), inD.getPreferredPhysMaxValue()));
        }
        return outField;
    }
    
    /**
     * 
     * @param inField a true 2-dim or true 3-dim field to be interpolated to inMesh
     * @param  meshCoords coordinates to interpolate inField values
     * @return an inMesh shallow copy with the interpolated components
     */
    public static Field interpolate(Field inField, ArrayList<float[]> meshCoordsAsArrayList)
    {
        if (inField.getTrueNSpace() < 2)
            return null;
        int meshNNodes = meshCoordsAsArrayList.size();
        float[] meshCoords = new float[3 * meshNNodes];
        for (int i = 0; i < meshNNodes; i++)
            System.arraycopy(meshCoordsAsArrayList.get(i), 0, meshCoords, 3 * i, 3);
        return interpolate(inField, meshCoords);
    }
    /**
     * 
     * @param inField a true 2-dim or true 3-dim field to be interpolated to inMesh
     * @param inMesh  a field to be augmented with the values interpolated from the inField
     * @return an inMesh shallow copy with the interpolated components
     */
    public static Field interpolate(Field inField, Field inMesh)
    {
        if (inField.getTrueNSpace() < 2)
            return null;
        Field tmpField = interpolate(inField, inMesh.hasCoords() ? 
                                     inMesh.getCurrentCoords().getData() : 
                     ((RegularField) inMesh).getCoordsFromAffine().getData());
        Field outField = inMesh.cloneShallow();
        for (DataArray component : tmpField.getComponents()) 
            outField.addComponent(component.cloneShallow());
        outField.setMask(tmpField.getMask());
        return outField;
    }

    private FieldInterpolateToMesh()
    {
    }
}
