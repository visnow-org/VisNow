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

package org.visnow.vn.lib.basic.viewers.HapticViewer3D.unused;

import java.awt.MouseInfo;
import java.awt.Toolkit;
import org.jogamp.java3d.Canvas3D;

/**
 * @deprecated NOT USED!
 * <p/>
 * @author Krzysztof Madejski <krzysztof@madejscy.pl> ICM, University of Warsaw
 */
public class MousePointerDevice extends AbstractPointerDevice
{

    static String buttonNames[];

    {
        initButtonNames();
    }

    @Override
    public void makeActive(Canvas3D canvas)
    {
        if (activeCanvas != null) {
            //remove listeners
        }
        activeCanvas = canvas;
        //add listeners
    }

    public int getDOF()
    {
        return 2;
    }

    public int getButtonCount()
    {
        return buttonNames.length;
    }

    public String[] getButtonNames()
    {
        return buttonNames;
    }

    private static void initButtonNames()
    {
        int buttonCount = MouseInfo.getNumberOfButtons();
        buttonNames = new String[buttonCount];
        if (buttonCount == 2) {
            buttonNames[0] = "L Button";
            buttonNames[1] = "R Button";
        } else {
            for (int i = 1; i <= buttonCount; ++i) {
                buttonNames[i - 1] = Toolkit.getProperty("AWT.button" + i, "Button" + i);
            }
        }
    }
}
