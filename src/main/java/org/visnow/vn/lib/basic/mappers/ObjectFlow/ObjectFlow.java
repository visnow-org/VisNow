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

package org.visnow.vn.lib.basic.mappers.ObjectFlow;

import java.awt.Color;
import java.awt.Font;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.objects.GeometryObject;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.FrameRenderedListener;
import static org.visnow.vn.lib.basic.mappers.ObjectFlow.ObjectFlowShared.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * Main class of time select/animate module
 * <p>
 * @author Krzysztof S. Nowinski (know@icm.edu.pl), University of Warsaw ICM
 * @author Jędrzej M. Nowosielski (jnow@icm.edu.pl), University of Warsaw ICM
 */
public class ObjectFlow extends OutFieldVisualizationModule
{
    class Clock extends Geometry2D
    {

        @Override
        public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
        {
            Color c = vGraphics.getColor();
            vGraphics.setColor(parameters.get(COLOR));
            int fontSize =  6 + w / 100;
            vGraphics.setFont(new Font("Dialog", 0, fontSize));
            vGraphics.drawString(timeString, w / 2, h - 2 * fontSize);
            vGraphics.setColor(c);
        }
    }


    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field inField;
    protected ObjectFlowGUI computeUI = new ObjectFlowGUI();
    protected ObjectFlowShared params;
    protected RegularField inRegularField = null;
    protected IrregularField inIrregularField = null;
    protected boolean fromParams = false;
    protected String timeString = "clock 0";
    protected Geometry2D clock = new Geometry2D() {
        @Override
        public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h) {
            Color c = vGraphics.getColor();
            vGraphics.setColor(parameters.get(COLOR));
            int fontSize =  6 + w / 100;
            vGraphics.setFont(new Font("Dialog", 0, fontSize));
            vGraphics.drawString(timeString, w / 2, h - 2 * fontSize);
            vGraphics.setColor(c);
        }
    };

    /**
     * Creates a new instance of the module main class
     */
    public ObjectFlow()
    {
        outObj.setName("animation");
        parameters.addParameterChangelistener((String name) -> {
            fromParams = true;
            if (outField == null)
                return;
            outField.setCurrentTime(parameters.get(TIME_FRAME));
            updateTimeString();
            if (outField.hasMask()) {
                show();
            } else {
                if (outField.getCurrentCoords() != null) {
                    fieldGeometry.updateCoords(outField.getCurrentCoords());
                }
                fieldGeometry.updateDataMap();
            }

            if (outObj.getCurrentViewer() != null) {
                outObj.getCurrentViewer().setWaitForExternalTrigger(parameters.get(CONTINUOUS_UPDATE));
            }

            if (!parameters.get(ADJUSTING) || parameters.get(CONTINUOUS_UPDATE)) {
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(() -> {
            ui.addComputeGUI(computeUI);
            setPanel(ui);
            computeUI.setParameters(parameters);
        });
        outObj.addGeometry2D(clock);
        setOutputValue("outObj", new VNGeometryObject(outObj));
//        setOutputValue("clock", new VNGeometryObject(clock));
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return ObjectFlowShared.createDefaultParameters();
    }

    private void updateTimeString()
    {
        String unit =  inField.getTimeUnit();
        if (unit == null || unit.isEmpty() ||
            unit.equalsIgnoreCase("si") || unit .equalsIgnoreCase("1"))
            unit = " ";
        String format = parameters.get(FORMAT);
        float t = parameters.get(TIME_FRAME);
        try {
            if (format.matches(".*%[0-9]*s.*"))
                timeString = String.format(format, t, unit);
            else
                timeString = String.format(format, t);
        } catch (Exception e) {
            timeString = String.format("t = %6.2f", t);
        }
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);

        float startTime = parameters.get(START_TIME);
        float endTime = parameters.get(END_TIME);
        float timeFrame = parameters.get(TIME_FRAME);

        // 1.  validate parameters
        parameters.set(META_TIME_UNIT, inField.getTimeUnit());
        parameters.set(META_START_TIME, inField.getStartTime());
        parameters.set(META_END_TIME, inField.getEndTime());

        if (startTime < inField.getStartTime()) {
            parameters.set(START_TIME, inField.getStartTime());
        }
        if (endTime > inField.getEndTime()) {
            parameters.set(END_TIME, inField.getEndTime());
        }

        if (getInputFirstValue("timeMoment") != null) {
            float frameFromModulePort = (Float) getInputFirstValue("timeMoment");
            if (frameFromModulePort != timeFrame) {
                timeFrame = frameFromModulePort;
                parameters.set(TIME_FRAME, timeFrame);
            }
        }

        if (timeFrame >= parameters.get(END_TIME)) {
            parameters.set(TIME_FRAME, parameters.get(END_TIME));
        }

        if (timeFrame < parameters.get(START_TIME)) {
            parameters.set(TIME_FRAME, parameters.get(START_TIME));
        }

        // 2. reset parameters / set smart values
        if (resetParameters) {
            parameters.set(NUMBER_OF_FRAMES, inField.getNFrames());
            parameters.set(START_TIME, inField.getStartTime());
            parameters.set(END_TIME, inField.getEndTime());
            parameters.set(TIME_FRAME, inField.getCurrentTime());

            if (getInputFirstValue("timeMoment") != null) {
                float frameFromModulePort = (Float) getInputFirstValue("timeMoment");
                if (frameFromModulePort != parameters.get(TIME_FRAME) && frameFromModulePort >= parameters.get(START_TIME) && frameFromModulePort < parameters.get(END_TIME)) {
                    parameters.set(TIME_FRAME, frameFromModulePort);
                }
            }
        }
        parameters.setParameterActive(true);
    }

    @Override
    protected void visInitFinished()
    {
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        outObj2DStruct.setParentModulePort(this.getName() + ".out.outObj");
        outObj.addGeometry2D(clock);
        setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
//        setOutputValue("clock",  new VNGeometryObject(clock));
    }

    @Override
    public void onInitFinishedLocal()
    {
        outObj.setCreator(this);
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully);
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null) {
            if (!fromParams) {
                //1. get new field
                Field newInField = ((VNField) getInputFirstValue("inField")).getField();

                //1a. set "different Field" flag
                boolean isDifferentField = !isFromVNA() && (inField == null || newInField != inField);
                boolean isNewField = (newInField != inField);
                inField = newInField;

                Parameters p;
                synchronized (parameters) {
                    //2. validate params
                    validateParamsAndSetSmart(isDifferentField);
                    //2b. clone param (local read-only copy)
                    p = parameters.getReadOnlyClone();
                }

                //3. update gui (ObjectFlowGUI doesn't change parameters !!!!!!!!!!!!! - assuming correct set of parameters)
                notifyGUIs(p, isDifferentField || isFromVNA(), false);

                //4. run computation and propagate
                if (inField != null) {
                    if (getInputFirstValue("timeMoment") != null && outField != null) {

                        outField.setCurrentTime(parameters.get(TIME_FRAME));
                        if (outField.hasMask()) {
                            show();
                        } else {
                            if (outField.getCurrentCoords() != null) {
                                fieldGeometry.updateCoords(outField.getCurrentCoords());
                            }
                            fieldGeometry.updateDataMap();
                        }

                        if (outObj.getCurrentViewer() != null) {
                            outObj.getCurrentViewer().setWaitForExternalTrigger(false);
                        }
                    }

                    if (isNewField || isFromVNA() || outField == null) {
                        outField = inField.cloneShallow();
                        prepareOutputGeometry();
                    }

                } else {
                    outField = null;
                }

                //create default presentation of outField
                show(); //and send it to output
            }
            if (outField != null) {
                outField.setCurrentTime(parameters.get(TIME_FRAME));
                outField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());

                if (outField instanceof RegularField) {
                    setOutputValue("outRegularField", new VNRegularField((RegularField) outField));
                    setOutputValue("outIrregularField", null);
                    setOutputValue("outPointField", null);
                } else if (outField instanceof IrregularField) {
                    setOutputValue("outRegularField", null);
                    setOutputValue("outIrregularField", new VNIrregularField((IrregularField) outField));
                    setOutputValue("outPointField", null);
                } else if (outField instanceof PointField) {
                    setOutputValue("outRegularField", null);
                    setOutputValue("outIrregularField", null);
                    setOutputValue("outPointField", new VNPointField((PointField)outField));
                }
                else {
                    setOutputValue("outRegularField", null);
                    setOutputValue("outIrregularField", null);
                    setOutputValue("outPointField", null);
                }
                updateTimeString();
        outObj.addGeometry2D(clock);
                setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
//                setOutputValue("clock",  new VNGeometryObject(clock));
            }
        } else {
            this.switchPanelToDummy();
        }

    }

    @Override
    public FrameRenderedListener getFrameRenderedListener()
    {
        return computeUI.getFrameRenderedListener();
    }
}
