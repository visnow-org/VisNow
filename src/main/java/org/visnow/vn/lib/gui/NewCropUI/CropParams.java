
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


package org.visnow.vn.lib.gui.NewCropUI;

import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.RegularFieldSchema;
import org.visnow.vn.engine.utils.StringUpdatable;
/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */

public class CropParams implements StringUpdatable
{
    public static final int ALWAYS_RESET = 0;
    public static final int KEEP_IF_INSIDE = 1;
    
    protected int policy = ALWAYS_RESET;
    protected int[] dims = null;
    protected int[] low = null;
    protected int[] up  = null;
    protected boolean adjusting = false;
    protected RegularFieldSchema schema = null;
    protected String deferredParametersString = "";
    
    protected void reset()
    {
        if (dims != null) {
            up = Arrays.copyOf(dims, dims.length);
            low = new int[dims.length];
            Arrays.fill(low, 0);
        }
    }

    public void setPolicy(int policy)
    {
        this.policy = policy;
    }

    public boolean isAdjusting()
    {
        return adjusting;
    }

    public void setAdjusting(boolean adjusting)
    {
        this.adjusting = adjusting;
    }
    
    public void setSchema(RegularFieldSchema schema)
    {
        if (schema == null)
            return;
        long[] ldims = new long[schema.getDims().length];
        boolean eq = ldims.length == dims.length;
        if (eq) 
            for (int i = 0; i < ldims.length; i++) 
                if (ldims[i] != dims[i])
                    eq = false;
        if (eq)
            return;
        setDims(ldims);
    }

    public void setDims(long[] ldims)
    {
        boolean updateLowUp = (policy == ALWAYS_RESET || 
                              this.dims == null || 
                              this.dims.length != dims.length);
        
        dims = new int[ldims.length];
        for (int i = 0; i < ldims.length; i++)
            dims[i] = (int)ldims[i];
        if (!updateLowUp)
            reset();
    }

    public int[] getLow()
    {
        return low;
    }

    public void setLow(int[] low)
    {
        this.low = low;
    }

    public int[] getUp()
    {
        return up;
    }

    public void setUp(int[] up)
    {
        this.up = up;
    }

    /**
     * Utility field holding list of ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<ChangeListener>();

    /**
     * Registers ChangeListener to receive events.
     *
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     *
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
    protected void fireStateChanged()
    {
        ChangeEvent e = new ChangeEvent(this);
        for (ChangeListener listener : changeListenerList)
            listener.stateChanged(e);
    }
    
    public String toString()
    {
        StringBuilder fB = new StringBuilder("low: ");
        for (int i = 0; i < dims.length; i++) 
            fB.append(String.format("%d ", low[i]));
        fB.append("; up:");
        for (int i = 0; i < dims.length; i++) 
            fB.append(String.format("%d ", up[i]));
        return fB.toString();
    }

    @Override
    public void updateFromString(String s) {
        if (s == null || s.trim().isEmpty() || schema == null)
            return;
        try {
            String[] bdrStrings = s.trim().split(";");
            if (bdrStrings.length < 2)
                return;
            String[] clow = bdrStrings[0].trim().split(":");
            if (clow.length < 2)
                return;
            if (schema != null) {
                String[] v = clow[1].trim().split(" +");
                for (int i = 0; i < low.length; i++) {
                        low[i] = Integer.parseInt(v[i]);
                }
                String[] cup = bdrStrings[0].trim().split(":");
                if (cup.length < 2)
                    return;
                String[] vup = cup[1].trim().split(" +");
                for (int i = 0; i < low.length; i++) 
                        up[i] = Integer.parseInt(vup[i]);
            }
            else
                deferredParametersString = s;
        } catch (NumberFormatException e) {
        }
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
