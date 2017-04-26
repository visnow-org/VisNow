
package pl.edu.icm.visnow.lib.utils.graphing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.geom.AffineTransform;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.J3DGraphics2D;
import javax.media.j3d.LineAttributes;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.visnow.geometries.objects.generics.OpenAppearance;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition;
import static pl.edu.icm.visnow.lib.basic.mappers.LineProbe.LineProbeShared.GraphPosition.*;

/**
 *
 * @author know
 */
    
public class GraphDisplay implements Comparable
{
    private final IrregularField fld;
    private final GraphWorld graph;
    private final OpenAppearance lineAppearance        = new OpenAppearance();
    private final int[] screenHandle                   = new int[2];
    private final OpenShape3D probeLine                = new OpenShape3D();
    private final OpenBranchGroup probeLineGroup       = new OpenBranchGroup();
    private final IndexedLineArray probeLineGeometry   = new IndexedLineArray(2,  GeometryArray.COORDINATES, 2);
    private final float[] crds = new float[6];
    protected boolean xSort = false;
    protected boolean pointerLine = true;
    protected GraphPosition probesPosition = RIGHT;
    protected int[] probeOffset = {30, 60};
    protected GraphParams graphParams;    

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
        this.graphParams = graphParams;
    }

    public void setxSort(boolean xSort) {
        this.xSort = xSort;
    }

    public void setPointerLine(boolean pointerLine) {
        this.pointerLine = pointerLine;
    }

    public void setProbesPosition(GraphPosition probesPosition) {
        this.probesPosition = probesPosition;
    }

    public void setGraphParams(GraphParams graphParams) {
        this.graphParams = graphParams;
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

    public void drawOnMargin(J3DGraphics2D gr, LocalToWindow ltw, float s0, int width, int height, int index, int ix, int iy)
    {
        int anchorX = 0, anchorY = 0;
        gr.setColor(Color.WHITE);
        gr.setStroke(new BasicStroke(1));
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
    