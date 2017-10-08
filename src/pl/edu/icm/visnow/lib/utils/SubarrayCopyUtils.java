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


package pl.edu.icm.visnow.lib.utils;

import java.util.concurrent.ExecutionException;
import org.bouncycastle.util.Arrays;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class SubarrayCopyUtils {
    private SubarrayCopyUtils()
    {
    }

    private static boolean recomputeCopyLimits(int[] srcDims, int[] trgDims, 
                                               int[] sp, int[] tp, int[] s)
    {
        for (int i = 0; i < srcDims.length; i++) {
            if (sp[i] < 0) {
                s[i] += sp[i];
                if (s[i] < 1)
                    return false;
                sp[i] = 0;
            }
            if (sp[i] + s[i] > srcDims[i]) {
                s[i] = srcDims[i] - sp[i];
                if (s[i] < 1)
                    return false;
            }
            if (tp[i] < 0) {
                s[i] += tp[i];
                if (s[i] < 1)
                    return false;
                tp[i] = 0;
            }
            if (tp[i] + s[i] > trgDims[i]) {
                s[i] = trgDims[i] - tp[i];
                if (s[i] < 1)
                    return false;
            }
        }
        return true;
    }
    
    
    /**
     * copies a rectangular area from source to target
     * @param srcDims dimensions of the src array (of length 2 or 3)
     * @param src     source array of the length srcDims[0] * srcDims[1](* srcDims[2])
     * @param trgDims dimensions of the trg array (of length 2 or 3)
     * @param trg     target array of the length trgDims[0] * trgDims[1](* srcDims[2])
     * src and trg must be of the same type
     * @param srcPos  lower left corner of the copied area
     * @param trgPos  lower left corner of the target area
     * @param size    dimensions of the copied area
     * silently returns (doing nothing) on any error
     */
    public static final void subarrayCopy(int[] srcDims, Object src, int[] srcPos, 
                                          int[] trgDims, Object trg, int[] trgPos, int[] size)
    {
        if (src == null || trg == null)
               return;
        int[] sp = Arrays.clone(srcPos), tp = Arrays.clone(trgPos), s = Arrays.clone(size);
        if (!recomputeCopyLimits(srcDims, trgDims, sp, tp, s))
               return;
        if (src instanceof byte[] && trg instanceof byte[]) {
            byte[] bSrc = (byte[]) src;
            byte[] bTrg = (byte[]) trg;
            if (srcDims.length == 2 && bSrc.length == srcDims[0] * srcDims[1] ||
                trgDims.length == 2 && bTrg.length == trgDims[0] * trgDims[1])
                byteArrayCopy2D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
            else if (srcDims.length == 3 && bSrc.length == srcDims[0] * srcDims[1] * srcDims[2] ||
                     trgDims.length == 3 && bTrg.length == trgDims[0] * trgDims[1] * trgDims[2])
                byteArrayCopy3D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
        } else if (src instanceof short[] && trg instanceof short[]) {
            short[] bSrc = (short[]) src;
            short[] bTrg = (short[]) trg;
            if (srcDims.length == 2 && bSrc.length == srcDims[0] * srcDims[1] ||
                trgDims.length == 2 && bTrg.length == trgDims[0] * trgDims[1])
                shortArrayCopy2D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
            else if (srcDims.length == 3 && bSrc.length == srcDims[0] * srcDims[1] * srcDims[2] ||
                     trgDims.length == 3 && bTrg.length == trgDims[0] * trgDims[1] * trgDims[2])
                shortArrayCopy3D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
        } 
        if (src instanceof int[] && trg instanceof int[]) {
            int[] bSrc = (int[]) src;
            int[] bTrg = (int[]) trg;
            if (srcDims.length == 2 && bSrc.length == srcDims[0] * srcDims[1] ||
                trgDims.length == 2 && bTrg.length == trgDims[0] * trgDims[1])
                intArrayCopy2D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
            else if (srcDims.length == 3 && bSrc.length == srcDims[0] * srcDims[1] * srcDims[2] ||
                     trgDims.length == 3 && bTrg.length == trgDims[0] * trgDims[1] * trgDims[2])
                intArrayCopy3D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
        } else if (src instanceof float[] && trg instanceof float[]) {
            float[] bSrc = (float[]) src;
            float[] bTrg = (float[]) trg;
            if (srcDims.length == 2 && bSrc.length == srcDims[0] * srcDims[1] ||
                trgDims.length == 2 && bTrg.length == trgDims[0] * trgDims[1])
                floatArrayCopy2D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
            else if (srcDims.length == 3 && bSrc.length == srcDims[0] * srcDims[1] * srcDims[2] ||
                     trgDims.length == 3 && bTrg.length == trgDims[0] * trgDims[1] * trgDims[2])
                floatArrayCopy3D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
        } else if (src instanceof double[] && trg instanceof double[]) {
            double[] bSrc = (double[]) src;
            double[] bTrg = (double[]) trg;
            if (srcDims.length == 2 && bSrc.length == srcDims[0] * srcDims[1] ||
                trgDims.length == 2 && bTrg.length == trgDims[0] * trgDims[1])
                doubleArrayCopy2D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
            else if (srcDims.length == 3 && bSrc.length == srcDims[0] * srcDims[1] * srcDims[2] ||
                     trgDims.length == 3 && bTrg.length == trgDims[0] * trgDims[1] * trgDims[2])
                doubleArrayCopy3D(srcDims, bSrc, sp, trgDims, bTrg, tp, s);
        }
            
    }
    
    private static void byteArrayCopy2D(int[] srcDims, byte[] src, int[] sp, 
                                        int[] trgDims, byte[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[1]; i++)
            System.arraycopy(src, (i +  sp[1]) * srcDims[0] + sp[0], 
                             trg, (i +  tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void byteArrayCopy3D(int[] srcDims, byte[] src, int[] sp, 
                                        int[] trgDims, byte[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[2]; i++)
            for (int j = 0; j < s[1]; j++)
                System.arraycopy(src, ((i +  sp[2]) * srcDims[1] + j + sp[1]) * srcDims[0] + sp[0], 
                                 trg, ((i +  tp[2]) * trgDims[1] + j + tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void shortArrayCopy2D(int[] srcDims, short[] src, int[] sp, 
                                         int[] trgDims, short[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[1]; i++)
            System.arraycopy(src, (i +  sp[1]) * srcDims[0] + sp[0], 
                             trg, (i +  tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void shortArrayCopy3D(int[] srcDims, short[] src, int[] sp, 
                                         int[] trgDims, short[] trg, int[] tp, int[] s)
    {
            for (int i = 0; i < s[2]; i++)
                for (int j = 0; j < s[1]; j++)
                    System.arraycopy(src, ((i +  sp[2]) * srcDims[1] + j + sp[1]) * srcDims[0] + sp[0], 
                                     trg, ((i +  tp[2]) * trgDims[1] + j + tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void intArrayCopy2D(int[] srcDims, int[] src, int[] sp, 
                                       int[] trgDims, int[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[1]; i++)
            System.arraycopy(src, (i +  sp[1]) * srcDims[0] + sp[0], 
                             trg, (i +  tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void intArrayCopy3D(int[] srcDims, int[] src, int[] sp, 
                                       int[] trgDims, int[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[2]; i++)
            for (int j = 0; j < s[1]; j++)
                System.arraycopy(src, ((i +  sp[2]) * srcDims[1] + j + sp[1]) * srcDims[0] + sp[0], 
                                 trg, ((i +  tp[2]) * trgDims[1] + j + tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void floatArrayCopy2D(int[] srcDims, float[] src, int[] sp, 
                                        int[] trgDims, float[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[1]; i++)
            System.arraycopy(src, (i +  sp[1]) * srcDims[0] + sp[0], 
                             trg, (i +  tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void floatArrayCopy3D(int[] srcDims, float[] src, int[] sp, 
                                        int[] trgDims, float[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[2]; i++)
            for (int j = 0; j < s[1]; j++)
                System.arraycopy(src, ((i +  sp[2]) * srcDims[1] + j + sp[1]) * srcDims[0] + sp[0], 
                                 trg, ((i +  tp[2]) * trgDims[1] + j + tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void doubleArrayCopy2D(int[] srcDims, double[] src, int[] sp, 
                                        int[] trgDims, double[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[1]; i++)
            System.arraycopy(src, (i +  sp[1]) * srcDims[0] + sp[0], 
                             trg, (i +  tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    private static void doubleArrayCopy3D(int[] srcDims, double[] src, int[] sp, 
                                        int[] trgDims, double[] trg, int[] tp, int[] s)
    {
        for (int i = 0; i < s[2]; i++)
            for (int j = 0; j < s[1]; j++)
                System.arraycopy(src, ((i +  sp[2]) * srcDims[1] + j + sp[1]) * srcDims[0] + sp[0], 
                                 trg, ((i +  tp[2]) * trgDims[1] + j + tp[1]) * trgDims[0] + tp[0], s[0]);
    }
    
    
    /**
     * overlays a rectangular area from source to target
     * @param srcDims dimensions of the src array (of length 2)
     * @param src     source array (of the length srcDims[0] * srcDims[1])
     * @param trgDims dimensions of the trg array (of length 2)
     * @param trg     target array (of the length trgDims[0] * trgDims[1])
     * @param srcPos  lower left corner of the copied area
     * @param trgPos  lower left corner of the target area
     * @param size    dimensions of the copied area
     * @param val     value set to target when corresponding source item is non-zero
     */
    public static final void overlayByteArrayCopy2D(int[] srcDims, byte[] src, int[] srcPos, 
                                                    int[] trgDims, byte[] trg, int[] trgPos, 
                                                    int[] size, byte val)
    {
        if (srcDims == null || srcDims.length != 2 || src == null || src.length != srcDims[0] * srcDims[1] ||
            trgDims == null || trgDims.length != 2 || trg == null || trg.length != trgDims[0] * trgDims[1])
            return;
        int[] sp = new int[] {srcPos[0], srcPos[1]}, 
              tp = new int[] {trgPos[0], trgPos[1]}, 
              s  = new int[] {size[0], size[1]};
        if (recomputeCopyLimits(srcDims, trgDims, sp, tp, s))
            for (int i = 0; i < s[1]; i++)
                for (int k = 0, 
                         l = (i +  sp[1]) * srcDims[0] + sp[0],
                         m = (i +  tp[1]) * trgDims[0] + tp[0];
                         k < s[0]; 
                         k++, l++, m++) 
                    if (src[l] != 0)
                        trg[m] = val;
    }
    /**
     * overlays a rectangular area from source to target
     * @param srcDims dimensions of the src array (of length 3)
     * @param src     source array (of the length srcDims[0] * srcDims[1] * srcDims[2])
     * @param trgDims dimensions of the trg array (of length 3)
     * @param trg     target array (of the length trgDims[0] * trgDims[1] * trgDims[2])
     * @param srcPos  lower left corner of the copied area
     * @param trgPos  lower left corner of the target area
     * @param size    dimensions of the copied area
     * @param val     value set to target when corresponding source item is non-zero
     */
    public static final void overlayByteArrayCopy3D(int[] srcDims, byte[] src, int[] srcPos, 
                                                    int[] trgDims, byte[] trg, int[] trgPos, 
                                                    int[] size, byte val)
    {
        if (srcDims == null || srcDims.length != 3 || src == null || 
            src.length != srcDims[0] * srcDims[1] * srcDims[2] ||
            trgDims == null || trgDims.length != 3 || trg == null || 
            trg.length != trgDims[0] * trgDims[1] * trgDims[2])
            return;
        int[] sp = new int[] {srcPos[0], srcPos[1], srcPos[2]}, 
              tp = new int[] {trgPos[0], trgPos[1], trgPos[2]}, 
              s  = new int[] {size[0], size[1], size[2]};
        if (recomputeCopyLimits(srcDims, trgDims, sp, tp, s))
            for (int i = 0; i < s[2]; i++)
                for (int j = 0; j < s[1]; j++)
                    for (int k = 0, 
                             l = ((i +  sp[2]) * srcDims[1] + j + sp[1]) * srcDims[0] + sp[0], 
                             m = ((i +  tp[2]) * trgDims[1] + j + tp[1]) * trgDims[0] + tp[0]; 
                             k < s[0]; 
                             k++, l++, m++) 
                        if (src[l] != 0)
                            trg[m] = val;
    }
    
}
