// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */
 // </editor-fold> 

package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.Font;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.lib.utils.Range;

/**
 *
 * @author know
 */
public class CurrentGraphParams
{
    J3DGraphics2D gr;
    
    float[] hRange;
    int windowWidth, windowHeight;
    float windowSize;
    
    float relativeFontHeight = .01f; int fontHeight = 10; int textLineHeight;
    
    float relativeGraphWidth = .1f;  int graphWidth;
    float relativeGraphHeight= .05f; int graphHeight;
    
                                     int textHeight;
    int leftMargin, rightMargin;
    int topMargin, bottomMargin;
                                     int areaWidth;
                                     int areaHeight;  
                                     
    float relativeOffset = .02f;
    int xOffset, yOffset;
    
    int topBdry, bottomBdry, leftBdry, rightBdry;
    float graphHMin, graphHMax, dh;
    Range hLegendRange;
    String hFormat; 
    
    int nStaticVars;
    
    public CurrentGraphParams()
    {
    }
    
    /**
     * 
     * @param hRange        {minArg, maxArg} range of graph arguments
     * @param gr            J3DGraphics2D from 3D display
     * @param windowWidth   3D display width (in pixels)
     * @param windowHeight  3D display height (in pixels)
     * @param rWidth        graph array width relative to window width
     * @param rHeight       graph array  height relative to window height
     * @param nStaticVars   number of displayed time independent variables
     * @param fontSize      font size relative to window height
     */
    public final void updateParams(J3DGraphics2D gr, float[] hRange, 
                                   int windowWidth, int windowHeight, 
                                   float rWidth, float rHeight,
                                   int nStaticVars, float fontSize)
    {
        this.gr = gr;
        this.hRange =         hRange;
        relativeGraphWidth =  rWidth;
        relativeGraphHeight = rHeight;
        relativeFontHeight =  fontSize;
        setWindowDimensions(windowWidth, windowHeight);
        topMargin =      fontHeight + 6;
        bottomMargin =   fontHeight + 6;
        textHeight =     nStaticVars * textLineHeight;
        xOffset =        2 * leftMargin;
        yOffset =        -graphHeight - topMargin;
        topBdry =        graphHeight + topMargin + 5;
        bottomBdry =     windowHeight - bottomMargin - textHeight - 5;
        leftBdry =       leftMargin + 5;
        rightBdry =      windowWidth - graphWidth - rightMargin - 5;
        dh =             graphWidth / (graphHMax - graphHMin);
        
        relativeOffset = xOffset / windowSize;
    }

    /**
     * 
     * @param hRange        {minArg, maxArg} range of graph arguments
     * @param gr            J3DGraphics2D from 3D display
     * @param windowWidth   3D display width (in pixels)
     * @param windowHeight  3D display height (in pixels)
     * @param rWidth        graph array width relative to window width
     * @param rHeight       graph array  height relative to window height
     * @param nStaticVars   number of displayed time independent variables
     * @param fontSize      font size relative to window height
     */
    public CurrentGraphParams(J3DGraphics2D gr, float[] hRange, 
                              int windowWidth, int windowHeight, 
                              float rWidth, float rHeight,
                              int nStaticVars, float fontSize)
    {
        this();
        updateParams(gr, hRange, windowWidth, windowHeight, 
                     rWidth, rHeight, nStaticVars, fontSize);
    }
    
    private void updateMargins()
    {
        textHeight =     nStaticVars * textLineHeight;
        topMargin =      fontHeight + 6;
        bottomMargin =   fontHeight + 6;
        String s =       String.format(hFormat, hLegendRange.getUp());
        leftMargin =     gr.getFontMetrics().stringWidth(s) + 4;
        rightMargin =    fontHeight;
        areaWidth =      leftMargin + graphWidth + rightMargin;
        areaHeight =     topMargin + graphHeight + bottomMargin + textHeight;
        topBdry =        graphHeight + topMargin + 5;
        bottomBdry =     windowHeight - bottomMargin - textHeight - 5;
    }
    
    private void updateFontRelatedParams()
    {
        fontHeight =     (int)Math.max(6, windowHeight * relativeFontHeight);
        textLineHeight = (int)(1.2 * fontHeight);
        gr.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontHeight));
        hLegendRange =   new Range(graphWidth / (5 * fontHeight) , 
                                   hRange[0], hRange[1], false); 
        hFormat =        Range.formatString(hLegendRange.getLow(), hLegendRange.getUp(), 
                                            hLegendRange.getNsteps(), false);
        updateMargins();
    }
    
    public final void setWindowDimensions(int w, int h)
    {
        windowWidth =    w;
        windowHeight =   h;
        windowSize =     (float)Math.sqrt(windowHeight * windowWidth);
        graphWidth =     (int)Math.max(150, relativeGraphWidth *  windowSize);
        graphHeight =    (int)Math.max(100, relativeGraphHeight * windowSize);
        dh =             graphWidth / (graphHMax - graphHMin);
        updateFontRelatedParams();
    }
    
    public final void setRelativeFontHeight(float relativeFontHeight)
    {
        this.relativeFontHeight = relativeFontHeight;
        updateMargins();  
    }
    
    public final void setRelativeGraphWidth(float relativeGraphWidth)
    {
        this.relativeGraphWidth = relativeGraphWidth;
        areaWidth =      leftMargin + graphWidth + rightMargin;
        updateMargins();
    }
    
    public final void setRelativeGraphHeight(float relativeGraphHeight)
    {
        this.relativeGraphHeight = relativeGraphHeight;
        areaHeight = topMargin + graphHeight + bottomMargin + textHeight;
        updateMargins();
    }
}
    
    

