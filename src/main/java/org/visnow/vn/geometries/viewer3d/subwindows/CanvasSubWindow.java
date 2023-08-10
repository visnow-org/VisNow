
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
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import javax.swing.JFrame;
import javax.swing.JTextField;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public class CanvasSubWindow  extends Geometry2D implements Comparable
{

    @Override
    public int compareTo(Object o)
    {
        if (!(o instanceof CanvasSubWindow))
            return -1;
        float oD = ((CanvasSubWindow)o).depth;
        return depth > oD ? -1:
               depth < oD ? 1:
               0;
    }

    /**
     * AreaPosition.ABSOLUTE indicates that the subwindow location is determined by 2D position in the Canvas window 
     * and that the subwindow position is not related to the 3d canvas content
     * AreaPosition.RELATED  indicates that the subwindow location is determined by 2D position in the Canvas window 
     * end the subwindow is related to a 3D point with a line (stem) connecting the 3D point and the window drawn
     * AreaPosition.AT_POINT indicates that the subwindow ic drawn at a fixed 2D offset from the given 3D point and
     * moves with the 3D motions of the canvas content
     * 
     * Note: AreaPosition.ABSOLUTE is set by the constructor and is immutable
     * AreaPosition.RELATED and AreaPosition.AT_POINT are user selectable
     */
    public enum AreaPosition {ABSOLUTE, RELATED, AT_POINT}
    
    public static final Color FRAME_COLOR = new Color(0, 60, 250);
    public static final int POINT = 3, WINDOW = 2, RESET = 1, DELETE = 0 ;
    public static final int ROT_LEFT = 4, ROT_RIGHT = 5, MIRROR_H = 6, MIRROR_V = 7;
    
    public static final String[] LABELS = {"x", "*", "□", "↙", "↶", "↷", "↔", "↕"};
    public static final float[] OFFSETS = { .9f, 1.1f,  .9f, .9f, .9f, .9f, .9f, .9f};
    
    
    protected final MultiWindows parent;
    protected CanvasSubWindowParams params;
    protected final SubWindowContent content;
    protected J3DGraphics2D gr;
    
    protected float[] originalRelativeAreaDims = {.2f, .15f};  
    protected float[] originalRelativeOffset   = {.03f, .02f};
    protected float[] originalRelativePosition = {.03f, .02f};
    
    protected int[]   canvasDims       = {1000, 1000};
    
    protected float[] relativeAreaDims = {.2f, .15f};  
    protected int[]   areaDims         = {200, 150};
    
    protected float[] relativeOffset   = {.03f, .02f};
    protected int[]   offset =           {30, 20};
    
    protected float[] relativePosition = {.03f, .02f};
                        
    protected AreaPosition originalAreaPosition = AreaPosition.ABSOLUTE;
    protected AreaPosition areaPosition = AreaPosition.ABSOLUTE;
    
    /**
     * orig[0] and orig[1] are window coordinates of the top left corner of the window
     * with the window top bar drawn _over_ the area
     */
    protected int[] orig =     {0, 0};
    protected int[] origOff =  {0, 0};

    protected int[] origDrag = {0, 0};
    protected int[] drag = {0, 0};
    
    protected final int index;
    protected String title = "title";
    
    protected final boolean transformable;
    
    protected boolean resizing = false;
    protected boolean dragging = false;
    protected boolean removing = false;
    protected boolean displayingTooltip = false;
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
    
    protected float   depth = 0;
    protected int effectiveWidth;
    protected int effectiveHeight;
    
    protected int tooltipX = 0, tooltipY = 0;
    
    public CanvasSubWindow(MultiWindows parent, SubWindowContent content, int index, String title,
                           float[] relativeOffset, float[] point3d, boolean transformable)
    {
        this.parent = parent;
        params = parent.getParams();
        this.content = content;
        content.setWindow(this);
        this.index = index;
        this.title = title;
        this.transformable = transformable;
        originalRelativeAreaDims = new float[] {params.getRelativeAreaWidth(), params.getRelativeAreaHeight()};
        System.arraycopy(originalRelativeAreaDims, 0, this.relativeAreaDims, 0, 2);
        System.arraycopy(relativeOffset, 0, this.originalRelativeOffset, 0, 2);
        System.arraycopy(relativeOffset, 0, this.relativeOffset, 0, 2);
        this.point3d = point3d;
        originalAreaPosition = areaPosition = AreaPosition.AT_POINT;
    }
    
    
    public CanvasSubWindow(MultiWindows parent, SubWindowContent content, int index, String title,
                           float[] relativeOffset, float[] point3d)
    {
        this(parent, content, index, title, relativeOffset, point3d, false);
    }
    
    public CanvasSubWindow(MultiWindows parent, SubWindowContent content, int index,
                           float[] relativeOffset, float[] point3d, boolean transformable)
    {
        this(parent, content, index, String.format("at [%6.1f %6.1f %6.1f]", point3d[0], point3d[1], point3d[2]),
             relativeOffset, point3d, transformable);
    }
    
    
    public CanvasSubWindow(MultiWindows parent, SubWindowContent content, int index,
                           float[] relativeOffset, float[] point3d)
    {
        this(parent, content, index, relativeOffset, point3d, false);
    }
    
    public CanvasSubWindow(MultiWindows parent, SubWindowContent content, int index, String title, 
                           int origX, int origY, boolean transformable)
    {
        this.parent = parent;
        params = parent.getParams();
        if (origX < 0) 
            origX = params.getWindowWidth() + origX - params.areaWidth;
        if (origY < 0) 
            origY = params.getWindowHeight()+ origY - params.areaHeight;
        this.content = content;
        content.setWindow(this);
        this.transformable = transformable;
        originalRelativeAreaDims = new float[] {params.getRelativeAreaWidth(), params.getRelativeAreaHeight()};
        System.arraycopy(originalRelativeAreaDims, 0, this.relativeAreaDims, 0, 2);
        this.index = index;
        this.title = title;
        orig[0] = origX;
        orig[1] = origY;
        originalRelativePosition[0] = (float)orig[0] / canvasDims[0];
        originalRelativePosition[1] = (float)orig[1] / canvasDims[1];
        originalAreaPosition = areaPosition = AreaPosition.ABSOLUTE;
    }
    
    public CanvasSubWindow(MultiWindows parent, SubWindowContent content, int index, String title, 
                           int origX, int origY)
    {
        this(parent, content, index, title, origX, origY, false);
    }
    
    public void reset()
    {
        System.arraycopy(originalRelativeAreaDims, 0, relativeAreaDims, 0, 2);
        System.arraycopy(originalRelativeOffset,   0, relativeOffset,   0, 2);
        areaPosition = originalAreaPosition;
        updateFromCanvasDims();
    }

    public CanvasSubWindowParams getParams()
    {
        return params;
    }
    
    protected void updateFromCanvasDims()
    {
        for (int i = 0; i < 2; i++) 
            areaDims[i] = (int)(relativeAreaDims[i] * canvasDims[i]);
        if (areaPosition == AreaPosition.AT_POINT) 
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
        if (areaPosition == AreaPosition.AT_POINT) 
            for (int i = 0; i < 2; i++) {
                offset[i] = orig[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
        for (int i = 0; i < 2; i++) 
            relativePosition[i] = (float)orig[i] / canvasDims[i];
    }
    
    protected void updateFromPoint()
    {
        if (areaPosition == AreaPosition.AT_POINT) 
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

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }
    
    protected static void drawOpSquare(J3DGraphics2D gr, int icon, int ix, int iy, int d)
    {
        d -= 1;
        Color bck = gr.getColor();
        Font bckFont = gr.getFont();
        int fHt = (int)(1.3 * bckFont.getSize());
        int sqSize = (int)(1.2 * fHt);
        int hOff = (int)(.3 * fHt);
        gr.setColor(new Color(150, 150, 255));
        gr.drawRect(ix, iy, sqSize, sqSize);
        gr.setColor(new Color(200, 200, 255));
        gr.setFont(new Font(Font.DIALOG_INPUT, Font.BOLD, fHt));
        gr.drawString(LABELS[icon], ix + hOff, iy + (OFFSETS[icon]) * fHt);
        gr.setColor(bck);
        gr.setFont(bckFont);
    }

    protected static AlphaComposite makeComposite(float alpha)
    {
        int type = AlphaComposite.SRC_OVER;
        return (AlphaComposite.getInstance(type, alpha));
    }
    
    
    protected void drawWindow()
    {
        
        int barHeight = params.getTopBarHeight();
        int rightEdge =  orig[0] + drag[0] + effectiveWidth;
        int topEdge   =  orig[1] + drag[1] - barHeight;
        
        int px = orig[0] + drag[0];
        int py = orig[1] + drag[1];
        Composite originalComposite = gr.getComposite();
        
        if (params.isFillArea()) {
            gr.setColor(params.getBgrColor());
            gr.fillRect(px, py, effectiveWidth, effectiveHeight);
        }
        if (params.isDrawFrame()) {
            gr.setStroke(new BasicStroke(params.getLineWidth()));
            gr.setColor(FRAME_COLOR);
            gr.drawRect(px, py, effectiveWidth, effectiveHeight);
        }
        // top bar
        if (params.isDrawTopBar()) {
            Color col = gr.getColor();
            gr.setPaint(new GradientPaint(0, py - barHeight, new Color(130, 130, 255),
                                          0, py,             new Color(50,  100, 255)));
            gr.setComposite(makeComposite((1 + params.getBgrOpacity()) / 2));
            gr.fillRect(px, py - barHeight, effectiveWidth, barHeight);
            gr.setPaint(col);

            //buttons
            int opSquareX = rightEdge - barHeight;
            
            drawOpSquare(gr, DELETE, opSquareX, topEdge, barHeight);
            opSquareX -= barHeight;

            if (areaPosition != AreaPosition.ABSOLUTE) {
                drawOpSquare(gr, RESET,  opSquareX, topEdge, barHeight);
                opSquareX -= barHeight;
                drawOpSquare(gr, areaPosition == AreaPosition.RELATED ? WINDOW : POINT, 
                             opSquareX, topEdge, barHeight);
                opSquareX -= barHeight;
            }
            
            //window transform buttons (↶ ↷ ↔ ↕)
            if (transformable) {
                drawOpSquare(gr, ROT_LEFT, opSquareX, topEdge, barHeight);
                opSquareX -= barHeight;
                drawOpSquare(gr, ROT_RIGHT, opSquareX, topEdge, barHeight);
                opSquareX -= barHeight;
                drawOpSquare(gr, MIRROR_H, opSquareX, topEdge, barHeight);
                opSquareX -= barHeight;
                drawOpSquare(gr, MIRROR_V, opSquareX, topEdge, barHeight);
            }

            // window title
            if (title != null && !title.isEmpty()) {
                gr.setClip(px, py - barHeight, opSquareX - px, barHeight);
                gr.setColor(params.getFgrColor());
                gr.drawString(title, px, py - (int)(.4 * params.getFontHeight()));
            }
        }
        gr.setComposite(originalComposite);
        gr.setClip(null);
        // stem line from the anchor point to the window area center ending at the window frame
        if (areaPosition != AreaPosition.ABSOLUTE) {
            gr.setColor(FRAME_COLOR);
            gr.setStroke(new BasicStroke((int)(1.5 * params.getLineWidth())));
            float cx = px + .5f * effectiveWidth;
            float cy = py + .5f * effectiveHeight;
            float rx = .5f * effectiveWidth /  Math.abs(point[0] - cx);
            float ry = .5f * effectiveHeight / Math.abs(point[1] - cy);
            float r = Math.min(rx, ry);
            if (r <= 1) {
                px = (int)(cx + r * (point[0] - cx));
                py = (int)(cy + r * (point[1] - cy));
                gr.drawLine(px, py, point[0], point[1]);
            }
            
            // cross at the anchor point
            gr.drawLine(point[0] - 5, point[1],     point[0] + 5, point[1]);
            gr.drawLine(point[0],     point[1] - 5, point[0],     point[1] + 5);
        }
    }
    
    public boolean isRemoving()
    {
        return removing;
    }

    public boolean isDisplayingTooltip()
    {
        return displayingTooltip;
    }

    public void setDisplayingTooltip(boolean displayingTooltip)
    {
        this.displayingTooltip = displayingTooltip;
    }
    
    public boolean shouldDisplayTooltip(int ix, int iy)
    {
        return content.shouldDisplayTooltip(ix, iy);
    }

    public boolean topBarClicked(MouseEvent e)
    {
        int ix = e.getX() - orig[0];
        int iy = e.getY() - orig[1];
        int barHeight = params.getTopBarHeight();
        int rightEdge = effectiveWidth;
        if (iy < -barHeight || iy > 0 || ix < 0 || ix > rightEdge)      // y coordinate outside of the title bar
            return false;
        if (ix >= 0 && ix < rightEdge - 3 * params.getTopBarHeight()) { // title area clicked
            JFrame titleModFrame = new JFrame();
            JTextField titleField = new JTextField(title);
            titleField.addActionListener(evt -> {
                title = titleField.getText();
                titleModFrame.dispose();
            });
            titleField.setFont(new Font(Font.DIALOG,0, 16));
            titleModFrame.setUndecorated(true);
            titleModFrame.setBounds(e.getXOnScreen(), e.getYOnScreen(), 300, 25);
            titleModFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            titleModFrame.getContentPane().add(titleField);
            titleModFrame.setVisible(true);
            return true;
        }
        
        switch ((rightEdge - ix) / barHeight) {
        case DELETE:
            removing = true;
            break;
        case RESET:
            areaPosition = AreaPosition.AT_POINT;
            origDrag[0] = origDrag[1] = orig[0] = orig[1] = 0;
            break;
        case WINDOW:
            if (areaPosition == AreaPosition.RELATED) {
                areaPosition = AreaPosition.AT_POINT;
                origDrag[0] = origDrag[1] = 0;
            }
            else {
                areaPosition = AreaPosition.RELATED;
                origDrag[0] = origDrag[1] = 0;
            }
            break;
        }
        return true;
    }
    
    public boolean topBarPressed(int[] p)
    {
        boolean pr =  orig[0] < p[0] && p[0] < orig[0] + effectiveWidth - 3 * params.getTopBarHeight() &&
                      orig[1]  - params.getTopBarHeight() < p[1] && p[1] < orig[1];
        if (pr) 
            for (int i = 0; i < 2; i++) {
                origDrag[i] = p[i];
                origOff[i]  = offset[i];
            }
        return pr;
    }
    
    public void topBarReleased(int ix, int iy)
    {
        if (dragging) {
            for (int i = 0; i < 2; i++) 
                orig[i] =   orig[i] + drag[i];
            correctToWindow(orig);
            for (int i = 0; i < 2; i++) {
                origOff[i]  = offset[i] = origOff[i] + drag[i];
                drag[i] = 0;
            }
            dragging = false;
        }
    }
    
    public void setDrag(int dragX, int dragY)
    {
        drag[0] = dragX - origDrag[0];
        drag[1] = dragY - origDrag[1];
        dragging = true;
    }
    
    protected void correctToWindow(int[] orig)
    {
//        orig[0] = Math.max(0, Math.min(orig[0], canvasDims[0] - effectiveWidth));
//        orig[1] = Math.max(params.getTopBarHeight(), Math.min(orig[1], canvasDims[1] - effectiveWidth));
//        orig[1] = Math.max(params.getTopBarHeight(), Math.min(orig[1], canvasDims[1] - effectiveHeight));
    }
    
    public void prepare3DLocation(LocalToWindow ltw)
    {
        depth = areaPosition == AreaPosition.ABSOLUTE ? 10000 : ltw.transformPt(point3d, point);
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {
        this.gr = gr;
        canvasDims[0] = w;
        canvasDims[1] = h;
        content.prepare(gr);
        effectiveWidth =  content.getWidth();
        effectiveHeight = content.getHeight();
        if (areaPosition == AreaPosition.AT_POINT) 
            for (int i = 0; i < 2; i++) 
                orig[i] = point[i] + offset[i];
        correctToWindow(orig);
        drawWindow();
        AffineTransform origTr = gr.getTransform();
        Font origFt = gr.getFont();
        gr.setTransform(AffineTransform.getTranslateInstance(orig[0] + drag[0], orig[1] + drag[1]));
        content.draw2D(gr, ltw, params.areaWidth, params.areaHeight);
        if (displayingTooltip)
            content.drawPopUp(gr, orig, content.getWidth(), content.getHeight(), tooltipX, tooltipY);
        gr.setTransform(origTr);
        gr.setFont(origFt);
    }

}
