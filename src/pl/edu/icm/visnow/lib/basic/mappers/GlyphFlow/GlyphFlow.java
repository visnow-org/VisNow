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
 exception statement from your version. */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.mappers.GlyphFlow;

import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.GlyphFlowCore;
import pl.edu.icm.visnow.lib.utils.flowAnimationUtils.GlyphFlowParams;
import pl.edu.icm.visnow.lib.templates.visualization.modules.VisualizationModule;

import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;

import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.jscic.Field;

import pl.edu.icm.visnow.lib.utils.SwingInstancer;

import pl.edu.icm.jscic.DataContainerSchema;

import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.FrameRenderedEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.FrameRenderedListener;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEventListener;


/**
 * 
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University, Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public class GlyphFlow extends VisualizationModule
{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    private GlyphFlowCore core;
    
    
    private GlyphFlowParams params;
    
    private Field inField = null;
    private int[] startDims;
    private int nStreamlines = 0;

    private boolean fromUI = false;
    
    private GlyphFlowGUI gui = null;
    
    public GlyphFlow()
    {
        parameters = params = new GlyphFlowParams();
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                gui = new GlyphFlowGUI();
                gui.setParams(params);
                setPanel(gui);
            }
        });
        dataMappingParams.addRenderEventListener(renderEventListener);
    }
    
    private RenderEventListener renderEventListener = new RenderEventListener()
    {
        @Override
        public void renderExtentChanged(RenderEvent e)
        {
            if (core != null)
                core.updateRendering(e);
        }
    };
    
    private FrameRenderedListener frameRenderedListener = new FrameRenderedListener()
    {
        @Override
        public void frameRendered(FrameRenderedEvent e)
        {
            if (core != null)
                core.setRenderDone(true);
        }
    };
    
    @Override
    public FrameRenderedListener getFrameRenderedListener()
    {
        return frameRenderedListener;
    }

    @Override
    public void onActive()
    {
        if (!fromUI) {
            if (getInputFirstValue("inField") == null)
                return;
            Field inFld = ((VNField) getInputFirstValue("inField")).getField();
            if (inFld == null || inFld == inField || 
                inFld.getUserData() == null ||
                inFld.getUserData().length == 0 ||
                !inFld.getUserData()[0].startsWith("streamlines field: ")) 
                return;
            inField = inFld;
            String[] items = inField.getUserData()[0].split(" +");
            nStreamlines = Integer.parseInt(items[2]);
            if (inField.getUserData().length > 1) {
                items = inField.getUserData()[1].split(" +");
                startDims = new int[items.length - 2];
                for (int i = 0; i < startDims.length; i++) 
                    startDims[i] = Integer.parseInt(items[i + 1]);
            }
            else
                startDims = new int[] {nStreamlines};
            dataMappingParams.setInData(inField, (DataContainerSchema)null);
            params.clearParameterChangeListeners();
            params.setDims(startDims);
            gui.setInData(inField, startDims, dataMappingParams);
            core = new GlyphFlowCore(inField,  params, dataMappingParams);
            outObj.addNode(core.getGeometry());
        }
        core.updateColors();
        fromUI = false;
    }
}
