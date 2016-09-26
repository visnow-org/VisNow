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
package pl.edu.icm.visnow.lib.utils.denoising;

import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.visnow.lib.utils.numeric.HeapSort;
import pl.edu.icm.visnow.system.main.VisNow;
import static org.apache.commons.math3.util.FastMath.*;
import org.apache.log4j.Logger;
import pl.edu.icm.visnow.engine.core.ProgressAgent;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class AnisotropicWeightedMedianCompute extends AbstractAnisotropicWeightedMedianCompute
{
    private static final Logger LOGGER = Logger.getLogger(AnisotropicWeightedMedianCompute.class);
    
    private int[] dims;
    private int radius;
    private int anisotropyVlen;
    private float slope, slope1;
    private float[] anisotropy;
    
    ProgressAgent progressAgent;
    
    @Override
    public synchronized RegularField compute(RegularField inField, RegularField anisotropyField, AnisotropicDenoisingParams params)
    {
        return compute(inField, anisotropyField, params, ProgressAgent.getDummyAgent());
    }
    
    @Override
    public synchronized RegularField compute(RegularField inField, RegularField anisotropyField, AnisotropicDenoisingParams params, ProgressAgent progressAgent)
    {
        if (inField == null)
            return null;
        
        this.progressAgent = progressAgent;
        
        radius = params.getRadius();
        slope = params.getSlope();
        slope *= slope;
        slope1 = params.getSlope1();
        slope1 *= slope1;
        dims = inField.getDims();
        int[] outDims = new int[dims.length];
        float[][] inPts = inField.getExtents();
        float[][] outPts = new float[2][3];
        int outNdata = 1;
        int vlen;
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int i = 0; i < dims.length; i++) {
            outDims[i] = dims[i];
            outNdata *= outDims[i];
            outPts[0][i] = inPts[0][i];
            outPts[1][i] = inPts[1][i];
        }
        RegularField outField = new RegularField(outDims, outPts);
        for (int nComponent = 0; nComponent < params.getComponentsNumber(); nComponent++) {
            int component = params.getComponent(nComponent);
            int anisotropyComponent = params.getAnisotropyComponent(nComponent);
            DataArray dataArr = inField.getComponent(component);
            LOGGER.info("averaging component " + component + "(" + dataArr.getName() + ")");
            if (anisotropyField == null || anisotropyComponent < 0 || anisotropyField.getComponent(anisotropyComponent) == null) {
                anisotropy = null;
            } else {
                DataArray anisotropyArr = anisotropyField.getComponent(anisotropyComponent);
                anisotropyVlen = anisotropyArr.getVectorLength();
                if (anisotropyVlen != 1 && anisotropyVlen != dims.length)
                    return null;
                anisotropy = anisotropyArr.getRawFloatArray().getData();
                LOGGER.info(" with anisotropy component " + anisotropyComponent + "(" +
                    anisotropyArr.getName() + ")");
            }
            vlen = dataArr.getVectorLength();
            
            long t0 = System.currentTimeMillis();
            
            DataArray typedOutput = null;
            switch (dataArr.getType()) {
                case FIELD_DATA_BYTE:
                    byte[] inBData = (byte[])dataArr.getRawArray().getData();
                    byte[] outBData = new byte[outNdata * vlen];
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inBData, outBData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    outField.addComponent(DataArray.create(outBData, vlen, dataArr.getName()).
                                  preferredRanges(inField.getComponent(params.getComponent(nComponent)).getPreferredMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredMaxValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_SHORT:
                    short[] inSData = (short[])dataArr.getRawArray().getData();
                    short[] outSData = new short[outNdata * vlen];
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inSData, outSData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    outField.addComponent(DataArray.create(outSData, vlen, dataArr.getName()).
                                  preferredRanges(inField.getComponent(params.getComponent(nComponent)).getPreferredMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredMaxValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_INT:
                    int[] inIData = (int[])dataArr.getRawArray().getData();
                    int[] outIData = new int[outNdata * vlen];
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inIData, outIData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    outField.addComponent(DataArray.create(outIData, vlen, dataArr.getName()).
                                  preferredRanges(inField.getComponent(params.getComponent(nComponent)).getPreferredMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredMaxValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_FLOAT:
                    float[] inFData = (float[])dataArr.getRawArray().getData();
                    float[] outFData = new float[outNdata * vlen];
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inFData, outFData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    outField.addComponent(DataArray.create(outFData, vlen, dataArr.getName()).
                                  preferredRanges(inField.getComponent(params.getComponent(nComponent)).getPreferredMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredMaxValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_DOUBLE:
                    double[] inDData = (double[])dataArr.getRawArray().getData();
                    double[] outDData = new double[outNdata * vlen];
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inDData, outDData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    outField.addComponent(DataArray.create(outDData, vlen, dataArr.getName()).
                                  preferredRanges(inField.getComponent(params.getComponent(nComponent)).getPreferredMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredMaxValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMaxValue()));
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported array type");
            }
            LOGGER.info("elapsed time " + (System.currentTimeMillis() - t0) / (1000.f));
            LOGGER.info("average slice time using " + nThreads + " thread(s): " + 
                         ((System.currentTimeMillis() - t0) / (1000.f * (dims[dims.length - 1] - 2 * radius + 1))));
        }
        if (outField.getNComponents() > 0)
            return outField;
        else
            return null;
    }

    @Override
    public synchronized RegularField computePresmoothing(RegularField inField, AnisotropicDenoisingParams params)
    {
        if (inField == null)
            return null;
        long t = System.currentTimeMillis();
        radius = params.getRadius();
        slope = params.getSlope();
        slope *= slope;
        slope1 = params.getSlope1();
        slope1 *= slope1;
        dims = inField.getDims();
        int[] outDims = new int[dims.length];
        float[][] inPts = inField.getExtents();
        float[][] outPts = new float[2][3];
        int outNdata = 1;
        int vlen;
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int i = 0; i < dims.length; i++) {
            outDims[i] = dims[i];
            outNdata *= outDims[i];
            outPts[0][i] = inPts[0][i];
            outPts[1][i] = inPts[1][i];
        }
        RegularField outField = new RegularField(outDims, outPts);
        for (int nComponent = 0; nComponent < params.getComponentsNumber(); nComponent++) {
            int component = params.getComponent(nComponent);
            DataArray dataArr = inField.getComponent(component);
            LOGGER.info("averaging component " + component + "(" + dataArr.getName() + ")");
            vlen = dataArr.getVectorLength();
            
            long t0 = System.currentTimeMillis();
            float[] outData = new float[outNdata * vlen];
            switch (dataArr.getType()) {
                case FIELD_DATA_BYTE:
                    byte[] inBData = (byte[])dataArr.getRawArray().getData();
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inBData, outData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    break;
                case FIELD_DATA_SHORT:
                    short[] inSData = (short[])dataArr.getRawArray().getData();
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inSData, outData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    break;
                case FIELD_DATA_INT:
                    int[] inIData = (int[])dataArr.getRawArray().getData();
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inIData, outData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    break;
                case FIELD_DATA_FLOAT:
                    float[] inFData = (float[])dataArr.getRawArray().getData();
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inFData, outData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    break;
                case FIELD_DATA_DOUBLE:
                    double[] inDData = (double[])dataArr.getRawArray().getData();
                    for (int i = 0; i < workThreads.length; i++) {
                        workThreads[i] = new Thread(new FilterArray(vlen, nThreads, i, inDData, outData));
                        workThreads[i].start();
                    }
                    for (Thread workThread : workThreads)
                        try {
                            workThread.join();
                        } catch (InterruptedException e) {
                        }
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported array type");
            }
            outField.addComponent(DataArray.create(outData, vlen, dataArr.getName()).
                                  preferredRanges(inField.getComponent(params.getComponent(nComponent)).getPreferredMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredMaxValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMinValue(), 
                                                  inField.getComponent(params.getComponent(nComponent)).getPreferredPhysMaxValue()));
            LOGGER.info("elapsed time " + (System.currentTimeMillis() - t0) / (1000.f));
            LOGGER.info("average slice time using " + nThreads + " thread(s): " + 
                        ((System.currentTimeMillis() - t0) / (1000.f * (dims[dims.length - 1] - 2 * radius + 1))));
        }
        if (outField.getNComponents() > 0)
            return outField;
        else
            return null;
    }
    
    class FilterArray implements Runnable
    {

        DataArrayType type;
        int vlen;
        int nThreads;
        int iThread;
        byte[] inBData, outBData;
        short[] inSData, outSData;
        int[] inIData, outIData;
        float[] inFData, outFData;
        double[] inDData, outDData;
        boolean floatOutput = false;

       
        public FilterArray(int vlen, int nThreads, int iThread,
                           byte[] inData, byte[] outData)
        {
            type = DataArrayType.FIELD_DATA_BYTE;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inBData = inData;
            this.outBData = outData;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           short[] inData, short[] outData)
        {
            type = DataArrayType.FIELD_DATA_SHORT;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inSData = inData;
            this.outSData = outData;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           int[] inData, int[] outData)
        {
            type = DataArrayType.FIELD_DATA_INT;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inIData = inData;
            this.outIData = outData;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           float[] inData, float[] outData)
        {
            type = DataArrayType.FIELD_DATA_FLOAT;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inFData = inData;
            this.outFData = outData;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           double[] inData, double[] outData)
        {
            type = DataArrayType.FIELD_DATA_DOUBLE;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inDData = inData;
            this.outDData = outData;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           byte[] inData, float[] outData)
        {
            type = DataArrayType.FIELD_DATA_BYTE;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inBData = inData;
            this.outFData = outData;
            floatOutput = true;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           short[] inData, float[] outData)
        {
            type = DataArrayType.FIELD_DATA_SHORT;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inSData = inData;
            this.outFData = outData;
            floatOutput = true;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           int[] inData, float[] outData)
        {
            type = DataArrayType.FIELD_DATA_INT;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inIData = inData;
            this.outFData = outData;
            floatOutput = true;
        }

        public FilterArray(int vlen, int nThreads, int iThread,
                           double[] inData, float[] outData)
        {
            type = DataArrayType.FIELD_DATA_DOUBLE;
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.vlen = vlen;
            this.inDData = inData;
            this.outFData = outData;
            floatOutput = true;
        }

        @Override
        public void run()
        {
            int nSort = 1;
            for (int i = 0; i < dims.length; i++)
                nSort *= (2 * radius + 1);
            float[] r = new float[2 * nSort];
            int rr, kl, ku, jl, ju, il, iu;
            float w, sw;
            for (int v = 0; v < vlen; v++)
                switch (dims.length) {
                case 3:
                    for (int k0 = iThread; k0 < dims[2]; k0 += nThreads) {
//                        progressAgent.increase();
                        int m = k0 * dims[0] * dims[1] * vlen + v;
                        kl = -radius;
                        if (k0 < radius)
                            kl = -k0;
                        ku = radius;
                        if (k0 >= dims[2] - radius)
                            ku = dims[2] - k0 - 1;
                        for (int j0 = 0; j0 < dims[1]; j0++) {
                            jl = -radius;
                            if (j0 < radius)
                                jl = -j0;
                            ju = radius;
                            if (j0 >= dims[1] - radius)
                                ju = dims[1] - j0 - 1;
                            for (int i0 = 0, n0 = (dims[1] * k0 + j0) * dims[0]; i0 < dims[0]; i0++, m += vlen, n0++) {
                                il = -radius;
                                if (i0 < radius)
                                    il = -i0;
                                iu = radius;
                                if (i0 >= dims[0] - radius)
                                    iu = dims[0] - i0 - 1;
                                sw = 0.f;
                                int l = 0;
                                switch (type) {
                                case FIELD_DATA_BYTE:
                                    for (int k = kl; k <= ku; k++)
                                        for (int j = jl; j <= ju; j++)
                                            for (int i = il, n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il, p = k * k + j * j; i <= iu; i++, n++, l++) {
                                                w = 0;
                                                if (anisotropy != null) {
                                                    if (anisotropyVlen > 1)
                                                        w = k * anisotropy[n0 * anisotropyVlen + 2] +
                                                            j * anisotropy[n0 * anisotropyVlen + 1] +
                                                            i * anisotropy[n0 * anisotropyVlen];
                                                    else
                                                        w = anisotropy[n0] - anisotropy[n];
                                                }
                                                w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                                r[2 * l] = 0xff & inBData[n * vlen + v];
                                                r[2 * l + 1] = w;
                                                sw += w;
                                            }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outBData[m] = (byte)(0xff & (int) getMedian(r, l, sw));
                                    break;
                                case FIELD_DATA_SHORT:
                                    for (int k = kl; k <= ku; k++)
                                        for (int j = jl; j <= ju; j++)
                                            for (int i = il, n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il, p = k * k + j * j; i <= iu; i++, n++, l++) {
                                                w = 0;
                                                if (anisotropy != null) {
                                                    if (anisotropyVlen > 1)
                                                        w = k * anisotropy[n0 * anisotropyVlen + 2] +
                                                            j * anisotropy[n0 * anisotropyVlen + 1] +
                                                            i * anisotropy[n0 * anisotropyVlen];
                                                    else
                                                        w = anisotropy[n0] - anisotropy[n];
                                                }
                                                w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                                r[2 * l] = inSData[n * vlen + v];
                                                r[2 * l + 1] = w;
                                                sw += w;
                                            }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outSData[m] = (short) getMedian(r, l, sw);
                                    break;
                                case FIELD_DATA_INT:
                                    for (int k = kl; k <= ku; k++)
                                        for (int j = jl; j <= ju; j++)
                                            for (int i = il, n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il, p = k * k + j * j; i <= iu; i++, n++, l++) {
                                                w = 0;
                                                if (anisotropy != null) {
                                                    if (anisotropyVlen > 1)
                                                        w = k * anisotropy[n0 * anisotropyVlen + 2] +
                                                            j * anisotropy[n0 * anisotropyVlen + 1] +
                                                            i * anisotropy[n0 * anisotropyVlen];
                                                    else
                                                        w = anisotropy[n0] - anisotropy[n];
                                                }
                                                w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                                r[2 * l] = inIData[n * vlen + v];
                                                r[2 * l + 1] = w;
                                                sw += w;
                                            }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outIData[m] = (int) getMedian(r, l, sw);
                                    break;
                                case FIELD_DATA_FLOAT:
                                    for (int k = kl; k <= ku; k++)
                                        for (int j = jl; j <= ju; j++)
                                            for (int i = il, n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il, p = k * k + j * j; i <= iu; i++, n++, l++) {
                                                w = 0;
                                                if (anisotropy != null) {
                                                    if (anisotropyVlen > 1)
                                                        w = k * anisotropy[n0 * anisotropyVlen + 2] +
                                                            j * anisotropy[n0 * anisotropyVlen + 1] +
                                                            i * anisotropy[n0 * anisotropyVlen];
                                                    else
                                                        w = anisotropy[n0] - anisotropy[n];
                                                }
                                                w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                                r[2 * l] = inFData[n * vlen + v];
                                                r[2 * l + 1] = w;
                                                sw += w;
                                            }
                                    outFData[m] = getMedian(r, l, sw);
                                    break;
                                case FIELD_DATA_DOUBLE:
                                    for (int k = kl; k <= ku; k++)
                                        for (int j = jl; j <= ju; j++)
                                            for (int i = il, n = ((k0 + k) * dims[1] + j + j0) * dims[0] + i0 + il, p = k * k + j * j; i <= iu; i++, n++, l++) {
                                                w = 0;
                                                if (anisotropy != null) {
                                                    if (anisotropyVlen > 1)
                                                        w = k * anisotropy[n0 * anisotropyVlen + 2] +
                                                            j * anisotropy[n0 * anisotropyVlen + 1] +
                                                            i * anisotropy[n0 * anisotropyVlen];
                                                    else
                                                        w = anisotropy[n0] - anisotropy[n];
                                                }
                                                w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                                r[2 * l] = (float) inDData[n * vlen + v];
                                                r[2 * l + 1] = w;
                                                sw += w;
                                            }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outDData[m] = getMedian(r, l, sw);
                                    break;
                                }
                            }
                        }
                    }
                    break;
                case 2:
                    for (int j0 = iThread; j0 < dims[1]; j0 += nThreads) {
//                        progressAgent.increase();
                        jl = -radius;
                        if (j0 < radius)
                            jl = -j0;
                        ju = radius;
                        if (j0 >= dims[1] - radius)
                            ju = dims[1] - j0 - 1;
                        for (int i0 = 0, n0 = j0 * dims[0], m = j0 * dims[0] * vlen + v; i0 < dims[0]; i0++, m += vlen, n0++) {
                            il = -radius;
                            if (i0 < radius)
                                il = -i0;
                            iu = radius;
                            if (i0 >= dims[0] - radius)
                                iu = dims[0] - i0 - 1;
                            sw = 0.f;
                            int l = 0;
                            switch (type) {
                                case FIELD_DATA_BYTE:
                                    for (int j = jl; j <= ju; j++)
                                        for (int i = il, n = (j + j0) * dims[0] + i0 + il, p = j * j; i <= iu; i++, n++, l++) {
                                            w = 0;
                                            if (anisotropy != null) {
                                                if (anisotropyVlen > 1)
                                                    w = j * anisotropy[n0 * anisotropyVlen + 1] +
                                                        i * anisotropy[n0 * anisotropyVlen];
                                                else
                                                    w = anisotropy[n0] - anisotropy[n];
                                            }
                                            w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                            r[2 * l] = 0xff & inBData[n * vlen + v];
                                            r[2 * l + 1] = w;
                                            sw += w;
                                        }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outBData[m] = (byte)(0xff & (int) getMedian(r, l, sw));
                                    break;
                                case FIELD_DATA_SHORT:
                                    for (int j = jl; j <= ju; j++)
                                        for (int i = il, n = (j + j0) * dims[0] + i0 + il, p = j * j; i <= iu; i++, n++, l++) {
                                            w = 0;
                                            if (anisotropy != null) {
                                                if (anisotropyVlen > 1)
                                                    w = j * anisotropy[n0 * anisotropyVlen + 1] +
                                                        i * anisotropy[n0 * anisotropyVlen];
                                                else
                                                    w = anisotropy[n0] - anisotropy[n];
                                            }
                                            w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                            r[2 * l] = inSData[n * vlen + v];
                                            r[2 * l + 1] = w;
                                            sw += w;
                                        }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outSData[m] = (short) getMedian(r, l, sw);
                                    break;
                                case FIELD_DATA_INT:
                                    for (int j = jl; j <= ju; j++)
                                        for (int i = il, n = (j + j0) * dims[0] + i0 + il, p = j * j; i <= iu; i++, n++, l++) {
                                            w = 0;
                                            if (anisotropy != null) {
                                                if (anisotropyVlen > 1)
                                                    w = j * anisotropy[n0 * anisotropyVlen + 1] +
                                                        i * anisotropy[n0 * anisotropyVlen];
                                                else
                                                    w = anisotropy[n0] - anisotropy[n];
                                            }
                                            w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                            r[2 * l] = inIData[n * vlen + v];
                                            r[2 * l + 1] = w;
                                            sw += w;
                                        }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outIData[m] = (int) getMedian(r, l, sw);
                                    break;
                                case FIELD_DATA_FLOAT:
                                    for (int j = jl; j <= ju; j++)
                                        for (int i = il, n = (j + j0) * dims[0] + i0 + il, p = j * j; i <= iu; i++, n++, l++) {
                                            w = 0;
                                            if (anisotropy != null) {
                                                if (anisotropyVlen > 1)
                                                    w = j * anisotropy[n0 * anisotropyVlen + 1] +
                                                        i * anisotropy[n0 * anisotropyVlen];
                                                else
                                                    w = anisotropy[n0] - anisotropy[n];
                                            }
                                            w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                            r[2 * l] = inFData[n * vlen + v];
                                            r[2 * l + 1] = w;
                                            sw += w;
                                        }
                                    outFData[m] = getMedian(r, l, sw);
                                    break;
                                case FIELD_DATA_DOUBLE:
                                    for (int j = jl; j <= ju; j++)
                                        for (int i = il, n = (j + j0) * dims[0] + i0 + il, p = j * j; i <= iu; i++, n++, l++) {
                                            w = 0;
                                            if (anisotropy != null) {
                                                if (anisotropyVlen > 1)
                                                    w = j * anisotropy[n0 * anisotropyVlen + 1] +
                                                        i * anisotropy[n0 * anisotropyVlen];
                                                else
                                                    w = anisotropy[n0] - anisotropy[n];
                                            }
                                            w = (float) (exp(-w * w / slope1 - (p + i * i) / slope));
                                            r[2 * l] = (float) inDData[n * vlen + v];
                                            r[2 * l + 1] = w;
                                            sw += w;
                                        }
                                    if (floatOutput)
                                        outFData[m] = getMedian(r, l, sw);
                                    else
                                        outDData[m] = getMedian(r, l, sw);
                                    break;
                            }
                        }
                    }
                    break;
                case 1:
                    for (int i0 = iThread, m = iThread; i0 < dims[0]; i0 += nThreads, m += nThreads) {
//                        progressAgent.increase();
                        il = i0 - radius;
                        if (il < 0)
                            il = 0;
                        iu = i0 + radius;
                        if (i0 >= dims[0])
                            iu = dims[0] - 1;
                        sw = 0.f;
                        int l = 0;
                        switch (type) {
                            case FIELD_DATA_BYTE:
                                for (int i = il; i <= iu; i++, l++) {
                                    w = 0;
                                    if (anisotropy != null)
                                        w = anisotropy[i] - anisotropy[i0];
                                    w = (float) (exp(w * w / slope1 - (i - i0) * (i - i0) / slope));
                                    r[2 * l] = 0xff & inBData[i * vlen + v];
                                    r[2 * l + 1] = w;
                                    sw += w;
                                }
                                if (floatOutput)
                                    outFData[m] = getMedian(r, l, sw);
                                else
                                    outBData[m] = (byte)(0xff & (int) getMedian(r, l, sw));
                                break;
                            case FIELD_DATA_SHORT:
                                for (int i = il; i <= iu; i++) {
                                    w = 0;
                                    if (anisotropy != null)
                                        w = anisotropy[i] - anisotropy[i0];
                                    w = (float) (exp(w * w / slope1 - (i - i0) * (i - i0) / slope));
                                    r[2 * l] = inSData[i * vlen + v];
                                    r[2 * l + 1] = w;
                                    sw += w;
                                }
                                if (floatOutput)
                                    outFData[m] = getMedian(r, l, sw);
                                else
                                    outSData[m] = (short) getMedian(r, l, sw);
                                break;
                            case FIELD_DATA_INT:
                                for (int i = il; i <= iu; i++) {
                                    w = 0;
                                    if (anisotropy != null)
                                        w = anisotropy[i] - anisotropy[i0];
                                    w = (float) (exp(w * w / slope1 - (i - i0) * (i - i0) / slope));
                                    r[2 * l] = inIData[i * vlen + v];
                                    r[2 * l + 1] = w;
                                    sw += w;
                                }
                                if (floatOutput)
                                    outFData[m] = getMedian(r, l, sw);
                                else
                                    outIData[m] = (int) getMedian(r, l, sw);
                                break;
                            case FIELD_DATA_FLOAT:
                                for (int i = il; i <= iu; i++) {
                                    w = 0;
                                    if (anisotropy != null)
                                        w = anisotropy[i] - anisotropy[i0];
                                    w = (float) (exp(w * w / slope1 - (i - i0) * (i - i0) / slope));
                                    r[2 * l] = inFData[i * vlen + v];
                                    r[2 * l + 1] = w;
                                    sw += w;
                                }
                                outFData[m] = getMedian(r, l, sw);
                                break;
                            case FIELD_DATA_DOUBLE:
                                for (int i = il; i <= iu; i++) {
                                    w = 0;
                                    if (anisotropy != null)
                                        w = anisotropy[i] - anisotropy[i0];
                                    w = (float) (exp(w * w / slope1 - (i - i0) * (i - i0) / slope));
                                    r[2 * l] = (float) inDData[i * vlen + v];
                                    r[2 * l + 1] = w;
                                    sw += w;
                                }
                                if (floatOutput)
                                    outFData[m] = getMedian(r, l, sw);
                                else
                                    outDData[m] = getMedian(r, l, sw);
                                break;
                        }
                    }
                    break;
                }
        }

        private float getMedian(float[] r, int n, float sw)
        {
            if (n == 0)
                return 0;
            HeapSort.sort(r, n, 2);
            float w = 0, v = 0;
            for (int l = 1; l < 2 * n; l += 2) {
                w += r[l];
                if (w > sw / 2) {
                    if (l > 1) {
                        v = (sw / 2 - v) / r[l];
                        return v * r[l - 1] + (1 - v) * r[l - 3];
                    } else
                        return r[l - 1];
                }
                v = w;
            }
            return r[2 * n - 2];
        }

    }
}
