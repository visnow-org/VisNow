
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

    protected int nverts = 0;
    protected final Vector<int[]> polylines = new Vector<>();
    protected float[] inCoords = null; 
    protected float[][] ext = null;
    
    protected DataArray colorData;
    
    protected OpenBranchGroup outGroup = null;
    protected int nRibbonStrips, nRibbonsVerts, nind, ncol;
    protected int[] stripColorsIndices = null;
    protected int[] stripPointIndices = null;
    protected int[] stripCounts = null;
    protected float[][] ribbonGeoms = null;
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
        nverts = (int)inField.getNNodes();
        if (polylines.isEmpty())
            return;
        
        if (outGroup != null)
            outGroup.detach();
        outGroup = new OpenBranchGroup();
        
        nRibbonStrips = polylines.size();
        nRibbonsVerts = 2 * nverts;
        ncol = nverts;
        nind = nRibbonsVerts;
        
        stripCounts = new int[nRibbonStrips];
        ribbonGeoms = new float[3][3 * (int)inField.getNNodes()];
        
        for (int i = 0, l = 0; i < polylines.size(); i++) {
            int[] polyline = polylines.get(i);
            stripCounts[i] = 2 * polyline.length;
            float[][] ribbonGeom = ribbonVects(polyline, inCoords);
            for (int j = 0; j < ribbonGeom.length; j++) {
                System.arraycopy(ribbonGeom[j], 0, ribbonGeoms[j], l, 3 * polyline.length);
            }
            l += 3 * polyline.length;
        }
        
        stripPointIndices =  new int[nind];
        stripColorsIndices = new int[nind];
        
        for (int i = 0; i < nind; i++) {
            stripPointIndices[i] = i;
            stripColorsIndices[i] = i / 2;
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
        
        float[] ribbonCoords =  new float[3 * nRibbonsVerts];
        float[] ribbonNormals = new float[3 * nRibbonsVerts];
        for (int i = 0, l = 0; i < nverts; i++, l += 3) {
            for (int j = 0; j < 3; j++, l++) {
                ribbonCoords[l] =     inCoords[3 * i + j] + radii[i] * ribbonGeoms[1][3 * i + j];
                ribbonCoords[l + 3] = inCoords[3 * i + j] - radii[i] * ribbonGeoms[1][3 * i + j];
                ribbonNormals[l] = ribbonNormals[l + 3] = ribbonGeoms[2][3 * i + j];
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
                    }
                    if (seg.getNodes() != null)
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
