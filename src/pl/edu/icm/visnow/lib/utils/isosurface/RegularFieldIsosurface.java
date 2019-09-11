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
        private final float[][] currentLayer;
        private final int[][][] edgeIndices  = new int[5][][];
        private final short[][] hexCodes;
        private int newPointIndex = 0;
        private final int firstSlice;
        private final int lastSlice;
        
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
            currentLayer = new float[2][dims[0] * dims[1]];
            hexCodes     = new short[dims[1]][dims[0]];
            for (int i = 0; i < hexCodes.length; i++)
                Arrays.fill(hexCodes[i], (short)0);
            int newPointIndex = 0;
            firstSlice = (iThread      * dims[2]) / nThreads;
            lastSlice = iThread < nThreads - 1 ? 
                        ((iThread + 1) * dims[2]) / nThreads + 1 :
                        ((iThread + 1) * dims[2]) / nThreads;
            triangles  = new int[lastSlice - 1 - firstSlice][];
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
            float[] originalDataSlice = null;
            try {
                if (vecLen == 1)
                    originalDataSlice = 
                            SliceUtils.get2DFloatSlice(inData, lDims, 2, low[2] + down[2] * slice, vecLen).getData();
                else
                    originalDataSlice = 
                         SliceUtils.get2DNormSlice( inData, lDims, 2, low[2] + down[2] * slice, vecLen).getData();   
            } catch (Exception e) {
                System.out.println("???");
            }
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

        @Override
        public void run() {
            nTriangles = 0;
            int startLastLayer = 0;
            currentLayer[1] = getSlice(firstSlice);
            updateHexCodes(currentLayer[1], hexCodes);
            newPointIndex = xIntersectionPoints(firstSlice, currentLayer[1], edgeIndices, newPointIndex);
            newPointIndex = yIntersectionPoints(firstSlice, currentLayer[1], edgeIndices, newPointIndex);
            for (int iSlice = firstSlice; iSlice < lastSlice - 1; iSlice++) {
                ArrayList<int[]> currentTriangles = new ArrayList<>();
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
                            float[] normal = normals.get(triangle[0]);
                            if ((v1[1] * v2[2] - v1[2] * v2[1]) * normal[0] + 
                                (v1[2] * v2[0] - v1[0] * v2[2]) * normal[1] + 
                                (v1[0] * v2[1] - v1[1] * v2[0]) * normal[2] > 0) {
                                int tmp = triangle[1];
                                triangle[1] = triangle[2];
                                triangle[2] = tmp;
                            }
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
            rdims[i] =  (up[i] - low[i]) / down[i];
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
    
}
