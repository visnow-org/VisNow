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

package pl.edu.icm.visnow.lib.basic.mappers.Graph3D;

import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.FieldSchema;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
//import pl.edu.icm.jscic.dataarrays.DataArraySchema.DataOutsideRangeAction;
import pl.edu.icm.jscic.utils.VectorMath;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import static pl.edu.icm.visnow.lib.basic.mappers.Graph3D.Graph3DShared.*;
import pl.edu.icm.visnow.lib.types.VNField;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Graph3D extends OutFieldVisualizationModule
{

    private GUI computeUI = null;
    private Field inField = null;
    private RegularField inRegularField = null;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    public Graph3D()
    {

        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (parameters.get(ADJUSTING)) {
                    updateOutputField(parameters);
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
                computeUI = new GUI();
            }
        });
        computeUI.setParameters(parameters);
        outObj.setName("graph3D");
        ui.addComputeGUI(computeUI);
        setPanel(ui);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(COMPONENT, 0),
            new Parameter<>(SCALE, new float[]{-1f, 0f, 1f}),
            new Parameter<>(Z_FROM_DATA, false),
            new Parameter<>(ADJUSTING, false),
            new Parameter<>(META_FIELD_IS_AFFINE_XYZ, false),
            new Parameter<>(META_FIELD_SCHEMA, null)
        };

    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        if (resetParameters) {
            parameters.setParameterActive(false);
            if (inField instanceof RegularField) {
                parameters.set(META_FIELD_IS_AFFINE_XYZ, inRegularField.isAffineXYZ(false));
                parameters.set(META_FIELD_SCHEMA, inRegularField.getSchema());
            }
            else {
                parameters.set(META_FIELD_IS_AFFINE_XYZ, false);
                parameters.set(META_FIELD_SCHEMA, ((IrregularField)inField).getSchema());
            }

            float[] scale = parameters.get(SCALE);
            float[] smartValues = Graph3D.getSmartScale(inRegularField.getSchema(), parameters.get(COMPONENT));
            //validate
            boolean validate = scale[1] < smartValues[0] || scale[1] > smartValues[2];
            //threshold used when graph scale is too close to scale range
            float smartThreshold = 0.1f;
            float position = (scale[1] - smartValues[0]) / (smartValues[2] - smartValues[0]);
            boolean smartUpdate = false;
            //smart
            if (position < smartThreshold || 1 - position < smartThreshold || scale[1] == 0) smartUpdate = true;
            if (validate || smartUpdate) parameters.set(SCALE, smartValues);
            parameters.setParameterActive(true);
        }
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully);
    }
    
    private FloatLargeArray coords;
    private FloatLargeArray normals;
    private DataArray mappedComponent;
    private int vlen;
    private LogicLargeArray mask;
//    private DataOutsideRangeAction outRange;
    private double dMin;
    private double dMax;
    private float scale;
             
    private void createOutputField() 
    {
        outField = inField.cloneShallow();
        if (outField instanceof RegularField) 
            outRegularField = (RegularField) outField;
        coords = new FloatLargeArray(3 * outField.getNNodes());
        outField.setCurrentCoords(coords);
        if (inField.hasCoords()) 
            normals = inField.getNormals();
        if (inField.hasMask()) 
            mask = inField.getCurrentMask().clone();
        else
            mask = new LogicLargeArray(inField.getNNodes(), (byte) 1);
        outField.setCurrentMask(mask);
    }

    public void updateOutputField(Parameters p)
    {
        int mapComponent = p.get(COMPONENT);
        if (mapComponent < 0 || mapComponent >= inField.getNComponents() ||
            !inField.getComponent(mapComponent).isNumeric()) 
            return;
        mappedComponent = inField.getComponent(mapComponent);
        vlen = mappedComponent.getVectorLength();
        scale = p.get(SCALE)[1];
        
////        outRange = mappedComponent.processDataOutsideRange();
        dMin = mappedComponent.getPreferredMinValue();
        dMax = mappedComponent.getPreferredMaxValue();
        
        if (inField instanceof RegularField)
            updateRegularField(p);
        else
            updateIrregularField(p);
            
    }
    
    public void updateIrregularField(Parameters p)
    {
        FloatLargeArray c = inField.getCurrentCoords();
        LargeArrayUtils.arraycopy(c, 0, coords, 0, c.length());
        for (long i = 0, k = 2; i < inField.getNNodes(); i++, k += 3) {
            float[] u = mappedComponent.getFloatElement(i);
            float v = 0;
            if (vlen == 1)
                v = u[0];
            else {
                for (int l = 0; l < vlen; l++) 
                    v += u[l] * u[l];
                v = (float)Math.sqrt(v);
            }
//            if (outRange == DataOutsideRangeAction.MASK_OUT && (v < dMin || v > dMax))
//            {
//                mask.setBoolean(k, false);
//            }
//            if (outRange == DataOutsideRangeAction.CLAMP || outRange == DataOutsideRangeAction.MASK_OUT) 
//                v = (float)Math.max(dMin, Math.min(v, dMax));
            coords.setFloat(k, scale * v);
        }
        
    }

    public void updateRegularField(Parameters p)
    {
        if (inRegularField == null || inRegularField.getDims() == null || 
            inRegularField.getDims().length != 2) 
            return;
        int[] dims = inRegularField.getDims();
        
        if (inRegularField.getCurrentCoords() == null) {
            float[] h = new float[3];
            float[][] affine = inRegularField.getAffine();
            h[0] = affine[0][1] * affine[1][2] - affine[0][2] * affine[1][1];
            h[1] = affine[0][2] * affine[1][0] - affine[0][0] * affine[1][2];
            h[2] = affine[0][0] * affine[1][1] - affine[0][1] * affine[1][0];
            float r = (float) (sqrt(h[0] * h[0] + h[1] * h[1] + h[2] * h[2]));
            for (int i = 0; i < h.length; i++)
                h[i] *= scale / r;
            for (long i = 0, k = 0, m = 0; i < dims[1]; i++) {
                FloatLargeArray d = mappedComponent.getCurrent1DFloatSlice(i * dims[0], dims[0], 1);
                for (long j = 0; j < dims[0]; j++, m++) {
                    float v = 0;
                    if (vlen == 1)
                        v = d.get(j);
                    else {
                        for (int l = 0; l < vlen; l++) 
                            v += d.get(vlen * j + l) * d.get(vlen * j + l);
                        v = (float)Math.sqrt(v);
                    }
//                    if (outRange == DataOutsideRangeAction.MASK_OUT && (v < dMin || v > dMax))
//                    {
//                        mask.setBoolean(m, false);
//                        continue;
//                    }
//                    if (outRange == DataOutsideRangeAction.CLAMP || outRange == DataOutsideRangeAction.MASK_OUT) 
//                        v = (float)Math.max(dMin, Math.min(v, dMax));
                    for (int l = 0; l < 3; l++, k++)
                        coords.setFloat(k, affine[3][l] + i * affine[1][l] + j * affine[0][l] + h[l] * v);
                }
            }
        } else {
            FloatLargeArray c = inRegularField.getCurrentCoords();
            for (int i = 0, k = 0, m = 0; i < dims[1]; i++) {
                FloatLargeArray d = mappedComponent.getCurrent1DFloatSlice(i * dims[0], dims[0], 1);
                for (int j = 0; j < dims[0]; j++, m++) {
                    float v = 0;
                    if (vlen == 1)
                        v = d.get(j);
                    else {
                        for (int l = 0; l < vlen; l++) 
                            v += d.get(vlen * j + l) * d.get(vlen * j + l);
                        v = (float)Math.sqrt(v);
                    }
//                    if (outRange == DataOutsideRangeAction.MASK_OUT && (v < dMin || v > dMax))
//                        mask.setBoolean(m, false);
//                    if (outRange == DataOutsideRangeAction.CLAMP || outRange == DataOutsideRangeAction.MASK_OUT) 
//                        v = (float)Math.max(dMin, Math.min(v, dMax));
                    for (int l = 0; l < 3; l++, k++)
                        coords.setFloat(k, c.get(k) + scale * normals.getFloat(k) * v);
                }
            }
        }
        outField.updatePreferredExtents(true);
        if (p.get(Z_FROM_DATA) && inRegularField.isAffineXYZ(false)) {
            //find which axis is "3D"?
            float[] v0 = inRegularField.getAffine()[0];
            float[] v1 = inRegularField.getAffine()[1];
            float[] v2 = VectorMath.crossProduct(v0, v1, false);
            float ax = VectorMath.vectorAngle(v2, new float[]{1.0f, 0.0f, 0.0f}, false);
            if (ax >= Math.PI / 2.0) {
                ax = (float) (ax - Math.PI);
            }
            ax = Math.abs(ax);

            float ay = VectorMath.vectorAngle(v2, new float[]{0.0f, 1.0f, 0.0f}, false);
            if (ay >= Math.PI / 2.0) {
                ay = (float) (ay - Math.PI);
            }
            ay = Math.abs(ay);

            float az = VectorMath.vectorAngle(v2, new float[]{0.0f, 0.0f, 1.0f}, false);
            if (az >= Math.PI / 2.0) {
                az = (float) (az - Math.PI);
            }
            az = Math.abs(az);

            int axis3 = 2;
            if (ax < ay && ax < az) {
                axis3 = 0;
            } else if (ay < ax && ay < az) {
                axis3 = 1;
            }

            float[][] phExts = new float[2][3];
            float[][] exts = outRegularField.getPreferredExtents();
            for (int i = 0; i < 2; i++)
                System.arraycopy(exts[i], 0, phExts[i], 0, 3);
            phExts[0][axis3] = (float) mappedComponent.getPreferredPhysMinValue();
            phExts[1][axis3] = (float) mappedComponent.getPreferredPhysMaxValue();
            outRegularField.setPreferredExtents(exts, phExts);
            String[] inCoordNames = inRegularField.getAxesNames();
            String[] outCoordNames = new String[3];

            outCoordNames[0] = (inCoordNames == null || inCoordNames.length < 1 || inCoordNames[0] == null ||
                inCoordNames[0].startsWith("__coord"))
                ? "y" : inCoordNames[0];
            outCoordNames[1] = (inCoordNames == null || inCoordNames.length < 2 || inCoordNames[1] == null ||
                inCoordNames[1].startsWith("__coord"))
                ? "y" : inCoordNames[1];
            outCoordNames[2] = (inCoordNames == null || inCoordNames.length < 3 || inCoordNames[2] == null ||
                inCoordNames[2].startsWith("__coord"))
                ? "z" : inCoordNames[2];
            outCoordNames[axis3] = mappedComponent.getName();

            String u = mappedComponent.getUnit();
            if (u != null && !u.isEmpty())
                outCoordNames[axis3] = mappedComponent.getName() + "[" + u + "]";
            outRegularField.setAxesNames(outCoordNames);
        } else {
            outRegularField.setAxesNames(null);
        }
        outField = outRegularField;
    }

    /**
     * Returns smart values for scale parameter: preferredMinValue, val, preferredMaxValue.
     *
     * @param fieldSchema
     * @param componentNumber
     *
     * @return
     */
    public static float[] getSmartScale(FieldSchema fieldSchema, int componentNumber)
    {
        if (fieldSchema == null) {
            return null;
        }
        float min = (float) fieldSchema.getComponentSchema(componentNumber).getPreferredMinValue();
        float max = (float) fieldSchema.getComponentSchema(componentNumber).getPreferredMaxValue();
        if (max <= min)
            max = min + .001f;
        float ext = fieldSchema.getPreferredExtents()[1][0] - fieldSchema.getPreferredExtents()[0][0];
        for (int i = 1; i < 3; i++)
            ext = max(ext, fieldSchema.getPreferredExtents()[1][i] - fieldSchema.getPreferredExtents()[0][i]);
        int k = (int) round(log10(ext / (max - min)));
        float smax = (float) pow(10., k);
        return new float[]{-smax, 0.2f * smax, smax};
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") != null) {
            Field newInField = ((VNField) getInputFirstValue("inField")).getField();
            boolean isDifferentField = !isFromVNA() && (inField == null || inField != newInField);
            inField = newInField;

            if (inField instanceof RegularField) 
                inRegularField = (RegularField)inField;
            if (isDifferentField) {
                createOutputField();
                validateParamsAndSetSmart(isDifferentField);
                notifyGUIs(parameters, isFromVNA() || isDifferentField, false);
            }
            updateOutputField(parameters);
            setOutputValue("outField", new VNField(outField));
            prepareOutputGeometry();
            show();
        }
    }
}
