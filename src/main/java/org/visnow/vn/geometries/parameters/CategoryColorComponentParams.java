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

package org.visnow.vn.geometries.parameters;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class CategoryColorComponentParams implements Cloneable
{
    private ComponentFeature categorySelection =
            new ComponentFeature(daSchema -> daSchema.isCategoryArraySchema());
    private CategoryDescription[] descriptions = new CategoryDescription[0];
    private RenderEventListener listener = null;
    private boolean active = true;
    protected boolean lastActive = true;

    public CategoryColorComponentParams()
    {
        categorySelection.addChangeListener(new ChangeListener(){
            @Override
            public void stateChanged(ChangeEvent e)
            {
                fireStateChanged();
            }
        });
    }

    @Override
    public CategoryColorComponentParams clone()
    {
        CategoryColorComponentParams cloned = new CategoryColorComponentParams();
        cloned.setActive(false);
        cloned.descriptions = new CategoryDescription[descriptions.length];
        for (int i = 0; i < descriptions.length; i++) {
            CategoryDescription old = descriptions[i];
            cloned.descriptions[i] =
                    new CategoryDescription(old.value, old.name, old.color);
        }
        cloned.setActive(true);
        return cloned;
    }

    public void copyValuesFrom(CategoryColorComponentParams src)
    {
        setActive(false);
        categorySelection.copyValuesFrom(src.categorySelection);
        categorySelection.restoreActive();
        setActive(true);
    }

    public void setDataContainerSchema (DataContainerSchema containerSchema)
    {
        categorySelection.setContainerSchema(containerSchema);
    }


    public void setDataComponent(int dataComponent)
    {
        categorySelection.setComponentSchema(dataComponent);
        fireStateChanged();
    }

    public void setListener(RenderEventListener listener)
    {
        this.listener = listener;
    }

    public void setActive(boolean active)
    {
        lastActive = active;
        this.active = active;
    }

    public void restoreActive()
    {
        active = lastActive;
    }

    public void fireStateChanged()
    {
        if (active)
            listener.renderExtentChanged(new RenderEvent(this, RenderEvent.COLORS, false));
    }

}
