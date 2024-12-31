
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

import org.visnow.vn.geometries.parameters.SubwindowsParams;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import java.io.IOException;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.jogamp.java3d.Appearance;
import org.jogamp.java3d.Billboard;
import static org.jogamp.java3d.Billboard.ROTATE_ABOUT_POINT;
import org.jogamp.java3d.BoundingSphere;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.J3DGraphics2D;
import org.jogamp.java3d.PolygonAttributes;
import org.jogamp.java3d.QuadArray;
import org.jogamp.java3d.Shape3D;
import org.jogamp.java3d.TransformGroup;
import org.jogamp.java3d.TransparencyAttributes;
import org.jogamp.java3d.utils.image.TextureLoader;
import org.jogamp.vecmath.Point3d;
import org.jogamp.vecmath.Point3f;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.objects.generics.OpenTransparencyAttributes;
import org.visnow.vn.geometries.parameters.GlobalSubwindowsParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import static org.visnow.vn.geometries.parameters.SubwindowsParams.Status;
import static org.visnow.vn.geometries.parameters.SubwindowsParams.AreaPosition;
import org.visnow.vn.geometries.utils.ColorUtils;
import org.visnow.vn.gui.icons.IconsContainer;

/**
 *
 * @author know
 */
public class CanvasSubWindow  extends Geometry2D implements Comparable
{
    
    abstract class Button
    {
        BufferedImage icon;
        BufferedImage activeIcon;
        float hOffset;

        int cx = 0, cy = 0;
        int size = -1;
        boolean active = false;
        abstract void action();
        
        public Button(BufferedImage icon, BufferedImage activeIcon, float hOffset)
        {
            this.icon = icon;
            this.activeIcon = activeIcon;
            this.hOffset = hOffset;
        }
        
        public Button(BufferedImage icon, float hOffset)
        {
            this.activeIcon = this.icon = icon;
            this.hOffset = hOffset;
        }
        
        void setActive(boolean active)
        {
            this.active = active;
        }
        
        public boolean click(int ix, int iy)
        {
            if (Math.abs(ix - cx) <= size && Math.abs(iy - cy) <= size)
            {
                active = !active;
                action();
                return true;
            }
            return false;
        }
        
        public void draw(J3DGraphics2D gr)
        {
            int x = (int)(effectiveContentWidth - hOffset * barHeight);
            int y = - barHeight;
            size = barHeight / 2;
            cx = x + size;
            cy = y + size;
            x += position[0];
            y += position[1];
            gr.drawImage(active ? activeIcon : icon, x, y, barHeight, barHeight, null);
        }
    }
    
    static BufferedImage REMOVE, RESET, POINT, WINDOW, MIRROR, ROTATE;
    
    static
    {
        try {
            REMOVE = ImageIO.read(IconsContainer.class.getResource
                         ("/org/visnow/vn/geometries/viewer3d/subwindows/icons/x.png"));
            RESET  = ImageIO.read(IconsContainer.class.getResource
                         ("/org/visnow/vn/geometries/viewer3d/subwindows/icons/asterisk.png"));
            POINT  = ImageIO.read(IconsContainer.class.getResource
                         ("/org/visnow/vn/geometries/viewer3d/subwindows/icons/arr.png"));
            WINDOW = ImageIO.read(IconsContainer.class.getResource
                         ("/org/visnow/vn/geometries/viewer3d/subwindows/icons/rect.png"));
            MIRROR = ImageIO.read(IconsContainer.class.getResource
                         ("/org/visnow/vn/geometries/viewer3d/subwindows/icons/sym.png"));
            ROTATE = ImageIO.read(IconsContainer.class.getResource
                         ("/org/visnow/vn/geometries/viewer3d/subwindows/icons/rot.png"));
        } catch (IOException e) {
        }
    }

    protected final MultiWindows parent;
    protected SubwindowsParams params;
    protected GlobalSubwindowsParams globalParams;
    protected final Content content;
    protected Status status = Status.MODULE_ACTIVE;
    protected final boolean canBeBanner;
    
    protected J3DGraphics2D gr;
    
    protected int[]   canvasDims       = {1000, 1000};
    
    protected float[] relativeAreaDims = {.2f, .15f};  
    protected int[]   areaDims         = {200, 100};
    protected int[]   preDragAreaDims   = {200, 100};
    
    protected float[] relativeOffset   = {.03f, .02f};
    protected int[]   offset =           {30, 20};
    protected int[]   preDragOffset =    {0, 0};
    
    protected float[] relativePosition = {.03f, .02f};
    protected int[]   position =         {0, 0};
    protected int[]   preDragPosition =  {0, 0};
    
    protected int     fontHeight = 12;
    protected float   lineWidth =  1; // size * relativeLineWidth
    protected int     barHeight = 16;
    
    private Button[]  topBarButtons;
    protected float   titleLimit = 1;
            
    protected boolean mirror = false;
    protected int     nRot = 0;
                        
    protected AreaPosition originalAreaPosition = AreaPosition.ABSOLUTE;
    protected AreaPosition areaPosition =         AreaPosition.ABSOLUTE;
    
    /**
     * position[0] and position[1] are window coordinates of the top left corner of the window
 with the window top bar drawn _over_ the area
     */

    protected int[] drag =     {0, 0};
    
    public final int index;
    protected String title = "title";
    
    protected boolean originalPosition = true;
    protected boolean originalSize = true;
    protected boolean resizing = false;
    protected boolean dragging = false;
    protected boolean lowLeftDragResizing = false;
    protected boolean lowRightDragResizing = false;
    protected boolean removing = false;
    /**
     * point3d contain 3d coordinates of the point that the window is connected to
 if areaPosition is RELATIVE, the window will follow 3d position of this 
 point as far as the canvas boundaries allow
 otherwise, the window will be anchored at the position[0], position[1] 
 window coordinates and will be connected to the current location of the point
 with the anchoring line
     */
    protected float[] point3d = {0, 0, 0};
    protected int[]   point = {100, 100};
    
    protected float   depth = 0;
    protected int effectiveContentWidth;
    protected int effectiveContentHeight;
    
    protected int tooltipX = 0, tooltipY = 0;
    
    private void setRelativeDims()
    {
        float relativeSize = params.getRelativeSize();
        float aspect =       params.getAspect();
        relativeAreaDims[1] =  relativeSize / (1 + aspect);
        relativeAreaDims[0] =  aspect * relativeAreaDims[1];
    }
    
    /**
     * Standard constructor of a subwindow attached to a 3D point
     * @param parent   a Multiwindows object collection of subwindows with common controls, 
     * behavior etc. associated with a VN module
     * @param content  graphic content of the subwindow
     * @param index    current index for accessing the window and transient z-ordering of a set of windows
     * @param title    a string displayed in the top bar
     * @param point3d  3D coordinates of the anchor point
     */
    public CanvasSubWindow(MultiWindows parent, Content content, int index, String title, float[] point3d)
    {
        this.content = content;
        this.parent = parent;
        params = content.getParams();
        params.addChangeListener(evt -> updateParams());
        this.index = index;
        this.title = title;
        setRelativeDims();
        System.arraycopy(params.getRelativeOffset(), 0, this.relativeOffset, 0, 2);
        this.point3d = Arrays.copyOf(point3d, 3);
        originalAreaPosition = areaPosition = AreaPosition.AT_POINT;
        if (content.transformable) {
            topBarButtons = new Button[] {
                new Button(REMOVE, 1) {
                    @Override
                    void action()
                    {
                        removing = true;
                    }
                },
                new Button(RESET, 2) {
                    @Override
                    void action()
                    {
                        reset();
                    }
                },
                new Button(POINT, WINDOW, 3) {
                    @Override
                    void action()
                    {
                        if (active ) 
                            areaPosition = AreaPosition.RELATED;
                        else 
                            areaPosition = AreaPosition.AT_POINT;
                    }
                },
                new Button(MIRROR, 4.5f) {
                    @Override
                    void action()
                    {
                        mirror = !mirror;
                    }
                },
                
                new Button(ROTATE, 5.5f) {
                    @Override
                    void action()
                    {
                        nRot = (nRot + 1) % 4;
                    }
                }
            };
            titleLimit = 5.5f;
        }
        else {
            topBarButtons = new Button[] {
                new Button(REMOVE, 1) {
                    @Override
                    void action()
                    {
                        removing = true;
                    }
                },
                new Button(RESET, 2) {
                    @Override
                    void action()
                    {
                        reset();
                    }
                },
                new Button(POINT, WINDOW, 3) {
                    @Override
                    void action()
                    {
                        if (active) 
                            areaPosition = AreaPosition.RELATED;
                        else 
                            areaPosition = AreaPosition.AT_POINT;
                    }
                }
            };
            titleLimit = 3;
        }
        canBeBanner = true;
        content.setWindow(this);
    }
    
    @Override
    public int compareTo(Object obj)
    {
        if (!(obj instanceof CanvasSubWindow))
            return -1;
        CanvasSubWindow w = (CanvasSubWindow)obj;
        return w.depth > this.depth || w.status ==    Status.ACTIVE ? 1:
               w.depth < this.depth || this.status == Status.ACTIVE ? -1:
               0;
    }
    /**
     * a simplified constructor without title
     * @param parent   see full constructor
     * @param content  see full constructor
     * @param index    see full constructor
     * @param point3d  see full constructor
     */
    public CanvasSubWindow(MultiWindows parent, Content content, int index, float[] point3d)
    {
        this(parent, content, index, " ", point3d);
    }

    /**
     * 
     * Standard constructor of a subwindow positioned in 3D display canvas
     * @param parent   a Multiwindows object collection of subwindows with common controls, 
     * behavior etc. associated with a VN module
     * @param content  graphic content of the subwindow
     * @param index    current index for accessing the window and transient z-ordering of a set of windows
     * @param title    a string displayed in the top bar
     * @param origX    initial x coordinate of the subwindow graphics origin in the 3D canvas
     * @param origY    initial y coordinate of the subwindow graphics origin in the 3D canvas
     */
    public CanvasSubWindow(MultiWindows parent, Content content, 
                           int index, String title, int origX, int origY)
    {
        this.parent = parent;
        params = content.getParams();
        canvasDims = params.getWindowDims();
        params.addChangeListener(evt -> updateParams());
        this.content = content;
        setRelativeDims();
        System.arraycopy(params.getRelativeOffset(), 0, this.relativeOffset, 0, 2);
        this.index = index;
        this.title = title;
        position[0] = origX;
        position[1] = origY;
        for (int i = 0; i < 2; i++) 
            relativePosition[i] = (float)position[i] / canvasDims[i];
        originalAreaPosition = areaPosition = AreaPosition.ABSOLUTE;
        
        if (content.transformable) {
            topBarButtons = new Button[] {
                new Button(REMOVE, 1) {
                    @Override
                    void action()
                    {
                        removing = true;
                    }
                },
                new Button(MIRROR, 2.5f) {
                    @Override
                    void action()
                    {
                        mirror = !mirror;
                    }
                },
                
                new Button(ROTATE, 3.5f) {
                    @Override
                    void action()
                    {
                        nRot = (nRot + 1) % 4;
                    }
                    public int getnRot()
                    {
                        return nRot;
                    }
                }
            };
            titleLimit = 3.5f;
        }
        else {
            topBarButtons = new Button[] {
                new Button(REMOVE, 1) {
                    @Override
                    void action()
                    {
                        removing = true;
                    }
                }
            };
            titleLimit = 1;
        }
        canBeBanner = false;
        content.setWindow(this);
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
             setRelativeDims();
    }
    
    public void reset()
    {
        setRelativeDims();
        System.arraycopy(params.getRelativeOffset(),   0, relativeOffset,   0, 2);
        areaPosition = originalAreaPosition;
        updateFromCanvasDims();
        originalPosition = originalSize = true;
    }
    
    protected void updateFromCanvasDims()
    {
        for (int i = 0; i < 2; i++) 
            areaDims[i] = (int)(relativeAreaDims[i] * canvasDims[i]);
        if (areaPosition == AreaPosition.AT_POINT) 
            for (int i = 0; i < 2; i++) {
                offset[i] =   (int)(relativeOffset[i] * canvasDims[i]);
                position[i] = point[i] + offset[i];
                relativePosition[i] = (float)position[i] / canvasDims[i];
            }
        else 
            for (int i = 0; i < 2; i++) {
                position[i] = (int)(relativePosition[i] * canvasDims[i]);
                offset[i] = position[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
    }
    
    protected void updateFromOrig()
    {
        if (areaPosition == AreaPosition.AT_POINT) 
            for (int i = 0; i < 2; i++) {
                offset[i] = position[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
        for (int i = 0; i < 2; i++) 
            relativePosition[i] = (float)position[i] / canvasDims[i];
        originalPosition = false;
    }
    
    protected void updateFromPoint()
    {
        if (areaPosition == AreaPosition.AT_POINT) 
            for (int i = 0; i < 2; i++) {
                position[i] = point[i] + offset[i];
                relativePosition[i] = (float)position[i] / canvasDims[i];
            }
        else
            for (int i = 0; i < 2; i++) {
                offset[i] = position[i] - point[i];
                relativeOffset[i] = (float)offset[i] / canvasDims[i];
            }
    }

    public MultiWindows getParent()
    {
        return parent;
    }

    public Content getContent()
    {
        return content;
    }

    public int[] getPosition()
    {
        return position;
    }
    
    public boolean isBanner()
    {
        return canBeBanner && params.isBanners();
    }

    public GlobalSubwindowsParams getGlobalParams()
    {
        return globalParams;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public int getnRot()
    {
        return nRot;
    }
    
    protected static AlphaComposite makeComposite(float alpha)
    {
        return (AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    }
    
    protected void drawWindow()
    {
        barHeight = params.getTopBarHeight();
        
        int px = position[0];
        int py = position[1];
        Composite originalComposite = gr.getComposite();
        
        if (params.isFillArea()) {
            gr.setColor(params.getBgrColor());
            gr.fillRect(px, py, effectiveContentWidth, effectiveContentHeight);
        }
        // top bar
        if (params.isDrawTopBar()) {
            int d = params.isDrawFrame() ? (int)(params.getLineWidth() / 2) : 0;
            gr.setPaint(new GradientPaint(0, py - barHeight, status.getBaseColor(),
                                          0, py,             status.getGradientColor()));
            gr.setComposite(makeComposite((1 + params.getBgrOpacity()) / 2));
            gr.fillRect(px - d, py - barHeight - d, effectiveContentWidth + 2 * d, barHeight);
            gr.setPaint(params.getOpaqueBgrColor());
            
            for (Button topBarButton : topBarButtons)
                topBarButton.draw(gr);
            // window title
            if (title != null && !title.isEmpty()) {
                gr.setClip(px, py - barHeight, (int)(effectiveContentWidth - titleLimit * barHeight), barHeight);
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
            float cx = px + .5f * effectiveContentWidth;
            float cy = py + .5f * effectiveContentHeight;
            float rx = .5f * effectiveContentWidth /  Math.abs(point[0] - cx);
            float ry = .5f * effectiveContentHeight / Math.abs(point[1] - cy);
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

    public boolean shouldDisplayTooltip(int ix, int iy)
    {
        return content.resting(ix - position[0], iy - position[1]);
    }

    public boolean topBarClicked(MouseEvent e)
    {
        int ix = e.getX() - position[0];
        int iy = e.getY() - position[1];
        int rightEdge = effectiveContentWidth;
        if (iy < -barHeight || iy > 0 || ix < 0 || ix > rightEdge)      // y coordinate outside of the title bar
            return false;
        status = Status.ACTIVE;
        for (Button topBarButton : topBarButtons) 
            if (topBarButton.click(ix, iy)) {
                switch (nRot) {
                case 0:
                    content.setTransform(mirror ? Transforms.ROT_1_SWITCH : Transforms.ROT_0);
                    break;
                case 1:
                    content.setTransform(mirror ? Transforms.ROT_0_SWITCH : Transforms.ROT_1);
                    break;
                case 2:
                    content.setTransform(mirror ? Transforms.ROT_3_SWITCH : Transforms.ROT_2);
                    break;
                case 3:
                    content.setTransform(mirror ? Transforms.ROT_2_SWITCH : Transforms.ROT_3);
                    break;
                }
                parent.refreshView();
                return true;
            }
        if (ix >= 0 && ix < rightEdge - 3 * params.getTopBarHeight()) { // title area clicked
            JFrame titleModFrame = new JFrame();
            JTextField titleField = new JTextField(title);
            titleField.addActionListener(evt -> {
                title = titleField.getText();
                titleModFrame.dispose();
            });
            titleField.addMouseListener(new MouseListener()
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
            });
            titleField.setFont(new Font(Font.DIALOG,0, 16));
            titleModFrame.setUndecorated(true);
            titleModFrame.setBounds(e.getXOnScreen(), e.getYOnScreen(), 300, 25);
            titleModFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            titleModFrame.getContentPane().add(titleField);
            titleModFrame.setVisible(true);
            return true;
        }
        
        return true;
    }
    
    private void storePosition()
    {
        System.arraycopy(position, 0, preDragPosition, 0, 2);
        System.arraycopy(offset,   0, preDragOffset,   0, 2);
    }
    
    public boolean topBarPressed(int[] p)
    {
        boolean pr =  position[0] < p[0] && p[0] < position[0] + effectiveContentWidth - 3 * params.getTopBarHeight() &&
                      position[1]  - params.getTopBarHeight() < p[1] && p[1] < position[1];
        if (pr)  {
            dragging = true;
            storePosition();
            status = Status.ACTIVE;
        }
        return pr;
    }
    
    public boolean lowerLeftCornerPressed(int[] p)
    {
        boolean pr =  !content.rigid &&
                      position[0] <= p[0]                               && p[0] <= position[0] + 10 &&
                      position[1] + effectiveContentHeight - 10 <= p[1] && p[1] <= position[1] + effectiveContentHeight;
        if (pr) {
            lowLeftDragResizing = true;
            storePosition();
            System.arraycopy(areaDims, 0, preDragAreaDims, 0, 2);
            status = Status.ACTIVE;
        }
        return pr;
    }
    
    public boolean lowerRightCornerPressed(int[] p)
    {
        boolean pr =  !content.rigid &&
                      position[0] + effectiveContentWidth  - 10 <= p[0] && p[0] <= position[0] + effectiveContentWidth &&
                      position[1] + effectiveContentHeight - 10 <= p[1] && p[1] <= position[1] + effectiveContentHeight;
        if (pr) {
            System.arraycopy(areaDims, 0, preDragAreaDims, 0, 2);
            lowRightDragResizing = true;
            status = Status.ACTIVE;
        }
        return pr;
    }
    
    public void mouseReleased(int ix, int iy)
    {
        dragging = lowLeftDragResizing = lowRightDragResizing = false;
    }
    
    public void setDrag(int[] drag)
    {
        this.drag = drag;
        if (dragging) {
            for (int i = 0; i < 2; i++) {
                position[i] = preDragPosition[i] + drag[i];
                relativePosition[i] = (float)position[i] / canvasDims[i];
                offset[i]   = preDragOffset[i] + drag[i];
                relativeOffset[i] =   (float)offset[i] / canvasDims[i];
            }
            originalPosition = false;
        }
        else if (lowLeftDragResizing){
            areaDims[0] = preDragAreaDims[0] - drag[0];
            areaDims[1] = preDragAreaDims[1] + drag[1];
            position[0] = preDragPosition[0] + drag[0];
            offset[0]   = preDragOffset[0]   + drag[0];
            for (int i = 0; i < 2; i++) {
                relativeAreaDims[i] = (float)areaDims[i] / canvasDims[i];
                relativePosition[i] = (float)position[i] / canvasDims[i];
                relativeOffset[i] =   (float)offset[i]   / canvasDims[i];
            }
            originalSize = false;
            originalPosition = false;
        }
        else if (lowRightDragResizing) {
            for (int i = 0; i < 2; i++) {
                areaDims[i] = preDragAreaDims[i] + drag[i];
                relativeAreaDims[i] = (float)areaDims[i] / canvasDims[i];
            }
            originalSize = false;
        }
    }
    
    public void prepare3DLocation(LocalToWindow ltw)
    {
        depth = 
            areaPosition == AreaPosition.AT_POINT && !content.popup.valid ? 
            ltw.transformPt(point3d, point) : 10000;
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {
        this.gr = gr;
        gr.setFont(new Font(Font.MONOSPACED, params.getFontHeight(), Font.PLAIN));
        canvasDims[0] = w;
        canvasDims[1] = h;
        if (originalSize) 
            setRelativeDims();
        if (!lowLeftDragResizing && !lowRightDragResizing)
            for (int i = 0; i < 2; i++) 
                areaDims[i] = (int)(relativeAreaDims[i] * canvasDims[i]);
        if (areaPosition == AreaPosition.AT_POINT) {
            if (originalPosition) 
                for (int i = 0; i < 2; i++) 
                    relativeOffset[i] = params.getRelativeOffset()[i] * relativeAreaDims[i];
            if (!dragging)
                for (int i = 0; i < 2; i++) {
                    offset[i] =   (int)(relativeOffset[i] * canvasDims[i]);
                    position[i] = point[i] + offset[i];
                }
        }
        else if (!dragging)
           for (int i = 0; i < 2; i++) 
               position[i] = (int)(relativePosition[i] * canvasDims[i]);
        
        content.updateWH();
        content.prepare(gr);
        effectiveContentWidth =  content.getWidth();
        effectiveContentHeight = content.getHeight();
        if (areaPosition == AreaPosition.ABSOLUTE) {
            if (position[0] < 0) {
                position[0] = params.getWindowWidth() + position[0] - areaDims[0];
                relativePosition[0] = (float)position[0] / params.getWindowWidth();
            }
            if (position[1] < 0)  {
                position[1] = params.getWindowHeight()+ position[1] - areaDims[1];
                relativePosition[1] = (float)position[0] / params.getWindowHeight();
            }
        }
        drawWindow();
        AffineTransform origTr = gr.getTransform();
        Font origFt = gr.getFont();
        if (!isBanner())
            gr.setTransform(AffineTransform.getTranslateInstance(position[0], position[1]));
        content.draw2D(gr, ltw, areaDims[0], areaDims[1]);
        gr.setTransform(origTr);
        gr.setFont(origFt);
        if (params.isDrawFrame()) {
            gr.setColor(status.getBaseColor());
            gr.setStroke(new BasicStroke(params.getLineWidth()));
            gr.drawRect(position[0], position[1], effectiveContentWidth, effectiveContentHeight);
            if (!content.rigid) {
                gr.setColor(ColorUtils.brighten(status.getBaseColor()));
                gr.setStroke(new BasicStroke(3 * params.getLineWidth()));
                int[] xPts = new int[] {position[0] + 1, 
                                        position[0] + 1, 
                                        position[0] + 10};
                int[] yPts = new int[] {position[1] + effectiveContentHeight - 10,
                                        position[1] + effectiveContentHeight - 1,
                                        position[1] + effectiveContentHeight - 1};
                gr.drawPolyline(xPts, yPts, 3);
                      xPts = new int[] {position[0] + effectiveContentWidth - 1, 
                                        position[0] + effectiveContentWidth - 1, 
                                        position[0] + effectiveContentWidth - 10};
                      yPts = new int[] {position[1] + effectiveContentHeight - 10,
                                        position[1] + effectiveContentHeight - 1,
                                        position[1] + effectiveContentHeight - 1};
                gr.drawPolyline(xPts, yPts, 3);
                gr.setStroke(new BasicStroke(params.getLineWidth()));
            }
        }
    }
    
    public OpenBranchGroup createBanner(LocalToWindow ltw)
    {
        float k = 1000f / Math.min(effectiveContentWidth, effectiveContentHeight);
        int effW = (int)(k * effectiveContentWidth);
        int effH = (int)(k * effectiveContentHeight);
        content.setWH(effW, effH);
        content.setSubScale(k);
        BufferedImage bannerImage = new BufferedImage(content.getWidth(), content.getHeight(), TYPE_INT_ARGB);
        float h = parent.radius() * params.getRelativeSize() / 2;
        float w = (h * content.getWidth()) / content.getHeight();
        Graphics2D bangr = bannerImage.createGraphics();
        bangr.setFont(new Font(Font.MONOSPACED, params.getBannerFontHeight(), Font.PLAIN));
        content.prepare(bangr);
    
        content.setSubScale(k);
        if (params.isFillArea()) {
            bangr.setColor(params.getBgrColor());
            bangr.fillRect(0, 0, effW, effH);
        }
        
        if (params.isDrawFrame()) {
            float lw = params.getLineWidth();
            int ilw = (int)(lw + .5);
            bangr.setColor(params.getFgrColor());
            bangr.setStroke(new BasicStroke(2 * lw));
            bangr.drawRect(ilw, ilw, effW - 2 * ilw, effH - 2 * ilw);
        }
          
        bangr.setStroke(new BasicStroke(params.getLineWidth()));
        content.draw2d(bangr, ltw, (int)(k * areaDims[0]), (int)(k * areaDims[1]));
        content.setSubScale(1);
        
        
        GeometryArray quad = new QuadArray(4, GeometryArray.COORDINATES |
                                              GeometryArray.TEXTURE_COORDINATE_2);
        quad.setCoordinates(0, new float[]{point3d[0] - w / 2, point3d[1],     point3d[2] + h / 8,
                                           point3d[0] + w / 2, point3d[1],     point3d[2] + h / 8,
                                           point3d[0] + w / 2, point3d[1] + h, point3d[2] + h / 8,
                                           point3d[0] - w / 2, point3d[1] + h, point3d[2] + h / 8});
        quad.setTextureCoordinates(0, new float[]{0,0,1,0,1,1,0,1});
        Appearance app = new Appearance();
        app.setPolygonAttributes(new PolygonAttributes(PolygonAttributes.POLYGON_FILL, 
                                                       PolygonAttributes.CULL_NONE, 0));
        app.setTransparencyAttributes(new OpenTransparencyAttributes(TransparencyAttributes.NICEST, .1f));
        app.setTexture(new TextureLoader(bannerImage).getTexture());
        Shape3D qshape = new Shape3D(quad, app);
        TransformGroup subTg = new TransformGroup();
        subTg.setCapability(TransformGroup.ALLOW_TRANSFORM_WRITE);
        subTg.addChild(qshape);
        Billboard billboard = new Billboard(subTg,ROTATE_ABOUT_POINT, new Point3f(point3d));
        billboard.setSchedulingBounds(new BoundingSphere(new Point3d(point3d[0], point3d[1], point3d[2]), 1000.0));
        subTg.addChild(billboard);
        OpenBranchGroup qgr = new OpenBranchGroup();
        qgr.addChild(subTg);
        content.setSubScale(1);
        return qgr;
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
