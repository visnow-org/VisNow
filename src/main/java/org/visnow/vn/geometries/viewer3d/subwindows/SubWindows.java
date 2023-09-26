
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

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.swing.event.ChangeEvent;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.application.application.Application;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.ResizeListener;
import org.visnow.vn.geometries.parameters.GlobalSubwindowsParams;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.gui.events.ReplyingMouseListener;
import org.visnow.vn.gui.events.ReplyingMouseMotionListener;
import org.visnow.vn.lib.utils.events.MouseRestingEvent;
import org.visnow.vn.lib.utils.events.MouseRestingListener;
import org.visnow.vn.lib.utils.sort.IndirectCollectionSort;

/**
 *
 * @author know
 */
public class SubWindows
{
    
    protected final Display3DPanel parentPanel;
    protected Application application;
    protected final GlobalSubwindowsParams params = new GlobalSubwindowsParams();
    protected final Set<MultiWindows> multiWindowsSet = new HashSet<>();
    protected final Set<CanvasSubWindow> windows = new HashSet<>();
    protected CanvasSubWindow currentWindow = null;
    protected boolean isSelected;
    private int lastW = -1, lastH = -1;
    private int lastXClick = -1, lastYClick = -1;
    private int[] origDrag = {0,0};
    
    // listeners
    protected final ResizeListener resizeListener = e -> {
            if (e.getWidth() != lastW || e.getHeight() != lastH) {
                lastW = e.getWidth();
                lastH = e.getHeight();
            }
        };
    
    protected final ColorListener backgroundColorListener = (ColorEvent e) -> {
            params.setWindowBgrColor(e.getSelectedColor());
        };
    
    protected final MouseMotionListener mouseMotionListener = new ReplyingMouseMotionListener()
        {
            @Override
            public void mouseDragged(MouseEvent e)
            {
                currentWindow.setDrag(new int[]{e.getX() - origDrag[0], 
                                                e.getY() - origDrag[1]});
                refreshView();
            }

            @Override
            public void mouseMoved(MouseEvent e)
            {
            }

            @Override
            public boolean reply()
            {
                return currentWindow != null;
            }
        };
    
    private void updateWindowStatus()
    {
        for (MultiWindows multiWindows : multiWindowsSet) {
            SubwindowsParams.Status status = multiWindows.getModuleCore().isSelected() ?
                                             SubwindowsParams.Status.MODULE_ACTIVE :
                                             SubwindowsParams.Status.INACTIVE;
            for (CanvasSubWindow window : multiWindows.getWindows()) 
                window.status = status;
        }
    }
    
    protected final MouseListener mouseListener = new ReplyingMouseListener()
        {
            private boolean selectedAreaPressed = false;

            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (windows.isEmpty())
                    return;
                if (e.getButton() ==  MouseEvent.BUTTON1 && 
                   (e.getX() != lastXClick || e.getY() != lastYClick)) {
                    lastXClick = e.getX();
                    lastYClick = e.getY();
                    currentWindow = null;
                    for (MultiWindows multiWindows : multiWindowsSet) {
                        for (CanvasSubWindow window : multiWindows.getWindows()) {
                            if (window.topBarClicked(e)) {
                                if (window.isRemoving()) {
                                    windows.remove(window);
                                    break;
                                }
                                else {
                                    for (MultiWindows mW : multiWindowsSet)
                                        mW.getModuleCore().setSelected(false);
                                    currentWindow = window;
                                    ModuleCore core = multiWindows.getModuleCore();
                                    core.setSelected(true);
                                    if (application != null)
                                        application.getFrames().getGuiPanel().selectModule(core.getName());
                                }
                            }
                        }
                        
                    }
                    updateWindowStatus();
                    refreshView();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (windows.isEmpty())
                    return;
                for (MultiWindows mW : multiWindowsSet)
                    mW.getModuleCore().setSelected(false);
                origDrag[0] = e.getX();
                origDrag[1] = e.getY();
                updateWindowStatus();
                selectedAreaPressed = false;
                currentWindow = selectPressed(e);
                selectedAreaPressed = currentWindow != null;
            }

            @Override
            public void mouseReleased(MouseEvent e) 
            {
                if (currentWindow == null)
                    return;
                currentWindow.mouseReleased(e.getX(), e.getY());
                currentWindow = null;
                selectedAreaPressed = false;
            }

            @Override
            public void mouseEntered(MouseEvent e) {}

            @Override
            public void mouseExited(MouseEvent e) {}

            @Override
            public boolean reply()
            {
                return selectedAreaPressed;
            }
        };

    protected final MouseRestingListener mouseRestingListener = new MouseRestingListener()
        {
            @Override
            public void mouseResting(MouseRestingEvent e)
            {
                for (CanvasSubWindow window : windows) {
                    window.setDisplayingTooltip(false);
                    if (window.shouldDisplayTooltip(e.getX(), e.getY())) {
                        window.setDisplayingTooltip(true);
                        break;
                    }
                }
            }
            @Override
            public void stateChanged(ChangeEvent e)
            {
                for (CanvasSubWindow window : windows) 
                    window.setDisplayingTooltip(false);
            }
        };
 
    public SubWindows(Display3DPanel parentPanel)
    {   
        this.parentPanel = parentPanel;
        parentPanel.addBgrColorListener(backgroundColorListener);
        parentPanel.addMouseListener(mouseListener);
        parentPanel.addMouseMotionListener(mouseMotionListener);
        parentPanel.addMouseRestingListener(mouseRestingListener);
        parentPanel.addResizeListener(resizeListener);
        params.setChangeListener(evt -> refreshView());
    }

    public void setApplication(Application application)
    {
        this.application = application;
    }
           
    public void clear()
    {
        windows.clear();
    }
    
    public void registerSubWindows(MultiWindows w)
    {
        multiWindowsSet.add(w);
        w.getParams().setGlobalParams(params);
        updateWindows();
        refreshView();
    }
    
    public void unregisterSubWindows(MultiWindows w)
    {
        System.out.println("unregistering " + w);
        multiWindowsSet.remove(w);
        updateWindows();
        refreshView();
    }
    
    private void updateWindows()
    {
        windows.clear();
        for (MultiWindows multiWindows : multiWindowsSet) 
            windows.addAll(multiWindows.windows);
        
    }

    public Set<CanvasSubWindow> getWindows()
    {
        return windows;
    }
    
    public CanvasSubWindow selectPressed(MouseEvent evt)
    {
        int[] evtCoords = new int[] {evt.getX(), evt.getY()};
            for (MultiWindows multiWindows : multiWindowsSet) 
                for (CanvasSubWindow window : multiWindows.getWindows()) {
                if ((window.topBarPressed(evtCoords) ||
                    window.lowerLeftCornerPressed(evtCoords) ||
                    window.lowerRightCornerPressed(evtCoords)) &&
                    application != null) {
                    ModuleCore core = multiWindows.getModuleCore();
                    core.setSelected(true);
                    application.getFrames().getGuiPanel().selectModule(core.getName());
                    return window;
                }
            }
        return null;
    }
    
    public boolean isEmpty()
    {
        return multiWindowsSet == null || multiWindowsSet.isEmpty();
    }
    
    public int size()
    {
        return windows.size();
    }
    
    public void refreshView()
    {
        parentPanel.refresh();
    }
    
    
    public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        params.setWindowDimensions(width, height);
        params.setWindowBgrColor(parentPanel.getBackgroundColor());
        updateWindows();
        for (CanvasSubWindow window : windows) 
            window.prepare3DLocation(ltw);
        ArrayList<CanvasSubWindow> ordered = new IndirectCollectionSort<>(windows).sort();
        for (CanvasSubWindow window : ordered) 
            window.draw2D(vGraphics, ltw, width, height);
    }
    
}
