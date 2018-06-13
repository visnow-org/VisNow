package pl.edu.icm.visnow.lib.utils.isovolume;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import static org.apache.commons.math3.util.FastMath.sqrt;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.lib.utils.field.GeometricOrientation;
import pl.edu.icm.visnow.lib.utils.numeric.IrregularFieldSplitter;
import pl.edu.icm.visnow.lib.utils.numeric.RegularFieldSplitter;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author know
 */


public class IsovolumeCompute
{
    private static class ComputeIrregularCellComponentData implements Runnable {

        int nThreads;
        int iThread;
        int veclen;
        float[] data;
        int[] nodes;
        int nCellNodes;
        int nCells;
        float[] cellMinData;
        float[] cellMaxData;

        public ComputeIrregularCellComponentData(int nThreads, int iThread, float[] data, int veclen, CellArray cellArray, float[] cellMinData, float[] cellMaxData)
        {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.veclen = veclen;
            this.data = data;
            this.cellMinData = cellMinData;
            this.cellMaxData = cellMaxData;
            this.nodes = cellArray.getNodes();
            this.nCellNodes = cellArray.getNCellNodes();
            this.nCells = cellArray.getNCells();
            this.cellMinData = cellMinData;
            this.cellMaxData = cellMaxData;
        }

        @Override
        public void run() {
            for (int k = (iThread * nCells) / nThreads; k < ((iThread + 1) * nCells) / nThreads; k ++) {
                float low = Float.MAX_VALUE;
                float up = -Float.MAX_VALUE;
                for (int l = 0; l < nCellNodes; l++) {
                    if (veclen == 1) {
                        float f = data[nodes[k * nCellNodes + l]];
                        if (f > up) {
                            up = f;
                        }
                        if (f < low) {
                            low = f;
                        }
                    } else {
                        int cStart = veclen * nodes[k * nCellNodes + l];
                        float f = 0;
                        for (int m = 0; m < veclen; m++) {
                            f += data[cStart + m] * data[cStart + m];
                        }
                        f = (float) sqrt(f);
                        if (f > up) {
                            up = f;
                        }
                        if (f < low) {
                            low = f;
                        }
                    }
                }
                cellMinData[k] = low;
                cellMaxData[k] = up;
            }
        }
    }

    private static float[][] computeIrregularCellDataMinMax(int nThreads, float[] data, int veclen, CellArray cellArray) {
        if (cellArray == null || cellArray.getNodes() == null)
            return null;
        float[] cellMinData = new float[cellArray.getNCells()];
        float[] cellMaxData = new float[cellArray.getNCells()];
        Future[] futures = new Future[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            futures[iThread] = ConcurrencyUtils.submit(new ComputeIrregularCellComponentData(nThreads, iThread, 
                                                                                             data, veclen, cellArray, 
                                                                                             cellMinData, cellMaxData));
        }
        try {
            ConcurrencyUtils.waitForCompletion(futures);
        } catch (InterruptedException | ExecutionException ex) {
            ex.printStackTrace();
            throw new IllegalStateException();
        }
        return new float[][]{cellMinData, cellMaxData};
    }
    
    private static class ComputeRegularCellComponentData implements Runnable 
    {

        int nThreads = 1;
        int iThread = 0;
        int veclen = 1;
        int nCells;
        int[] dims; 
        int[] cellNodeOffsets;
        float[] data;
        float[] cellMinData;
        float[] cellMaxData;
    
        public ComputeRegularCellComponentData(int nThreads, int iThread, float[] data, int veclen,
                                               int nCells, int[] dims, int[] cellNodeOffsets, 
                                               float[] cellMinData, float[] cellMaxData) 
        {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.data = data;
            this.veclen = veclen;
            this.nCells = nCells;
            this.dims = dims;
            this.cellNodeOffsets = cellNodeOffsets;
            this.cellMinData = cellMinData;
            this.cellMaxData = cellMaxData;
        }

        @Override
        public void run() 
        {
            for (int k = (iThread * nCells) / nThreads; k < ((iThread + 1) * nCells) / nThreads; k ++) {
                float low = Float.MAX_VALUE;
                float up = -Float.MAX_VALUE;
                int l = k;
                int i0, i1, i2;
                float f;
                switch (dims.length) {
                case 3:
                    i0 = l % (dims[0] - 1);
                    l /= (dims[0] - 1);
                    i1 = l % (dims[1] - 1);
                    i2 = l / (dims[1] - 1);
                    l = (i2 * dims[1] + i1) * dims[0] + i0;
                    break;
                case 2:
                    i0 = l % (dims[0] - 1);
                    i1 = l / (dims[0] - 1);
                    l = i1 * dims[0] + i0;
                    break;
                case 1:
                    break;
                }
                for (int i = 0; i < cellNodeOffsets.length; i++) {
                    int j = l + cellNodeOffsets[i];
                    if (veclen == 1) 
                        f = data[j];
                    else {
                        int cStart = veclen * j;
                        f = 0;
                        for (int m = 0; m < veclen; m++) {
                            f += data[cStart + m] * data[cStart + m];
                        }
                        f = (float) sqrt(f);
                    }
                    if (f > up) 
                        up = f;
                    if (f < low) 
                        low = f;
                }
                cellMinData[k] = low;
                cellMaxData[k] = up;
            }
        }
    }

    private static float[][] computeRegularCellDataMinMax(int nThreads, float[] data, int veclen, int[] dims, int[] cellNodeOffsets) 
    {
        int nCells = 1;
        for (int i = 0; i < dims.length; i++)
            nCells *= dims[i] - 1;
        float[] cellMinData = new float[nCells];
        float[] cellMaxData = new float[nCells];
        Future[] futures = new Future[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            futures[iThread] = ConcurrencyUtils.submit(new ComputeRegularCellComponentData(nThreads, iThread, data, veclen,
                                                                                           nCells, dims, cellNodeOffsets, 
                                                                                           cellMinData, cellMaxData));
        }
        try {
            ConcurrencyUtils.waitForCompletion(futures);
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException();
        }
        return new float[][]{cellMinData, cellMaxData};
        
    }
    
    public static final IrregularField isovolume(RegularField inField, float[] isoData, int veclen, float threshold, int type)
    {
        int[] dims = inField.getDims();
        int[] cellNodeOffsets = inField.getCellNodeOffsets();
        float[][] cellDataMinMax = computeRegularCellDataMinMax(VisNow.availableProcessors(), isoData, veclen, dims, cellNodeOffsets);
        float[] cellDataMin = cellDataMinMax[0];
        float[] cellDataMax = cellDataMinMax[1];
        RegularFieldSplitter splitter = new RegularFieldSplitter(inField, type);
        float[] vals;
        int[] splicedCell;
        switch (dims.length) {
            case 1:
                vals = new float[2];
                splicedCell = new int[2];
                for (int i0 = 0; i0 < dims[0] - 1; i0++) {
                    if (cellDataMin[i0] < threshold && threshold < cellDataMax[i0]) {
                        for (int i = 0; i < 2; i++) {
                            splicedCell[i] = i0 + cellNodeOffsets[i];
                            if (veclen == 1)
                                vals[i] = isoData[splicedCell[i]] - threshold;
                            else {
                                float v = 0;
                                for (int j = 0, k = veclen * splicedCell[i]; j < veclen; j++, k++)
                                    v += isoData[k] * isoData[k];
                                vals[i] = (float)Math.sqrt(v) - threshold;
                            }
                        }
                        splitter.processCell(splicedCell, vals, i0 % 2 == 0);
                    } else if (type < 0 && cellDataMax[i0] < threshold || 
                               type > 0 && cellDataMin[i0] > threshold)
                        splitter.addCellTriangulation(i0);
                }
                break;
            case 2:
                vals = new float[4];
                splicedCell = new int[4];
                for (int i1 = 0, iCell = 0; i1 < dims[1] - 1; i1++) {
                    for (int i0 = 0, l = i1 * dims[0]; i0 < dims[0] - 1; i0++, iCell++, l++) {
                        if (cellDataMin[iCell] < threshold && threshold < cellDataMax[iCell]) {
                            for (int i = 0; i < 4; i++) {
                                splicedCell[i] = l + cellNodeOffsets[i];
                                if (veclen == 1)
                                    vals[i] = isoData[splicedCell[i]] - threshold;
                                else {
                                    float v = 0;
                                    for (int j = 0, k = veclen * splicedCell[i]; j < veclen; j++, k++)
                                        v += isoData[k] * isoData[k];
                                    vals[i] = (float)Math.sqrt(v) - threshold;
                                }
                            }
                            splitter.processCell(splicedCell, vals, (i0 + i1) % 2 == 0);
                        } else if (type < 0 && cellDataMax[iCell] < threshold || 
                                   type > 0 && cellDataMin[iCell] > threshold) 
                            splitter.addCellTriangulation(i0, i1);
                    }
                }
                break;
            case 3:
                vals = new float[8];
                splicedCell = new int[8];
                for (int i2 = 0, iCell = 0; i2 < dims[2] - 1; i2++) {
                    for (int i1 = 0; i1 < dims[1] - 1; i1++) {
                        for (int i0 = 0, l = (dims[1] * i2 + i1) * dims[0]; i0 < dims[0] - 1; i0++, iCell++, l++) {
                            if (cellDataMin[iCell] < threshold && threshold < cellDataMax[iCell]) {
                                for (int i = 0; i < 8; i++) {
                                    splicedCell[i] = l + cellNodeOffsets[i];
                                    if (veclen == 1)
                                        vals[i] = isoData[splicedCell[i]] - threshold;
                                    else {
                                        float v = 0;
                                        for (int j = 0, k = veclen * splicedCell[i]; j < veclen; j++, k++)
                                            v += isoData[k] * isoData[k];
                                        vals[i] = (float)Math.sqrt(v) - threshold;
                                    }
                                }
                                splitter.processCell(splicedCell, vals, (i0 + i1 + i2) % 2 == 0);
                            } else if (type < 0 && cellDataMax[iCell] < threshold || 
                                       type > 0 && cellDataMin[iCell] > threshold) 
                                splitter.addCellTriangulation(i0, i1, i2);
                        }
                    }
                }
                break;
        }
        return splitter.createOutField(null);
    }
    
    public static final IrregularField isovolume(IrregularField inField, float[] isoData, int veclen, float threshold, int type)
    {
        IrregularFieldSplitter splitter = new IrregularFieldSplitter(inField, type);
        for (CellSet cellSet : inField.getCellSets()) {
            splitter.initCellSetSplit(cellSet);
            for (CellArray cellArray : cellSet.getCellArrays()) {
                if (cellArray == null || cellArray.getNodes() == null)
                    continue;
                boolean isTriangulated = cellArray.isSimplicesArray();
                splitter.initCellArraySplit(cellArray);
                int nCellNodes = cellArray.getNCellNodes();
                float[][] minMax = computeIrregularCellDataMinMax(VisNow.availableProcessors(), isoData, veclen, cellArray);
                float[] cellLow = minMax[0];
                float[] cellUp = minMax[1];
                float[] vals = new float[nCellNodes];
                int[] indices = cellArray.getDataIndices();
                int[] nodes = cellArray.getNodes();
                int[] cellNodes = new int[cellArray.getNCellNodes()];
                int m;
                for (int iCell = 0; iCell < cellArray.getNCells(); iCell++) {
                    int index = -1;
                    if (indices != null) {
                        index = indices[iCell];
                    }
                    if (cellLow[iCell] < threshold && threshold < cellUp[iCell]) {
                        for (int i = 0; i < cellNodes.length; i++) {
                            cellNodes[i] = m = nodes[nCellNodes * iCell + i];
                            vals[i] = isoData[m] - threshold;
                        }
                        if (isTriangulated) {
                            splitter.processSimplex(cellNodes, vals, index);
                        } else {
                            splitter.processCell(cellNodes, vals, index);
                        }
                    } else if (type < 0 && cellUp[iCell] <= threshold ||
                               type > 0 && cellLow[iCell] >= threshold) {
                        if (isTriangulated) {
                            splitter.addSimplex(iCell);
                        } else {
                            splitter.addCellTriangulation(iCell);
                        }
                    }
                }
            }
        }
        return splitter.createOutField(null);
    }
    
    public static final IrregularField isovolume(Field inField, float[] isoData, int veclen, float threshold, int type)
    {
        IrregularField outField = (inField instanceof RegularField) ?
                                   isovolume((RegularField)inField, isoData, veclen, threshold, type):
                                   isovolume((IrregularField)inField, isoData, veclen, threshold, type);
        if (outField != null) {
            outField.checkTrueNSpace();
            GeometricOrientation.recomputeOrientations(outField);
        }
        return outField;
    }
    
    
    private IsovolumeCompute()
    {
    }
    
}
