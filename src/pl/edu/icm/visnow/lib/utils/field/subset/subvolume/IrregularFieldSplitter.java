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


package pl.edu.icm.visnow.lib.utils.field.subset.subvolume;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import static pl.edu.icm.jscic.cells.CellType.*;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.FieldSplitter.NewCell;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.FieldSplitter.NewNode;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.FieldSplitter.PreservedNodes;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.FieldSplitter.Subset;
import static pl.edu.icm.visnow.lib.utils.field.subset.subvolume.FieldSplitter.Subset.*;
import static pl.edu.icm.visnow.lib.utils.field.subset.subvolume.FieldSplitter.subset;
import static pl.edu.icm.visnow.lib.utils.field.subset.subvolume.SimplexSubCell.SIMPLEX_TYPE;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */

public class IrregularFieldSplitter extends FieldSplitter
{

    private IrregularFieldSplitter()
    {
    }
    
    private static void splitCell (CellType cellType, int[] cVerts, float[] vals, float[] cellNormals, int index, 
                                   HashMap<Long, NewNode>newNodes, ArrayList<NewCell> newCells, PreservedNodes oldNodes)
    {
        int dim = cellType.getDim();
        Cell cell = Cell.createCell(cellType, cVerts, (byte)0);
        int[][] triangulatedVerts = cell.triangulationVertices();
        for (int i = 0; i < triangulatedVerts.length; i++) {
            int[] tVerts = triangulatedVerts[i];
            float[] tVals = new float[tVerts.length];
            for (int j = 0; j < tVals.length; j++) 
                tVals[j] = vals[tVerts[j]];
            Subset type = subset(cellType, tVals);
            switch (type) {
            case VOID:
                break;
            case NONTRIVIAL:
                NewCell subCell = SimplexSubCell.cutSimplex(tVerts, tVals, 1, index, cellNormals, oldNodes);
                NewNode[] newVerts = subCell.newVerts;
                for (int j = 0; j < newVerts.length; j++) 
                    if (newVerts[j] != null) {
                        long key = newVerts[j].getHash();
                        if (newNodes.containsKey(key))
                            newVerts[j] = newNodes.get(key);
                        else
                            newNodes.put(key, newVerts[j]);
                    }
                newCells.add(subCell);   
                break;
            case WHOLE:
                newCells.add(new NewCell(SIMPLEX_TYPE[dim], tVerts, new NewNode[3], cellNormals, 0, oldNodes));
                break;
            default:
            }
        }
    }
    
    private static void sliceCell (CellType cellType, int[] cVerts, float[] vals, float[] cellNormals, int index, 
                                   HashMap<Long, NewNode>newNodes, ArrayList<NewCell> newCells, PreservedNodes oldNodes)
    {
        int dim = cellType.getDim();
        Cell cell = Cell.createCell(cellType, cVerts, (byte)0);
        int[][] triangulatedVerts = cell.triangulationVertices();
        for (int[] tVerts : triangulatedVerts) {
            float[] tVals = new float[tVerts.length];
            for (int j = 0; j < tVals.length; j++) 
                tVals[j] = vals[tVerts[j]];
            Subset type = subset(cellType, tVals);
            switch (type) {
                case VOID:
                    break;
                case NONTRIVIAL:
                    NewCell subCell = SimplexSubCell.sliceSimplex(tVerts, tVals, index, cellNormals, oldNodes);
                    NewNode[] newVerts = subCell.newVerts;
                    for (int j = 0; j < newVerts.length; j++)
                        if (newVerts[j] != null) {
                            long key = newVerts[j].getHash();
                            if (newNodes.containsKey(key))
                                newVerts[j] = newNodes.get(key);
                            else
                                newNodes.put(key, newVerts[j]);
                        }
                    newCells.add(subCell);
                    break;
                case WHOLE:
                    newCells.add(new NewCell(SIMPLEX_TYPE[dim], tVerts, new NewNode[3], cellNormals, 0, oldNodes));
                    break;
                default:
            }
        }
    }
    
    private static float[] computeThresholdingVals(IrregularField in, LargeArray thresholdedVals, int veclen, float threshold, boolean above)
    {
        float[] thrVals = new float[(int)in.getNNodes()];
        for (int i = 0; i < thrVals.length; i++) {
            float thresholdedVal = 0;
            if (veclen == 1)
                thresholdedVal = thresholdedVals.getFloat(i);
            else {
                for (int j = 0, l = veclen * i; j < veclen; j++, l++)
                    thresholdedVal += thresholdedVals.getFloat(l) * thresholdedVals.getFloat(l);
                thresholdedVal = (float)Math.sqrt(thresholdedVal);
            }
            thrVals[i] = above ? thresholdedVal - threshold :
                              threshold - thresholdedVal;
        }
        return thrVals;
    }
    
    private static float[] computeThresholdingVals(IrregularField in, float[] thresholdedVals, int veclen, float threshold, boolean above)
    {
        float[] thrVals = new float[(int)in.getNNodes()];
        for (int i = 0; i < thrVals.length; i++) {
            float thresholdedVal = 0;
            if (veclen == 1)
                thresholdedVal = thresholdedVals[i];
            else {
                for (int j = 0, l = veclen * i; j < veclen; j++, l++)
                    thresholdedVal += thresholdedVals[l] * thresholdedVals[l];
                thresholdedVal = (float)Math.sqrt(thresholdedVal);
            }
            thrVals[i] = above ? thresholdedVal - threshold :
                              threshold - thresholdedVal;
        }
        return thrVals;
    }
    
    private static IrregularField createOutfield(IrregularField in, 
                                                HashMap<CellSet, ArrayList<NewCell>> newCellsInSets,
                                                HashMap<Long, NewNode> newNodes, 
                                                PreservedNodes oldNodes)
    {
        int[] retainedNodeIndices = oldNodes.getIndices();
        int nOldNodes = oldNodes.getnPreservedNodes();
        
        int nOutNodes = nOldNodes;
        for (NewNode node : newNodes.values()) {
            node.setIndex(nOutNodes);
            nOutNodes += 1;
        }
        IrregularField outField = new IrregularField(nOutNodes);
        FloatLargeArray outCoords = interpolateCoords(in, nOutNodes, retainedNodeIndices, newNodes);
        outField.setCurrentCoords(outCoords);
        
        interpolateData(in, outField, nOutNodes, retainedNodeIndices, newNodes);
        int[] ind = new int[nOutNodes];
        for (int i = 0; i < ind.length; i++) 
            ind[i] = i;
        outField.addComponent(DataArray.create(ind, 1, "ind"));
        
        for (CellSet cellSet : in.getCellSets()) {
            CellSet outCellSet = new CellSet(cellSet.getName());
            
            int[] nOutCells = new int[Cell.getNProperCellTypes()];
            int[] iOutCells = new int[Cell.getNProperCellTypes()];
            int[] iOutNodes = new int[Cell.getNProperCellTypes()];
            int[][] outNodes = new int[Cell.getNProperCellTypes()][];
            byte[][] orientations = new byte[Cell.getNProperCellTypes()][];
            int[][] dataIndices = new int[Cell.getNProperCellTypes()][];
            
            for (NewCell newCell : newCellsInSets.get(cellSet))
                nOutCells[newCell.type.getValue()] += 1;

            boolean dataPresent = false;
            if (cellSet.getComponents() != null && !cellSet.getComponents().isEmpty()) {
                dataPresent = true;
                for (DataArray component : cellSet.getComponents()) 
                    outCellSet.addComponent(component.cloneShallow());
            }
            
            for (int i = 0; i < Cell.getNProperCellTypes(); i++) 
                if (nOutCells[i] != 0) {
                    int nOutCellNodes = CellType.getType(i).getNVertices();
                    outNodes[i] = new int[nOutCells[i] * nOutCellNodes];
                    orientations[i] = new byte[nOutCells[i]];
                    if (dataPresent)
                        dataIndices[i] = new int[nOutCells[i]];
                    iOutCells[i] = iOutNodes[i] = 0;
                }

            for (NewCell newCell : newCellsInSets.get(cellSet)) {
                int iCellArr = newCell.type.getValue();
                int iOutNode = iOutNodes[iCellArr];
                    Cell outCell = outputCell(newCell, outCoords);
                    for (int j = 0; j < newCell.verts.length; j++, iOutNode++) 
                        outNodes[iCellArr][iOutNode] = outCell.getVertices()[j];
                    orientations[iCellArr][iOutCells[iCellArr]] = outCell.getOrientation();
                    if (dataPresent)
                        dataIndices[iCellArr][iOutCells[iCellArr]] = newCell.dataIndex;
                iOutCells[iCellArr] += 1;
                iOutNodes[newCell.type.getValue()] = iOutNode;
            }
            
            for (int i = 0; i < nOutCells.length; i++) 
                if (nOutCells[i] != 0) {
                    CellArray ca = new CellArray(Cell.getProperCellTypes()[i], outNodes[i], orientations[i], dataIndices[i]);
                    outCellSet.addCells(ca);
                }
            outField.addCellSet(outCellSet);
        }
        return outField;
    }
    
    public static IrregularField splitField(IrregularField in, LargeArray thresholdedVals, int veclen, float threshold, boolean above)
    {
        float[] cellNormals = {0, 0, 1};
        HashMap<CellSet, ArrayList<NewCell>> newCellsInSets = new HashMap<>();
        HashMap<Long, NewNode> newNodes = new HashMap<>();
        PreservedNodes oldNodes = new PreservedNodes((int)in.getNNodes());
        float[] thrVals = computeThresholdingVals(in, thresholdedVals, veclen, threshold, above);
        int trueNSpace = in.getTrueNSpace();
        boolean emptyOut = true;
        for (CellSet cellSet : in.getCellSets()) {
            ArrayList<NewCell> newCellsInSet = new ArrayList<>();
            for (CellArray cellArray : cellSet.getCellArrays()) {
                if (cellArray == null || cellArray.getNCells() < 1)
                    continue;
                CellType type = cellArray.getType();
                int cellNNodes = cellArray.getNCellNodes();
                int[] nodes = cellArray.getNodes();
                float[] normals = null;
                FloatLargeArray cellArrayNormals = cellArray.getCellNormals();
                if (cellArrayNormals != null)
                    normals = cellArrayNormals.getData();
                for (int iInCell = 0; iInCell <  cellArray.getNCells(); iInCell++) {
                    Cell cell = cellArray.getCell(iInCell);
                    int[] verts = new int[cellNNodes];
                    float[] vals = new float[cellNNodes];
                    int index = 0;
                    if (cellArray.getDataIndices() != null)
                        index = cellArray.getDataIndices()[iInCell];
                    for (int i = 0; i < cellNNodes; i++) {
                        int iNode = verts[i] = nodes[cellNNodes * iInCell + i];
                        vals[i] = thrVals[iNode];
                    }
                    switch (subset(type, vals))
                    {
                    case VOID:
                        break;
                    case NONTRIVIAL:
                        splitCell(type, verts, thrVals, cellNormals, index, newNodes, newCellsInSet, oldNodes);
                        break;
                    case WHOLE:
                    if (trueNSpace < 2)
                        cellNormals = Arrays.copyOfRange(normals, 3 * iInCell, 3 * iInCell + 3);
                            newCellsInSet.add(new NewCell(type, verts, new NewNode[verts.length], cellNormals, index, oldNodes));
                        break;
                    case TRIANGULATED:
                        int[][] tetsVerts = cell.triangulationVertices();
                        for (int[] tetVerts : tetsVerts) 
                            newCellsInSet.add(new NewCell(TETRA, tetVerts, new NewNode[4], null, index, oldNodes));
                        break;
                    }
                }
            }
            if (!newCellsInSet.isEmpty())
                emptyOut = false;
            newCellsInSets.put(cellSet, newCellsInSet);
        }
        
        if (emptyOut)
            return null;
        return createOutfield(in, newCellsInSets, newNodes, oldNodes);
    }
    
    public static IrregularField sliceField(IrregularField in, float[] thresholdedVals, int veclen, float threshold, float[] cellNormals)
    {
        HashMap<CellSet, ArrayList<NewCell>> newCellsInSets = new HashMap<>();
        HashMap<Long, NewNode> newNodes = new HashMap<>();
        PreservedNodes oldNodes = new PreservedNodes((int)in.getNNodes());
        float[] thrVals = computeThresholdingVals(in, thresholdedVals, veclen, threshold, true);
        
        boolean emptyOut = true;
        for (CellSet cellSet : in.getCellSets()) {
            ArrayList<NewCell> newCellsInSet = new ArrayList<>();
            for (CellArray cellArray : cellSet.getCellArrays()) {
                if (cellArray == null || cellArray.getNCells() < 1)
                    continue;
                CellType type = cellArray.getType();
                int cellNNodes = cellArray.getNCellNodes();
                int[] nodes = cellArray.getNodes();
                for (int iInCell = 0; iInCell <  cellArray.getNCells(); iInCell++) {
                    int[] verts = new int[cellNNodes];
                    float[] vals = new float[cellNNodes];
                    int index = 0;
                    if (cellArray.getDataIndices() != null)
                        index = cellArray.getDataIndices()[iInCell];
                    for (int i = 0; i < cellNNodes; i++) {
                        int iNode = verts[i] = nodes[cellNNodes * iInCell + i];
                        vals[i] = thrVals[iNode];
                    }
                    switch (slice(type, vals))
                    {
                    case VOID:
                        break;
                    case NONTRIVIAL:
                        sliceCell(type, verts, thrVals, cellNormals, index, newNodes, newCellsInSet, oldNodes);
                        break;
                    }
                }
            }
            if (!newCellsInSet.isEmpty())
                emptyOut = false;
            newCellsInSets.put(cellSet, newCellsInSet);
        }
        
        if (emptyOut)
            return null;
        return createOutfield(in, newCellsInSets, newNodes, oldNodes);
    }
    
}
