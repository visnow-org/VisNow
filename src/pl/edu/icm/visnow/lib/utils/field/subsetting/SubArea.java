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

package pl.edu.icm.visnow.lib.utils.field.subsetting;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import static pl.edu.icm.visnow.application.io.VNReaderNodeType.params;
import pl.edu.icm.visnow.lib.utils.numeric.IrregularFieldSplitter;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class SubArea
{
    private static class ComputeComponentData implements Runnable 
    {
        int nThreads = 1;
        int iThread = 0;
        int veclen = 1;
        float[] data;
        int[] nodes;
        int nCellNodes;
        int nCells;
        float[] cellMinCoords;
        float[] cellMaxCoords;

        public ComputeComponentData(int nThreads, int iThread, float[] data, int veclen, CellArray ca, float[] cellMinCoords, float[] cellMaxCoords) {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.data = data;
            this.veclen = veclen;
            this.nodes = ca.getNodes();
            this.nCellNodes = ca.getNCellNodes();
            this.nCells = ca.getNCells();
            this.cellMinCoords = cellMinCoords;
            this.cellMaxCoords = cellMaxCoords;
        }

        @Override
        public void run() 
        {
            for (int k = iThread; k < nCells; k += nThreads) {
                float low = Float.MAX_VALUE;
                float up = -Float.MAX_VALUE;
                for (int l = 0; l < nCellNodes; l++) {
                    if (veclen == 1) {
                        float f = data[nodes[k * nCellNodes + l]];
                        if (f > up) {
                            up = f;
                        }
                        if (f < low) {
                            low = f;
                        }
                    } else {
                        int cStart = veclen * nodes[k * nCellNodes + l];
                        float f = 0;
                        for (int m = 0; m < veclen; m++) {
                            f += data[cStart + m] * data[cStart + m];
                        }
                        f = (float) Math.sqrt(f);
                        if (f > up) {
                            up = f;
                        }
                        if (f < low) {
                            low = f;
                        }
                    }
                }
                cellMinCoords[k] = low;
                cellMaxCoords[k] = up;
            }
        }
    }

    private static float[][] computeDataMinMax(int nThreads, float[] data, int veclen, CellArray ca) {
        float[] cellMinCoords = new float[ca.getNCells()];
        float[] cellMaxCoords = new float[ca.getNCells()];
        Future[] futures = new Future[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            futures[iThread] = ConcurrencyUtils.submit(new ComputeComponentData(nThreads, iThread, data, veclen, ca, cellMinCoords, cellMaxCoords));
        }
        try {
            ConcurrencyUtils.waitForCompletion(futures);
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException();
        }
        return new float[][]{cellMinCoords, cellMaxCoords};
    }

    public static final IrregularField irregularFieldSubArea(IrregularField inField, LargeArray data, int veclen, float threshold, int type)
    {
        IrregularField outField = null;
        CellType[] cellTypes = null;
        float[] isoData = data.getFloatData();
        
        IrregularFieldSplitter splitter = new IrregularFieldSplitter(inField, type);

        for (int nSet = 0; nSet < inField.getNCellSets(); nSet++) {
            CellSet trCS = inField.getCellSet(nSet);
            int iC = 0;
            splitter.initCellSetSplit(trCS);
            for (int iCellArray = 0; iCellArray < trCS.getCellArrays().length; iCellArray++) {
                if (trCS.getCellArray(CellType.getType(iCellArray)) == null) 
                    continue;
                CellArray ca = trCS.getCellArray(CellType.getType(iCellArray));
                boolean isTriangulated = ca.isSimplicesArray();
                splitter.initCellArraySplit(ca);
                int nCellNodes = ca.getNCellNodes();
                float[][] minMax = computeDataMinMax(VisNow.availableProcessors(), isoData, veclen, ca);
                float[] cellLow = minMax[0];
                float[] cellUp = minMax[1];
                float[] vals = new float[nCellNodes];
                int[] indices = ca.getDataIndices();
                int[] nodes = ca.getNodes();
                int[] cellNodes = new int[ca.getNCellNodes()];
                int m;
                for (int iCell = 0; iCell < ca.getNCells(); iCell++) {
                    int index = -1;
                    if (indices != null) 
                        index = indices[iCell];
                    if (cellLow[iCell] < threshold && threshold < cellUp[iCell]) {
                        for (int i = 0; i < cellNodes.length; i++) {
                            cellNodes[i] = m = nodes[nCellNodes * iCell + i];
                            vals[i] = isoData[m] - threshold;
                        }
                        if (isTriangulated)
                            splitter.processSimplex(cellNodes, vals, index);
                        else 
                            splitter.processCell(cellNodes, vals, index);
                    } else if (type == -1 && cellUp[iCell]  <= threshold ||
                               type ==  1 && cellLow[iCell] >= threshold) {
                        if (isTriangulated) 
                            splitter.addSimplex(iCell);
                        else 
                            splitter.addCellTriangulation(iCell);
                    }
                }
            }
        }
        outField = splitter.createOutField(null);
        return outField;
    }
}
