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
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.FieldSchema;
import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.lib.utils.Range;
import org.visnow.vn.lib.utils.StringUtils;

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

    public void setInfieldSchema(FieldSchema inFieldSchema)
    {
        setActive(false);
        String[] axesNames = inFieldSchema.getAxesNames();
        String[] oldAxesNames = getAxDescs();
        if (!StringUtils.isEqualStringArrays(axesNames, oldAxesNames)) {
            setActive(false);
            if (axesNames != null && axesNames.length > 0) {
                setXLabel(axesNames[0]);
                setXLabel(axesNames[0]);
                if (axesNames.length > 1) {
                    setYLabel(axesNames[1]);
                    setYLabel(axesNames[1]);
                    if (axesNames.length > 2) {
                        setZLabel(axesNames[2]);
                        setZLabel(axesNames[2]);
                    }
                }
            } else {
                setXLabel("x");
                setYLabel("y");
                setZLabel("z");
            }
        }
        float[][] extents = inFieldSchema.getPreferredPhysicalExtents();
        String xFormat = Range.formatString(extents[0][0], extents[1][0], 10, true);
        String yFormat = Range.formatString(extents[0][1], extents[1][1], 10, true);
        String zFormat = Range.formatString(extents[0][2], extents[1][2], 10, true);
        setXFormat(xFormat);
        setYFormat(yFormat);
        setZFormat(zFormat);
        setActive(true);
    }

    @JsonIgnore
    public String[] getAxDescs()
    {
        return (String[]) getValue(DESCS);
    }

    @JsonIgnore
    public String[] getAxFormats()
    {
        return (String[]) getValue(FORMATS);
    }

    @JsonIgnore
    public boolean isShowUnits()
    {
        return (boolean) getValue(SHOW_UNITS);
    }

    @JsonIgnore
    public void setXLabel(String s)
    {
        ((String[]) getValue(DESCS))[0] = s;
        getParameter(DESCS).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setYLabel(String s)
    {
        ((String[]) getValue(DESCS))[1] = s;
        getParameter(DESCS).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setZLabel(String s)
    {
        ((String[]) getValue(DESCS))[2] = s;
        getParameter(DESCS).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setAxDescs(String[] descs)
    {
        setValue(DESCS, descs);
        fireStateChanged();
    }

    @JsonIgnore
    public void setXFormat(String s)
    {
        ((String[]) getValue(FORMATS))[0] = s;
        getParameter(FORMATS).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setYFormat(String s)
    {
        ((String[]) getValue(FORMATS))[1] = s;
        getParameter(FORMATS).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setZFormat(String s)
    {
        ((String[]) getValue(FORMATS))[2] = s;
        getParameter(FORMATS).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setAxFormats(String[] format)
    {
        setValue(FORMATS, format);
        fireStateChanged();
    }

    @JsonIgnore
    public boolean[] getGridLines()
    {
        return (boolean[])getValue(GRID);
    }

    @JsonIgnore
    public void setXGridLines(boolean show)
    {
        ((boolean[])getValue(GRID))[0] = show;
        getParameter(GRID).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setYGridLines(boolean show)
    {
        ((boolean[])getValue(GRID))[1] = show;
        getParameter(GRID).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setZGridLines(boolean show)
    {
        ((boolean[])getValue(GRID))[2] = show;
        getParameter(GRID).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setGridLines(boolean[] show)
    {
        setValue(GRID, show);
        getParameter(GRID).modified();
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

    @JsonMerge
    public void setFontParams(FontParams fontParams)
    {
        this.fontParams = fontParams;
    }

    @JsonIgnore
    public int[][] getAxPos()
    {
        if (getValue(POSITION) instanceof ArrayList) {
            ArrayList pal = (ArrayList<ArrayList>)getValue(POSITION);
            int[][] pos = new int[3][2];
            for (int i = 0; i < pos.length; i++) {
                ArrayList po = (ArrayList)pal.get(i);
                for (int j = 0; j < 2; j++)
                    pos[i][j] = (Integer)po.get(j);
            }
            setValue(POSITION, pos);
        }
        return (int[][])getValue(POSITION);
    }

    @JsonIgnore
    public void setAxPos(int[][] pos)
    {
        setValue(POSITION, pos);
        getParameter(POSITION).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public void setAxPos(int ax, int p, int v)
    {
        getAxPos()[ax][p] = v;;
        getParameter(POSITION).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public boolean isBox()
    {
        return (Boolean) getValue(BOX);
    }

    @JsonIgnore
    public void setBox(boolean box)
    {
        setValue(BOX, box);
        fireStateChanged();
    }

    @JsonIgnore
    public boolean isAxes()
    {
        return (Boolean) getValue(AXES);
    }

    @JsonIgnore
    public void setAxes(boolean axes)
    {
        setValue(AXES, axes);
        getParameter(AXES).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public int getXLabelDensity()
    {
        return (Integer) getValue(X_DENSITY);
    }

    @JsonIgnore
    public void setXLabelDensity(int labelDensity)
    {
        setValue(X_DENSITY, labelDensity);
        getParameter(X_DENSITY).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public int getYLabelDensity()
    {
        return (Integer) getValue(Y_DENSITY);
    }

    @JsonIgnore
    public void setYLabelDensity(int labelDensity)
    {
        setValue(Y_DENSITY, labelDensity);
        getParameter(Y_DENSITY).modified();
        fireStateChanged();
    }

    @JsonIgnore
    public int getZLabelDensity()
    {
        return (Integer) getValue(Z_DENSITY);
    }

    @JsonIgnore
    public void setZLabelDensity(int labelDensity)
    {
        setValue(Z_DENSITY, labelDensity);
        getParameter(Z_DENSITY).modified();
        fireStateChanged();
    }
}
