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

package org.visnow.vn.datamaps.colormap1d;

import org.visnow.vn.datamaps.DefaultColorMap;

/**
 * @author Michał Łyczek (lyczek@icm.edu.pl) University of Warsaw, Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public abstract class DefaultColorMap1D extends DefaultColorMap implements ColorMap1D
{
    protected boolean symmetric = false;
    protected boolean defaultRange  = false;
    protected float   defaultLow    = -Float.MAX_VALUE;
    protected float   defaultUp     =  Float.MAX_VALUE;

    public DefaultColorMap1D()
    {
    }

    public DefaultColorMap1D(String name, boolean buildin)
    {
        super(name, buildin);
    }

    public boolean isSymmetric()
    {
        return symmetric;
    }

    public void setSymmetric(boolean symmetric)
    {
        this.symmetric = symmetric;
    }

    public boolean isDefaultRange()
    {
        return defaultRange;
    }

    public void setDefaultRange(boolean defaultRange)
    {
        this.defaultRange = defaultRange;
    }

    public float getDefaultLow()
    {
        return defaultLow;
    }

    public void setDefaultLow(float defaultLow)
    {
        this.defaultLow = defaultLow;
    }

    public float getDefaultUp()
    {
        return defaultUp;
    }

    public void setDefaultUp(float defaultUp)
    {
        this.defaultUp = defaultUp;
    }
    
}
