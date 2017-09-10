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
package pl.edu.icm.visnow.lib.basic.mappers.ConnectedComponents;

import java.util.Arrays;
import java.util.Vector;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class ProcessComponents
{

    private static int markComponent(CellSet cellSet, int[] nodeIndices, byte[][] cellIndices,
                                      int node0, int iComponent, int[] nCells)
    {
        nodeIndices[node0] = iComponent;
        Arrays.fill(nCells, 0);
        boolean nodesAdded = true;
        int nNodesAdded = 1;
        while (nodesAdded) {
            nodesAdded = false;
            for (int iCellArray = 0; iCellArray < Cell.getNProperCellTypes(); iCellArray++) {
                CellArray cellArray = cellSet.getCellArrays()[iCellArray];
                if (cellArray == null || cellArray.getNodes() == null || cellArray.getNodes().length == 0)
                    continue;
                byte[] cellMarks = cellIndices[iCellArray];
                int nCellNodes = cellArray.getNCellNodes();
                int[] nodes = cellArray.getNodes();
                for (int i = 0; i < nodes.length; i += nCellNodes) {
                cellLoop:        
                    for (int j = 0; j < nCellNodes; j++) {
                        if (nodeIndices[nodes[i + j]] == iComponent) {
                            for (int k = 0; k < nCellNodes; k++) 
                                if (nodeIndices[nodes[i + k]] == -1) {
                                    nodeIndices[nodes[i + k]] = iComponent;
                                    nodesAdded = true;
                                    nNodesAdded += 1;
                                }
                            int l = i / nCellNodes;
                            if (cellMarks[l] == (byte)0)
                               nCells[iCellArray] += 1;
                            cellMarks[i / nCellNodes] = (byte)1;
                            break cellLoop;
                        }
                    }
                }
            }
        }
        return nNodesAdded;
    }
    
    public static Vector<CellSet> split(int nNodes, CellSet cellSet, int iCellSet, int[][] nComponentNodes)
    {
        Vector<CellSet> components = new Vector<>();
        Vector<Integer> nCmpNodes = new Vector<>();
        int[] indices = new int[nNodes];
        Arrays.fill(indices, -1);
        byte[][] cellIndices = new byte[Cell.getNProperCellTypes()][];
        for (int i = 0; i < cellIndices.length; i++) 
            if (cellSet.getCellArrays()[i] != null && cellSet.getCellArrays()[i].getNCells() > 0) {
                cellIndices[i] = new byte[cellSet.getCellArrays()[i].getNCells()];
                Arrays.fill(cellIndices[i], (byte)0);
            }
            else
                cellIndices[i] = null;
        int nComponents = 0;
        for (int i = 0; i < indices.length; i++) 
            if (indices[i] == -1) {
                int[] nOutArraysCells = new int[Cell.getNProperCellTypes()];
                nCmpNodes.add(markComponent(cellSet, indices, cellIndices, i, nComponents, nOutArraysCells));
                CellSet component = new CellSet(cellSet.getName() + "_" + nComponents);
                for (int iCellArray = 0; iCellArray < Cell.getNProperCellTypes(); iCellArray++) {
                    CellArray cellArray = cellSet.getCellArrays()[iCellArray];
                    if (cellArray == null || cellArray.getNCellNodes() < 2 || 
                        cellArray.getNodes() == null || cellArray.getNodes().length == 0)
                        continue;
                    int[] inNodes = cellArray.getNodes();
                    int[] inIndices = cellArray.getDataIndices();
                    byte[] inOrientations = cellArray.getOrientations();
                    int nOutCells = nOutArraysCells[iCellArray];
                    int nCellNodes = cellArray.getNCellNodes();
                    int[] outNodes         = new int[nOutCells * nCellNodes];
                    int[] outIndices       = new int[nOutCells];
                    byte[] outOrientations = new byte[nOutCells];
                    for (int j = 0; j < cellArray.getNCells(); j++) 
                        if (indices[inNodes[j * nCellNodes]] == nComponents) {
                            System.arraycopy(inNodes, j * nCellNodes, outNodes, nOutCells * nCellNodes, nCellNodes);
                            if (inIndices != null)
                                outIndices[nOutCells] = inIndices[j];
                            outOrientations[nOutCells] = inOrientations[j];
                            nOutCells += 1;
                        }
                    component.setCellArray(new CellArray(cellArray.getType(), outNodes, outOrientations, outIndices));
                }
                components.add(component);
                nComponents += 1;
            }
        nComponentNodes[iCellSet] = new int[nCmpNodes.size()];
        for (int j = 0; j < nCmpNodes.size(); j++) 
            nComponentNodes[iCellSet][j] = nCmpNodes.get(j);
        return components;
    }
    
    public static IrregularField splitInConnectedComponents(IrregularField inField, int[][] nComponentNodes)
    {
        if (inField == null)
            return null;
        IrregularField outField = new IrregularField(inField.getNNodes());
        outField.setCoords(inField.getCoords().cloneShallow());
        for (DataArray component : inField.getComponents())
            outField.addComponent(component.cloneShallow());
        for (int i = 0; i < inField.getNCellSets(); i++) {
            CellSet cellSet = inField.getCellSet(i);
            Vector<CellSet> components = split((int)inField.getNNodes(), cellSet, i, nComponentNodes);
            for (CellSet cellSetcomponent : components)
                outField.addCellSet(cellSetcomponent);
        }
        return outField;
    }
            

}
