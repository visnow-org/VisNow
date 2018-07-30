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
import java.util.Arrays;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.ByteLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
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
    protected float[] seedCoords;
    protected float[] fieldSeedCoords;
    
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
                if (simplePlanarSlice != null && simplePlanarSlice.getSliceAreaField() != null)
                    updateSlice(simplePlanarSlice.getSliceAreaField());
            }
        });
        simpleLineProbe = new BasicLineProbe();
        simpleLineProbe.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            { 
                if (simpleLineProbe != null && simpleLineProbe.getSliceField() != null) 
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
    
    public SeedPoints(Field inField, Field auxField, SeedPointParams params, PresentationParams presentationParams)
    {
        this(params, presentationParams);
        this.inField = inField;
        this.auxField = auxField;
        selectSeedField();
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
        if (currentRawSeedField.getTrueNSpace() > 2)
            simplePlanarSlice.setInData(currentRawSeedField, dataMappingParams);
        simpleLineProbe.setInData(currentRawSeedField, dataMappingParams);
    }
    
    private void sampleMask(byte[] mask, int sampleSize)
    {
        int nNodes = mask.length;
        if (sampleSize >= nNodes) {
            Arrays.fill(mask, (byte)1);
            return;
        }
        int done = 0;
        if (sampleSize < nNodes) {
            Arrays.fill(mask, (byte)0);
            double rLimit = (double)sampleSize / nNodes;
            while (done < sampleSize)
                for (int i = 0; i < mask.length && done < sampleSize; i++)
                    if (Math.random() < rLimit && mask[i] == 0) {
                        mask[i] = (byte)1;
                        done += 1;
                    }
        }
        else {
            int sSize = nNodes - sampleSize;
            Arrays.fill(mask, (byte)1);
            double rLimit = (double)sSize / nNodes;
            while (done < sSize)
                for (int i = 0; i < mask.length && done < sampleSize; i++)
                    if (Math.random() < rLimit && mask[i] == 1) {
                        mask[i] = 0;
                        done += 1;
                    }
        }
    }
    
    private void sampleMask(ByteLargeArray mask, int sampleSize)
    {
        long nNodes = mask.length(); 
        if (sampleSize >= nNodes) {
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)1);
            return;
        }
        long done = 0;
        if (sampleSize < nNodes) {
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
            byte[] mask = new byte[nNodes];
            sampleMask(mask, nSeedNodes);
            seedField = new IrregularField(nSeedNodes);
            seedCoords = new float[3 * nSeedNodes];
            FloatLargeArray crds = irregularRawSeedField.getCoords(0);
            for (int i = 0, k = 0; i < nNodes && k < nSeedNodes; i++) 
                if (mask[i] != 0) {
                    for (int j = 0; j < 3; j++) 
                        seedCoords[3 * k + j] = crds.get(3 * i + j);
                    k += 1;
                }
            if (rawSeedField.getComponent(SubsetGeometryComponents.INDEX_COORDS) != null) {
                DataArray rawIndexDA = rawSeedField.getComponent(SubsetGeometryComponents.INDEX_COORDS);
                float[] rawIndexCrds = rawIndexDA.getRawFloatArray().getData();
                int vlen = rawIndexDA.getVectorLength();
                float[] indexCoords = new float[vlen * nSeedNodes];
                for (int i = 0, k = 0; i < nNodes; i++) 
                    if (mask[i] != 0) {
                        System.arraycopy(rawIndexCrds, vlen * i, indexCoords, vlen * k, vlen);
                        k += 1;
                    }
                seedField.addComponent(DataArray.create(indexCoords, vlen, SubsetGeometryComponents.INDEX_COORDS));
            }
            seedField.setCoords(new FloatLargeArray(seedCoords), 0);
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
        if (seedDims != null) 
            seedField = new RegularField(seedDims);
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
                            seedCoords[3 * i], seedCoords[3 * i + 1], seedCoords[3 * i + 2]);
                    System.arraycopy(p, 0, seedFieldCoords, 3 * i, 3);
                }
            else if (nDims == 2)
                for (int i = 0; i < nSeedNodes; i++) {
                    p = RegularFieldInterpolator.getInterpolatedData(
                            regularRawSeedField.getCoords(0), dims, 
                            seedCoords[2 * i], seedCoords[2 * i + 1], 0);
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
                        p[k] += seedCoords[nDims * i +j] * affine[j][k];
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
            seedCoords = new float[3];
            System.arraycopy(params.getCoords(), 0, seedCoords, 0, 3);
            break;
        default:
            if (nSeedNodes == nNodes) {
                seedField = irregularRawSeedField;
                nSeedNodes = (int)seedField.getNNodes();
            }
            else {
                byte[] mask = new byte[nNodes];
                sampleMask(mask, subsetParams.getSubsetSize());
                nSeedNodes = 0;
                for (int i = 0; i < mask.length; i++)
                    if (mask[i] > 0)
                        nSeedNodes += 1;
                seedCoords = new float[3 * nSeedNodes];
                FloatLargeArray crds = irregularRawSeedField.getCoords(0);
                if (params.fromInputField() && inField instanceof RegularField && 
                    irregularRawSeedField.getComponent(NODE_POSITIONS) != null) {
                    int[] dims = ((RegularField)inField).getDims();
                    ObjectLargeArray positions = (ObjectLargeArray)irregularRawSeedField.getComponent(NODE_POSITIONS).getRawArray();
                    for (int i = 0, k = 0; i < nNodes; i++) 
                        if (mask[i] != 0) {
                            for (int j = 0; j < 3; j++) 
                                seedCoords[3 * k + j] = 0;
                            FieldPosition node = (FieldPosition)positions.get(i);
                            for (int l = 0; l < node.p.length; l++) {
                                int p = node.p[l];
                                for (int j = 0; j < dims.length; j++) {
                                    int ip = p % dims[j];
                                    p /= dims[j];
                                    seedCoords[3 * k + j] += node.t[l] * ip;
                                }
                            }
                            k += 1;
                        }
                }
                else {
                    for (int i = 0, k = 0; i < nNodes; i++) 
                        if (mask[i] != 0) {
                            for (int j = 0; j < 3; j++) 
                                seedCoords[3 * k + j] = crds.get(3 * i + j);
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
            seedField.setCoords(new FloatLargeArray(seedCoords), 0);
        }
    }
    
    private void createSeedNodesFromRegularRaw()
    {
        regularRawSeedField = (RegularField)rawSeedField;
        int[] dims = regularRawSeedField.getDims();
        int nDims = regularRawSeedField.getDimNum();
        long nNodes = rawSeedField.getNNodes();
        int[] down = params.getSubsetParams().getSubsetDims();
        float[] seedStep, seedStart;
        seedDims = null;
        
        switch (params.getSelectionType())
        {
        case POINT:
            seedCoords = new float[nDims];
            nSeedNodes = 1;
            System.arraycopy(params.getCoords(), 0, seedCoords, 0, nDims);
            break;
        case WHOLE:
            if (subsetParams.isRandom()) {
                nSeedNodes = subsetParams.getSubsetSize();
                if (nSeedNodes < nNodes) {
                    ByteLargeArray mask = new ByteLargeArray(nNodes, true);
                    sampleMask(mask, nSeedNodes);
                    seedCoords = new float[nDims * nSeedNodes];
                    int k = 0;
                    for (long i = 0; i < nNodes && k < nSeedNodes; i++)
                        if (mask.get(i) != 0) {
                            long ii = i;
                            for (int j = 0; j < nDims; j++) {
                                seedCoords[nDims * k + j] = (int) (ii % dims[j]);
                                ii /= dims[j];
                            }
                            k += 1;
                        }
                } else {     // random downsize with random factor = 1 means get all nodes!!
                    nSeedNodes = (int)nNodes;
                    seedDims = dims;
                    seedCoords = new float[nDims * nSeedNodes];
                    for (int i = 0, k = 0; i < nSeedNodes; i++) {
//                    for (int i = 0, k = 0; i < nSeedNodes && k < nSeedNodes; i++) {
                        int ii = i;
                        for (int j = 0; j < nDims; j++, k++) {
                            seedCoords[k] = ii % dims[j];
                            ii /= dims[j];
                        }
                    }
                }
            } else {         // generalized regular field downsize with regularly spaced points covering all field range
                seedDims  = new int[nDims];
                seedStep  = new float[nDims];
                seedStart = new float[nDims];
                nSeedNodes = 1;
                for (int i = 0; i < nDims; i++) {
                    down[i] = Math.max(down[i], 1);
                    seedDims[i] = (dims[i] - 1) / down[i] + 1;
                    if (seedDims[i] < 2)
                        seedDims[i] = 2;
                    nSeedNodes *= seedDims[i];
                    if (params.getSubsetParams().isCentered()) {
                        seedStep[i]  = (float) (dims[i] - 1) / seedDims[i];
                        seedStart[i] = (dims[i] - 1 - (seedDims[i]- 1) * seedStep[i]) / 2;
                    } else {
                        seedStep[i]  = (float) (dims[i] - 1) / (seedDims[i] - 1);
                        seedStart[i] = 0;
                    }
                }
                seedCoords = new float[nDims * nSeedNodes];
                switch (nDims) {
                    case 3:
                        for (int i = 0, l = 0; i < seedDims[2]; i++)
                            for (int j = 0; j < seedDims[1]; j++)
                                for (int k = 0; k < seedDims[0]; k++, l += 3) {
                                    seedCoords[l]     = seedStart[0] + k * seedStep[0];
                                    seedCoords[l + 1] = seedStart[1] + j * seedStep[1];
                                    seedCoords[l + 2] = seedStart[2] + i * seedStep[2];
                                }
                        break;
                    case 2:
                        for (int j = 0, l = 0; j < seedDims[1]; j++)
                            for (int k = 0; k < seedDims[0]; k++, l += 2) {
                                seedCoords[l]     = seedStart[0] + k * seedStep[0];
                                seedCoords[l + 1] = seedStart[1] + j * seedStep[1];
                            }
                        break;
                    case 1:
                        for (int k = 0; k < seedDims[0]; k++)
                            seedCoords[k] = seedStart[0] + k * seedStep[0];
                        break;
                }
            }
            break;
        case PLANE_SLICE:
            int[] tmpDims;
            switch (params.getAxis()) {
            case 2:
                tmpDims = new int[] {dims[0], dims[1]};
                break;
            case 1:
                tmpDims = new int[] {dims[0], dims[2]};
                break;
            default:
                tmpDims = new int[] {dims[1], dims[2]};
                break;
            }
            if (params.getSubsetParams().isRandom()) {
                int tmpNSeedNodes  = tmpDims[0] * tmpDims[1];
                float[] tmpSeedCoords  = new float[3 * tmpNSeedNodes];
                switch (params.getAxis()) {
                case 2:
                    for (int j = 0, l = 0; j < tmpDims[1]; j++) 
                        for (int k = 0; k < tmpDims[0]; k++, l += 3) {
                            tmpSeedCoords[l]     = k;
                            tmpSeedCoords[l + 1] = j;
                            tmpSeedCoords[l + 2] = params.getSlice();
                        }
                    break;
                case 1:
                    for (int j = 0, l = 0; j < tmpDims[1]; j++) 
                        for (int k = 0; k < tmpDims[0]; k++, l += 3) {
                            tmpSeedCoords[l]     = k;
                            tmpSeedCoords[l + 1] = params.getSlice();
                            tmpSeedCoords[l + 2] = j;
                        }
                    break;
                case 0:
                    for (int j = 0, l = 0; j < tmpDims[1]; j++) 
                        for (int k = 0; k < tmpDims[0]; k++, l += 3) {
                            tmpSeedCoords[l]     = params.getSlice();
                            tmpSeedCoords[l + 1] = k;
                            tmpSeedCoords[l + 2] = j;
                        }
                    break;
                }
                if (params.getSubsetParams().getSubsetSize() == 1) { // all slice nodes are selected
                    seedDims = tmpDims;
                    nSeedNodes = tmpNSeedNodes;
                    seedCoords = tmpSeedCoords;
                }
                else { //real draw of random nodes from slice
                    int done = 0;
                    nSeedNodes = subsetParams.getSubsetSize();
                    byte[] mask = new byte[tmpNSeedNodes];
                    sampleMask(mask, nSeedNodes);
                    seedCoords = new float[nDims * nSeedNodes];
                    for (int i = 0, k = 0; i < tmpNSeedNodes; i++) 
                        if (mask[i] != 0) {
                            for (int j = 0; j < nDims; j++) 
                                seedCoords[nDims * k + j] = tmpSeedCoords[nDims * i + j];
                            k += 1;
                        }
                }
            }
            else {   // generalized regular downsize
                seedStep = new float[2];
                seedDims = new int[2];
                seedStart = new float[nDims];
                for (int i = 0; i < 2; i++) {
                    down[i] = Math.max(down[i], 1);
                    seedDims[i] = (tmpDims[i] - 1) / down[i] + 1;
                    if (seedDims[i] < 2) seedDims[i] = 2;
                    if (params.getSubsetParams().isCentered()) {
                        seedStep[i]  = (float) (dims[i] - 1) / seedDims[i];
                        seedStart[i] = (dims[i] - 1 - (seedDims[i]- 1) * seedStep[i]) / 2;
                    } else {
                        seedStep[i]  = (float) (dims[i] - 1) / (seedDims[i] - 1);
                        seedStart[i] = 0;
                    }
                }
                nSeedNodes = seedDims[0] * seedDims[1];
                seedCoords = new float[nDims * nSeedNodes];
                switch (params.getAxis()) {
                case 2:
                    for (int j = 0, l = 0; j < seedDims[1]; j++) 
                        for (int k = 0; k < seedDims[0]; k++, l += 3) {
                            seedCoords[l]     = seedStart[0] + k * seedStep[0];
                            seedCoords[l + 1] = seedStart[1] + j * seedStep[1];
                            seedCoords[l + 2] = params.getSlice();
                        }
                    break;
                case 1:
                    for (int j = 0, l = 0; j < seedDims[1]; j++) 
                        for (int k = 0; k < seedDims[0]; k++, l += 3) {
                            seedCoords[l]     = seedStart[0] + k * seedStep[0];
                            seedCoords[l + 1] = params.getSlice();
                            seedCoords[l + 2] = seedStart[1] + j * seedStep[1];
                        }
                    break;
                case 0:
                    for (int j = 0, l = 0; j < seedDims[1]; j++) 
                        for (int k = 0; k < seedDims[0]; k++, l += 3) {
                            seedCoords[l]     = params.getSlice();
                            seedCoords[l + 1] = seedStart[0] + k * seedStep[0];
                            seedCoords[l + 2] = seedStart[1] + j * seedStep[1];
                        }
                    break;
                }
            }
            break;
        case LINE_SLICE:
            switch (params.getLineAxis()) {
            case 0:
                tmpDims = new int[] {dims[0]};
                break;
            case 1:
                tmpDims = new int[] {dims[1]};
                break;
            default:
                tmpDims = new int[] {dims[2]};
                break;
            }
            int tmpNNodes = tmpDims[0];
            float[] tmpCoords = new float[nDims * tmpNNodes];
            switch (nDims) {
            case 3:
                switch (params.getLineAxis()) {
                case 0:
                    for (int k = 0, l = 0; k < tmpNNodes; k++, l += 3) {
                        tmpCoords[l]     = k;
                        tmpCoords[l + 1] = params.getLineCoords()[1];
                        tmpCoords[l + 2] = params.getLineCoords()[2];
                    }
                    break;
                case 1:
                    for (int j = 0, l = 0; j < tmpNNodes; j++, l += 3) {
                        tmpCoords[l]     = params.getLineCoords()[0];
                        tmpCoords[l + 1] = j;
                        tmpCoords[l + 2] = params.getLineCoords()[2];
                    }
                    break;
                case 2:
                    for (int i = 0, l = 0; i < tmpNNodes; i++, l += 3) {
                        tmpCoords[l]     = params.getLineCoords()[0];
                        tmpCoords[l + 1] = params.getLineCoords()[1];
                        tmpCoords[l + 2] = i;
                    }
                    break;
                }
                break;
            case 2:
                switch (params.getLineAxis()) {
                case 0:
                    for (int k = 0, l = 0; k < tmpNNodes; k++, l += 2) {
                        tmpCoords[l]     = k;
                        tmpCoords[l + 1] = params.getLineCoords()[1];
                    }
                    break;
                case 1:
                    for (int j = 0, l = 0; j < tmpNNodes; j++, l += 2) {
                        tmpCoords[l]     = params.getLineCoords()[0];
                        tmpCoords[l + 1] = j;
                    }
                    break;
                }
                break;
            }
            if (params.getSubsetParams().isRandom() && params.getSubsetParams().getSubsetSize() == 1 ||
                down[0] <= 1) {
                seedDims   = tmpDims;
                nSeedNodes = tmpNNodes;
                seedCoords = tmpCoords;
            }
            else if (subsetParams.isRandom()) {
                nSeedNodes = subsetParams.getSubsetSize();
                ByteLargeArray mask = new ByteLargeArray(tmpNNodes, true);
                sampleMask(mask, nSeedNodes);
                seedCoords = new float[nDims * nSeedNodes];
                for (int i = 0, l = 0; i < tmpNNodes; i++) 
                    if (mask.get(i) != 0) 
                        for (int j = 0; j < nDims; j++, l++) 
                            seedCoords[l] = tmpCoords[nDims * i + j];
            }
            else {
                seedDims = new int[1];
                down[0] = Math.max(down[0], 1);
                seedDims[0] = (tmpDims[0] - 1) / down[0] + 1;
                if (seedDims[0] < 2) seedDims[0] = 2;
                float step = (float)(tmpDims[0] - 1) / (seedDims[0] - 1);
                nSeedNodes = seedDims[0];
                seedCoords = new float[nDims * nSeedNodes];
                switch (nDims) {
                case 3:
                    switch (params.getLineAxis()) {
                    case 0:
                        for (int k = 0, l = 0; k < seedDims[0]; k++, l += 3) {
                            seedCoords[l]     = k * step;
                            seedCoords[l + 1] = params.getLineCoords()[1];
                            seedCoords[l + 2] = params.getLineCoords()[2];
                        }
                        break;
                    case 1:
                        for (int j = 0, l = 0; j < seedDims[0]; j++, l += 3) {
                            seedCoords[l]     = params.getLineCoords()[0];
                            seedCoords[l + 1] = j * step;
                            seedCoords[l + 2] = params.getLineCoords()[2];
                        }
                        break;
                    case 2:
                        for (int i = 0, l = 0; i < seedDims[0]; i++, l += 3) {
                                seedCoords[l]     = params.getLineCoords()[0];
                                seedCoords[l + 1] = params.getLineCoords()[1];
                                seedCoords[l + 2] = i * step;
                            }
                        break;
                    }
                    break;
                case 2:
                    switch (params.getLineAxis()) {
                    case 0:
                        for (int k = 0, l = 0; k < seedDims[0]; k++, l += 2) {
                            seedCoords[l]     = k * step;
                            seedCoords[l + 1] = params.getLineCoords()[1];
                        }
                        break;
                    case 1:
                        for (int j = 0, l = 0; j < seedDims[0]; j++, l += 2) {
                            seedCoords[l]     = params.getLineCoords()[0];
                            seedCoords[l + 1] = j * step;
                        }
                        break;
                    }
                    break;
                }    
            }
            break;
        case PLANAR_SLICE:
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
            seedCoords = new float[inField.getTrueNSpace() * (int)seedField.getNNodes()];
            
            switch (inField.getTrueNSpace()) {
            case 3:
                for (int i = 0; i < seedField.getNNodes(); i++) {
                    float[] p = ((RegularField)inField).getFloatIndices(crds[3 * i], crds[3 * i + 1], crds[3 * i + 2]);
                    System.arraycopy(p, 0, seedCoords, 3 * i, 3);
                }
                break;
            case 2:
                for (int i = 0; i < seedField.getNNodes(); i++) {
                    float[] p = ((RegularField)inField).getFloatIndices(crds[3 * i], crds[3 * i + 1]);
                    System.arraycopy(p, 0, seedCoords, 2 * i, 2);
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
