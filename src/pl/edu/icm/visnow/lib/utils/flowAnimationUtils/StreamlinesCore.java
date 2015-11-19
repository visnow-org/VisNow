//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.flowAnimationUtils;

import java.util.Arrays;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedGeometryArray;
import javax.media.j3d.IndexedLineStripArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import static pl.edu.icm.jscic.utils.CropDownUtils.downArray;

import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import pl.edu.icm.visnow.geometries.objects.generics.OpenAppearance;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenLineAttributes;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;

import static pl.edu.icm.visnow.lib.utils.flowAnimationUtils.StreamlinesShared.*;
import pl.edu.icm.visnow.lib.gui.DownsizeUIShared;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 * Revisions above 564 modified by Szymon Jaranowski (s.jaranowski@icm.edu.pl),
 * University of Warsaw, Interdisciplinary Centre for Mathematical and Computational Modelling
 */
abstract public class StreamlinesCore
{
    protected IrregularField outField = null;
    protected int trueDim = 3;
    protected int nSpace = 3;
    protected float[] startCoords = null;
    protected float[] coords = null;
    protected int[] fromSteps = null;
    protected int[] toSteps = null;
    protected float[] vectors = null;
    protected int nvert = 0;
    protected int[] lines = null;
    protected Parameters parameters = null;
    protected SeedPointParams seedPointParams = null;
    protected int nForward = 0;
    protected int nBackward = 0;
    protected int nSrc;
    protected FloatLargeArray vects = null;
    protected int vlen = 3;
    protected float[][] downCoords = null;
    protected float[][] upCoords = null;
    protected float[][] downVectors = null;
    protected float[][] upVectors = null;
    protected int nThreads;
    protected int[] indices = null;
    protected float effectiveScale = .001f, avgVector = 1;
    protected byte[] mask = null;
    protected byte[] colors = null;

    protected ProgressAgent progressAgent = null;
    protected IndexedLineStripArray lineStrips = null;
    protected OpenShape3D lineShape = new OpenShape3D();
    protected OpenAppearance appearance = new OpenAppearance();
    protected OpenLineAttributes lineAttributes = new OpenLineAttributes(1.f, OpenLineAttributes.PATTERN_SOLID, true);
    protected OpenBranchGroup streamlines = new OpenBranchGroup();
    
    public StreamlinesCore(Field inField, Parameters parameters, SeedPointParams seedPointParams)
    {
        this.parameters = parameters;
        this.seedPointParams = seedPointParams;
        nForward = parameters.get(FWD_STEPS);
        nBackward = parameters.get(BCK_STEPS);
        trueDim = inField.getTrueNSpace();
        vects = inField.getComponent(parameters.get(COMPONENT)).getRawFloatArray();
        vlen = inField.getComponent(parameters.get(COMPONENT)).getVectorLength();
    }
    
    public StreamlinesCore(Field inField, Parameters parameters)
    {
        this(inField, parameters, (SeedPointParams)null);
    }
    
    public StreamlinesCore(Field inField, Parameters parameters, SeedPointParams seedPointParams, ProgressAgent progressAgent)
    {
        this(inField, parameters, seedPointParams);
        this.progressAgent = progressAgent;
    }

    public StreamlinesCore(Field inField, Parameters parameters, ProgressAgent progressAgent)
    {
        this(inField, parameters, (SeedPointParams)null, progressAgent);
    }

    public abstract void updateStreamlines();

    public void setStartPoints(Field startPoints)
    {
        nSrc = (int) startPoints.getNNodes();
        if (startPoints.getCurrentCoords() != null)
            startCoords = startPoints.getCurrentCoords().getData();
        else if (startPoints instanceof RegularField)
            startCoords = ((RegularField) startPoints).getCoordsFromAffine().getData();
        fromSteps = new int[nSrc];
        toSteps = new int[nSrc];
        if (startPoints.hasMask())
            mask = startPoints.getMask(0).getData();
    }

    public static Field checkAndDownsizeStartPointsField(Field startPointsField, Parameters p)
    {
        Field downsizedStartPointsField;
        int[] down = new int[3];
        Arrays.fill(down, 1);
        System.arraycopy(p.get(DownsizeUIShared.DOWNSIZE), 0, down, 0, p.get(DownsizeUIShared.DOWNSIZE).length);

        if (startPointsField instanceof IrregularField) {
            int downSize = p.get(DOWNSIZE_IRREGULAR);
            if (downSize < 1)
                downSize = 1;
            if (downSize == 1) {
                downsizedStartPointsField = startPointsField.cloneShallow();
                for (CellSet cs : ((IrregularField) downsizedStartPointsField).getCellSets())
                    cs.generateExternFaces();
            } else {
                downsizedStartPointsField = new IrregularField((int) startPointsField.getNNodes() / downSize);
                downsizedStartPointsField.setNSpace(startPointsField.getNSpace());
                int[] nodes = new int[(int) startPointsField.getNNodes() / downSize];
                for (int i = 0; i < nodes.length; i++)
                    nodes[i] = i;
                CellArray nodesArray = new CellArray(CellType.POINT, nodes, null, nodes);
                CellSet ptSet = new CellSet();
                ptSet.setCellArray(nodesArray);
                ptSet.setBoundaryCellArray(nodesArray);
                ((IrregularField) downsizedStartPointsField).addCellSet(ptSet);
                downsizedStartPointsField.addComponent(DataArray.create(nodes, 1, "dummy"));
                byte[] startMask = null;
                byte[] downsizedStartMask = null;
                if (startPointsField.hasMask()) {
                    startMask = startPointsField.getMask(0).getData();
                    downsizedStartMask = new byte[(int)downsizedStartPointsField.getNNodes()];
                }
                float[] ptsCoords = startPointsField.getCurrentCoords() == null ? null : startPointsField.getCurrentCoords().getData();
                float[] downsizedCoords = new float[downsizedStartPointsField.getNSpace() * (int) downsizedStartPointsField.getNNodes()];
                for (int i = 0, j = 0, k = 0, m = 0; 
                     i < downsizedStartPointsField.getNNodes(); 
                     i++, m += downSize, k += downSize * downsizedStartPointsField.getNSpace()) {
                    for (int l = 0; l < downsizedStartPointsField.getNSpace(); l++, j++)
                        downsizedCoords[j] = ptsCoords[k + l];
                    if (startMask != null)
                        downsizedStartMask[i] = startMask[m];
                }
                downsizedStartPointsField.setCoords(new FloatLargeArray(downsizedCoords), 0);
                if (startMask != null)
                    downsizedStartPointsField.setMask(new LogicLargeArray(downsizedStartMask), 0);
            }
        } else {
            boolean downsized = false;
            int[] startPointsFieldDims = ((RegularField) startPointsField).getDims();
            for (int i = 0; i < startPointsFieldDims.length; i++)
                if (down[i] > 1) {
                    downsized = true;
                    break;
                }
            if (!downsized)
                downsizedStartPointsField = startPointsField.cloneShallow();
            else {
                int[] downsizedDims = new int[startPointsFieldDims.length];
                for (int i = 0; i < downsizedDims.length; i++)
                    downsizedDims[i] = (startPointsFieldDims[i] - 1) / down[i] + 1;
                downsizedStartPointsField = new RegularField(downsizedDims);
                downsizedStartPointsField.setNSpace(startPointsField.getNSpace());
                int[] nodes = new int[(int) downsizedStartPointsField.getNNodes()];
                for (int i = 0; i < nodes.length; i++)
                    nodes[i] = i;
                downsizedStartPointsField.addComponent(DataArray.create(nodes, 1, "dummy"));
                if (startPointsField.hasMask())
                    downsizedStartPointsField.setMask((LogicLargeArray)downArray(startPointsField.getMask(0), 1, startPointsFieldDims, down), 0);
                if (null == startPointsField.getCurrentCoords()) {
                    float[][] ptsAffine = ((RegularField) startPointsField).getAffine();
                    float[][] downsizedPtsAffine = new float[4][3];
                    for (int i = 0; i < 3; i++) {
                        downsizedPtsAffine[3][i] = ptsAffine[3][i];
                        for (int j = 0; j < 3; j++)
                            downsizedPtsAffine[j][i] = down[j] * ptsAffine[j][i];
                    }
                    ((RegularField) downsizedStartPointsField).setAffine(downsizedPtsAffine);
                } else 
                    downsizedStartPointsField.setCoords((FloatLargeArray)downArray(startPointsField.getCurrentCoords(), startPointsField.getNSpace(), startPointsFieldDims, down), 0);
            }
        }
        return downsizedStartPointsField;
    }

    public Field computeFlowField(IrregularField outIrregularField, 
                                  Field downsizedStartPointsField, 
                                  Parameters p)
    {
        float[] outCoords = outIrregularField.getCurrentCoords() == null ? 
                            null : outIrregularField.getCurrentCoords().getData();
        Field flowField = downsizedStartPointsField.cloneShallow();
        if (outIrregularField.getNElements() % flowField.getNElements() != 0)
            return null;
        int nFrames = (int)(outIrregularField.getNElements() / flowField.getNElements());
        
        for (int i = 0, l = 0; i < nFrames; i++) {
            float[] crds = new float[3 * (int)flowField.getNElements()];
            for (int j = 0; j < crds.length; j++, l++) 
                crds[j] = outCoords[l];
            flowField.setCoords(new FloatLargeArray(crds), i);
        }
        
        int[] validStepRange = new int[2 * (int) flowField.getNNodes()];
        if (flowField instanceof RegularField) {
            RegularField rfField = (RegularField) flowField;
            int[] dims = rfField.getDims();
            switch (dims.length) {
            case 3:
                for (int k = 0, m = k * dims[0] * dims[1]; k < dims[2]; k++) {
                    int k0 = k - 1;
                    if (k0 < 0)
                        k0 = 0;
                    int k1 = k + 2;
                    if (k1 > dims[2])
                        k1 = dims[2];
                    for (int j = 0; j < dims[1]; j++) {
                        int j0 = j - 1;
                        if (j0 < 0)
                            j0 = 0;
                        int j1 = j + 2;
                        if (j1 > dims[1])
                            j1 = dims[1];
                        for (int i = 0; i < dims[0]; i++, m++) {
                            int t = Integer.MAX_VALUE;
                            int f = Integer.MIN_VALUE;
                            int i0 = i - 1;
                            if (i0 < 0)
                                i0 = 0;
                            int i1 = i + 2;
                            if (i1 > dims[0])
                                i1 = dims[0];
                            for (int kk = k0; kk < k1; kk++)
                                for (int jj = j0; jj < j1; jj++)
                                    for (int ii = i0, l = (kk * dims[1] + jj) * dims[0] + i0; 
                                             ii < i1; ii++, l++) {
                                        if (f < fromSteps[l])
                                            f = fromSteps[l];
                                        if (t > toSteps[l])
                                            t = toSteps[l];
                                    }
                            validStepRange[2 * m] = f;
                            validStepRange[2 * m + 1] = t;
                        }
                    }
                }
                break;
            case 2:
                for (int j = 0, m = j * dims[0]; j < dims[1]; j++) {
                    int j0 = j - 1;
                    if (j0 < 0)
                        j0 = 0;
                    int j1 = j + 2;
                    if (j1 > dims[1])
                        j1 = dims[1];
                    for (int i = 0; i < dims[0]; i++, m++) {
                        int t = Integer.MAX_VALUE;
                        int f = Integer.MIN_VALUE;
                        int i0 = i - 1;
                        if (i0 < 0)
                            i0 = 0;
                        int i1 = i + 2;
                        if (i1 > dims[0])
                            i1 = dims[0];
                        for (int jj = j0; jj < j1; jj++)
                            for (int ii = i0, l = jj * dims[0] + i0; ii < i1; ii++, l++) {
                                if (f < fromSteps[l])
                                    f = fromSteps[l];
                                if (t > toSteps[l])
                                    t = toSteps[l];
                            }
                        validStepRange[2 * m] = f;
                        validStepRange[2 * m + 1] = t;
                    }
                }
                break;
            case 1:
                for (int i = 0; i < dims[0]; i++) {
                    int t = Integer.MAX_VALUE;
                    int f = Integer.MIN_VALUE;
                    int i0 = i - 1;
                    if (i0 < 0)
                        i0 = 0;
                    int i1 = i + 2;
                    if (i1 > dims[0])
                        i1 = dims[0];
                    for (int ii = i0, l = i0; ii < i1; ii++, l++) {
                        if (f < fromSteps[l])
                            f = fromSteps[l];
                        if (t > toSteps[l])
                            t = toSteps[l];
                    }
                    validStepRange[2 * i] = f;
                    validStepRange[2 * i + 1] = t;
                }
                break;
            }
        } else {
            int n = (int) flowField.getNNodes();
            IrregularField irfField = (IrregularField) flowField;
            for (int i = 0; i < n; i++) {
                validStepRange[2 * i] = Integer.MAX_VALUE;
                validStepRange[2 * i + 1] = Integer.MIN_VALUE;
            }
            for (CellSet cs : irfField.getCellSets())
                for (CellArray ca : cs.getCellArrays())
                    if (ca != null) {
                        int k = ca.getNCellNodes();
                        int[] nodes = ca.getNodes();
                        for (int i = 0; i < nodes.length; i += k) {
                            int t = Integer.MAX_VALUE;
                            int f = Integer.MIN_VALUE;
                            for (int j = 0; j < k; j++) {
                                int l = nodes[i + j];
                                if (f < fromSteps[l])
                                    f = fromSteps[l];
                                if (t > toSteps[l])
                                    t = toSteps[l];
                            }
                            for (int j = 0; j < k; j++) {
                                int l = nodes[i + j];
                                if (f > validStepRange[2 * l])
                                    validStepRange[2 * l] = f;
                                if (t < validStepRange[2 * l + 1])
                                    validStepRange[2 * l] = t;
                            }
                        }
                    }

        }
        DataArray da = DataArray.create(validStepRange, 2, "valid time range");
        da.setUserData(new String[]{"valid time range"});
        flowField.addComponent(da);
        return flowField;
    }
    
    public DataArray computeApproximatePeriodicity()
    {
        float[] periodicityIndices = new float[nvert];
        for (int iPoint = 0; iPoint < nSrc; iPoint++) {
            float[] startPoint = new float[3];
            System.arraycopy(coords, 3*iPoint, startPoint, 0, 3);
            float maxDist = 0;
            float periodicityIndex = 1;
            for (int i = 1; i < nBackward + nForward; i++) {
                float[] cPoint = new float[3];
                System.arraycopy(coords, (nSrc * i + iPoint) * 3, cPoint, 0, 3);
                float dist = 0;
                for (int j = 0; j < 3; j++) 
                    dist += (cPoint[j] - startPoint[j]) * (cPoint[j] - startPoint[j]);
                if (dist > maxDist)
                    maxDist = dist;
                if (maxDist > 0)
                {
                    float currentIndex = dist / maxDist;
                    if (currentIndex < periodicityIndex)
                        periodicityIndex = currentIndex;
                }
            }
            periodicityIndex = (float)Math.sqrt(periodicityIndex);
            for (int i = 0; i < nBackward + nForward; i++) 
                periodicityIndices[nSrc * i + iPoint] = periodicityIndex;
        }    
        return DataArray.create(periodicityIndices, 1, "periodicity_index", "", null);
    }
    
    protected DataMappingParams dataMappingParams = null;

    public void setDataMappingParams(DataMappingParams dataMappingParams) {
        this.dataMappingParams = dataMappingParams;
    }
    
    public void createStreamlinesGeometry()
    {
        if (outField == null)
            return;
        
        colors = new byte[4 * nvert];
        int[] coordIndices = new int[nvert];
        lineShape.removeAllGeometries();
        int[] lineLengths = new int[nSrc];
        Arrays.fill(lineLengths, nBackward + nForward);
        for (int i = 0, l = 0; i < nBackward + nForward; i++) 
            for (int j = 0; j < nSrc; j++, l++) 
                coordIndices[j * (nBackward + nForward) + i] = l;
        lineStrips = new IndexedLineStripArray(nvert,
                                               GeometryArray.COORDINATES | 
                                               GeometryArray.COLOR_4 | 
                                               GeometryArray.BY_REFERENCE,
                                               nvert, lineLengths);    
        lineStrips.setCapability(IndexedGeometryArray.ALLOW_COORDINATE_INDEX_READ);
        lineStrips.setCapability(IndexedGeometryArray.ALLOW_COORDINATE_INDEX_WRITE);  
        lineStrips.setCapability(GeometryArray.ALLOW_REF_DATA_READ);
        lineStrips.setCapability(GeometryArray.ALLOW_REF_DATA_WRITE);
        lineStrips.setCoordinateIndices(0, coordIndices);
        lineStrips.setColorIndices(0, coordIndices);
        lineStrips.setCoordRefFloat(coords);
        ColorMapper.map(outField, dataMappingParams, colors);
        lineStrips.setColorRefByte(colors);
        lineShape.addGeometry(lineStrips);
        appearance.setLineAttributes(lineAttributes);
        lineShape.setAppearance(appearance);
        streamlines.removeAllChildren();
        streamlines.addChild(lineShape);
    }
    
    public void updateColors()
    {
        if (outField == null || dataMappingParams == null || 
            colors == null || lineStrips == null)
            return;
        ColorMapper.map(outField, dataMappingParams, colors);
        lineStrips.setColorRefByte(colors);
    }

    public OpenBranchGroup getGeometry() {
        return streamlines;
    }

    public IrregularField getOutField()
    {
        return outField;
    }

    public float[] getCoords()
    {
        return coords;
    }

    public int[] getFromSteps()
    {
        return fromSteps;
    }

    public int[] getToSteps()
    {
        return toSteps;
    }

    public int[] getLines()
    {
        return lines;
    }

    public int getNvert()
    {
        return nvert;
    }
}
