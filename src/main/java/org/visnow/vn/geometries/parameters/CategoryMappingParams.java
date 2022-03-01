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

import java.awt.Color;
import javax.swing.event.ChangeEvent;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.geometries.gui.CategoryMappingPanel;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class CategoryMappingParams implements Cloneable
{
    private ComponentFeature categoryComponent =
            new ComponentFeature(schema -> schema.isCategoryArraySchema()); //new form of ComponentFeature constructor uses lambda checker only
    private CategoryDescription[] content;
    private RenderEventListener listener = null;
    private CategoryMappingPanel ui = null;
    private boolean active = true;
    protected boolean lastActive = true;

    public CategoryMappingParams()
    {
        categoryComponent.addChangeListener((ChangeEvent e) -> {
            componentChanged();
        });
    }

    private void componentChanged()
    {
        if (categoryComponent.getComponentSchema() != null &&
            categoryComponent.getComponentSchema().getItems() != null) {
        CategoryDescription[] inContent = categoryComponent.getComponentSchema().getItems();
        content = new CategoryDescription[inContent.length + 1];
        for (int i = 0; i < inContent.length; i++)
            content[i + 1] = inContent[i];
        content[0] = new CategoryDescription(1, "background", new Color(255, 255, 255, 0));
        if (ui != null)
            ui.setContent(content);
        }
        fireStateChanged();
    }

    @Override
    public CategoryMappingParams clone() throws CloneNotSupportedException
    {
        CategoryMappingParams cloned = new CategoryMappingParams();
        cloned.setActive(false);
        cloned.categoryComponent = categoryComponent.clone();
        cloned.setActive(true);
        return cloned;
    }

    public void copyValuesFrom(CategoryMappingParams src)
    {
        setActive(false);
        categoryComponent.setActive(false);
        categoryComponent.copyValuesFrom(src.categoryComponent);
        categoryComponent.restoreActive();
        setActive(true);
    }

    public String[] valuesToStringArray()
    {
        return new String[] {"categoryComponent {" + categoryComponent.toString() + "}"};
    }

    public void restoreValuesFrom(String[] saved)
    {
        setActive(false);
        for (String s : saved)
            if (s.startsWith("categoryComponent")) {
                try {
                    categoryComponent.updateFromString(s);
                } catch (Exception e) {}
                break;
            }
        setActive(true);
    }

    public void setDataContainerSchema (DataContainerSchema containerSchema)
    {
        categoryComponent.setContainerSchema(containerSchema);
        componentChanged();
    }

    public void setDataComponent(int dataComponent)
    {
        categoryComponent.setComponentSchema(dataComponent);
        componentChanged();
    }

    public ComponentFeature getCategoryComponent()
    {
        return categoryComponent;
    }

    public DataArraySchema getDataComponentSchema()
    {
        return categoryComponent.getComponentSchema();
    }

    public int getDataComponentIndex()
    {
        return categoryComponent.getComponentIndex();
    }

    public String getDataComponentName()
    {
        return categoryComponent.getComponentName();
    }

    public CategoryDescription[] getContent()
    {
        return content;
    }

    public void setUI(CategoryMappingPanel ui)
    {
        this.ui = ui;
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
        if (active && listener != null)
            listener.renderExtentChanged(new RenderEvent(this, RenderEvent.COLORS, false));
    }

}
