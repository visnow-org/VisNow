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

package org.visnow.vn.lib.basic.mappers.PlanarSlice;

import java.util.Arrays;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.DataContainer;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.jscic.utils.CellSetGeometryUtilities;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.engine.core.ParameterProxy;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickListener;
import static org.visnow.vn.lib.basic.mappers.PlanarSlice.PlanarSliceShared.*;
import static org.visnow.vn.lib.basic.mappers.PlanarSlice.PlanarSliceShared.ProbeType.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import static org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyphParams.*;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindow;
import org.visnow.vn.geometries.viewer3d.subwindows.ImageContent;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModuleSubwindowCapable;
import org.visnow.vn.lib.utils.probeInterfaces.ProbeDisplay;
import org.visnow.vn.lib.utils.probeInterfaces.Probe;
import org.visnow.vn.lib.utils.slicing.*;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class PlanarSlice extends OutFieldVisualizationModuleSubwindowCapable
{

    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    protected Field inField = null;
    
    protected IrregularField probeField = null;
    
    protected GUI computeUI = null;
    
    ComponentFeature isoComponent = new ComponentFeature(sch -> sch.isRealNumeric());

    protected Probe currentProbe = null;
    protected BasicPlanarSlice geometricProbe;
    protected InteractiveGlyph geometricProbeGlyph;
    
    protected IndexProbe2D indexProbe;
    protected OpenBranchGroup indexProbeGlyph;
    protected IndexSliceParams indexProbeParams;
    
    protected OpenBranchGroup currentProbeGlyph;
    
    protected MultiSliceDisplay slicesDisplay = new MultiSliceDisplay();
    protected SliceDisplay pickedSlice = null;
    protected int windowWidth  = 500;
    protected int windowHeight = 500;
    protected boolean fromParams = false;
    
    private float[] minima, maxima;
    private boolean outputChanged = false;
    private int currentIndex = 0;
    
    protected void refreshDisplay()
    {
        slicesDisplay.updateDataMaps(ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams());
        if (outObj.getRenderingWindow() != null)
            outObj.getRenderingWindow().refresh();
    }
    
    protected RenderEventListener dataMapListener = new RenderEventListener() {
            @Override
            public void renderExtentChanged(RenderEvent e) {
                slicesDisplay.updateDataMaps(ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams());
                for (CanvasSubWindow window : multiWindows.getWindows()) 
                    for (ProbeDisplay display : slicesDisplay.getDisplays())  {
                        SliceDisplay sliceDisp = (SliceDisplay)display;
                        if (window.index == sliceDisp.getCurrentIndex()){
                             ((ImageContent)window.getContent()).updateImage(sliceDisp.getSliceImage());
                    }
                }
                refreshDisplay();
            }
        };
    
    protected ParameterChangeListener parameterListener = new ParameterChangeListener()
    {
        @Override
        public void parameterChanged(String name)
        {
            if (name == null)
                return;
            fromParams = true;
            boolean noOutfield = outField == null;
            switch (name) {
            case ADD_SLICE_AREA_STRING:
                probeField = currentProbe.getSliceAreaField();
                if (probeField == null)
                    return;
                pickedSlice = new SliceDisplay(probeField, dataMappingParams,
                                               currentProbe.getPlaneCenter(), 
                                               currentProbe.getPlaneX(), currentProbe.getPlaneY(), 
                                               currentProbe == geometricProbe ?
                                                               currentProbe.getRX() :
                                                               Float.MAX_VALUE,
                                               currentProbe == geometricProbe ?
                                                               currentProbe.getRY() :
                                                               Float.MAX_VALUE, 
                                                               parameters.get(SLICE_RESOLUTION));
                pickedSlice.setCurrentIndex(currentIndex);
                String u = inField.getCoordsUnits()[0];
                if (u.equals("1"))
                    u = "";
                SliceContent sliceContent = new SliceContent(multiWindows.getParams(), pickedSlice.getSliceImage(),
                                                             pickedSlice.getxExt(), pickedSlice.getyExt(), u);
                multiWindows.addCanvasSubWindow(new CanvasSubWindow(multiWindows, sliceContent, currentIndex, 
                                                                    currentProbe.getPlaneCenter()));
                currentIndex += 1;
                slicesDisplay.addDisplay(pickedSlice, probeField, dataMappingParams);
                dataMappingParams = ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams();
                outputChanged = true;
                startAction();
                break;
            case CLEAR_SLICES_STRING:
                outField = null;
                slicesDisplay.clearDisplays();
                multiWindows.clear();
                pickedSlice = null;
                outputChanged = true;
                startAction();
                break;   
            case REFRESH_SLICES_STRING:
                if (parameters.get(REFRESH_SLICES)) {
                    doOutput();
                    parameters.set(REFRESH_SLICES, false);
                }
                break;
            case TYPE_STRING:
                currentProbe.getGlyphGeometry().detach();
                if (geometricProbe != null && parameters.get(TYPE) == GEOMETRIC) {
                    currentProbe = geometricProbe;
                    fieldGeometry = irregularFieldGeometry;
                }
                else 
                    currentProbe = indexProbe;
                currentProbeGlyph = currentProbe.getGlyphGeometry();
                doOutput();
                break;
            case SLICE_RESOLUTION_STRING:
                slicesDisplay.setSlice2DResolution(parameters.get(SLICE_RESOLUTION));
                refreshDisplay();
                break;
            case TIME_STRING:
                slicesDisplay.setTime(parameters.get(TIME));
                if (outField != null)
                    outField.setCurrentTime(parameters.get(TIME));
                fieldGeometry.updateDataMap();
                refreshDisplay();
                break;
            default:
            }
            probeField = currentProbe.getSliceAreaField();
            if (noOutfield && outField != null) {
                prepareOutputGeometry();
            }
        }
    };
    
    PickListener graphPickingListener = new PickListener()
    {
        @Override
        public void pickChanged(PickEvent e)
        {
            pickedSlice = slicesDisplay.pickedDisplay(e.getEvt().getX(), e.getEvt().getY());
            if (pickedSlice != null) {
                refreshDisplay();
                for (ProbeDisplay slice : slicesDisplay.getDisplays())
                    slice.setSelected(false);
                pickedSlice.setSelected(true);
            }
        }
    };
    
    ChangeListener probeListener = new ChangeListener()
    {
        @Override
        public void stateChanged(ChangeEvent e)
        {
            fromParams = true;
            probeField = currentProbe.getSliceField();
            startAction();
        }
    };
    
    public PlanarSlice()
    {
        backGroundColorListener = new ColorListener()
        {
            @Override
            public void colorChoosen(ColorEvent e) 
            {
                for (ProbeDisplay display : slicesDisplay.getDisplays()) 
                    ((SliceDisplay)display).setBgr(e.getSelectedColor());
                refreshDisplay();
            }
        };
        
        parameters.addParameterChangelistener(parameterListener);
        
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                ui.getPresentationGUI().hideTransformPanel();
                ui.addComputeGUI(computeUI, "Probe");
                computeUI.setParameters(parameters);
                computeUI.setComponentFeature(isoComponent);
                setPanel(ui);
            }
        });
        outObj.addPickListener(graphPickingListener);
    }   
    

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return PlanarSliceShared.createDefaultParameters();
    }
    
    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        if (resetParameters) {
            parameters.set(TYPE, GEOMETRIC);
            parameters.set(ADD_SLICE_AREA, false);
            parameters.set(CLEAR_SLICES, false);
            parameters.set(REFRESH_SLICES, false);
            parameters.set(SLICE_RESOLUTION, 300);
            parameters.set(TIME, 0.f);
//            parameters.set(SHOW_ISOLINES, false);
//            parameters.set(ISO_COMPONENT, isoComponent);
//            parameters.set(ISO_THRESHOLDS, new float[]{});
        }
        parameters.setParameterActive(true);
    }
    
    
    @Override
    protected void notifySwingGUIs(ParameterProxy clonedParameterProxy, 
                                   boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }
    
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
    }
    
   
    protected void doOutput()
    {
        outputChanged = false;
        if (probeField == null) 
            setOutputValue("currentOutField", null);
        else
            setOutputValue("currentOutField", new VNIrregularField(probeField));
        outField = slicesDisplay.getMergedField();
        if (outField == null)
            setOutputValue("accumulatedOutField", null);
        else 
            setOutputValue("accumulatedOutField", new VNIrregularField((IrregularField)outField));
        prepareOutputGeometry();
        ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams().addRenderEventListener(dataMapListener);
        show();
    }
    
    @Override
    protected synchronized void show()
    {   
//        outObj.clearGeometries2D();
//        outObj.addGeometry2D(fieldGeometry.getColormapLegend());
//        outObj.addGeometry2D(slicesGeometry);
        currentProbe.getGlyphGeometry().detach();
        slicesDisplay.getParentSlicesGroup().detach();
        outObj.addNode(currentProbe.getGlyphGeometry());
        outObj.addNode(slicesDisplay.getParentSlicesGroup());
        outObj.setExtents(inField.getPreferredExtents());
        ui.showPresentation();
    }
    
    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null) {
            outObj.clearAllGeometry();
            outObj.clearGeometries2D();
            return;
        }
        if (fromParams) 
            fromParams = false;
        else {
            Field newField = ((VNField) getInputFirstValue("inField")).getField();
            boolean isDifferentField = (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
            boolean isNewField = newField != inField;
            inField = newField;
            dataMappingParams.setInData(inField, (DataContainer)null);
            isoComponent.setContainerSchema(inField.getSchema());
            validateParamsAndSetSmart(isDifferentField && !isFromVNA());
            notifyGUIs(parameters, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

            if (isNewField) {
                if (geometricProbe != null)
                    geometricProbe.clearChangeListeners();
                if (indexProbe != null)
                    indexProbe.clearChangeListeners();
                if (currentProbeGlyph != null)
                    currentProbeGlyph.detach();
                slicesDisplay.clearDisplays();
                indexProbe = null;
                if (inField instanceof IrregularField) {
                    CellSetGeometryUtilities.addGeometryDataToCellSets(((IrregularField) inField).getCellSets(), inField.getCoords(0));
                }
                currentProbe = geometricProbe = new BasicPlanarSlice(presentationParams);
                geometricProbe.setInData(inField, dataMappingParams);
                geometricProbeGlyph = geometricProbe.getGlyph();
                int visibleWidgets = U_ROT_VIS   | V_ROT_VIS   | W_ROT_VIS |
                                     U_TRANS_VIS | V_TRANS_VIS |W_TRANS_VIS |
                                     U_RANGE_VIS | V_RANGE_VIS | 
                                     SCALE_VIS   | AXES_VIS;
                geometricProbeGlyph.getParams().setVisibleWidgets(visibleWidgets);
                geometricProbeGlyph.getComputeUI().updateWidgetVisibility();
                geometricProbeGlyph.getParams().setShow(true);
                geometricProbe.addChangeListener(probeListener);
                if (inField instanceof RegularField) {
                    indexProbe = new IndexProbe2D();
                    indexProbe.setInData(inField, dataMappingParams);
                    indexProbeGlyph = indexProbe.getGlyphGeometry();
                    indexProbe.addChangeListener(probeListener);
                }
                computeUI.setProbePanels(geometricProbe != null ? geometricProbe.getGlyphGUI() : null,
                                         indexProbe != null ?     indexProbe.getGlyphGUI() :     null);
                currentProbeGlyph = currentProbe.getGlyphGeometry();
                outField = null;
                probeField = currentProbe.getSliceAreaField();
                prepareOutputGeometry();
                fieldGeometry = irregularFieldGeometry;
                dataMappingParams = ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams();
                dataMappingParams.getTransparencyParams().getComponentRange().setComponentSchema((DataArraySchema)null);
                dataMappingParams.addRenderEventListener(dataMapListener);
                if (indexProbe != null)
                    indexProbe.setDataMappingParams(dataMappingParams);
                slicesDisplay.updateDataMaps(ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams());
                geometricProbe.setDataMappingParams(dataMappingParams);
                outField = null;
                setOutputValue("outField", null);
                computeUI.setTimeRange(inField.getStartTime(), inField.getEndTime());
                show();
            }
        }
        if (outputChanged)
            doOutput();
    }
}
