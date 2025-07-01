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

package org.visnow.vn.lib.templates.visualization.modules;

import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.LightDirectionListener;
import org.visnow.vn.geometries.events.ProjectionEvent;
import org.visnow.vn.geometries.events.ProjectionListener;
import org.visnow.vn.geometries.events.ResizeListener;
import org.visnow.vn.geometries.objects.GeometryObject;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.FrameRenderedListener;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.lib.templates.visualization.guis.SubwindowsModuleGUI;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.events.MouseRestingListener;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public abstract class SubwindowsVisualizationModule extends ModuleCore implements RenderWindowListeningModule
{
    protected GeometryObject outObj = new GeometryObject();
    protected MultiWindows multiWindows;
    protected SubwindowsModuleGUI subwindowsModuleUI = new SubwindowsModuleGUI();
    protected LocalToWindow locToWin;
    protected ProjectionListener projectionListener = null;
    protected ColorListener backGroundColorListener = null;
    public static OutputEgg geometryOutput = new OutputEgg("outObj", VNGeometryObject.class, 1);
    
    public class ModuleIdData
    {
        protected SubwindowsVisualizationModule module;

        public ModuleIdData(SubwindowsVisualizationModule module)
        {
            this.module = module;
        }

        public String getModuleId()
        {
            return this.module.getName();
        }

        public SubwindowsVisualizationModule getModule()
        {
            return module;
        }
    }

    /**
     * Creates a new instance of SubwindowsVisualizationModule
     */
    public SubwindowsVisualizationModule()
    {
        super();
        outObj.setCreator(this);
        multiWindows = new MultiWindows(outObj);
        multiWindows.setModuleCore(this);
        outObj.setMultiWindows(multiWindows);
        subwindowsModuleUI.getSubwindowsGUI().setParams(multiWindows.getParams());
        projectionListener = (ProjectionEvent e) -> locToWin = e.getLocalToWindow();
        super.setPanel(subwindowsModuleUI);
    }

    @Override
    public void onSelectedChanged()
    {
        multiWindows.updataModuleSelectionStatus(isSelected());
    }
    
    @Override
    public ColorListener getBackgroundColorListener()
    {
        return backGroundColorListener;
    }

    @Override
    public FrameRenderedListener getFrameRenderedListener()
    {
        return null;
    }

    @Override
    public ProjectionListener getProjectionListener()
    {
        return projectionListener;
    }

    protected void visInitFinished()
    {
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));    
        setOutputValue("outObj", new VNGeometryObject(outObj));
    }

    @Override
    public final void onInitFinished()
    {
        //UWAGA - nie zamieniać kolejności wywołania dwóch kolejnych linii.
        //Powoduje to zawieszanie VN przy uzyciu File -> Open data.
        visInitFinished();
        onInitFinishedLocal();
    }

    public void onInitFinishedLocal()
    {
    }

    @Override
    public void onDelete()
    {
        multiWindows.clear();
        outObj.detach();
    }

    public MouseListener getMouseListener()
    {
        return null;
    }

    @Override
    public Pick3DListener getPick3DListener()
    {
        return parameters.getPick3DListener();
    }

    @Override
    public MouseRestingListener getMouseRestingListener()
    {
        return null;
    }

    public MouseMotionListener getMouseMotionListener()
    {
        return null;
    }

    @Override
    public ResizeListener getResizeListener()
    {
        return null;
    }
    
    
    @Override
    public LightDirectionListener getLightDirectionListener()
    {
        return null;
    }
}
