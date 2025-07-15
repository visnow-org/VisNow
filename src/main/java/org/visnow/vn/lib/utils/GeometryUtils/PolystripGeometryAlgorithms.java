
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

package org.visnow.vn.lib.utils.GeometryUtils;

import static org.visnow.vn.lib.utils.GeometryUtils.SimpleGeometryAlgorithms.*;
import static java.lang.Math.*;
import java.util.Vector;
/**
 *
 * @author know
 */
public class PolystripGeometryAlgorithms
{
    /**
     * From a given polyline and an initial vector 
     * not collinear with the first polyline segment 
     * creates a sequence of repers alongside this polyline
     * @param polyline sequence of polyline node indices
     * @param coords field coordinates.; the polyline is determined 
     * by the polyline node indices
     * @param v initial vector
     * @return an array r of three vector fields along the polyline;
     * at each index i the vector r[0][3*i...3*i+3] is parallel to the 
     * polyline at the i-th node, r[1][3*i...3*i+3] comes from the parallel
     * translation of v alongr the polyline
     * r[k][3*i...3*i+3] are orthonormal, 
     */
    public static float[][] ribbonVects(int[] polyline, float[] coords, float[] v)
    {
        float[][] r = new float[3][3 * polyline.length];
        float[][] cr = reper(vect(3, coords, polyline[0], polyline[1]), v);
        float[] v0;
        System.arraycopy(cr[0], 0, r[0], 0, 3);
        System.arraycopy(cr[1], 0, r[1], 0, 3);
        System.arraycopy(cr[2], 0, r[2], 0, 3);
        for (int i = 1; i < polyline.length; i++) {
            try {
                v0 = i < polyline.length - 1 ? 
                     vect(3, coords, polyline[i - 1], polyline[i + 1]) :
                     vect(3, coords, polyline[i - 1], polyline[i]); 
            } catch (Exception e) {
                System.out.println("coords.length " + (coords.length / 3) + 
                                   " poly length "  + polyline.length + 
                                   "  i  " + i + 
                                   " polyline[i] "  + polyline[i]);
                v0 = new float[]{1, 0, 0}; 
            }
            float[] v1 = cr[1];
            cr = reper(v0, v1);
            System.arraycopy(cr[0], 0, r[0], 3 * i, 3);
            System.arraycopy(cr[1], 0, r[1], 3 * i, 3);
            System.arraycopy(cr[2], 0, r[2], 3 * i, 3);
        }
        return r;
    }
    
    /**
     * Creates a sequence of repers alongside this polyline
     * @param polyline sequence of polyline node indices
     * @param coords field coordinates.; the polyline is determined 
     * by the polyline node indices
     * @return an array r of three vector fields along the polyline;
     * at each index i the vector r[0][3*i...3*i+3] is parallel to the 
     * polyline at the i-th node, r[1][3*i...3*i+3] comes from the parallel
     * translation of a vector v orthogonal to the polyline
     * at its 0 node alongr the polyline
     * r[k][3*i...3*i+3] are orthonormal, 
     */
    public static float[][] ribbonVects(int[] polyline, float[] coords)
    {
        float[] v = vect(3, coords, polyline[0], polyline[1]);
        int k = 0;
        for (int i = 1; i < v.length; i++) 
            if (Math.abs(v[i]) > Math.abs(v[k]))
                k = i;
        float[] w = new float[3];
        w[(k + 1) % 3] = v[k];
        return ribbonVects(polyline, coords, w);
    }
    
    /**
     * From a given polyline and an initial vector 
     * not collinear with the first polyline segment 
     * creates a sequence of repers alongside this polyline
     * @param polyline coordinates
     * @param v initial vector
     * @return an array r of three vector fields along the polyline;
     * at each index i the vector r[0][3*i...3*i+3] is parallel to the 
     * polyline at the i-th node, r[1][3*i...3*i+3] comes from the parallel
     * translation of v alongr the polyline
     * r[k][3*i...3*i+3] are orthonormal, 
     */
    public static float[][] ribbonVects(float[] coords, float[] v)
    {
        int n = coords.length / 3;
        float[][] r = new float[3][coords.length];
        float[][] cr = reper(vect(3, coords, 0, 1), v);
        float[] v0;
        System.arraycopy(cr[0], 0, r[0], 0, 3);
        System.arraycopy(cr[1], 0, r[1], 0, 3);
        System.arraycopy(cr[2], 0, r[2], 0, 3);
        for (int i = 1; i < n; i++) {
            try {
                v0 = i <  n - 1 ? 
                     vect(3, coords, i - 1, i + 1) :
                     vect(3, coords, i - 1, i); 
            } catch (Exception e) {
                System.out.println("coords.length " + n + 
                                   "  i  " + i);
                v0 = new float[]{1, 0, 0}; 
            }
            float[] v1 = cr[1];
            cr = reper(v0, v1);
            System.arraycopy(cr[0], 0, r[0], 3 * i, 3);
            System.arraycopy(cr[1], 0, r[1], 3 * i, 3);
            System.arraycopy(cr[2], 0, r[2], 3 * i, 3);
        }
        return r;
    }
    
    public static float[][] ribbonVects(float[] coords)
    {
        float[] v = vect(3, coords, 0, 1);
        int k = 0;
        for (int i = 1; i < v.length; i++) 
            if (Math.abs(v[i]) > Math.abs(v[k]))
                k = i;
        float[] w = new float[3];
        w[(k + 1) % 3] = v[k];
        return ribbonVects(coords, w);
    }
    
    
    public static float[][] tubeGeometry(int[] polyline, float[] polylineCoords, 
                                         float[] radii, float scale, int resolution)
    {
        float[]   tubeCoords  = new float[3 * resolution * polyline.length];
        float[]   tubeNormals = new float[3 * resolution * polyline.length];
        float[][] ribbonVects = ribbonVects(polyline, polylineCoords);
        double dPhi = 2 * PI / resolution;
        float[] v = new float[3];
        float[] w = new float[3];
        float[] p = new float[3];
        int nslices = polyline.length;
//        if (polyline[0] == polyline[polyline.length - 1]) 
//              nslices = polyline.length - 1;
        for (int i = 0, l = 0; i < nslices; i++) {
            System.arraycopy(ribbonVects[1], 3 * i, v, 0, 3);
            System.arraycopy(ribbonVects[2], 3 * i, w, 0, 3);
            System.arraycopy(polylineCoords, 3 * polyline[i], p, 0, 3);
            float r = scale * radii[polyline[i]];
            for (int j = 0; j < resolution; j++) {
                float c = (float)(cos(j * dPhi));
                float s = (float)(sin(j * dPhi));
                for (int k = 0; k < 3; k++, l++) {
                    tubeCoords[l] =  p[k] + r * c * v[k] + r * s * w[k];
                    tubeNormals[l] =           -c * v[k] -     s * w[k];
                }
            }
        }
        return new float[][] {tubeCoords, tubeNormals} ;
    }
    
    public static float[][] tubeGeometry(Vector<int[]> polylines, float[] polylineCoords, 
                                         float[] radii, float scale, int resolution)
    {
        int nTubesVerts = 0;
        for (int[] polyline : polylines) 
            nTubesVerts += polyline.length * resolution;
        float[]   tubesCoords =  new float[3 * nTubesVerts];
        float[]   tubesNormals = new float[3 * nTubesVerts];
        int start = 0;
        for (int[] polyline : polylines) {
            float[][] tubeGeom = tubeGeometry(polyline, polylineCoords, radii, scale, resolution);
            System.arraycopy(tubeGeom[0], 0, tubesCoords,  start, tubeGeom[0].length);
            System.arraycopy(tubeGeom[1], 0, tubesNormals, start, tubeGeom[0].length);
            start += tubeGeom[0].length;
        }
        return new float[][] {tubesCoords, tubesNormals} ;
    }
    
    public static void addTubeStrip(int[] start, int resolution, int[] strips)
    {
        int startIndex = start[1];
        int startVert  = start[0];
        for (int i = 0; 
                 i <= resolution; 
                 i++, startIndex += 2) {
            strips[startIndex] =     start[0] + (i % resolution);
            strips[startIndex + 1] = startVert + (i % resolution) + resolution;
        }
        start[0] = startVert + resolution;
        start[1] = startIndex;
    }
    
    public static void addClosedTubeStrip(int[] start, int resolution, int[] strips)
    {
        int startIndex = start[1];
        int startVert  = start[0];
        for (int i = 0; 
                 i <= resolution; 
                 i++, startIndex += 2) {
            strips[startIndex] =     start[0] + (i % resolution);
            strips[startIndex + 1] = startVert + (i % resolution) + resolution;
        }
        start[0] = startVert + resolution;
        start[1] = startIndex;
    }
}
