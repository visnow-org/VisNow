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

package pl.edu.icm.visnow.lib.utils.lineProbe;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Collections;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.J3DGraphics2D;
import javax.media.j3d.LineAttributes;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.visnow.geometries.objects.generics.*;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition.*;
import pl.edu.icm.visnow.lib.utils.graphing.GraphParams;
import pl.edu.icm.visnow.lib.utils.graphing.GraphWorld;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class LinearProbeUtils extends BasicLineProbe {
    
    
    public class GraphDisplay implements Comparable
    {
        private final IrregularField fld;
        private final GraphWorld graph;
        private final OpenAppearance lineAppearance        = new OpenAppearance();
        private final int[] screenHandle                   = new int[2];
        private final OpenShape3D probeLine                = new OpenShape3D();
        private final OpenBranchGroup probeLineGroup       = new OpenBranchGroup();
        private final IndexedLineArray probeLineGeometry   = new IndexedLineArray(2,  GeometryArray.COORDINATES, 2);
        private final float[] crds                         = new float[6];
        
        public GraphDisplay(IrregularField fld, GraphParams graphParams)
        {
            int nNodes = (int)fld.getNNodes();
            probeLineGeometry.setCoordinateIndices(0, new int[]{0, 1});
            float[] c = fld.getCoords(0).getData();
            
            System.arraycopy(c, 0, crds, 0, 3);
            System.arraycopy(c, 3 * (nNodes -1), crds, 3, 3);
            probeLineGeometry.setCoordinates(0, crds);
            lineAppearance.setLineAttributes(new LineAttributes(2, LineAttributes.PATTERN_SOLID, true));
            probeLine.addGeometry(probeLineGeometry);
            probeLine.setAppearance(lineAppearance);
            probeLineGroup.addChild(probeLine);
            this.fld = fld;
            graph = new GraphWorld(graphParams);
            graph.setComputeOrig(false);
            graph.setInField(fld);
        }


        @Override
        public int compareTo(Object obj)
        {
            GraphDisplay p = (GraphDisplay)obj;
            if (xSort)
                return p.screenHandle[0] > screenHandle[0] ? -1: 1;
            else
                return p.screenHandle[1] > screenHandle[1] ? -1: 1;
        }


        public OpenBranchGroup getProbeGroup()
        {
            return probeLineGroup;
        }
        
        public void updateScreenCoords(LocalToWindow ltw)
        {
            int[] screenOrigin = new int[2];
            int[] screenEndU = new int[2];
            int[] screenEndV = new int[2];
            float[] corner = new float[3];
            int[] tmp = new int[2];
            for (int i = 0; i < 2; i++) {
                System.arraycopy(crds, 3 * i, corner, 0, 3);
                ltw.transformPt(corner, tmp);
                switch (i) {
                    case 0:
                       System.arraycopy(tmp, 0, screenOrigin, 0, 2); 
                       System.arraycopy(tmp, 0, screenHandle, 0, 2); 
                    case 1:
                       System.arraycopy(tmp, 0, screenEndU, 0, 2); 
                    case 2:
                       System.arraycopy(tmp, 0, screenEndV, 0, 2); 
                }
            }
            for (int i = 0; i < 4; i++) {
                switch (probesPosition) {
                case TOP:
                case AT_POINT:
                    if (tmp[1] < screenHandle[1])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                case BOTTOM:
                    if (tmp[1] > screenHandle[1])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                case RIGHT:
                    if (tmp[0] > screenHandle[0])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                case LEFT:
                    if (tmp[0] < screenHandle[0])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                }
            }
        }
        
        public void draw(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
            {
            gr.setTransform(new AffineTransform());
            gr.setColor(Color.WHITE);
            gr.setStroke(new BasicStroke(1));
            graph.setOrig(screenHandle[0] + probeOffset[0], screenHandle[1] - probeOffset[1]);
            graph.draw2D(gr, ltw, width, height);
            gr.drawLine(screenHandle[0] + probeOffset[0], screenHandle[1] - probeOffset[1], 
                        screenHandle[0],                  screenHandle[1]);
        }

        public void drawOnMargin(J3DGraphics2D gr, LocalToWindow ltw, float s0, int width, int height, int index)
        {
            int anchorX = 0, anchorY = 0;
            int w = graph.getGraphAreaWidth() + 5, h = graph.getGraphAreaHeight() + 5;
            int ix = 0, iy = 0, hGap = width / 80, vGap = height / 80;
            gr.setColor(Color.WHITE);
            gr.setStroke(new BasicStroke(1));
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
            graph.setOrig(ix, iy);
            graph.draw2D(gr, ltw, width, height);
            int[] graphRect = graph.getBackgroundDims();
            switch (probesPosition) {
                case TOP:
                    anchorX = graphRect[0] + graphRect[2] / 2;
                    anchorY = graphRect[1] + graphRect[3];
                    break;
                case BOTTOM:
                    anchorX = graphRect[0] + graphRect[2] / 2;
                    anchorY = graphRect[1];
                    break;
                case LEFT:
                    anchorX = graphRect[2];
                    anchorY = graphRect[1] + graphRect[3] / 2;
                    break;
                case RIGHT:
                    anchorX = graphRect[0];
                    anchorY = graphRect[1] + graphRect[3] / 2;
                    break;
            }
            gr.setColor(graphParams.getColor());
            if (pointerLine)
                gr.drawLine(anchorX, anchorY, screenHandle[0], screenHandle[1]);
            else {
                gr.setFont(new Font(Font.DIALOG, Font.BOLD, 16));
                gr.drawString(""+index, anchorX - 10, anchorY + 18);
                gr.drawString(""+index, screenHandle[0], screenHandle[1]);
            }
        }

        public GraphWorld getGraph()
        {
            return graph;
        }
        
        public IrregularField getField()
        {
            return fld;
        }

    }
    
    protected OpenBranchGroup slicesGroup    = new OpenBranchGroup();
    
    protected LocalToWindow ltw;
    protected ArrayList<GraphDisplay> graphs = new ArrayList<>();
    protected boolean xSort = false;
    protected boolean pointerLine = true;
    protected GraphPosition probesPosition = RIGHT;
    protected GraphParams graphParams = new GraphParams();

    public LinearProbeUtils()
    {
        super();
    }
    
    float[][] planeSliceExtents = new float[2][2];
    

    public void clearBillboards()
    {
        graphs.clear();
        slicesGroup.removeAllChildren();
    }
    
    public void addBillboard()
    {
        if (sliceField != null)
            graphs.add(new GraphDisplay(sliceField, graphParams));
    }

    public OpenBranchGroup getSlicesGroup()
    {
        return slicesGroup;
    }
    
    public void removeBillboard()
    {
        int k = graphs.size() - 1;
        graphs.remove(k);
    }
    
    protected int[] probeOffset = {30, 60};
    protected float relMargin = .025f;

    public void setProbesPosition(GraphPosition probePosition)
    {
        this.probesPosition = probePosition;
    }

    public void setRelMargin(float relMargin) {
        this.relMargin = relMargin;
    }

    public void setPointerLine(boolean pointerLine) {
        this.pointerLine = pointerLine;
    }
    
    protected int currentXPosition = 0;
    protected int currentYPosition = 0;
    
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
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
            for (GraphDisplay slice: graphs) 
                slice.updateScreenCoords(ltw);
            xSort = probesPosition == TOP || probesPosition == BOTTOM;
            Collections.sort(graphs);
            int topMargin    = (int)(height * relMargin) + graphs.get(0).graph.getTopMargin();
            int bottomMargin = graphs.get(0).graph.getBottomMargin();
            int leftMargin   = (int)(width * relMargin) + graphs.get(0).graph.getLeftMargin();
            int rightMargin  = graphs.get(0).graph.getRightMargin();
            int graphAreaWidth  = graphs.get(0).graph.getGraphAreaWidth();
            int graphAreaHeight = graphs.get(0).graph.getGraphAreaHeight() + 5;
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
            for (int i = 0; i < graphs.size(); i++) 
                graphs.get(i).drawOnMargin(gr, ltw, s0, width, height, i);  
        }
        if (graphParams.isColorLegend()) {
            int[] colorLegendArea = graphs.get(0).graph.computeLegendArea();
                int colorLegendX = width - colorLegendArea[0] - 10;
                int colorLegendY = height - colorLegendArea[1] - 10;
            colorLegendX = (int)(colorLegendX * graphParams.getLegendXPosition());
            colorLegendY = (int)(colorLegendY * graphParams.getLegendYPosition());
            graphs.get(0).graph.drawColorLegend(colorLegendX, colorLegendY);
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
