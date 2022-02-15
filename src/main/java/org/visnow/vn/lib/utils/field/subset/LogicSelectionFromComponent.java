/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.visnow.vn.lib.utils.field.subset;

import java.util.ArrayList;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.lib.gui.ComponentBasedUI.subset.ComponentValueSubsetParams;
import org.visnow.vn.lib.gui.ComponentBasedUI.subset.ComponentValueSubsetParams.RangeInterpretation;
import org.visnow.vn.lib.gui.ComponentBasedUI.subset.ComponentValueSubsetParams.TimeInterpretation;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class LogicSelectionFromComponent
{

    private static class CategoryPreselectionPart implements Runnable
    {
        private final DataArray da;
        private final LogicLargeArray mask;
        private final TimeInterpretation timeInterpretation;
        private final boolean[] selection;
        private final int[] index;
        private final long start;
        private final long end;

        public CategoryPreselectionPart(DataArray da,
                                        LogicLargeArray mask,
                                        TimeInterpretation timeInterpretation,
                                        boolean[] selection, int[] index,
                                        long start, long end)
        {
            this.da = da;
            this.mask = mask;
            this.timeInterpretation = timeInterpretation;
            this.selection = selection;
            this.index = index;
            this.start = start;
            this.end = end;
        }

        @Override
        public void run()
        {
            if (timeInterpretation == TimeInterpretation.CURRENT) {
                LargeArray data = da.getRawArray();
                for (long i = start; i < end; i++) {
                    int k = data.getInt(i);
                    if (k < 0 || k >= index.length)
                        k = 0;
                    else
                        k = index[k] + 1;
                    mask.setBoolean(i, selection[k]);
                }
            }
            else {
                ArrayList<LargeArray> data =  da.getTimeData().getValues();
                switch (timeInterpretation) {
                case EVER:
                    for (long i = start; i < end; i++) {
                        mask.setBoolean(i, true);
                        for (LargeArray d : data) {
                            int k = d.getInt(i);
                            if (k < 0 || k >= index.length)
                                k = 0;
                            else
                                k = index[k] + 1;
                            if (!selection[k]) {
                                mask.setBoolean(i, false);
                                break;
                            }
                        }
                    }
                    break;
                case SOMETIME:
                    for (long i = start; i < end; i++) {
                        mask.setBoolean(i, false);
                        for (LargeArray d : data) {
                            int k = d.getInt(i);
                            if (k < 0 || k >= index.length)
                                k = 0;
                            else
                                k = index[k] + 1;
                            if (selection[k]) {
                                mask.setBoolean(i, true);
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        }
    }

    private static class NumericPreselectionPart implements Runnable
    {
        private final DataArray da;
        private final int vlen;
        private final LogicLargeArray mask;
        private final TimeInterpretation timeInterpretation;
        private final float low;
        private final float up;
        private final boolean inside;
        private final long start;
        private final long end;

        public NumericPreselectionPart(DataArray da,
                                       LogicLargeArray mask,
                                       TimeInterpretation timeInterpretation,
                                       float low, float up, RangeInterpretation inside,
                                       long start, long end)
        {
            this.da = da;
            vlen = da.getVectorLength();
            this.mask = mask;
            this.timeInterpretation = timeInterpretation;
            this.low = vlen == 1 ? low : low * low;
            this.up =  vlen == 1 ? up  : up * up;
            this.inside = inside == RangeInterpretation.IN;
            this.start = start;
            this.end = end;
        }

        @Override
        public void run()
        {
            float vn;
            if (timeInterpretation == TimeInterpretation.CURRENT) {
                LargeArray data = da.getRawArray();
                for (long i = start; i < end; i++) {
                    if (vlen == 1)
                        vn = data.getFloat(i);
                    else {
                        float[] v = new float[vlen];
                        data.getFloatData(v, vlen * i, vlen * (i + 1), vlen);
                        vn = 0;
                        for (int j = 0; j < v.length; j++)
                            vn += v[j] * v[j];
                    }
                    mask.setBoolean(i, (inside == (low <= vn && vn <= up)));
                }
            }
            else {
                ArrayList<LargeArray> data =  da.getTimeData().getValues();
                switch (timeInterpretation) {
                case EVER:
                    for (long i = start; i < end; i++) {
                        mask.setBoolean(i, true);
                        for (LargeArray d : data) {
                            if (vlen == 1)
                                vn = d.getFloat(i);
                            else {
                                float[] v = new float[vlen];
                                d.getFloatData(v, vlen * i, vlen * (i + 1), vlen);
                                vn = 0;
                                for (int j = 0; j < v.length; j++)
                                    vn += v[j] * v[j];
                            }
                            if (inside != (low <= vn && vn <= up)) {
                                mask.setBoolean(i, false);
                                break;
                            }
                        }
                    }
                    break;
                case SOMETIME:
                    for (long i = start; i < end; i++) {
                        mask.setBoolean(i, false);
                        for (LargeArray d : data) {
                            if (vlen == 1)
                                vn = d.getFloat(i);
                            else {
                                float[] v = new float[vlen];
                                d.getFloatData(v, vlen * i, vlen * (i + 1), vlen);
                                vn = 0;
                                for (int j = 0; j < v.length; j++)
                                    vn += v[j] * v[j];
                            }
                            if (inside == (low <= vn && vn <= up)) {
                                mask.setBoolean(i, true);
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        }
    }

/**
 * Creates logic large array mask selecting nodes satisfying numerical criteria (inside/outside range
 * or category value criteria (data values marked as selected). In the case of time dependent data there are three flags available:
 * the condition is satisfied for current moment, the condition is satisfied for all time moments, or
 * the condition is satisfied for some moment
 * @param params an object containing selection component name, time selection interpretation, data range, inside/outside flag
 * and selected categories (depending on the category property of the selection component
 * @param field  a field to be masked
 * @param inMask if not null and of the size equal to the field size, this array is reused and returned with new content.
 * Otherwise, a new array is created
 * @return a logic large array mask with byte value 0 for discarded nodes and 1 for selected nodes
 *
 */
    public static LogicLargeArray generateMask(ComponentValueSubsetParams params, Field field, LogicLargeArray inMask)
    {
        long n = field.getNNodes();
        LogicLargeArray mask = inMask != null && inMask.length() == n ?
                              inMask :
                              new LogicLargeArray(n);
        DataArray da = field.getComponent(params.getComponentName());

        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread] =
                    da.isCategoryArray() ?
                    new Thread(new CategoryPreselectionPart(da, mask,
                                                            params.getTimeInterpretation(),
                                                            params.getSubset(), da.getValIndex(),
                                                            (n * iThread) / nThreads, (n * (iThread + 1)) / nThreads)) :

                    new Thread(new NumericPreselectionPart(da, mask,
                                                           params.getTimeInterpretation(),
                                                           params.getLow(), params.getUp(),
                                                           params.getRangeInterpretation(),
                                                           (n * iThread) / nThreads, (n * (iThread + 1)) / nThreads));
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread].start();
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }

        return mask;
    }

    private LogicSelectionFromComponent()
    {
    }
}
