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

package org.visnow.vn.geometries.viewer3d.subwindows;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class IconsContainer
{

    private static BufferedImage top, del, window, point, reset;

    static 
    {
        try {
            del = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/delete.png"));
            window = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/anchorToWindow.png"));
            point = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/anchorToPoint.png"));
            reset = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/reset.png"));
            top = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/top.png"));
        } catch (IOException e) {
        }
    }

    public static BufferedImage getDelete()
    {
        if (del == null) {
            try {
                del = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/delete.png"));
            } catch (IOException e) {
            }
        }
        return del;
    }
    
    public static BufferedImage getWindow()
    {
        if (window == null) {
            try {
                window = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/anchorToWindow.png"));
            } catch (IOException e) {
            }
        }
        return window;
    }
    
    public static BufferedImage getPoint()
    {
        if (point == null) {
            try {
                point = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/anchorToPoint.png")); 
            } catch (IOException e) {
            }
        }
        return point;
    }
    
    public static BufferedImage getReset()
    {
        if (reset == null) {
            try {
                reset = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/reset.png"));
            } catch (IOException e) {
            }
        }
        return reset;
    }
    
    public static BufferedImage getTop()
    {
        if (top == null) {
            try {
                top = ImageIO.read(IconsContainer.class.getResource("/org/visnow/vn/geometries/viewer3d/subwindows/icons/top.png"));
            } catch (IOException e) {
            }
        }
        return top;
    }
    
    private IconsContainer()
    {
    }

}
