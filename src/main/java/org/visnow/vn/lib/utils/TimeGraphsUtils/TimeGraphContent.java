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

import org.visnow.vn.lib.utils.WindowedGraphsUtils.ComponentDisplayParams;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.geometries.viewer3d.subwindows.Content;
import org.visnow.vn.lib.utils.Range;
import static org.visnow.vn.geometries.utils.ColorUtils.*;
import org.visnow.vn.geometries.viewer3d.subwindows.Popup;


/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class TimeGraphContent  extends Content
{
    
    private J3DGraphics2D gr = null;
    private final TimeGraphData data;
    private final ComponentDisplayParams[] dynamicModes;
    private final ComponentDisplayParams[] staticModes;
    private final float[]   args;
    private final float[][] dynamicValues;
    
    
    private int nDisplayedStaticData = 0;
    private final String[] staticValues;
    public final float[] graphedValRange = {-1, 1};
    
    
    private Range   argRange;
    private float[] argThresholds;
    private String  argFormat = "";
    
    private Range   valRange;
    private float[] valThresholds;
    private String  valFormat = "";
    
    private int    fontHeight = 12, leftMargin = 0;

    private float physXMin = 0, physXMax = 10;
    private float physYMin = 0, physYMax = 10;
    
    private Color fgrColor = Color.LIGHT_GRAY;

    

    public TimeGraphContent(SubwindowsParams windowParams, 
                            MultiWindows parent, TimeGraphData data, FieldDisplayParams fieldParams)
    {
        super(windowParams);
        this.dynamicModes =       fieldParams.dynamicParams;
        this.staticModes =        fieldParams.staticParams;
        this.data = data;
        this.args = data.timeSteps;
        this.dynamicValues = data.dynamicData;
        this.staticValues =  data.staticData;
        physXMin = args[0];
        physXMax = args[args.length - 1];
    }

    public float[] getCoords()
    {
        return data.coords;
    }

    public float[][] getDynamicValues()
    {
        return dynamicValues;
    }
    
    private void drawAxes()
    {
        float[] xAx = new float[] {data.getTMin(),         data.getTMin(),         data.getTMax()};
        float[] yAx = new float[] {data.getValMinMax()[1], data.getValMinMax()[0], data.getValMinMax()[0]};
        gr.setStroke(new BasicStroke(params.getLineWidth()));
        gr.setColor(fgrColor);
        drawUserPolyline(gr, xAx, yAx);
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        float[] tickX = new float[2];
        float[] tickY = new float[2];
        tickY[0] = data.getValMinMax()[0];
        tickY[1] = data.getValMinMax()[1];
        for (float argThreshold : argThresholds) {
            tickX[0] = tickX[1] = argThreshold;
            drawUserPolyline(gr, tickX, tickY);
            drawUserString(gr, String.format(argFormat, argThreshold), StringPosition.UNDER, 
                           argThreshold, data.getValMinMax()[0]);
        }
        tickX[0] = data.getTMin();
        tickX[1] = data.getTMax();
        try {
            for (float valThreshold : valThresholds) {
                tickY[0] = tickY[1] = valThreshold;
                drawUserPolyline(gr, tickX, tickY);
                drawUserString(gr, String.format(valFormat, valThreshold), StringPosition.LEFT, 
                               data.getTMin(), valThreshold);
            }
            
        } catch (Exception e) {
        }
    }
    
    private void drawGraphs()
    {
        float[] args = data.timeSteps;
        boolean darkBgr = isDark(params.getBgrColor());
        
        for (int drawable = 0; drawable < dynamicModes.length; drawable++) 
            if (dynamicModes[drawable].isDisplayed()) {
                ComponentDisplayParams dispParams = dynamicModes[drawable];
                gr.setColor(dispParams.getColor(darkBgr));
                gr.setStroke(dispParams.getStroke());
                float[] vals = data.processedData[drawable];
                drawUserPolyline(gr, args, vals);
        }
        gr.setStroke(new BasicStroke(params.getLineWidth()));
    }
    
    private void drawTimeIndependentData(int height)
    {
        boolean darkBgr = isDark(params.getBgrColor());
        int posY = height + fontHeight + 5; 
        for (int drawable = 0; drawable < staticModes.length; drawable++) 
            if (staticModes[drawable].isDisplayed()) {
                posY += fontHeight + 3;
                gr.setColor(staticModes[drawable].getColor(darkBgr));
                gr.drawString(String.format("%4s %15s ", 
                                            staticModes[drawable].getAlias(), 
                                            staticValues[drawable]), 5, posY);
            }      
    }
    
    @Override
    public void drawPopUp(J3DGraphics2D gr)
    {
        boolean darkBgr = isDark(params.getBgrColor());
        if (popup.ix  < leftMargin || popup.ix > width + leftMargin || popup.iy < 0 || popup.iy > height) 
            return;
        float x = (popup.ix - leftMargin) * (data.getTMax() - data.getTMin()) / (float)(width- leftMargin);
        int index = Math.max(0,Math.min(Math.abs(java.util.Arrays.binarySearch(args, x)), args.length - 1));
        Shape clip = gr.getClip();
        int maxWIdth = 0;
        int maxL = 0;
        int popHeight = fontHeight + 6;
        for (int i = 0; i < dynamicValues.length; i++) 
            if (dynamicModes[i].isDisplayed()) { 
                int l  = Math.min(20, dynamicModes[i].name.length());
                if (l > maxL)
                    maxL = l;
                String fmt = dynamicModes[i].unit.isEmpty() || dynamicModes[i].unit.equals("1") ?
                             "%20s " + dynamicModes[i].getFormat() :
                             "%20s " + dynamicModes[i].getFormat() + " " + dynamicModes[i].unit;
                String s = String.format(fmt, dynamicModes[i].name.substring(0, l), dynamicValues[i][index]);
                int w = gr.getFontMetrics().stringWidth(s);
                if (w > maxWIdth)
                    maxWIdth = w;
                popHeight +=  fontHeight + 3;
            }
        this.gr.setClip(null);
        gr.setColor(params.getBgrColor());
        gr.setStroke(new BasicStroke(1));
        gr.fillRect(popup.ix + 1, popup.iy, maxWIdth + 8, popHeight);
        gr.setColor(fgrColor);
        gr.drawRect(popup.ix + 1, popup.iy, maxWIdth + 8, popHeight);
        gr.setStroke(new BasicStroke(2));
        this.gr.drawLine(popup.ix, 0, popup.ix, height);
        int posY = popup.iy + fontHeight + 3;
        gr.drawString(String.format("t = %6.1f", x), popup.ix + 5, posY);
        for (int i = 0; i < dynamicValues.length; i++) 
            if (dynamicModes[i].isDisplayed()) { 
                posY += fontHeight + 3;
                this.gr.setColor(dynamicModes[i].getColor(darkBgr));
                int l  = Math.min(20, dynamicModes[i].name.length());
                String fmt = dynamicModes[i].unit.isEmpty() || dynamicModes[i].unit.equals("1") ?
                             "%" + maxL + "s " + dynamicModes[i].getFormat() :
                             "%" + maxL + "s " + dynamicModes[i].getFormat() + " " + dynamicModes[i].unit;
                String s = String.format(fmt, dynamicModes[i].name.substring(0, l), dynamicValues[i][index]);
                this.gr.drawString(s, popup.ix + 5, posY);
            }
        this.gr.setColor(fgrColor);
        this.gr.setClip(clip);
    }
    
    private int maxFormattedNumberLength(float[] thrs, String format)
    {
        FontMetrics fm = gr.getFontMetrics();
        int itemLength = 1;
        for (float t : thrs) {
            int l = fm.stringWidth(String.format(format, t));
            if (l > itemLength)
                itemLength = l;
        }
        return itemLength;
    }
    
    @Override
    public void prepare(J3DGraphics2D gr)
    {
        this.gr = gr;
        fontHeight = params.getFontHeight();
        gr.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontHeight));
        nDisplayedStaticData = 0;
        for (ComponentDisplayParams staticMode : staticModes)
            if (staticMode.isDisplayed()) 
                nDisplayedStaticData += 1;
        
        leftMargin = 0;
        if (data.getNDynamicData() > 0) {
            valRange =      new Range(height / (2 * fontHeight), 
                                      data.getValMinMax()[0], data.getValMinMax()[1]);
            valThresholds = valRange.getThresholds();
            valFormat =     valRange.getFormat();
            leftMargin =    maxFormattedNumberLength(valThresholds, valFormat) + 10;
        }
    }

    @Override
    public int getWidth()
    {
        return width + leftMargin;
    }
    
    @Override
    public int getHeight()
    {
        return height + (nDisplayedStaticData + 1) * (fontHeight + 3) + 6;
    }
    
    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        this.gr = gr;
        fontHeight = params.getFontHeight();
        if (data.getNDynamicData() > 0) {
            gr.setClip(new Rectangle(leftMargin,0, width,                 height));
            xyAffineTransforms(data.getTMin(),         data.getTMax(), 
                               data.getValMinMax()[0], data.getValMinMax()[1],
                               width,                  height);
            fgrColor = params.getFgrColor();
            gr.setColor(fgrColor);

            RenderingHints hints = new RenderingHints(RenderingHints.KEY_ANTIALIASING,
                                                      RenderingHints.VALUE_ANTIALIAS_ON);
            hints.put(RenderingHints.KEY_TEXT_ANTIALIASING,
                      RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            hints.put(RenderingHints.KEY_RENDERING,
                      RenderingHints.VALUE_RENDER_QUALITY);

            argRange =      new Range(5, data.getTMin(), data.getTMax());
            argFormat =     argRange.formatString();
            argThresholds = argRange.getThresholds();
            int legendItemLength = maxFormattedNumberLength(argThresholds, argFormat);
            int n = (int)(width / (1.5f * legendItemLength));
            argRange =      new Range(n, data.getTMin(), data.getTMax());
            argFormat =     argRange.formatString();
            argThresholds = argRange.getThresholds();
        
            gr.translate(leftMargin, 0);
            drawGraphs();
            gr.setClip(null);
            drawAxes();
            gr.translate(-leftMargin, 0);
        }
        drawTimeIndependentData(height);
        gr.setClip(null);
        if (popup.valid) 
            drawPopUp(gr);
    }

    public void setPhysXExtents(float physXMin, float physXMax) {
        this.physXMin = physXMin;
        this.physXMax = physXMax;
    }

    public void setArgData(float[] args)
    {
        physXMin = physXMax = args[0];
        for (int i = 1; i < args.length; i++) {
            if (physXMax < args[i])
                physXMax = args[i];
            if (physXMin > args[i])
                physXMin = args[i];
        }
    }

    public void updateMinMax(float[] mins, float[] maxs)
    {
        physYMin = Float.MAX_VALUE;
        physYMax = -Float.MAX_VALUE;
        for (int i = 0; i < mins.length; i++) {
            if (mins[i] < physYMin)
                physYMin = mins[i];
            if (maxs[i] > physYMax)
                physYMax = maxs[i];
        }
    }

    public TimeGraphData getData()
    {
        return data;
    }

    @Override
    protected boolean resting(int ix, int iy)
    { 
        if (ix >= 0 && ix <= width && iy >= 0 && iy <= height) {
            popup = new Popup(true, ix, iy, "at " + ix + " " + iy);
            return true;
        }
        else
            popup = new Popup(false, 0, 0, "");
        return false;
    }
}
