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
 exception statement from your version. */
//</editor-fold>

package pl.edu.icm.visnow.lib.basic.mappers.LineProbe;

import java.util.Arrays;
import javax.media.j3d.J3DGraphics2D;
import javax.swing.JPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import pl.edu.icm.visnow.geometries.objects.Geometry2D;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.*;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition.*;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.ProbeType.GEOMETRIC;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.utils.field.MergeIrregularField;
import pl.edu.icm.visnow.lib.utils.lineProbe.LinearProbeUtils;
import pl.edu.icm.visnow.lib.utils.lineProbe.LinearProbeUtils.GraphDisplay;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class LineProbe extends OutFieldVisualizationModule
{

    protected static final int TRANSFORM         = 0;
    protected static final int AXIS_CHANGE       = 1;
    protected static final int DIMS              = 2;
    protected static final int ADD_OUT           = 3;
    protected static final int DEL_OUT           = 4;
    protected static final int CLEAR_CUMMULATION = 5;
    
    
    protected int change = TRANSFORM;
    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    protected Field inField = null;
    
    protected int mergeCounter = 0;
    protected IrregularField accumulatedOutField = null;
    protected IrregularField lastAddedField = null;
    
    protected IrregularField probeField = null;
    
    protected GUI computeUI = null;
    
    protected boolean[] adjusting = new boolean[4];
    protected boolean updatingSlice = true;
    protected boolean newGraphedFieldSet = false;

    protected LinearProbeUtils linearProbeUtils = new LinearProbeUtils();
    protected InteractiveGlyph glyph = linearProbeUtils.getGlyph();
    
    Geometry2D slicesGeometry = new Geometry2D()
        {
            @Override
            public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
            {
                if (parameters.get(SHOW_GRAPHS))
                    linearProbeUtils.draw2D(vGraphics, ltw, w, h);
            }
        };

    public LineProbe()
    {
        linearProbeUtils.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            { 
                if (linearProbeUtils.getSliceField() != null) {
                    updatingSlice = true;
                    startAction();
                }
            }
        });

        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name == null)
                    return;
                switch (name) {
                case ADD_SLICE_STRING:
                    change = ADD_OUT;
                    startAction();
                    break;
                case DEL_SLICE_STRING:
                    change = DEL_OUT;
                    startAction();
                    break;
                case CLEAR_SLICES_STRING:
                    change = CLEAR_CUMMULATION;
                    startAction();
                    break;   
                case GRAPH_POSITION_STRING:
                case INIT_MARGIN_STRING:
                    linearProbeUtils.setProbesPosition(parameters.get(GRAPHS_POSITION));
                    linearProbeUtils.setRelMargin(parameters.get(INIT_MARGIN) / (float)200);
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                    break;
                case POINTER_LINE_STRING:
                    linearProbeUtils.setPointerLine(parameters.get(POINTER_LINE));
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                default:
                }
            }
        });
        linearProbeUtils.getGraphParams().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (outObj.getRenderingWindow() != null)
                    outObj.getRenderingWindow().refresh();
            }
        });
        linearProbeUtils.getGraphParams().addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (inField == null)
                    return;
                if (outObj.getRenderingWindow() != null)
                    outObj.getRenderingWindow().refresh();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                computeUI.addGlyphControlPanel(linearProbeUtils.getGlyphGUI());
                computeUI.setGraphParams(linearProbeUtils.getGraphParams());
                JPanel probeGraphPanel = computeUI.getProbeGraphsPanel();
                computeUI.remove(probeGraphPanel);
                ui.addComputeGUI(computeUI, "Probe");
                ui.insertAdditionalGUI(probeGraphPanel, "Graphs");
                setPanel(ui);
                computeUI.setParameters(parameters);
            }
        });
        outObj.addNode(linearProbeUtils.getGlyph());
        outObj.addGeometry2D(slicesGeometry);
    }   

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(ADD_SLICE, false),
            new Parameter<>(DEL_SLICE, false),
            new Parameter<>(CLEAR_SLICES, false),
            new Parameter<>(SHOW_ACCUMULATED, false),
            new Parameter<>(SHOW_GRAPHS, true),
            new Parameter<>(GRAPHS_POSITION, RIGHT),
            new Parameter<>(POINTER_LINE, false),
            new Parameter<>(INIT_MARGIN, 5),
            new Parameter<>(PROBE_TYPE, GEOMETRIC)
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        if (resetParameters) {
            parameters.set(ADD_SLICE, false);
            parameters.set(DEL_SLICE, false);
            parameters.set(CLEAR_SLICES, false);
            parameters.set(SHOW_ACCUMULATED, false);
            parameters.set(SHOW_GRAPHS, true);
            parameters.set(GRAPHS_POSITION, RIGHT);
            parameters.set(POINTER_LINE, false);
            parameters.set(PROBE_TYPE, GEOMETRIC);
            parameters.set(INIT_MARGIN, 5);
            
            float[] crds = inField.getCurrentCoords() == null ? null : inField.getCurrentCoords().getData();
            float[] planeX = linearProbeUtils.getPlaneX();
            float[] planeY = linearProbeUtils.getPlaneY();
            if (crds != null) {
                float[][] shiftBounds = new float[][] {{Float.MAX_VALUE, -Float.MAX_VALUE}, {Float.MAX_VALUE, -Float.MAX_VALUE}};
                for (int i = 0; i < (int) inField.getNNodes(); i++) {
                    float x = planeX[0] * crds[3 * i] +
                              planeX[1] * crds[3 * i + 1] +
                              planeX[2] * crds[3 * i + 2];
                    float y = planeY[0] * crds[3 * i] +
                              planeY[1] * crds[3 * i + 1] +
                              planeY[2] * crds[3 * i + 2];
                    if (x < shiftBounds[0][0])
                        shiftBounds[0][0] = x;
                    if (x > shiftBounds[0][1])
                        shiftBounds[0][1] = x;
                    if (y < shiftBounds[1][0])
                        shiftBounds[1][0] = y;
                    if (y > shiftBounds[1][1])
                        shiftBounds[1][1] = x;
                }
            }
        }
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }
    
    protected void doOutput()
    {
        if (parameters.get(SHOW_ACCUMULATED) && accumulatedOutField != null)
            outField = accumulatedOutField;
        else
            outField = probeField;
        if (probeField == null) {
            setOutputValue("outField", null);
            return;
        }
        setOutputValue("outField", new VNIrregularField(probeField));
        if (accumulatedOutField == null)
            setOutputValue("accumulatedOutField", null);
        else
            setOutputValue("accumulatedOutField", new VNIrregularField(accumulatedOutField));
        prepareOutputGeometry();
        outObj.addNode(linearProbeUtils.getGlyph());
        outObj.addNode(linearProbeUtils.getSlicesGroup());
        show();
        outObj.addGeometry2D(slicesGeometry);
    }
    
    private void updateValueRanges()
    {
        for (int i = 0; i < accumulatedOutField.getNComponents(); i++) {
            DataArray accumulatedDA = accumulatedOutField.getComponent(i);
            if (!accumulatedDA.isNumeric())
                continue;
            double rMin = accumulatedDA.getMinValue();
            double rMax = accumulatedDA.getMaxValue();
            for (GraphDisplay  grDisp : linearProbeUtils.getGraphs()) {
                Field grField = grDisp.getField();
                grField.getComponent(i).setPreferredRange(rMin, rMax);
            }
        }
        for (GraphDisplay  grDisp : linearProbeUtils.getGraphs())
            grDisp.getGraph().updateGraph();
    }

    @Override
    public void onActive()
    {
        if (change == CLEAR_CUMMULATION) {
            accumulatedOutField = null;
            linearProbeUtils.clearBillboards();
            lastAddedField = null;
            change = TRANSFORM;
            mergeCounter = 0;
            doOutput();
            return;
        } 
        if (change == ADD_OUT && probeField != null) {
            accumulatedOutField = MergeIrregularField.merge(accumulatedOutField, probeField, mergeCounter, false);
            mergeCounter += 1;
            linearProbeUtils.addBillboard();
//            updateValueRanges();
            lastAddedField = probeField;
            change = TRANSFORM;
            doOutput();
            return;
        } 
        if (change == DEL_OUT && lastAddedField != null) {
            accumulatedOutField = LinearProbeUtils.remove(accumulatedOutField, lastAddedField, false);
            mergeCounter -= 1;
            linearProbeUtils.removeBillboard();
//            updateValueRanges();
            lastAddedField = null;
            change = TRANSFORM;
            doOutput();
            return;
        } 
        
        if (getInputFirstValue("inField") != null) {
            Field newField = ((VNField) getInputFirstValue("inField")).getField();
            boolean isDifferentField = (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
            boolean isNewField = newField != inField;
            inField = newField;
            validateParamsAndSetSmart(isDifferentField && !isFromVNA());
            notifyGUIs(parameters, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

            if (isNewField) {
                outObj.removeNode(linearProbeUtils.getGlyph());
                linearProbeUtils.setInField(inField);
                if (inField instanceof IrregularField)
                    for (CellSet cs : ((IrregularField)inField).getCellSets()) 
                        cs.addGeometryData(inField.getCoords(0));
                if (inField instanceof RegularField)
                    computeUI.getIndexSlice1DGUI().update(((RegularField)inField).getDims());
                outObj.addNode(linearProbeUtils.getGlyph());
                accumulatedOutField = null;
                mergeCounter = 0;
                setOutputValue("accumulatedOutField", null);
                linearProbeUtils.clearBillboards();
                lastAddedField = null;
                change = TRANSFORM;
                newGraphedFieldSet = false;
            }
            
            if (inField instanceof IrregularField)
                probeField = linearProbeUtils.probeIrregularField();
            else if (inField.hasCoords())
                probeField = linearProbeUtils.probeRegularField();
            else
                probeField = linearProbeUtils.probeAffineField();
                
            if (!newGraphedFieldSet && probeField != null) {
                computeUI.setGraphedField(probeField);
                newGraphedFieldSet = true;
            }
            doOutput();
            isNewField = false; 
        }
    }
}
