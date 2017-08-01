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
package pl.edu.icm.visnow.lib.utils.numeric.fieldAveraging;

import java.util.HashMap;
import java.util.Map;
import pl.edu.icm.visnow.lib.utils.numeric.minimization.GradVal;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public abstract class FieldAveraging implements GradVal
{
    protected boolean     correctInput = false;
    protected float       volumeWeight = .1f;
    protected float       deformationWeight = 10;
    protected float[]     spatialWeights;
    protected boolean     gdebug = false;
    protected int         nThreads = 1;
    protected int[][]     trgDims;
    protected float[][]   targets;
    protected int[]       ctrlDims;
    protected int[]       avgDims;
    protected int         nAvg;
    protected float[]     vol0 = null;
    protected Map<String, Double> variables = new HashMap<>();
    protected long        totalMillis = 0;
    protected int         evaluations = 0;
    protected int         nCtrl, nCtrlTotal;
    protected int         density;
    protected int         nAvgs;
    protected float       matchEnergy, deformationEnergy, volumeEnergy;

    protected int N = 0;
    protected float[]     avgData;
    protected float[]     stddevData;
    protected int[][][]   mBoxOff = new int[][][]{{{0, 2, 4, 6}, {1, 3, 5, 7}},
                                                {{0, 1, 4, 5}, {2, 3, 6, 7}},
                                                {{0, 1, 2, 3}, {4, 5, 6, 7}}};
    protected int[][][]   boxOff = new int[3][2][4];

    protected float[][]   coeffs = null;
    protected float[][]   dCoeffs = null;
    protected float[][]   d2Coeffs = null;
    
    
    protected float     shortNorm = 1;
    
    public FieldAveraging(int       problemDim,
                            int[]     ctrlDims, int[]      avgDims,
                            int[][]   trgDims,  float[][] targets,
                            int nThreads,
                            float    deformationWeight, float volumeWeight)
    {
        if (ctrlDims == null || ctrlDims.length != problemDim)
            return;
        density = (int) (Math.ceil((avgDims[0] - 1.) / (ctrlDims[0] - 1.)));
        shortNorm = (float)(Short.MAX_VALUE) / density;
        for (int i = 1; i < problemDim; i++) 
            if (Math.ceil((avgDims[0] - 1.) / (ctrlDims[0] - 1.)) != density)
                return;
        N = targets.length;
        vol0 = new float[N];
        for (int n = 0; n < N; n++) {
            if (trgDims[n] == null || trgDims[n].length != problemDim)
                return;
            int nTrg = 1;
            for (int i = 0; i < problemDim; i++)
                nTrg *= trgDims[n][i];
            if (targets[n] == null || targets[n].length != nTrg)
                return;
            vol0[n] = 1;
        }
        
        this.ctrlDims = ctrlDims;
        this.avgDims = avgDims;
        nCtrl = 1;
        for (int i = 0; i < problemDim; i++) {
            nCtrl *= ctrlDims[i];
            nAvg *= avgDims[i];
        }
        nCtrlTotal = N * nCtrl;
        avgData = new float[nAvgs];
        stddevData = new float[nAvgs];
        this.trgDims = trgDims;
        this.targets = targets;
        this.nThreads = nThreads;
        this.deformationWeight = deformationWeight;
        this.volumeWeight = volumeWeight;
        this.vol0 = vol0;
    }

    public abstract double computeValGrad(float[] point, float[] gradient);


    public abstract float[] getDisplacedCoords(int nn, float[] coords, int scale);

    public abstract float[] getFullDisplacedCoords(float[] ctrlCoords);

    public float[] getAverageData()
    {
        return avgData;
    }

    public float[] getTargetData(int n)
    {
        return targets[n];
    }

    public int[] getTargetDataDims(int n)
    {
        return trgDims[n];
    }
    
    @Override
    public Map<String, Double> getVariables()
    {
        return variables;
    }
    
    @Override
    public void setNThreads(int nThreads)
    {
        this.nThreads = nThreads;
    }

    public float getVolumeEnergy()
    {
        return volumeEnergy;
    }
    public long getTotalMillis() {
        return totalMillis;
    }

    public int getEvaluations() {
        return evaluations;
    }

    public void resetTimer()
    {
        totalMillis = 0;
        evaluations = 0;
    }

    public void setDeformationWeight(float deformationWeight) {
        this.deformationWeight = deformationWeight;
    }

    public void setVolumeWeight(float volumeWeight)
    {
        this.volumeWeight = volumeWeight;
    }

    public void setSpatialWeights(float[] weights) 
    {
        spatialWeights = weights;
    }

    public void setGdebug(boolean gdebug) {
        this.gdebug = gdebug;
    }
    

    public float getMatchEnergy()
    {
        return matchEnergy;
    }

}
