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

package org.visnow.vn.geometries.viewer3d.subwindows;

import java.awt.Color;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.vn.geometries.utils.ColorUtils;

/**
 *
 * @author know
 */
public class CanvasSubWindowParams
{
    private int     windowWidth, windowHeight;
    private float   windowSize;
    
    private float   relativeFontHeight = .01f; int fontHeight = 10;
    private int     textLineHeight = 12;
    private int     topBarHeight = 16;
    
    private float   relativeAreaWidth = .2f;  int areaWidth;
    private float   relativeAreaHeight= .1f;  int areaHeight;
    private int     textLength = 0;
    private int     textHeight = 16;
                        
    private float   relativeXOffset = .02f;
    private float   relativeYOffset = .02f;
    private int     xOffset, yOffset;
    
    private boolean drawFrame = true;
    private boolean fillArea  = true;
    private boolean drawTopBar  = true;
    
    private Color   windowBgrColor =  Color.BLACK;
    private Color   userBgrColor =    Color.BLACK;
    private boolean autoBgr = true;
    private float   bgrOpacity = .5f;
    
    private Color   fgrColor = Color.LIGHT_GRAY;
    private boolean autoColor =   true;
    
    private float   lineWidth = 1;
    
    private boolean reset = false;
    
    private boolean switchXY = false;
    
    public CanvasSubWindowParams()
    {
    }
    
    /**
     * 
     * @param windowWidth   3D display width (in pixels)
     * @param windowHeight  3D display height (in pixels)
     * @param rWidth        area array width relative to window width
     * @param rHeight       area array  height relative to window height
     * @param fontSize      font size relative to window height
     */
    public final void updateParams(int windowWidth, int windowHeight, 
                                   float rWidth, float rHeight, 
                                   float fontSize)
    {
        relativeAreaWidth =  rWidth;
        relativeAreaHeight = rHeight;
        relativeFontHeight =  fontSize;
        setWindowDimensions(windowWidth, windowHeight);
        relativeXOffset = xOffset / windowSize;
        relativeYOffset = yOffset / windowSize;
        updateFontRelatedParams();
        updateWindowDimensions();
        fireStateChanged();
    }

    /**
     * 
     * @param windowWidth   3D display width (in pixels)
     * @param windowHeight  3D display height (in pixels)
     * @param rWidth        area array width relative to window width
     * @param rHeight       area array  height relative to window height
     * @param fontSize      font size relative to window height
     */
    public CanvasSubWindowParams(int windowWidth, int windowHeight, 
                                 float rWidth, float rHeight, 
                                 float fontSize)
    {
        this();
        updateParams(windowWidth, windowHeight, 
                     rWidth, rHeight, fontSize);
    }
    
    
    private void updateFontRelatedParams()
    {
        fontHeight =     (int)Math.max(6, windowHeight * relativeFontHeight);
        textLineHeight = (int)(1.2 * fontHeight);
        topBarHeight =   (int)(1.6 * fontHeight);
        textHeight =     topBarHeight + textLength * textLineHeight;
    }
    
    private void updateWindowDimensions()
    {
        windowSize =    (float)Math.sqrt(windowHeight * windowWidth);
        areaWidth =     (int)Math.max(150, relativeAreaWidth *  windowSize);
        areaHeight =    (int)Math.max(100, relativeAreaHeight * windowSize);
        xOffset =       (int)(relativeXOffset * windowWidth);
        yOffset =       (int)(relativeYOffset * windowHeight);
    }
    
    public final void setWindowDimensions(int w, int h)
    {
        windowWidth =    w;
        windowHeight =   h;
        updateFontRelatedParams();
        updateWindowDimensions();
        fireStateChanged();
    }
    
    public final void setRelativeFontHeight(float relativeFontHeight)
    {
        this.relativeFontHeight = relativeFontHeight;
        updateFontRelatedParams(); 
        fireStateChanged(); 
    }
    
    public final void setRelativeAreaWidth(float relativeAreaWidth)
    {
        this.relativeAreaWidth = relativeAreaWidth;
        updateWindowDimensions();
        fireStateChanged();
    }
    
    public final void setRelativeAreaHeight(float relativeAreaHeight)
    {
        this.relativeAreaHeight = relativeAreaHeight;
        updateWindowDimensions();
        fireStateChanged();
    }

    public int getWindowWidth()
    {
        return windowWidth;
    }

    public int getWindowHeight()
    {
        return windowHeight;
    }
    
    public int getFontHeight()
    {
        return fontHeight;
    }

    public int getTextLineHeight()
    {
        return textLineHeight;
    }

    public int getAreaWidth()
    {
        return areaWidth;
    }

    public int getAreaHeight()
    {
        return areaHeight;
    }

    public int getTextLength()
    {
        return textLength;
    }

    public int getTopBarHeight()
    {
        return topBarHeight;
    }

    public int getTextHeight()
    {
        return textHeight;
    }

    public void setTextLength(int textLength)
    {
        this.textLength = textLength;
        this.textHeight = topBarHeight + textLength * textLineHeight;
    }

    public int getxOffset()
    {
        return xOffset;
    }

    public int getyOffset()
    {
        return yOffset;
    }

    public void setRelativeXOffset(float relativeXOffset)
    {
        this.relativeXOffset = relativeXOffset;
        fireStateChanged();
    }

    public void setRelativeYOffset(float relativeYOffset)
    {
        this.relativeYOffset = relativeYOffset;
        fireStateChanged();
    }

    public boolean isDrawFrame()
    {
        return drawFrame;
    }

    public void setDrawFrame(boolean drawFrame)
    {
        this.drawFrame = drawFrame;
        fireStateChanged();
    }

    public boolean isFillArea()
    {
        return fillArea;
    }

    public void setFillArea(boolean fillArea)
    {
        this.fillArea = fillArea;
        fireStateChanged();
    }

    public boolean isDrawTopBar()
    {
        return drawTopBar;
    }

    public void setDrawTopBar(boolean drawTopBar)
    {
        this.drawTopBar = drawTopBar;
        fireStateChanged();
    }

    public void setUserBgr(Color userBgr)
    {
        this.userBgrColor = userBgr;
        fireStateChanged();
    }

    public boolean isAutoBgr()
    {
        return autoBgr;
    }

    public void setAutoBgr(boolean autoBgr)
    {
        this.autoBgr = autoBgr;
        fireStateChanged();
    }

    public boolean isAutoColor()
    {
        return autoColor;
    }

    public void setAutoColor(boolean autoColor)
    {
        this.autoColor = autoColor;
        fireStateChanged();
    }
    
    public void setAutoBgrColor(boolean autoBgr)
    {
        this.autoBgr = autoBgr;
        fireStateChanged();
    }

    public void setWindowBgrColor(Color windowBgrColor)
    {
        this.windowBgrColor = windowBgrColor;
        fireStateChanged();
    }
    
    public Color getOpaqueBgrColor()
    {
        return autoBgr ? windowBgrColor : userBgrColor;
    }
    
    public Color getBgrColor()
    {
        Color bgrColor = autoBgr ? windowBgrColor : userBgrColor;
        float[] colCmp = new float[4];
        bgrColor.getComponents(colCmp);
        return new Color(colCmp[0], colCmp[1], colCmp[2], bgrOpacity);
    }

    public Color getFgrColor()
    {
        if (autoColor)
            return ColorUtils.isDark(getBgrColor()) ? Color.LIGHT_GRAY : Color.DARK_GRAY;
        else
            return fgrColor;
    }

    public void setFgrColor(Color fgrColor)
    {
        this.fgrColor = fgrColor;
        fireStateChanged();
    }

    public float getBgrOpacity()
    {
        return bgrOpacity;
    }

    public void setBgrOpacity(float bgrOpacity)
    {
        this.bgrOpacity = bgrOpacity;
        fireStateChanged();
    }

    public float getLineWidth()
    {
        return lineWidth;
    }

    public void setLineWidth(float lineWidth)
    {
        this.lineWidth = lineWidth;
    }

    public float getRelativeFontHeight()
    {
        return relativeFontHeight;
    }

    public float getRelativeAreaWidth()
    {
        return relativeAreaWidth;
    }

    public float getRelativeAreaHeight()
    {
        return relativeAreaHeight;
    }

    public boolean isReset()
    {
        return reset;
    }

    public void setReset(boolean reset)
    {
        this.reset = reset;
    }

    public void reset()
    {
        reset = true;
        fireStateChanged();
    }

    public boolean isSwitchXY()
    {
        return switchXY;
    }

    public void setSwitchXY(boolean switchXY)
    {
        this.switchXY = switchXY;
    }
    
    /**
     * Utility field holding list of ChangeListeners.
     */
    private transient ArrayList<ChangeListener> changeListenerList = new ArrayList<>();

    /**
     * Registers ChangeListener to receive events.
     * <p>
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     * <p>
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Notifies all registered listeners about the event.
     *
     */
    public void fireStateChanged()
    {
        ChangeEvent e = new ChangeEvent(this);
        for (ChangeListener listener : changeListenerList)
            listener.stateChanged(e);
    }
    
}
    
    

