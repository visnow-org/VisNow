//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
//</editor-fold>
package org.visnow.vn.lib.utils.statistics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Vector;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.DataContainer;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.vn.lib.utils.MergeTimeSeries;

/**
 *
 * @author know
 */
public class StatisticsDataCombiner
{

    private static class VectorComponentData
    {
        final String name;
        final int vLen;
        final int[] components;

        public VectorComponentData(String name, int vLen, int[] components)
        {
            this.name = name;
            this.vLen = vLen;
            this.components = components;
        }
    }


    private static final String[][][] STAT_NAMES =
       {{{"minimum", "min"},
         {"quartile1","q1"},
         {"median", "med"},
         {"quartile3","q3"},
         {"maximum", "max"}},
        {{"minimum", "min"},
         {"average","avg"},
         {"sigma", "std_dev", "stddev", "stdev"},
         {"maximum", "max"}}};
    private static final String[] CONSOLIDATED_STAT_NAMES =
       {"minimum", "min","quartile1","q1","median", "med", "quartile3","q3", "maximum", "max",
        "average","avg", "sigma", "std_dev", "stddev", "stdev"};

    private static final String[] SAMPLE_SIZE_SYNONYMS =
         {"sample_size", "sample_count", "sample", "count"};

    private static String[][] initNames(Vector<String> inNames)
    {
        Set<String>  prefixedNames = new HashSet<>();
        Set<String> postfixedNames = new HashSet<>();
        for (String name : inNames) {
            for (String synonym : CONSOLIDATED_STAT_NAMES) {
                if (name.startsWith(synonym)) {
                    prefixedNames.add(name.substring(synonym.length()));
                    break;
                }
                if (name.endsWith(synonym) && name.length() > synonym.length()) {
                    postfixedNames.add(name.substring(0, name.length() - synonym.length()));
                    break;
                }
            }
        }
        // prefixedNames are now strings that occur with any of allowed prefixes in the vectir inNames
        // postfixedNames are now strings that occur with any of allowed postfixes in the vectir inNames

        String[] preNames  = new String[prefixedNames.size()];
        preNames = prefixedNames.toArray(preNames);
        String[][][] preComponentNames  = new String[preNames.length][STAT_NAMES.length][];

        String[] postNames = new String[postfixedNames.size()];
        postNames = postfixedNames.toArray(postNames);
        String[][][] postComponentNames = new String[postNames.length][STAT_NAMES.length][];

        // preComponentNames[i][j][k] will be set to:
        // prefix+preNames[i], where prefix is one of STAT_NAMES[j][k] synonyms (e.g. min/minimum)
        // and prefix+preNames[i] has been found in the vector inNames when k < number of statistic components of the type j
        // preComponentNames[i][j][STAT_NAMES[j].length] will be set to:
        // prefix+preNames[i], where prefix is one of SAMPLE_SIZES_SYNONYMS synonyms (e.g. sample/count)
        // and prefix+preNames[i] has been found in the vector inNames

        for (int j = 0; j < STAT_NAMES.length; j++) {
            for (int i = 0; i < preNames.length; i++) {
                preComponentNames[i][j] = new String[STAT_NAMES[j].length + 2];
                Arrays.fill(preComponentNames[i][j], "");
            }
            for (int i = 0; i < postNames.length; i++) {
                postComponentNames[i][j] = new String[STAT_NAMES[j].length + 2];
                Arrays.fill(postComponentNames[i][j], "");
            }
        }

        // postComponentNames are defined as preComponentNames

        for (int i = 0; i < preComponentNames.length; i++) {
            String preName = preNames[i];
            for (String name : inNames) {
                if (!name.endsWith(preName))
                    continue;
                for (int iVersion = 0; iVersion < STAT_NAMES.length; iVersion++) {
                    String[][] version = STAT_NAMES[iVersion];
                    varsLoop:
                    for (int iVar = 0; iVar < version.length; iVar++) {
                        String[] var = version[iVar];
                        for (int j = 0; j < var.length; j++)
                            if (name.equals(var[j] + preName)) {
                                preComponentNames[i][iVersion][iVar] = name;
                                preComponentNames[i][iVersion][preComponentNames[i][iVersion].length - 1] = preName;
                                break;
                            }
                    }
                    for (String synonym : SAMPLE_SIZE_SYNONYMS)
                        if (name.equals(synonym + preName))
                            preComponentNames[i][iVersion][version.length] = synonym;
                }
            }
        }

        for (int i = 0; i < postComponentNames.length; i++) {
            String postName = postNames[i];
            for (String name : inNames) {
                if (!name.startsWith(postName))
                    continue;
                for (int iVersion = 0; iVersion < STAT_NAMES.length; iVersion++) {
                    String[][] version = STAT_NAMES[iVersion];
                    varsLoop:
                    for (int iVar = 0; iVar < version.length; iVar++) {
                        String[] var = version[iVar];
                        for (int j = 0; j < var.length; j++)
                            if (name.equals(postName + var[j])) {
                                postComponentNames[i][iVersion][iVar] = name;
                                postComponentNames[i][iVersion][postComponentNames[i][iVersion].length - 1] = postName;
                                break;
                            }
                    }
                    for (String synonym : SAMPLE_SIZE_SYNONYMS)
                        if (name.equals(postName + synonym))
                            postComponentNames[i][iVersion][version.length] = synonym;
                }
            }
        }

        Vector<String[]> selectedStats = new Vector<>();
        for (String[][] preComponentName : preComponentNames)
            for (String[] vars : preComponentName) {
                int found = 0;
                for (int j = 0; j < vars.length - 2; j++)
                    if (!vars[j].isEmpty())
                        found += 1;
                if (found == vars.length - 2)
                    selectedStats.add(vars);
            }
        for (String[][] postComponentName : postComponentNames)
            for (String[] vars : postComponentName) {
                int found = 0;
                for (int j = 0; j < vars.length - 2; j++)
                    if (!vars[j].isEmpty())
                        found += 1;
                if (found == vars.length - 2)
                    selectedStats.add(vars);
            }

        String[][] componentNames = new String[selectedStats.size()][];
        for (int i = 0; i < componentNames.length; i++) {
            componentNames[i] = selectedStats.get(i);
            for (int j = 0; j < componentNames[i].length; j++)
                System.out.printf("%12s",  componentNames[i][j]);
            System.out.println("  " + componentNames[i].length + " items");
        }

        return componentNames;
    }

    private static void findStatisticsDataInContainer(DataContainer inData)
    {
        int nInData = inData.getNComponents();
        if(nInData < 5)
            return;
        int nElements = (int)inData.getNElements();
        Vector<String> inNames = new Vector<>();
        for (DataArray da : inData.getComponents())
            if (da.isNumeric() && da.getType() != DataArrayType.FIELD_DATA_COMPLEX && da.getVectorLength() == 1)
                inNames.add(da.getName());

        String[][] statCompNames = initNames(inNames);
        if (statCompNames == null || statCompNames.length == 0)
            return;
        for (String[] statNames : statCompNames) {
            int vLen = statNames.length - 1;
            if (statNames[vLen - 1] == null || statNames[vLen - 1].isEmpty())
                vLen -= 1;
            DataArray[] mergedData = new DataArray[vLen];
            for (int i = 0; i < mergedData.length; i++)
                mergedData[i] = inData.getComponent(statNames[i]);
            ArrayList<Float> timeline = MergeTimeSeries.mergeTimeSteps(mergedData);
            TimeData out = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
            for (Float time : timeline) {
                float[] stats = new float[vLen * nElements];
                for (int i = 0; i < vLen; i++) {
                    float[] data = inData.getComponent(statNames[i]).getRawArray(time).getFloatData();
                    for (int j = 0; j < nElements; j++)
                        stats[vLen * j + i] = data[j];
                }
                out.setValue(new FloatLargeArray(stats), time);
            }
            DataArray outDA = DataArray.create(out, vLen, statNames[statNames.length - 1] + "stats");
            outDA.setUnit(inData.getComponent(statNames[0]).getUnit());
            if (statNames.length == 6)
                outDA.setUserData(statNames[vLen] == null || statNames[vLen].isEmpty() ?
                                  new String[]{"statistics","min","avg","sigma","max"} :
                                  new String[]{"statistics","min","avg","sigma","max","count"});
            else
                outDA.setUserData(statNames[vLen] == null || statNames[vLen].isEmpty() ?
                                  new String[]{"statistics","min","q1","med","q3","max"} :
                                  new String[]{"statistics","min","q1","med","q3","max","count"});
            inData.addComponent(outDA);
        }
    }

    public static RegularField findStatistics(RegularField inField)
    {
        RegularField outField = inField.cloneShallow();
        findStatisticsDataInContainer(outField);
        return outField;
    }

    public static IrregularField findStatistics(IrregularField inField)
    {
        IrregularField outField = inField.cloneShallow();
        findStatisticsDataInContainer(outField);
        return outField;
    }

    public static PointField findStatistics(PointField inField)
    {
        PointField outField = inField.cloneShallow();
        findStatisticsDataInContainer(outField);
        return outField;
    }

    public static void main(String[] args)
    {
        Vector<String> cNames = new Vector<>();
        Collections.addAll(cNames, new String[] {"a",
                                                 "a_count", "a_min", "a_q1", "a_median", "a_q3", "a_max",
                                                 "min_b" ,"quartile1_b", "avg_b",  "sigma_b",  "max_b",
                                                 "c", "c_q1",
                                                 "min", "q1", "median", "q3", "max"});
        initNames(cNames);
    }
}
