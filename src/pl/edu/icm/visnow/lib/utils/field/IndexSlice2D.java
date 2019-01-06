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

package pl.edu.icm.visnow.lib.utils.field;

import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.utils.SliceUtils;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.*;

/**
 *
 * @author know
 */


public class IndexSlice2D
{
    
    protected RegularField inField = null;
    protected int[][] extents;
    protected float[] position;
    protected float[] sliceCrds;
    protected int[] inDims;
    protected long[] lDims;
    protected float[][] affine;
    
    protected int[] outDims = new int[2];
    protected int nOutNodes = 1;
    
    protected int nData;
    protected int nDataItems = 0;
    protected LargeArray[] inData;
    protected DataArray[] outDataArrs;
    protected FloatLargeArray[] outData;
    protected int[] vlens;
    
    protected int axis = -1;
    protected float fSlice;
    protected RegularField regularSlice = null;
    protected float[][] sliceAffine = new float[4][3];
//    protected float[] sliceCoords;
    protected float[] indexCoords;
    
    
    public IndexSlice2D(RegularField field, int axis, float[] sliceCrds)
    {
        if (field == null || field.getDimNum() != 3)
            return;
        inField = field;
        inDims = inField.getDims();
        lDims =  inField.getLDims();
        this.axis = Math.max(0, Math.min(axis, 2));
        this.sliceCrds = sliceCrds;
        if (axis >= inField.getDimNum() ||axis < 0) 
            axis = 0;
        fSlice = sliceCrds[axis];
        affine = inField.getAffine();
        nData = inField.getNComponents();
        outDataArrs = new DataArray[nData];
        nDataItems = 0;
        for (int i =  0, idata =  0 ; i < nData; i++) {
            DataArray data = inField.getComponent(i);
            if (data == null || !data.isNumeric())
                continue;
            TimeData timeData = data.getTimeData();
            nDataItems += timeData.getNSteps();
            idata += 1;
        }
        if (inField.hasCoords())
            nDataItems += inField.getCoords().getNSteps();
        inData  = new LargeArray[nDataItems];
        outData = new FloatLargeArray[nDataItems];
        vlens   = new int[nDataItems];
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
        computeSliceDims();
    }
    
    private void computeSliceDims()
    {
        nOutNodes = 1;
        for (int i = 0, j = 0; i < inDims.length; i++)
            if (i != axis) {
                outDims[j] = inDims[i];
                nOutNodes *= outDims[j];
                j += 1;
            }
    }
    
    private RegularField slice()
    {
        computeSliceDims();
        for (int iDataItem = 0; iDataItem < nDataItems; iDataItem++)
            outData[iDataItem] = new FloatLargeArray(vlens[iDataItem] * nOutNodes);
        for (int i =  0, idata =  0 ; i < nData; i++) {
            DataArray data = inField.getComponent(i);
            if (data == null || !data.isNumeric())
                continue;
            outDataArrs[idata] = DataArray.create(DataArrayType.FIELD_DATA_FLOAT, nOutNodes, data.getVectorLength(), 
                                                  data.getName(), data.getUnit(), 
                                                  data.getUserData());
            idata += 1;
        }
        computeSlicedData();
        regularSlice = new RegularField(outDims);
        int idata = 0;
        for (int i =  0; i < nData; i++) {
            DataArray data = inField.getComponent(i);
            if (data == null || !data.isNumeric())
                continue;
            TimeData timeData = data.getTimeData();
            TimeData outTimeData = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
            int nTimeSteps = timeData.getNSteps();
            
            for (int j = 0; j < nTimeSteps; j++, idata++) 
                outTimeData.setValue(outData[idata], data.getTime(j));
            regularSlice.addComponent(DataArray.create(outTimeData, 
                                                       data.getVectorLength(), 
                                                       data.getName(), 
                                                       data.getUnit(), 
                                                       data.getUserData()).
                                       preferredRanges(data.getPreferredMinValue(), 
                                                       data.getPreferredMaxValue(), 
                                                       data.getPreferredPhysMinValue(), 
                                                       data.getPreferredPhysMaxValue()));
        }
        if (inField.hasCoords()) {
            TimeData outTimeCoords = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
            for (int i = 0; i < inField.getCoords().getNSteps(); i++, idata++) 
                outTimeCoords.setValue(outData[idata], inField.getCoords().getTime(i));
            regularSlice.setCoords(outTimeCoords);
        }
        else
            regularSlice.setAffine(sliceAffine);
        indexCoords= new float[3 * nOutNodes];
        for (int i = 0, l = 0; i < outDims[1]; i++) 
            for (int j = 0; j < outDims[0]; j++, l++) 
                switch (axis) {
                    case 0:
                        indexCoords[3 * l] = fSlice;
                        indexCoords[3 * l + 1] = j;
                        indexCoords[3 * l + 2] = i;
                        break;
                    case 1:
                        indexCoords[3 * l] = j;
                        indexCoords[3 * l + 1] = fSlice;
                        indexCoords[3 * l + 2] = i;
                        break;
                    case 2:
                        indexCoords[3 * l] = j;
                        indexCoords[3 * l + 1] = i;
                        indexCoords[3 * l + 2] = fSlice;
                        break;
                }
        if (regularSlice.getComponent(INDEX_COORDS) != null)
            regularSlice.removeComponent(INDEX_COORDS);
        regularSlice.addComponent(DataArray.create(indexCoords, 3, INDEX_COORDS));
        return regularSlice;
    }

    private class SliceRawDataArrays implements Runnable
    {
        private final int iThread;
        private final int nThreads;
        
        private final LargeArray[] inData;
        private final LargeArray[] outData;
        private final int[] vlens;
        
                
        public SliceRawDataArrays(int iThread, int nThreads, 
                          LargeArray[] inData, LargeArray[] outData,            
                          int[] vlens) 
        {
            this.iThread  = iThread;
            this.nThreads = nThreads;
            this.inData   = inData;
            this.outData  = outData;
            this.vlens    = vlens;
        }
        
        @Override
        public void run() 
        {
            int slice = (int)fSlice;
            int nData = inData.length;
            for (int idata =  (iThread * nData) / nThreads; 
                     idata < ((iThread + 1) * nData) / nThreads; 
                     idata++) {
                int veclen = vlens[idata];
                if (slice == fSlice)
                    outData[idata] = SliceUtils.get2DFloatSlice(inData[idata], lDims, axis, slice, (long) veclen);
                else {
                    float t = fSlice - slice;
                    LargeArray d0 = SliceUtils.get2DFloatSlice(inData[idata], lDims, axis, slice, (long) veclen);
                    LargeArray d1 = SliceUtils.get2DFloatSlice(inData[idata], lDims, axis, slice + 1, (long) veclen);
                    for (long i = 0; i < outData[idata].length(); i++)
                        outData[idata].setFloat(i, t * d1.getFloat(i) + (1 - t) * d0.getFloat(i));
                }
            }
        }
    }
    
    private void computeSlicedData()
    {
        int nThreads = 
               pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
        if (nThreads > inField.getNComponents())
            nThreads = inField.getNComponents();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] =  new Thread(new SliceRawDataArrays(iThread, nThreads, inData, outData, vlens));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
    }
    
    public static RegularField slice(RegularField inField, int axis, float[] sliceCrds)
    {
        return new IndexSlice2D(inField, axis, sliceCrds).slice();
    }
}
