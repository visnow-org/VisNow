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
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.LightDirectionListener;
import org.visnow.vn.geometries.events.ProjectionListener;
import org.visnow.vn.geometries.events.ResizeListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.FrameRenderedListener;
import org.visnow.vn.lib.utils.events.MouseRestingListener;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public interface RenderWindowListeningModule
{
    public ColorListener getBackgroundColorListener();

    public ProjectionListener getProjectionListener();
    
    public LightDirectionListener getLightDirectionListener();

    public Pick3DListener getPick3DListener();

    public FrameRenderedListener getFrameRenderedListener();
    
    public MouseListener getMouseListener();
    
    public MouseMotionListener getMouseMotionListener();
    
    public MouseRestingListener getMouseRestingListener();
    
    public ResizeListener getResizeListener();

}
