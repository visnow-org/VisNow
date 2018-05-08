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
 exception statement from your version.
 */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.filters.ScaleCoords;

import org.apache.log4j.Logger;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import static pl.edu.icm.visnow.lib.basic.filters.ScaleCoords.ScaleCoordsShared.*;
import static pl.edu.icm.jlargearrays.LargeArrayType.*;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.IrregularField;
import static pl.edu.icm.jscic.dataarrays.DataArrayType.*;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.system.main.VisNow;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.*;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ScaleCoords extends OutFieldVisualizationModule
{
    private static final Logger LOGGER = Logger.getLogger(ScaleCoords.class);
    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    private GUI computeUI = null;
    private int runQueue = 0;
    protected Field inField = null;

    public ScaleCoords()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name != null && name.equals("Running message") && 
                    parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                    runQueue++;
                    startAction();
                } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startIfNotInQueue();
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
            new Parameter<>(SCALE, new float[]{1.f, 1.f, 1.f}),
            new Parameter<>(UPDATE_VECTOR_COMPONENTS, false),
            new Parameter<>(META_FIELD_RANK, 1),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN)
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        int realNSpace = inField.getTrueNSpace();
        if (realNSpace > 0 && realNSpace <= 3)
            parameters.set(META_FIELD_RANK, realNSpace);
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }
    
    
    public static class ScaleDataArray implements Runnable
    {
        int iThread;
        int nThreads;
        int vLen;
        long nData;
        float[] scale;
        LargeArray inData;
        LargeArray outData;

        public ScaleDataArray(int iThread, int nThreads, int vLen, long nData, float[] scale, 
                                    LargeArray inData, LargeArray outData)
        {
            this.iThread = iThread;
            this.nThreads = nThreads;
            this.vLen = vLen;
            this.nData = nData;
            this.scale = scale;
            this.inData = inData;
            this.outData = outData;
        }

        @Override
        public void run() {
            switch (inData.getType()) {
            case FLOAT:
                for (long i = (iThread * nData) / nThreads, k = vLen * i;
                         i < ((iThread + 1) * nData) / nThreads; i++) {
                    for (int j = 0; j < vLen; k++, j++)
                        outData.setFloat(k, scale[j] * inData.getFloat(k));
                }
                break;
            case DOUBLE:
                for (long i = (iThread * nData) / nThreads, k = vLen * i;
                         i < ((iThread + 1) * nData) / nThreads; i++) {
                    for (int j = 0; j < vLen; k++, j++)
                        outData.setDouble(k, scale[j] * inData.getDouble(k));
                }
                break;
            case INT:
                for (long i = (iThread * nData) / nThreads, k = vLen * i;
                         i < ((iThread + 1) * nData) / nThreads; i++) {
                    for (int j = 0; j < vLen; k++, j++)
                        outData.setInt(k, (int)(scale[j] * inData.getInt(k)));
                }
                break;
            }
        }
        
    }

    @Override
    public void onActive()
    {
        LOGGER.debug("fromVNA: " + isFromVNA());
        
        if (getInputFirstValue("inField") != null) {
            inField = ((VNField) getInputFirstValue("inField")).getField();
            Parameters p;
            synchronized (parameters) {
                validateParamsAndSetSmart(false);
                p = parameters.getReadOnlyClone();
            }
            notifyGUIs(p, false, false);
            if (runQueue > 0 || p.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {
                runQueue = Math.max(runQueue - 1, 0); //can be run (-> decreased) in run dynamically mode on input attach or new inField data
                outField = inField.cloneShallow();
                int nThreads = VisNow.availableProcessors();
                float[] scale = (float[])parameters.getValue("Scale");
                if (inField instanceof RegularField && !inField.hasCoords()) {
                    outRegularField = (RegularField)outField;
                    float[][] inAffine = ((RegularField)inField).getAffine();
                    float[][] affine = new float[4][3];
                    for (int i = 0; i < scale.length; i++) {
                        for (int j = 0; j < 3; j++)
                            affine[i][j] = inAffine[i][j] * scale[i];
                        affine[3][i] = inAffine[3][i];
                    }
                    outRegularField.setAffine(affine);
                    outField = outRegularField;
                } else {
                    TimeData inTimeCoords = inField.getCoords();
                    TimeData outTimeCoords = new TimeData(DataArrayType.FIELD_DATA_FLOAT);
                    for (int i = 0; i < inTimeCoords.getNSteps(); i++) {
                        FloatLargeArray inData = (FloatLargeArray)inTimeCoords.getCurrentValue();
                        FloatLargeArray outData = new FloatLargeArray(inData.length());

                        Thread[] workThreads = new Thread[nThreads];
                        for (int n = 0; n < nThreads; n++) {
                            workThreads[n] = new Thread(new ScaleDataArray(n, nThreads, 3, inField.getNNodes(), scale, 
                                                                           inData, outData));
                            workThreads[n].start();
                        }
                        for (Thread workThread : workThreads)
                            try {
                                workThread.join();
                            } catch (InterruptedException e) {
                            }
                        outTimeCoords.setValue(outData, inTimeCoords.getTime(i));
                    }
                    outField.setCoords(outTimeCoords);
                }
                if ((Boolean)parameters.getValue("update vector components")) 
                    for (int idata =  0; idata < inField.getNComponents(); idata++) {
                        DataArray data = inField.getComponent(idata);
                        int veclen = data.getVectorLength();
                        long n = data.getNElements();
                        if (veclen == scale.length && 
                           (data.getType() == FIELD_DATA_FLOAT || 
                            data.getType() == FIELD_DATA_DOUBLE || 
                            data.getType() == FIELD_DATA_INT)) {
                            DataArray outDa = outField.getComponent(data.getName());
                            TimeData inTimeData = data.getTimeData();
                            TimeData outTimeData = new TimeData(data.getType());
                            for (int iStep = 0; iStep < inTimeData.getNSteps(); iStep++) {
                                LargeArray inData = inTimeData.getValue(inTimeData.getTime(iStep));
                                LargeArray outData = 
                                        LargeArrayUtils.create(inData.getType(), n * veclen, false);
                                Thread[] workThreads = new Thread[nThreads];
                                for (int iThread = 0; iThread < nThreads; iThread++) {
                                    workThreads[iThread] = 
                                        new Thread(new ScaleDataArray(iThread, nThreads, 3, inField.getNNodes(), scale, 
                                                                      inData, outData));
                                    workThreads[iThread].start();
                                }
                                for (Thread workThread : workThreads)
                                    try {
                                        workThread.join();
                                    } catch (InterruptedException e) {
                                    }
                                outTimeData.setValue(outData, inTimeData.getTime(iStep));
                            } 
                            DataArray outDA = outField.getComponent(idata);
                            if (!outTimeData.isEmpty() &&
                                 outTimeData.getType() == outDA.getType() && 
                                 outTimeData.length()  == outDA.getNElements() * outDA.getVectorLength())
                                outDA.setTimeData(outTimeData);
                        }
                    }
            }
            if (outField == null)
                return;

            outField.setCurrentTime(inField.getCurrentTime());
            if (outField != null && outField instanceof RegularField) {
                setOutputValue("outRegularField", new VNRegularField((RegularField) outField));
                setOutputValue("outIrregularField", null);
            } else if (outField != null && outField instanceof IrregularField) {
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", new VNIrregularField((IrregularField) outField));
            } else {
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", null);
            }
            prepareOutputGeometry();
            show();
        }
    }
}
