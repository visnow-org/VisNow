
//<editor-fold defaultstate="collapsed" desc=" license ">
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
//</editor-fold>


package org.visnow.vn.geometries.parameters;

import java.awt.Color;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 *
 * @author know
 */
public class GlobalSubwindowsParams
{
    private int     windowWidth = 1000, windowHeight = 1000;
    private Color   windowBgrColor =  Color.BLACK;

    public int getWindowWidth()
    {
        return windowWidth;
    }

    public int getWindowHeight()
    {
        return windowHeight;
    }

    public Color getWindowBgrColor()
    {
        return windowBgrColor;
    }
    
    public int[] getWindowDims()
    {
        return new int[] {windowWidth, windowHeight};
    }
    
    public int getSize()
    {
        return windowWidth + windowHeight;
    }

    public void setWindowBgrColor(Color windowBgrColor)
    {
        if (windowBgrColor == this.windowBgrColor)
            return;
        this.windowBgrColor = windowBgrColor;
        fireStateChanged();
    }
    
    public void setWindowDimensions(int windowWidth, int windowHeight)
    {
        if (windowWidth == this.windowWidth && windowHeight == this.windowHeight)
            return;
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        fireStateChanged();
    }
    
    private ChangeListener listener = null;
    
    /**
     * Registers ChangeListener to receive events.
     * <p>
     * @param listener The listener to register.
     */
    public synchronized void setChangeListener(ChangeListener listener)
    {
        this.listener = listener;
    }

    /**
     * Notifies all registered listeners about the event.
     *
     */
    public void fireStateChanged()
    {
        listener.stateChanged(new ChangeEvent(this));
    }
}
