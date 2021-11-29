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

package org.visnow.vn.lib.utils.graphs2D;

import java.awt.Graphics2D;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class SingleDataPlot
{
    private final SinglePlotParams params;
    private SinglePlotParams globalParams;
    private final float[] args;
    private final float[] vals;
    private final int[][] segments;

    /**
     * creates new SingleDataPlot object drawing a simple args/vals graph
     * @param abstractPlot data determining plot extents and appearance common for multiple plot instances
     * @param args     array of data arguments
     * @param vals     array of data values
     * @param style    how to draw data : as one continuous line, as point cloud, as series of polylines or a series of segments
     * @param segments if drawing series of polylines, an array of polyline arrays to be drawn;
     *                 if drawing series of lines, an array of segment arrays as in JSciC cell arrau of the segment type
     */
    public SingleDataPlot(SinglePlotParams abstractPlot, float[] args, float[] vals, int[][] segments)
    {
        this.params = abstractPlot;
        this.args = args;
        this.vals = vals;
        this.segments = segments;
    }

    public SinglePlotParams getParams()
    {
        return params;
    }

    public SinglePlotParams getGlobalParams()
    {
        return globalParams;
    }

    public void setGlobalParams(SinglePlotParams globalParams)
    {
        this.globalParams = globalParams;
    }

    /**
     * draws the data in a the area defined by parameters
     * @param gr Java Graphics2D the data will be drawn in
     * @param x  x coordinate of the lower left graph area corner
     * @param y  y coordinate of the lower left graph area corner
     * @param w  graph area width
     * @param h  graph area height
     * @param vertical if true, argument axis is vertical
     */
    public void draw2D(Graphics2D gr, int x, int y, int w, int h, boolean vertical)
    {
        if (params.isActive()) {
//System.out.printf("%30s %7.2f %7.2f  %7.2f %7.2f     %7.2f %7.2f  %7.2f %7.2f%n", params.name,
//                 globalParams.argsMin, globalParams.argsMax, globalParams.valsMin, globalParams.valsMax,
//                 params.argsMin, params.argsMax, params.valsMin, params.valsMax);
            gr.setStroke(params.mode.getStroke());
            gr.setColor(params.mode.getColor());
            int n = vals.length;
            int[] pX = new int[n];
            int[] pY = new int[n];
            if (vertical) {
                float dx = w / (globalParams.valsMax - globalParams.valsMin);
                float dy = h / (globalParams.argsMax - globalParams.argsMin);
                for (int i = 0; i < n; i++) {
                    pX[i] = (int)(x + dx * (vals[i] - globalParams.valsMin));
                    pY[i] = (int)(y - dy * (args[i] - globalParams.argsMin));
                }
            }
            else {
                float dx = w / (globalParams.argsMax - globalParams.argsMin);
                float dy = h / (globalParams.valsMax - globalParams.valsMin);
                for (int i = 0; i < n; i++) {
                    pX[i] = (int)(x + dx * (args[i] - globalParams.argsMin));
                    pY[i] = (int)(y - dy * (vals[i] - globalParams.valsMin));
                }
            }
            switch (params.getStyle()) {
                case CONTINUOUS:
                    gr.drawPolyline(pX, pY, n);
                    break;
                case CLOUD:
                    for (int i = 0; i < n; i++)
                        gr.drawLine(pX[i], pY[i], pX[i], pY[i]);
                    break;
                case POLYLINES:
                    for (int[] segment : segments) {
                        int nS = segment.length;
                        int[] psX = new int[nS];
                        int[] psY = new int[nS];
                        for (int i = 0; i < nS; i++) {
                            psX[i] = pX[segment[i]];
                            psY[i] = pY[segment[i]];
                        }
                        gr.drawPolyline(psX, psY, nS);
                    }
                    break;
                case SEGMENTS:
    //                byte[] drawnNodes = new byte[grData.length];
    //                Arrays.fill(drawnNodes, (byte) 0);
    //                GeneralPath path = new GeneralPath();
    //                if (nodes != null && nodes.length > 0) {
    //                    int[] sorted = IndirectSort.indirectSort(nodes.length / 2,
    //                                               (IndirectComparator) (int i, int j) ->
    //                                                    nodes[2 * i] < nodes[2 * j] ? 1 : -1);
    //                    int k1 = -1, k0 = -1;
    //                    for (int i = 1; i < sorted.length; i ++) {
    //                        k0 = nodes[2 * sorted[i]];
    //                        drawnNodes[k0] = (byte) 1;
    //                        float[] p = toScrFloat(grData[k0], args[k0]);
    //                        if (k0 != k1)
    //                            path.moveTo(p[0], p[1]);
    //                        k1 = nodes[2 * sorted[i] + 1];
    //                        drawnNodes[k1] = (byte) 1;
    //                        p = toScrFloat(grData[k1], args[k1]);
    //                        path.lineTo(p[0], p[1]);
    //                    }
    //                }
    //                gr.draw(path);
    //                for (int i = 0; i < grData.length; i++) {
    //                    if (drawnNodes[i] == (byte) 0) {
    //                        int[] p = vertical ? toScr(grData[i], args[i]) : toScr(args[i], grData[i]);
    //                        gr.drawLine(p[0], p[1], p[0], p[1]);
    //                    }
    //                }
                    for (int[] segment : segments)
                        for (int i = 0; i < segment.length; i += 2)
                            gr.drawLine(pX[segment[i]],     pY[segment[i]],
                                        pX[segment[i + 1]], pY[segment[i + 1]]);
                    break;
            }
        }
    }

}
