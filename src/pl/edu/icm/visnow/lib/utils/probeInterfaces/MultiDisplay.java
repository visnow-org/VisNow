//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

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
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.probeInterfaces;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position;
import static pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position.*;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public abstract class MultiDisplay
{
    protected LocalToWindow ltw;
    protected boolean xSort = false;
    protected boolean pointerLine = true;
    protected Position probesPosition = RIGHT;
    
    protected int windowWidth = 500, windowHeight = 500;
    
    protected ArrayList<ProbeDisplay> displays = new ArrayList<>();
    protected float[] minima, maxima;
    protected float[] mMinima, mMaxima;
    protected float[] pMinima, physMinima, coeffs;
    protected int[] exponents;
    protected float startTime = 0, endTime = 0;
    protected float time = 0;
    protected String[] names;
    protected int initMargin = 10;
    protected int graphAreaWidth  = 180;
    protected int graphAreaHeight = 150;
    protected int gap = 10;

    abstract public void addDisplay(IrregularField field);
    
    public void updateTimeRange()
    {
        
    }
    
    public void removeDisplay(ProbeDisplay pickedGraph)
    {
        if (displays.isEmpty())
            return;
        if (pickedGraph == null)
            pickedGraph = displays.get(displays.size() - 1);
        displays.remove(pickedGraph);
    }
    
    public void clearDisplays()
    {
        displays.clear();
        minima = null;
        maxima = null;
        mMinima = null;
        mMaxima = null;
        names = null;
        pMinima = null;
        physMinima = null;
        coeffs = null;
        exponents = null;
    }
    
    public ProbeDisplay getSelection()
    {
        for (ProbeDisplay display : displays) 
            if (display.isSelected())
                return display;
        return null;
    }
    
    public void sort()
    {
        Collections.sort(displays);
    }

    public void setProbesPosition(Position probePosition)
    {
        this.probesPosition = probePosition;
        for (ProbeDisplay display : displays) 
            display.setProbesPosition(probesPosition);
    }
    
    public void setPointerLine(boolean pointerLine) {
        this.pointerLine = pointerLine;
        for (ProbeDisplay display : displays) 
            display.setPointerLine(pointerLine);
    }
    
    public ArrayList<ProbeDisplay> getDisplays()
    {
        return displays;
    }
    
    protected void initValueRanges(Field fld)
    {
        int nCmp = fld.getNComponents();
        minima = new float[nCmp];
        maxima = new float[nCmp];
        Arrays.fill(minima, Float.MAX_VALUE);
        Arrays.fill(maxima, -Float.MAX_VALUE);
        mMinima = new float[nCmp];
        mMaxima = new float[nCmp];
        pMinima = new float[nCmp];
        physMinima = new float[nCmp];
        coeffs = new float[nCmp];
        exponents = new int[nCmp];
        names = new String[nCmp];
        for (int i = 0; i < nCmp; i++) {
            DataArray da = fld.getComponent(i);
            names[i] = da.getName();
        }
    }
    
    public static float[] mantissaRange(double low, double up)
    {
        if (low > up) {
            double t = low;
            low = up;
            up = t;
        }
        double lowMantissa = 0, upMantissa = 0;
        int lowExp = 0, upExp = 0;
        if (low != 0) 
            lowExp = (int)Math.floor(Math.log10(Math.abs(low)));
        if (up != 0) 
            upExp  = (int)Math.floor(Math.log10(Math.abs(up)));
        int exp = Math.max(lowExp, upExp);
            lowMantissa = low / Math.pow(10, exp);
        if (up != 0)
            upMantissa  = up  / Math.pow(10, exp);
        if (lowMantissa > upMantissa) {
            double t = lowMantissa;
            lowMantissa = upMantissa;
            upMantissa = t;
        }
        return new float[] {(float)lowMantissa, (float)upMantissa, (float)exp};
    }
            
    protected void updateValueRanges()
    {
        for (ProbeDisplay display : displays) {
            Field fld = display.getField();
            if (names == null) 
                initValueRanges(fld);
            int nNodes = (int)fld.getNNodes();
            for (DataArray da : fld.getComponents()) 
                if (da.isNumeric()) {
                    String name = da.getName();
                    for (int i = 0; i < names.length; i++) 
                        if (name.equals(names[i])) {
                            float ct = da.getCurrentTime();
                            for (float time : da.getTimeSeries()) {
                                da.setCurrentTime(time);
                                if (da.getVectorLength() == 1)
                                    for (int j = 0; j < nNodes; j++) {
                                        float v = da.getFloatElement(j)[0];
                                        maxima[i] = Math.max(v, maxima[i]);
                                        minima[i] = Math.min(v, minima[i]);
                                    }
                                else {
                                    minima[i] = mMinima[i] = 0;
                                    float[] vns = da.getVectorNorms().getData();
                                    for (int j = 0; j < nNodes; j++) {
                                        float v = vns[j];
                                        maxima[i] = Math.max(v, maxima[i]);
                                    }
                                }
                            }
                            float pMin  = pMinima[i]    = (float)da.getPreferredMinValue();
                            float phMin = physMinima[i] = (float)da.getPreferredPhysMinValue();
                            float coeff = coeffs[i]     = (float)((da.getPreferredPhysMaxValue() - phMin) / 
                                                                  (da.getPreferredMaxValue() - pMin));
                            minima[i]     = (phMin + coeff * (minima[i] - pMin));
                            maxima[i]     = (phMin + coeff * (maxima[i] - pMin));
                            da.setCurrentTime(ct);
                            break;
                        }
            }
        }
        for (int i = 0; i < minima.length; i++) {
            float[] mR = mantissaRange(minima[i], maxima[i]);
            mMinima[i] = mR[0];
            mMaxima[i] = mR[1];
            exponents[i] = (int)mR[2];
        }
        updateTimeRange();
    }
    
    public int[] maxGraphCount()
    {
        return new int[] {
            (windowWidth  - initMargin) / (graphAreaWidth  + gap),
            (windowHeight - initMargin) / (graphAreaHeight + gap),
        };
    }    

    public void setInitMargin(int initMargin)
    {
        this.initMargin = initMargin;
    }
    
    public void setGap(int gap)
    {
        this.gap = gap;
    }
    
    public void clearSelection()
    {
        for (ProbeDisplay display : displays) 
            display.setSelected(false);
    }
    
    abstract public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height);

    public float getStartTime()
    {
        return startTime;
    }

    public float getEndTime()
    {
        return endTime;
    }
     
}
