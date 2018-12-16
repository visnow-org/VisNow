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


package pl.edu.icm.visnow.lib.utils.flowVisualizationUtils;

import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.ByteLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.ObjectLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.RegularFieldInterpolator;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams.*;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.parameters.PresentationParams;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.SubsetGUI.SubsetParams;
import static pl.edu.icm.visnow.lib.utils.flowVisualizationUtils.SeedPointParams.SeedPointsSelection.*;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.NODE_POSITIONS;
import pl.edu.icm.visnow.lib.utils.lineProbe.BasicLineProbe;
import pl.edu.icm.visnow.lib.utils.slicing.BasicPlanarSlice;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class SeedPoints 
{
    /**
     * Parameters indicating choice of seed field, seed subset (slice) and downsize
     */
    protected SeedPointParams params;
    protected SubsetParams subsetParams;
    /**
     * main input field (i.e. field containing streamline vector components) 
     */
    protected Field inField;
    /**
     * auxiliary input field containing streamline start points
     */
    protected Field auxField;
    /**
     * field selected by inField/auxField UI selector widget
     */
    protected Field currentRawSeedField;
    /**
     * currentRawSeedField interpreted as regular field
     */
    protected RegularField regularCurrentRawSeedField;
    /**
     * currentRawSeedField interpreted as irregular field
     */
    protected IrregularField irregularCurrentRawSeedField;
    /**
     * regular (index) probed seed field (e.g. 1D or 2D slice)
     */
    protected RegularField regularRawSeedField;
    /**
     * geometrically probed seed field (e.g. planar slice or line probe)
     */
    protected IrregularField irregularRawSeedField;
    /**
     * final subset of seed field after random or regular sampling
     */
    protected Field seedField;
    /**
     * necessary for interactive glyph presentation
     */
    protected PresentationParams presentationParams = null;
    protected DataMappingParams dataMappingParams;
    protected SeedPointsGUI gui;
    protected BasicPlanarSlice simplePlanarSlice;
    protected BasicLineProbe simpleLineProbe;
    protected Field rawSeedField;
    protected int[] seedDims;
    protected int nSeedNodes;
    protected long[] seedIndices;
    protected float[] currentSeedCoords;
    protected int[] currentSeedDims;
    protected float[] rawSeedCoords;
    protected FloatLargeArray seedCoords;
    protected float[] fieldSeedCoords;
    protected boolean probeActive = true;
    
    protected OpenBranchGroup seedPointsGroup = new OpenBranchGroup();
    
    public SeedPoints(SeedPointParams params, PresentationParams presentationParams)
    {
        this.params = params;
        this.presentationParams = presentationParams;
        dataMappingParams = presentationParams.getDataMappingParams();
        subsetParams = params.getSubsetParams();
        simplePlanarSlice = new BasicPlanarSlice(presentationParams, true);
        simplePlanarSlice.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            { 
                if (probeActive && simplePlanarSlice != null && 
                    simplePlanarSlice.getSliceAreaField() != null)
                    updateSlice(simplePlanarSlice.getSliceAreaField());
            }
        });
        simpleLineProbe = new BasicLineProbe();
        simpleLineProbe.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            { 
                if (probeActive && simpleLineProbe != null && 
                    simpleLineProbe.getSliceField() != null) 
                    updateSlice(simpleLineProbe.getSliceField());
            }
        });
        params.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                switch (name) {
                case SeedPointParams.PREFERRED_SIZE:
                    if (rawSeedField instanceof RegularField) 
                        createSeedNodesFromRegularRaw();
                    else
                        createSeedNodesFromIrregularRaw();
                    fireStateChanged();
                    break;
                case SeedPointParams.TYPE:
                    update();
                    break;
                case SeedPointParams.SLICE:
                    update();
                case SeedPointParams.COORDS:
                    update();
                    break;
                }
            }
        });
    }
    
    
    public void setGUI(SeedPointsGUI gui)
    {
        this.gui = gui;
        int visibleWidgets = U_ROT_VIS   | V_ROT_VIS   | W_ROT_VIS |
                             W_TRANS_VIS |
                             U_RANGE_VIS | V_RANGE_VIS | 
                             SCALE_VIS   | AXES_VIS;
        simplePlanarSlice.getGlyph().getParams().setVisibleWidgets(visibleWidgets);
        simplePlanarSlice.getGlyphGUI().updateWidgetVisibility();
        gui.setPlanarSliceGUI(simplePlanarSlice.getGlyphGUI());
        gui.setLinearSliceGUI(simpleLineProbe.getGlyphGUI());
    }
    
    public void setInField(Field inField)
    {
        this.inField = inField;
        selectSeedField();
    }

    public void setAuxField(Field auxField)
    {
        this.auxField = auxField;
        selectSeedField();
    }
    
    public void selectSeedField()
    {
        currentRawSeedField = (params.fromInputField() || auxField == null) ?
                               inField : auxField;
        probeActive = false;
        if (currentRawSeedField.getTrueNSpace() > 2)
            simplePlanarSlice.setInData(currentRawSeedField, dataMappingParams);
        simpleLineProbe.setInData(currentRawSeedField, dataMappingParams);
        probeActive = true;
    }
    
    private static ByteLargeArray sampleMask(ByteLargeArray mask, int sampleSize)
    {
        long nNodes = mask.length(); 
        if (sampleSize >= nNodes) {
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)1);
            return mask;
        }
        long done = 0;
        if (sampleSize < nNodes / 2) {
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)0);
            double rLimit = (double)sampleSize / nNodes;
            while (done < sampleSize)
                for (long i = 0; i < mask.length() && done < sampleSize; i++)
                    if (Math.random() < rLimit && mask.getByte(i) == 0) {
                        mask.setByte(i, (byte)1);
                        done += 1;
                    }
        }
        else {
            long sSize = nNodes - sampleSize;
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)1);
            double rLimit = (double)sSize / nNodes;
            while (done < sSize)
                for (long i = 0; i < mask.length() && done < sampleSize; i++)
                    if (Math.random() < rLimit && mask.getByte(i) == 1) {
                        mask.setByte(i, (byte)0);
                        done += 1;
                    }
        }
        return mask;
    }
    
    private static ByteLargeArray sampleMask(long n, int sampleSize)
    {
        return sampleMask(new ByteLargeArray(n), sampleSize);
    }
    
    private static FloatLargeArray copyCoords(ByteLargeArray mask, FloatLargeArray in, int vlen, long nOutNodes)
    {
        long nNodes = mask.length();
        FloatLargeArray out = new FloatLargeArray(vlen * nOutNodes);
        for (long i = 0, k = 0; i < nNodes && k < nOutNodes; i++) 
            if (mask.getBoolean(i)) {
                LargeArrayUtils.arraycopy(in, vlen * i, out, vlen * k, vlen);
                k += 1;
            }
        return out;
    }
    
    public final void updateSlice(IrregularField slice) 
    {
        if (params.getSelectionType() != PLANAR_SLICE && params.getSelectionType() != LINEAR_SLICE)
            return;
        rawSeedField = slice;
        seedField = null;
        irregularRawSeedField = (IrregularField) rawSeedField;
        int nNodes = (int)irregularRawSeedField.getNNodes();
        subsetParams.setActive(false);
        subsetParams.setFieldData(nNodes, null);
        subsetParams.setActive(true);
        nSeedNodes = params.subsetParams.getSubsetSize();
        if (nSeedNodes > nNodes) {
            nSeedNodes = nNodes;
            seedField = irregularRawSeedField;
        }
        else {
            ByteLargeArray mask = sampleMask(nNodes, nSeedNodes);
            seedField = new IrregularField(nSeedNodes);
            FloatLargeArray crds = irregularRawSeedField.getCoords(0);
            seedCoords = copyCoords(mask, crds, 3, nSeedNodes);
            if (rawSeedField.getComponent(SubsetGeometryComponents.INDEX_COORDS) != null) {
                DataArray rawIndexDA = rawSeedField.getComponent(SubsetGeometryComponents.INDEX_COORDS);
                int vlen = rawIndexDA.getVectorLength();
                seedField.addComponent(DataArray.create(copyCoords(mask, rawIndexDA.getRawFloatArray(), vlen, nSeedNodes), 
                                                        vlen, SubsetGeometryComponents.INDEX_COORDS));
            }
            seedField.setCoords(seedCoords, 0);
            int[] nodes = new int[nSeedNodes];
            for (int i = 0; i < nodes.length; i++) 
                nodes[i] = i;
            CellArray ptCA = new CellArray(CellType.POINT, nodes, null, nodes);
            CellSet ptCS = new CellSet("points");
            ptCS.addCells(ptCA);
            ((IrregularField)seedField).addCellSet(ptCS);
        }
        fireStateChanged();
    }
    
    
    public int getNNodes()
    {
        return (int)seedField.getNNodes();
    }
    
    public Field getSeedField()
    {
        return seedField;
    }

    private void createSeedFieldFromRegularRaw()
    {
        if (seedDims != null) {
            seedField = new RegularField(seedDims);
            nSeedNodes = 1;
            for (int k : seedDims)
                nSeedNodes *= k;
        }
        else {
            nSeedNodes = Math.min((int)rawSeedField.getNNodes(), subsetParams.getSubsetSize());
            seedField = new IrregularField(nSeedNodes);
            int[] nodes = new int[nSeedNodes];
            for (int i = 0; i < nodes.length; i++) 
                nodes[i] = i;
            CellArray ptCA = new CellArray(CellType.POINT, nodes, null, nodes);
            CellSet ptCS = new CellSet("points");
            ptCS.addCells(ptCA);
            ((IrregularField)seedField).addCellSet(ptCS);
        }
        seedField.addComponent(DataArray.create(seedCoords, regularRawSeedField.getDimNum(), SubsetGeometryComponents.INDEX_COORDS));
        regularRawSeedField = (RegularField)rawSeedField;
        int[] dims = regularRawSeedField.getDims();
        int nDims = regularRawSeedField.getDimNum();
        float[] seedFieldCoords = new float[3 * nSeedNodes];
        if (regularRawSeedField.hasCoords()) {
            float[] p;
            if (nDims == 3)
                for (int i = 0; i < nSeedNodes; i++) {
                    p = RegularFieldInterpolator.getInterpolatedData(
                            regularRawSeedField.getCoords(0), dims, 
                            seedCoords.get(3 * i), seedCoords.get(3 * i + 1), seedCoords.get(3 * i + 2));
                    System.arraycopy(p, 0, seedFieldCoords, 3 * i, 3);
                }
            else if (nDims == 2)
                for (int i = 0; i < nSeedNodes; i++) {
                    p = RegularFieldInterpolator.getInterpolatedData(
                            regularRawSeedField.getCoords(0), dims, 
                            seedCoords.get(2 * i), seedCoords.get(2 * i + 1), 0);
                    System.arraycopy(p, 0, seedFieldCoords, 2 * i, 2);
                }
        } 
        else {
            float[][] affine = regularRawSeedField.getAffine();
            for (int i = 0; i < nSeedNodes; i++) {
                float[] p = new float[3];
                System.arraycopy(affine[3], 0, p, 0, 3);
                for (int j = 0; j < nDims; j++) 
                    for (int k = 0; k < nDims; k++) 
                        p[k] += seedCoords.get(nDims * i +j) * affine[j][k];
                System.arraycopy(p, 0, seedFieldCoords, 3 * i, 3);
            }
        }
        seedField.setCoords(new FloatLargeArray(seedFieldCoords), 0);
    }
    
    private void createSeedNodesFromIrregularRaw()
    {
        seedField = null;
        irregularRawSeedField = (IrregularField) rawSeedField;
        int nNodes = (int)irregularRawSeedField.getNNodes();
        nSeedNodes = Math.min(nNodes, subsetParams.getSubsetSize());
        switch (params.getSelectionType())
        {
        case POINT:
            nSeedNodes = 1;
            seedCoords = new FloatLargeArray(3);
            LargeArrayUtils.arraycopy(params.getCoords(), 0, seedCoords, 0, 3);
            break;
        default:
            if (nSeedNodes == nNodes) {
                seedField = irregularRawSeedField;
                nSeedNodes = (int)seedField.getNNodes();
            }
            else {
                ByteLargeArray mask =  sampleMask(nNodes, subsetParams.getSubsetSize());
                nSeedNodes = 0;
                for (int i = 0; i < mask.length(); i++)
                    if (mask.getBoolean(i))
                        nSeedNodes += 1;
                seedCoords = new FloatLargeArray(3 * nSeedNodes);
                FloatLargeArray crds = irregularRawSeedField.getCoords(0);
                if (params.fromInputField() && inField instanceof RegularField && 
                    irregularRawSeedField.getComponent(NODE_POSITIONS) != null) {
                    int[] dims = ((RegularField)inField).getDims();
                    ObjectLargeArray positions = (ObjectLargeArray)irregularRawSeedField.getComponent(NODE_POSITIONS).getRawArray();
                    for (int i = 0, k = 0; i < nNodes; i++) 
                        if (mask.getBoolean(i)) {
                            for (int j = 0; j < 3; j++) 
                                seedCoords.set(3 * k + j, 0);
                            FieldPosition node = (FieldPosition)positions.get(i);
                            for (int l = 0; l < node.p.length; l++) {
                                int p = node.p[l];
                                for (int j = 0; j < dims.length; j++) {
                                    int ip = p % dims[j];
                                    p /= dims[j];
                                    seedCoords.set(3 * k + j, seedCoords.get(3 * k + j) + node.t[l] * ip);
                                }
                            }
                            k += 1;
                        }
                }
                else {
                    for (int i = 0, k = 0; i < nNodes; i++) 
                        if (mask.getBoolean(i)) {
                            for (int j = 0; j < 3; j++) 
                                seedCoords.set(3 * k + j, crds.get(3 * i + j));
                            k += 1;
                        }
                }
            }
            break;
        }
        if (seedField == null) {
            seedField = new IrregularField(nSeedNodes);
            int[] nodes = new int[nSeedNodes];
            for (int i = 0; i < nodes.length; i++) 
                nodes[i] = i;
            CellArray ptCA = new CellArray(CellType.POINT, nodes, null, nodes);
            CellSet ptCS = new CellSet("points");
            ptCS.addCells(ptCA);
            ((IrregularField)seedField).addCellSet(ptCS);
            seedField.addComponent(DataArray.create(nodes, 1, "dummy", "", null));
            seedField.setCoords(seedCoords, 0);
        }
    }
    
    private static FloatLargeArray randomDownsizeRegularSeed(int[] dims, int nSeedNodes)
    {
        int nDims = dims.length;
        long nNodes = 1;
        for (int dim : dims)
            nNodes *= dim;
        ByteLargeArray mask = sampleMask(nNodes, nSeedNodes);
        FloatLargeArray seedCoords = new FloatLargeArray(nDims * nSeedNodes);
        int k = 0;
        for (long i = 0; i < nNodes && k < nSeedNodes; i++)
            if (mask.get(i) != 0) {
                long ii = i;
                for (int j = 0; j < nDims; j++) {
                    seedCoords.set(nDims * k + j, (int) (ii % dims[j]));
                    ii /= dims[j];
                }
                k += 1;
            }
        return seedCoords;
    }
        
    private FloatLargeArray regularDownsizeRegularSeed(int[] dims, int[] down, boolean centered)
    {
        int nDims = dims.length;
        long nNodes = 1;
        for (int dim : dims)
            nNodes *= dim;
        seedDims  = new int[nDims];
        float[] seedStep  = new float[nDims];
        float[] seedStart = new float[nDims];
        int nSeedNodes = 1;
        for (int i = 0; i < nDims; i++) {
            down[i] = Math.max(down[i], 1);
            seedDims[i] = (dims[i] - 1) / down[i] + 1;
            if (seedDims[i] < 2)
                seedDims[i] = 2;
            nSeedNodes *= seedDims[i];
            if (centered) {
                seedStep[i]  = (float) (dims[i] - 1) / seedDims[i];
                seedStart[i] = (dims[i] - 1 - (seedDims[i]- 1) * seedStep[i]) / 2;
            } else {
                seedStep[i]  = (float) (dims[i] - 1) / (seedDims[i] - 1);
                seedStart[i] = 0;
            }
        }
        for (long i = 0, l = 0; i < nNodes; i++) {
            long ii = i;
            for (int j = 0; j < nDims; j++) {
                seedCoords.set(l, seedStart[j] + (ii % dims[j]) * seedStep[0]);
                ii /= dims[j];
            }
        }
        seedCoords = new FloatLargeArray(nDims * nSeedNodes);
        return seedCoords;
    }
    
    private static FloatLargeArray regular2DSliceSeed(int[] dims, int axis, float k)
    {
        long nSliceNodes = 1;
        for (int i = 0; i < dims.length; i++)
            if (i != axis)
                nSliceNodes *= dims[i];
        FloatLargeArray sliceIndices = new FloatLargeArray(3 * nSliceNodes);
        for (long i = 0, l = 0; i < nSliceNodes; i++) {
            long ii = i;
            for (int j = 0; j < dims.length; j++, l++) 
                if (j != axis) {
                    sliceIndices.set(l, ii % dims[j]);
                    ii /= dims[j];
                }
                else
                    sliceIndices.set(l, k);
        }
        return sliceIndices;
    }
    
    private static FloatLargeArray regular1DSliceSeed(int[] dims, int axis, float[] lineCoords)
    {
        long nSliceNodes = dims[axis];
        FloatLargeArray sliceIndices = new FloatLargeArray(3 * nSliceNodes);
        for (int i = 0, l = 0; i < nSliceNodes; i++) 
            for (int j = 0, k = 0; j < dims.length; j++, l++) 
                if (j == axis) 
                    sliceIndices.set(l, i);
                else {
                    sliceIndices.set(l, lineCoords[k]);
                    k += 1;
                }
        return sliceIndices;
    }
    
    private void createSeedNodesFromRegularRaw()
    {
        regularRawSeedField = (RegularField)rawSeedField;
        int[] dims = regularRawSeedField.getDims();
        nSeedNodes = 1;
        for (int i = 0; i < dims.length; i++) 
            nSeedNodes *= dims[i];
        subsetParams.setFieldData(nSeedNodes, dims);
        int nDims = regularRawSeedField.getDimNum();
        int[] down = params.getSubsetParams().getDown();
        seedDims = null;
        FloatLargeArray tmpSeedCoords;
        
        switch (params.getSelectionType())
        {
        case POINT:
            seedCoords = new FloatLargeArray(nDims);
            nSeedNodes = 1;
            LargeArrayUtils.arraycopy(params.getCoords(), 0, seedCoords, 0, nDims);
            break;
        case WHOLE:
            if (subsetParams.isRandom())
                seedCoords = randomDownsizeRegularSeed(dims, subsetParams.getSubsetSize());
            else 
                seedCoords = regularDownsizeRegularSeed(dims, down, params.getSubsetParams().isCentered());
            break;
        case PLANE_SLICE:
            int[] tmpDims = new int[2];
            long nSliceNodes = 1;
            for (int i = 0, l = 0; i < 3; i++) 
                if (i != params.getAxis()) {
                   tmpDims[l] = dims[i];
                   nSliceNodes *= dims[i];
                   l += 1;
                }
            tmpSeedCoords = regular2DSliceSeed(dims, params.getAxis(), params.getSlice());
            if (params.getSubsetParams().isRandom()) {
                nSeedNodes = subsetParams.getSubsetSize();
                seedCoords = copyCoords(sampleMask(nSliceNodes, nSeedNodes), 
                                        tmpSeedCoords, 3, nSeedNodes);
            }
            else   
                seedCoords = regularDownsizeRegularSeed(tmpDims, down, params.getSubsetParams().isCentered());
            break;
        case LINE_SLICE:
            tmpDims = new int[] {dims[params.getLineAxis()]};
            tmpSeedCoords = regular1DSliceSeed(dims, params.getLineAxis(), params.getLineCoords());
            if (subsetParams.isRandom()) {
                nSeedNodes = subsetParams.getSubsetSize();
                seedCoords = copyCoords(sampleMask(tmpDims[0], nSeedNodes), 
                                        tmpSeedCoords, 3, nSeedNodes);
            }
            else
                seedCoords = regularDownsizeRegularSeed(tmpDims, down, params.getSubsetParams().isCentered());
            break;
        }
        createSeedFieldFromRegularRaw();
    }
    
    
    public void update()
    {
        if (inField == null || inField != params.getInputField())
            return;
        selectSeedField();
        seedPointsGroup.removeAllChildren();
        if (params.getSelectionType() == PLANAR_SLICE) {
            seedPointsGroup.addChild(simplePlanarSlice.getGlyph());
        }
        if (params.getSelectionType() == LINEAR_SLICE) {
            seedPointsGroup.addChild(simpleLineProbe.getGlyph());
        }
        if (params.getSelectionType() == PLANAR_SLICE && 
            simplePlanarSlice.getSliceAreaField() != null) {
            updateSlice(simplePlanarSlice.getSliceAreaField());
            return;
        }
        if (params.getSelectionType() == LINEAR_SLICE && 
            simpleLineProbe.getSliceField() != null) {
            updateSlice(simpleLineProbe.getSliceField());
            return;
        }
        rawSeedField = currentRawSeedField;
        if (rawSeedField instanceof RegularField) 
            createSeedNodesFromRegularRaw();
        else
            createSeedNodesFromIrregularRaw();
        if (inField instanceof RegularField && rawSeedField != inField) {
            if (currentRawSeedField == inField && rawSeedField.getComponent(NODE_POSITIONS) != null)
            {
                ObjectLargeArray positions = (ObjectLargeArray)rawSeedField.getComponent(NODE_POSITIONS).getRawArray();
            }
            if (inField.hasCoords()) {
                System.out.println("creating cell tree");
                long start = System.currentTimeMillis();
                inField.getGeoTree();
                System.out.println("cell tree created " + (System.currentTimeMillis() - start) + " ms");
            }
            float[] crds = seedField.getCoords(0).getData();
            seedCoords = new FloatLargeArray(inField.getTrueNSpace() * (int)seedField.getNNodes());
            
            switch (inField.getTrueNSpace()) {
            case 3:
                for (int i = 0; i < seedField.getNNodes(); i++) {
                    float[] p = ((RegularField)inField).getFloatIndices(crds[3 * i], crds[3 * i + 1], crds[3 * i + 2]);
                    LargeArrayUtils.arraycopy(p, 0, seedCoords, 3 * i, 3);
                }
                break;
            case 2:
                for (int i = 0; i < seedField.getNNodes(); i++) {
                    float[] p = ((RegularField)inField).getFloatIndices(crds[3 * i], crds[3 * i + 1]);
                    LargeArrayUtils.arraycopy(p, 0, seedCoords, 2 * i, 2);
                }
                break;
            }
        }
        fireStateChanged();
    }
    
    /**
     * Utility field holding list of global ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<ChangeListener>();

    /**
     * Registers ChangeListener to receive events.
     * <p/>
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     * <p/>
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Clears ChangeListenerList.
     * <p/>
     */
    public synchronized void clearChangeListeners()
    {
        changeListenerList.clear();
    }

    /**
     * Notifies all registered listeners about the event (calls
     * <code>stateChanged()</code> on each listener in
     * <code>changeListenerList</code>).
     */
    public void fireStateChanged()
    {
        ChangeEvent e = new ChangeEvent(this);
        for (int i = 0; i < changeListenerList.size(); i++) 
            changeListenerList.get(i).stateChanged(e);
    }

    public BasicPlanarSlice getSimplePlanarSlice()
    {
        return simplePlanarSlice;
    }

    public BasicLineProbe getSimpleLineProbe() {
        return simpleLineProbe;
    }

    public OpenBranchGroup getSeedPointsGroup()
    {
        return seedPointsGroup;
    }
    
    public boolean isAdjusting()
    {
        return gui != null && gui.isAdjusting();
    }
    
}
