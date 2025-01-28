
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

import static java.lang.Math.*;
/**
 *
 * @author know
 */
public class SimpleGeometryAlgorithms
{
    /**
     * euclidean distance
     * @param x first point
     * @param y second point
     * @return distance from x to y
     */
    public static float dist(float[] x, float[] y)
    {
        if (x == null || y == null || x.length != y.length)
            throw new IllegalArgumentException("bad dimensions of arguments");
        double d = 0;
        for (int i = 0; i < x.length; i++)
            d += (x[i] - y[i]) * (x[i] - y[i]);
        return (float)sqrt(d);
    }
    
    /**
     * vector y-x
     * @param x first point
     * @param y second point
     * @return vector from x to y
     */
    public static float[] vect(float[] x, float[] y)
    {
        float[] v = new float[x.length];
        for (int i = 0; i < v.length; i++) 
            v[i] = y[i] - x[i];
        return v;
    }
    
    /**
     * euclidean distance between two points encoded in a flat array
     * @param dim dimension of points
     * @param x flat array holding a collection of points 
     * @param k index of the first point
     * @param l index of the second point
     * @return distance between salected points
     */
    public static float dist(int dim, float[] x, int k, int l)
    {
        double d = 0;
        for (int i = 0; i < dim; i++)
            d += (x[dim * k + i] - x[dim * l + i]) * (x[dim * k + i] - x[dim * l + i]);
        return (float)sqrt(d);
    }
    
    /**
     * vector defined by two points encoded in a flat array
     * @param dim dimension of points
     * @param x flat array holding a collection of points 
     * @param k index of the first point
     * @param l index of the second point
     * @return vector defined by salected points
     */
    public static float[] vect(int dim, float[] x, int k, int l)
    {
        float[] v = new float[dim];
        for (int i = 0; i < dim; i++)
            v[i] = x[dim * l + i] - x[dim * k + i];
        return v;
    }
    
    /**
     * angle between two vectors
     * @param x first vector
     * @param y second vector
     * @return angle(in radians)
     */
    public static float angle(float[] x, float[] y)
    {
        float s = 0;
        for (int i = 0; i < y.length; i++)
            s += x[i] * y[i];
        return (float)acos(s / (norm(x) * norm(y)));
    }
    
    
    /**
     * angle between three points
     * @param x0 angle vertex point
     * @param x1 first angle point
     * @param x2 second angle point
     * @return angle(in radians)
     */
    public static float angle(float[] x0, float[] x1, float[] x2)
    {
        float[] x = new float[x0.length];
        float[] y = new float[x0.length];
        float s = 0;
        for (int i = 0; i < y.length; i++) {
            x[i] = x1[i] - x0[i];
            y[i] = x2[i] - x0[i];
            s += x[i] * y[i];
        }
        return (float)acos(s / (norm(x) * norm(y)));
    }
    
    /**
     * euclidean vector norm
     * @param v vector
     * @return norm of v
     */
    public static float norm(float[] v)
    {
        float r = 0;
        for (int i = 0; i < v.length; i++) 
            r += v[i] * v[i];
        return (float)Math.sqrt(r);
    }

    /**
     * normalize vector in place
     * @param v vector
     */
    public static void normalize(float[] v)
    {
        float r = norm(v);
        for (int i = 0; i < v.length; i++) 
            v[i] /= r;
    }
    
    /**
     * normalize vector
     * @param v vector
     * @return normalized v
     */
    public static float[] normalized(float[] v)
    {
        float r = norm(v);
        if (r < (float)1e-6)
            r = (float)1e-6;
        float[] w = new float[v.length];
        for (int i = 0; i < v.length; i++) 
            w[i] = v[i] / r;
        return w;
    }
    /**
     * Vector product of two 3d vectors
     * @param u first vector
     * @param v second vector
     * @param w preallocated 3d vector holding the result  u x v
     */
    public static void vectorPr(float[] u, float[] v, float[] w)
    {
        w[0] = u[1] * v[2] - u[2] * v[1];
        w[1] = u[2] * v[0] - u[0] * v[2];
        w[2] = u[0] * v[1] - u[1] * v[0];
    }
    
    /**
     * Vector product of two 3d vector
     * @param u first vector
     * @param v second vector
     * @return 3d vector product u x v
     */
    public static float[] vectorPr(float[] u, float[] v)
    {
        float[] w = new float[3];
        w[0] = u[1] * v[2] - u[2] * v[1];
        w[1] = u[2] * v[0] - u[0] * v[2];
        w[2] = u[0] * v[1] - u[1] * v[0];
        return w;
    }
    
    /**
     * Normalized vector product of two 3d vector
     * @param u first vector
     * @param v second vector
     * @param w  preallocated 3d vector holding the result  (u x v)/||(u x v)||
     */
    public static void normVectorPr(float[] u, float[] v, float[] w)
    {
        vectorPr(u, v, w);
        normalize(w);
    }
    
    /**
     * Normalized vector product of two 3d vector
     * @param u first vector
     * @param v second vector
     * @return (u x v)/||(u x v)||
     */
    public static float[] normVectorPr(float[] u, float[] v)
    {
        return  normalized(vectorPr(u, v));
    }
    
    public static float[] rotateVector(float[] u, float alpha) 
    {
        float[] tu = new float[u.length];
        float c = (float)cos(alpha);
        float s = (float)sin(alpha);
        tu[0] = c * u[0] - s * u[1];
        tu[1] = s * u[0] + c * u[1];
        return tu;
    }
    
    public static float[] vect(float r, float phi)
    {
        return new float[] {r * (float)cos(phi), r * (float)sin(phi)};
    }
    /**
     * creates a vector from its radial coordinates
     * @param r    length
     * @param phi  latitude
     * @param psi  longitude
     * @return     vector in euclidean coordinates
     */
    public static float[] vect(float r, float phi, float psi)
    {
        return new float[] {(float)(r * cos(phi) * cos(psi)), 
                            (float)(r * cos(phi) * sin(psi)), 
                            (float)(r * sin(phi))};
    }
    
    /**
     * creates a set of three ortonormal, positively oriented vectors 
     * @param v0 first defining vector
     * @param v1 second defining vector
     * @return r[0] - normalized v0, r[1] - v1 othogonalized to v0 and normalized, r[2] = w[0] * w[1]
      */
    public static float[][] reper(float[] v0, float[] v1)
    {
        float[][] r = new float[3][];
        r[0] = normalized(v0);
        r[2] = normVectorPr(v0, v1);
        r[1] = normVectorPr(r[2], r[0]);
        return r;
    }
    
    /**
     * returns dihedral angle at four points (zero if all points are complanar
     * @param p first point
     * @param q second point
     * @param r third point
     * @param s fourth point
     * @return angle between p x q and r x s
     */
    public static float dihedral(float[] p, float[] q, float[] r, float[] s)
    {
        float[] v = vectorPr(vect(q, p), vect(q, r));
        float[] w = vectorPr(vect(q, r), vect(r, s));
        return angle(v, w);
    }
    
    public static float dihedral(float[] x, int p, int q, int r, int s)
    {
        float[] v = vectorPr(vect(3, x, q, p), vect(3, x, q, r));
        float[] w = vectorPr(vect(3, x, q, r), vect(3, x, r, s));
        return angle(v, w);
    }
    
    /**
     * for a sequence of 3d points it returns cummulative lengths of sub-polylines
     * @param coords coordinates of a sequence of 3d points (must be at least of length 6 and length % 3 must be 0
     * @return an array starting with zero and containing cummulative sums of subsequent segments lengths
     */
    public static float[] lengths(float[] coords)
    {
        if (coords == null || coords.length < 6 || coords.length % 3 != 0)
            return null;
        float l = 0;
        float[] d = new float[coords.length / 3];
        for (int i = 3; i < coords.length; i += 3) {
            l += (float)Math.sqrt((coords[i] -     coords[i - 3]) * (coords[i] -     coords[i - 3]) +
                                  (coords[i + 1] - coords[i - 2]) * (coords[i + 1] - coords[i - 2]) +
                                  (coords[i + 2] - coords[i - 1]) * (coords[i + 2] - coords[i - 1]));
            d[i / 3] = l;
        }
        return d;
    }
    
}
