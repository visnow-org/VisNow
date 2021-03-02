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

package org.visnow.vn.lib.basic.filters.SliceHistograms;

import javax.swing.event.ChangeEvent;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.Parameters;

import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;

import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;

import static org.visnow.vn.lib.basic.filters.SliceHistograms.SliceHistogramsShared.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.range.ComponentSubrange;

/**
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class SliceHistograms extends OutFieldVisualizationModule {


    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected GUI gui;
    protected boolean fromParams = false;
    protected RegularField inField = null;

    public SliceHistograms() {
        parameters.addParameterChangelistener((String name) -> {
            fromParams = true;
            startIfNotInQueue();
        });
        parameters.get(COMPONENT).addChangeListener((ChangeEvent e) -> {

            if (!parameters.get(COMPONENT).isAdjusting()) {
                fromParams = true;
                startAction();
            }
        });

        SwingInstancer.swingRunAndWait(() -> {
            gui = new GUI();
            gui.setParameters(parameters);
            ui.addComputeGUI(gui);
            setPanel(ui);
        });
    }

    @Override
    protected Parameter[] createDefaultParameters() {
        return new Parameter[]{
            new Parameter<>(AXIS, 0),
            new Parameter<>(NBINS, 100),
            new Parameter<>(HISTO_TYPE, HistoType.LINEAR),
            new Parameter<>(COMPONENT, new ComponentSubrange(true, false, false, false, false, true)),
            new Parameter<>(META_NUMBER_OF_DIMENSIONS, 3)
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters) {
        parameters.setParameterActive(false);
        parameters.get(COMPONENT).setActive(false);
        parameters.set(META_NUMBER_OF_DIMENSIONS, inField.getDimNum());
        if (inField.getDimNum() < 3 && parameters.get(AXIS) == 2)
            parameters.set(AXIS, 0);
        parameters.get(COMPONENT).setContainerSchema(inField.getSchema());
        if (resetParameters) {
            parameters.set(AXIS, 0);
            parameters.set(NBINS, 100);
            parameters.set(HISTO_TYPE, HistoType.LINEAR);
        }
        parameters.get(COMPONENT).setActive(true);
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending) {
        gui.updateGUI(clonedParameterProxy, resetFully);
    }

    private void compute(Parameters p) {
        int[] inDims = inField.getDims();
        int ax = p.get(AXIS);
        int nSlices = inDims[ax];
        int nBins = p.get(NBINS);
        int[] outDims = new int[] {nBins, nSlices};
        DataArray inDA = inField.getComponent(p.get(COMPONENT).getComponentName());
        outRegularField = new RegularField(outDims);
        float[][] outAff = new float[][] {{(float)nSlices / nBins, 0, 0}, {0, 1, 0}, {0, 0, 1}, {0, 0, 0}};
        outRegularField.setAffine(outAff);
        outRegularField.setAxesNames(new String[]{"bin", "slice", "histogram_data"});
        outRegularField.setPreferredExtents(outRegularField.getExtents(),
                                            new float[][] {{p.get(COMPONENT).getLow(), 0, 0},{p.get(COMPONENT).getUp(), nSlices, 0}} );
        long[] rawHisto   = new long[nSlices * nBins];
        float[] histoData = new float[nSlices * nBins];
        double min = p.get(COMPONENT).getLow();
        double d   = (nBins - 1) / (p.get(COMPONENT).getUp() - p.get(COMPONENT).getLow());
        float[] floatSlice = null;
        for (int i = 0; i < inDims[ax]; i++) {
            if (inDims.length == 2) {
                int start = ax == 0 ? i :         i * inDims[0];
                int step =  ax == 0 ? inDims[0] : 1;
                int n =     ax == 0 ? inDims[1] : inDims[0];
                if (inDA.getVectorLength() > 1)
                    floatSlice = inDA.getCurrent1DNormSlice(start, n, step).getData();
                else
                    floatSlice = inDA.getCurrent1DFloatSlice(start, n, step).getData();
            }
            else {
                if (inDA.getVectorLength() > 1)
                    floatSlice = inDA.getCurrent2DNormSlice(inField.getLDims(), p.get(AXIS), i).getFloatData();
                else
                    floatSlice = inDA.getCurrent2DFloatSlice(inField.getLDims(), p.get(AXIS), i).getFloatData();
            }
            long c = 0;
            for (int j = 0; j < floatSlice.length; j++) {
                int k = (int)(d * (floatSlice[j] - min));
                if (k < 0)
                    c += 1;
                else if (k < nBins)
                    rawHisto[i * nBins + k] += 1;
            }
            if (p.get(HISTO_TYPE) == HistoType.CUMMULATIVE) {
                for (int j = 0; j < nBins; j++) {
                    c += rawHisto[i * nBins + j];
                    rawHisto[i * nBins + j] = c;
                }
            }
            if (p.get(HISTO_TYPE) == HistoType.BACK_CUMMULATIVE) {
                for (int j = nBins -1; j >= 0; j--) {
                    c += rawHisto[i * nBins + j];
                    rawHisto[i * nBins + j] = c;
                }
            }
        }
        switch (p.get(HISTO_TYPE)) {
            case LINEAR:
                for (int j = 0; j < histoData.length; j++)
                    histoData[j] = (float)rawHisto[j];
                break;
            case LOGARITHMIC:
                for (int j = 0; j < histoData.length; j++)
                    histoData[j] = (float)Math.log(rawHisto[j]);
                break;
            case CUMMULATIVE:
            case BACK_CUMMULATIVE:
                for (int j = 0; j < histoData.length; j++)
                    histoData[j] = (float)rawHisto[j] / floatSlice.length;
                break;
        }
        outRegularField.addComponent(DataArray.create(histoData, 1, "histogram_data"));
    }

    @Override
    public void onActive() {
        if (fromParams) {
            fromParams = false;
            compute(parameters);
            setOutputValue("outField", new VNRegularField(outRegularField));
            outField = outRegularField;
            prepareOutputGeometry();
            show();
        }
        else if (getInputFirstValue("inField") != null) {
            // 1. Get new field.
            RegularField newInField = ((VNRegularField) getInputFirstValue("inField")).getField();
            // 1a. Set "Different Field" flag.
            boolean isDifferentField = !isFromVNA() && (inField == null || inField.getDimNum() != newInField.getDimNum());
            inField = newInField;

            // 2. Validate parameters.
            Parameters p;
            synchronized (parameters) {
                validateParamsAndSetSmart(isDifferentField);
                // 2b. Clone parameters (local read-only copy).
                p = parameters.getReadOnlyClone();
            }
            // 3. Update GUI (GUI doesn't change parameters! Assuming correct set of parameters).
            notifyGUIs(p, isFromVNA() || isDifferentField, false);

            // 4. Run computation and propagate.
            compute(p);

            setOutputValue("outField", new VNRegularField(outRegularField));
            outField = outRegularField;

            prepareOutputGeometry();

            show();
        }
    }
}
