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

package pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology;

import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.utils.MatrixMath;
import pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology.TopologyCore.Singularity;
import static pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology.TopologyCore.Singularity.*;

/**
 *
 * @author know
 */


public class Regular2DTopology extends TopologyCore
{
    
    protected RegularField inField;
    protected DataArray vectors;

    public Regular2DTopology(RegularField inField, DataArray vectors)
    {
        this.inField = inField;
        this.vectors = vectors;
    }

    @Override
    public Singularity localVectorFieldBehavior(float[][] crds, float[][] vals, float[] zero, float[] eigenvals, float[][] eigenvects)
    {
        int n = crds.length;
        int dim = n - 1;
        float[] v = new float[n];
        float[][] A = new float[dim][dim];
        float[] b = new float[dim];
        for (int i = 0; i < dim; i++) {  //for each coordinate
            boolean signChange = false;
            for (int j = 0; j < n; j++) {
                v[j] = vals[j][i];
                if (v[j] * v[0] <= 0)
                    signChange = true;
            }
            if (!signChange)
                return NONE; // same sign of i-th coordinate for all vertices - no zero of V inside
            for (int j = 0; j <dim; j++) {
                A[i][j] = v [j + 1] - v[0];
            }
            b[i] = -v[0];
        }
        float[] tZero = dim == 2 ? MatrixMath.lsolve2x2(A, b) : MatrixMath.lsolve3x3(A, b);
        System.arraycopy(tZero, 0, zero, 0, dim);
        float s = 0;
        for (int i = 0; i < dim; i++) {
            if (zero[i] < 0 || zero[i] > 1)
                return NONE;
            s += zero[i];
        }
        if (s > 1)
            return NONE;
        return SOURCE2D;
    }
    
    public Singularity localVectorFieldBehavior(int index, boolean upper, float[] zero, float[] eigenvals, float[][] eigenvects)
    {
        int[] dims = inField.getDims();
        int[] verts = upper ? new int[]{index, index + 1, index + dims[0] + 1} :  new int[]{index, index + dims[0] + 1, index + dims[0]};
        float[][] crds = new float[3][2];
        float[][] vals = new float[3][];
        for (int i = 0; i < 3; i++) {
            vals[i] = vectors.getFloatElement(verts[i]);
            int i0 = verts[i] % dims[0];
            int i1 = verts[i] / dims[0];
            float[] c = inField.getGridCoords(i0, i1);
            System.arraycopy(c, 0, crds[i], 0, 2);
        }
        Singularity localSingularity = localVectorFieldBehavior(crds, vals, zero, eigenvals, eigenvects);
        return localSingularity;
    }
    
    public static void main(String[] args)
    {
        float[][] coords = {{0,0,0},{1,0,0},{0,1,0}};
        float[][] vals = {{-1,-1.5f,0},{1,.5f,0},{-1.5f, 1,0}};
        float[] zero = new float[2];
        new Regular2DTopology(null,null).localVectorFieldBehavior(coords, vals, zero, null, null);
        System.out.println(""+zero[0]+" "+zero[1]);
    }

}
