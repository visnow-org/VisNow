/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.datamaps;

import java.beans.PropertyChangeListener;

/**
 *
 * A color map stores mapping between values and colors. Color map can be imagined either as a map of pairs:
 * <p>
 * value -> color
 * </p>
 * <p>
 * or as a set of pairs: (value (called <b>knot</b>), color), between which color changes gradually.
 * <p>
 * @author Michał Łyczek (lyczek@icm.edu.pl)
 * University of Warsaw, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public abstract interface ColorMap
{

    /**
     * Returns true if colormap is a VisNow build-in colormap
     *
     * @return true if colormap is a VisNow build-in colormap
     */
    public boolean isBuildin();

    /**
     * Returns colormap name
     *
     * @return colormap name
     */
    public String getName();

    /**
     * Returns a list of ints (for example 256 values), where each int
     * represents one (R, G, B) triple.
     *
     * @return
     */
    public int[] getRGBColorTable();

    /**
     * Returns a list of ints (for example 256 values), where each int
     * represents one (A, R, G, B) triple.
     *
     * @return
     */
    public int[] getARGBColorTable();

    /**
     * Returns a list of bytes (for example 3*256 values), where each triple of bytes
     * represents one (R, G, B) triple.
     *
     * @return
     */
    public byte[] getRGBByteColorTable();

    /**
     * Returns a list of bytes (for example 4*256 values), where each quadruple of bytes
     * represents one (A, R, G, B) quadruple.
     *
     * @return
     */
    public byte[] getARGBByteColorTable();

    public void addPropertyChangeListener(PropertyChangeListener propertyChangeListener);

    public void removePropertyChangeListener(PropertyChangeListener propertyChangeListener);
}
