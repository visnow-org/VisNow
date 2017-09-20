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

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import pl.edu.icm.visnow.lib.utils.ImageUtils;

/**
 * @author Bartosz Borucki (babor@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Freehand extends PaintingDevice
{

//    protected BufferedImage outImg;
    Path2D.Float p;

    public Freehand()
    {
        ui = new FreehandUI();
        //cursor = new Cursor(Cursor.CROSSHAIR_CURSOR);
        cursor = Toolkit.getDefaultToolkit().createCustomCursor(
                new ImageIcon(getClass().getResource("/pl/edu/icm/visnow/lib/utils/painting/crayon.gif")).getImage(),
                new Point(0, 0),
                "Crayon");
    }

    public Freehand(Color color, Color bgTranspColor, Color cursorColor)
    {
        ui = new FreehandUI();
        //cursor = new Cursor(Cursor.CROSSHAIR_CURSOR);
        cursor = Toolkit.getDefaultToolkit().createCustomCursor(
                new ImageIcon(getClass().getResource("/pl/edu/icm/visnow/lib/utils/painting/crayon.gif")).getImage(),
                new Point(0, 0),
                "Crayon");
        this.color = color;
        this.cursorColor = color;
        this.bgTransparencyColor = bgTranspColor;
    }

    @Override
    public BufferedImage onMouseClicked(int x, int y, int button, int nClicks, BufferedImage cursorLayer)
    {
        return null;
    }

    @Override
    public void onMousePressed(int x, int y, int button, BufferedImage cursorLayer)
    {
        outImg = new BufferedImage(cursorLayer.getWidth(), cursorLayer.getHeight(), BufferedImage.TYPE_INT_ARGB);
        p = new Path2D.Float();
        p.moveTo(x, y);
        paintBackground(outImg);
        if (button == MouseEvent.BUTTON1 && !isRubber) {
            paintOn(x, y, outImg, false, false);
            paintOn(x, y, cursorLayer, false, false);
        } else if (button == MouseEvent.BUTTON3 || isRubber) {
            paintOn(x, y, outImg, true, false);
            paintOn(x, y, cursorLayer, true, false);
        }
//        firePaintingDeviceStateChanged();
        firePaintingDeviceRepaintNeeded();
    }

    @Override
    public BufferedImage onMouseReleased(int x, int y, int button, BufferedImage cursorLayer)
    {
        p.lineTo(x, y);
        p.closePath();
        if (button == MouseEvent.BUTTON1 && !isRubber) {
            paintOn(x, y, outImg, false, true);
        } else if (button == MouseEvent.BUTTON3 || isRubber) {
            paintOn(x, y, outImg, true, true);
        }
        paintBackground(cursorLayer);
        firePaintingDeviceStateChanged();
        firePaintingDeviceRepaintNeeded();
        firePaintingDeviceDataProvicerOverlaysChanged();
        return outImg;
    }

    @Override
    public void onMouseDragged(int x, int y, int button, BufferedImage cursorLayer)
    {
        p.lineTo(x, y);
        if (button == MouseEvent.BUTTON1 && !isRubber) {
            paintOn(x, y, outImg, false, false);
            paintOn(x, y, cursorLayer, false, false);
        } else if (button == MouseEvent.BUTTON3 || isRubber) {
            paintOn(x, y, outImg, true, false);
            paintOn(x, y, cursorLayer, true, false);
        }
        firePaintingDeviceRepaintNeeded();
//        firePaintingDeviceStateChanged();
    }

    @Override
    public void onMouseMoved(int x, int y, BufferedImage cursorLayer)
    {
    }

    protected void paintOn(int x, int y, BufferedImage layer, boolean inverse, boolean fill)
    {
        Graphics2D g = (Graphics2D) layer.getGraphics();
        Color oldColor = g.getColor();

        if (inverse) {
            g.setColor(Color.BLACK);
        } else {
            g.setColor(color);
        }

        g.draw(p);
        if (fill)
            g.fill(p);

        g.setColor(oldColor);
        ImageUtils.makeTransparent(layer, getBgTransparencyColor());
    }

    @Override
    protected void paintCursorOn(int x, int y, BufferedImage layer)
    {
    }

    @Override
    protected void paintOn(int x, int y, BufferedImage layer, boolean inverse)
    {
    }

}
