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
import org.visnow.vn.lib.utils.statistics.BoxPlotShared.*;
import static org.visnow.vn.lib.utils.statistics.BoxPlotShared.*;
import static org.visnow.vn.lib.utils.statistics.BoxPlotShared.CountInterpretation.*;

/**
 *
 * @author know
 */
public class SingleBoxplot
{
    private final Parameters params;
    private final long count;
    private final long maxCount;
    private final double maxRange;
    private final double[] data;
    private CountInterpretation countInterpretation = CountInterpretation.LINEAR;
    private final boolean legendBox;

    /**
     * @param params
     * @param count
     * @param maxCount
     * @param data {min y value, low box y value, median y value, up box y value, max y value, box width}
     */
    public SingleBoxplot(Parameters params, long count, long maxCount, double maxRange, double[] data, boolean isLegendBox)
    {
        this.params =   params;
        this.count =    count;
        this.maxCount = maxCount;
        this.maxRange = maxRange;
        this.data =     data;
        this.legendBox = isLegendBox;
    }

    public void setCountInterpretation(CountInterpretation countInterpretation)
    {
        this.countInterpretation = countInterpretation;
    }
    /**
     *
     * @param gr graphics to draw the boxplot
     * @param height height of the window
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     */
    public void drawVertical(Graphics2D gr, int height,
                                  int x, int y)
    {
        try {

        int[] iData = new int[data.length];
        double c = height * params.get(SCALE) / maxRange;
        for (int i = 0; i < iData.length; i++)
            iData[i] = -(int)(c * data[i]);
        int boxWidth = 10;
        float lineWidth = height * params.get(LINE_WIDTH) / 1000.f;

        switch (params.get(COUNT_INTERPRETATION)) {
            case LINEAR:
                boxWidth = (int)((height * params.get(HSCALE) * count) / maxCount);
                break;
            case LOGARITHMIC:
                boxWidth = (int)(height * params.get(HSCALE) * Math.log10(count));
                break;
            case CONSTANT:
                boxWidth = (int)(4 * height * params.get(HSCALE));
                break;
        }
        AffineTransform saveAT = gr.getTransform();
        gr.translate(x, y);

        gr.setColor(params.get(BOX_COLOR));
        gr.setStroke(new BasicStroke(.5f * lineWidth));
        gr.drawLine(0, 0, iData[0], 0);
        gr.setStroke(new BasicStroke(1));
        gr.drawLine(0, iData[0], 0, iData[4]);

        gr.setColor(params.get(FILL_COLOR));
        gr.fillRect((int)(-boxWidth / 4. - 1),     iData[3],
                    (int)( boxWidth / 2. + 2), iData[1] - iData[3]);
        gr.setColor(params.get(BOX_COLOR));
        gr.drawRect((int)(-boxWidth / 4. - 1), iData[3],
                    (int)( boxWidth / 2. + 2),  iData[1] - iData[3]);
        gr.setStroke(new BasicStroke(lineWidth));
        gr.drawLine(-(int)(.6 * boxWidth), iData[2],
                (int)(.6 * boxWidth), iData[2]);
        gr.drawLine(-(int)(.2 * boxWidth), iData[0],
                (int)(.2 * boxWidth), iData[0]);
        gr.drawLine(-(int)(.2 * boxWidth), iData[4],
                (int)(.2 * boxWidth), iData[4]);

        if (iData[0] <= 0 && iData[4] >= 0 || params.get(ZERO_BASED))
            gr.drawArc(-3, -3, 6, 6, 0, 360);
        if (params.get(DRAW_VALS) || legendBox) {
            int fontSize = (int)(height * params.get(FONT_SIZE));
            String format = params.get(FORMAT);
            Font font = new Font("Dialog", 0, fontSize);
            gr.setFont(font);
            gr.drawString(String.format(format, data[0]), (int)(.6 * boxWidth) + 2, iData[0]);
            if (iData[0] != iData[1])
                gr.drawString(String.format(format, data[1]), (int)(.6 * boxWidth) + 2, iData[1]);
            gr.drawString(String.format(format, data[2]), (int)(.6 * boxWidth) + 2, iData[2]);
            gr.drawString(String.format(format, data[3]), (int)(.6 * boxWidth) + 2, iData[3]);
            if (iData[3] != iData[4])
                gr.drawString(String.format(format, data[4]), (int)(.6 * boxWidth) + 2, iData[4]);
            gr.drawString(String.format("%6d", count), -20, iData[0] + (int)(1.2 * fontSize));
        }
        gr.setTransform(saveAT);

        } catch (Exception e) {
            System.out.println(params.get(FORMAT));
            e.printStackTrace();
        }
    }
    /**
     *
     * @param gr graphics to draw the boxplot
     * @param height height of the window
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     */
    public void drawHorizontal(Graphics2D gr, int height,
                                  int x, int y)
    {
        int[] iData = new int[data.length];
        double c = height * params.get(SCALE) / maxRange;
        for (int i = 0; i < iData.length; i++)
            iData[i] = (int)(c * data[i]);
        int boxWidth = 10;
        float lineWidth = height * params.get(LINE_WIDTH) / 1000.f;

        switch (params.get(COUNT_INTERPRETATION)) {
            case LINEAR:
                boxWidth = (int)((height * params.get(HSCALE) * count) / maxCount);
                break;
            case LOGARITHMIC:
                boxWidth = (int)(height * params.get(HSCALE) * Math.log10(count));
                break;
            case CONSTANT:
                boxWidth = (int)(4 * height * params.get(HSCALE));
                break;
        }
        AffineTransform saveAT = gr.getTransform();
        gr.translate(x, y);
        gr.setColor(params.get(BOX_COLOR));
        gr.setStroke(new BasicStroke(.5f * lineWidth));
        gr.drawLine(0, 0, iData[0], 0);
        gr.setStroke(new BasicStroke(1));
        gr.drawLine(iData[0], 0, iData[4], 0);

        gr.setColor(params.get(FILL_COLOR));
        gr.fillRect(iData[1], (int)(-boxWidth / 4. - 1),
                    iData[3] - iData[1], (int)( boxWidth / 2. + 2));
        gr.setColor(params.get(BOX_COLOR));
        gr.drawRect(iData[1], (int)(-boxWidth / 4. - 1),
                    iData[3] - iData[1], (int)( boxWidth / 2. + 2));
        gr.setStroke(new BasicStroke(lineWidth));
        gr.drawLine(iData[2], -(int)(.6 * boxWidth),
                    iData[2],  (int)(.6 * boxWidth));
        gr.drawLine(iData[0], -(int)(.2 * boxWidth),
                    iData[0],  (int)(.2 * boxWidth));
        gr.drawLine(iData[4], -(int)(.2 * boxWidth),
                    iData[4],  (int)(.2 * boxWidth));

        if (iData[0] <= 0 && iData[4] >= 0 || params.get(ZERO_BASED))
            gr.drawArc(-3, -3, 6, 6, 0, 360);

        if (params.get(DRAW_VALS) || legendBox) {
            int fontSize = height / 100;
            int shift = (int)(1.2 * fontSize);
            Font font = new Font("Dialog", 0, fontSize);
            gr.setFont(font);
            gr.drawString(String.format("%4.1f", data[0]), iData[0] - 2 * fontSize , -(int)(.4 * boxWidth) - 2);
            if (iData[0] != iData[1])
                gr.drawString(String.format("%4.1f", data[1]), iData[1] - 2 * fontSize , (int)(.4 * boxWidth) + shift);
            gr.drawString(String.format("%4.1f", data[2]), iData[2] - 2 * fontSize , -(int)(.6 * boxWidth) - 2);
            gr.drawString(String.format("%4.1f", data[4]), iData[4] - 2 * fontSize , -(int)(.4 * boxWidth) - 2);
            if (iData[3] != iData[4])
                gr.drawString(String.format("%4.1f", data[3]), iData[3] - 2 * fontSize ,  (int)(.4 * boxWidth + shift));
            gr.drawString(String.format("%6d", count), -5 * fontSize, 0);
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
