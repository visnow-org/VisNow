
//<editor-fold defaultstate="collapsed" desc=" license ">
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
//</editor-fold>



package org.visnow.vn.lib.basic.mappers.Ribbons;

import java.util.Arrays;
import java.util.Vector;
import org.jogamp.java3d.ColoringAttributes;
import org.jogamp.java3d.Geometry;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedGeometryStripArray;
import org.jogamp.java3d.IndexedTriangleStripArray;
import org.jogamp.java3d.PolygonAttributes;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PolystripCellArray;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.geometries.objects.ColormapLegend;
import org.visnow.vn.geometries.objects.generics.OpenAppearance;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.objects.generics.OpenMaterial;
import org.visnow.vn.geometries.objects.generics.OpenShape3D;
import org.visnow.vn.geometries.utils.ColorMapper;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEvent;
import static org.visnow.vn.lib.basic.mappers.Ribbons.RibbonsShared.*;
import static org.visnow.vn.lib.utils.GeometryUtils.PolystripGeometryAlgorithms.ribbonVects;

/**
 * @know
 *
 * 
 */
public class  Ribbons extends OutFieldVisualizationModule
    {
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field inField = null;
    private boolean cross = false;

    protected int nAxisVerts = 0;
    protected final Vector<int[]> polylines = new Vector<>();
    protected final Vector<float[][]> ribbonGeoms = new Vector<>();
    protected float[] inCoords = null; 
    protected float[][] ext = null;
    
    protected DataArray colorData;
    
    protected OpenBranchGroup outGroup = null;
    protected int nRibbonStrips, nRibbonsVerts, nind, ncol;
    protected int[] stripColorsIndices = null;
    protected int[] stripPointIndices = null;
    protected int[] stripCounts = null;
    protected byte[] colors = null;
    protected IndexedGeometryStripArray surf;
    protected OpenAppearance app;
    protected OpenShape3D surfaces;
    protected ColormapLegend colormapLegend = outObj.getColormapLegend();

    protected GUI computeUI =    null;
    protected boolean fromGUI =  false;
    protected boolean ignoreGUI = false;


    public Ribbons()
    {
        parameters.get(SCALE).setScaleTo(.01f);
        parameters.get(SCALE).addChangeListener(evt -> {
            if (!ignoreGUI)
                updateCoords();
        });
        
        parameters.addParameterChangelistener((String name) -> {
            if (ignoreGUI)
                return;
            cross = parameters.get(CROSS_RIBBON);
            if (name.equals(CROSS_RIBBON_STRING))
                createRibbons();
        });
        dataMappingParams.addRenderEventListener((RenderEvent e) -> {
            if (surf != null && surfaces != null) {
                updateColors();
                colormapLegend.getParams().setColorMapLookup(dataMappingParams.getColorMap0().getARGBColorTable());
            }
        });
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            setPanel(computeUI);
            computeUI.setParameters(parameters, dataMappingParams, renderingParams);
        });

        colormapLegend.setParams(dataMappingParams.getColormapLegendParameters());
        outObj.addGeometry2D(colormapLegend);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
       return RibbonsShared.createDefaultParameters();
    }
    
    public void createRibbons()
    {
        nAxisVerts = 0;
        if (polylines.isEmpty())
            return;
        
        if (outGroup != null)
            outGroup.detach();
        outGroup = new OpenBranchGroup();
        
        for (int[] polyline : polylines)
            nAxisVerts += polyline.length;
        
        if (cross) {
            nRibbonStrips = 2 * polylines.size();
            nRibbonsVerts = 4 * nAxisVerts;
        }
        else {
            nRibbonStrips = polylines.size();
            nRibbonsVerts = 2 * nAxisVerts;
        }
        
        ncol = (int)inField.getNNodes();
        nind = nRibbonsVerts;
        
        stripCounts = new int[nRibbonStrips];
        ribbonGeoms.clear();
        stripPointIndices =  new int[nind];
        stripColorsIndices = new int[nind];
        
        for (int i = 0, k = 0, l = 0; i < polylines.size(); i++) {
            int[] polyline = polylines.get(i);
            if (cross)
                stripCounts[2 * i] = stripCounts[2 * i + 1] = 2 * polyline.length;
            else
                stripCounts[i] = 2 * polyline.length;
            ribbonGeoms.add(ribbonVects(polyline, inCoords));
            l += 3 * polyline.length;
            for (int j = 0; j < polyline.length; j++, k++) 
                stripColorsIndices[k] = 
                stripColorsIndices[k + 1] = polyline[j];
            if (cross)
                for (int j = 0; j < polyline.length; j++, k++) 
                    stripColorsIndices[k] = 
                    stripColorsIndices[k + 1] = polyline[j];
                
        }        
        
        for (int i = 0; i < nind; i++) {
            stripPointIndices[i] = i;
        }
        
        surf = new IndexedTriangleStripArray(nRibbonsVerts,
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
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COORDINATE_INDEX_WRITE);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COORDINATE_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COORDINATE_WRITE);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_NORMAL_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_NORMAL_WRITE);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COLOR_INDEX_READ);
        surf.setCapability(IndexedGeometryStripArray.ALLOW_COLOR_INDEX_WRITE);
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
            Arrays.fill(radii, parameters.get(SCALE).getValue());
        int l = 0;
        float[] ribbonCoords =  new float[3 * nRibbonsVerts];
        float[] ribbonNormals = new float[3 * nRibbonsVerts];
        for (int iPoly = 0; iPoly < polylines.size(); iPoly++) {
            int[] polyline = polylines.get(iPoly);
            float[][] ribbonGeom = ribbonGeoms.get(iPoly);
            for (int i = 0; i < polyline.length; i++, l +=2 ) {
                int k = polyline[i]; 
                for (int j = 0; j < 3; j++) 
                try {
                    ribbonCoords[3 * l + j] =      inCoords[3 * k + j] - radii[k] * ribbonGeom[1][3 * i + j];
                    ribbonNormals[3 * l + j] =     ribbonGeom[2][3 * i + j];
                    ribbonCoords[3 * l + 3 + j] =  inCoords[3 * k + j] + radii[k] * ribbonGeom[1][3 * i + j];
                    ribbonNormals[3 * l + 3 + j] = ribbonGeom[2][3 * i + j];
                }
                catch (Exception ex) {
                    System.out.printf("&3d %3d %4d %4d%n", i, l, 3 * i + j, ribbonCoords.length);
                }
            }
        }        
        if (cross) {
            for (int iPoly = 0; iPoly < polylines.size(); iPoly++) {
                int[] polyline = polylines.get(iPoly);
                float[][] ribbonGeom = ribbonGeoms.get(iPoly);
                for (int i = 0; i < polyline.length; i++, l +=2) {
                    int k = polyline[i]; 
                    for (int j = 0; j < 3; j++) 
                    try {
                        ribbonCoords[3 * l + j]      = inCoords[3 * k + j] - radii[k] * ribbonGeom[2][3 * i + j];
                        ribbonNormals[3 * l + j]     = ribbonGeom[1][3 * i + j];
                        ribbonCoords[3 * l + 3 + j]  = inCoords[3 * k + j] + radii[k] * ribbonGeom[2][3 * i + j];
                        ribbonNormals[3 * l + 3 + j] = ribbonGeom[1][3 * i + j];
                    }
                    catch (Exception ex) {
                        System.out.printf("&3d %3d %4d %4d%n", i, l, 3 * i + j, ribbonCoords.length);
                    }
                }

            }
        }
        surf.setCoordinates(0, ribbonCoords);
        surf.setNormals(0, ribbonNormals);
    }

    private void updateColors()
    {
        app = new OpenAppearance();
        app.setColoringAttributes(new ColoringAttributes(.5f, .5f, .5f, ColoringAttributes.SHADE_GOURAUD));
        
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
        surfaces.setAppearance(app);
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
                        for (int[] poly : ((PolystripCellArray) seg).getPolystrips())
                            polylines.add(poly);
                        int[] auxNodes = ((PolystripCellArray) seg).getNonPolylineNodes();
                        for (int i = 0; i < auxNodes.length; i += 2)
                            polylines.add(new int[]{auxNodes[i], auxNodes[i + 1]});
                    }
                    else if (seg.getNodes() != null)
                        for (int i = 0; i < seg.getNodes().length; i += 2)
                            polylines.add(new int[]{seg.getNodes()[i], seg.getNodes()[i + 1]});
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
            
            ext = inField.getPreferredExtents();
            createRibbons();
            ignoreGUI = false;
            
        }
    }

}
