//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>

package pl.edu.icm.visnow.lib.utils.graphing;

import java.awt.Color;
import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Params extends Parameters
{
    
    public static final String HORIZONTAL_EXTENTS = "horizontal extents";
    public static final String VERTICAL_EXTENTS = "vertical extents";
    public static final String COLOR = "color";
    public static final String FONT_SIZE = "font size";
    public static final String LINE_WIDTH = "line width";
    public static final String LABELS = "axes labels";
    public static final String TITLE = "title";
    public static final String DATA = "data";
    public static final String LEGEND ="color legend";
    public static final String REFRESH = "refresh";
    public static final String ORIENTATION = "orientation";
    public static final String ARGUMENT = "argument";
    public static final String ARGUMENT_RANGE = "argument range";
    public static final String VALUE_RANGE = "value range";
    public static final String EXTENTS = "extents";
    public static final String DRAW_FRAME = "draw frame";
    public static final String FILL_RECT = "fill rectangle";
    public static final String BGR_COLOR = "background color";
    public static final String AUTO_BACKGROUND = "background color from window";
    public static final String UPDATE_ORIGIN = "update origin";
    public static final String UPDATE_TOP = "update top";

    protected static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<int[]>(HORIZONTAL_EXTENTS, ParameterType.dependent, null),
        new ParameterEgg<int[]>(VERTICAL_EXTENTS, ParameterType.dependent, null),
        new ParameterEgg<Color>(COLOR, ParameterType.independent, Color.WHITE),
        new ParameterEgg<Color>(BGR_COLOR, ParameterType.independent, Color.BLACK),
        new ParameterEgg<Boolean>(AUTO_BACKGROUND, ParameterType.independent, true),
        new ParameterEgg<Float>(FONT_SIZE, ParameterType.independent, .014f),
        new ParameterEgg<Float>(LINE_WIDTH, ParameterType.independent, 2.f),
        new ParameterEgg<String[]>(LABELS, ParameterType.independent, null),
        new ParameterEgg<String>(TITLE, ParameterType.independent, ""),
        new ParameterEgg<String>(ARGUMENT, ParameterType.independent, "index"),
        new ParameterEgg<float[]>(ARGUMENT_RANGE, ParameterType.dependent, null),
        new ParameterEgg<DisplayedData[]>(DATA, ParameterType.independent, null),
        new ParameterEgg<float[]>(VALUE_RANGE, ParameterType.dependent, null),
        new ParameterEgg<Boolean>(ORIENTATION, ParameterType.independent, false),
        new ParameterEgg<Boolean>(LEGEND, ParameterType.independent, false),
        new ParameterEgg<Boolean>(REFRESH, ParameterType.independent, false),
        new ParameterEgg<Boolean>(DRAW_FRAME, ParameterType.independent, false),
        new ParameterEgg<Boolean>(FILL_RECT, ParameterType.independent, false),
        new ParameterEgg<Boolean>(UPDATE_ORIGIN, ParameterType.independent, false),
        new ParameterEgg<Boolean>(UPDATE_TOP, ParameterType.independent, false)};

    public Params()
    {
        super(eggs);
        setValue(HORIZONTAL_EXTENTS, new int[]{30, 90});
        setValue(VERTICAL_EXTENTS, new int[]{75, 97});
        setValue(LABELS, new String[]{"x", "y"});
        setValue(ARGUMENT_RANGE, new float[]{0, 100});
        setValue(VALUE_RANGE, new float[]{0, 100});
    }

    public int[] getHorizontalExtents()
    {
        return (int[]) getValue(HORIZONTAL_EXTENTS);
    }

    public void setHorizontalExtents(int low, int up)
    {
        int[] horizontalExtents = getHorizontalExtents();
        horizontalExtents[0] = low;
        horizontalExtents[1] = up;
        fireParameterChanged(EXTENTS);
    }

    public int[] getVerticalExtents()
    {
        return (int[]) getValue(VERTICAL_EXTENTS);
    }

    public void setVerticalExtents(int low, int up)
    {
        int[] verticalExtents = getVerticalExtents();
        verticalExtents[0] = low;
        verticalExtents[1] = up;
        fireParameterChanged(EXTENTS);
    }

    public Color getColor()
    {
        return (Color) getValue(COLOR);
    }

    public void setColor(Color color)
    {
        setValue(COLOR, color);
        fireStateChanged();
    }

    public Color getBgrColor()
    {
        return (Color) getValue(BGR_COLOR);
    }

    public void setBgrColor(Color color)
    {
        setValue(BGR_COLOR, color);
        fireStateChanged();
    }

    public boolean isAutoBgr()
    {
        return (Boolean) getValue(AUTO_BACKGROUND);
    }

    public void setAutoBgr(boolean cl)
    {
        setValue(AUTO_BACKGROUND, cl);
        fireParameterChanged(AUTO_BACKGROUND);
    }

    public DisplayedData[] getDisplayedData()
    {
        return (DisplayedData[]) getValue(DATA);
    }

    public void setDisplayedData(DisplayedData[] displayedData)
    {
        setValue(DATA, displayedData);
        fireParameterChanged(DATA);
    }

    public float getFontSize()
    {
        return (Float) getValue(FONT_SIZE);
    }

    public void setFontSize(float size)
    {
        setValue(FONT_SIZE, size);
        fireParameterChanged(FONT_SIZE);
    }

    public float getLineWidth()
    {
        return (Float) getValue(LINE_WIDTH);
    }

    public void setLineWidth(float width)
    {
        setValue(LINE_WIDTH, width);
        fireParameterChanged(LINE_WIDTH);
    }

    public String[] getAxesLabels()
    {
        return (String[]) getValue(LABELS);
    }

    public void setAxesLabels(String[] labels)
    {
        setValue(LABELS, labels);
        fireParameterChanged(LABELS);
    }

    public String getTitle()
    {
        return (String) getValue(TITLE);
    }

    public void setTitle(String title)
    {
        setValue(TITLE, title);
        fireParameterChanged(TITLE);
    }

    public String getArgument()
    {
        return (String) getValue(ARGUMENT);
    }

    public void setArgument(String arg)
    {
        setValue(ARGUMENT, arg);
        fireParameterChanged(ARGUMENT);
    }

    public float[] getArgumentRange()
    {
        return (float[]) getValue(ARGUMENT_RANGE);
    }

    public void setArgumentRange(float low, float up)
    {
        float[] argumentRange = getArgumentRange();
        argumentRange[0] = low;
        argumentRange[1] = up;
        fireParameterChanged(ARGUMENT);
    }
    public float[] getValueRange()
    {
        return (float[]) getValue(VALUE_RANGE);
    }

    public void setValueRange(float low, float up)
    {
        float[] valueRange = getValueRange();
        valueRange[0] = low;
        valueRange[1] = up;
        fireParameterChanged(DATA);
    }

    public void updateTable()
    {
        fireParameterChanged(DATA);
    }

    public boolean isColorLegend()
    {
        return (Boolean) getValue(LEGEND);
    }

    public void setColorLegend(boolean cl)
    {
        setValue(LEGEND, cl);
        fireParameterChanged(LEGEND);
    }

    public boolean vertical()
    {
        return (Boolean) getValue(ORIENTATION);
    }

    public void setVertical(boolean v)
    {
        setValue(ORIENTATION, v);
        fireParameterChanged(ORIENTATION);
    }

    public boolean refresh()
    {
        boolean r = (Boolean) getValue(REFRESH);
        setValue(REFRESH, false);
        return r;
    }

    public void setRefresh(boolean r)
    {
        setValue(REFRESH, false);
        fireStateChanged();
    }
    
    public boolean drawFrame()
    {
        boolean r = (Boolean) getValue(DRAW_FRAME);
        return r;
    }

    public void setDrawFrame(boolean r)
    {
        setValue(DRAW_FRAME, r);
        fireParameterChanged(DRAW_FRAME);
    }


    public boolean fillRect()
    {
        boolean r = (Boolean) getValue(FILL_RECT);
        return r;
    }

    public void setFillRect(boolean r)
    {
        setValue(FILL_RECT, r);
        fireParameterChanged(FILL_RECT);
    }
    
    public boolean updateOrigin()
    {
        return (Boolean) getValue(UPDATE_ORIGIN);
    }

    public void setUpdateOrigin(boolean r)
    {
        setValue(UPDATE_ORIGIN, r);
        fireParameterChanged(UPDATE_ORIGIN);
    }

    public boolean updateTop()
    {
        return (Boolean) getValue(UPDATE_TOP);
    }

    public void setUpdateTop(boolean r)
    {
        setValue(UPDATE_TOP, r);
        fireParameterChanged(UPDATE_TOP);
    }

}
