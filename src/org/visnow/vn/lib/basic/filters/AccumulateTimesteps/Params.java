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

package org.visnow.vn.lib.basic.filters.AccumulateTimesteps;

import java.util.ArrayList;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.ParameterEgg;
import org.visnow.vn.engine.core.ParameterType;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.lib.utils.field.MergeTimesteps.Action;
import static org.visnow.vn.lib.utils.field.MergeTimesteps.Action.*;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Params extends Parameters
{
    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Boolean>("accumulate",   ParameterType.dependent, true),
        new ParameterEgg<Float>("time increment", ParameterType.dependent, 1f),
        new ParameterEgg<String[]>("items",       ParameterType.dependent, null),
        new ParameterEgg<Action[]>("actions",     ParameterType.dependent, null),
        new ParameterEgg<Boolean>("resetting",    ParameterType.dependent, false)
    };

    private String[] itemNames = new String[0];
    private Action[] itemActions = new Action[0];

    public Params()
    {
        super(eggs);
    }

    public void setSchema(DataContainerSchema schema, boolean hasCoords, boolean hasTimeCoords, boolean hasMask, boolean hasTimeMask)
    {
        ArrayList<DataArraySchema> compSchemas = schema.getComponentSchemas();
        int nAdded = hasCoords ? 1 : 0;
        if (hasMask)
            nAdded += 1;
        int n = compSchemas.size() + nAdded;
        itemNames = new String[n];
        itemActions = new Action[n];
        int l = 0;
        for (int i = 0; i < compSchemas.size(); i++, l++) {
            itemNames[l] = compSchemas.get(i).getName();
            if (compSchemas.get(i).getTimeDataSchema().getStartTime() == compSchemas.get(i).getTimeDataSchema().getEndTime())
                itemActions[l] = ACCUMULATE;
            else
                itemActions[l] = MERGE;
        }
        if (hasCoords) {
            itemNames[l] = "coordinates";
            itemActions[l] = hasTimeCoords ? MERGE : ACCUMULATE;
            l += 1;
        }
        if (hasMask) {
            itemNames[l] = "mask";
            itemActions[l] = hasTimeMask ? MERGE : ACCUMULATE;
            l += 1;
        }
        setItems(itemNames);
        setActions(itemActions);
    }

    public String[] getItems()
    {
        return (String[])getValue("items");
    }

    public void setItems(String[] items)
    {
        setValue("items", items);
    }

    public Action[] getActions()
    {
        return (Action[])getValue("actions");
    }

    public void setActions(Action[] actions)
    {
        setValue("actions", actions);
    }

    public boolean accumulating()
    {
        return (Boolean) getValue("accumulate");
    }

    public void setAccumulate(boolean accumulating)
    {
        setValue("accumulate", accumulating);
    }

    public float getTimeIncrement()
    {
        return (Float) getValue("time increment");
    }

    public void setTimeIncrement(float timeIncrement)
    {
        setValue("time increment", timeIncrement);
    }

    public boolean isResetting()
    {
        boolean reset = (Boolean) getValue("resetting");
        setValue("resetting", false);
        return reset;
    }

    public void setReset(boolean reset)
    {
        setValue("resetting", reset);
        fireStateChanged();
    }

}
