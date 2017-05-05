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
 exception statement from your version. */
//</editor-fold>

package pl.edu.icm.visnow.lib.wavelets.MexicanHat;

import java.util.Arrays;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static pl.edu.icm.visnow.lib.wavelets.MexicanHat.MexicanHatShared.*;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class MexicanHat extends OutFieldVisualizationModule
{

    protected GUI computeUI = null;
    protected boolean fromUI = false;
    public static OutputEgg[] outputEggs = null;

    /**
     * Creates a new instance of TestGeometryObject
     */
    public MexicanHat()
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
            new Parameter<>(TWODIM, false),
            new Parameter<>(SCALE, 0),
            new Parameter<>(SHIFT, 0f),
            new Parameter<>(SIZE, 3000),
            new Parameter<>(SCALE1, 0),
            new Parameter<>(SHIFT1, 0f),
            new Parameter<>(SIZE1, 500),};
    }

    @Override
    public boolean isGenerator()
    {
        return true;
    }

    public void createTestPoints(Parameters p)
    {
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {
        Parameters p;
        synchronized (parameters) {
            p = parameters.getReadOnlyClone();
        }
        notifyGUIs(p, false, false);
        if (!parameters.get(TWODIM)) {
            int n       = parameters.get(SIZE);
            float shift = parameters.get(SHIFT);
            int scale   = (int)Math.pow(2, parameters.get(SCALE));
            float dx = 10f / (n - 1);
            outRegularField = new RegularField(new int[]{n});
            outRegularField.setName("Mex Hat");
            float[] v =new float[n];
            float[] crds = new float[3 * n];
            Arrays.fill(crds, 0);
            for (int i = 0; i < n; i++) {
                float x = crds[3 * i] = -5 + i * dx;
                float u = (x - shift) * scale;
                v[i] = (float)(Math.exp(- u * u / 2) * (1 - u * u) * Math.sqrt(scale));
            }
            outRegularField.setCoords(new FloatLargeArray(crds), 0);
            outRegularField.addComponent(DataArray.create(v, 1, "hat"));
            setOutputValue("outField", new VNRegularField(outRegularField));
            outField = outRegularField;
        }
        else {
            int n        = parameters.get(SIZE);
            int n1       = parameters.get(SIZE1);
            float shift  = parameters.get(SHIFT);
            float shift1 = parameters.get(SHIFT1);
            int scale   = (int)Math.pow(2, parameters.get(SCALE));
            int scale1  = (int)Math.pow(2, parameters.get(SCALE1));
            float dx = 10f / (n - 1);
            float dy = 10f / (n1 - 1);
            outRegularField = new RegularField(new int[]{n, n1});
            outRegularField.setName("Mex Hat");
            float[] val =new float[n * n1];
            float[] crds = new float[3 * n * n1];
            Arrays.fill(crds, 0);
            for (int i = 0, l = 0; i < n1; i++) 
                for (int j = 0; j < n; j++, l++) {
                    float y = crds[3 * l + 1] = -5 + i * dy;
                    float x = crds[3 * l]     = -5 + j * dx;
                    float u = (x - shift)  * scale;
                    float v = (y - shift1) * scale1;
                    val[l] = (float)(Math.exp(- (u * u + v * v) / 2) * (1 - u * u - v * v) * Math.sqrt(scale * scale1));
                }
            outRegularField.setCoords(new FloatLargeArray(crds), 0);
            outRegularField.addComponent(DataArray.create(val, 1, "hat"));
            setOutputValue("outField", new VNRegularField(outRegularField));
            outField = outRegularField;
        }
            
        prepareOutputGeometry();
        show();
    }
}
