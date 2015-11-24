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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.basic.mappers.Isosurface;

/*
 *Isosurface.java
 *
 *Created on August 14, 2004, 2:06 PM
 */
import java.util.ArrayList;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.lib.utils.isosurface.AddEdges;
import pl.edu.icm.visnow.lib.utils.isosurface.IsoEdges;
import pl.edu.icm.visnow.lib.utils.isosurface.IsoTriangles;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class RegularFieldIsosurface extends IsosurfaceEngine
{

    private static final int[][][][] ie = IsoTriangles.ie;
    private static final int[][][][] ig = IsoEdges.ig;
    private static final int[][][][][] iaddg
        = {
            AddEdges.ig0, AddEdges.ig1, AddEdges.ig2
        };
    private static final int CHUNK_SIZE = 100000;
    private final RegularField in;

    /**
     * Creates a new instance of Isosurface
     */
    public RegularFieldIsosurface(RegularField in)
    {
        this.in = in;
    }

    /**
     * Creates isosurface of a data component of a RegularField in at threshold value thr
     * and interpolates selected data components on the surface/line mesh
     * Isosurface is generated from the input field cropped and downsized according to the parameters
     * <p>
     * @param params Parameters of isosurface
     * <p>
     * @return a TriangulatedField2D containing surface representation and optimized line representation of the
     *         isosurface with outData components interpolated
     */
    public IrregularField makeIsosurface(IsosurfaceEngineParams params, float threshold)
    {
        int comp = params.getIsoComponent();
        int[] low = params.getLow();
        int[] up = params.getUp();
        int[] d = params.getDownsize();
        int[] outComp = null;
        if (in == null ||
            in.getLDims().length != 3 ||
            comp < 0 ||
            comp >= in.getNComponents() ||
            threshold < in.getComponent(comp).getPreferredMinValue() ||
            threshold > in.getComponent(comp).getPreferredMaxValue() ||
            low[0] < 0 || low[1] < 0 || low[2] < 0 ||
            up[0] > in.getLDims()[0] ||
            up[1] > in.getLDims()[1] ||
            up[2] > in.getLDims()[2] ||
            (up[0] - low[0]) / d[0] < 2 ||
            (up[1] - low[1]) / d[1] < 2 ||
            (up[2] - low[2]) / d[2] < 2)
            return null;

        long[] inDims = in.getLDims();
        DataArray data = in.getComponent(comp);

        boolean isValidity = in.hasMask();
        LogicLargeArray valid = isValidity ? in.getCurrentMask() : null;

        ArrayList<float[]> ptVect = new ArrayList<>();
        ArrayList<float[]> nvVect = new ArrayList<>();
        ArrayList<int[]> trVect = new ArrayList<>();
        ArrayList<int[]> edVect = new ArrayList<>();
        ArrayList<int[]> orVect = new ArrayList<>();

        float[] pt = null;
        float[] nv = null;
        int[] tr = null;
        int[] ed = null;
        int[] or = null;

        int ll, l, i, j, k, m, ip, it, jt, ix, iy, iz, sign, p = 0, nTriangles = 0, nEdges = 0; //l - layer
        float u, v, x, y, z;
        int k0, k1, k2;
        float[] a = new float[3];
        float[] b = new float[3];
        float[][] inDataOrig = new float[2][];
        int[] reducedDims = new int[3];
        int[] dind = {1, 1, 1};
        for (i = 0; i < 3; i++) {
            reducedDims[i] = (up[i] - low[i] + d[i] - 1) / d[i];
            dind[i] *= d[i];
        }
        ix = 1;
        iy = reducedDims[0];
        iz = reducedDims[0] * reducedDims[1];

        int[][][] lPts = new int[reducedDims[1] - 1][reducedDims[0] - 1][12];
        outComp = new int[in.getNComponents()];
        int nMappedComponents = 1;
        outComp[0] = comp;
        for (i = 0; i < in.getNComponents(); i++)
            if (i != comp && in.getComponent(i).isNumeric()) {
                outComp[nMappedComponents] = i;
                nMappedComponents += 1;
            }
        float thr = threshold;
        if (data.getType() == DataArrayType.FIELD_DATA_BYTE ||
            data.getType() == DataArrayType.FIELD_DATA_SHORT ||
            data.getType() == DataArrayType.FIELD_DATA_INT && thr - (int) thr < .001)
            thr = (int) thr + .5f;
        
        int layerSize = reducedDims[1] * reducedDims[0];
        float[][] currentLayer = new float[2][layerSize];

        //zrównoleglić?
        for (ll = 0; ll < reducedDims[2] - 1; ll++) {
            fireStatusChanged((.4f * ll) / (reducedDims[2] - 1));
            l = low[2] + ll * d[2];
            if (ll == 0) {
                if (data.getVectorLength() > 1)
                    inDataOrig[0] = in.getCurrent2DNormSlice(comp, 2, l).getData();
                else
                    inDataOrig[0] = in.getCurrent2DFloatSlice(comp, 2, l).getData();
                for (j = k = 0; j < reducedDims[1]; j++)
                    for (i = 0, m = (int) ((j * d[1] + low[1]) * inDims[0] + low[0]); i < reducedDims[0]; i++, k++, m += d[0])
                        currentLayer[0][k] = inDataOrig[0][m];
            } else
                System.arraycopy(currentLayer[1], 0, currentLayer[0], 0, layerSize);
            if (data.getVectorLength() > 1)
                inDataOrig[1] = in.getCurrent2DNormSlice(comp, 2, l + d[2]).getData();
            else
                inDataOrig[1] = in.getCurrent2DFloatSlice(comp, 2, l + d[2]).getData();
            for (j = k = 0; j < reducedDims[1]; j++)
                for (i = 0, m = (int) ((j * d[1] + low[1]) * inDims[0] + low[0]); i < reducedDims[0]; i++, k++, m += d[0])
                    currentLayer[1][k] = inDataOrig[1][m];
            // getting slices of original data, cropping and resizing them
            z = low[2] + ll * dind[2];
            if (ll == 0) {
                for (j = 0; j < reducedDims[1]; j++) //finding points in x lines
                {
                    y = low[1] + j * dind[1];
                    for (i = 0; i < reducedDims[0] - 1; i++) {
                        ip = j * reducedDims[0] + i;
                        x = low[0] + i * dind[0];
                        u = currentLayer[0][ip] - thr;
                        if (u == 0.f)
                            u -= .01f;
                        v = currentLayer[0][ip + 1] - thr;
                        if (v == 0.f)
                            v -= .01f;
                        if (u * v < 0) {
                            k = p % CHUNK_SIZE;
                            if (k == 0) {
                                pt = new float[3 * CHUNK_SIZE];
                                ptVect.add(pt);
                                nv = new float[3 * CHUNK_SIZE];
                                nvVect.add(nv);
                            }
                            pt[3 * k] = x + u / (u - v) * dind[0];
                            pt[3 * k + 1] = y;
                            pt[3 * k + 2] = z;
                            nv[3 * k] = (v - u) / dind[0];
                            if (j > 0 && j < reducedDims[1] - 1)
                                nv[3 * k + 1] = .5f * (currentLayer[0][ip + iy] - currentLayer[0][ip - iy]) / dind[1];
                            else {
                                if (j > 0)
                                    nv[3 * k + 1] = (currentLayer[0][ip] - currentLayer[0][ip - iy]) / dind[1];
                                else
                                    nv[3 * k + 1] = (currentLayer[0][ip + iy] - currentLayer[0][ip]) / dind[1];
                            }
                            nv[3 * k + 2] = (currentLayer[1][ip] - currentLayer[0][ip]) / dind[2];
                            if (j < reducedDims[1] - 1)
                                lPts[j][i][0] = p;
                            if (j > 0)
                                lPts[j - 1][i][1] = p;
                            p += 1;
                        }
                    }
                }
                for (j = 0; j < reducedDims[1] - 1; j++) //finding points in y lines
                {
                    y = low[1] + j * dind[1];
                    for (i = 0; i < reducedDims[0]; i++) {
                        ip = j * reducedDims[0] + i;
                        x = low[0] + i * dind[0];
                        u = currentLayer[0][ip] - thr;
                        if (u == 0.f)
                            u -= 1.e-6f;
                        v = currentLayer[0][ip + iy] - thr;
                        if (v == 0.f)
                            v -= 1.e-6f;
                        if (u * v < 0) {
                            k = p % CHUNK_SIZE;
                            if (k == 0) {
                                pt = new float[3 * CHUNK_SIZE];
                                ptVect.add(pt);
                                nv = new float[3 * CHUNK_SIZE];
                                nvVect.add(nv);
                            }
                            pt[3 * k] = x;
                            pt[3 * k + 1] = y + u / (u - v) * dind[1];
                            pt[3 * k + 2] = z;
                            if (i > 0 && i < reducedDims[0] - 1)
                                nv[3 * k] = .5f * (currentLayer[0][ip + ix] - currentLayer[0][ip - ix]) / dind[0];
                            else {
                                if (i > 0)
                                    nv[3 * k] = (currentLayer[0][ip] - currentLayer[0][ip - ix]) / dind[0];
                                else
                                    nv[3 * k] = (currentLayer[0][ip + ix] - currentLayer[0][ip]) / dind[0];
                            }
                            nv[3 * k + 1] = (v - u) / dind[1];
                            nv[3 * k + 2] = (currentLayer[1][ip] - currentLayer[0][ip]) / dind[2];
                            if (i < reducedDims[0] - 1)
                                lPts[j][i][4] = p;
                            if (i > 0)
                                lPts[j][i - 1][5] = p;
                            p += 1;
                        }
                    }
                }
            } else {
                for (j = 0; j < reducedDims[1] - 1; j++)
                    for (i = 0; i < reducedDims[0] - 1; i++) {
                        lPts[j][i][0] = lPts[j][i][2];
                        lPts[j][i][1] = lPts[j][i][3];
                        lPts[j][i][4] = lPts[j][i][6];
                        lPts[j][i][5] = lPts[j][i][7];
                    }
            }
            for (j = 0; j < reducedDims[1]; j++) //finding points in x lines
            {
                y = low[1] + j * dind[1];
                for (i = 0; i < reducedDims[0] - 1; i++) {
                    ip = j * reducedDims[0] + i;
                    x = low[0] + i * dind[0];
                    u = currentLayer[1][ip] - thr;
                    if (u == 0.f)
                        u -= 1.e-6f;
                    v = currentLayer[1][ip + 1] - thr;
                    if (v == 0.f)
                        v -= 1.e-6f;
                    if (u * v < 0) {
                        k = p % CHUNK_SIZE;
                        if (k == 0) {
                            pt = new float[3 * CHUNK_SIZE];
                            ptVect.add(pt);
                            nv = new float[3 * CHUNK_SIZE];
                            nvVect.add(nv);
                        }
                        pt[3 * k] = x + u / (u - v) * dind[0];
                        pt[3 * k + 1] = y;
                        pt[3 * k + 2] = z + dind[2];
                        nv[3 * k] = (v - u) / dind[0];
                        if (j > 0 && j < reducedDims[1] - 1)
                            nv[3 * k + 1] = .5f * (currentLayer[1][ip + iy] - currentLayer[1][ip - iy]) / dind[1];
                        else {
                            if (j > 0)
                                nv[3 * k + 1] = (currentLayer[1][ip] - currentLayer[1][ip - iy]) / dind[1];
                            else
                                nv[3 * k + 1] = (currentLayer[1][ip + iy] - currentLayer[1][ip]) / dind[1];
                        }
                        nv[3 * k + 2] = (currentLayer[1][ip] - currentLayer[0][ip]) / dind[2];
                        if (j < reducedDims[1] - 1)
                            lPts[j][i][2] = p;
                        if (j > 0)
                            lPts[j - 1][i][3] = p;
                        p += 1;
                    }
                }
            }
            for (j = 0; j < reducedDims[1] - 1; j++) //finding points in y lines
            {
                y = low[1] + j * dind[1];
                for (i = 0; i < reducedDims[0]; i++) {
                    ip = j * reducedDims[0] + i;
                    x = low[0] + i * dind[0];
                    u = currentLayer[1][ip] - thr;
                    if (u == 0.f)
                        u -= 1.e-6f;
                    v = currentLayer[1][ip + iy] - thr;
                    if (v == 0.f)
                        v -= 1.e-6f;
                    if (u * v < 0) {
                        k = p % CHUNK_SIZE;
                        if (k == 0) {
                            pt = new float[3 * CHUNK_SIZE];
                            ptVect.add(pt);
                            nv = new float[3 * CHUNK_SIZE];
                            nvVect.add(nv);
                        }
                        pt[3 * k] = x;
                        pt[3 * k + 1] = y + u / (u - v) * dind[1];
                        pt[3 * k + 2] = z + dind[2];
                        if (i > 0 && i < reducedDims[0] - 1)
                            nv[3 * k] = .5f * (currentLayer[1][ip + ix] - currentLayer[1][ip - ix]) / dind[0];
                        else {
                            if (i > 0)
                                nv[3 * k] = (currentLayer[1][ip] - currentLayer[1][ip - ix]) / dind[0];
                            else
                                nv[3 * k] = (currentLayer[1][ip + ix] - currentLayer[1][ip]) / dind[0];
                        }
                        nv[3 * k + 1] = (v - u) / dind[1];
                        nv[3 * k + 2] = (currentLayer[1][ip] - currentLayer[0][ip]) / dind[2];
                        if (i < reducedDims[0] - 1)
                            lPts[j][i][6] = p;
                        if (i > 0)
                            lPts[j][i - 1][7] = p;
                        p += 1;
                    }
                }
            }
            for (j = 0; j < reducedDims[1]; j++) //finding points in z lines
            {
                y = low[1] + j * dind[1];
                for (i = 0; i < reducedDims[0]; i++) {
                    ip = j * reducedDims[0] + i;
                    x = low[0] + i * dind[0];
                    u = currentLayer[0][ip] - thr;
                    if (u == 0.f)
                        u -= 1.e-6f;
                    v = currentLayer[1][ip] - thr;
                    if (v == 0.f)
                        v -= 1.e-6f;
                    if (u * v < 0) {
                        k = p % CHUNK_SIZE;
                        if (k == 0) {
                            pt = new float[3 * CHUNK_SIZE];
                            ptVect.add(pt);
                            nv = new float[3 * CHUNK_SIZE];
                            nvVect.add(nv);
                        }
                        pt[3 * k] = x;
                        pt[3 * k + 1] = y;
                        pt[3 * k + 2] = z + u / (u - v) * dind[2];
                        if (i > 0 && i < reducedDims[0] - 1)
                            nv[3 * k] = .5f * (currentLayer[0][ip + ix] - currentLayer[0][ip - ix]) / dind[0];
                        else {
                            if (i > 0)
                                nv[3 * k] = (currentLayer[0][ip] - currentLayer[0][ip - ix]) / dind[0];
                            else
                                nv[3 * k] = (currentLayer[0][ip + ix] - currentLayer[0][ip]) / dind[0];
                        }
                        if (j > 0 && j < reducedDims[1] - 1)
                            nv[3 * k + 1] = .5f * (currentLayer[0][ip + iy] - currentLayer[0][ip - iy]) / dind[1];
                        else {
                            if (j > 0)
                                nv[3 * k + 1] = (currentLayer[0][ip] - currentLayer[0][ip - iy]) / dind[1];
                            else
                                nv[3 * k + 1] = (currentLayer[0][ip + iy] - currentLayer[0][ip]) / dind[1];
                        }
                        nv[3 * k + 2] = (v - u) / dind[2];
                        if (j < reducedDims[1] - 1 && i < reducedDims[0] - 1)
                            lPts[j][i][8] = p;
                        if (j > 0 && i < reducedDims[0] - 1)
                            lPts[j - 1][i][10] = p;
                        if (j < reducedDims[1] - 1 && i > 0)
                            lPts[j][i - 1][9] = p;
                        if (j > 0 && i > 0)
                            lPts[j - 1][i - 1][11] = p;
                        p += 1;
                    }
                }
            }
            for (j = 0; j < reducedDims[1] - 1; j++)
                //finding triangles
                for (i = 0; i < reducedDims[0] - 1; i++) {
                    int kk = (int) (((ll * d[2] + low[2]) * inDims[1] + j * d[1] + low[1]) * inDims[0] + i * d[0] + low[0]);
                    int kx = d[0];
                    int ky = (int) (d[1] * inDims[0]);
                    int kz = (int) (d[2] * inDims[1] * inDims[0]);
                    k = j * reducedDims[0] + i;
                    if (isValidity &&
                        !(valid.getBoolean(kk) && valid.getBoolean(kk + kx) && valid.getBoolean(kk + ky) && valid.getBoolean(kk + kx + ky) &&
                        valid.getBoolean(kk + kz) && valid.getBoolean(kk + kx + kz) && valid.getBoolean(kk + ky + kz) && valid.getBoolean(kk + kx + ky + kz)))
                        continue;
                    if (Float.isNaN(currentLayer[0][k]) ||
                        Float.isNaN(currentLayer[0][k + ix]) ||
                        Float.isNaN(currentLayer[0][k + iy]) ||
                        Float.isNaN(currentLayer[0][k + iy + ix]) ||
                        Float.isNaN(currentLayer[1][k]) ||
                        Float.isNaN(currentLayer[1][k + ix]) ||
                        Float.isNaN(currentLayer[1][k + iy]) ||
                        Float.isNaN(currentLayer[1][k + iy + ix]))
                        continue;
                    sign = 0;
                    if (currentLayer[0][k] > thr)
                        sign |= 1 << 0;
                    if (currentLayer[0][k + ix] > thr)
                        sign |= 1 << 1;
                    if (currentLayer[0][k + iy] > thr)
                        sign |= 1 << 2;
                    if (currentLayer[0][k + iy + ix] > thr)
                        sign |= 1 << 3;
                    if (currentLayer[1][k] > thr)
                        sign |= 1 << 4;
                    if (currentLayer[1][k + ix] > thr)
                        sign |= 1 << 5;
                    if (currentLayer[1][k + iy] > thr)
                        sign |= 1 << 6;
                    if (currentLayer[1][k + iy + ix] > thr)
                        sign |= 1 << 7;
                    int[][] trIn = ie[(i + j + l) % 2][sign];
                    for (it = 0; it < trIn.length; it++) {
                        if (trIn[it][0] < 0)
                            break;
                        m = nTriangles % CHUNK_SIZE;
                        if (m == 0) {
                            tr = new int[3 * CHUNK_SIZE];
                            trVect.add(tr);
                            or = new int[CHUNK_SIZE];
                            orVect.add(or);
                        }
                        for (jt = 0; jt < 3; jt++)
                            tr[3 * m + jt] = lPts[j][i][trIn[it][jt]];
                        or[m] = (((i + j + l) % 2) << 16) | (sign << 8) | it;
                        nTriangles += 1;
                    }
                    int[][] edIn = ig[(i + j + l) % 2][sign];
                    for (it = 0; it < edIn.length; it++) {
                        if (edIn[it][0] < 0)
                            break;
                        m = nEdges % CHUNK_SIZE;
                        if (m == 0) {
                            ed = new int[2 * CHUNK_SIZE];
                            edVect.add(ed);
                        }
                        for (jt = 0; jt < 2; jt++)
                            ed[2 * m + jt] = lPts[j][i][edIn[it][jt]];
                        nEdges += 1;
                    }
                    if (i == reducedDims[0] - 2) {
                        edIn = iaddg[0][(i + j + l) % 2][sign];
                        for (it = 0; it < edIn.length; it++) {
                            if (edIn[it][0] < 0)
                                break;
                            m = nEdges % CHUNK_SIZE;
                            if (m == 0) {
                                ed = new int[2 * CHUNK_SIZE];
                                edVect.add(ed);
                            }
                            for (jt = 0; jt < 2; jt++)
                                ed[2 * m + jt] = lPts[j][i][edIn[it][jt]];
                            nEdges += 1;
                        }
                    }
                    if (j == reducedDims[1] - 2) {
                        edIn = iaddg[1][(i + j + l) % 2][sign];
                        for (it = 0; it < edIn.length; it++) {
                            if (edIn[it][0] < 0)
                                break;
                            m = nEdges % CHUNK_SIZE;
                            if (m == 0) {
                                ed = new int[2 * CHUNK_SIZE];
                                edVect.add(ed);
                            }
                            for (jt = 0; jt < 2; jt++)
                                ed[2 * m + jt] = lPts[j][i][edIn[it][jt]];
                            nEdges += 1;
                        }
                    }
                    if (ll == reducedDims[2] - 2) {
                        edIn = iaddg[2][(i + j + l) % 2][sign];
                        for (it = 0; it < edIn.length; it++) {
                            if (edIn[it][0] < 0)
                                break;
                            m = nEdges % CHUNK_SIZE;
                            if (m == 0) {
                                ed = new int[2 * CHUNK_SIZE];
                                edVect.add(ed);
                            }
                            for (jt = 0; jt < 2; jt++)
                                ed[2 * m + jt] = lPts[j][i][edIn[it][jt]];
                            nEdges += 1;
                        }
                    }
                }
        }
        if (p <= 0)
            return null;
        IrregularField out = new IrregularField(p);
        out.setNSpace(3);
        CellSet isosurfaceCellSet = new CellSet(CELLSET_NAME);
        out.addCellSet(isosurfaceCellSet);
        if (p == 0 || nTriangles == 0)
            return null;//out;

        int outNNodes = p;
        float[] coords = new float[3 * outNNodes];
        float[] normals = new float[3 * outNNodes];
        float[] uncert = null;
        boolean isUncert = params.isUncertainty();
        if (isUncert)
            uncert = new float[3 * outNNodes];
        float uu = 1;
        pointloop:
        for (i = l = 0; i < ptVect.size(); i++) {
            fireStatusChanged(.4f + (.15f * (i + 1)) / (ptVect.size()));
            pt = ptVect.get(i);
            nv = nvVect.get(i);
            for (j = 0; j < CHUNK_SIZE; j++) {
                uu = nv[3 * j] * nv[3 * j] + nv[3 * j + 1] * nv[3 * j + 1] + nv[3 * j + 2] * nv[3 * j + 2];
                u = (float) sqrt(uu);
                if (uu == 0)
                    uu = u = 1;
                for (ip = 0; ip < 3; ip++, l++) {
                    coords[l] = pt[3 * j + ip];
                    normals[l] = nv[3 * j + ip] / u;
                    if (isUncert)
                        uncert[l] = nv[3 * j + ip] / uu;
                }
                if (l >= 3 * p)
                    break pointloop;
            }
        }
        int[] cells = new int[3 * nTriangles];
        byte[] orientations = new byte[nTriangles];
        int[] dataIndices = new int[nTriangles];
        for (int n = 0; n < nTriangles; n++) {
            dataIndices[i] = i;
            orientations[i] = 1;
        }
        triangleloop:
        for (i = l = 0; i < trVect.size(); i++) {
            fireStatusChanged(.55f + (.15f * (i + 1)) / (trVect.size()));
            tr = trVect.get(i);
            or = orVect.get(i);
            for (j = 0; j < tr.length; j += 3, l += 3) {
                if (l >= 3 * nTriangles)
                    break triangleloop;
                k0 = cells[l] = tr[j];
                k1 = cells[l + 1] = tr[j + 1];
                k2 = cells[l + 2] = tr[j + 2];
                for (int ij = 0; ij < 3; ij++) {
                    a[ij] = coords[3 * k1 + ij] - coords[3 * k0 + ij];
                    b[ij] = coords[3 * k2 + ij] - coords[3 * k0 + ij];
                }
                if ((a[1] * b[2] - a[2] * b[1]) * normals[3 * k0] + (a[2] * b[0] - a[0] * b[2]) * normals[3 * k0 + 1] + (a[0] * b[1] - a[1] * b[0]) * normals[3 * k0 + 2] < 0) {
                    cells[l + 1] = k2;
                    cells[l + 2] = k1;
                    int jj = or[j / 3];
                }
            }
        }

        CellArray triangleArray = new CellArray(CellType.TRIANGLE, cells, orientations, dataIndices);
        isosurfaceCellSet.setCellArray(triangleArray);
        isosurfaceCellSet.setBoundaryCellArray(triangleArray);

        int[] edges = new int[2 * nEdges];
        byte[] edgeOrientations = new byte[nEdges];
        int[] edgeDataIndices = new int[nEdges];
        edgeloop:
        for (i = l = 0; i < edVect.size(); i++) {
            ed = edVect.get(i);
            for (j = 0; j < ed.length; j++, l++) {
                if (l >= 2 * nEdges) {
                    break edgeloop;
                }
                edges[l] = ed[j];
            }
        }
        for (int n = 0; n < nEdges; n++)
            edgeOrientations[i] = 1;
        CellArray edgeArray = new CellArray(CellType.SEGMENT, edges, edgeOrientations, edgeDataIndices);
        isosurfaceCellSet.setCellArray(edgeArray);

        int[] points = new int[outNNodes];
        for (int n = 0; n < points.length; n++)
            points[n] = n;

        CellArray pointArray = new CellArray(CellType.POINT, points, null, null);
        isosurfaceCellSet.setBoundaryCellArray(pointArray);
        if (data.getVectorLength() == 1) {
            float[] fda = new float[outNNodes];
            for (i = 0; i < p; i++)
                fda[i] = threshold;
            try {
                DataArray da = DataArray.create(fda, 1, data.getName() + "(thr)").unit(data.getUnit()).userData(data.getUserData());
                da.setPreferredRanges(data.getPreferredMinValue(), data.getPreferredMaxValue(), data.getPreferredPhysMinValue(), data.getPreferredPhysMaxValue());
                out.addComponent(da);
            } catch (Exception e) {
                System.out.println("could not create threshold data array");
            }
        }
        for (int n = 0; n < outComp.length; n++) {
            fireStatusChanged(.8f + (.1f * (n + 1)) / outComp.length);
            k = outComp[n];
            DataArray da = in.getComponent(k);
            int vlen = da.getVectorLength();
            if (da == data && data.getVectorLength() == 1)
                continue;
            try {
                switch (da.getType()) {
                    case FIELD_DATA_LOGIC:
                        byte[] outda = new byte[outNNodes * vlen];
                        for (i = l = 0; i < (int) out.getNNodes(); i++) {
                            byte[] bi = in.getInterpolatedData(da.getRawByteArray(), coords[3 * i], coords[3 * i + 1], coords[3 * i + 2]);
                            for (j = 0; j < bi.length; j++, l++)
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
                        for (i = 0; i < (int) out.getNNodes(); i++) {
                            Object di = in.getInterpolatedData(da.getRawArray(), coords[3 * i], coords[3 * i + 1], coords[3 * i + 2]);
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
        for (j = 0; j < outNNodes; j++) {
            float[] cc = in.getGridCoords(coords[3 * j], coords[3 * j + 1], coords[3 * j + 2]);
            for (l = 0; l < 3; l++)
                coords[3 * j + l] = cc[l];
        }
        out.setCurrentCoords(new FloatLargeArray(coords));
        out.setNormals(new FloatLargeArray(normals));
        return out;
    }
}
