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

package pl.edu.icm.visnow.lib.utils.slicing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import pl.edu.icm.jlargearrays.DoubleLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.cells.Point;
import pl.edu.icm.jscic.cells.Quad;
import pl.edu.icm.jscic.cells.RegularHex;
import pl.edu.icm.jscic.cells.Segment;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.IntLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.ObjectLargeArray;
import pl.edu.icm.jlargearrays.ShortLargeArray;
import pl.edu.icm.jlargearrays.UnsignedByteLargeArray;
import pl.edu.icm.visnow.lib.utils.interpolation.FieldPosition;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.NODE_INDICES;
import static pl.edu.icm.visnow.lib.utils.interpolation.SubsetGeometryComponents.NODE_POSITIONS;
import static pl.edu.icm.visnow.lib.utils.slicing.SliceLookupTable.*;
import static pl.edu.icm.visnow.lib.utils.slicing.SliceOperation.*;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class RegularFieldSplitter
{

    protected static final int CHUNK = 4096;


    protected HashMap<Long, FieldPosition> newNodes = new HashMap<>();

    protected RegularField inField;
    protected SliceOperation sliceType = SLICE;

    protected boolean[] usedNodes;
    protected int nInNodes;
    protected int nOldNodes;
    protected int nNewNodes;
    protected int nOutNodes;
    protected int[] dims;
    protected int[] globalNewNodeIndices;

    protected int totalNewNodes = 0;

    protected int totalOutputCells = 0;

    protected ArrayList<int[]>[] newCells;

    protected int[] totalNewCells = new int[Cell.getNProperCellTypes()];
    protected int[] currentNewCells = new int[Cell.getNProperCellTypes()];

    protected CellType cellType;
    protected int nCellNodes;
    protected int[] nodes;
    protected int[] dataIndices;

    protected FieldPosition[] newNodesArray;
    protected IrregularField outField;

    @SuppressWarnings("unchecked")
    public RegularFieldSplitter(RegularField inField, SliceOperation position)
    {
        this.inField = inField;
        this.sliceType = position;
        dims = inField.getDims();
        nInNodes = (int) inField.getNNodes();
        usedNodes = new boolean[nInNodes];
        nOldNodes = nNewNodes = nOutNodes = 0;
        nNewNodes = 0;
        totalOutputCells = 0;
        Arrays.fill(totalNewCells, 0);
        Arrays.fill(currentNewCells, CHUNK);
        newCells = (ArrayList<int[]>[]) (new ArrayList[Cell.getNProperCellTypes()]);
        for (int i = 0; i < Cell.getNProperCellTypes(); i++)
            newCells[i] = new ArrayList<>();
        totalNewCells = new int[Cell.getNProperCellTypes()];
        totalNewCells = new int[Cell.getNProperCellTypes()];
        switch (dims.length) {
            case 1:
                cellType = CellType.SEGMENT;
                break;
            case 2:
                cellType = CellType.QUAD;
                break;
            case 3:
                cellType = CellType.HEXAHEDRON;
                break;
        }
        nCellNodes = cellType.getNVertices();
    }

    public void processCell(int[] cell, float[] vals, boolean even)
    {
        CellType newCellType;
        int[][] cellTriangulation;
        int[][] triangIndices;
        switch (cellType) {
            case QUAD:
                newCellType = CellType.TRIANGLE;
                cellTriangulation = Quad.triangulationVertices(cell);
                triangIndices = Quad.triangulationIndices(cell);
                break;
            case HEXAHEDRON:
                newCellType = CellType.TETRA;
                cellTriangulation = RegularHex.triangulationVertices(cell, even);
                triangIndices = RegularHex.triangulationIndices(even);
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
            CellType subcellType;
            if (sliceType != SLICE)
                subcellType = getSubcellType(newCellType, slicedVals, sliceType == ABOVE);
            else
                subcellType = getSliceType(newCellType, slicedVals);
            if (subcellType.getValue() < 0)
                continue;
            CellType[] subcellNodes;
            if (sliceType != SLICE)
                subcellNodes = getSubcellNodes(newCellType, slicedVals, sliceType == ABOVE);
            else
                subcellNodes = getSliceNodes(newCellType, slicedVals);
            int currentCell = currentNewCells[subcellType.getValue()];
            int[] currentCells;
            if (currentCell >= CHUNK) {
                currentCells = new int[subcellType.getNVertices() * CHUNK];
                newCells[subcellType.getValue()].add(currentCells);
                currentCell = currentNewCells[subcellType.getValue()] = 0;
            } else
                currentCells = newCells[subcellType.getValue()].get(newCells[subcellType.getValue()].size() - 1);
            int subcellSize = subcellNodes.length;
            for (int l = 0; l < subcellNodes.length; l++) {
                //               System.out.printf("%3d: ", subcellNodes[l]);
                if (subcellNodes[l].getValue() < nSimplexNodes) {
                    int node = slicedSimplex[subcellNodes[l].getValue()];
                    currentCells[subcellSize * currentCell + l] = node;
                    usedNodes[node] = true;
                    //                  System.out.printf("%12d ", node);
                } else {
                    int n0 = ADD_NODES[nSimplexNodes][subcellNodes[l].getValue()][0];
                    int n1 = ADD_NODES[nSimplexNodes][subcellNodes[l].getValue()][1];
                    int p0 = slicedSimplex[n0];
                    int p1 = slicedSimplex[n1];
                    if (p0 > p1) {
                        int t = p0; p0 = p1; p1 = t;
                        t = n0; n0 = n1; n1 = t;
                    }
                    long key = (long) p1 << 32 | (long) p0;
                    FieldPosition node = newNodes.get(key);
                    if (node == null) {
                        newNodes.put(key, 
                            new FieldPosition(nNewNodes, nNewNodes,
                                              new int[] {p0, p1},
                                              new float[] 
                                               {slicedVals[n1] / (slicedVals[n1] - slicedVals[n0]),
                                               -slicedVals[n0] / (slicedVals[n1] - slicedVals[n0])}));
                        currentCells[subcellSize * currentCell + l] = nInNodes + nNewNodes;
                        nNewNodes += 1;
                    } else {
                        currentCells[subcellSize * currentCell + l] = nInNodes + node.index;
                    }
                }
                //               System.out.println("");
            }
            totalNewCells[subcellType.getValue()] += 1;
            currentNewCells[subcellType.getValue()] += 1;
            totalOutputCells += 1;
        }
    }

    public void addCellTriangulation(int iCell0)
    {
        int[] slicedCell = new int[]{iCell0, iCell0 + 1};
        addCellTriangulation(slicedCell, iCell0 % 2 == 0);
    }

    public void addCellTriangulation(int iCell0, int iCell1)
    {
        int k = iCell1 * dims[0] + iCell0;
        int[] slicedCell = new int[]{k, k + 1, k + dims[0] + 1, k + dims[0]};
        addCellTriangulation(slicedCell, (iCell0 + iCell1) % 2 == 0);
    }

    public void addCellTriangulation(int iCell0, int iCell1, int iCell2)
    {
        int l = dims[1] * dims[0];
        int k = (iCell2 * dims[1] + iCell1) * dims[0] + iCell0;
        int[] slicedCell = new int[]{k, k + 1, k + dims[0] + 1, k + dims[0],
                                     k + l, k + l + 1, k + l + dims[0] + 1, k + l + dims[0]};
        addCellTriangulation(slicedCell, (iCell0 + iCell1 + iCell2) % 2 == 0);
    }

    public void addCellTriangulation(int[] cell, boolean even)
    {
        for (int l = 0; l < cell.length; l++)
            usedNodes[cell[l]] = true;
        CellType newCellType;
        int[][] cellTriangulation;
        switch (cellType) {
            case POINT:
                newCellType = CellType.SEGMENT;
                cellTriangulation = Point.triangulationVertices(cell);
                break;
            case SEGMENT:
                newCellType = CellType.SEGMENT;
                cellTriangulation = Segment.triangulationVertices(cell);
                break;
            case QUAD:
                newCellType = CellType.TRIANGLE;
                cellTriangulation = Quad.triangulationVertices(cell);
                break;
            case HEXAHEDRON:
                newCellType = CellType.TETRA;
                cellTriangulation = RegularHex.triangulationVertices(cell, even);
                break;
            default:
                return;
        }
        for (int i = 0; i < cell.length; i++)
            usedNodes[cell[i]] = true;
        for (int[] simplex : cellTriangulation) {
            int currentCell = currentNewCells[newCellType.getValue()];
            int[] currentCells;
            if (currentCell >= CHUNK) {
                currentCells = new int[newCellType.getNVertices() * CHUNK];
                newCells[newCellType.getValue()].add(currentCells);
                currentCell = currentNewCells[newCellType.getValue()] = 0;
            } else
                currentCells = newCells[newCellType.getValue()].get(newCells[newCellType.getValue()].size() - 1);
            System.arraycopy(simplex, 0, currentCells, simplex.length * currentCell, simplex.length);
            totalNewCells[newCellType.getValue()] += 1;
            currentNewCells[newCellType.getValue()] += 1;
            totalOutputCells += 1;
        }
    }

    public IrregularField createOutField(float[] normal)
    {
        int k = 0;
        if (totalOutputCells == 0)
            return null;
        nOldNodes = 0;
        for (int i = 0; i < usedNodes.length; i++)
            if (usedNodes[i])
                nOldNodes += 1;

        nOutNodes = nOldNodes + nNewNodes;
        if (nOutNodes == 0)
            return null;
        newNodesArray = new FieldPosition[nNewNodes];
        for (FieldPosition newNode : newNodes.values())
            newNodesArray[newNode.index] = newNode;

        globalNewNodeIndices = new int[nInNodes + nNewNodes];
        Arrays.fill(globalNewNodeIndices, -1);
        int cNode = 0;
        for (int i = 0; i < usedNodes.length; i++)
            if (usedNodes[i]) {
                globalNewNodeIndices[i] = cNode;
                cNode += 1;
            }
        for (int i = 0; i < nNewNodes; i++, cNode++)
            globalNewNodeIndices[nInNodes + i] = cNode;
        outField = new IrregularField(nOutNodes);

        FloatLargeArray coords = inField.getCurrentCoords();
        FloatLargeArray outCoords = new FloatLargeArray(3 * (long) nOutNodes, false);
        if (coords != null) {
            for (int i = 0; i < usedNodes.length; i++)
                if (usedNodes[i]) {
                    LargeArrayUtils.arraycopy(coords, 3 * i, outCoords, k, 3);
                    k += 3;
                }
            for (int i = 0; i < nNewNodes; i++) {
                long k0 = newNodesArray[i].p[0];
                long k1 = newNodesArray[i].p[1];
                float t0 = newNodesArray[i].t[0];
                float t1 = newNodesArray[i].t[1];
                for (int j = 0; j < 3; j++, k++)
                    outCoords.setFloat(k, t0 * coords.getFloat(3 * k0 + j) + 
                                          t1 * coords.getFloat(3 * k1 + j));
            }
        } else {
            float[][] affine = inField.getAffine();
            k = 0;
            switch (dims.length) {
                case 1:
                    for (int i0 = 0; i0 < dims[0]; i0++)
                        if (usedNodes[i0]) {
                            for (int i = 0; i < 3; i++)
                                outCoords.setFloat(k + i, affine[3][i] + i0 * affine[0][i]);
                            k += 3;
                        }
                    break;
                case 2:
                    for (int i1 = 0, l = 0; i1 < dims[1]; i1++)
                        for (int i0 = 0; i0 < dims[0]; i0++, l++)
                            if (usedNodes[l]) {
                                for (int i = 0; i < 3; i++)
                                    outCoords.setFloat(k + i, affine[3][i] + i1 * affine[1][i] + i0 * affine[0][i]);
                                k += 3;
                            }
                    break;
                case 3:
                    for (int i2 = 0, l = 0; i2 < dims[2]; i2++)
                        for (int i1 = 0; i1 < dims[1]; i1++)
                            for (int i0 = 0; i0 < dims[0]; i0++, l++)
                                if (usedNodes[l]) {
                                    for (int i = 0; i < 3; i++)
                                        outCoords.setFloat(k + i, affine[3][i] + i2 * affine[2][i] + i1 * affine[1][i] + i0 * affine[0][i]);
                                    //                        System.out.printf("x%2d =         p%1d [%5.3f %5.3f %5.3f]%n",k/3, l, outCoords[k], outCoords[k+1], outCoords[k+2]);
                                    k += 3;
                                }
                    break;
            }
            for (int inewNode = 0; inewNode < nNewNodes; inewNode++) {
                int k0 = newNodesArray[inewNode].p[0];
                int k1 = newNodesArray[inewNode].p[1];
                float t0 = newNodesArray[inewNode].t[0];
                float t1 = newNodesArray[inewNode].t[1];
                float[] c0 = new float[3];
                float[] c1 = new float[3];
                int i00, i01, i02, i10, i11, i12;
                switch (dims.length) {
                    case 1:
                        for (int i = 0; i < 3; i++) {
                            c0[i] = affine[3][i] + k0 * affine[0][i];
                            c1[i] = affine[3][i] + k1 * affine[0][i];
                        }
                        break;
                    case 2:
                        i00 = k0 % dims[0];
                        i01 = k0 / dims[0];
                        i10 = k1 % dims[0];
                        i11 = k1 / dims[0];
                        for (int i = 0; i < 3; i++) {
                            c0[i] = affine[3][i] + i01 * affine[1][i] + i00 * affine[0][i];
                            c1[i] = affine[3][i] + i11 * affine[1][i] + i10 * affine[0][i];
                        }
                        break;
                    case 3:
                        i00 = k0 % dims[0];
                        i01 = k0 / dims[0];
                        i02 = i01 / dims[1];
                        i01 %= dims[1];
                        i10 = k1 % dims[0];
                        i11 = k1 / dims[0];
                        i12 = i11 / dims[1];
                        i11 %= dims[1];
                        for (int i = 0; i < 3; i++) {
                            c0[i] = affine[3][i] + i02 * affine[2][i] + i01 * affine[1][i] + i00 * affine[0][i];
                            c1[i] = affine[3][i] + i12 * affine[2][i] + i11 * affine[1][i] + i10 * affine[0][i];
                        }
                        break;
                }
                for (int j = 0; j < 3; j++, k++)
                    outCoords.setFloat(k, t0 * c0[j] + t1 * c1[j]);
                //            System.out.printf("x%2d = %5.3f * p%d [%5.3f %5.3f %5.3f] + %5.3f * p%d [%5.3f %5.3f %5.3f] = [%5.3f %5.3f %5.3f] %n", 
                //                      k/3,  r,   k0, c0[0], c0[1], c0[2], 1-r, k1, c1[0], c1[1], c1[2], outCoords[k-3], outCoords[k-2], outCoords[k-1]);
            }
        }
        outField.setCurrentCoords(outCoords);
        interpolateData();
        int[] indices = new int[nOutNodes];
        for (int i = 0; i < indices.length; i++)
            indices[i] = i;
        outField.addComponent(DataArray.create(indices, 1, NODE_INDICES));

        CellSet outCS = new CellSet(inField.getName() + "split");

        for (int iArray = 0; iArray < Cell.getNProperCellTypes(); iArray++) {
            int nVertsInCell = CellType.getType(iArray).getNVertices();
            int nCellsInArray = totalNewCells[iArray];
            if (nCellsInArray < 1)
                continue;
            ArrayList<int[]> cellsInArray = newCells[iArray];
            int[] cellNodes = new int[nVertsInCell * nCellsInArray];
            byte[] orientations = new byte[nCellsInArray];
            k = 0;
            for (int i = 0; i < cellsInArray.size(); i++) {
                int n = CHUNK;
                if (i == cellsInArray.size() - 1)
                    n = nCellsInArray % CHUNK;
                int[] nodesChunk = cellsInArray.get(i);
                int[] cellVerts = new int[nVertsInCell];
                for (int j = 0; j < n; j++, k++) {
                    for (int l = 0; l < cellVerts.length; l++) {
                        cellVerts[l] = globalNewNodeIndices[nodesChunk[j * nVertsInCell + l]];
                        //                  System.out.printf("%2d ", cellVerts[l]);
                    }
                    //               System.out.println("");
                    int orientation = 0;
                    Cell cell = Cell.createCell(CellType.getType(iArray), 3, cellVerts, (byte)1);
                    if (iArray <= CellType.QUAD.getValue())
                        orientation = cell.geomOrientation(outCoords, normal);
                    else
                        orientation = cell.geomOrientation(outCoords);
                    System.arraycopy(cell.getVertices(), 0, cellNodes, k * nVertsInCell, nVertsInCell);
                    orientations[k] = orientation > 0 ? 1 : (byte)0;
                }
            }
            outCS.addCells(new CellArray(CellType.getType(iArray), cellNodes, orientations, null));
        }
        outCS.generateDisplayData(outCoords);
        outField.addCellSet(outCS);
        return outField;
    }

    public FieldPosition[] getNewNodesArray()
    {
        return newNodesArray;
    }

    private void interpolateData()
    {
        for (int iData = 0; iData < inField.getNComponents(); iData++) {
            DataArray inDA = inField.getComponent(iData);
            if (!inDA.isNumeric())
                continue;
            int vlen = inDA.getVectorLength();
            DataArray outDA = DataArray.create(inDA.getType(),nOutNodes, vlen).
                              name(inDA.getName()).unit(inDA.getUnit()).
                              preferredRanges(inDA.getPreferredMinValue(),     inDA.getPreferredMaxValue(), 
                                              inDA.getPreferredPhysMinValue(), inDA.getPreferredPhysMaxValue()).
                              userData(inDA.getUserData());
            for (int tStep = 0; tStep < inDA.getNFrames(); tStep++) {
                float t = inDA.getTime(tStep);
                int k = 0;
                switch (inDA.getType()) {
                case FIELD_DATA_BYTE:
                    byte[] inBD = (byte[])inDA.getTimeData().getValue(t).getByteData();
                    byte[] outBD = new byte[vlen * nOutNodes];
                    for (int i = 0; i < usedNodes.length; i++)
                        if (usedNodes[i]) {
                            System.arraycopy(inBD, vlen * i, outBD, k, vlen);
                            k += vlen;
                        }
                    for (int i = 0; i < nNewNodes; i++) {
                        int k0 = newNodesArray[i].p[0];
                        int k1 = newNodesArray[i].p[1];
                        float t0 = newNodesArray[i].t[0];
                        float t1 = newNodesArray[i].t[1];
                        for (int j = 0; j < vlen; j++, k++)
                            outBD[k] = (byte)(0xff * (int)(t0 * (0xff * inBD[vlen * k0 + j]) + 
                                                           t1 * (0xff * inBD[vlen * k1 + j])));
                    }
                    outDA.getTimeData().setValue(new UnsignedByteLargeArray(outBD), t);
                    break;
                case FIELD_DATA_SHORT:
                    short[] inSD = (short[])inDA.getTimeData().getValue(t).getShortData();
                    short[] outSD = new short[vlen * nOutNodes];
                    for (int i = 0; i < usedNodes.length; i++)
                        if (usedNodes[i]) {
                            System.arraycopy(inSD, vlen * i, outSD, k, vlen);
                            k += vlen;
                        }
                    for (int i = 0; i < nNewNodes; i++) {
                        int k0 = newNodesArray[i].p[0];
                        int k1 = newNodesArray[i].p[1];
                        float t0 = newNodesArray[i].t[0];
                        float t1 = newNodesArray[i].t[1];
                        for (int j = 0; j < vlen; j++, k++)
                            outSD[k] = (short)(t0 * inSD[vlen * k0 + j] + t1 * inSD[vlen * k1 + j]);
                    }
                    outDA.getTimeData().setValue(new ShortLargeArray(outSD), t);
                    break;
                case FIELD_DATA_INT:
                    int[] inID = (int[])inDA.getTimeData().getValue(t).getIntData();
                    int[] outID = new int[vlen * nOutNodes];
                    for (int i = 0; i < usedNodes.length; i++)
                        if (usedNodes[i]) {
                            System.arraycopy(inID, vlen * i, outID, k, vlen);
                            k += vlen;
                        }
                    for (int i = 0; i < nNewNodes; i++) {
                        int k0 = newNodesArray[i].p[0];
                        int k1 = newNodesArray[i].p[1];
                        float t0 = newNodesArray[i].t[0];
                        float t1 = newNodesArray[i].t[1];
                        for (int j = 0; j < vlen; j++, k++)
                            outID[k] = (int)(t0 * inID[vlen * k0 + j] + t1 * inID[vlen * k1 + j]);
                    }
                    outDA.getTimeData().setValue(new IntLargeArray(outID), t);
                    break;
                case FIELD_DATA_FLOAT:
                    float[] inFD = (float[])inDA.getTimeData().getValue(t).getFloatData();
                    float[] outFD = new float[vlen * nOutNodes];
                    for (int i = 0; i < nInNodes; i++)
                        if (usedNodes[i]) {
                            System.arraycopy(inFD, vlen * i, outFD, k, vlen);
                            k += vlen;
                        }
                    for (int i = 0; i < nNewNodes; i++) {
                        int k0 = newNodesArray[i].p[0];
                        int k1 = newNodesArray[i].p[1];
                        float t0 = newNodesArray[i].t[0];
                        float t1 = newNodesArray[i].t[1];
                        for (int j = 0; j < vlen; j++, k++)
                            outFD[k] = t0 * inFD[vlen * k0 + j] + t1 * inFD[vlen * k1 + j];
                    }
                    outDA.getTimeData().setValue(new FloatLargeArray(outFD), t);
                    break;
                case FIELD_DATA_DOUBLE:
                    double[] inDD = (double[])inDA.getTimeData().getValue(t).getDoubleData();
                    double[] outDD = new double[vlen * nOutNodes];
                    for (int i = 0; i < usedNodes.length; i++)
                        if (usedNodes[i]) {
                            System.arraycopy(inDD, vlen * i, outDD, k, vlen);
                            k += vlen;
                        }
                    for (int i = 0; i < nNewNodes; i++) {
                        int k0 = newNodesArray[i].p[0];
                        int k1 = newNodesArray[i].p[1];
                        float t0 = newNodesArray[i].t[0];
                        float t1 = newNodesArray[i].t[1];
                        for (int j = 0; j < vlen; j++, k++)
                            outDD[k] = t0 * inDD[vlen * k0 + j] + t1 * inDD[vlen * k1 + j];
                    }
                    outDA.getTimeData().setValue(new DoubleLargeArray(outDD), t);
                }
            }
            outField.addComponent(outDA);
        }
        ObjectLargeArray nodePositions = new ObjectLargeArray(nOutNodes);
        int l = 0;
        for (int i = 0; i < usedNodes.length; i++) 
            if (usedNodes[i]) {
                nodePositions.set(l, new FieldPosition((int)i, i, 
                                                       new int[] {(int)i, 0}, 
                                                     new float[] {1, 0}));
                l += 1;
            }
        for (int i = 0; i < nNewNodes; i++, l++) 
            nodePositions.set(l, newNodesArray[i]);
        outField.addComponent(DataArray.create(nodePositions, 1, NODE_POSITIONS));
    }

}
