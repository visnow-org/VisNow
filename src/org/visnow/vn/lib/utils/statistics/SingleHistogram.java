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
package org.visnow.vn.lib.utils.statistics;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.lib.utils.Range;
import org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.CountInterpretation.*;

/**
 *
 * @author know
 */
public class SingleHistogram
{
    private final Parameters params;
    private final double maxRange;
    private final long[] data;
    private final boolean legendBox;

    /**
     * @param params
     * @param data {min y value, low box y value, median y value, up box y value, max y value, box width}
     */
    public SingleHistogram(Parameters params, double maxRange, long[] data, boolean isLegendBox)
    {
        this.params =   params;
        this.maxRange = maxRange;
        this.data =     data;
        this.legendBox = isLegendBox;
    }

    /**
     *
     * @param gr graphics to draw the boxplot
     * @param height height of the window
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     */
    private void drawVertical(Graphics2D gr, int height,int x, int y)
    {
        float lineWidth = height * params.get(LINE_WIDTH) / 1000.f;
        int[] iData = new int[data.length];
        double c;
        int fontSize = (int)(height * params.get(FONT_SIZE));
        String format = params.get(FORMAT);
        Font font = new Font("Dialog", 0, fontSize);
        gr.setFont(font);

        switch (params.get(COUNT_INTERPRETATION)) {
            case LINEAR:
                c = height * params.get(SCALE) / maxRange;
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * data[i]);
                break;
            case LOGARITHMIC:
                c = height * params.get(SCALE) / Math.log(maxRange);
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * Math.log(data[i]));
                break;
        }
        int maxL = 0;
        float maxV = 0;
        for (int i = 0; i < iData.length; i++)
        {
            if (iData[i] > maxL)
                maxL = iData[i];
            if (data[i] > maxV)
                maxV = (float)data[i];
        }
        float boxWidth = (height * params.get(HSCALE)) / data.length;

        AffineTransform saveAT = gr.getTransform();
        gr.translate(x, y);
        gr.setStroke(new BasicStroke(.5f * lineWidth));

        gr.setColor(params.get(FILL_COLOR));
        for (int i = 0; i < iData.length; i++)
            gr.fillRect((int)(i * boxWidth), -iData[i], (int)boxWidth, iData[i]);

        gr.setColor(params.get(BOX_COLOR));
        for (int i = 0; i < iData.length; i++)
            gr.drawRect((int)(i * boxWidth), -iData[i], (int)boxWidth, iData[i]);

        gr.drawLine(0, 0, 0, -maxL);

        if (params.get(DRAW_VALS) || legendBox) {
            Range valRange = new Range(5, 0, maxV, true);
            gr.setFont(font);
            gr.drawString(String.format(format, valRange.getUp()), -20, -maxL - 3);
        }
        gr.setTransform(saveAT);
    }

    /**
     *
     * @param gr graphics to draw the boxplot
     * @param height height of the window
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     */
    private void drawHorizontal(Graphics2D gr, int height, int x, int y)
    {        float lineWidth = height * params.get(LINE_WIDTH) / 1000.f;
        int[] iData = new int[data.length];
        double c;
        int fontSize = (int)(height * params.get(FONT_SIZE));
        String format = params.get(FORMAT);
        Font font = new Font("Dialog", 0, fontSize);
        gr.setFont(font);

        switch (params.get(COUNT_INTERPRETATION)) {
            case LINEAR:
                c = height * params.get(SCALE) / maxRange;
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * data[i]);
                break;
            case LOGARITHMIC:
                c = height * params.get(SCALE) / Math.log(maxRange);
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * Math.log(data[i]));
                break;
        }

        int maxL = 0;
        float maxV = 0;
        for (int i = 0; i < iData.length; i++)
        {
            if (iData[i] > maxL)
                maxL = iData[i];
            if (data[i] > maxV)
                maxV = (float)data[i];
        }

        float boxWidth = (height * params.get(HSCALE)) / data.length;

        AffineTransform saveAT = gr.getTransform();
        gr.translate(x, y);
        gr.setStroke(new BasicStroke(.5f * lineWidth));

        gr.setColor(params.get(FILL_COLOR));
        for (int i = 0; i < iData.length; i++)
            gr.fillRect(0, -(int)((i + 1) * boxWidth), iData[i], (int)boxWidth);

        gr.setColor(params.get(BOX_COLOR));
        for (int i = 0; i < iData.length; i++)
            gr.drawRect(0, -(int)((i + 1) * boxWidth), iData[i], (int)boxWidth);

        gr.drawLine(0, 0, maxL, 0);

        if (params.get(DRAW_VALS) || legendBox) {
            Range valRange = new Range(5, 0, maxV, true);
            gr.setFont(font);
            gr.drawString(String.format(format, valRange.getUp()), maxL - 50, (int)(1.2 * fontSize));
        }
        gr.setTransform(saveAT);
    }

    /**
     *
     * @param gr graphics to draw the boxplot
     * @param height height of the window
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     */
    public void draw2D(Graphics2D gr, int height,
                                  int x, int y)
    {
        if (params.get(ORIENTATION) == Orientation.VERTICAL)
            drawVertical(gr, height, x, y);
        else
            drawHorizontal(gr, height, x, y);
    }
}
