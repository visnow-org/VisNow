package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineStripArray;
import javax.vecmath.Point3d;
import pl.edu.icm.visnow.geometries.geometryTemplates.Glyph;
import pl.edu.icm.visnow.geometries.geometryTemplates.Templates;
import pl.edu.icm.visnow.geometries.objects.GeometryObject;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;

/**
 * @author Norbert Kapiński (norkap@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 * 
 * This class holds information about Camera parameters such as geometry, fov or light.
 * Information about scene and camera object transformations are provided through listeners mechanisms and are used to recalculate camera view, so it  remains invariant.
 * 
 */


public class MovieFrame {

    private Point3d cameraPosition;
    private GeometryObject marker = new GeometryObject("frame marker");
    protected Glyph gt = new Templates.DiamondTemplate(0);
    protected int nvertl, nvertp, nindl, nindp;
    protected int[] stripsl, stripsp, pIndexl, pIndexp, cIndexl, cIndexp;
    protected double[] vertsl, vertsp;
    protected float scale = .1f;
    protected float[] resultColors = {.3f, .6f, 1.f};
    
    public MovieFrame(Point3d cameraPosition){
        initArrays();
        setCameraPosition(cameraPosition);
    }

    public Point3d getCameraPosition() {
        return cameraPosition;
    }

    public void setCameraPosition(Point3d cameraPosition) {
        this.cameraPosition = cameraPosition;
        createPickPointGeometry();
    }
    
    protected void createPickPointGeometry()
    {
        marker.clearAllGeometry();
        IndexedLineStripArray glyph = new IndexedLineStripArray(nvertp,
                                          GeometryArray.COORDINATES | GeometryArray.COLOR_3,
                                          nindp, stripsp);

            for (int i = 0; i < gt.getNverts(); i++) {
                vertsp[3 * i] = cameraPosition.x + scale * gt.getVerts()[3 * i];
                vertsp[3 * i + 1] = cameraPosition.y + scale * gt.getVerts()[3 * i + 1];
                vertsp[3 * i + 2] = cameraPosition.z + scale * gt.getVerts()[3 * i + 2];
            }
            
        glyph.setColors(0, resultColors);
        glyph.setCoordinates(0, vertsp);
        glyph.setCoordinateIndices(0, pIndexp);
        glyph.setColorIndices(0, cIndexp);
        OpenShape3D pickLine = new OpenShape3D();
        pickLine.addGeometry(glyph);
        OpenBranchGroup pLine = new OpenBranchGroup();
        pLine.addChild(pickLine);
        marker.addNode(pLine);
    }
        
    private void initArrays()
    {
        nvertl = 2 * gt.getNverts() + 2;
        int nstripl = 2 * gt.getNstrips() + 1;
        nindl = 2 * gt.getNinds() + 2;
        stripsl = new int[nstripl];
        for (int i = 0; i < gt.getNstrips(); i++) {
            stripsl[i] = stripsl[i + gt.getNstrips()] = gt.getStrips()[i];
        }
        stripsl[2 * gt.getNstrips()] = 2;
        pIndexl = new int[nindl];
        cIndexl = new int[nindl];
        for (int i = 0; i < gt.getNinds(); i++) {
            pIndexl[i] = gt.getPntsIndex()[i];
            pIndexl[i + gt.getNinds()] = gt.getPntsIndex()[i] + gt.getNverts();
        }
        pIndexl[2 * gt.getNinds()] = 2 * gt.getNverts();
        pIndexl[2 * gt.getNinds() + 1] = 2 * gt.getNverts() + 1;
        for (int i = 0; i < nindl; i++) {
            cIndexl[i] = 0;
        }
        vertsl = new double[3 * nvertl];

        nvertp = gt.getNverts();
        int nstripp = gt.getNstrips();
        nindp = gt.getNinds();
        stripsp = new int[nstripp];
        System.arraycopy(gt.getStrips(), 0, stripsp, 0, gt.getNstrips());
        pIndexp = new int[nindp];
        cIndexp = new int[nindp];
        System.arraycopy(gt.getPntsIndex(), 0, pIndexp, 0, gt.getNinds());
        for (int i = 0; i < nindp; i++) {
            cIndexp[i] = 0;
        }
        vertsp = new double[3 * nvertp];
    }
    
    public GeometryObject getOutObject()
    {
        return marker;
    }
}
