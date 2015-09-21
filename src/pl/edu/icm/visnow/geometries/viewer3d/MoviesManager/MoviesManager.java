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
    
    public GeometryObject createTrajectorieGeometry()
    {

        int nKeyFrames = keyFrames.size();
        Point3d[] vertsl = new Point3d[nKeyFrames];
        
        for (int i = 0; i < nKeyFrames; i++) {
            vertsl[i] = new Point3d(keyFrames.get(i).getCameraPosition());
        }
        
        ArrayList<Point3d> interpolatedPoints = interpolateWithSplineEqualDensityOnSegment(vertsl, 40);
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
        
        GeometryObject outObj = new GeometryObject("trajectorie");
        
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
        outObj.addNode(pLine);
        
        return outObj;
    }
    
      private static double calcCurveLength(float[] splineX, float[] splineY, float[] splineZ, Point3d start)
  {
      int nIteration = 10000;
      float u;
      double dist = 0;
      double x, y, z, xs = start.x, ys = start.y, zs = start.z;
      
      for (int i = 0; i <= nIteration; i++) {
          u = i/(float) nIteration;
          x = eval(splineX, u);
          y = eval(splineY, u);
          z = eval(splineZ, u);
          dist += Math.sqrt((x-xs)*(x-xs)+(y-ys)*(y-ys)+(z-zs)*(z-zs));
          xs = x;
          ys = y;
          zs = z;
      }
      
      return dist;
  }
  
/* calculates the natural cubic spline that interpolates
y[0], y[1], ... y[n]
The first segment is returned as
C[0].a + C[0].b*u + C[0].c*u^2 + C[0].d*u^3 0<=u <1
the other segments are in C[1], C[2], ...  C[n-1] */

private static float[][] calcNaturalCubic(int n, float[] x) {
    float[] gamma = new float[n+1];
    float[] delta = new float[n+1];
    float[] D = new float[n+1];
    int i;
    /* We solve the equation
       [2 1       ] [D[0]]   [3(x[1] - x[0])  ]
       |1 4 1     | |D[1]|   |3(x[2] - x[0])  |
       |  1 4 1   | | .  | = |      .         |
       |    ..... | | .  |   |      .         |
       |     1 4 1| | .  |   |3(x[n] - x[n-2])|
       [       1 2] [D[n]]   [3(x[n] - x[n-1])]
       
       by using row operations to convert the matrix to upper triangular
       and then back sustitution.  The D[i] are the derivatives at the knots.
       */
    
    gamma[0] = 1.0f/2.0f;
    for ( i = 1; i < n; i++) {
      gamma[i] = 1/(4-gamma[i-1]);
    }
    gamma[n] = 1/(2-gamma[n-1]);
    
    delta[0] = 3*(x[1]-x[0])*gamma[0];
    for ( i = 1; i < n; i++) {
      delta[i] = (3*(x[i+1]-x[i-1])-delta[i-1])*gamma[i];
    }
    delta[n] = (3*(x[n]-x[n-1])-delta[n-1])*gamma[n];
    
    D[n] = delta[n];
    for ( i = n-1; i >= 0; i--) {
      D[i] = delta[i] - gamma[i]*D[i+1];
    }

    /* now compute the coefficients of the cubics */
    float[][] C = new float[n][];

    for ( i = 0; i < n; i++) {
      C[i] = new float[]{(float)x[i], D[i], 3*(x[i+1] - x[i]) - 2*D[i] - D[i+1],
		       2*(x[i] - x[i+1]) + D[i] + D[i+1]};
    }
    return C;
  }
    
 private static float[][] calcClosedNaturalCubic(int n, float[] x) {
    float[] w = new float[n+1];
    float[] v = new float[n+1];
    float[] y = new float[n+1];
    float[] D = new float[n+1];
    float z, F, G, H;
    int k;
    /*
       [4 1      1] [D[0]]   [3(x[1] - x[n])  ]
       |1 4 1     | |D[1]|   |3(x[2] - x[0])  |
       |  1 4 1   | | .  | = |      .         |
       |    ..... | | .  |   |      .         |
       |     1 4 1| | .  |   |3(x[n] - x[n-2])|
       [1      1 4] [D[n]]   [3(x[0] - x[n-1])]
 
       */
    w[1] = v[1] = z = 1.0f/4.0f;
    y[0] = z * 3 * (x[1] - x[n]);
    H = 4;
    F = 3 * (x[0] - x[n-1]);
    G = 1;
    for ( k = 1; k < n; k++) {
      v[k+1] = z = 1/(4 - v[k]);
      w[k+1] = -z * w[k];
      y[k] = z * (3*(x[k+1]-x[k-1]) - y[k-1]);
      H = H - G * w[k];
      F = F - G * y[k-1];
      G = -v[k] * G;
    }
    H = H - (G+1)*(v[n]+w[n]);
    y[n] = F - (G+1)*y[n-1];
    
    D[n] = y[n]/H;
    D[n-1] = y[n-1] - (v[n]+w[n])*D[n]; /* This equation is WRONG! in my copy of Spath */
    for ( k = n-2; k >= 0; k--) {
      D[k] = y[k] - v[k+1]*D[k+1] - w[k+1]*D[n];
    }


    /* compute the coefficients of the cubics */
    float[][] C = new float[n+1][];
    
    for ( k = 0; k < n; k++) {
      C[k] = new float[]{(float)x[k], D[k], 3*(x[k+1] - x[k]) - 2*D[k] - D[k+1],
		       2*(x[k] - x[k+1]) + D[k] + D[k+1]};
    }
    C[n] = new float[]{(float)x[n], D[n], 3*(x[0] - x[n]) - 2*D[n] - D[0],
		     2*(x[n] - x[0]) + D[n] + D[0]};
    return C;
  }
  
  
  
    
  private static float eval(float[] c, float u) {
    return (((c[3]*u) + c[2])*u + c[1])*u + c[0];
  }
  
  private static ArrayList<Point3d> interpolateWithSplineEqualDensityOnDivision(Point3d[] points, int nPointsPerSegment)
    {
        ArrayList<Point3d> newPoints = new ArrayList<>();
        
        int nPoints = points.length;
        
        
        float[] X = new float[nPoints];
        float[] Y = new float[nPoints];
        float[] Z = new float[nPoints];
        
        for (int i = 0; i < nPoints; i++) {
            X[i] = (float)points[i].x;
            Y[i] = (float)points[i].y;
            Z[i] = (float)points[i].z;
        }
        
        float[][] splinesX = calcNaturalCubic(nPoints-1, X);
        float[][] splinesY = calcNaturalCubic(nPoints-1, Y);
        float[][] splinesZ = calcNaturalCubic(nPoints-1, Z);
        
      newPoints.add( new Point3d(eval(splinesX[0], 0), eval(splinesY[0], 0), eval(splinesZ[0], 0)));
      
      int STEPS = (int)Math.floor((float)nPointsPerSegment/nPoints);
      double rest = (double)nPointsPerSegment/nPoints - STEPS;
      double restSum = 0;
      
      
      outerloop:
      for (int i = 0; i < splinesX.length; i++) {

            for (int j = 1; j <= STEPS + Math.floor(restSum); j++) {
                float u = j / (float) (STEPS + Math.floor(restSum));
                newPoints.add( new Point3d(eval(splinesX[i], u), eval(splinesY[i], u), eval(splinesZ[0], u)));
                  if (newPoints.size()==nPointsPerSegment) {
                      break outerloop;
                  }
              }	
            if (restSum>=1) {
                restSum-=1;
            }
            restSum+=rest;
      }
        
      return newPoints;
    }
    
    private static ArrayList<Point3d> interpolateWithSplineEqualDensityOnSegment(Point3d[] points, int nPointsPerSegment)
    {
        ArrayList<Point3d> newPoints = new ArrayList<>();
        
        int nPoints = points.length;
        
        
        float[] X = new float[nPoints];
        float[] Y = new float[nPoints];
        float[] Z = new float[nPoints];
        
        for (int i = 0; i < nPoints; i++) {
            X[i] = (float)points[i].x;
            Y[i] = (float)points[i].y;
            Z[i] = (float)points[i].z;
        }
        
        float[][] splinesX = calcNaturalCubic(nPoints-1, X);
        float[][] splinesY = calcNaturalCubic(nPoints-1, Y);
        float[][] splinesZ = calcNaturalCubic(nPoints-1, Z);
        
        double radius = 0;
        for (int i = 0; i < nPoints - 1; i++) {
            radius += calcCurveLength(splinesX[i], splinesY[i], splinesZ[i], points[i]);
        }
        
        newPoints.add( new Point3d(eval(splinesX[0], 0), eval(splinesY[0], 0), eval(splinesZ[0], 0)));
        double t = radius/(nPointsPerSegment - 1);
        int sIdx = 0;
        double currentCurveLength = calcCurveLength(splinesX[sIdx], splinesY[sIdx], splinesZ[sIdx], newPoints.get(sIdx));
        double length = 0;
        float u;
        
        while(newPoints.size()<nPointsPerSegment - 1){
            
            while (length + currentCurveLength < newPoints.size() * t) {
                sIdx++;
                length+=currentCurveLength;
                currentCurveLength = calcCurveLength(splinesX[sIdx], splinesY[sIdx], splinesZ[sIdx], points[sIdx]);
            }
            
            u = (float)((newPoints.size() * t - length)/currentCurveLength);
            newPoints.add( new Point3d(eval(splinesX[sIdx], u), eval(splinesY[sIdx], u), eval(splinesZ[sIdx], u)));           

        }   
        newPoints.add( new Point3d(eval(splinesX[sIdx], 1), eval(splinesY[sIdx], 1), eval(splinesZ[sIdx], 1)));
        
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
