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
import org.visnow.vn.lib.utils.Range;

/**
 *
 * @author know
 */
public class GraphAxes
{
    public static final int ARG_AXIS   = 1;
    public static final int ARG_TICKS  = 1 << 1;
    public static final int ARG_NAME   = 1 << 2;
    public static final int ARG_LABELS = 1 << 3;
    public static final int VAL_AXIS   = 1 << 4;
    public static final int VAL_TICKS  = 1 << 5;
    public static final int VAL_NAME   = 1 << 6;
    public static final int VAL_LABELS = 1 << 7;

    public static void draw2D(Graphics2D gr, SinglePlotParams params, int axesContent, int origX, int origY, int w, int h,  int fontHeight, boolean vertical)
    {
        Range hLegendRange = vertical ?
                       new Range(new float[] {params.getValsMin(), params.getValsMax()}, w, true) :
                       new Range(new float[] {params.getArgsMin(), params.getArgsMax()}, w, true);
        Range vLegendRange = vertical ?
                       new Range(new float[] {params.getArgsMin(), params.getArgsMax()}, h, true) :
                       new Range(new float[] {params.getValsMin(), params.getValsMax()}, h, true);
        GeneralPath axes = new GeneralPath();

//        gr.setStroke(new BasicStroke(1));
//        gr.setColor(Color.BLACK);
        gr.setStroke(new BasicStroke(params.getDisplayMode().getWidth()));
        gr.setColor(params.getDisplayMode().getColor());
        axes.moveTo(origX, origY - h);
        axes.lineTo(origX, origY);
        axes.lineTo(origX + w, origY);
        gr.draw(axes);
        if ((axesContent & ARG_NAME) != 0) {
            if (vertical)
                gr.drawString(params.argUnit.isEmpty() ? params.argName : params.argName + "[" + params.argUnit + "]",
                              origX - 5, origY - h - 5);
            else {
                FontMetrics fm = gr.getFontMetrics();
                int argWidth = fm.stringWidth(params.argName);
                gr.drawString(params.argUnit.isEmpty() ? params.argName : params.argName + "[" + params.argUnit + "]",
                              origX + w - argWidth,  origY + 2 * fontHeight + 5);
            }
        }
        GeneralPath ticklines = new GeneralPath();
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        float graphMin = 0, dv = 1;
        boolean draw = false;
        if (vertical && (axesContent & VAL_TICKS) != 0) {
            graphMin = params.getValsMin();
            dv = w / (params.getValsMax() - graphMin);
            draw = true;
        }
        if (!vertical && (axesContent & ARG_TICKS) != 0) {
            graphMin = params.getArgsMin();
            dv = w / (params.getArgsMax() - graphMin);
            draw = true;
        }
        if (draw)
            for (float horizontalTick =  hLegendRange.getRange()[0];
                       horizontalTick <= hLegendRange.getRange()[1];
                       horizontalTick += hLegendRange.getStep()) {
                    float xs = origX + (horizontalTick - graphMin) * dv;
                    ticklines.moveTo(xs, origY);
                    ticklines.lineTo(xs, origY - h);
//                    gr.drawString(String.format(hFormat, horizontalTick), xs - 5, origY + 3 + fontHeight);
            }
        draw = false;
        if (!vertical && (axesContent & VAL_TICKS) != 0) {
            graphMin = params.getValsMin();
            dv = w / (params.getValsMax() - graphMin);
            draw = true;
        }
        if (vertical && (axesContent & ARG_TICKS) != 0) {
            graphMin = params.getArgsMin();
            dv = w / (params.getArgsMax() - graphMin);
            draw = true;
        }
        if (draw)
            for (float verticalTick =  vLegendRange.getRange()[0];
                       verticalTick <= vLegendRange.getRange()[1];
                       verticalTick += vLegendRange.getStep()) {
    //            if (verticalTick >= graphVMin  && verticalTick <= graphVMax) {
                    float ys = origY - (verticalTick - graphMin) * dv;
                    ticklines.moveTo(origX, ys);
                    ticklines.lineTo(origX + w, ys);
//                    gr.drawString(String.format(vFormat, verticalTick), origX + 5, ys);
                }
        gr.draw(ticklines);
    }

}
