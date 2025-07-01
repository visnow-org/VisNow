/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.utils.flowVisualizationUtils;

import java.util.Arrays;
import org.apache.log4j.Logger;

import org.visnow.vn.lib.utils.numeric.ODE.Deriv;
import org.visnow.vn.lib.utils.numeric.ODE.RungeKutta;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.cells.SimplexPosition;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PolystripCellArray;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;

import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.engine.core.ProgressAgent;
import static org.visnow.vn.lib.utils.flowVisualizationUtils.StreamlinesShared.*;
import org.visnow.vn.lib.utils.interpolation.FieldPosition;


/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 * 
 * Revisions above 564 modified by Szymon Jaranowski (s.jaranowski@icm.edu.pl),
 * University of Warsaw, Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class ComputeIrregularFieldStreamlines extends StreamlinesGeometryCore
{
    private static final Logger LOGGER = Logger.getLogger(ComputeIrregularFieldStreamlines.class);
    
    private final IrregularField inField;
    private FieldPosition[][] trajectoryPositions;
    
    public ComputeIrregularFieldStreamlines(IrregularField inField, float baseScale, 
                                            Parameters parameters, 
                                            StreamlinePresentationParams presentationParams, 
                                            Field startField, ProgressAgent progressAgent)
    {
        super(inField, baseScale, parameters, presentationParams, startField, progressAgent);
        this.inField = inField;
        if (inField.getGeoTree() == null) {
            LOGGER.info("creating cell tree");
            long start = System.currentTimeMillis();
            inField.createGeoTree();
            LOGGER.info("cell tree created in " + ((float) (System.currentTimeMillis() - start)) / 1000 + "seconds");
        }
        this.progressAgent = progressAgent;
    }
    
    public ComputeIrregularFieldStreamlines(IrregularField inField, float baseScale, 
                                            Parameters parameters, 
                                            StreamlinePresentationParams presentationParams, 
                                            Field startField)
    {
        this(inField, baseScale, parameters, presentationParams, startField, null);
    }

    @Override
    public void setStartPoints()
    {   
        if (startField == null)
            return;
        float[] tmpStartCoords;
        if (startField instanceof RegularField && !startField.hasCoords())
            tmpStartCoords = ((RegularField)startField).getCoordsFromAffine().getData();
        else
            startCoords = tmpStartCoords = startField.getCoords(0).getData();
        nTrajects = nSrc = (int) startField.getNNodes();
        if (inField.getTrueNSpace() == 3) 
            return;
        int k = inField.getTrueNSpace();
        startCoords = new float[inField.getTrueNSpace() * nSrc];
        for (int i = 0; i < nSrc; i++)
            System.arraycopy(tmpStartCoords, 3 * i, startCoords, k * i, k);
    }
    
    @Override
    public synchronized void updateStreamlines()
    {
        super.updateStreamlines();
        setStartPoints();
        trajectoryPositions = new FieldPosition[nSrc][nSteps];
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new Streamline(iThread, nThreads));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        nTrajects = 0;
        nvert = 0;
        int nseg = 0;
        
        for (int i = 0; i < nSrc; i++) 
            if (stepXt[i][1] - stepXt[i][0] > 2) {
                nTrajects += 1;
                nvert += stepXt[i][1] - stepXt[i][0];
                nseg += stepXt[i][1] - stepXt[i][0] - 1;
            }
        if (nTrajects == 0)
            return;
        int[] steps = new int[nvert];
        FieldPosition[] nodes = new FieldPosition[nvert];
        float[] crds = new float[3 * nvert];
        vectors = new float[trueDim * nvert];
        for (int i = 0, j = 0; i < nTrajects; i++) {
            if (stepXt[i][1] - stepXt[i][0] < 2)
                continue;
            int[]  polyline = new int[stepXt[i][1] - stepXt[i][0]];
            for (int k = stepXt[i][0], l = 0; k < stepXt[i][1]; k++, j++, l++) {
                try {
                    
                steps[j] = k;
                polyline[l] = j;
                nodes[j] = trajectoryPositions[i][l];
                System.arraycopy(rawCoords[i], trueDim * l, crds, 3 * j, trueDim);
                } catch (Exception e) {
                    System.out.printf("i = %3d   k = %3d   l = %3d   j = %d%n",
                                       i, k, l, j);
                }
            }
            polylines.add(polyline);
        }
        coords = new FloatLargeArray(crds);
        rawCoords = null;
        byte[] edgeOrientations = new byte[nseg];
        Arrays.fill(edgeOrientations, (byte)1);
        outField = new IrregularField(nvert);
        outField.setCurrentCoords(coords);
        DataArray da = DataArray.create(steps, 1, "steps");
        da.recomputeStatistics(true);
        outField.addComponent(da);
        PolystripCellArray streamLines = new PolystripCellArray(CellType.SEGMENT, polylines, edgeOrientations, null);
        CellSet cellSet = new CellSet(inField.getName() + " " + inField.getComponent(parameters.get(COMPONENT)).getName() + " streamlines");
        cellSet.setBoundaryCellArray(streamLines);
        cellSet.setCellArray(streamLines);
        outField.addCellSet(cellSet);
        for (DataArray inDA : inField.getComponents())
            outField.addComponent(FieldPosition.interpolate(nodes, inDA));
    }

    private class Streamline implements Runnable
    {
        private final int iThread;
        private final int nThreads;
        private final SimplexPosition interp = new SimplexPosition(new int[4], new float[4], null);
        private final IrregularVectInterpolate vInt = new IrregularVectInterpolate(inField, interp);

        public Streamline(int iThread, int nThreads)
        {
            this.iThread = iThread;
            this.nThreads = nThreads;
        }
        
        @Override
        public void run()
        {
            float[] x0 = new float[trueDim];
            for (int n = iThread; n < nSrc; n += nThreads) {
                progressAgent.increase();
                if (mask != null && mask[n] == 0) {
                    for (int i = 0; i < rawCoords[n].length; i += trueDim) 
                        System.arraycopy(startCoords, trueDim * n,   rawCoords[n], i, trueDim);
                    continue;
                }
                try {
                    System.arraycopy(startCoords, trueDim * n, x0, 0, x0.length);
                        stepXt[n] =  RungeKutta.fourthOrderRK(vInt, x0, effectiveScale, nBackward, 
                                                              rawCoords[n],   trajectoryPositions[n]);
                } catch (Exception e) {
                }
            }
        }
    }
    
    private class IrregularVectInterpolate extends Deriv
    {
        private final IrregularField fld;
        private final SimplexPosition interp;

        public IrregularVectInterpolate(IrregularField fld, SimplexPosition interp)
        {
            this.fld = fld;
            this.interp = interp;
        }

        @Override
        public float[] derivn(float[] y) throws Exception
        {
            if (fld.getFieldCoords(y, interp)) {
                float[] q = new float[]{0, 0, 0};
                for (int i = 0; i < vlen + 1; i++) {
                    int k = vlen * interp.getVertices()[i];
                    for (int j = 0; j < vlen; j++)
                        q[j] += interp.getCoords()[i] * vects.get(k + j);
                }
                return q;
            } else
                return null;
        }

        public FieldPosition getPosition(int n)
        {
            return new FieldPosition(n, n, interp.getVertices(), interp.getCoords());
        }
    }
}
