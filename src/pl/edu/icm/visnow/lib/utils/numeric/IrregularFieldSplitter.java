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
import java.util.Arrays;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.cells.Hex;
import pl.edu.icm.jscic.cells.Prism;
import pl.edu.icm.jscic.cells.Pyramid;
import pl.edu.icm.jscic.cells.Quad;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import static pl.edu.icm.jscic.cells.CellType.*;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import static pl.edu.icm.visnow.lib.utils.numeric.SliceLookupTable.*;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class IrregularFieldSplitter extends Splitter
{
    protected IrregularField irregularInField;

    protected ArrayList<ArrayList<int[]>[]> newCells = new ArrayList<>();
    protected ArrayList<ArrayList<int[]>[]> newCellDataIndices = new ArrayList<>();
    protected ArrayList<int[]> totalCellsInSets = new ArrayList<>();

    protected ArrayList<int[]>[] newCellsInSet;
    protected ArrayList<int[]>[] newCellDataIndicesInSet;
    
    protected int[] currentCells;
    protected int[] currentDataIndices;
    protected byte[] currentCellOrientations;


    public IrregularFieldSplitter(IrregularField inField, int position)
    {
        super(inField, position);
        this.irregularInField = inField;
    }

    @SuppressWarnings("unchecked")
    public void initCellSetSplit(CellSet trCS)
    {
        Arrays.fill(totalNewCells, 0);
        Arrays.fill(currentNewCells, -1);
        newCellsInSet = new ArrayList[Cell.getNProperCellTypes()];
        newCellDataIndicesInSet = new ArrayList[Cell.getNProperCellTypes()];
        for (int i = 0; i < Cell.getNProperCellTypes(); i++) {
            newCellsInSet[i] = new ArrayList<>();
            newCellDataIndicesInSet[i] = new ArrayList<>();
        }
        newCells.add(newCellsInSet);
        newCellDataIndices.add(newCellDataIndicesInSet);
        totalNewCells = new int[Cell.getNProperCellTypes()];
        totalCellsInSets.add(totalNewCells);
        Arrays.fill(currentNewCells, -1);
    }

    public void initCellArraySplit(CellArray ca)
    {
        cellType = ca.getType();
        nCellNodes = cellType.getNVertices();
        nodes = ca.getNodes();
        dataIndices = ca.getDataIndices();
    }
    
    private void addChunk(CellType subcellType)
    {
        int subcellIndex = subcellType.getValue();
        currentCells = new int[subcellType.getNVertices() * CHUNK];
        currentDataIndices = new int[CHUNK];
        currentCellOrientations = new byte[CHUNK];
        newCellsInSet[subcellIndex].add(currentCells);
        newCellDataIndicesInSet[subcellIndex].add(currentDataIndices);
    }

    public void processSimplex(int iCell, float[] vals, int cellDataIndex)
    {
        int[] slicedCell = new int[nCellNodes];
        System.arraycopy(nodes, iCell * nCellNodes, slicedCell, 0, nCellNodes);
        processSimplex(slicedCell, vals, cellDataIndex);
    }

    public void processSimplex(int[] slicedSimplex, float[] vals, int cellDataIndex)
    {
        CellType subcellType = getSubcellType(cellType, vals, position);
        if (subcellType.getValue() < 0)
            return;
        int subcellIndex = subcellType.getValue();
        int[] subcellNodes = getSubcellNodes(cellType, vals, position);
        int currentCell = currentNewCells[subcellIndex];
        if (currentCell >= CHUNK || currentCell == -1) {
            addChunk(subcellType);
            currentCell = currentNewCells[subcellIndex] = 0;
        } else {
            int ind = newCellsInSet[subcellIndex].size() - 1;
            currentCells = newCellsInSet[subcellIndex].get(ind);
            currentDataIndices = newCellDataIndicesInSet[subcellIndex].get(ind);
        }
        int subcellSize = subcellNodes.length;
        for (int l = 0; l < subcellNodes.length; l++) {
            if (subcellNodes[l] < nCellNodes) {
                int node = slicedSimplex[subcellNodes[l]];
                currentCells[subcellSize * currentCell + l] = node;
                usedNodes[node] = true;
            } else {
                int n0 = ADDED_NODES[nCellNodes][subcellNodes[l]][0];
                int n1 = ADDED_NODES[nCellNodes][subcellNodes[l]][1];
                int p0 = slicedSimplex[n0];
                int p1 = slicedSimplex[n1];
                long key = p0 < p1 ? (long) p1 << 32 | (long) p0 : (long) p0 << 32 | (long) p1;

                FieldPosition node = newNodes.get(key);
                if (node == null) {
                    float t = vals[n1] / (vals[n1] - vals[n0]);
                    newNodes.put(key, new FieldPosition(nFieldPositions, nFieldPositions, new int[] {p0, p1}, new float[] {t, 1 -t}));
                    currentCells[subcellSize * currentCell + l] = nInNodes + nFieldPositions;
                    nFieldPositions += 1;
                } else {
                    currentCells[subcellSize * currentCell + l] = nInNodes + node.index;
                }
            }
        }
        currentDataIndices[currentCell] = cellDataIndex;
        
        //TODO orientation here
        totalNewCells[subcellIndex] += 1;
        currentNewCells[subcellIndex] += 1;
        totalOutputCells += 1;
    }

    public void processCell(int iCell, float[] vals)
    {
        int[] slicedCell = new int[nCellNodes];
        System.arraycopy(nodes, iCell * nCellNodes, slicedCell, 0, nCellNodes);
        if (dataIndices != null)
            processCell(slicedCell, vals, dataIndices[iCell]);
        else
            processCell(slicedCell, vals, -1);
    }

    public void processCell(int[] cell, float[] vals, int cellDataIndex)
    {
        if (cellType.isSimplex())
            processSimplex(cell, vals, cellDataIndex);
        else {
            for (int l = 0; l < cell.length; l++)
                usedNodes[cell[l]] = true;
            CellType newCellType;
            int[][] cellTriangulation;
            int[][] triangIndices;
            switch (cellType) {
                case QUAD:
                    newCellType = CellType.TRIANGLE;
                    cellTriangulation = Quad.triangulationVertices(cell);
                    triangIndices = Quad.triangulationIndices(cell);
                    break;
                case PYRAMID:
                    newCellType = CellType.TETRA;
                    cellTriangulation = Pyramid.triangulationVertices(cell);
                    triangIndices = Pyramid.triangulationIndices(cell);
                    break;
                case PRISM:
                    newCellType = CellType.TETRA;
                    cellTriangulation = Prism.triangulationVertices(cell);
                    triangIndices = Prism.triangulationIndices(cell);
                    break;
                case HEXAHEDRON:
                    newCellType = CellType.TETRA;
                    cellTriangulation = Hex.triangulationVertices(cell);
                    triangIndices = Hex.triangulationIndices(cell);
                    break;
                default:
                    return;
            }
            int nSimplexNodes = newCellType.getNVertices();
            for (int iSimplex = 0; iSimplex < cellTriangulation.length; iSimplex++) {
                int[] slicedSimplex = cellTriangulation[iSimplex];
                float[] slicedVals = new float[nSimplexNodes];
                for (int i = 0; i < nSimplexNodes; i++)
                    slicedVals[i] = vals[triangIndices[iSimplex][i]];
                CellType subcellType = getSubcellType(newCellType, slicedVals, position);
                if (subcellType.getValue() < 0)
                    continue;
                int subcellIndex = subcellType.getValue();
                int[] subcellNodes;
                if (position != 0)
                    subcellNodes = getSubcellNodes(newCellType, slicedVals, position > 0);
                else
                    subcellNodes = getSliceNodes(newCellType, slicedVals);
                int currentCell = currentNewCells[subcellIndex];
                if (currentCell >= CHUNK || currentCell == -1) {
                    addChunk(subcellType);
                    currentCell = currentNewCells[subcellIndex] = 0;
                } else {
                    int ind = newCellsInSet[subcellIndex].size() - 1;
                    currentCells = newCellsInSet[subcellIndex].get(ind);
                    currentDataIndices = newCellDataIndicesInSet[subcellIndex].get(ind);
                }
                int subcellSize = subcellNodes.length;
                for (int l = 0; l < subcellNodes.length; l++) {
                    if (subcellNodes[l] < nSimplexNodes) {
                        int node = slicedSimplex[subcellNodes[l]];
                        currentCells[subcellSize * currentCell + l] = node;
                        usedNodes[node] = true;
                    } else {
                        int n0 = ADDED_NODES[nSimplexNodes][subcellNodes[l]][0];
                        int n1 = ADDED_NODES[nSimplexNodes][subcellNodes[l]][1];
                        int p0 = slicedSimplex[n0];
                        int p1 = slicedSimplex[n1];
                        long key = p0 < p1 ? (long) p1 << 32 | (long) p0 : (long) p0 << 32 | (long) p1;

                        FieldPosition node = newNodes.get(key);
                        if (node == null) {
                            float t = slicedVals[n1] / (slicedVals[n1] - slicedVals[n0]);
                            newNodes.put(key, new FieldPosition(nFieldPositions, nFieldPositions, new int[] {p0, p1}, new float[] {t, 1 -t}));
                            currentCells[subcellSize * currentCell + l] = nInNodes + nFieldPositions;
                            nFieldPositions += 1;
                        } else {
                            currentCells[subcellSize * currentCell + l] = nInNodes + node.index;
                        }
                    }
                }
                currentDataIndices[currentCell] = cellDataIndex;
                totalNewCells[subcellIndex] += 1;
                currentNewCells[subcellIndex] += 1;
                totalOutputCells += 1;
            }
        }
    }

    public void addSimplex(int iCell)
    {
        int[] simplex = new int[nCellNodes];
        System.arraycopy(nodes, iCell * nCellNodes, simplex, 0, nCellNodes);
        if (dataIndices != null)
            addSimplex(simplex, dataIndices[iCell]);
        else
            addSimplex(simplex, -1);
    }

    public void addSimplex(int[] simplex, int cellDataIndex)
    {
        int currentCell = currentNewCells[cellType.getValue()];
        int cellIndex = cellType.getValue();
        if (currentCell >= CHUNK || currentCell == -1) {
            addChunk(cellType);
            currentCell = currentNewCells[cellIndex] = 0;
        } else {
            int ind = newCellsInSet[cellIndex].size() - 1;
            currentCells = newCellsInSet[cellIndex].get(ind);
            currentDataIndices = newCellDataIndicesInSet[cellIndex].get(ind);
        }
        for (int l = 0; l < simplex.length; l++)
            usedNodes[simplex[l]] = true;
        currentDataIndices[currentCell] = cellDataIndex;
        System.arraycopy(simplex, 0, currentCells, simplex.length * currentCell, simplex.length);
        totalNewCells[cellType.getValue()] += 1;
        currentNewCells[cellType.getValue()] += 1;
        totalOutputCells += 1;
    }

    public void addCellTriangulation(int iCell)
    {
        int nCellNodes = cellType.getNVertices();
        int[] cell = new int[nCellNodes];
        System.arraycopy(nodes, iCell * nCellNodes, cell, 0, nCellNodes);
        if (dataIndices != null)
            addCellTriangulation(cell, dataIndices[iCell]);
        else
            addCellTriangulation(cell, -1);
    }

    public void addCellTriangulation(int[] cell, int cellDataIndex)
    {
        if (cellType.isSimplex())
            addSimplex(cell, cellDataIndex);
        else {
            for (int l = 0; l < cell.length; l++)
                usedNodes[cell[l]] = true;
            CellType newCellType;
            int[][] cellTriangulation;
            switch (cellType) {
                case QUAD:
                    newCellType = CellType.TRIANGLE;
                    cellTriangulation = Quad.triangulationVertices(cell);
                    break;
                case PYRAMID:
                    newCellType = CellType.TETRA;
                    cellTriangulation = Pyramid.triangulationVertices(cell);
                    break;
                case PRISM:
                    newCellType = CellType.TETRA;
                    cellTriangulation = Prism.triangulationVertices(cell);
                    break;
                case HEXAHEDRON:
                    newCellType = CellType.TETRA;
                    cellTriangulation = Hex.triangulationVertices(cell);
                    break;
                default:
                    return;
            }
            for (int[] simplex : cellTriangulation) {
                int currentCell = currentNewCells[newCellType.getValue()];
                if (currentCell >= CHUNK || currentCell == -1) {
                    addChunk(newCellType);
                    currentCell = currentNewCells[newCellType.getValue()] = 0;
                } else {
                    int ind = newCellsInSet[newCellType.getValue()].size() - 1;
                    currentCells = newCellsInSet[newCellType.getValue()].get(ind);
                    currentDataIndices = newCellDataIndicesInSet[newCellType.getValue()].get(ind);
                }
                currentDataIndices[currentCell] = cellDataIndex;
                System.arraycopy(simplex, 0, currentCells, simplex.length * currentCell, simplex.length);
                totalNewCells[newCellType.getValue()] += 1;
                currentNewCells[newCellType.getValue()] += 1;
                totalOutputCells += 1;
            }
        }
    }

    public IrregularField createOutField(float[] normal)
    {
        if (totalOutputCells == 0)
            return null;
        FloatLargeArray inNormals = null;
        if (normal == null || normal.length != 3)
            inNormals = new FloatLargeArray(3 * irregularInField.getNNodes(), true);
        nOldNodes = 0;
        for (int i = 0; i < usedNodes.length; i++)
            if (usedNodes[i])
                nOldNodes += 1;

        long[] oldNodeIndices = new long[nOldNodes];
        nOutNodes = nOldNodes + nFieldPositions;
        if (nOutNodes == 0)
            return null;
        newNodesArray = new FieldPosition[nFieldPositions];
        for (FieldPosition newNode : newNodes.values())
            newNodesArray[newNode.index] = newNode;

        globalFieldPositionIndices = new int[nInNodes + nFieldPositions];
        Arrays.fill(globalFieldPositionIndices, -1);
        int cNode = 0;
        for (int i = 0; i < usedNodes.length; i++)
            if (usedNodes[i]) {
                globalFieldPositionIndices[i] = cNode;
                oldNodeIndices[cNode] = i;
                cNode += 1;
            }
        for (int i = 0; i < nFieldPositions; i++, cNode++)
            globalFieldPositionIndices[nInNodes + i] = cNode;
        outField = new IrregularField(nOutNodes);

        FloatLargeArray coords = irregularInField.getCurrentCoords();
        FloatLargeArray outCoords = new FloatLargeArray(3 * (long)nOutNodes, false);
        int k = 0;
        for (int i = 0; i < usedNodes.length; i++)
            if (usedNodes[i]) {
                LargeArrayUtils.arraycopy(coords, 3 * i, outCoords, k, 3);
                k += 3;
            }
        for (int i = 0; i < nFieldPositions; i++) {
            long k0 = newNodesArray[i].p[0];
            long k1 = newNodesArray[i].p[1];
            float r = newNodesArray[i].t[0];
            for (int j = 0; j < 3; j++, k++)
                outCoords.setFloat(k, r *      coords.getFloat(3 * k0 + j) + 
                                     (1 - r) * coords.getFloat(3 * k1 + j));
        }
        outField.setCurrentCoords(outCoords);
        interpolateData();

        for (int iSet = 0; iSet < irregularInField.getNCellSets(); iSet++) {
            CellSet trCS = irregularInField.getCellSet(iSet);
            CellSet outCS = new CellSet(trCS.getName());

            totalNewCells = totalCellsInSets.get(iSet);
            newCellsInSet = newCells.get(iSet);
            newCellDataIndicesInSet = newCellDataIndices.get(iSet);

            for (int i = 0; i < trCS.getNComponents(); i++)
                outCS.addComponent(trCS.getComponent(i).cloneShallow());
            if (normal == null || normal.length != 3)
                for (CellArray inCA : trCS.getCellArrays()) 
                    if (inCA != null && inCA.getDim() == 2) {
                        inCA.computeCellNormals(coords);
                        FloatLargeArray cellNormals = inCA.getCellNormals();
                        float[] norm = new float[3];
                        for (int i = 0, l = 0; i < inCA.getNCells(); i++) {
                            LargeArrayUtils.arraycopy(cellNormals, 3 * i, norm, 0, 3);
                            for (int j = 0; j < inCA.getNCellNodes(); j++, l++) 
                                LargeArrayUtils.arraycopy(norm, 0, inNormals, 3 * inCA.getNodes()[l], 3);
                        }
                    }
            for (int iArray = 0; iArray < Cell.getNProperCellTypes(); iArray++) {
                CellType type = CellType.getType(iArray);
                int nVertsInCell = type.getNVertices();
                int nCellsInArray = totalNewCells[iArray];
                if (nCellsInArray < 1)
                    continue;
                ArrayList<int[]> cellsInArray = newCellsInSet[iArray];
                ArrayList<int[]> cellDataIndicesInArray = newCellDataIndicesInSet[iArray];
                int[] cellNodes = new int[nVertsInCell * nCellsInArray];
                int[] cellDataIndices = new int[nCellsInArray];
                byte[] orientations = new byte[nCellsInArray];
                k = 0;
                for (int i = 0; i < cellsInArray.size(); i++) {
                    int n = CHUNK;
                    if (i == cellsInArray.size() - 1)
                        n = nCellsInArray % CHUNK;
                    int[] nodesChunk = cellsInArray.get(i);
                    int[] dataIndicesChunk = cellDataIndicesInArray.get(i);
                    int[] cellVerts = new int[nVertsInCell];
                    for (int j = 0; j < n; j++, k++) {
                        cellDataIndices[k] = dataIndicesChunk[j];
                        for (int l = 0; l < cellVerts.length; l++)
                            cellVerts[l] = globalFieldPositionIndices[nodesChunk[j * nVertsInCell + l]];
                        Cell cell = Cell.createCell(CellType.getType(iArray), 3, cellVerts, (byte)1);
                        int orientation = 1;
                        switch (type) {
                        case TETRA:
                        case PYRAMID:
                        case PRISM:
                        case HEXAHEDRON:
                            orientation = cell.geomOrientation(outCoords);
                            break;
                        case TRIANGLE:
                        case QUAD:
                            if (normal == null || normal.length != 3) {
                                float[] norm = new float[3];
                                for (int l = 0; l < cellVerts.length; l++) {
                                    int cellVert = cellVerts[l];
                                    if (cellVert < nOldNodes) {
                                        LargeArrayUtils.arraycopy(inNormals, 3 * oldNodeIndices[cellVert], norm, 0, 3);
                                        orientation = cell.geomOrientation(outCoords, norm);
                                        break;
                                    }
                                    else
                                        orientation = cell.geomOrientation(outCoords, normal);
                                }
                            }
                            break;
                        default:        
                        }
                        System.arraycopy(cell.getVertices(), 0, cellNodes, k * nVertsInCell, nVertsInCell);
                        orientations[k] = orientation > 0 ? 1 : (byte)0;
                    }
                }
                outCS.addCells(new CellArray(CellType.getType(iArray), cellNodes, orientations, cellDataIndices));
            }
            outCS.generateDisplayData(outCoords);
            outField.addCellSet(outCS);
        }
        return outField;
    }

}
