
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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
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
    
    protected final SubwindowsParams params;
    protected Graphics2D gr = null;
    protected int   fontHeight = 12, leftMargin = 0;
    protected Color fgrColor = Color.LIGHT_GRAY;
    
    protected float subScale = 1;
    
    public final boolean transformable;
    public final boolean rigid;
    protected Transforms transform = Transforms.ROT_0;
    
    protected float aspect = -1;
    protected float scale = 1;
    protected int width = 100, height = 100;
    
    protected CanvasSubWindow window = null;
    
    protected LocalToWindow ltw;
    protected AffineTransform currentTransform;
    protected AffineTransform currentInverseTransform;
    
    protected Popup popup = new Popup(false, 0, 0, "");

    public Content(SubwindowsParams windowParams, boolean transformable, Transforms transform, boolean rigid)
    {
        this.params =  windowParams;
        this.transformable = transformable;
        this.rigid = rigid;
        this.transform = transform;
    }   
    
    public Content(SubwindowsParams windowParams, boolean transformable, boolean rigid)
    {
        this(windowParams, transformable, Transforms.ROT_0, rigid);
    }

    public Content(SubwindowsParams windowParams)
    {
        this(windowParams, false, Transforms.ROT_0, false);
    }

    public SubwindowsParams getParams()
    {
        return params;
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
    
    public void updateAffineTransforms(float scale, int w, int h)
    {
        currentTransform = transform.getTransform(scale, w, h);
        try {
            currentInverseTransform = currentTransform.createInverse();
        } catch (NoninvertibleTransformException e) {
        }
    }
    
    public void xyAffineTransforms(float xLow, float xUp, float yLow, float yUp, int w, int h)
    {
        float sx =  w / (xUp - xLow);
        float sy = -h / (yUp - yLow);
        currentTransform = new AffineTransform(sx, 0, 0, sy, -xLow * sx, -yLow * sy + h);
        try {
            currentInverseTransform = currentTransform.createInverse();
        } catch (NoninvertibleTransformException e) {
        }
    }
    
    public void yxAffineTransforms(float xLow, float xUp, float yLow, float yUp, int w, int h)
    {
        float sx = -h / (xUp - xLow);
        float sy =  w / (yUp - yLow);
        currentTransform = new AffineTransform(0, sx, sy, 0, -yLow * sy, -xLow * sx + h);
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
    public void prepare(Graphics2D gr)
    {
        updateDims();
    }
    
    public void setWH(int effW, int effH)
    {
        width = effW;
        height = effH;
        updateAffineTransforms(scale, width, height);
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
    
    public int[] getDims()
    {
        return new int[] {width, height};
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

    public float getSubScale()
    {
        return subScale;
    }

    public void setSubScale(float subScale)
    {
        this.subScale = subScale;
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
    abstract public void draw2d(Graphics2D gr, LocalToWindow ltw, int width, int height);
    
    /**
     * called when mouse rests over subwindow content area - usually a tooltip displaying some numerical values
     * @param gr      graphic context
     */
    abstract public void drawPopUp(J3DGraphics2D gr);
    
    
    abstract public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height);
    
    /**
     * This method will be called by the CanvasSubwindow drawing
     * @param gr      graphic context
     * @param ltw     local to window coordinate transform
     * @param width   subwindow width
     * @param height  subwindow height
     */
//    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
//    (
//        draw2d (gr, ltw, width, height);
//        drawPopUp(gr);
//    )
      
    /**
     * Draws a polyline with current color, stroke etc. with the point coordinates converted transparently from the user space
     * 
     * introduced since ordinary java graphics2d transforms the pixels modifying line width and font rendering horribly
     * and using the shape machinery is rather cumbersome
     * @param gr  Graphics2D got from the canvas
     * @param x   x coordinates of the polyline nodes
     * @param y   y coordinates of the polyline nodes
     */
    public void drawUserPolyline(Graphics2D gr, float[] x, float[] y)
    {
        if (x == null || y == null || x.length != y.length)
            return;
        int n = x.length;
        float[] xy =  new float[2 * n];
        float[] ixy = new float[2 * n];
        for (int i = 0; i < n; i++) {
            xy[2 * i] =     x[i];
            xy[2 * i + 1] = y[i];
        }
        currentTransform.transform(xy, 0, ixy, 0, n);
        int[] ix = new int[n];
        int[] iy = new int[n];
        for (int i = 0; i < n; i++) {
            ix[i] = (int)ixy[2 * i];
            iy[i] = (int)ixy[2 * i + 1];
        }
        BasicStroke s = (BasicStroke)gr.getStroke();
        gr.setStroke(new BasicStroke(subScale * s.getLineWidth()));
        gr.drawPolyline(ix, iy, n);
        gr.setStroke(s);
    }
    
    /**
     * Draws a rectangle with current color, stroke etc.with the point coordinates converted transparently from the user space
     *
     * introduced since ordinary java graphics2d transforms the pixels modifying line width and font rendering horribly
     * and using the shape machinery is rather cumbersome
     * @param gr  Graphics2D got from the canvas
     * @param x   x coordinate of the lower left corner 
     * @param y   y coordinate of the lower left corner 
     * @param w   rectangle width
     * @param h   rectangle height
     * @param fillColor if not null, the rectangle will be filled with this color
     */
    public void drawUserRect(Graphics2D gr, float x,float y, float w, float h, Color fillColor)
    {
        float[] xy = new float[] {x, y, x + w, y + h};
        float[] ixy = new float[4];
        currentTransform.transform(xy, 0, ixy, 0, 2);
        int ix = (int)Math.min(ixy[0], ixy[2]);
        int iy = (int)Math.min(ixy[1], ixy[3]);
        int iw = (int)Math.abs(ixy[0] - ixy[2]);
        int ih = (int)Math.abs(ixy[1] - ixy[3]);
        if (fillColor != null) {
            Color c =gr.getColor();
            gr.setColor(fillColor);
            gr.fillRect(ix, iy, iw, ih);
            gr.setColor(c);
        }
        gr.setColor(fgrColor);
//        BasicStroke s = (BasicStroke)gr.getStroke();
//        gr.setStroke(new BasicStroke(subScale * s.getLineWidth()));
        gr.drawRect(ix, iy, iw, ih);
//        gr.setStroke(s);
    }
    
    /**
     * Draws a polyline with current color, stroke etc. with the point coordinates converted transparently from the user space
     * 
     * introduced since ordinary java graphics2d transforms the pixels modifying line width and font rendering horribly
     * and using the shape machinery is rather cumbersome
     * @param gr  Graphics2D got from the canvas
     * @param x   x coordinates of the polyline nodes
     * @param y   y coordinates of the polyline nodes
     */
    public void drawUserDotCloud(Graphics2D gr, float[] x, float[] y)
    {
        if (x == null || y == null || x.length != y.length)
            return;
        int n = x.length;
        float[] xy =  new float[2 * n];
        float[] ixy = new float[2 * n];
        for (int i = 0; i < n; i++) {
            xy[2 * i] =     x[i];
            xy[2 * i + 1] = y[i];
        }
        currentTransform.transform(xy, 0, ixy, 0, n);
        for (int i = 0; i < n; i++) {
            int ix = (int)ixy[2 * i];
            int iy = (int)ixy[2 * i + 1];
            gr.drawLine(ix, i-1, ix, iy);
        }
    }
    
  /**
     * Draws a string at a location defined in the content coordinate system 
     * 
     * introduced since ordinary java graphics2d transforms the pixels modifying line width and font rendering horribly
     * and using the shape machinery is rather cumbersome
     * @param gr  Graphics2D got from the canvas
     * @param s   the string to be displayed
     * @param pos StringPosition  with respect to the anchor point
     * AT -    string drawn with the lower left corner at the anchor point
     * OVER -  centered horizontally over the anchor point
     * RIGHT - centered vertically to the right of the anchor point
     * UNDER - centered horizontally under the anchor point
     * RIGHT - centered vertically to the lefty of the anchor point
     * @param x   x coordinate of the anchor point
     * @param y   y coordinate of the anchor point
     */
    public void drawUserString(Graphics2D gr, String s, StringPosition pos, float x, float  y)
    {
        Font f =gr.getFont();
//        gr.setFont(new Font(f.getFontName(), f.getStyle(), (int)(subScale * f.getSize())));
        float[] xy = new float[] {x, y};
        float[] ixy = new float[2];
        currentTransform.transform(xy, 0, ixy, 0, 1);
        int ix = (int)ixy[0];
        int iy = (int)ixy[1];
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
        gr.setFont(f);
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
