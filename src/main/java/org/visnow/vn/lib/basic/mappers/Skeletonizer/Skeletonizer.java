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

package org.visnow.vn.lib.basic.mappers.Skeletonizer;

import java.util.Vector;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.PolystripCellArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickType;
import org.visnow.vn.gui.events.FloatValueModificationEvent;
import org.visnow.vn.gui.events.FloatValueModificationListener;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Skeletonizer extends OutFieldVisualizationModule
{

    /**
     * Creates a new instance of CreateGrid
     */
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected SkeletonCompute skeletonCompute = null;
    protected GUI computeUI;
    protected RegularField lastInField = null;
    protected RegularField inField;
    protected RegularField mapField;
    protected RegularField segmentField;
    protected SkeletonizerParams params;
    protected float[] crds;
    protected short[] rData;
    protected int nPolys;
    protected int[] polylines;
    protected int pickedNode = -1;
    protected int[][] startPoints = null;
    protected FloatValueModificationListener progressListener
        = (FloatValueModificationEvent e) -> {
            setProgress(e.getVal());
    };

    protected Pick3DListener pick3DListener = new Pick3DListener(PickType.POINT)
    {
        @Override
        public void handlePick3D(Pick3DEvent e)
        {
            float[] x = e.getPoint();
            if (x == null || outIrregularField == null || polylines == null)
                return;
            int k = -1;
            float fmin = Float.MAX_VALUE;
            float[] coords = outIrregularField.getCurrentCoords() == null ? null : outIrregularField.getCurrentCoords().getData();
            for (int i = 0; i < coords.length; i += 3) {
                float f = (coords[i] - x[0]) * (coords[i] - x[0]) +
                    (coords[i + 1] - x[1]) * (coords[i + 1] - x[1]) +
                    (coords[i + 2] - x[2]) * (coords[i + 2] - x[2]);
                if (f < fmin) {
                    fmin = f;
                    k = i / 3;
                }
            }
            if (k >= 0) {
                pickedNode = k;
                params.setRecompute(SkeletonizerParams.SELECT);
                startAction();
            }
        }
    };

    public Skeletonizer()
    {
        parameters = params = new SkeletonizerParams();
        params.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                if (params.isRecompute() > 0)
                    startAction();
                else
                    show();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            public void run()
            {
                computeUI = new GUI();
            }
        });
        computeUI.setParams(params);
        ui.addComputeGUI(computeUI);
        outObj.setName("skeletonizer");
        setPanel(ui);
    }

    @Override
    public Pick3DListener getPick3DListener()
    {
        return pick3DListener;
    }

    public void onActive()
    {
        if (getInputFirstValue("inField") == null)
            return;
        inField = ((VNRegularField) getInputFirstValue("inField")).getField();
        if (inField == null)
            return;
        if (getInputFirstValue("start points") != null && 
            ((VNField)getInputFirstValue("start points")).getField() != null) {
            Field startPointsField = ((VNField)getInputFirstValue("start points")).getField();
            startPoints = new int[(int)startPointsField.getNNodes()][3];
            float[] c = startPointsField.getCurrentCoords().getData();
            for (int i = 0, k = 0; i < startPointsField.getNNodes(); i++) 
                for (int j = 0; j < 3; j++, k++) 
                    startPoints[i][j] = (int)c[k];
        }
        if (inField != lastInField) {
            lastInField = inField;
            if (skeletonCompute != null)
                skeletonCompute.clearFloatValueModificationListener();
            if (inField.getDims().length == 2)
                skeletonCompute = new Compute2D(inField, params);
            else
                skeletonCompute = new Compute3D(inField, params);
            skeletonCompute.addFloatValueModificationListener(progressListener);
            skeletonCompute.addActivityListener(computeUI.getActivityListener());
            computeUI.setInfield(inField);
            params.setRecompute(SkeletonizerParams.SKELETONIZE);
            return;
        }
        if (inField == null)
            return;
        if (params.isRecompute() == SkeletonizerParams.SKELETONIZE) {
//            skeletonCompute.setInitDiameter(params.getMinCenterDepth());
            skeletonCompute.updateSkeleton();
            mapField = inField.cloneShallow();
            mapField.removeComponents();
            mapField.addComponent(DataArray.create(skeletonCompute.getOutd(), 1, "distance map"));
            mapField.addComponent(DataArray.create(skeletonCompute.getOutd2(), 1, "skeleton map"));
            setOutputValue("mapField", new VNRegularField(mapField));
        }
        if (params.isRecompute() >= SkeletonizerParams.MIN_LENGTH) {
            nPolys = 0;
            int[] activeSets = params.getSets();
            if (activeSets == null || activeSets.length < 1)
                activeSets = new int[]{2};
            int[][] nNodes = skeletonCompute.getNNodes();
            if (nNodes == null)
                return;
            float[][][] coords = skeletonCompute.getCoords();
            short[][][] radii =   skeletonCompute.getRadiiData();
            int[][] endSegments = skeletonCompute.getEndSegments();
            int[][] endNodes    = skeletonCompute.getEndNodes();
            int[][] startNodes  = new int[endSegments.length][];
            int[][] resEndNodes    = new int[endSegments.length][];
            for (int i = 0; i < resEndNodes.length; i++) {
                startNodes[i]     = new int[endNodes[i].length];
                resEndNodes[i]    = new int[endNodes[i].length];
                for (int j = 0; j < resEndNodes[i].length; j++) 
                    resEndNodes[i][j] = startNodes[i][j] = -1;
            }
            double r = Math.log10(coords.length);
            int rr = (int)Math.pow(10, Math.ceil(r));
            int nVerts = 0, nCells = 0, nMax = 0;
            for (int iSet = 0; iSet < activeSets.length; iSet++) {
                int nSet = activeSets[iSet] - 2;
                if (nSet > nMax)
                    nMax = nSet;
                if (nNodes[nSet] == null || nNodes[nSet].length < 1)
                    continue;
                int cNPolys = nNodes[nSet].length;
                for (int iPoly = 0; iPoly < cNPolys; iPoly++)
                    if (nNodes[nSet][iPoly] >= params.getMinSegLen()) {
                        startNodes[nSet][iPoly] = nVerts;
                        if (endSegments[nSet][iPoly] != -1 && startNodes[nSet][endSegments[nSet][iPoly]] != -1) {
                            resEndNodes[nSet][iPoly] = startNodes[nSet][endSegments[nSet][iPoly]] + endNodes[nSet][iPoly];
                            nCells += 1;
                        }
                        nVerts += nNodes[nSet][iPoly];
                        nCells += nNodes[nSet][iPoly] - 1;
                        nPolys += 1;
                    }
            }
            int[] indices = new int[nVerts];
            polylines = new int[nPolys + 1];
            polylines[0] = 0;
            if (nVerts == 0)
                return;
            crds = new float[3 * nVerts];
            params.setRecompute(0);
            int[] cells = new int[2 * nCells];
            rData = new short[nVerts];
            Vector<int[]> outPolylines = new Vector<>();
            for (int iSet = 0, k = 0, l = 0, m = 0, p = 1; iSet < activeSets.length; iSet++) {
                int nSet = activeSets[iSet] - 2;
                if (nNodes[nSet] == null || nNodes[nSet].length < 1)
                    continue;
                int cNPolys = nNodes[nSet].length;
                for (int iPoly = 0; iPoly < cNPolys; iPoly++) {
                    if (nNodes[nSet][iPoly] < params.getMinSegLen())
                        continue;
                    int nverts = nNodes[nSet][iPoly];
                    if (resEndNodes[nSet][iPoly] != -1)
                        nverts += 1;
                    int[] poly = new int[nverts];
                    System.arraycopy(radii[nSet][iPoly], 0, rData, m, nNodes[nSet][iPoly]);
                    System.arraycopy(coords[nSet][iPoly], 0, crds, k, coords[nSet][iPoly].length);
                    k += coords[nSet][iPoly].length;
                    polylines[p] = polylines[p - 1] + nNodes[nSet][iPoly];
                    for (int i = 0; i < nNodes[nSet][iPoly]; i++, l++) 
                        poly[i] = m + i;
                    if (resEndNodes[nSet][iPoly] != -1)
                        poly[nNodes[nSet][iPoly]] = resEndNodes[nSet][iPoly]; 
                    for (int i = m; i < m + nNodes[nSet][iPoly]; i++) 
                        indices[i] = rr * nSet + iPoly;
                    m += nNodes[nSet][iPoly];
                    outPolylines.add(poly);
                }
            }
            
            byte[] edgeOrientations = new byte[nCells];
            for (int i = 0; i < edgeOrientations.length; i++)
                edgeOrientations[i] = 1;
            outIrregularField = new IrregularField(nVerts);
            outIrregularField.setCurrentCoords(new FloatLargeArray(crds));
            CellSet cellSet = new CellSet(inField.getName() + "skeleton");
            outIrregularField.addComponent(DataArray.create(rData, 1, "radii"));
            outIrregularField.addComponent(DataArray.create(indices, 1, "indices"));
            PolystripCellArray skeletonSegments = new PolystripCellArray(CellType.SEGMENT, outPolylines, edgeOrientations, null);
            cellSet.setBoundaryCellArray(skeletonSegments);
            cellSet.setCellArray(skeletonSegments);
            outIrregularField.addCellSet(cellSet);
            int[] polyIndex  = new int[nVerts];
            for (int i = 0; i < outPolylines.size(); i++) {
                int[] poly = outPolylines.get(i);
                for (int j : poly) {
                    polyIndex[j]  = i;
                }
            }
            outIrregularField.addComponent(DataArray.create(polyIndex, 1, "polyline"));
            outIrregularField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());
            setOutputValue("outField", new VNIrregularField(outIrregularField));
            outField = outIrregularField;
            prepareOutputGeometry();
        }
        show();
        params.setRecompute(0);
    }
}
