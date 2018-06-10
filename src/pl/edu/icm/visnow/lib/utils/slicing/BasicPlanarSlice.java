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
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import static org.apache.commons.math3.util.FastMath.sqrt;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import static org.apache.commons.math3.util.FastMath.abs;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.PLANE;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphGUI;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams;
import pl.edu.icm.visnow.geometries.objects.IrregularFieldGeometry;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.parameters.PresentationParams;
import pl.edu.icm.visnow.geometries.parameters.RenderingParams;
import pl.edu.icm.visnow.lib.utils.field.subsetting.FieldSubset;
import static pl.edu.icm.visnow.lib.utils.field.subsetting.GeometricSubsetParams.Depth.FULL;
import static pl.edu.icm.visnow.lib.utils.field.subsetting.GeometricSubsetParams.Position.IN;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.*;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.Probe;
import static pl.edu.icm.visnow.lib.utils.slicing.SliceOperation.BELOW;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class BasicPlanarSlice  extends Probe {
    
    protected boolean fastMode = false;
    protected Field inField = null;
    protected RegularField regularInField = null;
    protected IrregularField irregularInField = null;
    protected int[] dims;
    protected int nCells;
    protected float[] cellRadii;
    protected float[] cellCenters;
    protected boolean regularInFieldHasCoords = true;
    protected IrregularField sliceAreaField = null;
    protected float time = 0;
    
    protected int lastAxis = 2;
    protected FloatLargeArray coords;
    
    protected InteractiveGlyph       glyph       = new InteractiveGlyph(PLANE, false);
    protected InteractiveGlyphParams glyphParams = glyph.getParams();
    protected InteractiveGlyphGUI    glyphGUI    = glyph.getComputeUI();
    protected float[]                center      = glyphParams.getCenter(); 
    protected float[]                coeffs      = glyphParams.getW();
    
    protected float[] centerShiftBounds = new float[] {-1, 1};
    
    protected PresentationParams presentationParams = new PresentationParams();
    protected IrregularFieldGeometry sliceGeometry;
    
    protected OpenBranchGroup probeGroup = new OpenBranchGroup();
    protected OpenBranchGroup probeParentGroup = new OpenBranchGroup();
    
    protected boolean createFullGeometry = false;
    protected RenderingParams renderingParams;
    protected IrregularField sliceField;
    
    public BasicPlanarSlice(PresentationParams presentationParams)
    {
        glyph.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                updateSlice();
                show();
            }
        });
        sliceGeometry = new IrregularFieldGeometry(presentationParams);
        createFullGeometry = true;
        probeGroup.setName("probeGroup");
        probeParentGroup.setName("probeParentGroup");
        glyph.setName("probeGlyph");
        glyph.addGeometry(probeParentGroup);
    }
    
    public BasicPlanarSlice(PresentationParams presentationParams, boolean fastMode)
    {
        this(presentationParams);
        this.fastMode = fastMode;
    }

    protected final void updateSlice()
    {
        if (inField instanceof IrregularField) sliceIrregularField();
        else if (inField.hasCoords()) sliceRegularField();
        else sliceAffineField();
        fireStateChanged(glyph.isAdjusting());
    }

    @Override
    public OpenBranchGroup getGlyphGeometry()
    {
        return glyph;
    }

    @Override
    public void hide()
    {
        glyph.hide();
    }

    @Override
    public void show()
    {
         updateCurrentProbeGeometry();
         glyph.show();
    }
    
    private class ComputeGeometryData implements Runnable {

        int nThreads = 1;
        int iThread = 0;
        FloatLargeArray coords;

        public ComputeGeometryData(int nThreads, int iThread, FloatLargeArray coords) {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.coords = coords;
        }

        @Override
        public void run() {
            float[] d = new float[7];
            int off0 = 3 * dims[0];
            int off1 = 3 * dims[1] * dims[0];
            for (int i = (iThread  * (dims[2] - 1)) / nThreads, p = i * (dims[1] - 1) * (dims[0] - 1); 
                     i < ((iThread + 1) * (dims[2] - 1)) / nThreads; 
                     i++) 
                for (int j = 0; j < dims[1] - 1; j++) 
                    for (int k = 0; k < dims[0] - 1; k++, p++) {
                        int l = 3 * ((i * dims[1] + j) * dims[0] + k);
                        Arrays.fill(d, 0);
                        try {
                            for (int m = 0; m < 3; m++) {
                            float v = coords.getFloat(l +                   m);
                            d[0]  += (coords.getFloat(l +               3 + m) - v) * 
                                     (coords.getFloat(l +               3 + m) - v);
                            d[1]  += (coords.getFloat(l +        off0 +     m) - v) * 
                                     (coords.getFloat(l +        off0 +     m) - v);
                            d[2]  += (coords.getFloat(l +        off0 + 3 + m) - v) * 
                                     (coords.getFloat(l +        off0 + 3 + m) - v);
                            d[3]  += (coords.getFloat(l + off1 +            m) - v) * 
                                     (coords.getFloat(l + off1 +            m) - v);
                            d[4]  += (coords.getFloat(l + off1 +        3 + m) - v) * 
                                     (coords.getFloat(l + off1 +        3 + m) - v);
                            d[5]  += (coords.getFloat(l + off1 + off0 +     m) - v) * 
                                     (coords.getFloat(l + off1 + off0 +     m) - v);
                            d[6]  += (coords.getFloat(l + off1 + off0 + 3 + m) - v) * 
                                     (coords.getFloat(l + off1 + off0 + 3 + m) - v);
                            } 
                            float r = 0;
                            for (int m = 0; m < d.length; m++) 
                                if (r < d[m])
                                    r = d[m];
                            cellRadii[p] = (float) sqrt(r);
                        } catch (Exception e) {
                        }
                    }
        }
    }
    
/**
 * computes array of diameters of cells
 * Slicer uses these diameters to test if a cell can be nontrivially sliced
 */    
    public void computeCellGeometryData() {
        dims = regularInField.getDims();
        if (!regularInFieldHasCoords)
            return;
        coords = regularInField.getCoords(0);
        nCells = 1;
        for (int i = 0; i < dims.length; i++) 
            nCells *= dims[i] - 1;
        cellRadii = new float[nCells];
        int nThreads = pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new ComputeGeometryData(nThreads, iThread, coords));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
    }
    
    protected IrregularField clip(IrregularField sliceField) 
    {
        LogicLargeArray mask = new LogicLargeArray(sliceField.getNNodes());
        float[] crds = sliceField.getCurrentCoords().getData();
        float[] planeU = glyphParams.getU();
        float[] planeV = glyphParams.getV();
        for (int i = 0; i < sliceField.getNNodes(); i++) {
            float u = 0, v = 0;
            for (int j = 0; j < 3; j++) {
                u += planeU[j] * (crds[3 * i + j] - center[j]);
                v += planeV[j] * (crds[3 * i + j] - center[j]);
            }
            mask.setBoolean(i, Math.abs(u) <= glyphParams.getuScale() &&
                               Math.abs(v) <= glyphParams.getvScale());
        }
        sliceAreaField = (IrregularField)FieldSubset.createSubset(sliceField, mask, IN, FULL);
        if (sliceAreaField != null) {
            sliceAreaField.setCurrentTime(time);
            for (CellSet cs : sliceAreaField.getCellSets())
                cs.generateDisplayData(sliceAreaField.getCurrentCoords());
        }
        return sliceAreaField;
    }
    
     
    protected IrregularField rhalfPlanerClip(IrregularField irregularInField, boolean splitU, boolean fromAbove) 
    {
        IrregularFieldSplitter splitter =  new IrregularFieldSplitter(irregularInField, BELOW);
        float[] crds = irregularInField.getCoords(0).getData();

        for (int nSet = 0; nSet < irregularInField.getNCellSets(); nSet++) {
            CellSet trCS = irregularInField.getCellSet(nSet);
            splitter.initCellSetSplit(trCS);
            for (int iCellArray = 0; iCellArray < trCS.getCellArrays().length; iCellArray++) {
                if (trCS.getCellArray(CellType.getType(iCellArray)) == null)
                    continue;

            CellArray ca = trCS.getCellArray(CellType.getType(iCellArray));
            boolean isTriangulated = ca.isSimplicesArray();

            splitter.initCellArraySplit(ca);
            int nCellNodes = ca.getNCellNodes();
            float[] vals = new float[nCellNodes];
            int[] nodes = ca.getNodes();
            int[] cellNodes = new int[ca.getNCellNodes()];
            int m;
            float[] center = glyphParams.getCenter();
            float[] planeU = glyphParams.getU();
            float[] planeV = glyphParams.getV();
            for (int iCell = 0; iCell < ca.getNCells(); iCell++) {
                for (int l = 0; l < nCellNodes; l++) {
                    cellNodes[l] = m = nodes[nCellNodes * iCell + l];
                    float v = 0;
                    if (splitU) {
                        for (int i = 0; i < 3; i++) 
                            v += (crds[3 * m + i] - center[i]) * planeU[i];
                        if (fromAbove)
                            vals[l] = v - glyphParams.getuScale();
                        else
                            vals[l] = -v - glyphParams.getuScale();
                    }
                    else {
                        for (int i = 0; i < 3; i++) 
                            v += (crds[3 * m + i] - center[i]) * planeV[i];
                        if (fromAbove)
                            vals[l] = v - glyphParams.getvScale();
                        else
                            vals[l] = -v - glyphParams.getvScale();
                    }
                }
            }
            if (isTriangulated)
                splitter.processSimplex(cellNodes, vals, 0);
            else
                splitter.processCell(cellNodes, vals, 0);
            }
        }
        IrregularField out = splitter.createOutField(crds, fastMode);
        return null;
    }
   
        
    public void sliceIrregularField()
    {
        sliceIrregularField(SliceOperation.SLICE);
    }
 
    public void sliceIrregularField(SliceOperation type)
    {
        
        float rhs = coeffs[0] * center[0] + coeffs[1] * center[1] + coeffs[2] * center[2];
        for (CellSet cs : irregularInField.getCellSets())
            for (CellArray ca : cs.getCellArrays())
                if (ca != null && ca.getCellRadii() == null) 
                    cs.addGeometryData(irregularInField.getCurrentCoords());
        IrregularFieldSplitter splitter = new IrregularFieldSplitter(irregularInField, type);
        float[] crds = irregularInField.getCoords(0).getData();

        for (int nSet = 0; nSet < irregularInField.getNCellSets(); nSet++) {
            CellSet trCS = irregularInField.getCellSet(nSet);
            splitter.initCellSetSplit(trCS);
            for (int iCellArray = 0; iCellArray < trCS.getCellArrays().length; iCellArray++) {
                if (trCS.getCellArray(CellType.getType(iCellArray)) == null)
                    continue;

                CellArray ca = trCS.getCellArray(CellType.getType(iCellArray));
                boolean isTriangulated = ca.isSimplicesArray();

                splitter.initCellArraySplit(ca);
                int nCellNodes = ca.getNCellNodes();
                float[] vals = new float[nCellNodes];
                int[] indices = ca.getDataIndices();
                cellCenters = ca.getCellCenters();
                cellRadii = ca.getCellRadii();
                if (cellCenters.length != 3 * ca.getNCellNodes() || cellRadii.length != nCellNodes) {
                    ca.computeCellGeometryData(irregularInField.getCoords(0));
                    cellCenters = ca.getCellCenters();
                    cellRadii = ca.getCellRadii();
                }
                int[] nodes = ca.getNodes();
                int[] cellNodes = new int[ca.getNCellNodes()];
                int m;
                for (int iCell = 0; iCell < ca.getNCells(); iCell++) {
                    int index = -1;
                    if (indices != null)
                        index = indices[iCell];

                    float t = coeffs[0] * cellCenters[3 * iCell] +
                              coeffs[1] * cellCenters[3 * iCell + 1] +
                              coeffs[2] * cellCenters[3 * iCell + 2] - rhs;
                    if (abs(t) <= cellRadii[iCell]) {
                        for (int l = 0; l < nCellNodes; l++) {
                            cellNodes[l] = m = nodes[nCellNodes * iCell + l];
                            vals[l] = (coeffs[0] * crds[3 * m] +
                                       coeffs[1] * crds[3 * m + 1] +
                                       coeffs[2] * crds[3 * m + 2] - rhs);
                        }
                        if (isTriangulated)
                            splitter.processSimplex(cellNodes, vals, index);
                        else
                            splitter.processCell(cellNodes, vals, index);
                    } else if (type == SliceOperation.BELOW && t < -cellRadii[iCell] ||
                        type == SliceOperation.ABOVE && t > cellRadii[iCell])
                        if (isTriangulated)
                            splitter.addSimplex(iCell);
                        else
                            splitter.addCellTriangulation(iCell);
                }
            }
        }
        IrregularField tmpField = splitter.createOutField(coeffs, fastMode);
        if (tmpField == null || tmpField.getNNodes() == 0)
            return;
        sliceField = FieldSubset.cleanField(tmpField);
        sliceAreaField =  clip(sliceField);
    }

    public IrregularField sliceRegularField()
    {
        return sliceRegularField(SliceOperation.SLICE);
    }
    
    public IrregularField sliceRegularField(SliceOperation type)
    {
        int[] offsets = new int[] {
                                      0,                               1, 
                                dims[0] + 1,                     dims[0],
            dims[0] * dims[1],           dims[0] * dims[1]           + 1, 
            dims[0] * dims[1] + dims[0] + 1, dims[0] * dims[1] + dims[0], 
        };
        RegularFieldSplitter splitter = new RegularFieldSplitter(regularInField, type);
        float[] vals = new float[8];
        int[] splicedCell = new int[8];
        float[] crds = regularInField.getCoords(0).getData();
        for (int i2 = 0, iCell = 0; i2 < dims[2] - 1; i2++) {
            for (int i1 = 0; i1 < dims[1] - 1; i1++) {
                for (int i0 = 0, l = (dims[1] * i2 + i1) * dims[0]; i0 < dims[0] - 1; i0++, iCell++, l++) {
                    float vl = coeffs[0] * (crds[3 * l    ] - center[0]) +
                               coeffs[1] * (crds[3 * l + 1] - center[1]) +
                               coeffs[2] * (crds[3 * l + 2] - center[2]);
                    if (Math.abs(vl) > cellRadii[iCell]) 
                        continue;
                    for (int i = 0; i < offsets.length; i++) {
                        int q = l + offsets[i];
                        vals[i] = coeffs[0] * (crds[3 * q    ] - center[0]) +
                                  coeffs[1] * (crds[3 * q + 1] - center[1]) +
                                  coeffs[2] * (crds[3 * q + 2] - center[2]);
                        splicedCell[i] = q;
                    }
                    splitter.processCell(splicedCell, vals, (i0 + i1 + i2) % 2 == 0);
                }
            }
        }
        
        IrregularField tmpField = splitter.createOutField(coeffs, fastMode);
        if (tmpField == null || tmpField.getNNodes() == 0)
            return null;
        sliceField = FieldSubset.cleanField(tmpField);
        if (sliceField == null || sliceField.getNNodes() == 0)
            return null;
        sliceField.setCurrentTime(time);
        FieldPosition[] nodePositions = splitter.getNewNodesArray();
        sliceField.addComponent(
                DataArray.create(FieldPosition.interpolateToIndices(nodePositions, dims), 
                                 dims.length, INDEX_COORDS));
        sliceAreaField =  clip(sliceField);
        return sliceAreaField;
    }
    
    public IrregularField sliceAffineField()
    {
        return sliceAffineField(SliceOperation.SLICE);
    }
   
    public IrregularField sliceAffineField(SliceOperation type)
    {
        int[] offsets = new int[] {
                                      0,                               1, 
                                dims[0] + 1,                     dims[0],
            dims[0] * dims[1],           dims[0] * dims[1]           + 1, 
            dims[0] * dims[1] + dims[0] + 1, dims[0] * dims[1] + dims[0], 
        };
        float[][] offCoeffs = {{0, 0, 0}, {1, 0, 0}, {1, 1, 0}, {0, 1, 0},
                               {0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}};
        RegularFieldSplitter splitter = new RegularFieldSplitter(regularInField, type);
        float[][] affine = regularInField.getAffine();
        float origRHS = 0;
        float[] deltas = new float[] {0, 0, 0};
        for (int i = 0; i < 3; i++) {
            origRHS += coeffs[i] * (affine[3][i] - center[i]);
            for (int j = 0; j < deltas.length; j++) 
                deltas[j] += coeffs[i] * affine[j][i];
        }
        float cellRadius = Math.abs(deltas[0]) + Math.abs(deltas[1]) + Math.abs(deltas[2]) / 2;
        float[] vals = new float[8];
        int[] splicedCell = new int[8];
        for (int i2 = 0; i2 < dims[2] - 1; i2++) 
            for (int i1 = 0; i1 < dims[1] - 1; i1++) 
                for (int i0 = 0, l = (dims[1] * i2 + i1) * dims[0]; i0 < dims[0] - 1; i0++, l++) {
                    if (Math.abs(origRHS + (i2 + .5f) * deltas[2] + (i1 + .5f) * deltas[1] + (i0 + .5f) * deltas[0]) > cellRadius)
                        continue;   
                    for (int i = 0; i < offsets.length; i++) {
                        int q = l + offsets[i];
                        vals[i] = (i0 + offCoeffs[i][0]) * deltas[0] +
                                  (i1 + offCoeffs[i][1]) * deltas[1] +
                                  (i2 + offCoeffs[i][2]) * deltas[2] + origRHS;
                        splicedCell[i] = q;
                    }
                    splitter.processCell(splicedCell, vals, (i0 + i1 + i2) % 2 == 0); 
                }
        IrregularField tmpField = splitter.createOutField(coeffs, fastMode);
        if (tmpField == null || tmpField.getNNodes() == 0)
            return null;
        sliceField = FieldSubset.cleanField(tmpField);
        sliceField.setCurrentTime(time);
        sliceAreaField =  clip(sliceField);
        return sliceAreaField;
    }
    
    @Override
    public void setInData(Field inField, DataMappingParams dataMappingParams)
    {
        long t = System.currentTimeMillis();
        if (this.inField == inField)
            return;
        this.inField = inField;
        coords = null;
        if (inField instanceof RegularField) {
            regularInField = (RegularField)inField;
            dims = regularInField.getDims();
            regularInFieldHasCoords = regularInField.hasCoords();
            if (regularInFieldHasCoords) {
                computeCellGeometryData();
                System.out.println("computeCellGeometryData " + ((System.currentTimeMillis() - t) / 100f));
                t = System.currentTimeMillis();
                coords = inField.getCoords(0);
            }
            irregularInField = null;
        }
        else {
            irregularInField = (IrregularField)inField;
            coords = inField.getCoords(0);
            regularInField = null;
        }
        glyph.setField(inField);
        glyph.getParams().setAxis(2);
    }
    
    @Override
    public void setDataMappingParams(DataMappingParams dataMappingParams)
    {
        
    }
    
    public void centerGlyph()
    {
        if (sliceAreaField == null || sliceAreaField.getNNodes() == 0)
            return;
        float[] cnt = new float[3];
        Arrays.fill(cnt, 0);
        float[] crds = sliceAreaField.getCurrentCoords().getData();
        for (int i = 0; i < crds.length; i += 3) 
            for (int j = 0; j < 3; j++) 
                cnt[j] += crds[i + j];
        for (int i = 0; i < 3; i++)
            cnt[i] /= sliceAreaField.getNNodes();
        glyphParams.setCenter(cnt);
    }
    
    public void setTime(float time)
    {
        this.time = time;
        sliceAreaField.setCurrentTime(time);
        sliceGeometry.updateColors();
    }
    
    private void updateCurrentProbeGeometry()
    {
        if (sliceAreaField == null)
            return;
        sliceGeometry.setField(sliceAreaField);
        if (probeGroup != null) {
            probeGroup.detach();
            probeGroup.removeAllChildren();
            probeGroup.addChild(sliceGeometry.getGeometry());
            probeParentGroup.addChild(probeGroup);
        }
    }

    @Override
    public IrregularField getSliceField()
    {
        return sliceField;
    }

    @Override
    public IrregularField getSliceAreaField()
    {
        return sliceAreaField;
    }
    
    public float[] getCoeffs()
    {
        return glyphParams.getW();
    }

    @Override
    public float[] getPlaneCenter()
    {
        return glyphParams.getCenter();
    }
    
    @Override
    public float[] getPlaneX()
    {
        return glyphParams.getU();
    }

    @Override
    public float[] getPlaneY()
    {
        return glyphParams.getV();
    }
    
    @Override
    public float getRX()
    {
        return glyphParams.getuScale();
    }
    
    @Override
    public float getRY()
    {
        return glyphParams.getvScale();
    }
    
    public float[] getCenterShiftBounds()
    {
        return centerShiftBounds;
    }

    @Override
    public InteractiveGlyphGUI getGlyphGUI()
    {
        return glyphGUI;
    }

    public InteractiveGlyph getGlyph()
    {
        return glyph;
    }

    public OpenBranchGroup getProbeParentGroup()
    {
        return probeParentGroup;
    }
    
}
