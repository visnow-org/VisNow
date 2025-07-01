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
 
package org.visnow.vn.lib.utils.WindowedGraphsUtils;

import java.awt.BasicStroke;
import static java.awt.BasicStroke.*;
import java.awt.Color;
import java.awt.Stroke;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.dataarrays.DataArray;
import static org.visnow.vn.geometries.utils.ColorUtils.*;
import org.visnow.vn.lib.utils.events.MessagedChangeEvent;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ComponentDisplayParams
{
    public static final float[][] STROKES = 
    {   {1}, 
        {9, 2}, 
        {2, 3}, 
        {9, 3, 2, 3}, 
        {9, 3, 2, 3, 2, 3},
        {9, 3, 9, 3, 2, 3}, 
    };
    
    public final String  cmpName;
    public final String  name;
    public final String  unit;
    public final int     vLen;
    public final float   physMin, physMax;
    public final float   avg, sigma;
    public final float   min, max;
    public final float[] coeffs = {1, 0};
    
    private int index = 0;
    
    private Color color = Color.WHITE;
    
    private int strokeIndex =    0;
    private float width =        1;
    private boolean displayed =  false;
    private float realMin, realMax;
    private int exponent =       0;
    private String shiftString = "0";
    private float shift =        0;
    private String alias;
    private String format =      "%7.3f";

    public ComponentDisplayParams(DataArray cmp)
    {
        name =      cmpName = cmp.getName();
        unit =      cmp.getUnit();
        vLen =      cmp.getVectorLength();
        physMin =   (float)cmp.getPreferredPhysMinValue();
        physMax =   (float)cmp.getPreferredPhysMaxValue();
        min =       (float)cmp.getPreferredMinValue();
        max =       (float)cmp.getPreferredMaxValue();
        coeffs[0] = (float)cmp.getPhysicalMappingCoefficients()[0];
        coeffs[1] = (float)cmp.getPhysicalMappingCoefficients()[1];
        avg =       (float)cmp.getMeanValue() * coeffs[0] + coeffs[1];
        sigma =     (float)cmp.getStandardDeviationValue() * coeffs[0];
    }
    
    public ComponentDisplayParams(DataArray cmp, String cmpName, String catName)
    {
        this.cmpName = cmpName;
        name =         cmpName + ":" + catName;
        unit =         cmp.getUnit();
        vLen =         cmp.getVectorLength();
        physMin =      (float)cmp.getPreferredPhysMinValue();
        physMax =      (float)cmp.getPreferredPhysMaxValue();
        min =          (float)cmp.getPreferredMinValue();
        max =          (float)cmp.getPreferredMaxValue();
        coeffs[0] =    (float)cmp.getPhysicalMappingCoefficients()[0];
        coeffs[1] =    (float)cmp.getPhysicalMappingCoefficients()[1];
        avg =          (float)cmp.getMeanValue() * coeffs[0] + coeffs[1];
        sigma =        (float)cmp.getStandardDeviationValue() * coeffs[0];
    }

    public Color getColor(boolean darkBgr)
    {
        if (darkBgr != isDark(color))
            return color;
        return darkBgr ? brighten(color) : darken(color);
    }

    public void setColor(Color color)
    {
        this.color = color;
        fireStateChanged("color");
    }

    public Stroke getStroke()
    {
        return strokeIndex > 0 ? new BasicStroke(width, CAP_ROUND, JOIN_ROUND, 0, 
                                                 STROKES[strokeIndex], 0) :
                                 new BasicStroke(width);
    }

    public Stroke getStroke(float stdWidth)
    {
        return strokeIndex > 0 ? new BasicStroke(width * stdWidth, CAP_ROUND, JOIN_ROUND, 0, 
                                                 STROKES[strokeIndex], 0) :
                                 new BasicStroke(width * stdWidth);
    }
    
    public void setStroke(int index)
    {
        strokeIndex = index;
        fireStateChanged("stroke");
    }
    
    public int getStrokeIndex()
    {
        return strokeIndex;
    }

    public float getWidth()
    {
        return width;
    }

    public void setWidth(float width)
    {
        this.width = width;
        fireStateChanged("width");
    }

    public String getAlias()
    {
        return alias;
    }

    public void setAlias(String alias)
    {
        this.alias = alias;
    }

    public int getIndex()
    {
        return index;
    }

    public void setIndex(int index)
    {
        this.index = index;
    }

    public boolean isDisplayed()
    {
        return displayed;
    }

    public void setDisplayed(boolean displayed)
    {
        if (displayed == this.displayed)
            return;
        this.displayed = displayed;
        fireStateChanged("status");
    }

    public float getRealMin()
    {
        return realMin;
    }

    public void setRealMin(float realMin)
    {
        this.realMin = realMin;
    }

    public float getRealMax()
    {
        return realMax;
    }

    public void setRealMax(float realMax)
    {
        this.realMax = realMax;
    }

    public int getExponent() {
        return exponent;
    }

    public void setExponent(int exponent) {
        this.exponent = exponent;
    }

    public float getShift()
    {
        return shift;
    }

    public String getShiftString()
    {
        return shiftString;
    }

    public void setShiftString(String shiftString)
    {
        try {
            shift = Float.parseFloat(shiftString);
            fireStateChanged("shift");
        this.shiftString = shiftString;
        } catch (NumberFormatException e) {
        }
    }

    public String getFormat()
    {
        return format;
    }

    public void setFormat(String format)
    {
        this.format = format;
    }
    
    private ChangeListener changeListener = null;

    /**
     * Registers ChangeListener to receive events.
     * <p>
     * @param listener The listener to register.
     */
    public synchronized void setChangeListener(ChangeListener listener)
    {
        this.changeListener = listener;
    }

    /**
     * Removes changeListener
     */
    public synchronized void removeChangeListener()
    {
        changeListener = null;
    }

    /**
     * Notifies listener about the event.
     *
     * @param desc a description/comment string
     */
    public void fireStateChanged(String desc)
    {
        MessagedChangeEvent e = new MessagedChangeEvent(this, desc);
        if (changeListener != null)
            changeListener.stateChanged(e);
    }


}
