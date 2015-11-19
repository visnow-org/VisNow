//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.basic.mappers.FlowVisualization;


import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.ComputeRegularFieldStreamlines;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.StreamlinesCore;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.ComputeIrregularFieldStreamlines;

import java.util.Arrays;
import java.util.List;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;

import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;


import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.ParameterProxy;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import pl.edu.icm.visnow.geometries.events.ColorEvent;
import pl.edu.icm.visnow.geometries.events.ColorListener;
import pl.edu.icm.visnow.geometries.objects.ColormapLegend;
import pl.edu.icm.visnow.geometries.parameters.ColormapLegendParameters;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.FrameRenderedEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.FrameRenderedListener;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEventListener;

import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.*;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.AnimatedStreamCore;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.AnimatedStreamParams;
import static pl.edu.icm.visnow.lib.utils.flowAnimationUtils.StreamlinesShared.*;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.GlyphFlowCore;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.GlyphFlowParams;

import pl.edu.icm.visnow.lib.gui.DownsizeUIShared;
import pl.edu.icm.visnow.lib.templates.visualization.modules.VisualizationModule;

import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.utils.field.AverageVectorLength;

import pl.edu.icm.visnow.lib.utils.field.FieldInterpolateToMesh;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.SeedPointParams;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 * <p>
 * Revisions above 564 modified by Szymon Jaranowski (s.jaranowski@icm.edu.pl),
 * University of Warsaw, Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class FlowVisualization extends VisualizationModule
{

    public static OutputEgg[] outputEggs = null;
    public static InputEgg[] inputEggs = null;

    private IrregularField inIrregularField;
    private RegularField inRegularField;
    private int[] downsizedStartPointsDims = null;
    GUI gui = null;

    private Field inField = null;

    private Field startPointsField;
    protected SeedPointParams seedPointParams = new SeedPointParams();
    private Field downsizedStartPointsField;

    private StreamlinesCore streamlines;

    private static final int PREFERRED_NUMBER_OF_START_POINTS = 3000;

    private int runQueue = 0;

    ProgressAgent progressAgent = ProgressAgent.getDummyAgent();
    
    private AnimatedStreamCore animatedStreamCore;
    private AnimatedStreamParams animatedStreamParams = new AnimatedStreamParams();
    
    private GlyphFlowCore glyphFlowCore;
    private GlyphFlowParams glyphFlowParams = new GlyphFlowParams();
    
    protected IrregularField outIrregularField = null;
    protected ColormapLegend colormapLegend = new ColormapLegend();

    public FlowVisualization()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name) {
                if (name != null) {
                    if (name.equals(ANIMATION_TYPE.getName())) 
                        updateAnimatedVisualization();
                    else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) 
                        startAction();
                    else if (name.equals(RUNNING_MESSAGE.getName()) && 
                             parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                        runQueue++;
                        startAction();
                    }
                }
            }
        });
        
        seedPointParams.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name) {
                if (name != null) {
                    if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) 
                        startAction();
                    else if (name.equals(RUNNING_MESSAGE.getName()) && 
                             parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                        runQueue++;
                        startAction();
                    }
                }
            }
        });
        
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                try {
                    gui = new GUI();
                    gui.setParameterProxy(parameters);
                    gui.setFlowPresentationParams(animatedStreamParams, glyphFlowParams);
                    gui.setDataMappingParams(dataMappingParams);
                    setPanel(gui);
                } catch (Exception e) {
                }
            }
        });
        
        ColormapLegendParameters legendParams = dataMappingParams.getColormapLegendParameters();
        legendParams.setEnabled(false);
        colormapLegend.setParams(legendParams);
        outObj.addGeometry2D(colormapLegend);
        dataMappingParams.addRenderEventListener(renderEventListener);
        outObj.setName("Streamlines");
    }
    
    private RenderEventListener renderEventListener = new RenderEventListener()
        {
            @Override
            public void renderExtentChanged(RenderEvent e)
            {
                if (animatedStreamCore != null)
                    animatedStreamCore.updateColors();
                if (glyphFlowCore != null)
                    glyphFlowCore.updateRendering(e);
                if (streamlines != null)
                    streamlines.updateColors();
            }
        };

    private FrameRenderedListener frameRenderedListener = new FrameRenderedListener()
    {
        @Override
        public void frameRendered(FrameRenderedEvent e)
        {
            if (animatedStreamCore != null)
                animatedStreamCore.setRenderDone(true);
            if (glyphFlowCore != null)
                glyphFlowCore.setRenderDone(true);
        }
    };
    
    @Override
    public FrameRenderedListener getFrameRenderedListener()
    {
        return frameRenderedListener;
    }
    
    public ColorListener getBackgroundColorListener()
    {
        return new ColorListener() {

            @Override
            public void colorChoosen(ColorEvent e) {
                if (animatedStreamCore != null)
                    animatedStreamCore.setBgrColor(e.getSelectedColor());
            }
            
        };
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
        List<Parameter> defaultParameters = DownsizeUIShared.createDefaultParametersAsList();
        defaultParameters.addAll(Arrays.asList(new Parameter[]{
            new Parameter<>(COMPONENT, "--------"),
            new Parameter<>(DOWNSIZE_IRREGULAR, 1),
            new Parameter<>(STEP, 0.002f),
            new Parameter<>(FWD_STEPS, 200),
            new Parameter<>(BCK_STEPS, 0),
            new Parameter<>(RUNNING_MESSAGE, RUN_DYNAMICALLY),
            new Parameter<>(META_IS_START_POINT_FIELD_REGULAR, true),
            new Parameter<>(META_VECTOR_COMPONENT_NAMES, new String[]{"--------"}),
            new Parameter<>(META_PREFERRED_STEPS, new float[]{1}),
            new Parameter<>(COMPUTE_PERIODICITY, false),
            new Parameter<>(ANIMATION_TYPE, 0)
        }));
        return defaultParameters.toArray(new Parameter[]{});
    }

    protected void validateParametersAndSetSmart(boolean resetAll, boolean recalculateDownsize)
    {
        parameters.setParameterActive(false);

        if (parameters.get(RUNNING_MESSAGE) == RUN_ONCE) parameters.set(RUNNING_MESSAGE, NO_RUN);

        parameters.set(META_IS_START_POINT_FIELD_REGULAR, startPointsField instanceof RegularField);
        String[] vectorComponentNames = inField.getVectorComponentNames();
        parameters.set(META_VECTOR_COMPONENT_NAMES, vectorComponentNames);

        if (resetAll) {
            parameters.set(COMPONENT, vectorComponentNames[0]);
            //calculate preferred steps
            double fieldExtent = 0;
            float[][] ext = inField.getExtents(); //powinno być z phys extents?
            for (int i = 0; i < 3; i++)
                fieldExtent += (ext[0][i] - ext[1][i]) * (ext[0][i] - ext[1][i]);

            float[] preferredSteps = new float[vectorComponentNames.length];
            int stepIndex = 0;
            for (String componentName : vectorComponentNames) {
                double vNorm = AverageVectorLength.compute(inField.getComponent(componentName));
                if (vNorm == 0.0) vNorm = 1.0; //this is to overcome divide by 0 for constant=0 fields
                preferredSteps[stepIndex++] = (float) (.0002 * Math.sqrt(fieldExtent) / vNorm);
            }
            parameters.set(META_PREFERRED_STEPS, preferredSteps);
            parameters.set(STEP, preferredSteps[0]);
            parameters.set(FWD_STEPS, 200);
            parameters.set(BCK_STEPS, 1);
            parameters.set(COMPUTE_PERIODICITY, false);
            parameters.set(ANIMATION_TYPE, 0);
        }
            
        if (resetAll || recalculateDownsize) {
            if (startPointsField instanceof RegularField) {
                int[] smartDownsize = DownsizeUIShared.getSmartDefault(((RegularField) startPointsField).getDims(), PREFERRED_NUMBER_OF_START_POINTS);
                parameters.set(DownsizeUIShared.META_DEFAULT_DOWNSIZE, smartDownsize,
                               DownsizeUIShared.DOWNSIZE, smartDownsize);
            } else
                parameters.set(DOWNSIZE_IRREGULAR, (int) (startPointsField.getNNodes() / PREFERRED_NUMBER_OF_START_POINTS));
        }
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        gui.update(clonedParameterProxy, setRunButtonPending);
    }
    
    protected void updateAnimatedVisualization()
    {
        if (outIrregularField == null)
            return;
        switch (parameters.get(ANIMATION_TYPE)) {
            case NO_ANIMATION:
                outObj.clearAllGeometry();
                outObj.addNode(streamlines.getGeometry());
                break;
            case STREAM_ANIMATION:
                animatedStreamParams.clearParameterChangeListeners();
                animatedStreamCore = new AnimatedStreamCore(outIrregularField,  
                                                            animatedStreamParams, 
                                                            dataMappingParams);
                animatedStreamCore.updateGeometry();
                outObj.clearAllGeometry();
                outObj.addNode(animatedStreamCore.getGeometry());
                break;
            case GLYPH_ANIMATION:
                outObj.clearAllGeometry();
                gui.getGlyphFlowGUI().setInData(outIrregularField, downsizedStartPointsDims);
                glyphFlowCore = new GlyphFlowCore(outIrregularField,  
                                                  glyphFlowParams, 
                                                  dataMappingParams);
                glyphFlowCore.updateColors();
                outObj.addNode(streamlines.getGeometry());
                outObj.addNode(glyphFlowCore.getGeometry());
        }
    }
    
    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null) {
            this.switchPanelToGUI();

            // 1. Get new fields from input ports.
            Field newInField = ((VNField) getInputFirstValue("inField")).getField();
            Field newStartPointsField = null;
            if (getInputFirstValue("startPoints") != null)
                newStartPointsField = ((VNField) getInputFirstValue("startPoints")).getField();
            if (newStartPointsField == null)
                newStartPointsField = newInField;

            // 1a. Set "Different Field" flags.
//            boolean hasDifferentDims = false;
            boolean isDifferentField = !isFromVNA() && (newInField != inField);//hasDifferentDims);

            boolean isAnyFieldDifferent = !isFromVNA() && (newInField != inField || newStartPointsField != startPointsField);

            inField = newInField;
            startPointsField = newStartPointsField;

            // 2. Validate parameters.             
            Parameters paramsClone;
            synchronized (parameters) {
                //XXX: this is not very "smart" - now downsize will be reset every time startpointfield is changed - as while manipulating regularfieldslice
                //should be considering startpointfield type (regular/irregular) and dimensions (if they are the same as previously then downsize should stay the same)
                validateParametersAndSetSmart(isDifferentField, isAnyFieldDifferent);
                // 2b. Clone parameters (local read-only copy).
                paramsClone = parameters.getReadOnlyClone();
            }

            // 3. Update GUI (GUI doesn't change parameters! Assuming correct set of parameters).
            notifyGUIs(paramsClone, isFromVNA() || isDifferentField, isFromVNA() || isAnyFieldDifferent);
            gui.streamlinesStatus(false);

            if (runQueue > 0 || paramsClone.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {

                // 4. Run computation and propagate.
                downsizedStartPointsField = StreamlinesCore.checkAndDownsizeStartPointsField(startPointsField, paramsClone);
                progressAgent = getProgressAgent(downsizedStartPointsField.getNNodes());
                if (inField instanceof RegularField) {
                    inIrregularField = null;
                    inRegularField = (RegularField) inField;
                    streamlines = new ComputeRegularFieldStreamlines(inRegularField, paramsClone, progressAgent);
                } else {
                    inRegularField = null;
                    inIrregularField = (IrregularField) inField;
                    streamlines = new ComputeIrregularFieldStreamlines(inIrregularField, paramsClone, progressAgent);
                }
                streamlines.setStartPoints(downsizedStartPointsField);
                streamlines.updateStreamlines();
                if (inField instanceof RegularField)
                    outIrregularField = (IrregularField)streamlines.getOutField();
                else
                    outIrregularField = (IrregularField) new FieldInterpolateToMesh(inField, streamlines.getOutField()).interpolate();
                if (outIrregularField != null) {
                    if (downsizedStartPointsField instanceof RegularField) {
                        downsizedStartPointsDims = ((RegularField)downsizedStartPointsField).getDims();
                        StringBuilder d = new StringBuilder("[");
                        for (int i = 0; i < downsizedStartPointsDims.length; i++) 
                            d.append(String.format(" %d ", downsizedStartPointsDims[i]));
                        d.append("]");
                        outIrregularField.setUserData(new String[] {"streamlines field: " +
                                                                    downsizedStartPointsField.getNNodes() + " streamlines",
                                                                    d.toString()});
                    }
                    else {
                        downsizedStartPointsDims = new int[]{(int)downsizedStartPointsField.getNNodes()};
                        outIrregularField.setUserData(new String[] {"streamlines field: " +
                                                                    downsizedStartPointsField.getNNodes() + " streamlines" });
                    }
                    outIrregularField.getComponent("steps").setAutoResetMapRange(true);
                    if (parameters.get(COMPUTE_PERIODICITY))
                        outIrregularField.addComponent(streamlines.computeApproximatePeriodicity());
                    dataMappingParams.setNodeData(outIrregularField);
                }
                streamlines.setDataMappingParams(dataMappingParams);
                streamlines.createStreamlinesGeometry();
                outObj.clearAllGeometry();
                outObj.addNode(streamlines.getGeometry());
                updateAnimatedVisualization();
                dataMappingParams.getColorMap0().addRenderEventListener(new RenderEventListener()
                {
                    @Override
                    public void renderExtentChanged(RenderEvent e)
                    {
                        if (animatedStreamCore != null)
                            animatedStreamCore.updateColors();
                        if (glyphFlowCore != null)
                            glyphFlowCore.updateColors();
                    }
                });
                gui.streamlinesStatus(true);
            }
        } else
            this.switchPanelToDummy();
    }
}
