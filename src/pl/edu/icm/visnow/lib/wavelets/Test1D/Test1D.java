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

package pl.edu.icm.visnow.lib.wavelets.Test1D;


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
import static pl.edu.icm.visnow.lib.wavelets.Test1D.Test1DShared.*;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class Test1D extends OutFieldVisualizationModule
{

    protected GUI computeUI = null;
    protected boolean fromUI = false;
    public static OutputEgg[] outputEggs = null;

    /**
     * Creates a new instance of TestGeometryObject
     */
    public Test1D()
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
            new Parameter<>(SIZE, 3000),
            new Parameter<>(TYPE, 0)};
    }

    @Override
    public boolean isGenerator()
    {
        return true;
    }
    
    @Override
    public void onActive()
    {
        Parameters p;
        synchronized (parameters) {
            p = parameters.getReadOnlyClone();
        }
        notifyGUIs(p, false, false);
            int n       = parameters.get(SIZE) + 1;
            float dx = 12f / (n - 1);
            outRegularField = new RegularField(new int[]{n});
            outRegularField.setName("Test1D");
            float[] v =new float[n];
            float[] crds = new float[3 * n];
            Arrays.fill(crds, 0);
            switch (parameters.get(TYPE)) {
                case 0:
                    for (int i = 0; i < n; i++) {
                        float u = crds[3 * i] = -4 + i * dx;
                        if (u < 2.f/61)
                            v[i] = 0;
                        else if (u < 2)
                            v[i] = (float)Math.sin(Math.PI / u);
                        else if (u < 3)
                            v[i] = 1;
                        else if (u < 4)
                            v[i] = .5f + (float)(Math.cos((u - 3) * Math.PI) / 2);
                        else 
                            v[i] = 0;
                    }
                    break;
                case 1:
                    for (int i = 0; i < n; i++) {
                        float u = crds[3 * i] = -4 + i * dx;
                        if (u < 0)
                            v[i] = 4 * (float)(-Math.cos(u * u * u) + (6 + u) * Math.cos(Math.PI * u * u));
                        else
                            v[i] = 4 * (float)(Math.sin(Math.PI * u) + (1 - u * u / 30) * Math.sin(Math.PI * u * u) - 2);
                    }
                    break;
            }
            outRegularField.setCoords(new FloatLargeArray(crds), 0);
            outRegularField.addComponent(DataArray.create(v, 1, "test_data"));
            setOutputValue("outField", new VNRegularField(outRegularField));
            outField = outRegularField;
            
        prepareOutputGeometry();
        show();
    }
}
