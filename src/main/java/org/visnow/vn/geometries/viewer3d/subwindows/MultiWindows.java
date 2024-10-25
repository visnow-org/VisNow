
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
import org.visnow.vn.geometries.objects.GeometryObject;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;

/**
 *
 * @author know
 */
public class MultiWindows
{
    protected GeometryObject parentObj = null;
    protected SubwindowsParams params = new SubwindowsParams();
    protected Set<CanvasSubWindow> windows = new HashSet<>();
    protected CanvasSubWindow currentWindow = null;
    protected boolean isSelected;
    protected ModuleCore moduleCore;
    protected boolean isBanners = false;
    protected OpenBranchGroup  banners = new OpenBranchGroup("banners");
    
    public MultiWindows(GeometryObject parent)
    {   
        this.parentObj = parent;
        params.addChangeListener(evt -> {
            if (params.isBanners() != isBanners) {
                isBanners = params.isBanners();
                try {
                    banners.detach();
                    banners.removeAllChildren();
                } catch (Exception e) {
                }
            }
            if (isBanners)
                refreshBanners();
            if (params.isReset())
               reset();
            refreshView();
        });
    }
    
    public void refreshBanners()
    {
        banners.removeAllChildren();
        for (CanvasSubWindow window : windows)
            if (window.isBanner()) {
                OpenBranchGroup banner = window.createBanner(null);
                banners.addChild(banner);
            }
        if (banners.getParent() == null)
            parentObj.getGeometryObj().addChild(banners);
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
    
    public float radius()
    {
        float[][] xt = parentObj.getCurrentViewer().getRootExtents();
        float r = 0;
        for (int i = 0; i < 3; i++)
            r += (xt[1][i] - xt[0][i]) * (xt[1][i] - xt[0][i]);
        return (float)Math.sqrt(r);
    }
    
    public void refreshView()
    {
        if (parentObj != null && parentObj.getCurrentViewer() != null) {
            float[][] xt = parentObj.getExtents();
            for (CanvasSubWindow window : windows) {
                float[] pt = window.point3d;
                for (int i = 0; i < pt.length; i++) {
                    if (xt[0][i] > pt[i])
                        xt[0][i] = pt[i];
                    
                    if (xt[1][i] < pt[i])
                        xt[1][i] = pt[i];
                }
            }
            parentObj.getCurrentViewer().refresh();
        }
    }
}
