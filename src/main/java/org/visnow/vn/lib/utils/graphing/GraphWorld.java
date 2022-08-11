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

package org.visnow.vn.lib.utils.graphing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.GeneralPath;
import java.util.Arrays;
import java.util.Vector;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import static org.visnow.jscic.utils.FloatingPointUtils.MAX_NUMBER_FLOAT;
import static org.visnow.jscic.utils.FloatingPointUtils.MIN_NUMBER_FLOAT;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.lib.utils.Range;
import org.visnow.vn.geometries.objects.Geometry2D;
import static org.visnow.vn.lib.utils.graphing.GraphParams.ARGUMENT;
import static org.visnow.vn.lib.utils.graphing.GraphParams.DATA;
import static org.visnow.vn.lib.utils.graphing.GraphParams.TIME;
import org.visnow.vn.lib.utils.probeInterfaces.NumericDisplay;
import org.visnow.vn.lib.utils.sort.IndirectComparator;
import org.visnow.vn.lib.utils.sort.IndirectSort;

/**
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class GraphWorld  extends Geometry2D {

    protected GraphParams params;
    protected J3DGraphics2D gr = null;
    protected int width = 100, height = 100;

    protected Field inField = null;
    protected RegularField inRegularField = null;
    protected IrregularField inIrregularField = null;
    protected int dim;

    protected DataArray argData;
    protected DisplayedData[] displayedData;

    protected int nComps;

    protected boolean computeOrig = true;
    protected int origX = 0,
                  origY = 0; // window coords of the lower left corner of graph area

    protected int graphWidth, graphHeight, lastw = -1, lasth = -1;
    protected int graphAreaWidth, graphAreaHeight;
    protected int graphAreaX,     graphAreaY;
    protected Range hRange, hLegendRange, vRange, vLegendRange;
    protected float dh, dv;

    protected float graphXMin, graphXMax;
    protected float graphYMin, graphYMax;
    protected float graphHMin, graphHMax, graphVMin, graphVMax;
    protected String hFormat, vFormat;
    protected int leftMargin, rightMargin, topMargin, bottomMargin;
    protected int legendX = -1, legendY = -1;
    protected boolean auto = true;
    protected boolean vertical = true;
    protected boolean drawArgLegend = true;

    protected float[] args;
    protected float physXMin = 0, physXMax = 10;
    protected String argName = "", argUnit = "";

    protected float[][] values;
    protected float[] physMins, physMaxs;
    protected float[] minima, maxima;
    protected float[] mMinima, mMaxima;
    protected float[] pMinima, physMinima, coeffs;
    protected int[] exponents;

    protected String[] axNames =    {"x", "y", "z"} , axUnits =   {"", "", ""};
    protected float[]  axPhysMin =  {0, 0, 0},        axPhysMax = {1, 1, 1};
    protected float[]  axMin =      {0, 0, 0},        axMax =     {1, 1, 1};

    protected float physYMin = 0, physYMax = 10;
    protected Color bgr = Color.BLACK;
    protected Color foregroundColor = Color.LIGHT_GRAY;
    protected Color[] graphColors;
    protected Stroke[] graphStrokes;
    protected String[] valueNames = {""};
    protected String[] valueUnits = {""};
    protected int[] valueExponents = {0};

    protected int fontHeight = 15;
    protected String longestCmpName = "";
    protected int[] graphLegendArea = new int[2];

    protected String title = null;

    protected int sortedArgs = 0;

    public GraphWorld(GraphParams params)
    {
        super();
        this.params = params;
        params.addParameterChangelistener((String name1) -> {
            if (inField == null)
                return;
            switch (name1) {
                case ARGUMENT:
                    updateDisplayedArguments();
                    break;
                case DATA:
                case TIME:
                    updateDisplayedValues();
                    break;
                default:
            }
        });
        name = "graph world";
    }

    boolean isDark(Color c)
    {
        float[] v = new float[3];
        c.getRGBColorComponents(v);
        return 0.299 * v[0] + 0.587 * v[1] + 0.114 * v[2] < .5;
    }

    public final void setInField(Field inField)
    {
        this.inField = inField;
        if (inField instanceof RegularField) {
            inRegularField = (RegularField)inField;
            inIrregularField = null;
        }
        else {
            inIrregularField = (IrregularField)inField;
            inRegularField = null;
        }
        dim = (int)inField.getNNodes();
        for (int i = 0; i < 3; i++) {
            if (inField.getAxesNames() != null)
                axNames[i] = inField.getAxesNames()[i];
            if (inField.getCoordsUnits()[i].equals("1"))
                axUnits[i] = "";
            else
                axUnits[i] = inField.getCoordsUnits()[i];
            axMin[i] =   inField.getPreferredExtents()[0][i];
            axMax[i] =   inField.getPreferredExtents()[1][i];
            if (inField.getPreferredPhysicalExtents()[0][i] < MAX_NUMBER_FLOAT)
                axPhysMin[i] = inField.getPreferredPhysicalExtents()[0][i];
            if (inField.getPreferredPhysicalExtents()[1][i] > MIN_NUMBER_FLOAT)
                axPhysMax[i] = inField.getPreferredPhysicalExtents()[1][i];
        }
    }

    public void setInData(float[] minima,  float[] maxima,
                          float[] mMinima, float[] mMaxima,
                          float[] pMinima, float[] physMinima,
                          float[] coeffs,  int[] exponents)
    {
        if (inField instanceof RegularField) {
            inRegularField = (RegularField)inField;
            inIrregularField = null;
        }
        else {
            inIrregularField = (IrregularField)inField;
            inRegularField = null;
        }
        this.minima     = minima;
        this.maxima     = maxima;
        this.mMinima    = mMinima;
        this.mMaxima    = mMaxima;
        this.pMinima    = pMinima;
        this.physMinima = physMinima;
        this.coeffs     = coeffs;
        this.exponents  = exponents;
        updateDisplayedArguments();
        updateDisplayedValues();
    }

    public  void updateDisplayedArguments()
    {
        float[][] xt   = inField.getExtents();
        float[][] phxt = inField.getPhysicalExtents();
        float c;
        if (params.getDisplayedData() == null || params.getDisplayedData().length < 1)
            return;
        float[] inCoords = null;
        if (params.getArgument().equalsIgnoreCase("x") ||
            params.getArgument().equalsIgnoreCase("y") ||
            params.getArgument().equalsIgnoreCase("z")) {
            if (inField.hasCoords())
                inCoords = inField.getCoords(params.getTime()).getData();
            else
                inCoords = inRegularField.getCoordsFromAffine().getData();
        }
        float xMin, xMax, d;
        if (inField == null || dim <= 0)
            return;
        args = new float[dim];
        switch (params.getArgument()) {
        case "index":
            for (int i = 0; i < dim; i++)
                args[i] = i;
            physXMin = 0;
            physXMax = dim;
            argName =  "index";
            argUnit =  "";
            break;
        case "x":
            c = (xt[0][0] == xt[1][0]) ? 1 : (phxt[1][0] - phxt[0][0]) / (xt[1][0] - xt[0][0]);
            for (int i = 0; i < dim; i++)
                args[i] = phxt[0][0] + c * (inCoords[3 * i] - xt[0][0]);
            xMin =     axMin[0];
            xMax =     axMax[0];
            physXMin = axPhysMin[0];
            physXMax = axPhysMax[0];
            argName =  axNames[0];
            argUnit =  axUnits[0];
            break;
        case "y":
            c = (xt[1][0] == xt[1][1]) ? 1 : (phxt[1][1] - phxt[0][1]) / (xt[1][1] - xt[0][1]);
            for (int i = 0; i < dim; i++)
                args[i] = phxt[0][1] + c * (inCoords[3 * i + 1] - xt[0][1]);
            xMin =     axMin[1];
            xMax =     axMax[1];
            physXMin = axPhysMin[1];
            physXMax = axPhysMax[1];
            argName =  axNames[1];
            argUnit =  axUnits[1];
            break;
        case "z":
            c = (xt[0][2] == xt[1][2]) ? 1 : (phxt[1][2] - phxt[0][2]) / (xt[1][2] - xt[0][2]);
            for (int i = 0; i < dim; i++)
                args[i] =  phxt[0][2] + c * (inCoords[3 * i + 2] - xt[0][2]);
            xMin =     axMin[2];
            xMax =     axMax[2];
            physXMin = axPhysMin[2];
            physXMax = axPhysMax[2];
            argName =  axNames[2];
            argUnit =  axUnits[2];
            break;
        default:
            argData = inField.getComponent(params.getArgument());
            if (argData == null || !argData.isNumeric())
                return;
            argData.setCurrentTime(params.getTime());
            physXMin = (float)argData.getPreferredPhysMinValue();
            physXMax = (float)argData.getPreferredPhysMaxValue();
            xMin = (float)argData.getPreferredMinValue();
            xMax = (float)argData.getPreferredMaxValue();
            argName = argData.getName();
            argUnit = argData.getUnit();
            d = 1;
            if (xMax > xMin)
                d = (physXMax - physXMin) / (xMax - xMin);
            else {
                xMax -= .5f;
                xMin -= .5f;
            }
            LargeArray data = argData.getVectorLength() == 1 ?
                              argData.getRawArray() :
                              argData.getVectorNorms();
            for (int i = 0; i < dim; i++)
                args[i] = physXMin + d * (data.getFloat(i) - xMin);
        }
        sortedArgs = (int)Math.signum(args[dim - 1] - args[0]);
        for (int i = 1; i < dim; i++)
            if ((int)Math.signum(args[i] - args[i - 1]) != sortedArgs) {
                sortedArgs = 0;
                break;
            }
        setArgData(params.getArgument(), args);
    }


    public void updateDisplayedValues()
    {
        displayedData = params.getDisplayedData();
        if (displayedData == null || displayedData.length < 1 ||
            minima == null || maxima == null)
            return;
        int nData = 0;
        int maxCmpNameLen = 0;
        for (DisplayedData dData : displayedData)
            if (dData.isDisplayed())
                nData += 1;
        values = new float[nData][dim];
        physMins = new float[nData];
        physMaxs = new float[nData];
        valueNames = new String[nData];
        valueUnits = new String[nData];
        valueExponents = new int[nData];
        graphColors = new Color[nData];
        graphStrokes = new Stroke[nData];
        for (int i = 0, j = 0; i < displayedData.length; i++)
            if (displayedData[i].isDisplayed()) {
                int iData = displayedData[i].getIndex();
                argData = inField.getComponent(iData);
                if (argData == null || !argData.isNumeric())
                    continue;
                graphColors[j] = displayedData[i].getColor();
                graphStrokes[j] = displayedData[i].getStroke();
                valueNames[j] = argData.getName();
                valueUnits[j] = argData.getUnit();
                float[] data;
                if (argData.getVectorLength() == 1)
                    data = argData.getRawArray(params.getTime()).getFloatData();
                else {
                    int vLen = argData.getVectorLength();
                    float[]  dt = argData.getRawArray(params.getTime()).getFloatData();
                    data = new float[dim];
                    for (int k = 0; k < dim; k++) {
                        double norm = 0;
                        for (int l = 0; l < vLen; l++)
                            norm += dt[vLen * k + l] * dt[vLen * k + l];
                        data[k] = (float)Math.sqrt(norm);
                    }
                }

                float pMin  = (float)argData.getPreferredMinValue();
                float phMin = (float)argData.getPreferredPhysMinValue();
                float coeff = (float)((argData.getPreferredPhysMaxValue() - phMin) /
                                                      (argData.getPreferredMaxValue() - pMin));
                for (int k = 0; k < dim; k++)
                    values[j][k] = phMin + coeff * (data[k] - pMin);
                if (params.isCommonRange()) {
                    physMins[j] = mMinima[i];
                    physMaxs[j] = mMaxima[i];
                    float exp = valueExponents [j] = exponents[i];
                    float scale = (float)Math.pow(10, -exp);
                    for (int k = 0; k < dim; k++)
                        values[j][k] *= scale;
                }
                else {
                    physMins[j] = minima[i];
                    physMaxs[j] = maxima[i];
                    valueExponents [j] = 0;
                }
                String ls = legendString(j);
                if (maxCmpNameLen < ls.length()) {
                    maxCmpNameLen = ls.length();
                    longestCmpName  = ls;
                }
                j += 1;
            }
        updateMinMax(physMins, physMaxs);
    }

    public int[] computeLegendArea(boolean vertical)
    {
        fontHeight = (int) (height * params.getFontSize());
        gr.setFont(new java.awt.Font("Dialog", 0, fontHeight));
        FontMetrics fm = gr.getFontMetrics();
        if (vertical)
            return new int[] {
                   Math.max(80, 10 + fm.stringWidth(longestCmpName)),
                   values.length * (fontHeight + 8) + 5};
        else
            return new int[] {
                   90 + fm.stringWidth(longestCmpName),
                   values.length * (fontHeight + 3) + 5};
    }

    public boolean pointInside(int ix, int iy)
    {
        return ix >= origX && ix <= origX + graphWidth &&
               iy >= origY - graphHeight && iy <= origY;
    }

    void prepareGraph(J3DGraphics2D gr, int width, int height)
    {
        if (params.getDisplayedData() == null || params.getDisplayedData().length < 1)
            return;
        this.gr = gr;
        this.width = width;
        this.height = height;
        graphLegendArea = computeLegendArea(params.vertical());
        fontHeight = (int) (height * params.getFontSize());
        gr.setFont(new java.awt.Font("Dialog", 0, fontHeight));
        FontMetrics fm = gr.getFontMetrics();
        topMargin = 3;
        bottomMargin = fontHeight + 5;
        if (params.vertical())
            topMargin += fontHeight + 3;
        else
            bottomMargin += fontHeight + 3;
        if (title != null && !title.isEmpty())
            topMargin  += 2 * fontHeight + 3;
        rightMargin = 10;
        graphXMax = physXMin + (physXMax - physXMin) * params.getArgumentRange()[1] / 100;
        graphXMin = physXMin + (physXMax - physXMin) * params.getArgumentRange()[0] / 100; // selected argument range
        graphYMax = physYMin + (physYMax - physYMin) * params.getValueRange()[1] / 100;
        graphYMin = physYMin + (physYMax - physYMin) * params.getValueRange()[0] / 100;    // selected values range

        graphWidth  = (int)(width  * params.getGraphWidth());  //horizontal graph area extent
        graphHeight = (int)(height * params.getGraphHeight());   //vertical graph area extent

        if (params.vertical()) {
            graphHMin = graphYMin;
            graphHMax = graphYMax;
            graphVMin = graphXMin;
            graphVMax = graphXMax;
        }
        else {
            graphVMin = graphYMin;
            graphVMax = graphYMax;
            graphHMin = graphXMin;
            graphHMax = graphXMax;
        }
        dh = graphWidth / (graphHMax - graphHMin);
        dv = graphHeight / (graphVMax - graphVMin);
        if (computeOrig) {
            origX = (int) (width * params.getXPosition());
            origY = (int) (height * params.getYPosition());
        }

        /*
        computation of round values for ticks and labels for vertical axis
        */
        vRange       = new Range(graphHeight , graphVMin, graphVMax, false);
        vFormat = Range.formatString(graphVMin, graphVMax, graphHeight / (3 * fm.getHeight()), false);
        vLegendRange = new Range(graphHeight / (5 * fontHeight) , graphVMin, graphVMax, false);
        leftMargin = fm.stringWidth(String.format(vFormat, graphVMax)) + 2 * fontHeight;
        /*
        computetion of round values for ticks and labels for horizontal axis
        */
        hRange       = new Range(graphWidth , graphHMin, graphHMax, false);
        hFormat = Range.formatString(graphHMin, graphHMax, graphWidth / (10 * fm.getHeight()), false);
        int xll = fm.stringWidth("##.###    ");
        hFormat = Range.formatString(graphHMin, graphHMax, graphWidth / xll, false);
        hLegendRange = new Range(graphWidth / xll , graphHMin, graphHMax, false);
        graphAreaWidth = graphWidth + leftMargin + rightMargin;
        graphAreaHeight = graphHeight + topMargin + bottomMargin;
        graphAreaX = origX - leftMargin;
        graphAreaY = origY - graphHeight - topMargin;
    }

    public int[] getBackgroundDims()
    {
        return new int[]{graphAreaX, graphAreaY, graphAreaWidth, graphAreaHeight};
    }

    private String legendString(int i)
    {
        String decimal = "";
        switch (valueExponents[i]) {
            case 0:
                break;
            case 1:
                decimal = "*10";
                break;
            case 2:
                decimal = "*100";
                break;
            case 3:
                decimal = "*1000";
                break;
            case -1:
                decimal = "/10";
                break;
            case -2:
                decimal = "/100";
                break;
            case -3:
                decimal = "/1000";
                break;
            default:
                if (valueExponents[i] < 0)
                    decimal = "/10^" + Math.abs(valueExponents[i]);
                else
                    decimal = "*10^" + Math.abs(valueExponents[i]);
        }
        if (valueUnits[i] != null &&
           !valueUnits[i].isEmpty() &&
           !valueUnits[i].equals("1"))
            return valueNames[i] + "(" + decimal + valueUnits[i] + ")";
        else if (!decimal.isEmpty())
            return valueNames[i] + "(" + decimal + ")";
        else
            return valueNames[i];
    }


    public void drawBackground(int x, int y, int w, int h)
    {
        if (params.fillRect()) {
            Color std = gr.getColor();
            bgr = params.isAutoBgr() ? params.getWindowBgrColor() : params.getUserBgrColor();
            float[] colCmp = new float[4];
            bgr.getComponents(colCmp);
            gr.setColor(new Color(colCmp[0], colCmp[1], colCmp[2], params.getBgrTransparency()));
            gr.fillRect(x,y,w,h);
            gr.setColor(std);
        }
    }

    public void drawFrame(int x, int y, int w, int h)
    {
        if (params.drawFrame()) {
            Color std = gr.getColor();
            gr.setStroke(new BasicStroke(params.getLineWidth()));
            gr.setColor(foregroundColor);
            gr.drawRect(x,y,w,h);
            gr.setColor(std);
        }
    }

    private void drawBackground()
    {
        drawBackground(graphAreaX, graphAreaY, graphAreaWidth, graphAreaHeight);
        drawFrame(graphAreaX, graphAreaY, graphAreaWidth, graphAreaHeight);
    }

    private void drawTitle(int ix, int iy)
    {
        if (title == null || title.isEmpty())
            return;
        gr.setColor(foregroundColor);
        int titleFontHeight = 2 * fontHeight;
        gr.setFont(new java.awt.Font("Dialog", 0, titleFontHeight));
        FontMetrics fm = gr.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        gr.drawString(title, ix - titleWidth, iy);
        gr.setFont(new java.awt.Font("Dialog", 0, fontHeight));
    }


    public void drawColorLegend(int ix, int iy, boolean vertical)
    {
        drawBackground(ix, iy, graphLegendArea[0], graphLegendArea[1]);
        for (int i = 0; i < values.length; i++) {
            iy += 2;
            gr.setColor(graphColors[i]);
            gr.setStroke(graphStrokes[i]);
            if (vertical) {
                gr.drawLine(ix + 5,  iy + fontHeight + 4,
                            ix + 75, iy + fontHeight + 4);
                gr.drawString(legendString(i), ix + 5, iy + fontHeight);
                iy += fontHeight + 6;
            }
            else {
                gr.drawLine(ix + 5,  iy + fontHeight / 2,
                            ix + 75, iy + fontHeight / 2);
                gr.drawString(legendString(i), ix + 82, iy + fontHeight);
                iy += fontHeight + 3;
            }
        }
        gr.setColor(params.getColor());
        gr.setStroke(new BasicStroke(params.getLineWidth()));
    }

    private void drawAxes()
    {
        GeneralPath axes = new GeneralPath();
        gr.setStroke(new BasicStroke(params.getLineWidth()));
        gr.setColor(foregroundColor);
        axes.moveTo(origX, origY - graphHeight);
        axes.lineTo(origX, origY);
        axes.lineTo(origX + graphWidth, origY);
        gr.draw(axes);
        if (drawArgLegend) {
            if (params.vertical())
                gr.drawString(argUnit.isEmpty() ? argName : argName + "[" + argUnit + "]",
                              origX - 5, origY - graphHeight - 5);
            else {
                FontMetrics fm = gr.getFontMetrics();
               int argWidth = fm.stringWidth(argName);
                gr.drawString(argUnit.isEmpty() ? argName : argName + "[" + argUnit + "]",
                              origX + graphWidth - argWidth,  origY + 2 * fontHeight + 5);
            }
        }
        GeneralPath ticklines = new GeneralPath();
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        for (float horizontalTick = hLegendRange.getRange()[0];
                   horizontalTick <= hLegendRange.getRange()[1];
                   horizontalTick += hLegendRange.getStep())
            if (horizontalTick >= graphHMin  && horizontalTick <= graphHMax) {
                float xs = origX + (horizontalTick - graphHMin) * dh;
                ticklines.moveTo(xs, origY);
                ticklines.lineTo(xs, origY - graphHeight);
                gr.drawString(String.format(hFormat, horizontalTick), xs - 5, origY + 3 + fontHeight);
            }

        for (float verticalTick = vLegendRange.getRange()[0];
                   verticalTick <= vLegendRange.getRange()[1];
                   verticalTick += vLegendRange.getStep())
            if (verticalTick >= graphVMin  && verticalTick <= graphVMax) {
                float ys = origY - (verticalTick - graphVMin) * dv;
                ticklines.moveTo(origX, ys);
                ticklines.lineTo(origX + graphWidth, ys);
                gr.drawString(String.format(vFormat, verticalTick), graphAreaX + 5, ys);
            }
        gr.draw(ticklines);
    }

    private int[] toScr(float x, float y)
    {
        return new int[] {(int)(origX + (x - graphHMin) * dh), (int)(origY - (y - graphVMin) * dv)};
    }

    private float[] toScrFloat(float x, float y)
    {
        if (params.vertical())
            return new float[]{origX + (x - graphHMin) * dh, origY - (y - graphVMin) * dv};
        else
            return new float[]{origX + (y - graphHMin) * dh, origY - (x - graphVMin) * dv};
    }

    private float[] fromScr(int ix, int iy)
    {
        return new float[]{(ix - origX) / dh + graphHMin, (origY - iy) / dv + graphVMin};
    }

    private int[] nodes;

    private void drawGraphs()
    {
        boolean verticalPlot = params.vertical();
        byte mask[] = null;
        if (inField.hasMask())
            mask = inField.getCurrentMask().getData();
        gr.setClip(origX - 3 , origY - graphHeight - 3, graphWidth + 6, graphHeight + 6);
        for (int drawable = 0; drawable < values.length; drawable++) {
            gr.setColor(graphColors[drawable]);
            gr.setStroke(graphStrokes[drawable]);
            float[] grData = values[drawable];
            if (params.drawPointCloud()) {
                gr.setStroke(new BasicStroke(params.getLineWidth()));
                int l = (int)(params.getLineWidth() / 2);
                for (int i = 0; i < grData.length; i++) {
                    if (mask != null && mask[i] == 0)
                        continue;
                    int[] p = verticalPlot ? toScr(grData[i], args[i]) : toScr(args[i], grData[i]);
                    gr.drawLine(p[0], p[1] - l, p[0], p[1] + l + 1);
                }
            } else if (inField instanceof RegularField) {
                GeneralPath path = new GeneralPath();
                float[] p = toScrFloat(grData[0], args[0]);
                path.moveTo(p[0], p[1]);
                for (int j = 1; j < grData.length; j++) {
                    p = toScrFloat(grData[j], args[j]);
                    if (mask != null && mask[j] == 0)
                        path.moveTo(p[0], p[1]);
                    else
                        path.lineTo(p[0], p[1]);
                }
                gr.draw(path);
            } else {
                byte[] drawnNodes = new byte[grData.length];
                Arrays.fill(drawnNodes, (byte) 0);
                GeneralPath path = new GeneralPath();
                for (CellSet cs : inIrregularField.getCellSets()) {
                    nodes = null;
                    if (cs.getBoundaryCellArray(CellType.SEGMENT) != null)
                        nodes = cs.getBoundaryCellArray(CellType.SEGMENT).getNodes();
                    else if (cs.getCellArray(CellType.SEGMENT) != null)
                        nodes = cs.getCellArray(CellType.SEGMENT).getNodes();
                    if (nodes != null && nodes.length > 0) {
                        int[] sorted = IndirectSort.indirectSort(nodes.length / 2,
                                new IndirectComparator(){
                                    @Override
                                    public int compare(int i, int j)
                                    {
                                        return nodes[2 * i] < nodes[2 * j] ? 1 : -1;
                                    }
                                });
                        int k1 = -1, k0 = -1;
                        for (int i = 1; i < sorted.length; i ++) {
                            k0 = nodes[2 * sorted[i]];
                            drawnNodes[k0] = (byte) 1;
                            float[] p = toScrFloat(grData[k0], args[k0]);
                            if (k0 != k1)
                                path.moveTo(p[0], p[1]);
                            k1 = nodes[2 * sorted[i] + 1];
                            drawnNodes[k1] = (byte) 1;
                            p = toScrFloat(grData[k1], args[k1]);
                            path.lineTo(p[0], p[1]);
                        }
                    }
                }
                gr.draw(path);
                for (int i = 0; i < grData.length; i++) {
                    if (drawnNodes[i] == (byte) 0) {
                        int[] p = verticalPlot ? toScr(grData[i], args[i]) : toScr(args[i], grData[i]);
                        gr.drawLine(p[0], p[1], p[0], p[1]);
                    }
                }
            }
        }
        gr.setClip(0,0,width,height);
        gr.setStroke(new BasicStroke(params.getLineWidth()));
    }

    private void showTooltip(int ix, int iy)
    {
        if (params.drawPointCloud() || !pointInside(ix, iy))
            return;
        float[] v = fromScr(ix, iy);
        if (sortedArgs == 0)
            return;
        float arg = params.vertical() ? v[1] : v[0];
        int index = java.util.Arrays.binarySearch(args, arg);
        Vector<String> names = new Vector<>();
        Vector<float[]> vals = new Vector<>();
        Vector<Color> colors = new Vector<>();
        int lMin, lMax;
        if (params.vertical()) {
            lMin = origX;
            lMax = origX + graphWidth;
        }
        else {
            lMin = origY;
            lMax = origY - graphHeight;
        }
        names.add(params.getArgument());
        vals.add(new float[]{arg});
        colors.add(NumericDisplay.isDark(bgr) ? Color.LIGHT_GRAY : Color.DARK_GRAY);
        for (int i = 0; i < values.length; i++) {
            names.add(valueNames[i]);
            colors.add(graphColors[i]);
            if (index >= 0)
                vals.add(new float[]{values[i][index]});
            else{
                int k = -(index + 1);
                float t = 0;
                if (k >= args.length - 1)
                    k -= 1;
                else if (k > 0)
                    t = (arg - args[k - 1]) / (args[k] - args[k - 1]);
                if (k == 0)
                    vals.add(new float[]{values[i][k]});
                else
                    vals.add(new float[]{t * values[i][k] + (1 - t) * values[i][k - 1]});
            }
        }
        NumericDisplay.displayPointValues(gr, ix, iy,  names, vals, width, height, fontHeight,
                                              bgr, params.getBgrTransparency(), colors);
        gr.setColor(foregroundColor);
        if (params.vertical())
            gr.drawLine(lMin, iy, lMax, iy);
        else
            gr.drawLine(ix, lMin, ix, lMax);
    }

    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height, String title)
    {
        this.gr = gr;
        this.title = title;
        bgr = params.isAutoBgr() ? params.getWindowBgrColor() : params.getUserBgrColor();
        if (params.colorAuto())
            foregroundColor = isDark(params.getEffectiweBgrColor()) ? Color.LIGHT_GRAY : Color.DARK_GRAY;
        else
            foregroundColor = params.getColor();
        gr.setColor(foregroundColor);
        float[] colCmp = new float[4];
        bgr.getComponents(colCmp);
        bgr = new Color(colCmp[0], colCmp[1], colCmp[2], params.getBgrTransparency());
        if (params.getDisplayedData() == null || params.getDisplayedData().length < 1)
            return;
        RenderingHints hints = new RenderingHints(RenderingHints.KEY_ANTIALIASING,
                                                  RenderingHints.VALUE_ANTIALIAS_ON);
        hints.put(RenderingHints.KEY_TEXT_ANTIALIASING,
                  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        hints.put(RenderingHints.KEY_RENDERING,
                  RenderingHints.VALUE_RENDER_QUALITY);
        this.width  = width;
        this.height = height;
        prepareGraph(gr, width, height);
        drawBackground();
        drawTitle(origX + graphWidth, origY - graphHeight - 10);
        if (legendX > 0 && legendY > 0)
            drawColorLegend(legendX, legendY, vertical);
        else if (auto) {
            if (params.vertical())
                drawColorLegend(origX + graphWidth + 5, origY - graphLegendArea[0], true);
            else
                drawColorLegend(origX + -10, origY - graphHeight - graphLegendArea[1] - topMargin - 5, false);
        }
        if (values != null && values.length > 0 &&
            args != null && args.length > 1) {
            drawAxes();
            drawGraphs();
        }
        if (params.showTooltip())
            showTooltip(params.getTooltipPosition()[0], params.getTooltipPosition()[1]);
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        draw2D(gr, ltw, width, height, params.getTitle());
    }

    public void setPhysXExtents(float physXMin, float physXMax) {
        this.physXMin = physXMin;
        this.physXMax = physXMax;
    }

    public void setArgData(String argName, float[] args)
    {
        this.argName = argName;
        this.args = args;
        physXMin = physXMax = args[0];
        for (int i = 1; i < args.length; i++) {
            if (physXMax < args[i])
                physXMax = args[i];
            if (physXMin > args[i])
                physXMin = args[i];
        }
    }

    public void updateMinMax(float[] mins, float[] maxs)
    {
        physYMin = Float.MAX_VALUE;
        physYMax = -Float.MAX_VALUE;
        for (int i = 0; i < mins.length; i++) {
            if (mins[i] < physYMin)
                physYMin = mins[i];
            if (maxs[i] > physYMax)
                physYMax = maxs[i];
        }
    }

    public void setArgs(float[] args) {
        this.args = args;
    }

    public void setArgName(String argName) {
        this.argName = argName;
    }


    public int getOrigX()
    {
        return origX;
    }

    public int getOrigY()
    {
        return origY;
    }

    public int getGraphAreaWidth()
    {
        return graphAreaWidth;
    }

    public int getGraphAreaHeight()
    {
        return graphAreaHeight;
    }

    public int getLeftMargin()
    {
        return leftMargin;
    }

    public int getRightMargin()
    {
        return rightMargin;
    }

    public int getTopMargin()
    {
        return topMargin;
    }

    public int getBottomMargin()
    {
        return bottomMargin;
    }

    public int[] getGraphLegendArea() {
        return graphLegendArea;
    }

    public void setOrig(int origX, int origY)
    {
        this.origX = origX;
        this.origY = origY;
        computeOrig = false;
    }

    public void setComputeOrig(boolean computeOrig)
    {
        this.computeOrig = computeOrig;
    }

     public void setDrawLegendParams(boolean auto,  boolean vertical) {
        this.auto = auto;
        this.vertical = vertical;
    }

    public void setDrawLegendParams(int x, int y, boolean vertical) {
        legendX = x;
        legendY = y;
        auto = false;
        this.vertical = vertical;
    }

    public void setDrawArgLegend(boolean drawXLegend) {
        this.drawArgLegend = drawXLegend;
    }

    public Color getForegroundColor()
    {
        return foregroundColor;
    }

}
