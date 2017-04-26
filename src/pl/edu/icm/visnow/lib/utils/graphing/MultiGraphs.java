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
import java.util.Collections;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition.*;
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


    public void clearGraphs()
    {
        graphs.clear();
    }
    
    public void addGraph(IrregularField field)
    {
        if (field != null) {
            GraphDisplay grDisp = new GraphDisplay(field, graphParams);
            grDisp.setProbesPosition(probesPosition);
            grDisp.setPointerLine(pointerLine);
            graphs.add(grDisp);
        }
    }
    
    public void removeLastGraph()
    {
        int k = graphs.size() - 1;
        graphs.remove(k);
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
    
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
        if (graphs == null || graphs.isEmpty())
            return;
        GraphWorld graph = graphs.get(0).getGraph();
        int wmax = 0, hmax = 0;
        float sw = (.2f * width) / wmax;
        float sh = (.2f * height) / hmax;
        float s0 = sw;
        if (s0 > sh) s0 = sh;
        ltw.update();
        if (probesPosition == AT_POINT)
            for (GraphDisplay slice: graphs) {
                slice.updateScreenCoords(ltw);
                slice.draw(gr, ltw, width, height);                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         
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
            int w = graph.getGraphAreaWidth() + 5, 
                h = graph.getGraphAreaHeight() + 5;
            int ix = 0, iy = 0, hGap = width / 80, vGap = height / 80;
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
                graphs.get(i).drawOnMargin(gr, ltw, s0, width, height, i, ix, iy);  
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

    public ArrayList<GraphDisplay> getGraphs()
    {
        return graphs;
    }
    
    
}
