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

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import static org.visnow.vn.lib.utils.graphs2D.GraphAxes.*;

/**
 *
 * @author know
 */
public class Plot
{
    private ArrayList<SingleDataPlot> plots = new ArrayList<>();
    private SinglePlotParams globalParams;
    private boolean[] activePlots = null;

    public void clear()
    {
        plots.clear();
    }

    public void addPlot(SingleDataPlot plot)
    {
        plots.add(plot);
    }

    private boolean activePlotsChanged()
    {
        if (activePlots == null || plots.size() != activePlots.length)
            return true;
        for (int i = 0; i < activePlots.length; i++)
            if (activePlots[i] != plots.get(i).getParams().isActive())
                return true;
        return false;
    }

    public void updateActiveParams()
    {
        if (activePlotsChanged()) {
            ArrayList<SinglePlotParams> plotParams = new ArrayList<>();
            for (SingleDataPlot plot : plots)
                if (plot.getParams().isActive())
                    plotParams.add(plot.getParams());
            globalParams = new SinglePlotParams(plotParams); // necessary step in order to make room for all plots;
            globalParams.setDisplayMode(new PlotDrawingMode(Color.BLACK, 0, 1));
            for (SingleDataPlot plot : plots)
                plot.setGlobalParams(globalParams);
        }
    }

    public SinglePlotParams getGlobalParams()
    {
        return globalParams;
    }

    public  void draw2D(Graphics2D gr, int origX, int origY, int w, int h, boolean vertical)
    {
        updateActiveParams();
        GraphAxes.draw2D(gr, globalParams, ARG_AXIS | ARG_TICKS | VAL_AXIS | VAL_TICKS, origX, origY, w, h, 12, vertical);
        for (SingleDataPlot plot : plots)
            plot.draw2D(gr, origX, origY, w, h, vertical);
    }
}
