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


package org.visnow.vn.lib.utils.slicing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import org.jogamp.java3d.J3DGraphics2D;
import org.jogamp.vecmath.Color3f;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.vn.geometries.parameters.DataMappingParams;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import static org.visnow.vn.geometries.utils.ColorMapper.map;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.viewer3d.subwindows.ImageContent;
import org.visnow.vn.lib.utils.interpolation.FieldPosition;

/**
 *
 * @author know
 */
public class SliceContent extends ImageContent
{
    
    protected RegularField sliceField;
    protected float[][] sliceAffine;
    protected DataMappingParams dataMappingParams;
    protected SliceDisplay slice;
    protected float[] sliceCorners3D;
    int[] dims;
    
    
    public SliceContent(SliceDisplay slice, SubwindowsParams windowParams)
    {
        super(windowParams, slice.getxExt(), slice.getyExt(), "");
        this.dataMappingParams = slice.getDataMappingParams();
        this.slice =  slice;
        sliceField =  slice.getSliceField();
        sliceCorners3D = slice.getCornerCoords();
        sliceAffine = new float[4][3];
        dims = sliceField.getDims();
        for (int i = 0; i < 3; i++) {
            sliceAffine[3][i] = sliceCorners3D[i];
            sliceAffine[0][i] = (sliceCorners3D[i + 3] - sliceCorners3D[i]) / dims[0];
            sliceAffine[1][i] = (sliceCorners3D[i + 6] - sliceCorners3D[i]) / dims[1];
            sliceAffine[2][i] = 0;
        }
        updateImage();
    }

    public final void updateImage()
    {
        FieldPosition[] sliceImageInterpolationData = slice.getSliceImageInterpolationData();
        byte[] mask = new byte[dims[0] * dims[1]];
        for (int i = 0; i < mask.length; i++)
            mask[i] = sliceImageInterpolationData[i] != null ? (byte)1 : (byte)0;
        int[] buffer = map(sliceField, dataMappingParams, new Color3f(0, 0, 0), null,
                           false, dims[0], dims[1]);
        
        int[] t = new int[dims[0]];
        if (buffer ==  null)
            return;
        for (int i = 0; i < dims[1] / 2; i++) {                 //image inversion in y coordinate                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       
            System.arraycopy(buffer,                   i * dims[0], 
                             t,                                    0, dims[0]);
            System.arraycopy(buffer, (dims[1] - 1 - i) * dims[0], 
                             buffer,                   i * dims[0], dims[0]);
            System.arraycopy(t,                                   0, 
                             buffer, (dims[1] - 1 - i) * dims[0], dims[0]);
        }

        image = new BufferedImage(dims[0], dims[1], BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, dims[0], dims[1], buffer, 0, dims[0]);
        setImage(image);
    }
    
    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {
        this.ltw = ltw;
        super.draw2D(gr, ltw, w, h);
    }
    
    @Override
    public void drawPopUp(J3DGraphics2D gr)
    {
        if (sliceField == null || popup.ix  < 0 || popup.ix > width || popup.iy < 0 || popup.iy > height) 
            return;
        Shape clip = gr.getClip();
        int rowH = params.getFontHeight() + 3;
        int maxWidth = 0;
        int maxNameL = 0;
        int popHeight = 6 + rowH;
        for (DataArray component : sliceField.getComponents()) {
            if (!component.isNumeric() && component.getType() != DataArrayType.FIELD_DATA_STRING)
                continue;
            int l  = Math.min(20, component.getName().length());
            if (l > maxNameL)
                maxNameL = l;
            unit = component.getUnit();
            if (!(unit == null) && !unit.isEmpty() && !unit.equals("1"))
                l += unit.length() + 1;
            int vlen = component.getVectorLength();
            if (vlen == 1)
                l += 12;
            else
                l += 4 + vlen * 13;
            StringBuilder rb = new StringBuilder();
            for (int i = 0; i < l; i++) 
                rb.append('#');
            l = gr.getFontMetrics().stringWidth(rb.toString() + 6);
            if (maxWidth < l)
                maxWidth = l;
            popHeight += rowH;
        }
        
        float[] pt = new float[2];
        
        currentInverseTransform.transform(new float[] {popup.ix, popup.iy}, 0, pt, 0, 1);
        pt[1] = dims[1] - 1 - pt[1];
        int x = Math.min(dims[0] - 1, Math.max(0, (int)(Math.round(pt[0]))));
        int y = Math.min(dims[1] - 1, Math.max(0, (int)(Math.round(pt[1]))));
        
        if (sliceField.hasMask() && 
           !sliceField.getCurrentMask().getBoolean(y * dims[0] + x))
            return;
        float[] p = new float[3];
        for (int i = 0; i < p.length; i++) 
            p[i] = sliceAffine[3][i] + (pt[0] * sliceAffine[0][i]) + (pt[1] * sliceAffine[1][i]) ;
        int posY = popup.iy + rowH;
        gr.setClip(null);
        gr.setColor(params.getBgrColor());
        gr.fillRect(popup.ix + 1, popup.iy, maxWidth + 8, popHeight);
        gr.setColor(params.getFgrColor());
        gr.setStroke(new BasicStroke(1));
        gr.drawRect(popup.ix + 1, popup.iy, maxWidth + 8, popHeight);
        gr.setStroke(new BasicStroke(2));
        gr.drawString(String.format("at point [%8.3f %8.3f %8.3f]", p[0], p[1], p[2]), popup.ix + 5, posY);
        
        for (DataArray component : sliceField.getComponents()) {
            if (!component.isNumeric() && component.getType() != DataArrayType.FIELD_DATA_STRING)
                continue;
            StringBuilder rb = new StringBuilder(String.format("%" + maxNameL + "s ", component.getName()));
            float[] v = component.getFloatElement(y * dims[0] + x);
            if (component.getVectorLength() == 1)
                rb.append(String.format("%10.3f ", v[0]));
            else {
                rb.append("[");
                for (int i = 0; i < v.length; i++)
                    rb.append(String.format("%10.3f ", v[i]));
                
                rb.append("] ");
            }
            unit = component.getUnit();
            if (!(unit == null) && !unit.isEmpty() && !unit.equals("1"))
                rb.append(unit);
            posY += rowH;
            gr.drawString(rb.toString(), popup.ix + 5, posY);
        }
        AffineTransform tr = new AffineTransform(gr.getTransform());
        gr.setTransform(new AffineTransform());
        int[] p2 = new int[2];
        ltw.transformPt(p, p2);
        gr.setColor(Color.GREEN);
        gr.setStroke(new BasicStroke(2));
        gr.drawLine(p2[0] - 5,  p2[1], p2[0] + 5, p2[1]);
        gr.drawLine(p2[0],  p2[1] - 5, p2[0], p2[1] + 5);
        gr.drawLine(p2[0],  p2[1], popup.ix + window.getPosition()[0], popup.iy + window.getPosition()[1]);
        
        gr.setColor(params.getFgrColor());
        gr.setTransform(tr);
        gr.setClip(clip);
    }
    
}
