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

package pl.edu.icm.visnow.lib.wavelets.Spectrum;

import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static pl.edu.icm.visnow.lib.wavelets.Spectrum.SpectrumShared.*;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class Spectrum extends OutFieldVisualizationModule
{

    protected RegularField inField = null;
    protected GUI computeUI = null;
    protected boolean fromUI = false;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    /**
     * Creates a new instance of TestGeometryObject
     */
    public Spectrum()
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
            new Parameter<>(SIZE, 100),
            new Parameter<>(FMAX, 100f),
            new Parameter<>(FMIN, 1f),
            new Parameter<>(TYPE, WaveletType.MEX_HAT),
            new Parameter<>(FREQ, 1),};
    }
    public void update()
    {
        int nFreq = parameters.get(SIZE) + 1;
        int n = inField.getDims()[0];
        outRegularField = new RegularField(new int[] {n, nFreq});
        float[][] inAffine = inField.getAffine();
        float[][] outAffine = new float[4][3];
        for (int i = 0; i < outAffine.length; i++)
            System.arraycopy(inAffine[i], 0, outAffine[i], 0, 3);
        outAffine[1][1] = outAffine[0][0] * n / (2.f * nFreq);
        double dx = outAffine[0][0];
        outRegularField.setAffine(outAffine);
        float[] inVal = inField.getComponent(0).getRawArray().getFloatData();
        float[] outVal = new float[n * nFreq];
        double[] kernel = new double[2 * n];
        for (int ifr = 0, l = 0; ifr < nFreq; ifr++) {
            double scale = Math.exp(ifr / (nFreq - 1.) * 
                                   (Math.log(parameters.get(FMAX)) - Math.log(parameters.get(FMIN))))* 
                                    parameters.get(FMIN);  
            if (ifr % 10 == 0)
                System.out.printf("%3d %7.4f%n", ifr, scale);
            switch (parameters.get(TYPE)) {
                case HAAR:
                    for (int i = 0; i < n; i++) {
                        double u = ((i - n / 2) * dx * scale);
                        if (u < -1)
                            kernel[i] = 0;
                        else if (u < 0)
                            kernel[i] = -1;
                        else if (u < 1)
                            kernel[i] = 1;
                        else 
                            kernel[i] = 0;
                    }
                    break;
                case MEX_HAT:
                    for (int i = 0; i < n; i++) {
                        double u = ((i - n / 2) * dx * scale);
                        kernel[i] = (Math.exp(- u * u / 2) * (1 - u * u) * Math.sqrt(scale));
                    }
                    break;
                case MORLET:
                    float s = 6 / (float)(2*Math.PI); 
                    float freq = parameters.get(FREQ);
                    for (int i = 0; i < n; i++) {
                        double u = ((i - n / 2) * dx * scale);
                        kernel[i] = (float)(Math.cos(2 * Math.PI * freq * u) * Math.exp(- u * u / (2 * s * s)));
                    }
                    break;
            }
            for (int it = 0; it < n; it++, l++) {
                double s = 0, v = 0;
                int imin = -n / 2;
                if (it + imin < 0)
                    imin = -it;
                int imax = n / 2;
                if (it + imax > n)
                    imax = n - it;
                for (int i = imin; i < imax; i++) {
                    double d = kernel[i + n / 2];
                    s += d * d;
                    v += inVal[it + i] * d;
                }
                outVal[l] = (float)(v / Math.sqrt(s));
            }
        }
        outRegularField.addComponent(DataArray.create(outVal, 1, "spectrum"));
        outField = outRegularField;
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {

        if (getInputFirstValue("inField") == null ||
                ((VNField) getInputFirstValue("inField")).getField() == null) {
            inField = null;
            outField = null;
            return;
        }
        outObj.clearAllGeometry();
        inField = ((VNRegularField)getInputFirstValue("inField")).getField();
        if (!inField.hasNumericComponent()) {
            inField = null;
            outField = null;
            return;
        }

        update();
        setOutputValue("outField", new VNRegularField(outRegularField));
        prepareOutputGeometry();
        show();
    }
}
