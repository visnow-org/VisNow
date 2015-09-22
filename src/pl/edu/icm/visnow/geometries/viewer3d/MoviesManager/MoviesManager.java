package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import java.util.ArrayList;
import java.util.Arrays;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineStripArray;
import javax.vecmath.Point3d;
import javax.vecmath.Point3f;
import static net.jafama.FastMath.sqrt;
import org.apache.log4j.Logger;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.visnow.geometries.geometryTemplates.Glyph;
import pl.edu.icm.visnow.geometries.objects.GeometryObject;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.lib.utils.curves.NaturalCubic;

/**
 * This class holds and manage information about key frames of a movie.
 * 
 * @author Norbert Kapiński (norkap@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 * 
 * 
 */


public class MoviesManager {

    protected static Logger LOGGER = Logger.getLogger(MoviesManager.class);
    
    private ArrayList<MovieFrame> keyFrames;
    private int nThreads;
    private IrregularField trajectorie;
    private GeometryObject trajOutObj;
    
    private IrregularField keyFramesToIrregularField(){
        
        int nKeyFrames = keyFrames.size();
        
        /*if(nKeyFrames<4){
            return null;
        }*/
        
        int[] dims = new int[]{nKeyFrames};
        IrregularField field = new IrregularField(nKeyFrames);
        
        float[] data = new float[nKeyFrames * 3];
        int idx = 0, i=0;
        Point3d p;
        int[] nodes = new int[nKeyFrames];
        for (MovieFrame keyFrame : keyFrames) {
            p = keyFrame.getCameraPosition();
            data[idx] = (float) p.x;
            data[idx + 1] = (float) p.y;
            data[idx + 2] = (float) p.z;
            idx+=3;
            nodes[i] = i;
            i++;
        }
        
        FloatLargeArray coords = new FloatLargeArray(data);
        field.addCoords(coords);
        byte[] orientations = new byte[nKeyFrames];
        Arrays.fill(orientations, (byte)1);
        
        CellArray ca = new CellArray(CellType.SEGMENT, nodes, null, null);
        CellSet cs = new CellSet("trajectorie");
        
        cs.addCells(ca);
        field.addCellSet(cs);
        
        return field;
    }
    
    public GeometryObject createTrajectorieGeometry(boolean isClosed, int nKnots)
    {

        int nKeyFrames = keyFrames.size();
        Point3d[] vertsl;
        if(isClosed){
            vertsl = new Point3d[nKeyFrames + 1];
            vertsl[nKeyFrames] = new Point3d(keyFrames.get(0).getCameraPosition());
        }else{
            vertsl = new Point3d[nKeyFrames];
        }
        
        for (int i = 0; i < nKeyFrames; i++) {
            vertsl[i] = new Point3d(keyFrames.get(i).getCameraPosition());
        }

        ArrayList<Point3d> interpolatedPoints = interpolateCameraTrajectory(vertsl, nKnots);
        int nFrames = interpolatedPoints.size();
        
        Point3d[] nVertsl = new Point3d[nFrames];
        
        for (int i = 0; i < nFrames; i++) {
            nVertsl[i] = new Point3d(interpolatedPoints.get(i));
        }
        
        int[] pIndexl = new int[2*(nFrames - 1)];
        
        for (int i = 0; i < nFrames - 1; i++) {
            pIndexl[2*i] = i;
            pIndexl[2*i + 1] = i+1;
        }
        
        trajOutObj = new GeometryObject("trajectory");
        
        int[] stripsl = new int[nFrames - 1];
        for (int i = 0; i < stripsl.length; i++) {
            stripsl[i] = 2;
        }

        IndexedLineStripArray glyph = new IndexedLineStripArray(nFrames,
                                          GeometryArray.COORDINATES,
                                          2 * nFrames, stripsl);
        
        glyph.setCoordinates(0, nVertsl);
        glyph.setCoordinateIndices(0, pIndexl);
        //glyph.setColorIndices(0, cIndexl);
        OpenShape3D pickLine = new OpenShape3D();
        pickLine.addGeometry(glyph);
        OpenBranchGroup pLine = new OpenBranchGroup();
        pLine.addChild(pickLine);
        trajOutObj.addNode(pLine);
        
        return trajOutObj;
    }
    
  
    
    private static ArrayList<Point3d> interpolateCameraTrajectory(Point3d[] points, int nPointsPerSegment)
    {
        ArrayList<Point3d> newPoints = new ArrayList<>();
        
        int nPoints = points.length;
        
        float[][][] splines = NaturalCubic.calcNaturalCubic3D(nPoints-1, points);
        
        float[][] splinesX = splines[0];
        float[][] splinesY = splines[1];
        float[][] splinesZ = splines[2];
        
        double radius = 0;
        for (int i = 0; i < nPoints - 1; i++) {
            radius += NaturalCubic.calcCurveLength(splinesX[i], splinesY[i], splinesZ[i], points[i]);
        }
        
        newPoints.add( new Point3d(NaturalCubic.eval(splinesX[0], 0), NaturalCubic.eval(splinesY[0], 0), NaturalCubic.eval(splinesZ[0], 0)));
        double t = radius/(nPointsPerSegment - 1);
        int sIdx = 0;
        double currentCurveLength = NaturalCubic.calcCurveLength(splinesX[sIdx], splinesY[sIdx], splinesZ[sIdx], newPoints.get(sIdx));
        double length = 0;
        float u;
        
        while(newPoints.size()<nPointsPerSegment - 1){
            
            while (length + currentCurveLength < newPoints.size() * t) {
                sIdx++;
                length+=currentCurveLength;
                currentCurveLength = NaturalCubic.calcCurveLength(splinesX[sIdx], splinesY[sIdx], splinesZ[sIdx], points[sIdx]);
            }
            
            u = (float)((newPoints.size() * t - length)/currentCurveLength);
            newPoints.add( new Point3d(NaturalCubic.eval(splinesX[sIdx], u), NaturalCubic.eval(splinesY[sIdx], u), NaturalCubic.eval(splinesZ[sIdx], u)));           

        }   
        newPoints.add( new Point3d(NaturalCubic.eval(splinesX[sIdx], 1), NaturalCubic.eval(splinesY[sIdx], 1), NaturalCubic.eval(splinesZ[sIdx], 1)));
        
      return newPoints;
    }
    
    /**
     * init key frame list
     */
    public MoviesManager(){
        keyFrames = new ArrayList<>();
    }
    
    
    
    /**
     * adds new frame to the key frames list
     * @param frame new frame
     */
    public void addKeyFrame(MovieFrame frame)
    {
        keyFrames.add(frame);
    }
    /**
     * removes frame from the key frames list
     * @param idx index of the frame to be removed
     */
    public void removeKeyFrame(int idx)
    {
        if(idx>=0 || idx<keyFrames.size()){
            keyFrames.remove(idx);
        }else{
            LOGGER.error(new IndexOutOfBoundsException("idx"+idx+"; size of keyFrames list = "+keyFrames.size()));
        }
    }

    /**
     * Key frames list.
     * @return key frames list 
     */
    
    public ArrayList<MovieFrame> getKeyFrames() {
        return keyFrames;
    }

    public IrregularField getTrajectorie() {
        return trajectorie;
    }
    
    public GeometryObject getTrajectoryObject() {
        return trajOutObj;
    }
    
    public void createInterpolatedCameraTrajectoryFromKeyFrames(){
        nThreads = pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        trajectorie = keyFramesToIrregularField();
        
        //if(field != null){
        /*for (int n = 0; n < nThreads; n++) {
                    workThreads[n] = new Thread(new ComputeRegularFieldStreamlines.InterpolateTo3DLines(n, nThreads, 
                                          dims, nSrc, nBackward, nForward, 
                                          upCoords, downCoords, indices,
                                          inData, inVlens, outData));
                workThreads[n].start();
            }
            for (Thread workThread : workThreads){
                try {
                    workThread.join();
                } catch (InterruptedException e) {
                    LOGGER.error("Trajectory interpolation failed", e);
                }
            }*/
        //}
    }
}
