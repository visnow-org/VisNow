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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.utils.graphing.GraphParams.GraphPosition;
import static pl.edu.icm.visnow.lib.utils.graphing.GraphParams.GraphPosition.*;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class MultiGraphs 
{
    protected LocalToWindow ltw;
    protected ArrayList<GraphDisplay> graphs = new ArrayList<>();
    protected boolean xSort = false;
    protected boolean pointerLine = true;
    protected GraphPosition probesPosition = RIGHT;
    protected GraphParams graphParams = new GraphParams();
    private float[] minima, maxima;
    private  String[] names;
    protected int windowWidth = 500, windowHeight = 500;
    protected GraphDisplay selection = null;
            
    private void updateValueRanges()
    {
        for (GraphDisplay graph : graphs) {
            Field fld = graph.getField();
            if (names == null) 
                initValueRanges(fld);
            int nNodes = (int)fld.getNNodes();
            for (DataArray da : fld.getComponents()) 
                if (da.isNumeric()) {
                    String name = da.getName();
                    for (int i = 0; i < names.length; i++) 
                        if (name.equals(names[i])) {
                            float ct = da.getCurrentTime();
                            for (float time : da.getTimeSeries()) {
                                da.setCurrentTime(time);
                                if (da.getVectorLength() == 1)
                                    for (int j = 0; j < nNodes; j++) {
                                        float v = da.getFloatElement(j)[0];
                                        if (maxima[i] < v)
                                            maxima[i] = v;
                                        if (minima[i] > v)
                                            minima[i] = v;
                                    }
                                else {
                                    float[] vns = da.getVectorNorms().getData();
                                    for (int j = 0; j < nNodes; j++) {
                                        float v = vns[j];
                                        if (maxima[i] < v)
                                            maxima[i] = v;
                                        if (minima[i] > v)
                                            minima[i] = v;
                                    }
                                }
                            }
                            da.setCurrentTime(ct);
                            break;
                        }
            }
        }
    }
    
    private void initValueRanges(Field fld)
    {
        int nCmp = fld.getNComponents();
        minima = new float[nCmp];
        maxima = new float[nCmp];
        names = new String[nCmp];
        for (int i = 0; i < nCmp; i++) {
            DataArray da = fld.getComponent(i);
            names[i] = da.getName();
        }
        Arrays.fill(minima, Float.MAX_VALUE);
        Arrays.fill(maxima, -Float.MAX_VALUE);
        
    }

    public void clearGraphs()
    {
        graphs.clear();
        minima = null;
        maxima = null;
        names = null;
        selection = null;
    }
    
    public void addGraph(IrregularField field)
    {
        if (field != null &&
            (probesPosition != TOP && probesPosition != BOTTOM || graphs.size() * 180 < windowWidth) &&
            (probesPosition != LEFT && probesPosition != RIGHT || graphs.size() * 180 < windowHeight)) {
            GraphDisplay grDisp = new GraphDisplay(field, graphParams);
            grDisp.setProbesPosition(probesPosition);
            grDisp.setPointerLine(pointerLine);
            selection = grDisp;
            graphs.add(grDisp);
            updateValueRanges();
        }
        for (GraphDisplay  grDisp : graphs)
            grDisp.getGraph().setExtremeValues(minima, maxima);
    }
    
    public void removeGraph(GraphDisplay pickedGraph)
    {
        if (graphs.isEmpty())
            return;
        if (pickedGraph == null)
            pickedGraph = graphs.get(graphs.size() - 1);
        graphs.remove(pickedGraph);
        Arrays.fill(minima, Float.MAX_VALUE);
        Arrays.fill(maxima, -Float.MAX_VALUE);
    }
    
    public GraphDisplay pickedGraph(int ix, int iy)
    {
        for (GraphDisplay graph : graphs) 
            if (graph.getGraph().pointInside(ix, iy)) {
                selection = graph;
                return graph;
            }
        return null;
    }

    public GraphDisplay getSelection()
    {
        return selection;
    }
    
    private int lastIX = -1, lastIY = -1;
    
    public void showTooltip(int ix, int iy, int scrX, int scrY)
    {
        if (ix == lastIX && iy == lastIY)
            return;
        lastIX = ix;
        lastIY = iy;
        try {
            for (GraphDisplay graph : graphs) 
                graph.getGraph().showTooltip(ix, iy, scrX, scrY);
        } catch (Exception e) {
        }
    }
    
    protected int[] probeOffset = {30, 60};
    protected float relMargin = .025f;

    public void setProbesPosition(GraphPosition probePosition)
    {
        this.probesPosition = probePosition;
        for (GraphDisplay grDisp : graphs) 
            grDisp.setProbesPosition(probesPosition);
    }

    public void setRelMargin(float relMargin) {
        this.relMargin = relMargin;
    }

    public void setPointerLine(boolean pointerLine) {
        this.pointerLine = pointerLine;
        for (GraphDisplay grDisp : graphs) 
            grDisp.setPointerLine(pointerLine);
    }
    
    protected int currentXPosition = 0;
    protected int currentYPosition = 0;
    protected boolean packing = false;
    
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
        windowWidth = width;
        windowHeight = height;
        if (graphs == null || graphs.isEmpty())
            return;
        ltw.update();
        GraphWorld graph = graphs.get(0).getGraph();
        graph.prepareGraph(gr, width, height);
        float sw = (.2f * width);
        float sh = (.2f * height);
        float s0 = sw;
        if (s0 > sh) s0 = sh;
        if (probesPosition == AT_POINT)
            for (int i = 0; i < graphs.size(); i++) {
                GraphDisplay slice = graphs.get(i);
                slice.updateScreenCoords(ltw);
                slice.draw(gr, ltw, width, height, selection == slice);                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         
            }
        else {
            xSort = probesPosition == TOP || probesPosition == BOTTOM;
            for (GraphDisplay slice: graphs) {
                slice.updateScreenCoords(ltw);
                slice.setxSort(xSort);
            }
            Collections.sort(graphs);
            int topMargin    = (int)(height * relMargin) + graph.getTopMargin();
            int bottomMargin = graph.getBottomMargin();
            int leftMargin   = (int)(width * relMargin) + graph.getLeftMargin();
            int rightMargin  = graph.getRightMargin();
            int graphAreaWidth  = graph.getGraphAreaWidth();
            int graphAreaHeight = graph.getGraphAreaHeight() + 5;
            packing = true;
            int w = graph.getGraphAreaWidth() + 5,   
                h = graph.getGraphAreaHeight() + 5;
            int hGap = width / 80, vGap = height / 80;
            switch (probesPosition) {
            case TOP:
            case BOTTOM:
                if (graphs.size() * (w + hGap) + leftMargin > width) {
                    int dWidth = (width - leftMargin) / graphs.size() - hGap - 5 - graphAreaWidth;
                    graphParams.setGraphWidth(graphParams.getGraphWidth() + dWidth / (float)width);
                    graphAreaWidth += dWidth;
                }
                break;
            case LEFT:
            case RIGHT:
                if (graphs.size() * (h + vGap) + topMargin > height) {
                    int dHeight = (height - topMargin) / graphs.size() - vGap - 5 - graphAreaHeight;
                    graphParams.setGraphHeight(graphParams.getGraphHeight() + dHeight / (float)height);
                    graphAreaHeight += dHeight;
                }
                break;
            }   
            graph.prepareGraph(gr, width, height);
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
            w = graph.getGraphAreaWidth() + 5; 
            h = graph.getGraphAreaHeight() + 5;
            int ix = 0, iy = 0;
            for (int i = 0; i < graphs.size(); i++) {
                switch (probesPosition) {
                    case TOP:
                        ix = currentXPosition + hGap / 2;
                        iy = currentYPosition - vGap / 2;
                        currentXPosition += w + hGap;
                        break;
                    case BOTTOM:
                        ix = currentXPosition + hGap / 2;
                        iy = currentYPosition - vGap / 2;
                        currentXPosition += w + hGap;
                        break;
                    case LEFT:
                        ix = currentXPosition + hGap / 2;
                        iy = currentYPosition + vGap / 2;
                        currentYPosition += h + vGap;
                        break;
                    case RIGHT:
                        ix = currentXPosition - hGap / 2;
                        iy = currentYPosition - vGap / 2;
                        currentYPosition += h + vGap;
                        break;
                }
                GraphDisplay disp = graphs.get(i);
                disp.drawOnMargin(gr, ltw, width, height, 
                                           i, ix, iy, selection == disp);  
            }
        }
        if (graphParams.isColorLegend()) {
            int[] colorLegendArea = graph.computeLegendArea();
                int colorLegendX = width - colorLegendArea[0] - 10;
                int colorLegendY = height - colorLegendArea[1] - 10;
            colorLegendX = (int)(colorLegendX * graphParams.getLegendXPosition());
            colorLegendY = (int)(colorLegendY * graphParams.getLegendYPosition());
            graph.drawColorLegend(colorLegendX, colorLegendY);
        }
    }

    public GraphParams getGraphParams() {
        return graphParams;
    }

    public boolean isPacking()
    {
        return packing;
    }
    
    public ArrayList<GraphDisplay> getGraphs()
    {
        return graphs;
    }
    
    
}
