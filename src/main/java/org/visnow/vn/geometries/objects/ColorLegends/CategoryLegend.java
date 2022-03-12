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

package org.visnow.vn.geometries.objects.ColorLegends;

import java.awt.*;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.geometries.parameters.DataMappingParams;
import org.visnow.vn.geometries.parameters.LegendParams;
import org.visnow.vn.geometries.parameters.LegendParams.Position;
import static org.visnow.vn.geometries.parameters.LegendParams.Position.*;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class CategoryLegend
{

    public static final void draw(Graphics2D gr, int windowWidth, int windowHeight,
                                  DataMappingParams mapParams)
    {
        LegendParams params = mapParams.getColormapLegendParameters();
        CategoryDescription[] descriptions = mapParams.getCatColorParams().getContent();
        String title = mapParams.getCatColorParams().getDataComponentName();
        int nCats = descriptions.length;
        int[]    catCodes  = new int[nCats];
        String[] catNames  = new String[nCats];
        Color[]  catColors= new Color[nCats];
        for (int i = 0; i < descriptions.length; i++) {
            catCodes[i]  = descriptions[i].value;
            catNames[i]  = descriptions[i].name;
            catColors[i] = descriptions[i].color;
        }
        int fontSize = (params.getFontSize() * windowHeight) / 1000;
        int titleFontSize = (int) (1.25 * fontSize);
        Font font = new java.awt.Font("Dialog", 0, fontSize);
        Font titleFont = new java.awt.Font("Dialog", 0, titleFontSize);
        Position pos = params.getPosition();
        int x = pos == WEST ?
                (int) (windowWidth * params.getY()):
                (int) (windowWidth - windowWidth * params.getY());
        int w = (int) (windowWidth *  params.getW());
        int y = (int) (windowHeight * params.getX());
        int l = (int) (windowHeight * params.getL());

        int n = catCodes.length;
        FontMetrics fm = gr.getFontMetrics(font);
        int maxLabelLength = 0;
        for (String catName : catNames)
            if (fm.stringWidth(catName) > maxLabelLength)
                maxLabelLength = fm.stringWidth(catName);
        gr.setColor(params.getColor());
        int xOff = params.getPosition() == WEST ?
                   x + w + 5 :
                   x - maxLabelLength - 5;
        gr.setFont(titleFont);
        gr.drawString(title, xOff, y - (int)(1.3 * fontSize));
        gr.setFont(font);
        float u = (float)l / catCodes.length;
        for (int i = 0; i < n; i++) {
            int low = y + l - (int)((i + 1) * u);
            gr.setColor(catColors[i]);
            gr.fillRect(x, low, w, (int)(u - 3));
            gr.setColor(params.getColor());
            gr.drawString(catNames[i], xOff, low + (int)u - 5);
        }
    }

    private CategoryLegend()
    {
    }

}


