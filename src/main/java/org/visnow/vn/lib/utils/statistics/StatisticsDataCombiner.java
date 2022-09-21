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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;

/**
 *
 * @author know
 */
public class StatisticsDataCombiner
{

    private static class ArrayListComponentData
    {
        final String name;
        final int vLen;
        final int[] components;

        public ArrayListComponentData(String name, int vLen, int[] components)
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
         {"maximum", "max"}},
        {{"histogram", "histo", "bin_count"}}};
    private static final String[] SAMPLE_SIZE_SYNONYMS =
         {"sample_size", "sample_count", "sample", "counts", "count", "histogram"};
    private static final ArrayList<String> CONSOLIDATED_STAT_NAMES = new ArrayList<>();
    static
    {
        for (String[][] snames: STAT_NAMES)
            for (String[] synonyms : snames)
                CONSOLIDATED_STAT_NAMES.addAll(Arrays.asList(synonyms));
        CONSOLIDATED_STAT_NAMES.addAll(Arrays.asList(SAMPLE_SIZE_SYNONYMS));
    }

    /**
     * Finds in a vector of component names
     * sets of names of the sort of (xxx_min, xxx_max, xxx_med, xxx_q1, xxx_q3)
     * suggesting statistical data that can be visualized by a boxplot.
     * @param inNames a vector of names of scalar components from a field
     * @return an array of found component statistics sets
     */

    public static String[][] initNames(ArrayList<String> inNames)
    {
        Set<String>  prefixedNames = new HashSet<>();
        Set<String> postfixedNames = new HashSet<>();
        for (String name : inNames) {
            for (String synonym : CONSOLIDATED_STAT_NAMES) {
                if (name.toLowerCase().startsWith(synonym)) {
                    prefixedNames.add(name.substring(synonym.length()));
                    break;
                }
                if (name.toLowerCase().endsWith(synonym) && name.length() > synonym.length()) {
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

        String sampleCountSynonym = null;
        for (String name : inNames)
            for (String synonym : SAMPLE_SIZE_SYNONYMS)
                if (name.toLowerCase().equals(synonym))
                    sampleCountSynonym = name;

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
                        for (String var1 : var)
                            if (name.equals(var1 + preName.toLowerCase())) {
                                preComponentNames[i][iVersion][iVar] = name;
                                preComponentNames[i][iVersion][preComponentNames[i][iVersion].length - 1] = preName;
                                break;
                            }
                    }
                    if (sampleCountSynonym != null)
                        preComponentNames[i][iVersion][version.length] = sampleCountSynonym;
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
                        for (String var1 : var)
                            if (name.toLowerCase().equals(postName.toLowerCase() + var1)) {
                                postComponentNames[i][iVersion][iVar] = name;
                                postComponentNames[i][iVersion][postComponentNames[i][iVersion].length - 1] = postName;
                                break;
                            }
                    }
                    if (sampleCountSynonym != null)
                        postComponentNames[i][iVersion][version.length] = sampleCountSynonym;
                }
            }
        }

        ArrayList<String[]> selectedStats = new ArrayList<>();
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
            int l = selectedStats.get(i).length;
            componentNames[i] = selectedStats.get(i);
            if (l == 7)
                componentNames[i][l - 1] += "box";
            else
                componentNames[i][l - 1] += "sigma";
        }
        return componentNames;
    }

    private StatisticsDataCombiner()
    {
    }

}
