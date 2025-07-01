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

package org.visnow.vn.lib.basic.testdata.TestLineMesh;

import java.util.Vector;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.IntLargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.PolystripCellArray;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.lib.basic.testdata.TestLineMesh.TestLineMeshShared.MESH_SIZE;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class TestLineMesh extends OutFieldVisualizationModule
{

    protected GUI computeUI = null;
    protected boolean fromUI = false;
    public static OutputEgg[] outputEggs = null;

    /**
     * Creates a new instance of TestGeometryObject
     */
    public TestLineMesh()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                ui.addComputeGUI(computeUI);
                setPanel(ui);
                computeUI.setParameters(parameters);
            }
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(MESH_SIZE, 60),};
    }

    @Override
    public boolean isGenerator()
    {
        return true;
    }

    public void createLineMesh(Parameters p)
    {
        int level = (int) (sqrt((int)p.get(MESH_SIZE)));
        if (level < 2)
            level = 2;
        
        int nPoints = 2 + 2 * (level - 1) * level;  // north/south poles and regular grid
        
        outIrregularField = new IrregularField(nPoints);
        float[]  coords = new float[3 * nPoints];
        
        int nParallelCells   = (level - 1) * 2 * level;
        int nMeridianCells   = 2 * level * level;
        int nSegments = nParallelCells + nMeridianCells;
        
        float[] data =  new float[nPoints];
        float[] data1 =  new float[nPoints];
        
        
        Vector<int[]> polylines  = new Vector<>();
        int[] cellDataIndices =    new int[nSegments];
        for (int i = 0; i < cellDataIndices.length; i++) 
            cellDataIndices[i] = i;
        float[] cellData =  new float[nSegments];
        float[] cellData1 = new float[nSegments];
        
        float[] northPole  = new float[] {0, 0, 1};
        float[] southPole  = new float[] {0, 0, -1};
        System.arraycopy(northPole, 0, coords, 0, 3);
        data[0] = 1;
        data[1] = 0;
        System.arraycopy(southPole, 0, coords, coords.length - 3, 3);
        data[nPoints - 1] = 1;
        data1[nPoints - 1] = 0;
        
        double d = PI / level;
        int l = 0;
        for (int i = 1, k = 1; i < level; i++, l++) {   // coords, node data and parallels
            float cosPsi = (float) cos(i * d);
            float sinPsi = (float) sin(i * d);
            int[] poly = new int[2 * level + 1];
            for (int j = 0; j < 2 * level; j++, k++, l++) {
                data[k] = cosPsi;
                data1[k] = sinPsi * (float) cos(4 * j * d);
                coords[3 * k] =      (float) (sinPsi * cos(j * d));
                coords[3 * k + 1] =  (float) (sinPsi * sin(j * d));
                coords[3 * k + 2] =  cosPsi;
                poly[j] = 1 + (i - 1) * 2 * level + j;
                cellData[l] =  cosPsi;
                cellData1[l] = (float) cos(6 * j * d);
            }
            poly[2 * level] = poly[0];
            polylines.add(poly);
        }
        l = nParallelCells;
        for (int i = 0; i < 2 * level; i++) {
            int[] poly  = new int[level + 1];
            poly[0] = 0;
            cellData[l] = cellData1[l] = (float) cos(6 * i * d);
            l += 1;
            for (int j = 1; j < level; j++, l++) {
                poly[j] = (j - 1) * 2 * level + i + 1;
                cellData[l] = cellData1[l] = (float) cos(6 * i * d);
            }
            poly[level] = nPoints - 1;
            polylines.add(poly);
        }
        
        outIrregularField.setCurrentCoords(new FloatLargeArray(coords));
        PolystripCellArray ca = new PolystripCellArray(CellType.SEGMENT, polylines, null, cellDataIndices);
        ca.setDataIndices(cellDataIndices);
        CellSet cs = new CellSet();
        cs.setCellArray(ca);
        cs.addComponent(DataArray.create(cellData, 1, "c"));
        cs.addComponent(DataArray.create(cellData1, 1, "c1"));
        cs.generateDisplayData(outIrregularField.getCurrentCoords());
        FloatLargeArray v = new FloatLargeArray(coords.length);
        for (int i = 0; i < v.length(); i++)
            v.setFloat(i, coords[i] / (2 + coords[i]));
        IntLargeArray index = new IntLargeArray(nPoints);
        for (int i = 0; i < nPoints; i++) 
            index.setInt(i, i);
        outIrregularField.addCellSet(cs);
        outIrregularField.addComponent(DataArray.create(index, 1, "index"));
        outIrregularField.addComponent(DataArray.create(data, 1, "z"));
        outIrregularField.addComponent(DataArray.create(data1, 1, "z2"));
        outIrregularField.addComponent(DataArray.create(v, 3, "v"));
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {
        Parameters p;
        synchronized (parameters) {
            p = parameters.getReadOnlyClone();
        }
        notifyGUIs(p, false, false);

        createLineMesh(p);
        setOutputValue("outField", new VNIrregularField(outIrregularField));
        outField = outIrregularField;
        outField.setName("Test line mesh");
        prepareOutputGeometry();
        show();
    }
}
