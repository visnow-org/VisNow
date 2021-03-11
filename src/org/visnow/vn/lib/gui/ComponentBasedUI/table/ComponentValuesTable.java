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

package org.visnow.vn.lib.gui.ComponentBasedUI.table;

import org.visnow.jscic.DataContainer;
import org.visnow.vn.gui.events.FloatArrayModificationEvent;
import org.visnow.vn.gui.events.FloatArrayModificationListener;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import org.visnow.vn.lib.gui.ComponentBasedUI.PreferredExtentChangeBehavior;
import static org.visnow.vn.lib.gui.ComponentBasedUI.PreferredExtentChangeBehavior.KEEP_IF_INSIDE;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ComponentValuesTable extends ComponentFeature
{
    protected float[] values = {};
    protected float[] physicalValues = {};
    protected ComponentValuesTableUI valUI = null;
    protected FloatArrayModificationListener uiValueChangedListener =
           new FloatArrayModificationListener()
           {
              @Override
              public void floatArrayChanged(FloatArrayModificationEvent e) {
                 physicalValues = e.getVal();
                 values = new float[physicalValues.length];
                 for (int i = 0; i < physicalValues.length; i++)
                     values[i] = (float)(componentSchema.getPreferredMinValue() +
                                 (componentSchema.getPreferredMaxValue() - componentSchema.getPreferredMinValue()) *
                                 (physicalValues[i] - componentSchema.getPreferredPhysMinValue()) /
                                 (componentSchema.getPreferredPhysMaxValue() - componentSchema.getPreferredPhysMinValue()));
                 fireStateChanged();
              }
           };

    public ComponentValuesTable()
    {
       super();
       preferredExtentChangeBehavior = KEEP_IF_INSIDE;
    }

    public ComponentValuesTable(boolean pseudoComponentsAllowed, String[] preferedItemNames,
                          boolean scalarsOnly, boolean vectorsOnly,
                          boolean addNull, boolean prefereNull,
                          boolean continuousUpdate,
                          PreferredExtentChangeBehavior preferredExtentChangeBehavior)
    {
        super(pseudoComponentsAllowed, preferedItemNames, true,
              scalarsOnly, vectorsOnly, addNull, prefereNull,
              continuousUpdate, preferredExtentChangeBehavior);
    }

    public ComponentValuesTable(boolean numericsOnly, boolean scalarsOnly, boolean vectorsOnly,
                          boolean addNull, boolean prefereNull, boolean continuousUpdate)
    {
        this(false, new String[]{}, scalarsOnly, vectorsOnly,
             addNull, prefereNull, continuousUpdate, KEEP_IF_INSIDE);
    }

    private void valToPhys()
    {
        physicalValues = new float[values.length];
        for (int i = 0; i < physicalValues.length; i++)
            physicalValues[i] = (float)(componentSchema.getPreferredPhysMinValue() +
                                (componentSchema.getPreferredPhysMaxValue() - componentSchema.getPreferredPhysMinValue()) *
                                (values[i] - componentSchema.getPreferredMinValue()) / (componentSchema.getPreferredMaxValue() -
                                componentSchema.getPreferredMinValue()));
    }

    private void physToVal()
    {
        values = new float[physicalValues.length];
        for (int i = 0; i < physicalValues.length; i++)
            values[i] = (float)(componentSchema.getPreferredMinValue() +
                        (componentSchema.getPreferredMaxValue() - componentSchema.getPreferredMinValue()) *
                        (physicalValues[i] - componentSchema.getPreferredPhysMinValue()) /
                        (componentSchema.getPreferredPhysMaxValue() - componentSchema.getPreferredPhysMinValue()));
    }

    public void setValue(float[] values)
    {
        if (componentSchema == null)
            return;
        this.values = values;
        valToPhys();
        if (valUI != null)
            valUI.updateValues();
        fireStateChanged();
    }

    public void setPhysicalValues(float[] physicalValues)
    {
        if (componentSchema == null)
            return;
        this.physicalValues = physicalValues;
        physToVal();
        if (valUI != null)
            valUI.updateValues();
        fireStateChanged();
    }

    void setPhysicalValueFromUI(float[] physicalValues)
    {
        if (componentSchema == null)
            return;
        this.physicalValues = physicalValues;
        physToVal();
        fireStateChanged();
    }

    public float[] getValues()
    {
        return values;
    }

    public float[] getPhysicalValues()
    {
        return physicalValues;
    }

    private void initPhysVal()
    {
        physicalValues = new float[]{(float)(componentSchema.getPreferredPhysMaxValue() +
                                             componentSchema.getPreferredPhysMinValue()) / 2 };
    }

    public void updateComponentValue()
    {
        if (componentSchema == null)
            return;
        if (oldComponentNameInvalid)
            initPhysVal();
        else
            switch (preferredExtentChangeBehavior)
            {
            case ALWAYS_RESET:
                initPhysVal();
                break;
            case KEEP_IF_INSIDE:
                for (int i = 0; i < physicalValues.length; i++)
                if (physicalValues[i] < componentSchema.getPreferredPhysMinValue() ||
                    physicalValues[i] > componentSchema.getPreferredPhysMaxValue()) {
                    initPhysVal();
                    break;
                }
                break;
            case ALWAYS_KEEP:
                break;
            }
        physToVal();
        fireStateChanged();
    }

    @Override
    public void setComponentSchema(String componentName)
    {
        if (fireOnUpdate) {
            super.setComponentSchema(componentName);
            updateComponentValue();
        }
    }

    @Override
    public void setContainer(DataContainer container)
    {
        setContainerSchema(container.getSchema());
    }

    @Override
    protected void localUpdateUI()
    {
       if (ui != null && ui instanceof ComponentValuesTableUI)
          valUI = (ComponentValuesTableUI)ui;
       valUI.setListener(uiValueChangedListener);
    }

    @Override
    public void reset()
    {
        if (componentSchema != null)
        {
            initPhysVal();
            physToVal();
            if (valUI != null)
                valUI.updateValues();
        }
    }

    @Override
    protected void localUpdateComponent()
    {
        if (componentSchema == null)
            return;
        if (oldComponentNameInvalid)
            initPhysVal();
        else
            for (int i = 0; i < physicalValues.length; i++)
                if (physicalValues[i] < componentPhysMin ||
                    physicalValues[i] > componentPhysMax) {
                    initPhysVal();
                    break;
                }
        physToVal();
        if (valUI == null)
           return;
        SwingInstancer.swingRunLater(() -> {
            valUI.updateValues();
        });

    }

    @Override
    public String toString()
    {
        if (componentSchema == null)
            return "[componentValue][/componentValue]";
        StringBuilder b = new StringBuilder("[componentValue]"+componentSchema.getName());
        for (int i = 0; i < values.length; i++)
            b.append(String.format(": %7.3f", values[i]) + ",");
        return b.toString() + "[/componentValue]";
    }

    @Override
    public void updateFromString(String s)
    {
        s = s.trim();
        if (s == null || s.isEmpty() ||
           !s.startsWith("[componentValue]") || !s.endsWith("[/componentValue]"))
            return;
        String[] c = s.substring("[componentValue]".length(), s.length() - "[/componentValue]".length()).trim().split(" *:* +");
        setComponentSchema(c[0]);
        String[] v = c[1].split(" *,* +");
        physicalValues = new float[v.length];
        for (int i = 0; i < v.length; i++)
            physicalValues[i] = Float.parseFloat(v[i]);
        physToVal();
    }
}
