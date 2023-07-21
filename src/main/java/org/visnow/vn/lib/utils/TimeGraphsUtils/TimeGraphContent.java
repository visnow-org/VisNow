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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.util.Locale;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.subwindows.CanvasSubWindowParams;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.geometries.viewer3d.subwindows.SubWindowContent;
import org.visnow.vn.lib.utils.Range;


/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class TimeGraphContent  extends SubWindowContent
{
    
    private J3DGraphics2D gr = null;
    private final TimeGraphData data;
    private final GraphParams graphParams;
    private final ComponentDisplayParams[] dynamicModes;
    private final ComponentDisplayParams[] staticModes;
    private final float[]   args;
    private final float[][] dynamicValues;
    
    private final String[] staticValues;
    public final float[] graphedValRange = {-1, 1};
    
    private float[][] graphTransformMatrix;
    
    private Range   argRange;
    private float[] argThresholds;
    private String  argFormat = "";
    
    private Range   valRange;
    private float[] valThresholds;
    private String  valFormat = "";
    

    private float physXMin = 0, physXMax = 10;
    private float physYMin = 0, physYMax = 10;
    
    private Color fgrColor = Color.LIGHT_GRAY;


    public TimeGraphContent(CanvasSubWindowParams windowParams, 
                            MultiWindows parent, TimeGraphData data, FieldDisplayParams fieldParams, 
                            GraphParams graphParams)
    {
        super(windowParams);
        this.graphParams =        graphParams;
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

    public void setTitle(String title)
    {
        data.setTitle(title);
    }
    
    private void drawAxes()
    {
        float[] xAx = new float[] {data.getTMin(),         data.getTMin(),         data.getTMax()};
        float[] yAx = new float[] {data.getValMinMax()[1], data.getValMinMax()[0], data.getValMinMax()[0]};
        gr.setStroke(new BasicStroke(windowParams.getLineWidth()));
        gr.setColor(fgrColor);
        drawUserPolyline(gr, xAx, yAx, graphTransformMatrix);
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        float[] tickX = new float[2];
        float[] tickY = new float[2];
        tickY[0] = data.getValMinMax()[0];
        tickY[1] = data.getValMinMax()[1];
        for (float argThreshold : argThresholds) {
            tickX[0] = tickX[1] = argThreshold;
            drawUserPolyline(gr, tickX, tickY, graphTransformMatrix);
            drawUserString(gr, String.format(argFormat, argThreshold), StringPosition.UNDER, 
                           argThreshold, data.getValMinMax()[0], graphTransformMatrix);
        }
        tickX[0] = data.getTMin();
        tickX[1] = data.getTMax();
        for (float valThreshold : valThresholds) {
            tickY[0] = tickY[1] = valThreshold;
            drawUserPolyline(gr, tickX, tickY, graphTransformMatrix);
            drawUserString(gr, String.format(valFormat, valThreshold), StringPosition.LEFT, 
                           data.getTMin(), valThreshold, graphTransformMatrix);
        }
    }
    
    private void drawGraphs()
    {
        float[] args = data.timeSteps;
        
        for (int drawable = 0; drawable < dynamicModes.length; drawable++) 
            if (dynamicModes[drawable].isDisplayed()) {
                ComponentDisplayParams dispParams = dynamicModes[drawable];
                gr.setColor(dispParams.getColor());
                gr.setStroke(dispParams.getStroke());
                float[] vals = data.processedData[drawable];
                drawUserPolyline(gr, args, vals, graphTransformMatrix);
        }
        gr.setStroke(new BasicStroke(windowParams.getLineWidth()));
    }
    
    private void drawTimeIndependentData()
    {
//        int posY =   origY + graphParams.fontHeight + 5; 
//        posY += graphParams.fontHeight + 3;
//        for (int drawable = 0; drawable < staticModes.length; drawable++) 
//            if (staticModes[drawable].isDisplayed()) {
//                gr.setColor(staticModes[drawable].getColor());
//                gr.drawString(String.format("%4s %15s ", 
//                                            staticModes[drawable].getAlias(), 
//                                            staticValues[drawable]), origX, posY);
//                posY += graphParams.fontHeight + 3;
//            }      
    }

    @Override
    public void drawPopUp(J3DGraphics2D gr, int[] orig, int width, int height, int ix, int iy)
    {
        
    }
    private void showTooltip(int ix, int iy)
    {
//        graphParams.showTooltip = false;
//        float[] v = fromScr(ix, iy);
//        float arg = v[0];
//        int index = Math.max(0,Math.min(Math.abs(java.util.Arrays.binarySearch(args, arg)), args.length - 1));
//        int lMin, lMax;
//        lMin = origY;
//        lMax = origY - graphParams.graphHeight;
//        for (int i = 0, posY = lMax + graphParams.fontHeight + 3; i < dynamicValues.length; i++) 
//            if (dynamicModes[i].isDisplayed()) { 
//                gr.setColor(dynamicModes[i].getColor());
//                int l  = Math.min(12, dynamicModes[i].name.length());
//                gr.drawString(String.format("%20s " + dynamicModes[i].getFormat() + " " + dynamicModes[i].unit, 
//                                            dynamicModes[i].name.substring(0, l), dynamicValues[i][index]), 
//                                            ix + 5, posY);
//                posY += graphParams.fontHeight + 3;
//            }
//        gr.setColor(fgrColor);
//        gr.drawLine(ix, lMin, ix, lMax);
    }
    
    private int getLegentItemLength(float[] thrs, String format)
    {
        int itemLength = 0;
        for (float t : thrs) {
            int l = gr.getFontMetrics().stringWidth(String.format(format, t));
            if (l > itemLength)
                itemLength = l;
        }
        return itemLength;
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        this.gr = gr;
        
        int fontHeight = gr.getFont().getSize();
        int leftMargin = 0;
        if (data.getNDynamicData() > 0) {
            valRange =      new Range(height / (2 * gr.getFont().getSize()), data.getValMinMax()[0], data.getValMinMax()[1]);
            valThresholds = valRange.getThresholds();
            valFormat =     valRange.getFormat();
            leftMargin =    getLegentItemLength(valThresholds, valFormat) + 0;
            graphTransformMatrix = createXYMatrix(data.getTMin(),         data.getTMax(), 
                                                  data.getValMinMax()[0], data.getValMinMax()[1], 
                                                  width - leftMargin,     height - (13 * fontHeight) / 10);

            fgrColor = graphParams.getFgrColor();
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
            int legendItemLength = getLegentItemLength(argThresholds, argFormat);
            int n = (int)(width / (1.5f * legendItemLength));
            argRange =      new Range(n, data.getTMin(), data.getTMax());
            argFormat =     argRange.formatString();
            argThresholds = argRange.getThresholds();
        
            gr.translate(leftMargin, 0);
            drawGraphs();
            drawAxes();
            gr.translate(-leftMargin, 0);
        }
        drawTimeIndependentData();
//        if (params.showTooltip && pointInside(params.tooltipPosition[0], params.tooltipPosition[1]) )
//            showTooltip(params.tooltipPosition[0], params.tooltipPosition[1]);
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

}
