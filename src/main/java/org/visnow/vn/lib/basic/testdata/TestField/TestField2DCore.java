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

package org.visnow.vn.lib.basic.testdata.TestField;

import java.util.ArrayList;
import java.util.List;
import static org.apache.commons.math3.util.FastMath.PI;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jlargearrays.UnsignedByteLargeArray;
import org.visnow.jlargearrays.ComplexFloatLargeArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.IntLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.jlargearrays.ShortLargeArray;
import org.visnow.jlargearrays.StringLargeArray;
import org.visnow.jscic.TimeData;
import org.visnow.vn.engine.core.ProgressAgent;
import static org.visnow.vn.lib.basic.testdata.TestField.TestFieldShared.*;

/**
 * 2D data components computational core.
 * <p>
 * @author Marcin Szpak, University of Warsaw, ICM
 */
public class TestField2DCore
{
    private final ProgressAgent progressAgent;

    private FloatLargeArray dataGaussians, dataGaussiansSwirls,
                            dataGaussiansGradient;
    private FloatLargeArray[] scalarTimeData = new FloatLargeArray[50];
    private FloatLargeArray[] vectorDataTime = new FloatLargeArray[121];
    private UnsignedByteLargeArray dataByteGaussians;
    private ShortLargeArray dataShortGaussians;
    private IntLargeArray dataIntGaussians;
    private LongLargeArray dataLongGaussians;
    private ComplexFloatLargeArray dataComplexGaussians;
    private FloatLargeArray fImData, fReData;
    private StringLargeArray dataStringGaussians;
    private LogicLargeArray dataLogicGaussians;
    private ShortLargeArray map;

    private boolean gaussiansQ;
    private boolean gaussiansSwirls;
    private boolean gaussiansGradientQ;
    private boolean byteGaussiansQ;
    private boolean shortGaussiansQ;
    private boolean intGaussiansQ;
    private boolean longGaussiansQ;
    private boolean complexGaussiansQ;
    private boolean stringGaussiansQ;
    private boolean logicGaussiansQ;
    private boolean timeFieldQ;
    private boolean vectorTimeFieldQ;
    private boolean mapQ;

    private TestField2DCore(ProgressAgent progressAgent)
    {
        this.progressAgent = progressAgent;
    }

    private class Compute implements Runnable
    {
        double[][] randoms;
        int[] dims;
        int nThreads;
        int iThread;
        int n;
        double res;

        public Compute(int nThreads, int[] dims, int iThread, double[][] randoms)
        {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.dims = dims;
            n = dims[0] * dims[1];
            res = Math.sqrt(dims[0] * dims[1]);
            this.randoms = randoms;
        }

        @Override
        public void run()
        {
            for (long j = iThread; j < dims[1]; j += nThreads) {
                progressAgent.increase();
                for (long i = 0, l = dims[0] * j; i < dims[0]; i++, l++) {
                    double u = (2. * i - dims[0]) / res;
                    double v = (2. * j - dims[1]) / res;
                    double s = 0, t = 0, w = 0, sg[] = new double[]{0, 0}, sr[] = new double[]{0, 0};
                    for (int k = 0; k < randoms.length; k++) {
                        double r = randoms[k][4] * Math.exp(-(u - randoms[k][0]) * (u - randoms[k][0]) / randoms[k][2] -
                                (v - randoms[k][1]) * (v - randoms[k][1]) / randoms[k][3]);
                        s += r;
                        sg[0] += -2 * r * (u - randoms[k][0]) / randoms[k][2];
                        sg[1] += -2 * r * (v - randoms[k][1]) / randoms[k][3];
                        sr[0] += r * (.1 * (u - randoms[k][0]) - (v - randoms[k][1])) / randoms[k][3];
                        sr[1] += r * (.1 * (v - randoms[k][1]) + (u - randoms[k][0])) / randoms[k][2];
                        if (k > 1)
                            t += r;
                        if (k > 3)
                            w += r;
                    }
                    if (gaussiansQ || byteGaussiansQ) {
                        dataGaussians.setFloat(l, (float) s);
                    }
                    if (gaussiansSwirls) {
                        dataGaussiansSwirls.setFloat(2 * l, (float) sr[0]);
                        dataGaussiansSwirls.setFloat(2 * l + 1, (float) sr[1]);
                    }
                    if (gaussiansGradientQ) {
                        dataGaussiansGradient.setFloat(2 * l, (float) sg[0]);
                        dataGaussiansGradient.setFloat(2 * l + 1, (float) sg[1]);
                    }
                    //datax.setFloat(l, 5 * (float) (sin(5 * u) + cos(5 * v) + 2));
                    if (shortGaussiansQ) {
                        dataShortGaussians.setShort(l, (short) (10 * s));
                    }
                    if (intGaussiansQ) {
                        dataIntGaussians.setInt(l, (int) (100 * s));
                    }
                    if (longGaussiansQ) {
                        dataLongGaussians.setLong(l, (int) (1000 * s));
                    }
                    if (complexGaussiansQ) {
                        fReData.setFloat(l, (float) s);
                        fImData.setFloat(l, (float) t);
                    }
                    if (stringGaussiansQ) {
                        dataStringGaussians.set(l, "v=" + (float) s);
                    }
                    if (logicGaussiansQ) {
                        dataLogicGaussians.setByte(l, s < 1.0 ? (byte) 1 : (byte) 0);
                    }
                    if (timeFieldQ) {
                        double r0 = .3;
                        for (int k = 0; k < scalarTimeData.length; k++) {
                            double r = k / (scalarTimeData.length - 1.);
                            double x = r0 * (2 * r - 1);
                            double y = r0 * (8 * (r - .5) * (r - .5) - 1);
                            scalarTimeData[k].setFloat(l, (float)(Math.exp(-25 * ((u - x) * (u - x) + (v - x) * (v - x))) -
                                                             .5 * Math.exp(-10 * ((u - x) * (u - x) + (v - y) * (v - y)))));
                        }
                    }
                    if (mapQ) {
                        int kmin = -1;
                        double rmin = Double.MAX_VALUE;
                        for (int k = 0; k < 20; k++) {
                            double r = (u - randoms[k][0]) * (u - randoms[k][0]) + (v - randoms[k][1]) * (v - randoms[k][1]);
                            if (r < rmin) {
                                rmin = r;
                                kmin = k;
                            }
                        }
                        map.setInt(l, kmin + 1);
                    }
                }
            }
        }
    }

    static List<DataArray> createDataArrays(int nThreads, int[] dims, int[] components, double[][] randoms, ProgressAgent progressAgent)
    {
        return new TestField2DCore(progressAgent).createDataArrays(nThreads, dims, components, randoms);
    }

    private List<DataArray> createDataArrays(int nThreads, int[] dims, int[] components, double[][] randoms)
    {
        int n = dims[0] * dims[1];
        // 10/150
        progressAgent.increase((int) dims[1] / 10);

        for (int i = 0; i < components.length; i++) {
            String componentName = FIELD_NAMES_2D[components[i]];
            switch (componentName) {
                case GAUSSIANS:
                    gaussiansQ = true;
                    break;
                case GAUSSIANS_SWIRLS:
                    gaussiansSwirls = true;
                    break;
                case GAUSSIANS_GRADIENT:
                    gaussiansGradientQ = true;
                    break;
                case BYTE_GAUSSIANS:
                    byteGaussiansQ = true;
                    break;
                case SHORT_GAUSSIANS:
                    shortGaussiansQ = true;
                    break;
                case INT_GAUSSIANS:
                    intGaussiansQ = true;
                    break;
                case LONG_GAUSSIANS:
                    longGaussiansQ = true;
                    break;
                case COMPLEX_GAUSSIANS:
                    complexGaussiansQ = true;
                    break;
                case STRING_GAUSSIANS:
                    stringGaussiansQ = true;
                    break;
                case LOGIC_GAUSSIANS:
                    logicGaussiansQ = true;
                    break;
                case TIME_FIELD:
                    timeFieldQ = true;
                    break;
                case TIME_VECTOR_FIELD:
                    vectorTimeFieldQ = true;
                    break;
                case MAP:
                    mapQ = true;
                    break;
                default:
                    throw new IllegalStateException("Incorrect field component: " + componentName);
            }
        }

        if (gaussiansQ) dataGaussians = new FloatLargeArray(n, false);
        if (gaussiansSwirls) dataGaussiansSwirls = new FloatLargeArray(2 * n, false);
        if (gaussiansGradientQ) dataGaussiansGradient = new FloatLargeArray(2 * n, false);
        if (byteGaussiansQ) {
            dataByteGaussians = new UnsignedByteLargeArray(n, false);
            if (dataGaussians == null) dataGaussians = new FloatLargeArray(n, false);
        }
        if (shortGaussiansQ) dataShortGaussians = new ShortLargeArray(n, false);
        if (intGaussiansQ) dataIntGaussians = new IntLargeArray(n, false);
        if (longGaussiansQ) dataLongGaussians = new LongLargeArray(n, false);
        if (complexGaussiansQ) {
            dataComplexGaussians = new ComplexFloatLargeArray(n);
            fReData = dataComplexGaussians.getRealArray();
            fImData = dataComplexGaussians.getImaginaryArray();
        }
        if (stringGaussiansQ) dataStringGaussians = new StringLargeArray(n, DataArray.MAX_STRING_LENGTH, false);
        if (logicGaussiansQ) dataLogicGaussians = new LogicLargeArray(n);
        if (timeFieldQ)
            for (int i = 0; i < scalarTimeData.length; i++)
                scalarTimeData[i] = new FloatLargeArray(n, false);
        if (vectorTimeFieldQ)
            for (int i = 0; i < vectorDataTime.length; i++)
                vectorDataTime[i] = new FloatLargeArray(2 * n, false);
        if (mapQ)
            map = new ShortLargeArray(n, false);

        // 20/15
        progressAgent.increase((int) dims[1] / 10);


        Thread[] workThreads = new Thread[nThreads];
        for (int i = 0; i < workThreads.length; i++) {
            workThreads[i] = new Thread(new Compute(nThreads, dims, i, randoms));
            workThreads[i].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }

        List<DataArray> dataArrays = new ArrayList<>();

        if (gaussiansQ) dataArrays.add(DataArray.create(dataGaussians, 1, GAUSSIANS));
        if (gaussiansSwirls) dataArrays.add(DataArray.create(dataGaussiansSwirls, 2, GAUSSIANS_SWIRLS));
        if (gaussiansGradientQ) dataArrays.add(DataArray.create(dataGaussiansGradient, 2, GAUSSIANS_GRADIENT));

        if (byteGaussiansQ) {
            DataArray bdta = DataArray.create(dataGaussians, 1, "gaussians");

            float min = (float) bdta.getPreferredMinValue();
            float max = (float) bdta.getPreferredMaxValue();
            float tmp = 255 / (max - min);
            for (long i = 0; i < dataGaussians.length(); i++)
                dataByteGaussians.setByte(i, (byte) (0xff & (int)(tmp * (dataGaussians.get(i) - min))));
            bdta = DataArray.create(dataByteGaussians, 1, BYTE_GAUSSIANS);
            bdta.setPreferredRanges(0, 255, min, max);
            dataArrays.add(bdta);
        }
        if (shortGaussiansQ) dataArrays.add(DataArray.create(dataShortGaussians, 1, SHORT_GAUSSIANS));
        if (intGaussiansQ) dataArrays.add(DataArray.create(dataIntGaussians, 1, INT_GAUSSIANS));
        if (longGaussiansQ) dataArrays.add(DataArray.create(dataLongGaussians, 1, LONG_GAUSSIANS));
        if (complexGaussiansQ) dataArrays.add(DataArray.create(dataComplexGaussians, 1, COMPLEX_GAUSSIANS));
        if (stringGaussiansQ) dataArrays.add(DataArray.create(dataStringGaussians, 1, STRING_GAUSSIANS));
        if (mapQ) {
            DataArray mapDA = DataArray.create(map, 1, MAP);
            String[] user = new String[21];
            user[0] = "map";
            for (int i = 0; i < 20; i++) 
                user[i + 1] = "" + (i + 1) + ":" + " area" + (i + 1);
            mapDA.setUserData(user);
            dataArrays.add(mapDA);
        }
        if (logicGaussiansQ) {
            DataArray lda = DataArray.create(dataLogicGaussians, 1, LOGIC_GAUSSIANS);
            lda.setPreferredRanges(0, 1, 0, 1);
            dataArrays.add(lda);
        }
        if (timeFieldQ) {
            int nTimesteps = scalarTimeData.length;
            ArrayList<Float> timeSeries = new ArrayList<>();
            ArrayList<LargeArray> dataSeries = new ArrayList<>();
            for (int tStep = 0; tStep < nTimesteps; tStep++) {
                timeSeries.add(new Float(tStep / 10f));
                dataSeries.add(scalarTimeData[tStep]);
            }
            TimeData sTD = new TimeData(timeSeries, dataSeries, 0);
            dataArrays.add(DataArray.create(sTD, 1, "scalarTimeData"));
        }
        if (vectorTimeFieldQ) {
            int nTimesteps = 300;
            ArrayList<Float> timeSeries = new ArrayList<>();
            ArrayList<LargeArray> dataSeries = new ArrayList<>();
            for (int tStep = 0; tStep < nTimesteps; tStep++) {
                timeSeries.add(new Float(tStep));
                float x0 = .5f * dims[0] + .25f * dims[0] * (float)Math.cos(tStep / 10.);
                float y0 = .5f * dims[1] + dims[0] * (.6f * tStep / (float)nTimesteps  + .25f * (float)Math.sin(tStep / 10.) - .3f);
                float[] vect = new float[2 * n];
                for (int i = 0, l = 0; i < dims[1]; i++)
                    for (int j = 0; j < dims[0]; j++, l += 2) {
                            float u = j - x0;
                            float v = i - y0;
                            float w = .05f / ((float)Math.sqrt(u * u + v * v) + 13);
                            vect[l    ] =  w * (v - u) ;
                            vect[l + 1] = -w * (v + u);
                        }
                dataSeries.add(new FloatLargeArray(vect));
            }
            TimeData vf = new TimeData(timeSeries, dataSeries, 0);
            dataArrays.add(DataArray.create(vf, 2, "nonstationary_vector_field"));
        }

        return dataArrays;
    }

    public static FloatLargeArray createRadialCoords(int resolution, int[] dims)
    {
        FloatLargeArray crds = new FloatLargeArray((long)3 * dims[0] * dims[1]);
        long l = 0;
        for (int i = 0; i < dims[1]; i++) {
            float s = (float)Math.sin(PI * i / (4 * resolution));
            float c = (float)Math.cos(PI * i / (4 * resolution));
            for (int j = 0; j < dims[0]; j++, l += 3) {
                float r = (j * .7f) / (resolution - 1.f) + .3f;
                crds.setFloat(l, c * r);
                crds.setFloat(l + 1, s * r);
                crds.setFloat(l + 2, 0);
            }
        }
        return crds;
    }

    public static FloatLargeArray createSphericalCoords(int resolution, int[] dims)
    {
        FloatLargeArray crds = new FloatLargeArray((long)3 * dims[0] * dims[1]);
        long l = 0;
        for (int i = 0; i < dims[1]; i ++) {
            float s0 = (float)Math.sin(PI * i / (2 * resolution) - PI / 4);
            float c0 = (float)Math.cos(PI * i / (2 * resolution) - PI / 4);
            for (int j = 0; j < dims[0]; j++, l += 3) {
                float s = (float)Math.sin(PI * j / (2 * resolution));
                float c = (float)Math.cos(PI * j / (2 * resolution));
                    crds.setFloat(l, c0 * c);
                    crds.setFloat(l + 1, c0 * s);
                    crds.setFloat(l + 2, s0);
                }
            }
        return crds;
    }

}
