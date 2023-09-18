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

package org.visnow.vn.geometries.parameters;

import java.awt.Color;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.vn.geometries.utils.ColorUtils;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import org.visnow.vn.lib.gui.ComponentBasedUI.PreferredExtentChangeBehavior;

/**
 *
 * @author know
 */
public class SubwindowsParams
{
    /**
     * AreaPosition.ABSOLUTE indicates that the subwindow location is determined by 2D position in the Canvas window 
     * and that the subwindow position is not related to the 3d canvas content
     * AreaPosition.RELATED  indicates that the subwindow location is determined by 2D position in the Canvas window 
     * end the subwindow is related to a 3D point with a line (stem) connecting the 3D point and the window drawn
     * AreaPosition.AT_POINT indicates that the subwindow ic drawn at a fixed 2D offset from the given 3D point and
     * moves with the 3D motions of the canvas content
     * 
     * Note: AreaPosition.ABSOLUTE is set by the constructor and is immutable
     * AreaPosition.RELATED and AreaPosition.AT_POINT are user selectable
     */
    public enum AreaPosition {ABSOLUTE, RELATED, AT_POINT}
    public enum Status       
    {
        INACTIVE(     new Color(120, 120, 120)), 
        MODULE_ACTIVE(new Color( 60, 90,  185)), 
        ACTIVE(       new Color(  0, 60,  250));
        
        private final Color baseColor;

        private Status(Color color)
        {
            this.baseColor = color;
        }        

        public Color getBaseColor()
        {
            return baseColor;
        }
    }
    
    private int     windowWidth = 1000, windowHeight = 1000;
    
    private float[] relativeAreaDims = {.2f, .15f};  
    private float[] relativeOffset   = {.03f, .02f};
    private float[] relativePosition = {.03f, .02f};
    
    private float   relativeFontHeight = .01f; int fontHeight = 10;
    private int     textLineHeight = 12;
    private int     topBarHeight = 16;
    
    private int     textLength = 0;
    private int     textHeight = 16;
                        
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
    
    private final ComponentFeature titleComponent = new ComponentFeature(sch -> sch.getType() == DataArrayType.FIELD_DATA_STRING, 
                                                                         true, true, false, PreferredExtentChangeBehavior.ALWAYS_RESET);
    
    public SubwindowsParams()
    {
        titleComponent.addChangeListener(evt -> fireStateChanged());
    }
    
    /**
     * 
     * @param windowWidth       3D display width (in pixels)
     * @param windowHeight      3D display height (in pixels)
     * @param relativeAreaDims  content area dimensions relative to window dimensions (tentative, subject to content modifications)
     * @param relativeOffset    content offset from the point 3D current image relative to window dimensions   
     * @param fontSize          font size relative to window height
     */
    public final void updateParams(int windowWidth, int windowHeight, 
                                   float[] relativeAreaDims, 
                                   float[] relativeOffset, 
                                   float fontSize)
    {
        this.relativeAreaDims = relativeAreaDims;
        this.relativeOffset = relativeOffset;
        relativeFontHeight =  fontSize;
        setWindowDimensions(windowWidth, windowHeight);
        updateFontRelatedParams();
        fireStateChanged();
    }

    /**
     * 
     * @param windowWidth       3D display width (in pixels)
     * @param windowHeight      3D display height (in pixels)
     * @param relativeAreaDims  content area dimensions relative to window dimensions (tentative, subject to content modifications)
     * @param relativeOffset    content offset from the point 3D current image relative to window dimensions   
     * @param fontSize          font size relative to window height
     */
    public SubwindowsParams(int windowWidth, int windowHeight, 
                  float[] relativeAreaDims, 
                  float[] relativeOffset, 
                  float fontSize)
    {
        this();
        updateParams(windowWidth, windowHeight, 
                     relativeAreaDims, relativeOffset, 
                     fontSize);
    }
    
    private void updateFontRelatedParams()
    {
        fontHeight =     (int)Math.max(6, windowHeight * relativeFontHeight);
        textLineHeight = (int)(1.2 * fontHeight);
        topBarHeight =   (int)(1.6 * fontHeight);
        textHeight =     topBarHeight + textLength * textLineHeight;
    }
    
    
    public final void setWindowDimensions(int w, int h)
    {
        windowWidth =    w;
        windowHeight =   h;
        updateFontRelatedParams();
        fireStateChanged();
    }
    
    public final void setRelativeFontHeight(float relativeFontHeight)
    {
        this.relativeFontHeight = relativeFontHeight;
        updateFontRelatedParams(); 
        fireStateChanged(); 
    }
    
    public final void setRelativeAreaDims(float[] relativeAreaDims)
    {
        this.relativeAreaDims = relativeAreaDims;
        fireStateChanged();
    }

    public float[] getRelativePosition()
    {
        return relativePosition;
    }

    public void setRelativePosition(float[] relativePosition)
    {
        this.relativePosition = relativePosition;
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

    public float[] getRelativeOffset()
    {
        return relativeOffset;
    }

    public void setRelativeOffset(float[] relativeOffset)
    {
        this.relativeOffset = relativeOffset;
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

    public float[] getRelativeAreaDims()
    {
        return relativeAreaDims;
    }

    public float getRelativeAreaWidth()
    {
        return relativeAreaDims[0];
    }

    public float getRelativeAreaHeight()
    {
        return relativeAreaDims[1];
    }

    public boolean isReset()
    {
        return reset;
    }

    public void setReset(boolean reset)
    {
        reset = true;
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
    
    public void setContainerSchema(DataContainerSchema sch)
    {
        titleComponent.setContainerSchema(sch);
    }

    public ComponentFeature getTitleComponent()
    {
        return titleComponent;
    }
    
    public String getTitleComponenntName()
    {
        return titleComponent.getComponentName();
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
        reset = false;
    }
    
}
    
    

