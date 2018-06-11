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
package pl.edu.icm.visnow.lib.basic.mappers.Isovolume;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;
import pl.edu.icm.visnow.lib.gui.ComponentBasedUI.value.ComponentValue;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.isovolume.IsovolumeCompute;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class Isovolume extends OutFieldVisualizationModule {

    /**
     *
     * inField - a 3D field to create isovolume; at least one scalar data
     * component must be present.
     * <p>
     * outField - isovolume field will be created by update method - can be
     * void, can contain no node data (geometry only)
     *
     */
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected Field inField;

    protected GUI computeUI = null;
    protected boolean fromGUI = false;
    protected Params params;
    protected boolean ignoreUI = false;
    protected ComponentValue isovolumeValue = null;

    public Isovolume() {
        parameters = params = new Params();
        isovolumeValue = params.getIsovolValue();
        SwingInstancer.swingRunAndWait(new Runnable() {

            @Override
            public void run() {
                computeUI = new GUI();
            }
        });
        computeUI.setParams(params);
        ui.addComputeGUI(computeUI);
        outObj.setName("isosurface");
        params.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent evt) {
                if (ignoreUI) {
                    ignoreUI = false;
                    return;
                }
                fromGUI = true;
                startAction();
            }
        });
        setPanel(ui);
    }

    protected FloatValueModificationListener progressListener = new FloatValueModificationListener() {
        @Override
        public void floatValueChanged(FloatValueModificationEvent e) {
            setProgress(e.getVal());
        }
    };


    
    @Override
    public void onActive() {

        if (getInputFirstValue("inField") != null) {
            if (fromGUI) {
                fromGUI = false;
                DataArray isoDataArray = inField.getComponent(isovolumeValue.getComponentName());
                outIrregularField = IsovolumeCompute.isovolume(inField, 
                                                               isoDataArray.getRawFloatArray().getData(), isoDataArray.getVectorLength(), 
                                                               isovolumeValue.getValue(), params.getType() > 0);
                setOutputValue("outField", outIrregularField != null ? new VNIrregularField(outIrregularField) : null);
                outField = outIrregularField;
                prepareOutputGeometry();
                show();
            }
            else {
                ignoreUI = true;
                VNField inFld = (VNField) getInputFirstValue("inField");
                if (inFld != null) {
                    Field newInField = inFld.getField();
                    if (newInField == null || newInField.getNComponents() < 1) 
                        return;
                    if (inField == null || inField != newInField) {
                        inField = newInField;
                        isovolumeValue.setContainerSchema(inField.getSchema());
                        ignoreUI = false;
                    }
                }
            }
        }
    }
}
