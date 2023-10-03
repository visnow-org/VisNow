
 /// <editor-fold defaultstate="collapsed" desc="License"> 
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

package org.visnow.vn.geometries.viewer3d.subwindows;

import org.visnow.vn.geometries.parameters.SubwindowsParams;
import java.util.HashSet;
import java.util.Set;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;

/**
 *
 * @author know
 */
public class MultiWindows
{
    protected DataMappedGeometryObject parentObj = null;
    protected SubwindowsParams params = new SubwindowsParams();
    protected Set<CanvasSubWindow> windows = new HashSet<>();
    protected CanvasSubWindow currentWindow = null;
    protected boolean isSelected;
    private   ModuleCore moduleCore;
    
    public MultiWindows(DataMappedGeometryObject parent)
    {   
        this.parentObj = parent;
        params.addChangeListener(evt -> {
            if (params.isReset())
               reset();
            refreshView();
        });
    }
    
    public void setModuleCore(ModuleCore mod)
    {
        moduleCore = mod;
    }
    
    public void updataModuleSelectionStatus(boolean status)
    {
        for (CanvasSubWindow window : windows) 
            window.status = status ? 
                            SubwindowsParams.Status.MODULE_ACTIVE :
                            SubwindowsParams.Status.INACTIVE;
        refreshView();
    }

    public void clear()
    {
        windows.clear();
    }
    
    public void addCanvasSubWindow(CanvasSubWindow w)
    {
        windows.add(w);
        refreshView();
    }

    public void removeWindow(CanvasSubWindow w)
    {
        windows.remove(w);
        refreshView();
    }

    public Set<CanvasSubWindow> getWindows()
    {
        return windows;
    }

    public ModuleCore getModuleCore()
    {
        return moduleCore;
    }

    public SubwindowsParams getParams()
    {
        return params;
    }
    
    public void reset()
    {
        for (CanvasSubWindow window : windows) 
            window.reset();
        refreshView();
    }

    public void setTitles(String[] titles)
    {
        for (CanvasSubWindow window : windows) 
            if (window.index >= 0 && window.index < titles.length)
                window.title = titles[window.index];
        refreshView();
    }
    
    public int size()
    {
        return windows.size();
    }
    
    public void refreshView()
    {
        if (parentObj != null && parentObj.getCurrentViewer() != null)
            parentObj.getCurrentViewer().refresh();
    }
}
