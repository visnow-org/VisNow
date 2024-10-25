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


package org.visnow.vn.lib.utils.statistics;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.CountInterpretation.*;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class HistogramLegendContent extends HistogramContent
{
    private int maxNameLength;
    
/**
 *
 * @param params global  presentation parameters from the MultiWindows object
 * @param parameters     histogram parameters defined in HistogramsShared
 * @param histogramsData histogramsData
 */
    public HistogramLegendContent(SubwindowsParams params, Parameters parameters, 
                                  HistogramsData histogramsData)
    {
        super(params, parameters, histogramsData, -1);
        updateVals();
    }

    public final void updateVals()
    {
        minVal =  Float.MAX_VALUE;
        maxVal = -Float.MAX_VALUE;
        displayedData = new float[histogramsData.getnBoxes()];
        for (int node = 0; node < histogramsData.getnNodes(); node++) {
            data = histogramsData.getGlobalData()[node];
            for (int i = 0; i < displayedData.length; i++)
                displayedData[i] += data[i];
            if (parameters.get(COUNT_INTERPRETATION) == LOGARITHMIC)
                for (int i = 0; i < displayedData.length; i++)
                    displayedData[i] = (float)Math.log10(1 + displayedData[i]);
        }
        for (int i = 0; i < displayedData.length; i++) {
            if (displayedData[i] < minVal)
                minVal = displayedData[i];
            if (displayedData[i] > maxVal)
                maxVal = displayedData[i];
            if (parameters.get(COUNT_INTERPRETATION) == LOGARITHMIC)
                minVal = 0;
        }
    }
    
    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        gr.translate(leftMargin, 0);
        drawAxis();
        int h = 0;
        for (int i = 0; i < items.length; i++) {
            Color c = items[i].getColor() == null ? fgrColor : 
                      new Color(items[i].getColor().getRGB());
            gr.setColor(c);
            drawUserRect(gr, i, 0, 1, displayedData[i], c);
            gr.setColor(c);
            if (items[i].name != null && !items[i].name.trim().equals(".")) {
                if (parameters.get(ORIENTATION) == Orientation.HORIZONTAL)
                    drawUserString(gr, items[i].name, StringPosition.RIGHT, i + .5f, displayedData[i] + .5f);
                else {
                    float[] xy = new float[]{i, 0};
                    float[] ixy = new float[2];
                    currentTransform.transform(xy, 0, ixy, 0, 1);
                    gr.drawLine((int)ixy[0], (int)ixy[1], (int)ixy[0], (int)ixy[1] + fontHeight / 3);
                    gr.setColor(c);
                    gr.drawString(items[i].name, 
                                  5 - leftMargin, 
                                  height + (h + 1) * (params.getFontHeight() + 3));
                }
                h += 1;
            }
        }
    }    

    @Override
    public void prepare(Graphics2D gr)
    {
        updateVals();
        super.prepare(gr);
        FontMetrics fm = gr.getFontMetrics(gr.getFont());
        maxNameLength = 0;
        for (int i = 0; i < items.length; i++) {
            int l = fm.stringWidth(items[i].name);
            if (l > maxNameLength)
                maxNameLength = l;
        }
    }
    
    @Override
    public int getWidth()
    {
        if (parameters.get(ORIENTATION) == Orientation.VERTICAL)
            return Math.max(width + leftMargin, 10 + maxNameLength);
        else
            return width + leftMargin + 10 + maxNameLength;
    }
    
    @Override
    public int getHeight()
    {
        int h = 0;
        for (int i = 0; i < items.length; i++)
            if (items[i].name != null && !items[i].name.trim().equals("."))
                h += 1; 
        if (parameters.get(ORIENTATION) == Orientation.VERTICAL)
            return height + h * (params.getFontHeight() + 3) + 3;
        else
            return height + params.getFontHeight() + 6;
    }
    
}
