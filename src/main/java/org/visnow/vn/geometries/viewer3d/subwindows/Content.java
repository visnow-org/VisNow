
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
import java.awt.geom.NoninvertibleTransformException;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public abstract class Content
{

    public enum StringPosition {AT, OVER, LEFT, UNDER, RIGHT};
    
    protected final Params params;
    
    protected final boolean transformable;
    private Transforms transform = Transforms.ROT_0;
    
    private float aspect = -1;
    private float scale = 1;
    protected int width;
    protected int height;
    
    protected CanvasSubWindow window = null;
    
    protected AffineTransform currentTransform;
    protected AffineTransform currentInverseTransform;

    public Content(Params windowParams, boolean transformable, Transforms transform)
    {
        this.params =  windowParams;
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
        width =  window.areaDims[0];
        height = window.areaDims[1];
        window.setChangeListener(evt -> {
            width =  window.areaDims[0];
            height = window.areaDims[1];
            updateDims();
        });
        updateDims();
    }
    
    public void updateAffineTransforms(AffineTransform tr)
    {
        currentTransform = tr;
        try {
            currentInverseTransform = currentTransform.createInverse();
        } catch (NoninvertibleTransformException e) {
        }
    }
    
    public void updateAffineTransforms(float scale, int w, int h)
    {
        currentTransform = transform.getTransform(scale, w, h);
        try {
            currentInverseTransform = currentTransform.createInverse();
        } catch (NoninvertibleTransformException e) {
        }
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
            double size = (width + height) / (1 + aspect);
            if (transform.reverse) {
                width  = (int)size;
                height = (int)(aspect * size);
            } else {
                width =  (int)(aspect * size);
                height = (int)size;
            }
        }
        updateAffineTransforms(scale, width, height);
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
        updateAffineTransforms(scale, width, height);
    }

    public float getScale()
    {
        return scale;
    }

    public void setScale(float scale)
    {
        this.scale = scale;
        updateAffineTransforms(scale, width, height);
    }

    public AffineTransform getCurrentTransform()
    {
        return currentTransform;
    }

    public AffineTransform getCurrentInverseTransform()
    {
        return currentInverseTransform;
    }


    public float getAspect()
    {
        return aspect;
    }

    public void setAspect(float aspect)
    {
        this.aspect = aspect;
        updateDims();
    }

    public void setWidth(int width)
    {
        this.width = width;
        updateDims();
    }

    public void setHeight(int height)
    {
        this.height = height;
        updateDims();
    }
    
    public void updateWH()
    {
        width = window.areaDims[0];
        height = window.areaDims[1];
        updateDims();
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
     * called when mouse rests over subwindow content area - usually a tooltip displaying some numerical values
     * @param gr      graphic context
     * @param width   subwindow width
     * @param height  subwindow height
     * @param ix      x position in the subwindow content areawindow
     * @param iy      y position in the subwindow content areawindow
     */
    abstract public void drawPopUp(J3DGraphics2D gr, int width, int height, int ix, int iy);
    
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
        return true;
    }
    
    /**
     * checks if popup (tooltip) should be displayed (by default, checks if resting mouse coords are withi the window)
     * @param ix x coordinate of the mouse resting position
     * @param iy
     * @return true when some action is performed/required, false otherwise
     */
    protected boolean resting(int ix, int iy)
    {
        return false;
    }
}
