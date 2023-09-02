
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
import java.awt.event.MouseListener;
import java.awt.geom.AffineTransform;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import static org.visnow.vn.geometries.viewer3d.subwindows.Params.Status;
import static org.visnow.vn.geometries.viewer3d.subwindows.Params.AreaPosition;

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

    
    public static final int POINT =    3, WINDOW =    2, RESET =    1, DELETE =   0 ;
    
    public static final String[] LABELS = { "x",  "*",  "□", "↙"};
    public static final float[] OFFSETS = { .9f, 1.1f,  .9f, .9f};
    
    protected final MultiWindows parent;
    protected Params params;
    protected final Content content;
    protected Status status = Status.ACTIVE;
    
    protected J3DGraphics2D gr;
    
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
    
    public final int index;
    protected String title = "title";
    
    protected boolean originalPosition = true;
    protected boolean originalSize = true;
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
    
    public CanvasSubWindow(MultiWindows parent, Content content, int index, String title,
                           float[] relativeOffset, float[] point3d)
    {
        this.parent = parent;
        params = parent.getParams();
        params.addChangeListener(evt -> updateParams());
        this.content = content;
        content.setWindow(this);
        this.index = index;
        this.title = title;
        System.arraycopy(params.getRelativeAreaDims(), 0, this.relativeAreaDims, 0, 2);
        System.arraycopy(params.getRelativeOffset(), 0, this.relativeOffset, 0, 2);
        this.point3d = point3d;
        originalAreaPosition = areaPosition = AreaPosition.AT_POINT;
    }
    
    
    public CanvasSubWindow(MultiWindows parent, Content content, int index,
                           float[] relativeOffset, float[] point3d, boolean transformable)
    {
        this(parent, content, index, String.format("%d at [%6.1f %6.1f %6.1f]", index, point3d[0], point3d[1], point3d[2]),
             relativeOffset, point3d);
    }
    
    
    public CanvasSubWindow(MultiWindows parent, Content content, int index,
                           float[] relativeOffset, float[] point3d)
    {
        this(parent, content, index, relativeOffset, point3d, false);
    }
    
    public CanvasSubWindow(MultiWindows parent, Content content, int index, String title, 
                           int origX, int origY)
{
        this.parent = parent;
        params = parent.getParams();
        params.addChangeListener(evt -> updateParams());
        if (origX < 0) 
            origX = params.getWindowWidth() + origX - areaDims[0];
        if (origY < 0) 
            origY = params.getWindowHeight()+ origY - areaDims[1];
        this.content = content;
        content.setWindow(this);
        System.arraycopy(params.getRelativeAreaDims(), 0, this.relativeAreaDims, 0, 2);
        System.arraycopy(params.getRelativeOffset(), 0, this.relativeOffset, 0, 2);
        this.index = index;
        this.title = title;
        orig[0] = origX;
        orig[1] = origY;
        for (int i = 0; i < 2; i++) 
            relativePosition[i] = (float)orig[i] / canvasDims[i];
        originalAreaPosition = areaPosition = AreaPosition.ABSOLUTE;
    }
    
    
    private void updateParams()
    {
        if (originalPosition) {
            if (originalAreaPosition == AreaPosition.ABSOLUTE )
                System.arraycopy(params.getRelativePosition(), 0, relativePosition, 0, 2);
            else
                System.arraycopy(params.getRelativeOffset(), 0, relativeOffset, 0, 2);
        }
        if (originalSize)
             System.arraycopy(params.getRelativeAreaDims(), 0, relativeAreaDims, 0, 2);   
    }
    
    public void reset()
    {
        System.arraycopy(params.getRelativeAreaDims(), 0, relativeAreaDims, 0, 2);
        System.arraycopy(params.getRelativeOffset(),   0, relativeOffset,   0, 2);
        areaPosition = originalAreaPosition;
        updateFromCanvasDims();
        originalPosition = true;
    }

    public Params getParams()
    {
        return params;
    }
    
    protected void updateFromCanvasDims()
    {
        for (int i = 0; i < 2; i++) 
            areaDims[i] = (int)(relativeAreaDims[i] * canvasDims[i]);
        if (areaPosition == AreaPosition.AT_POINT) 
            for (int i = 0; i < 2; i++) {
                offset[i] =   (int)(relativeOffset[i] * canvasDims[i]);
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
        originalPosition = false;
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
            gr.setColor(status.getBaseColor());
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
            gr.setColor(status.getBaseColor());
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
        return content.resting(ix - orig[0], iy - orig[1]);
    }
    
    private JFrame titleModFrame = new JFrame();
    
    private final MouseListener frameListener = new MouseListener()
    {
        @Override
        public void mouseClicked(MouseEvent e) {}

        @Override
        public void mousePressed(MouseEvent e) {}

        @Override
        public void mouseReleased(MouseEvent e){}

        @Override
        public void mouseEntered(MouseEvent e) {}

        @Override
        public void mouseExited(MouseEvent e)
        {
            titleModFrame.dispose();
        }    
    };
    
    public boolean contentClicked(MouseEvent e)
    {
        int ix = e.getX() - orig[0];
        int iy = e.getY() - orig[1];
        return content.clicked(ix, iy);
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
            titleModFrame = new JFrame();
            JTextField titleField = new JTextField(title);
            titleField.addActionListener(evt -> {
                title = titleField.getText();
                titleModFrame.dispose();
            });
            titleField.addMouseListener(frameListener);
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
                relativeOffset[i] = (float)origOff[i] / canvasDims[i];
                drag[i] = 0;
            }
            dragging = false;
            originalPosition = false;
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
        if (originalSize) 
            System.arraycopy(params.getRelativeAreaDims(), 0, relativeAreaDims, 0, 2);
        areaDims[0] = (int)(relativeAreaDims[0] * w);
        areaDims[1] = (int)(relativeAreaDims[1] * h);
        if (areaPosition == AreaPosition.AT_POINT) {
            if (originalPosition) 
                System.arraycopy(params.getRelativeOffset(), 0, relativeOffset, 0, 2);
            for (int i = 0; i < 2; i++) 
                offset[i] =   (int)(relativeOffset[i] * canvasDims[i]);
            if (offset[0] < 0)
                offset[0] -= effectiveWidth;
            if (offset[1] < 0)
                offset[0] -= effectiveHeight;
            for (int i = 0; i < 2; i++) 
                orig[i] = point[i] + offset[i];
        }
        content.updateWH();
        content.prepare(gr);
        effectiveWidth =  content.getWidth();
        effectiveHeight = content.getHeight();
        correctToWindow(orig);
        drawWindow();
        AffineTransform origTr = gr.getTransform();
        Font origFt = gr.getFont();
        gr.setTransform(AffineTransform.getTranslateInstance(orig[0] + drag[0], orig[1] + drag[1]));
        content.draw2D(gr, ltw, effectiveWidth, effectiveHeight);
        if (displayingTooltip)
            content.drawPopUp(gr, effectiveWidth, effectiveHeight, tooltipX, tooltipY);
        gr.setTransform(origTr);
        gr.setFont(origFt);
    }

    private ChangeListener listener = null;
    /**
     * Registers ChangeListener to receive events.
     * <p>
     * @param listener The listener to register.
     */
    public synchronized void setChangeListener(ChangeListener listener)
    {
        this.listener = listener;
    }


    /**
     * Notifies all registered listeners about the event.
     *
     */
    public void fireStateChanged()
    {
        listener.stateChanged(new ChangeEvent(this));
    }
}
