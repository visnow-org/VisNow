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
        INACTIVE(     new Color(120, 120, 120), new Color(40, 40,  40)), 
        ACTIVE(       new Color( 40,  40, 255), new Color(0,   0, 127)), 
        MODULE_ACTIVE(new Color( 64,  64, 192), new Color(22,   22,  64));
        
        private final Color baseColor;
        private final Color gradientColor;

        private Status(Color baseColor, Color gradientColor)
        {
            this.baseColor = baseColor;
            this.gradientColor = gradientColor;
        }

        public Color getBaseColor()
        {
            return baseColor;
        }

        public Color getGradientColor()
        {
            return gradientColor;
        }
    }
    
    private GlobalSubwindowsParams globalParams = new GlobalSubwindowsParams();
    
    private float[] relativeOffset   =   {.03f, .02f};
    private float[] relativePosition =   {.03f, .02f};
    private float   relativeSize =       .15f;
    private int     size =               1000;
    private float   aspect =             1.42f;
    
    private float   relativeFontHeight = .025f; 
    
    private int     textLength =         0;
                        
    private boolean banner =             false;
    private boolean fillArea  =          true;
    private boolean drawFrame =          true;
    private boolean drawTopBar  =        true;
    
    private Color   userBgrColor =       Color.BLACK;
    private boolean autoBgr =            true;
    private float   bgrOpacity =         .7f;
    
    private Color   fgrColor =           Color.LIGHT_GRAY;
    private boolean autoColor =          true;
    
    private float   relativeLineWidth =  .001f;
    
    private boolean reset =              false;
    
    private boolean switchXY =           false;
    
    private final ComponentFeature titleComponent = 
            new ComponentFeature(sch -> sch.getType() == DataArrayType.FIELD_DATA_STRING, 
                                 true, true, false, PreferredExtentChangeBehavior.ALWAYS_RESET).addNull().
                                 changeListener(evt -> fireStateChanged());

    public SubwindowsParams()
    {
    }
    
    public GlobalSubwindowsParams getGlobalParams()
    {
        return globalParams;
    }

    public void setGlobalParams(GlobalSubwindowsParams globalParams)
    {
        this.globalParams = globalParams;
    }
    
    public final void setRelativeFontHeight(float relativeFontHeight)
    {
        this.relativeFontHeight = relativeFontHeight;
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
        return globalParams.getWindowWidth();
    }
    
    public int getWindowHeight()
    {
        return globalParams.getWindowHeight();
    }
    
    public int[] getWindowDims()
    {
        return globalParams.getWindowDims();
    }
    
    public int getBannerFontHeight()
    {
        return (int)Math.max(6, relativeFontHeight * globalParams.getSize());
    }
    
    public int getFontHeight()
    {
        if (globalParams != null) 
            return (int)Math.max(6, relativeSize * relativeFontHeight * globalParams.getSize());
        else
            return (int)Math.max(6, relativeSize * relativeFontHeight);
    }

    public int getTextLineHeight()
    {
        return (int)(1.25 * getFontHeight());
    }

    public int getTextLength()
    {
        return textLength;
    }

    public int getTopBarHeight()
    {
        return (int)(1.4 * getFontHeight());
    }


    public void setTextLength(int textLength)
    {
        this.textLength = textLength;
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

    public float getRelativeSize()
    {
        return relativeSize;
    }

    public void setRelativeSize(float relativeSize)
    {
        this.relativeSize = relativeSize;
        fireStateChanged(); 
    }

    public float getAspect()
    {
        return aspect;
    }

    public void setAspect(float aspect)
    {
        this.aspect = aspect;
        fireStateChanged(); 
    }
    
    public float getLineWidth()
    {
        if (banner)
            return relativeLineWidth * globalParams.getSize();
        if (globalParams != null)
            return relativeSize * relativeLineWidth * globalParams.getSize();
        else
            return size * relativeFontHeight;
    }

    public boolean isBanners()
    {
        return banner;
    }

    public void setBanners(boolean banners)
    {
        this.banner = banners;
        fireStateChanged(); 
    }

    public void setRelativeLineWidth(float relativeLineWidth)
    {
        this.relativeLineWidth = relativeLineWidth;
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

    
    public Color getOpaqueBgrColor()
    {
        return autoBgr ? globalParams.getWindowBgrColor() : userBgrColor;
    }
    
    public Color getBgrColor()
    {
        Color bgrColor = autoBgr ? globalParams.getWindowBgrColor() : userBgrColor;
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

    public float getRelativeFontHeight()
    {
        return relativeFontHeight;
    }

    public float getRelativeLineWidth()
    {
        return relativeLineWidth;
    }

    public float[] getRelativeAreaDims()
    {
        return new float[] {relativeSize * aspect / (1 + aspect), relativeSize / (1 + aspect)};
    }

    public float getRelativeAreaWidth()
    {
        return relativeSize * aspect / (1 + aspect);
    }

    public float getRelativeAreaHeight()
    {
        return relativeSize / (1 + aspect);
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
    private final transient ArrayList<ChangeListener> changeListenerList = new ArrayList<>();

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
    
    

