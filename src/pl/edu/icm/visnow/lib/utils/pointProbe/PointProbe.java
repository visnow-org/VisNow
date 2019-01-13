//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">


package pl.edu.icm.visnow.lib.utils.pointProbe;

import pl.edu.icm.visnow.lib.utils.lineProbe.*;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.Probe;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.LineAttributes;
import static javax.media.j3d.LineAttributes.PATTERN_SOLID;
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
import static org.apache.commons.math3.util.FastMath.abs;
import pl.edu.icm.jscic.DataContainer;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.*;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphGUI;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.*;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class PointProbe extends Probe 
{

    @Override
    public void setDataMappingParams(DataMappingParams dataMappingParams)
    {
    }

    protected Field inField = null;
    protected int trueNSpace = 3;
    protected RegularField regularInField = null;
    protected IrregularField irregularInField = null;
    protected int[] dims;
    protected int nCells;
    protected float[] cellRadii;
    protected float[] cellCenters;
    protected boolean regularInFieldHasCoords = true;
    protected IrregularField pointField = null;
    protected RegularField regularSliceField = null;
    
    protected int lastAxis = 2;
    protected FloatLargeArray coords;
    
    protected InteractiveGlyph       glyph       = new InteractiveGlyph(POINT);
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
    

    
    public PointProbe()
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
        probeShape.setName("probeShape");
        probeGroup.setName("probeGroup");
        probeParentGroup.setName("probeParentGroup");
        glyph.setName("probeGlyph");
        glyph.addGeometry(probeParentGroup);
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
        pointField = probe.createOutField();
        return pointField;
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
        pointField = probe.createOutField();
        return pointField;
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
    
    public IrregularField probeAffineField()
    {
        return null;  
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
            for (int j = 0; j < 3; j++)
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
        if (inField instanceof RegularField)
            outField.addComponent(
                    DataArray.create(
                            FieldPosition.interpolateToIndices(nodePositions, dims), 
                            dims.length, INDEX_COORDS));
        pointField = outField;  
        return outField;  
        
    }
    
    public IrregularField probeIrregularField()
    {
        return null;
    }
    
    
    public IrregularField probeField()
    {
        pointField = (inField instanceof IrregularField) ? probeIrregularField() :
                     ((inField.hasCoords()) ? probeRegularField(): probeAffineField());
        return pointField;
    }
    
    protected final void updateSlice()
    {
        probeField();
        fireStateChanged(glyph.isAdjusting());
    }
    
 
    
    @Override
    public void setInData(Field inField, DataMappingParams mapParams)
    {
        this.mapParams = mapParams;
        this.inField = inField;
        trueNSpace = inField.getTrueNSpace();
        
        coords = null;
        if (inField instanceof RegularField) {
            regularInField = (RegularField)inField;
            dims = regularInField.getDims();
            regularInFieldHasCoords = regularInField.hasCoords();
            if (regularInFieldHasCoords) {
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
        pointField = probeField();
        if (pointField != null && mapParams != null)
            mapParams.setInData(pointField, (DataContainer)null);
    }

    @Override
    public IrregularField getSliceField() {
        return pointField;
    }

    public void setMapParams(DataMappingParams mapParams)
    {
        this.mapParams = mapParams;
    }

    public OpenBranchGroup getCurrentProbeGeometry()
    {
        return probeParentGroup;
    }
    
    public float[] getPlaneCenter()
    {
        return center;
    }
    
    public void updateCurrentProbeGeometry()
    {
        if (pointField == null)
            return;
        int nOutNodes = (int)pointField.getNNodes();
        int[] verts = pointField.getCellSet(0).getCellArray(CellType.SEGMENT).getNodes();
        if (probeGroup != null) {
            probeGroup.detach();
            probeGroup.removeAllChildren();
            probeLines = new IndexedLineArray(nOutNodes, 
                                              GeometryArray.USE_COORD_INDEX_ONLY | 
                                              GeometryArray.COORDINATES | 
                                              GeometryArray.COLOR_4, 
                                              verts.length);
            probeLines.setCoordinates(0, pointField.getCurrentCoords().getData());
            byte[] colors = ColorMapper.map(pointField, mapParams, null);
            for (int i = 0; i < colors.length; i += 4)
                for (int j = 0; j < 3; j++) 
                    colors[i + j] = (byte)(0xff & (int)(.8 * (colors[i + j] & 0xff)));
            probeLines.setColors(0, colors);
            probeLines.setCoordinateIndices(0, verts);
            probeShape = new OpenShape3D();
            probeShape.setName("probeShape");
            probeShape.addGeometry(probeLines);
            OpenAppearance app = new OpenAppearance();
            app.setLineAttributes(new LineAttributes(4, PATTERN_SOLID, true));
            probeShape.setAppearance(app);
            probeGroup.addChild(probeShape);
            probeParentGroup.addChild(probeGroup);
        }
    }
    

    @Override
    public OpenBranchGroup getGlyphGeometry()
    {
        return glyph;
    }
    
    public InteractiveGlyph getGlyph() {
        return glyph;
    }

    @Override
    public InteractiveGlyphGUI getGlyphGUI()
    {
        return glyphGUI;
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
}
