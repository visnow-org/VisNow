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
package org.visnow.vn.lib.utils.statistics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 *
 * @author know
 */
public class SingleBoxplot
{
        /**
         *
         * @param gr       graphics to draw the boxplot
         * @param x        screen x position of base point
         * @param y        screen y position of base point
         * @param data     {min y value, low box y value, median y value, up box y value, max y value, box width}
         * @param lColor   lines color
         * @param fColor   rectangle fill color
         */
        public void draw2D(Graphics2D gr, int x, int y, int[] data, Color lColor, Color fColor)
        {
            gr.setColor(fColor);
            gr.fillRect(x - data[5] / 2, y + data[1], data[5], data[4] - data[1]);
            gr.setColor(lColor);
            gr.setStroke(new BasicStroke(2));
            gr.drawRect(x - data[5] / 2, y + data[1], data[5], data[4] - data[1]);
            gr.drawLine((int)(x - .6 * data[5]), y + data[2], (int)(x + .6  * data[5]),  y + data[2]);
            gr.drawLine(x, y + data[0], x,  y + data[1]);
            gr.drawLine(x, y + data[3], x,  y + data[4]);
            gr.drawLine(x, y + data[0], x,  y + data[1]);
            gr.drawLine(x - data[5] / 4, y + data[4], x + data[5] / 4,  y + data[4]);
            gr.drawLine(x - data[5] / 4, y + data[0], x + data[5] / 4,  y + data[0]);
            gr.setStroke(new BasicStroke(1));
            gr.drawLine(x, y, x,  y + data[0]);
        }
}
