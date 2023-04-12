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

package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.Color;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.lib.utils.Range;

/**
 *
 * @author know
 */
public class CurrentGraphParams
{
    int windowWidth, windowHeight;
    
    float relativeFontHeight = .01f; int fontHeight = 10; int textLineHeight;
    
    float relativeGraphWidth = .1f;  int graphWidth;
    float relativeGraphHeight= .05f; int graphHeight;
    
                                     int textHeight;
    int leftMargin, rightMargin;
    int topMargin, bottomMargin;
                                     int areaWidth;
                                     int areaHeight;  
                                     
    float relativeXOffset = .02f;    int xOffset;
    float relativeYOffset = .02f;    int yOffset;
    
    float relativeXPosition = .5f;   int xPosition;
    float relativeYPosition = .5f;   int yPosition;
    
    int topBdry, bottomBdry, leftBdry, rightBdry;
    float graphHMin, graphHMax, dh;
    Range hLegendRange;
    String hFormat; 
    
    int nStaticVars;
    
    Color autoFgrColor =  Color.LIGHT_GRAY;
    Color fgrColor =      autoFgrColor;
    boolean autoColor =   true;
    
    float bgrTrans =      .5f;
    Color windowBgr =     Color.BLACK;
    Color userBgr =       Color.BLACK;
    Boolean autoBgrColor= true;
    
    boolean fillArea=     true;
    boolean drawFrame =   false;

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
        this.windowWidth =  windowWidth;
        this.windowHeight = windowHeight;
        
        fontHeight =     (int)Math.max(6, fontSize * windowHeight);
        graphWidth =     (int)Math.max(150, rWidth *  windowWidth);
        graphHeight =    (int)Math.max(100, rHeight * windowHeight);
        textHeight =     nStaticVars * (fontHeight + 3);
        topMargin =      fontHeight + 6;
        bottomMargin =   fontHeight + 6;
        hLegendRange =   new Range(graphWidth / (5 * fontHeight) , 
                                   hRange[0], hRange[1], false); 
        hFormat =        Range.formatString(hLegendRange.getLow(), hLegendRange.getUp(), 
                                            hLegendRange.getNsteps(), false);
        String s =       String.format(hFormat, hLegendRange.getUp());
        
        leftMargin =     gr.getFontMetrics().stringWidth(s) + 4;
        rightMargin =    fontHeight;
        areaWidth =      leftMargin + graphWidth + rightMargin;
        areaHeight =     topMargin + graphHeight + bottomMargin + textHeight;
        xOffset =        -leftMargin;
        yOffset =        -graphHeight - topMargin;
        topBdry =        graphHeight + topMargin + 5;
        bottomBdry =     windowHeight - bottomMargin - textHeight - 5;
        leftBdry =       leftMargin + 5;
        rightBdry =      windowWidth - graphWidth - rightMargin - 5;
        dh =             graphWidth / (graphHMax - graphHMin);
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
        updateParams(gr, hRange, windowWidth, windowHeight, 
                     rWidth, rHeight, nStaticVars, fontSize);
    }
    
    public void setWindowsDimensions(int w, int h)
    {
        windowWidth =    w;
        windowHeight =   h;
        fontHeight =     (int)Math.max(6, h * relativeFontHeight);
        textLineHeight = (int)(h * 1.2 * fontHeight);
        textHeight =     nStaticVars * textLineHeight;
        graphWidth =     (int)Math.max(150, relativeGraphWidth *  h);
        graphHeight =    (int)Math.max(100, relativeGraphWidth * windowHeight);
        
    }
}
    
    

