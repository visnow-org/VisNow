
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

import java.awt.Color;
import java.awt.Font;
import java.awt.geom.AffineTransform;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public abstract class Content
{

    public enum StringPosition {AT, OVER, LEFT, UNDER, RIGHT};
    
    /**
     * some types of the content (mainly images) could be displayed rotated and/or mirrored
     * 
     */
    public enum Transforms 
    {
        ROT_0(       "↑", new int[] { 1,  0,  0,  1, 0, 0}, false, true),  // unrotated
        ROT_1(       "←", new int[] { 0, -1,  1,  0, 0, 3}, true,  true),  // rotated 90 deg anticlockwise
        ROT_2(       "↓", new int[] {-1,  0,  0, -1, 2, 3}, false, true),  // rotated 180 deg 
        ROT_3(       "→", new int[] { 0,  1, -1,  0, 2, 0}, true,  true),  // rotated 90 deg clockwise
        ROT_0_SWITCH("⤡", new int[] { 0, -1, -1,  0, 2, 3}, true,  false), // switched x and y axes 
        ROT_1_SWITCH("↔", new int[] {-1,  0,  0,  1, 2, 0}, false, false), // mirrored horizontally
        ROT_2_SWITCH("⤢", new int[] { 0,  1,  1,  0, 0, 0}, true,  false), // mirroted antidiagonally
        ROT_3_SWITCH("↕", new int[] { 1,  0,  0, -1, 0, 3}, false, false); // mirrored vertically
        
        public final String symbol;
        private final int[] mat;
        private final int[] invMat = new int[6];
        public final boolean reverse;
        public final boolean positive;

        private Transforms(String symbol, int[] mat, boolean reverse, boolean positive)
        {
            this.symbol = symbol;
            this.mat = mat;
            this.reverse = reverse;
            this.positive = positive;
            int det = mat[0] * mat[3] - mat[1] * mat[2];
            invMat[0] =  det * mat[4];
            invMat[3] =  det * mat[0];
            invMat[1] = -det * mat[1];
            invMat[2] = -det * mat[2];
            invMat[4] =  mat[4];
            invMat[5] =  mat[5];
            
        }


        public static final Transforms[] TRANSFORMS = {
            ROT_0,        ROT_1,        ROT_2,        ROT_3,
            ROT_0_SWITCH, ROT_1_SWITCH, ROT_2_SWITCH, ROT_3_SWITCH };
        
        public AffineTransform getTransform(float s, int w, int h)
        {
            float[] m = new float[6];
            for (int i = 0; i < m.length; i++) 
                switch (mat[i]) {
                case 1:
                    m[i] = s;
                    break;
                case -1:
                    m[i] = -s;
                    break;
                case 2:
                    m[i] = w;
                    break;
                case 3:
                    m[i] = h;
                    break;
                default:
                    m[i] = 0;
                }
            return new AffineTransform(m);
        }
    
        public float[] getInverse(float s, int w, int h)
        {
            float[] m = new float[6];
                for (int i = 0; i < m.length; i++) 
                    switch (invMat[i]) {
                    case 1:
                        m[i] = 1 / s;
                        break;
                    case -1:
                        m[i] = -1 / s;
                        break;
                    case 2:
                        m[i] = -w;
                        break;
                    case 3:
                        m[i] = -h;
                        break;
                    default:
                        m[i] = 0;
                    }
            return m;
        }
    }
    
    protected final Params params;
    
    protected final boolean transformable;
    protected Transforms transform = Transforms.ROT_0;
    
    protected float aspect = -1;
    protected int   width;
    protected int   height;
    
    protected CanvasSubWindow window = null;

    public Content(Params windowParams, boolean transformable, Transforms transform)
    {
        this.params =  windowParams;
        width =  windowParams.areaWidth;
        height = windowParams.areaHeight;
        windowParams.addChangeListener(evt -> {
            width =  windowParams.areaWidth;
            height = windowParams.areaHeight;
            updateDims();
        });
        this.transformable = transformable;
        this.transform = transform;
    }   
    
    
    public Content(Params windowParams, boolean transformable)
    {
        this(windowParams, transformable, Transforms.ROT_0);
    }

    public Content(Params windowParams)
    {
        this(windowParams, false, Transforms.ROT_0);
    }

    public CanvasSubWindow getWindow()
    {
        return window;
    }

    public void setWindow(CanvasSubWindow window)
    {
        this.window = window;
    }

    /**
     * preparation of some content elements (e.g. content dimensions) called before subwindow rendering
     * can be overwritten by user (see ImageContent implementation)
     * @param gr current drawable graphics
     */
    public void prepare(J3DGraphics2D gr)
    {
        updateDims();
    }

    protected void updateDims()
    {
        if (aspect > 0) {
            double size = Math.sqrt((params.areaWidth  * params.areaWidth +
                                     params.areaHeight * params.areaHeight) /
                                    (1 + aspect * aspect));
            if (transform.reverse) {
                width  = (int)size;
                height = (int)(aspect * size);
            } else {
                width =  (int)(aspect * size);
                height = (int)size;
            }
            
        }
    }
    
    public int getWidth()
    {
        return width;
    }
    
    public int getHeight()
    {
        return height;
    }

    public boolean isTransformable()
    {
        return transformable;
    }

    public Transforms getTransform()
    {
        return transform;
    }

    public void setTransform(Transforms transform)
    {
        this.transform = transform;
    }

    public void setTransformType(Transforms transform)
    {
        this.transform = transform;
    }

    public float getAspect()
    {
        return aspect;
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
    
    /**
     * Draws a string at a location defined in the content coordinate system 
     * @param gr  Graphics2D got from the canvas
     * @param s   the string to be displayed
     * @param pos StringPosition  with respect to the anchor point
     * AT -    string drawn with the lower left corner at the anchor point
     * OVER -  centered horizontally over the anchor point
     * RIGHT - centered vertically to the right of the anchor point
     * UNDER - centered horizontally under the anchor point
     * RIGHT - centered vertically to the lefty of the anchor point
     * @param x   x coordinate of the anchor point
     * @param y
     * @param mat 
     */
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
    
    protected static void drawOpSquare(J3DGraphics2D gr, String icon, int ix, int iy)
    {
        Color bck = gr.getColor();
        Font bckFont = gr.getFont();
        int fHt = (int)(1.3 * bckFont.getSize());
        int sqSize = (int)(1.2 * fHt);
        int hOff = (int)(.3 * fHt);
        gr.setColor(new Color(150, 150, 255));
        gr.drawRect(ix, iy, sqSize, sqSize);
        gr.setColor(new Color(200, 200, 255));
        gr.setFont(new Font(Font.DIALOG_INPUT, Font.BOLD, fHt));
        gr.drawString(icon, ix + hOff, iy + .9f * fHt);
        gr.setColor(bck);
        gr.setFont(bckFont);
    }
    
    protected void drawTransformWidgets(J3DGraphics2D gr)
    {
            //window transform buttons (↶ ↷ ↔ ↕)
        if (transformable) {
            int off = (int)(1.4 * params.fontHeight);
            drawOpSquare(gr, transform == Transforms.ROT_0 && transform.positive ?
                                          Transforms.ROT_0_SWITCH.symbol :
                                          Transforms.ROT_0.symbol, 
                             0,           height - off);
            drawOpSquare(gr, transform == Transforms.ROT_1 && transform.positive ?
                                          Transforms.ROT_1_SWITCH.symbol :
                                          Transforms.ROT_1.symbol, 
                             width - off, height - off);
            drawOpSquare(gr, transform == Transforms.ROT_2 && transform.positive ?
                                          Transforms.ROT_2_SWITCH.symbol :
                                          Transforms.ROT_2.symbol, 
                             width - off,            0);
            drawOpSquare(gr, transform == Transforms.ROT_3 && transform.positive ?
                                          Transforms.ROT_3_SWITCH.symbol :
                                          Transforms.ROT_3.symbol, 
                             0,           0);
        }
    }
    
    protected boolean clicked(int ix, int iy)
    {
        if (!transformable) 
            return false;
        int size = (int)(1.4 * params.fontHeight);
        if (ix >= 0 && ix <= size) {
            if (iy >= height - size && iy <= height) {
                if (transform == Transforms.ROT_0)
                    setTransform(Transforms.ROT_0_SWITCH);
                else
                    setTransform(Transforms.ROT_0);
            }
            if (iy >= 0 && iy <= size) {
                if (transform == Transforms.ROT_3)
                    setTransform(Transforms.ROT_3_SWITCH);
                else
                    setTransform(Transforms.ROT_3);
            }
        }
        else if (ix >= width - size && ix <= width) {
            if (iy >= height - size && iy <= height) {
                if (transform == Transforms.ROT_1)
                    setTransform(Transforms.ROT_1_SWITCH);
                else
                    setTransform(Transforms.ROT_1);
            }
            if (iy >= 0 && iy <= size) {
                if (transform == Transforms.ROT_2)
                    setTransform(Transforms.ROT_2_SWITCH);
                else
                    setTransform(Transforms.ROT_2);
            }
        }
        else if (ix >= 0 && ix <= width && iy >= 0 && iy <= height) {
            
        }
        return true;
    }
}
