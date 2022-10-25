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

package org.visnow.vn.lib.utils.field.subset;

import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType;
import static org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.*;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyphParams;
import org.visnow.vn.lib.gui.ComponentBasedUI.categorySubset.CategorySubset;
import org.visnow.vn.lib.gui.ComponentBasedUI.range.ComponentSubrange;
import static org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams.Position.*;
import static org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams.Depth.*;
import static org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams.TimeDepth.*;
import static org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams.Selection.*;
/**
 *
 * @author know
 */


public class GeometricSubsetParams {

    public static enum Position {FULLY_IN, IN, BOUNDARY, OUT, FULLY_OUT, BOUNDARY_SURFACE};
    public static enum Depth {MASK, CELLS, FULL, INDEX};
    public static enum Selection {GEOMETRIC, COMPONENT, CATEGORY};
    public static enum TimeDepth {CURRENT, PERMANENT, MOMENTARILY};

    private Selection selectionMode   = GEOMETRIC;
    private GlyphType subsetGeometry  = BOX;
    private Position  subsetType      = FULLY_IN;
    private Depth     processingDepth = CELLS;
    private TimeDepth timeDepth       = CURRENT;
    private InteractiveGlyphParams geometryParams = null;
    private ComponentSubrange subrange =            null;
    private CategorySubset selectedCategories =     null;

    public GeometricSubsetParams(Position subsetType,
                                 Depth processingDepth,
                                 TimeDepth timeDepth,
                                 Selection selectionMode,
                                 InteractiveGlyphParams geometryParams,
                                 ComponentSubrange subrange,
                                 CategorySubset selectedCategories)
    {
        this.selectionMode      = selectionMode;
        this.geometryParams     = geometryParams;
        this.subrange           = subrange;
        subsetGeometry          = geometryParams.getGlyphType();
        this.subsetType         = subsetType;
        this.processingDepth    = processingDepth;
        this.timeDepth          = timeDepth;
        this.selectedCategories = selectedCategories;
    }

    public GlyphType getSubsetGeometry()
    {
        return subsetGeometry;
    }

    public Position getSubsetType()
    {
        return subsetType;
    }

    public Depth getProcessingDepth()
    {
        return processingDepth;
    }

    public TimeDepth getTimeDepth()
    {
        return timeDepth;
    }
    
    public boolean isGeometricCrop()
    {
        return selectionMode  == GEOMETRIC;
    }

    public InteractiveGlyphParams getGeometryParams()
    {
        return geometryParams;
    }

    public Selection getSelectionMode()
    {
        return selectionMode;
    }

    public ComponentSubrange getSubrange()
    {
        return subrange;
    }

    public CategorySubset getSelectedCategories()
    {
        return selectedCategories;
    }
    
}

