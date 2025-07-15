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

package org.visnow.vn.lib.utils.statistics;

/**
 *
 * @author know
 */


import java.awt.Graphics2D;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import org.jogamp.java3d.*;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.lib.utils.field.subset.DownsizeSelect;
import org.visnow.vn.lib.utils.field.subset.NodeSelector;
import static org.visnow.vn.lib.utils.statistics.BoxPlotShared.*;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;
import org.visnow.vn.lib.utils.field.subset.MaskSelector;
import static org.visnow.vn.lib.utils.sort.IndirectSort.indirectSort;
import org.visnow.vn.lib.utils.statistics.SingleBoxplot;

public class BoxPlotObject extends DataMappedGeometryObject
{
    protected ArrayList<SingleBoxplot> boxes = new ArrayList<>();
    protected SingleBoxplot legendPlot = null;
    protected Parameters params;
    protected FontParams fontParams;
    protected Field inField = null;
    protected String[] glyphDataArrayNames;
    protected DataArray minDataArray, maxDataArray;
    protected DataArray avgDataArray, sigmaDataArray;
    protected DataArray q1DataArray,  medDataArray, q3DataArray;
    protected DataArray countDataArray;
    protected FloatLargeArray minData, maxData;
    protected FloatLargeArray avgData, sigmaData;
    protected FloatLargeArray q1Data,  medData, q3Data;
    protected LargeArray countData;
    protected NodeSelector nodeSelector = new NodeSelector();
    protected float[] baseCoords = null;
    protected int[] glyphIn = null;
    protected int nGlyphs = 0;
    protected Graphics2D graphics;
    protected float[] data;
    protected int vlen = 1;
    protected boolean stats = false;
    protected double[] legendPlotData = new double[6];

    protected double maxRange    = -Double.MAX_VALUE;
    protected long sumCount     = 0;
    protected long maxCount     = 0;
    protected double maxGlyphVal = -Double.MAX_VALUE;
    protected double minGlyphVal =  Double.MAX_VALUE;
    protected float scale;
    protected float hscale;


    public BoxPlotObject()
    {
        name = "box plots";
    }

    @Override
    public void drawLocal2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        if (params== null)
            return;
        Graphics2D gr = (Graphics2D)vGraphics;
        scale = params.get(SCALE) / (float)(maxGlyphVal - minGlyphVal);
        hscale = params.get(HSCALE);
        if (boxes == null || ltw == null || params == null)
            return;
        float[] crds = new float[3];
        float[][] windowCrds = new float[boxes.size()][3];
        for (int i = 0; i < boxes.size(); i++) {
            System.arraycopy(baseCoords, 3 * i, crds, 0, 3);
            windowCrds[i][2] = (float)ltw.transformPt(crds, windowCrds[i]);
        }
        int[] sorted = new int[boxes.size()];
        for (int i = 0; i < sorted.length; i++)
            sorted[i] = i;
        indirectSort(sorted, (int i, int j) -> windowCrds[i][2] < windowCrds[j][2] ? 1 :
                                               windowCrds[i][2] > windowCrds[j][2] ? -1 :
                                               0, false);
        for (int i = 0; i < sorted.length; i++) {
            float[] icrds = windowCrds[sorted[i]];
            boxes.get(sorted[i]).draw2D(gr, height, (int)icrds[0], (int)icrds[1]);
        }
        legendPlot.draw2D((Graphics2D)vGraphics, height,
                                      50, height - 200);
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
        if (glyphDataArrayNames == null)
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

    private float getGlobal(DataArray da) throws ParseException
    {
        if (da == null || da.getUserData() == null || da.getUserData().length < 1)
            throw new ParseException("", 0);
        String[] s = da.getUserData()[0].split(":");
        if (s.length < 2 || !s[0].toLowerCase().startsWith("glo"))
            throw new ParseException("", 0);
        try {
            return Float.parseFloat(s[1]);
        } catch (Exception e) {
            throw new ParseException("", 0);
        }
    }

    public void prepareGlyphs()
    {
        boxes.clear();
        if (localToWindow == null)
            localToWindow = getCurrentViewer().getLocToWin();
        if (getCurrentViewer() == null || localToWindow == null || inField == null || nGlyphs < 1)
            return;
        maxCount   = -1;
        maxGlyphVal = -Double.MAX_VALUE;
        minGlyphVal =  Double.MAX_VALUE;
        sumCount = -1;
        if (countDataArray != null) {
            maxCount = (long)countDataArray.getMaxValue();
            if (countDataArray.getUserData() != null && countDataArray.getUserData().length >= 1) {
                String[] s = countDataArray.getUserData()[0].split(":");
                if (s.length >= 2 || s[0].toLowerCase().startsWith("glo"))
                try {
                    sumCount = Long.parseLong(s[1].trim());
                } catch (NumberFormatException e) {
                }
            }
            if (sumCount == -1) {
                sumCount = 0;
                for (int i = 0; i < glyphIn.length; i++) {
                    int iGlyph = glyphIn[i];
                    long k = countData.getLong(iGlyph);
                    sumCount += k;
                    if (k > maxCount)
                        maxCount = k;
                }
            }
        }
        else
            maxCount = sumCount = 0;

        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            if (minData.getFloat(iGlyph) < minGlyphVal)
                minGlyphVal = minData.getFloat(iGlyph);
            if (maxData.getFloat(iGlyph) > maxGlyphVal)
                maxGlyphVal = maxData.getFloat(iGlyph);
        }
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            double[] glyphData = new double[5];
            glyphData[0] = minData.getFloat(iGlyph);
            glyphData[4] = maxData.getFloat(iGlyph);
            if (medData != null) {
                glyphData[1] =  q1Data.getFloat(iGlyph);
                glyphData[2] = medData.getFloat(iGlyph);
                glyphData[3] =  q3Data.getFloat(iGlyph);
            }
            else {
                float s = sigmaData.getFloat(iGlyph);
                glyphData[2] = avgData.getFloat(iGlyph);
                glyphData[1] = Math.min(glyphData[2] - s, glyphData[0]);
                glyphData[3] = Math.max(glyphData[2] + s, glyphData[4]);
            }
            if (glyphData[0] < minGlyphVal)
                minGlyphVal = glyphData[0];
            if (glyphData[4] > maxGlyphVal)
                maxGlyphVal = glyphData[4];
            SingleBoxplot pl;
            if (countData != null)
                pl = new SingleBoxplot(params, countData.getLong(iGlyph), maxCount, maxRange, glyphData, false);
            else {
                pl = new SingleBoxplot(params, 1, maxCount, maxRange, glyphData, false);
                params.set(COUNT_INTERPRETATION, BoxPlotShared.CountInterpretation.CONSTANT);
            }
            boxes.add(pl);
        }

        try {
            legendPlotData[0] = getGlobal(minDataArray);
            legendPlotData[4] = getGlobal(maxDataArray);
            if (medData != null) {
                legendPlotData[1] = getGlobal(q1DataArray);
                legendPlotData[2] = getGlobal(medDataArray);
                legendPlotData[3] = getGlobal(q3DataArray);
            }
            else {
                legendPlotData[2] = getGlobal(medDataArray);
                float sigma =       getGlobal(sigmaDataArray);
                legendPlotData[1] = Math.max(legendPlotData[0], legendPlotData[2] - sigma);
                legendPlotData[3] = Math.min(legendPlotData[4], legendPlotData[2] + sigma);
            }
        } catch (ParseException e) {
            legendPlotData[0] = minGlyphVal;
            legendPlotData[1] = minGlyphVal + .2 * maxRange;
            legendPlotData[2] = minGlyphVal + .3 * maxRange;
            legendPlotData[3] = minGlyphVal + .5 * maxRange;
            legendPlotData[4] = maxGlyphVal;
        }
        legendPlot = new SingleBoxplot(params, sumCount, sumCount, maxRange, legendPlotData, true);
        geometryObj.getCurrentViewer().refresh();
    }

    public void update(Field inField, Parameters params)
    {
        if (inField == null || params == null || params.get(COMPONENT) < 0)
            return;
        this.inField = inField;
        this.params = params;
        glyphDataArrayNames = params.get(META_COMPONENTS)[params.get(COMPONENT)];
        switch (glyphDataArrayNames.length) {
            case 7:
                minDataArray =   inField.getComponent(glyphDataArrayNames[0]);
                q1DataArray =    inField.getComponent(glyphDataArrayNames[1]);
                medDataArray =   inField.getComponent(glyphDataArrayNames[2]);
                q3DataArray =    inField.getComponent(glyphDataArrayNames[3]);
                maxDataArray =   inField.getComponent(glyphDataArrayNames[4]);
                countDataArray = inField.getComponent(glyphDataArrayNames[5]);
                minData =   minDataArray.getPhysicalFloatArray();
                q1Data =    q1DataArray .getPhysicalFloatArray();
                medData =   medDataArray.getPhysicalFloatArray();
                q3Data =    q3DataArray .getPhysicalFloatArray();
                maxData =   maxDataArray.getPhysicalFloatArray();
                break;
            case 6:
                minDataArray =   inField.getComponent(glyphDataArrayNames[0]);
                avgDataArray =   inField.getComponent(glyphDataArrayNames[1]);
                sigmaDataArray = inField.getComponent(glyphDataArrayNames[2]);
                maxDataArray =   inField.getComponent(glyphDataArrayNames[3]);
                countDataArray = inField.getComponent(glyphDataArrayNames[4]);
                minData =   minDataArray.getPhysicalFloatArray();
                avgData =   avgDataArray.getPhysicalFloatArray();
                sigmaData = sigmaDataArray.getPhysicalFloatArray();
                maxData =   maxDataArray.getPhysicalFloatArray();
                break;
            default:
                return;
        }
        if (countDataArray != null)
            countData = countDataArray.getRawArray();

        maxRange = maxDataArray.getMaxValue() - minDataArray.getMinValue();
        prepareGlyphCount();
        if (nGlyphs < 1)
            return;
        updateCoords();
        prepareGlyphs();
        geometryObj.getCurrentViewer().refresh();
    }

    @Override
    public void setCurrentViewer(Display3DPanel panel)
    {
        super.setCurrentViewer(panel);
        prepareGlyphs();
    }

}
