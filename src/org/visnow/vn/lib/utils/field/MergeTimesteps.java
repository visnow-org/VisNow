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

package org.visnow.vn.lib.utils.field;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import org.visnow.jscic.Field;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.DataArray;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.FieldSchema;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.jscic.dataarrays.DataArrayType;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class MergeTimesteps
{

    /**
     * checks if time data for t0 and t1 are the same assuming that timeSteps
     * is an array of (possibly merged) time moments of one or more TimeData
     * @param timeSteps array of (possibly merged) time moments
     * @param t0 first time moment
     * @param t1 second time moment
     * @return true if data for t0 and t1 are equal (timeData has length 1, that is data are time independent
     * or both t0 and t1 are less than all time steps or both t0 and t1 are greater than all time steps;
     * in some specific cases of improperly merged time sequences a false negative answer can be given but both
     * version of mergedTimeSteps below provide correct data
     */
    public static boolean areTimeMomentsEquivalent(float[] timeSteps, float t0, float t1)
    {
        if (timeSteps.length < 2)
            return true;
        float min =  Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        for (float timeStep : timeSteps) {
            if (min > timeStep) min = timeStep;
            if (max < timeStep) max = timeStep;
        }
        if (t0 < min && t1 < min)
            return true;
        return t0 > max && t1 > max;
    }

    /**
     * creates the set-theoretical sum of all timesteps arrays (of all components and pseudocomponents) in the input field
     * @param fldSchema any fieldSchema
     * @return an ordered array of all timesteps of all time dependent components, mask (if present) and coords(if present).
     * Time independent data are ignored.
     * When the field is not time dependent the {0} array is returned.
     */
    public static float[] mergedTimeSteps(FieldSchema fldSchema)
    {
        Set<Float> tmp = new LinkedHashSet<>();

        for (DataArraySchema compSch : fldSchema.getComponentSchemas())
            if (compSch.getTimeDataSchema().getTimesAsList().size() > 1)
                tmp.addAll(compSch.getTimeDataSchema().getTimesAsList());
        for (DataArraySchema compSch : fldSchema.getPseudoComponentSchemas())
            if (compSch.getTimeDataSchema().getTimesAsList().size() > 1)
                tmp.addAll(compSch.getTimeDataSchema().getTimesAsList());
        if (tmp.isEmpty())
            tmp.add(0f);
        float[] tSteps = new float[tmp.size()];
        int k = 0;
        for (Float t : tmp) {
            tSteps[k] = t;
            k += 1;
        }
        Arrays.sort(tSteps);
        return tSteps;
    }

    /**
     * creates the set-theoretical sum of tha timesteps arrays of selected components and pseudocomponents in the input field
     * @param fld any field
     * @param selectedComponents names of of selected components and  pseudocomponents
     * @return an ordered array of all timesteps of all time dependent components, mask (if present) and coords(if present).
     * Time independent data are ignored.
     * When the field is not time dependent the {0} array is returned.
     */
    public static float[] mergedTimeSteps(Field fld, String[] selectedComponents)
    {
        Set<Float> tmp = new LinkedHashSet<>();

        for (String compName : selectedComponents) {
            if (fld.getSchema().getComponentSchema(compName) == null) {
                if ((compName.toLowerCase().endsWith("coords") ||
                     compName.toLowerCase().endsWith("coordinates")) &&
                     fld.hasCoords())
                    tmp.addAll(fld.getCoords().getTimeDataSchema().getTimesAsList());
                if ((compName.toLowerCase().endsWith("mask") ||
                     compName.toLowerCase().endsWith("valid")) &&
                     fld.hasMask())
                    tmp.addAll(fld.getMask().getTimeDataSchema().getTimesAsList());
            }
            if (fld.getSchema().getComponentSchema(compName).getTimeDataSchema().getTimesAsList().size() > 1)
                tmp.addAll(fld.getSchema().getComponentSchema(compName).getTimeDataSchema().getTimesAsList());
        }
        if (tmp.isEmpty())
            tmp.add(0f);
        float[] tSteps = new float[tmp.size()];
        int k = 0;
        for (Float t : tmp) {
            tSteps[k] = t;
            k += 1;
        }
        Arrays.sort(tSteps);
        return tSteps;
    }

    /**
     * checks if a float array is (up to the given precision) an arithmetic sequence
     * @param a float array to be checked
     * @param precision an array element a[i] is accepted when it differs from the i-th element of the arithmetic sequence less then by precision*array extent
     * @return true if (up to precision) a is an arithmetic sequence
     */
    public static boolean isArithmeticSequence(float[] a, float precision)
    {
        if (a == null || a.length == 0)
            return false;
        if (a.length == 1)
            return true;
        int k = a.length - 1;
        float d = precision * Math.abs(a[k] - a[0]);
        for (int i = 0; i < a.length; i++)
            if (Math.abs(a[i] - ((i * a[k]) + (k-i) * a[0]) / k) > d)
                return false;
        return true;
    }



    /**
     * Checks compatibility of two DataArraySchemas.
     *
     * @param s0                  DataArraySchema to be checked for compatibility
     * @param s1                  DataArraySchema to be checked for compatibility
     *
     * @return true if name, type, veclen and units of s are compatible
     */
    public static boolean weaklyCompatible(DataArraySchema s0, DataArraySchema s1)
    {
        return s0.getType()         == s1.getType() &&
               s0.getVectorLength() == s1.getVectorLength() &&
               s0.getNElements() == s1.getNElements() &&
               ((s0.getUnit() == null && s1.getUnit() == null) ||
                (s0.getUnit() != null && s1.getUnit() != null &&
                 s0.getUnit().equals(s1.getUnit()))) &&
               ((s0.getMatrixDims() == null && s1.getMatrixDims() == null) ||
                (s0.getMatrixDims() != null && s1.getMatrixDims() != null &&
                 Arrays.equals(s0.getMatrixDims(), s1.getMatrixDims()))) &&
               s0.isSymmetric() == s1.isSymmetric();
    }

    /**
     * Checks compatibility of two DataArrays.
     *
     * @param s0                  DataArray to be checked for compatibility
     * @param s1                  DataArray to be checked for compatibility
     *
     * @return true if name, type, veclen and units of s are compatible
     */
    public static boolean weaklyCompatible(DataArray s0, DataArray s1)
    {
        return weaklyCompatible(s0.getSchema(), s1.getSchema());
    }

    public static Field mergeTimesteps(Field outField, Field inField1,
                                       boolean mergeCoords,
                                       boolean mergeData,
                                       boolean mergeMasks,
                                       boolean appendTime)
    {
        float maxt = -Float.MAX_VALUE;
        float t;
        if (outField == null) {
            outField = inField1.cloneDeep();
            if (outField.getCoords() == null)
                outField.addCoords(((RegularField)outField).getCoordsFromAffine());
            return outField;
        }
        if (inField1.getNNodes() == outField.getNNodes()) {
            if (mergeCoords) {
                TimeData outCoords = outField.getCoords();
                float endTime = outCoords.getEndTime();
                TimeData inCoords = inField1.getCoords();
                if (inCoords == null) {
                    inCoords = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
                    inCoords.setValue(((RegularField)inField1).getCoordsFromAffine(), 0);
                }
                int nSteps = inCoords.getNSteps();
                float startTime = inCoords.getStartTime();
                for (int i = 0; i < nSteps; i++) {
                    t = inCoords.getTime(i);
                    if (appendTime)
                        t += endTime + 1 - startTime;
                    outCoords.setValue(inCoords.getValues().get(i), t);
                    maxt = max(maxt, t);
                }
            }

            if (mergeMasks && outField.getMask() != null && inField1.getMask() != null) {
                TimeData outMasks = outField.getMask();
                float endTime = outMasks.getEndTime();
                TimeData inMasks = inField1.getMask();
                int nSteps = inMasks.getNSteps();
                float startTime = inMasks.getStartTime();
                for (int i = 0; i < nSteps; i++) {
                    t = inMasks.getTime(i);
                    if (appendTime)
                        t += endTime + 1 - startTime;
                    outMasks.setValue(inMasks.getValues().get(i), t);
                    maxt = max(maxt, t);
                }
            }

            if (mergeData) {
                for (int iData = 0; iData < inField1.getNComponents(); iData++) {
                    DataArray inDA = inField1.getComponent(iData);
                    DataArray outDA = outField.getComponent(inDA.getName());
                    if (outDA == null) {
                        outField.addComponent(inDA.cloneDeep());
                        continue;
                    }
                    if (weaklyCompatible(outDA, inDA)) {
                        float startTime, endTime;
                        int nSteps;
                        TimeData bOutData = outDA.getTimeData();
                        endTime = bOutData.getEndTime();
                        TimeData bInData =  inDA.getTimeData();
                        nSteps = bInData.getNSteps();
                        startTime = bInData.getStartTime();
                        for (int i = 0; i < nSteps; i++) {
                            t = bInData.getTime(i);
                            if (appendTime)
                                t += endTime + 1 - startTime;
                            bOutData.setValue(bInData.getValues().get(i), t);
                            maxt = max(maxt, t);
                        }
                    }
                }
            }
        }
        outField.setCurrentTime(maxt);
        return outField;
    }
}
