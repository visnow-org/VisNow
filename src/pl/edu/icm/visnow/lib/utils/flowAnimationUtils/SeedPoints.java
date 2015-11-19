//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>


package pl.edu.icm.visnow.lib.utils.flowAnimationUtils;

import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LongLargeArray;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class SeedPoints 
{
    protected int[] dims;
    protected int[] downsize;
    protected long nNodes;
    protected int nDownsizedNodes;
    protected FloatLargeArray coords;
    protected LongLargeArray cellIndices;
    protected FloatLargeArray cellCoords;
    protected LongLargeArray nodeIndices;

    public SeedPoints(int[] dims, int[] downsize, long nNodes, int nDownsizedNodes, FloatLargeArray coords, LongLargeArray cellIndices, FloatLargeArray cellCoords, LongLargeArray nodeIndices)
    {
        this.dims = dims;
        this.downsize = downsize;
        this.nNodes = nNodes;
        this.nDownsizedNodes = nDownsizedNodes;
        this.coords = coords;
        this.cellIndices = cellIndices;
        this.cellCoords = cellCoords;
        this.nodeIndices = nodeIndices;
    }

    public int[] getDims()
    {
        return dims;
    }

    public void setDims(int[] dims)
    {
        this.dims = dims;
    }

    public int[] getDownsize()
    {
        return downsize;
    }

    public void setDownsize(int[] downsize)
    {
        this.downsize = downsize;
    }

    public long getnNodes()
    {
        return nNodes;
    }

    public void setnNodes(long nNodes)
    {
        this.nNodes = nNodes;
    }

    public int getnDownsizedNodes()
    {
        return nDownsizedNodes;
    }

    public void setnDownsizedNodes(int nDownsizedNodes)
    {
        this.nDownsizedNodes = nDownsizedNodes;
    }

    public FloatLargeArray getCoords()
    {
        return coords;
    }

    public void setCoords(FloatLargeArray coords)
    {
        this.coords = coords;
    }

    public LongLargeArray getCellIndices()
    {
        return cellIndices;
    }

    public void setCellIndices(LongLargeArray cellIndices)
    {
        this.cellIndices = cellIndices;
    }

    public FloatLargeArray getCellCoords()
    {
        return cellCoords;
    }

    public void setCellCoords(FloatLargeArray cellCoords)
    {
        this.cellCoords = cellCoords;
    }

    public LongLargeArray getNodeIndices()
    {
        return nodeIndices;
    }

    public void setNodeIndices(LongLargeArray nodeIndices)
    {
        this.nodeIndices = nodeIndices;
    }

}
