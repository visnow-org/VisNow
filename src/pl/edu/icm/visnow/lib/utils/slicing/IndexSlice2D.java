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
import static javax.media.j3d.GeometryArray.*;
import javax.media.j3d.IndexedLineStripArray;
import javax.media.j3d.IndexedQuadArray;
import javax.media.j3d.LineAttributes;
import static javax.media.j3d.LineAttributes.PATTERN_SOLID;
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
import pl.edu.icm.visnow.geometries.objects.generics.OpenAppearance;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.geometries.parameters.ComponentColorMap;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import pl.edu.icm.visnow.lib.basic.filters.CropDown.CropDownCore;
import static pl.edu.icm.visnow.lib.basic.filters.CropDown.CropDownCore.OUT_RFIELD_MAIN;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceGUI;
import pl.edu.icm.visnow.lib.utils.field.RegularFieldToIrregularField;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.*;
import pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.Probe;

/**
 *
 * @author know
 */


public class IndexSlice2D extends Probe{
    
    protected RegularField inField = null;
    protected IndexSliceParams params = new IndexSliceParams();
    protected int[][] extentsSet = params.getExtents();
    protected float[] position = params.getPosition();
    protected IndexSliceGUI gui = new IndexSliceGUI();
    protected float[] sliceCrds;
    protected long[] lDims;
    protected int[] dims;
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
    protected IrregularField sliceArea = null;
    protected RegularField regularSlice = null;
    protected RegularField regularSliceArea = null;
    protected float[][] sliceAffine = new float[4][3];
    protected float[] sliceCoords;
    protected float[] planeCenter = new float[3]; 
    protected float[] planeX = new float[3]; 
    protected float[] planeY = new float[3];
            
    protected OpenBranchGroup parent = new OpenBranchGroup();

    protected ComponentColorMap cMap;
    protected OpenBranchGroup  glyphGroup = new OpenBranchGroup();
    protected OpenShape3D sliceLinesShape = new OpenShape3D();
    protected OpenShape3D sliceQuadsShape = new OpenShape3D();
    protected IndexedLineStripArray sliceLines;
    protected IndexedQuadArray sliceQuads;
    protected OpenBranchGroup glyphParentGroup = new OpenBranchGroup();
    
    protected boolean working;
    
    protected int axisSet = -1;
    protected int[][] extents = new int[3][2];
    private boolean extentsChanged = false;
    protected int[] low = new int[2], up = new int[2];
    protected float[] indexCoords;
    
    protected float curretTime = 0;
    
    protected RenderEventListener mapEventListener = new RenderEventListener()
    {
        @Override
        public void renderExtentChanged(RenderEvent e)
        {
            updateSliceGlyphData();
        }
    };
    
    public IndexSlice2D()
    {
        params.setOneAxis(true);
        params.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                axisSet = params.getAxis();
                if (params.isGlyphVisible())
                    show();
                else
                    hide();
                if (working) 
                    return;
                while (axis != axisSet || fSlice != position[axis] || extentsUpdated()) {
                    axis = axisSet;
                    fSlice = position[axis];
                    for (int i = 0; i < 3; i++)
                        System.arraycopy(extentsSet[i], 0, extents[i], 0, 2);
                    working = true;
                    updateGlyph();
                    extentsChanged = false;
                    working = false;
                }
                if (!params.isAdjusting())
                    createSliceField();
                fireStateChanged(params.isAdjusting());
            }
        });
        gui.setParams(params);
        glyphGroup.setName("probeGroup");
        parent.setName("probeParentGroup");
    }
    
    private boolean extentsUpdated()
    {
        for (int i = 0; i < extents.length; i++)
            for (int j = 0; j < extents[i].length; j++)
                if (extents[i][j] != extentsSet[i][j])  {
                    extentsChanged = true;
                    return true;
                }
        return false;
    }
    
    private void computeSliceDims()
    {
        nOutNodes = 1;
        axis = params.getAxis();
        for (int i = 0, j = 0; i < dims.length; i++)
            if (i != axis) {
                low[j] = extents[i][0];
                up[j]  = extents[i][1];
                outDims[j] = dims[i];
                nOutNodes *= outDims[j];
                j += 1;
            }
    }
    
    private void updateSliceGlyphStructure()
    {
        glyphGroup.detach();
        glyphGroup.removeAllChildren();
        computeSliceDims();
        int[] lineIndices = new int[2 * nOutNodes];
        int[] lineStrips = new int[outDims[0] + outDims[1]];
        int k = 0, l = 0;
        for (int i = 0; i < outDims[1]; i++, k++) {
            lineStrips[k] = outDims[0];
            for (int j = 0; j < outDims[0]; j++, l++)
                lineIndices[l] = i * outDims[0] + j;
        }
        for (int i = 0; i < outDims[0]; i++, k++) {
            lineStrips[k] = outDims[1];
            for (int j = 0; j < outDims[1]; j++, l++)
                lineIndices[l] = j * outDims[0] + i;
        }
        sliceLines = new IndexedLineStripArray(nOutNodes,
                             COORDINATES | COLOR_3 | USE_COORD_INDEX_ONLY,
                             2 * nOutNodes,
                             lineStrips);
        sliceLines.setCoordinateIndices(0, lineIndices);
        sliceLines.setCapability(ALLOW_COLOR_WRITE);
        sliceLines.setCapability(ALLOW_COORDINATE_WRITE);
        l = 0;
        int nQuads = (up[0] - low[0] - 1) * (up[1] - low[1] - 1);
        int[] quadIndices = new int[4 * nQuads];
        for (int i = low[1]; i < up[1] - 1; i++) 
            for (int j = low[0]; j < up[0] - 1; j++, l += 4) {
                quadIndices[l]     = i *       outDims[0] + j;
                quadIndices[l + 1] = i *       outDims[0] + j + 1;
                quadIndices[l + 2] = (i + 1) * outDims[0] + j + 1;
                quadIndices[l + 3] = (i + 1) * outDims[0] + j;
            }
        sliceQuads = new IndexedQuadArray(nOutNodes,
                                          COORDINATES | NORMALS |COLOR_3 | USE_COORD_INDEX_ONLY,
                                          4 * nQuads);
        sliceQuads.setCoordinateIndices(0, quadIndices);
        sliceQuads.setCapability(ALLOW_COLOR_WRITE);
        sliceQuads.setCapability(ALLOW_COORDINATE_WRITE);
        sliceQuads.setCapability(ALLOW_NORMAL_WRITE);
        OpenAppearance app = new OpenAppearance();
        app.setLineAttributes(new LineAttributes(.2f, PATTERN_SOLID, true));
        sliceLinesShape = new OpenShape3D();
        sliceLinesShape.setAppearance(app);
        sliceLinesShape.addGeometry(sliceLines);
        sliceQuadsShape = new OpenShape3D();
        sliceQuadsShape.setAppearance(new OpenAppearance());
        sliceQuadsShape.addGeometry(sliceQuads);
        
        glyphGroup.addChild(sliceLinesShape);
        glyphGroup.addChild(sliceQuadsShape);
        updateSliceGlyphData();
        parent.addChild(glyphGroup);
    }
    
    public void setCurrentTime(float time)
    {
        curretTime = time;
        updateSliceGlyphData();
    }
    
    private void updateSliceGlyphData()
    {
        int iSlice = (int) fSlice;
        FloatLargeArray inCrds = inField.getCurrentCoords();
        if (inField.hasCoords()) {
            sliceCoords = SliceUtils.get2DFloatSlice(inCrds, lDims, axis, iSlice, 3).getData();
            if (iSlice != fSlice) {
                float t = fSlice - iSlice;
                float[] d1 = SliceUtils.get2DFloatSlice(inCrds, lDims, axis, iSlice + 1, 3).getData();
                for (int i = 0; i < sliceCoords.length; i++)
                    sliceCoords[i] = t * d1[i] + (1 - t) * sliceCoords[i];
            }
        }
        else {
            sliceCoords = new float[3 * nOutNodes];
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 3; j++) {
                    sliceAffine[i][j] = 0;
                }
            }
            for (int i = 0, l = 0; i < 3; i++) 
                if (i != axis) {
                    System.arraycopy(affine[i], 0, sliceAffine[l], 0, 3);
                    l += 1;
                }
            for (int j = 0; j < 3; j++)
                sliceAffine[3][j] = affine[3][j] + fSlice * affine[axis][j];
            for (int i = 0, l = 0; i < outDims[1]; i++)
                for (int j = 0; j < outDims[0]; j++)
                    for (int k = 0; k < 3; k++, l++)
                        sliceCoords[l] = sliceAffine[3][k] + j * sliceAffine[0][k] + i * sliceAffine[1][k];
        }
        
        sliceLines.setCoordinates(0, sliceCoords);
        float[] normals = new float[3 * nOutNodes];
        for (int i = 0, l = 0; i < outDims[1]; i++) 
            for (int j = 0; j < outDims[0]; j++) {
                int i0 = Math.max(0, i - 1);
                int i1 = Math.min(outDims[1] - 1, i + 1);
                int j0 = Math.max(0, j - 1);
                int j1 = Math.min(outDims[0] - 1, j + 1);
                float[] u = new float[3];
                float[] v = new float[3];
                for (int k = 0; k < 3; k++) {
                    u[k] = sliceCoords[3 * (i * outDims[0] + j1) + k] - sliceCoords[3 * (i * outDims[0] + j0) + k];
                    v[k] = sliceCoords[3 * (i1 * outDims[0] + j) + k] - sliceCoords[3 * (i0 * outDims[0] + j) + k];
                }
                float[] w = new float[] {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2],  u[0] * v[1] - u[1] * v[0]};
                float vNorm = (float)(Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]));
                
                for (int k = 0; k < 3; k++, l++) 
                    normals[l] = w[k] / vNorm;
            }
        sliceQuads.setCoordinates(0, sliceCoords);
        sliceQuads.setNormals(0, normals);
        
        DataArray data = inField.getComponent(cMap.getDataComponentName());
        if (data == null || !data.isNumeric())
            return;
        LargeArray inDataArr = data.getRawArray(curretTime);
            int veclen = data.getVectorLength();
        float[] outColorData = SliceUtils.get2DFloatSlice(inDataArr, lDims, axis, iSlice, veclen).getData();
        if (iSlice != fSlice) {
            float t = fSlice - iSlice;
            float[]  d1 = SliceUtils.get2DFloatSlice(inDataArr, lDims, axis, iSlice + 1, veclen).getData();
            for (int i = 0; i < outColorData.length; i++)
                outColorData[i] = t * d1[i] + (1 - t) * outColorData[i];
        }
        float[] v = new float[veclen];
        byte[] colors = new byte[3  * outDims[1] * outDims[0]];
        for (int i = 0; i < outDims[1] * outDims[0]; i++) {
            System.arraycopy(outColorData, i * veclen, v, 0, veclen);
            byte[] c = ColorMapper.mapByteColor(v, cMap);
            System.arraycopy(c, 0, colors, 3 * i, 3);
        }
        sliceLines.setColors(0, colors);
        sliceQuads.setColors(0, colors);
        createOutputGeometryData();
    }
    
    @Override
    public void setDataMappingParams(DataMappingParams dataMappingParams)
    {
        cMap = dataMappingParams.getColorMap0();
        dataMappingParams.addRenderEventListener(mapEventListener);
    }
    
    @Override
    public void setInData(Field field, DataMappingParams dataMappingParams)
    {
        if (!(field instanceof RegularField))
            return;
        setDataMappingParams(dataMappingParams);
        RegularField in = (RegularField)field;
        if (in.getDimNum() != 3)
            return;
        inField = in;
        lDims = inField.getLDims();
        dims = inField.getDims();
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
        params.setActive(false);
        params.setAxis(2);
        for (int i = 0; i < 3; i++) {
            extentsSet[i][0] = extents[i][0] = 0;
            extentsSet[i][1] = extents[i][1] = dims[i];
            position[i] = .5f * dims[i];
        }
        gui.update(dims);
        params.setActive(true);
        computeSliceDims();
        createSliceField();
        updateGlyph();
    }
    
    private void createSliceField()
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
        CropDownCore crop = new CropDownCore();
        crop.setInField("inField", regularSlice);
        crop.recalculate(low, up, new int[] {1,1});
        regularSliceArea = (RegularField)crop.getOutField(OUT_RFIELD_MAIN);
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
    
    private void createOutputGeometryData()
    {
        if (inField.hasCoords()) {
            Arrays.fill(planeCenter, 0);
            Arrays.fill(planeX, 0);
            Arrays.fill(planeY, 0);
            for (int i = 0; i < nOutNodes; i++) 
                for (int j = 0; j < 3; j++) 
                    planeCenter[j] += sliceCoords[3 * i + j];
            for (int j = 0; j < 3; j++) {
                planeCenter[j] /= nOutNodes;
                planeX[j] = sliceCoords[3 * (outDims[0] - 1) + j]              - sliceCoords[j];
                planeY[j] = sliceCoords[3 * (outDims[1] - 1) * outDims[0] + j] - sliceCoords[j];
            }
        }
        else {
            for (int j = 0; j < 3; j++) {
                planeCenter[j] = sliceAffine[3][j] + .5f * (outDims[0] - 1) * sliceAffine[0][j] + 
                                                     .5f * (outDims[1] - 1) * sliceAffine[1][j];
                planeX[j] = sliceAffine[0][j];
                planeY[j] = sliceAffine[1][j];
            }
            regularSliceArea.setAffine(sliceAffine);
            regularSliceArea.setCoords(regularSliceArea.getCoordsFromAffine(), 0);
        }
        float xNorm = 0, yNorm = 0, sp = 0;
        for (int j = 0; j < 3; j++) {
            xNorm += planeX[j] * planeX[j];
            sp    += planeX[j] * planeY[j];
        }
        xNorm = (float)Math.sqrt(xNorm);
        sp /= xNorm;
        for (int j = 0; j < 3; j++) {
            planeX[j] /= xNorm;
            planeY[j] -= sp * planeX[j];
            yNorm += planeY[j] * planeY[j];
        }
        yNorm = (float)Math.sqrt(yNorm);
        for (int j = 0; j < 3; j++)
            planeY[j] /= yNorm;
    }
    
    public void updateGlyph()
    {
        if (inField == null)
            return;
        if (axis != lastAxis || extentsChanged) 
            updateSliceGlyphStructure();
        else 
            updateSliceGlyphData();
        lastAxis = axis;
    }
    
    public OpenBranchGroup getGlyph()
    {
        return parent;
    }
    
    @Override
    public void hide()
    {
        if (glyphGroup != null) 
            glyphGroup.detach();
    }
    
    @Override
    public void show()
    {
        if (glyphGroup.getParent() == null)
            parent.addChild(glyphGroup);
    }

    @Override
    public float[] getPlaneCenter()
    {
        return planeCenter;
    }

    @Override
    public float[] getPlaneX()
    {
        return planeX;
    }

    @Override
    public float[] getPlaneY()
    {
        return planeY;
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
        createSliceField();
        slice = RegularFieldToIrregularField.createIrregular(regularSlice);
        return slice;
    }
    
    @Override
    public IrregularField getSliceAreaField()
    {
        createSliceField();
        sliceArea = RegularFieldToIrregularField.createIrregular(regularSliceArea);
        return sliceArea;
    }
    
    @Override
    public RegularField getRegularSliceAreaField()
    {
        createSliceField();
        return regularSliceArea;
    }
    
    @Override
    public RegularField getRegularSliceField()
    {
        createSliceField();
        return regularSlice;
    }
}
