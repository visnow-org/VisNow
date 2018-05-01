package pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology;

/**
 *
 * @author know
 */


abstract public class TopologyCore
{
    public enum Singularity {NONE, 
                             SOURCE2D, SOURCE_VORTEX2D, SADDLE, SINK_VORTEX2D, SINK2D, 
                             SOURCE3D, SOURCE_VORTEX3D, SADDLE_2, SADDLE_2_VORTEX, SADDLE_1, SADDLE_1_VORTEX, SINK_VORTEX3D, SINK3D, 
                             DEGENERATE};
    
    /**
     * tries to find singular point (a zero of the vector field V in a simplex; if found, returns its type and fills eigenvals and eigenvects by corresponding data, else returns NONE
     * @param coords Cartesian coordinates (in R^2 or R^3) of the simplex vertices
     * @param vals   vectors at triangle vertices (2D or 3D according to the simplex dimension
     * @param zero   coordinates of zero (if a zero exists) - must be float[2] or float[3] on input
     * @param eigenvals   eigenvalues of DV at zero (in Cartesian coordinates) - must be float[2] or float[3] on input
     * @param eigenvects  eigenvectors of DV at zero (in Cartesian coordinates) - must be float[2][2] or float[3][3] on input
     * @return 
     */
    abstract public Singularity localVectorFieldBehavior(float[][] coords, float[][] vals, float[] zero, float[] eigenvals, float[][] eigenvects);
    
}
