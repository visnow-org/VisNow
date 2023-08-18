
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

import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.swing.event.ChangeEvent;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.ResizeListener;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.geometries.objects.GeometryObject;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.gui.events.ReplyingMouseListener;
import org.visnow.vn.gui.events.ReplyingMouseMotionListener;
import org.visnow.vn.lib.utils.events.MouseRestingEvent;
import org.visnow.vn.lib.utils.events.MouseRestingListener;
import org.visnow.vn.lib.utils.sort.IndirectCollectionSort;

/**
 *
 * @author know
 */
public class MultiWindows extends DataMappedGeometryObject
{
    protected Params params = new Params();
    protected Set<CanvasSubWindow> windows = new HashSet<>();
    protected CanvasSubWindow currentWindow = null;
    protected boolean isSelected;
    protected GeometryObject parentObj;
    private int lastW = -1, lastH = -1;
    private int lastXClick = -1, lastYClick = -1;
    
    protected ResizeListener resizeListener = e -> {
            if (e.getWidth() != lastW || e.getHeight() != lastH) {
                params.setWindowDimensions(e.getWidth(), e.getHeight());
                lastW = e.getWidth();
                lastH = e.getHeight();
            }
        };
    
    protected MouseMotionListener dragListener = new ReplyingMouseMotionListener()
    {
        @Override
        public void mouseDragged(MouseEvent e)
        {
//            if (!isSelected || currentWindow == null)
            if (currentWindow == null)
                return;
            currentWindow.setDrag(e.getX(), e.getY());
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
   protected MouseListener mouseListener = new ReplyingMouseListener()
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
                for (CanvasSubWindow window : windows) {
                    if (window.topBarClicked(e)) {
                        if (window.isRemoving()) {
                            currentWindow = null;
                            windows.remove(window);
                            break;
                        }
                    }
                    window.contentClicked(e);
                }
                refreshView();
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            selectedAreaPressed = false;
            if (windows.isEmpty())
//            if (!isSelected || windows.isEmpty())
                return;
            currentWindow = selectPressed(e);
            selectedAreaPressed = currentWindow != null;
        }
        
        @Override
        public void mouseReleased(MouseEvent e) 
        {
            if (currentWindow == null)
                return;
            currentWindow.topBarReleased(e.getX(), e.getY());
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

    protected MouseRestingListener mouseRestingListener = new MouseRestingListener()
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
        }
    };
 
    public MultiWindows()
    {
        params.addChangeListener(evt -> {
            if (params.isReset()) {
               params.setReset(false);
               reset();
            }
            refreshView();
        });
        backgroundColorListener = (ColorEvent e) -> {
            params.setWindowBgrColor(e.getSelectedColor());
        };
    }

    public void clear()
    {
        windows.clear();
    }
    
    @Override
    public ColorListener getBackgroundColorListener()
    {
        return backgroundColorListener;
    }

    public ResizeListener getResizeListener()
    {
        return resizeListener;
    }

    public MouseMotionListener getDragListener()
    {
        return dragListener;
    }
    
    public MouseListener getMouseListener()
    {
        return mouseListener;
    }
    
    public MouseMotionListener getMouseMotionListener()
    {
        return dragListener;
    }
    
    public MouseRestingListener getMouseRestingListener()
    {
        return mouseRestingListener;
    }
    
    public void addCanvasSubWindow(CanvasSubWindow w)
    {
        windows.add(w);
        refreshView();
    }

    public Params getParams()
    {
        return params;
    }
    
    public void reset()
    {
        for (CanvasSubWindow window : windows) 
            window.reset();
        refreshView();
    }

    public CanvasSubWindow selectPressed(MouseEvent evt)
    {
        for (CanvasSubWindow window : windows) 
            if (window.topBarPressed(new int[] {evt.getX(), evt.getY()}))
                return window;
        return null;
    }
       
    public void setTitles(String[] titles)
    {
        for (CanvasSubWindow window : windows) 
            if (window.index >= 0 && window.index < titles.length)
                window.title = titles[window.index];
        refreshView();
    }
    
    @Override
    public void drawLocal2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        if (width != lastW || height != lastH) {
            params.setWindowDimensions(width, height);
            lastW = width;
            lastH = height;
        }
        for (CanvasSubWindow window : windows) 
            window.prepare3DLocation(ltw);
        ArrayList<CanvasSubWindow> ordered = new IndirectCollectionSort<>(windows).sort();
        vGraphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, params.fontHeight));
        for (CanvasSubWindow window : ordered) 
            window.draw2D(vGraphics, ltw, width, height);
    }
    
    @Override
    public boolean isEmpty()
    {
        return windows == null || windows.isEmpty();
    }
    
    public int size()
    {
        return windows.size();
    }
    
    public void refreshView()
    {
        if (getCurrentViewer() != null)
            getCurrentViewer().refresh();
    }
}
