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

package org.visnow.vn.geometries.viewer3d.subwindows;

import org.visnow.vn.geometries.parameters.SubwindowsParams;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public class ImageContent extends Content
{
    
    protected BufferedImage image;
    protected float xExt = 1, yExt = 1;
    protected String unit = "";
    protected boolean drawScaleBar = false;
    
    
    public ImageContent(SubwindowsParams windowParams, Transforms transform, BufferedImage image,
                                         float xExt, float yExt, String unit)
    {
        super(windowParams, true, transform, false);
        setImage(image);
        this.xExt = xExt;
        this.yExt = yExt;
        this.unit = unit;
        drawScaleBar = true;
    } 
    
    public ImageContent(SubwindowsParams windowParams, Transforms transform, BufferedImage image)
    {
        super(windowParams, true, transform, false);
        setImage(image);
    }   
    
    public ImageContent(SubwindowsParams windowParams, BufferedImage image,
                                         float xExt, float yExt, String unit)
    {
        this(windowParams, Transforms.ROT_0, image, xExt, yExt, unit);
    }

    public ImageContent(SubwindowsParams windowParams, 
                                         float xExt, float yExt, String unit)
    {
        this(windowParams, Transforms.ROT_0, null, xExt, yExt, unit);
    }

    public BufferedImage getImage()
    {
        return image;
    }

    public final void setImage(BufferedImage image)
    {
        if (image == null)
            return;
        this.image = image;
        setAspect((float)image.getWidth() / image.getHeight());
        updateDims();
    }

    public final void updateImage(BufferedImage image)
    {
        if (image == null)
            return;
        this.image = image;
    }
    
    
    @Override
    public void draw2d(Graphics2D gr, LocalToWindow ltw, int w, int h)
    {
        setScale(getTransform().reverse ? 
                (float)Math.min((double)height/image.getWidth(), (double)width/image.getHeight()) :
                (float)Math.min((double)width/image.getWidth(),  (double)height/image.getHeight()));
        fontHeight = window.isBanner()? params.getBannerFontHeight() : params.getFontHeight();
        gr.setFont(new Font(Font.DIALOG_INPUT, Font.BOLD, fontHeight));
        gr.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,params.getBgrOpacity()));
        if (image != null)
            gr.drawImage(image, currentTransform, null);
        // l is a vertical and horizontal axis
        float[] l = new float[] {image.getWidth(), image.getHeight(), 
                                 0,                image.getHeight(),
                                 0,                0};
        float[] trl = new float[l.length];
        currentTransform.transform(l, 0, trl, 0, 3);
        gr.setColor(Color.RED);
        gr.setStroke(new BasicStroke(3));
        gr.drawLine((int)trl[0], (int)trl[1], (int)trl[2], (int)trl[3]);
        gr.setColor(Color.BLUE);
        gr.drawLine((int)trl[4], (int)trl[5], (int)trl[2], (int)trl[3]);
        gr.setColor(params.getFgrColor());
        gr.setStroke(new BasicStroke(1));
        
        if (drawScaleBar) {
            int s = (int)(Math.floor(Math.log10(.5 * xExt)));
            double sc = Math.pow(10, s);
            double barLength = sc * width / xExt;
            gr.setColor(Color.GREEN);
            gr.setStroke(new BasicStroke(3));
            int lx = (int)(.03 * width);
            int ux = (int)(.03 * width + barLength);
            int y =  (int)(.97 * height);
            gr.drawLine(lx, y,     ux, y);
            gr.drawLine(lx, y - 5, lx, y + 5);
            gr.drawLine(ux, y - 5, ux, y + 5);
            String sString = s > 0 ? 
                             String.format("%2.0f", sc) : 
                             String.format("%" + (-s + 1) + "." + (-s) + "f ", sc);
            int sw = gr.getFontMetrics().stringWidth(sString + unit);
            gr.drawString((sString + unit), (lx + ux - sw) / 2, y - 5);
        }
        
    }
    
    
    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {
        draw2d(gr, ltw, w, h);
        if (popup.valid) {
            drawPopUp(gr);
        }
    }

    @Override
    public void drawPopUp(J3DGraphics2D gr)
    {
        Color c = window.gr.getColor();
        gr.setColor(window.params.getBgrColor());
        int w = gr.getFontMetrics().stringWidth(popup.s)+ 6;
        int h = gr.getFont().getSize() + 6;
        gr.fillRect(popup.ix, popup.iy - h + 3, w, h);
        gr.setColor(window.params.getFgrColor());
        gr.drawString(popup.s, popup.ix + 3, popup.iy);
        gr.setColor(c);
    }
    
    @Override
    protected boolean resting(int ix, int iy)
    { 
        if (ix >= 0 && ix <= width && iy >= 0 && iy <= height) {
            float[] p = new float[] {ix, iy};
            float[] q = new float[2];
            currentInverseTransform.transform(p, 0, q, 0, 1);
            int c = 0;
            try {
                c = image.getRGB((int)q[0], (int)q[1]);
            } catch (Exception e) {
            }
            popup = new Popup(true, ix, iy, 
                              String.format("[%d,%d,%d]",(c >> 16) & 0xff,(c >> 8) & 0xff, c & 0xff));
            window.parent.refreshView();
            return true;
        }
        else
            popup = new Popup(false, 0, 0, "");
        return false;
    }
}
