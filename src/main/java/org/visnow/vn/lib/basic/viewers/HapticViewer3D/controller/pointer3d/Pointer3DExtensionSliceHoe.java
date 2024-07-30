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

package org.visnow.vn.lib.basic.viewers.HapticViewer3D.controller.pointer3d;

import org.jogamp.java3d.Transform3D;
import static org.apache.commons.math3.util.FastMath.*;

/**
 * An extension to the arrow pointer meaning that a PLAIN pick 3D is active (a pick 3D that will
 * use a picked point and orientation of a cursor to determine a plain in 3D).
 * <p/>
 * It shows a square depicting a plain which will be picked. The square is perpendicular to the
 * arrow's shaft.
 * <p/>
 * @author Łukasz Czerwiński <czerwinskilukasz1 [#] gmail.com>, ICM, University of Warsaw, 2013
 */
public class Pointer3DExtensionSliceHoe extends Pointer3DExtensionSlice
{

    protected final static Transform3D samplePlainTransform;

    static {
        samplePlainTransform = new Transform3D();
        samplePlainTransform.rotX(PI / 2);
    }

    public Pointer3DExtensionSliceHoe(float baseWidth)
    {
        super(baseWidth, true, samplePlainTransform);
    }
}
