//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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

package pl.edu.icm.visnow.lib.utils.numeric.fieldFitting;

import java.util.HashMap;
import java.util.Map;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.utils.numeric.minimization.GradVal;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public abstract class FieldFitting implements GradVal
{
    protected boolean  correctInput = false;
    protected float[]  spatialWeights = null;
    protected float    volumeWeight = .1f;
    protected float    deformationWeight = 10;
    protected boolean  gdebug = false;
    protected int      nThreads = 1;
    protected int[]    ctrlDims;
    protected float[]  ctrlCoords;
    protected int[]    srcDims;
    protected float[]  source;
    protected int[]    trgDims;
    protected float[]  target;
    protected int      nCtrl, nSrc, nTrg;
    protected int      density;
    protected short[]  mask = null;
    protected float[][] coeffs = null;
    protected float    cnfWeight = .1f;
    protected float    isoWeight = .1f;
    protected float    vol0 = 1;
    protected float    shortNorm = 1;
    
    protected float[] matchGradient;
    protected float[] deformationGradient;
    protected float   matchEnergy, deformationEnergy, volumeEnergy;
    protected Map<String, Double> variables = new HashMap<>();
    protected long    totalMillis = 0;
    protected int     evaluations = 0;
    
    public FieldFitting(int problemDim,
                        int[] ctrlDims, float[] ctrlCoords,
                        int[] srcDims,  float[] source,
                        int[] trgDims,  float[] target,
                        DataArray mask, int nThreads,
                        float deformationWeight, float volumeWeight, 
                        float vol0)
    {
        nCtrl = nSrc = nTrg = 1;
        for (int i = 0; i < problemDim; i++) {
            nCtrl *= ctrlDims[i];
            nSrc  *= srcDims[i];
            nTrg  *= trgDims[i];
        }
        if (3 * nCtrl != ctrlCoords.length ||
            nSrc != source.length ||
            nTrg != target.length)
            return;
        this.ctrlDims   = ctrlDims;
        this.ctrlCoords = ctrlCoords;
        this.srcDims    = srcDims;
        this.source = source;
        this.trgDims    = trgDims;
        this.target     = target;
        if (mask == null) {
            this.mask = new short[nSrc];
            for (int i = 0; i < nSrc; i++)
                this.mask[i] = Short.MAX_VALUE;
        } else
            this.mask = mask.getRawShortArray().getData();
        this.nThreads = nThreads;
        this.deformationWeight = deformationWeight;
        this.vol0 = vol0;
        matchGradient = new float[ctrlCoords.length];
        deformationGradient = new float[ctrlCoords.length];
    }
    
    protected void setStandardVariableMap()
    {
        variables.put("match energy", 0.);
        variables.put("deformation energy", 0.);
        variables.put("volume energy", 0.);
    }
    

    abstract public float[] getDisplacedCoords(float[] coords);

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

    public float getDeformationEnergy()
    {
        return deformationEnergy;
    }

    public float[] getDeformationGradient()
    {
        return deformationGradient;
    }

    public float getVolumeEnergy()
    {
        return volumeEnergy;
    }

    public float getMatchEnergy()
    {
        return matchEnergy;
    }
    

}
