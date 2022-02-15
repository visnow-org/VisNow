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

package org.visnow.vn.lib.basic.filters.GeometricCrop;

import java.awt.Color;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType;
import static org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.*;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyphGUI;
import org.visnow.vn.geometries.interactiveGlyphs.InteractiveGlyphParams;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import static org.visnow.vn.gui.widgets.RunButton.RunState.RUN_DYNAMICALLY;
import static org.visnow.vn.gui.widgets.RunButton.RunState.RUN_ONCE;
import static org.visnow.vn.lib.basic.filters.GeometricCrop.GeometricCropShared.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.range.ComponentSubrange;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.field.subset.FieldSubset;
import org.visnow.vn.lib.utils.field.subset.GeometricSubsetParams;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class GeometricCrop extends OutFieldVisualizationModule
{
    public static InputEgg[]  inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    protected Field inField = null;
    protected FloatLargeArray fieldCoords = null;

    protected boolean geometricCrop = true;
    protected int mergeCounter = 0;
    protected int nSpace = - 1, oldNSpace = -1;
    protected GlyphType type;
    protected InteractiveGlyph glyph;
    protected InteractiveGlyphParams glyphParams;
    protected InteractiveGlyphGUI glyphUI;
    protected ComponentSubrange subrange = new ComponentSubrange();
    protected GUI computeUI;


    public GeometricCrop()
    {
        type        = BOX;
        glyph       = new InteractiveGlyph(type);
        glyphParams = glyph.getParams();
        glyphUI     = glyph.getComputeUI();
        glyphUI.setParams(glyphParams);
        subrange.setNumericsOnly(true);
        backGroundColorListener = (ColorEvent e) -> {
            Color bgr = e.getSelectedColor();
            float[] bgrF = new float[4];
            bgr.getColorComponents(bgrF);
            if (glyph != null)
                glyph.setColors(bgrF[0] + bgrF[1] + bgrF[2] > 1.5);
        };
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParameters(parameters);
            computeUI.addUI(glyphUI);
            ui.addComputeGUI(computeUI);
            setPanel(ui);

            glyphParams.addParameterChangelistener((String name) -> {
                geometricCrop = true;
                if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startAction();
                else
                    computeUI.armRunButton();
            });
            parameters.addParameterChangelistener((String name) -> {
                if (name == null)
                    return;
                switch (name) {
                    case RUNNING_MESSAGE_STRING:
                        if (parameters.get(RUNNING_MESSAGE) == RUN_ONCE){
                            startAction();
                            return;
                        }
                    case GEOMETRIC_STRING:
                        glyphParams.setShow(parameters.get(GEOMETRIC));
                        if (outObj.getCurrentViewer() != null)
                            outObj.getCurrentViewer().refresh();
                        break;
                    case TYPE_STRING:
                        type        = parameters.get(TYPE);
                        glyph.setType(type);
                        break;
                }
                if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startAction();
            });
            parameters.get(COMPONENT_CROP).addChangeListener((e) -> {
                geometricCrop = false;
                if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startAction();
                else
                    computeUI.armRunButton();
            });
        });
        outObj.addNode(glyph);
    }

    @Override
    public Pick3DListener getPick3DListener() {
        return glyph.getPick3DListener();
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return GeometricCropShared.createDefaultParameters();
    }


    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null) {
            Field newField = ((VNField) getInputFirstValue("inField")).getField();
            if (newField != inField) {
                setOutputValue("outPointField", null);
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", null);
                outField = null;
                if (newField == null)
                    return;
                subrange.setContainer(newField);
                inField = newField;
                parameters.get(COMPONENT_CROP).setContainer(inField);
                computeUI.setRegularInField(inField instanceof RegularField);
                FloatLargeArray crds = inField.hasCoords() ?
                                       inField.getCoords(0) :
                                       ((RegularField)inField).getCoordsFromAffine();
                nSpace = 1;
                for (long i = 1; i < crds.length(); i += 3)
                    if (crds.getFloat(i) != 0) {
                        nSpace = 2;
                        break;
                    }
                for (long i = 2; i < crds.length(); i += 3)
                    if (crds.getFloat(i) != 0) {
                        nSpace = 3;
                        break;
                    }
                glyphParams.setCoords(crds);
                if (nSpace != oldNSpace) {
                    parameters.set(TYPE, nSpace == 2 ? RECTANGLE : BOX);
                    glyph.setType(parameters.get(TYPE));
                    computeUI.setInFieldTrueNSpace(nSpace);
                    oldNSpace = nSpace;
                }
            }
            else {
                outField = FieldSubset.createSubset(inField,
                            new GeometricSubsetParams(parameters.get(GEOMETRIC), glyphParams, parameters.get(COMPONENT_CROP),
                                                      parameters.get(POSITION), parameters.get(DEPTH)));
                computeUI.displayWarning(outField == null);
                setOutputValue("outPointField", null);
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", null);
                if (outField == null)
                    return;
                if (outField instanceof RegularField)
                    setOutputValue("outRegularField", new VNRegularField((RegularField)outField));
                else if (outField instanceof IrregularField)
                    setOutputValue("outIrregularField", new VNIrregularField((IrregularField)outField));
                else if (outField instanceof PointField)
                    setOutputValue("outPointField", new VNPointField((PointField)outField));
            }
            computeUI.disarmRunButton();
            prepareOutputGeometry();
            ui.getPresentationGUI().getRenderingGUI().setCullMode(0);
            ui.getPresentationGUI().getRenderingGUI().setShadingMode(1);
            show();
            outObj.addNode(glyph);
        }
    }

}
