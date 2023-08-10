
 /// <editor-fold defaultstate="collapsed" desc="License"> 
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

package org.visnow.vn.geometries.viewer3d.subwindows;

import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public abstract class SubWindowContent
{

    public enum StringPosition {AT, OVER, LEFT, UNDER, RIGHT};
    
    protected final CanvasSubWindowParams windowParams;
    
    protected CanvasSubWindow window = null;
            
    public SubWindowContent(CanvasSubWindowParams windowParams)
    {
        this.windowParams = windowParams;
    }

    public CanvasSubWindow getWindow()
    {
        return window;
    }

    public void setWindow(CanvasSubWindow window)
    {
        this.window = window;
    }

    public void prepare(J3DGraphics2D gr)
    {
    }
    
    public int getWidth()
    {
        return windowParams.areaWidth;
    }
    
    public int getHeight()
    {
        return windowParams.areaHeight;
    }
    
    /**
     * This method will be called by the CanvasSubwindow drawing
     * @param gr      graphic context
     * @param ltw     local to window coordinate transform
     * @param width   subwindow width
     * @param height  subwindow height
     */
    abstract public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height);
    
    /**
     * checks if popup (tooltip) should be displayed (by default, checks if resting mouse coords are withi the window)
     * @param ix x coordinate of the mouse resting position
     * @param iy
     * @return 
     */
    public boolean shouldDisplayTooltip(int ix, int iy)
    {
        int winX = window.orig[0] + window.drag[0];
        int winY = window.orig[1] + window.drag[1];
        return ix >= winX && ix < winX + window.effectiveWidth && ix >= winX && iy < winY + window.effectiveHeight;
    }
    
    /**
     * called when mouse rests over subwindow content area - usually a tooltip displaying some numerical values
     * @param gr      graphic context
     * @param orig
     * @param width   subwindow width
     * @param height  subwindow height
     * @param ix      x position in the subwindow content areawindow
     * @param iy      y position in the subwindow content areawindow
     */
    abstract public void drawPopUp(J3DGraphics2D gr, int[] orig, int width, int height, int ix, int iy);
    
    /**
     * creates affine matrix 
     * @param xLow low x coordinate of the user window
     * @param xUp  top x coordinate of the user window
     * @param yLow low y coordinate of the user window
     * @param yUp  top y coordinate of the user window
     * @param w    width  of the content window
     * @param h    height of the content window
     * @return     the matrix for the use in the drawUserPolyline
     */
    public float[][] createXYMatrix(float xLow, float xUp, float yLow, float yUp, int w, int h)
    {
        float sx =  w / (xUp - xLow);
        float sy = -h / (yUp - yLow);
        return new float[][]
        {
            { sx,  0, -xLow * sx},
            {  0, sy, -yLow * sy + h}
        };
    }
    
    /**
     * creates affine matrix 
     * @param xLow low x coordinate of the user window
     * @param xUp  top x coordinate of the user window
     * @param yLow low y coordinate of the user window
     * @param yUp  top y coordinate of the user window
     * @param w    width  of the content window
     * @param h    height of the content window
     * @return     the matrix for the use in the drawUserPolyline
     */
    public float[][] createYXMatrix(float xLow, float xUp, float yLow, float yUp, int w, int h)
    {
        float sx = -h / (xUp - xLow);
        float sy =  w / (yUp - yLow);
        return new float[][]
        {
            {  0, sy, -yLow * sy},
            {  sx, 0, -xLow * sx + h}
        };
    }
    
    /**
     * Draws a polyline with current color, stroke etc. with the point coordinates converted transparently from the user space
     * @param gr  Graphics2D got from the canvas
     * @param x   x coordinates of the polyline nodes
     * @param y   y coordinates of the polyline nodes
     * @param mat a matrix transforming user space coords to window content coords
     */
    public void drawUserPolyline(J3DGraphics2D gr, float[] x, float[] y, float[][] mat)
    {
        if (x == null || y == null || x.length != y.length)
            return;
        int n = x.length;
        int[] ix = new int[n];
        int[] iy = new int[n];
        for (int i = 0; i < n; i++) {
            ix[i] = (int)(mat[0][0] * x[i] + mat[0][1] * y[i] + mat[0][2]);
            iy[i] = (int)(mat[1][0] * x[i] + mat[1][1] * y[i] + mat[1][2]);
        }
        gr.drawPolyline(ix, iy, n);
    }
    
    public void drawUserString(J3DGraphics2D gr, String s, StringPosition pos, float x, float  y, float[][] mat)
    {
        int ix = (int)(mat[0][0] * x + mat[0][1] * y + mat[0][2]);
        int iy = (int)(mat[1][0] * x + mat[1][1] * y + mat[1][2]);
        int textHeight =  gr.getFont().getSize();
        int stringWidth = gr.getFontMetrics().stringWidth(s);
        switch (pos) {
        case AT:
            ix -= stringWidth / 2;
            iy -= textHeight / 2;
            break;
        case LEFT:
            ix -= stringWidth + textHeight / 3;
            iy += textHeight / 2;
            break;
        case OVER:
            ix -= stringWidth / 2;
            break;
        case RIGHT:
            ix += textHeight / 3;
            iy += textHeight / 2;
            break;
        case UNDER:
            ix -= stringWidth / 2;
            iy += (3 * textHeight) / 2;
            break;
        }
        gr.drawString(s, ix, iy);
    }
    
}
