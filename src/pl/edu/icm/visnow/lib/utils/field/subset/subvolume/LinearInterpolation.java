///<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed inTD the hope that it will be useful, but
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

package pl.edu.icm.visnow.lib.utils.field.subset.subvolume;

import java.util.Vector;
import pl.edu.icm.jlargearrays.ComplexDoubleLargeArray;
import pl.edu.icm.jlargearrays.ComplexFloatLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */


public class LinearInterpolation
{
    private static class InterpolatePart implements Runnable
    {
        private final int n;
        private final int from;
        private final int to;
        private final Vector<TimeData>inVals;
        private final Vector<TimeData>outVals;
        private final int[] vLens;
        private final NewNode[] newNodes;

        public InterpolatePart(int iThread, int nThreads, 
                               Vector<TimeData> inVals, Vector<TimeData> outVals, int[] vLens,
                               NewNode[] newNodes)
        {
            n = newNodes.length;
            from = (int)(n * iThread / nThreads);
            to = (int)(n * (iThread + 1) / nThreads);
            this.inVals = inVals;
            this.outVals = outVals;
            this.vLens = vLens;
            this.newNodes = newNodes;
        }

        @Override
        public void run()
        {
            for (int iData = 0; iData < inVals.size(); iData++) {
                boolean interpolable;
                int vLen = vLens[iData];
                TimeData inTD  = inVals.get(iData);
                switch (inTD.getType()) {
                    case FIELD_DATA_BYTE:
                    case FIELD_DATA_SHORT:
                    case FIELD_DATA_INT:
                    case FIELD_DATA_FLOAT:
                    case FIELD_DATA_DOUBLE:
                        interpolable = true;
                        break;
                    default:
                        interpolable = false;
                }
                TimeData outTD = outVals.get(iData);
                for (int iTime = 0; iTime < outTD.getNSteps(); iTime++) {
                    LargeArray in = inTD.getValue(outTD.getTime(iTime));
                    LargeArray out = outTD.getValue(outTD.getTime(iTime));
                    if (inTD.getType() == DataArrayType.FIELD_DATA_COMPLEX)
                        if (in instanceof ComplexFloatLargeArray)
                            for (int iNode = from, l = from * vLen; iNode < to; iNode++) {
                                NewNode node = newNodes[iNode];
                                for (int i = 0; i < vLen; i++, l++) {
                                    float[] cIn1 = ((ComplexFloatLargeArray) in).get(node.p1 * vLen + i);
                                    float[] cIn0 = ((ComplexFloatLargeArray) in).get(node.p0 * vLen + i);
                                    float[] cOut = new float[2];
                                    for (int j = 0; j < 2; j++)
                                        cOut[j] = node.ratio * cIn1[j] + (1 - node.ratio) * cIn0[j];
                                    ((ComplexFloatLargeArray) out).setComplexFloat(l, cOut);
                                }
                            }
                        else
                            for (int iNode = from, l = from * vLen; iNode < to; iNode++) {
                                NewNode node = newNodes[iNode];
                                for (int i = 0; i < vLen; i++, l++) {
                                    double[] cIn1 = ((ComplexDoubleLargeArray) in).get(node.p1 * vLen + i);
                                    double[] cIn0 = ((ComplexDoubleLargeArray) in).get(node.p0 * vLen + i);
                                    double[] cOut = new double[2];
                                    for (int j = 0; j < 2; j++)
                                        cOut[j] = node.ratio * cIn1[j] + (1 - node.ratio) * cIn0[j];
                                    ((ComplexDoubleLargeArray) out).setComplexDouble(l, cOut);
                                }
                            }
                    else if (interpolable)
                        for (int iNode = from, l = from * vLen; iNode < to; iNode++) {
                            try {
                                
                            NewNode node = newNodes[iNode];
                            for (int i = 0; i < vLen; i++, l++)
                                out.setFloat(l,     node.ratio  * in.getFloat(node.p1 * vLen + i) +
                                               (1 - node.ratio) * in.getFloat(node.p0 * vLen + i));
                            } catch (Exception e) {
                                System.out.println("");
                            }
                        }
                    else
                        for (int iNode = from, l = from * vLen; iNode < to; iNode++) {
                            NewNode node = newNodes[iNode];
                            if (node.ratio > .5)
                                for (int i = 0; i < vLen; i++, l++)
                                    LargeArrayUtils.arraycopy(in, node.p1 * vLen, out, l, vLen);
                            else
                                for (int i = 0; i < vLen; i++, l++)
                                    LargeArrayUtils.arraycopy(in, node.p0 * vLen, out, l, vLen);
                        }
                }
            }
        }
    }
    
    public static Vector<TimeData> interpolateToNewNodesSet(int nNodes, Vector<TimeData>inVals, int[] vLens, 
                                                            NewNode[] newNodes, 
                                                            boolean singleTimeMoment)
    {
        int nThreads = VisNow.availableProcessors();
        Vector<TimeData> outVals = new Vector<>();
        for (int i = 0; i < inVals.size(); i++) {
            TimeData inVal = inVals.get(i);
            TimeData outVal = new TimeData(inVal.getType());
            if (singleTimeMoment)
                outVal.setValue(LargeArrayUtils.create(inVal.getType().toLargeArrayType(), nNodes * vLens[i]), inVal.getCurrentTime());
            else
                for (int j = 0; j < inVal.getNSteps(); j++) 
                    outVal.setValue(LargeArrayUtils.create(inVal.getType().toLargeArrayType(), nNodes * vLens[i]), inVal.getTime(j));
            outVals.add(outVal);
        }
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread] = new Thread(new InterpolatePart(iThread, nThreads, 
                                             inVals, outVals, vLens, newNodes));
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread].start();
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        return outVals;
    }
    
    public static void interpolateFieldToNewNodesSet(Field inField, Field outField,
                                                     NewNode[] newNodes, boolean singleTimeMoment)
    {
        if (newNodes.length != outField.getNNodes())
            return;
        int nOutNodes = newNodes.length;
        int nInterpolable = inField.getNComponents();
        if (inField.hasCoords())
            nInterpolable += 1;
        if (inField.hasMask())
            nInterpolable += 1;
        Vector<TimeData> interpolableData = new Vector<>();
        Vector<DataArray> components = new Vector<>();
        int[] vLens = new int[nInterpolable];
        int m = 0;
        for (int i = 0; i < inField.getNComponents(); i++) {
            DataArray cmp = inField.getComponent(i);
            interpolableData.add(cmp.getTimeData());
            components.add(cmp);
            vLens[m] = cmp.getVectorLength();
            m += 1;
        }
        if (inField.hasCoords()) {
            interpolableData.add(inField.getCoords());
            vLens[m] = 3;
            m += 1;
        }
        if (inField.hasMask()) {
            interpolableData.add(inField.getMask());
            vLens[m] = 1;
        }
        Vector<TimeData> interpolatedData = 
                LinearInterpolation.interpolateToNewNodesSet(nOutNodes,interpolableData, vLens, 
                                                             newNodes, singleTimeMoment);
        
        for (m = 0; m < inField.getNComponents(); m++) {
            DataArray cmp = components.get(m);
            outField.addComponent(
                    DataArray.create(interpolatedData.get(m), vLens[m], 
                                     cmp.getName(), cmp.getUnit(), cmp.getUserData()).
                                           preferredRanges(cmp.getPreferredMinValue(), 
                                                           cmp.getPreferredMaxValue(), 
                                                           cmp.getPreferredPhysMinValue(), 
                                                           cmp.getPreferredPhysMaxValue()));
        }
        if (inField.hasCoords())
            outField.setCoords(interpolatedData.get(m));
        else {
            float[][] affine = ((RegularField)inField).getAffine();
            int[] inDims = ((RegularField)inField).getDims();
            float[] crds = new float[3];
            FloatLargeArray outCoords = new FloatLargeArray(3 * nOutNodes);
            for (int i = 0; i < nOutNodes; i++) {
                NewNode p = newNodes[i];
                int[] i0 = new int[inDims.length];
                int[] i1 = new int[inDims.length];
                long p0 = p.p0;
                long p1 = p.p1;
                float t = p.ratio;
                for (int j = 0; j < inDims.length; j++) {
                    i0[j] = (int)(p0 % inDims[j]);
                    p0 /= inDims[j];
                    i1[j] = (int)(p1 % inDims[j]);
                    p1 /= inDims[j];
                }
                for (int j = 0; j < 3; j++) {
                    crds[j] = affine[3][j];
                    for (int k = 0; k < inDims.length; k++) {
                        crds[j] += ((1 - t) * i0[k] + t * i1[k]) * affine[k][j];
                    }
                }
                LargeArrayUtils.arraycopy(crds, 0, outCoords, 3 * (long)i, 3);
            }
            outField.setCoords(outCoords, 0);
        }
        if (inField.hasMask())
            outField.setMask(interpolatedData.get(m));
    }
}
