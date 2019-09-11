/*
 * Copyright (c) 2019, know
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * * Redistributions of source code must retain the above copyright notice, this
 *   list of conditions and the following disclaimer.
 * * Redistributions in binary form must reproduce the above copyright notice,
 *   this list of conditions and the following disclaimer in the documentation
 *   and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 */
package pl.edu.icm.visnow.geometries.utils;

import static java.lang.Math.sqrt;
import java.util.HashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.cells.Quad;
import pl.edu.icm.jscic.cells.Triangle;

/**
 *
 * @author know
 */
public class IrregularFieldGeometryUtilities
{
    private static final double CNV = 180 / Math.PI;
    
    public static class LapTimer
    {

        private long last = System.currentTimeMillis();
        private String prefix = "";

        public LapTimer(String prefix)
        {
            this.prefix = prefix;
        }

        public LapTimer()
        {
        }

        public void reset()
        {
            last = System.currentTimeMillis();
        }

        public void lap(String s)
        {
            float t = (System.currentTimeMillis() - last) / 1000f;
            if (t > .01)
                System.out.println(prefix + " " + s + " " + t);
            reset();
        }
    }
    
    /**
     * Generates boundary cells, cell normals and computes dihedral angles on surface.
     *
     * @param coords coordinates of the polyhedron.
     */
    static class Segment
    {
        private final int p0;
        private final int p1;
        private float[] normal;
        private float angle = -999.f;

        public Segment(int p0, int p1, float[] normal) {
            if (p0 < p1) {
                this.p0 = p0;
                this.p1 = p1;
            }
            else {
                this.p0 = p1;
                this.p1 = p0;
            }
            this.normal = normal;
        }
        
        @Override
        public int hashCode()
        {
            return ((5 * 41) + p0) * 41 + p1;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (this == obj)
                return true;
            if (obj == null)
                return false;
            if (getClass() != obj.getClass())
                return false;
            final Segment other = (Segment) obj;
            return p0 == other.p0 && p1 == other.p1;
        }

        public float getAngle() {
            return angle;
        }

        public void setAngle(float angle) {
            this.angle = angle;
            normal = null;
        }

        public float[] getNormal() {
            return normal;
        }
        
    }
    
    static class TriangularFace
    {
        private final int p0;
        private final int p1;
        private final int p2;
        private final byte orientation;
        
        public TriangularFace(Triangle q)
        {
            p0 = q.getVertices()[0];
            p1 = q.getVertices()[1];
            p2 = q.getVertices()[2];
            orientation = q.getOrientation();
        }

        @Override
        public int hashCode()
        {
            return (((5 * 41) + p0) * 41 + p1) * 41 + p2;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (this == obj)
                return true;
            if (obj == null)
                return false;
            if (getClass() != obj.getClass())
                return false;
            final TriangularFace other = (TriangularFace) obj;
            return p0 == other.p0 && p1 == other.p1 && p2 == other.p2;
        }
    }
    
    static class QuadFace
    {
        private final int p0;
        private final int p1;
        private final int p2;
        private final int p3;
        private final byte orientation;
        
        public QuadFace(Quad q)
        {
            p0 = q.getVertices()[0];
            p1 = q.getVertices()[1];
            p2 = q.getVertices()[2];
            p3 = q.getVertices()[3];
            orientation = q.getOrientation();
        }

        @Override
        public int hashCode()
        {
            int hash = 5;
            hash = 41 * hash + p0;
            hash = 41 * hash + p1;
            hash = 41 * hash + p2;
            hash = 41 * hash + p3;
            return hash;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (this == obj)
                return true;
            if (obj == null)
                return false;
            if (getClass() != obj.getClass())
                return false;
            final QuadFace other = (QuadFace) obj;
            return p0 == other.p0 && p1 == other.p1 && 
                   p2 == other.p2 && p3 == other.p3;
        }
    }
    
    private static void mergeTo(HashMap<Segment, Segment> segments, Segment s)
    {
        if (segments.containsKey(s)) {
            Segment s0 = segments.get(s);
            if (s0.normal == null || s.normal == null)
                s0.setAngle(180);
            else {
                float sp = 0;
                for (int k = 0; k < 3; k++) 
                    sp += s.normal[k] * s0.normal[k];
                sp = Math.max(-1, Math.min(sp, 1));
                float angle = (float)(CNV * Math.acos(sp));
                s0.setAngle(angle);
            }
        }
        else
            segments.put(s, s);
    }
    
    private static class CreateEdgesDataPart implements Runnable
    {
        private final int nThreads;
        private final int iThread;
        private final int nCellNodes;
        private final int nNodes;
        private final int[] nodes;
        private final FloatLargeArray normals;
        private final HashMap<Segment, Segment> segments; 

        public CreateEdgesDataPart(int nThreads, int iThread, 
                                   int nCellNodes, int[] nodes, FloatLargeArray normals,
                                   HashMap<Segment, Segment> segments)
        {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.nCellNodes = nCellNodes;
            this.nodes = nodes;
            nNodes = nodes.length / nCellNodes; 
            this.normals = normals;
            this.segments = segments;
        }

        @Override
        public void run() 
        {
            int[] cellNodes = new int[nCellNodes];
            for (int i = (nNodes * iThread) / nThreads; 
                     i < (nNodes * (iThread + 1)) / nThreads; 
                     i++) {
                System.arraycopy(nodes, i * nCellNodes, cellNodes, 0, nCellNodes);
                float[] norm = new float[3];
                LargeArrayUtils.arraycopy(normals, 3 * i, norm, 0, 3);
                for (int j = 0; j < cellNodes.length; j++) {
                    mergeTo (segments, 
                             new Segment(cellNodes[j], cellNodes[(j + 1) % nCellNodes], norm));
                }
            }
        }
    }
    
    public static final CellArray generateSurfaceEdgesWithAngles(CellArray[] cellArrays, CellArray[] boundaryCellArrays, 
                                                                 FloatLargeArray triNormals, FloatLargeArray quadNormals)
    {
        int nCores = Runtime.getRuntime().availableProcessors();
        
        HashMap<Segment, Segment> segments = new HashMap<>();
        if (boundaryCellArrays[CellType.TRIANGLE.getValue()] != null) {
            CellArray triangles = boundaryCellArrays[CellType.TRIANGLE.getValue()];
            int nThreads = Math.min(nCores, (triangles.getNCells() * 3) / 100000 + 1);
            if (nThreads == 1)
                new CreateEdgesDataPart(1, 0, 3, triangles.getNodes(), triNormals, segments).run();
            else {
                Future[] futures = new Future[nThreads];
                HashMap<Segment, Segment>[] segmentParts = new HashMap[nThreads];
                for (int iThread = 0; iThread < nThreads; iThread++) {
                    segmentParts[iThread] = new HashMap<>();
                    futures[iThread] = ConcurrencyUtils.submit(
                                       new CreateEdgesDataPart(nThreads, iThread, 3, triangles.getNodes(), 
                                               triNormals, segmentParts[iThread]));
                }
                try {
                    ConcurrencyUtils.waitForCompletion(futures);
                } catch (InterruptedException | ExecutionException ex) {
                    throw new IllegalStateException();
                }
                for (HashMap<Segment, Segment> segmentPart : segmentParts)
                    for (Segment s : segmentPart.values())
                        mergeTo(segments, s);
            }
        }
        if (boundaryCellArrays[CellType.QUAD.getValue()] != null) {
            CellArray quads = boundaryCellArrays[CellType.QUAD.getValue()];
            int nThreads = Math.min(nCores, (quads.getNCells() * 4) / 100000 + 1);
            if (nThreads == 1)
                new CreateEdgesDataPart(1, 0, 4, quads.getNodes(), quadNormals, segments).run();
            else {
                Future[] futures = new Future[nThreads];
                HashMap<Segment, Segment>[] segmentParts = new HashMap[nThreads];
                for (int iThread = 0; iThread < nThreads; iThread++) {
                    segmentParts[iThread] = new HashMap<>();
                    futures[iThread] = ConcurrencyUtils.submit(
                                       new CreateEdgesDataPart(nThreads, iThread, 4, quads.getNodes(), 
                                               quadNormals, segmentParts[iThread]));
                }
                try {
                    ConcurrencyUtils.waitForCompletion(futures);
                } catch (InterruptedException | ExecutionException ex) {
                    ex.printStackTrace();
                    throw new IllegalStateException();
                }
                for (HashMap<Segment, Segment> segmentPart : segmentParts)
                    for (Segment s : segmentPart.values())
                        mergeTo(segments, s);
            }
        }
        int nEdges = segments.size();
        int[] nodes = new int[2 * nEdges];
        float[] dihedrals = new float[nEdges];
        int iEdge = 0;
        for (Segment s : segments.values()) {
            nodes[2 * iEdge] = s.p0;
            nodes[2 * iEdge + 1] = s.p1;
            dihedrals[iEdge] = s.angle >= 0 ? s.angle : 180;
            iEdge += 1;
        }
        CellArray out = new CellArray(CellType.SEGMENT, nodes, null, null);
        out.setCellDihedrals(dihedrals);
        return out;
    }
    
    private static class ComputeCellNormalsPart implements Runnable
    {
        private final int nThreads;
        private final int iThread;
        private final FloatLargeArray coords;
        private final long nCells;
        private final int nCellNodes;
        private final int orientingNode0;
        private final int orientingNode1;
        private final int orientingNode2;
        private final int[] nodes;
        private final byte[] orientation;
        private final FloatLargeArray cellNormals;
        private final float[] v0 = new float[3];
        private final float[] v1 = new float[3];
        private final float[] v  = new float[3];

        public ComputeCellNormalsPart(int nThreads,   int iThread, CellArray cellArray,
                                      FloatLargeArray coords, FloatLargeArray cellNormals) {
            this.nThreads = nThreads;
            this.iThread  = iThread;
            this.nCellNodes     = cellArray.getNCellNodes();
            this.nCells         = cellArray.getNCells();
            this.orientingNode0 = cellArray.getType().getOrientingVerts()[0];
            this.orientingNode1 = cellArray.getType().getOrientingVerts()[1];
            this.orientingNode2 = cellArray.getType().getOrientingVerts()[2];
            this.nodes          = cellArray.getNodes();
            this.orientation    = cellArray.getOrientations();
            this.coords      = coords;
            this.cellNormals = cellNormals;
        }

        @Override
        public void run() 
        {
            for (int i = (int)((iThread * nCells) / nThreads); i < ((iThread + 1) * nCells) / nThreads; i++) {
                for (int j = 0; j < 3; j++) {
                    v0[j] = coords.getFloat(3 * (long) nodes[i * nCellNodes + orientingNode1] + j) - 
                            coords.getFloat(3 * (long) nodes[i * nCellNodes + orientingNode0] + j);
                    v1[j] = coords.getFloat(3 * (long) nodes[i * nCellNodes + orientingNode2] + j) - 
                            coords.getFloat(3 * (long) nodes[i * nCellNodes + orientingNode0] + j);
                }
                v[0] = v0[1] * v1[2] - v0[2] * v1[1];
                v[1] = v0[2] * v1[0] - v0[0] * v1[2];
                v[2] = v0[0] * v1[1] - v0[1] * v1[0];
                float r = (float) (v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                if (r == 0) 
                    continue;
                if (orientation[i] == 1) 
                    for (int j = 0; j < 3; j++)
                        v[j] /= r;
                else
                    for (int j = 0; j < 3; j++)
                        v[j] /= -r;
                LargeArrayUtils.arraycopy(v, 0, cellNormals, 3 * (long)i, 3);
            }
        }
    }
    /**
     * Creates normal vectors for 2D boundary cells.
     *
     * @param coords coordinates of the polyhedron.
     */
    private static void createBoundaryCellNormals(CellSet cellSet, FloatLargeArray coords)
    {
        if (cellSet.getBoundaryCellArrays() == null || coords == null) {
            throw new IllegalArgumentException("boundaryCellArrays == null || coords == null");
        }
        int nCores = Runtime.getRuntime().availableProcessors();
        for (int cellArrayIndex = Cell.getNProperCellTypesUpto1D(); cellArrayIndex < Cell.getNProperCellTypesUpto2D(); cellArrayIndex++) {
            CellArray ar = cellSet.getBoundaryCellArrays()[cellArrayIndex];
            if (ar == null || ar.getNCells() < 1) 
                continue;
            int nThreads = Math.min(nCores, (ar.getNCells() * 3) / 100000 + 1);
            FloatLargeArray cellNormals = new FloatLargeArray(3 * (long) ar.getNCells());
            if (nThreads == 1)
                new ComputeCellNormalsPart(1, 0, ar, coords,  cellNormals).run();
            else {
                Future[] futures = new Future[nThreads];
                for (int iThread = 0; iThread < nThreads; iThread++) {
                    futures[iThread] = ConcurrencyUtils.submit(
                                       new ComputeCellNormalsPart(nThreads, iThread, ar, coords,  cellNormals));
                }
                try {
                    ConcurrencyUtils.waitForCompletion(futures);
                } catch (InterruptedException | ExecutionException ex) {
                    ex.printStackTrace();
                    throw new IllegalStateException();
                }
            }
            ar.setCellNormals(cellNormals);
        }

    }
     /**
     * Computes dihedral edges (feature edges) for segments on the surface of the cell set
     *
     * @param cellSet cell set to process; 
     * on return, edges on the cell set will be created and feature edge values  will be computed
     * note: if an edge has two adjacent faces, feature edge (in degrees) is stored; 
     * otherwise, a value 180 deg is stored to ensure that such edge will be displayed 
     * regardless of the feature edge selector setting
     * @param coords coordinates of the cell set nodes.
     */
    public static void generateSurfaceEdgeDihedrals(CellSet cellSet, FloatLargeArray coords)
    {
        FloatLargeArray triNormals = null;
        FloatLargeArray quadNormals = null;
        if (cellSet.getBoundaryCellArray(CellType.TRIANGLE) != null)
            triNormals = cellSet.getBoundaryCellArray(CellType.TRIANGLE).getCellNormals();

        if (cellSet.getBoundaryCellArray(CellType.QUAD) != null) 
            quadNormals = cellSet.getBoundaryCellArray(CellType.QUAD).getCellNormals();

        cellSet.setBoundaryCellArray(generateSurfaceEdgesWithAngles(cellSet.getCellArrays(), 
                                                                    cellSet.getBoundaryCellArrays(), 
                                                                    triNormals, quadNormals));
    }

    /**
     * Generates boundary cells and cell normals on surface of a given cell set.
     *
     * @param cellSet cell set to process; 
     * on return, boundary cell arrays will be created and external surface cell normals will be computed
     * @param coords coordinates of the cell set nodes.
     */
    public static void generateDisplayData(CellSet cellSet, FloatLargeArray coords)
    {
        cellSet.generateExternFaces();
        createBoundaryCellNormals(cellSet, coords);
    }
    
    public static void generateDisplayData(IrregularField field)
    {
        for (CellSet cellSet : field.getCellSets()) 
            generateDisplayData(cellSet, field.getCurrentCoords());
    }
}
