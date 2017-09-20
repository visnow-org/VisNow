/* VisNow
   Copyright (C) 2006-2014 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Segmentation;

import java.awt.Color;
import java.util.ArrayList;
import pl.edu.icm.visnow.lib.utils.painting.Brush;
import pl.edu.icm.visnow.lib.utils.painting.PaintingDevice;
import pl.edu.icm.visnow.lib.utils.painting.PaintingDevices;

/**
 *
 * @author Piotr Regulski (regulski@icm.edu.pl)
 * <p>
 * Interdisciplinary Centre for Mathematical and Computational Modelling,
 * <p>
 * University of Warsaw Dental & Maxillofacial Radiology Dept. Medical University of Warsaw
 */
public class SegmentationProviderParams
{
    private boolean silent;
    private String componentName;
    private String previousComponentName;
    private ArrayList<SegmentationProviderListener> listeners = new ArrayList<>();
    private Color color;
    private int paintingDeviceType;
    private PaintingDevice paintingDevice;
    private int paintingDeviceSize;
    private byte paintingFieldColor = 1;
    private byte paintingFieldBgColor = 0;
    private boolean isInvert;
    private boolean isMaskedData;
    private int historyUndoRedo;

    private static final byte TRUECOLOR = 1;
    private static final byte FALSECOLOR = 0;
    private static final int UNDO = 0;
    private static final int REDO = 1;
    private int historyCount;
    private int historyRedoCount;
    private int copyAxis;
    private int copyState;
    private int historyMax;

    public SegmentationProviderParams()
    {
        silent = false;
        componentName = "null";
        previousComponentName = "null";
        color = new Color(0, 0, 255);
        paintingDeviceType = PaintingDevices.DEVICE_BRUSH;
        paintingDevice = PaintingDevices.getPaintingDevice(paintingDeviceType);
        paintingDeviceSize = 9;
        historyMax = 3;
    }

    public void setSilent(boolean value)
    {
        silent = value;
    }

    public boolean isSilent()
    {
        return silent;
    }

    public void setComponentName(String value)
    {
        previousComponentName = componentName;
        componentName = value;
        fireComponentChanged();
    }

    public String getComponentName()
    {
        return componentName;
    }

    public String getPreviousComponentName()
    {
        return previousComponentName;
    }

    public void setOverlayColor(Color c)
    {
        color = c;
        fireColorChanged();
    }

    public Color getOverlayColor()
    {
        return color;
    }

    public void setPaintingDeviceType(int value)
    {
//        this.paintingDeviceType = value;
//        paintingDevice.removeAllListeners();
        setPaintingDevice(PaintingDevices.getPaintingDevice(value));

    }

    public int getPaintingDeviceType()
    {
        return paintingDeviceType;
    }

    public PaintingDevice getPaintingDevice()
    {
        return paintingDevice;
    }

    public boolean isPaintingDevice()
    {
        return paintingDevice != null;
    }

    public void setPaintingDevice(PaintingDevice pd)
    {
        if (this.paintingDevice != null) {
            this.paintingDevice.removeAllListeners();
        }
        this.paintingDevice = pd;
        if (pd != null) {
            this.paintingDeviceType = PaintingDevices.getPaintingDeviceType(pd);
            this.paintingDevice.setColor(color);
        } else {
            this.paintingDeviceType = -1;
        }

        firePaintingDeviceChanged();
    }

    public void setPaintingDeviceSize(int n)
    {
        if (paintingDevice != null && PaintingDevices.getPaintingDeviceType(paintingDevice) == PaintingDevices.DEVICE_BRUSH) {
            paintingDeviceSize = n;
            ((Brush) paintingDevice).setSize(n);
        }
    }

    public int getPaintingDeviceSize()
    {
        return paintingDeviceSize;
    }

    public void setPaintingFieldColor(byte value)
    {
        this.paintingFieldColor = value;
    }

    public byte getPaintingFieldColor()
    {
        return paintingFieldColor;
    }

    public void setPaintingFieldBgColor(byte value)
    {
        this.paintingFieldBgColor = value;
    }

    public byte getPaintingFieldBgColor()
    {
        return paintingFieldBgColor;
    }

    public void setHistoryMax(int v)
    {
        this.historyMax = v;
    }
    
    public int getHisotryMax()
    {
        return historyMax;
    }
    
    public synchronized void addSegmentationProviderParamsListener(SegmentationProviderListener listener)
    {
        listeners.add(listener);
    }

    public synchronized void removeSegmentationProviderParamsListener(SegmentationProviderListener listener)
    {
        listeners.remove(listener);
    }

    private void fireComponentChanged()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onComponentChanged(e);
        }
    }

    private void fireColorChanged()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onOverlayColorChanged(e);
        }
    }

    private void firePaintingDeviceChanged()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onPaintingDeviceParamsChanged(e);
        }
    }

    public void setDefaultPaintingFieldColors()
    {
        this.paintingFieldColor = TRUECOLOR;
        this.paintingFieldBgColor = FALSECOLOR;
    }

    public void setInvert(boolean selected)
    {
        this.isInvert = selected;
        fireOverlayInvertChanged();
    }

    public boolean isInvert()
    {
        return isInvert;
    }

    private void fireOverlayInvertChanged()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onOverlayInvertChanged(e);
        }
    }

    public boolean isMaskedData()
    {
        return isMaskedData;
    }

    public void setMaskedData(boolean selected)
    {
        this.isMaskedData = selected;
        fireMaskedDataChanged();
    }

    public void setUndo(boolean v)
    {
        this.historyUndoRedo = UNDO;
        fireHistory();
    }

    public boolean isUndo()
    {
        return historyUndoRedo == UNDO;
    }

    public void setRedo(boolean v)
    {
        this.historyUndoRedo = REDO;
        fireHistory();
    }

    public boolean isRedo()
    {
        return historyUndoRedo == REDO;
    }

    private void fireHistory()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onHistoryChanged(e);
        }
    }

    private void fireMaskedDataChanged()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onMaskedDataChanged(e);
        }
    }

    public void setMetaHistoryCount(int size)
    {
        this.historyCount = size;
        historyUndoRedo = -1;
    }

    public void setMetaHistoryRedoCount(int size)
    {
        this.historyRedoCount = size;
        historyUndoRedo = -1;
    }

    public int getHisotryCount()
    {
        return historyCount;
    }

    public int getHisotryRedoCount()
    {
        return historyRedoCount;
    }

    public void setMorphology(String seq, int r)
    {
        if (silent)
            return;

        SegmentationProviderMorphologyEvent e = new SegmentationProviderMorphologyEvent(this, seq, r);
        for (SegmentationProviderListener listener : listeners) {
            listener.onCMorphologyChanged(e);
        }
    }

    public void setCopyParams(int axis, int state)
    {
        this.copyAxis = axis;
        this.copyState = state;
        fireCopyChanged();
    }

    public int getCopyAxis()
    {
        return copyAxis;
    }

    public int getCopyState()
    {
        return copyState;
    }

    private void fireCopyChanged()
    {
        if (silent)
            return;
        SegmentationProviderParamsEvent e = new SegmentationProviderParamsEvent(this);
        for (SegmentationProviderListener listener : listeners) {
            listener.onCopyChanged(e);
        }
    }

}
