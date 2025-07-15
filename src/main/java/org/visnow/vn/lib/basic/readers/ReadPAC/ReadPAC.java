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
package org.visnow.vn.lib.basic.readers.ReadPAC;

import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.Field;
import org.visnow.jscic.IrregularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.engine.core.ProgressAgent;
import static org.visnow.vn.lib.basic.readers.ReadPAC.ReadPACShared.*;
import org.visnow.vn.lib.basic.viewers.FieldViewer3D.Geometry.ReadWritePAC;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.text.GlyphsObject;
import org.visnow.vn.system.main.VisNow;
import org.visnow.vn.system.utils.usermessage.Level;

/**
 * Reader for PAC files.
 *
 * @author Piotr Wendykier (piotr.wendykier@gmail.com)
 */
public class ReadPAC extends OutFieldVisualizationModule
{

    private static final org.apache.log4j.Logger LOGGER = org.apache.log4j.Logger.getLogger(ReadPAC.class);
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI;
    private org.visnow.vn.lib.basic.mappers.TextGlyphs.GUI glyphsUI;
    private org.visnow.vn.lib.basic.mappers.TextGlyphs.Params params;
    private Field inField = null;
    private boolean fromIn = false;
    private GlyphsObject glyphObj = new GlyphsObject();

    public ReadPAC()
    {
        params = new org.visnow.vn.lib.basic.mappers.TextGlyphs.Params();
        params.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent evt)
            {
                if (inField != null && !fromIn)
                    glyphObj.update(inField, params);
            }
        });

        parameters.addParameterChangelistener((String name) -> {
            startIfNotInQueue();
        });
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            glyphsUI = new org.visnow.vn.lib.basic.mappers.TextGlyphs.GUI();
            glyphsUI.setParams(params);
            ui.addComputeGUI(computeUI);
            ui.insertAdditionalGUI(glyphsUI, "Text glyphs");
            setPanel(ui);
            computeUI.setParameters(parameters);
        });

    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return ReadPACShared.getDefaultParameters();
    }

    @Override
    protected void notifySwingGUIs(final org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {

        ProgressAgent progressAgent = getProgressAgent(100);
        Parameters p;
        synchronized (parameters) {
            p = parameters.getReadOnlyClone();
        }
        notifyGUIs(p, false, false);
        progressAgent.setProgress(0.0);
        ui.hidePresentation();
        if (p.get(FILENAME).isEmpty()) {
            outField = null;
            progressAgent.setProgress(1.0);
            inField = null;
            setOutputValue("outField", null);
            progressAgent.setProgress(1.0);
        } else {
            outIrregularField = createPACGeometry(p.get(FILENAME), progressAgent);
            if (outIrregularField != null) {
                setOutputValue("outField", new VNIrregularField(outIrregularField));
            }
            else {
                setOutputValue("outField", null);
                progressAgent.setProgress(1.0);
                return;
            }
            outField = outIrregularField;
            progressAgent.setProgress(0.9);
            params.setActive(false);
            fromIn = true;
            if (outField != inField) {
                inField = outField;
                params.getDownsizeParams().setFieldData(inField.getNNodes(), null);
                params.getValidComponentRange().setContainer(inField);
                glyphsUI.setInData(inField, dataMappingParams);
                if(inField.getComponent("names") != null){
                    params.setParameterActive(false);
                    params.setComponent("names");
                    glyphsUI.updateParams();
                    params.setParameterActive(true);
                }
                params.setChange(org.visnow.vn.lib.basic.mappers.TextGlyphs.Params.COUNT_CHANGED);
            } else {
                params.setChange(org.visnow.vn.lib.basic.mappers.TextGlyphs.Params.GLYPHS_CHANGED);
            }
            params.setActive(true);
            fromIn = false;
            prepareOutputGeometry();
            glyphObj.update(inField, params);
            outObj.addChild(glyphObj);
            show();
            progressAgent.setProgress(1.0);
        }
    }

    public IrregularField createPACGeometry(String path, ProgressAgent progressAgent)
    {
        if (path == null) {
            LOGGER.info("path == null");
            return null;
        }

        IrregularField out = ReadWritePAC.readPAC(path);
        if (out != null) {
            VisNow.get().userMessageSend(this, "File successfully loaded", "", Level.INFO);
        } else {
            VisNow.get().userMessageSend(this, "Error reading PAC file", "Cannot read file " + path, Level.ERROR);
        }
        return out;
    }

    @Override
    public void onInitFinishedLocal()
    {
        if (isForceFlag()) {
            SwingUtilities.invokeLater(new Runnable()
            {
                @Override
                public void run()
                {
                    computeUI.activateOpenDialog();
                }
            });
        }
        outObj.setCreator(this);
        setOutputValue("outObj", new VNGeometryObject(outObj));
    }

    @Override
    public boolean isGenerator()
    {
        return true;
    }

}
