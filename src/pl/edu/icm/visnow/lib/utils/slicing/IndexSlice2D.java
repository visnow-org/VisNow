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

import javax.swing.JPanel;
import javax.swing.event.ChangeListener;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.utils.SliceUtils;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.ComponentColorMap;
import pl.edu.icm.visnow.lib.utils.field.RegularFieldToIrregularField;
import pl.edu.icm.visnow.lib.utils.lineProbe.ProbeInterface;

/**
 *
 * @author know
 */


public class IndexSlice2D implements ProbeInterface{
    
    protected RegularField inField = null;
    protected IndexSliceParams params;
    protected int[] lastDims = null;
    protected long[] dims = null;
    protected long nOutNodes = 1;
    protected int axis;
    protected float fSlice;
    protected ComponentColorMap componentColorMap;
    protected OpenBranchGroup parent = new OpenBranchGroup();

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

    @Override
    public void setInField(Field inField)
    {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public OpenBranchGroup getGlyphGeometry()
    {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public JPanel getGlyphGUI()
    {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public IrregularField getSliceField()
    {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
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
        return outField;
    }
    
    public IrregularField irregularSlice() 
    {
         return RegularFieldToIrregularField.createIrregular(slice());
    }
    
    public OpenBranchGroup getGlyph()
    {
        return parent;
    }
    
    public void updateGlyphData()
    {
//        updateCoords();
//        updateColors();
//        glyphLines.setCoordinates(0, outCoords.getData());
//        glyphLines.setColors(0, colors);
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
//        if (glyphGroup != null) 
//                glyphGroup.detach();
    }
    
    public void show()
    {
//        if (glyphGroup.getParent() == null)
//            parent.addChild(glyphGroup);
    }
    
    @Override
    public void addChangeListener(ChangeListener listener)
    {
    }

    @Override
    public void clearChangeListeners()
    {
    }

    @Override
    public void removeChangeListener(ChangeListener listener)
    {
    }
}
