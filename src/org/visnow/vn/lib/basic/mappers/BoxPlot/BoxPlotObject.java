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
import java.util.Vector;
import org.jogamp.java3d.*;
import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.jscic.dataarrays.DataArray;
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

    protected Vector<SingleBoxplot> boxes = new Vector<>();
    protected SingleBoxplot legendPlot = null;
    protected Parameters params;
    protected FontParams fontParams;
    protected Field inField = null;
    protected DataArray glyphDataArray;
    protected NodeSelector nodeSelector = new NodeSelector();
    protected float[] baseCoords = null;
    protected int[] glyphIn = null;
    protected int nGlyphs = 0;
    protected Graphics2D graphics;
    protected float[] data;
    protected int vlen = 1;
    protected boolean stats = false;
    protected int minPos = -1;
    protected int maxPos = -1;
    protected int avgPos = -1;
    protected int sigmaPos = -1;
    protected int q1Pos = -1;
    protected int medPos = -1;
    protected int q3Pos = -1;
    protected int countPos = -1;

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
            boxes.get(sorted[i]).draw2D(gr, (int)icrds[0], (int)icrds[1], height * scale, width * hscale);
        }

        legendPlot.draw2D((Graphics2D)vGraphics, 50, height - 200, height * scale, width * hscale);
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
        for (float t = range.getLow(); t <= up; t += range.getStep())
            gr.drawString(intf.format(t), 70, height - 200 - (int) (height * scale * t));
        gr.setFont(titleFont);
    }

    private void updateCoords()
    {
        if (nGlyphs <= 0)
            return;
        if (baseCoords == null ||
            baseCoords.length != 3 * nGlyphs)
            baseCoords = new float[3 * nGlyphs];
        for (int i = 0; i < baseCoords.length; i++)
            baseCoords[i] = 0;
        float[] coords = inField.hasCoords() ?
                         inField.getCurrentCoords().getData() :
          ((RegularField)inField).getCoordsFromAffine().getData();
        for (int i = 0; i < nGlyphs; i++)
            System.arraycopy(coords, 3 * (int)glyphIn[i], baseCoords, 3 * i, 3);
    }

    private void prepareGlyphCount()
    {
        nGlyphs = 0;
        glyphDataArray = inField.getComponent(params.get(COMPONENT).getComponentName());
        if (glyphDataArray == null)
            return;
        NodeSelector nodeSelector = new NodeSelector();
        if (inField.hasMask())
            nodeSelector = new MaskSelector(inField.getCurrentMask());

        int maxNGlyphs = 1;
        DownsizeParams downParams = params.get(DOWNSIZE);
        int[] low = new int[0];
        int[] up = new int[0];
        int[] down = new int[0];
        if (inField instanceof RegularField) {
            int[] dims = ((RegularField)inField).getDims();
            low = new int[dims.length];
            up = new int[dims.length];
            for (int i = 0; i < dims.length; i++) {
                up[i]  = dims[i];
                low[i] = 0;
            }
            down = downParams.getDown();
            for (int i = 0; i < ((RegularField) inField).getDimNum(); i++)
                maxNGlyphs *= (up[i] - low[i]) / down[i] + 1;
        } else
            maxNGlyphs = (int)downParams.getPreferredSize();
        long[] tmpGlyphIn = DownsizeSelect.select(inField, downParams.isRandom(), maxNGlyphs,
                                                  nodeSelector, low, up, down, true);
        nGlyphs = tmpGlyphIn.length;
        glyphIn = new int[nGlyphs];
        for (int i = 0; i < tmpGlyphIn.length; i++)
            glyphIn[i] = (int)tmpGlyphIn[i];
    }

    public void prepareGlyphs()
    {
        boxes.clear();
        if (localToWindow == null)
            localToWindow = getCurrentViewer().getLocToWin();
        if (getCurrentViewer() == null || localToWindow == null || inField == null)
            return;
        if (glyphDataArray == null || nGlyphs < 1)
            return;
        maxSample   = -Double.MAX_VALUE;
        maxGlyphVal = -Double.MAX_VALUE;
        minGlyphVal =  Double.MAX_VALUE;
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            double[] glyphData = glyphDataArray.getDoubleElement(iGlyph);
            if (glyphData[minPos] < minGlyphVal)
                minGlyphVal = glyphData[minPos];
            if (glyphData[maxPos] > maxGlyphVal)
                maxGlyphVal = glyphData[maxPos];
            if (countPos >= 0 && glyphData[countPos] > maxSample)
                maxSample = glyphData[countPos];
            if (glyphData[maxPos] - glyphData[minPos] > maxRange)
                maxRange = glyphData[maxPos] - glyphData[minPos];
        }
        for (int i = 0; i < glyphIn.length; i++) {
            int iGlyph = glyphIn[i];
            double[] glyphData = glyphDataArray.getDoubleElement(iGlyph);
            double[] glData = new double[6];
            glData[0] = glyphData[minPos];
            glData[4] = glyphData[maxPos];
            if (medPos >= 0) {
                glData[1] = glyphData[q1Pos];
                glData[2] = glyphData[medPos];
                glData[3] = glyphData[q3Pos];
            }
            else {
                glData[1] = glyphData[avgPos] - glyphData[sigmaPos];
                glData[2] = glyphData[avgPos];
                glData[3] = glyphData[avgPos] + glyphData[sigmaPos];
            }
            if (!params.get(ZERO_BASED))
                for (int j = 0; j < glData.length - 1; j++) {
                    glData[j] -= minGlyphVal;
                }
            glData[5] = 3;
            if (countPos >= 0)
                glData[5] *= params.get(WIDTH_BY_COUNT_LOG) ?
                             Math.log10(1 + glyphData[countPos]):
                             glyphData[countPos] / maxSample;
            boxes.add(new SingleBoxplot(glData, Color.WHITE, Color.LIGHT_GRAY));
        }
        double[] legendPlotData = new double[] {minGlyphVal, minGlyphVal + .2 * maxRange,
                                                minGlyphVal + .3 * maxRange,  minGlyphVal + .5 * maxRange,
                                                maxGlyphVal, 2 };
        legendPlot = new SingleBoxplot(legendPlotData, Color.WHITE, Color.LIGHT_GRAY);
        geometryObj.getCurrentViewer().refresh();
    }

    public void update(Field inField, Parameters params)
    {
        if (inField == null || params == null)
            return;
        this.inField = inField;
        this.params = params;
        String componentName = params.get(COMPONENT).getComponentName();
        if (componentName == null)
            return;
        glyphDataArray = inField.getComponent(componentName);

        minPos = maxPos = -1;
        avgPos = sigmaPos = -1;
        q1Pos = medPos = q3Pos = -1;
        countPos = -1;
        String[] uData = glyphDataArray.getUserData();
        for (int i = 1; i < uData.length; i++)
            switch (uData[i]) {
            case "min":
                minPos   = i - 1;
                break;
            case "max":
                maxPos   = i - 1;
                break;
            case "avg":
                avgPos   = i - 1;
                break;
            case "sigma":
                sigmaPos = i - 1;
                break;
            case "q1":
                q1Pos    = i - 1;
                break;
            case "med":
                medPos   = i - 1;
                break;
            case "q3":
                q3Pos    = i - 1;
                break;
            case "count":
                countPos = i - 1;
                break;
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
