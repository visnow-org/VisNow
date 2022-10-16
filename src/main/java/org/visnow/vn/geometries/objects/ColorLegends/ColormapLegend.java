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
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.parameters.ColormapLegendParameters;
import org.visnow.vn.geometries.parameters.ColormapLegendParameters.Position;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.lib.utils.Range;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.parameters.ComponentColorMap;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class ColormapLegend extends Geometry2D
{
    protected float low = 0;
    protected float up = 1;
    protected float clow = 0;
    protected float cup = 1;
    protected ComponentColorMap colormap;
    protected ColormapLegendParameters params;
    protected Graphics2D gr;
    protected DecimalFormat intf;
    protected Range range;
    protected Font font;
    protected Font titleFont;
    protected int windowHeight;
    protected int windowWidth;
    protected String position;
    /**
     * An array of explicitly set values for range values (used in custom
     * isolines values and isosurface values). If thrTable is not null and
     * coloring component is equal to the thrComponent, legend is displayed
     * as series of short lines corresponding to selected threshold.
     * Otherwise, a colored rectangle is displayed
     */
    protected float[] thrTable;
    protected String thrComponent = "";
    protected boolean discreteData = false;
    protected FontMetrics fm;
    private String   title;
    private int[]    catCodes;
    private String[] catNames;
    private Color[]  catColors;
    private int nCats = 1;    

    public ColormapLegend()
    {
        super();
        name = "legend";
    }

    public ColormapLegend(ColormapLegendParameters params)
    {
        super();
        name = "legend";
        this.params = params;
    }

    public void setParams(ColormapLegendParameters params)
    {
        this.params = params;
    }

    public void setThrTable(float[] thrTable, String thrComponent)
    {
        this.thrTable = thrTable;
        this.thrComponent = thrComponent;
    }

    protected void drawHorizontalLegendTicks(int x, int y, int l, int w)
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

    protected void drawHorizontalLegendRectangle(int x, int y, int l, int w)
    {
        int[] colorMapLookup;
        if (params != null && params.getColorMapLookup() != null)
            colorMapLookup = params.getColorMapLookup();
        else
            colorMapLookup = colormap.getRGBColorTable();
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
            drawHorizontalLegendTicks(x, y, l, w);
        }
    }

    protected void drawVerticalLegendTicks(int x, int y, int l, int w)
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

    protected void drawVerticalLegendRectangle(int x, int y, int l, int w)
    {
        int[] colorMapLookup;
        if (params != null && params.getColorMapLookup() != null)
            colorMapLookup = params.getColorMapLookup();
        else
            colorMapLookup = colormap.getRGBColorTable();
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
            drawVerticalLegendTicks(x, y, l, w);
        }
    }

    protected void drawHorizontalLegendLabels(int x, int y, int l)
    {
        for (float t = range.getLow(); t <= up; t += range.getStep()) {
            String label = intf.format(t);
            gr.drawString(label, x + (int) (l * (t - low) / (up - low)) - fm.stringWidth(label) / 3, y);
        }
    }

    protected void drawVerticalLegendLabels(int x, int y, int l)
    {
        for (float t = range.getLow(); t <= up; t += range.getStep())
            gr.drawString(intf.format(t), x, y + l - (int) (l * (t - low) / (up - low)));
    }

    @Override
    public void draw2D(J3DGraphics2D g, LocalToWindow ltw, int windowWidth, int windowHeight)
    {
        if (!params.isEnabled())
            return;
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;      
        
        if (params.getColormap().getDataComponentSchema().isCategoryArraySchema()) {
            setData(params.getColormap().getDataComponentSchema().getItems(), params.getColormap().getDataComponentSchema().getName());
            drawCategoryLegend(g, windowWidth, windowHeight);
            return;
        }

        discreteData = thrTable != null && thrComponent != null && !thrComponent.isEmpty() &&
                       thrComponent.equals(params.getColormap().getComponentRange().getComponentName());
        int l = 100, w = 20;
        int x = 10, y = 20;
        int fontSize, titleFontSize;

        String title = params.getName();
        String unit = params.getUnit();
        if (unit != null && !unit.isEmpty() && !unit.equalsIgnoreCase("SI") && !unit.equalsIgnoreCase("1"))
            title += " (" + params.getUnit() + ")";
        colormap = params.getColormap();

        gr = (Graphics2D) g;
        if (colormap == null || params.getPosition() == Position.NONE)
            return;
        clow = colormap.getComponentRange().getPhysicalLow();
        cup  = colormap.getComponentRange().getPhysicalUp();
        if (!discreteData) {
            low = clow;
            up = cup;
        } else {
            low = clow;
            up = cup;
            for (int i = 0; i < thrTable.length; i++) {
                if (up < thrTable[i])
                    up = thrTable[i];
                if (low > thrTable[i])
                    low = thrTable[i];
            }
        }
        if (low == up || clow == cup)
            return;
        switch (params.getPosition()) {
        case SOUTH:
            position = "SOUTH";
            x = (int) (windowWidth * params.getX());
            l = (int) (windowWidth * params.getL());
            y = (int) (windowHeight - windowHeight * params.getY());
            w = (int) (windowHeight * params.getW());
            break;
        case NORTH:
            position = "NORTH";
            x = (int) (windowWidth * params.getX());
            l = (int) (windowWidth * params.getL());
            y = (int) (windowHeight * params.getY());
            w = (int) (windowHeight * params.getW());
            break;
        case WEST:
            position = "WEST";
            x = (int) (windowWidth * params.getY());
            w = (int) (windowWidth * params.getW());
            y = (int) (windowHeight * params.getX());
            l = (int) (windowHeight * params.getL());
            break;
        case EAST:
            position = "EAST";
            x = (int) (windowWidth - windowWidth * params.getY());
            w = (int) (windowWidth * params.getW());
            y = (int) (windowHeight * params.getX());
            l = (int) (windowHeight * params.getL());
            break;
        }
        fontSize = (params.getFontSize() * windowHeight) / 1000;
        titleFontSize = (int) (1.25 * fontSize);
        font = new java.awt.Font("Dialog", Font.PLAIN, fontSize);
        fm = gr.getFontMetrics(font);
        titleFont = new java.awt.Font("Dialog", Font.PLAIN, titleFontSize);

        range = new Range((int)(2 + 10 * params.getL()), low, up);
        String fString = "####";
        int k = (int) (-log10(range.getStep())) + 1;
        if (k > 0) {
            fString = fString += ".";
            for (int i = 0; i < k; i++)
                fString = fString += "#";
        }
        if (params.getPosition() == Position.NORTH || params.getPosition() == Position.SOUTH) 
            range = new Range(low, up, (int) (30 * l / (float) fm.stringWidth(fString)));

        intf = new DecimalFormat(fString);
        gr.setColor(params.getColor());
        gr.setFont(font);
        if (fm == null)
            return;

        // title
        fm = gr.getFontMetrics(titleFont);
        int xOff = 0, yOff = 0;
        switch (params.getPosition()) {
        case SOUTH:
            drawHorizontalLegendRectangle(x, y - w, l, w);
            if (discreteData) {
                 drawHorizontalLegendTicks(x, y - w, l, 4);
                 gr.drawLine(x, y - w, x + l, y - w);
                 yOff = 5;
            }
            drawHorizontalLegendLabels(x, y - yOff - w - 3, l);
            gr.setFont(titleFont);
            gr.drawString(title, x + l + (int) (.6 * fm.stringWidth(fString)), y - w / 2);
            break;
        case NORTH:
            drawHorizontalLegendRectangle(x, y, l, w);
            if (discreteData) {
                 drawHorizontalLegendTicks(x, y + w, l, 4);
                 gr.drawLine(x, y + w, x + l, y + w);
                 yOff = 5;
            }
            drawHorizontalLegendLabels(x, y + w + yOff + fontSize + 3, l);
            gr.setFont(titleFont);
            gr.drawString(title, x + l + (int) (.6 * fm.stringWidth(fString)), y + w / 2);
            break;
        case WEST:
            drawVerticalLegendRectangle(x, y, l, w);
            if (discreteData) {
                 drawVerticalLegendTicks(x + w, y, l, 4);
                 gr.drawLine(x + w, y, x + w, y + l);
                 xOff = 5;
            }
            drawVerticalLegendLabels(x + w + xOff + 3, (int) (windowHeight * params.getX()), l);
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
            drawVerticalLegendRectangle(x - w, y, l, w);
            if (discreteData) {
                 drawVerticalLegendTicks(x - w, y, l, 4);
                 gr.drawLine(x - w, y, x - w, y + l);
                 xOff = 5;
            }
            drawVerticalLegendLabels(x - w - xOff - 3 - maxLabelWidth, y, l);
            gr.setFont(titleFont);
            gr.drawString(title, x - fm.stringWidth(title), y - (int)(1.05 * titleFontSize));
            break;
        }
    }

    public ComponentColorMap getColormap()
    {
        return colormap;
    }

    public void setColormap(ComponentColorMap colormap)
    {
        this.colormap = colormap;
    }

    public ColormapLegendParameters getParams()
    {
        return params;
    }
    
    
    public void setData(CategoryDescription[] descriptions, String title)
    {
        if (descriptions == null) {
            nCats = 0;
            catCodes = null;
            catNames = null;
            catColors = null;
            title = "";
        }
        else {
            nCats = descriptions.length;
            catCodes  = new int[nCats];
            catNames  = new String[nCats];
            catColors = new Color[nCats];
            for (int i = 0; i < descriptions.length; i++) {
                catCodes[i]  = descriptions[i].value;
                catNames[i]  = descriptions[i].name;
                catColors[i] = descriptions[i].color;
            }
            this.title     = title;
        }
    }

    public void drawCategoryLegend(Graphics2D gr, int windowWidth, int windowHeight)
    {
        if (nCats == 0 || params.getPosition() == Position.NORTH || params.getPosition() == Position.SOUTH)
            return;
        int x = params.getPosition() == Position.WEST ?
                (int) (windowWidth * params.getY()) :
                (int) (windowWidth - windowWidth * params.getY());
        int w = (int) (windowWidth *  params.getW());
        int y = (int) (windowHeight * params.getX());
        int l = (int) (windowHeight * params.getL());

        int n = catCodes.length;
        int fontSize = 6 + l / (3 * n);
        int titleFontSize = (int) (1.25 * fontSize);
        font = new java.awt.Font("Dialog", 0, fontSize);
        titleFont = new java.awt.Font("Dialog", 0, titleFontSize);
        fm = gr.getFontMetrics(font);
        int maxLabelLength = 0;
        for (String catName : catNames)
            if (fm.stringWidth(catName) > maxLabelLength)
                maxLabelLength = fm.stringWidth(catName);
        gr.setColor(params.getColor());
        gr.setFont(titleFont);
        gr.drawString(title, x, y - (int)(1.05 * titleFontSize));
        gr.setFont(font);
        float u = (float)l / catCodes.length;
        int xOff = params.getPosition() == Position.WEST ?
                   x + w + 5 :
                   x - maxLabelLength - 5;
        for (int i = 0; i < n; i++) {
            int low = y + l - (int)((i + 1) * u);
            gr.setColor(catColors[i]);
            gr.fillRect(x, low, w, (int)(u - 3));
            gr.setColor(params.getColor());
            gr.drawString(catNames[i], xOff, low + (int)u - 5);
        }
    }

}


