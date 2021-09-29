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

package org.visnow.vn.lib.utils.probeInterfaces;

import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.parameters.DataMappingParams;
import org.visnow.vn.lib.utils.field.subset.subvolume.IrregularFieldSplitter;

public abstract class Probe {

    abstract public void setInData(Field inField, DataMappingParams dataMappingParams);

    abstract public void setDataMappingParams(DataMappingParams dataMappingParams);

    abstract public OpenBranchGroup getGlyphGeometry();

    abstract public JPanel getGlyphGUI();

    public IrregularField getSliceField()
    {
        return null;
    }

    public IrregularField getSliceAreaField()
    {
        return null;
    }

    abstract public void hide();

    abstract public void show();

    public float[] getPlaneCenter()
    {
        return null;
    }

    public float[] getPlaneX()
    {
        return null;
    }

    public float[] getPlaneY()
    {
        return null;
    }

    public float getRX()
    {
        return Float.MAX_VALUE;
    }

    public float getRY()
    {
        return Float.MAX_VALUE;
    }

    public float getRZ()
    {
        return Float.MAX_VALUE;
    }

    public RegularField getRegularSliceField()
    {
        return null;
    }

    public RegularField getRegularSliceAreaField()
    {
        return null;
    }

    public static final float[] dirComponent(float[] coords, float[] center, float[] direction)
    {
        float[] var = new float[coords.length / 3];
        for (int i = 0; i < var.length; i++) {
            float v = 0;
            for (int j = 0; j < 3; j++)
                v += direction[j] * (coords[3 * i + j] - center[j]);
            var[i] = v;
        }
        return var;
    }

    public static final IrregularField clipOneDir(IrregularField sliceField, float[] center, float[] axis, float thr, boolean above, float[] normal)
    {
        if (sliceField == null)
            return null;
        for (CellSet cellSet : sliceField.getCellSets())
            cellSet.generateDisplayData(sliceField.getCurrentCoords());
        FloatLargeArray isoComp = new FloatLargeArray(dirComponent(sliceField.getCurrentCoords().getData(), center, axis));
        return IrregularFieldSplitter.splitField(sliceField, isoComp, 1,  thr, above, normal);
    }

    /**
     * Utility field holding list of global ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<ChangeListener>();

    /**
     * Registers ChangeListener to receive events.
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Clears ChangeListenerList.
     */
    public synchronized void clearChangeListeners()
    {
        changeListenerList.clear();
    }

    /**
     * Notifies all registered listeners about the event (calls
     * <code>stateChanged()</code> on each listener in
     * <code>changeListenerList</code>).
     */
    public void fireStateChanged(boolean adjusting)
    {
        if (adjusting)
            return;
        ChangeEvent e = new ChangeEvent(this);
        for (int i = 0; i < changeListenerList.size(); i++)
            changeListenerList.get(i).stateChanged(e);
    }
}
