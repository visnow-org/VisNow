/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.basic.mappers.Tubes;

import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;

import java.util.Arrays;
import java.util.Vector;
import org.jogamp.java3d.*;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PolystripCellArray;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.objects.ColormapLegend;
import org.visnow.vn.geometries.objects.generics.*;
import org.visnow.vn.geometries.utils.ColorMapper;
import static org.visnow.vn.lib.basic.mappers.Tubes.TubesShared.*;
import static org.visnow.vn.lib.utils.GeometryUtils.PolystripGeometryAlgorithms.*;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEvent;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Tubes extends VisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected GUI computeUI = null;
    
    protected Field inField = null;
    protected final Vector<int[]> polylines = new Vector<>();
    protected float[] inCoords = null; 
    protected float[][] ext = null;
    
    protected DataArray colorData;
    
    protected OpenBranchGroup outGroup = null;
    protected int nTubeSegmentStrips, nTubesVerts, nind, ncol;
    protected int resolution = 10;
    protected int[] stripColorsIndices = null;
    protected int[] stripPointIndices = null;
    protected int[] stripCounts = null;
    protected float[][] tubeGeom = null;
    protected byte[] colors = null;
    protected IndexedGeometryStripArray surf;
    protected OpenAppearance app;
    protected OpenShape3D surfaces;
    protected ColormapLegend colormapLegend = outObj.getColormapLegend();
    protected float[] bgrF = new float[4];
    protected int component = 0;
    
    protected boolean ignoreGUI = true;

    public Tubes()
    {
        parameters.addParameterChangelistener((String name) -> {
            if (ignoreGUI)
                return;
            if (name.equals(LEVEL_OF_DETAILS_STRING))
                createTubes();
            if (name.equals(BACKGROUND_STRING))
                updateColors();
        });
        parameters.get(SCALE).addChangeListener(evt -> {
            if (!ignoreGUI)
                updateCoords();
        });
        dataMappingParams.addRenderEventListener((RenderEvent e) -> {
            if (surf != null && surfaces != null) {
                updateColors();
                colormapLegend.getParams().setColorMapLookup(dataMappingParams.getColorMap0().getARGBColorTable());
            }
        });
        backGroundColorListener = (ColorEvent e) -> {
            bgrColor = e.getSelectedColor();
            bgrColor.getComponents(bgrF);
            if (parameters.get(BACKGROUND))
                updateColors();
        };
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            setPanel(computeUI);
            computeUI.setParameters(parameters, dataMappingParams, renderingParams);
        });

        colormapLegend.setParams(dataMappingParams.getColormapLegendParameters());
        outObj.addGeometry2D(colormapLegend);
    }
    
    public void createTubes()
    {
        if (polylines.isEmpty())
            return;
        
        if (outGroup != null)
            outGroup.detach();
        outGroup = new OpenBranchGroup();
        
        nTubeSegmentStrips = nTubesVerts = nind = ncol = 0;
        resolution = parameters.get(LEVEL_OF_DETAILS);
        
        for (int[] polyline : polylines) {
            nTubeSegmentStrips += polyline.length - 1;
//            if (polyline[0] == polyline[polyline.length - 1])
//                nTubesVerts += resolution * (polyline.length - 1);
//            else
                nTubesVerts += resolution * polyline.length;
        }
        
        ncol = (int)inField.getNNodes();
        nind = 2 * nTubeSegmentStrips * (resolution + 1);
        
        stripCounts = new int[nTubeSegmentStrips];
        Arrays.fill(stripCounts, 2 * (resolution + 1));
        
        stripPointIndices =  new int[nind];
        stripColorsIndices = new int[nind];
        int[] start = new int[] {0, 0};
        int l = 0;
        for (int[] polyline : polylines)  {
            for (int i = 0;  i < polyline.length - 1; i++) {
                if (polyline[0] == polyline[polyline.length - 1] && 
                        i == polyline.length - 2)
                    addTubeStrip(start, resolution, stripPointIndices);
                else
                    addTubeStrip(start, resolution, stripPointIndices);
                for (int j = 0; j < 2 * (resolution + 1); j++, l++)
                    stripColorsIndices[l] = polyline[i];
            }
            start[0] += resolution;
        }
        
        surf = new IndexedTriangleStripArray(nTubesVerts,
                                             GeometryArray.COORDINATES | 
                                             GeometryArray.NORMALS |
                                             GeometryArray.COLOR_4,
                                             nind, stripCounts);
        
        surf.setCoordinateIndices(0, stripPointIndices);
        surf.setNormalIndices(0, stripPointIndices);
        surf.setColorIndices(0, stripColorsIndices);
        updateCoords();
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COUNT_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_FORMAT_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COORDINATE_INDEX_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COORDINATE_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COORDINATE_WRITE);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_NORMAL_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_NORMAL_WRITE);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COLOR_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COLOR_WRITE);
        surfaces = new OpenShape3D();
        surfaces.setCapability(Geometry.ALLOW_INTERSECT);
        surfaces.addGeometry(surf);
        updateColors();
        outGroup.addChild(surfaces);
        outObj.addNode(outGroup);
        outObj.setExtents(inField.getPreferredExtents());
    }

    private void updateCoords()
    {
        float[] radii = new float[(int)inField.getNNodes()];
        DataArray rDA = inField.getComponent(parameters.get(SCALE).getComponentName());
        if (rDA != null) {
            float[] inRadii = rDA.getVectorNorms().getData();
            for (int i = 0; i < inRadii.length; i++) 
                radii[i] = parameters.get(SCALE).getValue() * inRadii[i];
        }
        else 
            Arrays.fill(radii, .1f);
        tubeGeom = tubeGeometry(polylines, inCoords, radii, 
                                parameters.get(SCALE).getValue(), resolution);
        surf.setCoordinates(0, tubeGeom[0]);
        surf.setNormals(0, tubeGeom[1]);
    }

    private void updateColors()
    {
        app = new OpenAppearance();
        app.setColoringAttributes(new ColoringAttributes(.9f, .9f, .9f, ColoringAttributes.SHADE_GOURAUD));
        if (parameters.get(BACKGROUND)) {
            byte[]bgr  = new byte[4];
            for (int i = 0; i < 4; i++) 
                bgr[i] = (byte)(255 * bgrF[i]);
            if (colors == null  || colors.length != 4 * (int)inField.getNNodes())
                colors = new byte[4 * (int)inField.getNNodes()];
            for (int i = 0; i < colors.length; i += 4)
                System.arraycopy(bgr, 0, colors, i, 4);
            surf.setColors(0, colors);
            app.setMaterial(null);
            app.setPolygonAttributes(new PolygonAttributes(
                    PolygonAttributes.POLYGON_FILL,
                    PolygonAttributes.CULL_BACK, 0.f, true));
            
        } else {
            OpenMaterial mat = new OpenMaterial();
            mat.setDiffuseColor(renderingParams.getDiffuseColor());
            mat.setShininess(15.f);
            mat.setColorTarget(OpenMaterial.AMBIENT_AND_DIFFUSE);
            app.setMaterial(mat);
            app.setPolygonAttributes(new PolygonAttributes(
                    PolygonAttributes.POLYGON_FILL,
                    PolygonAttributes.CULL_NONE, 0.f, true));
            colors = ColorMapper.map(inField, dataMappingParams, 0, 
                                     (int)inField.getNNodes(), 
                                     dataMappingParams.getDefaultColor(), colors);
            surf.setColors(0, colors);
        }
        surfaces.setAppearance(app);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return TubesShared.createDefaultParameters();
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null && 
            ((VNField) getInputFirstValue("inField")).getField() != null) {
            ignoreGUI = true;
            inField = ((VNField) getInputFirstValue("inField")).getField();
            parameters.get(SCALE).setContainerSchema(inField.getSchema());
            dataMappingParams.getColorMap0().getComponentRange().setContainerSchema(inField.getSchema());
            dataMappingParams.getColorMap1().getComponentRange().setContainerSchema(inField.getSchema());
            
            if (inField instanceof IrregularField) {
                polylines.clear();
                for (CellSet cellSet : ((IrregularField) inField).getCellSets()) {
                    CellArray seg = cellSet.getCellArray(CellType.SEGMENT);
                    if (seg == null)
                        continue;
                    if (seg instanceof PolystripCellArray) {
                        PolystripCellArray polySeg = (PolystripCellArray)seg;
                        for (int[] poly : polySeg.getPolystrips())
                            polylines.add(poly);
                        if (polySeg.getNonPolylineNodes()!= null)
                            for (int i = 0; i < polySeg.getNonPolylineNodes().length; i += 2)
                                polylines.add(new int[]{polySeg.getNonPolylineNodes()[i], 
                                                        polySeg.getNonPolylineNodes()[i + 1]});
                    }
                    else {
                       for (int i = 0; i < seg.getNodes().length; i += 2)
                                polylines.add(new int[]{seg.getNodes()[i], 
                                                        seg.getNodes()[i + 1]}); 
                    }
                }
                inCoords = inField.getCurrentCoords().getData();
            } else if (inField instanceof RegularField) {
                polylines.clear();
                int[] poly = new int[(int) inField.getNNodes()];
                for (int i = 0; i < poly.length; i++)
                    poly[i] = i;
                polylines.add(poly);
                if (inField.hasCoords())
                    inCoords = inField.getCurrentCoords().getData();
                else
                    inCoords = ((RegularField) inField).getCoordsFromAffine().getData();
            } else
                return;
            computeUI.setMaxSmoothness(Math.max(10, Math.min(100,(int)(300000f / inField.getNNodes()))));
            ext = inField.getPreferredExtents();
            createTubes();
            ignoreGUI = false;
            
        }
    }
}
