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
package pl.edu.icm.visnow.lib.basic.filters.TimeToCoordinate;

import java.util.Arrays;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.*;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;

/**
 *
 * @author Krzysztof S. Nowinski
 * Warsaw University, ICM
 */
public class TimeToCoordinate extends OutFieldVisualizationModule

{
    private GUI computeUI = null;
    protected RegularField inField = null;
    protected Params params;
    protected boolean fromGUI = false;
    protected boolean separate = false;

    public TimeToCoordinate()
    {
        parameters = params = new Params();
        params.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                fromGUI = true;
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            public void run()
            {
                computeUI = new GUI();
            }
        });
        computeUI.setParams(params);
        ui.addComputeGUI(computeUI);
        setPanel(ui);
        outObj.setName("accumulated");
    }

    private void reset()
    {
        outField = null;
        setOutputValue("regularOutField", null);
        setOutputValue("irregularOutField", null);
        outObj.clearAllGeometry();
    }

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    protected void processRegularField(RegularField inField)
    {
        boolean outCoordsNecessary = inField.hasCoords();
        int[] inDims = inField.getDims();
        if (inDims.length > 2)
            return;
        int inNNodes = (int)inField.getNNodes();
        float[] timeSteps = inField.getTimesteps();
        if (timeSteps.length < 2)
            return;
        int nTimeSteps = timeSteps.length;
        float tLow = timeSteps[0];
        float tUp  = timeSteps[timeSteps.length - 1];
        float dt = (tUp - tLow) / (timeSteps.length - 1);
        if (!outCoordsNecessary)
            for (int i = 0; i < timeSteps.length; i++) 
                if (timeSteps[i] - (tLow + (float)i * dt) > .001f * dt) {
                    outCoordsNecessary = true;
                    break;
                }
        
        int axis = params.getAxis();
        float tCoordLow = params.getCoordRange()[0];
        float tCoordUp  = params.getCoordRange()[1];
        float dtCoord = (tCoordUp - tCoordLow) / (tUp - tLow);
        int[] outDims = new int[inDims.length + 1];
        System.arraycopy(inDims, 0, outDims, 0, inDims.length);
        outDims[outDims.length - 1] = nTimeSteps;
        int outNNodes = inNNodes * nTimeSteps;
        outRegularField = new RegularField(outDims);
        outRegularField.setNSpace(3);
        if (outCoordsNecessary) {
            float[] outCoords = new float[3 * outNNodes];
            if (!inField.hasCoords()) {
                float[] inCoords = inField.getCoordsFromAffine().getData();
                for (int i = 0; i < nTimeSteps; i++) {
                    System.arraycopy(inCoords, 0, outCoords, 3 * i * inNNodes, 3 * inNNodes);
                    for (int j = 0; j < inNNodes; j++)
                        outCoords[3 * (i * inNNodes + j) + axis] = tCoordLow + dtCoord * (timeSteps[i] - tLow);
                }
            } else {
                for (int i = 0; i < nTimeSteps; i++) {
                    System.arraycopy(inField.getCoords(timeSteps[i]).getData(), 0, outCoords, 3 * i * inNNodes, 3 * inNNodes);
                    for (int j = 0; j < inNNodes; j++) 
                        outCoords[3 * (i * inNNodes + j) + axis] = tCoordLow + dtCoord * (timeSteps[i] - tLow);
                }
            }
            outRegularField.setCoords(new FloatLargeArray(outCoords));
        }
        else {
            float[][] inAffine  = inField.getAffine();
            float[][] outAffine = new float[4][3];
            for (int i = 0; i < outAffine.length; i++) 
                System.arraycopy(inAffine[i], 0, outAffine[i], 0, 3);
            outAffine[3][axis] = tLow;
            Arrays.fill(outAffine[axis], 0);
            outAffine[axis][axis] = dtCoord;
            outRegularField.setAffine(outAffine);
        }
        
        for (DataArray inDa : inField.getComponents()) 
            if (inDa.isNumeric()) {
                int vLen = inDa.getVectorLength(); 
                int ndata = inNNodes * vLen;
                switch (inDa.getType()) {
                case FIELD_DATA_BYTE:
                    byte[] outBData = new byte[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((short[])inDa.getRawArray(timeSteps[i]).getData(), 0, outBData, i * ndata, ndata);
                    outRegularField.addComponent(DataArray.create(outBData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_SHORT:
                    short[] outSData = new short[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((short[])inDa.getRawArray(timeSteps[i]).getData(), 0, outSData, i * ndata, ndata);
                    outRegularField.addComponent(DataArray.create(outSData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_INT:
                    int[] outIData = new int[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((int[])inDa.getRawArray(timeSteps[i]).getData(), 0, outIData, i * ndata, ndata);
                    outRegularField.addComponent(DataArray.create(outIData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_FLOAT:
                    float[] outFData = new float[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((float[])inDa.getRawArray(timeSteps[i]).getData(), 0, outFData, i * ndata, ndata);
                    outRegularField.addComponent(DataArray.create(outFData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_DOUBLE:
                    double[] outDData = new double[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((double[])inDa.getRawArray(timeSteps[i]).getData(), 0, outDData, i * ndata, ndata);
                    outRegularField.addComponent(DataArray.create(outDData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                }
            }
        float[][] inPhysExtents = inField.getPhysExtents();
        float[][] outPhysExtents = new float[2][3];
        for (int i = 0; i < 2; i++) 
            System.arraycopy(inPhysExtents[i], 0, outPhysExtents[i], 0, 3);
        outPhysExtents[0][axis] = tLow;
        outPhysExtents[1][axis] = tUp;
        outRegularField.setPhysExtents(outPhysExtents);
    }
    
    protected void processIrregularField(IrregularField input)
    {
        
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null)
            return;
        VNField input = ((VNField) getInputFirstValue("inField"));
        if (input instanceof VNRegularField) {
            processRegularField(((VNRegularField) input).getField());
            outField = outRegularField;
        }
        else {
            processIrregularField(((VNIrregularField) input).getField());
            outField = outRegularField;
        }
        prepareOutputGeometry();
        show();
        setOutputValue("outField", new VNRegularField((RegularField) outField));
        fromGUI = false;
    }
}
