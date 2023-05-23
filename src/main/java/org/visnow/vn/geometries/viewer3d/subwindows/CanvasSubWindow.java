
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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public class CanvasSubWindow  extends Geometry2D 
{

    
    public enum AreaPosition {ABSOLUTE, RELATIVE}
    public static final Color FRAME_COLOR = new Color(0, 60, 180);
    public static final int POINT = 3, WINDOW = 2, RESET = 1, DELETE = 0 ;
    
    public static final BufferedImage[] icons = {
        IconsContainer.getDelete(),
        IconsContainer.getReset(),
        IconsContainer.getWindow(),
        IconsContainer.getPoint(),
    };
    
    protected CanvasSubWindowParams params;
    protected SubWindowContent content;
    protected J3DGraphics2D gr;
    protected int[]   canvasDims       = {1000, 1000};
    protected float[] relativeAreaDims = {.2f, .15f};  
    protected int[]   areaDims         = {200, 150};
    protected float[] relativeOffset   = {.03f, .02f};
    protected int[]   offset =           {30, 20};
    protected float[] relativePosition = {.03f, .02f};
                        
    
    /**
     * orig[0] and orig[1] are window coordinates of the top left corner of the window
     * with the window top bar drawn _over_ the area
     */
    protected int[] orig =     {0, 0};
    protected int[] origDrag = {0, 0};
    
    protected String title = "title";
    
    protected boolean resizing = false;
    protected boolean dragging = false;
    protected boolean removing = false;
    /**
     * point3d contain 3d coordinates of the point that the window is connected to
     * if areaPosition is RELATIVE, the window will follow 3d position of this 
     * point as far as the canvas boundaries allow
     * otherwise, the window will be anchored at the orig[0], orig[1] 
     * window coordinates and will be connected to the current location of the point
     * with the anchoring line
     */
    protected float[] point3d = {0, 0, 0};
    protected int[]   point = {100, 100};
    
    protected AreaPosition areaPosition = AreaPosition.RELATIVE;
    
    protected int topBarHeight;

    

    public CanvasSubWindow(CanvasSubWindowParams params, SubWindowContent content, 
                           float[] relativeAreaDims, float[] relativeOffset, 
                           float[] point3d)
    {
        this.params = params;
        this.content = content;
        this.relativeAreaDims = relativeAreaDims;
        this.relativeOffset =   relativeOffset;
        this.point3d = point3d;
    }
    
    
    public CanvasSubWindow(CanvasSubWindowParams params, SubWindowContent content, 
                           float[] relativeAreaDims, int origX, int origY)
    {
        this.params = params;
        this.content = content;
        this.relativeAreaDims = relativeAreaDims;
        orig[0] = origX;
        orig[1] = origY;
    }
    
    protected void updateFromCanvasDims()
    {
        for (int i = 0; i < 2; i++) 
            areaDims[i] = (int)(relativeAreaDims[i] * canvasDims[i]);
        if (areaPosition == AreaPosition.RELATIVE) 
            for (int i = 0; i < 2; i++) {
                offset[i] =   (int)(relativeOffset[i] *   canvasDims[i]);
                orig[i] = point[i] + offset[i];
                relativePosition[i] = (float)orig[i] / canvasDims[i];
            }
        else 
            for (int i = 0; i < 2; i++) {
                orig[i] = (int)(relativePosition[i] * canvasDims[i]);
                offset[i] = orig[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
    }
    
    protected void updateFromOrig()
    {
        if (areaPosition == AreaPosition.RELATIVE) 
            for (int i = 0; i < 2; i++) {
                offset[i] = orig[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
        for (int i = 0; i < 2; i++) 
            relativePosition[i] = (float)orig[i] / canvasDims[i];
    }
    
    protected void updateFromPoint()
    {
        if (areaPosition == AreaPosition.RELATIVE) 
            for (int i = 0; i < 2; i++) {
                orig[i] = point[i] + offset[i];
                relativePosition[i] = (float)orig[i] / canvasDims[i];
            }
        else
            for (int i = 0; i < 2; i++) {
                offset[i] = orig[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
    }
    
    protected static void drawOpSquare(J3DGraphics2D gr, int icon, int ix, int iy, int d)
    {
        d -= 1;
        int r = icons[icon].getWidth() - 1;
        int delta = (int)(d * .85);
        gr.drawImage(icons[icon], ix + delta, iy + delta, ix + d - delta, iy + d - delta, 0, 0, r, r, null);
    }

    protected static AlphaComposite makeComposite(float alpha)
    {
        int type = AlphaComposite.SRC_OVER;
        return (AlphaComposite.getInstance(type, alpha));
    }
    
    
    public void drawWindow()
    {
        topBarHeight = (int)(1.2 * params.getTextLineHeight());
        Composite originalComposite = gr.getComposite();
        if (params.isFillArea()) {
            gr.setColor(params.getBgrColor());
            gr.fillRect(orig[0], orig[1], params.getAreaWidth(), params.getAreaHeight());
        }
        if (params.isDrawFrame()) {
            gr.setStroke(new BasicStroke(params.getLineWidth()));
            gr.setColor(FRAME_COLOR);
            gr.drawRect(orig[0], orig[1], params.getAreaWidth(), params.getAreaHeight());
        }
        
        gr.setComposite(makeComposite((1 + params.getBgrOpacity()) / 2));
        gr.drawImage(IconsContainer.getTop(), 
                     orig[0], orig[1] - topBarHeight, 
                     params.getAreaWidth() , topBarHeight, null);
        
        drawOpSquare(gr, DELETE, orig[0] + params.getAreaWidth() -     topBarHeight, orig[1] - topBarHeight, topBarHeight);
        drawOpSquare(gr, RESET,  orig[0] + params.getAreaWidth() - 2 * topBarHeight, orig[1] - topBarHeight, topBarHeight);
        drawOpSquare(gr, areaPosition == AreaPosition.ABSOLUTE ? WINDOW : POINT, 
                                 orig[0] + params.getAreaWidth() - 3 * topBarHeight, orig[1] - topBarHeight, topBarHeight);
        
        gr.setColor(params.getFgrColor());
        gr.drawString(title, orig[0], orig[1] - (int)(.4 * params.getFontHeight()));
        
        gr.setColor(FRAME_COLOR);
        gr.setStroke(new BasicStroke((int)(1.5 * params.getLineWidth())));
        int px = orig[0];
        int py = orig[1];
        float cx = orig[0] + .5f * params.getAreaWidth();
        float cy = orig[1] + .5f * params.getAreaHeight();
        float rx = .5f * params.getAreaWidth() /  Math.abs(point[0] - cx);
        float ry = .5f * params.getAreaHeight() / Math.abs(point[1] - cy);
        float r = Math.min(rx, ry);
        if (r <= 1) {
            px = (int)(cx + r * (point[0] - cx));
            py = (int)(cy + r * (point[1] - cy));
            gr.drawLine(px, py, point[0], point[1]);
        }
        gr.setComposite(originalComposite);
        gr.drawLine(point[0] - 5, point[1],     point[0] + 5, point[1]);
        gr.drawLine(point[0],     point[1] - 5, point[0],     point[1] + 5);
        
    }
    
    public boolean topBarPressed(int ix, int iy)
    {
        boolean pr =  orig[0] < ix && ix < orig[0] + params.getAreaWidth() - 3 * topBarHeight &&
                      orig[1]  - topBarHeight < iy && iy < orig[1];
        if (pr) {
//            origPos[0] = orig[0]Pos + orig[0]Drag;
            origDrag[0] = 0;
//            orig[1]Pos = orig[1]Pos + orig[1]Drag;
            origDrag[1] = 0;
        }
        return pr;
    }
    
    public void setDrag(int dragX, int dragY)
    {
        this.origDrag[0] = dragX;
        this.origDrag[1] = dragY;
        dragging = true;
    }
    
    protected void correctToWindow(int[]orig, int w, int h)
    {
        orig[0] = Math.max(0,            Math.min(orig[0], w - areaDims[0]));
        orig[1] = Math.max(topBarHeight, Math.min(orig[1], w - areaDims[1]));
    }

    @Override
    public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
    {
        gr = vGraphics;
        canvasDims[0] = w;
        canvasDims[1] = h;
        if (point3d != null && areaPosition == AreaPosition.RELATIVE) {
            point = new int[2];
            ltw.transformPt(point3d, point);
            System.arraycopy(point, 0, orig, 0, 2);
        }
        correctToWindow(orig, w, h);
        drawWindow();
        AffineTransform origTr = gr.getTransform();
        gr.setTransform(AffineTransform.getTranslateInstance(orig[0], orig[1]));
        content.draw2D(gr, ltw, areaDims[0], areaDims[1]);
        gr.setTransform(origTr);
    }

}
