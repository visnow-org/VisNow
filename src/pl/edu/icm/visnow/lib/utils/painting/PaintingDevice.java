/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.utils.painting;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import pl.edu.icm.visnow.lib.utils.ImageUtils;

/**
 * @author Bartosz Borucki (babor@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public abstract class PaintingDevice
{

    protected PaintingDeviceUI ui;
    protected Cursor cursor = null;
    protected Color color = Color.RED;
    protected Color cursorColor = Color.WHITE;
    protected Color bgTransparencyColor = Color.MAGENTA;
    protected int[] point = new int[3];
    protected float[] pointF = new float[3];
    private int axis;
    protected BufferedImage outImg;
    private int sliceNumber = -1;
    protected ArrayList<Class> sources = new ArrayList<>();
    protected boolean isRubber = false;

    public PaintingDeviceUI getUI()
    {
        return ui;
    }

    public Cursor getCursor()
    {
        return cursor;
    }

    public void setColor(Color color)
    {
        this.color = color;
    }

    public Color getColor()
    {
        return color;
    }

    public BufferedImage getOutImg()
    {
        return outImg;
    }

    public abstract BufferedImage onMouseClicked(int x, int y, int button, int nClicks, BufferedImage cursorLayer);

    public abstract void onMousePressed(int x, int y, int button, BufferedImage cursorLayer);

    public abstract BufferedImage onMouseReleased(int x, int y, int button, BufferedImage cursorLayer);

    public abstract void onMouseDragged(int x, int y, int button, BufferedImage cursorLayer);

    public abstract void onMouseMoved(int x, int y, BufferedImage cursorLayer);

    public void onMouseWheelMoved(int x, int y, BufferedImage cursorLayer)
    {
        onMouseMoved(x, y, cursorLayer);
    }

    public void onPointChanged(int x, int y, int z, int axis)
    {
        point[0] = x;
        point[1] = y;
        point[2] = z;
        firePaintingDeviceStateChanged();
    }

    public void onPointChanged(int[] p, int axis, int sliceNumber)
    {
        point = p;
        this.axis = axis;
        this.sliceNumber = sliceNumber;
        firePaintingDeviceStateChanged();
    }
    
    public void onPointChanged(float[] p, int axis)
    {
        pointF = p;
        this.axis = axis;
//        this.sliceNumber = sliceNumber;
//        firePaintingDeviceStateChanged();
    }
    
    public void onPointChanged(int axis)
    {
        this.axis = axis;
    }
    
    public void onPointChanged(int axis, int sliceNumber){
        this.axis = axis;
        this.sliceNumber = sliceNumber;
    }

    public float[] getPoint()
    {
        return pointF;
    }

    public int getAxis()
    {
        return axis;
    }

    public int getSliceNumber()
    {
        return sliceNumber;
    }
    
    public void setRubber(boolean isRubber)
    {
        this.isRubber = isRubber;
    }
    
    public boolean isRubber (){
        return isRubber;
    }

    protected abstract void paintOn(int x, int y, BufferedImage layer, boolean inverse);

    protected abstract void paintCursorOn(int x, int y, BufferedImage layer);

    public Color getBgTransparencyColor()
    {
        return bgTransparencyColor;
    }

    public void setBgTransparencyColor(Color bgTransparencyColor)
    {
        this.bgTransparencyColor = bgTransparencyColor;
    }

    protected void paintBackground(BufferedImage layer)
    {
        Graphics g = layer.getGraphics();
        Color oldColor = g.getColor();
        g.setColor(bgTransparencyColor);
        g.fillRect(0, 0, layer.getWidth(), layer.getHeight());
        g.setColor(oldColor);
        ImageUtils.makeTransparent(layer, bgTransparencyColor);
    }

    public Color getCursorColor()
    {
        return cursorColor;
    }

    public void setCursorColor(Color cursorColor)
    {
        this.cursorColor = cursorColor;
    }

    private transient ArrayList<PaintingDeviceListener> changeListenerList = new ArrayList<>();

    /**
     * Registers GeometryToolListener to receive events.
     * <p>
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(PaintingDeviceListener listener)
    {
        if (!changeListenerList.contains(listener)){
            changeListenerList.add(listener);
            sources.add(listener.getClass());
        }
    }

    /**
     * Removes GeometryToolListener from the list of listeners.
     * <p>
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(PaintingDeviceListener listener)
    {
        changeListenerList.remove(listener);
        sources.remove(listener.getClass());
    }

    /**
     * Removes all listeners
     */
    public synchronized void removeAllListeners()
    {
        changeListenerList.clear();
        sources.clear();
    }

    /**
     * Notifies all registered listeners about the event.
     *
     * @param object Parameter #1 of the <CODE>ChangeEvent<CODE> constructor.
     */
    protected void firePaintingDeviceStateChanged()
    {
        ChangeEvent e = new ChangeEvent(this);
        for (int i = 0; i < changeListenerList.size(); i++) {
            changeListenerList.get(i).onPaintingDeviceStateChanged(e);
        }
    }

    protected void firePaintingDeviceRepaintNeeded()
    {
        for (PaintingDeviceListener listener : changeListenerList) {
            listener.onPaintingDeviceRepaintNeeded();
        }
    }

    protected void firePaintingDeviceDataProvicerOverlaysChanged()
    {
        for (PaintingDeviceListener listener : changeListenerList) {
            listener.onPaintingDeviceDataProviderChanged();
        }
    }
}
