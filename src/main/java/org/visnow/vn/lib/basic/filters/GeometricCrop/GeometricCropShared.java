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

package org.visnow.vn.lib.basic.filters.GeometricCrop;

import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType;
import org.visnow.vn.gui.widgets.RunButton;
import org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams.Depth;
import org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams.Position;
/**
 *
 * @author know
 */

public class GeometricCropShared {
    
    public static final String GEOMETRIC_STRING = "geometric crop";
    public static final String TYPE_STRING = "glyph type";
    public static final String POSITION_STRING = "position";
    public static final String DEPTH_STRING = "depth";

    static final ParameterName<Boolean> GEOMETRIC = new ParameterName(GEOMETRIC_STRING);
    static final ParameterName<GlyphType> TYPE = new ParameterName(TYPE_STRING);
    static final ParameterName<Position> POSITION = new ParameterName(POSITION_STRING);
    static final ParameterName<Depth> DEPTH = new ParameterName(DEPTH_STRING);
    static final ParameterName<RunButton.RunState> RUNNING_MESSAGE = new ParameterName<>("Running message");
}

