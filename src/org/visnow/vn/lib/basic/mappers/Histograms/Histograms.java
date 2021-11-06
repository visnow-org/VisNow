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

package org.visnow.vn.lib.basic.mappers.Histograms;

import org.visnow.vn.lib.utils.statistics.HistogramsShared;
import org.visnow.vn.lib.utils.statistics.HistogramsObject;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import static org.visnow.vn.lib.utils.statistics.HistogramsShared.*;

import org.visnow.jscic.Field;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Histograms extends VisualizationModule //implements RenderWindowListeningModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI ui = null;
    private Field inField = null;
    private HistogramsObject histogramsObj = new HistogramsObject();

    public Histograms()
    {
        parameters.addParameterChangelistener((String name) -> {
            switch (name) {
                case COMPONENT_STRING:
                case COUNT_INTERPRETATION_STRING:
                case DOWNSIZE_STRING:
                case SMOOTH_WIDTH_STRING:
                    histogramsObj.update(inField, parameters);
                    break;
                default:
                    if (outObj.getCurrentViewer() != null)
                        outObj.getCurrentViewer().refresh();
            }
        });
        parameters.get(DOWNSIZE).addChangeListener((ChangeEvent e) -> {
            histogramsObj.update(inField, parameters);
        });
        parameters.get(FONT_PARAMS).addChangeListener((ChangeEvent e) -> {
            if (outObj != null && outObj.getCurrentViewer() != null)
                outObj.getCurrentViewer().refresh();
        });
        SwingInstancer.swingRunAndWait(() -> {
            ui = new GUI();
            ui.setParameters(parameters);
            setPanel(ui);
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return HistogramsShared.createDefaultParameters();
    }

    @Override
    public void onInitFinishedLocal()
    {
        outObj = histogramsObj;
        outObj.setCreator(this);
        setOutputValue("outObj", new VNGeometryObject(outObj));
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null &&
            ((VNField) getInputFirstValue("inField")).getField() != null) {
            parameters.setActive(false);
            if (((VNField) getInputFirstValue("inField")).getField() != inField) {
                inField = ((VNField) getInputFirstValue("inField")).getField();
                ArrayList<String> availableComponentNames = new ArrayList<>();
                for (DataArray component : inField.getComponents())
                    if (component.isNumeric() && component.getVectorLength() > 1 &&
                        component.getType() != DataArrayType.FIELD_DATA_COMPLEX &&
                        component.getName().toLowerCase().contains("_hist"))
                        availableComponentNames.add(component.getName());
                String[] plottableComponentNames = new String[availableComponentNames.size()];
                plottableComponentNames = availableComponentNames.toArray(plottableComponentNames);
                parameters.set(META_COMPONENTS, plottableComponentNames);
                if (plottableComponentNames.length <= 0)
                    return;
                parameters.set(COMPONENT, plottableComponentNames[0]);
                ui.updateComponentSelector(plottableComponentNames);
                parameters.get(DOWNSIZE).setFieldData(inField.getNNodes(),
                                                      inField instanceof RegularField ?
                                                      ((RegularField)inField).getDims() : null);
            }
            parameters.setActive(true);
        }
        else
            inField = null;
        histogramsObj.update(inField, parameters);
    }
}
