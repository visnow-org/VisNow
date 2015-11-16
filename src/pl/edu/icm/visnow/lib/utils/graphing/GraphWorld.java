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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.geom.GeneralPath;
import javax.media.j3d.J3DGraphics2D;
import static org.apache.commons.math3.util.FastMath.log10;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.utils.Range;
import pl.edu.icm.visnow.geometries.objects.DataMappedGeometryObject;

/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class GraphWorld  extends DataMappedGeometryObject{

    private int origX = 0, 
                  origY = 0; // window coords in 
    private int origShiftX = 100, origShiftY = 220;
    private int graphWidth, graphHeight, lastw = -1, lasth = -1;
    private int graphAreaWidth, graphAreaHeight;
    private int graphAreaX,     graphAreaY;
    private Range hRange, hLegendRange, vRange, vLegendRange;
    private float dh, dv;
    private Params params;
    private float graphXMin, graphXMax;
    private float graphYMin, graphYMax;
    private float graphHMin, graphHMax, graphVMin, graphVMax;
    private String hFormat, vFormat;
    private int leftMargin, rightMargin, topMargin, bottomMargin;

    private float[] args;
    private float physXMin = 0, physXMax = 10;;
    protected String argName = "";

    private float[][] values;
    private float physYMin = 0, physYMax = 10;
    private Color[] graphColors;
    private String[] valueNames = {""};
    private boolean isAnyDrawnValue = false;

    private String[] axDesc = null;
    private int fontHeight = 15;
    private Color backgroundColor = Color.BLACK;
    private String longestCmpName = "";


    public GraphWorld(pl.edu.icm.visnow.lib.utils.graphing.Params params)
    {
        super();
        this.params = params;
        name = "graph world";
    }

    public void setOrigShift(int origShiftX, int origShiftY)
    {
        this.origShiftX = origShiftX;
        this.origShiftY = origShiftY;
    }

    public void prepareGraph(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        fontHeight = (int) (height * params.getFontSize());
        gr.setFont(new java.awt.Font("Dialog", 0, fontHeight));
        FontMetrics fm = gr.getFontMetrics();
        topMargin = bottomMargin = 2 * fontHeight; // bottom space for axis legend, top space for vertical axis label and title
        if (!params.getTitle().isEmpty())
            topMargin  = 3 * fontHeight;
        axDesc = params.getAxesLabels();

        if (params.vertical())  // space for axis description + optional component names
            rightMargin = (int)(1.5 * fontHeight + fm.stringWidth(axDesc[1] + " "));
        else
            rightMargin = (int)(2 * fontHeight + fm.stringWidth(axDesc[0] + " "));
        if (params.isColorLegend())
            rightMargin = (int) Math.max(2 * fontHeight + fm.stringWidth(longestCmpName), rightMargin);

        float dx = (physXMax - physXMin) / 100;
        graphXMax = physXMin + dx * params.getArgumentRange()[1];
        graphXMin = physXMin + dx * params.getArgumentRange()[0]; // selected argument range

        float dy = (physYMax - physYMin) / 100;
        graphYMax = physYMin + dy * params.getValueRange()[1];
        graphYMin = physYMin + dy * params.getValueRange()[0];    // selected values range

        graphWidth  = (int)(width  * (params.getHorizontalExtents()[1] - params.getHorizontalExtents()[0]) / 100.f);  //horizontal graph area extent as fraction of window width
        graphHeight = (int)(height * (params.getVerticalExtents()[1]   - params.getVerticalExtents()[0])   / 100.f);   //vertical graph area extent as fraction of window width

        if (params.vertical()) {
            graphHMin = graphYMin;
            graphHMax = graphYMax;
            graphVMin = graphXMin;
            graphVMax = graphXMax;
        }
        else {
            graphVMin = graphYMin;
            graphVMax = graphYMax;
            graphHMin = graphXMin;
            graphHMax = graphXMax;
        }
        dh = graphWidth / (graphHMax - graphHMin);
        dv = graphHeight / (graphVMax - graphVMin);
        if (params.updateOrigin()) {
            origX = origShiftX;
            origY = origShiftY;
        } else {
            origX = (int) (width * params.getHorizontalExtents()[0] / 100.f);
            origY = (int) (height * params.getVerticalExtents()[1] / 100.f);
        }
        /*
        computation of round values for ticks and labels for vertical axis
        */
        vRange       = new Range(graphHeight , graphVMin, graphVMax, false);
        int precisionExponent = (int) (log10(vRange.getStep()));
        int valExponent = (int) (log10(Math.abs(vRange.getUp()) + Math.abs(vRange.getLow())));
        int l = valExponent + 2;
        if (precisionExponent >= 0)
            l = 2 + valExponent - precisionExponent;
        if (precisionExponent >= 0)
            vFormat = "%" + l + ".0f";
        else
            vFormat = "%" + l + "." + (1 - precisionExponent) + "f";
        vLegendRange = new Range(graphHeight / (5 * fontHeight) , graphVMin, graphVMax, false);
        leftMargin = fm.stringWidth(("12345678901234567890").substring(0, l)) + 2 * fontHeight;

        /*
        computetion of round values for ticks and labels for horizontal axis
        */
        hRange       = new Range(graphWidth , graphHMin, graphHMax, false);
        precisionExponent = (int) (log10(hRange.getStep()));
        valExponent = (int) (log10(Math.abs(hRange.getUp()) + Math.abs(hRange.getLow())));
        l = valExponent + 2;
        if (precisionExponent >= 0)
            l = 2 + valExponent - precisionExponent;
        if (precisionExponent >= 0)
            hFormat = "%" + l + ".0f";
        else
            hFormat = "%" + l + "." + (1 - precisionExponent) + "f";
        int xll = 3 * fm.stringWidth(("12345678901234567890").substring(0, l));
        hLegendRange = new Range(graphWidth / xll , graphHMin, graphHMax, false);
        graphAreaWidth = graphWidth + leftMargin + rightMargin;
        graphAreaHeight = graphHeight + topMargin + bottomMargin;
        graphAreaX = origX - leftMargin;
        graphAreaY= origY - graphHeight - topMargin;
    }

    private void drawBackground(J3DGraphics2D gr)
    {   
        if (params.fillRect()) {
            gr.setColor(params.isAutoBgr() ? backgroundColor : params.getBgrColor());
            gr.fillRect(graphAreaX, graphAreaY, graphAreaWidth, graphAreaHeight);
        }
        if (params.drawFrame()) {
            gr.setStroke(new BasicStroke(params.getLineWidth()));
            gr.setColor(params.getColor());
            gr.drawRect(graphAreaX, graphAreaY, graphAreaWidth, graphAreaHeight);
        }
        if (params.getTitle() != null && !params.getTitle().isEmpty()) {
            gr.setColor(params.getColor());
            gr.setFont(new java.awt.Font("Dialog", 0, 2 * fontHeight));
            FontMetrics fm = gr.getFontMetrics();
            int titleWidth = fm.stringWidth(params.getTitle());
            gr.drawString(params.getTitle(), graphAreaX  + (graphAreaWidth - titleWidth) / 2, graphAreaY + 5 + 2 * fontHeight);
        }

        gr.setFont(new java.awt.Font("Dialog", 0, fontHeight));
        if (params.isColorLegend())    
            for (int i = 0; i < values.length; i++) {
                gr.setColor(graphColors[i]);
                gr.drawString(valueNames[i], graphAreaX  + graphWidth + leftMargin + 2 , graphAreaY + (i + 1) * (3 + fontHeight));
            }
    }

    private void drawAxes(J3DGraphics2D gr)
    {   
        GeneralPath axes = new GeneralPath();
        gr.setStroke(new BasicStroke(params.getLineWidth()));

        gr.setColor(params.getColor());
        axes.moveTo(origX, origY - graphHeight);
        axes.lineTo(origX, origY);
        axes.lineTo(origX + graphWidth, origY);
        gr.draw(axes);

        GeneralPath ticklines = new GeneralPath();
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        for (float horizontalTick = hLegendRange.getRange()[0]; 
                   horizontalTick <= hLegendRange.getRange()[1]; 
                   horizontalTick += hLegendRange.getStep()) 
            if (horizontalTick >= graphHMin  && horizontalTick <= graphHMax) {
                float xs = origX + (horizontalTick - graphHMin) * dh;
                ticklines.moveTo(xs, origY);
                ticklines.lineTo(xs, origY - graphHeight);
                gr.drawString(String.format(hFormat, horizontalTick), xs - 5, origY + 3 + fontHeight);
            }

        for (float verticalTick = vLegendRange.getRange()[0]; 
                   verticalTick <= vLegendRange.getRange()[1]; 
                   verticalTick += vLegendRange.getStep()) 
            if (verticalTick >= graphVMin  && verticalTick <= graphVMax) {
                float ys = origY - (verticalTick - graphVMin) * dv;
                ticklines.moveTo(origX, ys);
                ticklines.lineTo(origX + graphWidth, ys);
                gr.drawString(String.format(vFormat, verticalTick), graphAreaX + 5, ys);
            }

        gr.draw(ticklines);
    }

    private int[] toScr(float x, float y)
    {
        return new int[] {(int)(origX + (x - graphHMin) * dh), (int)(origY - (y - graphVMin) * dv)};
    }

    private void drawGraphs(J3DGraphics2D gr)
    {
        boolean vert = params.vertical();
        for (int i = 0; i < values.length; i++) {
            gr.setColor(graphColors[i]);
            gr.setStroke(new BasicStroke(params.getLineWidth()));
            float[] grData = values[i];
            int[] lastp = vert ? toScr(grData[0], args[0]) : toScr(args[0], grData[0]);
            int[] p;
            for (int j = 1; j < grData.length; j++) {
                p = vert ? toScr(grData[j], args[j]) : toScr(args[j], grData[j]);
                if (lastp[0] > origX-3 &&               lastp[0] < origX + graphWidth+3 && 
                    lastp[1] > origY - graphHeight-3 && lastp[1] < origY+3 &&
                    p[0] > origX-3 &&                   p[0] < origX + graphWidth+3 &&
                    p[1] > origY - graphHeight-3 &&     p[1] < origY+3 )
                    gr.drawLine(lastp[0], lastp[1], p[0], p[1]);
                lastp = p;
            }
        }
    }
    
    @Override
    public void drawLocal2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
        prepareGraph(gr, ltw, width, height);
        drawBackground(gr);
        if (values != null && values.length > 0 &&
            args != null && args.length > 1)
        {
            drawAxes(gr);
            drawGraphs(gr);
        }
    }
    
    public void setPhysXExtents(float physXMin, float physXMax) {
        this.physXMin = physXMin;
        this.physXMax = physXMax;
    }

    public void setPhysYExtents(float physYMin, float physYMax) {
        this.physYMin = physYMin;
        this.physYMax = physYMax;
    }

    public void setValues(float[][] values) {
        this.values = values;
    }

    public void setValueNames(String[] valueNames) {
        this.valueNames = valueNames;
    }

    public void setGraphColors(Color[] graphColors) {
        this.graphColors = graphColors;
    }

    public void setArgs(float[] args) {
        this.args = args;
    }

    public void setArgName(String argName) {
        this.argName = argName;
    }
    
}    
