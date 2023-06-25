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

package org.visnow.vn.lib.basic.mappers.SegmentedSurfaces;

import java.util.Arrays;
import org.apache.log4j.Logger;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.gui.events.FloatValueModificationEvent;
import static org.visnow.vn.lib.basic.mappers.SegmentedSurfaces.SegmentedSurfacesShared.*;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.field.SmoothTriangulation;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University, Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public class SegmentedSurfaces extends OutFieldVisualizationModule
{
    
    private static final Logger LOGGER = Logger.getLogger(SegmentedSurfaces.class);
    
    /**
     *
     * inField - a 3D field to create isosurface; currently only regular 3D fields are accepted. at
     * least one scalar data component must be present.
     */
    /**
     * outField - isosurface field will be created by update method - can be void, can contain no
     * node data (geometry only)
     *
     */
    protected RegularField inField;
    protected RegularField lastInField = null;
    protected String lastMap = "";
    protected DataArray segmentationData;
    protected GUI computeUI = null;
    protected boolean fromGUI = false;
    protected boolean ignoreGUI = false;
    protected SurfacesCompute surfaces = null;
    protected SmoothTriangulation smoother = new SmoothTriangulation();
    protected String[] names = null;
    protected float[] volumes = null;

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    
    public SegmentedSurfaces()
    {
        outObj.setName("segmented surfaces");
        parameters.addParameterChangelistener((name) -> {
            if (ignoreGUI)
                return;
            fromGUI = true;
            switch (name) {
            case DOWNSIZE_STRING:
                startAction();
                break;
            case LOW_STRING:
                startAction();
                break;
            case UP_STRING:
                startAction();
                break;
            case SMOOTH_STEPS_STRING:
                startAction();
                break;
            }
        });
        parameters.get(MAP_COMPONENT).addChangeListener(evt -> {
            if (!ignoreGUI)
                startAction();
        });
        SwingInstancer.swingRunAndWait(() -> computeUI = new GUI());
        computeUI.setParams(parameters);
        ui.addComputeGUI(computeUI);
        setPanel(ui);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
       return SegmentedSurfacesShared.createDefaultParameters();
    }

    public void update()
    {
        String map = parameters.get(MAP_COMPONENT).getComponentName();
        if (inField != lastInField || !map.equals(lastMap) || fromGUI) {
            lastInField = inField;
            lastMap = map;
            if (surfaces != null)
                surfaces.clearFloatValueModificationListener();
            surfaces = new SurfacesCompute(inField, null, parameters);
            surfaces.addFloatValueModificationListener((FloatValueModificationEvent e) -> {
                setProgress(e.getVal());
            });
            surfaces.updateSurfaces();
        }
        int[] nSurfNodes = surfaces.getNNodes();
        int[] nSurfTriangles = surfaces.getNTriangles();
        float[][] surfCoords = surfaces.getCoords();
        float[][] surfNormals = surfaces.getNormals();
        int[][] surfTriangles = surfaces.getTriangles();
        float[][] outCoords = new float[surfCoords.length][];
        if (parameters.get(SMOOTH_STEPS) > 0)
            for (int i = 0; i < surfCoords.length; i++) {
                if (surfCoords[i] == null || surfTriangles[i] == null)
                    continue;
                smoother.setGeometry(surfCoords[i], surfNormals[i], surfTriangles[i]);
                outCoords[i] = smoother.smoothCoords(parameters.get(SMOOTH_STEPS), .3f);
                surfNormals[i] = smoother.smoothNormals(parameters.get(SMOOTH_STEPS), .3f);
            }
        else
            System.arraycopy(surfCoords, 0, outCoords, 0, outCoords.length);

        int nNodes = 0;
        for (int i = 0; i < nSurfNodes.length; i++)
            nNodes += nSurfNodes[i];
        float[] coords = new float[3 * nNodes];
        float[] normals = new float[3 * nNodes];
        for (int i = 0, k = 0; i < nSurfNodes.length; i++)
            if (surfCoords[i] != null && surfTriangles[i] != null) {
                System.arraycopy(outCoords[i], 0, coords, k, surfCoords[i].length);
                System.arraycopy(surfNormals[i], 0, normals, k, surfCoords[i].length);
                k += surfCoords[i].length;
            }
        
        if(nNodes <= 0) {
            outIrregularField = null;
            setOutputValue("surfacesField", null);
        }
        else {
            outIrregularField = new IrregularField(nNodes);
            outIrregularField.setCoords(new FloatLargeArray(coords), 0);
            outIrregularField.setNormals(new FloatLargeArray(normals));

            short[] sets = new short[nNodes];
            for (int n = 0, k = 0, p = 0; n < nSurfNodes.length; n++) {
                for (int i = 0; i < nSurfNodes[n]; i++, k++)
                    sets[k] = (short) n;
                CellSet cellSet = new CellSet(names[n]);
                if (nSurfNodes[n] == 0)
                    continue;
                byte[] orientations = new byte[nSurfTriangles[n]];
                for (int i = 0; i < orientations.length; i++)
                    orientations[i] = 1;
                int[] nodes = new int[surfTriangles[n].length];
                for (int i = 0; i < nodes.length; i++)
                    nodes[i] = surfTriangles[n][i] + p;
                p += nSurfNodes[n];
                CellArray triangleArray = new CellArray(CellType.TRIANGLE, nodes, orientations, null);
                cellSet.setCellArray(triangleArray);
                cellSet.setBoundaryCellArray(triangleArray);
                outIrregularField.addCellSet(cellSet);
            }

            DataArray da = DataArray.create(sets, 1, "sets");
            outIrregularField.addComponent(da);
            outIrregularField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());
            setOutputValue("surfacesField", new VNIrregularField(outIrregularField));
        }
        outField = outIrregularField;
        prepareOutputGeometry();
        show();
    }

    public void setObjectData(DataArray da)
    {
        CategoryDescription[] descriptions = da.getSchema().getItems();
        int nSets = descriptions.length;
        this.names = new String[nSets];
        int[] indices = new int[nSets];
        long[] counts = new long[nSets];
        for (int i = 0; i < nSets; i++) {
            names[i] = descriptions[i].name;
            indices[i] = descriptions[i].value;
        }
        LargeArray data = da.getRawArray();
        for (long i = 0; i < data.length(); i++) {
            int k = indices[data.getInt(i)] - 1;
            if (k >= 0)
               counts[k] += 1;
        }
        float[][] affine = inField.getAffine();
        float elementaryCellVolume
            = affine[0][0] * affine[1][1] * affine[2][2] + 
              affine[0][1] * affine[1][2] * affine[2][0] + 
              affine[0][2] * affine[1][0] * affine[2][1] -
              affine[2][0] * affine[1][1] * affine[0][2] - 
              affine[2][1] * affine[1][2] * affine[0][0] - 
              affine[2][2] * affine[1][0] * affine[0][1];
        Object[][] volumeData = new Object[this.names.length][2];
        for (int i = 0; i < volumeData.length; i++) {
            volumeData[i][0] = this.names[i];
            volumeData[i][1] = elementaryCellVolume * counts[i];
        }
        computeUI.setVolumeTableContent(volumeData);
    }
    

    @Override
    public void onActive()
    {
        if (!fromGUI && getInputFirstValue("inField") != null) {
            ignoreGUI = true;
            VNRegularField input = ((VNRegularField) getInputFirstValue("inField"));
            if (input.getField() == null)
                return;
            if (inField == null || inField != input.getField()) {
                inField = input.getField();
                parameters.get(MAP_COMPONENT).setContainer(inField);
                System.arraycopy(inField.getDims(), 0, parameters.get(UP), 0, 3);
                int[] downsizes = parameters.get(DOWNSIZE);
                for (int i = 0; i < 3; i++)
                    downsizes[i] = (inField.getDims()[i] + 127) / 128;
                computeUI.setInField(inField);
            }
            ignoreGUI = false;
        }
        if (inField != null && parameters.get(MAP_COMPONENT).getComponentName() != null) {
            segmentationData = inField.getComponent(parameters.get(MAP_COMPONENT).getComponentName());
            setObjectData(segmentationData);
            update();
        }
        fromGUI = false;
    }
}
