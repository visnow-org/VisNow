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

package org.visnow.vn.lib.basic.mappers.BoxPlot;

/**
 *
 * @author know
 */


import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import static java.lang.Math.log10;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import org.jogamp.java3d.*;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.objects.DataMappedGeometryObject;
import org.visnow.vn.lib.utils.field.subset.DownsizeSelect;
import org.visnow.vn.lib.utils.field.subset.NodeSelector;
import static org.visnow.vn.lib.basic.mappers.BoxPlot.BoxPlotShared.*;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;
import org.visnow.vn.lib.utils.Range;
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
    protected FloatLargeArray minDataArray, maxDataArray;
    protected FloatLargeArray avgDataArray, sigmaDataArray;
    protected FloatLargeArray q1DataArray,  medDataArray, q3DataArray;
    protected LargeArray countDataArray;
    protected NodeSelector nodeSelector = new NodeSelector();
    protected float[] baseCoords = null;
    protected int[] glyphIn = null;
    protected int nGlyphs = 0;
    protected Graphics2D graphics;
    protected float[] data;
    protected int vlen = 1;
    protected boolean stats = false;

    protected double maxRange    = -Double.MAX_VALUE;
    protected double maxSample   = -Double.MAX_VALUE;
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
            boxes.get(sorted[i]).draw2D(gr, (int)icrds[0], (int)icrds[1],
                                            height * scale, width * hscale,
                                            params.get(ORIENTATION));
        }

        legendPlot.draw2D((Graphics2D)vGraphics,
                                      50, height - 200,
                                      height * scale, width * hscale,
                                      params.get(ORIENTATION));
        float low = (float)legendPlot.data[0];
        float up = (float)legendPlot.data[4];
        Range range = new Range(3, low, up, true);
        int k = (int) (-log10(range.getStep())) + 1;
        String fString = "####";
        if (k > 0) {
            fString = fString += ".";
            for (int i = 0; i < k; i++)
                fString = fString += "#";
        }
        int fontSize = height / 70;
        int titleFontSize = (int) (1.25 * fontSize);
        Font font = new Font("Dialog", 0, fontSize);
        Font titleFont = new Font("Dialog", 0, titleFontSize);
        DecimalFormat intf = new DecimalFormat(fString);
        vGraphics.setFont(font);
        if (params.get(ORIENTATION))
            for (float t = range.getLow(); t <= up; t += range.getStep())
                gr.drawString(intf.format(t), 70, height - 200 - (int) (height * scale * t));
        else
            for (float t = range.getLow(); t <= up; t += range.getStep())
                gr.drawString(intf.format(t), 40 + (height * scale * t) , height - 150);
        gr.setFont(titleFont);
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

    private boolean globals(double[] legendPlotData) {

        return true;
    }

    public void prepareGlyphs()
    {
        boxes.clear();
        if (localToWindow == null)
            localToWindow = getCurrentViewer().getLocToWin();
        if (getCurrentViewer() == null || localToWindow == null || inField == null || nGlyphs < 1)
            return;
        maxSample   = -Double.MAX_VALUE;
        maxGlyphVal = -Double.MAX_VALUE;
        minGlyphVal =  Double.MAX_VALUE;
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            if (countDataArray != null && countDataArray.getLong(iGlyph) > maxSample)
                maxSample = countDataArray.getLong(iGlyph);
        }

        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            if (minDataArray.getFloat(iGlyph) < minGlyphVal)
                minGlyphVal = minDataArray.getFloat(iGlyph);
            if (maxDataArray.getFloat(iGlyph) > maxGlyphVal)
                maxGlyphVal = maxDataArray.getFloat(iGlyph);
            if (countDataArray != null && countDataArray.getLong(iGlyph) > maxSample)
                maxSample = countDataArray.getLong(iGlyph);
            if (maxDataArray.getFloat(iGlyph) - minDataArray.getFloat(iGlyph) > maxRange)
                maxRange = maxDataArray.getFloat(iGlyph) - minDataArray.getFloat(iGlyph);
        }
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            double[] glData = new double[6];
            glData[0] = minDataArray.getFloat(iGlyph);
            glData[4] = maxDataArray.getFloat(iGlyph);
            if (medDataArray != null) {
                glData[1] =  q1DataArray.getFloat(iGlyph);
                glData[2] = medDataArray.getFloat(iGlyph);
                glData[3] =  q3DataArray.getFloat(iGlyph);
            }
            else {
                float s = sigmaDataArray.getFloat(iGlyph);
                glData[2] = avgDataArray.getFloat(iGlyph);
                glData[1] = Math.min(glData[2] - s, glData[0]);
                glData[3] = Math.max(glData[2] + s, glData[4]);
            }
            if (!params.get(ZERO_BASED))
                for (int j = 0; j < glData.length - 1; j++) {
                    glData[j] -= minGlyphVal;
                }
            glData[5] = 3;
            if (countDataArray != null)
                glData[5] *= params.get(WIDTH_BY_COUNT_LOG) ?
                             Math.log10(1 + countDataArray.getLong(iGlyph)):
                             countDataArray.getLong(iGlyph) / maxSample;
            if (glData[0] < minGlyphVal)
                minGlyphVal = glData[0];
            if (glData[4] > maxGlyphVal)
                maxGlyphVal = glData[4];
            if (countDataArray != null && countDataArray.getLong(iGlyph) > maxSample)
                maxSample = countDataArray.getLong(iGlyph);
            boxes.add(new SingleBoxplot(glData, params.get(BOX_COLOR), Color.LIGHT_GRAY, params.get(DRAW_VALS),fontParams));
        }
        maxRange = maxGlyphVal - minGlyphVal;
        double[] legendPlotData = new double[] {minGlyphVal, minGlyphVal + .2 * maxRange,
                                                minGlyphVal + .3 * maxRange,  minGlyphVal + .5 * maxRange,
                                                maxGlyphVal, 2 };
        legendPlot = new SingleBoxplot(legendPlotData, params.get(BOX_COLOR), Color.LIGHT_GRAY, false, fontParams);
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
                minDataArray =   inField.getComponent(glyphDataArrayNames[0]).getPhysicalFloatArray();
                q1DataArray =    inField.getComponent(glyphDataArrayNames[1]).getPhysicalFloatArray();
                medDataArray =   inField.getComponent(glyphDataArrayNames[2]).getPhysicalFloatArray();
                q3DataArray =    inField.getComponent(glyphDataArrayNames[3]).getPhysicalFloatArray();
                maxDataArray =   inField.getComponent(glyphDataArrayNames[4]).getPhysicalFloatArray();
                countDataArray = inField.getComponent(glyphDataArrayNames[5]).getRawArray();
                break;
            case 6:
                minDataArray =   inField.getComponent(glyphDataArrayNames[0]).getPhysicalFloatArray();
                avgDataArray =   inField.getComponent(glyphDataArrayNames[1]).getPhysicalFloatArray();
                sigmaDataArray = inField.getComponent(glyphDataArrayNames[2]).getPhysicalFloatArray();
                maxDataArray =   inField.getComponent(glyphDataArrayNames[3]).getPhysicalFloatArray();
                countDataArray = inField.getComponent(glyphDataArrayNames[4]).getRawArray();
                break;
            default:
                return;
        }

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
