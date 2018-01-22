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

import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.MultiDisplay;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import static pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position.*;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class MultiGraphs extends MultiDisplay
{
    protected GraphParams graphParams = new GraphParams();
    
    @Override
    public void addDisplay(IrregularField field)
    {
        if (field != null &&
            (probesPosition != TOP && probesPosition != BOTTOM || displays.size() * 180 < windowWidth) &&
            (probesPosition != LEFT && probesPosition != RIGHT || displays.size() * 180 < windowHeight)) {
            GraphDisplay grDisp = new GraphDisplay(field, graphParams);
            grDisp.setProbesPosition(probesPosition);
            grDisp.setPointerLine(pointerLine);
            displays.add(grDisp);
            updateValueRanges();
        }
        for (ProbeDisplay display : displays) {
            GraphDisplay grDisp = (GraphDisplay) display;
            grDisp.getGraph().setExtremeValues(minima, maxima, mMinima, mMaxima, exponents);
            grDisp.getGraph().updateDisplayedArguments();
            grDisp.getGraph().updateDisplayedValues();
        }
    }
    
    public void addDisplay(IrregularField field, float[] center)
    {
        if (field != null &&
            (probesPosition != TOP && probesPosition != BOTTOM || displays.size() * 180 < windowWidth) &&
            (probesPosition != LEFT && probesPosition != RIGHT || displays.size() * 180 < windowHeight)) {
            GraphDisplay grDisp = new GraphDisplay(field, graphParams, center);
            grDisp.setProbesPosition(probesPosition);
            grDisp.setPointerLine(pointerLine);
            displays.add(grDisp);
            updateValueRanges();
        }
        for (ProbeDisplay display : displays) {
            GraphDisplay grDisp = (GraphDisplay) display;
            grDisp.getGraph().setExtremeValues(minima, maxima, mMinima, mMaxima, exponents);
            grDisp.getGraph().updateDisplayedArguments();
            grDisp.getGraph().updateDisplayedValues();
        }
        
    }
    
    public GraphDisplay pickedDisplay(int ix, int iy)
    {
        for (ProbeDisplay display : displays) {
            GraphDisplay graph = (GraphDisplay) display;
            if (graph.getGraph().pointInside(ix, iy)) 
                return graph;
        }
        return null;
    }

    private int lastIX = -1, lastIY = -1;
    
    public void showTooltip(int ix, int iy, int scrX, int scrY)
    {
        if (ix == lastIX && iy == lastIY)
            return;
        lastIX = ix;
        lastIY = iy;
        try {
            for (ProbeDisplay display : displays) {
                GraphDisplay graph = (GraphDisplay) display;
//                graph.getGraph().showTooltip(ix, iy, scrX, scrY);
            }
        } catch (Exception e) {
        }
    }
    
    protected int[] probeOffset = {30, 60};
    protected float relMargin = .025f;

    public void setRelMargin(float relMargin) {
        this.relMargin = relMargin;
    }
    
    protected int currentXPosition = 0;
    protected int currentYPosition = 0;
    protected boolean packing = false;
    
    @Override
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
        windowWidth  = width;
        windowHeight = height;
        if (displays == null || displays.isEmpty())
            return;
        ltw.update();
        GraphWorld graphWorld = ((GraphDisplay)displays.get(0)).getGraph();
        graphWorld.prepareGraph(gr, width, height);
        float sw = (.2f * width);
        float sh = (.2f * height);
        float s0 = sw;
        if (s0 > sh) s0 = sh;
        if (probesPosition == AT_POINT)
            for (int i = 0; i < displays.size(); i++) {
                GraphDisplay graph = (GraphDisplay)displays.get(i);
                graph.updateScreenCoords(ltw);
                graph.draw(gr, ltw, width, height);                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         
            }
        else {
            xSort = probesPosition == TOP || probesPosition == BOTTOM;
            for (ProbeDisplay display : displays) {
                GraphDisplay graph = (GraphDisplay) display;
                graph.updateScreenCoords(ltw);
                graph.setxSort(xSort);
            }
            Collections.sort(displays);
            int topMargin    = graphWorld.getTopMargin();
            int bottomMargin = graphWorld.getBottomMargin();
            int leftMargin   = graphWorld.getLeftMargin();
            if (probesPosition == LEFT || probesPosition == RIGHT)
                topMargin    += (int)(height * relMargin);
            if (probesPosition == TOP || probesPosition == BOTTOM)
                leftMargin   += (int)(width * relMargin);
            int rightMargin  = graphWorld.getRightMargin();
            graphAreaWidth  = graphWorld.getGraphAreaWidth();
            graphAreaHeight = graphWorld.getGraphAreaHeight() + 5;
            packing = true;
            switch (probesPosition) {
            case TOP:
            case BOTTOM:
                if (displays.size() * (graphAreaWidth + gap) + leftMargin > width) {
                    int dWidth = (width - leftMargin) / displays.size() - gap - graphAreaWidth;
                    graphParams.setGraphWidth(graphParams.getGraphWidth() + dWidth / (float)width);
                    graphAreaWidth += dWidth;
                }
                break;
            case LEFT:
            case RIGHT:
                if (displays.size() * (graphAreaHeight + gap) + topMargin > height) {
                    int dHeight = (height - topMargin) / displays.size() - gap - graphAreaHeight;
                    graphParams.setGraphHeight(graphParams.getGraphHeight() + dHeight / (float)height);
                    graphAreaHeight += dHeight;
                }
                break;
            }   
            
            graphWorld.prepareGraph(gr, width, height);
            packing = false;
            switch (probesPosition) {
            case TOP:
                currentXPosition = leftMargin + width / 256;
                currentYPosition = graphAreaHeight + topMargin + height / 256;
                break;
            case BOTTOM:
                currentXPosition = leftMargin + width / 256;
                currentYPosition = height - bottomMargin - height / 256;
                break;
            case LEFT:
                currentXPosition = leftMargin + width / 256;
                currentYPosition = graphAreaHeight + topMargin + height / 256;
                break;
            case RIGHT:
                currentXPosition = width - graphAreaWidth + rightMargin - width / 256;
                currentYPosition = graphAreaHeight + topMargin + height / 256;
                break;
            }
            int ix = 0, iy = 0;
            for (int i = 0; i < displays.size(); i++) {
                switch (probesPosition) {
                    case TOP:
                        ix = currentXPosition + gap / 2;
                        iy = currentYPosition - gap / 2;
                        currentXPosition += graphAreaWidth + gap;
                        break;
                    case BOTTOM:
                        ix = currentXPosition + gap / 2;
                        iy = currentYPosition - gap / 2;
                        currentXPosition += graphAreaWidth + gap;
                        break;
                    case LEFT:
                        ix = currentXPosition + gap / 2;
                        iy = currentYPosition + gap / 2;
                        currentYPosition += graphAreaHeight + gap;
                        break;
                    case RIGHT:
                        ix = currentXPosition - gap / 2;
                        iy = currentYPosition - gap / 2;
                        currentYPosition += graphAreaHeight + gap;
                        break;
                }
                GraphDisplay disp = (GraphDisplay)displays.get(i);
                disp.drawOnMargin(gr, ltw, width, height, 1f, i, ix, iy);  
            }
        }
        if (graphParams.isColorLegend()) {
            int[] colorLegendArea = graphWorld.computeLegendArea();
                int colorLegendX = width - colorLegendArea[0] - 10;
                int colorLegendY = height - colorLegendArea[1] - 10;
            colorLegendX = (int)(colorLegendX * graphParams.getLegendXPosition());
            colorLegendY = (int)(colorLegendY * graphParams.getLegendYPosition());
            graphWorld.drawColorLegend(colorLegendX, colorLegendY);
        }
    }

    public GraphParams getGraphParams() {
        return graphParams;
    }

    public boolean isPacking()
    {
        return packing;
    }
    
    @Override
    public void updateTimeRange()
    {
        if (graphParams.getDisplayedData() == null || graphParams.getDisplayedData().length < 1)
            return;
        startTime =  Float.MAX_VALUE;
        endTime   = -Float.MAX_VALUE;
        DisplayedData[] displayedData = graphParams.getDisplayedData();
        try {        
            for (int i = 0, j = 0; i < displayedData.length; i++) 
            if (displayedData[i].isDisplayed()) {
                int iData = displayedData[i].getIndex();
                for (ProbeDisplay display : displays) {
                    DataArray da = display.getField().getComponent(iData);
                    if (da.getStartTime() < startTime)
                        startTime = da.getStartTime();
                    if (da.getEndTime() > endTime)
                        endTime = da.getEndTime();
                }
            }
        } catch (ConcurrentModificationException e) {
        }
        if (startTime > endTime)
            startTime = endTime = 0;
    }
    
}
