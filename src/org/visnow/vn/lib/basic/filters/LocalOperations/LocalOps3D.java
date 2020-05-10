//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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

package org.visnow.vn.lib.basic.filters.LocalOperations;

import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.ProgressAgent;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class LocalOps3D implements LocalOps
{
    ProgressAgent progressAgent;

    private int radius = 1;
    private int[] dims = null;
    private boolean[][][] inside = null;

    public RegularField compute(RegularField inField, int radius, String sequence)
    {
        return compute(inField, radius, sequence, ProgressAgent.getDummyAgent());
    }

    public RegularField compute(RegularField inField, int radius, String sequence, ProgressAgent progressAgent)
    {
        this.progressAgent = progressAgent;
//        if (inField == null)
//            return null;
        this.radius = radius;
        dims = inField.getDims();
        for (int i = 0; i < dims.length; i++)
            if (dims[i] < 2 * radius + 2)
                return inField;
        inside = new boolean[2 * radius + 1][2 * radius + 1][2 * radius + 1];
        for (int i = -radius; i <= radius; i++)
            for (int j = -radius; j <= radius; j++)
                for (int k = -radius; k <= radius; k++)
                    inside[i + radius][j + radius][k + radius] = Math.round((double) i * i + j * j + k * k) <= radius * radius;
        int nData, n;
        nData = dims[0] * dims[1] * dims[2];

        byte[] outBData = null;
        short[] outSData = null;
        int[] outIData = null;
        float[] outFData = null;
        double[] outDData = null;
        byte[] tmpBData = null;
        short[] tmpSData = null;
        int[] tmpIData = null;
        float[] tmpFData = null;
        double[] tmpDData = null;
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];

        RegularField outField = new RegularField(dims);
        outField.setAffine(inField.getAffine());
        outField.setPreferredExtents(inField.getPreferredExtents(), inField.getPreferredPhysicalExtents());
        for (n = 0; n < inField.getNComponents(); n++) {
            DataArray dataArr = inField.getComponent(n);
            if (dataArr.getVectorLength() != 1)
                continue;
            switch (dataArr.getType()) {
                case FIELD_DATA_BYTE:
                    outBData = dataArr.getRawByteArray().getData();
                    tmpBData = new byte[nData];
                    break;
                case FIELD_DATA_SHORT:
                    outSData = dataArr.getRawShortArray().getData();
                    tmpSData = new short[nData];
                    break;
                case FIELD_DATA_INT:
                    outIData = dataArr.getRawIntArray().getData();
                    tmpIData = new int[nData];
                    break;
                case FIELD_DATA_FLOAT:
                    outFData = dataArr.getRawFloatArray().getData();
                    tmpFData = new float[nData];
                    break;
                case FIELD_DATA_DOUBLE:
                    outDData = dataArr.getRawDoubleArray().getData();
                    tmpDData = new double[nData];
                    break;
            }
            for (int s = 0; s < sequence.length(); s++)
                switch (dataArr.getType()) {
                    case FIELD_DATA_BYTE:
                        System.arraycopy(outBData, 0, tmpBData, 0, nData);
                        for (int i = 0; i < workThreads.length; i++) {
                            workThreads[i] = new Thread(new FilterByteArray(nThreads, i, outBData, tmpBData,
                                                                            sequence.charAt(s) == 'd' || sequence.charAt(s) == 'D'));
                            workThreads[i].start();
                        }
                        for (int i = 0; i < workThreads.length; i++)
                            try {
                                workThreads[i].join();
                            } catch (Exception e) {
                            }
                        break;
                    case FIELD_DATA_SHORT:
                        System.arraycopy(outSData, 0, tmpSData, 0, nData);
                        for (int i = 0; i < workThreads.length; i++) {
                            workThreads[i] = new Thread(new FilterShortArray(nThreads, i, outSData, tmpSData,
                                                                             sequence.charAt(s) == 'd' || sequence.charAt(s) == 'D'));
                            workThreads[i].start();
                        }
                        for (int i = 0; i < workThreads.length; i++)
                            try {
                                workThreads[i].join();
                            } catch (Exception e) {
                            }
                        break;
                    case FIELD_DATA_INT:
                        System.arraycopy(outIData, 0, tmpIData, 0, nData);
                        for (int i = 0; i < workThreads.length; i++) {
                            workThreads[i] = new Thread(new FilterIntArray(nThreads, i, outIData, tmpIData,
                                                                           sequence.charAt(s) == 'd' || sequence.charAt(s) == 'D'));
                            workThreads[i].start();
                        }
                        for (int i = 0; i < workThreads.length; i++)
                            try {
                                workThreads[i].join();
                            } catch (Exception e) {
                            }
                        break;
                    case FIELD_DATA_FLOAT:
                        System.arraycopy(outFData, 0, tmpFData, 0, nData);
                        for (int i = 0; i < workThreads.length; i++) {
                            workThreads[i] = new Thread(new FilterFloatArray(nThreads, i, outFData, tmpFData,
                                                                             sequence.charAt(s) == 'd' || sequence.charAt(s) == 'D'));
                            workThreads[i].start();
                        }
                        for (int i = 0; i < workThreads.length; i++)
                            try {
                                workThreads[i].join();
                            } catch (Exception e) {
                            }
                        break;
                    case FIELD_DATA_DOUBLE:
                        System.arraycopy(outDData, 0, tmpDData, 0, nData);
                        for (int i = 0; i < workThreads.length; i++) {
                            workThreads[i] = new Thread(new FilterDoubleArray(nThreads, i, outDData, tmpDData,
                                                                              sequence.charAt(s) == 'd' || sequence.charAt(s) == 'D'));
                            workThreads[i].start();
                        }
                        for (int i = 0; i < workThreads.length; i++)
                            try {
                                workThreads[i].join();
                            } catch (Exception e) {
                            }
                        break;
                }
            switch (dataArr.getType()) {
                case FIELD_DATA_BYTE:
                    outField.addComponent(DataArray.create(outBData, 1, dataArr.getName() + sequence, dataArr.getUnit(), dataArr.getUserData()));
                    break;
                case FIELD_DATA_SHORT:
                    outField.addComponent(DataArray.create(outSData, 1, dataArr.getName() + sequence, dataArr.getUnit(), dataArr.getUserData()));
                    break;
                case FIELD_DATA_INT:
                    outField.addComponent(DataArray.create(outIData, 1, dataArr.getName() + sequence, dataArr.getUnit(), dataArr.getUserData()));
                    break;
                case FIELD_DATA_FLOAT:
                    outField.addComponent(DataArray.create(outFData, 1, dataArr.getName() + sequence, dataArr.getUnit(), dataArr.getUserData()));
                    break;
                case FIELD_DATA_DOUBLE:
                    outField.addComponent(DataArray.create(outDData, 1, dataArr.getName() + sequence, dataArr.getUnit(), dataArr.getUserData()));
                    break;
            }
        }
//        if (outField.getNComponents() > 0)
        return outField;
//        else
//            return null;
    }

    class FilterByteArray implements Runnable
    {

        int from;
        int to;
        boolean dilate;
        byte[] outData;
        byte[] tmpData;
        int slice = dims[1] * dims[0];

        public FilterByteArray(int nThreads, int iThread, byte[] outData, byte[] tmpData, boolean dilate)
        {
            from = dims[2] * iThread / nThreads;
            to = dims[2] * (iThread + 1) / nThreads;
            this.tmpData = tmpData;
            this.outData = outData;
            this.dilate = dilate;
        }

        public void run()
        {
            for (int k = from, m = from * slice; k < to; k++) {
                progressAgent.increase();

                int k0 = k - radius;
                if (k0 < 0)
                    k0 = 0;
                int k1 = k + radius + 1;
                if (k1 > dims[2])
                    k1 = dims[2];
                for (int j = 0; j < dims[1]; j++) {
                    int j0 = j - radius;
                    if (j0 < 0)
                        j0 = 0;
                    int j1 = j + radius + 1;
                    if (j1 > dims[1])
                        j1 = dims[1];
                    for (int i = 0; i < dims[0]; i++, m++) {
                        int p = 0xff & tmpData[m];
                        int i0 = i - radius;
                        if (i0 < 0)
                            i0 = 0;
                        int i1 = i + radius + 1;
                        if (i1 > dims[0])
                            i1 = dims[0];
                        for (int kk = k0, ks = k0 - k + radius; kk < k1; kk++, ks++)
                            for (int jj = j0, js = j0 - j + radius; jj < j1; jj++, js++)
                                for (int ii = i0, is = i0 - i + radius, l = (kk * dims[1] + jj) * dims[0] + i0; ii < i1; ii++, is++, l++)
                                    if (inside[is][js][ks]) {
                                        int v = 0xff & tmpData[l];
                                        if (v > p && dilate)
                                            p = v;
                                        if (v < p && !dilate)
                                            p = v;
                                    }
                        outData[m] = (byte) (0xff & p);
                    }
                }
            }
        }
    }

    class FilterShortArray implements Runnable
    {

        int from;
        int to;
        boolean dilate;
        short[] outData;
        short[] tmpData;
        int slice = dims[1] * dims[0];

        public FilterShortArray(int nThreads, int iThread, short[] outData, short[] tmpData, boolean dilate)
        {
            from = dims[2] * iThread / nThreads;
            to = dims[2] * (iThread + 1) / nThreads;
            this.outData = outData;
            this.tmpData = tmpData;
            this.dilate = dilate;
        }

        public void run()
        {
            for (int k = from, m = from * slice; k < to; k++) {
                progressAgent.increase();
                int k0 = k - radius;
                if (k0 < 0)
                    k0 = 0;
                int k1 = k + radius + 1;
                if (k1 > dims[2])
                    k1 = dims[2];
                for (int j = 0; j < dims[1]; j++) {
                    int j0 = j - radius;
                    if (j0 < 0)
                        j0 = 0;
                    int j1 = j + radius + 1;
                    if (j1 > dims[1])
                        j1 = dims[1];
                    for (int i = 0; i < dims[0]; i++, m++) {
                        short p = tmpData[m];
                        int i0 = i - radius;
                        if (i0 < 0)
                            i0 = 0;
                        int i1 = i + radius + 1;
                        if (i1 > dims[0])
                            i1 = dims[0];
                        for (int kk = k0, ks = k0 - k + radius; kk < k1; kk++, ks++)
                            for (int jj = j0, js = j0 - j + radius; jj < j1; jj++, js++)
                                for (int ii = i0, is = i0 - i + radius, l = (kk * dims[1] + jj) * dims[0] + i0; ii < i1; ii++, is++, l++)
                                    if (inside[is][js][ks]) {
                                        short v = tmpData[l];
                                        if (v > p && dilate)
                                            p = v;
                                        if (v < p && !dilate)
                                            p = v;
                                    }
                        outData[m] = p;
                    }
                }
            }
        }
    }

    class FilterIntArray implements Runnable
    {

        int from;
        int to;
        boolean dilate;
        int[] outData;
        int[] tmpData;
        int slice = dims[1] * dims[0];

        public FilterIntArray(int nThreads, int iThread, int[] outData, int[] tmpData, boolean dilate)
        {
            from = dims[2] * iThread / nThreads;
            to = dims[2] * (iThread + 1) / nThreads;
            this.outData = outData;
            this.tmpData = tmpData;
            this.dilate = dilate;
        }

        public void run()
        {
            for (int k = from, m = from * slice; k < to; k++) {
                progressAgent.increase();
                int k0 = k - radius;
                if (k0 < 0)
                    k0 = 0;
                int k1 = k + radius + 1;
                if (k1 > dims[2])
                    k1 = dims[2];
                for (int j = 0; j < dims[1]; j++) {
                    int j0 = j - radius;
                    if (j0 < 0)
                        j0 = 0;
                    int j1 = j + radius + 1;
                    if (j1 > dims[1])
                        j1 = dims[1];
                    for (int i = 0; i < dims[0]; i++, m++) {
                        int p = tmpData[m];
                        int i0 = i - radius;
                        if (i0 < 0)
                            i0 = 0;
                        int i1 = i + radius + 1;
                        if (i1 > dims[0])
                            i1 = dims[0];
                        for (int kk = k0, ks = k0 - k + radius; kk < k1; kk++, ks++)
                            for (int jj = j0, js = j0 - j + radius; jj < j1; jj++, js++)
                                for (int ii = i0, is = i0 - i + radius, l = (kk * dims[1] + jj) * dims[0] + i0; ii < i1; ii++, is++, l++)
                                    if (inside[is][js][ks]) {
                                        int v = tmpData[l];
                                        if (v > p && dilate)
                                            p = v;
                                        if (v < p && !dilate)
                                            p = v;
                                    }
                        outData[m] = p;
                    }
                }
            }
        }
    }

    class FilterFloatArray implements Runnable
    {

        int from;
        int to;
        boolean dilate;
        float[] outData;
        float[] tmpData;
        int slice = dims[1] * dims[0];

        public FilterFloatArray(int nThreads, int iThread, float[] outData, float[] tmpData, boolean dilate)
        {
            from = dims[2] * iThread / nThreads;
            to = dims[2] * (iThread + 1) / nThreads;
            this.outData = outData;
            this.tmpData = tmpData;
            this.dilate = dilate;
        }

        public void run()
        {
            for (int k = from, m = from * slice; k < to; k++) {
                progressAgent.increase();
                int k0 = k - radius;
                if (k0 < 0)
                    k0 = 0;
                int k1 = k + radius + 1;
                if (k1 > dims[2])
                    k1 = dims[2];
                for (int j = 0; j < dims[1]; j++) {
                    int j0 = j - radius;
                    if (j0 < 0)
                        j0 = 0;
                    int j1 = j + radius + 1;
                    if (j1 > dims[1])
                        j1 = dims[1];
                    for (int i = 0; i < dims[0]; i++, m++) {
                        float p = tmpData[m];
                        int i0 = i - radius;
                        if (i0 < 0)
                            i0 = 0;
                        int i1 = i + radius + 1;
                        if (i1 > dims[0])
                            i1 = dims[0];
                        for (int kk = k0, ks = k0 - k + radius; kk < k1; kk++, ks++)
                            for (int jj = j0, js = j0 - j + radius; jj < j1; jj++, js++)
                                for (int ii = i0, is = i0 - i + radius, l = (kk * dims[1] + jj) * dims[0] + i0; ii < i1; ii++, is++, l++)
                                    if (inside[is][js][ks]) {
                                        float v = tmpData[l];
                                        if (v > p && dilate)
                                            p = v;
                                        if (v < p && !dilate)
                                            p = v;
                                    }
                        outData[m] = p;
                    }
                }
            }
        }
    }

    class FilterDoubleArray implements Runnable
    {

        int from;
        int to;
        boolean dilate;
        double[] outData;
        double[] tmpData;
        int slice = dims[1] * dims[0];

        public FilterDoubleArray(int nThreads, int iThread, double[] outData, double[] tmpData, boolean dilate)
        {
            from = dims[2] * iThread / nThreads;
            to = dims[2] * (iThread + 1) / nThreads;
            this.outData = outData;
            this.tmpData = tmpData;
            this.dilate = dilate;
        }

        public void run()
        {
            for (int k = from, m = from * slice; k < to; k++) {
                progressAgent.increase();
                int k0 = k - radius;
                if (k0 < 0)
                    k0 = 0;
                int k1 = k + radius + 1;
                if (k1 > dims[2])
                    k1 = dims[2];
                for (int j = 0; j < dims[1]; j++) {
                    int j0 = j - radius;
                    if (j0 < 0)
                        j0 = 0;
                    int j1 = j + radius + 1;
                    if (j1 > dims[1])
                        j1 = dims[1];
                    for (int i = 0; i < dims[0]; i++, m++) {
                        double p = tmpData[m];
                        int i0 = i - radius;
                        if (i0 < 0)
                            i0 = 0;
                        int i1 = i + radius + 1;
                        if (i1 > dims[0])
                            i1 = dims[0];
                        for (int kk = k0, ks = k0 - k + radius; kk < k1; kk++, ks++)
                            for (int jj = j0, js = j0 - j + radius; jj < j1; jj++, js++)
                                for (int ii = i0, is = i0 - i + radius, l = (kk * dims[1] + jj) * dims[0] + i0; ii < i1; ii++, is++, l++)
                                    if (inside[is][js][ks]) {
                                        double v = tmpData[l];
                                        if (v > p && dilate)
                                            p = v;
                                        if (v < p && !dilate)
                                            p = v;
                                    }
                        outData[m] = p;
                    }
                }
            }
        }
    }
}
