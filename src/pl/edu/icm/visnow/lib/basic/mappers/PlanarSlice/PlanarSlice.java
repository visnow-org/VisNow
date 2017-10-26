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
package pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice;

import java.awt.Color;
import java.util.Arrays;
import javax.media.j3d.J3DGraphics2D;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.events.ColorEvent;
import pl.edu.icm.visnow.geometries.events.ColorListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import pl.edu.icm.visnow.geometries.objects.Geometry2D;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import static pl.edu.icm.visnow.lib.utils.slicing.SliceOperation.*;
import static pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice.PlanarSliceShared.*;
import static pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice.PlanarSliceShared.PlanarSlicePosition.*;
import static pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice.PlanarSliceShared.ProbeType.GEOMETRIC;
import static pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice.PlanarSliceShared.ProbeType.INDEX;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.field.MergeIrregularField;
import pl.edu.icm.visnow.lib.utils.slicing.BasicPlanarSliceParams;
import pl.edu.icm.visnow.lib.utils.slicing.IndexSlice2D;
import pl.edu.icm.visnow.lib.utils.slicing.PlaneSliceUtils;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class PlanarSlice extends OutFieldVisualizationModule
{

    protected static final int TRANSFORM         = 0;
    protected static final int AXIS_CHANGE       = 1;
    protected static final int DIMS              = 2;
    protected static final int ADD_OUT           = 3;
    protected static final int DEL_OUT           = 4;
    protected static final int CLEAR_CUMMULATION = 5;
    
    protected BasicPlanarSliceParams basicParams = new BasicPlanarSliceParams();
    
    protected int change = TRANSFORM;
    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    
    protected Field inField = null;
    
    protected int mergeCounter = 0;
    protected IrregularField accumulatedOutField = null;
    protected IrregularField lastAddedField = null;
    
    protected IrregularField planeSliceField = null;
    
    protected GUI computeUI = null;
    protected int lastAxis = 2;
    protected FloatLargeArray coords;
    
    protected boolean[] adjusting = new boolean[4];
    protected boolean updatingSlice = false;
    
    protected IndexSliceParams indexSliceParams = new IndexSliceParams();
    protected IndexSlice2D indexSlice = new IndexSlice2D(indexSliceParams, 
                                   dataMappingParams.getColorMap0());

    protected PlaneSliceUtils planeSliceUtils = new PlaneSliceUtils(basicParams);
    protected InteractiveGlyph glyph = planeSliceUtils.getGlyph();
    protected OpenBranchGroup sliceGlyph = null;
    
    
    Geometry2D slicesGeometry = new Geometry2D()
        {
            @Override
            public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
            {
                if (parameters.get(SLICES_AS_BANNERS))
                    planeSliceUtils.draw2D(vGraphics, ltw, w, h);
            }
        };

    public PlanarSlice()
    {
        backGroundColorListener = new ColorListener()
        {
            @Override
            public void colorChoosen(ColorEvent e) {
                Color bgr = e.getSelectedColor();
                float[] bgrF = new float[4];
                bgr.getColorComponents(bgrF);
                if (glyph != null)
                    glyph.setColors(bgrF[0] + bgrF[1] + bgrF[2] > 1.5);
            }
        };
        
        planeSliceUtils.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            { 
                if (planeSliceUtils.getSliceField() != null && 
                    parameters.get(PROBE_TYPE) == GEOMETRIC) {
                    updatingSlice = true;
                    startAction();
                }
            }
        });
        
        indexSliceParams.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (indexSlice == null || !(parameters.get(PROBE_TYPE) == INDEX))
                    return;
                if (indexSliceParams.isAdjusting())
                    indexSlice.updateGlyph();
                else {
                    planeSliceField = indexSlice.irregularSlice();
                    updatingSlice = true;
                    startAction();
                }
            }
        });
        
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name == null)
                    return;
                switch (name) {
                case TYPE_STRING:
                    startAction();
                    break;
                case ADD_SLICE_STRING:
                    change = ADD_OUT;
                    startAction();
                    break;
                case DEL_SLICE_STRING:
                    change = DEL_OUT;
                    startAction();
                    break;
                case CENTER_SLICE_STRING:
                    if (parameters.get(CENTER_SLICE)) {
                        planeSliceUtils.centerGlyph();
                        parameters.set(CENTER_SLICE, false);
                    }
                    break;   
                case CLEAR_SLICES_STRING:
                    change = CLEAR_CUMMULATION;
                    startAction();
                    break;   
                case ORDER_SLICES_STRING:
                    if (parameters.get(ORDER_SLICES)) {
                        planeSliceUtils.sortSlices();
                        if (outObj.getRenderingWindow() != null)
                            outObj.getRenderingWindow().refresh();                                                                  
                        parameters.set(ORDER_SLICES, false);
                    }
                    break;   
                case SLICE_BANNERS_SCALE_STRING:
                    planeSliceUtils.setSlice2DScale(parameters.get(SLICE_BANNERS_SCALE));
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                    break;   
                case SLICE_POSITION_STRING:
                    planeSliceUtils.setPlanarSlicesPosition(parameters.get(SLICE_POSITION));
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                    break;
                case POINTER_LINE_STRING:
                    planeSliceUtils.setPointerLine(parameters.get(POINTER_LINE));
                    if (outObj.getRenderingWindow() != null)
                        outObj.getRenderingWindow().refresh();
                case PROBE_TYPE_STRING:
                    if (parameters.get(PROBE_TYPE) == INDEX && inField instanceof RegularField) {
                        glyph.hide();
                        sliceGlyph = indexSlice.getGlyph();
                        indexSlice.show();
                        indexSliceParams.setActive(true);
                    }
                    else {
                        indexSlice.hide();
                        glyph.show();
                        indexSliceParams.setActive(false);
                    }
                    break;
                default:
                }
            }
        });

        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                ui.addComputeGUI(computeUI);
                ui.getPresentationGUI().hideTransformPanel();
                setPanel(ui);
                computeUI.setParameters(parameters);
                computeUI.addGlyphControlPanel(planeSliceUtils.getGlyphGUI());
                indexSliceParams.setOneAxis(true);
                computeUI.getIndexSliceGUI().setParams(indexSliceParams);
            }
        });
        outObj.addNode(planeSliceUtils.getGlyph());
        outObj.addNode(planeSliceUtils.getSlicesGroup());
        outObj.addGeometry2D(slicesGeometry);
    }   

    @Override
    public void onInitFinishedLocal() {
         planeSliceUtils.setDataMappingParams(ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams());
    }
    
    

    @Override
    public Pick3DListener getPick3DListener() {
        return planeSliceUtils.getGlyph().getPick3DListener();
    }
    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(TYPE, SLICE),
            new Parameter<>(ADD_SLICE, false),
            new Parameter<>(DEL_SLICE, false),
            new Parameter<>(CENTER_SLICE, false),
            new Parameter<>(CLEAR_SLICES, false),
            new Parameter<>(SLICE_RESOLUTION, 200f),
            new Parameter<>(SLICES_AS_BANNERS, false),
            new Parameter<>(SLICE_BANNERS_SCALE, 1.f),
            new Parameter<>(SLICE_POSITION, RIGHT),
            new Parameter<>(POINTER_LINE, false),
            new Parameter<>(PROBE_TYPE, GEOMETRIC),
            new Parameter<>(ORDER_SLICES, false)
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        if (resetParameters) {
            parameters.set(TYPE, SLICE);
            parameters.set(ADD_SLICE, false);
            parameters.set(DEL_SLICE, false);
            parameters.set(CENTER_SLICE, false);
            parameters.set(CLEAR_SLICES, false);
            parameters.set(SLICES_AS_BANNERS, false);
            parameters.set(SLICE_BANNERS_SCALE, 1.f);
            parameters.set(SLICE_POSITION, RIGHT);
            parameters.set(POINTER_LINE, false);
            parameters.set(PROBE_TYPE, GEOMETRIC);
            float[][] xt = inField.getExtents();
            float extent = 0;
            for (int i = 0; i < 3; i++)
                extent += (xt[1][i] - xt[0][i]) * (xt[1][i] - xt[0][i]);
            parameters.set(SLICE_RESOLUTION, 200f);
            
            float[] crds = inField.getCurrentCoords() == null ? null : inField.getCurrentCoords().getData();
            float[] coeffs = planeSliceUtils.getCoeffs();
            if (crds != null) {
                float rmin = Float.MAX_VALUE;
                float rmax = -Float.MAX_VALUE;
                for (int i = 0; i < (int) inField.getNNodes(); i++) {
                    float f = coeffs[0] * crds[3 * i] +
                              coeffs[1] * crds[3 * i + 1] +
                              coeffs[2] * crds[3 * i + 2];
                    if (f < rmin)
                        rmin = f;
                    if (f > rmax)
                        rmax = f;
                }
            }
        }
        parameters.setParameterActive(true);
    }


    FloatValueModificationListener progressListener = new FloatValueModificationListener()
    {
        @Override
        public void floatValueChanged(FloatValueModificationEvent e)
        {
            setProgress(e.getVal());
        }
    };
    
    @Override
    public void onActive()
    {
        if (change == CLEAR_CUMMULATION) {
            accumulatedOutField = null;
            setOutputValue("accumulatedOutField", null);
            planeSliceUtils.clearBillboards();
            lastAddedField = null;
            change = TRANSFORM;
            mergeCounter = 0;
            return;
        } 
        if (change == ADD_OUT) {
            accumulatedOutField = MergeIrregularField.merge(accumulatedOutField, outIrregularField, mergeCounter, false);
            mergeCounter += 1;
            setOutputValue("accumulatedOutField", new VNIrregularField(accumulatedOutField));
            planeSliceUtils.addBillboard();
            lastAddedField = outIrregularField;
            change = TRANSFORM;
            return;
        } 
        if (change == DEL_OUT && lastAddedField != null) {
            accumulatedOutField = PlaneSliceUtils.remove(accumulatedOutField, lastAddedField, false);
            mergeCounter -= 1;
            if (accumulatedOutField != null)
                setOutputValue("accumulatedOutField", new VNIrregularField(accumulatedOutField));
            planeSliceUtils.removeBillboard();
            lastAddedField = null;
            change = TRANSFORM;
            return;
        } 
        
        if (getInputFirstValue("inField") != null) {
            if (!updatingSlice) {
                Field newField = ((VNField) getInputFirstValue("inField")).getField();
                boolean isDifferentField = (inField == null || !Arrays.equals(inField.getComponentNames(), newField.getComponentNames()));
                boolean isNewField = newField != inField;
                inField = newField;
                dataMappingParams.setNodeDataSchema(inField.getSchema());
                validateParamsAndSetSmart(isDifferentField && !isFromVNA());
                notifyGUIs(parameters, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

                if (isNewField) {
                    planeSliceUtils.setInField(inField);
                    if (inField instanceof RegularField) {
                        indexSlice.updateInField((RegularField)inField);
                        computeUI.getIndexSliceGUI().update(((RegularField)inField).getDims());
                    }
                    coords = inField.getCurrentCoords();
                    lastAxis = 2;
                    if (inField instanceof IrregularField)
                        for (CellSet cs : ((IrregularField)inField).getCellSets()) 
                            cs.addGeometryData(coords);
                    accumulatedOutField = null;
                    setOutputValue("accumulatedOutField", null);
                    planeSliceUtils.clearBillboards();
                    lastAddedField = null;
                    change = TRANSFORM;
                    mergeCounter = 0;
                }
            }
            
            change = TRANSFORM;
            updatingSlice = false;
            if (parameters.get(PROBE_TYPE) == INDEX)
                outField = outIrregularField = indexSlice.irregularSlice();
            else if (inField instanceof IrregularField)
                outField = outIrregularField = 
                           planeSliceUtils.sliceIrregularField(parameters.get(TYPE));
            else if (inField.hasCoords())
                outField = outIrregularField = 
                           planeSliceUtils.sliceRegularField(parameters.get(TYPE));
            else
                outField = outIrregularField = 
                           planeSliceUtils.sliceAffineField(parameters.get(TYPE));
                
            
            if (outField == null) {
                setOutputValue("outField", null);
                return;
            }
            
            setOutputValue("outField", new VNIrregularField(outIrregularField));
            
            prepareOutputGeometry();
//            planeSliceUtils.setDataMappingParams(outObj.getDataMappingParams());
            planeSliceUtils.setDataMappingParams(ui.getPresentationGUI().getDataMappingGUI().getDataMappingParams());
            outObj.addNode(planeSliceUtils.getGlyph());
            outObj.addNode(planeSliceUtils.getSlicesGroup());
            show();
            planeSliceUtils.computePlaneSlice();
            if (outIrregularField.hasCells2D())
                setOutputValue("interpolatedSliceField", 
                               new VNRegularField(planeSliceUtils.computeInterpolatedSlice
                                     (parameters.get(SLICE_RESOLUTION))));
            else
                setOutputValue("interpolatedSliceField", null);
            
            outObj.addGeometry2D(slicesGeometry);
        }
    }
}
