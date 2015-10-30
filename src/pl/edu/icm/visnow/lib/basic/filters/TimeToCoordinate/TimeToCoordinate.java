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


import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.*;
import pl.edu.icm.visnow.lib.types.VNField;
import static pl.edu.icm.jscic.cells.CellType.*;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;

/**
 * converts time dependent field to a static field with time as the user defined index/coordinate
 * returns a field with coords if input field had coords or if time steps were not equally spaced
 * 
 * @author Krzysztof S. Nowinski
 * Warsaw University, ICM
 * 
 */
public class TimeToCoordinate extends OutFieldVisualizationModule

{
    private GUI computeUI = null;
    protected Field           inField = null;
    protected RegularField   rInField = null;
    protected IrregularField iInField = null;
    protected Params params;
    protected boolean fromGUI = false;
    protected int[] inDims;
    protected int axis, inNNodes, nTimeSteps, outNNodes;
    protected float[] timeSteps;
    protected float[] outCoords;
    protected float tLow, tUp, tCoordLow, tCoordUp, dtCoord;
    protected float[][] inAffine;
    protected float[][] outAffine = new float[4][3];
    protected float[] timeDir = new float[]{0,0,1};
    protected boolean outCoordsNecessary;

    public TimeToCoordinate()
    {
        parameters = params = new Params();
        params.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent evt)
            {
                fromGUI = true;
                tCoordLow = params.getCoordRange()[0];
                tCoordUp  = params.getCoordRange()[1];
                dtCoord = (tCoordUp - tCoordLow) / (tUp - tLow);
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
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
    
    protected void updateCoords()
    {
    }
    
    private void updataComponents()
    {
        for (DataArray inDa : inField.getComponents()) 
            if (inDa.isNumeric()) {
                int vLen = inDa.getVectorLength(); 
                int ndata = inNNodes * vLen;
                switch (inDa.getType()) {
                case FIELD_DATA_BYTE:
                    byte[] outBData = new byte[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((short[])inDa.getRawArray(timeSteps[i]).getData(), 0, outBData, i * ndata, ndata);
                    outField.addComponent(DataArray.create(outBData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_SHORT:
                    short[] outSData = new short[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((short[])inDa.getRawArray(timeSteps[i]).getData(), 0, outSData, i * ndata, ndata);
                    outField.addComponent(DataArray.create(outSData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_INT:
                    int[] outIData = new int[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((int[])inDa.getRawArray(timeSteps[i]).getData(), 0, outIData, i * ndata, ndata);
                    outField.addComponent(DataArray.create(outIData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_FLOAT:
                    float[] outFData = new float[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((float[])inDa.getRawArray(timeSteps[i]).getData(), 0, outFData, i * ndata, ndata);
                    outField.addComponent(DataArray.create(outFData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                case FIELD_DATA_DOUBLE:
                    double[] outDData = new double[outNNodes * vLen];
                    for (int i = 0; i < nTimeSteps; i++) 
                        System.arraycopy((double[])inDa.getRawArray(timeSteps[i]).getData(), 0, outDData, i * ndata, ndata);
                    outField.addComponent(DataArray.create(outDData, vLen, inDa.getName(), inDa.getUnit(), inDa.getUserData()).
                            preferredRanges(inDa.getPreferredMinValue(),     inDa.getPreferredMaxValue(), 
                                            inDa.getPreferredPhysMinValue(), inDa.getPreferredPhysMaxValue()));
                    break;
                }
            }
    }
    
    protected void updateExtents()
    {
        float[][] inPhysExtents = inField.getPhysExtents();
        float[][] outPhysExtents = new float[2][3];
        for (int i = 0; i < 2; i++) 
            System.arraycopy(inPhysExtents[i], 0, outPhysExtents[i], 0, 3);
        outPhysExtents[0][axis] = tLow;
        outPhysExtents[1][axis] = tUp;
        outField.setPhysExtents(outPhysExtents);
    }
    
    protected void processRegularField(RegularField inField)
    {
        outCoordsNecessary = inField.hasCoords();
        inDims = inField.getDims();
        if (inDims.length > 2)
            return;
        tLow = timeSteps[0];
        tUp  = timeSteps[timeSteps.length - 1];
        float dt = (tUp - tLow) / (timeSteps.length - 1);
        if (!outCoordsNecessary)
            for (int i = 0; i < timeSteps.length; i++) 
                if (timeSteps[i] - (tLow + (float)i * dt) > .001f * dt) {
                    outCoordsNecessary = true;
                    break;
                }
        int[] outDims = new int[inDims.length + 1];
        System.arraycopy(inDims, 0, outDims, 0, inDims.length);
        outDims[outDims.length - 1] = nTimeSteps;
        outField = outRegularField = new RegularField(outDims);
        outField.setNSpace(3);
        if (outCoordsNecessary && (outCoords == null || outCoords.length != 3 * outNNodes))
            outCoords = new float[3 * outNNodes];
        if (inField.hasCoords()) {
            for (int i = 0; i < nTimeSteps; i++) {
                System.arraycopy(inField.getCoords(timeSteps[i]).getData(), 0, outCoords, 3 * i * inNNodes, 3 * inNNodes);
                
                for (int j = 0; j < inNNodes; j++) 
                    for (int k = 0; k < 3; k++) 
                       outCoords[3 * (i * inNNodes + j) + k] = tCoordLow + dtCoord * (timeSteps[i] - tLow);
            }
            outRegularField.setCurrentCoords(new FloatLargeArray(outCoords));
        } else if (outCoordsNecessary) {
            float[] inCoords = ((RegularField)inField).getCoordsFromAffine().getData();
            for (int i = 0; i < nTimeSteps; i++) {
                System.arraycopy(inCoords, 0, outCoords, 3 * i * inNNodes, 3 * inNNodes);
                float tOff = tCoordLow + dtCoord * (timeSteps[i] - tLow);
                for (int j = 0; j < inNNodes; j++)
                    for (int k = 0; k < 3; k++) 
                        outCoords[3 * (i * inNNodes + j) + k] = tOff * timeDir[k];
            }
            outRegularField.setCurrentCoords(new FloatLargeArray(outCoords));
        } else {
            inAffine  = ((RegularField)inField).getAffine();
            for (int i = 0; i < outAffine.length; i++) 
                System.arraycopy(inAffine[i], 0, outAffine[i], 0, 3);
            for (int i = 0; i < 3; i++) 
                outAffine[inDims.length][i] = dtCoord * timeDir[i];
            outRegularField.setAffine(outAffine);
        }
        updataComponents();
        updateExtents();
    }
    
    protected void processIrregularField(IrregularField input)
    {
        if (timeSteps.length < 2)
            return;
        outCoordsNecessary = true;
        outField = outIrregularField = new IrregularField(outNNodes);
        if (outCoords == null || outCoords.length != 3 * outNNodes)
            outCoords = new float[3 * outNNodes];
        axis = 2;
        for (int i = 0; i < nTimeSteps; i++) {
            System.arraycopy(inField.getCoords(timeSteps[i]).getData(), 0, outCoords, 3 * i * inNNodes, 3 * inNNodes);
            for (int j = 0; j < inNNodes; j++) 
                outCoords[3 * (i * inNNodes + j) + axis] = tCoordLow + dtCoord * (timeSteps[i] - tLow);
        }
        outField.setCurrentCoords(new FloatLargeArray(outCoords));
        
        for (CellSet inCS : input.getCellSets()) {
            CellSet outCS = new CellSet(inCS.getName());
            for (CellArray inCA : inCS.getCellArrays()) {
                if (inCA == null || inCA.getNCells() == 0)
                    continue;
                int inNCells = inCA.getNCells();
                int cellSize = inCA.getNCellNodes();
                CellArray outCA = null;
                int[] inNodes = inCA.getNodes();
                byte[] inOrientations = inCA.getOrientations();
                byte[] outOrientations = new byte[(nTimeSteps - 1) * inOrientations.length];
                int[] outNodes = new int[2 * (nTimeSteps - 1) * inNodes.length];
                for (int timeStep = 0, k = 0, l = 0; timeStep < nTimeSteps - 1; timeStep++) {
                    int off0 = timeStep * inNNodes;
                    int off1 = (timeStep + 1) * inNNodes;
                    for (int cell = 0, m = 0; 
                             cell < inNCells; 
                             cell++, m += cellSize, l += 2 * cellSize) {
                        for (int i = 0; i < cellSize; i++) {
                            outNodes[l + i]            = inNodes[m + i] + off0;
                            outNodes[l + cellSize + i] = inNodes[m + i] + off1;
                        }
                    }
                    for (int i = 0; i < inOrientations.length; i++, k++)
                        outOrientations[k] = inOrientations[i];
                }
                switch (inCA.getType()) {
                case POINT:
                    outCA = new CellArray(SEGMENT, outNodes, outOrientations, null);
                    break;
                case SEGMENT:
                    outCA = new CellArray(QUAD, outNodes, outOrientations, null);
                    break;
                case TRIANGLE:
                    outCA = new CellArray(PRISM, outNodes, outOrientations, null);
                    break;
                case QUAD:
                    outCA = new CellArray(HEXAHEDRON, outNodes, outOrientations, null);
                    break;
                default:
                }
                if (outCA != null)
                    outCS.addCells(outCA);
            }
            outCS.generateDisplayData(outIrregularField.getCurrentCoords());
            outIrregularField.addCellSet(outCS);
        }
        updataComponents();
        updateExtents();
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null)
            return;
        if (fromGUI) {
            updateCoords();
            show();
            fromGUI = false;
        }
        else {
            VNField input = ((VNField) getInputFirstValue("inField"));
            inField = input.getField();
            outField =  null;
            outIrregularField = null;
            outRegularField = null;
            inNNodes = (int)inField.getNNodes();
            timeSteps = inField.getTimesteps();
            if (timeSteps.length < 2)
                return;
            nTimeSteps = timeSteps.length;
            long loutNNodes = inNNodes * nTimeSteps;
            if (loutNNodes > Integer.MAX_VALUE / 4) {
                computeUI.setWarning("input field too big - exiting");
                return;
            }
            outNNodes = (int)loutNNodes;
            outCoordsNecessary = true;
            tLow = timeSteps[0];
            tUp  = timeSteps[timeSteps.length - 1];
            tCoordLow = params.getCoordRange()[0];
            tCoordUp  = params.getCoordRange()[1];
            dtCoord = (tCoordUp - tCoordLow) / (tUp - tLow);
            if (inField instanceof RegularField) {
                rInField = (RegularField)inField;
                if (rInField.hasCoords()) {
                    
                }
                else 
                   processRegularField((RegularField)inField);
            }
            else {
                iInField = (IrregularField)inField;
                if (iInField.getTrueNSpace() > 2) {
                    computeUI.setWarning("only planar time dependent fields can be processed");
                    return;
                }
                computeUI.setAxes(new int[]{});
                processIrregularField(iInField);
            }
            prepareOutputGeometry();
            show();
        }
        if (outIrregularField != null) 
            setOutputValue("irregularOutField", new VNIrregularField(outIrregularField));
        if (outRegularField != null) 
            setOutputValue("regularOutField", new VNRegularField(outRegularField));
    }
}
