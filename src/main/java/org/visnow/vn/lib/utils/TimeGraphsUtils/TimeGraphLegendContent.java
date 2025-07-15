//<editor-fold defaultstate="collapsed" desc=" license ">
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
package org.visnow.vn.lib.utils.TimeGraphsUtils;

import org.visnow.vn.lib.utils.WindowedGraphsUtils.ComponentDisplayParams;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import org.jogamp.java3d.J3DGraphics2D;
import static org.visnow.vn.geometries.utils.ColorUtils.isDark;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import org.visnow.vn.geometries.viewer3d.subwindows.MultiWindows;
import org.visnow.vn.geometries.viewer3d.subwindows.Content;

/**
 *
 * @author know
 */
public class TimeGraphLegendContent extends Content
{

    private final ComponentDisplayParams[] dynamicModes;
    private final ComponentDisplayParams[] staticModes;
    private int   nDisplayedData = 0;

    public final float[] graphedValRange = {-1, 1};
    
    int fontHeight;


    public TimeGraphLegendContent(SubwindowsParams windowParams, 
            MultiWindows parent, FieldDisplayParams fieldParams)
    {
        super(windowParams, false, true);
        this.dynamicModes = fieldParams.dynamicParams;
        this.staticModes = fieldParams.staticParams;
    }

    @Override
    public void prepare(Graphics2D gr)
    {
        fontHeight = params.getFontHeight();
        gr.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontHeight));
        FontMetrics fm = gr.getFontMetrics();
        nDisplayedData = 0;
        int longestRow = 0;
        for (ComponentDisplayParams st : staticModes)
            if (st.isDisplayed()) {
                nDisplayedData += 1;
                String s = (st.unit.isEmpty() || st.unit.equals("1")) ?
                            "     " + st.name :
                            "     " + st.name + "[" + st.unit + "]  ";
                int rowLen = fm.stringWidth(s);
                if (longestRow < rowLen)
                    longestRow = rowLen;
            }
        for (ComponentDisplayParams dyn : dynamicModes)
            if (dyn.isDisplayed()) {
                nDisplayedData += 1;
                String s = (dyn.unit.isEmpty() || dyn.unit.equals("1")) ?
                            "     " + dyn.name :
                            "     " + dyn.name + "[" + dyn.unit + "]  ";
                int rowLen = fm.stringWidth(s);
                if (longestRow < rowLen)
                    longestRow = rowLen;
            }
        width = 55 + longestRow;
    }

    @Override
    public int getWidth()
    {
        return width;
    }

    @Override
    public int getHeight()
    {
        return (nDisplayedData + 1) * (fontHeight + 3) + 5;
    }

    
    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        draw2d(gr, ltw, width, height);
    }

    @Override
    public void drawPopUp(J3DGraphics2D gr)
    {
    }

    @Override
    public void draw2d(Graphics2D gr, LocalToWindow ltw, int width, int height)
    {
        boolean darkBgr = isDark(params.getBgrColor());
        FontMetrics fm = gr.getFontMetrics();
        int of = fm.stringWidth("#####");
        int w = 0;
        for (ComponentDisplayParams mode : dynamicModes)
            if (mode.isDisplayed()) {
                if (mode.unit.isEmpty() || mode.unit.equals("1"))
                    w = Math.max(w, fm.stringWidth("     " + mode.name));
                else
                    w = Math.max(w, fm.stringWidth("     " + mode.name + "[" + mode.unit + "]  "));
            }
        w += 50 - of;
        for (ComponentDisplayParams mode : staticModes)
            if (mode.isDisplayed()) {
                if (mode.unit.isEmpty() || mode.unit.equals("1"))
                    w = Math.max(w, fm.stringWidth("     " + mode.name));
                else
                    w = Math.max(w, fm.stringWidth("     " + mode.name + "[" + mode.unit + "]  "));
            }

        int currentY = fontHeight + 4;
        for (ComponentDisplayParams mode : dynamicModes)
            if (mode.isDisplayed()) {
                gr.setColor(mode.getColor(darkBgr));
                gr.setStroke(mode.getStroke());
                gr.drawLine(5, currentY + fontHeight / 2,
                           45, currentY + fontHeight / 2);
                if (mode.unit.isEmpty() || mode.unit.equals("1"))
                    gr.drawString(String.format("%4s %s", mode.getAlias(), mode.name), 
                                  50, currentY + fontHeight);
                else
                    gr.drawString(String.format("%4s %s[%s]", mode.getAlias(), mode.name, mode.unit), 
                                  50, currentY + fontHeight);
                currentY += fontHeight + 3;
            }
        for (ComponentDisplayParams mode : staticModes)
            if (mode.isDisplayed()) {
                currentY += 2;
                gr.setColor(mode.getColor(darkBgr));
                if (mode.unit == null || mode.unit.isEmpty() || mode.unit.equals("1"))
                    gr.drawString(String.format("%4s %s", mode.getAlias(), mode.name),
                                  50, currentY + fontHeight);
                else
                    gr.drawString(String.format("%4s %s [%s]", mode.getAlias(), mode.name, mode.unit),
                                  50, currentY + fontHeight);
                currentY += fontHeight + 3;
            }
    }
}
