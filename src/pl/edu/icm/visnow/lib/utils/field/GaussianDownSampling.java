///<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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

package pl.edu.icm.visnow.lib.utils.field;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import static java.lang.Float.max;
import static java.lang.Float.min;
import java.util.Arrays;
import static jline.ANSIBuffer.ANSICodes.down;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jlargearrays.UnsignedByteLargeArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_BYTE;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_COMPLEX;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_DOUBLE;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_FLOAT;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_INT;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_LOGIC;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_SHORT;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.FIELD_DATA_STRING;
import static pl.edu.icm.visnow.lib.utils.field.FieldSmoothDown.smoothDownArray;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski
 * <p>
 * University of Warsaw, ICM
 */
public class GaussianDownSampling
{
    private GaussianDownSampling()
    {
        
    }
    
    private static class Downsample implements Runnable
    {
        private int[] dims;
        private int vlen, nLayers, start, end, chunkSize, outDim;
        private float radius;
        private float[] in, out;
        private FloatValueModificationListener statusListener;

        public Downsample(int[] dims, int vlen, int nLayers, int start, int end, 
                          int chunkSize, int outDim, float radius, 
                          float[] in, float[] out, 
                          FloatValueModificationListener statusListener)
        {
            this.dims = dims;
            this.vlen = vlen;
            this.nLayers = nLayers;
            this.start = start;
            this.end = end;
            this.chunkSize = chunkSize;
            this.outDim = outDim;
            this.radius = radius;
            this.in = in;
            this.out = out;
            this.statusListener = statusListener;
        }

        @Override
        public void run()
        {
            int nDims = dims.length;
            int downDim = dims[nDims - 1];
            int nOut, skip = vlen;
            for (int i = 0; i < nDims - 1; i++)
                skip *= dims[i];
            nOut = skip * outDim;
            for (int i = start; i < end; i++) {
                if (statusListener != null)
                    statusListener.floatValueChanged(new FloatValueModificationEvent(null, i / (3f * outDim), true));
                float p = i * downDim / (float) outDim;  // position of i-th out coordinate
                int iLow = (int) (p - radius);
                if (iLow < p - radius)
                    iLow += 1;
                if (iLow < 0)
                    iLow = 0;
                int iUp = (int) (p + radius);
                if (iUp > downDim)
                    iUp = downDim;
                float[] kernel = new float[iUp - iLow];
                float norm = 0;
                for (int j = 0; j < kernel.length; j++) {
                    float f = 2 * (j + iLow - p) / radius;
                    f = (float) Math.exp(-f * f);
                    norm += f;
                    kernel[j] = f;
                }
                for (int j = 0; j < kernel.length; j++) {
                    float ker = kernel[j] / norm;
                    for (int k = 0, l = (j + iLow) * skip, m = i * skip;
                            k < skip;
                            k++, l++, m++)
                        for (int n = 0; n < nLayers; n++)
                            out[m + n * nOut] += ker * in[l + n * chunkSize];
                }
            }
        }
    }
    
    private static class LargeDownsample implements Runnable
    {
        private int[] dims;
        private int vlen, nLayers, start, end, chunkSize, outDim;
        private float radius;
        private LargeArray in;
        private FloatLargeArray out;
        private FloatValueModificationListener statusListener;

        public LargeDownsample(int[] dims, int vlen, int nLayers, int start, int end, 
                          int chunkSize, int outDim, float radius, 
                          LargeArray in, FloatLargeArray out, 
                          FloatValueModificationListener statusListener)
        {
            this.dims = dims;
            this.vlen = vlen;
            this.nLayers = nLayers;
            this.start = start;
            this.end = end;
            this.chunkSize = chunkSize;
            this.outDim = outDim;
            this.radius = radius;
            this.in = in;
            this.out = out;
            this.statusListener = statusListener;
        }

        @Override
        public void run()
        {
            int nDims = dims.length;
            int downDim = dims[nDims - 1];
            int nOut, skip = vlen;
            for (int i = 0; i < nDims - 1; i++)
                skip *= dims[i];
            nOut = skip * outDim;
            float[] tOut = new float[nLayers * skip];
            for (int i = start; i < end; i++) {
                if (statusListener != null)
                    statusListener.floatValueChanged(new FloatValueModificationEvent(null, i / (3f * outDim), true));
                float p = i * downDim / (float) outDim;  // position of i-th out coordinate
                int iLow = (int) (p - radius);
                if (iLow < p - radius)
                    iLow += 1;
                if (iLow < 0)
                    iLow = 0;
                int iUp = (int) (p + radius);
                if (iUp > downDim)
                    iUp = downDim;
                float[] kernel = new float[iUp - iLow];
                float norm = 0;
                for (int j = 0; j < kernel.length; j++) {
                    float f = 2 * (j + iLow - p) / radius;
                    f = (float) Math.exp(-f * f);
                    norm += f;
                    kernel[j] = f;
                }
                Arrays.fill(tOut, 0);
                for (int j = 0; j < kernel.length; j++) {
                    float ker = kernel[j] / norm;
                    for (int k = 0, l = (j + iLow) * skip, m = 0;
                            k < skip;
                            k++, l++)
                        for (int n = 0; n < nLayers; n++, m++)
                            tOut[m] += ker * in.getFloat(l + n * chunkSize);
                }
                for (int k = 0, l = 0, m = i * skip;
                         k < skip;
                         k++, m++)
                    for (int n = 0; n < nLayers; n++, l++)
                        out.setFloat(m + n * nOut, tOut[l]);
            }
        }
    }
    
    /**
     * Doing Gauss downsampling over the last index of inData
     * @param dims    dimensions     of the inData array
     * @param vlen    vector length  of the inData array
     * @param outDim  last dimension of the result array
     * @param in      data array according to the VisNow convention (vlen * dims[0] * ... elements)
     * @param radius  Gaussian radius (should be > 1, default dims[nDims - 1] / (float)outDim
     * @return  in array downsampled over the last index (vlen * dims[0] * ... * outDims elements)
     * 
            in = downsample(tDims, vlen, 1, chunkSize, outDims[iDim], scale, in, nThreads, statusListener);
     */
    private static float[] downsample(int[] dims, int vlen, int nLayers, int chunkSize, 
                                      int outDim, float scale, float[] in, int nThreads,
                                      FloatValueModificationListener statusListener)
    {
        int nDims = dims.length;
        int downDim = dims[nDims - 1];
        int nOut, skip = vlen;
        for (int i = 0; i < nDims - 1; i++) 
            skip *= dims[i];
        nOut = skip * outDim;
        float radius = scale * ((float)downDim / outDim + 1);
        float[] out = new float[nOut * nLayers];
        Arrays.fill(out, 0.f);
        Thread[] threads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            threads[iThread] = new Thread(new Downsample(dims, vlen, nLayers, 
                          (outDim * iThread) / nThreads, (outDim * (iThread + 1)) / nThreads, 
                          chunkSize, outDim, radius, 
                          in, out, statusListener));
            threads[iThread].start();
        }
        for (Thread thread : threads)
            try {
                thread.join();
            }catch (InterruptedException e) {
            }
        return out;
    }
    
    /**
     * Doing Gauss downsampling over the last index of inData
     * @param dims    dimensions     of the inData array
     * @param vlen    vector length  of the inData array
     * @param outDim  last dimension of the result array
     * @param in      data array according to the VisNow convention (vlen * dims[0] * ... elements)
     * @param radius  Gaussian radius (should be > 1, default dims[nDims - 1] / (float)outDim
     * @return  in array downsampled over the last index (vlen * dims[0] * ... * outDims elements)
     * 
            in = downsample(tDims, vlen, 1, chunkSize, outDims[iDim], scale, in, nThreads, statusListener);
     */
    private static FloatLargeArray downsample(int[] dims, int vlen, int nLayers, int chunkSize, 
                                      int outDim, float scale, LargeArray in, int nThreads,
                                      FloatValueModificationListener statusListener)
    {
        int nDims = dims.length;
        int downDim = dims[nDims - 1];
        int nOut, skip = vlen;
        for (int i = 0; i < nDims - 1; i++) 
            skip *= dims[i];
        nOut = skip * outDim;
        float radius = scale * ((float)downDim / outDim + 1);
        FloatLargeArray out = new FloatLargeArray(nOut * nLayers, true);
        
        Thread[] threads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            threads[iThread] = new Thread(new LargeDownsample(dims, vlen, nLayers, 
                          (outDim * iThread) / nThreads, (outDim * (iThread + 1)) / nThreads, 
                          chunkSize, outDim, radius, 
                          in, out, statusListener));
            threads[iThread].start();
        }
        for (Thread thread : threads)
            try {
                thread.join();
            }catch (InterruptedException e) {
            }
        return out;
    }
    
        /**
     * Doing Gauss downsampling  of inData
     * @param dims    dimensions     of the inData array
     * @param vlen    vector length  of the inData array
     * @param outDims dimensions of the result array
     * @param in      data array according to the VisNow convention (vlen * dims[0] * ... elements)
     * @param scale   Gaussian scale (should be >= 1. When downsample factor is d, Gaussian sigma will be scale*d.
     * @return downsampled inData array (vlen * outDims[0] * ... elements)
     */
    public static float[] doGaussianResampling(int[] dims, int vlen, int[] outDims, 
                                      float[] in, float scale, int nThreads, 
                                      FloatValueModificationListener statusListener)
    {
        int nDims = dims.length;
        for (int iDim = nDims - 1; iDim >= 0; iDim--) {  // doing Gauss downsampling over index iDim
            int[] tDims = new int[iDim + 1];
            System.arraycopy(dims, 0, tDims, 0, tDims.length);
            int chunkSize = vlen; 
            for (int i = 0; i < iDim; i++) 
                chunkSize *= dims[i];
            chunkSize*= dims[iDim];
            int nLayers = 1;      
            for (int i = iDim + 1; i < nDims; i++) 
                nLayers *= outDims[i];
            in = downsample(tDims, vlen, nLayers, chunkSize, outDims[iDim], scale, in, nThreads, statusListener);
        }
        return in;
    }
    
    /**
     * Doing Gauss downsampling  of inData
     * @param dims    dimensions     of the inData array
     * @param vlen    vector length  of the inData array
     * @param outDims dimensions of the result array
     * @param in      data array according to the VisNow convention (vlen * dims[0] * ... elements)
     * @param scale   Gaussian scale (should be >= 1. When downsample factor is d, Gaussian sigma will be scale*d.
     * @return downsampled inData array (vlen * outDims[0] * ... elements)
     */
    public static float[] doGaussianResampling(int[] dims, int vlen, int[] outDims, 
                                      LargeArray in, float scale, int nThreads, 
                                      FloatValueModificationListener statusListener)
    {
        int nDims = dims.length;
        for (int iDim = nDims - 1; iDim >= 0; iDim--) {  // doing Gauss downsampling over index iDim
            int[] tDims = new int[iDim + 1];
            System.arraycopy(dims, 0, tDims, 0, tDims.length);
            int chunkSize = vlen; 
            for (int i = 0; i < iDim; i++) 
                chunkSize *= dims[i];
            chunkSize*= dims[iDim];
            int nLayers = 1;      
            for (int i = iDim + 1; i < nDims; i++) 
                nLayers *= outDims[i];
            in = downsample(tDims, vlen, nLayers, chunkSize, outDims[iDim], scale, in, nThreads, statusListener);
        }
        return in.getFloatData();
    }
    
    public static RegularField doGaussianResampling(RegularField inField, int[] outDims, float sigma, int nThreads)
    {
        if (inField == null || inField.getDims() == null || inField.getDims().length < 2)
            return null;
        int[] inDims = inField.getDims();
        LargeArray outData = null;
        RegularField outField = new RegularField(outDims);
        float[][] inAffine = inField.getAffine();
        float[][] outAffine = new float[4][3];
        for (int i = 0; i < inField.getDims().length; i++) {
            outAffine[3][i] = inAffine[3][i];
            for (int j = 0; j < inField.getDims().length; j++)
                outAffine[j][i] = (inAffine[j][i] * inDims[i]) / outDims[i];
        }
        outField.setAffine(outAffine);
        if (inField.getCoords() != null) {
            TimeData inCoords = inField.getCoords();
            for (int i = 0; i < inCoords.getNSteps(); i++)
                outField.setCoords(
                        new FloatLargeArray(
                                doGaussianResampling(inDims, 3, outDims, 
                                                     inCoords.getValues().get(i), 
                                                     sigma, nThreads, null)), inCoords.getTime(i));
        }
        for (int component = 0; component < inField.getNComponents(); component++) {
            DataArray da = inField.getComponent(component);
            int vlen = da.getVectorLength();
            FloatLargeArray outFData;
            if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                outFData = 
                        new FloatLargeArray(
                                doGaussianResampling(inDims, vlen, outDims, 
                                                    (FloatLargeArray) da.getRawArray(), 
                                                     sigma, nThreads, null));
            } else {
                outFData = 
                        new FloatLargeArray(
                                doGaussianResampling(inDims, vlen, outDims, 
                                                     da.getRawFloatArray(), 
                                                     sigma, nThreads, null));
            }
            if (da.isNumeric())
                switch (da.getType()) {
                    case FIELD_DATA_BYTE:
                        outData = new UnsignedByteLargeArray(outFData.length(), false);
                        for (long i = 0; i < outFData.length(); i++)
                            outData.setByte(i, (byte) ((int) (max(0, min(255, (int) outFData.getFloat(i)))) & 0xff));
                        break;
                    case FIELD_DATA_LOGIC:
                        outData = new LogicLargeArray(outFData.length(), false);
                        for (long i = 0; i < outFData.length(); i++)
                            outData.setBoolean(i, outFData.getFloat(i) != 0.0);
                        break;
                    case FIELD_DATA_SHORT:
                    case FIELD_DATA_INT:
                    case FIELD_DATA_DOUBLE:
                    case FIELD_DATA_COMPLEX:
                    case FIELD_DATA_STRING:
                        outData = LargeArrayUtils.create(da.getType().toLargeArrayType(), outFData.length(), false);
                        for (long i = 0; i < outFData.length(); i++)
                            outData.setFloat(i, outFData.getFloat(i));
                        break;
                    case FIELD_DATA_FLOAT:
                        outData = outFData;
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported data type");
                }
            DataArray outDA = DataArray.create(outData, da.getVectorLength(), da.getName()).unit(da.getUnit()).userData(da.getUserData());
//            if (retainMinMax)
                outDA.setPreferredRanges(da.getPreferredMinValue(),     da.getPreferredMaxValue(), 
                                         da.getPreferredPhysMinValue(), da.getPreferredPhysMaxValue());
            outField.addComponent(outDA);
        }
        return outField;
    }

    
    public static void out(int[] dims, int[] range, float[] data, String name)
    {
        String[] coords = {"x 0 ", "y 0 ", "z 0 "};
            try (PrintWriter pr = new PrintWriter(new File("/tmp/"+name+".vnf"))) {
                pr.println("#VisNow regular field");
                pr.print("dims: ");
                for (int i = 0; i < dims.length; i++)
                    pr.print(" " + dims[i]);
                pr.println("");
                if (range != null)
                    for (int i = 0; i < range.length; i++)
                        pr.println(coords[i] + (range[i] - 1));
                pr.println("component energy  float");
                pr.println("file "+name+" binary");
                pr.println("energy");
            } catch (IOException e) {
            }
            try (DataOutputStream outStr = new DataOutputStream(new FileOutputStream("/tmp/"+name))) {
                byte buf[] = new byte[4*data.length];
                for (int i=0; i<data.length; ++i)
                {
                    int val = Float.floatToRawIntBits(data[i]);
                    buf[4 * i] = (byte) (val >> 24);
                    buf[4 * i + 1] = (byte) (val >> 16) ;
                    buf[4 * i + 2] = (byte) (val >> 8);
                    buf[4 * i + 3] = (byte) (val);
                }
                outStr.write(buf);
                outStr.close();
            } catch (IOException e) {
            }
    }
    
    
    private static class Test implements Runnable
    {
        private int[] dims;
        private float[] in;
        private int start, end;
        private int n = 1;

        public Test(int[] dims, float[] in, int start, int end)
        {
            this.dims = dims;
            this.in = in;
            this.start = start;
            this.end = end;
            for (int i = 0; i < dims.length; i++)
                n *= dims[i];
        }
        
        @Override
        public void run()
        {
            
            switch (dims.length)
            {
            case 1:
                for (int j = start; j < end; j++) 
                    in[j] = (float) (Math.sin(((float)j * j) / n));
                break;
            case 2:
                for (int j = start, l = start * dims[0]; j < end; j++) 
                    for (int k = 0; k < dims[0]; k++, l++)
                    in[l] = (float) (Math.sin((300. * j * k) / n));
                break;
            case 3:
                for (int i = start, l = start * dims[0] * dims[1]; i < end; i++)
                    for (int j = 0; j < dims[1]; j++) 
                        for (int k = 0; k < dims[0]; k++, l++)
                            in[l] = (float) (Math.sin((300. * i * j * k) / n));
                break;
            }
        }
    
    }
    
    private static void test(int[] dimsIn, int down)
    {
        int nThreads = 6;
        float scale = 2.5f;
        int[] dimsOut = new int[dimsIn.length];
        int n = 1;
        for (int i = 0; i < dimsOut.length; i++) {
            dimsOut[i] = dimsIn[i] / down;
            n *= dimsIn[i];
        }
        float[] in = new float[n];
        long t = System.currentTimeMillis();
        Thread[] threads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            int k = dimsIn[dimsIn.length - 1];
            threads[iThread] = new Thread(new Test(dimsIn, in, (k * iThread) / nThreads, ((iThread + 1) * k) / nThreads));
            threads[iThread].start();
        }
        for (Thread thread : threads)
            try {
                thread.join();
            }catch (InterruptedException e) {
            }
        System.out.println("tinit = " + (System.currentTimeMillis() - t));
        t = System.currentTimeMillis();
        float[] out = doGaussianResampling(dimsIn, 1, dimsOut, in, scale, nThreads, null);
        System.out.println("t = " + (System.currentTimeMillis() - t));
        out(dimsIn,  null,    in, "in"+dimsIn.length);
        out(dimsOut, dimsIn, out, "out"+dimsIn.length);
    }
    
    public static void main(String[] args)
    {
//        test(new int[]{200000}, 100);
        test(new int[]{10000, 20000}, 100);
        test(new int[]{400, 600, 800}, 10);
    }
}
