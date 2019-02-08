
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

package pl.edu.icm.visnow.lib.basic.mappers.PointProbe;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import javax.media.j3d.J3DGraphics2D;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.events.ColorEvent;
import pl.edu.icm.visnow.geometries.events.ColorListener;
import pl.edu.icm.visnow.geometries.events.ResizeEvent;
import pl.edu.icm.visnow.geometries.events.ResizeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import pl.edu.icm.visnow.geometries.objects.Geometry2D;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.RenderingParams;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.PickEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.PickListener;
import static pl.edu.icm.visnow.lib.basic.mappers.PointProbe.PointProbeShared.*;
import static pl.edu.icm.visnow.lib.basic.mappers.PointProbe.PointProbeShared.ProbeType.*;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.utils.field.MergeIrregularField;
import pl.edu.icm.visnow.lib.utils.graphing.GraphParams;
import pl.edu.icm.visnow.lib.utils.pointProbe.GeometricPointProbe;
import pl.edu.icm.visnow.lib.utils.pointProbe.IndexPointProbe;
import pl.edu.icm.visnow.lib.utils.pointProbe.MultiLabels;
import pl.edu.icm.visnow.lib.utils.pointProbe.PointValuesDisplay;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position;
import static pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position.*;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.Probe;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class PointProbe extends OutFieldVisualizationModule
{

    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    protected Field inField = null;
    
    protected IrregularField probeField = null;
    
    protected GUI computeUI = null;
    
    protected boolean newGraphedFieldSet = false;

    protected Probe currentProbe = null;
    protected GeometricPointProbe geometricProbe;
    protected IndexPointProbe indexProbe;
    protected InteractiveGlyph geometricProbeGlyph;
    
    protected OpenBranchGroup indexProbeGlyph;
    protected IndexSliceParams indexProbeParams;
    
    protected OpenBranchGroup currentProbeGlyph;
    
    protected int windowWidth  = 500;
    protected int windowHeight = 500;
    protected boolean fromParams = false;
    protected boolean probeReady = false;
    protected int maxProbesOnMargin = 6;
    
    protected MultiLabels labels = new MultiLabels();
    protected GraphParams graphParams = labels.getGraphParams();
    protected PointValuesDisplay pickedLabel;
    
    
    Geometry2D labelsGeometry = new Geometry2D()
        {
            @Override
            public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
            {
                labels.draw2D(vGraphics, ltw, w, h);
            }
        };
    
    
    protected ResizeListener resizeListener = new ResizeListener() {
        @Override
        public void resized(ResizeEvent e)
        {
            updateAddCapability();
        }
    };
    
    PickListener graphPickingListener = new PickListener()
    {
        @Override
        public void pickChanged(PickEvent e)
        {
            for (ProbeDisplay display : labels.getDisplays()) 
                display.setSelected(false);
            PointValuesDisplay pickedLabel = labels.pickedDisplay(e.getEvt().getX(), e.getEvt().getY());
            if (pickedLabel != null) {
                pickedLabel.setSelected(true);
                computeUI.enableRemoveGraph(true);
                    refreshDisplay();
            }
        }
    };
    
    private boolean canAddProbe = parameters.get(LABEL_POSITION) == AT_POINT ||
                                  labels.getDisplays().size() < maxProbesOnMargin;
    
    ChangeListener probeListener = new ChangeListener()
    {
        @Override
        public void stateChanged(ChangeEvent e)
        {
            probeField = currentProbe.getSliceField();
            probeReady = true;
            startAction();
            updateAddCapability();
        }
    };
    
    private final void updateAddCapability()
    {
        Position probesPosition = parameters.get(LABEL_POSITION);
//        int nGraphs = labels.getDisplays().size();
//        int[] maxGraphs = labels.maxGraphCount();
//        canAddProbe = 
//            (probesPosition != TOP && probesPosition != BOTTOM || nGraphs < maxGraphs[0]) &&
//            (probesPosition != LEFT && probesPosition != RIGHT || nGraphs < maxGraphs[1]);
//        computeUI.enableAddGraph(probeReady && canAddProbe);
    }
    
    public PointProbe()
    {
        backGroundColorListener = new ColorListener()
        {
            @Override
            public void colorChoosen(ColorEvent e) 
            {
                if (graphParams.isAutoBgr())
                    graphParams.setUserBgrColor(e.getSelectedColor());
            }
        };
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name == null || inField == null)
                    return;
                fromParams = true;
                switch (name) {
                case ADD_PROBE_STRING:
                    probeField = currentProbe.getSliceField();
                    if (probeField == null)
                        return;
                    for (ProbeDisplay display : labels.getDisplays()) 
                        display.setSelected(false);
                    labels.addDisplay(probeField, currentProbe.getPlaneCenter());
                    pickedLabel = (PointValuesDisplay)labels.getDisplays().get(labels.getDisplays().size() - 1);
                    pickedLabel.setSelected(true);
                    computeUI.enableRemoveGraph(true);
                    computeUI.enableAddGraph(probeReady && canAddProbe);
                    probeReady = false;
                    updateAddCapability();
                    startAction();
                    break;
                case DEL_PROBE_STRING:
                    labels.removeDisplay(pickedLabel);
                    updateAddCapability();
                    pickedLabel = null;
                    startAction();
                    break;
                case CLEAR_PROBES_STRING:
                    outField = null;
                    labels.clearDisplays();
                    updateAddCapability();
                    pickedLabel = null;
                    startAction();
                    break;   
                case LABEL_POSITION_STRING:
                case INIT_MARGIN_STRING:
                case FONT_SIZE_STRING:
                    labels.setProbesPosition(parameters.get(LABEL_POSITION));
                    computeUI.enableAddGraph(probeReady && canAddProbe);
                    labels.setRelMargin(parameters.get(INIT_MARGIN) / (float)200);
                    refreshDisplay();
                    break;
                case POINTER_LINE_STRING:
                    labels.setPointerLine(parameters.get(POINTER_LINE));
                    refreshDisplay();
                    break;
                case PROBE_TYPE_STRING:
                    if (geometricProbe != null && parameters.get(PROBE_TYPE) == GEOMETRIC) 
                        currentProbe = geometricProbe;
                    else 
                        currentProbe = indexProbe;
                    currentProbeGlyph = currentProbe.getGlyphGeometry();
                    doOutput();
                    break;
                default:
                }
                computeUI.enableRemoveGraph(pickedLabel != null);
            }
        });
        
        
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                computeUI.setParameters(parameters, graphParams);
                ui.getPresentationGUI().hideTransformPanel();
                ui.addComputeGUI(computeUI);
                setPanel(ui);
            }
        });
        
        outObj.addPickListener(graphPickingListener);
    }   

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(ADD_PROBE, false),
            new Parameter<>(DEL_PROBE, false),
            new Parameter<>(CLEAR_PROBES, false),
            new Parameter<>(LABEL_POSITION, RIGHT),
            new Parameter<>(POINTER_LINE, true),
            new Parameter<>(INIT_MARGIN, 5),
            new Parameter<>(PROBE_TYPE, GEOMETRIC),
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        if (resetParameters) {
            parameters.set(ADD_PROBE, false);
            parameters.set(DEL_PROBE, false);
            parameters.set(CLEAR_PROBES, false);
            parameters.set(LABEL_POSITION, RIGHT);
            parameters.set(POINTER_LINE, true);
            parameters.set(INIT_MARGIN, 5);
        }
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }
    
    protected void refreshDisplay()
    {
        if (outObj.getRenderingWindow() != null)
            outObj.getRenderingWindow().refresh();
    }
    
    protected void doOutput()
    {
        if (labels.getDisplays().isEmpty())
            setOutputValue("accumulatedOutField", null);
        else {
            ArrayList<ProbeDisplay> shownGraphs = labels.getDisplays();
            IrregularField outIrregularField  = null;
            for (int i = 0; i < shownGraphs.size(); i++)
                outIrregularField = MergeIrregularField.merge(outIrregularField, 
                                                      shownGraphs.get(i).getField(), i, false, true);
            outIrregularField.updatePreferredExtents();
            outField = outIrregularField;
            setOutputValue("accumulatedOutField", new VNIrregularField((IrregularField)outField));
        }
        
        prepareOutputGeometry();
        presentationParams.getRenderingParams().setDisplayMode(RenderingParams.NODES);
        show();
        if (currentProbeGlyph.getParent() == null)
            outObj.addNode(currentProbeGlyph);
        outObj.addGeometry2D(labelsGeometry);
    }

    @Override
    public void onActive()
    {
        if (fromParams) 
            fromParams = false;
        else {
            if (getInputFirstValue("inField") == null) {
                outObj.clearAllGeometry();
                outObj.clearGeometries2D();
                return;
            }
            Field newField = ((VNField) getInputFirstValue("inField")).getField();
            boolean isDifferentField = (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
            boolean isNewField = newField != inField;
            inField = newField;
            validateParamsAndSetSmart(isDifferentField && !isFromVNA());
            notifyGUIs(parameters, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

            if (isNewField) {
                labels.clearDisplays();
                probeField = null;
                outField = null;
                setOutputValue("accumulatedOutField", null);
                if (geometricProbe != null)
                    geometricProbe.clearChangeListeners();
                geometricProbe = null;
                if (indexProbe != null)
                    indexProbe.clearChangeListeners();
                indexProbe = null;
                if (inField instanceof IrregularField) 
                    for (CellSet cs : ((IrregularField)inField).getCellSets()) 
                        cs.addGeometryData(inField.getCoords(0));
                validateParamsAndSetSmart(true);
                
                if (inField instanceof RegularField) {
                    indexProbe = new IndexPointProbe();
                    indexProbe.setInData(inField, dataMappingParams);
                    indexProbe.addChangeListener(probeListener);
                    indexProbeGlyph = indexProbe.getGlyphGeometry();
                    currentProbe = indexProbe;
                }
                if (inField.getTrueNSpace() >= 2) {
                    geometricProbe = new GeometricPointProbe();
                    geometricProbe.setInData(inField, dataMappingParams);
                    geometricProbeGlyph = geometricProbe.getGlyph();
                    geometricProbe.addChangeListener(probeListener);
                    currentProbe = geometricProbe;
                }
                currentProbeGlyph = currentProbe.getGlyphGeometry();
                probeField = currentProbe.getSliceField();
                computeUI.setProbePanels(geometricProbe != null ? geometricProbe.getGlyphGUI() : null,
                                         indexProbe != null ?     indexProbe.getGlyphGUI() :     null);
                computeUI.getComponentDisplayController().setInField(inField);
                outField = null;
                labels.clearDisplays();
                newGraphedFieldSet = false;
                probeReady = canAddProbe = true;
                computeUI.enableAddGraph(probeReady && canAddProbe);
            }
        }
        doOutput();
    }
}
