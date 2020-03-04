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
 exception statement from your version.
 */
//</editor-fold>
package pl.edu.icm.visnow.geometries.objects;

import java.util.Arrays;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedLineStripArray;
import org.jogamp.java3d.PointArray;
import org.apache.log4j.Logger;
import pl.edu.icm.jlargearrays.ByteLargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.PointField;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.UnsignedByteLargeArray;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import static pl.edu.icm.visnow.geometries.objects.generics.ObjectCapabilities.*;

import pl.edu.icm.visnow.geometries.parameters.PointFieldRenderingParams;
import pl.edu.icm.visnow.geometries.parameters.PresentationParams;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class PointFieldGeometry extends FieldGeometry
{

    private static final Logger LOGGER = Logger.getLogger(PointFieldGeometry.class);
    protected OpenShape3D pointShape = new OpenShape3D();
    protected OpenShape3D frameShape = new OpenShape3D();
    protected LogicLargeArray lastMask = null;
    protected int colorMode = DataMappingParams.UNCOLORED;
    protected int currentColorMode = -1;
    protected int nNodePoints = 0;
    protected long[] indices;
    protected float[] coords;
    protected byte[] colors;
    protected PointFieldRenderingParams fieldRenderingParams;
    protected RenderEventListener renderEventListener;
    protected PointArray nodeArr = null;
    protected IndexedLineStripArray boxArr = null;

    public PointFieldGeometry(String name)
    {
        super(name);
        geometries.removeAllChildren();
        geometries.addChild(pointShape);
        geometries.addChild(frameShape);
        transformedGeometries.addChild(geometries);
        renderEventListener = new RenderEventListener()
        {
            @Override
            public void renderExtentChanged(RenderEvent e)
            {
                if (ignoreUpdate)
                    return;
                int extent = e.getUpdateExtent();
                int cMode = dataMappingParams.getColorMode();
                if (currentColorMode < 0) {
                    currentColorMode = cMode;
                    updateShapes();
                    return;
                }
                if (extent == RenderEvent.COLORS) {
                    validateColorMode();
                    updateColors();
                    currentColorMode = cMode;
                    return;
                }
                if (extent == RenderEvent.COORDS)
                    updateCoords();
                if (extent == RenderEvent.GEOMETRY)
                    updateShapes();
                currentColorMode = cMode;
            }
        };
    }
    
    public PointFieldGeometry(String name, PresentationParams presentationParams)
    {
        this(name);
        this.dataMappingParams    = presentationParams.getDataMappingParams();
        this.dataMappingParams.addRenderEventListener(renderEventListener);
        this.transformParams      = presentationParams.getTransformParams();
        this.fieldRenderingParams = presentationParams.getPointFieldParams();
        this.appearance           = fieldRenderingParams.getAppearance();
        this.fieldRenderingParams.addRenderEventListener(renderEventListener);
    }

    @Override
    public Field getField()
    {
        return field;
    }

    public boolean setField(Field inField, boolean createParams)
    {
        return setField(inField);
    }

    @Override
    public boolean setField(Field inField)
    {
        if (inField == null)
            return false;
        field = inField;
        fieldRenderingParams.setFieldSchema(field.getSchema());
        if (inField.getComponent("subsets") != null && inField.getComponent("subsets").getUserData() != null) {
            int nSubsets = inField.getComponent("subsets").getUserData().length;
            String[] subsetNames = inField.getComponent("subsets").getUserData();
            long[]   subsetSizes = new long[nSubsets];
            Arrays.fill(subsetSizes, 0);
            UnsignedByteLargeArray subsets = inField.getComponent("subsets").getRawByteArray();
            for (long i = 0; i < inField.getNNodes(); i++) 
                subsetSizes[subsets.getInt(i)] += 1;
            fieldRenderingParams.setMap(subsetNames, subsetSizes);
        }
        else 
            fieldRenderingParams.setMap(null, null);
        return true;
    }

    private void generateNodeIndicesBySubsets()
    {
        long nNodes = field.getNNodes();
        int maxNNodePoints = (int)fieldRenderingParams.getNNodes();
        boolean[] activeSubsets = fieldRenderingParams.getSubsetActive();
        long[]    subsetSizes   = fieldRenderingParams.getSubsetSizes();
        UnsignedByteLargeArray sets = field.getComponent("subsets") .getRawByteArray();
        boolean selectedSubsets = false;
        if (activeSubsets != null)
            for (int i = 0; i < activeSubsets.length; i++) 
                if (activeSubsets[i])
                    selectedSubsets = true;
        long selNodes = 0;
        if (selectedSubsets) {
            for (int i = 0; i < activeSubsets.length; i++) 
                selNodes += subsetSizes[i];
            if (maxNNodePoints > selNodes)
                maxNNodePoints = (int)selNodes;
        }
        else
            selNodes = nNodes;
        
    }
    
    private void generateNodeIndicesByRange()
    {
        long nNodes = field.getNNodes();
        int maxNNodePoints = (int)fieldRenderingParams.getNNodes();
        long from = (fieldRenderingParams.getFrom() * nNodes) / 100;
        long to = (fieldRenderingParams.getTo() * nNodes) / 100;
        if (maxNNodePoints > (to - from))
            maxNNodePoints = (int)(to - from);
        long[] gl = new long[maxNNodePoints];
        nNodePoints = 0;
        Arrays.fill(gl, -1);
        if (maxNNodePoints >= nNodes) {
            for (int i = 0; i < nNodes; i ++) 
                gl[i] = i;
            nNodePoints = (int)nNodes;
        }
        else {
            boolean dense = maxNNodePoints >  nNodes / 2;
            long nPointsToDraw = dense ? nNodes - maxNNodePoints : maxNNodePoints;
            int drawnPoints = 0;
            ByteLargeArray drawn = new ByteLargeArray(nNodes, true);
            while (drawnPoints < nPointsToDraw) {
                long d = from + (long)((to - from) * Math.random());
                if (drawn.getByte(d) == 0) {
                    drawn.setByte(d, (byte)1);
                    drawnPoints += 1;
                }
            }
            byte test = dense ? 0 : (byte)1;
            for (long i = from; i < to && nNodePoints < gl.length; i++)
                if (drawn.getByte(i) == test) {
                    gl[nNodePoints] = i;
                    nNodePoints += 1;
                }
        }
        indices = new long[nNodePoints];
        System.arraycopy(gl, 0, indices, 0, nNodePoints);
        
    }
    
    private void generateNodeIndices()
    {
        long nNodes = field.getNNodes();
        int maxNNodePoints = (int)fieldRenderingParams.getNNodes();
        long from = (fieldRenderingParams.getFrom() * nNodes) / 100;
        long to = (fieldRenderingParams.getTo() * nNodes) / 100;
        if (maxNNodePoints > (to - from))
            maxNNodePoints = (int)(to - from);
        boolean[] activeSubsets = fieldRenderingParams.getSubsetActive();
        long[]    subsetSizes   = fieldRenderingParams.getSubsetSizes();
        UnsignedByteLargeArray sets = field.getComponent("subsets") != null ? 
                                      field.getComponent("subsets").getRawByteArray() :
                                      null;
        boolean selectedSubsets = false;
        if (activeSubsets != null)
            for (int i = 0; i < activeSubsets.length; i++) 
                if (activeSubsets[i])
                    selectedSubsets = true;
        long selNodes = 0;
        if (selectedSubsets) {
            for (int i = 0; i < activeSubsets.length; i++) 
                selNodes += subsetSizes[i];
            if (maxNNodePoints > selNodes)
                maxNNodePoints = (int)selNodes;
        }
        else
            selNodes = nNodes;
        long[] gl = new long[maxNNodePoints];
        nNodePoints = 0;
        Arrays.fill(gl, -1);
        if (maxNNodePoints >= selNodes) {
            for (long i = 0; i < nNodes; i ++) 
                if (!selectedSubsets || activeSubsets[sets.getInt(i)]) {
                gl[nNodePoints] = i;
                nNodePoints += 1;
            }
        }
        else {
            boolean dense = maxNNodePoints >  nNodes / 2;
            long nPointsToDraw = dense ? nNodes - maxNNodePoints : maxNNodePoints;
            int drawnPoints = 0;
            ByteLargeArray drawn = new ByteLargeArray(selNodes, true);
            while (drawnPoints < nPointsToDraw) {
                long d = from + (long)((to - from) * Math.random());
                if (drawn.getByte(d) == 0) {
                    drawn.setByte(d, (byte)1);
                    drawnPoints += 1;
                }
            }
            byte test = dense ? 0 : (byte)1;
            for (long i = from; i < to && nNodePoints < gl.length; i++)
                if (drawn.getByte(i) == test) {
                    gl[nNodePoints] = i;
                    nNodePoints += 1;
                }
        }
        indices = new long[nNodePoints];
        System.arraycopy(gl, 0, indices, 0, nNodePoints);
        
    }

    public void generateColoredNodes()
    {
        boolean detach = geometry.postdetach();
        generateNodeIndices();
        if (nNodePoints == 0)
            return;
        nodeArr = new PointArray((int) nNodePoints,
                                 GeometryArray.COORDINATES |
                                 GeometryArray.COLOR_4);
        setStandardCapabilities(nodeArr);
        if (detach)
            geometry.postattach();
    }

    public void generateNodes()
    {
        boolean detach = geometry.postdetach();
        generateNodeIndices();
        if (nNodePoints == 0)
            return;
        nodeArr = new PointArray((int) nNodes,
                                 GeometryArray.COORDINATES);
        setStandardCapabilities(nodeArr);
        if (detach)
            geometry.postattach();
    }

    @Override
    public void updateCoords()
    {
        updateCoords(!ignoreUpdate);
    }

    @Override
    public void updateCoords(boolean force)
    {
        if (!force || field == null)
            return;
        boolean detach = geometry.postdetach();
        FloatLargeArray crds = field.getCurrentCoords();
        coords = new float[3 * nNodePoints];
        for (int i = 0; i < nNodePoints; i++)
            LargeArrayUtils.arraycopy(crds, 3 * indices[i], coords, 3 * i, 3);
        if (nodeArr != null)
            nodeArr.setCoordinates(0, coords);
        if (detach)
            geometry.postattach();
    }

    @Override
    public void updateCoords(FloatLargeArray newCoords)
    {
        if (field == null || newCoords.length() != 3 * field.getNNodes()) {
            System.out.println("bad new coords");
            return;
        }
        boolean detach = geometry.postdetach();
        for (int i = 0; i < nNodePoints; i++)
            LargeArrayUtils.arraycopy(newCoords, 3 * indices[i], coords, 3 * i, 3);
        if (nodeArr != null)
            nodeArr.setCoordinates(0, coords);
        if (detach)
            geometry.postattach();
    }

    public void updateColors()
    {
        boolean detach = geometry.postdetach();
        if (colors == null || colors.length != 4 * nNodePoints)
            colors = new byte[4 * nNodePoints];
        ColorMapper.mapColorsIndexed(field, dataMappingParams, indices, fieldRenderingParams.getColor3f(), colors);
        ColorMapper.mapTransparencyIndexed(field, dataMappingParams.getTransparencyParams(), indices, colors);
        if (nodeArr != null)
            nodeArr.setColors(0, colors);
        if (detach)
            geometry.postattach();
    }

    @Override
    public void updateDataMap()
    {
        boolean detach = geometry.postdetach();
        if (dataMappingParams.getColorMode() == DataMappingParams.COLORMAPPED ||
            dataMappingParams.getColorMode() == DataMappingParams.COLORMAPPED2D ||
            dataMappingParams.getColorMode() == DataMappingParams.COLORED)
            updateColors();
        if (detach)
            geometry.postattach();
    }

    public void updateShapes()
    {
        boolean detach = geometry.postdetach();
        updateGeometry(fieldRenderingParams.isOutline());
        if (geometries.getParent() == null)
            transformedGeometries.addChild(geometries);
        if (transformedGeometries.getParent() == null)
            geometry.addChild(transformedGeometries);
        if (detach)
            geometry.postattach();
    }

    public void updateData()
    {
        boolean restructure = false;
        LogicLargeArray mask = field.getCurrentMask();
        if (mask != null)
            if (lastMask == null || lastMask.length() != mask.length()) {
                restructure = true;
                lastMask = mask;
            } else {
                for (int i = 0; i < mask.length(); i++)
                    if (mask.getByte(i) != lastMask.getByte(i)) {
                        restructure = true;
                        break;
                    }
            }
        updateExtents();
        if (restructure)
            updateShapes();
        else {
            updateColors();
            updateCoords();
        }
    }

    public void updateGeometry(PointField inField, boolean showBox)
    {
        if (field != inField && !setField(inField))
            return;
        updateGeometry(showBox);
    }

    public void updateGeometry(boolean showBox)
    {
        boolean detach = geometry.postdetach();
        if (pointShape != null)
            pointShape.removeAllGeometries();
        if (frameShape != null)
            frameShape.removeAllGeometries();
        nodeArr = null;
        boxArr = null;

        switch (dataMappingParams.getColorMode()) {
            case DataMappingParams.COLORMAPPED:
            case DataMappingParams.RGB:
                generateColoredNodes();
                break;
            case DataMappingParams.UVTEXTURED:
            case DataMappingParams.UNCOLORED:
                generateNodes();
                break;
        }
        pointShape.addGeometry(nodeArr);
        if (showBox) {
            float[][] ext = field.getPreferredExtents();
            float[] boxVerts = new float[24];
            boxArr = new IndexedLineStripArray(8, GeometryArray.COORDINATES, 24, 
            new int[]{
                2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
            });
            boxArr.setCoordinateIndices(0, new int[]{
                0, 1, 2, 3, 4, 5, 6, 7, 0, 2, 1, 3, 4, 6, 5, 7, 0, 4, 1, 5, 2, 6, 3, 7
            });
            for (int i = 0; i < 2; i++)
                for (int j = 0; j < 2; j++)
                    for (int k = 0; k < 2; k++) {
                        int m = 3 * (4 * i + 2 * j + k);
                        boxVerts[m] = ext[k][0];
                        boxVerts[m + 1] = ext[j][1];
                        boxVerts[m + 2] = ext[i][2];
                    }
            boxArr.setCapability(GeometryArray.ALLOW_COORDINATE_WRITE);
            boxArr.setCoordinates(0, boxVerts);
            frameShape.addGeometry(boxArr);
            frameShape.setAppearance(appearance);
        }

        structureChanged = false;
        updateCoords();
        switch (dataMappingParams.getColorMode()) {
            case DataMappingParams.COLORMAPPED:
            case DataMappingParams.RGB:
                updateColors();
                break;
            case DataMappingParams.UVTEXTURED:
                break;
            case DataMappingParams.UNCOLORED:
                break;
        }
        appearance = fieldRenderingParams.getAppearance();
        appearance.setUserData(this);
        lineAppearance = appearance;
        
        lineAppearance.setUserData(this);
        if (appearance.getMaterial() != null) {
            appearance.getMaterial().setAmbientColor(dataMappingParams.getDefaultColor());
            appearance.getMaterial().setDiffuseColor(dataMappingParams.getDefaultColor());
            appearance.getMaterial().setSpecularColor(dataMappingParams.getDefaultColor());
        }

        lineAppearance.getColoringAttributes().setColor(fieldRenderingParams.getColor3f());
        lineAppearance.setLineAttributes(fieldRenderingParams.getAppearance().getLineAttributes());
        if (dataMappingParams.getColorMode() != DataMappingParams.UVTEXTURED)
            updateColors();
        pointShape.setAppearance(lineAppearance);
        frameShape.setAppearance(lineAppearance);
        if (detach)
            geometry.postattach();
    }

    public OpenBranchGroup getGeometry(PointField inField)
    {
        updateGeometry(inField);
        return geometry;
    }

    @Override
    public OpenBranchGroup getGeometry(Field inField)
    {
        if (!(inField instanceof PointField))
            return null;
        field = (PointField) inField;
        return getGeometry((PointField) inField);
    }

    @Override
    public void createGeometry(Field inField)
    {
        if (!(inField instanceof PointField))
            return;
        updateGeometry((PointField) inField);
    }

    public void updateGeometry(PointField inField)
    {
        setField(inField);
        updateShapes();
    }

    @Override
    public void updateGeometry(Field inField)
    {
        if (inField instanceof PointField)
            updateGeometry((PointField) inField);
    }

    private void validateColorMode()
    {
        colorMode = dataMappingParams.getColorMode();
        // check if color mode and selected components combination is valid; fall back to UNCOLORED otherwise
        switch (dataMappingParams.getColorMode()) {
            case DataMappingParams.COLORMAPPED:
                if (field.getComponent(dataMappingParams.getColorMap0().getDataComponentName()) != null)
                    return;
                break;
            case DataMappingParams.RGB:
                if (field.getComponent(dataMappingParams.getRedParams().getDataComponentName()) != null ||
                        field.getComponent(dataMappingParams.getGreenParams().getDataComponentName()) != null ||
                        field.getComponent(dataMappingParams.getBlueParams().getDataComponentName()) != null)
                    return;
                break;
        }
        colorMode = DataMappingParams.UNCOLORED;
    }

    @Override
    public void updateGeometry()
    {
        if (ignoreUpdate)
            return;
        dataMappingParams.setParentObjectSize((int) nNodes);
        updateShapes();
    }

    @Override
    public OpenBranchGroup getGeometry()
    {
        return geometry;
    }

}
