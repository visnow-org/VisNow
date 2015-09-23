package pl.edu.icm.visnow.lib.utils.curves;

import javax.vecmath.Point3d;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author norkap
 */


public class NaturalCubicTest {
    
    public NaturalCubicTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of calcNaturalCubic3D method, of class NaturalCubic.
     */
    @Test
    public void testCalcNaturalCubic3D_int_Point3dArr() {
        System.out.println("calcNaturalCubic3D");
        int n = 0;
        Point3d[] points = null;
        float[][][] expResult = null;
        float[][][] result = NaturalCubic.calcNaturalCubic3D(n, points);
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }

    /**
     * Test of calcNaturalCubic3D method, of class NaturalCubic.
     */
    @Test
    public void testCalcNaturalCubic3D_int_floatArrArr() {
        System.out.println("calcNaturalCubic3D");
        int n = 0;
        float[][] points = null;
        float[][][] expResult = null;
        float[][][] result = NaturalCubic.calcNaturalCubic3D(n, points);
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }

    /**
     * Test of calcNaturalCubicND method, of class NaturalCubic.
     */
    @Test
    public void testCalcNaturalCubicND() {
        System.out.println("calcNaturalCubicND");
        int n = 0;
        float[][] points = null;
        float[][][] expResult = null;
        float[][][] result = NaturalCubic.calcNaturalCubicND(n, points);
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }

    /**
     * Test of calcNaturalCubic1D method, of class NaturalCubic.
     */
    @Test
    public void testCalcNaturalCubic1D() {
        System.out.println("calcNaturalCubic1D");
        int n = 0;
        float[] x = null;
        float[][] expResult = null;
        float[][] result = NaturalCubic.calcNaturalCubic1D(n, x);
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }

    /**
     * Test of eval method, of class NaturalCubic.
     */
    @Test
    public void testEval() {
        System.out.println("eval");
        float[] c = new float[]{2, 4, 6, 8};
        float u = 0.0F;
        float expResult = 2.0F;
        float result = NaturalCubic.eval(c, u);
        assertEquals(expResult, result, 0.0);
        
        u = 1.0f;
        expResult = 20.0F;
        result = NaturalCubic.eval(c, u);
        assertEquals(expResult, result, 0.0);
    }
    
    /**
     * Test of calcCurveLength method, of class NaturalCubic.
     */
    @Test
    public void testCalcCurveLength() {
        System.out.println("calcCurveLength");
        
        Point3d start = new Point3d(0,0,0); 
       /* float[] splineX = new float[]{0,1,0,0};
        float[] splineY = new float[]{0,1,0,0};
        float[] splineZ = new float[]{0,1,0,0};
             
             

        double expResult = naiveCalcCurveLength(splineX, splineY, splineZ, start);
        double result = NaturalCubic.calcCurveLength(splineX, splineY, splineZ, start);
        assertEquals(expResult, result, 0.05);*/
        
        
        float[] splineX = new float[]{0,7,6,3};
        float[] splineY = new float[]{0,0,0,0};
        float[] splineZ = new float[]{0,0,0,0};
        double expResult = naiveCalcCurveLength(splineX, splineY, splineZ, start);
        double result = NaturalCubic.calcCurveLength(splineX, splineY, splineZ, start);
        assertEquals(expResult, result, 0.05);
        
        splineX = new float[]{0,7,6,3};
        splineY = new float[]{0,7,6,3};
        splineZ = new float[]{0,7,6,3};
        expResult = naiveCalcCurveLength(splineX, splineY, splineZ, start);
        result = NaturalCubic.calcCurveLength(splineX, splineY, splineZ, start);
        assertEquals(expResult, result, 0.05);
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }
    
    
  public static double naiveCalcCurveLength(float[] splineX, float[] splineY, float[] splineZ, Point3d start)
  {
      int nIteration = 10000;
      float u;
      double dist = 0;
      double x, y, z, xs = start.x, ys = start.y, zs = start.z;
      
      for (int i = 0; i <= nIteration; i++) {
          u = i/(float) nIteration;
          x = NaturalCubic.eval(splineX, u);
          y = NaturalCubic.eval(splineY, u);
          z = NaturalCubic.eval(splineZ, u);
          dist += Math.sqrt((x-xs)*(x-xs)+(y-ys)*(y-ys)+(z-zs)*(z-zs));
          xs = x;
          ys = y;
          zs = z;
      }
      
      return dist;
  }
}
