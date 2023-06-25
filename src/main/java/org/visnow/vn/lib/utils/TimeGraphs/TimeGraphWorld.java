// <editor-fold defaultstate="collapsed" desc="License"> 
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
 // </editor-fold> 


package org.visnow.vn.lib.utils.TimeGraphs;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import javax.swing.JFrame;
import javax.swing.JTextField;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.gui.icons.IconsContainer;
import org.visnow.vn.lib.utils.Range;


/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */

public class TimeGraphWorld  extends Geometry2D 
{

    public enum AreaPosition {ABSOLUTE, RELATIVE}
    
    
    public static final int POINT = 3, WINDOW = 2, RESET = 1, DELETE = 0 ;
    
    
    public static final String[] LABELS = {"x", "*", "□", "↙", "↶", "↷", "↔", "↕"};
    public static final float[] OFFSETS = { .9f, 1.1f,  .9f, .9f, .9f, .9f, .9f, .9f};
    
    private boolean resizing = false;
    private boolean dragging = false;
    private boolean removing = false;
    
    private final MultigraphObject parent;
    private final TimeGraphData data;
    private final GraphParams params;
    private final CurrentGraphParams currentParams;
    private final ComponentDisplayParams[] dynamicModes;
    private final ComponentDisplayParams[] staticModes;
    private final float[]   args;
    private final float[][] dynamicValues;
    
    private final String[] staticValues;
    public final float[] graphedValRange = {-1, 1};
    private float dv = .01f;
    private String vFormat = "";
    private Range vLegendRange;
    
    private J3DGraphics2D gr = null;
    private FontMetrics fm;
    private int lMargin = 0;
    private int width = 100, height = 100;
    
    private AreaPosition areaPosition = AreaPosition.RELATIVE;

    private int origX = 0,      origY = 0;      // actual window coords of the lower left corner of graph area
    private int origXPos = 0,   origYPos = 0;   // actual window position of the lower left corner of graph area
    private int origXDrag = 0,  origYDrag = 0;  // offset of the lower left corner of graph area during drag operation
    private float origXRel = 0, origYRel = 0;   // actual window coords of the lower left corner of graph area relative to window width/height

    private int graphAreaX, graphAreaY;
    private int cornerX, cornerY, cornerD;

    private boolean drawArgLegend = true;

    private float physXMin = 0, physXMax = 10;
    private float physYMin = 0, physYMax = 10;
    
    private Color fgrColor = Color.LIGHT_GRAY;

    private int[] point = {0,0};
        
    private int fontHeight = 15;

    public TimeGraphWorld(MultigraphObject parent, TimeGraphData data)
    {
        super();
        this.parent =        parent;
        this.params =        parent.graphParams;
        this.currentParams = parent.currentGraphParams;
        this.dynamicModes =  parent.dynamicModes;
        this.staticModes =   parent.staticModes;
        this.data = data;
        this.args = data.timeSteps;
        this.dynamicValues = data.dynamicData;
        this.staticValues =  data.staticData;
        name = "graph world";
        physXMin = args[0];
        physXMax = args[args.length - 1];
    }


    public float[] getCoords()
    {
        return data.coords;
    }

    public float[][] getDynamicValues()
    {
        return dynamicValues;
    }

    public boolean pointInside(int ix, int iy)
    {
        return ix >= origX && ix <= origX + currentParams.graphWidth &&
               iy >= origY - currentParams.graphHeight && iy <= origY;
    }

    public int[] getBackgroundDims()
    {
        return new int[]{graphAreaX, graphAreaY, currentParams.areaWidth, currentParams.areaHeight};
    }

    public void setOrigRel(float origXRel, float origYRel)
    {
        this.origXRel = origXRel;
        this.origYRel = origYRel;
    }
    
    public void resizingWindow()
    {
        resizing = true;
    }
    
    public void setTitle(String title)
    {
        data.setTitle(title);
    }

    private String legendString(String name, String unit, int exponent)
    {
        String decimal = "";
        
        switch (exponent) {
            case 0:
                break;
            case 1:
                decimal = "*10";
                break;
            case 2:
                decimal = "*100";
                break;
            case 3:
                decimal = "*1000";
                break;
            case -1:
                decimal = "/10";
                break;
            case -2:
                decimal = "/100";
                break;
            case -3:
                decimal = "/1000";
                break;
            default:
                if (exponent < 0)
                    decimal = "/10^" + Math.abs(exponent);
                else
                    decimal = "*10^" + Math.abs(exponent);
        }
        if (unit != null &&
           !unit.isEmpty() &&
           !unit.equals("1"))
            return name + "(" + decimal + unit + ")";
        else if (!decimal.isEmpty())
            return name + "(" + decimal + ")";
        else
            return name;
    }
    
    protected static void drawOpSquare(J3DGraphics2D gr, int icon, int ix, int iy, int d)
    {
        d -= 1;
        Color bck = gr.getColor();
        Font bckFont = gr.getFont();
        int fHt = (int)(1.3 * bckFont.getSize());
        gr.setColor(Color.WHITE);
        int sqSize = (int)(1.2 * fHt);
        int hOff = (int)(.3 * fHt);
        gr.drawRect(ix, iy, sqSize, sqSize);
        gr.setFont(new Font(Font.DIALOG_INPUT, Font.BOLD, fHt));
        gr.drawString(LABELS[icon], ix + hOff, iy + (OFFSETS[icon]) * fHt);
        gr.setColor(bck);
        gr.setFont(bckFont);
    }


    private AlphaComposite makeComposite(float alpha)
    {
        int type = AlphaComposite.SRC_OVER;
        return (AlphaComposite.getInstance(type, alpha));
    }

    private static final Color FRAME_COLOR = new Color(0, 60, 180);

    private void drawWindow()
    {
        Composite originalComposite = gr.getComposite();
        if (params.fillArea) {
            gr.setColor(params.getBgrColor());
            gr.fillRect(origX - lMargin - 5, cornerY - cornerD, 
                        currentParams.areaWidth + lMargin + 5, currentParams.areaHeight + cornerD);
        }
        if (params.drawFrame) {
            gr.setStroke(new BasicStroke(params.lineWidth));
            gr.setColor(FRAME_COLOR);
            gr.drawRect(origX - lMargin - 5, cornerY - cornerD, 
                        currentParams.areaWidth + lMargin + 5, currentParams.areaHeight + cornerD);
        }
        
        gr.setComposite(makeComposite((1 + params.bgrTrans) / 2));
        Color col = gr.getColor();
        gr.setPaint(new GradientPaint(0, cornerY - cornerD, new Color(130, 130, 255),
                                      0, cornerY,           new Color(50,  100, 255)));
        gr.fillRect(origX - lMargin - 5, cornerY - cornerD, currentParams.areaWidth + lMargin + 5, cornerD);
        gr.setPaint(col);
        
        drawOpSquare(gr, DELETE, cornerX -     cornerD, cornerY - cornerD, cornerD);
        drawOpSquare(gr, RESET,  cornerX - 2 * cornerD, cornerY - cornerD, cornerD);
        drawOpSquare(gr, areaPosition == AreaPosition.ABSOLUTE ? WINDOW : POINT, 
                     cornerX - 3 * cornerD, cornerY - cornerD, cornerD);
        
        gr.setColor(params.fgrColor);
        gr.drawString(data.getTitle(), origX, cornerY - 2);
        
        gr.setColor(FRAME_COLOR);
        int px = origX;
        int py = origY;
        float cx = origX - 10 +                             .5f * currentParams.areaWidth;
        float cy = origY - currentParams.graphHeight - 10 + .5f * currentParams.areaHeight;
        float rx = .5f * currentParams.areaWidth /  Math.abs(point[0] - cx);
        float ry = .5f * currentParams.areaHeight / Math.abs(point[1] - cy);
        float r = Math.min(rx, ry);
        if (r <= 1) {
            px = (int)(cx + r * (point[0] - cx));
            py = (int)(cy + r * (point[1] - cy));
        }
        gr.setComposite(originalComposite);
        gr.setStroke(new BasicStroke((int)(1.5 * params.lineWidth)));
        gr.setColor(FRAME_COLOR);
        gr.drawLine(px, py, point[0], point[1]);
        gr.drawLine(point[0] - 5, point[1],     point[0] + 5, point[1]);
        gr.drawLine(point[0],     point[1] - 5, point[0],     point[1] + 5);
    }

    private void drawAxes()
    {
        GeneralPath axes = new GeneralPath();
        gr.setStroke(new BasicStroke(params.lineWidth));
        gr.setColor(fgrColor);
        axes.moveTo(origX, origY - currentParams.graphHeight);
        axes.lineTo(origX, origY);
        axes.lineTo(origX + currentParams.graphWidth, origY);
        gr.draw(axes);
        if (drawArgLegend) {
            int argWidth = fm.stringWidth("t");
            gr.drawString("t", origX + currentParams.graphWidth - argWidth,  origY + fontHeight + 5);
        }
        GeneralPath ticklines = new GeneralPath();
        gr.setStroke(new BasicStroke(1.f, BasicStroke.CAP_ROUND,
                                     BasicStroke.JOIN_ROUND, 1.0f, new float[]{1, 3}, 0));
        for (float horizontalTick =  currentParams.hLegendRange.getRange()[0];
                   horizontalTick <= currentParams.hLegendRange.getRange()[1];
                   horizontalTick += currentParams.hLegendRange.getStep())
            if (horizontalTick >= currentParams.graphHMin  && horizontalTick <= currentParams.graphHMax) {
                float[] t = toScrFloat(horizontalTick, 0);
                ticklines.moveTo(t[0], origY);
                ticklines.lineTo(t[0], origY - currentParams.graphHeight);
                gr.drawString(String.format(currentParams.hFormat, horizontalTick), 
                              t[0] - 20, origY + 3 + fontHeight);
            }
        for (float verticalTick =  vLegendRange.getRange()[0];
                   verticalTick <= vLegendRange.getRange()[1];
                   verticalTick += vLegendRange.getStep())
            if (verticalTick >= graphedValRange[0]  && verticalTick <= graphedValRange[1]) {
                float[] t = toScrFloat(0, verticalTick);
                ticklines.moveTo(origX, t[1]);
                ticklines.lineTo(origX + currentParams.graphWidth, t[1]);
                String legStr = String.format(vFormat, verticalTick);
                gr.drawString(legStr, graphAreaX - fm.stringWidth(legStr), t[1]);
            }
        gr.draw(ticklines);
    }
    

    private float[] toScrFloat(float x, float y)
    {
        return new float[]{origX + (x - currentParams.graphHMin) * currentParams.dh, 
                           origY - (y - graphedValRange[0]) * dv};
    }

    private float[] fromScr(int ix, int iy)
    {
        return new float[]{(ix - origX) / currentParams.dh + currentParams.graphHMin, 
                           (origY - iy) / dv + graphedValRange[0]};
    }


    private void drawGraphs()
    {
//        gr.setClip(origX - 3 , origY - currentParams.graphHeight - 3, 
//                   currentParams.graphWidth + 6, currentParams.graphHeight + 6);
        for (int drawable = 0; drawable < dynamicModes.length; drawable++) 
            if (dynamicModes[drawable].isDisplayed()) {
                ComponentDisplayParams dispParams = dynamicModes[drawable];
                gr.setColor(dispParams.getColor());
                gr.setStroke(dispParams.getStroke());
                float[] grData = dynamicValues[drawable];
                float shift = dynamicModes[drawable].getShift();
                if (shift != 0) {
                    grData = new float[dynamicValues[drawable].length];
                    for (int i = 0; i < grData.length; i++)
                        grData[i] = dynamicValues[drawable][i] + shift;
                }
                GeneralPath path = new GeneralPath();
                float[] p = toScrFloat(args[0], grData[0]);
                path.moveTo(p[0], p[1]);
                for (int j = 1; j < grData.length; j++) {
                    p = toScrFloat(args[j], grData[j]);
                    path.lineTo(p[0], p[1]);
                }
                gr.draw(path);
        }
        gr.setClip(0,0,width,height);
        gr.setStroke(new BasicStroke(params.lineWidth));
    }
    
    private void drawTimeIndependentData()
    {
        int posY =   origY + currentParams.fontHeight + 5; 
        posY += currentParams.fontHeight + 3;
        for (int drawable = 0; drawable < staticModes.length; drawable++) 
            if (staticModes[drawable].isDisplayed()) {
                gr.setColor(staticModes[drawable].getColor());
                gr.drawString(String.format("%4s %15s ", 
                                            staticModes[drawable].getAlias(), 
                                            staticValues[drawable]), origX, posY);
                posY += currentParams.fontHeight + 3;
            }      
    }

    private void showTooltip(int ix, int iy)
    {
        params.showTooltip = false;
        float[] v = fromScr(ix, iy);
        float arg = v[0];
        int index = Math.max(0,Math.min(Math.abs(java.util.Arrays.binarySearch(args, arg)), args.length - 1));
        int lMin, lMax;
        lMin = origY;
        lMax = origY - currentParams.graphHeight;
        for (int i = 0, posY = lMax + currentParams.fontHeight + 3; i < dynamicValues.length; i++) 
            if (dynamicModes[i].isDisplayed()) { 
                gr.setColor(dynamicModes[i].getColor());
                int l  = Math.min(12, dynamicModes[i].name.length());
                gr.drawString(String.format("%20s " + dynamicModes[i].getFormat() + " " + dynamicModes[i].unit, 
                                            dynamicModes[i].name.substring(0, l), dynamicValues[i][index]), 
                                            ix + 5, posY);
                posY += currentParams.fontHeight + 3;
            }
        gr.setColor(fgrColor);
        gr.drawLine(ix, lMin, ix, lMax);
    }
    
    private int computeOrigX()
    {
        int ox = origXPos + origXDrag;
        if (areaPosition == AreaPosition.RELATIVE) 
            ox += point[0];
        return Math.max(currentParams.leftBdry, Math.min(ox, currentParams.rightBdry));
    }

    private int computeOrigY()
    {
        int oy =origYPos + origYDrag;
        if (areaPosition == AreaPosition.RELATIVE) 
            oy += point[1];
//        System.out.printf("%4d %4d %4d%n", currentParams.topBdry, currentParams.bottomBdry, oy);
        return Math.max(currentParams.topBdry + currentParams.graphHeight, Math.min(oy, currentParams.bottomBdry + currentParams.graphHeight));
    }

    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {
        this.gr = gr;
        fontHeight = gr.getFont().getSize();
        fm = gr.getFontMetrics();
        this.width  = width;
        this.height = height;
        ltw.transformPt(data.coords, point);
        if (resizing) {
            origX = (int)(origXRel * currentParams.windowWidth);
            origY = (int)(origYRel * currentParams.windowHeight);
        }
        origX = computeOrigX();
        origY = computeOrigY();
        
        if (dynamicModes.length > 0)
            origY -= currentParams.graphHeight;
        graphAreaX = origX - 10;
        graphAreaY = origY - 10;
        cornerD = (int)((3 * gr.getFont().getSize()) / 2);
        cornerX = origX + currentParams.areaWidth + 5;
        cornerY = origY - currentParams.graphHeight - 10;
        if (currentParams.nDynamicVars > 0) {
            vFormat = Range.formatString(graphedValRange[0], graphedValRange[1], 
                                         currentParams.graphHeight / (3 * gr.getFontMetrics().getHeight()), false);
            vLegendRange = new Range(currentParams.graphHeight / (5 * gr.getFont().getSize()) , 
                               graphedValRange[0], graphedValRange[1], false);
            dv = currentParams.graphHeight / (graphedValRange[1] - graphedValRange[0]);

            lMargin = 0;
            for (float verticalTick =  vLegendRange.getRange()[0];
                       verticalTick <= vLegendRange.getRange()[1];
                       verticalTick += vLegendRange.getStep())
                if (verticalTick >= graphedValRange[0]  && verticalTick <= graphedValRange[1]) {
                    String legStr = String.format(vFormat, verticalTick);
                    int argWidth = fm.stringWidth(legStr);
                    if (lMargin < argWidth)
                        lMargin = argWidth;
                }
            lMargin += 5;
        }
        
        fgrColor = params.getFgrColor();
        gr.setColor(fgrColor);
        
        RenderingHints hints = new RenderingHints(RenderingHints.KEY_ANTIALIASING,
                                                  RenderingHints.VALUE_ANTIALIAS_ON);
        hints.put(RenderingHints.KEY_TEXT_ANTIALIASING,
                  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        hints.put(RenderingHints.KEY_RENDERING,
                  RenderingHints.VALUE_RENDER_QUALITY);
        
        drawWindow();
        if (dragging) {
            origXRel = origX / currentParams.windowWidth;
            origYRel = origY / currentParams.windowHeight;
        }
        resizing = false;
        dragging = false;
        if (currentParams.nDynamicVars > 0) {
            drawGraphs();
            drawAxes();
            drawTimeIndependentData();
        }
        if (params.showTooltip && pointInside(params.tooltipPosition[0], params.tooltipPosition[1]) )
            showTooltip(params.tooltipPosition[0], params.tooltipPosition[1]);
    }

    public boolean isRemoving()
    {
        return removing;
    }

    public boolean topBarClicked(MouseEvent e)
    {
        int ix = e.getX();
        int iy = e.getY();
        if (iy < cornerY - cornerD || iy > cornerY)                    // y coordinate outside of the title bar
            return false;
        if (ix >= origX - lMargin - 5 && ix < cornerX - 3 * cornerD) { // title area clicked
            JTextField titleField = new JTextField(data.getTitle());
            titleField.addActionListener(evt -> data.setTitle(titleField.getText()));
            titleField.setFont(new Font(Font.DIALOG,0, 16));
            JFrame titleModFrame = new JFrame("new title");
            
            titleModFrame.setBounds(e.getXOnScreen(), e.getYOnScreen(), 300, 55);
            titleModFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            titleModFrame.getContentPane().add(titleField);
            titleModFrame.setVisible(true);
            return true;
        }
        if (ix < cornerX - 3 * cornerD || ix > cornerX)
            return false;
        switch ((cornerX - ix) / cornerD) {
        case DELETE:
            removing = true;
            break;
        case RESET:
            areaPosition = AreaPosition.RELATIVE;
            origXDrag = origYDrag = origX = origY = origXPos = origYPos = 0;
            break;
        case WINDOW:
            if (areaPosition == AreaPosition.ABSOLUTE) {
                areaPosition = AreaPosition.RELATIVE;
                origXDrag = origYDrag = 0;
                origXPos = origX - point[0];
                origYPos = origY - point[1] + currentParams.graphHeight;
            }
            else {
                areaPosition = AreaPosition.ABSOLUTE;
                origXDrag = origYDrag = 0;
                origXPos = origX;
                origYPos = origY + currentParams.graphHeight;
            }
            break;
        }
        return true;
    }
    
    public boolean topBarPressed(MouseEvent e)
    {
        int ix = e.getX();
        int iy = e.getY();
        if (iy < cornerY - cornerD || iy > cornerY)                    // y coordinate outside of the title bar
            return false;
        if (ix >= origX - lMargin - 5 && ix < cornerX - 3 * cornerD)  {
            origXPos = origXPos + origXDrag;
            origXDrag = 0;
            origYPos = origYPos + origYDrag;
            origYDrag = 0;
            return true;
        }
        return false;
    }
    
    public boolean pressed(int ix, int iy)
    {
        boolean pr =  origX - 10 < ix && ix < origX - 10 + currentParams.areaWidth &&
                      origY - currentParams.graphHeight - 10 < iy && iy < origY - 10;
        if (pr) {
            origXPos = origXPos + origXDrag;
            origXDrag = 0;
            origYPos = origYPos + origYDrag;
            origYDrag = 0;
        }
        return pr;
    }

    public void setDrag(int origXDrag, int origYDrag)
    {
        this.origXDrag = origXDrag;
        this.origYDrag = origYDrag;
        dragging = true;
    }

    public void setPhysXExtents(float physXMin, float physXMax) {
        this.physXMin = physXMin;
        this.physXMax = physXMax;
    }

    public void setArgData(float[] args)
    {
        physXMin = physXMax = args[0];
        for (int i = 1; i < args.length; i++) {
            if (physXMax < args[i])
                physXMax = args[i];
            if (physXMin > args[i])
                physXMin = args[i];
        }
    }

    public void updateMinMax(float[] mins, float[] maxs)
    {
        physYMin = Float.MAX_VALUE;
        physYMax = -Float.MAX_VALUE;
        for (int i = 0; i < mins.length; i++) {
            if (mins[i] < physYMin)
                physYMin = mins[i];
            if (maxs[i] > physYMax)
                physYMax = maxs[i];
        }
    }


    public void setOrig(int origX, int origY)
    {
        this.origX = origX;
        this.origY = origY;
    }

    public void setDrawArgLegend(boolean drawXLegend) {
        this.drawArgLegend = drawXLegend;
    }

}
