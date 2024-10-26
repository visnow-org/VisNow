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

package org.visnow.vn.lib.utils.TimeGraphsUtils;

import org.visnow.vn.lib.utils.WindowedGraphsUtils.ComponentDisplayParams;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.Field;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.lib.utils.events.MessagedChangeEvent;

/**
 *
 * @author know
 */
public class FieldDisplayParams
{
    protected static Color[] lightColors = new Color[]{
        new Color(1.f, .7f, .5f), new Color(1.f, 1.f, .5f), new Color(.5f, 1.f, .5f),
        new Color(.5f, 1.f, 1.f), new Color(.7f, .7f, 1.f), new Color(1.f, .5f, 1.f),
        new Color(.8f, .8f, .8f)};
    
    protected static Color[] darkColors = new Color[]{
        new Color(.5f, 0, 0), new Color(.4f, .4f, 0), new Color(0, .5f, 0),
        new Color(0, .5f, .5f), new Color(0f, 0f, .7f), new Color(.5f, 0, .5f),
        new Color(.2f, .2f, .2f)};
    
    protected Color[] defaultColors = lightColors;
    
    public final ComponentDisplayParams[] dynamicParams;
    public final ComponentDisplayParams[] staticParams;
    
    
    public FieldDisplayParams(Field in)
    {
        
        int ns = 0, nd = 0;
        for (DataArray cmp : in.getComponents()) {
            if (cmp.isNumeric() && cmp.isTimeDependant())
                nd += cmp.isCumulatedCategoryArray() ? cmp.getVectorLength() : 1;
            if (!cmp.isTimeDependant())
                ns += cmp.isCumulatedCategoryArray() ? cmp.getVectorLength() : 1;
        }
        dynamicParams = new ComponentDisplayParams[nd];
        staticParams =  new ComponentDisplayParams[ns];
        
        nd = ns = 0;
        for (DataArray cmp : in.getComponents()) {
            if (cmp.isNumeric() && cmp.isTimeDependant()) {
                if (cmp.isCumulatedCategoryArray()) {
                    for (int i = 0; i < cmp.getVectorLength(); i++) {
                        DataArray catCmp = cmp.getSubcomponent(i);
                        dynamicParams[nd] = new ComponentDisplayParams(catCmp, cmp.getName(), cmp.getItems()[i].name);
                        dynamicParams[nd].setColor(cmp.getItems()[i].color);
                        dynamicParams[nd].setStroke((nd / defaultColors.length) % ComponentDisplayParams.STROKES.length);
                        nd += 1;
                    }
                }
                else {
                    dynamicParams[nd] = new ComponentDisplayParams(cmp);
                    dynamicParams[nd].setColor(defaultColors[nd % defaultColors.length]);
                    dynamicParams[nd].setStroke((nd / defaultColors.length) % ComponentDisplayParams.STROKES.length);
                    nd += 1;
                }
            }
            if (!cmp.isTimeDependant()) {
                if (cmp.isCumulatedCategoryArray()) {
                    for (int i = 0; i < cmp.getVectorLength(); i++) {
                        DataArray catCmp = cmp.getSubcomponent(i);
                        staticParams[ns] = new ComponentDisplayParams(catCmp, cmp.getName(), cmp.getItems()[i].name);
                        staticParams[ns].setColor(cmp.getItems()[i].color);
                        ns += 1;
                    }
                }
                else {
                    staticParams[ns] = new ComponentDisplayParams(cmp);
                    staticParams[ns].setColor(defaultColors[ns % defaultColors.length]);
                    ns += 1;
                }
            }
        }
        for (ComponentDisplayParams param : dynamicParams) 
            param.setChangeListener(evt -> fireStateChanged(((MessagedChangeEvent)evt).getMessage()));
        for (ComponentDisplayParams param : staticParams) 
            param.setChangeListener(evt -> fireStateChanged(((MessagedChangeEvent)evt).getMessage()));
        updateColors(true);
    }
    
    public final void updateColors(boolean darkBgr)
    {
        defaultColors = darkBgr ? lightColors : darkColors;
        int nd = 0;
        for (ComponentDisplayParams par : dynamicParams) 
            par.setColor(defaultColors[nd++ % defaultColors.length]);
        for (ComponentDisplayParams par : staticParams) 
            par.setColor(defaultColors[nd++ % defaultColors.length]);
    }
    
    public int getNDynamicData()
    {
        int n = 0;
        for (ComponentDisplayParams dynamicParam : dynamicParams) 
            if (dynamicParam.isDisplayed())
                n += 1;
        return n;
    }
    
    public int getNStaticData()
    {
        int n = 0;
        for (ComponentDisplayParams staticParam : staticParams) 
            if (staticParam.isDisplayed())
                n += 1;
        return n;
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
     * clears the list of listeners.
     * <p>
     */
    public synchronized void clearChangeListeners()
    {
        changeListenerList.clear();
    }

    /**
     * Notifies all registered listeners about the event.
     *
     */
    public void fireStateChanged(String desc)
    {
        ChangeEvent e = new MessagedChangeEvent(this, desc);
        for (ChangeListener listener : changeListenerList)
            listener.stateChanged(e);
    }
}
