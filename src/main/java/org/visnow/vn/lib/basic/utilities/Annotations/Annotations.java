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

package org.visnow.vn.lib.basic.utilities.Annotations;

import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.PointField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickType;
import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Annotations extends VisualizationModule
{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private Params params = new Params();
    private FontParams fontParams = new FontParams();
    private GUI ui = null;
    private Pick3DEvent lastEvt = null;
    private final ArrayList<float[]> coords = new ArrayList<>();
    private final ArrayList<String[]> texts = new ArrayList<>();
    private AnnotationsObject glyphObj =
            new AnnotationsObject(fontParams, coords, texts);

    public Annotations()
    {
        params.addParameterChangelistener((String name) -> {
            glyphObj.update();
            if (params.isOutput()) {
                startAction();
                params.clearOutput();
            }
        });
        fontParams.setDecoration(FontParams.Decoration.NONE);
        fontParams.setPosition(FontParams.Position.N);
        fontParams.addChangeListener((ChangeEvent e) -> {
            glyphObj.update();
        });
        SwingInstancer.swingRunAndWait(() -> {
            ui = new GUI();
            setPanel(ui);
            ui.setParams(params);
            ui.setData(coords, texts);
            ui.setFontParams(fontParams);
        });
    }

    @Override
    public void onInitFinishedLocal()
    {
        outObj = glyphObj;
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        outObj2DStruct.setParentModulePort(this.getName() + ".out.outObj");
        setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
    }

    @Override
    public void onActive()
    {
        glyphObj.update();
        if (coords == null || coords.isEmpty())
            return;
        float[] coordArray = new float[3 * coords.size()];
        for (int i = 0; i <coords.size() ; i++)
            System.arraycopy(coords.get(i), 0, coordArray, 3 * i, 3);
        String[][] textArray = texts.toArray(new String[0][]);
        PointField outField = new PointField(coords.size());
        outField.setName("annotations");
        outField.setCurrentCoords(new FloatLargeArray(coordArray));
        String[] outTexts = new String[coords.size()];
        for (int i = 0; i < texts.size(); i++) {
            StringBuilder str = new StringBuilder();
            for (int j = 0; j < textArray[i].length; j++) {
                if (j > 0)
                    str.append(";");
                str.append(textArray[i][j].replaceAll("\n", "_;_"));
            }
            outTexts[i] = str.toString();
        }
        outField.addComponent(DataArray.create(outTexts, 1, "texts"));
        setOutputValue("annotationsField", new VNPointField(outField));
    }

    @Override
    public Pick3DListener getPick3DListener() {
        return new Pick3DListener(PickType.POINT)
        {
            @Override
            public void handlePick3D(Pick3DEvent e)
            {
                if (params.isActivated() && e.getEvt().isShiftDown() && e != lastEvt) {
                    lastEvt = e;
                    float[] x = e.getPoint(); // x will always be not-null
                    coords.add(x);
                    texts.add(new String[] {String.format("[%.3f%n %.3f%n %.3f]", x[0], x[1], x[2])});
                    ui.updateGUI();
                    glyphObj.update();
                }
            }
        };
    }

}
