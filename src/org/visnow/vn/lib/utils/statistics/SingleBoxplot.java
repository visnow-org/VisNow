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
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import org.visnow.vn.geometries.parameters.FontParams;

/**
 *
 * @author know
 */
public class SingleBoxplot
{
    public final double[] data;
    private final Color lineColor;
    private final Color fillColor;
    private final boolean drawVals;
    private final FontParams fontParams;

    /**
     * @param data {min y value, low box y value, median y value, up box y value, max y value, box width}
     * @param lineColor lines color
     * @param fillColor rectangle fill color
     * @param drawVals
     * @param fontParams font for box description
     */
    public SingleBoxplot(double[] data, Color lineColor, Color fillColor, boolean drawVals, FontParams fontParams)
    {
        this.data = data;
        this.lineColor = lineColor;
        this.fillColor = fillColor;
        this.drawVals = drawVals;
        this.fontParams = fontParams;
    }

    /**
     *
     * @param gr graphics to draw the boxplot
     * @param x  window x coordinate of the plot
     * @param y  window y coordinate of the plot
     * @param valScale scale for data values
     * @param countScale scale for sample counts
     * @param vertical glyph orientation
     */
    public void draw2D(Graphics2D gr, int x, int y, float valScale, float countScale, boolean vertical)
    {
        int[] iData = new int[data.length];
        for (int i = 0; i < iData.length; i++)
            iData[i] = (int)(valScale * data[i]);

        iData[5] = (int)(countScale * data[5]);

        AffineTransform saveAT = gr.getTransform();
        gr.translate(x, y);
        if (vertical)
            gr.scale(1, -1);
        else
            gr.rotate(-Math.PI / 2);
        if (fillColor != null) {
            gr.setColor(fillColor);
            gr.fillRect(-iData[5] / 4, iData[1],
                    iData[5] / 2 + 1, iData[3] - iData[1]);
        }
        gr.setColor(lineColor);
        gr.setStroke(new BasicStroke(.5f));
        gr.drawLine(0, 0, 0, iData[0]);
        gr.drawRect((int)(-iData[5] / 4. - .5), iData[1],
                (int)( iData[5] / 2. + 1),  iData[3] - iData[1]);
        gr.setStroke(new BasicStroke(1));
        gr.drawLine(-(int)(.6 * iData[5]), iData[2],
                (int)(.6 * iData[5]), iData[2]);
        gr.drawLine(-(int)(.2 * iData[5]), iData[0],
                (int)(.2 * iData[5]), iData[0]);
        gr.drawLine(0, iData[0],
                0, iData[1]);
        gr.drawLine(0, iData[3],
                0, iData[4]);
        gr.drawLine(-(int)(.2 * iData[5]), iData[4],
                (int)(.2 * iData[5]), iData[4]);
        if (drawVals) {

        }
            gr.setTransform(saveAT);
    }
}
