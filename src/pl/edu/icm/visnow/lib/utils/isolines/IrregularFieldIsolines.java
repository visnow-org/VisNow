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
package pl.edu.icm.visnow.lib.utils.isolines;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Vector;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.visnow.lib.basic.mappers.Isolines.IsolinesParams;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.LinearInterpolation;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.NewNode;
import pl.edu.icm.visnow.lib.utils.sort.IndirectComparator;
import pl.edu.icm.visnow.lib.utils.sort.IndirectSort;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class IrregularFieldIsolines
{
/**
 * 
 * @param cellSet
 * @param inDA
 * @param thresholds
 * @return 
 */
    private static Vector<NewNode>[] process(CellSet cellSet, DataArray inDA, float[] thresholds, boolean useBoundaryCells)
    {
        if (cellSet == null || thresholds == null || thresholds.length < 1)
            return null;
        Vector<NewNode>[] newNodes = new Vector[thresholds.length];
        for (int i = 0; i < newNodes.length; i++) 
            newNodes[i] = new Vector<>();
        float[] fData = inDA.getVectorLength() == 1 ?
                        inDA.getRawFloatArray().getData() :
                        inDA.getVectorNorms().getData();
        CellArray triangleCellArray = useBoundaryCells ? 
                                      cellSet.getBoundaryCellArray(CellType.TRIANGLE) : 
                cellSet.getCellArray(CellType.TRIANGLE);
        if (triangleCellArray != null && triangleCellArray.getNodes() != null) {
            int[] triangles = triangleCellArray.getNodes();
            for (int i = 0; i < triangles.length; i += 3)
                processTriangle(fData, thresholds, triangles[i], triangles[i + 1], triangles[i + 2], newNodes);
        }
        CellArray quadCellArray = useBoundaryCells ? 
                                  cellSet.getBoundaryCellArray(CellType.QUAD) :
                                  cellSet.getCellArray(CellType.QUAD);
        if (quadCellArray != null && quadCellArray.getNodes() != null) {
            int[] quads = quadCellArray.getNodes();
            for (int i = 0; i < quads.length; i += 4) {
                processTriangle(fData, thresholds, quads[i], quads[i + 1], quads[i + 2], newNodes);
                processTriangle(fData, thresholds, quads[i], quads[i + 2], quads[i + 3], newNodes);
            }
        }
        return newNodes;
    }
/**
 * 
 * @param cellSet
 * @param inDA
 * @param thresholds
 * @return 
 */
    private static LinkedHashMap<Long, NewNode>[] process1(CellSet cellSet, DataArray inDA, float[] thresholds, boolean useBoundaryCells)
    {
        if (cellSet == null || thresholds == null || thresholds.length < 1)
            return null;
        LinkedHashMap<Long, NewNode>[] newNodes = new LinkedHashMap[thresholds.length];
        for (int i = 0; i < newNodes.length; i++) 
            newNodes[i] = new LinkedHashMap<>();
        float[] fData = inDA.getVectorLength() == 1 ?
                        inDA.getRawFloatArray().getData() :
                        inDA.getVectorNorms().getData();
        CellArray triangleCellArray = useBoundaryCells ? 
                                      cellSet.getBoundaryCellArray(CellType.TRIANGLE) : 
                cellSet.getCellArray(CellType.TRIANGLE);
        if (triangleCellArray != null && triangleCellArray.getNodes() != null) {
            int[] triangles = triangleCellArray.getNodes();
            for (int i = 0; i < triangles.length; i += 3)
                processTriangle1(fData, thresholds, triangles[i], triangles[i + 1], triangles[i + 2], newNodes, null);
        }
        CellArray quadCellArray = useBoundaryCells ? 
                                  cellSet.getBoundaryCellArray(CellType.QUAD) :
                                  cellSet.getCellArray(CellType.QUAD);
        if (quadCellArray != null && quadCellArray.getNodes() != null) {
            int[] quads = quadCellArray.getNodes();
            for (int i = 0; i < quads.length; i += 4) {
                processTriangle1(fData, thresholds, quads[i], quads[i + 1], quads[i + 2], newNodes, null);
                processTriangle1(fData, thresholds, quads[i], quads[i + 2], quads[i + 3], newNodes, null);
            }
        }
        return newNodes;
    }
    
    private static void processTriangle(float[] fData, float[] thresholds, 
                                        int p0, int p1, int p2, Vector<NewNode>[] newNodes)
    {
        float v0 = fData[p0];
        float v1 = fData[p1];
        float v2 = fData[p2];
        if (v0 > v1) {
            int p = p0;
            p0 = p1;
            p1 = p;
            v0 = fData[p0];
            v1 = fData[p1];
        }
        if (v0 > v2) {
            int p = p0;
            p0 = p2;
            p2 = p1;
            p1 = p;
        } else if (v1 > v2) {
            int p = p1;
            p1 = p2;
            p2 = p;
        }
        v0 = fData[p0];
        v1 = fData[p1];
        v2 = fData[p2];

        for (int j = 0; j < thresholds.length; j++) {
            float t = thresholds[j];
            if (t <= v0 || t >= v2)
                continue;
            if (t <= v1 && t > v0) {
                newNodes[j].add(new NewNode(p0, p1, (t - v0) / (v1 - v0)));
                newNodes[j].add(new NewNode(p0, p2, (t - v0) / (v2 - v0)));
            } else if (t > v1 && t < v2) {
                newNodes[j].add(new NewNode(p2, p1, (t - v2) / (v1 - v2)));
                newNodes[j].add(new NewNode(p2, p0, (t - v2) / (v0 - v2)));
            }
        }
    }
    
    private static void addNode(int p0, int p1, float t, LinkedHashSet<NewNode> nodeSet)
    {
        NewNode node = new NewNode(p0, p1, t);
        if (nodeSet.contains(node)) {
            
        }
    }
    
    private static void processTriangle1(float[] fData, float[] thresholds, 
                                        int p0, int p1, int p2, LinkedHashMap<Long, NewNode>[] newNodes, Vector<int[]> newEdges)
    {
        float v0 = fData[p0];
        float v1 = fData[p1];
        float v2 = fData[p2];
        if (v0 > v1) {
            int p = p0;
            p0 = p1;
            p1 = p;
            v0 = fData[p0];
            v1 = fData[p1];
        }
        if (v0 > v2) {
            int p = p0;
            p0 = p2;
            p2 = p1;
            p1 = p;
        } else if (v1 > v2) {
            int p = p1;
            p1 = p2;
            p2 = p;
        }
        v0 = fData[p0];
        v1 = fData[p1];
        v2 = fData[p2];

        for (int j = 0; j < thresholds.length; j++) {
            float t = thresholds[j];
            if (t <= v0 || t >= v2)
                continue;
//            if (t <= v1 && t > v0) {
//                if (newNodes[j].containsKey(NewNode.interleave(p0, p1)))
//                newNodes[j].add(new NewNode(p0, p1, (t - v0) / (v1 - v0)));
//                newNodes[j].add(new NewNode(p0, p2, (t - v0) / (v2 - v0)));
//            } else if (t > v1 && t < v2) {
//                newNodes[j].add(new NewNode(p2, p1, (t - v2) / (v1 - v2)));
//                newNodes[j].add(new NewNode(p2, p0, (t - v2) / (v0 - v2)));
//            }
        }
    }
    
    
    /**
     * 
     * @param inField input field with 2D cells
     * @param params  isoline parameters (isoline component, thresholds)
     * @return irregular field of isolines with all components interpolated
     */
    public static IrregularField create(IrregularField inField, IsolinesParams params)
    {
        float[] thresholds = params.getThresholds();
        boolean[] activeCellSets = params.getActiveCellSets();
        DataArray component = inField.getComponent(params.getComponent());
        if (inField == null || component == null || 
            activeCellSets == null || activeCellSets.length < 1 ||
            thresholds == null || thresholds.length < 1)
            return null;
        int nIsolines = thresholds.length;
        boolean timeDependentIsoComponent = component.isTimeDependant();
        Vector<NewNode>[] outNodes = new Vector[thresholds.length];
        for (int i = 0; i < thresholds.length; i++) 
            outNodes[i] = new Vector<>();
        for (int i = 0; i < inField.getNCellSets(); i++) 
            if (activeCellSets[i]) {
                Vector<NewNode>[] cellSetIsolines = process(inField.getCellSet(i), 
                                                            component, thresholds, 
                                                            params.drawOnBoundary());
                for (int j = 0; j < cellSetIsolines.length; j++) 
                    if (!cellSetIsolines[j].isEmpty()) 
                        outNodes[j].addAll(cellSetIsolines[j]);
             }
        int[][] globalNodes = new int[nIsolines][];
        Vector<NewNode>[] globalNewNodes = new Vector[nIsolines];
        int nOutNodes = 0;
        int outSegmentsLength = 0;
        for (int iIsoline = 0; iIsoline < nIsolines; iIsoline++) {
            Vector<NewNode> isolineNodes = outNodes[iIsoline];
            Vector<NewNode> cleanedNodes = new Vector<>();
            if (isolineNodes == null || isolineNodes.isEmpty())
                continue;
            int nIsolineNodes = isolineNodes.size();
            outSegmentsLength +=  nIsolineNodes;
            IndirectComparator cmp = new IndirectComparator()
            {
                @Override
                public int compare(int i, int j)
                {
                    NewNode n0 = isolineNodes.get(i);
                    NewNode n1 = isolineNodes.get(j);
                    if (n0.p0 < n1.p0) return -1;
                    if (n0.p0 > n1.p0) return 1;
                    return (n0.p1 < n1.p1 ? -1 : n0.p1 == n1.p1 ? 0 :  1);
                }
            };
            int[] iso = IndirectSort.indirectSort(nIsolineNodes, cmp);
            int[] nodes = new int[nIsolineNodes];
            for (int i = 0; i < nodes.length; i++) 
                nodes[iso[i]] = i;
            int iLast = 0;
            int nNoDuplicates = 1;
            cleanedNodes.add(isolineNodes.get(iso[0]));
            nodes[iso[0]] = 0;
            
            for (int i = 1; i < nIsolineNodes; i++) {
                if (cmp.compare(iso[i], iso[iLast]) == 0)
                    nodes[iso[i]] = nodes[iso[iLast]];
                else {
                    cleanedNodes.add(isolineNodes.get(iso[i]));
                    nodes[iso[i]] = nNoDuplicates;
                    nNoDuplicates += 1;
                    iLast = i;
                }
            }
            nOutNodes += nNoDuplicates;
            globalNewNodes[iIsoline] = cleanedNodes;
            globalNodes[iIsoline] = nodes;
        }
        
        int[] nodes = new int[outSegmentsLength];
        NewNode[] newNodes = new NewNode[nOutNodes];
        int k = 0, l = 0;
        for (int iIsoline = 0; iIsoline < nIsolines; iIsoline++) {
            if (globalNodes[iIsoline] != null) {
                for (int i = 0; i < globalNodes[iIsoline].length; i++, k++)
                    nodes[k] = globalNodes[iIsoline][i] + l;
                for (int i = 0; i < globalNewNodes[iIsoline].size(); i++, l++) 
                    newNodes[l] = globalNewNodes[iIsoline].get(i);
            }
        }
        
        if (nOutNodes == 0)
            return null;
        IrregularField outField = new IrregularField(nOutNodes);
        int nInterpolable = inField.getNComponents() + 1;
        if (inField.hasMask())
            nInterpolable += 1;
        Vector<TimeData> interpolableData = new Vector<>();
        Vector<DataArray> components = new Vector<>();
        int[] vLens = new int[nInterpolable];
        interpolableData.add(component.getTimeData());
        components.add(component);
        vLens[0] = component.getVectorLength();
        int m = 1;
        for (int i = 0; i < inField.getNComponents(); i++) {
            DataArray cmp = inField.getComponent(i);
            if (cmp != component) {
                interpolableData.add(cmp.getTimeData());
                components.add(cmp);
                vLens[m] = cmp.getVectorLength();
                m += 1;
            }
        }
        interpolableData.add(inField.getCoords());
        vLens[m] = 3;
        m += 1;
        if (inField.hasMask()) {
            interpolableData.add(inField.getMask());
            vLens[m] = 1;
        }
            
        Vector<TimeData> interpolatedData = 
                LinearInterpolation.interpolateToNewNodesSet(nOutNodes, interpolableData, vLens, 
                                                             newNodes, timeDependentIsoComponent);
        
        for (m = 0; m < inField.getNComponents(); m++) {
            DataArray cmp = components.get(m);
            outField.addComponent(
                    DataArray.create(interpolatedData.get(m), vLens[m], 
                                     cmp.getName(), cmp.getUnit(), cmp.getUserData()).
                                           preferredRanges(cmp.getPreferredMinValue(), 
                                                           cmp.getPreferredMaxValue(), 
                                                           cmp.getPreferredPhysMinValue(), 
                                                           cmp.getPreferredPhysMaxValue()));
        }
        outField.setCoords(interpolatedData.get(m));
        m += 1;
        if (inField.hasMask())
            outField.setMask(interpolatedData.get(m));
        CellArray segCellArray = new CellArray(CellType.SEGMENT, nodes, null, null);
        CellSet outLines = new CellSet();
        outLines.addCells(segCellArray);
        outField.addCellSet(outLines);
        return outField;
    }

    
    /**
     * 
     * @param inField input field with 2D cells
     * @param params  isoline parameters (isoline component, thresholds)
     * @return irregular field of isolines with all components interpolated
     */
    public static IrregularField create1(IrregularField inField, IsolinesParams params)
    {
        float[] thresholds = params.getThresholds();
        boolean[] activeCellSets = params.getActiveCellSets();
        DataArray component = inField.getComponent(params.getComponent());
        if (inField == null || component == null || 
            activeCellSets == null || activeCellSets.length < 1 ||
            thresholds == null || thresholds.length < 1)
            return null;
        int nIsolines = thresholds.length;
        boolean timeDependentIsoComponent = component.isTimeDependant();
        Vector<NewNode>[] outNodes = new Vector[thresholds.length];
        for (int i = 0; i < thresholds.length; i++) 
            outNodes[i] = new Vector<>();
        for (int i = 0; i < inField.getNCellSets(); i++) 
            if (activeCellSets[i]) {
                Vector<NewNode>[] cellSetIsolines = process(inField.getCellSet(i), 
                                                            component, thresholds, 
                                                            params.drawOnBoundary());
                for (int j = 0; j < cellSetIsolines.length; j++) 
                    if (!cellSetIsolines[j].isEmpty()) 
                        outNodes[j].addAll(cellSetIsolines[j]);
             }
        int[][] globalNodes = new int[nIsolines][];
        Vector<NewNode>[] globalNewNodes = new Vector[nIsolines];
        int nOutNodes = 0;
        int outSegmentsLength = 0;
        for (int iIsoline = 0; iIsoline < nIsolines; iIsoline++) {
            Vector<NewNode> isolineNodes = outNodes[iIsoline];
            Vector<NewNode> cleanedNodes = new Vector<>();
            if (isolineNodes == null || isolineNodes.isEmpty())
                continue;
            int nIsolineNodes = isolineNodes.size();
            outSegmentsLength +=  nIsolineNodes;
            IndirectComparator cmp = new IndirectComparator()
            {
                @Override
                public int compare(int i, int j)
                {
                    NewNode n0 = isolineNodes.get(i);
                    NewNode n1 = isolineNodes.get(j);
                    if (n0.p0 < n1.p0) return -1;
                    if (n0.p0 > n1.p0) return 1;
                    return (n0.p1 < n1.p1 ? -1 : n0.p1 == n1.p1 ? 0 :  1);
                }
            };
            int[] iso = IndirectSort.indirectSort(nIsolineNodes, cmp);
            int[] nodes = new int[nIsolineNodes];
            for (int i = 0; i < nodes.length; i++) 
                nodes[iso[i]] = i;
            int iLast = 0;
            int nNoDuplicates = 1;
            cleanedNodes.add(isolineNodes.get(iso[0]));
            nodes[iso[0]] = 0;
            
            for (int i = 1; i < nIsolineNodes; i++) {
                if (cmp.compare(iso[i], iso[iLast]) == 0)
                    nodes[iso[i]] = nodes[iso[iLast]];
                else {
                    cleanedNodes.add(isolineNodes.get(iso[i]));
                    nodes[iso[i]] = nNoDuplicates;
                    nNoDuplicates += 1;
                    iLast = i;
                }
            }
            nOutNodes += nNoDuplicates;
            globalNewNodes[iIsoline] = cleanedNodes;
            globalNodes[iIsoline] = nodes;
        }
        
        int[] nodes = new int[outSegmentsLength];
        NewNode[] newNodes = new NewNode[nOutNodes];
        int k = 0, l = 0;
        for (int iIsoline = 0; iIsoline < nIsolines; iIsoline++) {
            if (globalNodes[iIsoline] != null) {
                for (int i = 0; i < globalNodes[iIsoline].length; i++, k++)
                    nodes[k] = globalNodes[iIsoline][i] + l;
                for (int i = 0; i < globalNewNodes[iIsoline].size(); i++, l++) 
                    newNodes[l] = globalNewNodes[iIsoline].get(i);
            }
        }
        
        if (nOutNodes == 0)
            return null;
        IrregularField outField = new IrregularField(nOutNodes);
        int nInterpolable = inField.getNComponents() + 1;
        if (inField.hasMask())
            nInterpolable += 1;
        Vector<TimeData> interpolableData = new Vector<>();
        Vector<DataArray> components = new Vector<>();
        int[] vLens = new int[nInterpolable];
        interpolableData.add(component.getTimeData());
        components.add(component);
        vLens[0] = component.getVectorLength();
        int m = 1;
        for (int i = 0; i < inField.getNComponents(); i++) {
            DataArray cmp = inField.getComponent(i);
            if (cmp != component) {
                interpolableData.add(cmp.getTimeData());
                components.add(cmp);
                vLens[m] = cmp.getVectorLength();
                m += 1;
            }
        }
        interpolableData.add(inField.getCoords());
        vLens[m] = 3;
        m += 1;
        if (inField.hasMask()) {
            interpolableData.add(inField.getMask());
            vLens[m] = 1;
        }
            
        Vector<TimeData> interpolatedData = 
                LinearInterpolation.interpolateToNewNodesSet(nOutNodes, interpolableData, vLens, 
                                                             newNodes, timeDependentIsoComponent);
        
        for (m = 0; m < inField.getNComponents(); m++) {
            DataArray cmp = components.get(m);
            outField.addComponent(
                    DataArray.create(interpolatedData.get(m), vLens[m], 
                                     cmp.getName(), cmp.getUnit(), cmp.getUserData()).
                                           preferredRanges(cmp.getPreferredMinValue(), 
                                                           cmp.getPreferredMaxValue(), 
                                                           cmp.getPreferredPhysMinValue(), 
                                                           cmp.getPreferredPhysMaxValue()));
        }
        outField.setCoords(interpolatedData.get(m));
        m += 1;
        if (inField.hasMask())
            outField.setMask(interpolatedData.get(m));
        CellArray segCellArray = new CellArray(CellType.SEGMENT, nodes, null, null);
        CellSet outLines = new CellSet();
        outLines.addCells(segCellArray);
        outField.addCellSet(outLines);
        return outField;
    }
}
