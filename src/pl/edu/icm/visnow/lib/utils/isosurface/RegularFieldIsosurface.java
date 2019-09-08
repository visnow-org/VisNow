//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute iTriangle and/or modify
 iTriangle under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that iTriangle will be useful, but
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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.isosurface;

/*
 * RegularFieldIsosurfaceV1.java
 *
 * Created on August 14, 2004, 2:06 PM
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
import java.util.ArrayList;
import java.util.Arrays;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.utils.SliceUtils;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.LinearInterpolation;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.NewNode;
import static pl.edu.icm.visnow.lib.utils.isosurface.IsosurfaceEngine.CELLSET_NAME;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class RegularFieldIsosurface extends IsosurfaceEngine
{
    /**
     * indices of edge points
     * 
     * <pre>
     *  v6----11----v7
     *  |\          |\
     *  | 9           10
     *  6  \        7  \
     *  |   v4----8----v5
     *  |   |       |  |
     *  |   |          |
     *  v2- | 5 - -v3  4
     *   \  2       \  |
     *    1 |        3 |
     *     \|         \|
     *     v0-----0----v1
     * 
     *  </pre>
     */
    private static final int[][] MID_POINT_INDICES = 
    {{0, 0, 0}, {1, 0, 0}, {2, 0, 0}, {1, 1, 0}, 
     {2, 1, 0}, {0, 0, 1}, {2, 0, 1}, {2, 1, 1},
     {3, 0, 0}, {4, 0, 0}, {4, 1, 0}, {3, 0, 1}
    };
    private static final float[][] MID_POINT_COORDS =
    {{.5f, 0, 0}, {0, .5f, 0}, {0, 0, .5f}, {1, .5f, 0},
     {1, 0, .5f}, {.5f, 1, 0}, {0, 1, .5f}, {1, 1, .5f},
     {.5f, 0, 1}, {0, .5f, 1}, {1, .5f, 1}, {.5f, 1, 1}
    };
    protected static class IsosurfacePart implements Runnable
    {
        private final int iThread, nThreads;
        private final long[]     lDims = new long[3];
        private final int[]      low;
        private final int[]      down;
        private final int[]      dims;
        private final long[]     d;
        private final int        vecLen;
        private final LargeArray inData;
        private final float      threshold;
        private final SliceRemap sliceRemap;
        private final ArrayList<NewNode>  nodes      = new ArrayList<>();
        private final ArrayList<float[]>  normals    = new ArrayList<>();
        private int[][]  triangles;
        private int    nTriangles; 
        private final ArrayList<int[]>    gridEdges  = new ArrayList<>();
        private int overlap= 0;
        private int edgeOverlap= 0;
        
/**
 * 
 * @param iThread      current thread index
 * @param nThreads     number of threads
 * @param dataDims     original field dimensions
 * @param low          left down back corner of isosurfaced area
 * @param down         downsize for each axis
 * @param rdims        dimension of reduced data
 * @param vecLen       vector length of isosurfaced data
 * @param inData       isosurfaced data
 * @param threshold    isosurface threshold
 */
        public IsosurfacePart(int iThread, int nThreads, 
                              int[] dataDims, 
                              int[] low, int[] down, int[] rdims,
                              int vecLen, LargeArray inData, 
                              SliceRemap sliceRemap, float threshold) {
            this.iThread    = iThread;
            this.nThreads   = nThreads;
            for (int i = 0; i < 3; i++)
                lDims[i] = dataDims[i];
            this.low        = low;
            this.down       = down;
            this.dims       = rdims;
            this.d          = new long[] {down[0], down[1] * lDims[0], down[2] * lDims[1] * lDims[0]};
            this.vecLen     = vecLen;
            this.inData     = inData;
            this.sliceRemap = sliceRemap;
            this.threshold  = threshold;
        }

        public ArrayList<NewNode> getNodes() {
            return nodes;
        }

        public int[][] getTriangles() {
            return triangles;
        }

        public ArrayList<float[]> getNormals() {
            return normals;
        }

        public ArrayList<int[]> getGridEdges() {
            return gridEdges;
        }

        public int getOverlap() {
            return overlap;
        }

        public int getEdgeOverlap() {
            return edgeOverlap;
        }

        public int getnTriangles() {
            return nTriangles;
        }
        
        private float[] getSlice(int slice)
        {
            float[] originalDataSlice =  
                    (vecLen == 1) ? SliceUtils.get2DFloatSlice(inData, lDims, 2, low[2] + down[2] * slice, vecLen).getData() :
                                    SliceUtils.get2DNormSlice( inData, lDims, 2, low[2] + down[2] * slice, vecLen).getData();
            float[] dataSlice = new float[dims[0] * dims[1]];
            for (int yIndex = 0, k = 0; yIndex < dims[1]; yIndex++)
                for (int xIndex = 0, m = (int) ((yIndex * down[1] + low[1]) * lDims[0] + low[0]); 
                         xIndex < dims[0]; 
                         xIndex++, k++, m += down[0])
                    dataSlice[k] = originalDataSlice[m];
            sliceRemap.remap(dataSlice, threshold);
            return dataSlice;
        }
        
    /**
     * finding isosurface  nodes and node normals on lines parallel to x axis
     * @return last used index of isosurface point 
     * */
        private int xIntersectionPoints(int sliceZ, float[] slice, int[][][] edgeIndices, int newPointIndex)
        {
            int[][] newNodeInd = new int[dims[1]][dims[0]];
            long origK = low[2] + sliceZ * down[2];
            for (int yIndex = 0; yIndex < dims[1]; yIndex++) 
            {
                long origJ = low[1] + yIndex * down[1];
                for (int xIndex = 0, ptIndex = yIndex * dims[0]; 
                         xIndex < dims[0] - 1; 
                         xIndex++, ptIndex++) {
                    long origI = low[0] + xIndex * down[0];
                    // x, y are indices of first edge node
                    float u = slice[ptIndex];
                    float v = slice[ptIndex + 1];
                    if (u * v < 0) {   // isosurface cuts the edge
                        long l = (origK * lDims[1] + origJ) * lDims[0] + origI;
                        float t = u / (u - v);
                        nodes.add(new NewNode(l, l + d[0], t));
                        float[] nv = new float[3];
                        nv[0] = (v - u) / down[0];
                        
                        if (origJ >= down[1] && origJ < lDims[1] - down[1])
                            nv[1] = .5f * ((1 - t) * (inData.getFloat(l +        d[1]) - inData.getFloat(l -        d[1])) +
                                                t  * (inData.getFloat(l + d[0] + d[1]) - inData.getFloat(l + d[0] - d[1]))) / down[1];
                        else if (origJ >= down[1])
                            nv[1] =   ((1 - t) * (inData.getFloat(l       ) - inData.getFloat(l -        d[1])) +
                                            t  * (inData.getFloat(l + d[0]) - inData.getFloat(l + d[0] - d[1]))) / down[1];
                        else
                            nv[1] =   ((1 - t) * (inData.getFloat(l +        d[1]) - inData.getFloat(l)) +
                                            t  * (inData.getFloat(l + d[0] + d[1]) - inData.getFloat(l + d[0]))) / down[1];
                        
                        if (origK  >= down[2] && origK < lDims[2] - down[2])
                            nv[2] =  .5f * ((1 - t) * (inData.getFloat(l +        d[2]) - inData.getFloat(l -        d[2])) +
                                                 t  * (inData.getFloat(l + d[0] + d[2]) - inData.getFloat(l + d[0] - d[2]))) / down[2];
                        else if (origK >= down[2])
                            nv[2] =   ((1 - t) * (inData.getFloat(l       ) - inData.getFloat(l -        d[2])) +
                                            t  * (inData.getFloat(l + d[0]) - inData.getFloat(l + d[0] - d[2]))) / down[2];
                        else
                            nv[2] =   ((1 - t) * (inData.getFloat(l +        d[2]) - inData.getFloat(l)) +
                                            t  * (inData.getFloat(l + d[0] + d[2]) - inData.getFloat(l + d[0]))) / down[2];
                        normals.add(nv);
                        newNodeInd[yIndex][xIndex] = newPointIndex;
                        newPointIndex += 1;
                    }
                    else
                        newNodeInd[yIndex][xIndex] = -1;
                }
            }
            edgeIndices[3] = newNodeInd;
            return newPointIndex;
        }
        
        private int yIntersectionPoints(int sliceZ, float[] slice, int[][][] edgeIndices, int newPointIndex)
        {
            int[][] eInd = new int[dims[1]][dims[0]];
            long origK = low[2] + sliceZ * down[2];
            for (int yIndex = 0; yIndex < dims[1] - 1; yIndex++) {
                long origJ = low[1] + yIndex * down[1];
                for (int xIndex = 0, ptIndex = yIndex * dims[0];
                         xIndex < dims[0];
                         xIndex++, ptIndex++) {
                    long origI = low[0] + xIndex * down[0];
                    // x, y are indices of first edge node
                    float u = slice[ptIndex];
                    float v = slice[ptIndex + dims[0]];
                    if (u * v < 0) {   // isosurface cuts the edge
                        long l = (origK * lDims[1] + origJ) * lDims[0] + origI;
                        float t = u / (u - v);
                        nodes.add(new NewNode(l, l + d[1], t));
                        float[] nv = new float[3];
                        if (origI >= down[0] && origI < lDims[0] - down[0])
                            nv[0] = .5f * ((1 - t) * (inData.getFloat(l +        d[0]) - inData.getFloat(l -        d[0])) +
                                                t  * (inData.getFloat(l + d[1] + d[0]) - inData.getFloat(l + d[1] - d[0]))) / down[0];
                        else if (origI >= down[0])
                            nv[0] =   ((1 - t) * (inData.getFloat(l       ) - inData.getFloat(l -        d[0])) +
                                            t  * (inData.getFloat(l + d[1]) - inData.getFloat(l + d[1] - d[0]))) / down[0];
                        else
                            nv[0] =   ((1 - t) * (inData.getFloat(l +        d[0]) - inData.getFloat(l)) +
                                            t  * (inData.getFloat(l + d[1] + d[0]) - inData.getFloat(l + d[1]))) / down[0];
                        
                        nv[1] = (v - u) / down[1];
                        
                        if (origK  >= down[2] && origK < lDims[2] - down[2])
                            nv[2] =  .5f * ((1 - t) * (inData.getFloat(l +        d[2]) - inData.getFloat(l -        d[2])) +
                                                 t  * (inData.getFloat(l + d[1] + d[2]) - inData.getFloat(l + d[1] - d[2]))) / down[2];
                        else if (origK >= down[2])
                            nv[2] =   ((1 - t) * (inData.getFloat(l       ) - inData.getFloat(l -        d[2])) +
                                            t  * (inData.getFloat(l + d[1]) - inData.getFloat(l + d[1] - d[2]))) / down[2];
                        else
                            nv[2] =   ((1 - t) * (inData.getFloat(l +        d[2]) - inData.getFloat(l)) +
                                            t  * (inData.getFloat(l + d[1] + d[2]) - inData.getFloat(l + d[1]))) / down[2];
                        normals.add(nv);
                        eInd[yIndex][xIndex] = newPointIndex;
                        newPointIndex += 1;
                    }
                    else
                        eInd[yIndex][xIndex] = -1;
                }
            }
            edgeIndices[4] = eInd;
            return newPointIndex;
        }
        
        private int zIntersectionPoints(int sliceZ, float[][] currentLayer, int[][][] edgeIndices, int newPointIndex)
        {
            int[][] eInd = new int[dims[1]][dims[0]];
            long origK = low[2] + sliceZ * down[2];
            for (int yIndex = 0; yIndex < dims[1]; yIndex++) //finding points in z lines
            {
                long origJ = low[1] + yIndex * down[1];
                for (int xIndex = 0, ptIndex = yIndex * dims[0];
                         xIndex < dims[0];
                         xIndex++, ptIndex++) {
                    long origI = low[0] + xIndex * down[0];
                    float u = currentLayer[0][ptIndex];
                    float v = currentLayer[1][ptIndex];
                    if (u * v < 0) { // isosurface cuts the edge
                        long l = (origK * lDims[1] + origJ) * lDims[0] + origI;
                        float t = u / (u - v);
                        nodes.add(new NewNode(l, l + d[2],t));
                        float[] nv = new float[3];
                        if (origI >= down[0] && origI < lDims[0] - down[0])
                            nv[0] = .5f * ((1 - t) * (inData.getFloat(l +        d[0]) - inData.getFloat(l -        d[0])) +
                                                t  * (inData.getFloat(l + d[2] + d[0]) - inData.getFloat(l + d[2] - d[0]))) / down[0];
                        else if (origI >= down[0])
                            nv[0] =   ((1 - t) * (inData.getFloat(l       ) - inData.getFloat(l -        d[0])) +
                                            t  * (inData.getFloat(l + d[2]) - inData.getFloat(l + d[2] - d[0]))) / down[0];
                        else
                            nv[0] =   ((1 - t) * (inData.getFloat(l +        d[0]) - inData.getFloat(l)) +
                                            t  * (inData.getFloat(l + d[2] + d[0]) - inData.getFloat(l + d[2]))) / down[0];
                        
                        if (origJ >= down[1] && origJ < lDims[1] - down[1])
                            nv[1] = .5f * ((1 - t) * (inData.getFloat(l +        d[1]) - inData.getFloat(l -        d[1])) +
                                                t  * (inData.getFloat(l + d[2] + d[1]) - inData.getFloat(l + d[2] - d[1]))) / down[1];
                        else if (origJ >= down[1])
                            nv[1] =   ((1 - t) * (inData.getFloat(l       ) - inData.getFloat(l -        d[1])) +
                                            t  * (inData.getFloat(l + d[2]) - inData.getFloat(l + d[2] - d[1]))) / down[1];
                        else
                            nv[1] =   ((1 - t) * (inData.getFloat(l +        d[1]) - inData.getFloat(l)) +
                                            t  * (inData.getFloat(l + d[2] + d[1]) - inData.getFloat(l + d[0]))) / down[1];
                        
                        nv[2] = (v - u) / down[2];
                        
                        normals.add(nv);
                        eInd[yIndex][xIndex] = newPointIndex;
                        newPointIndex += 1;
                    }
                    else
                        eInd[yIndex][xIndex] = -1;
                }
            }
            edgeIndices[2] = eInd;
            return newPointIndex;
        }
        
        private void updateHexCodes(float[] slice, short[][]  hexCodes)
        {
            for (short[] row : hexCodes) {
                for (int j = 0; j < row.length; j++) {
                    row[j] = (short) (row[j] >> 4);
                }
            }
            for (int i = 0; i < dims[1] - 1; i++) {
                short[] row = hexCodes[i];
                for (int j = 0, k = dims[0] * i; j < dims[0] - 1; j++, k++) {
                    if (slice[k] > 0) 
                        row[j] |= 1 << 4;
                    if (slice[k + 1] > 0) 
                        row[j] |= 1 << 5;
                    if (slice[k + dims[0]] > 0) 
                        row[j] |= 1 << 6;
                    if (slice[k + dims[0] + 1] > 0) 
                        row[j] |= 1 << 7;
                }
            }
        }
        
        protected static class TriangleOrientationPart implements Runnable
        {
            private boolean computeTriangleOrientation(int[] triangleNodes)
            {
                return true;
            }

                @Override
                public void run() {
                    throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
                }
        }

        @Override
        public void run() {
            float[][] currentLayer = new float[2][dims[0] * dims[1]];
            int[][][] edgeIndices  = new int[5][][];
            short[][] hexCodes     = new short[dims[1]][dims[0]];
            for (int i = 0; i < hexCodes.length; i++)
                Arrays.fill(hexCodes[i], (short)0);
            int newPointIndex = 0;
            int firstSlice = (iThread      * dims[2]) / nThreads;
            int lastSlice = ((iThread + 1) * dims[2]) / nThreads;
            if (iThread < nThreads - 1)
                lastSlice += 1;
            triangles  = new int[lastSlice - 1 - firstSlice][];
            nTriangles = 0;
            int startLastLayer = 0;
            currentLayer[1] = getSlice(firstSlice);
            updateHexCodes(currentLayer[1], hexCodes);
            newPointIndex = xIntersectionPoints(firstSlice, currentLayer[1], edgeIndices, newPointIndex);
            newPointIndex = yIntersectionPoints(firstSlice, currentLayer[1], edgeIndices, newPointIndex);
            for (int iSlice = firstSlice; iSlice < lastSlice - 1; iSlice++) {
                ArrayList<int[]> currentTriangles = new ArrayList<>();
                byte[] currentOrientations = new byte[10 * dims[0] * dims[1]];
                currentLayer[0] = currentLayer[1];
                currentLayer[1] = getSlice(iSlice + 1);
                edgeIndices[0]  = edgeIndices[3];
                edgeIndices[1]  = edgeIndices[4];
                updateHexCodes(currentLayer[1], hexCodes);
                newPointIndex = zIntersectionPoints(iSlice, currentLayer, edgeIndices, newPointIndex);
                if (iSlice == lastSlice - 2 && iThread < nThreads - 1)
                    startLastLayer = newPointIndex;
                newPointIndex = xIntersectionPoints(iSlice + 1, currentLayer[1], edgeIndices, newPointIndex);
                newPointIndex = yIntersectionPoints(iSlice + 1, currentLayer[1], edgeIndices, newPointIndex);
                for (int iy = 0, iTri = 0; iy < dims[1] - 1; iy++) {
                    for (int ix = 0; ix < dims[0] - 1; ix++) {
                        int parity = (iSlice + iy + ix) % 2;
                        int[][] trIn = ISOSURFACE_TRIANGLES[parity][hexCodes[iy][ix]];
                        for (int iTriangle = 0; iTriangle < trIn.length; iTriangle++) {
                            int[] triangle = new int[3];
                            for (int iTriangleNode = 0; iTriangleNode < 3; iTriangleNode++) {
                                int edgeIndex = trIn[iTriangle][iTriangleNode];
                                triangle[iTriangleNode] = 
                                        edgeIndices[     MID_POINT_INDICES[edgeIndex][0]]
                                                   [iy + MID_POINT_INDICES[edgeIndex][2]]
                                                   [ix + MID_POINT_INDICES[edgeIndex][1]];
                            }
                            float[] v1 = new float[3];
                            float[] v2 = new float[3];
                            for (int i = 0; i < 3; i++) {
                                v1[i] = MID_POINT_COORDS[trIn[iTriangle][1]][i] - MID_POINT_COORDS[trIn[iTriangle][0]][i];
                                v2[i] = MID_POINT_COORDS[trIn[iTriangle][2]][i] - MID_POINT_COORDS[trIn[iTriangle][0]][i];
                            }
                            int dir;
                            float t;
                            switch (MID_POINT_INDICES[0][0]) {
                                case 0:
                                case 3:
                                    dir = 0;
                                    t = v1[1] * v2[2] - v1[2] * v2[1];
                                    break;
                                case 1:
                                case 4:
                                    dir = 1;
                                    t = v1[2] * v2[0] - v1[0] * v2[2];
                                    break;
                                default:
                                    dir = 2;
                                    t = v1[0] * v2[1] - v1[1] * v2[0];
                            }
                            NewNode origNode = nodes.get(triangle[0]);
                            if (vecLen == 1)
                                t *= inData.getFloat(origNode.p1) - inData.getFloat(origNode.p0);
                            else {
                                float vn0 = 0, vn1 = 0;
                                for (int i = 0; i < vecLen; i++) {
                                    vn0 += inData.getFloat(vecLen * origNode.p0 + i) * inData.getFloat(vecLen * origNode.p0 + i);
                                    vn1 += inData.getFloat(vecLen * origNode.p1 + i) * inData.getFloat(vecLen * origNode.p1 + i);
                                }
                                t *= (vn1 - vn0);
                            }
                            currentOrientations[iTri] = t > 0 ? (byte)1 : 0;
                                
                            currentTriangles.add(triangle);
                        }
                    }
                }
                nTriangles += currentTriangles.size();
                triangles[iSlice - firstSlice] = new int[3 * currentTriangles.size()];
                int l = 0;
                for (int[] currentTriangle : currentTriangles) {
                    System.arraycopy(currentTriangle, 0, triangles[iSlice - firstSlice], l, 3);
                    l += 3;
                }
            }
            if (iThread < nThreads - 1)
                overlap = newPointIndex - startLastLayer;
            else
                overlap = 0;
        }
    }
    
    protected static final int CHUNK_SIZE = 4096;
    protected RegularField inField = null;
    protected static int[][][][] ISOSURFACE_TRIANGLES = LookUpTables.getISOSURFACE_TRIANGLES();
    protected static int[][][][] ISOSURFACE_EDGES = LookUpTables.getISOSURFACE_EDGES();
    protected SliceRemap sliceRemap;

    public void setSliceRemap(SliceRemap sliceRemap) {
        this.sliceRemap = sliceRemap;
    }
    
    /**
     * Creates a new instance of RegularFieldIsosurfaceV1
     * @param in inpur regular field
     */
    public RegularFieldIsosurface(RegularField in)
    {
        this.inField = in;
    }

    /**
     * Creates isosurface of a data component of a RegularField in at threshold value threshold
     * and interpolates selected data components on the surface/line mesh
     * Isosurface is generated from the input field cropped and downsized according to the parameters
     * <p>
     * @param params Parameters of isosurface
     * <p>
     * @param threshold
     * @return a TriangulatedField2D containing surface representation and optimized line representation of the
     *         isosurface with outData components interpolated
     */
    @Override
    public IrregularField makeIsosurface(IsosurfaceEngineParams params, float threshold)
    {
        int[] edgeAxis = {0, 1, 2, 1, 2, 0, 2, 2, 0, 1, 1, 0};
        int comp = params.getIsoComponent();
        int[] low = params.getLow();
        int[] up = params.getUp();
        int[] down = params.getDownsize();
        if (inField == null ||
            inField.getLDims().length != 3 ||
            comp < 0 ||
            comp >= inField.getNComponents() ||
            threshold < inField.getComponent(comp).getPreferredMinValue() ||
            threshold > inField.getComponent(comp).getPreferredMaxValue())
            return null;
        int[] inDims = inField.getDims();
        int[] rdims  = new int[3];
        for (int i = 0; i < 3; i++) {
            if (low[i] < 0 || up[i] > inDims[i] || (up[i] - low[i]) / down[0] < 2)
                return null;
            rdims[i] =  (up[i] - low[i]) / down[0];
        }
        DataArray data = inField.getComponent(comp);

        boolean isValidity = inField.hasMask();
        LogicLargeArray valid = isValidity ? inField.getCurrentMask() : null;
        
        int nThreads = Math.min((up[2] - low[2]) / (50 * down[2]) + 1, VisNow.availableProcessors());
        
        Thread[] workThreads = new Thread[nThreads];
        IsosurfacePart[] isosurfaceSegments = new IsosurfacePart[nThreads];
        for (int iThread = 0; iThread < workThreads.length; iThread++) {
            isosurfaceSegments[iThread] = new IsosurfacePart(iThread, nThreads, 
                                                             inDims, low, down, rdims,
                                                             data.getVectorLength(), data.getRawArray(), 
                                                             sliceRemap, threshold);
            workThreads[iThread] = new Thread(isosurfaceSegments[iThread]);
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads) {
            try {
                workThread.join();
            }catch (InterruptedException e) {
            }
        }

        long nOutNodes  = 0;
        long nTriangles = 0;
        long nEdges     = 0;
        for (int i = 0; i < nThreads; i++) {
            nOutNodes += isosurfaceSegments[i].getNodes().size() - isosurfaceSegments[i].getOverlap();
            nTriangles += isosurfaceSegments[i].getnTriangles();
            nEdges     += isosurfaceSegments[i].getGridEdges().size();
            if (i < nThreads - 1)
                nEdges -= isosurfaceSegments[i].getEdgeOverlap();
        }
        if (nOutNodes > 2<<28 || nTriangles > 2<<28 || nEdges > 2<<28)
            return null;
        
        NewNode[] outNodes = new NewNode[(int)nOutNodes];  
        FloatLargeArray outNormals = new FloatLargeArray(3 * nOutNodes);
        int[] outTriangles = new int[3 * (int)nTriangles];
        byte[] outTriOrientations = new byte[(int)nTriangles];
        for (int iThread = 0, l = 0, lt = 0; iThread < nThreads; iThread++) {
            int off = l;
            ArrayList<NewNode> nodes = isosurfaceSegments[iThread].getNodes();
            ArrayList<float[]> normals = isosurfaceSegments[iThread].getNormals();
            for (int i = 0; i < nodes.size() - isosurfaceSegments[iThread].getOverlap(); i++, l++) {
                outNodes[l] = nodes.get(i);
                LargeArrayUtils.arraycopy(normals.get(i), 0, outNormals, 3 * l, 3);
            }
            int[][] triangles = isosurfaceSegments[iThread].getTriangles();
            for (int i = 0; i < triangles.length; i++) {
                for (int j = 0; j < triangles[i].length; j++, lt++) 
                    outTriangles[lt] = off + triangles[i][j];
            }
        }
        isosurfaceSegments = null;
        if (nOutNodes <= 0)
            return null;
        IrregularField outField = new IrregularField(nOutNodes);
        LinearInterpolation.interpolateFieldToNewNodesSet(inField, outField,
                                                          outNodes, data.isTimeDependant());
        CellSet cs = new CellSet("isosurface");
        cs.addCells(new CellArray(CellType.TRIANGLE, outTriangles, outTriOrientations, null));
        outField.addCellSet(cs);
        outField.setNormals(outNormals);
        return outField;
    }
    
    /*
     * finding isosurface  nodes and node normals on lines parallel to x axis
     * @param reducedDims  dimensions of downsized and cropped dataset
     * @param low          first crop indices
     * @param dind         downsize values
     * @param currentLayer downsized and cropped data from the current slab
     * @param slice        0 or 1 for lower and upper slab plane
     * @param zIndex       index of slab
     * @param p            current index of isosurface point 
     * @param pointsVect   vector (ArrayList) of point coordinates
     * @param vertexNormalsVect vector (ArrayList) of normals
     * @param hexEdgeIndices array of hexahedra edges in a slab: -1 indicates edge is not cut, otherwise - cutting node number
                             hex edges are ordered according to the hexTriangulationsEdges table in createLUT
     * @return last used index of isosurface point 
     
    protected static int computeXLinesIntersections(int[] reducedDims, int[] low, int[] dind, 
                                                    float[][] currentLayer, int slice, int zIndex, int p,
                                                    ArrayList<float[]> pointsVect, ArrayList<float[]> vertexNormalsVect,
                                                    int[][][] hexEdgeIndices)
    {
        int yzSliceSize = reducedDims[0];
        int z = low[2] + (zIndex + slice) * dind[2];
        float[] pt;
        float[] nv;
        for (int yIndex = 0; yIndex < reducedDims[1]; yIndex++) 
        {
            int y = low[1] + yIndex * dind[1];
            for (int xIndex = 0; xIndex < reducedDims[0] - 1; xIndex++) {
                int pointIndex = yIndex * reducedDims[0] + xIndex;
                int x = low[0] + xIndex * dind[0];
                // x, y are indices of first edge node
                float u = currentLayer[slice][pointIndex];
                float v = currentLayer[slice][pointIndex + 1];
                if (u * v < 0) {   // isosurface cuts the edge
                    int k = p % CHUNK_SIZE;
                    if (k == 0) {
                        pt = new float[3 * CHUNK_SIZE];
                        pointsVect.add(pt);
                        nv = new float[3 * CHUNK_SIZE];
                        vertexNormalsVect.add(nv);
                    }
                    else {
                        pt = pointsVect.get(pointsVect.size() - 1);
                        nv = vertexNormalsVect.get(vertexNormalsVect.size() - 1);
                    }
                    pt[3 * k] = x + u / (u - v) * dind[0];
                    pt[3 * k + 1] = y;
                    pt[3 * k + 2] = z;
                    nv[3 * k] = (v - u) / dind[0];
                    if (yIndex > 0 && yIndex < reducedDims[1] - 1)
                        nv[3 * k + 1] = .5f * (currentLayer[0][pointIndex + yzSliceSize] - currentLayer[0][pointIndex - yzSliceSize]) / dind[1];
                    else {
                        if (yIndex > 0)
                            nv[3 * k + 1] = (currentLayer[0][pointIndex] - currentLayer[0][pointIndex - yzSliceSize]) / dind[1];
                        else
                            nv[3 * k + 1] = (currentLayer[0][pointIndex + yzSliceSize] - currentLayer[0][pointIndex]) / dind[1];
                    }
                    nv[3 * k + 2] = (currentLayer[1][pointIndex] - currentLayer[0][pointIndex]) / dind[2];
                    if (slice == 0) {
                        if (yIndex < reducedDims[1] - 1)
                            hexEdgeIndices[yIndex][xIndex][0] = p;
                        if (yIndex > 0)
                            hexEdgeIndices[yIndex - 1][xIndex][5] = p;
                    } else
                    {
                        if (yIndex < reducedDims[1] - 1)
                            hexEdgeIndices[yIndex][xIndex][8] = p;
                        if (yIndex > 0)
                            hexEdgeIndices[yIndex - 1][xIndex][11] = p;    
                    }
                    p += 1;
                }
            }
        }
        return p;
    }
    
    
    
     * finding isosurface  nodes and node normals on lines parallel to y axis
     * @param reducedDims  dimensions of downsized and cropped dataset
     * @param low          first crop indices
     * @param dind         downsize values
     * @param currentLayer downsized and cropped data from the current slab
     * @param slice        0 or 1 for lower and upper slab plane
     * @param zIndex       index of slab
     * @param p            current index of isosurface point 
     * @param pointsVect   vector (ArrayList) of point coordinates
     * @param vertexNormalsVect vector (ArrayList) of normals
     * @param hexEdgeIndices array of hexahedra edges in a slab: -1 indicates edge is not cut, otherwise - cutting node number
                             hex edges are ordered according to the hexTriangulationsEdges table in createLUT
     * @return last used index of isosurface point 
     
    protected static int computeYLinesIntersections(int[] reducedDims, int[] low, int[] dind, 
                                                    float[][] currentLayer, int slice, int zIndex, int p,
                                                    ArrayList<float[]> pointsVect, ArrayList<float[]> vertexNormalsVect,
                                                    int[][][] hexEdgeIndices)
    {
        int yzSliceSize = reducedDims[0];
        float[] pt;
        float[] nv;
        int z = low[2] + (zIndex + slice) * dind[2];
        for (int j = 0; j < reducedDims[1] - 1; j++) //finding points in y lines
        {
            int y = low[1] + j * dind[1];
            for (int i = 0; i < reducedDims[0]; i++) {
                int ip = j * reducedDims[0] + i;
                int x = low[0] + i * dind[0];
                float u = currentLayer[slice][ip];
                float v = currentLayer[slice][ip + yzSliceSize];
                if (u * v < 0) {
                    int k = p % CHUNK_SIZE;
                    if (k == 0) {
                        pt = new float[3 * CHUNK_SIZE];
                        pointsVect.add(pt);
                        nv = new float[3 * CHUNK_SIZE];
                        vertexNormalsVect.add(nv);
                    }
                    else {
                        pt = pointsVect.get(pointsVect.size() - 1);
                        nv = vertexNormalsVect.get(vertexNormalsVect.size() - 1);
                    }
                    pt[3 * k] = x;
                    pt[3 * k + 1] = y + u / (u - v) * dind[1];
                    pt[3 * k + 2] = z;
                    if (i > 0 && i < reducedDims[0] - 1)
                        nv[3 * k] = .5f * (currentLayer[0][ip + 1] - currentLayer[0][ip - 1]) / dind[0];
                    else {
                        if (i > 0)
                            nv[3 * k] = (currentLayer[0][ip] - currentLayer[0][ip - 1]) / dind[0];
                        else
                            nv[3 * k] = (currentLayer[0][ip + 1] - currentLayer[0][ip]) / dind[0];
                    }
                    nv[3 * k + 1] = (v - u) / dind[1];
                    nv[3 * k + 2] = (currentLayer[1][ip] - currentLayer[0][ip]) / dind[2];
                    if (slice == 0) {
                        if (i < reducedDims[0] - 1)
                            hexEdgeIndices[j][i][1] = p;
                        if (i > 0)
                            hexEdgeIndices[j][i - 1][3] = p;
                    }
                    else {
                        if (i < reducedDims[0] - 1)
                            hexEdgeIndices[j][i][9] = p;
                        if (i > 0)
                            hexEdgeIndices[j][i - 1][10] = p;
                    }
                    p += 1;
                }
            }
        }
        return p;
    }
    
    

     * finding isosurface  nodes and node normals on lines parallel to y axis
     * @param reducedDims  dimensions of downsized and cropped dataset
     * @param low          first crop indices
     * @param dind         downsize values
     * @param currentLayer downsized and cropped data from the current slab
     * @param zIndex       index of slab
     * @param p            current index of isosurface point 
     * @param pointsVect   vector (ArrayList) of point coordinates
     * @param vertexNormalsVect vector (ArrayList) of normals
     * @param hexEdgeIndices array of hexahedra edges in a slab: -1 indicates edge is not cut, otherwise - cutting node number
                             hex edges are ordered according to the hexTriangulationsEdges table in createLUT
     * @return last used index of isosurface point 

    protected static int computeZLinesIntersections(int[] reducedDims, int[] low, int[] dind, 
                                                    float[][] currentLayer, int zIndex, int p,
                                                    ArrayList<float[]> pointsVect, ArrayList<float[]> vertexNormalsVect,
                                                    int[][][] hexEdgeIndices)
    {
        int yzSliceSize = reducedDims[0];
        float[] pt;
        float[] nv;
        int z = low[2] + zIndex * dind[2];
        for (int j = 0; j < reducedDims[1]; j++) //finding points in z lines
        {
            float y = low[1] + j * dind[1];
            for (int i = 0; i < reducedDims[0]; i++) {
                int ip = j * reducedDims[0] + i;
                float x = low[0] + i * dind[0];
                float u = currentLayer[0][ip];
                float v = currentLayer[1][ip];
                if (u * v < 0) {
                    int k = p % CHUNK_SIZE;
                    if (k == 0) {
                        pt = new float[3 * CHUNK_SIZE];
                        pointsVect.add(pt);
                        nv = new float[3 * CHUNK_SIZE];
                        vertexNormalsVect.add(nv);
                    } else {
                        pt = pointsVect.get(pointsVect.size() - 1);
                        nv = vertexNormalsVect.get(vertexNormalsVect.size() - 1);
                    }
                    pt[3 * k] = x;
                    pt[3 * k + 1] = y;
                    pt[3 * k + 2] = z + u / (u - v) * dind[2];
                    if (i > 0 && i < reducedDims[0] - 1)
                        nv[3 * k] = .5f * (currentLayer[0][ip + 1] - currentLayer[0][ip - 1]) / dind[0];
                    else {
                        if (i > 0)
                            nv[3 * k] = (currentLayer[0][ip] - currentLayer[0][ip - 1]) / dind[0];
                        else
                            nv[3 * k] = (currentLayer[0][ip + 1] - currentLayer[0][ip]) / dind[0];
                    }
                    if (j > 0 && j < reducedDims[1] - 1)
                        nv[3 * k + 1] = .5f * (currentLayer[0][ip + yzSliceSize] - currentLayer[0][ip - yzSliceSize]) / dind[1];
                    else {
                        if (j > 0)
                            nv[3 * k + 1] = (currentLayer[0][ip] - currentLayer[0][ip - yzSliceSize]) / dind[1];
                        else
                            nv[3 * k + 1] = (currentLayer[0][ip + yzSliceSize] - currentLayer[0][ip]) / dind[1];
                    }
                    nv[3 * k + 2] = (v - u) / dind[2];
                    if (j < reducedDims[1] - 1 && i < reducedDims[0] - 1)
                        hexEdgeIndices[j][i][2] = p;
                    if (j > 0 && i < reducedDims[0] - 1)
                        hexEdgeIndices[j - 1][i][6] = p;
                    if (j < reducedDims[1] - 1 && i > 0)
                        hexEdgeIndices[j][i - 1][4] = p;
                    if (j > 0 && i > 0)
                        hexEdgeIndices[j - 1][i - 1][7] = p;
                    p += 1;
                }
            }
        }
        return p;
    }

    
    /**
     * Creates isosurface of a data component of a RegularField in at threshold value threshold
     * and interpolates selected data components on the surface/line mesh
     * Isosurface is generated from the input field cropped and downsized according to the parameters
     * <p>
     * @param params Parameters of isosurface
     * <p>
     * @param threshold
     * @return a TriangulatedField2D containing surface representation and optimized line representation of the
     *         isosurface with outData components interpolated
     */
 /* 
    public IrregularField makeIsosurface1(IsosurfaceEngineParams params, float threshold)
    {
        int[] edgeAxis = {0, 1, 2, 1, 2, 0, 2, 2, 0, 1, 1, 0};
        String[] axNames = {"x", "y", "z"};
        int comp = params.getIsoComponent();
        int[] low = params.getLow();
        int[] up = params.getUp();
        int[] d = params.getDownsize();
        int[] outComp = null;
        if (inField == null ||
            inField.getLDims().length != 3 ||
            comp < 0 ||
            comp >= inField.getNComponents() ||
            threshold < inField.getComponent(comp).getPreferredMinValue() ||
            threshold > inField.getComponent(comp).getPreferredMaxValue() ||
            low[0] < 0 || low[1] < 0 || low[2] < 0 ||
            up[0] > inField.getLDims()[0] ||
            up[1] > inField.getLDims()[1] ||
            up[2] > inField.getLDims()[2] ||
            (up[0] - low[0]) / d[0] < 2 ||
            (up[1] - low[1]) / d[1] < 2 ||
            (up[2] - low[2]) / d[2] < 2)
            return null;

        int[] inDims = inField.getDims();
        DataArray data = inField.getComponent(comp);

        boolean isValidity = inField.hasMask();
        LogicLargeArray valid = isValidity ? inField.getCurrentMask() : null;

        ArrayList<float[]> pointsVect = new ArrayList<>();
        ArrayList<float[]> vertexNormalsVect = new ArrayList<>();
        ArrayList<int[]> trianglesVect = new ArrayList<>();
        ArrayList<int[]> edgesVect = new ArrayList<>();
        ArrayList<int[]> orVect = new ArrayList<>();

        float[] pt, nv;
        int[] tr = null;
        int[] ed = null;
        int[] or = null;
        int nIsosurfaceNodes = 0;
        int nIsosurfaceEdges = 0;
        int nIsosurfaceTriangles = 0;
        
        float[] a = new float[3];
        float[] b = new float[3];
        float[] originalDataSlice;
        int[] reducedDims = new int[3];
        int[] dind = {1, 1, 1};
        
        outComp = new int[inField.getNComponents()];
        
        // array of indices of components mapped to the isosurface 
        int nMappedComponents = 1;
        outComp[0] = comp;
        for (int i = 0; i < inField.getNComponents(); i++)
            if (i != comp && inField.getComponent(i).isNumeric()) {
                outComp[nMappedComponents] = i;
                nMappedComponents += 1;
            }
        
        // finding dimensions of downsized data
        for (int i = 0; i < 3; i++) {
            reducedDims[i] = (up[i] - low[i] + d[i] - 1) / d[i];
            dind[i] *= d[i];
        }
        
        int xyzSliceSize = 1;
        int yzSliceSize = reducedDims[0];
        int zSliceSize = reducedDims[0] * reducedDims[1];
        
        // "cut" edge in regular mesh means that values at the end of the edge are on thew opposite sides of threshold

        // array of hexahedra edges in a slab: -1 indicates edge is not cut, otherwise - cutting node number
        // hex edges are ordered according to the hexTriangulationsEdges table in createLUT
        int[][][] hexEdgeIndices = new int[reducedDims[1] - 1][reducedDims[0] - 1][12];
        
        // single thick layer of isosurfaced data values
        float[][] currentLayer = new float[2][zSliceSize];

        //zrównoleglić?
        for (int zIndex = 0; zIndex < reducedDims[2] - 1; zIndex++) {
            fireStatusChanged((.4f * zIndex) / (reducedDims[2] - 1));
            int l = low[2] + zIndex * d[2];
            if (zIndex == 0) {
                if (data.getVectorLength() > 1)
                    originalDataSlice = inField.getCurrent2DNormSlice(comp, 2, l).getData();
                else
                    originalDataSlice = inField.getCurrent2DFloatSlice(comp, 2, l).getData();
                // downsizing lowest original slice to obtain 0-th slice of 0-th slab
                for (int yIndex = 0, k = 0; yIndex < reducedDims[1]; yIndex++)
                    for (int xIndex = 0, m = (int) ((yIndex * d[1] + low[1]) * inDims[0] + low[0]); 
                             xIndex < reducedDims[0]; 
                             xIndex++, k++, m += d[0])
                        currentLayer[0][k] = originalDataSlice[m];
                sliceRemap.remap(currentLayer[0], threshold);
            } else
                System.arraycopy(currentLayer[1], 0, currentLayer[0], 0, zSliceSize);
            
            if (data.getVectorLength() > 1)
                originalDataSlice = inField.getCurrent2DNormSlice(comp, 2, l + d[2]).getData();
            else
                originalDataSlice = inField.getCurrent2DFloatSlice(comp, 2, l + d[2]).getData();
            for (int yIndex = 0, k = 0; yIndex < reducedDims[1]; yIndex++)
                for (int xIndex = 0, m = (int) ((yIndex * d[1] + low[1]) * inDims[0] + low[0]); 
                         xIndex < reducedDims[0]; 
                         xIndex++, k++, m += d[0])
                        currentLayer[1][k] = originalDataSlice[m];
            sliceRemap.remap(currentLayer[1], threshold);
            
            if (zIndex == 0) {
                nIsosurfaceNodes = computeXLinesIntersections(reducedDims, low, dind, 
                                                              currentLayer, 0, zIndex, 
                                                              nIsosurfaceNodes,
                                                              pointsVect, vertexNormalsVect, hexEdgeIndices);
                nIsosurfaceNodes = computeYLinesIntersections(reducedDims, low, dind, 
                                                              currentLayer, 0, zIndex, 
                                                              nIsosurfaceNodes,
                                                              pointsVect, vertexNormalsVect, hexEdgeIndices);
            } else {
                for (int yIndex = 0; yIndex < reducedDims[1] - 1; yIndex++)
                    for (int xIndex = 0; xIndex < reducedDims[0] - 1; xIndex++) {
                        hexEdgeIndices[yIndex][xIndex][0] = hexEdgeIndices[yIndex][xIndex][8];
                        hexEdgeIndices[yIndex][xIndex][1] = hexEdgeIndices[yIndex][xIndex][9];
                        hexEdgeIndices[yIndex][xIndex][3] = hexEdgeIndices[yIndex][xIndex][10];
                        hexEdgeIndices[yIndex][xIndex][5] = hexEdgeIndices[yIndex][xIndex][11];
                    }
            }
            nIsosurfaceNodes = computeXLinesIntersections(reducedDims, low, dind, 
                                                          currentLayer, 1, zIndex, 
                                                          nIsosurfaceNodes,
                                                          pointsVect, vertexNormalsVect, hexEdgeIndices);
            nIsosurfaceNodes = computeYLinesIntersections(reducedDims, low, dind, 
                                                          currentLayer, 1, zIndex, 
                                                          nIsosurfaceNodes,
                                                          pointsVect, vertexNormalsVect, hexEdgeIndices);
            nIsosurfaceNodes = computeZLinesIntersections(reducedDims, low, dind, 
                                                          currentLayer, zIndex, nIsosurfaceNodes,
                                                          pointsVect, vertexNormalsVect, hexEdgeIndices);
            
            for (int yIndex = 0; yIndex < reducedDims[1] - 1; yIndex++)
                //finding triangles
                for (int xIndex = 0; xIndex < reducedDims[0] - 1; xIndex++) {
                    int kk = (int) (((zIndex * d[2] + low[2]) * inDims[1] + 
                                      yIndex * d[1] + low[1]) * inDims[0] + 
                                      xIndex * d[0] + low[0]);
                    int kx = d[0];
                    int ky = (int) (d[1] * inDims[0]);
                    int kz = (int) (d[2] * inDims[1] * inDims[0]);
                    int k = yIndex * reducedDims[0] + xIndex;
                    if (isValidity && valid != null &&
                        !(valid.getBoolean(kk)           && valid.getBoolean(kk + kx) && 
                          valid.getBoolean(kk +      ky) && valid.getBoolean(kk + kx + ky) &&
                          valid.getBoolean(kk +      kz) && valid.getBoolean(kk + kx +      kz) && 
                          valid.getBoolean(kk + ky + kz) && valid.getBoolean(kk + kx + ky + kz)))
                        continue;
                    if (Float.isNaN(currentLayer[0][k]) ||
                        Float.isNaN(currentLayer[0][k +               xyzSliceSize]) ||
                        Float.isNaN(currentLayer[0][k + yzSliceSize])                ||
                        Float.isNaN(currentLayer[0][k + yzSliceSize + xyzSliceSize]) ||
                        Float.isNaN(currentLayer[1][k]) ||
                        Float.isNaN(currentLayer[1][k +               xyzSliceSize]) ||
                        Float.isNaN(currentLayer[1][k + yzSliceSize])                ||
                        Float.isNaN(currentLayer[1][k + yzSliceSize + xyzSliceSize]))
                        continue;
                    int sign = 0;
                    if (currentLayer[0][k] > 0)
                        sign |= 1;
                    if (currentLayer[0][k + xyzSliceSize] > 0)
                        sign |= 1 << 1;
                    if (currentLayer[0][k + yzSliceSize] > 0)
                        sign |= 1 << 2;
                    if (currentLayer[0][k + yzSliceSize + xyzSliceSize] > 0)
                        sign |= 1 << 3;
                    if (currentLayer[1][k] > 0)
                        sign |= 1 << 4;
                    if (currentLayer[1][k + xyzSliceSize] > 0)
                        sign |= 1 << 5;
                    if (currentLayer[1][k + yzSliceSize] > 0)
                        sign |= 1 << 6;
                    if (currentLayer[1][k + yzSliceSize + xyzSliceSize] > 0)
                        sign |= 1 << 7;
                    
                    int parity = (xIndex + yIndex + zIndex) % 2;
                    
                    int[][] trIn = ISOSURFACE_TRIANGLES[parity][sign];
                    for (int it = 0; it < trIn.length; it++) {
                        int m = nIsosurfaceTriangles % CHUNK_SIZE;
                        if (m == 0) {
                            tr = new int[3 * CHUNK_SIZE];
                            trianglesVect.add(tr);
                            or = new int[CHUNK_SIZE];
                            orVect.add(or);
                        }
                        for (int jt = 0; jt < 3; jt++)
                            if (hexEdgeIndices[yIndex][xIndex][trIn[it][jt]] > -1)
                                tr[3 * m + jt] = hexEdgeIndices[yIndex][xIndex][trIn[it][jt]];
                            else {
                                System.out.printf("%3d  %3d %3d %3d     %2d %2d %2d    %2d%1s      ", 256 * parity + sign, 
                                                  xIndex, yIndex, zIndex, 
                                                  trIn[it][0], trIn[it][1], trIn[it][2], trIn[it][jt], axNames[edgeAxis[trIn[it][jt]]]);
                                for (int n = 0; n < 12; n++) 
                                    System.out.printf("%5d ",hexEdgeIndices[yIndex][xIndex][n]); 
                                System.out.println("");
                            }
                        or[m] = (((xIndex + yIndex + l) % 2) << 16) | (sign << 8) | it;
                        nIsosurfaceTriangles += 1;
                    }
                    if (params.isGrid()) {
                        int[][] edIn = ISOSURFACE_EDGES[parity][sign];
                        for (int it = 0; it < edIn.length; it++) {
                            int m = nIsosurfaceEdges % CHUNK_SIZE;
                            if (m == 0) {
                                ed = new int[2 * CHUNK_SIZE];
                                edgesVect.add(ed);
                            }
                            for (int jt = 0; jt < 2; jt++)
                                ed[2 * m + jt] = hexEdgeIndices[yIndex][xIndex][edIn[it][jt]];
                            nIsosurfaceEdges += 1;
                        }
                    }
                }
        }
        if (nIsosurfaceNodes <= 0)
            return null;
        IrregularField out = new IrregularField(nIsosurfaceNodes);
        CellSet isosurfaceCellSet = new CellSet(CELLSET_NAME);
        out.addCellSet(isosurfaceCellSet);
        if (nIsosurfaceNodes == 0 || nIsosurfaceTriangles == 0)
            return null;

        int outNNodes = nIsosurfaceNodes;
        float[] coords = new float[3 * outNNodes];
        float[] normals = new float[3 * outNNodes];
        float[] uncert = null;
        boolean isUncert = params.isUncertainty();
        if (isUncert)
            uncert = new float[3 * outNNodes];
        float uu = 1;
    pointloop:
        for (int i = 0, l = 0; i < pointsVect.size(); i++) {
            fireStatusChanged(.4f + (.15f * (i + 1)) / (pointsVect.size()));
            pt = pointsVect.get(i);
            nv = vertexNormalsVect.get(i);
            for (int j = 0; j < CHUNK_SIZE; j++) {
                uu = nv[3 * j] * nv[3 * j] + nv[3 * j + 1] * nv[3 * j + 1] + nv[3 * j + 2] * nv[3 * j + 2];
                float u = (float) sqrt(uu);
                if (uu == 0)
                    uu = u = 1;
                for (int ip = 0; ip < 3; ip++, l++) {
                    coords[l] = pt[3 * j + ip];
                    normals[l] = nv[3 * j + ip] / u;
                    if (isUncert)
                        uncert[l] = nv[3 * j + ip] / uu;
                }
                if (l >= 3 * nIsosurfaceNodes)
                    break pointloop;
            }
        }
        int[] cells = new int[3 * nIsosurfaceTriangles];
        byte[] orientations = new byte[nIsosurfaceTriangles];
        int[] dataIndices = new int[nIsosurfaceTriangles];
        for (int i = 0; i < nIsosurfaceTriangles; i++) {
            dataIndices[i] = i;
            orientations[i] = 1;
        }
        
    triangleloop:
        for (int i = 0, l = 0; i < trianglesVect.size(); i++) {
            fireStatusChanged(.55f + (.15f * (i + 1)) / (trianglesVect.size()));
            tr = trianglesVect.get(i);
            for (int j = 0; j < tr.length; j += 3, l += 3) {
                if (l >= 3 * nIsosurfaceTriangles)
                    break triangleloop;
                int k0 = cells[l] = tr[j];
                int k1 = cells[l + 1] = tr[j + 1];
                int k2 = cells[l + 2] = tr[j + 2];
                for (int ij = 0; ij < 3; ij++) {
                    a[ij] = coords[3 * k1 + ij] - coords[3 * k0 + ij];
                    b[ij] = coords[3 * k2 + ij] - coords[3 * k0 + ij];
                }
                if ((a[1] * b[2] - a[2] * b[1]) * normals[3 * k0] + 
                    (a[2] * b[0] - a[0] * b[2]) * normals[3 * k0 + 1] + 
                    (a[0] * b[1] - a[1] * b[0]) * normals[3 * k0 + 2] < 0) {
                    cells[l + 1] = k2;
                    cells[l + 2] = k1;
                }
            }
        }

        CellArray triangleArray = new CellArray(CellType.TRIANGLE, cells, orientations, dataIndices);
        isosurfaceCellSet.setCellArray(triangleArray);
        isosurfaceCellSet.setBoundaryCellArray(triangleArray);

        if (params.isGrid()) {
            int[] edges = new int[2 * nIsosurfaceEdges];
            byte[] edgeOrientations = new byte[nIsosurfaceEdges];
            int[] edgeDataIndices = new int[nIsosurfaceEdges];
        edgeloop:
            for (int i = 0, l = 0; i < edgesVect.size(); i++) {
                ed = edgesVect.get(i);
                for (int j = 0; j < ed.length; j++, l++) {
                    if (l >= 2 * nIsosurfaceEdges) {
                        break edgeloop;
                    }
                    edges[l] = ed[j];
                }
            }
            java.util.Arrays.fill(orientations, (byte)1);
            CellArray edgeArray = new CellArray(CellType.SEGMENT, edges, edgeOrientations, edgeDataIndices);
            isosurfaceCellSet.setCellArray(edgeArray);
        
            int[] points = new int[outNNodes];
            for (int n = 0; n < points.length; n++)
                points[n] = n;

            CellArray pointArray = new CellArray(CellType.POINT, points, null, null);
            isosurfaceCellSet.setBoundaryCellArray(pointArray);
        }
        if (data.getVectorLength() == 1) {
            float[] fda = new float[outNNodes];
            for (int i = 0; i < nIsosurfaceNodes; i++)
                fda[i] = threshold;
            try {
                DataArray da = DataArray.create(fda, 1, data.getName()).unit(data.getUnit()).userData(data.getUserData());
                da.setPreferredRanges(data.getPreferredMinValue(), data.getPreferredMaxValue(), data.getPreferredPhysMinValue(), data.getPreferredPhysMaxValue());
                out.addComponent(da);
            } catch (Exception e) {
                System.out.println("could not create threshold data array");
            }
        }
        for (int n = 0; n < outComp.length; n++) {
            fireStatusChanged(.8f + (.1f * (n + 1)) / outComp.length);
            int k = outComp[n];
            DataArray da = inField.getComponent(k);
            int vlen = da.getVectorLength();
            if (da == data && data.getVectorLength() == 1)
                continue;
            try {
                switch (da.getType()) {
                    case FIELD_DATA_LOGIC:
                        byte[] outda = new byte[outNNodes * vlen];
                        for (int i = 0, l = 0; i < (int) out.getNNodes(); i++) {
                            byte[] bi = inField.getInterpolatedData(da.getRawByteArray(), coords[3 * i], coords[3 * i + 1], coords[3 * i + 2]);
                            for (int j = 0; j < bi.length; j++, l++)
                                outda[l] = bi[j];
                        }
                        DataArray dal = DataArray.create(new LogicLargeArray(outda), da.getVectorLength(), da.getName()).unit(da.getUnit()).userData(da.getUserData());
                        dal.setPreferredRanges(da.getPreferredMinValue(), da.getPreferredMaxValue(), da.getPreferredPhysMinValue(), da.getPreferredPhysMaxValue());
                        out.addComponent(dal);
                        break;
                    case FIELD_DATA_BYTE:
                    case FIELD_DATA_SHORT:
                    case FIELD_DATA_INT:
                    case FIELD_DATA_FLOAT:
                    case FIELD_DATA_DOUBLE:
                        LargeArray dda = LargeArrayUtils.create(da.getRawArray().getType(), outNNodes * vlen, false);
                        for (int i = 0; i < (int) out.getNNodes(); i++) {
                            Object di = inField.getInterpolatedData(da.getRawArray(), coords[3 * i], coords[3 * i + 1], coords[3 * i + 2]);
                            LargeArrayUtils.arraycopy(di, 0, dda, vlen * i, vlen);
                        }
                        DataArray da2 = DataArray.create(dda, da.getVectorLength(), da.getName()).unit(da.getUnit()).userData(da.getUserData());
                        da2.setPreferredRanges(da.getPreferredMinValue(), da.getPreferredMaxValue(), da.getPreferredPhysMinValue(), da.getPreferredPhysMaxValue());
                        out.addComponent(da2);
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported data type");
                }
            } catch (Exception e) {
                System.out.println("could not interpolate " + da.getName());
            }
        }
        if (isUncert)
            out.addComponent(DataArray.create(uncert, 3, data.getName() + "(uncertainty)"));
        for (int j = 0; j < outNNodes; j++) {
            float[] cc = inField.getGridCoords(coords[3 * j], coords[3 * j + 1], coords[3 * j + 2]);
            for (int l = 0; l < 3; l++)
                coords[3 * j + l] = cc[l];
        }
        out.setCoords(new FloatLargeArray(coords), 0);
        out.setNormals(new FloatLargeArray(normals));
        return out;
    }
     */
}
