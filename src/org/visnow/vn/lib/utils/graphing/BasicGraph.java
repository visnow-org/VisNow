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
package org.visnow.vn.lib.utils.graphing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.GeneralPath;
import java.util.Arrays;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.lib.utils.Range;
import org.visnow.vn.lib.utils.sort.IndirectComparator;
import org.visnow.vn.lib.utils.sort.IndirectSort;

/**
 *
 * @author know
 */
public class BasicGraph
{
    private Graphics2D gr;
    private int width = 100, height = 100;

    private float[] args;
    private String argName = "", argUnit = "";
    private boolean drawArgLegend;

    private float[][] values;

    private boolean pointCloud;
    private int[] nodes;
    private byte[] mask;

    private float graphHMin, graphHMax;
    private float graphVMin, graphVMax;
    private Color foregroundColor = Color.LIGHT_GRAY;
    private Color[] graphColors;
    private Stroke[] graphStrokes;
    private String[] valueNames = {""};
    private String[] valueUnits = {""};
    private int[] valueExponents = {0};

    private int origX = 0,
                origY = 0; // window coords of the lower left corner of graph area
    private boolean vertical;
    private int fontHeight;
    private float lineWidth;

    private int graphWidth, graphHeight, lastw = -1, lasth = -1;
    private int graphAreaX,     graphAreaY;
    private Range hLegendRange, vLegendRange;
    private float dh, dv;

    private String vFormat, hFormat;

    private void drawAxes()
    {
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
        for (float horizontalTick = hLegendRange.getRange()[0];
                   horizontalTick <= hLegendRange.getRange()[1];
                   horizontalTick += hLegendRange.getStep())
            if (horizontalTick >= graphHMin  && horizontalTick <= graphHMax) {
                float xs = origX + (horizontalTick - graphHMin) * dh;
                ticklines.moveTo(xs, origY);
                ticklines.lineTo(xs, origY - graphHeight);
                gr.drawString(String.format(hFormat, horizontalTick), xs - 5, origY + 3 + fontHeight);
            }

        for (float verticalTick = vLegendRange.getRange()[0];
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

    private int[] toScr(float x, float y)
    {
        return new int[] {(int)(origX + (x - graphHMin) * dh), (int)(origY - (y - graphVMin) * dv)};
    }

    private float[] toScrFloat(float x, float y)
    {
        if (vertical)
            return new float[]{origX + (x - graphHMin) * dh, origY - (y - graphVMin) * dv};
        else
            return new float[]{origX + (y - graphHMin) * dh, origY - (x - graphVMin) * dv};
    }

    private float[] fromScr(int ix, int iy)
    {
        return new float[]{(ix - origX) / dh + graphHMin, (origY - iy) / dv + graphVMin};
    }


    private void drawGraphs()
    {
        gr.setClip(origX - 3 , origY - graphHeight - 3, graphWidth + 6, graphHeight + 6);
        for (int drawable = 0; drawable < values.length; drawable++) {
            gr.setColor(graphColors[drawable]);
            gr.setStroke(graphStrokes[drawable]);
            float[] grData = values[drawable];
            if (pointCloud) {
                gr.setStroke(new BasicStroke(lineWidth));
                int l = (int)(lineWidth / 2);
                for (int i = 0; i < grData.length; i++) {
                    if (mask != null && mask[i] == 0)
                        continue;
                    int[] p = vertical ? toScr(grData[i], args[i]) : toScr(args[i], grData[i]);
                    gr.drawLine(p[0], p[1] - l, p[0], p[1] + l + 1);
                }
            } else if (nodes == null) {
                GeneralPath path = new GeneralPath();
                float[] p = toScrFloat(grData[0], args[0]);
                path.moveTo(p[0], p[1]);
                for (int j = 1; j < grData.length; j++) {
                    p = toScrFloat(grData[j], args[j]);
                    if (mask != null && mask[j] == 0)
                        path.moveTo(p[0], p[1]);
                    else
                        path.lineTo(p[0], p[1]);
                }
                gr.draw(path);
            } else {
                byte[] drawnNodes = new byte[grData.length];
                Arrays.fill(drawnNodes, (byte) 0);
                GeneralPath path = new GeneralPath();
                if (nodes != null && nodes.length > 0) {
                    int[] sorted = IndirectSort.indirectSort(nodes.length / 2,
                                               (IndirectComparator) (int i, int j) ->
                                                    nodes[2 * i] < nodes[2 * j] ? 1 : -1);
                    int k1 = -1, k0 = -1;
                    for (int i = 1; i < sorted.length; i ++) {
                        k0 = nodes[2 * sorted[i]];
                        drawnNodes[k0] = (byte) 1;
                        float[] p = toScrFloat(grData[k0], args[k0]);
                        if (k0 != k1)
                            path.moveTo(p[0], p[1]);
                        k1 = nodes[2 * sorted[i] + 1];
                        drawnNodes[k1] = (byte) 1;
                        p = toScrFloat(grData[k1], args[k1]);
                        path.lineTo(p[0], p[1]);
                    }
                }
                gr.draw(path);
                for (int i = 0; i < grData.length; i++) {
                    if (drawnNodes[i] == (byte) 0) {
                        int[] p = vertical ? toScr(grData[i], args[i]) : toScr(args[i], grData[i]);
                        gr.drawLine(p[0], p[1], p[0], p[1]);
                    }
                }
            }
        }
        gr.setClip(0,0,width,height);
        gr.setStroke(new BasicStroke(lineWidth));
    }

    public void draw2D(Graphics2D vGraphics, int x, int y, int w, int h)
    {
        drawAxes();
        drawGraphs();
    }

}
