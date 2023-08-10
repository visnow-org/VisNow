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

package org.visnow.vn.lib.utils.field.subset;

import java.util.ArrayList;
import java.util.Arrays;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.DataArray;
import static org.visnow.jscic.utils.CropDownUtils.cropDownArray;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling)
 */
public class FieldSample
{
    private FieldSample()
    {

    }

    /**
     * Creates a new TimeData object removing masked out data
     * @param in      a TimeData object to be samples
     * @param veclen  length of an in element
     * @param mask    a logic data array datarminimg items to be sampled   
     * @return        samples in object
     */
    public static final TimeData sample(TimeData in, int veclen, LogicLargeArray mask) throws Exception
    {
        if (in.length() != mask.length() * veclen)
            throw new Exception("data and mask length mismatch");
        long sampleSize = 0;
        for (long i = 0; i < mask.length(); i++) 
            if (mask.getBoolean(i))
                sampleSize += 1;
        TimeData out = new TimeData(in.getType());
        for (int it = 0; it < in.getNSteps(); it++) {
            LargeArray inVals = in.getValues().get(it);
            LargeArray outVals = LargeArrayUtils.create(inVals.getType(), sampleSize * veclen);
            for (long i = 0, l = 0; i < mask.length(); i++)
                if (mask.getBoolean(i)) {
                    LargeArrayUtils.arraycopy(inVals, veclen * i, outVals, veclen * l, veclen);
                    l += 1;
                }
            out.setValue(outVals, in.getTime(it));
        }
        return out;
    }

    /**
     * Creates a new TimeData object of sampled input. Note that subsequent calls of this method varying the sampleSize parameter only
     * will provide subsets of the in data with common initial part, e.g. {a0,a1,a2,...,am} and {a0,a1,a2,...,am,am+1,...,an} if n gt m
     * @param in          a TimeData object to be samples
     * @param veclen      length of an in element
     * @param indices     a precomputed array of sampled items indices (see getSampledIndices() in the DownsizeParams class)
     * it is recommended to use this method as a source for the indices array
     * @param start       the sampling operation will start at the start index
     * @param sampleSize  the output will contain sampleSize elements
     * @return            samples in object
     * (Since the parameter indices is an ordinary array, some items in a large TimeData object will never occur in the output)
     */
    public static final TimeData sample(TimeData in, int veclen, long[] indices, int start, int sampleSize) throws Exception
    {
        long nIn = in.length();
        TimeData out = new TimeData(in.getType());
        for (int it = 0; it < in.getNSteps(); it++) {
            LargeArray inVals = in.getValues().get(it);
            LargeArray outVals = LargeArrayUtils.create(inVals.getType(), sampleSize * veclen);
            for (int i = 0; i < sampleSize; i++) {
                long index = indices[(i + start) % indices.length];
                if (index < 0 || index >= nIn)
                    throw new Exception("bad index");
                LargeArrayUtils.arraycopy(inVals, veclen * index, outVals, veclen * i, veclen);
            }
            out.setValue(outVals, in.getTime(it));
        }
        return out;
    }
    
    /**
     * Creates a new TimeData object of sampled input. Note that subsequent calls of this method varying the sampleSize parameter only
     * will provide subsets of the in data with common initial part, e.g. {a0,a1,a2,...,am} and {a0,a1,a2,...,am,am+1,...,an} if n gt m
     * @param in          a TimeData object to be samples with less than 2^31 elements
     * @param veclen      length of an in element
     * @param indices     a precomputed array of sampled items indices (see getShuffledIndices() in the DownsizeParams class)
     * it is recommended to use this method as a source for the indices array
     * @param start       the sampling operation will start at the start index
     * @param sampleSize  the output will contain sampleSize elements
     * @return            samples in object
     */
    public static final TimeData sample(TimeData in, int veclen, int[] indices, int start, int sampleSize) throws Exception
    {
        long nIn = in.length();
        if (nIn > ((long)1) >> 31)
            throw new Exception("sampled data too large");
        TimeData out = new TimeData(in.getType());
        for (int it = 0; it < in.getNSteps(); it++) {
            LargeArray inVals = in.getValues().get(it);
            LargeArray outVals = LargeArrayUtils.create(inVals.getType(), sampleSize * veclen);
            for (int i = 0; i < sampleSize; i++) {
                long index = indices[(i + start) % indices.length];
                if (index < 0 || index >= nIn)
                    throw new Exception("bad index");
                LargeArrayUtils.arraycopy(inVals, veclen * index, outVals, veclen * i, veclen);
            }
            out.setValue(outVals, in.getTime(it));
        }
        return out;
    }

    public static final DataArray sample(DataArray in, LogicLargeArray mask) throws Exception
    {
        return DataArray.create(sample(in.getTimeData(), in.getVectorLength(), mask),
                                in.getVectorLength(), in.getName(), in.getUnit(), in.getUserData());
    }
    
    public static final DataArray sample(DataArray in, long[] indices, int start, int sampleSize) throws Exception
    {
        return DataArray.create(sample(in.getTimeData(), in.getVectorLength(), indices, start, sampleSize),
                                in.getVectorLength(), in.getName(), in.getUnit(), in.getUserData());
    }
    
    public static final DataArray sample(DataArray in, int[] indices, int start, int sampleSize) throws Exception
    {
        return DataArray.create(sample(in.getTimeData(), in.getVectorLength(), indices, start, sampleSize),
                                in.getVectorLength(), in.getName(), in.getUnit(), in.getUserData());
    }
    
    public static final FloatLargeArray sampleAffineCoords(long[] dims, float[][] affine, 
                                                           long[] indices, int start, int sampleSize)
    {
        int nDims = dims.length;
        float[] crd = new float[3];
        FloatLargeArray crds = new FloatLargeArray(3 * sampleSize);
        for (int i = 0; i < sampleSize; i++) {
            long index = indices[i];
            System.arraycopy(affine[3], 0, crd, 0, 3);
            for (int j = 0; j < nDims; j++) {
                long l = index % dims[j];
                index /= dims[j];
                for (int k = 0; k < 3; k++)
                    crd[k] += l * affine[j][k];
            }
            LargeArrayUtils.arraycopy(crd, 0, crds, 3 * i, 3);
        }
        return crds;
    }
    
    public static final FloatLargeArray sampleAffineCoords(int[] dims, float[][] affine, 
                                                                 int[] indices, int start, int sampleSize)
    {
        int nDims = dims.length;
        float[] crd = new float[3];
        FloatLargeArray crds = new FloatLargeArray(3 * sampleSize);
        for (int i = 0; i < sampleSize; i++) {
            int index = indices[i];
            System.arraycopy(affine[3], 0, crd, 0, 3);
            for (int j = 0; j < nDims; j++) {
                int l = index % dims[j];
                index /= dims[j];
                for (int k = 0; k < 3; k++)
                    crd[k] += l * affine[j][k];
            }
            LargeArrayUtils.arraycopy(crd, 0, crds, 3 * i, 3);
        }
        return crds;
    }
    
    public static final Field randomSample(Field in, int sampleSize, boolean sampleComponents)
    {
        if (in == null)
            return null;
        if (sampleSize >= in.getNNodes())
            return in.cloneShallow();
        long nNodes = in.getNNodes();
        long nEffNodes = nNodes;
        LogicLargeArray mask = new LogicLargeArray(nNodes, true);
        LogicLargeArray inMask = null;
        if (in.hasMask()) {
            inMask = in.getMask(0);
            nEffNodes = 0;
            for (long i = 0; i < nNodes; i++)
                if (inMask.getBoolean(i))
                    nEffNodes += 1;
            int done = 0;
            if (sampleSize < nEffNodes / 2)
                while (done < sampleSize) {
                    long i = (long) (Math.random() * nNodes);
                    if (!mask.getBoolean(i) &&  inMask.getBoolean(i)) {
                        mask.setBoolean(i, true);
                        done += 1;
                    }
                }
            else {
                for (long i = 0; i < nNodes; i++)
                    mask.setBoolean(i, inMask.getBoolean(i));
                while (done < nEffNodes - sampleSize) {
                    long i = (long) (Math.random() * nNodes);
                    if (mask.getBoolean(i)) {
                        mask.setBoolean(i, false);
                        done += 1;
                    }
                }
            }
        }
        else {
            int done = 0;
            if (sampleSize < nNodes / 2)
                while (done < sampleSize) {
                    long i = (long) (Math.random() * nNodes);
                    if (!mask.getBoolean(i)) {
                        mask.setBoolean(i, true);
                        done += 1;
                    }
                }
            else {
                for (long i = 0; i < nNodes; i++)
                    mask.setBoolean(i, true);
                while (done < nEffNodes - sampleSize) {
                    long i = (long) (Math.random() * nNodes);
                    if (mask.getBoolean(i)) {
                        mask.setBoolean(i, false);
                        done += 1;
                    }
                }
            }
        }

        IrregularField out = new IrregularField(sampleSize);
        if (in.hasCoords())
            try {
                    out.setCoords(sample(in.getCoords(), 3, mask));
                } catch (Exception e) {
                }
            
        else if (!(in instanceof RegularField))
            return null;
        else {
            RegularField rIn = (RegularField) in;
            long[] dims = rIn.getLDims();
            float[][] aff = rIn.getAffine();
            FloatLargeArray outCrds = new FloatLargeArray(3 * sampleSize);
            for (long i = 0, l = 0; i < nNodes; i++)
                if (mask.get(i) != 0) {
                    float[] p = new float[3];
                    System.arraycopy(aff[3], 0, p, 0, 3);
                    long ii = i;
                    for (int j = 0; j < dims.length; j++) {
                        long ind = ii % dims[j];
                        ii /= dims[j];
                        for (int k = 0; k < 3; k++)
                            p[k] += ind * aff[j][k];
                    }
                    for (int k = 0; k < p.length; k++)
                        outCrds.setFloat(3 * l + k, p[k]);
                }
            out.setCoords(outCrds, 0);
        }
        if (sampleComponents)
            for (DataArray component : in.getComponents())
                try {
                    out.addComponent(sample(component, mask));
                } catch (Exception e) {
                }
        else {
            FloatLargeArray d = new FloatLargeArray(sampleSize);
            for (long i = 0; i < sampleSize; i++)
                d.setFloat(i, i);
            out.addComponent(DataArray.create(d, 1, "dummy"));
        }
        return out;
    }

    public static final RegularField regularSample(RegularField in, int[] down, int[] low, int[] up, boolean sampleComponents)
    {

        int[] dims = in.getDims();
        int[] out = new int[dims.length];
        for (int i = 0; i < out.length; i++)
            out[i] = (up[i] - low[i] - 1) / down[i] + 1;
        RegularField outField = new RegularField(out);

        if (in.getCoords() != null) {
            ArrayList<LargeArray> oldTimeCoordsSeries = in.getCoords().getValues();
            float[] oldTimeCoordsTimes = in.getCoords().getTimesAsArray();
            for (int i = 0; i < oldTimeCoordsSeries.size(); i++) {
                outField.setCoords((FloatLargeArray)cropDownArray(oldTimeCoordsSeries.get(i), 3, dims, low, up, down),
                                   oldTimeCoordsTimes[i]);
            }
            outField.setCurrentCoords((FloatLargeArray)cropDownArray(in.getCurrentCoords(), 3, dims, low, up, down));
        } else {
            float[][] outAffine = new float[4][3];
            float[][] affine = in.getAffine();
            System.arraycopy(affine[3], 0, outAffine[3], 0, 3);
            for (int i = 0; i < out.length; i++) {
                for (int j = 0; j < 3; j++) {
                    outAffine[3][j] += low[i] * affine[i][j];
                    outAffine[i][j] = affine[i][j] * down[i];
                }
            }
            outField.setAffine(outAffine);
        }
        if (in.hasMask()) {
            outField.setCurrentMask((LogicLargeArray)cropDownArray(in.getCurrentMask(), 1, dims, low, up, down));
        }

        for (int i = 0; i < in.getNComponents(); i++) {
            DataArray dta = in.getComponent(i);
            if (!dta.isNumeric()) {
                continue;
            }
            DataArray outDta = DataArray.create(dta.getType(), outField.getNNodes(), dta.getVectorLength(), dta.getName(), dta.getUnit(), dta.getUserData());
            outDta.setPreferredRanges(dta.getPreferredMinValue(), dta.getPreferredMaxValue(), dta.getPreferredPhysMinValue(),dta.getPreferredPhysMaxValue());
            outDta.setTimeData(dta.getTimeData().cropDown(dta.getVectorLength(), dims, low, up, down));
            outField.addComponent(outDta);
        }
        return outField;
    }

    public static final RegularField regularSample(RegularField in, int[] low, int[] up)
    {
        int[] down = new int[in.getDimNum()];
        Arrays.fill(down, 1);
        return regularSample(in, down, low, up, true);
    }

    public static final RegularField regularSample(RegularField in, int[] down, boolean centered, boolean sampleComponents)
    {
        if (in == null)
            return null;
        int[] dims = in.getDims();
        if (down.length < dims.length)
            return null;
        for (int i = 0; i < dims.length; i++)
           if (dims[i] < down[i])
               return null;
        int[] low = new int[dims.length];
        int[] up = new int[dims.length];
        for (int i = 0; i < dims.length; i++) {
            int d = (dims[i] - 1) / down[i];
            low[i] = centered ? (dims[i] - down[i] * d) / 2  : 0;
            up[i]  = low[i] + down[i] * d + 1;
        }
        return regularSample(in, down, low, up, sampleComponents);
    } 
    
    /**
     * Generates a sample of field nodes with data
     * @param inField   any field to be sampled
     * @param params    a DownsizeParams object containing data about sampling method and required sample size
     * @return          a PointField containing sampled nodes of the inField with all data properly sampled
     */
    public static final Field sample(Field inField, DownsizeParams params) throws Exception
    {
        int sampleSize = (int)params.getPreferredSize();
        int startIndex = params.getStartIndex();
        if (inField instanceof RegularField && !params.isRandom()) 
            return regularSample((RegularField)inField, params.getDown(), params.isCentered(), true);
        else {
            if (inField == null)
                return null;
            if (params.getPreferredSize() >= inField.getNNodes())
                return inField.cloneShallow();
            PointField out = new PointField(sampleSize);
            params.setFieldData(inField.getNNodes(), null);
            if (inField.isLarge()) {
                long[] indices = params.getSampledIndices();
                if (!inField.hasCoords()) {
                    RegularField rIn = (RegularField)inField;
                    out.setCurrentCoords(sampleAffineCoords(rIn.getLDims(), rIn.getAffine(), 
                                         indices, startIndex, sampleSize));
                }
                else 
                    out.setCoords(sample(inField.getCoords(), 3, indices, startIndex, sampleSize));
                for (DataArray component : inField.getComponents()) 
                        out.addComponent(sample(component, indices, startIndex, sampleSize));
            }
            else {
                int[] indices = params.getShuffledIndices();
                if (!inField.hasCoords()) {
                    RegularField rIn = (RegularField)inField;
                    out.setCurrentCoords(sampleAffineCoords(rIn.getDims(), rIn.getAffine(), 
                                         indices, startIndex, sampleSize));
                }
                else 
                    out.setCoords(sample(inField.getCoords(), 3, indices, startIndex, sampleSize));
                for (DataArray component : inField.getComponents()) 
                    out.addComponent(sample(component, indices, startIndex, sampleSize));
            }
            return out;
        }
    }
}
