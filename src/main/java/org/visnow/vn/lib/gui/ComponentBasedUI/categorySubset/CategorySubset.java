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
package org.visnow.vn.lib.gui.ComponentBasedUI.categorySubset;

import java.util.Arrays;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 *
 * @author know
 */
public class CategorySubset extends ComponentFeature
{
    private CategoryDescription[] categories = null;
    private boolean[] selection;
    private CategorySubsetUI ui;


    protected ChangeListener uiChangeListener =
        new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            {
                if (componentSchema == null || ui == null)
                    return;
                fireStateChanged();
            }
        };

    public CategorySubset()
    {
       super(daSchema -> daSchema.isCategoryArraySchema());
    }

    public void setUI(CategorySubsetUI ui)
    {
        this.ui = ui;
    }

    public CategoryDescription[] getCategories()
    {
        return categories;
    }

    public boolean[] getSelection()
    {
        return selection;
    }

    public void setSelection(int[] sel)
    {
        fireOnUpdate = false;
        int[] indices = componentSchema.getValIndex();
        boolean[] sc = new boolean[componentSchema.getNCategories()];
        Arrays.fill(sc, false);
        for (int i : sel)
            sc[i] = true;
        selection = new boolean[indices.length];
        for (int i = 0; i < indices.length; i++) {
            int ind = indices[i];
            if (ind >= 0 && ind < sc.length)
                selection[i] = sc[ind];
        }
        fireOnUpdate = true;
        fireStateChanged();
    }

    @Override
    public void localUpdateComponent()
    {
        if (componentSchema != null) {
            categories = componentSchema.getItems();
            if (ui != null)
                ui.updateParams();
        }
    }

}
