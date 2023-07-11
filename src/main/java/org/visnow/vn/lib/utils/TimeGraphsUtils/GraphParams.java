// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
 // </editor-fold> 

package org.visnow.vn.lib.utils.TimeGraphsUtils;

import java.awt.Color;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class GraphParams
{
    public enum NormalizationRange {POINT, CURRENT, PREFERRED};

    Color fgrColor =      Color.WHITE;
    boolean autoColor =   true;
    
    float bgrTrans =      .5f;
    Color windowBgrColor =  Color.BLACK;
    Color userBgrColor =    Color.BLACK;
    Boolean autoBgr = true;
    
    boolean refresh =     false;
    boolean showTooltip = false;
    int[] tooltipPosition = {0, 0};
    
    // used to check if background is dark and white/light gray should be used
    public static boolean isDark(Color c)
    {
        float[] v = new float[3];
        c.getRGBColorComponents(v);
        return 0.299 * v[0] + 0.587 * v[1] + 0.114 * v[2] < .5;
    }
    

    public void setFgrColor(Color fgrColor)
    {
        this.fgrColor = fgrColor;
        fireStateChanged();
    }

    public void setAutoColor(boolean autoColor)
    {
        this.autoColor = autoColor;
        fireStateChanged();
    }
    
    public Color getFgrColor()
    {
        if (autoColor)
            return isDark(getBgrColor()) ? Color.LIGHT_GRAY : Color.DARK_GRAY;
        else
            return fgrColor;
    }

    public void setBgrTrans(float bgrTrans)
    {
        this.bgrTrans = bgrTrans;
        fireStateChanged();
    }

    public void setWindowBgr(Color windowBgr)
    {
        this.windowBgrColor = windowBgr;
        fireStateChanged();
    }


    public void setUserBgr(Color userBgr)
    {
        this.userBgrColor = userBgr;
        fireStateChanged();
    }

    public void setAutoBgrColor(boolean autoBgr)
    {
        this.autoBgr = autoBgr;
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
        return new Color(colCmp[0], colCmp[1], colCmp[2], bgrTrans);
    }

    public void setRefresh(boolean refresh)
    {
        this.refresh = refresh;
        fireStateChanged();
    }

    public void setChangeListenerList(ArrayList<ChangeListener> changeListenerList)
    {
        this.changeListenerList = changeListenerList;
    }

    public void setTooltipPosition(int[] tooltipPosition)
    {
        this.tooltipPosition = tooltipPosition;
        this.showTooltip = true;
        fireStateChanged();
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
