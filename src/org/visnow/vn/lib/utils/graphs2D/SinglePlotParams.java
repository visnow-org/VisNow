//</editor-fold>
package org.visnow.vn.lib.utils.graphs2D;

import java.awt.Color;
import java.util.ArrayList;

/**
 *
 * @author know
 */
public class SinglePlotParams
{
    public enum Style {CONTINUOUS, CLOUD, POLYLINES, SEGMENTS};


    protected final float argsMin;
    protected final float argsMax;
    protected final float valsMin;
    protected final float valsMax;
    protected final Style style;
    protected final String unit;
    protected PlotDrawingMode mode;
    protected boolean active = true;
    protected final String name;

     /**
      *
     * creates new SinglePlotParams object for a simple args/vals graph
     * @param name     data name
     * @param unit     data physical unit name
     * @param argsMin  preferred argument minimum for graph scaling
     * @param argsMax  preferred argument maximum for graph scaling
     * @param valsMin  preferred value minimum for graph scaling
     * @param valsMax  preferred value maximum for graph scaling
     * @param style    how to draw data : as one continuous line, as point cloud, as series of polylines or a series of segments
      */
    public SinglePlotParams(String name, String unit, float argsMin, float argsMax, float valsMin, float valsMax, Style style)
    {
        this.name = name;
        this.unit = unit;
        this.argsMin = argsMin;
        this.argsMax = argsMax;
        this.valsMin = valsMin;
        this.valsMax = valsMax;
        this.style = style;
    }

     /**
      *
     * creates new SinglePlotParams object generalizing a sequence of SinglePlotParams
     * @param name     data name
     * @param unit     data physical unit name
     * @param argsMin  preferred argument minimum for graph scaling
     * @param argsMax  preferred argument maximum for graph scaling
     * @param valsMin  preferred value minimum for graph scaling
     * @param valsMax  preferred value maximum for graph scaling
     * @param style    how to draw data : as one continuous line, as point cloud, as series of polylines or a series of segments
      */
    public SinglePlotParams(ArrayList<SinglePlotParams> params)
    {
        name = "graph";
        unit = "";
        float amin = Float.MAX_VALUE;
        float amax = Float.MAX_VALUE;
        float vmin = -Float.MAX_VALUE;
        float vmax = -Float.MAX_VALUE;
        for (SinglePlotParams param : params) {
            if (amin > param.argsMin) amin = param.argsMin;
            if (amax < param.argsMax) amax = param.argsMax;
            if (vmin > param.valsMin) vmin = param.valsMin;
            if (vmax > param.valsMax) vmax = param.valsMax;
        }
        this.argsMin = amin;
        this.argsMax = amax;
        this.valsMin = vmin;
        this.valsMax = vmax;
        this.style = Style.CLOUD;
    }

    @Override
    public String toString()
    {
        return name + "[" + unit + "]";
    }

    public float getValsMin()
    {
        return valsMin;
    }

    public float getValsMax()
    {
        return valsMax;
    }

    public Color getColor()
    {
        return mode.getColor();
    }

    public boolean isActive()
    {
        return active;
    }

    public void setActive(boolean active)
    {
        this.active = active;
    }

    public PlotDrawingMode getDisplayMode()
    {
        return mode;
    }

    public void setDisplayMode(PlotDrawingMode mode)
    {
        this.mode = mode;
    }

    public float getArgsMin()
    {
        return argsMin;
    }

    public float getArgsMax()
    {
        return argsMax;
    }

    public Style getStyle()
    {
        return style;
    }

    public PlotDrawingMode getMode()
    {
        return mode;
    }



}
