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

import pl.edu.icm.visnow.lib.utils.probeInterfaces.SliceInterface;
import javax.media.j3d.IndexedQuadArray;
import javax.swing.JPanel;
import javax.swing.event.ChangeEvent;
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
import pl.edu.icm.visnow.geometries.objects.RegularField2DGeometry;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.PresentationParams;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceGUI;
import pl.edu.icm.visnow.lib.utils.field.RegularFieldToIrregularField;

/**
 *
 * @author know
 */


public class IndexSlice2D implements SliceInterface{
    
    protected RegularField inField = null;
    protected IndexSliceParams params = new IndexSliceParams();
    protected IndexSliceGUI gui = new IndexSliceGUI();
    protected float[] sliceCrds;
    protected long[] lDims = null;
    protected int[] dims = new int[3];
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
    protected int lastAxis = -1;
    protected float fSlice;
    protected IrregularField slice = null;
    protected RegularField regularSlice = null;
    protected float[][] sliceAffine = new float[4][3];
            
    protected OpenBranchGroup parent = new OpenBranchGroup();

    protected PresentationParams presentationParams;
    protected OpenBranchGroup  glyphGroup = new OpenBranchGroup();
    protected IndexedQuadArray probeQuads;
    protected OpenBranchGroup probeParentGroup = new OpenBranchGroup();
    protected RegularField2DGeometry sliceGeometry = new RegularField2DGeometry("slice");
    
    
    public IndexSlice2D()
    {
        params.setOneAxis(true);
        gui.setParams(params);
        params.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                updateGlyph();
            }
        });
        glyphGroup.setName("probeGroup");
        parent.setName("probeParentGroup");
    }
    
    public IndexSlice2D(PresentationParams presentationParams)
    {
        this();
        this.presentationParams = presentationParams;
        sliceGeometry.setFieldDisplayParams(presentationParams);
    }

    @Override
    public void setInField(Field field)
    {
        if (!(field instanceof RegularField))
            return;
        RegularField in = (RegularField)field;
        if (in.getDimNum() != 3)
            return;
        inField = in;
        lDims = inField.getLDims();
        for (int i = 0; i < lDims.length; i++)
            dims[i] = (int)lDims[i];
        gui.update(dims);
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
        slice();
        updateGlyph();
    }
    
    private void updateAxis()
    {
        if (axis == lastAxis)
            return;
        nOutNodes = 1;
        for (int i = 0, j = 0; i < lDims.length; i++)
            if (i != axis) {
                outDims[j] = (int)lDims[i];
                nOutNodes *= outDims[j];
                j += 1;
            }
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
        regularSlice = new RegularField(outDims);
        regularSlice.setAffine(sliceAffine);
    }

    @Override
    public OpenBranchGroup getGlyphGeometry()
    {
        return parent;
    }

    @Override
    public JPanel getGlyphGUI()
    {
        return gui;
    }

    @Override
    public IrregularField getSliceField()
    {
        return slice;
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
    
    public void slice() 
    {
        axis = params.getAxis();
        sliceCrds = params.getPosition();
        updateAxis();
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
        if (axis != lastAxis) {
            int idata = 0;
            int iOutdata =  0; 
            for (int i =  0; i < nData; i++) {
                DataArray data = inField.getComponent(i);
                if (data == null || !data.isNumeric())
                    continue;
                TimeData timeData = data.getTimeData();
                int nTimeSteps = timeData.getNSteps();
                for (int j = 0; j < nTimeSteps; j++, idata++) 
                    outDataArrs[iOutdata].getTimeData().setValue(outData[idata], data.getTime(j));
                outDataArrs[iOutdata].setPreferredRanges(data.getPreferredMinValue(), data.getPreferredMaxValue(), 
                                                         data.getPreferredPhysMinValue(), data.getPreferredPhysMaxValue());
                regularSlice.addComponent(outDataArrs[iOutdata]);
                iOutdata += 1;
            }
            if (inField.hasCoords()) {
                TimeData outTimeCoords = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
                for (int i = 0; i < inField.getCoords().getNSteps(); i++, iOutdata++) 
                    outTimeCoords.setValue(outData[iOutdata], inField.getCoords().getTime(i));
                regularSlice.setCoords(outTimeCoords);
            }
        }
        if (!inField.hasCoords()) {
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
            regularSlice.setAffine(sliceAffine);
            regularSlice.setCoords(regularSlice.getCoordsFromAffine(), 0);
        }
        slice = RegularFieldToIrregularField.createIrregular(regularSlice);
    }
    
    
    public OpenBranchGroup getGlyph()
    {
        return parent;
    }
    
    public void updateGlyphData()
    {
        sliceGeometry.updateCoords();
        sliceGeometry.updateColors();
//        updateCoords();
//        updateColors();
//        probeQuads.setCoordinates(0, outCoords.getData());
//        probeQuads.setColors(0, colors);
    }
    
    public void updateGlyph()
    {
        if (inField == null || axis == -1)
            return;
        if (axis != lastAxis) {
            if (glyphGroup != null) {
                glyphGroup.detach();
                glyphGroup.removeAllChildren();
                sliceGeometry.setField(regularSlice);
                updateGlyphData();
                glyphGroup.addChild(sliceGeometry.getGeometry());
                parent.addChild(glyphGroup);
            }
        }
        else 
            updateGlyphData();
        axis = lastAxis;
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
