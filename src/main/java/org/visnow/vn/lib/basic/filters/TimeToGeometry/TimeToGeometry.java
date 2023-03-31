
//<editor-fold defaultstate="collapsed" desc=" license ">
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
//</editor-fold>



package org.visnow.vn.lib.basic.filters.TimeToGeometry;

import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.*;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.lib.basic.filters.TimeToGeometry.TimeToGeometryShared.*;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.types.VNRegularField;
import static org.visnow.vn.lib.utils.GeometryUtils.CellUtils.*;

/**
 * @Krzysztof S. Nowinski 
 *
 * 
 */
public class  TimeToGeometry extends OutFieldVisualizationModule
    {
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field in = null;

    protected GUI computeUI =    null;
    protected boolean fromGUI =  false;
    protected boolean ignoreUI = false;
    
    protected float[] outSteps = null;
    protected float stdScale = 1;

    public TimeToGeometry()
    {
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParams(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
        outObj.setName("time to geometry");
        parameters.addParameterChangelistener((String name) -> {
            if (ignoreUI)
                return;
            fromGUI = true;
            startAction();
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
       return TimeToGeometryShared.createDefaultParameters();
    }
    
    protected void updateCoords(float[] outSteps, float tScale)
    {
        if (in instanceof RegularField && !in.hasCoords() && parameters.get(INTERPOLATE_TIME)) {
            int[] inDims =  ((RegularField)in).getDims();
            float[][] inAffine = ((RegularField)in).getAffine();
            float[][] outAffine = new float[4][3];
            for (int i = 0; i < outAffine.length; i++)
                System.arraycopy(inAffine[i], 0, outAffine[i], 0, 3);
            outAffine[2][2] = tScale * (in.getEndTime() - in.getStartTime()) / (parameters.get(TIME_INTERVALS) - 1);
            outAffine[3][2] = tScale * in.getStartTime() / (parameters.get(TIME_INTERVALS) - 1);
            outRegularField.setAffine(outAffine);
            outField = outRegularField;
        }
        else {
            long inNodes = in.getNNodes();
            int timeFrames = outSteps.length;
            TimeData inCrds = in.getCoords();
            FloatLargeArray currCrds = null;
            if (inCrds == null) 
                currCrds = ((RegularField)in).getCoordsFromAffine();
            FloatLargeArray crds = outField.getCoords(0);
            if (crds == null) {
                crds = new FloatLargeArray(3 * inNodes * timeFrames);
            }
            for (int i = 0; i < timeFrames; i++) {
                float t =  outSteps[i];
                if (inCrds != null)
                    currCrds = (FloatLargeArray)inCrds.getValue(t);
                for (long j = 0; j < inNodes; j++) {
                    long l = 3 * (i * inNodes + j);
                    crds.setFloat(l,     currCrds.getFloat(3 * j));
                    crds.setFloat(l + 1, currCrds.getFloat(3 * j + 1));
                    crds.setFloat(l + 2, t * tScale);
                }
            }
            if (outField != null)
                outField.setCoords(crds, 0);
        }
    }
    
    protected void compute()
    {
        outField = null;
        outRegularField = null;
        outIrregularField = null;
        outPointField = null;
        long inNNodes = in.getNNodes();

        float timeScale = parameters.get(TIME_SCALE);
        boolean interpolateTime = parameters.get(INTERPOLATE_TIME);
        int timeFrames = interpolateTime ? parameters.get(TIME_INTERVALS) + 1 : in.getNFrames();

        outSteps = new float[timeFrames];
        float[] inSteps = in.getTimesteps();
        float timeRange = inSteps[inSteps.length - 1] - inSteps[0];
        if (interpolateTime) 
            for (int i = 0; i < outSteps.length; i++) 
                outSteps[i] = inSteps[0] + (i * timeRange) / timeFrames;
        else
            System.arraycopy(inSteps, 0, outSteps, 0, timeFrames);
        
        float inDiam = 0;
        float[][] xt = in.getExtents();
        for (int i = 0; i < 3; i++)
            inDiam += (xt[1][i] - xt[0][i]) * (xt[1][i] - xt[0][i]);
        stdScale = (float)Math.sqrt(inDiam) / timeRange;
        float tScale = timeScale * stdScale;
        
        if (in instanceof RegularField) {
            RegularField rIn = (RegularField)in;
            int[] inDims = rIn.getDims();
            int[] outDims = new int[inDims.length + 1];
            System.arraycopy(inDims, 0, outDims, 0, inDims.length);
            outDims[inDims.length] = timeFrames;
            outField = outRegularField = new RegularField(outDims);
        }
        else if (in instanceof PointField && inNNodes * timeFrames > 1e6) {
            outField = outPointField = new PointField(inNNodes * timeFrames);
        }
        else if (in instanceof PointField) {
            outField = outIrregularField = new IrregularField(inNNodes * timeFrames);
            int[] lines = new int[(int)(2 * inNNodes * (timeFrames - 1))];
            for (int i = 0, k = 0, l = 0; i < timeFrames - 1; i++) 
                 for (int j = 0; j < inNNodes; j++, k++, l+=2) 
                 {
                     lines[l] = k;
                     lines[l + 1] = k + (int)inNNodes;
                 }
            CellArray lineArr = new CellArray(CellType.SEGMENT, lines, null, null);
            CellSet linesSet = new CellSet("trajectories");
            linesSet.addCells(lineArr);
            outIrregularField.addCellSet(linesSet);
        }
        else {
            IrregularField iIn = (IrregularField)in;
            outField = outIrregularField = new IrregularField(inNNodes * timeFrames);
            for (CellSet inSet : iIn.getCellSets()) {
                CellSet outSet = new CellSet(inSet.getName() + " trajectories");
                for (CellArray inArray : inSet.getCellArrays()) 
                    if (inArray != null && inArray.getNCellNodes() > 0 && inArray.getDim() < 3) {
                        int inNcells = inArray.getNCells();
                        int inNCellNodes = inArray.getNCellNodes();
                        int[] inNodes  = inArray.getNodes();
                        int[] outNodes = new int[2 * (timeFrames - 1) * inNodes.length];
                        int offset = (int)inNNodes;
                        byte[] inOrient = inArray.getOrientations();
                        byte[] outOrient = inOrient != null ?
                                           new byte[(timeFrames - 1) * inOrient.length] :
                                           null;
                        for (int layer = 0; layer < timeFrames - 1; layer++) {
                            int off = layer * offset;
                            for (int i = 0, k = 0, l = 2 * layer * inNodes.length; i < inNcells; i++, l += inNCellNodes) 
                                for (int j = 0; j < inNCellNodes; j++, k++, l++) {
                                    outNodes[l] =                off + inNodes[k];
                                    outNodes[l + inNCellNodes] = off + inNodes[k] + offset;
                                }
                            System.arraycopy(inOrient, 0, outOrient, layer * inNcells, inNcells);
                        }
                        outSet.addCells(new CellArray(getExtrudedType(inArray.getType()), outNodes, outOrient, null));
                    }
                outIrregularField.addCellSet(outSet);
            }
        }
        if (outField == null)
            return;
        
        updateCoords(outSteps, tScale);
        
        for (DataArray inCmp : in.getComponents()) {
            DataArray  outCmp = DataArray.create(inCmp.getType(), inNNodes * timeFrames, inCmp.getVectorLength());
            LargeArray outData = outCmp.produceData(0);
            for (int i = 0; i < timeFrames; i++) 
                LargeArrayUtils.arraycopy(inCmp.getRawArray(outSteps[i]),  0, 
                                          outData, i * inNNodes * inCmp.getVectorLength(), 
                                          inNNodes * inCmp.getVectorLength());
            outField.addComponent(outCmp.
                                  name(inCmp.getName()).
                                  unit(inCmp.getUnit()).
                                  userData(inCmp.getUserData()).
                                  preferredRange(inCmp.getPreferredMinValue(), inCmp.getPreferredMaxValue()));
        }
        String[] cUnits = new String[3];
        String[] inCUnits = in.getCoordsUnits();
        if (inCUnits != null)
            System.arraycopy(inCUnits, 0, cUnits, 0, inCUnits.length);
        if (in.getTimeUnit() != null)
            cUnits[2] = in.getTimeUnit();
        outField.setCoordsUnits(cUnits);
        float[][] inExt = in.getPreferredExtents();
        float[][] inPhExt = in.getPreferredPhysicalExtents();  
        float[][] outExt = new float[2][3];
        float[][] outPhExt = new float[2][3];
        for (int i = 0; i < 2; i++) {
            System.arraycopy(inExt[i], 0, outExt[i], 0, 3);
            System.arraycopy(inPhExt[i], 0, outPhExt[i], 0, 3);
        }
        outPhExt[0][2] = in.getStartTime();
        outPhExt[1][2] = in.getEndTime();
        outExt[0][2] = in.getStartTime() * tScale;
        outExt[1][2] = in.getEndTime() * tScale;
        outField.setPreferredExtents(outExt, outPhExt);
        String[] xl = in.getAxesNames();
        String[] oxl = new String[] {"x", "y", "time"};
        if (xl != null)
            System.arraycopy(xl, 0, oxl, 0, Math.min(2, xl.length));
        outField.setAxesNames(oxl);
    }


    @Override
    public void onActive()
    {
        if (!fromGUI) {
            VNField vnIn = (VNField) getInputFirstValue("in");
            if (vnIn == null)
                return;
            Field newin = (Field)vnIn.getField();
            if (newin == null || !newin.isTimeDependant())
                return;
            if (in == null || in != newin)
            {
                in = newin;
                outField = null;
                outRegularField = null;
                outIrregularField = null;
                outPointField = null;
            }
        }
        fromGUI = false;
        compute();
        
        setOutputValue("outRegular",   outRegularField == null ?   null : new VNRegularField(outRegularField));
        setOutputValue("outIrregular", outIrregularField == null ? null : new VNIrregularField(outIrregularField));
        setOutputValue("outPoint",     outPointField == null ?     null : new VNPointField(outPointField));
        prepareOutputGeometry();
        show();
    }
}
