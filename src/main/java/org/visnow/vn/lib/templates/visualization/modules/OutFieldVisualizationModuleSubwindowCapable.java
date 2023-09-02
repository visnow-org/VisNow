// <editor-fold defaultstate="collapsed" desc="License"> 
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
 // </editor-fold> 

package org.visnow.vn.lib.templates.visualization.modules;

import org.visnow.vn.geometries.events.ProjectionEvent;
import org.visnow.vn.geometries.events.ProjectionListener;
import org.visnow.vn.geometries.objects.IrregularFieldGeometry;
import org.visnow.vn.geometries.objects.RegularField3DGeometry;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.geometries.viewer3d.subwindows.SubwindowsGUI;
import org.visnow.vn.lib.templates.visualization.guis.FieldVisualizationGUI;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.TimeStamper;


/**
 *
 * @author know
 */
public abstract class OutFieldVisualizationModuleSubwindowCapable extends OutFieldVisualizationModule
{
    protected MultiWindows multiWindows;
    protected SubwindowsGUI subwindowsUI;
    /**
     * Creates a new instance of OutFieldVisualizationModule
     */
    public OutFieldVisualizationModuleSubwindowCapable()
    {
        outObj = multiWindows = new MultiWindows();
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        SwingInstancer.swingRunAndWait(() -> 
            ui = new FieldVisualizationGUI());
        presentationParams.getDataMappingParams().getColorMap0().getComponentRange().setPrefereNull(false);
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                setPanel(ui);
            }
        });
        irregularFieldGeometry = new IrregularFieldGeometry(presentationParams);
        timestamp = TimeStamper.getTimestamp();
        outObj.setName("object" + timestamp);

        projectionListener = new ProjectionListener()
        {
            @Override
            public void projectionChanged(ProjectionEvent e)
            {
                locToWin = e.getLocalToWindow();
                if (fieldGeometry != null && fieldGeometry instanceof RegularField3DGeometry)
                    ((RegularField3DGeometry) fieldGeometry).updateProjection(locToWin);
            }
        };
    }
    
    public void setSubwindowsGUI()
    {
        SwingInstancer.swingRunAndWait(() -> {
            subwindowsUI = new SubwindowsGUI();
            subwindowsUI.setParams(multiWindows.getParams());
            ui.getPresentationGUI().addSubwindowGUI(subwindowsUI);
            ui.getPresentationGUI().setPresentationParams(presentationParams);
        });
        
    }
}
