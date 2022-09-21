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
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.parameters.FontParams.Position;
import org.visnow.vn.lib.utils.Range;
import org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.CountInterpretation.*;
import org.visnow.vn.geometries.textUtils.Banner2D;

/**
 *
 * @author know
 */
public class SingleHistogram
{
    private Parameters params;
    private FontParams fontParams;
    private double min;
    private double max;
    private double count;
    private double maxBin;
    private double[] data;
    private boolean legendBox;

    private int maxL = 0;
    private float maxV = 0;
    private int[] iData;

    private Color[] categoryColors = null;

    private float lineWidth;
    private int fontSize;
    private String format;
    private Font font;
    private float boxWidth;
    private float baseLength;

/**
 *
 * @param params    histogram parameters defined in HistogramsShared
 * @param min       minimum of histogramed variable
 * @param max       maximum of histogramed variable
 * @param maxBin    maximum count in bins (top of the graph)
 * @param count     count of all data (sum of bins)
 * @param data      histogram data
 * @param legendBox if true, min/max/global maxBin labels are always displayed
 */
    public SingleHistogram(Parameters params, double min, double max, double maxBin, double count, double[] data, boolean legendBox)
    {
        this.params = params;
        fontParams = params.get(FONT_PARAMS);
        this.min = min;
        this.max = max;
        this.maxBin = maxBin;
        this.count = count;
        this.data = data;
        this.legendBox = legendBox;
    }

    public void updatePlottedVals(double maxBin, double count, double[] data)
    {
        this.maxBin = maxBin;
        this.count = count;
        this.data = data;
    }

    public void setCategoryColors(Color[] categoryColors)
    {
        this.categoryColors = categoryColors;
    }

    /**
     *
     * @param gr graphics to draw the boxplot
     * @param height height of the window
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     */
    private void drawVertical(Graphics2D gr, int height, int x, int y, Position forcedPos)
    {
        Position pos = legendBox ? Position.NE : forcedPos;
        int[] histoPos = Banner2D.drawBanner(gr, height, height, x, y,
                                            (int)baseLength + fontSize, maxL + fontSize, 10,
                                             fontParams, pos, 1, legendBox);
        AffineTransform saveAT = gr.getTransform();
        gr.translate(histoPos[0], histoPos[1]);
        gr.setStroke(new BasicStroke(.5f * lineWidth));

        if (params.get(SMOOTH_WIDTH) > 0 || params.get(COUNT_INTERPRETATION) == CUMULATIVE)
        {
            int[] p0 = new int[iData.length + 2];
            int[] p1 = new int[iData.length + 2];
            for (int i = 0; i < iData.length; i++) {
                p0[i] = (int)(i * boxWidth);
                p1[i] = -iData[i];
            }
            p0[iData.length]     = p0[iData.length - 1];
            p0[iData.length + 1] = p1[iData.length] = p1[iData.length + 1] = 0;
            gr.setColor(params.get(FILL_COLOR));
            gr.fillPolygon(p0, p1, p0.length);
            gr.setColor(params.get(BOX_COLOR));
            gr.drawPolygon(p0, p1, p0.length);
        }
        else {
            if (categoryColors == null) {
                gr.setColor(params.get(FILL_COLOR));
                for (int i = 0; i < iData.length; i++)
                    gr.fillRect((int)(i * boxWidth), -iData[i], (int)boxWidth, iData[i]);
            }
            else
                for (int i = 0; i < Math.min(iData.length, categoryColors.length); i++) {
                    gr.setColor(categoryColors[i]);
                    gr.fillRect((int)(i * boxWidth), -iData[i], (int)boxWidth, iData[i]);
                }


            gr.setColor(params.get(BOX_COLOR));
            for (int i = 0; i < iData.length; i++)
                gr.drawRect((int)(i * boxWidth), -iData[i], (int)boxWidth, iData[i]);
        }
        gr.drawLine(0, 0, 0, -maxL);
        float[] tickPos = Range.createLinearRange(5, 0, maxV);
        for (int i = 0; i < tickPos.length; i++) {
            int tick = (int)(-maxL * tickPos[i] / maxV);
            gr.drawLine( -fontSize/3, tick, 0, tick);
        }

        tickPos = Range.createLinearRange(5, (float)min, (float)max);
        for (int i = 0; i < tickPos.length; i++) {
            int tick = (int)(baseLength * (tickPos[i] - min) / (max - min));
            gr.drawLine(tick, 0, tick, fontSize/3);
        }

        gr.setFont(font);
        if (params.get(DRAW_VALS) || legendBox)
            gr.drawString(String.format(format, maxV), 0, -maxL - 1);
        if (legendBox) {
            gr.drawString(String.format(format, min),  0, (int)(1.2 * fontSize));
            gr.drawString(String.format(format, max), (int)(iData.length * boxWidth) -20, (int)(1.2 * fontSize));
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
    private void drawHorizontal(Graphics2D gr, int height, int x, int y, Position forcedPos)
    {
        Position pos = legendBox ? Position.NE : forcedPos;
        int[] histoPos = Banner2D.drawBanner(gr, height, height, x, y,
                                             maxL + fontSize, (int)baseLength + fontSize, 10,
                                             fontParams, pos, 1, legendBox);
        AffineTransform saveAT = gr.getTransform();
        gr.translate(histoPos[0], histoPos[1] - fontSize);
        gr.setStroke(new BasicStroke(.5f * lineWidth));
        float[] bc = new float[3];
        fontParams.getBgColor().getRGBColorComponents(bc);

        if (params.get(SMOOTH_WIDTH) > 0 || params.get(COUNT_INTERPRETATION) == CUMULATIVE)
        {
            int[] p0 = new int[iData.length + 2];
            int[] p1 = new int[iData.length + 2];
            for (int i = 0; i < iData.length; i++) {
                p1[i] = -(int)(i * boxWidth);
                p0[i] = iData[i];
            }
            p1[iData.length]     = p1[iData.length - 1];
            p1[iData.length + 1] = p0[iData.length] = p0[iData.length + 1] = 0;
            gr.setColor(params.get(FILL_COLOR));
            gr.fillPolygon(p0, p1, p0.length);
            gr.setColor(params.get(BOX_COLOR));
            gr.drawPolygon(p0, p1, p0.length);
        }
        else {
            if (categoryColors == null || categoryColors.length < iData.length) {
                gr.setColor(params.get(FILL_COLOR));
                for (int i = 0; i < iData.length; i++)
                    gr.fillRect(0, -(int)((i + 1) * boxWidth), iData[i], (int)boxWidth);
            }
            else
                for (int i = 0; i < iData.length; i++) {
                    gr.setColor(categoryColors[i]);
                    gr.fillRect(0, -(int)((i + 1) * boxWidth), iData[i], (int)boxWidth);
                }

            gr.setColor(params.get(BOX_COLOR));
            for (int i = 0; i < iData.length; i++)
                gr.drawRect(0, -(int)((i + 1) * boxWidth), iData[i], (int)boxWidth);
        }

        gr.drawLine(0, 0, maxL, 0);
        float[] tickPos = Range.createLinearRange(5, 0, maxV);
        for (int i = 0; i < tickPos.length; i++) {
            int tick = (int)(maxL * tickPos[i] / maxV);
            gr.drawLine(tick, fontSize/3, tick, 0);
        }

        tickPos = Range.createLinearRange(5, (float)min, (float)max);
        for (int i = 0; i < tickPos.length; i++) {
            int tick = -(int)(baseLength * (tickPos[i] - min) / (max - min));
            gr.drawLine(-fontSize/3, tick, 0, tick);
        }

        gr.setFont(font);
        if (params.get(DRAW_VALS) || legendBox)
            gr.drawString(String.format(format, maxV), maxL - 2 * fontSize , (int)(1.2 * fontSize));

        if (legendBox) {
            gr.drawString(String.format(format, min),  -20,   (int)(1.2 * fontSize));
            gr.drawString(String.format(format, max),  -20,  -baseLength - (int)(.2 * fontSize));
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
                                  int x, int y, Position forcedPos)
    {
        maxL = 0;
        maxV = 0;
        iData = new int[data.length];
        double c;
        switch (params.get(COUNT_INTERPRETATION)) {
            case LINEAR:
                c = height * params.get(SCALE) / maxBin;
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * data[i]);
                break;
            case CUMULATIVE:
                c = height * params.get(SCALE) / count;
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * data[i]);
                break;
            case LOGARITHMIC:
                c = height * params.get(SCALE) / Math.log(maxBin);
                for (int i = 0; i < iData.length; i++)
                    iData[i] = (int)(c * Math.log(data[i]));
                break;
        }
        for (int i = 0; i < iData.length; i++)
        {
            if (iData[i] > maxL)
                maxL = iData[i];
            if (data[i] > maxV)
                maxV = (float)data[i];
        }
        lineWidth = height * params.get(LINE_WIDTH) / 1000.f;
        fontSize = (int)(height * params.get(FONT_SIZE));
        format = params.get(FORMAT);
        font = new Font("Dialog", 0, fontSize);
        boxWidth = (height * params.get(HSCALE)) / data.length;
        baseLength = (iData.length - 1) * boxWidth;
        gr.setFont(font);
        if (params.get(ORIENTATION) == Orientation.VERTICAL)
            drawVertical(gr, height, x, y - fontSize, forcedPos);
        else
            drawHorizontal(gr, height, x, y - fontSize, forcedPos);
    }
}
