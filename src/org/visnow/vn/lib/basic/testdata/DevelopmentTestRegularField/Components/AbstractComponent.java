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

package org.visnow.vn.lib.basic.testdata.DevelopmentTestRegularField.Components;

/**
 * All components must extend this class. Obligatory user defined methods include
 * getName() method for human-readable name of the data component.
 * 
 *
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl), Warsaw University, ICM
 */
public abstract class AbstractComponent
{
    /**
     * An array actually containing the data.
     * Assumption: really an array of type...
     */
    protected Object data = null;

    /**
     * Number of data values per point in the grid.
     * Common values include 1 (scalar field), 3 (vector field).
     */
    protected int veclen;

    /**
     * Always keep no-argument constructor in subclasses; This will be the
     * default constructor invoked automatically by the main module object.
     */
    public AbstractComponent()
    {
    }

    /**
     * Method, that computes actual coordinates of every point in the grid.
     * 
     * @param dims An array containing the dimensions of the grid.
     * @see org.visnow.jscic.RegularField
     */
    public abstract void compute(int[] dims);

    public Object getData()
    {
        return this.data;
    }

    public void setVeclen(int veclen)
    {
        this.veclen = veclen;
    }

    public int getVeclen()
    {
        return this.veclen;
    }
}
