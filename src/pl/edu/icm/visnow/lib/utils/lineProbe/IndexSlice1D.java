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

package pl.edu.icm.visnow.lib.utils.lineProbe;

import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.IndexedQuadArray;
import static org.globus.gsi.util.Oid.O;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayType;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.visnow.geometries.objects.generics.OpenAppearance;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.lib.utils.RegularFieldToIrregularField;

/**
 *
 * @author know
 */


public class IndexSlice1D {
    
    private static class SliceArray implements Runnable
    {
        private final int iThread;
        private final int nThreads;
        private final long n;
        private final long start;
        private final long step;
        private final int[] off;
        private final float[] w;
        private final LargeArray[] inData;
        private final LargeArray[] outData;
        private final int[] vlens;
                
        public SliceArray(int iThread, int nThreads, 
                          long n, long start, long step,
                          int[] off, float[] w,
                          LargeArray[] inData, LargeArray[] outData,            
                          int[] vlens) 
        {
            this.iThread  = iThread;
            this.nThreads = nThreads;
            this.n        = n;
            this.start    = start;
            this.step     = step;
            this.off      = off;
            this.w        = w;
            this.inData   = inData;
            this.outData  = outData;
            this.vlens    = vlens;
        }
        
        @Override
        public void run() 
        {
            int nData = inData.length;
            for (int idata =  (iThread * nData) / nThreads; 
                     idata < ((iThread + 1) * nData) / nThreads; 
                     idata++) {
                int veclen = vlens[idata];
                LargeArray in  = inData[idata];
                LargeArray out = outData[idata] = LargeArrayUtils.create(LargeArrayType.FLOAT, n * veclen);
                switch (off.length) {
                case 0:
                    for (long i = 0, j = start; i < n; i++, j += step) 
                        for (int k = 0; k < veclen; k++) 
                            out.set(i * veclen + k, in.getFloat(j * veclen + k));
                    break;
                case 1:
                    int of = off[0];
                    float t = w[0];
                    for (long i = 0, j = start; i < n; i++, j += step) 
                        for (int k = 0; k < veclen; k++) 
                            out.set(i * veclen + k, (float)((1 - t) * in.getFloat( j       * veclen + k) +
                                                                 t  * in.getFloat((j + of) * veclen + k)));
                    break;
                case 2:
                    int of0 = off[0];
                    float t0 = w[0];
                    int of1 = off[1];
                    float t1 = w[1];
                    for (long i = 0, j = start; i < n; i++, j += step) 
                        for (int k = 0; k < veclen; k++) 
                            out.set(i * veclen + k, 
                                    (float)((1 - t0) * (1 - t1) * in.getFloat( j              * veclen + k) +
                                                 t0  * (1 - t1) * in.getFloat((j + of0)       * veclen + k) +
                                            (1 - t0) *      t1  * in.getFloat((j + of1)       * veclen + k) +
                                                 t0  *      t1  * in.getFloat((j + of0 + of1) * veclen + k)));
                    break;
                }
                    
            }
        }
    }
    
    
    
    public static RegularField slice(RegularField inField, int axis, float[] sliceCrds) 
    {
        int[] dims = inField.getDims();
        int n = dims[axis];
        
        int nData = inField.getNComponents();
        DataArray[] outDataArrs = new DataArray[nData];
        int nDataItems = 0;
        for (int i =  0, idata =  0 ; i < nData; i++) {
            DataArray data = inField.getComponent(i);
            if (data == null || !data.isNumeric())
                continue;
            TimeData timeData = data.getTimeData();
            nDataItems += timeData.getNSteps();
            outDataArrs[idata] = DataArray.create(DataArrayType.FIELD_DATA_FLOAT, n, data.getVectorLength(), 
                                                  data.getName(), data.getUnit(), 
                                                  data.getUserData());
            idata += 1;
        }
        if (inField.hasCoords())
            nDataItems += inField.getCoords().getNSteps();
        LargeArray[] inData  = new LargeArray[nDataItems];
        LargeArray[] outData = new LargeArray[nDataItems];
        int[] vlens          = new int[nDataItems];
        int iDataItem = 0;
        for (int idata =  0;  idata < nData; idata++) {
            DataArray data = inField.getComponent(idata);
            if (data == null || !data.isNumeric())
                continue;
            int vlen = data.getVectorLength();
            TimeData timeData = data.getTimeData();
            for (int i = 0; i < timeData.getNSteps(); i++) {
                vlens[iDataItem]  = vlen;
                inData[iDataItem] = timeData.getValue(i);
                iDataItem += 1;
            }
        }
        if (inField.hasCoords()) {
            TimeData timeData = inField.getCoords();
            for (int i = 0; i < timeData.getNSteps(); i++) {
                vlens[iDataItem]  = 3;
                inData[iDataItem] = timeData.getValue(i);
                iDataItem += 1;
            }
        }
        int k0, k1, k2;
        int start = 0, step = 1;
        
        int[] toff = new int[dims.length - 1];
        float[] tt = new float[dims.length - 1];
        
        if (dims.length == 3)
            switch (axis) {
            case 0:
               k1 = (int)Math.floor(sliceCrds[1]);
               toff[0] = 0;
               if (k1 < 0) {
                   k1 = 0; tt[0] = 0;
               }
               else if (k1 >= dims[1] - 1) {
                   k1 = dims[1] - 1; tt[0] = 0;
               }
               else {
                   tt[0] = sliceCrds[1] - k1;
                   toff[0] = dims[0];
               }
               k2 = (int)Math.floor(sliceCrds[2]);
               toff[0] = 0;
               if (k2 < 0) {
                   k2 = 0; tt[1] = 0;
               }
               else if (k2 >= dims[2] - 1) {
                   k2 = dims[2] - 1; tt[1] = 0;
               }
               else {
                   tt[1] = sliceCrds[2] - k2;
                   toff[1] = dims[0] * dims[1];
               }
               start = (k2 * dims[1] + k1) * dims[0];
               step = 1;
               break;
            case 1:
               k0 = (int)Math.floor(sliceCrds[0]);
               toff[0] = 0;
               if (k0 < 0) {
                   k0 = 0; tt[0] = 0;
               }
               else if (k0 >= dims[0] - 1) {
                   k0 = dims[0] - 1; tt[0] = 0;
               }
               else {
                   tt[0] = sliceCrds[0] - k0;
                   toff[0] = 1;
               }
               k2 = (int)Math.floor(sliceCrds[2]);
               toff[1] = 0;
               if (k2 < 0) {
                   k2 = 0; tt[1] = 0;
               }
               else if (k2 >= dims[2] - 1) {
                   k2 = dims[2] - 1; tt[1] = 0;
               }
               else {
                   tt[1] = sliceCrds[2] - k2;
                   toff[1] = dims[0] * dims[1];
               }
               start = k2 * dims[1] * dims[0] + k0;
               step = dims[0];
               break;
            case 2:
               k0 = (int)Math.floor(sliceCrds[0]);
               toff[0] = 0;
               if (k0 < 0) {
                   k0 = 0; tt[0] = 0;
               }
               else if (k0 >= dims[0] - 1) {
                   k0 = dims[0] - 1; tt[0] = 0;
               }
               else {
                   tt[0] = sliceCrds[0] - k0;
                   toff[0] = 1;
               }
               k1 = (int)Math.floor(sliceCrds[1]);
               toff[1] = 0;
               if (k1 < 0) {
                   k1 = 0; tt[1] = 0;
               }
               else if (k1 >= dims[1] - 1) {
                   k1 = dims[1] - 1; tt[1] = 0;
               }
               else {
                   tt[1] = sliceCrds[1] - k1;
                   toff[1] = dims[0];
               }
               start = k1 * dims[0] + k0;
               step = dims[0] * dims[1];
               break;
            }
        else if (dims.length == 2)
            switch (axis) {
            case 0:
               k1 = (int)Math.floor(sliceCrds[1]);
               toff[0] = 0;
               if (k1 < 0) {
                   k1 = 0; tt[0] = 0;
               }
               else if (k1 >= dims[1] - 1) {
                   k1 = dims[1] - 1; tt[0] = 0;
               }
               else {
                   tt[0] = sliceCrds[1] - k1;
                   toff[0] = dims[0];
               }
               start = + k1 * dims[0];
               step = 1;
               break;
            case 1:
               k0 = (int)Math.floor(sliceCrds[0]);
               toff[0] = 0;
               if (k0 < 0) {
                   k0 = 0; tt[0] = 0;
               }
               else if (k0 >= dims[0] - 1) {
                   k0 = dims[0] - 1; tt[0] = 0;
               }
               else {
                   tt[0] = sliceCrds[0] - k0;
                   toff[0] = 1;
               }
               start = k0;
               step = dims[0];
               break;
            }
        int noff = 0;
        for (int i = 0; i < toff.length; i++)
            if (toff[i] > 0)
                noff += 1;
        int[] off = new int[noff];
        float[] t = new float[noff];
        for (int i = 0, l = 0; i < toff.length; i++)
            if (toff[i] > 0) {
                off[l] = toff[i];
                t[l]   = tt[i];
            }
        
        int nThreads = 
               pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
        if (nThreads > inField.getNComponents())
            nThreads = inField.getNComponents();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] =  new Thread(new SliceArray(iThread, nThreads, n, start, step,
                                                              off, t, inData, outData, vlens));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        int nOutNodes = inField.getDims()[axis];
        RegularField outField = new RegularField(new int[] {nOutNodes});
        int idata = 0;
        for (int i =  0, iOutdata =  0; i < nData; i++) {
            DataArray data = inField.getComponent(i);
            if (data == null || !data.isNumeric())
                continue;
            TimeData timeData = data.getTimeData();
            int nTimeSteps = timeData.getNSteps();
            for (int j = 0; j < nTimeSteps; j++, idata++) 
                outDataArrs[iOutdata].getTimeData().setValue(outData[idata], data.getTime(j));
            outDataArrs[iOutdata].setPreferredRanges(data.getPreferredMinValue(), data.getPreferredMaxValue(), 
                                                     data.getPreferredPhysMinValue(), data.getPreferredPhysMaxValue());
            outField.addComponent(outDataArrs[iOutdata]);
            iOutdata += 1;
        }
        if (inField.hasCoords()) {
            TimeData outTimeCoords = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
            for (int i = 0; i < inField.getCoords().getNSteps(); i++, idata++) {
                outTimeCoords.setValue(outData[idata], inField.getCoords().getTime(i));
                outField.setCoords(outTimeCoords);
            }
        }
        else {
            float[][] affine = inField.getAffine();
            float[][] sliceAffine = new float[4][3];
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 3; j++) {
                    sliceAffine[i][j] = 0;
                }
            }
            for (int i = 0; i < 3; i++) {
                sliceAffine[0][i] = affine[axis][i];
                if (inField.getDims().length == 2)
                    if (axis == 0)
                        sliceAffine[3][i] = affine[3][i] + sliceCrds[1] * affine[1][i];
                    else
                        sliceAffine[3][i] = affine[3][i] + sliceCrds[0] * affine[0][i];
                else if (axis == 0)
                    sliceAffine[3][i] = affine[3][i] + sliceCrds[1] * affine[1][i] + sliceCrds[2] * affine[2][i];
                else if (axis == 1)
                    sliceAffine[3][i] = affine[3][i] + sliceCrds[0] * affine[0][i] + sliceCrds[2] * affine[2][i];
                else
                    sliceAffine[3][i] = affine[3][i] + sliceCrds[0] * affine[0][i] + sliceCrds[1] * affine[1][i];
            }
            outField.setAffine(sliceAffine);
            outField.setCoords(outField.getCoordsFromAffine(), 0);
        }
        float[] outT = new float[nOutNodes];
        float[] outC = outField.getCoords(0).getFloatData();
        outT[0] = 0;
        for (int i = 1; i < nOutNodes; i++) 
            outT[i] = (float)Math.sqrt((outC[3 * i]     - outC[3 * i - 3]) * (outC[3 * i]     - outC[3 * i - 3]) +
                                       (outC[3 * i + 1] - outC[3 * i - 2]) * (outC[3 * i + 1] - outC[3 * i - 2]) +
                                       (outC[3 * i + 2] - outC[3 * i - 1]) * (outC[3 * i + 2] - outC[3 * i - 1])) +
                                       outT[i - 1];
        outField.addComponent(DataArray.create(outT, 1, "t"));
        return outField;
    }
    
    public static IrregularField irregularSlice(RegularField inField, int axis, float[] sliceCrds) 
    {
         return RegularFieldToIrregularField.createIrregular(slice(inField, axis, sliceCrds));
    }
    
    public static RegularField probeGlyph(RegularField inField, int axis, float[] sliceCrds) 
    {
        int[] dims = inField.getDims();
        int nOutNodes = dims[axis];
        RegularField outField = new RegularField(new int[] {nOutNodes});
        float[] inCoords = null;
        if (inField.hasCoords()) {
            inCoords = inField.getCurrentCoords().getData();
            int k0, k1, k2;
            int start = 0, step = 1;

            int[] toff = new int[dims.length - 1];
            float[] tt = new float[dims.length - 1];

            if (dims.length == 3)
                switch (axis) {
                case 0:
                   k1 = (int)Math.floor(sliceCrds[1]);
                   toff[0] = 0;
                   if (k1 < 0) {
                       k1 = 0; tt[0] = 0;
                   }
                   else if (k1 >= dims[1] - 1) {
                       k1 = dims[1] - 1; tt[0] = 0;
                   }
                   else {
                       tt[0] = sliceCrds[1] - k1;
                       toff[0] = dims[0];
                   }
                   k2 = (int)Math.floor(sliceCrds[2]);
                   toff[0] = 0;
                   if (k2 < 0) {
                       k2 = 0; tt[1] = 0;
                   }
                   else if (k2 >= dims[2] - 1) {
                       k2 = dims[2] - 1; tt[1] = 0;
                   }
                   else {
                       tt[1] = sliceCrds[2] - k2;
                       toff[1] = dims[0] * dims[1];
                   }
                   start = (k2 * dims[1] + k1) * dims[0];
                   step = 1;
                   break;
                case 1:
                   k0 = (int)Math.floor(sliceCrds[0]);
                   toff[0] = 0;
                   if (k0 < 0) {
                       k0 = 0; tt[0] = 0;
                   }
                   else if (k0 >= dims[0] - 1) {
                       k0 = dims[0] - 1; tt[0] = 0;
                   }
                   else {
                       tt[0] = sliceCrds[0] - k0;
                       toff[0] = 1;
                   }
                   k2 = (int)Math.floor(sliceCrds[2]);
                   toff[1] = 0;
                   if (k2 < 0) {
                       k2 = 0; tt[1] = 0;
                   }
                   else if (k2 >= dims[2] - 1) {
                       k2 = dims[2] - 1; tt[1] = 0;
                   }
                   else {
                       tt[1] = sliceCrds[2] - k2;
                       toff[1] = dims[0] * dims[1];
                   }
                   start = k2 * dims[1] * dims[0] + k0;
                   step = dims[0];
                   break;
                case 2:
                   k0 = (int)Math.floor(sliceCrds[0]);
                   toff[0] = 0;
                   if (k0 < 0) {
                       k0 = 0; tt[0] = 0;
                   }
                   else if (k0 >= dims[0] - 1) {
                       k0 = dims[0] - 1; tt[0] = 0;
                   }
                   else {
                       tt[0] = sliceCrds[0] - k0;
                       toff[0] = 1;
                   }
                   k1 = (int)Math.floor(sliceCrds[1]);
                   toff[1] = 0;
                   if (k1 < 0) {
                       k1 = 0; tt[1] = 0;
                   }
                   else if (k1 >= dims[1] - 1) {
                       k1 = dims[1] - 1; tt[1] = 0;
                   }
                   else {
                       tt[1] = sliceCrds[1] - k1;
                       toff[1] = dims[0];
                   }
                   start = k1 * dims[0] + k0;
                   step = dims[0] * dims[1];
                   break;
                }
            else if (dims.length == 2)
                switch (axis) {
                case 0:
                   k1 = (int)Math.floor(sliceCrds[1]);
                   toff[0] = 0;
                   if (k1 < 0) {
                       k1 = 0; tt[0] = 0;
                   }
                   else if (k1 >= dims[1] - 1) {
                       k1 = dims[1] - 1; tt[0] = 0;
                   }
                   else {
                       tt[0] = sliceCrds[1] - k1;
                       toff[0] = dims[0];
                   }
                   start = + k1 * dims[0];
                   step = 1;
                   break;
                case 1:
                   k0 = (int)Math.floor(sliceCrds[0]);
                   toff[0] = 0;
                   if (k0 < 0) {
                       k0 = 0; tt[0] = 0;
                   }
                   else if (k0 >= dims[0] - 1) {
                       k0 = dims[0] - 1; tt[0] = 0;
                   }
                   else {
                       tt[0] = sliceCrds[0] - k0;
                       toff[0] = 1;
                   }
                   start = k0;
                   step = dims[0];
                   break;
                }
            int noff = 0;
            for (int i = 0; i < toff.length; i++)
                if (toff[i] > 0)
                    noff += 1;
            int[] off = new int[noff];
            float[] t = new float[noff];
            for (int i = 0, l = 0; i < toff.length; i++)
                if (toff[i] > 0) {
                    off[l] = toff[i];
                    t[l]   = tt[i];
                }
            }
        else {
            float[][] affine = inField.getAffine();
            float[][] sliceAffine = new float[4][3];
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 3; j++) {
                    sliceAffine[i][j] = 0;
                }
            }
            for (int i = 0; i < 3; i++) {
                sliceAffine[0][i] = affine[axis][i];
                if (inField.getDims().length == 2)
                    if (axis == 0)
                        sliceAffine[3][i] = affine[3][i] + sliceCrds[1] * affine[1][i];
                    else
                        sliceAffine[3][i] = affine[3][i] + sliceCrds[0] * affine[0][i];
                else if (axis == 0)
                    sliceAffine[3][i] = affine[3][i] + sliceCrds[1] * affine[1][i] + sliceCrds[2] * affine[2][i];
                else if (axis == 1)
                    sliceAffine[3][i] = affine[3][i] + sliceCrds[0] * affine[0][i] + sliceCrds[2] * affine[2][i];
                else
                    sliceAffine[3][i] = affine[3][i] + sliceCrds[0] * affine[0][i] + sliceCrds[1] * affine[1][i];
            }
//            outField.setAffine(sliceAffine);
//            outField.setCoords(outField.getCoordsFromAffine(), 0);
            
        }
        float[] outT = new float[nOutNodes];
        float[] outC = outField.getCoords(0).getFloatData();
        outT[0] = 0;
        for (int i = 1; i < nOutNodes; i++) 
            outT[i] = (float)Math.sqrt((outC[3 * i]     - outC[3 * i - 3]) * (outC[3 * i]     - outC[3 * i - 3]) +
                                       (outC[3 * i + 1] - outC[3 * i - 2]) * (outC[3 * i + 1] - outC[3 * i - 2]) +
                                       (outC[3 * i + 2] - outC[3 * i - 1]) * (outC[3 * i + 2] - outC[3 * i - 1])) +
                                       outT[i - 1];
        outField.addComponent(DataArray.create(outT, 1, "t"));
        return outField;
    }
    
    public static OpenBranchGroup getGlyph(RegularField inField, int axis, float[] sliceCrds)
    {
        OpenAppearance lineApp                 = new OpenAppearance();
        OpenShape3D lineShape                  = new OpenShape3D();
        OpenBranchGroup  glyphGroup            = new OpenBranchGroup();
        IndexedLineArray glyphLines            = new IndexedLineArray(6,  GeometryArray.COORDINATES | GeometryArray.COLOR_3, 6);
        glyphLines.setCoordinateIndices(0, new int[] {0, 1, 2, 3, 4, 5});
        glyphLines.setColorIndices(0, new int[] {0, 0, 1, 1, 2, 2});
        glyphLines.setCapability(GeometryArray.ALLOW_COORDINATE_READ);
        glyphLines.setCapability(GeometryArray.ALLOW_COORDINATE_WRITE);
//        glyphLines.setCoordinates(0, glyphVerts);
//        glyphLines.setColors(0, lineColors);
//        OpenShape lineShape = new O.setAppearance(lineApp);
        lineShape.addGeometry(glyphLines);
        glyphGroup.addChild(lineShape);
        return null;
    }

}
