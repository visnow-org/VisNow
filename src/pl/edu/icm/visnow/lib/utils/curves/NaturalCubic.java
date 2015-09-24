package pl.edu.icm.visnow.lib.utils.curves;

import javax.vecmath.Point3d;

/**
 * This class provides utilities to calculate natural cubic spline interpolation.
 * 
 * @author Norbert Kapiński (norkap@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 * 
 * 
 */


public class NaturalCubic {
    
    /**
     * Creates an instance of NaturalCubic class
     */
    
    public NaturalCubic(){

    }
    
    /**
     * This method calculates splines coefficient in 3D space.
     * @param n number of splines to be calculated
     * @param points interpolation key points
     * @return array of splines coefficients
     * [] - splines1D
     * [][] - spline1D
     * [][][] - spline coefficients
     */
    
    public static float[][][] calcNaturalCubic3D(int n, Point3d[] points){

        int nPoints = points.length;
     
        float[] X = new float[nPoints];
        float[] Y = new float[nPoints];
        float[] Z = new float[nPoints];
        
        for (int i = 0; i < nPoints; i++) {
            X[i] = (float)points[i].x;
            Y[i] = (float)points[i].y;
            Z[i] = (float)points[i].z;
        }

        return new float[][][]{
            calcNaturalCubic1D(n, X),
            calcNaturalCubic1D(n, Y),
            calcNaturalCubic1D(n, Z)
        };
    }
    
    
  /**
   * calculates the natural cubic spline that interpolates y[0], y[1], ... y[n]
   * The first segment is returned as
   * C[0].a + C[0].b*u + C[0].c*u^2 + C[0].d*u^3 0<=u <1
   * the other segments are in C[1], C[2], ...  C[n-1]  
   * @param n number of knots
   * @param x points coordinates
   * @return splines 
   */

    public static float[][] calcNaturalCubic1D(int n, float[] x) {

        if(x.length<4){
            throw new IllegalArgumentException("Incorrect number of interpolation points = "+x.length+"; number of interpolation points must be greater than 3");
        }
        if(n<1||n>x.length-1){
            throw new IllegalArgumentException("Incorrect number of splines = "+n+"; number of splines must be greater than 0 and lower "+x.length);
        }
        float[] gamma = new float[n+1];
        float[] delta = new float[n+1];
        float[] D = new float[n+1];
        int i;
        /* Solve the equation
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

/**
 * This method calculates f(u) value based on a spline coefficients
 * @param c spline coefficient 
 * @param u 0<=u <1
 * @return f(u)
 */    
    
  public static float eval(float[] c, float u) {
    return (((c[3]*u) + c[2])*u + c[1])*u + c[0];
  }
    
}
