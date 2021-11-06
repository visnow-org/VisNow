//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
//</editor-fold>
package org.visnow.vn.geometries.textUtils;

import java.awt.Color;
import java.awt.Graphics2D;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.parameters.FontParams.Position;

/**
 *
 * @author know
 */
public class Banner2D
{
    /**
     *
     * @param gr            Graphics2D object displaying banner
     * @param windowWidth   width of the graphics window (in pixels)
     * @param windowHeight  height of the graphics window (in pixels)
     * @param x             reference x coordinate in window coordinates)
     * @param y             reference y coordinate in window coordinates)
     * @param contentWidth  width of the banner content
     * @param contentHeight height of the banner content
     * @param margin        margin of banner background around the banner content
     * @param fontParams    A FontParams object containing colors, position, decoration of the banner
     * @param forcedPos
     * @param lineWidth
     * @return an int[2] array of the position of content lower left corner
     */
    public static int[] drawBanner(Graphics2D gr, int windowWidth, int windowHeight,
                                   int x, int y,  int contentWidth, int contentHeight,
                                   int margin, FontParams fontParams, Position forcedPos,
                                   float lineWidth)
    {
        float stemLength = fontParams.getShift() * windowWidth / 100;
        int stemEndX = x, stemEndY = y;
        int bannerX = x, bannerY = x;
        int bannerWidth =  (int)(contentWidth + 2 * margin + 2 *lineWidth);
        int bannerHeight = (int)(contentHeight + 2 * margin + 2 *lineWidth);
        Position pos = forcedPos;
        if (pos == null)
            pos = fontParams.getPosition();
        switch(pos) {
            case AT_POINT:
                stemEndX = x;
                stemEndY = y;
                bannerX  = x - bannerWidth / 2;
                bannerY  = y;
                break;
            case N:
                stemEndX = x;
                stemEndY = y - (int)stemLength;
                bannerX  = x - bannerWidth / 2;
                bannerY  = y - (int)stemLength;
                break;
            case NE:
                int s = (int)(stemLength / Math.sqrt(2));
                bannerX  = stemEndX = x + s;
                bannerY  = stemEndY = y - s;
                break;
            case E:
                bannerX  = stemEndX = x + (int)stemLength;
                stemEndY = y;
                bannerY  = y + bannerHeight / 2;
                break;
            case SE:
                s = (int)(stemLength / Math.sqrt(2));
                bannerX  = stemEndX = x + s;
                stemEndY = y + s;
                bannerY  = stemEndY + bannerHeight;
                break;
            case S:
                stemEndX = x;
                bannerX  = x - bannerWidth / 2;
                stemEndY = y + (int)stemLength;
                bannerY  = stemEndY + bannerHeight;
                break;
            case SW:
                s = (int)(stemLength / Math.sqrt(2));
                stemEndX = x - s;
                bannerX  = stemEndX - bannerWidth;
                stemEndY = y + s;
                bannerY  = stemEndY + bannerHeight;
                break;
            case W:
                stemEndX = x - (int)stemLength;
                bannerX  = stemEndX - bannerWidth;
                stemEndY = y;
                bannerY  = stemEndY + bannerHeight / 2;
                break;
            case NW:
                s = (int)(stemLength / Math.sqrt(2));
                stemEndX = x - s;
                bannerX  = stemEndX - bannerWidth;
                stemEndY = y - s;
                bannerY  = stemEndY;
                break;
            case RADIAL:
                float s0 = stemLength * ((float)(x - windowWidth / 2) / windowWidth);
                float s1 = stemLength * ((float)(y - windowHeight / 2) / windowHeight);
                stemEndX = (int)(x + s0);
                stemEndY = (int)(y + s1);
                int radial = 0;
                if (s0 != 0 || s1 != 0) {
                    double arg = Math.atan2(s1, s0) / Math.PI;
                    radial = (int)(4 * arg + 8.5) % 8;
                }
                switch (radial) {
                    case 0:
                        bannerX  = stemEndX;
                        bannerY  = stemEndY + bannerHeight / 2;
                        break;
                    case 1:
                        bannerX  = stemEndX;
                        bannerY  = stemEndY + bannerHeight;
                        break;
                    case 2:
                        bannerX  = stemEndX - bannerWidth / 2;
                        bannerY  = stemEndY + bannerHeight;
                        break;
                    case 3:
                        bannerX  = stemEndX - bannerWidth;
                        bannerY  = stemEndY + bannerHeight;
                        break;
                    case 4:
                        bannerX  = stemEndX - bannerWidth;
                        bannerY  = stemEndY + bannerHeight / 2;
                        break;
                    case 5:
                        bannerX  = stemEndX - bannerWidth;
                        bannerY  = stemEndY;
                        break;
                    case 6:
                        bannerX  = stemEndX - bannerWidth / 2;
                        bannerY  = stemEndY;
                        break;
                    case 7:
                        bannerX  = stemEndX;
                        bannerY  = stemEndY;
                        break;
                }
        }

        float[] bc = new float[4];
        fontParams.getBgColor().getRGBComponents(bc);
        gr.setColor(new Color(bc[0], bc[1], bc[2], fontParams.getOpacity()));
        gr.fillRect(bannerX, bannerY - bannerHeight, bannerWidth, bannerHeight);
        gr.setColor(fontParams.getColor());
        switch (fontParams.getDecoration()) {
            case FRAME:
                gr.drawRect(bannerX,bannerY - bannerHeight, bannerWidth, bannerHeight);
                break;
        case EDGE:
            gr.drawLine(bannerX, bannerY, bannerX + contentWidth, bannerY);
            gr.drawLine(bannerX, bannerY, bannerX,                bannerY - bannerHeight);
            break;
        default:
        }
        gr.drawLine(x, y, stemEndX, stemEndY);
        return new int[] {bannerX + margin, bannerY - margin};
    }

    private Banner2D()
    {
    }

    public static final void main(String[] args)
    {
        double s = Math.PI / 16;
        for (int i = 0; i < 32; i++) {
            double s0 = Math.cos(i * s), s1=Math.sin(i * s);
            double arg = Math.atan2(s1, s0) / Math.PI;
            System.out.printf("%6.3f %6.3f   %6.3f   %d%n ", s0, s1, arg, (int)(4 * arg + 8.5) % 8);
        }
    }
}
