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

import java.util.ArrayList;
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
import pl.edu.icm.visnow.geometries.events.ResizeEvent;
import pl.edu.icm.visnow.geometries.events.ResizeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import pl.edu.icm.visnow.geometries.objects.Geometry2D;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.RenderingParams;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.PickEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.PickListener;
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
import pl.edu.icm.visnow.lib.utils.graphing.GraphParams;
import pl.edu.icm.visnow.lib.utils.graphing.GraphParams.GraphPosition;
import pl.edu.icm.visnow.lib.utils.lineProbe.LineProbeInterface;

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
    
    protected IrregularField probeField = null;
    
    protected GUI computeUI = null;
    
    protected boolean newGraphedFieldSet = false;

    protected LineProbeInterface currentProbe = null;
    protected BasicLineProbe linearProbe;
    protected InteractiveGlyph geometricProbeGlyph;
    protected OpenBranchGroup indexProbeGlyph;
    protected IndexSliceParams indexProbeParams;
    protected IndexSlice1D indexSlice;
    
    protected MultiGraphs graphs = new MultiGraphs();
    protected GraphDisplay pickedGraph = null;
    protected int windowWidth  = 500;
    protected int windowHeight = 500;
    
    
    Geometry2D graphsGeometry = new Geometry2D()
        {
            @Override
            public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
            {
                graphs.draw2D(vGraphics, ltw, w, h);
            }
        };
    
    protected MouseRestingListener toolTipListener = new MouseRestingListener() {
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
    
    protected ResizeListener resizeListener = new ResizeListener() {
        @Override
        public void resized(ResizeEvent e)
        {
            updateAddCapability();
        }
    };

    @Override
    public MouseRestingListener getMouseRestingListener()
    {
        return toolTipListener;
    }
    
    PickListener graphPickingListener = new PickListener()
    {
        @Override
        public void pickChanged(PickEvent e)
        {
            pickedGraph = graphs.pickedGraph(e.getEvt().getX(), e.getEvt().getY());
            if (pickedGraph != null) {
                computeUI.enableRemoveGraph(true);
                outObj.getRenderingWindow().refresh();
            }
        }
    };
    
    ChangeListener probeListener = new ChangeListener()
    {
        @Override
        public void stateChanged(ChangeEvent e)
        {
            probeField = currentProbe.getSliceField();
            startAction();
        }
    };
    
    private final void updateAddCapability()
    {
        windowWidth  = outObj.getRenderingWindow().getWidth();
        windowHeight = outObj.getRenderingWindow().getHeight();
        GraphPosition probesPosition = parameters.get(GRAPHS_POSITION);
        int reqSize = 180 * (graphs.getGraphs().size() + 1);
        computeUI.enableAddGraph(
            (probesPosition != TOP && probesPosition != BOTTOM || reqSize < windowWidth) &&
            (probesPosition != LEFT && probesPosition != RIGHT || reqSize < windowHeight));
    }

    public LineProbe()
    {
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
                    updateAddCapability();
                    startAction();
                    break;
                case DEL_SLICE_STRING:
                    change = DEL_OUT;
                    updateAddCapability();
                    startAction();
                    break;
                case CLEAR_SLICES_STRING:
                    change = CLEAR_CUMMULATION;
                    updateAddCapability();
                    startAction();
                    break;   
                case GRAPH_POSITION_STRING:
                case INIT_MARGIN_STRING:
                    graphs.setProbesPosition(parameters.get(GRAPHS_POSITION));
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
                        currentProbe = indexSlice;
                        if (linearProbe != null)
                            geometricProbeGlyph.hide();
                        if (indexSlice != null)
                            indexSlice.show();
                    }
                    else {
                        currentProbe = linearProbe;
                        if (indexSlice != null)
                            indexSlice.hide();
                        if (linearProbe != null)
                            geometricProbeGlyph.show();
                    }
                    break;
                default:
                }
                pickedGraph = null;
                computeUI.enableRemoveGraph(false);
            }
        });
        
        GraphParams graphParams = graphs.getGraphParams();
        graphParams.addParameterChangelistener(new ParameterChangeListener()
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
                JPanel probeGraphPanel = computeUI.getProbeGraphsPanel();
                computeUI.remove(probeGraphPanel);
                ui.getPresentationGUI().hideTransformPanel();
                ui.addComputeGUI(computeUI, "Probe");
                ui.insertAdditionalGUI(probeGraphPanel, "Graphs");
                computeUI.setParameters(parameters);
                computeUI.setGraphParams(graphParams);
                setPanel(ui);
            }
        });
        
        outObj.addPickListener(graphPickingListener);
    }   

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(ADD_SLICE, false),
            new Parameter<>(DEL_SLICE, false),
            new Parameter<>(CLEAR_SLICES, false),
            new Parameter<>(SHOW_ACCUMULATED, false),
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
        if (probeField == null) {
            setOutputValue("currentOutField", null);
            return;
        }
        setOutputValue("currentOutField", new VNIrregularField(probeField));
        if (graphs.getGraphs().isEmpty())
            setOutputValue("outField", null);
        else {
            ArrayList<GraphDisplay> shownGraphs = graphs.getGraphs();
            outField = shownGraphs.get(0).getField();
            for (int i = 1; i < shownGraphs.size(); i++)
                outField = MergeIrregularField.merge((IrregularField)outField, 
                                                      shownGraphs.get(i).getField(), i, false);
            setOutputValue("outField", new VNIrregularField((IrregularField)outField));
            updateValueRanges();
        }
        
        prepareOutputGeometry();
        presentationParams.getRenderingParams().setDisplayMode(RenderingParams.EDGES);
        if (linearProbe != null)
            outObj.addNode(geometricProbeGlyph);
        if (indexSlice != null)
            outObj.addNode(indexSlice.getGlyphGeometry());
        outObj.addGeometry2D(graphsGeometry);
        show();
        if (parameters.get(PROBE_TYPE) == GEOMETRIC) {
            if (linearProbe != null)
                linearProbe.show();
            if (indexSlice != null)
                indexSlice.hide();
        }
        else {
            if (linearProbe != null)
                linearProbe.hide();
            if (indexSlice != null)
                indexSlice.show();
        }
        outObj.addGeometry2D(graphsGeometry);
    }
    
    private float[] minima, maxima;
    
    private void updateValueRanges()
    {
        if (outField == null || outField.getNComponents() == 0) {
            minima = null;
            maxima = null;
        }
        else {
            minima = new float[outField.getNComponents()];
            maxima = new float[outField.getNComponents()];
            for (int i = 0; i < outField.getNComponents(); i++) {
                DataArray accumulatedDA = outField.getComponent(i);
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
        switch (change)
        {
        case CLEAR_CUMMULATION:
            outField = null;
            graphs.clearGraphs();
            change = TRANSFORM;
            doOutput();
            return;
        case ADD_OUT:
            probeField = currentProbe.getSliceField();
            if (probeField == null)
                return;
            graphs.addGraph(probeField);
            computeUI.enableRemoveGraph(true);
            change = TRANSFORM;
            doOutput();
            return;
        case DEL_OUT:
            graphs.removeGraph(pickedGraph);
            updateValueRanges();
            change = TRANSFORM;
            doOutput();
            return;
        default:
        } 
        Field newField = ((VNField) getInputFirstValue("inField")).getField();
        boolean isDifferentField = (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
        boolean isNewField = newField != inField;
        inField = newField;
        validateParamsAndSetSmart(isDifferentField && !isFromVNA());
        notifyGUIs(parameters, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

        if (isNewField) {
            outObj.clearAllGeometry();
            if (linearProbe != null)
                linearProbe.clearChangeListeners();
            linearProbe = null;
            indexSlice = null;
            if (inField instanceof IrregularField) 
                for (CellSet cs : ((IrregularField)inField).getCellSets()) 
                    cs.addGeometryData(inField.getCoords(0));
            validateParamsAndSetSmart(true);
            if (inField.getTrueNSpace() >= 2) {
                linearProbe = new BasicLineProbe(dataMappingParams);
                linearProbe.setInField(inField);
                geometricProbeGlyph = linearProbe.getGlyph();
                linearProbe.addChangeListener(probeListener);
                currentProbe = linearProbe;
            }
            if (inField instanceof RegularField) {
                regularInField = (RegularField)inField;
                indexSlice = new IndexSlice1D(dataMappingParams);
                indexProbeGlyph = indexSlice.getGlyphGeometry();
                indexSlice.setInField(inField);
                currentProbe = indexSlice;
            }
            probeField = currentProbe.getSliceField();
            computeUI.setProbePanels(linearProbe != null ? linearProbe.getGlyphGUI() : null,
                                      indexSlice != null ? indexSlice.getGlyphGUI() : null);
            outField = null;
            setOutputValue("outField", null);
            graphs.clearGraphs();
            change = TRANSFORM;
            newGraphedFieldSet = false;
        }
        if (!newGraphedFieldSet && probeField != null) {
            computeUI.setGraphedField(probeField);
            newGraphedFieldSet = true;
        }
        doOutput();
    }
}
