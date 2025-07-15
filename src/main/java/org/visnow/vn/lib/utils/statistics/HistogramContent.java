//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
 *  adouble with GNU Classpath; see the file COPYING.  If not, write to the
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

package org.visnow.vn.lib.utils.statistics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.CountInterpretation.*;
import org.visnow.vn.geometries.viewer3d.subwindows.Content;
import org.visnow.vn.lib.utils.Range;
import org.visnow.vn.lib.utils.StringUtils;

/**
 *
 * @author know
 */
public class HistogramContent extends Content
{
    
    protected final Parameters parameters;
    protected HistogramsData histogramsData;
    protected final int node;
    protected float[] data;
    protected float[] displayedData;
    protected float maxVal = 1, minVal = 0;
    protected float maxLogVal = 1;
    protected final CategoryDescription[] items;
    protected Range valRange, logValRange;
    protected float[] valThresholds;
    protected String valFormat;

/**
 *
 * @param params global  presentation parameters from the MultiWindows object
 * @param parameters     histogram parameters defined in HistogramsShared
 * @param histogramsData histogramsData
 * @param node
 */
    public HistogramContent(SubwindowsParams params, Parameters parameters, 
                            HistogramsData histogramsData,
                            int node)
    {
        super(params);
        this.parameters = parameters;
        this.histogramsData = histogramsData;
        this.items = histogramsData.getItems();
        this.node = node;
        if (node < 0)
            return;
        updatePlottedVals();
    }

    public final void updatePlottedVals()
    {
        if (node < 0) return;
        data = histogramsData.getGlobalData()[node];
        displayedData = new float[data.length];
        switch (parameters.get(COUNT_INTERPRETATION)) {
            case LINEAR:
            case CUMULATIVE:
                System.arraycopy(data, 0, displayedData, 0, displayedData.length);
                break;

            case LOGARITHMIC:
                for (int i = 0; i < displayedData.length; i++)
                    displayedData[i] = (float)Math.log10(1 + data[i]);
                break;
        }
        if (parameters.get(GLOBAL_NORMALIZATION)) {
            if (parameters.get(TIME_NORMALIZATION)) {
                minVal = histogramsData.globalMin;
                maxVal = histogramsData.globalMax;
            }
            else {
                minVal = histogramsData.currentMin;
                maxVal = histogramsData.currentMax;
            }
        }
        else {
            if (parameters.get(TIME_NORMALIZATION)) {
                minVal = histogramsData.timeMinByNode[node];
                maxVal = histogramsData.timeMaxByNode[node];
            }
            else {
                minVal = histogramsData.currentMinByNodes[node];
                maxVal = histogramsData.currentMaxByNodes[node];
            }            
        }
        if (parameters.get(COUNT_INTERPRETATION) == LOGARITHMIC) {
            minVal = 0;
            maxVal = (float)Math.log10(maxVal);
        }
    }
    
    protected void drawAxis()
    {
        float[] xAx = new float[] {0, 0};
        float[] yAx = new float[] {minVal, maxVal};
        gr.setStroke(new BasicStroke(params.getLineWidth()));
        gr.setColor(fgrColor);
        drawUserPolyline(gr, xAx, yAx);
        float[] tickX = new float[] {-.05f, .3f};
        float[] tickY = new float[2];
        try {
            for (float valThreshold : valThresholds) {
                if (parameters.get(COUNT_INTERPRETATION) == LOGARITHMIC &&
                    Math.abs(valThreshold - Math.round(valThreshold)) > .01)
                    continue;
                tickY[0] = tickY[1] = valThreshold;
                drawUserPolyline(gr, tickX, tickY);
                
                String s = parameters.get(COUNT_INTERPRETATION) == LOGARITHMIC ?
                           StringUtils.format(Math.pow(10, valThreshold)) :
                           StringUtils.format(valThreshold);
                drawUserString(gr, s, 
                               parameters.get(ORIENTATION) == Orientation.VERTICAL ? 
                               StringPosition.LEFT :
                               StringPosition.UNDER, 
                               -.05f, valThreshold);
            }
        } catch (Exception e) {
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
        return height + (parameters.get(ORIENTATION) == Orientation.HORIZONTAL ?
                         2 : params.getFontHeight() + 3);
    }
    
    @Override
    public void prepare(Graphics2D gr)
    {
        fontHeight = window.isBanner()? params.getBannerFontHeight() : params.getFontHeight();
        gr.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontHeight));
        valRange = new Range(parameters.get(ORIENTATION) == Orientation.HORIZONTAL ?
                             height / (2 * fontHeight) :
                             width / (4 * fontHeight), 
                                  minVal, maxVal);
        valThresholds = valRange.getThresholds();
        FontMetrics fm = gr.getFontMetrics();
        int l = fm.stringWidth("-##.#");
        this.gr = gr;
        if (parameters.get(ORIENTATION) == Orientation.HORIZONTAL) {
            yxAffineTransforms(0, displayedData.length, minVal, maxVal, width, height);
            leftMargin =    l / 2 + 5;
        }
        else {
            xyAffineTransforms(0, displayedData.length, minVal, maxVal, 
                               width, height - params.getFontHeight() - 3);
            leftMargin =    l + 5;
        }
    }

    @Override
    public void draw2d(Graphics2D gr, LocalToWindow ltw, int width, int height)
    {
        gr.translate(leftMargin, 0);
        for (int i = 0; i < displayedData.length; i++) 
            drawUserRect(gr, i, 0, 1, displayedData[i], 
                         items[i].getColor() != null ? 
                         new Color(items[i].getColor().getRGB()) : fgrColor);
        drawAxis();
        gr.translate(-leftMargin, 0);
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        draw2d(gr, ltw, width, height);
    }

    @Override
    public void drawPopUp(J3DGraphics2D gr)
    {
    }
}
