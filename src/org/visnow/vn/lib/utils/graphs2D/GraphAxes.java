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
package org.visnow.vn.lib.utils.graphs2D;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import org.visnow.vn.lib.utils.Range;

/**
 *
 * @author know
 */
public class GraphAxes
{
    private Graphics2D gr;
    private ArrayList<SingleDataPlot> plots = new ArrayList<>();
    private SinglePlotParams params;
    private int width = 100, height = 100;
    private String argName = "", argUnit = "";
    private boolean drawArgLegend;

    private float graphHMin, graphHMax;
    private float graphVMin, graphVMax;
    private Color foregroundColor = Color.LIGHT_GRAY;

    private boolean vertical;
    private int fontHeight;
    private float lineWidth;

    private int graphWidth, graphHeight, lastw = -1, lasth = -1;
    private int graphAreaX,     graphAreaY;
    private Range hLegendRange, vLegendRange;
    private float dh, dv;

    private String vFormat, hFormat;

    public void setPlots(ArrayList<SingleDataPlot> plots)
    {
        this.plots.clear();
        ArrayList<SinglePlotParams> plotParams = new  ArrayList<>();
        for (SingleDataPlot plot : plots) {
            this.plots.add(plot);
            plotParams.add(plot.getParams());
        }
        params = new SinglePlotParams(plotParams);
    }

    public void drawAxes(Graphics2D gr, int origX, int origY, int w, int h, boolean vertical)
    {
        hLegendRange = vertical ?
                       new Range(new float[] {params.getValsMin(), params.getValsMax()}, width, true) :
                       new Range(new float[] {params.getArgsMin(), params.getArgsMax()}, width, true);
        vLegendRange = vertical ?
                       new Range(new float[] {params.getArgsMin(), params.getArgsMax()}, width, true) :
                       new Range(new float[] {params.getValsMin(), params.getValsMax()}, width, true);
        GeneralPath axes = new GeneralPath();

        gr.setStroke(new BasicStroke(lineWidth));
        gr.setColor(foregroundColor);
        axes.moveTo(origX, origY - graphHeight);
        axes.lineTo(origX, origY);
        axes.lineTo(origX + graphWidth, origY);
        gr.draw(axes);
        if (drawArgLegend) {
            if (vertical)
                gr.drawString(argUnit.isEmpty() ? argName : argName + "[" + argUnit + "]",
                              origX - 5, origY - graphHeight - 5);
            else {
                FontMetrics fm = gr.getFontMetrics();
               int argWidth = fm.stringWidth(argName);
                gr.drawString(argUnit.isEmpty() ? argName : argName + "[" + argUnit + "]",
                              origX + graphWidth - argWidth,  origY + 2 * fontHeight + 5);
            }
        }
        GeneralPath ticklines = new GeneralPath();
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        for (float horizontalTick =  hLegendRange.getRange()[0];
                   horizontalTick <= hLegendRange.getRange()[1];
                   horizontalTick += hLegendRange.getStep())
            if (horizontalTick >= graphHMin  && horizontalTick <= graphHMax) {
                float xs = origX + (horizontalTick - graphHMin) * dh;
                ticklines.moveTo(xs, origY);
                ticklines.lineTo(xs, origY - graphHeight);
                gr.drawString(String.format(hFormat, horizontalTick), xs - 5, origY + 3 + fontHeight);
            }

        for (float verticalTick =  vLegendRange.getRange()[0];
                   verticalTick <= vLegendRange.getRange()[1];
                   verticalTick += vLegendRange.getStep())
            if (verticalTick >= graphVMin  && verticalTick <= graphVMax) {
                float ys = origY - (verticalTick - graphVMin) * dv;
                ticklines.moveTo(origX, ys);
                ticklines.lineTo(origX + graphWidth, ys);
                gr.drawString(String.format(vFormat, verticalTick), graphAreaX + 5, ys);
            }
        gr.draw(ticklines);
    }

    public void addPlot(SingleDataPlot plot)
    {

    }
//
//    private int[] toScr(float x, float y)
//    {
//        return new int[] {(int)(origX + (x - graphHMin) * dh), (int)(origY - (y - graphVMin) * dv)};
//    }
//
//    private float[] toScrFloat(float x, float y)
//    {
//        if (vertical)
//            return new float[]{origX + (x - graphHMin) * dh, origY - (y - graphVMin) * dv};
//        else
//            return new float[]{origX + (y - graphHMin) * dh, origY - (x - graphVMin) * dv};
//    }
//
//    private float[] fromScr(int ix, int iy)
//    {
//        return new float[]{(ix - origX) / dh + graphHMin, (origY - iy) / dv + graphVMin};
//    }
//


    public void draw2D(Graphics2D vGraphics, int x, int y, int w, int h)
    {
//        drawAxes();
        for (SingleDataPlot plot : plots)
            plot.draw2D(vGraphics, x, y, w, h, vertical);
    }

}
