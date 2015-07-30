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
package pl.edu.icm.visnow.lib.basic.mappers.RegularFieldSlice;

import java.util.Arrays;
import javax.media.j3d.J3DGraphics2D;
import org.apache.log4j.Logger;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.geometries.objects.Geometry2D;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import static pl.edu.icm.visnow.lib.basic.mappers.RegularFieldSlice.RegularFieldSliceShared.*;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.field.SliceRegularField;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class RegularFieldSlice extends OutFieldVisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    private static final Logger LOGGER = Logger.getLogger(RegularFieldSlice.class);

    protected RegularField inField = null;
    protected RegularFieldSliceGUI computeUI = null;
    public RegularFieldSlice()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (parameters.get(ADJUSTING)) {
                    SliceRegularField.sliceUpdate(inField, parameters.get(SELECTED_AXIS), parameters.get(SLICE_INDEX), outRegularField);
                    updateMinMax();
                    regularFieldGeometry.updateDataMap();
                    regularFieldGeometry.updateCoords();
                } else
                    startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new RegularFieldSliceGUI();
            }
        });
        computeUI.setParameters(parameters);
        ui.addComputeGUI(computeUI);
        setPanel(ui);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(SELECTED_AXIS, 2),
            new Parameter<>(RECALCULATE_MIN_MAX, false),
            new Parameter<>(SLICE_INDEX, 1),
            new Parameter<>(ADJUSTING, false),
            new Parameter<>(META_FIELD_DIMENSION_LENGTHS, new int[]{2, 2, 2})
        };
        
    }

//    private void update()//boolean updateSlice)
//    {
////        if (updateSlice && !SliceRegularField.sliceUpdate(inField, params.getAxis(), params.getSlice(), outRegularField)) {
////        int axis = parameters.get(SELECTED_AXIS) == Axis.I ? 0 : parameters.get(SELECTED_AXIS) == Axis.J ? 1 : 2;
////
////        if (updateSlice && !SliceRegularField.sliceUpdate(inField, axis, parameters.get(SLICE_INDEX), outRegularField)) {
////            //reset out field if slice is incorrect (out of range)
////            setOutputValue("outField", null);
////            outField = null;
////            outRegularField = null;
////            outObj.clearAllGeometry();
////        } else {
//        updateMinMax();
//        setOutputValue("outField", new VNRegularField(outRegularField));
////        }
//    }
    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        int[] dims = inField.getDims();
        parameters.set(META_FIELD_DIMENSION_LENGTHS, dims);
        int axis = parameters.get(SELECTED_AXIS);

        if (parameters.get(SLICE_INDEX) >= dims[axis] || resetParameters) parameters.set(SLICE_INDEX, getSmartSlice(dims[axis]));

        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully);
    }

    @Override
    public void onActive()
    {
        //FIXME:apparently fromUI is not really a reliable flag. Integer counter and fromUI++ should be used instead.
        //this is because startAction is called from Swing EDT while onActive within module thread.
        //Invalid sequence is:
        //1. EDT: fromUI = true, startAction
        //2. EDT: fromUI = true, startAction
        //3. Module thread: onActive, fromUI = false
        //4. Module thread: onActive (fromUI == false !)
        //Solution with integer counter works for startAction, but doesn't for startIfNotInQueue (as we don't know if onActive will be called)

        if (getInputFirstValue("inField") != null) {
            RegularField newInField = ((VNRegularField) getInputFirstValue("inField")).getField();
            boolean isDifferentField = !isFromVNA() && (inField == null || !Arrays.equals(inField.getDims(), newInField.getDims()));
            inField = newInField;

            Parameters p;
            synchronized (parameters) {
                validateParamsAndSetSmart(isDifferentField);
                p = parameters.getReadOnlyClone();
            }
            notifyGUIs(p, isFromVNA() || isDifferentField, false);

            int axis = parameters.get(SELECTED_AXIS);
            outField = SliceRegularField.sliceField(inField, axis, parameters.get(SLICE_INDEX));
            outField.setName(inField.getName());
            outRegularField = (RegularField) outField;
            updateMinMax();
            setOutputValue("outField", new VNRegularField(outRegularField));
//            update();//false);
            prepareOutputGeometry();
            show();
        }
    }

//    @Override
//    public void onInputDetach(LinkFace link)
//    {
//        inField = null;
//    }
    private void updateMinMax()
    {
        if (parameters.get(RECALCULATE_MIN_MAX) && outField != null) {
            for (int i = 0; i < outField.getNComponents(); i++) {
                outField.getComponent(i).recomputeStatistics();
            }
            ui.getPresentationGUI().getDataMappingGUI().getMap0Panel().updateComponent();
        }
    }
}
