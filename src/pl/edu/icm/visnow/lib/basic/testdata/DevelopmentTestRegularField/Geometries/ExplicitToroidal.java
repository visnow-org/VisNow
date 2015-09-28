//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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
 along with GNU Classpath; see the file COPYING.  If lengthot, write to the 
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
 module.  An independent module is a module which is lengthot derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are lengthot
 obligated to do so.  If you do lengthot wish to do so, delete this
 exception statement from your version. */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.testdata.DevelopmentTestRegularField.Geometries;

import org.apache.log4j.Logger;

import static org.apache.commons.math3.util.FastMath.*;

/**
 * Represents toroidal geometry.
 * An example of explicit geometry.
 *
 * Class cannot be extended, as static methods (e.g. <tt>getName</tt>) are not inherited.
 *
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl), Warsaw University, ICM
 * @see AbstractGeometry
 */
public class ExplicitToroidal extends AbstractGeometry
{
    private static final Logger LOGGER = Logger.getLogger(ExplicitToroidal.class);

    static final boolean explicit = true;

    private final float innerRadius = 5.0f;
    private final float outerRadius = 10.0f;

    private int length;

    private final float[][] extents = {
        {-4.0f, -2.3f, -1.11f}, {2.3f, 3.9f, 4.7f}
    };

    private final float[] sizes;

    private final int nThreads = Runtime.getRuntime().availableProcessors();

    public ExplicitToroidal()
    {
        sizes = new float[]{
            extents[1][0] - extents[0][0], extents[1][1] - extents[0][1], extents[1][2] - extents[0][2]
        };
    }

    /**
     * Checks, whether one can put <tt>1</tt> as <tt>nSpace</tt> argument in <tt>compute</tt> method.
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method implemented; not doing so can result in runtime errors.
     *
     * @return The answer (boolean).
     * @see AbstractGeometry
     * @see compute
     */
    public static boolean is1D()
    {
        return true;
    }

    /**
     * Checks, whether one can put <tt>2</tt> as <tt>nSpace</tt> argument in <tt>compute</tt> method.
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method implemented; not doing so can result in runtime errors.
     *
     * @return The answer (boolean).
     * @see AbstractGeometry
     * @see compute
     */
    public static boolean is2D()
    {
        return true;
    }

    /**
     * Checks, whether one can put <tt>3</tt> as <tt>nSpace</tt> argument in <tt>compute</tt> method.
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method implemented; not doing so can result in runtime errors.
     *
     * @return The answer (boolean).
     * @see AbstractGeometry
     * @see compute
     */
    public static boolean is3D()
    {
        return true;
    }

    /**
     * Checks, whether geometry is affine.
     * Note for classes providing affine geometries: The <tt>compute</tt> method
     * should provide a valid <tt>affine</tt> array (member of <tt>AbstractGeometry</tt> class).
     *
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method (i.e. <tt>public static boolean isAffine()</tt>) implemented;
     * not doing so can result in runtime errors.
     *
     * @return The answer (boolean).
     */
    public static boolean isAffine()
    {
        return !explicit;
    }

    /**
     * Checks, whether geometry is explicit.
     * Note for classes providing explicit geometries: The <tt>compute</tt> method
     * should provide a valid <tt>coords</tt> array (member of <tt>AbstractGeometry</tt> class).
     *
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method (i.e. <tt>public static boolean isExplicit()</tt>) implemented;
     * not doing so can result in runtime errors.
     * 
     * @return The answer (boolean).
     * @see AbstractGeometry
     */
    public static boolean isExplicit()
    {
        return explicit;
    }

    /**
     * Method providing a human-readable name of geometry presented in this class.
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method implemented. Lack of this method will result in appearance
     * of (not always informative) bare class names in user interfaces.
     * 
     * @return The human-readable name of the geometry.
     * @see AbstractGeometry
     */
    public static String getName()
    {
        return "Explicit, toroidal";
    }

    /**
     * Method providing an information, whether geometry produced by the class
     * can coexist with <tt>JLargeArray</tt> (for example <tt>FloatLargeArray</tt>)
     * data.
     * All methods, that inherit from <tt>AbstractGeometry</tt> class should have
     * this method implemented. Lack of this method will most likely result in
     * runtime errors (when user will provide parameters resulting in
     * an array of length beyond maximum value of <tt>int</tt>, or
     * <tt>JLargeArrays</tt> threshold; see <tt>setMaxSizeOf32bitArray</tt> method).
     *
     * @return <tt>true</tt>, if geometry can be attached to a field with
     *         <tt>*LargeArray</tt> components.
     *         <tt>false</tt> otherwise (i.e. field can consist of components in
     *          a regular Java arrays, like <tt>float[]</tt>).
     * @see AbstractGeometry
     */
    public static final boolean hasJLargeArraysSupport()
    {
        return false;
    }
    
    /**
     * Method, that computes actual coordinates of every point in the grid.
     *
     * @param dims   An array containing the dimensions of the grid. Can be ignored
     *               (i.e. set <tt>null</tt> for affine geometries.
     * @param nSpace Number of coordinates of points in geometry structure.
     * @see pl.edu.icm.jscic.RegularField
     */
    @Override
    public void compute(int[] dims, int nSpace)
    {
        length = 1;

        for (int i = 0; i < dims.length; i++) {
            length *= dims[i];
        }

        coords = new float[length * nSpace];

        Thread[] workThreads = new Thread[nThreads];
        for (int i = 0; i < workThreads.length; i++) {
            workThreads[i] = new Thread(new ComputeThreaded(nThreads, i, dims, nSpace));
            workThreads[i].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
    }

    class ComputeThreaded implements Runnable
    {
        int nThreads;
        int iThread;

        int[] dims;
        int nSpace;

        public ComputeThreaded(int nThreads, int iThread, int[] dims, int nSpace)
        {
            this.nThreads = nThreads;
            this.iThread = iThread;

            this.dims = dims;
            this.nSpace = nSpace;
        }

        @Override
        public void run()
        {
            float r, phi, z;
            switch (nSpace) {
                case 3:
                    switch (dims.length) {
                        case 3:
                            for (int k = iThread; k < dims[2]; k += nThreads) {
                                for (int j = 0; j < dims[1]; ++j) {
                                    for (int i = 0; i < dims[0]; ++i) {
                                        r = innerRadius + (outerRadius - innerRadius) / (float) (dims[1] - 1) * (float) j;
                                        phi = 2.0f * (float) PI / (float) (dims[0] - 1) * (float) i * (1.0f / 3.0f);
                                        z = extents[0][2] + sizes[2] / (float) (dims[2] - 1) * (float) k;

                                        coords[nSpace * (i + dims[0] * (j + dims[1] * k)) + 0] = r * (float) cos(phi); // X coordinate
                                        coords[nSpace * (i + dims[0] * (j + dims[1] * k)) + 1] = r * (float) sin(phi); // Y coordinate
                                        coords[nSpace * (i + dims[0] * (j + dims[1] * k)) + 2] = z; // Z coordinate
                                    }
                                }
                            }
                            break;
                        case 2:
                            z = -12.395f;
                            for (int j = iThread; j < dims[1]; j += nThreads) {
                                for (int i = 0; i < dims[0]; ++i) {
                                    r = innerRadius + (outerRadius - innerRadius) / (float) (dims[1] - 1) * (float) j;
                                    phi = 2.0f * (float) PI / (float) (dims[0] - 1) * (float) i * (1.0f / 3.0f);

                                    coords[nSpace * (i + dims[0] * j) + 0] = z; // X coordinate
                                    coords[nSpace * (i + dims[0] * j) + 1] = r * (float) cos(phi); // Y coordinate
                                    coords[nSpace * (i + dims[0] * j) + 2] = r * (float) sin(phi); // Z coordinate
                                }
                            }
                            break;
                        case 1:
                            r = -12.532f;
                            z = -8.936f;
                            for (int i = iThread; i < dims[0]; i += nThreads) {
                                phi = 2.0f * (float) PI / (float) (dims[0] - 1) * (float) i * (1.0f / 3.0f);

                                coords[nSpace * i + 0] = r * (float) cos(phi); // X coordinate
                                coords[nSpace * i + 1] = z; // Y coordinate
                                coords[nSpace * i + 2] = r * (float) sin(phi); // Z coordinate
                            }
                            break;
                        default:
                            String message = "Unrecognized structure of \"dims\" array... dims.length = " + dims.length + ", nSpace = " + nSpace;
                            throw new RuntimeException(message);
                    }
                    break;
                case 2:
                    switch (dims.length) {
                        case 2:
                            for (int j = iThread; j < dims[1]; j += nThreads) {
                                for (int i = 0; i < dims[0]; ++i) {
                                    r = innerRadius + (outerRadius - innerRadius) / (float) (dims[1] - 1) * (float) j;
                                    phi = 2.0f * (float) PI / (float) (dims[0] - 1) * (float) i * (1.0f / 3.0f);

                                    coords[nSpace * (i + dims[0] * j) + 0] = r * (float) cos(phi); // X coordinate
                                    coords[nSpace * (i + dims[0] * j) + 1] = r * (float) sin(phi); // Y coordinate
                                }
                            }
                            break;
                        case 1:
                            r = 3.811f;
                            for (int i = iThread; i < dims[0]; i += nThreads) {
                                phi = 2.0f * (float) PI / (float) (dims[0] - 1) * (float) i * (1.0f / 3.0f);

                                coords[nSpace * i + 0] = r * (float) cos(phi); // X coordinate
                                coords[nSpace * i + 1] = r * (float) sin(phi); // Y coordinate
                            }
                            break;
                        default:
                            String message = "Unrecognized structure of \"dims\" array... dims.length = " + dims.length + ", nSpace = " + nSpace;
                            throw new RuntimeException(message);
                    }
                    break;
                case 1:
                    switch (dims.length) {
                        case 1:
                            r = -9.12f;
                            for (int i = iThread; i < dims[0]; i += nThreads) {
                                phi = 2.0f * (float) PI / (float) (dims[0] - 1) * (float) i * (1.0f / 3.0f);

                                coords[nSpace * i] = r * (float) sin(phi); // X coordinate
                            }
                            break;
                        default:
                            String message = "Unrecognized structure of \"dims\" array... dims.length = " + dims.length + ", nSpace = " + nSpace;
                            throw new RuntimeException(message);
                    }
                    break;
                default:
                    String message = "Only \"nSpace\" = 3 supported.";
                    throw new RuntimeException(message);
            }
        }
    }
}