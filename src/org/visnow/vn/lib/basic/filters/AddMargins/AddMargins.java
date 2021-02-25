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
package org.visnow.vn.lib.basic.filters.AddMargins;

import java.util.Arrays;
import org.apache.log4j.Logger;
import org.visnow.jscic.RegularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.engine.core.Parameters;
import static org.visnow.vn.gui.widgets.RunButton.RunState.*;
import static org.visnow.vn.lib.basic.filters.AddMargins.AddMarginsShared.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.jvia.spatialops.Padding;
import org.visnow.jvia.spatialops.Padding.PaddingType;
import org.visnow.vn.system.main.VisNow;
import org.visnow.vn.system.utils.usermessage.Level;
import java.io.*;
import javax.net.ssl.*;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.RegularFieldSchema;
import org.visnow.jvia.spatialops.Padding; 

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class AddMargins extends OutFieldVisualizationModule
{

    private static final Logger LOGGER = Logger.getLogger(AddMargins.class);

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI = null;
    protected RegularField inField = null;
    private int runQueue = 0;
    
    private static SSLSocketFactory factory = null;
    private static SSLSocket socket = null;
    private static ObjectOutputStream os = null;
    private static ObjectInputStream is = null;
    private static boolean valuesSetFlag = false;
    
    public AddMargins()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name.equals(RUNNING_MESSAGE.getName()) && parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                    runQueue++;
                    startAction();
                } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                ui.addComputeGUI(computeUI);
                setPanel(ui);
                computeUI.setParameters(parameters);
            }
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(MARGINS, new long[][]{{10, 10}, {0, 0}, {0, 0}}),
            new Parameter<>(PADDING_TYPE, PaddingType.ZERO),
            new Parameter<>(REFLECT_VECTORS, false),
            new Parameter<>(SELECTED_COMPONENTS, new int[]{}),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN),
            new Parameter<>(META_COMPONENT_NAMES, new String[]{})
        };
    }
    
    private RegularField remotePadFieldPOC(final RegularField inField, final int[] selectedComponents, final long[][] paddingSize, final PaddingType paddingType, final boolean reflectVectors){
        try{
            if(!valuesSetFlag){
                factory = (SSLSocketFactory)SSLSocketFactory.getDefault();
                socket = (SSLSocket)factory.createSocket("127.0.0.1", 9998);
                socket.startHandshake();
                System.out.println("After handshake. Outputing");
                os = new ObjectOutputStream(socket.getOutputStream());
                os.flush();
                System.out.println("Inputting");
                is = new ObjectInputStream(socket.getInputStream());
                valuesSetFlag = true;
            }
            
            System.out.println("Writing objects");
            os.writeObject(inField);
            os.writeObject(selectedComponents);
            os.writeObject(paddingSize);
            os.writeObject(paddingType);
            os.writeObject(reflectVectors);

            os.flush();

            RegularField response = null;
            if((response = (RegularField)is.readObject()) != null){
                System.out.println("Response received");
            }
            
            socket.close();
            return response;
        }
        catch(Exception e){
            return null;
        }
    }

    protected void extendedField(Parameters p)
    {
        try {
//            outRegularField = Padding.padField(inField, p.get(SELECTED_COMPONENTS), p.get(MARGINS), parameters.get(PADDING_TYPE), parameters.get(REFLECT_VECTORS));
            outRegularField = remotePadFieldPOC(inField, p.get(SELECTED_COMPONENTS), p.get(MARGINS), parameters.get(PADDING_TYPE), parameters.get(REFLECT_VECTORS));
        } catch (Exception ex) {
            VisNow.get().userMessageSend(null, "Cannot create output field", ex.getMessage(), Level.ERROR);
        }
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        parameters.set(META_COMPONENT_NAMES, inField.getComponentNames());
        if (resetParameters && inField.getNComponents() > 0)
            parameters.set(SELECTED_COMPONENTS, new int[]{0});
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }

    @Override
    public void onActive()
    {
        LOGGER.debug("isFromVNA = " + isFromVNA());

        if (getInputFirstValue("inField") != null) {
            RegularField newField = ((VNRegularField) getInputFirstValue("inField")).getField();
            boolean isDifferentField = !isFromVNA() && (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
            boolean isNewField = !isFromVNA() && newField != inField;
            inField = newField;

            Parameters p;

            synchronized (parameters) {
                validateParamsAndSetSmart(isDifferentField);
                p = parameters.getReadOnlyClone();
            }

            notifyGUIs(p, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

            if (runQueue > 0 || p.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {
                runQueue = Math.max(runQueue - 1, 0); //can be run (-> decreased) in run dynamically mode on input attach or new inField data
                extendedField(p);
                if (outRegularField == null) {
                    setOutputValue("outField", null);
                } else {
                    setOutputValue("outField", new VNRegularField(outRegularField));
                }
                outField = outRegularField;
                prepareOutputGeometry();
                show();
            }
        }
    }
}
