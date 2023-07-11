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

import java.awt.Color;
import java.awt.FontMetrics;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public class DefaultSubWindowContent extends SubWindowContent
{
    public enum TextPosition {TOP, LEFT, BOTTOM, RIGHT};
    
    private String[] text = {};
    private TextPosition textPos = TextPosition.BOTTOM;

    /**
     * standard generator leaving the text field empty
     * @param windowParams parameters holding font size, background and foreground colors and line width
     */
    public DefaultSubWindowContent(CanvasSubWindowParams windowParams)
    {
        super(windowParams);
    }
    /**
     * standard generator initializing the text field
     * @param windowParams parameters holding font size, background and foreground colors and line width
     * @param text 
     */
    public DefaultSubWindowContent(CanvasSubWindowParams windowParams, String[] text)
    {
        super(windowParams);
        this.text = text;
    }

    /**
     * generator initializing text and text position 
     * @param text 
     * @param textPos indicati
     * @param windowParams parameters holding font size, background and foreground colors and line widthng where the text will be located relatively to the graphic content
     */
    public DefaultSubWindowContent(CanvasSubWindowParams windowParams, String[] text, TextPosition textPos)
    {
        super(windowParams);
        this.text = text;
        this.textPos = textPos;
    }

    public String[] getText()
    {
        return text;
    }

    public void setText(String[] text)
    {
        this.text = text;
    }
    
    
    /**
     * This method will be called by the CanvasSubwindow drawing
     * @param gr      graphic context
     * @param ltw     local to window coordinate transform
     * @param width   subwindow width
     * @param height  subwindow height
     */
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        int imageSize = Math.min(width, height);
        int ix = (width  - imageSize) / 2;
        int iy = (height - imageSize) / 2;
        gr.setColor(Color.BLUE);
        gr.fillOval(0, 0, width / 2, height / 2);
    }
    
    /**
     * called when mouse rests over subwindow content area - usually a tooltip displaying some numerical values
     * @param gr      graphic context
     * @param orig
     * @param width   subwindow width
     * @param height  subwindow height
     * @param ix      x position in the subwindow content areawindow
     * @param iy      y position in the subwindow content areawindow
     */
    @Override
    public void drawPopUp(J3DGraphics2D gr, int[] orig, int width, int height, int ix, int iy)
    {
        if (ix - orig[0] >= 0 && ix < orig[0] + width &&
            iy - orig[1] >= 0 && iy < orig[1] + height)
            gr.drawString("VN canvas subwindow " + (ix - orig[0]) + " "  + (iy - orig[1]), ix, iy);
    }
    
    public void drawText(J3DGraphics2D gr, int width, int height)
    {
        if (text == null || text.length == 0)
            return;
        int ix = 0, iy = 0;
        int lineHeight = (int)(1.2 * gr.getFont().getSize());
        int maxLineLength = 0;
        FontMetrics fm = gr.getFontMetrics();
        for (String s : text) 
            if (fm.stringWidth(s) > maxLineLength)
                maxLineLength = fm.stringWidth(s);
        maxLineLength += 6;
        switch (textPos) {
        case TOP:
        case LEFT:
            break;
        case BOTTOM:
            iy = height - text.length * lineHeight;
            break;
        case RIGHT:
            ix = width - maxLineLength;
        }
        for (int i = 0; i < text.length; i++) 
            gr.drawString(text[i], ix, iy + i * lineHeight);
    }
    
    
}
