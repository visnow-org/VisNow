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
import java.awt.geom.AffineTransform;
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
    
    protected CanvasSubWindow window = null;

    public ImageContent(Params windowParams, Transforms transform, BufferedImage image)
    {
        super(windowParams, true, transform);
        width =  windowParams.areaWidth;
        height = windowParams.areaHeight;
        windowParams.addChangeListener(evt -> {
            width =  windowParams.areaWidth;
            height = windowParams.areaHeight;
        });
        this.transform = transform;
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
        aspect = (float)image.getWidth() / image.getHeight();
        updateDims();
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {
        float s = transform.reverse ? 
                  (float)Math.min((double)height/image.getWidth(), (double)width/image.getHeight()) :
                  (float)Math.min((double)width/image.getWidth(),  (double)height/image.getHeight());
        AffineTransform sc = transform.getTransform(s, width, height);
        gr.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,params.getBgrOpacity()));
        gr.drawImage(image, sc, null);
        drawTransformWidgets(gr);
    }

    @Override
    public void drawPopUp(J3DGraphics2D gr, int[] ints, int i, int i1, int i2, int i3)
    {

    }
        
}
