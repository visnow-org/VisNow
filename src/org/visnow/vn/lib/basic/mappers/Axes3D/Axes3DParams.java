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

package org.visnow.vn.lib.basic.mappers.Axes3D;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonMerge;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.FontParams;

/**
 *
 * @author Krzysztof S. Nowinski
 * Warsaw University, ICM
 */
public class Axes3DParams extends Parameters
{

    public static final int MIN = 0;
    public static final int ZERO = 1;
    public static final int CENTER = 2;
    public static final int MAX = 3;
    protected static final String DESCS = "axDescs";
    protected static final String SHOW_UNITS = "showUnits";
    protected static final String FORMATS = "axFormats";
    protected static final String GRID = "gridLines";
    protected static final String POSITION = "axPos";
    protected static final String BOX = "box";
    protected static final String AXES = "axes";
    protected static final String X_DENSITY = "xLabelDensity";
    protected static final String Y_DENSITY = "yLabelDensity";
    protected static final String Z_DENSITY = "zLabelDensity";
    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg(DESCS, ParameterType.independent, new String[]{"X", "Y", "Z"}),
        new ParameterEgg(SHOW_UNITS, ParameterType.independent, true),
        new ParameterEgg(FORMATS, ParameterType.independent, new String[]{"%4.1f", "%4.1f", "%4.1f"}),
        new ParameterEgg(GRID, ParameterType.independent, new boolean[]{true, true, true}),
        new ParameterEgg(POSITION, ParameterType.independent, new int[][]{{MIN, MIN}, {MIN, MIN}, {MIN, MIN}}),
        new ParameterEgg(BOX, ParameterType.independent, true),
        new ParameterEgg(AXES, ParameterType.independent, true),
        new ParameterEgg(X_DENSITY, ParameterType.independent, 6),
        new ParameterEgg(Y_DENSITY, ParameterType.independent, 6),
        new ParameterEgg(Z_DENSITY, ParameterType.independent, 6)
    };

    @JsonMerge
    protected FontParams fontParams = new FontParams();

    public Axes3DParams()
    {
        super(eggs);
        fontParams.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            {
                fireStateChanged();
            }
        });
    }

    public String[] getAxDescs()
    {
        return (String[]) getValue(DESCS);
    }

    public String[] getAxFormats()
    {
        return (String[]) getValue(FORMATS);
    }

    public boolean[] getGridLines()
    {
        return (boolean[]) getValue(GRID);
    }

    public boolean isShowUnits()
    {
        return (boolean) getValue(SHOW_UNITS);
    }

    @JsonIgnore
    public void setXLabel(String s)
    {
        ((String[]) getValue(DESCS))[0] = s;
        fireStateChanged();
    }

    @JsonIgnore
    public void setYLabel(String s)
    {
        ((String[]) getValue(DESCS))[1] = s;
        fireStateChanged();
    }

    @JsonIgnore
    public void setZLabel(String s)
    {
        ((String[]) getValue(DESCS))[2] = s;
        fireStateChanged();
    }

    public void setAxDescs(String[] descs)
    {
        setValue(DESCS, descs);
        fireStateChanged();
    }

    @JsonIgnore
    public void setXFormat(String s)
    {
        ((String[]) getValue(FORMATS))[0] = s;
        fireStateChanged();
    }

    @JsonIgnore
    public void setYFormat(String s)
    {
        ((String[]) getValue(FORMATS))[1] = s;
        fireStateChanged();
    }

    @JsonIgnore
    public void setZFormat(String s)
    {
        ((String[]) getValue(FORMATS))[2] = s;
        fireStateChanged();
    }

    public void setAxFormats(String[] format)
    {
        setValue(FORMATS, format);
        fireStateChanged();
    }

    public void setXGridLines(boolean show)
    {
        ((boolean[]) getValue(GRID))[0] = show;
        fireStateChanged();
    }

    @JsonIgnore
    public void setYGridLines(boolean show)
    {
        ((boolean[]) getValue(GRID))[1] = show;
        fireStateChanged();
    }

    @JsonIgnore
    public void setZGridLines(boolean show)
    {
        ((boolean[]) getValue(GRID))[2] = show;
        fireStateChanged();
    }

    public void setGridLines(boolean[] show)
    {
        setValue(GRID, show);
        fireStateChanged();
    }

    public void setShowUnits(boolean show)
    {
        setValue(SHOW_UNITS, show);
        fireStateChanged();
    }

    public FontParams getFontParams()
    {
        return fontParams;
    }

    public void setFontParams(FontParams fontParams)
    {
        this.fontParams = fontParams;
    }

    public int[][] getAxPos()
    {
        return (int[][]) getValue(POSITION);
    }

    public void setAxPos(int[][] pos)
    {
        setValue(POSITION, pos);
        fireStateChanged();
    }

    public boolean isBox()
    {
        return (Boolean) getValue(BOX);
    }

    public void setBox(boolean box)
    {
        setValue(BOX, box);
        fireStateChanged();
    }

    public boolean isAxes()
    {
        return (Boolean) getValue(AXES);
    }

    public void setAxes(boolean axes)
    {
        setValue(AXES, axes);
        fireStateChanged();
    }

    public int getXLabelDensity()
    {
        return (Integer) getValue(X_DENSITY);
    }

    public void setXLabelDensity(int labelDensity)
    {
        setValue(X_DENSITY, labelDensity);
        fireStateChanged();
    }

    public int getYLabelDensity()
    {
        return (Integer) getValue(Y_DENSITY);
    }

    public void setYLabelDensity(int labelDensity)
    {
        setValue(Y_DENSITY, labelDensity);
        fireStateChanged();
    }
    public int getZLabelDensity()
    {
        return (Integer) getValue(Z_DENSITY);
    }

    public void setZLabelDensity(int labelDensity)
    {
        setValue(Z_DENSITY, labelDensity);
        fireStateChanged();
    }
}
