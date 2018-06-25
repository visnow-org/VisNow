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

package pl.edu.icm.visnow.lib.utils.numeric;

import java.util.ArrayList;
import java.util.HashMap;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */

public class Splitter
{
    
    protected static final int CHUNK = 4096;
    protected Field inField = null;
    protected FloatLargeArray coords = null;
    protected HashMap<Long, FieldPosition> newNodes = new HashMap<>();

    protected int position = 0;

    protected boolean[] usedNodes;
    protected int nInNodes;
    protected int nOldNodes;
    protected int nNewNodes;
    protected int nOutNodes;
    protected int[] globalFieldPositionIndices;
    
    protected int nFieldPositions;

    protected int totalFieldPositions = 0;

    protected int totalOutputCells = 0;

    protected int[] totalNewCells = new int[Cell.getNProperCellTypes()];
    
    protected int[] currentNewCells = new int[Cell.getNProperCellTypes()];

    protected CellType cellType;
    protected int nCellNodes;
    protected int[] nodes;
    protected int[] dataIndices;

    protected FieldPosition[] newNodesArray;
    protected IrregularField outField;

    protected int nThreads = VisNow.availableProcessors();
    
    public Splitter(Field inField, int position)
    {
        this.inField = inField;
        coords = inField.getCurrentCoords();
        this.position = position;
        nInNodes = (int) inField.getNNodes();
        usedNodes = new boolean[nInNodes];
        nOldNodes = nNewNodes = nOutNodes = 0;
        nNewNodes = 0;
        totalOutputCells = 0;
        totalNewCells = new int[Cell.getNProperCellTypes()];
        nCellNodes = cellType.getNVertices();
    }
    
    protected class Interpolate implements Runnable
    {
        int iThread;
        ArrayList<LargeArray> allInData;
        ArrayList<LargeArray>  allOutData;
        ArrayList<Integer> allVeclens;
        int nData;

        public Interpolate(int iThread, ArrayList<LargeArray> allInData, ArrayList<LargeArray> allOutData, ArrayList<Integer> allVeclens)
        {
            this.iThread = iThread;
            this.allInData = allInData;
            this.allOutData = allOutData;
            this.allVeclens = allVeclens;
            nData = allInData.size();
        }

        @Override
        public void run()
        {
            for (int iData = (iThread * nData) / nThreads; iData < ((iThread + 1) * nData) / nThreads; iData++) {
                LargeArray inData  = allInData.get(iData);
                LargeArray outData = allOutData.get(iData);
                int vlen = allVeclens.get(iData);
                long k = 0;
                for (int i = 0; i < usedNodes.length; i++)
                    if (usedNodes[i]) {
                        LargeArrayUtils.arraycopy(inData, vlen * i, outData, k, vlen);
                        k += vlen;
                    }
                for (int i = 0; i < newNodesArray.length; i++) {
                    int k0 = newNodesArray[i].p[0];
                    int k1 = newNodesArray[i].p[1];
                    float r = newNodesArray[i].t[0];
                    for (int j = 0; j < vlen; j++, k++)
                        outData.setFloat(k, r * inData.getFloat(vlen * k0 + j) + (1 - r) * inData.getFloat(vlen * k1 + j));
                }
            }
        }
        
    }

    protected void interpolateData()
    {
        ArrayList<LargeArray> allInData  = new ArrayList<>();
        ArrayList<LargeArray>  allOutData = new ArrayList<>();
        ArrayList<Integer> allVeclens = new ArrayList<>();
        for (int iData = 0; iData < inField.getNComponents(); iData++) {
            DataArray inDA = inField.getComponent(iData);
            if (!inDA.isNumeric())
                continue;
            int vlen = inDA.getVectorLength();
            TimeData inTimeData = inDA.getTimeData();
            for (int iStep = 0; iStep < inTimeData.getNSteps(); iStep++) {
                allInData.add(inTimeData.getValue(inTimeData.getTime(iStep)));
                allOutData.add(LargeArrayUtils.create(inTimeData.getValue(iStep).getType(), vlen * nOutNodes));
                allVeclens.add(vlen);
            }
        }
        
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread] = new Thread(new Interpolate(iThread, allInData, allOutData, allVeclens));
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread].start();
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        int iOutData = 0;
        for (int iData = 0; iData < inField.getNComponents(); iData++) {
            DataArray inDA = inField.getComponent(iData);
            if (!inDA.isNumeric())
                continue;
            int vlen = inDA.getVectorLength();
            TimeData inTimeData = inDA.getTimeData();
            TimeData outTimeData = new TimeData(inDA.getType());
            for (int iStep = 0; iStep < inTimeData.getNSteps(); iStep++, iOutData++) {
                outTimeData.setValue(allOutData.get(iOutData), inTimeData.getTime(iStep));
            }
            outField.addComponent(DataArray.create(outTimeData, vlen, inDA.getName(), inDA.getUnit(), inDA.getUserData()).
                                            preferredRanges(inDA.getPreferredMinValue(),     inDA.getPreferredMaxValue(), 
                                                            inDA.getPreferredPhysMinValue(), inDA.getPreferredPhysMaxValue()));
        }
    }
    
    public FieldPosition[] getNewNodesArray()
    {
        return newNodesArray;
    }
}
