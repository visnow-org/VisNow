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

package org.visnow.vn.lib.basic.mappers.Skeletonizer;

import org.visnow.jscic.RegularField;
import org.visnow.jlargearrays.LargeArray;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Compute3D extends SkeletonCompute
{

    public Compute3D()
    {
    }

    public Compute3D(RegularField inField, SkeletonizerParams params)
    {
        this.params = params;
        setInField(inField);
    }

    private class ComputeSetBoundary3D implements Runnable
    {

        int iThread = 0, cSet = 0;

        public ComputeSetBoundary3D(int iThread, int cSet)
        {
            this.iThread = iThread;
            this.cSet = cSet;
        }

        @Override
        public void run()
        {
            for (int i2 = (iThread * dims[2]) / nThreads; i2 < ((iThread + 1) * dims[2]) / nThreads; i2++) {
                if (iThread == 0)
                    fireStatusChanged((i2 * .1f) / dims[2]);
                if (i2 == 0 || i2 == dims[2] - 1)
                    continue;
                for (int i1 = 1; i1 < dims[1] - 1; i1++)
                    for (int i0 = 1, i = (i2 * dims[1] + i1) * dims[0] + 1; i0 < dims[0] - 1; i0++, i++)
                        if (bData[i] == cSet)
                            boundaryDistance[i] = BIGVAL;
                        else {
                            for (int j = 0; j < nNeighb; j++)
                                if (bData[i + off[j]] == cSet) {
                                    boundaryDistance[i] = -1;
                                    nodeQueue.insert(i);
                                    break;
                                }
                        }
            }
        }
    }

    private class ComputeThresholdBoundary3D implements Runnable
    {

        int iThread = 0;

        public ComputeThresholdBoundary3D(int iThread)
        {
            this.iThread = iThread;
        }

        @Override
        public void run()
        {
            int nB = 0;
            for (int i2 = (iThread * dims[2]) / nThreads; i2 < ((iThread + 1) * dims[2]) / nThreads; i2++) {
                if (iThread == 0)
                    fireStatusChanged((i2 * .1f) / dims[2]);
                if (i2 == 0 || i2 == dims[2] - 1)
                    continue;
                for (int i1 = 1; i1 < dims[1] - 1; i1++)
                    for (int i0 = 1, i = (i2 * dims[1] + i1) * dims[0] + 1; i0 < dims[0] - 1; i0++, i++) {
                        if (bData[i] != 0)
                            boundaryDistance[i] = BIGVAL;
                        else {
                            for (int j = 0; j < nNeighb; j++) {
                                if (bData[i + off[j]] != 0) {
                                    boundaryDistance[i] = -1;
                                    nodeQueue.insert(i);
                                    nB += 1;
                                    break;
                                }
                            }
                        }
                    }
            }
            System.out.println("" + nB + "on Boundary");
            
        }
    }


    @Override
    protected void setBoundaryData(int cSet)
    {
        bData = inData.getRawByteArray().getData();
        if (mask != null)
            for (int m = 0; m < mask.length(); m++)
                if (!mask.getBoolean(m))
                    bData[m] = 0;
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new ComputeSetBoundary3D(iThread, cSet));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            }catch (InterruptedException e) {
            }
        for (int i2 = 1; i2 < dims[2] - 1; i2++) {
            fireStatusChanged((i2 * .1f) / dims[2]);
            for (int i1 = 1; i1 < dims[1] - 1; i1++)
                for (int i0 = 1, i = (i2 * dims[1] + i1) * dims[0] + 1; i0 < dims[0] - 1; i0++, i++)
                    if (bData[i] == cSet) {
                        boundaryDistance[i] = BIGVAL;
                        for (int j = 0; j < nNeighb; j++)
                            if (bData[i + off[j]] != cSet) {
                                boundaryDistance[i] = -1;
                                nodeQueue.insert(i);
                                break;
                            }
                    }
        }
        fillOut3DMargins(boundaryDistance, dims, (byte) 0);
        // outd is now initialized by: 0 if outside on 1 voxel wide margim, -1 if on the boundary, MAXVAL if inside
        // nodeQueue is initialized as the list of indices of boundary voxels
    }

    @Override
    protected void setBoundaryData()
    {
        fireActivityChanged("finding volume boundary");
        LargeArray sData = inData.getRawArray();
        int nIn = 0;
        for (int m = 0; m < ndata; m++) {
            bData[m] = (sData.getDouble(m) > threshold) == above ? (byte) 0xff : 0;
            if (bData[m] != 0)
                nIn +=  1;
        }
        System.out.println("" + nIn + " in area");
        if (mask != null)
            for (int m = 0; m < mask.length(); m++)
                if (!mask.getBoolean(m))
                    bData[m] = 0;
        nThreads = 1;
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new ComputeThresholdBoundary3D(iThread));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            }catch (InterruptedException e) {
            }
        // bdata is now binary map of inside skeletonized area (255) and outside or masked (0)
        fillOut3DMargins(boundaryDistance, dims, (byte) 0);
        // outd is now initialized by: 0 if outside or on 1 voxel wide margin, -1 if on the boundary, MAXVAL if inside
        // nodeQueue is initialized as the list of indices of boundary voxels

    }
    
    public static void fillOut3DMargins(short[] data, int[] dims, short val)
    {
        int vlen = data.length / (dims[0] * dims[1] * dims[2]);
        if (data.length != vlen * dims[0] * dims[1] * dims[2]) {
            return;
        }
        int k = dims[0] - 1;
        for (int i2 = 0; i2 < dims[2]; i2++) {
            for (int i1 = 0; i1 < dims[1]; i1++) {
                data[(i2 * dims[1] + i1) * dims[0]] = data[(i2 * dims[1] + i1) * dims[0] + k] = val;
            }
        }
        k = dims[0] * (dims[1] - 1);
        for (int i2 = 0; i2 < dims[2]; i2++) {
            for (int i0 = 0; i0 < dims[0]; i0++) {
                data[i2 * dims[1] * dims[0] + i0] = data[i2 * dims[1] * dims[0] + i0 + k] = val;
            }
        }
        k = dims[0] * dims[1] * (dims[2] - 1);
        for (int i1 = 0; i1 < dims[1]; i1++) {
            for (int i0 = 0; i0 < dims[0]; i0++) {
                data[dims[0] * i1 + i0] = data[dims[0] * i1 + i0 + k] = val;
            }
        }
    }


    @Override
    protected void clearOutDMargins()
    {
        int k = dims[0] - 1;
        for (int i2 = 0; i2 < dims[2]; i2++)
            for (int i1 = 0; i1 < dims[1]; i1++)
                boundaryDistance[(i2 * dims[1] + i1) * dims[0]]
                    = boundaryDistance[(i2 * dims[1] + i1) * dims[0] + k] = 0;
        k = dims[0] * (dims[1] - 1);
        for (int i2 = 0; i2 < dims[2]; i2++)
            for (int i0 = 0; i0 < dims[0]; i0++)
                boundaryDistance[i2 * dims[1] * dims[0] + i0]
                    = boundaryDistance[i2 * dims[1] * dims[0] + i0 + k] = 0;
        k = dims[0] * dims[1] * (dims[2] - 1);
        for (int i1 = 0; i1 < dims[1]; i1++)
            for (int i0 = 0; i0 < dims[0]; i0++)
                boundaryDistance[dims[0] * i1 + i0]
                    = boundaryDistance[dims[0] * i1 + i0 + k] = 0;
    }

    public static void main(String[] args)
    {
        int[] dims = new int[]{1000,1000, 1000};
        int n = dims[0] * dims[1] * dims[2];
        long t0 = System.currentTimeMillis();
        int nbdr = 0;
//        for (int i = 0; i < n; i++) {
//            int ii = i;
//            for (int j = 0; j < dims.length; j++) {
//                if (ii % dims[j] == 0 || ii % dims[j] == dims[j] - 1) {
//                    nbdr += 1;
//                    break;
//                }
//                ii /= dims[j];
//            }
//        }
//        System.out.println(""+nbdr+" "+(System.currentTimeMillis()-t0));
        t0 = System.currentTimeMillis();
        nbdr = 0;
        int[] ind = new int[dims.length];
        for (int i = 0; i < n; i++, ind[0] += 1) {
            for (int j = 0; j < dims.length - 1; j++) {
                if (ind[j] == dims[j]) {
                    ind[j] = 0;
                        ind[j + 1] += 1;
                }
            }
            for (int j = 0; j < dims.length; j++) {
                if (ind[j] == 0 || ind[j] == dims[j] - 1) {
                    nbdr += 1;
                    break;
                }
            }
        }
        System.out.println(""+nbdr+" "+(System.currentTimeMillis()-t0));
        t0 = System.currentTimeMillis();
        nbdr = 0;
        for (int i2 = 0; i2 < dims[2]; i2++) 
            for (int i1 = 0; i1 < dims[1]; i1++)
                for (int i0 = 0; i0 < dims[0]; i0++) {
                    if ((i2 == 0 || i2 == dims[2] - 1) || (i1 == 0 || i1 == dims[1] - 1) || (i0 == 0 || i0 == dims[0] - 1))
                        nbdr += 1;
        }
        System.out.println(""+nbdr+" "+(System.currentTimeMillis()-t0));
    }
}
