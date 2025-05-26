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

package org.visnow.vn.lib.utils;

import java.util.Arrays;
import java.util.Vector;
import static org.visnow.vn.lib.utils.sort.IndirectSort.*;

/**
 *
 * @author know
 */
public class PolylineCreator {
    
    private PolylineCreator()
    {}
    
    private static int[] thrs(int[] lines, int nNodes, int off)
    {
        int[] thr = new int[nNodes + 1];
        Arrays.fill(thr, 0);
        for (int i = off; i < lines.length; i += 2)
            thr[lines[i] + 1] += 1;
        for (int i = 1, count = 0; i < thr.length; i++) {
            count += thr[i];
            thr[i] = count;
        }
        return thr;
    }
    
    private static float[] normV(int line, int[] lines, float[] crds)
    {
        int i0 = lines[2 * line];
        int i1 = lines[2 * line + 1];
        float[] v = new float[3];
        float t = 0;
        for (int i = 0; i < v.length; i++) {
            v[i] = crds[3* i1 + i] - crds[3 * i0 + i];
            t += v[i] * v[i];
        }
        t = 1 / (float)Math.sqrt(t);
        for (int i = 0; i < v.length; i++)
            v[i] *= t;
        return v;
    }
    
    private static int[][] polySegment(int[] lines, int cLine, boolean dir, float[] vects, byte[] used,
                                     int[] sort0, int[]sort1 , int[] th0, int[] th1)
    {
        int cNode = dir ? lines[2 * cLine + 1] : lines[2 * cLine];
        float[] v = new float[3];
        float[] lv = new float[3];
        System.arraycopy(vects, 3 * cLine, lv, 0, 3);
        int[] tSeg = new int[lines.length / 2];
        int[] tNodes = new int[lines.length / 2 + 1];
        tNodes[0] = cNode;
        int nf = 0;
        float maxsp;
        int maxl;
        boolean maxd = false;
        do {
            maxl = -1;
            maxsp = -2;
            for (int i = th0[cNode]; i < th0[cNode + 1]; i++) {
                int l = sort0[i];
                if (used[l] == 0) {
                    System.arraycopy(vects, 3 * l, v, 0, 3);
                    float sp = 0;
                    for (int j = 0; j < 3; j++) 
                        sp += v[j] * lv[j];
                    if (sp > maxsp) {
                        maxd = true;
                        maxl = l;
                        maxsp = sp;
                    }
                }
            }
            for (int i = th1[cNode]; i < th1[cNode + 1]; i++) {
                int l = sort1[i];
                if (used[l] == 0) {
                    System.arraycopy(vects, 3 * l, v, 0, 3);
                    float sp = 0;
                    for (int j = 0; j < 3; j++) 
                        sp -= v[j] * lv[j];
                    if (sp > maxsp) {
                        maxd = false;
                        maxl = l;
                        maxsp = -sp;
                    }
                }
            }
            if (maxl >= 0) {
                if (maxd) {
                    System.arraycopy(vects, 3 * maxl, lv, 0, 3);
                    nf += 1;
                    tNodes[nf] = cNode = lines[2 * maxl + 1];
                }
                else {
                    System.arraycopy(vects, 3 * maxl, lv, 0, 3);
                    for (int i = 0; i < v.length; i++) 
                        lv[i] = -lv[i];
                    nf += 1;
                    tNodes[nf] = cNode = lines[2 * maxl];
                }
                used[maxl] = 1;
                tSeg[nf] = maxl;
            }
            else
                break;
        } while (true);
        int[] seg = new int[nf];
        System.arraycopy(tSeg, 0, seg, 0, nf);
        int[] nodes = new int[nf + 1];
        System.arraycopy(tNodes, 0, nodes, 0, nf + 1);
        return new int[][] {seg, nodes};
    }
    
    /**
     *
     * @param lines segments array according to the CellArray convention
     * @param coords node coordinates
     * @return
     */
    public static int[][] createPolylines(int[] lines, float[] coords)
    {
        Vector<int[]> res = new Vector<>();
        int nNodes = 0;
        for (int l : lines) 
            if (l > nNodes)
                nNodes = l;
        nNodes += 1;
        int[] sort0 = indirectSort(lines.length / 2, 
                                  (int i, int j) -> lines[2 * i] <     lines[2 * j] ? 1 : 
                                                    lines[2 * i] >     lines[2 * j] ? -1 :
                                                    lines[2 * i + 1] < lines[2 * j + 1] ? 1 : 
                                                    lines[2 * i + 1] > lines[2 * j + 1] ? -1 : 0);
        int[] sort1 = indirectSort(lines.length / 2, 
                                  (int i, int j) -> lines[2 * i + 1] < lines[2 * j + 1] ? 1 : 
                                                    lines[2 * i + 1] > lines[2 * j + 1] ? -1 : 
                                                    lines[2 * i] <     lines[2 * j] ? 1 :
                                                    lines[2 * i] >     lines[2 * j] ? -1 : 0);
        int[] th0 = thrs(lines, nNodes, 0);
        int[] th1 = thrs(lines, nNodes, 1);
        int nLines = lines.length / 2;
        float[] vects = new float[3 * nLines];
        for (int i = 0; i < nLines; i++)
            System.arraycopy(normV(i, lines, coords), 0, vects, 3 * i, 3);
        byte[] used = new byte[lines.length / 2];
        for (int start = 0; start < used.length; start++) {
            if (used[start] == 0) {
                used[start] = 1;
                float[] v = new float[3];
                System.arraycopy(vects, 3 * start, v, 0, 3);
                int[][] segf = polySegment(lines, start, true, vects, used, sort0, sort1 , th0, th1);
                for (int i = 0; i < v.length; i++) 
                    v[i] = -v[i];
                int[][] segb = polySegment(lines, start, false, vects, used, sort0, sort1 , th0, th1);
                int[] seg = new int[segf[0].length + segb[0].length + 1];
                for (int i = 0; i < segb[0].length; i++) 
                    seg[i] = segb[0][segb[1].length - i - 1];
                seg[segb.length] = start;
                System.arraycopy(segf[0], 0, seg, segb[0].length + 1, segf[0].length);
                int[] nodes = new int[segf[1].length + segb[1].length];
                for (int i = 0; i < segb[1].length; i++) 
                    nodes[i] = segb[1][segb[1].length - i - 1];
                System.arraycopy(segf[1], 0, nodes, segb[1].length, segf[1].length);
                res.add(nodes);
            }
        }
        int[][] polys = new int[res.size()][];
        res.toArray(polys);
        return polys;
    }
    
    public static void main(String[] args) {
        int nNodes = 7;
        int nLines = 3 * nNodes;
        float[] coords = new float[3 * nNodes];
        for (int i = 0, l = 0; i < nNodes; i++, l+= 3) {
            double t = (2. * Math.PI * i) / nNodes;
            coords[l] = (float)Math.cos(t);
            coords[l + 1] = (float)Math.sin(t);
            coords[l + 2] = 0;
            System.out.printf("%7.3f %7.3f %7.3f %n", coords[l], coords[l + 1],coords[l + 2]);
        }
        int[] l = new int[2 * nLines];
        for (int line = 0, k = 0; line < 3; line++) 
            for (int i = 0; i < nNodes; i++, k += 2) {
                l[k] = i;
                l[k + 1] = (i + line + 1) % nNodes;
            }
        System.out.println("");
        int[][] polys = createPolylines(l, coords);
        for (int[] poly : polys) {
            for (int j = 0; j < poly.length; j++) {
                System.out.printf("%3d", poly[j]);
            }
            System.out.println("");
        }
    }
}
