
//<editor-fold defaultstate="collapsed" desc=" license ">
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
//</editor-fold>


package org.visnow.vn.lib.basic.mappers.Skeletonizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Vector;
import java.util.concurrent.ArrayBlockingQueue;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.gui.events.FloatValueModificationEvent;
import org.visnow.vn.gui.events.FloatValueModificationListener;
import org.visnow.vn.lib.utils.FastIntQueue;
import org.visnow.vn.lib.utils.events.MessagedChangeEvent;
import org.visnow.vn.lib.utils.numeric.SGapproximation.PolynomialApproximation;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jlargearrays.ShortLargeArray;
import org.visnow.jscic.PointField;
import org.visnow.vn.lib.basic.utilities.Clipboard.Clipboard;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
abstract public class SkeletonCompute
{
    
    protected class Node
    {
        public final int n;
        public final float d;

        public Node(int n, float d)
        {
            this.n = n;
            this.d = d;
        }
    }
    
    protected class StationaryPoint implements Comparable
    {
        public final int[] point0;
        public final int[] point1;
        public final float val;

        public StationaryPoint(int[] point0, int[] point1, float val)
        {
            this.point0 = point0;
            this.point1 = point1;
            this.val = val;
        }

        public int getNode()
        {
            int n = 0;
            for (int i = point0.length - 1; i >= 0 ; i--) 
                n = n * dims[i] + point0[i];
            return n;
        }

        @Override
        public int compareTo(Object o)
        {
            if (!(o instanceof StationaryPoint))
               throw new UnsupportedOperationException("cannot compare to " + o);
            StationaryPoint pt = (StationaryPoint)o;
            return pt.val < val ? -1 : pt.val > val ? 1 : 0;
        }
        
    }
    
    protected class Line
    {
        float[] coords;
        int endPoint;

        public Line(float[] coords, int endPoint)
        {
            this.coords = coords;
            this.endPoint = endPoint;
        }
    }

    protected static final int MAXPOLY = 500000;
    protected static final int BIGVAL = Short.MAX_VALUE;
    //neighboors distances approximated to int values for calculating distances 
    //within areas (3 * sqrt(2) ~ 4, 3 * sqrt(3) ~ 5) - general for 2d and 3d areas
    protected static final int[][] dists
        = {{4, 3, 4,
            3,    3,
            4, 3, 4},
           {5, 4, 5, 4, 3, 4, 5, 4, 5,
            4, 3, 4, 3,    3, 4, 3, 4,
            5, 4, 5, 4, 3, 4, 5, 4, 5}};
    // vectors from a point to a neighbor point - general for 2d and 3d areas
    protected static final short[][][] pDirs
        = {{{-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},          { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}},
           {{-1, -1, -1}, {-1, -1, 0}, {-1, -1, 1},
            {-1,  0, -1}, {-1,  0, 0}, {-1,  0, 1},
            {-1,  1, -1}, {-1,  1, 0}, {-1,  1, 1}},
           {{ 0, -1, -1}, { 0, -1, 0}, { 0, -1, 1},
            { 0,  0, -1},              { 0,  0, 1},
            { 0,  1, -1}, { 0,  1, 0}, { 0,  1, 1}},
           {{ 1, -1, -1}, { 1, -1, 0}, { 1, -1, 1},
            { 1,  0, -1}, { 1,  0, 0}, { 1,  0, 1},
            { 1,  1, -1}, { 1,  1, 0}, { 1,  1, 1}}};
    // when fielddimensions are known, neighbor data are selected or calculated
    protected int nNeighb;               // number of immediate neighbors of a node in 2d or 3d
    protected int[] dist = null;         // approx. distances to neighbors 
    protected int[] off = null;          // offsets of neighbor indices relative to the node
    protected short[][] pDir = null;     // vect(neighnor - node)

    protected RegularField inField = null;
    protected int[] dims = null;           // inField dimensions
    protected int ndata = 0;               // number of inField nodes (currently, only fields < 2^30 nodes can be processed
    protected int nSpace = 0;
    protected LogicLargeArray mask = null; // optional inField mask
    protected DataArray inData = null;     // infield component defining skeletonized area
    protected SkeletonizerParams params = null;
    protected float threshold = 127;       // value defining skeletonized area: 
    protected boolean above = true;        // if true, skeletonizing set A = {x:inData(x) > threshold), 
                                           // otherwise A = {x:inData(x) < threshold)
    protected int minLength = 20;

    protected byte[] bData = null;         // initial area mask with margin of width 1 removed
    
    protected short[] boundaryDistance = null;  // approximate distance from an area node to the area boundary
    protected ArrayList<int[]> centerPoints = new ArrayList<>();
    protected int[] centres = new int[MAXPOLY];
    protected int nCenterPoints = 0;
    protected short[] radii = new short[MAXPOLY];

    protected float[] skeletonDistance = null;
    protected short[] parentDir =        null;
    
    protected Vector<StationaryPoint> endPoints = new Vector<>();
    protected Vector<StationaryPoint> saddles = new Vector<>();
    protected StationaryPoint[] selEndPoints;
    protected StationaryPoint[] selSaddles;
    protected int nSaddlePoints;
    
    protected int nEndPoints = 0;
    
    protected int[] startpts = null;
    protected int[] parentNode = null;
    
    protected int[][] nNodes = null;
    protected int[][] endNodes = null;
    protected int[][] endSegments = null;

    protected int nNode = 0;
    
    protected float[][][] coords = null;
    protected short[][][] radiiData = null;
    protected float[] distData = null;
    protected int nThreads = org.visnow.vn.system.main.VisNow.availableProcessors();
    protected String message = null;

    protected FastIntQueue nodeQueue = new FastIntQueue();

    
    public SkeletonCompute()
    {
    }

    abstract protected void clearOutDMargins();

    abstract protected void setBoundaryData(int cSet);

    abstract protected void setBoundaryData();


    public final void setInField(RegularField inField)
    {
        this.inField = inField;
        dims = inField.getDims();
        nSpace = dims.length;
        dist = dists[nSpace - 2];
        pDir = pDirs[nSpace - 2];
        nNeighb = dist.length;
        off = inField.getFullNeighbOffsets();
        inData = inField.getComponent(params.getComponent());
        mask = inField.getCurrentMask();
        ndata = (int)inField.getNNodes();
        bData =            new byte[ndata];
        boundaryDistance = new short[ndata];
        skeletonDistance = new float[ndata]; //map of 3/4/5 distances from innermost points weighted by inverse distance from boundary
        parentDir =        new short[nSpace * ndata];
    }
    
    int nBack = 0, nNorm = 0, nBdry = 0, nReg = 0;
    
    public void updateSkeleton()
    {
        threshold = params.getThreshold();
        above = params.isAbove();
        nNode = 0;
        parentNode = new int[ndata];
        Arrays.fill(parentNode, -1);
        
        if (params.isSegmented()) {
            int nSets = params.getNSets() - 2;
            nNodes = new int[nSets][];
            endSegments = new int[nSets][];
            endNodes = new int[nSets][];
            coords = new float[nSets][][];
            for (int nSet = 0; nSet < nSets; nSet++) {
                init();
                fireActivityChanged("finding boundary of the subarea " + nSet);
                setBoundaryData(nSet + 2);
                fireActivityChanged("creating skeleton lines in the subarea " + nSet);
                updateSkeletonPart(nSet);
            }
        } else {
            init();
            nNodes = new int[1][];
            endSegments = new int[1][];
            endNodes = new int[1][];
            coords = new float[1][][];
            fireActivityChanged("finding boundary of the area");
            setBoundaryData();
            fireActivityChanged("creating skeleton lines");
            updateSkeletonPart(0);
        }
        System.out.println("" + nBack + " backstep ends, " + nBdry + " running out, " +
                                nNorm + " stopping, " + nReg + " ending at earlier lines");
        float[] endCoords = new float[3 * endCrds.size()];
        int[] endType = new int[endCrds.size()];
        for (int i = 0; i < endType.length; i++) {
            endType[i] = endTypes.get(i);
            System.arraycopy(endCrds.get(i), 0, endCoords, 3 * i, dims.length);
        }
        Clipboard.add("crds", endCoords, true);
        Clipboard.add("types", endType);
        createResults();
    }
    
    protected void init()
    {
        Arrays.fill(boundaryDistance, (short) 0);
        nodeQueue.reset();
        centres = new int[MAXPOLY];
        radii = new short[MAXPOLY];
    }
    
    protected void updateSkeletonPart(int part)
    {
        createBoundaryDistanceMap();
        fireActivityChanged("finding center points");
        findCenterPoints();
        System.out.println("" + nCenterPoints + " candidates for centre points found");
        createCentreDistanceMaps();
        computeSaddlePoints();
        System.out.println("" + nSaddlePoints + " candidates for closed lines found");
        computeEndPoints();
        System.out.println("" + selEndPoints.length + " end points found");
        nEndPoints = selEndPoints.length;
        nNodes[part] = new int[nSaddlePoints + nEndPoints];
        coords[part] = new float[nSaddlePoints + nEndPoints][];
        endNodes[part] = new int[nSaddlePoints + nEndPoints];
        endSegments[part] = new int[nSaddlePoints + nEndPoints];
        
        int nlines = 0;
        if (nSaddlePoints > 0)
            for (StationaryPoint saddle : selSaddles) {
                Line line = createSaddleLine(saddle);
                if (line == null)
                    continue;
                updateLineNeighborhood(line);
                nNodes[part][nlines] = line.coords.length / dims.length;
                coords[part][nlines] = line.coords;
                int endNode = line.endPoint;
                for (int j = 0; j < nlines; j++)
                    if (endNode >= nNodes[part][j])
                        endNode -= nNodes[part][j];
                    else {
                        endNodes[part][nlines] = endNode;
                        endSegments[part][nlines] = j;
                        break;
                    }
                nlines += 1;
            }
        for (StationaryPoint selEndPoint : selEndPoints) {
            float[] startpt = new float[nSpace];
            int[] pt = selEndPoint.point0;
            for (int i = 0; i < startpt.length; i++)
                 startpt[i] = pt[i];
            boolean inside = true;
            for (int j = 0; j < dims.length; j++)
                if (startpt[j] == 0 || startpt[j] == dims[j] - 1)
                    inside = false;
            int k = selEndPoint.getNode();
            if (inside) {
                int k0 = -1;
                float cmin = skeletonDistance[k];
                for (int j = 0; j < nNeighb; j++) {
                    int l = k + off[j];
                    if (skeletonDistance[l] != 0 && skeletonDistance[l] < cmin) {
                        k0 = l;
                        cmin = skeletonDistance[l];
                    }
                }
                if (k0 > -1) {
                    for (int j = 0; j < dims.length; j++) {
                        startpt[j] = k0 % dims[j];
                        k0 /= dims[j];
                    }
                }
            }
            Line line = createLine(startpt, params.getMinSegLen());
            if (line == null) 
                continue;
            updateLineNeighborhood(line);
            nNodes[part][nlines] = line.coords.length / dims.length;
            coords[part][nlines] = line.coords;
            int endNode = line.endPoint;
            for (int j = 0; j < nlines; j++)
                if (endNode >= nNodes[part][j])
                    endNode -= nNodes[part][j];
                else {
                    endNodes[part][nlines] = endNode;
                    endSegments[part][nlines] = j;
                    break;
                }
            nlines += 1;
        }
        System.out.println("" + nlines + " lines found");
    }
    
    protected void createBoundaryDistanceMap()
    {
        //   creation of the map of distances of th inside points from the boundary in 3-4-5 metric
        //   outd[i]=0 if i outside segmented area
        //   outd[i]>0 if i inside segmented area  and not in queue
        //   outd[i]<0 if i outside segmented area and in queue
        //   |outd[i]| is current val of distance from boundary +1
        //   to avoid subtle cases distinction, 1-voxel wide margin is marked as "outside"

        fireActivityChanged("<html>creating map of <p>distance from boundary");
        centerPoints = new ArrayList<>();
        for (int step = 0; !nodeQueue.isEmpty(); step++) {
            if (step % 100 == 0)
                fireStatusChanged(.1f + (.01f * step) / ndata);
            int k = nodeQueue.get();
            if (boundaryDistance[k] < 0) { // modify distance according to nearest neighbors
                boundaryDistance[k] = (short) (-boundaryDistance[k]);
                for (int j = 0; j < nNeighb; j++) {
                    int k1 = k + off[j];
                    if (boundaryDistance[k1] == 0)
                        continue;
                    int boundDist1 = boundaryDistance[k] + dist[j];
                    if (abs(boundaryDistance[k1]) > boundDist1) {
                        if (boundaryDistance[k1] > 0) // k1 not in queue
                            nodeQueue.insert(k1);
                        boundaryDistance[k1] = (short) (-boundDist1);
                    }
                }
                boolean isCenter = true;  // check if the point is a local maximum
                for (int j = 0; j < nNeighb; j++) {
                    int k1 = k + off[j];
                    if (boundaryDistance[k1] == 0)
                        continue; 
                    if (boundaryDistance[k1] < 0 || boundaryDistance[k1] > boundaryDistance[k]) {
                        isCenter = false;
                        break;
                    }
                }
                if (isCenter)
                   centerPoints.add(new int[] {k,boundaryDistance[k]});
            }
        }
    }
    
    protected void findCenterPoints()
    {
        for (int k = 0; k < ndata; k++) 
            if (boundaryDistance[k] > 1)  {
                boolean isCenter = true;  // check if the point is a local maximum
                for (int j = 0; j < nNeighb; j++) {
                    int k1 = k + off[j];
                    if (boundaryDistance[k1] == 0)
                        continue; 
                    if (boundaryDistance[k1] < 0 || boundaryDistance[k1] > boundaryDistance[k]) {
                        isCenter = false;
                        break;
                    }
                }
                if (isCenter)
                   centerPoints.add(new int[] {k,boundaryDistance[k]});
            }
        centerPoints.sort((int[] a, int[] b) -> a[1] < b[1] ? 1 : a[1] == b[1] ? 0 : -1);
        nCenterPoints = centerPoints.size();
        for (int i = 0; i < nCenterPoints; i++) {
            centres[i] = centerPoints.get(i)[0];
            radii[i] = (short)centerPoints.get(i)[1];
        }
    }

    protected void createCentreDistanceMaps()
    {
        fireActivityChanged("<html>finding innermost points <p>in connected components and <p>creating maps of distances from innermost point");

        for (int i = 0; i < ndata; i++) 
            skeletonDistance[i] = boundaryDistance[i] == 0 ? 0 : Float.MAX_VALUE;
        nEndPoints = 0;
        int initNode;
        int comp = 0;
        Queue<Node> front = new PriorityQueue<>
                ((Node a, Node b) -> a.d < b.d ? 1 : a.d > b.d ? -1 : 0);
        for (int[] centerPoint : centerPoints) {
            initNode = centerPoint[0];
            if (skeletonDistance[initNode] != Float.MAX_VALUE)
                continue;
            // setting parent nodes for neighbourhood of the center
            for (int i = 0; i < nNeighb; i++) {
                int k = initNode + off[i];
                if (boundaryDistance[k] == 0)
                    continue;
                parentNode[k] = nNode;
                for (int j = 0; j < centerPoint.length; j++) {
                    int l = initNode + off[j];
                    if (boundaryDistance[l] == 0)
                        continue;
                    parentNode[l] = nNode;
                }
            }
            skeletonDistance[initNode] = -1;
            front.add(new Node(initNode, 1));
            while (!front.isEmpty()) {
                Node node = front.poll();
                int k = node.n;
                if (k < 0 || k >= ndata)
                    continue;
                if (skeletonDistance[k] < 0) {
                    skeletonDistance[k] = -skeletonDistance[k];
                    for (int j = 0; j < nNeighb; j++) {
                        int k1 = k + off[j];
                        if (boundaryDistance[k1] == 0)
                            continue;
                        float newV = skeletonDistance[k] + 
                                        (10f * dist[j]) / (10f + boundaryDistance[k] + boundaryDistance[k1]);
                        float v = abs(skeletonDistance[k1]);

                        if (v > newV) {
                            if (v > 0) // k1 not in queue
                                front.add(new Node(k1, -newV));
                            skeletonDistance[k1] = -newV; // k1 was already or is added to queue
                            dir(k, k1);
                        }
                    }
                }
            }
        }
        for (int i = 0; i < ndata; i++) 
            if (boundaryDistance[i] == 0)
                skeletonDistance[i] = 0;
        fireActivityChanged(String.format("<html>Found %d outermost points in %d connected components<p>finding skeleton lines", nEndPoints, comp));
    }
    
    protected void dir(int k, int l)
    {
        int kk = k;
        int ll = l;
        for (int i = 0; i < nSpace; i++) {
            parentDir[nSpace * l + i] = (short)(kk % dims[i] - ll % dims[i]);
            kk /= dims[i];
            ll /= dims[i];
        }
    }
    
    protected int isOpposite(int k, int l)
    {
        int s = 0, nk = 0, nl = 0;
        for (int i = 0; i < nSpace; i++) {
            s +=  parentDir[nSpace * k + i] * parentDir[nSpace * l + i];
            nk += parentDir[nSpace * k + i] * parentDir[nSpace * k + i];
            nl += parentDir[nSpace * l + i] * parentDir[nSpace * l + i];
        }
        return s / Math.sqrt(nk * nl) < -.9 ? l : -1;
    }
    
    protected int isSaddle(int k)
    {
        if (boundaryDistance[k] <= 0)
            return -1;
        for (int i = 0; i < off.length; i++) {
            int l = k + off[i];
            if (boundaryDistance[k + off[i]] > 0 && isOpposite(k, l) >= 0)
                return l;
        }
        return -1;
    }
    
    protected boolean isEndPoint(int k)
    {
        if (boundaryDistance[k] <= 0)
            return false;
        for (int i = 0; i < off.length; i++)
            if (boundaryDistance[k + off[i]] > 0 && 
                skeletonDistance[k + off[i]] > skeletonDistance[k])
                return false;
        return true;
    }

    protected void updateLineNeighborhood(Line line)
    {
        int lineLength = line.coords.length / nSpace;
        float[] p = new float[nSpace];
        int[] ind = new int[nSpace];
        for (int i = 0; i < lineLength; i++) {
            System.arraycopy(line.coords, nSpace * i, p, 0, nSpace);
            for (int j = 0; j < nSpace; j++)
                ind[j] = (int) (p[j] + .5);
            int l0 = max(ind[0] - 2, 0);
            int u0 = min(ind[0] + 3, dims[0]);
            int l1 = max(ind[1] - 2, 0);
            int u1 = min(ind[1] + 3, dims[1]);
            if (nSpace == 2) {
                for (int j0 = l0; j0 < u0; j0++)
                    for (int j1 = l1; j1 < u1; j1++)
                        if ((j0 - p[0]) * (j0 - p[0]) + (j1 - p[1]) * (j1 - p[1]) < 8 &&
                            parentNode[j1 * dims[0] + j0] == -1)
                            parentNode[j1 * dims[0] + j0] = nNode;
            } else {
                int l2 = max(ind[2] - 2, 0);
                int u2 = min(ind[2] + 3, dims[2]);
                for (int j0 = l0; j0 < u0; j0++)
                    for (int j1 = l1; j1 < u1; j1++)
                        for (int j2 = l2; j2 < u2; j2++)
                            if ((j0 - p[0]) * (j0 - p[0]) + (j1 - p[1]) * (j1 - p[1]) + (j2 - p[2]) * (j2 - p[2]) < 12 &&
                                parentNode[(j2 * dims[1] + j1) * dims[0] + j0] == -1)
                                parentNode[(j2 * dims[1] + j1) * dims[0] + j0] = nNode;
            }
            nNode += 1;
        }
    }

    private StationaryPoint[] selectRepresentative(Vector<StationaryPoint> points) 
    {
        Vector<StationaryPoint> selPts = new Vector<>();
        if (points.isEmpty())
            return null;
        int[] used = new int[points.size()];
        Arrays.fill(used, 0);
        while (true) {
            int start = -1;
            for (int i = 0; i < used.length; i++) 
                if (used[i] == 0) {
                    start = i;
                    break;
                }
            if (start == -1)
                break;
            used[start] = 1;
            Queue<StationaryPoint> spQueue = new ArrayBlockingQueue<>(points.size());
            Vector<StationaryPoint> cluster = new Vector<>();
            StationaryPoint spt = points.get(start);
            spQueue.add(spt);
            cluster.add(spt);
            while (!spQueue.isEmpty()) {
                StationaryPoint qpt = spQueue.poll();
                for (int i = 0; i < used.length; i++) {
                    if (used[i] > 0)
                        continue;
                    int[] pt = points.get(i).point0;
                    boolean isNbh = true;
                    for (int j = 0; j < pt.length; j++)
                        if (Math.abs(qpt.point0[j] - pt[j]) > 10)
                            isNbh = false;
                    if (!isNbh)
                        continue;
                    spQueue.add(points.get(i));
                    cluster.add(points.get(i));
                    used[i] = 1;
                }
            }
            used[start] = 2;
            Collections.sort(cluster);
            selPts.add(cluster.get(0));
        }
        StationaryPoint[] selPoints = new StationaryPoint[selPts.size()];
        selPts.toArray(selPoints);
        return selPoints;
    }
    
    private void computeEndPoints()
    {
        endPoints = new Vector<>();
        for (int k = 0; k < ndata; k++) {
            if (skeletonDistance[k] > 0 && isEndPoint(k)) {
                int[] point = new int[nSpace];
                int kk = k;
                for (int i = 0; i < nSpace; i++) {
                    point[i] = kk % dims[i];
                    kk /= dims[i];
                }
                endPoints.add(new StationaryPoint(point, point, skeletonDistance[k]));
            }
        }
        System.out.println("" + endPoints.size() + " candidates for end points found");
        selEndPoints = selectRepresentative(endPoints);
        Arrays.sort(selEndPoints);
        nEndPoints = selEndPoints.length;
    }
    
    private void computeSaddlePoints()
    {
        int nDims = dims.length;
        saddles.clear();
        for (int k = 0; k < ndata; k++) {
            if (skeletonDistance[k] <= 0)
                continue;
            int l = isSaddle(k);
            if (l >= 0) {
                int[] point0 = new int[nDims];
                int[] point1 = new int[nDims];
                int kk = k, ll = l;
                for (int i = 0; i < nDims; i++) {
                    point0[i] = kk % dims[i];
                    kk /= dims[i];
                    point1[i] = ll % dims[i];
                    ll /= dims[i];
                }
                saddles.add(new StationaryPoint(point0, point1, skeletonDistance[k]));
            }
        }
        System.out.println("" + saddles.size() + " candidates for saddles found");
        selSaddles = selectRepresentative(saddles);
        nSaddlePoints = selSaddles.length;
        System.out.println("" + selSaddles.length + " saddle points found");
    }
    
    Vector<float[]> endCrds = new Vector<>();
    Vector<Integer> endTypes = new Vector<>();
     
    protected Line createLine(float[] startPoint, int minLength)
    {
        int len = Integer.MAX_VALUE;
        int endPt = -1;
        Vector<float[]> tmppts = new Vector<>();
        float[] v = new float[nSpace];
        float[] v0 = {0, 0, 0};
        float[] p = new float[nSpace];
        int[] ind = new int[nSpace];
        tmppts.add(startPoint);
        System.arraycopy(startPoint, 0, p, 0, nSpace);
        boolean end = false;
        int step = 0;
        while (!end) {
            step += 1;
            float[] coeffs = PolynomialApproximation.coeffs(skeletonDistance, null, dims, p, 1, 1.f, 2);
            if (coeffs == null) 
                break;
            System.arraycopy(coeffs, 1, v, 0, nSpace);
            float d = 0;
            for (int i = 0; i < nSpace; i++)
                d += v[i] * v[i];
            float norm = (float) sqrt(d);
            if (norm < 1e-10 || norm > 1e10) {
                nNorm += 1;
                endCrds.add(p);
                endTypes.add(1);
                break;
            }
            d = 0;
            for (int i = 0; i < nSpace; i++) {
                v[i] /= norm;
                d += v[i] * v0[i];
            }
            if (d < 0) {       // skeleton line turning back - it is the end of the skeleton line{
                nBack += 1;
                endCrds.add(p);
                endTypes.add(2);
                break;
            }
            float[] pOld = p;
            p = new float[nSpace];
            System.arraycopy(v, 0, v0, 0, nSpace);
            end = false;
            int node = 0;
            for (int i = nSpace - 1; i >= 0; i--) { // check if line ends at the field boundary
                p[i] = pOld[i] - v[i];
                ind[i] = (int) (p[i] + .5);
                if (ind[i] < 0 || ind[i] >= dims[i] - 1)
                    end = true;
                node = node * dims[i] + ind[i];
            }
            if (end) {      // skeleton line ends at the field boundary
                endCrds.add(p);
                endTypes.add(0);
                nBdry += 1;
                break;
            }
            tmppts.add(p);
            if (parentNode[node] >= 0)               // last point near some earlier line - joining
            {
                endPt = parentNode[node];
                endCrds.add(p);
                endTypes.add(3);
                nReg += 1;
                len = 3;
            }
            len -= 1;
            if (len == 0)
                break;
        }
//        if (startPoint.length > 2)
//            System.out.printf("startPoint [%8.3f %8.3f %8.3f] %d steps %d min%n ",
//                              startPoint[0], startPoint[1], startPoint[2], step , minLength);
//        else
//            System.out.printf("startPoint [%8.3f %8.3f] %d steps %d min%n ",
//                              startPoint[0], startPoint[1], step, minLength );
        if (step < minLength)
            return null;
        float[] pts = new float[nSpace * tmppts.size()];
        for (int i = 0; i < tmppts.size(); i++) 
            System.arraycopy(tmppts.get(i), 0, pts, i * nSpace, nSpace);
        return new Line(pts, endPt);
    }
    
    protected void createResults()
    {
        float[] x;
        radiiData = new short[coords.length][][];
        for (int iSet = 0; iSet < coords.length; iSet++) {
            radiiData[iSet] = new short[coords[iSet].length][];
            for (int iLine = 0; iLine < coords[iSet].length; iLine++) {
                float[] cCoords = coords[iSet][iLine];
                if (cCoords == null)
                    continue;
                int n = cCoords.length / nSpace;
                radiiData[iSet][iLine] = new short[n];
                float[] tCoords = cCoords;
                if (nSpace == 2)
                    tCoords = new float[3 * n];
                for (int i = 0; i < n; i++) {
                    if (nSpace == 2) {
                        x = inField.getGridCoords(cCoords[2 * i], cCoords[2 * i + 1]);
                        radiiData[iSet][iLine][i] = inField.getInterpolatedData(new ShortLargeArray(boundaryDistance), cCoords[2 * i], cCoords[2 * i + 1], 0)[0];
                    } else {
                        x = inField.getGridCoords(cCoords[3 * i], cCoords[3 * i + 1], cCoords[3 * i + 2]);
                        radiiData[iSet][iLine][i] = inField.getInterpolatedData(new ShortLargeArray(boundaryDistance), cCoords[3 * i], cCoords[3 * i + 1], cCoords[3 * i + 2])[0];
                    }
                    System.arraycopy(x, 0, tCoords, 3 * i, x.length);
                }
                coords[iSet][iLine] = tCoords;
            }
        }
    }

    protected transient FloatValueModificationListener statusListener = null;

    public void addFloatValueModificationListener(FloatValueModificationListener listener)
    {
        if (statusListener == null)
            this.statusListener = listener;
        else
            System.out.println("" + this + ": only one status listener can be added");
    }

    public void clearFloatValueModificationListener()
    {
        statusListener = null;
    }

    protected void fireStatusChanged(float status)
    {
        FloatValueModificationEvent e = new FloatValueModificationEvent(this, status, true);
        if (statusListener != null)
            statusListener.floatValueChanged(e);
    }

    protected transient ChangeListener activityListener = null;

    public void addActivityListener(ChangeListener listener)
    {
        if (activityListener == null)
            activityListener = listener;
        else
            System.out.println("" + this + ": only one activity listener can be added");
    }

    public void clearActivityListener()
    {
        activityListener = null;
    }

    protected void fireActivityChanged(String msg)
    {
        message = msg;
        MessagedChangeEvent e = new MessagedChangeEvent(this, msg);
        if (activityListener != null)
            activityListener.stateChanged(e);
    }

    /**
     * Get the value of radiiData
     *
     * @return the value of radiiData
     */
    public short[][][] getRadiiData()
    {
        return radiiData;
    }

    /**
     * Get the value of coords
     *
     * @return the value of coords
     */
    public float[][][] getCoords()
    {
        return coords;
    }

    public float[] getDistData()
    {
        return distData;
    }

    /**
     * Get the value of nNodes
     *
     * @return the value of nNodes
     */
    public int[][] getNNodes()
    {
        return nNodes;
    }


    public short[] getOutd()
    {
        return boundaryDistance;
    }

    
    public float[] getOutd2()
    {
        return skeletonDistance;
    }
    private Line createSaddleLine(StationaryPoint saddle)
    {
        int nDim = dims.length;
        float[] start0 = new float[nDim];
        float[] start1 = new float[nDim];
        for (int i = 0; i < nDim; i++) {
            start0[i] = saddle.point0[i];
            start1[i] = saddle.point1[i];
        }
        Line l0 = createLine(start0, 1);
        Line l1 = createLine(start1, 1);
        if (l0 == null)
            return l1;
        if (l1 == null)
            return l0;
        float[] crds = new float[l0.coords.length + l1.coords.length];
        int ll0 = l0.coords.length / nDim;
        for (int i = 0; i < ll0; i++) 
            System.arraycopy(l0.coords, nDim * (ll0 - 1 - i), crds, nDim * i,nDim );
        System.arraycopy(l1.coords, 0, crds, nDim * ll0, l1.coords.length);
        Line l = new Line(crds, l1.endPoint);
        return l;
    }


    public int[][] getEndNodes()
    {
        return endNodes;
    }

    public int[][] getEndSegments()
    {
        return endSegments;
    }

    public int[] getParent()
    {
        return parentNode;
    }

    public short[] getParentDir()
    {
        return parentDir;
    }
    /**
     * Get the value of message
     *
     * @return the value of message
     */
    public String getMessage()
    {
        return message;
    }

    private float[] getCoords(int[] p, float[][] aff) 
    {
        float[] x = new float[3];
        System.arraycopy(aff[3], 0, x, 0, 3);
        for (int j = 0; j < nSpace; j++) 
            for (int k = 0; k < 3; k++)
                x[k] += aff[j][k] * p[j];
        return x;
    }
    
    public PointField getStationaryPoints()
    {
        int nStat = saddles.size() + selSaddles.length + endPoints.size() + selEndPoints.length;
        float[] crds = new float[3 * nStat];
        byte[] type    = new byte[nStat];
        float[][] aff = inField.getAffine();
        int l = 0;
        for (StationaryPoint saddle : saddles) {
            System.arraycopy(getCoords(saddle.point0, aff), 0, crds, 3 * l , 3);
            type[l] = 2;
            l += 1;
        }
        for (int i = 0; i < selSaddles.length; i++, l++) {
            System.arraycopy(getCoords(selSaddles[i].point0, aff), 0, crds, 3 * l , 3);
            type[l] = 4;
        }
        for (StationaryPoint endPoint : endPoints) {
            System.arraycopy(getCoords(endPoint.point0, aff), 0, crds, 3 * l , 3);
            type[l] = 1;
            l += 1;
        }
        for (int i = 0; i < selEndPoints.length; i++, l++) {
            System.arraycopy(getCoords(selEndPoints[i].point0, aff), 0, crds, 3 * l , 3);
            type[l] = 3;
        }
        PointField ptField = new PointField(nStat);
        ptField.setCurrentCoords(new FloatLargeArray(crds));
        ptField.addComponent(DataArray.create(type, 1, "point type"));
        return ptField;
    }
    
}
