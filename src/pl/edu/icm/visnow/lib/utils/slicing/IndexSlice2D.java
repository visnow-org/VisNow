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

package pl.edu.icm.visnow.lib.utils.slicing;

import java.util.Arrays;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;
import javax.media.j3d.LineStripArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.utils.SliceUtils;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.geometries.parameters.ComponentColorMap;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.lib.utils.RegularFieldToIrregularField;

/**
 *
 * @author know
 */


public class IndexSlice2D {
    
    protected RegularField inField = null;
    protected IndexSliceParams params;
    protected int[] lastDims = null;
    protected long[] dims = null;
    protected int axis;
    protected float fSlice;
    protected ComponentColorMap componentColorMap;

    public IndexSlice2D(IndexSliceParams params, ComponentColorMap componentColorMap)
    {
        this.params = params;
        this.componentColorMap = componentColorMap;
    }
    
    public IndexSlice2D(RegularField inField, IndexSliceParams params, ComponentColorMap componentColorMap)
    {
        this(params, componentColorMap);
        updateInField(inField);
    }
    
    public final void updateInField(RegularField inField)
    {
        if (inField.getDimNum() != 3)
            return;
        this.inField = inField;
        dims = inField.getLDims();
        updateGlyph();
    }
    
    private class SliceArray implements Runnable
    {
        private final int iThread;
        private final int nThreads;
        
        private final LargeArray[] inData;
        private final LargeArray[] outData;
        private final int[] vlens;
                
        public SliceArray(int iThread, int nThreads, 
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
                    outData[idata] = SliceUtils.get2DFloatSlice(inData[idata], dims, axis, slice, (long) veclen);
                else {
                    float t = fSlice - slice;
                    LargeArray d0 = SliceUtils.get2DFloatSlice(inData[idata], dims, axis, slice, (long) veclen);
                    LargeArray d1 = SliceUtils.get2DFloatSlice(inData[idata], dims, axis, slice + 1, (long) veclen);
                    for (long i = 0; i < outData[idata].length(); i++)
                        outData[idata].setFloat(i, t * d1.getFloat(i) + (1 - t) * d0.getFloat(i));
                }
                    
            }
        }
    }
    
    
    public RegularField slice() 
    {
        axis = params.getAxis();
        float[] sliceCrds = params.getPosition();
        dims = inField.getLDims();
        int[] outDims = new int[2];
        nOutNodes = 1;
        for (int i = 0, j = 0; i < dims.length; i++)
            if (i != axis) {
                outDims[j] = (int)dims[i];
                nOutNodes *= outDims[j];
                j += 1;
            }
        
        int nData = inField.getNComponents();
        DataArray[] outDataArrs = new DataArray[nData];
        int nDataItems = 0;
        for (int i =  0, idata =  0 ; i < nData; i++) {
            DataArray data = inField.getComponent(i);
            if (data == null || !data.isNumeric())
                continue;
            TimeData timeData = data.getTimeData();
            nDataItems += timeData.getNSteps();
            outDataArrs[idata] = DataArray.create(DataArrayType.FIELD_DATA_FLOAT, nOutNodes, data.getVectorLength(), 
                                                  data.getName(), data.getUnit(), 
                                                  data.getUserData());
            idata += 1;
        }
        if (inField.hasCoords())
            nDataItems += inField.getCoords().getNSteps();
        LargeArray[] inData  = new LargeArray[nDataItems];
        FloatLargeArray[] outData = new FloatLargeArray[nDataItems];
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
                outData[iDataItem] = new FloatLargeArray(vlen * nOutNodes);
                iDataItem += 1;
            }
        }
        if (inField.hasCoords()) {
            TimeData timeData = inField.getCoords();
            for (int i = 0; i < timeData.getNSteps(); i++) {
                vlens[iDataItem]  = 3;
                inData[iDataItem] = timeData.getValue(i);
                outData[iDataItem] = new FloatLargeArray(3 * nOutNodes);
                iDataItem += 1;
            }
        }
        
        int nThreads = 
               pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
        if (nThreads > inField.getNComponents())
            nThreads = inField.getNComponents();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] =  new Thread(new SliceArray(iThread, nThreads, inData, outData, vlens));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        
        RegularField outField = new RegularField(outDims);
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
        outField.addComponent(DataArray.create(outT, 1, "probe_line_coord"));
        return outField;
    }
    
    public IrregularField irregularSlice() 
    {
         return RegularFieldToIrregularField.createIrregular(slice());
    }
    
    // glyph used for interactive display (continuously updated when position slider is adjusting)
    protected OpenShape3D lineShape = new OpenShape3D();
    protected OpenBranchGroup  glyphGroup = new OpenBranchGroup();
    protected LineStripArray glyphLines;
    protected OpenBranchGroup parent = new OpenBranchGroup();
    
    protected int nOutNodes = 0;
    protected FloatLargeArray outCoords;
    protected byte[] colors;
    
    protected int[] startstep = new int[2];
    protected int[] off;
    protected float[] w;

    
    public OpenBranchGroup getGlyph()
    {
        return parent;
    }
    
    protected void updateCoords()
    {
        int axis = params.getAxis();
        int slice = (int)fSlice;
        float[] sliceCrds = params.getPosition();
        if (inField.hasCoords()) {
            if (slice == fSlice)
                outCoords = SliceUtils.get2DFloatSlice(inField.getCoords(0), dims, axis, slice, 3);
            else {
                float t = fSlice - slice;
                LargeArray d0 = SliceUtils.get2DFloatSlice(inField.getCoords(0), dims, axis, slice, 3);
                LargeArray d1 = SliceUtils.get2DFloatSlice(inField.getCoords(0), dims, axis, slice + 1, 3);
                if (outCoords == null || outCoords.length() != 3 * nOutNodes)
                    outCoords = new FloatLargeArray(3 * nOutNodes);
                for (long i = 0; i < outCoords.length(); i++)
                    outCoords.setFloat(i, t * d1.getFloat(i) + (1 - t) * d0.getFloat(i));
            }
        }
        else {
            if (outCoords == null || outCoords.length() != 3 * nOutNodes)
                outCoords = new FloatLargeArray(3 * nOutNodes);
            float[][] affine = inField.getAffine();
            switch (axis) {
            case 0:
                for (int i = 0, l = 0; i < dims[2]; i++)
                    for (int j = 0; j < dims[1]; j++) 
                        for (int k = 0; k < 3; k++, l++) 
                            outCoords.setFloat(3 * l + k, affine[3][k] + i * affine[2][k] + 
                                                                         j * affine[1][k] + 
                                                              sliceCrds[0] * affine[0][k]);
                break;
            case 1:
                for (int i = 0, l = 0; i < dims[2]; i++)
                    for (int j = 0; j < dims[0]; j++) 
                        for (int k = 0; k < 3; k++, l++) 
                            outCoords.setFloat(3 * l + k, affine[3][k] + i * affine[2][k] + 
                                                              sliceCrds[1] * affine[1][k] + 
                                                                         j * affine[0][k]);
                break;
            case 2:
                for (int i = 0, l = 0; i < dims[1]; i++)
                    for (int j = 0; j < dims[0]; j++) 
                        for (int k = 0; k < 3; k++, l++) 
                            outCoords.setFloat(3 * l + k, affine[3][k] + sliceCrds[2] * affine[2][k] +
                                                                                    i * affine[1][k] + 
                                                                                    j * affine[0][k]);
                break;
            }
        }
    }
    
    protected void updateColors()
    {
        if (colors == null || colors.length != 3 * nOutNodes)
            colors = new byte[3 * nOutNodes];
        DataArray da =  inField.getComponent(componentColorMap.getDataComponentIndex());
        if (da != null && da.isNumeric()) {
            FloatLargeArray outDa = new FloatLargeArray(da.getVectorLength() * nOutNodes);
            int slice = (int)fSlice;
            if (slice == fSlice)
                outDa = SliceUtils.get2DFloatSlice(da.getRawFloatArray(), dims, axis, slice, da.getVectorLength());
            else {
                float t = fSlice - slice;
                FloatLargeArray d0 = SliceUtils.get2DFloatSlice(da.getRawFloatArray(), dims, axis, slice, da.getVectorLength());
                FloatLargeArray d1 = SliceUtils.get2DFloatSlice(da.getRawFloatArray(), dims, axis, slice + 1, da.getVectorLength());
                for (long i = 0; i < outDa.length(); i++)
                    outDa.setFloat(i, t * d1.getFloat(i) + (1 - t) * d0.getFloat(i));
            }
            float[] fData = outDa.getData();
            int vlen = da.getVectorLength();
            float[] v = new float[vlen];
            for (int i = 0; i < nOutNodes; i++) {
                System.arraycopy(fData, i * vlen, v, 0, vlen);
                byte[] pointColor = ColorMapper.mapByteColor(v, componentColorMap);
                System.arraycopy(pointColor, 0, colors, 3 * i, 3);
            }
        }
        else
            Arrays.fill(colors, (byte)0xff);
    }
    
    public void updateGlyphData()
    {
        updateCoords();
        updateColors();
        glyphLines.setCoordinates(0, outCoords.getData());
        glyphLines.setColors(0, colors);
    }
    
    public void updateGlyph()
    {
        dims = inField.getLDims();
        axis = params.getAxis();
        fSlice = params.getPosition()[axis];
       
//        if (nOutNodes != lastNOutNodes) {
//            if (glyphGroup != null) {
//                glyphGroup.detach();
//                glyphGroup.removeAllChildren();
//                glyphLines = new LineStripArray(nOutNodes,  GeometryArray.COORDINATES | GeometryArray.COLOR_3, new int[]{nOutNodes});
//                glyphLines.setCapability(GeometryArray.ALLOW_COORDINATE_READ);
//                glyphLines.setCapability(GeometryArray.ALLOW_COORDINATE_WRITE);
//                glyphLines.setCapability(GeometryArray.ALLOW_COLOR_READ);
//                glyphLines.setCapability(GeometryArray.ALLOW_COLOR_WRITE);
//                updateGlyphData();
//                lineShape.addGeometry(glyphLines);
//                glyphGroup.addChild(lineShape);
//                parent.addChild(glyphGroup);
//            }
//        }
//        else 
//            updateGlyphData();
//        lastNOutNodes = nOutNodes;
    }
    
    public void hide()
    {
        if (glyphGroup != null) 
                glyphGroup.detach();
    }
    
    public void show()
    {
        if (glyphGroup.getParent() == null)
            parent.addChild(glyphGroup);
    }
    

}
