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
package pl.edu.icm.visnow.lib.basic.mappers.TimeDependentStreamlines;

import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
abstract public class ComputeStreamlines
{

    protected IrregularField outField = null;
    protected int trueDim = 3;
    protected int nSpace = 3;
    protected float[] startCoords = null;
    protected float[] startTimes = null;
    protected Params params = null;
    protected int nSrc;
    protected float startTime = 0, endTime = 1;
    protected int nTimeSteps = 1;
    protected int nIntegrationSteps = 1;
    protected int nSteps = 1;
    protected float integrationStep = 1;
    protected float[][] timeCoords = null;
    protected float[][] trajectoriesCoords = null;
    protected float[][] trajectoriesVects = null;
    protected int[] realSteps = null;
    protected TimeData vects = null;
    protected int vlen = 3;
    protected float eps0 = .1f, eps1 = .1f;
    protected int nThreads;
    protected int[] indices = null;

    public ComputeStreamlines(Field inField, Params params)
    {
        this.params = params;
        trueDim = inField.getTrueNSpace();
//        vects = inField.getComponent(params.getVectorComponent()).getTimeData();
        vlen = inField.getComponent(params.getVectorComponent()).getVectorLength();
        nThreads = pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
    }

    public void setStartPoints(Field startPoints)
    {
        nSrc = (int) startPoints.getNNodes();
        if (startPoints.getCoords() != null)
            startCoords = startPoints.getCoords(0).getData();
        else if (startPoints instanceof RegularField)
            startCoords = ((RegularField) startPoints).getCoordsFromAffine().getData();
    }

    public void computeStreamlines()
    {
        startTime = params.getStartTime();
        endTime = params.getEndTime();
        nTimeSteps = params.getNTimeSteps();
        nIntegrationSteps = params.getNIntegrationSteps();
        nSteps = nTimeSteps * nIntegrationSteps + 1;
        integrationStep = (endTime - startTime) / (nTimeSteps * nIntegrationSteps);
        timeCoords = new float[nSteps][nSpace * nSrc * (nTimeSteps + 1)];
        trajectoriesCoords = new float[nSrc * (nTimeSteps + 1)][nSpace * nSteps];
        trajectoriesVects = new float[nSrc * (nTimeSteps + 1)][nSpace * nSteps];
        realSteps = new int[nSrc * (nTimeSteps + 1)];
        for (int i = 0; i < nSteps; i++) {
            float[] c = timeCoords[i];
            for (int j = 0; j < nSrc; j++)
                for (int k = 0; k <= nTimeSteps; k++)
                    System.arraycopy(startCoords, nSpace * j,
                                     c, nSpace * ((nTimeSteps + 1) * j + k), nSpace);
        }
        for (int i = 0; i < nSrc; i++)
            for (int j = 0; j <= nTimeSteps; j++) {
                float[] c = trajectoriesCoords[(nTimeSteps + 1) * i + j];
                for (int k = 0; k <= nSteps; k++)
                    System.arraycopy(startCoords, nSpace * i,
                                     c, nSpace * k, nSpace);
            }
        updateStreamlines();
    }

    abstract void updateStreamlines();

    public IrregularField getOutField()
    {
        return outField;
    }

    public float[][] getCoords()
    {
        return timeCoords;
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

}
