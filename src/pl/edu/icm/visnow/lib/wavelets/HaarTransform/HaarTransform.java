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

package pl.edu.icm.visnow.lib.wavelets.HaarTransform;

import java.util.Arrays;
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
import static pl.edu.icm.visnow.lib.wavelets.HaarTransform.HaarTransformShared.*;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class HaarTransform extends OutFieldVisualizationModule
{

    protected RegularField inField = null;
    protected GUI computeUI = null;
    protected boolean fromUI = false;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    /**
     * Creates a new instance of TestGeometryObject
     */
    public HaarTransform()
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
            new Parameter<>(DIRECTION, Direction.FORWARD),
            new Parameter<>(COMPRESSION, 1d)};
    }
    
    public void update1D()
    {
        int n = inField.getDims()[0];
        int nRed = 1;
        for (int k = 1; k <= n; k *= 2) 
            nRed = k;
        if (nRed < n)
            nRed *= 2;
        outRegularField = new RegularField(new int[] {nRed});
        float[][] inAffine = inField.getAffine();
        outRegularField.setAffine(inAffine);
        float[] inVal = inField.getComponent(0).getRawArray().getFloatData();
        float[] tmpVal = new float[nRed];
        float[] outVal = new float[nRed];
        System.arraycopy(inVal, 0, tmpVal, 0, n);
        for (int i = n; i < tmpVal.length; i++) 
            tmpVal[i] = tmpVal[n - 1];
        for (int kRed = nRed / 2; kRed >= 1; kRed /= 2) {
            for (int it = 0; it < kRed; it++) {
                float t0 = tmpVal[2 * it];
                float t1 = tmpVal[2 * it + 1];
                outVal[it]        = .5f * (t0 + t1);
                outVal[it + kRed] = .5f * (t0 - t1);
            }
            System.arraycopy(outVal, 0, tmpVal, 0, kRed);
        }
        System.arraycopy(inVal, 0, tmpVal, 0, n);
        for (int i = n; i < tmpVal.length; i++) 
            tmpVal[i] = tmpVal[n - 1];
        outRegularField.addComponent(DataArray.create(tmpVal, 1, "original"));
        outRegularField.addComponent(DataArray.create(outVal, 1, "Haar_transform"));
        outField = outRegularField;
    }
    
    private void extend2D(int[] inDims, int n, float[] val)
    {
        for (int i = 0; i < inDims[1]; i++) {
            float v = val[i * n + inDims[0] - 1];
            for (int j = i * n + inDims[0]; j < (i + 1) * n ; j++) 
                val[j] = v;
        }
        for (int i = inDims[1]; i < n; i++) 
            System.arraycopy(val, (inDims[1] - 1) * n, val, i * n, n);
    }
    
    private void compress(float[] inVal, float[] tmpVal)
    {
        int n = tmpVal.length;
        for (int i = 0; i < n; i++)
            tmpVal[i] = Math.abs(inVal[i]);
        Arrays.sort(tmpVal);
        float thr = tmpVal[(int)((n - 1) * (1 - parameters.get(COMPRESSION)))];
        Arrays.fill(tmpVal, 0);
        for (int i = 0; i < n; i++)
            if (Math.abs(inVal[i]) >= thr)
                tmpVal[i] = inVal[i];
    }
    
    public void update2D()
    {
        int[] inDims = inField.getDims();
        int nRed = 1;
        for (int k = 1; k <= inDims[0] || k <= inDims[1]; k *= 2) 
            nRed = k;
        if (nRed < inDims[0] || nRed < inDims[1])
            nRed *= 2;
        outRegularField = new RegularField(new int[] {nRed, nRed});
        float[][] inAffine = inField.getAffine();
        outRegularField.setAffine(inAffine);
        float[] inVal = inField.getComponent(0).getRawArray().getFloatData();
        float[] tmpVal = new float[nRed * nRed];
        float[] outVal = new float[nRed * nRed];
        for (int i = 0; i < inDims[1]; i++) 
            System.arraycopy(inVal, i *  inDims[0], tmpVal, i * nRed, inDims[0]);
        extend2D(inDims, nRed, tmpVal);
        
        for (int kRed = nRed / 2; kRed >= 1; kRed /= 2) {
            int of = kRed * nRed;
            for (int it = 0; it < kRed; it++) 
                for (int jt = 0, kt = it * nRed; jt < kRed; jt++, kt++) {
                    float t00 = tmpVal[2 * kt];
                    float t01 = tmpVal[2 * kt        + 1];
                    float t10 = tmpVal[2 * kt + nRed];
                    float t11 = tmpVal[2 * kt + nRed + 1];
                    outVal[kt]             = .25f * (t00 + t01 + t10 + t11);
                    outVal[kt + kRed]      = .25f * (t00 - t01 + t10 - t11);
                    outVal[kt + of]        = .25f * (t00 + t01 - t10 - t11);
                    outVal[kt + of + kRed] = .25f * (t00 - t01 - t10 + t11);
                }
            for (int i = 0; i < kRed; i++) 
                System.arraycopy(outVal, i * nRed, tmpVal, i * nRed, kRed);
        }
        for (int i = 0; i < inDims[1]; i++) 
            System.arraycopy(inVal, i *  inDims[0], tmpVal, i * nRed, inDims[0]);
        extend2D(inDims, nRed, tmpVal);
        
        outRegularField.addComponent(DataArray.create(tmpVal, 1, "original"));
        outRegularField.addComponent(DataArray.create(outVal, 1, "Haar_transform"));
        outField = outRegularField;
    }
    
    public void updateInverse1D()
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
        
        if (parameters.get(COMPRESSION) < 1)
            compress(inVal, tmpVal);
        else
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
        tmpVal = inField.getComponent("original").getRawArray().getFloatData();
        double s = 0, norm = 0, error = 0;
        for (int i = 0; i < outVal.length; i++)
            s += tmpVal[i];
        s /= n;
        
        for (int i = 0; i < outVal.length; i++) {
            norm += (tmpVal[i] - s) * (tmpVal[i] - s);
            error += (tmpVal[i] - outVal[i]) * (tmpVal[i] - outVal[i]);
        }
        computeUI.showPrecision(Math.sqrt(error / norm));
    }
    
    public void updateInverse2D()
    {
        int[] inDims = inField.getDims();
        int nRed = 1;
        for (int k = 1; k <= inDims[0] || k <= inDims[1]; k *= 2) 
            nRed = k;
        if (nRed < inDims[0] || nRed < inDims[1])
            nRed *= 2;
        outRegularField = new RegularField(new int[] {nRed, nRed});
        int n = nRed * nRed;
        float[][] inAffine = inField.getAffine();
        outRegularField.setAffine(inAffine);
        float[] inVal = null;
        for (DataArray da : inField.getComponents()) 
            if (da.getName().startsWith("Haar"))
                inVal = da.getRawArray().getFloatData();
        if (inVal == null)
            return;
        float[] tmpVal = new float[n];
        float[] outVal = new float[n];
        if (parameters.get(COMPRESSION) < 1)
            compress(inVal, tmpVal);
        else
            System.arraycopy(inVal, 0, tmpVal, 0, n);
        
        for (int kRed = 1; kRed < nRed; kRed *= 2) {
            int of = kRed * nRed;
            for (int it = 0; it < kRed; it++) 
                for (int jt = 0, kt = it * nRed; jt < kRed; jt++, kt++) {
                float t00 = tmpVal[kt];
                float t01 = tmpVal[kt + kRed];
                float t10 = tmpVal[kt + of];
                float t11 = tmpVal[kt + of + kRed];
                outVal[2 * kt]            = t00 + t01 + t10 + t11;
                outVal[2 * kt        + 1] = t00 - t01 + t10 - t11;
                outVal[2 * kt + nRed]     = t00 + t01 - t10 - t11;
                outVal[2 * kt + nRed + 1] = t00 - t01 - t10 + t11;
            }
            for (int i = 0; i < 2 * kRed; i++) 
                System.arraycopy(outVal, i * nRed, tmpVal, i * nRed, 2 * kRed);
        }
        for (DataArray da : inField.getComponents()) {
            tmpVal = new float[n];
            System.arraycopy(da.getRawArray().getFloatData(), 0, tmpVal, 0, n);
            outRegularField.addComponent(DataArray.create(tmpVal, 1, da.getName()));
        }
        outRegularField.addComponent(DataArray.create(outVal, 1, "Inverse_Haar_transform"));
        outField = outRegularField;
        tmpVal = inField.getComponent("original").getRawArray().getFloatData();
        double s = 0, norm = 0, error = 0;
        for (int i = 0; i < outVal.length; i++)
            s += tmpVal[i];
        s /= n;
        
        for (int i = 0; i < outVal.length; i++) {
            norm += (tmpVal[i] - s) * (tmpVal[i] - s);
            error += (tmpVal[i] - outVal[i]) * (tmpVal[i] - outVal[i]);
        }
        computeUI.showPrecision(Math.sqrt(error / norm));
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

        if (parameters.get(DIRECTION) == Direction.FORWARD) {
            if (inField.getDims().length == 1)
                update1D();
            else
                update2D();
        }
        else {
            if (inField.getDims().length == 1)
                updateInverse1D();
            else
                updateInverse2D();
        }
        setOutputValue("outField", new VNRegularField(outRegularField));
        prepareOutputGeometry();
        show();
    }
}
