//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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

package org.visnow.vn.lib.medical.SingleVesselAnalyser;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.cells.Cell;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.objects.RegularField3DOutline;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickType;
import org.visnow.vn.gui.events.FloatValueModificationEvent;
import org.visnow.vn.gui.events.FloatValueModificationListener;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.InterpolateToMesh;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.curves.RegularMeshExtrusion;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jscic.cells.CellType;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class SingleVesselAnalyser extends OutFieldVisualizationModule
{

    /**
     * Creates a new instance of Skeletonizer
     */
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Compute skeletonizer = null;
    protected GUI computeUI;
    protected RegularField lastInField = null;
    protected RegularField inField;
    protected RegularField straightTubeField;
    protected RegularField tubeField;
    protected IrregularField startPoints;
    protected Params params;
    protected SkeletonizerParams skeletonizerParams;
    protected float[] crds;
    protected float[] fullSegCoords = null;
    protected short[] rData;
    protected int nPolys;
    protected int[] polylines;
    protected int pickedNode = -1;
    protected float dl = 0;
    protected RegularField3DOutline tubeOutline = new RegularField3DOutline();

    protected FloatValueModificationListener progressListener
        = new FloatValueModificationListener()
        {
            @Override
            public void floatValueChanged(FloatValueModificationEvent e)
            {
                setProgress(e.getVal());
            }
        };

    protected Pick3DListener pick3DListener = new Pick3DListener(PickType.POINT)
    {
        @Override
        public void handlePick3D(Pick3DEvent e)
        {
            float[] x = e.getPoint();
            if (x == null || inField == null)
                return;
            int[] ind = inField.getIndices(x[0], x[1], x[2]);
            int[] dims = inField.getDims();
            int k = (dims[1] * ind[2] + ind[1]) * dims[0] + ind[0];
            if (k >= 0) {
                System.out.println("" + ind[0] + " " + ind[1] + " " + ind[2]);
                pickedNode = k;
                skeletonizerParams.setRecompute(SkeletonizerParams.SELECT);
                //            startAction();
            }
        }
    };

    public SingleVesselAnalyser()
    {
        parameters = params = new Params();
        params.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                skeletonizerParams.setRecompute(0);
                startAction();
            }
        });
        skeletonizerParams = params.getSkeletonizerParams();
        skeletonizerParams.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                if (skeletonizerParams.isRecompute() > 0)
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
                computeUI.setParams(params);
                ui.addComputeGUI(computeUI);
            }
        });
        outObj.setName("skeletonizer");
        setPanel(ui);
    }

    @Override
    public Pick3DListener getPick3DListener()
    {
        return pick3DListener;
    }

    private void createTubeField(float[] segCoords)
    {
        int n = segCoords.length / 3;
        float len = 0;
        float[] rlen = new float[n];
        rlen[0] = 0;
        for (int i = 1; i < n; i++) {
            float f = 0;
            for (int j = 0; j < 3; j++)
                f += (segCoords[3 * i + j] - segCoords[3 * i + j - 3]) *
                    (segCoords[3 * i + j] - segCoords[3 * i + j - 3]);
            rlen[i] = len += (float) sqrt(f);
        }
        float vl = len / (n - 1);
        dl = vl * params.getResolution() / 100.f;
        int nx = (int) (len / dl);
        int nr = (int) (params.getDiameter() * 100.f / params.getResolution()) + 1;
        System.out.println("mesh dims = {" + nr + "," + nr + "," + nx + "}");
        float[] axisCoords = new float[3 * (nx + 1)];
        int k = 0;
        for (int i = 0; i <= nx; i++) {
            while (i * dl > rlen[k])
                k += 1;
            if (i * dl == rlen[k])
                System.arraycopy(segCoords, 3 * k, axisCoords, 3 * i, 3);
            else {
                float t = (i * dl - rlen[k - 1]) / (rlen[k] - rlen[k - 1]);
                for (int j = 0; j < 3; j++)
                    axisCoords[3 * i + j] = t * segCoords[3 * k + j] + (1 - t) * segCoords[3 * k + j - 3];
            }
        }
        tubeField = RegularMeshExtrusion.extrude(axisCoords, new float[]{dl, 0, 0},
                                                 nr, params.getSmoothing());

    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null)
            return;
        inField = ((VNRegularField) getInputFirstValue("inField")).getField();
        if (inField == null)
            return;
        if (inField != lastInField) {
            lastInField = inField;
            if (skeletonizer != null)
                skeletonizer.clearFloatValueModificationListener();
            skeletonizer = new Compute(inField, skeletonizerParams);
            skeletonizer.addFloatValueModificationListener(progressListener);
            skeletonizer.addActivityListener(computeUI.getActivityListener());
            computeUI.setInfield(inField);
            skeletonizerParams.setRecompute(SkeletonizerParams.PREPARE);
            return;
        }

        if (inField == null)
            return;

        if (skeletonizerParams.isRecompute() == SkeletonizerParams.PREPARE) {
            skeletonizer.prepareData();
            fullSegCoords = null;
            return;
        }

        if (skeletonizerParams.isRecompute() == SkeletonizerParams.SKELETONIZE) {
            skeletonizer.updateSkeleton();
            fullSegCoords = null;
        }

        if (skeletonizerParams.isRecompute() >= SkeletonizerParams.MIN_LENGTH) {
            nPolys = 0;
            int[] nNodes = skeletonizer.getNNodes();
            if (nNodes == null)
                return;
            float[][] coords = skeletonizer.getCoords();
            short[][] radii = skeletonizer.getRadiiData();
            int nVerts = 0, nCells = 0, nMax = 0;
            int cNPolys = nNodes.length;
            for (int iPoly = 0; iPoly < cNPolys; iPoly++)
                if (nNodes[iPoly] >= skeletonizerParams.getMinSegLen()) {
                    nVerts += nNodes[iPoly];
                    nCells += nNodes[iPoly] - 1;
                    nPolys += 1;
                }
            polylines = new int[nPolys + 1];
            polylines[0] = 0;
            if (nVerts == 0)
                return;
            crds = new float[3 * nVerts];
            int[] cells = new int[2 * nCells];
            rData = new short[nVerts];
            for (int iPoly = 0, k = 0, l = 0, m = 0, p = 1; iPoly < cNPolys; iPoly++) {
                if (nNodes[iPoly] < skeletonizerParams.getMinSegLen())
                    continue;
                System.arraycopy(radii[iPoly], 0, rData, m, nNodes[iPoly]);
                for (int i = 0; i < coords[iPoly].length; i++, k++)
                    crds[k] = coords[iPoly][i];
                polylines[p] = polylines[p - 1] + nNodes[iPoly];
                p += 1;
                for (int i = 0; i < nNodes[iPoly] - 1; i++, l += 2) {
                    cells[l] = m + i;
                    cells[l + 1] = m + i + 1;
                }
                m += nNodes[iPoly];
            }
            byte[] edgeOrientations = new byte[nCells];
            for (int i = 0; i < edgeOrientations.length; i++)
                edgeOrientations[i] = 1;
            outIrregularField = new IrregularField(nVerts);
            outIrregularField.setCurrentCoords(new FloatLargeArray(crds));
            CellSet cellSet = new CellSet(inField.getName() + "skeleton");
            DataArray da = DataArray.create(rData, 1, "radii");
            outIrregularField.addComponent(da);
            CellArray skeletonSegments = new CellArray(CellType.SEGMENT, cells, edgeOrientations, null);
            cellSet.setBoundaryCellArray(skeletonSegments);
            cellSet.setCellArray(skeletonSegments);
            outIrregularField.addCellSet(cellSet);
            outIrregularField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());
            outField = outIrregularField;
            prepareOutputGeometry();
            outObj.addNode(tubeOutline);
            setOutputValue("outField", new VNIrregularField(outIrregularField));
        }

        if (skeletonizerParams.isRecompute() == SkeletonizerParams.SELECT)
            for (int i = 1; i < polylines.length; i++)
                if (pickedNode < polylines[i]) {
                    int low = polylines[i - 1];
                    int up = polylines[i];
                    int n = up - low;
                    fullSegCoords = new float[3 * n];
                    System.arraycopy(crds, 3 * low, fullSegCoords, 0, 3 * n);
                    computeUI.setSelectedLineLength(n);
                    break;
                }

        if (fullSegCoords != null) {
            int from = params.getRange()[0];
            int to = params.getRange()[1];
            float[] segCoords = new float[3 * (to - from)];
            System.arraycopy(fullSegCoords, 3 * from, segCoords, 0, segCoords.length);
            createTubeField(segCoords);
            if (params.isInterpolate()) {
                params.setInterpolate(false);
                InterpolateToMesh.updateOutField(inField, tubeField);
                straightTubeField = tubeField.cloneShallow();
                straightTubeField.removeCoords();
                straightTubeField.setAffine(new float[][]{{dl, 0, 0}, {0, dl, 0}, {0, 0, dl}, {0, 0, 0}});
                tubeField.updatePreferredExtents(true);
                setOutputValue("straightTubeField", new VNRegularField(straightTubeField));
                setOutputValue("tubeField", new VNRegularField(tubeField));
            } else
                tubeOutline.setField(tubeField);
        }

        skeletonizerParams.setRecompute(0);
        show();
    }
}
