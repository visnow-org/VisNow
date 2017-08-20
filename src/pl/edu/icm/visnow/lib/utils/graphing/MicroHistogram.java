//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.graphing;

import java.awt.BasicStroke;
import java.awt.Color;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.visnow.geometries.objects.GeometryObject;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.gui.components.TransientInfoFrame;

/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class MicroHistogram  extends GeometryObject {

    protected J3DGraphics2D gr = null;
    protected int width, height;
    protected float relativeSize = .05f;

    protected float x, y, z;
    protected int origX, origY;
    
    protected float[] values;
    protected float vMax = 0;
    protected int lastIX = -1, lastIY = -1;
    protected Color backgroundColor = Color.BLACK;
    protected Color[] colors;
    
    public MicroHistogram(float relativeSize)
    {
        super();
        this.relativeSize = relativeSize;
    }
    
    public MicroHistogram(int width, int height, float[] values) {
        super();
        this.width = width;
        this.height = height;
        setValues(values);
    }
    
    public final void setOrig(float x, float y, float z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    public final void setGlyphSize(float relativeSize)
    {
        this.relativeSize = relativeSize;
    }
    
    public void showTooltip(int ix, int iy, int scrX, int scrY)
    {
        if (ix < origX || ix > origX + width ||
            iy < origY - height || iy > origY ||
            ix == lastIX && iy == lastIY)
            return;
        lastIX = ix;
        lastIY = iy;
        StringBuilder strB = new StringBuilder("<html><p>");
        for (int i = 0; i < values.length; i++) {
            strB.append(String.format("  %6.4f  <p>", values[i]));
        }
        strB.append("<p></html>");
        new TransientInfoFrame().show(ix, iy, 200, 3 + values.length, strB.toString());
    }
    
    public final void setRange(float vMax)
    {
        this.vMax = vMax;
    }


    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int w, int h)
    {   
        if (this.getRenderingWindow() == null || gr == null || 
            values == null || values.length < 1 ||
            relativeSize == 0)
            return;
        int windowSize = Math.min(getCurrentViewer().getHeight(),
                                  getCurrentViewer().getWidth());
        width = height = (int)(relativeSize * windowSize);
        int[] wCoords = new int[2];
        ltw.transformPt(new float[]{x, y, z}, wCoords);
        origX = wCoords[0];
        origY = wCoords[1];
        gr.setStroke(new BasicStroke(1));
        gr.setColor(Color.WHITE);
        gr.drawRect(origX - 1, origY - height - 2, width + 2, height + 3);
        float[] colCmp = new float[4];
        backgroundColor.getComponents(colCmp);
        gr.setColor(new Color(colCmp[0], colCmp[1], colCmp[2], .5f));
        gr.fillRect(origX, origY - height, width, height);
        float dx =(width - 1f) / values.length;
        gr.setStroke(new BasicStroke(dx));
        float dy = (height - 2) / vMax;
        float u = 1 + origX + dx / 2;
        for (int i = 0; i < values.length; i++, u += dx) {
            gr.setColor(colors[i]);
            gr.drawLine((int)u, origY - 2, (int)u, origY - 2 -(int)(dy * values[i]));
        }
        gr.setStroke(new BasicStroke(1));
    }

    public final void setBackgroundColor(Color backgroundColor)
    {
        this.backgroundColor = backgroundColor;
    }
    
    public final void setValues(float[] values)
    {
        this.values = values;
        if (vMax <= 0)
            for (int i = 0; i < values.length; i++)
                if (values[i] > vMax) vMax = values[i];
        colors = new Color[values.length];
        for (int i = 0; i < values.length; i++) {
            float t = (4 * i) / (float)values.length;
            int k = (int)t;
            t -= k;
            switch (k)
            {
                case 0:
                    colors[i] = new Color(0, t, 1, .8f);
                    break;
                case 1:
                    colors[i] = new Color(0, 1, 1 - t, .8f);
                    break;
                case 2:
                    colors[i] = new Color(t, 1, 0, .8f);
                    break;
                default:
                    colors[i] = new Color(1, 1 - t, 0, .8f);
                    break;
            }
        }
    }
}    
