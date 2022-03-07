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

package org.visnow.vn.geometries.objects.ColorLegends;

import java.awt.*;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import org.visnow.vn.geometries.parameters.ColormapLegendParams;
import static org.visnow.vn.geometries.parameters.LegendParams.Position.*;
import org.visnow.vn.lib.utils.Range;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.geometries.parameters.ComponentColorMap;
import org.visnow.vn.geometries.parameters.DataMappingParams;
import org.visnow.vn.geometries.parameters.LegendParams;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class ColormapLegend
{
    private ComponentColorMap colormap;

    private static final void drawHorizontalLegendTicks(Graphics2D gr, LegendParams params, boolean discreteData,
                                                        Range range, float low, float up,
                                                        int x, int y, int l, int w)
    {
        gr.setColor(params.getColor());
        gr.setStroke(new BasicStroke(1));
        GeneralPath ticks = new GeneralPath();
        if (!discreteData) {
            ticks.moveTo(x, y);
            ticks.lineTo(x, y + w - 1);
            ticks.lineTo(x + l, y + w - 1);
            ticks.lineTo(x + l, y);
            ticks.lineTo(x, y);
        }
        for (float t = range.getLow(); t <= up; t += range.getStep()) {
            int i = x + (int) (l * (t - low) / (up - low));
            ticks.moveTo(i, y);
            ticks.lineTo(i, y + w - 1);
        }
        gr.draw(ticks);
    }

    private static final void drawHorizontalLegendRectangle(Graphics2D gr, DataMappingParams mapParams, LegendParams params,
                                                            boolean discreteData, float[] thrTable,
                                                            Range range, float low, float up,  float clow, float cup,
                                                            int x, int y, int l, int w)
    {
        int[] colorMapLookup;
        if (params != null && ((ColormapLegendParams)params).getColorMapLookup() != null)
            colorMapLookup =  ((ColormapLegendParams)params).getColorMapLookup();
        else
            colorMapLookup = mapParams.getColorMap0().getRGBColorTable();
        if (discreteData) {
            gr.setStroke(new BasicStroke(2));
            for (int i = 0; i < thrTable.length; i++) {
                float v = thrTable[i];
                int k = (int) (255 * (v - clow) / (cup - clow));
                if (k < 0)
                    k = 0;
                if (k > 255)
                    k = 255;
                gr.setColor(new Color(colorMapLookup[k]));
                int j = x + (int) (l * (v - low) / (up - low));
                gr.drawLine(j, y, j, y + w);
            }
            gr.setColor(params.getColor());
            gr.setStroke(new BasicStroke(1));
        }
        else {
            BufferedImage img = new BufferedImage(256, 2, BufferedImage.TYPE_INT_ARGB);
            int[] pix = new int[512];
            for (int i = 0; i < 256; i++)
                pix[i] = pix[i + 256] = colorMapLookup[i];
            img.setRGB(0, 0, 256, 2, pix, 0, 256);
            gr.drawImage(img, x, y, l, w, null);
            drawHorizontalLegendTicks(gr, params, discreteData,
                                      range, low, up, x, y, l, w);
        }
    }

    private static void drawVerticalLegendTicks(Graphics2D gr, DataMappingParams mapParams, LegendParams params,
                                                boolean discreteData,
                                                Range range, float low, float up,
                                                int x, int y, int l, int w)
    {
        gr.setColor(params.getColor());
        gr.setStroke(new BasicStroke(1));
        GeneralPath ticks = new GeneralPath();
        if (!discreteData) {
            ticks.moveTo(x, y);
            ticks.lineTo(x, y + l - 1);
            ticks.lineTo(x + w - 1, y + l - 1);
            ticks.lineTo(x + w - 1, y);
            ticks.lineTo(x, y);
        }
        for (float t = range.getLow(); t <= up; t += range.getStep()) {
            int i = y + l - (int) (l * (t - low) / (up - low));
            ticks.moveTo(x, i);
            ticks.lineTo(x + w - 1, i);
        }
        gr.draw(ticks);
    }

    private static void drawVerticalLegendRectangle(Graphics2D gr, DataMappingParams mapParams, LegendParams params,
                                                    boolean discreteData, float[] remappedThr,
                                                    Range range, float low, float up, float clow, float cup,
                                                    int x, int y, int l, int w)
    {
        int[] colorMapLookup;
        if (params != null && ((ColormapLegendParams)params).getColorMapLookup() != null)
            colorMapLookup = ((ColormapLegendParams)params).getColorMapLookup();
        else
            colorMapLookup = mapParams.getColorMap0().getRGBColorTable();
        if (discreteData) {
            gr.setStroke(new BasicStroke(2));
            for (int i = 0; i < remappedThr.length; i++) {
                float v = remappedThr[i];
                int k = (int) (255 * (v - clow) / (cup - clow));
                if (k < 0)
                    k = 0;
                if (k > 255)
                    k = 255;
                gr.setColor(new Color(colorMapLookup[k]));
                int j = y + l - (int) (l * (v - low) / (up - low));
                gr.drawLine(x, j, x + w, j);
            }
        }
        else {
            BufferedImage img = new BufferedImage(2, 256, BufferedImage.TYPE_INT_ARGB);
            int[] pix = new int[512];
            for (int i = 0; i < 256; i++) {
                int k = pix.length - 2 - 2 * i;
                pix[k] = pix[k + 1] = colorMapLookup[i];
            }
            img.setRGB(0, 0, 2, 256, pix, 0, 2);
            gr.drawImage(img, x, y, w, l, null);
            drawVerticalLegendTicks(gr, mapParams, params,
                                    discreteData, range, low, up, x, y, l, w);
        }
    }

    private static void drawHorizontalLegendLabels(Graphics2D gr, Range range,
                                                   DecimalFormat intf, FontMetrics fm,
                                                   float low, float up, int x, int y, int l)
    {
        for (float t = range.getLow(); t <= up; t += range.getStep()) {
            String label = intf.format(t);
            gr.drawString(label, x + (int) (l * (t - low) / (up - low)) - fm.stringWidth(label) / 3, y);
        }
    }

    private static void drawVerticalLegendLabels(Graphics2D gr, Range range,
                                                 DecimalFormat intf, FontMetrics fm,
                                                 float low, float up, int x, int y, int l)
    {
        for (float t = range.getLow(); t <= up; t += range.getStep())
            gr.drawString(intf.format(t), x, y + l - (int) (l * (t - low) / (up - low)));
    }

    private static float[] remapThresholds(float[] thr, double min, double max, double phMin, double phMax)
    {
        float[]remapped = new float[thr.length];
        double d = (phMax - phMin) / (max - min);
        for (int i = 0; i < remapped.length; i++)
            remapped[i] = (float)(d * (thr[i] - min) + phMin);
        return remapped;
    }

    public static final void draw(Graphics2D gr, DataMappingParams mapParams, LegendParams params,
                                  float[] thrTable, String thrComponent,
                                  int windowWidth, int windowHeight)
    {
        int fontSize = (params.getFontSize() * windowHeight) / 1000;
        int titleFontSize = (int) (1.25 * fontSize);
        Font font = new Font("Dialog", 0, fontSize);
        Font titleFont = new Font("Dialog", 0, titleFontSize);
        if (!((ColormapLegendParams)params).isEnabled())
            return;
        DataArraySchema daSchema = ((ColormapLegendParams)params).getColormap().getDataComponentSchema();

        boolean discreteData = thrTable != null && thrComponent != null && !thrComponent.isEmpty() &&
                               thrComponent.equals(((ColormapLegendParams)params).getColormap().getComponentRange().getComponentName());

        String title = ((ColormapLegendParams)params).getName();
        String unit = ((ColormapLegendParams)params).getUnit();
        if (unit == null || unit.isEmpty() || unit.equalsIgnoreCase("SI") || unit.equalsIgnoreCase("1"))
            title = ((ColormapLegendParams)params).getName();
        else
            title = ((ColormapLegendParams)params).getName() + " (" + ((ColormapLegendParams)params).getUnit() + ")";
        ComponentColorMap colormap = ((ColormapLegendParams)params).getColormap();

        if (colormap == null || params.getPosition() == NONE)
            return;
        float clow = colormap.getComponentRange().getPhysicalLow();
        float cup  = colormap.getComponentRange().getPhysicalUp();
        float low;
        float up;
        float[] remappedThr = new float[0];
        if (!discreteData) {
            low = clow;
            up = cup;
        } else {
            low = clow;
            up = cup;
            remappedThr = remapThresholds(thrTable,
                                          daSchema.getPreferredMinValue(),     daSchema.getPreferredMaxValue(),
                                          daSchema.getPreferredPhysMinValue(), daSchema.getPreferredPhysMaxValue());
            for (int i = 0; i < thrTable.length; i++) {
                if (up < remappedThr[i])
                    up = remappedThr[i];
                if (low > remappedThr[i])
                    low = remappedThr[i];
            }
        }
        if (low == up || clow == cup)
            return;
        int l = 100, w = 100;
        int x = 100, y = 100;
        switch (params.getPosition()) {
        case SOUTH:
            x = (int) (windowWidth * params.getX());
            l = (int) (windowWidth * params.getL());
            y = (int) (windowHeight - windowHeight * params.getY());
            w = (int) (windowHeight * params.getW());
            break;
        case NORTH:
            x = (int) (windowWidth * params.getX());
            l = (int) (windowWidth * params.getL());
            y = (int) (windowHeight * params.getY());
            w = (int) (windowHeight * params.getW());
            break;
        case WEST:
            x = (int) (windowWidth * params.getY());
            w = (int) (windowWidth * params.getW());
            y = (int) (windowHeight * params.getX());
            l = (int) (windowHeight * params.getL());
            break;
        case EAST:
            x = (int) (windowWidth - windowWidth * params.getY());
            w = (int) (windowWidth * params.getW());
            y = (int) (windowHeight * params.getX());
            l = (int) (windowHeight * params.getL());
            break;
        }
        Range range = new Range((int) (l / (float) params.getFontSize() / 3), low, up);
        int k = (int) (-log10(range.getStep())) + 1;

        FontMetrics fm = gr.getFontMetrics(font);
        String fString = "####";
        if (k > 0) {
            fString = fString += ".";
            for (int i = 0; i < k; i++)
                fString = fString += "#";
        }

        if (params.getPosition() == NORTH || params.getPosition() == SOUTH)
            range = new Range(low, up, (int) (40 * l / (float) fm.stringWidth(fString)));

        DecimalFormat intf = new DecimalFormat(fString);
        gr.setColor(params.getColor());
        gr.setFont(font);
        if (fm == null)
            return;

        // title
        fm = gr.getFontMetrics(titleFont);
        int xOff = 0, yOff = 0;
        switch (params.getPosition()) {
        case SOUTH:
            drawHorizontalLegendRectangle(gr, mapParams, params,
                                          discreteData, thrTable,
                                          range, low, up, clow, cup,
                                          x, y - w, l, w);
            if (discreteData) {
                 drawHorizontalLegendTicks(gr, params, discreteData,
                                           range, low, up, x, y - w, l, 4);
                 gr.drawLine(x, y - w, x + l, y - w);
                 yOff = 5;
            }
            drawHorizontalLegendLabels(gr, range, intf, fm,
                                       low, up, x, y - yOff - w - 3, l);
            gr.setFont(titleFont);
            gr.drawString(title, x + l + (int) (.6 * fm.stringWidth(fString)), y - w / 2);
            break;
        case NORTH:
            drawHorizontalLegendRectangle(gr, mapParams, params,
                                          discreteData, thrTable,
                                          range, low, up, clow, cup,
                                          x, y, l, w);
            if (discreteData) {
                 drawHorizontalLegendTicks(gr, params, discreteData,
                                           range, low, up, x, y + w, l, 4);
                 gr.drawLine(x, y + w, x + l, y + w);
                 yOff = 5;
            }
            drawHorizontalLegendLabels(gr, range, intf, fm,
                                       low, up, x, y + w + yOff + fontSize + 3, l);
            gr.setFont(titleFont);
            gr.drawString(title, x + l + (int) (.6 * fm.stringWidth(fString)), y + w / 2);
            break;
        case WEST:
            drawVerticalLegendRectangle(gr, mapParams, params,
                                        discreteData, remappedThr,
                                        range, low, up, clow, cup, x, y, l, w);
            if (discreteData) {
                 drawVerticalLegendTicks(gr, mapParams, params,
                                         discreteData,
                                         range, low, up, x + w, y, l, 4);
                 gr.drawLine(x + w, y, x + w, y + l);
                 xOff = 5;
            }
            drawVerticalLegendLabels(gr, range, intf, fm, low, up,
                                     x + w + xOff + 3, (int) (windowHeight * params.getX()), l);
            gr.setFont(titleFont);
            gr.drawString(title, x, y - (int)(1.05 * titleFontSize));
            break;
        case EAST:
            int maxLabelWidth = 0;
            for (float t = range.getLow(); t <= up; t += range.getStep()) {
                String s = (intf.format(t));
                if (fm.stringWidth(s) > maxLabelWidth)
                    maxLabelWidth = fm.stringWidth(s);
            }
            drawVerticalLegendRectangle(gr, mapParams, params,
                                        discreteData, remappedThr,
                                        range, low, up, clow, cup, x - w, y, l, w);
            if (discreteData) {
                 drawVerticalLegendTicks(gr, mapParams, params,
                                         discreteData,
                                         range, low, up, x - w, y, l, 4);
                 gr.drawLine(x - w, y, x - w, y + l);
                 xOff = 5;
            }
            drawVerticalLegendLabels(gr, range, intf, fm, low, up,
                                     x - w - xOff - 3 - maxLabelWidth, y, l);
            gr.setFont(titleFont);
            gr.drawString(title, x - fm.stringWidth(title), y - (int)(1.05 * titleFontSize));
            break;
        }
    }
}


