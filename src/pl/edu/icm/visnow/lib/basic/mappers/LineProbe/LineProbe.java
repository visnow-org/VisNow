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
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.RenderingParams;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import static pl.edu.icm.visnow.lib.utils.graphing.GraphParams.GraphPosition.*;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.*;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.ProbeType.*;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.utils.events.MouseRestingEvent;
import pl.edu.icm.visnow.lib.utils.events.MouseRestingListener;
import pl.edu.icm.visnow.lib.utils.field.MergeIrregularField;
import pl.edu.icm.visnow.lib.utils.lineProbe.BasicLineProbe;
import pl.edu.icm.visnow.lib.utils.graphing.GraphDisplay;
import pl.edu.icm.visnow.lib.utils.graphing.MultiGraphs;
import pl.edu.icm.visnow.lib.utils.lineProbe.IndexSlice1D;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;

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
    protected RegularField regularInField;
    
    protected int mergeCounter = 0;
    protected IrregularField accumulatedOutField = null;
    protected IrregularField lastAddedField = null;
    
    protected IrregularField probeField = null;
    
    protected GUI computeUI = null;
    
    protected boolean[] adjusting = new boolean[4];
    protected boolean updatingSlice = true;
    protected boolean newGraphedFieldSet = false;

    protected BasicLineProbe linearProbe = new BasicLineProbe();
    protected InteractiveGlyph glyph = linearProbe.getGlyph();
    protected OpenBranchGroup sliceGlyph = null;
    
    protected IndexSliceParams indexProbeParams = new IndexSliceParams();
    protected IndexSlice1D indexSlice = new IndexSlice1D(indexProbeParams, 
                                   dataMappingParams.getColorMap0());
    
    protected MultiGraphs graphs = new MultiGraphs();
    
    Geometry2D slicesGeometry = new Geometry2D()
        {
            @Override
            public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
            {
                if (parameters.get(SHOW_GRAPHS))
                    graphs.draw2D(vGraphics, ltw, w, h);
            }
        };
    
    protected MouseRestingListener toolTipListener = new MouseRestingListener(){
        @Override
        public void mouseResting(MouseRestingEvent e)
        {
            graphs.showTooltip(e.getX(), e.getY(), e.getScreenX(), e.getScreenY());
        }

        @Override
        public void stateChanged(ChangeEvent e)
        {
        }
    };

    @Override
    public MouseRestingListener getMouseRestingListener()
    {
        return toolTipListener;
    }

    public LineProbe()
    {
        linearProbe.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            { 
                if (linearProbe.getSliceField() != null) {
                    updatingSlice = true;
                    startAction();
                }
            }
        });
        
        indexProbeParams.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (indexSlice == null)
                    return;
                if (indexProbeParams.isAdjusting())
                    indexSlice.updateGlyph();
                else {
                    probeField = indexSlice.irregularSlice();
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
                case PACK_GRAPHS_STRING:
                    graphs.setProbesPosition(parameters.get(GRAPHS_POSITION));
                    graphs.setPackGraphs(parameters.get(PACK_GRAPHS));
                    graphs.setRelMargin(parameters.get(INIT_MARGIN) / (float)200);
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                    break;
                case POINTER_LINE_STRING:
                    graphs.setPointerLine(parameters.get(POINTER_LINE));
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                case PROBE_TYPE_STRING:
                    if (parameters.get(PROBE_TYPE) == INDEX && inField instanceof RegularField) {
                        glyph.hide();
                        sliceGlyph = indexSlice.getGlyph();
                        indexSlice.show();
                        indexProbeParams.setActive(true);
                    }
                    else {
                        indexSlice.hide();
                        glyph.show();
                        indexProbeParams.setActive(false);
                    }
                    break;
                default:
                }
            }
        });
        graphs.getGraphParams().addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (inField != null && !graphs.isPacking() &&
                    outObj.getRenderingWindow() != null)
                    outObj.getRenderingWindow().refresh();
            }
        });
        
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                computeUI.addGlyphControlPanel(linearProbe.getGlyphGUI());
                computeUI.setGraphParams(graphs.getGraphParams());
                JPanel probeGraphPanel = computeUI.getProbeGraphsPanel();
                computeUI.remove(probeGraphPanel);
                ui.getPresentationGUI().hideTransformPanel();
                ui.addComputeGUI(computeUI, "Probe");
                ui.insertAdditionalGUI(probeGraphPanel, "Graphs");
                setPanel(ui);
                computeUI.setParameters(parameters);
                computeUI.getIndexSlice1DGUI().setParams(indexProbeParams);
            }
        });
        outObj.addNode(linearProbe.getGlyph());
        outObj.addNode(indexSlice.getGlyph());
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
            new Parameter<>(PACK_GRAPHS, false),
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
            parameters.set(PACK_GRAPHS, true);
            parameters.set(GRAPHS_POSITION, RIGHT);
            parameters.set(POINTER_LINE, false);
            parameters.set(PROBE_TYPE, GEOMETRIC);
            parameters.set(INIT_MARGIN, 5);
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
        presentationParams.getRenderingParams().setDisplayMode(RenderingParams.EDGES);
        show();
        outObj.addNode(linearProbe.getGlyph());
        
        if (indexSlice != null)
            outObj.addNode(indexSlice.getGlyph());
        if (parameters.get(PROBE_TYPE) == GEOMETRIC) {
            linearProbe.getGlyph().show();
            if (indexSlice != null)
                indexSlice.hide();
        }
        else {
            linearProbe.getGlyph().hide();
            if (indexSlice != null)
                indexSlice.show();
        }
        outObj.addGeometry2D(slicesGeometry);
    }
    
    private float[] minima, maxima;
    
    private void updateValueRanges()
    {
        if (accumulatedOutField == null || accumulatedOutField.getNComponents() == 0) {
            minima = null;
            maxima = null;
        }
        else {
            minima = new float[accumulatedOutField.getNComponents()];
            maxima = new float[accumulatedOutField.getNComponents()];
            for (int i = 0; i < accumulatedOutField.getNComponents(); i++) {
                DataArray accumulatedDA = accumulatedOutField.getComponent(i);
                if (!accumulatedDA.isNumeric())
                    continue;
                minima[i] = (float)accumulatedDA.getMinValue();
                maxima[i] = (float)accumulatedDA.getMaxValue();
            }
        }
        for (GraphDisplay  grDisp : graphs.getGraphs())
            grDisp.getGraph().setExtremeValues(minima, maxima);
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null) 
            return;
        if (change == CLEAR_CUMMULATION) {
            accumulatedOutField = null;
            graphs.clearGraphs();
            lastAddedField = null;
            change = TRANSFORM;
            mergeCounter = 0;
            doOutput();
            return;
        } 
        if (change == ADD_OUT && probeField != null) {
            accumulatedOutField = MergeIrregularField.merge(accumulatedOutField, 
                                                            probeField, mergeCounter, false);
            mergeCounter += 1;
            graphs.addGraph(probeField);
            updateValueRanges();
            lastAddedField = probeField;
            change = TRANSFORM;
            doOutput();
            return;
        } 
        if (change == DEL_OUT && lastAddedField != null) {
            accumulatedOutField = BasicLineProbe.remove(accumulatedOutField, lastAddedField, false);
            mergeCounter -= 1;
            graphs.removeLastGraph();
            updateValueRanges();
            lastAddedField = null;
            change = TRANSFORM;
            doOutput();
            return;
        } 
        Field newField = ((VNField) getInputFirstValue("inField")).getField();
        boolean isDifferentField = (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
        boolean isNewField = newField != inField;
        inField = newField;
        validateParamsAndSetSmart(isDifferentField && !isFromVNA());
        notifyGUIs(parameters, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

        if (isNewField) {
            outObj.removeNode(linearProbe.getGlyph());
            if (inField.getTrueNSpace() >= 2)
                linearProbe.setInField(inField);
            linearProbe.getGlyph().hide();
            if (inField instanceof IrregularField) 
                for (CellSet cs : ((IrregularField)inField).getCellSets()) 
                    cs.addGeometryData(inField.getCoords(0));
            if (inField instanceof RegularField) {
                computeUI.getIndexSlice1DGUI().update(((RegularField)inField).getDims());
                regularInField = (RegularField)inField;
                indexSlice.updateInField(regularInField);
                indexProbeParams.setActive(false);
                float[] pos = indexProbeParams.getPosition();
                for (int i = 0; i < regularInField.getDimNum(); i++) 
                    pos[i] = regularInField.getDims()[i] / 2.f;
                indexProbeParams.setActive(true);
            }
            computeUI.setFieldType(inField instanceof RegularField, inField.getTrueNSpace() >= 2);
            accumulatedOutField = null;
            mergeCounter = 0;
            setOutputValue("accumulatedOutField", null);
            graphs.clearGraphs();
            lastAddedField = null;
            change = TRANSFORM;
            newGraphedFieldSet = false;
        }
        if (inField instanceof IrregularField)
            probeField = linearProbe.probeIrregularField();
        else {
            if (parameters.get(PROBE_TYPE) == INDEX)
                probeField = indexSlice.irregularSlice();
            else
                probeField = linearProbe.getSliceField();
        }

        if (!newGraphedFieldSet && probeField != null) {
            computeUI.setGraphedField(probeField);
            newGraphedFieldSet = true;
        }
        doOutput();
    }
}
