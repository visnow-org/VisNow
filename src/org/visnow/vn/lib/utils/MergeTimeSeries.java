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

package org.visnow.vn.lib.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import org.visnow.jscic.dataarrays.DataArray;

/**
 *
 * @author Krzysztof Nowinski (know@icm.edu.pl, knowpl@gmail.com), University of Warsaw, ICM
 */

public class MergeTimeSeries {

    /**
     * Merges timelines of an array of data arrays into one sorted sequence
     * @param args an array of data arrays
     * @return A sorted array list of float time moments - a set-theoretic sum of timelines of all arguments
     */
    public static ArrayList<Float> mergeTimeSteps(DataArray[] args)
    {
        Set<Float> tmp = new TreeSet<>();
        for (DataArray arg : args)
            tmp.addAll(arg.getTimeSeries());
        ArrayList<Float> out = new ArrayList<>();
        out.addAll(tmp);
        Collections.sort(out);
        return out;
    }

    /**
     * Merges timelines of a collection of data arrays into one sorted sequence
     * @param args a collection of data arrays
     * @return A sorted array list of float time moments - a set-theoretic sum of timelines of all arguments
     */
    public static ArrayList<Float> mergeTimeSteps(Collection<DataArray> args)
    {
        Set<Float> tmp = new TreeSet<>();
        for (DataArray arg : args)
            tmp.addAll(arg.getTimeSeries());
        ArrayList<Float> out = new ArrayList<>();
        out.addAll(tmp);
        Collections.sort(out);
        return out;
    }

    private MergeTimeSeries()
    {

    }
}
