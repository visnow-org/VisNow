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


package pl.edu.icm.visnow.lib.utils.field;

import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class GeometricOrientation {
    private static class CorrectPart implements Runnable
    {
        private int nThreads = 1;
        private int iThread = 0;
        private FloatLargeArray coords;
        private int trueNSpace;
        private CellArray ca;
        private int nCellNodes;
        private int[] nodes;
        private int[] orv;
        private byte[] orientations;
        
        public CorrectPart(int nThreads, int iThread, CellArray ca, FloatLargeArray coords, int trueNSpace)
        {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.coords = coords;
            this.trueNSpace = trueNSpace;
            this.ca = ca; 
            nodes = ca.getNodes();
            orv = ca.getType().getOrientingVerts();
            orientations = ca.getOrientations();
            nCellNodes = ca.getNCellNodes();
        }

        @Override
        public void run()
        {
            for (int k = iThread; k < ca.getNCells(); k += nThreads) {
                int[] verts = new int[4];
                float[][] v = new float[trueNSpace][trueNSpace];
                    float d = 0;
                    for (int i = 0; i < verts.length; i++)
                        verts[i] = nodes[k * nCellNodes + orv[i]];
                    for (int i = 0; i < trueNSpace; i++)
                        for (int j = 0; j < trueNSpace; j++)
                            v[i][j] = coords.getFloat(trueNSpace * (long) verts[i + 1] + j) - 
                                      coords.getFloat(trueNSpace * (long) verts[0] + j);
                    switch (trueNSpace) {
                        case 1:
                            d = v[0][0];
                            break;
                        case 2:
                            d = v[0][0] * v[1][1] - v[0][1] * v[1][0];
                            break;
                        case 3:
                            d = v[0][0] * v[1][1] * v[2][2] + v[0][1] * v[1][2] * v[2][0] + v[0][2] * v[1][0] * v[2][1] -
                                v[0][1] * v[1][0] * v[2][2] - v[0][0] * v[1][2] * v[2][1] - v[0][2] * v[1][1] * v[2][0];
                            break;
                        default:
                            break;
                    }
                 orientations[k] = (byte)(d > 0 ? 1 : 0);   
            }
        }
    }
    
    private static final int nThreads = VisNow.availableProcessors();
    
    public static final void recomputeOrientations(CellArray ca, FloatLargeArray coords, int trueNSpace)
    {
        if (ca.getDim() != trueNSpace)
            return;
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread] = new Thread(new CorrectPart(nThreads, iThread, ca, coords, trueNSpace));
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread].start();
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
    }
    
    public static final void recomputeOrientations(IrregularField fld)
    {
        if (fld.getTrueNSpace() < 1)
            return;
        FloatLargeArray coords = fld.getCurrentCoords();
        for (CellSet cs : fld.getCellSets()) 
            for (CellArray ca : cs.getCellArrays()) 
                if (ca.getDim() == fld.getTrueNSpace()) 
                    recomputeOrientations(ca, coords, fld.getTrueNSpace());
    }
}
