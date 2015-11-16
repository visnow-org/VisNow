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
 exception statement from your version. */
package pl.edu.icm.visnow.lib.basic.mappers.TimeDependentStreamlines;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.Arrays;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.geometry2D.GeometryObject2D;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import static pl.edu.icm.jscic.utils.CropDownUtils.downArray;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Streamlines extends OutFieldVisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    private ComputeStreamlines streamlines;
    protected GUI computeUI = null;
    private Params params;
    private Object lastIn = null;
    private Object lastPts = null;
    private Field inField = null;
    private float[] startTimes = null;
    private RegularField inRegularField;
    private IrregularField inIrregularField;
    private Field pts;
    private Field downsizedPts;
    private int[] ptsDims = null;
    private int[] down = null;
    private Field flowField;
    private boolean fromParams = false;
    private boolean onInput = true;
    private FloatValueModificationListener progressListener
        = new FloatValueModificationListener()
        {
            public void floatValueChanged(FloatValueModificationEvent e)
            {
                setProgress(e.getVal());
            }
        };

    public Streamlines()
    {
        parameters = params = new Params();
        params.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                if (onInput)
                    return;
                if (params.isNewTrajectoriesOnly()) {

                }
                fromParams = true;
                startAction();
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
        setPanel(ui);
        outObj.setName("Streamlines");
    }

    class Streamlines2D extends GeometryObject2D implements Cloneable
    {

        private int[] lines = null;
        private float[] coords = null;
        private float[] colors = null;

        public Streamlines2D(String name, int nvert, int nSpace, int[] lines, float[] c, float[] colors)
        {
            super(name);
            this.lines = lines;
            coords = new float[2 * nvert];
            for (int i = 0, k = 0, l = 0; i < nvert; i++, k += 1)
                for (int j = 0; j < 2; j++, k++, l++)
                    coords[l] = c[k];
            this.colors = colors;
        }

        @Override
        public void drawLocal2D(Graphics2D g, AffineTransform at)
        {
            g.translate(at.getTranslateX(), at.getTranslateY());
            if (coords == null) {
                g.translate(-at.getTranslateX(), -at.getTranslateY());
                return;
            }
            for (int n = 0, k = 0; n < lines.length; n++, k += 1)
                for (int i = 0; i < lines[n] - 1; i++) {
                    g.setColor(new Color(colors[3 * k], colors[3 * k + 1], colors[3 * k + 2]));
                    g.drawLine((int) (coords[2 * k] * at.getScaleX()), (int) ((height - coords[2 * k + 1]) * at.getScaleY()),
                               (int) (coords[2 * k + 2] * at.getScaleX()), (int) ((height - coords[2 * k + 3]) * at.getScaleY()));
                    k += 1;
                }
            g.translate(-at.getTranslateX(), -at.getTranslateY());
        }
    }

    private void checkAndDownsizeInPts()
    {
        down = params.getDown();
        int downsize = params.getDownsize();
        if (params.isDowsizeChanged()) {
            params.setDowsizeChanged(false);
            if (pts instanceof IrregularField) {
                int dSize = params.getDownsize();
                if (dSize < 1)
                    dSize = 1;
                if (dSize == 1)
                    downsizedPts = pts.cloneShallow();
                else {
                    downsizedPts = new IrregularField(pts.getNNodes() / dSize);
                    downsizedPts.setNSpace(pts.getNSpace());
                    int[] nodes = new int[(int) pts.getNNodes() / dSize];
                    for (int i = 0; i < nodes.length; i++)
                        nodes[i] = i;
                    CellArray nodesArray = new CellArray(CellType.POINT, nodes, null, nodes);
                    CellSet ptSet = new CellSet();
                    ptSet.setCellArray(nodesArray);
                    ptSet.setBoundaryCellArray(nodesArray);
                    ptSet.setCellArray(nodesArray);
                    ((IrregularField) downsizedPts).addCellSet(ptSet);
                    downsizedPts.addComponent(DataArray.create(nodes, 1, "dummy"));
                    float[] ptsCoords = pts.getCoords() == null ? null : pts.getCoords(0).getData();
                    float[] downsizedCoords = new float[downsizedPts.getNSpace() * (int) downsizedPts.getNNodes()];
                    for (int i = 0, j = 0, k = 0; i < downsizedPts.getNNodes(); i++, k += downsize * downsizedPts.getNSpace())
                        for (int l = 0; l < downsizedPts.getNSpace(); l++, j++)
                            downsizedCoords[j] = ptsCoords[k + l];
                    downsizedPts.setCoords(new FloatLargeArray(downsizedCoords), 0);
                }
            } else {
                boolean downsized = false;
                for (int i = 0; i < ptsDims.length; i++)
                    if (down[i] > 1) {
                        downsized = true;
                        break;
                    }
                if (!downsized)
                    downsizedPts = pts.cloneShallow();
                else {
                    int[] downsizedDims = new int[ptsDims.length];
                    for (int i = 0; i < downsizedDims.length; i++)
                        downsizedDims[i] = ptsDims[i] / down[i] + 1;
                    downsizedPts = new RegularField(downsizedDims);
                    downsizedPts.setNSpace(pts.getNSpace());
                    int[] nodes = new int[(int) downsizedPts.getNNodes()];
                    for (int i = 0; i < nodes.length; i++)
                        nodes[i] = i;
                    downsizedPts.addComponent(DataArray.create(nodes, 1, "dummy"));
                    if (pts.getCoords() != null)
                        downsizedPts.setCoords((FloatLargeArray)downArray(pts.getCoords(0), pts.getNSpace(), ptsDims, down), 0);
                    else {
                        float[][] ptsAffine = ((RegularField) pts).getAffine();
                        float[][] downsizedPtsAffine = new float[4][3];
                        for (int i = 0; i < 3; i++) {
                            downsizedPtsAffine[3][i] = ptsAffine[3][i];
                            for (int j = 0; j < 3; j++)
                                downsizedPtsAffine[j][i] = down[j] * ptsAffine[j][i];
                        }
                        ((RegularField) downsizedPts).setAffine(downsizedPtsAffine);
                    }
                }
            }
        }
    }

    @Override
    public void onActive()
    {
        boolean inChanged = false;
        boolean ptsChanged = false;
        if (!fromParams) {
            onInput = true;
            if (getInputFirstValue("inField") == null ||
                ((VNField) getInputFirstValue("inField")).getField() == null ||
                getInputFirstValue("inField") == lastIn && getInputFirstValue("startPoints") == lastPts) {
                onInput = false;
                return;
            }
            inChanged = getInputFirstValue("inField") != lastIn ||
                ((VNField) getInputFirstValue("inField")).getField() != inField;
            lastIn = getInputFirstValue("inField");
            inField = ((VNField) getInputFirstValue("inField")).getField();
            if (inField.getTrueNSpace() < 2)
                return;
            ptsChanged = getInputFirstValue("startPoints") != lastPts;
            lastPts = getInputFirstValue("startPoints");
            if (getInputFirstValue("startPoints") == null ||
                ((VNField) getInputFirstValue("startPoints")).getField() == null)
                pts = inField;
            else {
                ptsChanged = true;
                pts = ((VNField) getInputFirstValue("startPoints")).getField();
            }
            if (!inChanged && !ptsChanged) {
                onInput = false;
                return;
            }

            if (pts instanceof RegularField) {
                RegularField regPts = (RegularField) pts;
                down = params.getDown();
                if (regPts.getDims() == null)
                    return;
                ptsDims = regPts.getDims();
                int n = (int) (pow(3000., 1. / ptsDims.length));
                for (int i = 0; i < ptsDims.length; i++)
                    down[i] = (ptsDims[i] + n - 1) / n;
                params.setDownsize(1);
            } else
                params.setDownsize((int) pts.getNNodes() / 3000);
            computeUI.setInPts(pts);
            params.setVectorComponent(-1);
            for (int i = 0; i < inField.getNComponents(); i++)
                if (inField.getComponent(i).isNumeric() &&
                    (inField.getComponent(i).getVectorLength() == inField.getNSpace() ||
                    (inField instanceof RegularField &&
                    inField.getComponent(i).getVectorLength() == ((RegularField) inField).getDims().length))) {
                    params.setVectorComponent(i);
                    break;
                }
            if (params.getVectorComponent() == -1) {
                onInput = false;
                return;
            }
            if (inField instanceof RegularField) {
                inIrregularField = null;
                inRegularField = (RegularField) inField;
                computeUI.setInField(inRegularField);
                if (streamlines != null)
                    streamlines.clearFloatValueModificationListener();
                streamlines = new ComputeRegularFieldStreamlines(inRegularField, params);
                streamlines.addFloatValueModificationListener(progressListener);
                params.setDowsizeChanged(true);
            } else {
                inRegularField = null;
                inIrregularField = (IrregularField) inField;
                computeUI.setInField(inIrregularField);
                if (streamlines != null)
                    streamlines.clearFloatValueModificationListener();
                streamlines = new ComputeIrregularFieldStreamlines(inIrregularField, params);
                streamlines.addFloatValueModificationListener(progressListener);
                params.setDowsizeChanged(true);
            }
            onInput = false;
        }
        fromParams = false;
        if (streamlines != null) {
            checkAndDownsizeInPts();
            Arrays.fill(startTimes, 0);
            streamlines.setStartPoints(downsizedPts);
            streamlines.computeStreamlines();
            outIrregularField = streamlines.getOutField();
            setOutputValue("streamlinesField", new VNIrregularField(outIrregularField));
            float[] outCoords = outIrregularField.getCoords(0).getData();
            flowField = downsizedPts.cloneShallow();
            flowField.setCoords(new FloatLargeArray(outCoords), 0);

            if (flowField != null && flowField instanceof RegularField) {
                setOutputValue("outRegularFlowField", new VNRegularField((RegularField) flowField));
                setOutputValue("outIrregularFlowField", null);
            } else if (flowField != null && flowField instanceof IrregularField) {
                setOutputValue("outRegularFlowField", null);
                setOutputValue("outIrregularFlowField", new VNIrregularField((IrregularField) flowField));
            } else {
                setOutputValue("outRegularFlowField", null);
                setOutputValue("outIrregularFlowField", null);
            }
            outField = outIrregularField;
            prepareOutputGeometry();
            show();
        }
    }
}
