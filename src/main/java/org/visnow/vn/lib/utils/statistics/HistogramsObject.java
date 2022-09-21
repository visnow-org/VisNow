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
 *  adouble with GNU Classpath; see the file COPYING.  If not, write to the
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

package org.visnow.vn.lib.utils.statistics;

/**
 *
 * @author know
 */


import org.visnow.vn.engine.core.Parameters;
import java.awt.Color;
import java.awt.Graphics2D;
import static java.lang.Math.exp;
import java.util.ArrayList;
import java.util.Arrays;
import org.jogamp.java3d.*;
import org.visnow.jlargearrays.DoubleLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayType;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.utils.VectorMath;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.geometries.objects.ColorLegends.CategoryLegend;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.geometries.parameters.FontParams.Position;
import org.visnow.vn.lib.utils.field.subset.DownsizeSelect;
import org.visnow.vn.lib.utils.field.subset.NodeSelector;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;
import org.visnow.vn.lib.utils.field.subset.MaskSelector;
import static org.visnow.vn.lib.utils.sort.IndirectSort.indirectSort;

public class HistogramsObject extends DataMappedGeometryObject
{
    protected ArrayList<SingleHistogram> histograms = new ArrayList<>();
    protected SingleHistogram globalHistogram = null;
    protected Parameters params;
    protected Field inField = null;
    protected String histogramName;
    protected DataArray histogramsArray;
    protected TimeData histogramsTimeData;

    protected DataArray countDataArray;
    protected LargeArray histogramsData;
    protected LargeArray countData;
    protected NodeSelector nodeSelector = new NodeSelector();
    protected float[] baseCoords = null;
    protected int[] glyphIn = null;
    protected int nGlyphs = 0;
    protected Graphics2D graphics;
    protected double[] data;
    protected int histoLength = 1;
    protected boolean stats = false;
    protected double[] globalPlotData;
    protected CategoryLegend legend = new CategoryLegend();

    //for normalization of histo heights
    protected double[][] maxHistoTimeVals; //[time][node]
    protected double[] maxHistoVals;       //[time]
    protected double[] maxTimeVals;        //[node]
    protected double globalMaxVal;

    //for normalization of cumulated histo heights
    protected double[] sumHistoVals;       //[time]
    protected double[] sumTimeVals;        //[node]

    //for global histograms
    protected double[][] sumHistoTimeVals; //[time][value]
    protected double[] maxSumTimeVals;     //[time]
    protected double globalMaxSumVal;

    //for global cumulated histograms
    protected double[] sumSumTimeCounts;     //[time]
    protected double globalMaxSumCount;

    protected double minVal = 0, maxVal = 1;
    protected double maxBinCount = 0;
    protected double[] maxBinCounts;
    protected double maxCount = 0;
    protected double sumCount = 0;
    protected float scale;
    protected float hscale;
    protected DoubleLargeArray preprocessedData;

    public HistogramsObject()
    {
        name = "histograms";
    }

    public void updateTimeVals()
    {
        maxHistoTimeVals = new double[histogramsTimeData.getNSteps()][(int)inField.getNNodes()];
        maxHistoVals = new double[(int)inField.getNNodes()];
        maxTimeVals = new double[histogramsTimeData.getNSteps()];
        globalMaxVal = 0;

        sumHistoVals = new double[(int)inField.getNNodes()];
        sumTimeVals = new double[histogramsTimeData.getNSteps()];
        globalMaxSumVal = 0;

        sumHistoTimeVals = new double[histogramsTimeData.getNSteps()][histoLength];
        maxSumTimeVals = new double[histogramsTimeData.getNSteps()];

        sumSumTimeCounts = new double[histogramsTimeData.getNSteps()];

        globalMaxSumCount = 0;

        Arrays.fill(maxHistoVals, 0);
        Arrays.fill(maxTimeVals, 0);

        Arrays.fill(sumHistoVals, 0);
        Arrays.fill(sumTimeVals, 0);

        Arrays.fill(maxSumTimeVals, 0);
        Arrays.fill(sumSumTimeCounts, 0);

        for (int timeMoment = 0; timeMoment < histogramsTimeData.getNSteps(); timeMoment++) {

            Arrays.fill(sumHistoTimeVals[timeMoment], 0);
            Arrays.fill(maxHistoTimeVals[timeMoment], 0);

            double[] tData = histogramsTimeData.getValues().get(timeMoment).getDoubleData();
            for (int node = 0; node < inField.getNNodes(); node++) {
                for (int bin = 0; bin < histoLength; bin++) {
                    double l = tData[node * histoLength + bin];
                    sumHistoVals[node] += l;
                    sumTimeVals[timeMoment] += l;
                }

                for (int bin = params.get(ZERO_FIRST) ? 1 : 0; bin < histoLength; bin++) {
                    double l = tData[node * histoLength + bin];
                    if (l > maxHistoTimeVals[timeMoment][node])
                        maxHistoTimeVals[timeMoment][node] = l;
                    if (l > maxTimeVals[timeMoment])
                        maxTimeVals[timeMoment] = l;
                    if (l > maxHistoVals[node])
                        maxHistoVals[node] = l;
                    sumHistoTimeVals[timeMoment][bin] += l;
                }
            }
            if (maxTimeVals[timeMoment] > globalMaxVal)
                globalMaxVal = maxTimeVals[timeMoment];
            for (int bin = params.get(ZERO_FIRST) ? 1 : 0; bin < histoLength; bin++)
                 if (sumHistoTimeVals[timeMoment][bin] > maxSumTimeVals[timeMoment])
                     maxSumTimeVals[timeMoment] = sumHistoTimeVals[timeMoment][bin];
            if (maxSumTimeVals[timeMoment] > globalMaxSumCount)
                globalMaxSumCount = maxSumTimeVals[timeMoment];
        }
//
//
//        for (int i = 0; i < histogramsTimeData.getNSteps(); i++) {
//            System.out.printf("%7.0f    ", maxSumTimeVals[i]);
//            for (int j = 0; j < histoLength; j++)
//                System.out.printf("%7.0f ",sumHistoTimeVals[i][j]);
//            System.out.println("");
//        }
//        System.out.println("");
    }

    @Override
    public void drawLocal2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        Graphics2D gr = (Graphics2D)vGraphics;
        scale = params.get(SCALE) / (float)maxBinCount;
        hscale = params.get(HSCALE);
        if (histograms == null || ltw == null || params == null)
            return;
        float[] crds = new float[3];
        float[][] windowCrds = new float[histograms.size()][3];
        for (int i = 0; i < histograms.size(); i++) {
            System.arraycopy(baseCoords, 3 * i, crds, 0, 3);
            windowCrds[i][2] = (float)ltw.transformPt(crds, windowCrds[i]);
        }
        int[] sorted = new int[histograms.size()];
        for (int i = 0; i < sorted.length; i++)
            sorted[i] = i;
        indirectSort(sorted, (int i, int j) -> windowCrds[i][2] < windowCrds[j][2] ? 1 :
                                               windowCrds[i][2] > windowCrds[j][2] ? -1 :
                                               0, false);
        for (int i = 0; i < sorted.length; i++) {
            float[] icrds = windowCrds[sorted[i]];
            histograms.get(sorted[i]).draw2D(gr, height, (int)icrds[0], (int)icrds[1], null);
        }
        globalHistogram.draw2D((Graphics2D)vGraphics, height, 50, height - 50, Position.AT_POINT);
        legend.draw(gr, width, height);
    }

    private void updateCoords()
    {
        if (nGlyphs <= 0)
            return;
        if (baseCoords == null ||
            baseCoords.length != 3 * nGlyphs)
            baseCoords = new float[3 * nGlyphs];
        Arrays.fill(baseCoords, 0);
        float[] crds = inField.hasCoords() ?
                       inField.getCurrentCoords().getData() :
          ((RegularField)inField).getCoordsFromAffine().getData();
        for (int i = 0; i < nGlyphs; i++)
            System.arraycopy(crds, 3 * (int)glyphIn[i], baseCoords, 3 * i, 3);
    }

    private void prepareGlyphCount()
    {
        nGlyphs = 0;
        if (histogramsArray == null)
            return;
        if (inField.hasMask())
            nodeSelector = new MaskSelector(inField.getCurrentMask());

        int maxNGlyphs = 1;
        DownsizeParams downParams = params.get(DOWNSIZE);
        int[] low = new int[0];
        int[] up = new int[0];
        if (inField instanceof RegularField) {
            int[] dims = ((RegularField)inField).getDims();
            low = new int[dims.length];
            up = new int[dims.length];
            for (int i = 0; i < dims.length; i++) {
                up[i]  = dims[i];
                low[i] = 0;
            }
            int[] down = downParams.getDown();
            for (int i = 0; i < ((RegularField) inField).getDimNum(); i++)
                maxNGlyphs *= (up[i] - low[i]) / down[i] + 1;
        } else
            maxNGlyphs = (int)downParams.getPreferredSize();
        long[] tmpGlyphIn = DownsizeSelect.select(inField, downParams, maxNGlyphs,
                                                    nodeSelector, low, up);
        nGlyphs = tmpGlyphIn.length;
        glyphIn = new int[nGlyphs];
        for (int i = 0; i < tmpGlyphIn.length; i++)
            glyphIn[i] = (int)tmpGlyphIn[i];
    }

    public void prepareGlyphs()
    {
        histograms.clear();
        if (localToWindow == null)
            localToWindow = getCurrentViewer().getLocToWin();
        if (getCurrentViewer() == null || localToWindow == null || inField == null || nGlyphs < 1)
            return;

        updateTimeVals();

        double count = 0;
        maxBinCount = 0;
        maxCount = 0;
        maxBinCounts = new double[glyphIn.length];
        Arrays.fill(maxBinCounts, 0);
        for (int i = 0; i < histogramsData.length(); i++)
            count += histogramsData.getLong(i);
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            for (int j = 0; j < histoLength; j++) {
                if (params.get(TIME_NORMALIZATION))
                    for (LargeArray value : histogramsTimeData.getValues()) {
                        double vt = value.getLong(iGlyph * histoLength + j);
                        if (vt > maxBinCount && (j > 0 || !params.get(ZERO_FIRST))) {
                             maxBinCount = vt;
                             maxBinCounts[i] = vt;
                        }
                    }
                else {
                    double v = histogramsData.getLong(iGlyph * histoLength + j);
                    if (v > maxBinCount && (j > 0 || !params.get(ZERO_FIRST)))
                        maxBinCount = v;
                    if (v > maxBinCounts[i] && (j > 0 || !params.get(ZERO_FIRST)))
                        maxBinCount = v;
                }
            }
            if (count > maxCount)
                maxCount = count;
        }
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            double[] data = new double[histoLength] ;
            for (int j = 0; j < histoLength; j++)
                data[j] = preprocessedData.getLong(iGlyph * histoLength + j);
            if (params.get(ZERO_FIRST))
                data[0] = 0;
            histograms.add(new SingleHistogram(params, minVal, maxVal,
                           params.get(GLOBAL_NORMALIZATION) ? maxBinCount : maxBinCounts[i],
                           maxCount, data, false));
        }
        double[] legendData = globalPlotData;

        if (params.get(ZERO_FIRST)) {
            legendData = new double[histoLength];
            System.arraycopy(globalPlotData, 0, legendData, 0, histoLength);
            legendData[0] = 0;
        }
        globalHistogram = new SingleHistogram(params, minVal, maxVal, sumCount, sumCount, legendData, true);
        if (histogramsArray.isCategoryArray()) {
            Color[] categoryColors = new Color[histogramsArray.getNCategories()];
            for (int i = 0; i < categoryColors.length; i++)
                categoryColors[i] = histogramsArray.getItems()[i].getColor();
            for (SingleHistogram histogram : histograms)
                histogram.setCategoryColors(categoryColors);
            globalHistogram.setCategoryColors(categoryColors);
        }
        updateHistograms();
        geometryObj.getCurrentViewer().refresh();
    }

    public void updateHistograms()
    {

        LargeArray in = histogramsTimeData.getValue(params.get(TIME));
        float[] times = histogramsTimeData.getTimesAsArray();
        int timeMoment = 0;
        for (int i = 0; i < times.length; i++)
            if (params.get(TIME) <= times[i]) {
               timeMoment = i;
               break;
            }
        double[] globalData = new double[histoLength];

        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            double[] data = new double[histoLength];
            for (int j = params.get(ZERO_FIRST) ? 1 : 0; j < histoLength; j++) {
                data[j] = in.getLong(iGlyph * histoLength + j);
                globalData[j] += data[j];
            }
            if (params.get(TIME_NORMALIZATION)) {
                if (params.get(GLOBAL_NORMALIZATION))
                    histograms.get(i).updatePlottedVals(globalMaxVal, globalMaxSumCount, data);
                else
                    histograms.get(i).updatePlottedVals(maxTimeVals[timeMoment], maxSumTimeVals[timeMoment], data);
            }
            else {
                if (params.get(GLOBAL_NORMALIZATION))
                    histograms.get(i).updatePlottedVals(maxHistoVals[iGlyph], sumTimeVals[timeMoment], data);
                else
                    histograms.get(i).updatePlottedVals(maxHistoTimeVals[timeMoment][iGlyph], maxSumTimeVals[timeMoment], data);
            }
        }
        if (params.get(TIME_NORMALIZATION))
            globalHistogram.updatePlottedVals(globalMaxVal, globalMaxSumCount, globalData);
        else
            globalHistogram.updatePlottedVals(maxSumTimeVals[timeMoment], sumTimeVals[timeMoment], globalData);
    }

    public void update(Field inField, Parameters params)
    {
        if (inField == null || params == null)
            return;
        this.inField = inField;
        this.params = params;
        histogramsArray = inField.getComponent(params.get(META_COMPONENTS).getComponentName());
        if (histogramsArray == null)
            return;
        histoLength = histogramsArray.getVectorLength();
        histogramsTimeData = histogramsArray.getTimeData();
        histogramsData = histogramsArray.getRawArray();
        if (histogramsArray.isCategoryArray())
            legend.setData(histogramsArray.getItems(), histogramsArray.getName());
        else
            legend.setData(null, null);
        legend.setParams(params.get(LEGEND_PARAMS));
        String[] uData = histogramsArray.getUserData();
        if (uData != null && uData.length >= 2)
            try {
                for (String s : uData) {
                    String[] tokens = s.split(":");
                    if (tokens.length >= 2 && tokens[0].trim().toLowerCase().contains("min"))
                        minVal = Double.parseDouble(tokens[1].trim());
                    if (tokens.length >= 2 && tokens[0].trim().toLowerCase().contains("max"))
                        maxVal = Double.parseDouble(tokens[1].trim());
                }
            } catch (NumberFormatException e) {
                minVal = 0;
                maxVal = 1;
            }

        if (params.get(SMOOTH_WIDTH) > 0) {
            int r = (int)(2 * params.get(SMOOTH_WIDTH) * histoLength);
            preprocessedData = new DoubleLargeArray(histogramsData.length());
            double[] kernel = new double[2 * r + 1];
            float sigma = 2.0f / (r * r);
            for (int i = 0; i <= r; i++)
                kernel[r + i] = kernel[r - i] = exp(-i * i * sigma);
            VectorMath.vectorMultiplyScalar(kernel, 1.0f / VectorMath.vectorElementsSum(kernel), false);
            double[] kerDist = VectorMath.vectorCumulativeSum(kernel, false);
            for (int iNode = 0; iNode < inField.getNNodes(); iNode++) {
                double[] inSlice =  new double[histoLength];
                for (int i = 0; i < histoLength; i++)
                    inSlice[i] = histogramsData.getDouble(histoLength * iNode + i);
                double[] outSlice = new double[histoLength];
                for (int i = 0; i < histoLength; i++) {
                    float s = 0;
                    int rLow = Math.min(i, r);
                    int rUp =  Math.min(histoLength - 1 - i, r);
                    int kernelPosition = r - rLow;
                    for (int j = i - rLow; j <= i + rUp; j++)
                        s += inSlice[j] * kernel[kernelPosition++];
                    if (rLow == r)
                        outSlice[i] = s / (kerDist[r + rUp]);
                    else
                        outSlice[i] = s / (kerDist[r + rUp] - kerDist[r - rLow - 1]);
                }
                LargeArrayUtils.arraycopy(outSlice, 0, preprocessedData, histoLength * iNode, histoLength);
            }
        }
        else if (params.get(COUNT_INTERPRETATION) == CountInterpretation.CUMULATIVE) {
            maxCount = 0;
            preprocessedData = new DoubleLargeArray(histogramsData.length());
            for (int iNode = 0; iNode < inField.getNNodes(); iNode++) {
                double d = histogramsData.getDouble(histoLength * iNode);
                preprocessedData.setDouble(histoLength * iNode, d);
                for (int i = 1; i < histoLength; i++) {
                    d += histogramsData.getDouble(histoLength * iNode + i);
                    preprocessedData.setDouble(histoLength * iNode + i, d);
                }
                if (d > maxCount)
                    maxCount = (double)d;
            }
        }
        else
            preprocessedData = (DoubleLargeArray)LargeArrayUtils.convert(histogramsArray.getRawArray(), LargeArrayType.DOUBLE);
        globalPlotData = new double[histoLength];
        Arrays.fill(globalPlotData, 0);
        sumCount = 0;
        for (int j = 0; j < histoLength; j++) {
            for (long i = 0; i < inField.getNNodes(); i++)
                globalPlotData[j] += preprocessedData.getLong(i * histoLength + j);
            if (globalPlotData[j] > sumCount)
                sumCount = globalPlotData[j];
        }
        prepareGlyphCount();
        if (nGlyphs < 1)
            return;
        updateCoords();
        prepareGlyphs();
        if (geometryObj.getCurrentViewer() != null)
            geometryObj.getCurrentViewer().refresh();
    }

    @Override
    public void setCurrentViewer(Display3DPanel panel)
    {
        super.setCurrentViewer(panel);
        prepareGlyphs();
    }

}
