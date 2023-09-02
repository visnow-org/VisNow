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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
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
    protected float scale;
    
    public ImageContent(Params windowParams, Transforms transform, BufferedImage image)
    {
        super(windowParams, true, transform);
        setImage(image);
    }   
    
    public ImageContent(Params windowParams, BufferedImage image)
    {
        this(windowParams, Transforms.ROT_0, image);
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

    @Override
    public void drawPopUp(J3DGraphics2D gr, int width, int height, int ix, int iy)
    {
    }
    
    public class Popup
    {
        final boolean valid;
        final int ix, iy;
        final String s;

        public Popup(boolean valid, int ix, int iy, String s)
        {
            this.valid = valid;
            this.ix = ix;
            this.iy = iy;
            this.s = s;
        }
    }
    
    Popup popup = new Popup(false, 0, 0, "");

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {
        setScale(getTransform().reverse ? 
                (float)Math.min((double)height/image.getWidth(), (double)width/image.getHeight()) :
                (float)Math.min((double)width/image.getWidth(),  (double)height/image.getHeight()));
        gr.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,params.getBgrOpacity()));
        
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
        
        drawTransformWidgets(gr);
        if (popup.valid)
            drawPopUp(gr, popup);
    }

    public void drawPopUp(J3DGraphics2D gr, Popup popup)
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
