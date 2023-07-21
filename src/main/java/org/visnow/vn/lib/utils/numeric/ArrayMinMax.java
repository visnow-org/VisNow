// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
 // </editor-fold> 

package org.visnow.vn.lib.utils.numeric;

/**
 * simple utility met hods for finding minima i maxima in arrays
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ArrayMinMax
{

    private ArrayMinMax()
    {
    }
    
    /**
     * computes minimal value of a float array
     * @param x any float array
     * @return minimal element of x or +infinity if x is null or empty
     */
    public static float min(float[] x)
    {
        if (x == null || x.length == 0)
            return Float.POSITIVE_INFINITY;
        float m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.min(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a float array
     * @param x any float array
     * @return minimal element of x or -infinity if x is null or empty
     */
    public static float max(float[] x)
    {
        if (x == null || x.length == 0)
            return Float.NEGATIVE_INFINITY;
        float m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.max(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a double array
     * @param x any double array
     * @return minimal element of x or +infinity if x is null or empty
     */
    public static double min(double[] x)
    {
        if (x == null || x.length == 0)
            return Double.POSITIVE_INFINITY;
        double m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.min(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a double array
     * @param x any double array
     * @return maximal element of x or +infinity if x is null or empty
     */
    public static double max(double[] x)
    {
        if (x == null || x.length == 0)
            return Double.NEGATIVE_INFINITY;
        double m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.max(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a int array
     * @param x any int array
     * @return minimal element of x or +infinity if x is null or empty
     */
    public static int min(int[] x)
    {
        if (x == null || x.length == 0)
            return Integer.MIN_VALUE;
        int m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.min(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a int array
     * @param x any int array
     * @return minimal element of x or +infinity if x is null or empty
     */
    public static int max(int[] x)
    {
        if (x == null || x.length == 0)
            return Integer.MIN_VALUE;
        int m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.max(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a long array
     * @param x any long array
     * @return minimal element of x or +infinity if x is null or empty
     */
    public static long min(long[] x)
    {
        if (x == null || x.length == 0)
            return Long.MIN_VALUE;
        long m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.min(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal value of a long array
     * @param x any long array
     * @return minimal element of x or +infinity if x is null or empty
     */
    public static long max(long[] x)
    {
        if (x == null || x.length == 0)
            return Long.MIN_VALUE;
        long m = x[0];
        for (int i = 1; i < x.length; i++) 
            m = Math.max(m, x[i]);
        return m;
    }
    
    /**
     * computes minimal and maximal value of a float array
     * @param x any float array
     * @return an array of minimum and maximum of x or +infinity and -infinity if x is null or empty
     */
    public static float[] minmax(float[] x)
    {
        return new float[] { min(x), max(x)};
    }
    
    /**
     * computes minimal and maximal value of a float array
     * @param x any float array
     * @return an array of minimum and maximum of x or +infinity and -infinity if x is null or empty
     */
    public static int[] minmax(int[] x)
    {
        return new int[] { min(x), max(x)};
    }
    
    /**
     * computes minimal and maximal value of a double array
     * @param x any double array
     * @return an array of minimum and maximum of x or +infinity and -infinity if x is null or empty
     */
    public static double[] minmax(double[] x)
    {
        return new double[] { min(x), max(x)};
    }
    
    /**
     * computes minimal and maxima value of a long array
     * @param x any long array
     * @return an array of minimum and maximum of x or +infinity and -infinity if x is null or empty
     */
    public static long[] minmax(long[] x)
    {
        return new long[] { min(x), max(x)};
    }
}
