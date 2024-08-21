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

package org.visnow.vn.lib.basic.mappers.SimpleIsosurface;

import org.visnow.vn.lib.utils.isosurface.IrregularFieldIsosurface;
import org.visnow.vn.lib.utils.isosurface.IsosurfaceEngine;
import org.visnow.vn.lib.utils.isosurface.IsosurfaceEngineParams;
import org.visnow.vn.lib.utils.isosurface.RegularFieldIsosurface;
import org.apache.log4j.Logger;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.parameters.RenderingParams;
import static org.visnow.vn.lib.basic.mappers.SimpleIsosurface.SimpleIsosurfaceShared.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.VisNowCallTrace;
import org.visnow.vn.lib.utils.field.SmoothTriangulation;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class SimpleIsosurface extends OutFieldVisualizationModule
{

    class SliceRemap implements org.visnow.vn.lib.utils.isosurface.RegularFieldIsosurface.SliceRemap
    {
        @Override
        public float[] remap(float[] slice, float val)
        {
            float[] remapped = new float[slice.length];
            for (int i = 0; i < slice.length; i++) {
                remapped[i] = slice[i] - val;
                if (remapped[i] == 0)
                    remapped[i] += .001f;
            }
            return remapped;
        }

    }

    private static final Logger LOGGER = Logger.getLogger(SimpleIsosurface.class);
    /**
     *
     * inField - a 3D field to create isosurface;
     * at least one scalar data component must be present.
     * <p>
     * outField - isosurface field will be created by update method -
     * can be void, can contain no node data (geometry only)
     *
     */
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field inField;
    protected SimpleIsosurfaceGUI computeUI = null;
    protected SmoothTriangulation smoother = new SmoothTriangulation();
    protected IsosurfaceEngine isosurfaceEngine;
    protected String lastComponent = "";
    protected float lastThr = -Float.MAX_VALUE;
    protected float lastTime = -Float.MAX_VALUE;
    protected int lastDown = -1;


    /**
     * Instantiates Isosurface module.
     */
    public SimpleIsosurface()
    {
        parameters.addParameterChangelistener((String name) -> startAction());
        parameters.get(THRESHOLD).addChangeListener(evt -> startAction());
        renderingParams.setDisplayMode(RenderingParams.SURFACE);
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new SimpleIsosurfaceGUI();
                computeUI.setParams(parameters);
                ui.addComputeGUI(computeUI);
                setPanel(ui);
            }
        });
        outObj.setName("isosurface");
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return SimpleIsosurfaceShared.createDefaultParameters();
    }

    int[] computeDown() 
    {
        if (!(inField instanceof RegularField))
            return null;
        int[] dims = ((RegularField)inField).getDims();
        int[] down = new int[dims.length];
        long nNodes = inField.getNNodes();
        double df = Math.pow(nNodes / (double)parameters.get(DOWNSIZED), 1./dims.length);
        for (int i = 0; i < dims.length; i++)
            down[i] = (int)Math.max(Math.min(df, dims[i] / 3), 1);
        return down;
    }

    public void update()
    {
        int dataIndex = parameters.get(THRESHOLD).getComponentIndex();
        float threshold = parameters.get(THRESHOLD).getValue();
        IsosurfaceEngineParams engineParams;
        if (inField instanceof RegularField) {
            int[] dims = ((RegularField) inField).getDims();
            int[] low = new int[dims.length];
            int[] down = computeDown();
//            int[] down = new int[dims.length];
//            long nNodes = inField.getNNodes();
//            double df = Math.pow(nNodes / (double) parameters.get(DOWNSIZED), 1. / dims.length);
//            for (int i = 0; i < dims.length; i++)
//                down[i] = (int) Math.max(Math.min(df, dims[i] / 3), 1);
            engineParams = new IsosurfaceEngineParams(dataIndex, down, low, dims,
                                                      0, false, false, false, false,
                                                      parameters.get(TIME));
        } else
            engineParams = new IsosurfaceEngineParams(dataIndex, null, null, null,
                                                      0, false, false, false, false,
                                                      parameters.get(TIME));

        outIrregularField = isosurfaceEngine.makeIsosurface(engineParams, threshold);
        if (outIrregularField == null)
            return;
        outIrregularField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());
        outIrregularField.setName(inField.getName() + "isosurface ");
        outField = outIrregularField;
        VisNowCallTrace.trace();
        prepareOutputGeometry();
        show();
        setOutputValue("isosurfaceField", new VNIrregularField(outIrregularField));
    }

    @Override
    public void onActive()
    {
        boolean toUpdate = false;
        if (getInputFirstValue("inField") != null) {
            Field newInField = ((VNField) getInputFirstValue("inField")).getField();
            boolean isNewField = !isFromVNA() && newInField != inField;
            if (isNewField) {
                inField = newInField;
                parameters.get(THRESHOLD).setContainer(inField);
                computeUI.updateDetailSlider(inField.getNNodes());
                if (inField instanceof RegularField) {
                    isosurfaceEngine = new RegularFieldIsosurface((RegularField) inField);
                    ((RegularFieldIsosurface)isosurfaceEngine).setSliceRemap(new SliceRemap());
                } else {
                    isosurfaceEngine = new IrregularFieldIsosurface((IrregularField) inField);
                }
                toUpdate = true;
            }
            if (!lastComponent.equals(parameters.get(THRESHOLD).getComponentName())) {
                lastComponent = parameters.get(THRESHOLD).getComponentName();
                toUpdate = true;
            }
            if (lastThr != parameters.get(THRESHOLD).getValue()) {
                lastThr = parameters.get(THRESHOLD).getValue();
                toUpdate = true;
            }
            if (lastTime != parameters.get(TIME)) {
                lastTime = parameters.get(TIME);
                toUpdate = true;
            }
            if (lastDown != parameters.get(DOWNSIZED)) {
                lastDown = parameters.get(DOWNSIZED);
                toUpdate = true;
            }
            if (toUpdate) {    
                update();
                toUpdate = false;
            }
        }
    }
}
