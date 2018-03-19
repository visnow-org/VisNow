//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version.
 */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.filters.TimeToDimension;

import java.util.Arrays;
import org.apache.log4j.Logger;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.ParameterProxy;
import static pl.edu.icm.visnow.lib.basic.filters.TimeToDimension.TimeToDimensionShared.*;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.field.TimeToDim;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class TimeToDimension extends OutFieldVisualizationModule
{
    private static final Logger LOGGER = Logger.getLogger(TimeToDimension.class);
    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    private GUI computeUI = null;
    protected Field inField = null;
    protected Field in = null;

    public TimeToDimension()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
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
            new Parameter<>(TIME_COORD_MIN, 0f),
            new Parameter<>(TIME_COORD_MAX, 1f),
            new Parameter<>(REGULAR, false),
            new Parameter<>(N_TIMESTEPS, 50),
            new Parameter<>(META_T_MIN, 0f),
            new Parameter<>(META_T_MAX, 1f),
            new Parameter<>(META_RADIUS, 1f)
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        parameters.set(META_T_MIN, inField.getStartTime());
        parameters.set(META_T_MAX, inField.getEndTime());
        float[][] ext = inField.getExtents();
        parameters.set(META_RADIUS, (float)Math.sqrt((ext[1][0] - ext[0][0]) * (ext[1][0] - ext[0][0]) +
                                                     (ext[1][1] - ext[0][1]) * (ext[1][1] - ext[0][1]) +
                                                     (ext[1][2] - ext[0][2]) * (ext[1][2] - ext[0][2])));
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {
        LOGGER.debug("fromVNA: " + isFromVNA());
        float[][] affine = null;
        float[][] effectiveAffine = new float[4][3];
        if (getInputFirstValue("inField") != null) {
            in = ((VNField) getInputFirstValue("inField")).getField();
            if (in == null)
                return;
            if (in != inField) {
                if (in.getTrueNSpace() == 3) {
                    computeUI.setReasonForRejectionText("<html>Field is essentially 3-dimensional<p>no free dimension to map the time</html>");
                    return;
                }
                inField = in.cloneShallow();
                if (inField.getStartTime() == inField.getEndTime()) {
                    computeUI.setReasonForRejectionText("<html>Field is time invariant<p>no action will be done</html>");
                    outField = inField.cloneShallow();
                }
                else if (!in.hasCoords() && in.getTrueNSpace() == -1) {
                    computeUI.setReasonForRejectionText("<html>Field is affine but out of xy plane<p>It will be rotated to this planee</html>");
                    affine = ((RegularField)in).getAffine();
                    for (int i = 0; i < affine.length; i++)
                        Arrays.fill(effectiveAffine[i], 0);
                    switch (((RegularField)in).getDimNum()) {
                    case 1:
                        effectiveAffine[0][0] = (float)Math.sqrt(affine[0][0] * affine[0][0] +
                                                                 affine[0][1] * affine[0][1] +
                                                                 affine[0][2] * affine[0][2]);
                    case 2:
                        float t = 0, c = 0, u = 0;
                        for (int i = 0; i < 3; i++) {
                            t += affine[0][i] * affine[0][i]; 
                            c += affine[0][i] * affine[1][i];
                            u += affine[1][i] * affine[1][i];
                        }
                        t = (float)Math.sqrt(t);
                        u = (float)Math.sqrt(u);
                        c /= t * u;
                        effectiveAffine[0][0] = t;
                        effectiveAffine[1][1] = c * u;
                        effectiveAffine[1][1] = (float)Math.sqrt(1 - c * c) * u;
                    }
                }
                
                else {
                    validateParamsAndSetSmart(false);
                    notifyGUIs(parameters, false, false);
                }
            }
            if (parameters.get(REGULAR))
                outField = TimeToDim.fieldTimeToCoord(inField, parameters.get(N_TIMESTEPS),
                                                               parameters.get(TIME_COORD_MIN),
                                                               parameters.get(TIME_COORD_MAX));
            else
                outField = TimeToDim.fieldTimeToCoord(inField, parameters.get(TIME_COORD_MIN),
                                                               parameters.get(TIME_COORD_MAX));
            if (outField instanceof RegularField) {
                setOutputValue("regularOutField", new VNRegularField((RegularField) outField));
                setOutputValue("irregularOutField", null);
            } else {
                setOutputValue("irregularOutField", new VNIrregularField((IrregularField) outField));
                setOutputValue("regularOutField", null);
            }
            prepareOutputGeometry();
            show();
        }
    }
}
