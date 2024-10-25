/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.utils;

import java.util.ArrayList;
import java.util.List;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jscic.utils.NumberUtils;

/*
 * Range.java
 *
 * Created on November 19, 2003, 2:25 PM
 */
/**
 * A class for "nice" range segments. It splits a given range into "buckets" (subranges) that begin
 * and end in some "nice", round numbers, such as: <ul>
 * <li>1, 1.5, 2, 2.5, ... or </li>
 * <li>1, 2, 3, ... or </li>
 * <li>1, 2, 5, 10, 20, 50, ... etc. </li></ul>
 *
 * instead of values computed by a simple formula:
 * <code>(upper_bound - lower_bound) / segment_count)</code>, which usually gives awful numbers with
 * many digits after dot.
 *
 * This class enables to display such "nice" values in legend or use them for displaying isolines.
 *
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public class Range
{
    private static float[][] DECADES = new float[][]{
        {1},
        {1, 2, 5},
        {1, 2, 3, 4, 6, 8},
        {1, 1.5f, 2, 2.5f, 3, 3.5f, 4, 5, 6, 7, 8, 9},
        {1, 1.2f, 1.4f, 1.6f, 1.8f, 2, 2.5f, 3, 3.5f, 4, 4.5f, 5, 6, 7, 8, 9},
        {1, 1.1f, 1.2f, 1.3f, 1.4f, 1.5f, 1.6f, 1.7f, 1.8f, 1.9f, 2, 2.2f, 2.4f, 2.6f, 2.8f, 3, 3.2f, 3.4f, 3.6f, 3.8f, 4, 4.5f, 5, 5.5f, 6, 6.5f, 7, 7.5f, 8, 8.5f, 9, 9.5f}
    };
    private static float[][] EQ_DECADES = new float[][]{
        {1},
        {1, 5},
        {1, 2, 4, 6, 8},
        {1, 2, 3, 4, 5, 6, 7, 8, 9},
        {1, 1.5f, 2, 2.5f, 3, 3.5f, 4, 4.5f, 5, 5.5f, 6, 6.5f, 7, 7.5f, 8, 8.5f, 9, 9.5f},
        {1, 1.2f, 1.4f, 1.6f, 1.8f, 2, 2.2f, 2.4f, 2.6f, 2.8f, 3, 3.2f, 3.4f, 3.6f, 3.8f, 4, 4.2f, 4.4f, 4.6f, 4.8f,
         5, 5.2f, 5.4f, 5.6f, 5.8f, 6, 6.2f, 6.4f, 6.6f, 6.8f, 7, 7.2f, 7.4f, 7.6f, 7.8f, 8, 8.2f, 8.4f, 8.6f, 8.8f,
         9, 9.2f, 9.4f, 9.6f, 9.8f}
    };

    /**
     * Calculates mantissa and exponent of rounded parameter
     * @param v
     * @return int array of {mantissa, exponent} : mantissa = 1, 2 or 5,  mantissa * 10^exponent is best round approximation of v
     */
    public static final int[] fRound(double v)
    {
        int[] val = new int[2];
        val[1] = (int) floor(log10(v));
        double r = v / pow(10, val[1]);
        if (r < 2)
            r = 1;
        else if (r < 5)
            r = 2;
        else
            r = 5;
        val[0] = (int)r;
        return val;
    }
    
    /**
     * Step between ticks. It could be set to (1, 2 or 5) * 10^N, N - integer
     */
    private float step;
    /**
     * Number of ticks.
     */
    private int nsteps;
    /**
     * Original range, in contrast to {@link #range range}.
     */
    private float[] rangeOrig;
    /**
     * Calculated range - with "nice" numbers.
     */
    private float[] range;
    private static final float[] std_range = {0.f, 1.f,};
    private float[] thresholds;
    private String format = "%6.2f";

    /**
     * Creates a new instance of Range.
     * <p>
     * @param nx    suggested number of intervalsFormattedStrings (actual number of intervalsFormattedStrings can be different
     *              due to round interval step policy)
     * @param low   lower bound of the range
     * @param up    upper bound of the range
     * @param inner if false, the range will cover the <low, up> interval, if true, the range will
     *              be included in this interval
     */
    public Range(int nx, float low, float up, boolean inner)
    {
        if (low >= up) {
            low = .5f * (low + up) - 1;
            up = .5f * (low + up) + 1;
        }
        range = new float[2];
        rangeOrig = new float[2];
        rangeOrig[0] = low;
        rangeOrig[1] = up;

        int[] r = fRound((up - low) / nx);
        calculateRange(r[0], r[1], low, up, inner);
        thresholds = createLinearRange(nsteps, range[0], range[1]);
        format = formatString(range[0], range[1], nsteps, false);
    }

    /**
     * Conveniency wrapper for Range(int nx, float low, float up)
     * <p>
     * @param nx  suggested number of intervalsFormattedStrings (actual number of intervalsFormattedStrings can be different
     *            due to round interval step policy)
     * @param low lower bound of the range
     * @param up  upper bound of the range
     *            the range will be included in this interval
     */
    public Range(int nx, float low, float up)
    {
        this(nx, low, up, true);
    }

    public Range(float[] r, int width)
    {
        this(r[0], r[1], width);
    }

    /**
     * Convenience wrapper for Range
     * <p>
     * @param low   lower bound of the range
     * @param up    upper bound of the range
     * @param width of a widget (slider, colormap legend) covering the interval <low, up> that will be labeled
     *              according to the range.step and range.nsteps
     * @param inner if true, the biggest range within the [low,up] interval will be created;
     * else, the smallest range covering the [low,up] interval will be created
     */
    public Range(float low, float up, int width, boolean inner)
    {
        this((int) (max(width, 200) / 50.f), low, up, inner);
    }

    public Range(float low, float up, int width)
    {
        this(low, up, width, true);
    }

    public Range(float[] r, int width, boolean inner)
    {
        this(r[0], r[1], width, inner);
    }

    public Range()
    {
        this(std_range, 400);
    }



    /**
     * Sets {@link #step step} and calculates {@link #range range} (a computed range with "nice"
     * numbers)
     *
     * @param tx    range step
     * @param low   lower bound of the range
     * @param up    upper bound of the range
     * @param inner should be bounds included in the computed {@link #range range}?
     */
    private void calculateRange(int tx, int expTx, float low, float up, boolean inner)
    {
        step = (float)(tx * pow(10, expTx));

        if (up == low) {
            range[0] = range[1] = low;
            nsteps = 2;
        } else {
            range[0] = ((int) (low / step)) * step;
            if (range[0] < low && inner)
                range[0] += step;
            if (range[0] > low && !inner)
                range[0] -= step;

            range[1] = ((int) (up / step)) * step;
            if (range[1] < up && !inner)
                range[1] += step;
            if (range[1] > up && inner)
                range[1] -= step;

            nsteps = (int) ((range[1] - range[0]) / step);
        }
        if (nsteps < 2)
            nsteps = 2;
    }

    public int getNsteps()
    {
        return nsteps;
    }

    public float[] getRange()
    {
        return this.range;
    }

    public float[] getRangeOrig()
    {
        return this.rangeOrig;
    }

    public float getStep()
    {
        return step;
    }

    public float getLow()
    {
        return this.range[0];
    }

    public float getUp()
    {
        return this.range[1];
    }

    public float[] getThresholds()
    {
        return thresholds;
    }

    public String getFormat()
    {
        return format;
    }
    
    /**
     * rounds a given double to nearest nice value (1*10^k, 2*10^k or 5*10^k)
     * <p>
     * @param x unrounded step value
     * <p>
     * @return x rounded down to the nearest nice number
     */
    public static double roundD(double x)
    {
        int[] r = fRound(x);
        return r[0] * pow(10, r[1]);
    }

    /**
     * rounds a given float to nearest nice value (1*10^k, 2*10^k or 5*10^k)
     * <p>
     * @param x unrounded step value
     * <p>
     * @return x rounded down to the nearest nice number
     */
    public static float roundF(float x)
    {
        return (float) roundD(x);
    }

    /**
     * creates array of equally spaced floats within a given range to be used e.g. as threshold values for isolines, slider labels etc.
     * <p>
     * @param rMin low range value
     * @param rMax top range value
     * @param d    interval (usually a "round" number)
     * <p>
     * @return array of float multiples of d included in [rMin,rMax]
     */
    public static float[] createLinearRange(float rMin, float rMax, float d)
    {
        if (d <= 0 || rMax < rMin)
            return null;
        int l = (int) (rMin / d);
        if (rMin > 0)
            l += 1;
        int u = (int) (rMax / d);
        if (rMax < 0)
            u -= 1;
        if (u < l)
            return null;
        float[] t = new float[u - l + 1];
        for (int i = 0; i + l <= u; i++)
            t[i] = (l + i) * d;
        return t;
    }

    /**
     * creates array of equally spaced floats within a given range to be used e.g. as threshold values for isolines, slider labels etc.
     * <p>
     * @param nDiv     suggested number of values (since interval between values is rounded to 1*10^k, 2*10^k or 5*10^k, the
     *                 actual number of values returned can be different
     * @param rangeMin low range value
     * @param rangeMax top range value
     * <p>
     * @return array of float multiples of d included in [rMin,rMax]
     */
    public static float[] createLinearRange(int nDiv, float rangeMin, float rangeMax)
    {
        double r = rangeMax - rangeMin;
        if (r <= 0)
            r = 1;
        int iLogr = (int)floor(log10(r));
        double mr = r / pow(10., iLogr);
        float d;
        float rMin;
        float rMax;
        float[] t;
        if (nDiv < 1)
            nDiv = 1;
        while (nDiv > mr) {
            mr *= 10;
            iLogr -= 1;
        }
        mr /= nDiv;
        if (mr < 2)
            mr = 2;
        else if (mr < 5)
            mr = 5;
        else
            mr = 10;
        d = (float) mr;
        if (iLogr > 0)
            for (int i = 0; i < iLogr; i++)
                d *= 10;
        if (iLogr < 0)
            for (int i = 0; i > iLogr; i--)
                d /= 10;
        rMin = d * ((int) (rangeMin / d));
        while (rMin < rangeMin)
            rMin += d;
        rMax = d * ((int) (rangeMax / d));
        while (rMax > rangeMax)
            rMax -= d;
        int l = (int) (rMin / d) - (int) (rangeMin / d);
        int u = (int) (rMax / d) - (int) (rangeMin / d);
        if (u - l < 1)
            return new float[] {0, };
        t = new float[u - l + 1];
        for (int i = 0; i + l <= u; i++)
            t[i] = rMin + i * d;
        return t;
    }

    /**
     * creates array of logarithmically spaced floats within a given range to be used e.g. as threshold values for isolines, slider labels etc.
     * <p>
     * @param nVals                suggested number of values (since interval between values is rounded to 1*10^k, 2*10^k or 5*10^k, the
     *                             actual number of values returned can be different
     * @param rangeMin             low range value
     * @param rangeMax             top range value
     * @param equallySpacedDecades method of choosing values within a decade
     * <p>
     * @return array of logarithmically spaced values included in [rangeMin,rangeMax]
         The method computes the number of DECADES spanning [rangeMin,rangeMax], e.g. 4 DECADES [.01:.1] [.1:1], [1:10], [10:100]
         for [.01 ... 100] and divides each decade into equal (if equallySpacedDecades is true) or approximately proportional intervalsFormattedStrings
     */
    public static float[] createLogRange(int nVals, float rangeMin, float rangeMax, boolean equallySpacedDecades)
    {
        float[] logThrs = null;
        float[] decadeThrs = null;
        if (equallySpacedDecades)
            decadeThrs = EQ_DECADES[min(nVals / 2, EQ_DECADES.length - 1)];
        else
            decadeThrs = DECADES[min(nVals, DECADES.length - 1)];
        nVals = decadeThrs.length;
        try {
            if (rangeMin * rangeMax < 0) {
                rangeMax = max(abs(rangeMin), abs(rangeMax));
                rangeMin = rangeMax / 1000;
            } else {
                float u = min(abs(rangeMin), abs(rangeMax));
                rangeMax = max(abs(rangeMin), abs(rangeMax));
                if (u > 0)
                    rangeMin = u;
                else
                    rangeMin = rangeMax / 1000;
            }
            double logr0 = log10(rangeMin);
            double logr1 = log10(rangeMax);
            if (logr1 < logr0 + 1)
                logr1 = logr0 + 1;
            int iLogr0 = (int) (logr0 + 100.1) - 100;
            int iLogr1 = (int) (logr1 + 100.9) - 100;
            if (iLogr0 == iLogr1)
                iLogr1 = iLogr0 + 1;
            logThrs = new float[2 * (nVals * (iLogr1 - iLogr0) + 1) + 1];
            for (int i = iLogr0, k = 0; i < iLogr1; i++) {
                float v = (float) pow(10, i);
                for (int j = 0; j < nVals; j++, k++)
                    logThrs[k] = decadeThrs[j] * v;
            }
            logThrs[nVals * (iLogr1 - iLogr0)] = decadeThrs[0] * (float) pow(10, iLogr1);
            for (int i = 0; i < nVals * (iLogr1 - iLogr0) + 1; i++)
                logThrs[i + nVals * (iLogr1 - iLogr0) + 1] = -logThrs[i];
            logThrs[2 * (nVals * (iLogr1 - iLogr0) + 1)] = 0;
        } catch (Exception e) {
        }
        return logThrs;
    }

    public static float[] createLogRange(int nVals, float rangeMin, float rangeMax, boolean equallySpacedDecades, boolean clipToRange) {
        float[] range = createLogRange(nVals, rangeMin, rangeMax, equallySpacedDecades);
        List<Float> rangeList = new ArrayList<>();
        for (float f : range)
            if (f >= rangeMin && f <= rangeMax)
                rangeList.add(f);
        return NumberUtils.unbox(rangeList.toArray(new Float[rangeList.size()]));
    }

    public static String formatString(double low, double up, int nIntervals, boolean engineering)
    {
        if(up == low) return "%1.1f";
        double d = roundD((up - low) / nIntervals);
        int m = (int)floor(log10(max(abs(low), abs(up)))) + 1;
        int n = (int)floor(log10(d));
        int dec = max(0, -n);
        if (n < 4 && m > -2)
            return "%"+(m - n + 1)+"."+dec+"f";
        else
            return "%" + (m - n + 3) + "." + (m - n - 1) + "e";
    }
    
    public String formatString()
    {
        if(rangeOrig[1] == rangeOrig[0]) return "%1.1f";
        double d = roundD((rangeOrig[1] - rangeOrig[0]) / nsteps);
        int m = (int)floor(log10(max(abs(rangeOrig[0]), abs(rangeOrig[1])))) + 1;
        int n = (int)floor(log10(d));
        int dec = max(0, -n);
        format = n < 4 && m > -2 ?
                 "%"+(m - n + 1)+"."+dec+"f" :
                 "%" + (m - n + 3) + "." + (m - n - 1) + "e";
        return format;
    }

    public static float[] intervalVals(float r, int init, int n)
    {
        float[] intervalVals = new float[3 * n];
        r /= init;
        int intervalExponent = (int) (log10(r) + 1000) - 999;
        if (intervalExponent < 0)
            for (int i = intervalExponent; i < 0; i++)
                r *= 10;
        else if (intervalExponent > 0)
            for (int i = 0; i < intervalExponent; i++)
                r /= 10;
        int rounded = 0;
        if (r < 2)
            rounded = 2;
        else if (r < 5)
            rounded = 1;
        float[] tmpVals = new float[3 * (n + 1)];
        for (int i = n; i >= 0; i--) {
            float exponent = (float)Math.pow(10, intervalExponent - i);
            tmpVals[3 * i] = 5 * exponent;
            tmpVals[3 * i + 1] = 2 * exponent;
            tmpVals[3 * i + 1] = exponent;
        }
        System.arraycopy(tmpVals, rounded, intervalVals, 0, 3 * n);
        return intervalVals;
    }

    /**
     * creates an array of optimally formatted values of round (of the form 1*10^k, 2*10^k or 5*10^k) intervals
     * <p>
     * @param n    number of DECADES covered by the list. The list will contain 3 * n elements
     * @param init minimal number of intervals created with the highest interval value
     * @param r    range of the interval that will be subdivided
     * <p>
     * @return array of formatted interval values
     */
    public static String[] intervalsFormattedStrings(float r, int init, int n)
    {
        String[] intervalStrings = new String[3 * n];
        if (r < 1e-10)
            r = 1e-10f;
        r /= init;
        int intervalExponent = (int) floor(log10(r));
        if (intervalExponent < 0)
            for (int i = intervalExponent; i < 0; i++)
                r *= 10;
        else if (intervalExponent > 0)
            for (int i = 0; i < intervalExponent; i++)
                r /= 10;
        int rounded = 0;
        if (r < 2)
            rounded = 2;
        else if (r < 5)
            rounded = 1;
        String[] tmpStrings = new String[3 * (n + 1)];
        for (int i = n; i >= 0; i--) {
            String pre = "", post = "";
            switch (intervalExponent - i) {
                case 3:
                    post = "000";
                    break;
                case 2:
                    post = "00";
                    break;
                case 1:
                    post = "0";
                    break;
                case 0:
                    break;
                case -1:
                    pre = "0.";
                    break;
                case -2:
                    pre = "0.0";
                    break;
                case -3:
                    pre = "0.00";
                    break;
                default:
                    post = "e" + (intervalExponent - i);
                    break;
            }
            tmpStrings[3 * i] = pre + "5" + post;
            tmpStrings[3 * i + 1] = pre + "2" + post;
            tmpStrings[3 * i + 2] = pre + "1" + post;
        }
        System.arraycopy(tmpStrings, rounded, intervalStrings, 0, 3 * n);
        return intervalStrings;
    }

    public static final String format(double x)
    {
        String[] pref1 = {" ", "k", "M", "G", "T", "P", "E"};
        String[] pref0 = {" ", "m", "μ", "n", "p", "f", "a"};
        int n = (int)(Math.round(Math.log10(x))) / 3;
        double p = Math.pow(10, 3 * n);
        int k = Math.abs(n);
        if (k > 6)
            return String.format("%8.2e", x);
        else if (n >= 0)
            return String.format("%6.0f", x / p) + pref1[k];
        else
            return String.format("%6.0f", x / p) + pref0[k];
    }
    
    public static final void main(String[] args)
    {
        Range r = new Range(0f, 12345067f, 500);
        for (int i = 0; i < r.thresholds.length; i++) {
            System.out.println(r.format(r.thresholds[i]));
        }
        System.out.println("");
        r = new Range(40000000f, 62304567f, 1000);
        for (int i = 0; i < r.thresholds.length; i++) {
            System.out.println(r.format(r.thresholds[i]));
        }
        float[] rg = createLogRange(1, 1, 100000,false);
        for (int i = 0; i < rg.length; i++) 
            System.out.print(format(rg[i]) + " ");
        System.out.println("");
        rg = createLogRange(0, 1, 100000,false);
        for (int i = 0; i < rg.length; i++) 
            System.out.print(format(rg[i]) + " ");
        System.out.println("");
        
//        String[] intervalStrings;
//        System.out.println(".234");
//        intervalStrings = intervalsFormattedStrings(.234f, 1, 2);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println(".0553");
//        intervalStrings = intervalsFormattedStrings(.0553f, 5, 2);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println(".00553");
//        intervalStrings = intervalsFormattedStrings(.00553f, 10, 4);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println(".000553");
//        intervalStrings = intervalsFormattedStrings(.000553f, 5, 3);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println(".0000553");
//        intervalStrings = intervalsFormattedStrings(.0000553f, 100, 1);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println("5.34");
//        intervalStrings = intervalsFormattedStrings(5.34f, 4, 5);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println("53.4");
//        intervalStrings = intervalsFormattedStrings(53.4f, 1, 5);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println("553");
//        intervalStrings = intervalsFormattedStrings(553f, 10, 1);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println("5530");
//        intervalStrings = intervalsFormattedStrings(5530f, 10, 3);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println("55300");
//        intervalStrings = intervalsFormattedStrings(55300f, 100, 3);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println("553000");
//        intervalStrings = intervalsFormattedStrings(553000f, 10, 3);
//        for (String intervalString : intervalStrings)
//            System.out.println(intervalString);
//        System.out.println("");
//        System.out.println(""+roundD(.333));
//        System.out.println(""+roundD(.0003));
//        System.out.println(""+roundD(333.));
//        System.out.println(formatString(.0001, .002, 10, true));
//        System.out.println(formatString(.00001, .00002, 100, true));
//        System.out.println(formatString(1000000, 1000010., 100, true));
//        System.out.println(formatString(-10, 10., 100, true));
//        System.out.println(formatString(1000, 1001., 100, true));
    }
}
