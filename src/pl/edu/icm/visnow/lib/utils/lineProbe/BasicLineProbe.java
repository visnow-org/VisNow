//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">


package pl.edu.icm.visnow.lib.utils.lineProbe;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.LineAttributes;
import static javax.media.j3d.LineAttributes.PATTERN_SOLID;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.visnow.geometries.objects.generics.*;
import static org.apache.commons.math3.util.FastMath.sqrt;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import static org.apache.commons.math3.util.FastMath.abs;
import pl.edu.icm.jlargearrays.ObjectLargeArray;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.*;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphGUI;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.lib.utils.VisNowCallTrace;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.*;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class BasicLineProbe implements LineProbeInterface 
{
    
    public static enum SliceOperation {SLICE, BELOW, ABOVE};

    protected Field inField = null;
    protected int trueNSpace = 3;
    protected RegularField regularInField = null;
    protected IrregularField irregularInField = null;
    protected int[] dims;
    protected int nCells;
    protected float[] cellRadii;
    protected float[] cellCenters;
    protected boolean regularInFieldHasCoords = true;
    protected IrregularField sliceField = null;
    protected RegularField regularSliceField = null;
    
    protected int lastAxis = 2;
    protected FloatLargeArray coords;
    
    protected InteractiveGlyph       glyph       = new InteractiveGlyph(LINE);
    protected InteractiveGlyphParams glyphParams = glyph.getParams();
    protected InteractiveGlyphGUI    glyphGUI    = glyph.getComputeUI();
    protected float[]                center      = glyphParams.getCenter(); 
    protected float[]                direction   = glyphParams.getW();
    protected float[]                orthoU      = glyphParams.getU();
    protected float[]                orthoV      = glyphParams.getV();
    
    protected DataMappingParams mapParams;
    protected OpenShape3D probeShape = new OpenShape3D();
    protected OpenBranchGroup  probeGroup = new OpenBranchGroup();
    protected IndexedLineArray probeLines;
    protected OpenBranchGroup probeParentGroup = new OpenBranchGroup();
    
    protected byte[] colors;

    
    public BasicLineProbe()
    {
        glyph.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                updateSlice();
            }
        });
        probeGroup.setName("probeGroup");
        probeParentGroup.setName("probeParentGroup");
        glyph.addGeometry(probeParentGroup);
    }
    
    public BasicLineProbe(DataMappingParams mapParams)
    {
        this();
        this.mapParams = mapParams;
        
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
            float[] crds = coords.getData();
            switch (dims.length) {
            case 3:
                int[] off3 = new int[]{                                      3, 
                                                               3 * dims[0], 
                                                               3 * dims[0] + 3, 
                                       3 * dims[1] * dims[0], 
                                       3 * dims[1] * dims[0]               + 3, 
                                       3 * dims[1] * dims[0] + 3 * dims[0], 
                                       3 * dims[1] * dims[0] + 3 * dims[0] + 3};
                for (int i =  (iThread      * (dims[2] - 1)) / nThreads;
                         i < ((iThread + 1) * (dims[2] - 1)) / nThreads; 
                         i++) {
                    int currentCell = i * (dims[1] - 1) * (dims[0] - 1);
                    for (int j = 0; j < dims[1] - 1; j++) 
                        for (int k = 0; k < dims[0] - 1; k++, currentCell++) {
                            int l = 3 * ((i * dims[1] + j) * dims[0] + k);
                            float[] v = new float[3];
                            float rCell = 0;
                            for (int m = 0; m < 3; m++) 
                                v[m] = crds[l + m];
                            for (int m = 0; m < off3.length; m++) {
                                float r = 0;
                                for (int n = 0; n < 3; n++) 
                                    r += (crds[l + off3[m] + n] - v[n]) * 
                                         (crds[l + off3[m] + n] - v[n]);
                                if (r > rCell)
                                    rCell = r;
                            }
                            cellRadii[currentCell] = (float) sqrt(rCell);
                        }
                }
                break;
            case 2:
                int[] off2 = new int[]{              3, 
                                       3 * dims[0], 
                                       3 * dims[0] + 3};
                for (int j = (iThread  * (dims[1] - 1)) / nThreads;
                         j < ((iThread + 1) * (dims[1] - 1)) / nThreads; 
                         j++) {
                    int currentCell = j * (dims[0] - 1); 
                    for (int k = 0; k < dims[0] - 1; k++, currentCell++) {
                        int l = 3 * (j * dims[0] + k);
                        float[] v = new float[3];
                        float rCell = 0;
                        for (int m = 0; m < 3; m++) 
                            v[m] = crds[l + m];
                        for (int m = 0; m < off2.length; m++) {
                            float r = 0;
                            for (int n = 0; n < 3; n++) 
                                r += (crds[l + off2[m] + n] - v[n]) * 
                                     (crds[l + off2[m] + n] - v[n]);
                            if (r > rCell)
                                rCell = r;
                        }
                        cellRadii[currentCell] = (float) sqrt(rCell);
                    }
                }
                break;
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
        nCells = 1;
        for (int i = 0; i < dims.length; i++) 
            nCells *= dims[i] - 1;
        cellRadii = new float[nCells];
        int nThreads = ConcurrencyUtils.getNumberOfThreads();
        Future[] futures = new Future[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            futures[iThread] = ConcurrencyUtils.submit(new ComputeGeometryData(nThreads, iThread, coords));
        }
        try {
            ConcurrencyUtils.waitForCompletion(futures);
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException();
        }
    }
    
    public IrregularField probeRegularField3D()
    {
        float rhsX = orthoU[0] * center[0] + orthoU[1] * center[1] + orthoU[2] * center[2];
        float rhsY = orthoV[0] * center[0] + orthoV[1] * center[1] + orthoV[2] * center[2];
        int[] offsets = new int[] {
                                      0,                               1, 
                                dims[0] + 1,                     dims[0],
            dims[0] * dims[1],           dims[0] * dims[1]           + 1, 
            dims[0] * dims[1] + dims[0] + 1, dims[0] * dims[1] + dims[0], 
        };
        
        FieldLineProbe probe = new FieldLineProbe(regularInField, center, direction);
        int[] splicedCell = new int[8];
        for (int i2 = 0, icell = 0; i2 < dims[2] - 1; i2++) {
            for (int i1 = 0; i1 < dims[1] - 1; i1++) {
                for (int i0 = 0, l = (dims[1] * i2 + i1) * dims[0]; i0 < dims[0] - 1; i0++, l++, icell++) {
                    float tX = orthoU[0] * coords.get(3 * l) +
                               orthoU[1] * coords.get(3 * l + 1) +
                               orthoU[2] * coords.get(3 * l + 2) - rhsX;
                    float tY = orthoV[0] * coords.get(3 * l) +
                               orthoV[1] * coords.get(3 * l + 1) +
                               orthoV[2] * coords.get(3 * l + 2) - rhsY;
                    if (abs(tX) <= cellRadii[icell] && abs(tY) <= cellRadii[icell]) {
                        for (int i = 0; i < offsets.length; i++) 
                            splicedCell[i] = l + offsets[i];
                        probe.processCell(splicedCell, (i0 + i1 + i2) % 2 == 0);
                    }
                }
            }
        }
        sliceField = probe.createOutField();
        return sliceField;
    }
    
    public IrregularField probeRegularField2D()
    {
        float rhsY = orthoV[0] * center[0] + orthoV[1] * center[1] ;
        int[] offsets = new int[] {0,  1, dims[0] + 1, dims[0]};
        
        FieldLineProbe probe = new FieldLineProbe(regularInField, center, direction);
        int[] splicedCell = new int[4];
            for (int i1 = 0, icell = 0; i1 < dims[1] - 1; i1++) {
                for (int i0 = 0, l = i1 * dims[0]; i0 < dims[0] - 1; i0++, l++, icell++) {
                    float tY = orthoV[0] * coords.get(3 * l) +
                               orthoV[1] * coords.get(3 * l + 1) - rhsY;
                    if (abs(tY) <= cellRadii[icell]) {
                        for (int i = 0; i < offsets.length; i++) 
                            splicedCell[i] = l + offsets[i];
                        probe.processCell(splicedCell);
                    }
                }
        }
        sliceField = probe.createOutField();
        return sliceField;
    }
    
    public IrregularField probeRegularField()
    {
        switch (regularInField.getTrueNSpace()) {
            case 3:
                return probeRegularField3D();
            case 2:
                return probeRegularField2D();
            default:
                return null;
        }
    }
    
    public IrregularField probeAffineField3D()
    {
        int off0 = dims[0];
        int off1 = dims[0] * dims[1]; 
        
        int index = 0;
        ArrayList<FieldPosition> nodes = new ArrayList<>();
        
        float[][] affine    = regularInField.getAffine();
        float[][] invAffine = regularInField.getInvAffine();
        
        float[] centerIndex = new float[3];
        float[] dirIndex = new float[3];
        float[] p = new float[3];
        for (int i = 0; i < 3; i++)
            p[i] = center[i] - affine[3][i];
        for (int i = 0; i < 3; i++) {
            centerIndex[i] = dirIndex[i] = 0;
            for (int j = 0; j < 3; j++) {
                dirIndex[i]    += invAffine[j][i] * direction[j];
                centerIndex[i] += invAffine[j][i] * p[j];
            }
        }
        float tLow = -Float.MAX_VALUE;
        float tUp  =  Float.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            if (dirIndex[i] > 0) {
                float t = -centerIndex[i] / dirIndex[i];
                if (t > tLow)
                    tLow = t;
                t = (dims[i] -centerIndex[i] - 1) / dirIndex[i];
                if (t < tUp)
                    tUp = t;
            }
            else if (dirIndex[i] < 0) {
                float t = -centerIndex[i] / dirIndex[i];
                if (t < tUp)
                    tUp = t;
                t = (dims[i] -centerIndex[i] - 1) / dirIndex[i];
                if (t > tLow)
                    tLow = t;
            }
            else if (centerIndex[i] < 0 || centerIndex[i] > dims[i] - 1)
                return null;
        }
        
        if (tLow > tUp)
            return null;
        int[] ind = new int[3];
        int[] incr = new int[3];
        float[] r = new float[3];
        for (int axis = 0; axis < 3; axis++) {
            if (dirIndex[axis] == 0)
                continue;
            for (int i = 0; i < dims[axis]; i++) {
                float t = (i - centerIndex[axis]) / dirIndex[axis];
                if (t <= tUp && t >= tLow) {
                    for (int j = 0; j < 3; j++) 
                        if (j == axis){
                            ind[j] = i;
                            r[j]   = 0;
                            incr[j] = 0;
                        }
                        else {
                            float f = centerIndex[j] + t * dirIndex[j];
                            ind[j] = (int) f;
                            r[j]   = f - ind[j];
                            incr[j] = 1;
                        }
                    int n = (ind[2] * dims[1] + ind[1]) * dims[0] + ind[0];
                    switch (axis) {
                    case 0:
                        nodes.add(new FieldPosition (index, t,
                                                     new int[] {n, 
                                                                n + incr[1] * off0, 
                                                                n                  + incr[2] * off1, 
                                                                n + incr[1] * off0 + incr[2] * off1},
                                                     new float[] {(1 - r[1]) * (1 - r[2]), 
                                                                        r[1] * (1 - r[2]), 
                                                                  (1 - r[1]) *      r[2], 
                                                                       r[1]  *      r[2]}));
                        break;
                    case 1:
                        nodes.add(new FieldPosition(index, t,
                                                    new int[] {n, 
                                                               n + incr[0], 
                                                               n           + incr[2] * off1, 
                                                               n + incr[0] + incr[2] * off1},
                                                    new float[] {(1 - r[0]) * (1 - r[2]), 
                                                                      r[0]  * (1 - r[2]), 
                                                                 (1 - r[0]) *      r[2], 
                                                                      r[0]  *      r[2]}));
                        break;
                    case 2:
                        nodes.add(new FieldPosition(index, t,
                                                    new int[] {n, 
                                                               n + incr[0], 
                                                               n           + incr[1] * off0, 
                                                               n + incr[0] + incr[1] * off0},
                                                    new float[] {(1 - r[0]) * (1 - r[1]), 
                                                                      r[0]  * (1 - r[1]), 
                                                                 (1 - r[0]) *      r[1], 
                                                                      r[0] *       r[1]}));
                        break;
                    }
                    index += 1;
                }
            }
        }
        return createOutField(nodes);  
    }
    
    public IrregularField probeAffineField2D()
    {
        int off0 = dims[0];
        
        int index = 0;
        ArrayList<FieldPosition> nodes = new ArrayList<>();
        
        float[][] affine    = regularInField.getAffine();
        float[][] invAffine = regularInField.getInvAffine();
        
        float[] centerIndex = new float[2];
        float[] dirIndex = new float[2];
        float[] p = new float[2];
        for (int i = 0; i < 2; i++)
            p[i] = center[i] - affine[3][i];
        for (int i = 0; i < 2; i++) {
            centerIndex[i] = dirIndex[i] = 0;
            for (int j = 0; j < 2; j++) {
                dirIndex[i]    += invAffine[j][i] * direction[j];
                centerIndex[i] += invAffine[j][i] * p[j];
            }
        }
        float tLow = -Float.MAX_VALUE;
        float tUp  =  Float.MAX_VALUE;
        for (int i = 0; i < 2; i++) {
            if (dirIndex[i] > 0) {
                float t = -centerIndex[i] / dirIndex[i];
                if (t > tLow)
                    tLow = t;
                t = (dims[i] -centerIndex[i] - 1) / dirIndex[i];
                if (t < tUp)
                    tUp = t;
            }
            else if (dirIndex[i] < 0) {
                float t = -centerIndex[i] / dirIndex[i];
                if (t < tUp)
                    tUp = t;
                t = (dims[i] -centerIndex[i] - 1) / dirIndex[i];
                if (t > tLow)
                    tLow = t;
            }
            else if (centerIndex[i] < 0 || centerIndex[i] > dims[i] - 1)
                return null;
        }
        
        if (tLow > tUp)
            return null;
        int[] ind = new int[2];
        int[] incr = new int[2];
        float[] r = new float[2];
        for (int axis = 0; axis < 2; axis++) {
            if (dirIndex[axis] == 0)
                continue;
            for (int i = 0; i < dims[axis]; i++) {
                float t = (i - centerIndex[axis]) / dirIndex[axis];
                if (t <= tUp && t >= tLow) {
                    for (int j = 0; j < trueNSpace; j++) 
                        if (j == axis){
                            ind[j] = i;
                            r[j]   = 0;
                            incr[j] = 0;
                        }
                        else {
                            float f = centerIndex[j] + t * dirIndex[j];
                            ind[j] = (int) f;
                            r[j]   = f - ind[j];
                            incr[j] = 1;
                        }
                    int n = ind[1] * dims[0] + ind[0];
                    if (axis == 0)
                        nodes.add(new FieldPosition(index, t,
                                                    new   int[] {n,        n + incr[1] * off0},
                                                    new float[] {1 - r[1], r[1]}));
                    else
                        nodes.add(new FieldPosition(index, t,
                                                    new   int[] {n,        n + incr[0]},
                                                    new float[] {1 - r[0], r[0]}));
                    index += 1;
                }
            }
        }
        
        return createOutField(nodes);
    }
    
    private IrregularField createOutField(ArrayList<FieldPosition> nodes)
    {
        if (nodes.isEmpty())
            return null;
        int nOutNodes;
        IrregularField outField;
        Collections.sort(nodes);
        nOutNodes = nodes.size();
        outField = new IrregularField(nOutNodes);
        float[] outCrds = new float[3 * nOutNodes];
        Arrays.fill(outCrds, 0);
        float[] outT = new float[nOutNodes];
        FieldPosition[] nodePositions = new FieldPosition[nOutNodes];
        for (int i = 0; i < nOutNodes; i++) {
                FieldPosition intersection = nodePositions[i] = nodes.get(i);
                outT[i] = intersection.v;
                for (int j = 0; j < 2; j++) 
                    outCrds[3 * i + j] = intersection.v * direction[j] + center[j];
                
            }
        outField.setCoords(new FloatLargeArray(outCrds), 0);
        int[] segNodes = new int[2 * (nOutNodes - 1)];
        for (int i = 0; i < nOutNodes - 1; i++) {
            segNodes[2 * i]     = i;
            segNodes[2 * i + 1] = i + 1;
        }
        CellSet outCS = new CellSet("out");
        outCS.addCells(new CellArray(CellType.SEGMENT, segNodes, null, null));
        outCS.generateDisplayData(outField.getCoords(0));
        outField.addCellSet(outCS);
        for (DataArray inDA : inField.getComponents()) 
            if (inDA.isNumeric())
               outField.addComponent(FieldPosition.interpolate(nodePositions, inDA));
        outField.addComponent(DataArray.create(outT, 1, LINE_SLICE_COORDS));
        outField.addComponent(DataArray.create(new ObjectLargeArray(nodePositions), 1, NODE_POSITIONS));
        if (inField instanceof RegularField)
            outField.addComponent(
                    DataArray.create(
                            FieldPosition.interpolateToIndices(nodePositions, dims), 
                            dims.length, INDEX_COORDS));
        sliceField = outField;  
        return outField;  
        
    }
    
    public IrregularField probeAffineField()
    {
        switch (regularInField.getTrueNSpace()) {
            case 3:
                return probeAffineField3D();
            case 2:
                return probeAffineField2D();
            default:
                return null;
        }
    }
    
    public IrregularField probeIrregularField()
    {
        float rhsV = 0, rhsU = 0;
        if (trueNSpace == 3)
            rhsU = orthoU[0] * center[0] + orthoU[1] * center[1] + orthoU[2] * center[2];
        rhsV = orthoV[0] * center[0] + orthoV[1] * center[1] + orthoV[2] * center[2];
        for (CellSet cs : irregularInField.getCellSets())
            for (CellArray ca : cs.getCellArrays())
                if (ca != null && ca.getCellRadii() == null) 
                    cs.addGeometryData(irregularInField.getCurrentCoords());
        FieldLineProbe probe = new FieldLineProbe(irregularInField, center, direction);

        for (int nSet = 0; nSet < irregularInField.getNCellSets(); nSet++) {
            CellSet trCS = irregularInField.getCellSet(nSet);
            probe.initCellSetSplit(trCS);
            for (int iCellArray = 0; iCellArray < trCS.getCellArrays().length; iCellArray++) {
                if (trCS.getCellArray(CellType.getType(iCellArray)) == null)
                    continue;

                CellArray ca = trCS.getCellArray(CellType.getType(iCellArray));
                boolean isTriangulated = ca.isSimplicesArray();

                probe.initCellArraySplit(ca);
                int nCellNodes = ca.getNCellNodes();
                cellCenters = ca.getCellCenters();
                cellRadii = ca.getCellRadii();
                if (cellCenters.length != 3 * ca.getNCellNodes() || cellRadii.length != nCellNodes) {
                    ca.computeCellGeometryData(irregularInField.getCoords(0));
                    cellCenters = ca.getCellCenters();
                    cellRadii = ca.getCellRadii();
                }
                int[] nodes = ca.getNodes();
                int[] cellNodes = new int[ca.getNCellNodes()];
                switch (trueNSpace) {
                case 3:
                    for (int iCell = 0; iCell < ca.getNCells(); iCell++) {
                        float tX = orthoU[0] * cellCenters[3 * iCell] +
                                   orthoU[1] * cellCenters[3 * iCell + 1] +
                                   orthoU[2] * cellCenters[3 * iCell + 2] - rhsU;
                        float tY = orthoV[0] * cellCenters[3 * iCell] +
                                   orthoV[1] * cellCenters[3 * iCell + 1] +
                                   orthoV[2] * cellCenters[3 * iCell + 2] - rhsV;
                        if (abs(tX) <= cellRadii[iCell] && abs(tY) <= cellRadii[iCell]) {
                            for (int l = 0; l < nCellNodes; l++) {
                                cellNodes[l] = nodes[nCellNodes * iCell + l];
                            }
                            if (isTriangulated)
                                probe.processSimplex(cellNodes);
                            else
                                probe.processCell(cellNodes, ca.getType());
                        }
                    }
                    break;
                case 2:
                    for (int iCell = 0; iCell < ca.getNCells(); iCell++) {
                        float tY = orthoV[0] * cellCenters[3 * iCell] +
                                   orthoV[1] * cellCenters[3 * iCell + 1] +
                                   orthoV[2] * cellCenters[3 * iCell + 2] - rhsV;
                        if (abs(tY) <= cellRadii[iCell]) {
                            for (int l = 0; l < nCellNodes; l++) {
                                cellNodes[l] = nodes[nCellNodes * iCell + l];
                            }
                            if (isTriangulated)
                                probe.processTriangle2D(cellNodes);
                            else
                                probe.processCell(cellNodes);
                        }
                }
                    break;
                }
            }
        }
        sliceField = probe.createOutField();
        return sliceField;
    }
    
    public static IrregularField remove(IrregularField accumulatedField, IrregularField removedField, boolean separate)
    {
        if (accumulatedField == null || removedField == null || accumulatedField.getNNodes() <= removedField.getNNodes())
            return null;
        long nNodes1 = removedField.getNNodes();
        long nNodes0 = accumulatedField.getNNodes();
        long nNodes = nNodes0 - nNodes1;
        FloatLargeArray coords = new FloatLargeArray(3 * nNodes);
        LargeArrayUtils.arraycopy(accumulatedField.getCurrentCoords(), 0, coords, 0, 3 * nNodes);
        IrregularField outField = new IrregularField(nNodes);
        outField.setCurrentCoords(coords);
        for (int i = 0; i < accumulatedField.getNComponents(); i++) {
            DataArray inDA = accumulatedField.getComponent(i);
            if (!inDA.isNumeric())
                continue;
            int vlen = inDA.getVectorLength();
            LargeArray outDA = LargeArrayUtils.create(inDA.getRawArray().getType(), vlen * nNodes, false);
            LargeArrayUtils.arraycopy(inDA.getRawArray(), 0, outDA, 0, vlen * nNodes);
            outField.addComponent(DataArray.create(outDA, vlen, inDA.getName(), inDA.getUnit(), inDA.getUserData()));
        }
        if (separate)
            for (CellSet cs : accumulatedField.getCellSets()) {
                boolean retain = true;
                for (CellArray ca : cs.getCellArrays())
                    if (ca != null && ca.getNodes()[0] >= nNodes) {
                        retain = false;
                        break;
                    }
                if (retain)
                    outField.addCellSet(cs);
            }
        else {
            for (CellSet cs : accumulatedField.getCellSets()) {
                CellSet ncs = cs;
                for (CellSet rcs : removedField.getCellSets()) 
                    if (cs.getName().equals(rcs.getName())) {
                        ncs = new CellSet(cs.getName());
                        for (int i = 0; i < cs.getCellArrays().length; i++) {
                            CellArray ca = cs.getCellArrays()[i];
                            if (ca != null) {
                                int nCells = ca.getNCells();
                                int nCellNodes = ca.getNCellNodes();
                                if (rcs.getCellArrays()[i] != null) 
                                    nCells -= rcs.getCellArrays()[i].getNCells();
                                int[] nodes = new int[nCells * nCellNodes];
                                System.arraycopy(ca.getNodes(), 0, nodes, 0, nodes.length);
                                int[] di = null;
                                if (ca.getDataIndices() != null) {
                                    di = new int[nCells];
                                    System.arraycopy(ca.getDataIndices(), 0, di, 0, nCells);
                                }
                                byte[] or = null;  
                                if (ca.getOrientations() != null) {
                                    or = new byte[nCells];
                                    System.arraycopy(ca.getOrientations(), 0, or, 0, nCells);
                                }
                                ncs.addCells(new CellArray(ca.getType(), nodes, or, di));
                            }
                        }
                    }
                outField.addCellSet(ncs);
                
            }
        }
        return outField;
    }
    
    public IrregularField probeField()
    {
        sliceField = (inField instanceof IrregularField) ? probeIrregularField() :
                     ((inField.hasCoords()) ? probeRegularField(): probeAffineField());
        return sliceField;
    }
    
    protected final void updateSlice()
    {
        probeField();
        fireStateChanged();
    }
    
    @Override
    public void setInField(Field inField)
    {
        this.inField = inField;
        trueNSpace = inField.getTrueNSpace();
        
        coords = null;
        if (inField instanceof RegularField) {
            regularInField = (RegularField)inField;
            dims = regularInField.getDims();
            regularInFieldHasCoords = regularInField.hasCoords();
            if (regularInFieldHasCoords) {
                coords = inField.getCoords(0);
                computeCellGeometryData();
            }
            irregularInField = null;
        }
        else {
            irregularInField = (IrregularField)inField;
            coords = inField.getCoords(0);
            regularInField = null;
        }
        glyph.setField(inField);
        if (trueNSpace == 2) {
            glyph.setType(PLANAR_LINE);
            glyph.setField(inField);
            direction = glyphParams.getU();
            glyph.getGlyph().setName("planar_line");
            glyph.getParams().setAxis(0);
        }
        else {
            glyph.setType(LINE);
            glyph.setField(inField);
            direction = glyphParams.getW();
            glyph.getGlyph().setName("line");
            glyph.getParams().setAxis(2);
        }
        System.out.println("BasicLineProbe : 725");
        glyph.printDebugInfo();
    }

    @Override
    public IrregularField getSliceField() {
        return sliceField;
    }

    /**
     * Utility field holding list of global ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<ChangeListener>();

    /**
     * Registers ChangeListener to receive events.
     * @param listener The listener to register.
     */
    @Override
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     * @param listener The listener to remove.
     */
    @Override
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Clears ChangeListenerList.
     */
    @Override
    public synchronized void clearChangeListeners()
    {
        changeListenerList.clear();
    }
    
    public void setMapParams(DataMappingParams mapParams)
    {
        this.mapParams = mapParams;
    }

    public OpenBranchGroup getCurrentProbeGeometry()
    {
        return probeParentGroup;
    }
    
    protected int nUpdate = 0;
    
    public void updateCurrentProbeGeometry()
    {
        if (sliceField == null)
            return;
        int nOutNodes = (int)sliceField.getNNodes();
        int[] verts = sliceField.getCellSet(0).getCellArray(CellType.SEGMENT).getNodes();
        if (probeGroup != null) {
            probeGroup.detach();
            probeGroup.removeAllChildren();
            probeLines = new IndexedLineArray(nOutNodes, 
                                              GeometryArray.USE_COORD_INDEX_ONLY | 
                                              GeometryArray.COORDINATES | 
                                              GeometryArray.COLOR_4, 
                                              verts.length);
            probeLines.setCoordinates(0, sliceField.getCurrentCoords().getData());
            probeLines.setColors(0, ColorMapper.map(sliceField, mapParams, colors));
            probeLines.setCoordinateIndices(0, verts);
            probeShape = new OpenShape3D();
            probeShape.setName("probeShape" + nUpdate);
            probeShape.addGeometry(probeLines);
            OpenAppearance app = new OpenAppearance();
            app.setLineAttributes(new LineAttributes(4, PATTERN_SOLID, true));
            probeShape.setAppearance(app);
            probeGroup.addChild(probeShape);
            probeParentGroup.addChild(probeGroup);
        System.out.println("BasicLineProbe : 805");
            glyph.printDebugInfo();
            VisNowCallTrace.trace();
        }
        nUpdate += 1;
    }
    

    @Override
    public InteractiveGlyph getGlyph() {
        return glyph;
    }

    @Override
    public InteractiveGlyphGUI getGlyphGUI()
    {
        return glyphGUI;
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
}
