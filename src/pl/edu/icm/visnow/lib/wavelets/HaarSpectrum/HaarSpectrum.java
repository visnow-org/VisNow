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

package pl.edu.icm.visnow.lib.wavelets.HaarSpectrum;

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
import static pl.edu.icm.visnow.lib.wavelets.HaarSpectrum.HaarShared.DIRECTION;
import pl.edu.icm.visnow.lib.wavelets.HaarSpectrum.HaarShared.Direction;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class HaarSpectrum extends OutFieldVisualizationModule
{

    protected RegularField inField = null;
    protected GUI computeUI = null;
    protected boolean fromUI = false;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    /**
     * Creates a new instance of TestGeometryObject
     */
    public HaarSpectrum()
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
            new Parameter<>(DIRECTION, Direction.FORWARD)};
    }
    
    public void update()
    {
        int n = inField.getDims()[0];
        int nRed = 1;
        for (int k = 1; k <= n; k *= 2) 
            nRed = k;
        outRegularField = new RegularField(new int[] {nRed});
        float[][] inAffine = inField.getAffine();
        outRegularField.setAffine(inAffine);
        float[] inVal = inField.getComponent(0).getRawArray().getFloatData();
        float[] tmpVal = new float[nRed];
        float[] outVal = new float[nRed];
        System.arraycopy(inVal, 0, tmpVal, 0, nRed);
        for (int kRed = nRed / 2; kRed >= 1; kRed /= 2) {
            for (int it = 0; it < kRed; it++) {
                float t0 = tmpVal[2 * it];
                float t1 = tmpVal[2 * it + 1];
                outVal[it]        = .5f * (t0 + t1);
                outVal[it + kRed] = .5f * (t0 - t1);
            }
            System.arraycopy(outVal, 0, tmpVal, 0, kRed);
        }
        System.arraycopy(inVal, 0, tmpVal, 0, nRed);
        outRegularField.addComponent(DataArray.create(tmpVal, 1, "original"));
        outRegularField.addComponent(DataArray.create(outVal, 1, "Haar_transform"));
        outField = outRegularField;
    }
    
    public void updateInverse()
    {
        int n = inField.getDims()[0];
        int nRed = 1;
        for (int k = 1; k <= n; k *= 2) 
            nRed = k;
        outRegularField = new RegularField(new int[] {nRed});
        float[][] inAffine = inField.getAffine();
        outRegularField.setAffine(inAffine);
        float[] inVal = null;
        for (DataArray da : inField.getComponents()) 
            if (da.getName().startsWith("Haar"))
                inVal = da.getRawArray().getFloatData();
        if (inVal == null)
            return;
        float[] tmpVal = new float[nRed];
        float[] outVal = new float[nRed];
        System.arraycopy(inVal, 0, tmpVal, 0, nRed);
        for (int kRed = 1; kRed < nRed; kRed *= 2) {
            for (int it = 0; it < kRed; it++) {
                float t0 = tmpVal[it];
                float t1 = tmpVal[it + kRed];
                outVal[2 * it]     = t0 + t1;
                outVal[2 * it + 1] = t0 - t1;
            }
            System.arraycopy(outVal, 0, tmpVal, 0, 2 * kRed);
        }
        for (DataArray da : inField.getComponents()) {
            tmpVal = new float[nRed];
            System.arraycopy(da.getRawArray().getFloatData(), 0, tmpVal, 0, nRed);
            outRegularField.addComponent(DataArray.create(tmpVal, 1, da.getName()));
        }
        outRegularField.addComponent(DataArray.create(outVal, 1, "Inverse_Haar_transform"));
        outField = outRegularField;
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

        if (parameters.get(DIRECTION) == Direction.FORWARD)
             update();
        else
            updateInverse();
        setOutputValue("outField", new VNRegularField(outRegularField));
        prepareOutputGeometry();
        show();
    }
}
