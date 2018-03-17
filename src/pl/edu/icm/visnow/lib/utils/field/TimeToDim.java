//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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

package pl.edu.icm.visnow.lib.utils.field;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import static pl.edu.icm.jscic.cells.CellType.*;

/**
 *
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public class TimeToDim {
    
    private static float[] collectedTimeSteps(Field f)
    {
        ArrayList<Float> raw = new ArrayList<>();
        if (f.hasCoords())
            raw.addAll(f.getCoords().getTimesAsList());
        if (f.hasMask())
            raw.addAll(f.getMask().getTimesAsList());
        for (DataArray component : f.getComponents())
            raw.addAll(component.getTimeSeries());
        Set<Float> rawSet = new HashSet<> (raw);
        Float[] rawArray = rawSet.toArray(new Float[0]);
        int nSteps = rawArray.length;
        float[] rawArr = new float[nSteps];
        for (int i = 0; i < nSteps; i++)
            rawArr[i] = rawArray[i];
        Arrays.sort(rawArr);
        return rawArr;
    }
    
    private static LargeArray interpolateTimeDataSeries(TimeData timeData, float[] timeMoments)
    {
        if (timeData == null || timeData.isEmpty())
            return null;
        long dataLen = timeData.length();
        long l = timeMoments.length * dataLen;
        LargeArray out = LargeArrayUtils.create(timeData.getValues().get(0).getType(), l);
        for (int i = 0; i < timeMoments.length; i++)
            LargeArrayUtils.arraycopy(timeData.getValue(timeMoments[i]), 0, out, i * dataLen, dataLen);
        return out;
    }
    
    private static DataArray interpolateDataArrayTimeDataToArray(DataArray inDA, float[] timeMoments)
    {
        return DataArray.create(interpolateTimeDataSeries(inDA.getTimeData(), timeMoments), 
                                inDA.getVectorLength(), inDA.getName(), inDA.getUnit(), inDA.getUserData()).
                                preferredRanges(inDA.getPreferredMinValue(), inDA.getPreferredMaxValue(),
                                                inDA.getPreferredPhysMinValue(), inDA.getPreferredPhysMaxValue());
    }
    
    private static FloatLargeArray stackTimeCoords(TimeData timeData, float[] timeMoments, 
                                                   long nNodes, int dim, float timeScale, float t0)
    {
        int  nSteps = timeMoments.length;
        FloatLargeArray coords = (FloatLargeArray)interpolateTimeDataSeries(timeData, timeMoments);
        long k = dim;
        for (int i = 0; i < nSteps; i++)
            for (long j = 0; j < nNodes; j++, k += 3) 
                coords.setFloat(k , t0 + timeScale * timeMoments[i]);
        return coords;
    }
    
    private static RegularField regularFieldTimeToCoord(RegularField inField, float timeScale, float t0)
    {
        if (inField.getTrueNSpace() < 0 || inField.getTrueNSpace() == 3)
            return null;
        float[] timeMoments = collectedTimeSteps(inField);
        int  nSteps = timeMoments.length;
        long nNodes = inField.getNNodes();
        int[] inDims = inField.getDims();
        int[] dims = new int[inDims.length + 1];
        System.arraycopy(inDims, 0, dims, 0, inDims.length);
        dims[inDims.length] = timeMoments.length;
        RegularField outField = new RegularField(dims);
        FloatLargeArray outoords;
        if (!inField.hasCoords()) {
            long k = inDims.length;
            FloatLargeArray inCoords = inField.getCoordsFromAffine();
            outoords = new FloatLargeArray(3 * nSteps * nNodes);
            for (int i = 0; i < nSteps; i++) {
                LargeArrayUtils.arraycopy(inCoords, 0, outoords, i * inCoords.length(), inCoords.length());
                for (long j = 0; j < nNodes; j++, k += 3) 
                    outoords.setFloat(k , t0 + timeScale * timeMoments[i]);
            }
        }
        else 
            outoords = stackTimeCoords(inField.getCoords(), timeMoments, nNodes, inDims.length, timeScale, t0);
        outField.setCoords(outoords, t0);
        if (inField.hasMask())
            outField.setMask((LogicLargeArray)interpolateTimeDataSeries(inField.getMask(), timeMoments), t0);
        for (DataArray component : inField.getComponents()) 
            outField.addComponent(interpolateDataArrayTimeDataToArray(component, timeMoments));
        return outField;
    }
    
    private static CellArray extrudeCells(CellArray inCA, int nNodes, int height)
    {
        if (inCA == null)
            return null;
        CellType type = SEGMENT;
        switch (inCA.getType()) {
        case HEXAHEDRON:
        case PRISM:
        case PYRAMID:
        case TETRA:
            return null;
        case QUAD:
            type = HEXAHEDRON;
            break;
        case TRIANGLE:
            type = PRISM;
            break;
        case SEGMENT:
            type = QUAD;
            break;
        case POINT:
            type = SEGMENT;
            break;
        }
        int inCells = inCA.getNCells();
        int inCellNodes = inCA.getNCellNodes();
        int[] inNodes = inCA.getNodes();
        byte[] inOrientations = inCA.getOrientations();
        int[] outNodes = new int[2 * (height - 1) * inNodes.length];
        byte[] outOrientations = new byte[(height - 1) * inCells];
        for (int i = 0, l = 0; i < height - 1; i++)
            for (int j = 0, m = 0; j < inCells; j++, l += inCellNodes) { 
                outOrientations[i * inCells + j] = inOrientations[j];
                for (int k = 0; k < inCellNodes; k++, l++, m++) {
                    outNodes[l]               = i * nNodes + inNodes[m];
                    outNodes[l + inCellNodes] = (i + 1) * nNodes + inNodes[m];
            }
        }
        CellArray outCA = new CellArray(type, outNodes, outOrientations, null);
        return outCA;
    }
    
    private static IrregularField irregularFieldTimeToCoord(IrregularField inField, float timeScale, float t0)
    {
        int nSpace = inField.getTrueNSpace();
        if (nSpace < 0 || nSpace == 3)
            return null;
        float[] timeMoments = collectedTimeSteps(inField);
        int  nSteps = timeMoments.length;
        long nNodes = inField.getNNodes();
        IrregularField outField = new IrregularField(nSteps * nNodes);
        outField.setCoords(stackTimeCoords(inField.getCoords(), timeMoments, nNodes, nSpace, timeScale, t0), 0);
        for (DataArray component : inField.getComponents()) 
            outField.addComponent(interpolateDataArrayTimeDataToArray(component, timeMoments));
        for (CellSet cellSet : inField.getCellSets()) {
            CellSet outCellSet = new CellSet(cellSet.getName());
            for (CellArray cellArray : cellSet.getCellArrays()) {
                CellArray outCellArray = extrudeCells(cellArray, (int)nNodes, nSteps);
                if (outCellArray != null)
                    outCellSet.addCells(outCellArray);
            }
            outField.addCellSet(outCellSet);
        }
        return outField;
    }
    
    public static Field fieldTimeToCoord(Field inField, float timeScale, float t0)
    {
        if (inField instanceof RegularField)
            return regularFieldTimeToCoord((RegularField)inField, timeScale, t0);
        else
            return irregularFieldTimeToCoord((IrregularField)inField, timeScale, t0);
    }

}
