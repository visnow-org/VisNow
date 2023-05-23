/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.visnow.vn.geometries.viewer3d.subwindows;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.ResizeListener;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.geometries.objects.GeometryObject;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.gui.events.ReplyingMouseListener;
import org.visnow.vn.gui.events.ReplyingMouseMotionListener;

/**
 *
 * @author know
 */
public class MultiWindows extends DataMappedGeometryObject
{
    protected CanvasSubWindowParams params = new CanvasSubWindowParams();
    protected ArrayList<CanvasSubWindow> windows = new ArrayList<>();
    protected CanvasSubWindow currentWindow = null;
    protected boolean isSelected;
    protected GeometryObject parentObj;

    public MultiWindows(GeometryObject parentObj)
    {
        this.parentObj = parentObj;
    }
    
    @Override
    public ColorListener getBackgroundColorListener()
    {
        return (ColorEvent ce) -> {
            params.setUserBgr(ce.getSelectedColor());
        };
    };

    private int lastW = -1, lastH = -1;
    
    public CanvasSubWindow selectPressed(MouseEvent evt)
    {
        for (int i = 0; i < windows.size(); i++) 
            if (windows.get(i).topBarPressed(evt.getX(), evt.getY())) {
                return windows.get(i);
            }
        return null;
    }
    
    public ResizeListener getResizeListener()
    {
        return (e -> {
            if (e.getWidth() != lastW || e.getHeight() != lastH) {
                lastW = e.getWidth();
                lastH = e.getHeight();
//                windowResized(lastW, lastH);
            }
        });
    }
    
    protected int lastXDrag = -1, lastYDrag = -1;
    
    protected MouseMotionListener dragListener = new ReplyingMouseMotionListener()
    {
        @Override
        public void mouseDragged(MouseEvent e)
        {
            if (!isSelected || currentWindow == null)
                return;
            currentWindow.setDrag(e.getX() - lastXDrag, e.getY() - lastYDrag);
            if (parentObj != null && parentObj.getCurrentViewer() != null)
                parentObj.getCurrentViewer().refresh();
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
    
    protected int lastXClick = -1, lastYClick = -1;

    protected MouseListener mouseClickListener = new ReplyingMouseListener()
    {
        private boolean selectedAreaPressed = false;
        
        @Override
        public void mouseClicked(MouseEvent e)
        {

            if (windows.isEmpty())
                return;
            if (e.getButton() ==  MouseEvent.BUTTON1) {
                int iX = e.getX();
                int iY = e.getY();
                if (iX == lastXClick && iY == lastYClick)
                    return;
                lastXClick = iX;
                lastYClick = iY;
                if (parentObj != null && parentObj.getCurrentViewer() != null)
                    parentObj.getCurrentViewer().refresh();
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            selectedAreaPressed = false;
            if (!isSelected || windows.isEmpty())
                return;
            int iX = e.getX();
            int iY = e.getY();
            currentWindow = selectPressed(e);
            selectedAreaPressed = currentWindow != null;
            lastXDrag = iX;
            lastYDrag = iY;
        }
        
        @Override
        public void mouseReleased(MouseEvent e) 
        {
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

    public MouseListener getMouseListener()
    {
        return mouseClickListener;
    }
    
    public MouseMotionListener getMouseMotionListener()
    {
        return dragListener;
    }
    
    public void addCanvasSubWindow(CanvasSubWindow w)
    {
        windows.add(w);
    }

    public CanvasSubWindowParams getParams()
    {
        return params;
    }

    @Override
    public void drawLocal2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        for (CanvasSubWindow window : windows) {
            window.draw2D(vGraphics, ltw, width, height);
        }
    }
}
