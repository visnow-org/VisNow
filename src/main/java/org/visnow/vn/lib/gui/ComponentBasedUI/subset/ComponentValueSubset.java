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

package org.visnow.vn.lib.gui.ComponentBasedUI.subset;

import java.util.Arrays;
import java.util.function.Predicate;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.gui.events.FloatPairModificationEvent;
import org.visnow.vn.gui.events.FloatPairModificationListener;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import static org.visnow.vn.lib.gui.ComponentBasedUI.PreferredExtentChangeBehavior.KEEP_IF_INSIDE;
import org.visnow.vn.lib.gui.ComponentBasedUI.PreferredSubrangeBehavior;
import static org.visnow.vn.lib.gui.ComponentBasedUI.PreferredSubrangeBehavior.RESET_LOW_UP;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ComponentValueSubset extends ComponentFeature implements Cloneable
{
    private float physLow = 0, physUp = 1;
    private double physRange = 1;
    private double compRange = 1;
    private String[] values = new String[0];
    private boolean[] subset = new boolean[0];
    protected ComponentValueSubsetUI subsetUI = null;
    /**
     * indicates how the low / up values are set when component preferredMinValue/preferredMaxValue change
     */
    protected PreferredSubrangeBehavior preferredSubrangeBehavior = RESET_LOW_UP;

    protected FloatPairModificationListener uiValueChangedListener =
           new FloatPairModificationListener()
           {
               @Override
               public void floatPairValueChanged(FloatPairModificationEvent e)
               {
                   if (componentSchema == null || e.isAdjusting() && !continuousUpdate)
                       return;
                   physLow = (float) e.getValX();
                   physUp =  (float) e.getValY();
                   fireStateChanged();
               }
           };


    public ComponentValueSubset()
    {
       super();
       preferredExtentChangeBehavior = KEEP_IF_INSIDE;
    }

    public ComponentValueSubset(Predicate<DataArraySchema> schemaAcceptor,
                            boolean addNull, boolean prefereNull)
    {
        this.schemaAcceptor = schemaAcceptor;
        acceptorOnly = true;
        this.addNull = addNull;
        this.prefereNull = prefereNull;
    }

    public ComponentValueSubset(Predicate<DataArraySchema> schemaAcceptor)
    {
        this(schemaAcceptor, false, false);
    }

    @Override
    public ComponentValueSubset clone()
    {
        ComponentValueSubset cloned = new ComponentValueSubset(this.schemaAcceptor, this.addNull, this.prefereNull);
        cloned.preferredExtentChangeBehavior = preferredExtentChangeBehavior;
        cloned.setContainerSchema(containerSchema);
        cloned.setComponentSchema(componentSchema);
        cloned.physLow = physLow;
        cloned.physUp = physUp;
        cloned.subset = Arrays.copyOf(subset, subset.length);
        cloned.values = Arrays.copyOf(values, values.length);
        return cloned;
    }

    public void copyValuesFrom(ComponentValueSubset src)
    {
        super.copyValuesFrom(src);
        updateComponentValueSubset(false);
        setPhysicalLowUp(src.physLow, src.physUp);
        values = Arrays.copyOf(src.values, src.values.length);
        subset = Arrays.copyOf(src.subset, src.subset.length);
        if (ui != null && ui instanceof ComponentValueSubsetUI) {
            SwingInstancer.swingRunLater(() -> {
                ((ComponentValueSubsetUI) ui).updateRange();
                ((ComponentValueSubsetUI) ui).updateSubrange();
            });
        }
    }

    @Override
    protected void localUpdateUI()
    {
        if (ui != null && ui instanceof ComponentValueSubsetUI)
            SwingInstancer.swingRunLater(new Runnable() {
                @Override
                public void run() {
                    subsetUI = (ComponentValueSubsetUI) ui;
                    subsetUI.setListener(uiValueChangedListener);
                }
            });
    }

    public void setLowUp(float low, float up)
    {
        if (componentSchema == null)
            return;
        physLow = (float) componentSchema.dataRawToPhys(low);
        physUp =  (float) componentSchema.dataRawToPhys(up);

        if (subsetUI != null)
            SwingInstancer.swingRunLater(new Runnable() {
                @Override
                public void run() {
                    subsetUI.updateSubrange();
                }
            });
        fireStateChanged();
    }

    public void setPhysicalLowUp(float physLow, float physUp)
    {
        if (componentSchema == null)
            return;
        this.physLow = physLow;
        this.physUp = physUp;

        if (subsetUI != null)
            SwingInstancer.swingRunLater(new Runnable() {
                @Override
                public void run() {
                    subsetUI.updateSubrange();
                }
            });
        fireStateChanged();
    }

    public float getLow()
    {
        return physToVal(physLow);
    }

    public float getUp()
    {
        return physToVal(physUp);
    }

    public float[] getValRange()
    {
        return new float[] {physToVal(physLow), physToVal(physUp)};
    }

    public float getPhysicalLow()
    {
        return physLow;
    }

    public float getPhysicalUp()
    {
        return physUp;
    }

    public String[] getValues()
    {
        return values;
    }

    public boolean[] getSubset()
    {
        return subset;
    }

    public void updateComponentValueSubset()
    {
        updateComponentValueSubset(true);
    }

    public void updateComponentValueSubset(boolean fire)
    {
        if (oldComponentNameInvalid) {
            physLow = componentPhysMin;
            physUp = componentPhysMax;
        }
        if (componentSchema != null) {
            if (componentSchema.isCategoryArraySchema()) {
                CategoryDescription[] cats = componentSchema.getItems();
                values = new String[cats.length + 1];
                subset = new boolean[cats.length + 1];
                values[0] = "background";
                subset[0] = false;
                for (int i = 0; i < cats.length; i++) {
                    values[i + 1] = cats[i].name;
                    subset[i + 1] = true;
                }
            }
            else {
                values = new String[0];
                subset = new boolean[0];
                physRange = componentSchema.getPreferredPhysMaxValue() - componentSchema.getPreferredPhysMinValue();
                compRange = componentSchema.getPreferredMaxValue() - componentSchema.getPreferredMinValue();
                if (physRange <= 0)
                    physRange = 1;
                if (compRange <= 0)
                    compRange = 1;
                if (componentSchema.isAutoResetMapRange() || oldComponentNameInvalid) {
                    setPhysicalLowUp(componentPhysMin, componentPhysMax);
                }
            }
        }
        else {
            physLow = 0;
            physUp = 1;
            if (physLow >= physUp) {
                float m = .5f * (physLow + physUp);
                physLow = m - 1;
                physUp = m + 1;
            }
        }
        if (fire && active)
            fireStateChanged();
    }

    @Override
    public void reset()
    {
        if (componentSchema != null) {
            physLow = (float)componentSchema.getPhysMinValue();
            physUp  = (float)componentSchema.getPhysMaxValue();
            if (subsetUI != null) {
                SwingInstancer.swingRunLater(new Runnable() {
                    @Override
                    public void run() {
                        if (componentSchema.isCategoryArraySchema())
                            subsetUI.updateList();
                        else {
                            subsetUI.updateRange();
                            subsetUI.updateSubrange();
                        }
                    }
                });
            }
        }
    }

    @Override
    public void localUpdateComponent()
    {
        System.out.println("updating");
        if (componentSchema != null) {
            updateComponentValueSubset();
            if (subsetUI != null) {
                SwingInstancer.swingRunLater(() -> {
                    if (componentSchema.isCategoryArraySchema())
                        subsetUI.updateList();
                    else {
                        subsetUI.updateRange();
                        subsetUI.updateSubrange();
                    }
                    subsetUI.updateUIToNewComponent(false);
                });
            }
        }
    }

    @Override
    public String toString()
    {
        if (componentSchema == null)
            return "";
        return componentSchema.getName() +
            String.format(": %7.3f %7.3f", physLow, physUp);
    }

    @Override
    public void updateFromString(String s)
    {
        s = s.trim();
        if (s == null || s.isEmpty()) {
            componentSchema = null;
            return;
        }
        String[] c = s.trim().split(" *:* +");
        setComponentSchema(c[0]);
        setPhysicalLowUp(Float.parseFloat(c[1]), Float.parseFloat(c[2]));
    }

    public String[] valuesToStringArray()
    {
        if (componentSchema == null)
            return new String[]{"null"};
        return new String[]{componentSchema.exportSchemaToString(),
                            String.format("selected range: %7.3f %7.3f", physLow, physUp)};
    }

    public void restoreFromStringArray(String[] s)
    {
        setComponentSchema((s[0].trim().split(" *:* +")[0]));
        if (s.length > 1) {
            String[] c = s[1].trim().split(" *:* +");
            setPhysicalLowUp(Float.parseFloat(c[2]), Float.parseFloat(c[3]));
        }
    }

    public void setLowUpPolicy(PreferredSubrangeBehavior lowUpPolicy)
    {
        this.preferredSubrangeBehavior = lowUpPolicy;
    }

    public boolean isAdjusting()
    {
        if (ui == null)
            return false;
        return ((ComponentValueSubsetUI) ui).isAdjusting();
    }

    public boolean isUnmodified()
    {
        return isComponentDefault() && physLow == componentPhysMin && physUp == componentPhysMax;
    }
}
