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

package org.visnow.vn.lib.utils.isosurface;

/**
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 * updated by szpak
 */
public class IsosurfaceEngineParams
{
    final private int isoComponent;
    final private int[] downsize;
    final private int[] low;
    final private int[] up;
    final private int smoothSteps;
    final private boolean smoothing;
    final private boolean uncertainty;
    final private boolean separate;
    final private boolean grid;
    final private float time;

    public IsosurfaceEngineParams(int isoComponent, int[] downsize, int[] low, int[] up,
                                  int smoothSteps, boolean smoothing, boolean uncertainty,
                                  boolean separate, boolean grid, float time)
    {
        this.isoComponent = isoComponent;
        this.downsize = downsize;
        this.low = low;
        this.up = up;
        this.smoothSteps = smoothSteps;
        this.smoothing = smoothing;
        this.uncertainty = uncertainty;
        this.separate = separate;
        this.grid = grid;
        this.time = time;
    }

    public int getIsoComponent()
    {
        return isoComponent;
    }

    public int[] getDownsize()
    {
        return downsize;
    }

    public int[] getLow()
    {
        return low;
    }

    public int[] getUp()
    {
        return up;
    }

    public int getSmoothSteps()
    {
        return smoothSteps;
    }

    public boolean isSmoothing()
    {
        return smoothing;
    }

    public boolean isUncertainty()
    {
        return uncertainty;
    }

    public boolean isSeparate()
    {
        return separate;
    }

    public boolean isGrid()
    {
        return grid;
    }

    public float getTime()
    {
        return time;
    }
}
