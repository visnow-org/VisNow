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
package pl.edu.icm.visnow.lib.utils.painting;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import pl.edu.icm.visnow.lib.utils.ImageUtils;

/**
 * @author Bartosz Borucki (babor@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Brush extends PaintingDevice
{

//    protected BufferedImage outImg;
    public static final int BRUSH_ROUND = 1;
    public static final int BRUSH_SQUARE = 2;

    private int type = BRUSH_ROUND;
    private int size = 9;

    public Brush()
    {
        ui = new BrushUI();
    }

    public Brush(int type, int size)
    {
        ui = new BrushUI();
        this.type = type;
//        this.size = size;
        this.size = size - 1;
    }

    public Brush(int type, int size, Color color, Color bgTranspColor, Color cursorColor)
    {
        ui = new BrushUI();
        this.type = type;
        this.size = size - 1;
        this.color = color;
        this.cursorColor = color;
        this.bgTransparencyColor = bgTranspColor;
    }

    @Override
    public BufferedImage onMouseClicked(int x, int y, int button, int nClicks, BufferedImage cursorLayer)
    {
//        firePaintingDeviceStateChanged();
        return null;
    }

    @Override
    public void onMousePressed(int x, int y, int button, BufferedImage cursorLayer)
    {
        outImg = new BufferedImage(cursorLayer.getWidth(), cursorLayer.getHeight(), BufferedImage.TYPE_INT_ARGB);
        paintBackground(outImg);
        if (button == MouseEvent.BUTTON1 && !isRubber) {
            paintOn(x, y, outImg, false);
            paintOn(x, y, cursorLayer, false);
        } else if (button == MouseEvent.BUTTON3 || isRubber) {
            paintOn(x, y, outImg, true);
            paintOn(x, y, cursorLayer, true);
        }
        firePaintingDeviceStateChanged();
        firePaintingDeviceRepaintNeeded();
    }

    @Override
    public BufferedImage onMouseReleased(int x, int y, int button, BufferedImage cursorLayer)
    {
        paintCursorOn(x, y, cursorLayer);
        firePaintingDeviceStateChanged();
        firePaintingDeviceRepaintNeeded();
        firePaintingDeviceDataProvicerOverlaysChanged();
        return outImg;
    }

    @Override
    public void onMouseDragged(int x, int y, int button, BufferedImage cursorLayer)
    {
        if (button == MouseEvent.BUTTON1 && !isRubber) {
            paintOn(x, y, outImg, false);
            paintOn(x, y, cursorLayer, false);
        } else if (button == MouseEvent.BUTTON3 || isRubber) {
            paintOn(x, y, outImg, true);
            paintOn(x, y, cursorLayer, true);
        }
//        firePaintingDeviceStateChanged();
    }

    @Override
    public void onMouseMoved(int x, int y, BufferedImage cursorLayer)
    {
        paintCursorOn(x, y, cursorLayer);
//        firePaintingDeviceStateChanged();
        firePaintingDeviceRepaintNeeded();
    }

    @Override
    protected void paintOn(int x, int y, BufferedImage layer, boolean inverse)
    {
        if (layer == null)
            return;
        Graphics2D g = (Graphics2D) layer.getGraphics();
        Color oldColor = g.getColor();

        int relx, rely;
        relx = x - (int) Math.floor((float) size / 2.0f);
        rely = y - (int) Math.floor((float) size / 2.0f);

        if (inverse) {
            g.setColor(Color.BLACK);
        } else {
            g.setColor(color);
        }
        switch (type) {
            case BRUSH_ROUND:
                g.fillOval(relx, rely, size, size);
                g.drawOval(relx, rely, size, size);
                break;
            case BRUSH_SQUARE:
                g.fillRect(relx, rely, size, size);
                g.drawRect(relx, rely, size, size);
                break;
        }
        g.setColor(oldColor);
        ImageUtils.makeTransparent(layer, getBgTransparencyColor());
    }

    @Override
    protected void paintCursorOn(int x, int y, BufferedImage layer)
    {
        if (layer == null)
            return;
        Graphics2D g = (Graphics2D) layer.getGraphics();
        Color oldColor = g.getColor();
//        AlphaComposite c = (AlphaComposite) g.getComposite();
//        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
//System.out.println("inBrush");

        g.setColor(getBgTransparencyColor());
        g.fillRect(0, 0, layer.getWidth(), layer.getHeight());
//        g.drawImage(layer, x, y, null);

        int relx, rely;
        relx = x - (int) Math.floor((float) size / 2.0f);
        rely = y - (int) Math.floor((float) size / 2.0f);

        g.setColor(cursorColor);
        switch (type) {
            case BRUSH_ROUND:
                g.drawOval(relx, rely, size, size);
                break;
            case BRUSH_SQUARE:
                g.drawRect(relx, rely, size, size);
                break;
        }
        g.setColor(oldColor);
        ImageUtils.makeTransparent(layer, getBgTransparencyColor());
//        g.setComposite(c);
    }

    public int getSize()
    {
        return size + 1;
    }

    public void setSize(int size)
    {
//        this.size = size;
        this.size = size - 1;
        firePaintingDeviceRepaintNeeded();
    }

    public int getType()
    {
        return type;
    }

    public void setType(int type)
    {
        this.type = type;
    }

}
