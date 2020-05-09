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

package org.visnow.vn.lib.basic.mappers.Axes3D;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule;
import org.visnow.jscic.Field;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Axes3D extends VisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private Axes3DGUI ui = null;
    private Field inField = null;
    private Axes3DParams params;
    private Axes3DObject axes3DObject = new Axes3DObject();
    private boolean fromInput = false;

    /**
     * Creates a new instance of CreateGrid
     */
    public Axes3D()
    {
        params = new Axes3DParams();
        parameters = params;
        params.getFontParams().setPosition(FontParams.Position.N);
        params.getFontParams().setShift(0);
        params.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                if (!fromInput && inField != null) {
                    params.setActiveValue(false);
                    axes3DObject.update(inField, params);
                    params.setActiveValue(true);
                }
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            public void run()
            {
                ui = new Axes3DGUI();
                ui.setParams(params);
                setPanel(ui);
            }
        });
    }
    
    @Override
    public ColorListener getBackgroundColorListener() {
        return new ColorListener()
            {
                @Override
                public void colorChoosen(ColorEvent e) {
                    params.getFontParams().setBgColor(e.getSelectedColor());
                }
            };
    }

    @Override
    public void onInitFinishedLocal()
    {
        outObj = axes3DObject;
        outObj.setCreator(this);
        setOutputValue("outObj", new VNGeometryObject(outObj));
    }

    public static OutputEgg[] getOutputEggs()
    {
        if (outputEggs == null) {
            outputEggs = new OutputEgg[]{
                geometryOutput
            };
        }
        return outputEggs;
    }

    @Override
    public void onActive()
    {
        fromInput = true;
        if (getInputFirstValue("inField") == null) {
            axes3DObject.update(null, params);
            return;
        }
        inField = ((VNField) getInputFirstValue("inField")).getField();
        if (inField == null) {
            axes3DObject.update(null, params);
            return;
        }
        ui.setInfield(inField);
        fromInput = false;
        params.setActiveValue(false);
        axes3DObject.update(inField, params);
        params.setActiveValue(true);
    }
}
