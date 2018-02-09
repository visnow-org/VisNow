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
package pl.edu.icm.visnow.lib.basic.filters.InterpolationToRegularField;

import java.awt.Color;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
//import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.geometries.events.ColorEvent;
import pl.edu.icm.visnow.geometries.events.ColorListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.BOX;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphGUI;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.NO_RUN;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.RUN_DYNAMICALLY;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.RUN_ONCE;
import static pl.edu.icm.visnow.lib.basic.filters.InterpolationToRegularField.InterpolationToRegularFieldShared.*;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.interpolation.RegularInterpolation;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class InterpolationToRegularField extends OutFieldVisualizationModule
{

    
    protected static final int TRANSFORM = 0;
    protected static final int DIMS = 1;
    protected static final int OUTPUT = 2;
    protected int change = TRANSFORM;
    protected boolean fromParams = false;
    private int runQueue = 0;

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    protected GUI computeUI = null;
    protected boolean ignoreUI = false;
    protected boolean startRotated = false;

    protected Field inField = null;
    protected int trueDim;
    protected int nSpace;
    protected float[][] baseAffine = new float[4][3];
    protected int lastAxis = -1;
    protected int nThreads = Runtime.getRuntime().availableProcessors();

    protected int[] dims = new int[]{10, 10, 10};
    protected float[][] outBaseAffine = new float[4][3];
    protected LogicLargeArray valid = null;

    protected float[] inCoords = null;
    protected float[] recomputedCoords = null;

    protected boolean cellDataInterpolable = false;
    protected int nNumDArrays;
    protected int nNumNodeDataArrays;
    protected int[] indices;
    protected int[] vlens;
    protected int[] nodeDataIndices;
    protected LargeArray[][] inData;
    protected FloatLargeArray[][] outData;
    
    protected InteractiveGlyph boxGlyph = new InteractiveGlyph(BOX);
    protected InteractiveGlyphParams boxGlyphParams = boxGlyph.getParams();
    protected InteractiveGlyphGUI boxGlyphGUI = boxGlyph.getComputeUI();
    
    public InterpolationToRegularField()
    {
        backGroundColorListener = new ColorListener()
        {
            @Override
            public void colorChoosen(ColorEvent e) {
                Color bgr = e.getSelectedColor();
                float[] bgrF = new float[4];
                bgr.getColorComponents(bgrF);
                if (boxGlyph != null)
                    boxGlyph.setColors(bgrF[0] + bgrF[1] + bgrF[2] > 1.5);
            }
        };
        boxGlyphParams.addParameterChangelistener(new ParameterChangeListener() {
            @Override
            public void parameterChanged(String name) {
                parameters.set(GLYPH_CHANGED, true);
            }
        });
        
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                fromParams = true;
                if (parameters.get(SHRINK_BOX)) {
                    shrinkBox();
                    parameters.set(SHRINK_BOX, false);
                }
                else {
                    if (parameters.get(START_ROTATED) != startRotated) {
                        startRotated = parameters.get(START_ROTATED);
                        determineInitBox();
                    }
                    change = TRANSFORM;
                    float[][] ext = inField.getExtents();
                    float[] invDelta = new float[trueDim];
                    invDelta[0] = parameters.get(RESOLUTION0) / (ext[1][0] - ext[0][0]);
                    invDelta[1] = parameters.get(RESOLUTION1) / (ext[1][1] - ext[0][1]);
                    if (trueDim > 2)
                        invDelta[2] = parameters.get(RESOLUTION2) / (ext[1][2] - ext[0][2]);
                    int[] res = new int[trueDim];
                    for (int i = 0; i < trueDim; i++)
                        res[i] = max(2, (int) (invDelta[i] * (ext[1][i] - ext[0][i])));

                    for (int i = 0; i < trueDim; i++)
                        if (res[i] != dims[i] && change != DIMS)
                            change = DIMS;
                    if (name != null && name.equals(RUNNING_MESSAGE.getName()) && parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                        runQueue++;
                        startAction();
                    } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                        startAction();
                }
                fromParams = false;
            }
        });

        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                computeUI.addGlyphUI(boxGlyphGUI);
                ui.addComputeGUI(computeUI);
                setPanel(ui);
                computeUI.setParameters(parameters);
            }
        });

        outObj.addNode(boxGlyph);
    }

    @Override
    public Pick3DListener getPick3DListener() {
        return boxGlyph.getPick3DListener();
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(GLOBAL_RESOLUTION, true),
            new Parameter<>(RESOLUTION, 100),
            new Parameter<>(RESOLUTION0, 100),
            new Parameter<>(RESOLUTION1, 100),
            new Parameter<>(RESOLUTION2, 100),
            new Parameter<>(IS_OUTPUT, false),
            new Parameter<>(SHRINK_BOX, false),
            new Parameter<>(START_ROTATED, false),
            new Parameter<>(GLYPH_CHANGED, false),
            new Parameter<>(META_TRUE_NSPACE, 3),
            new Parameter<>(META_DIAMETER, 1f),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN)
        };
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);
        parameters.set(META_TRUE_NSPACE, inField.getTrueNSpace());
        parameters.set(META_DIAMETER, inField.getDiameter());
        if (resetParameters) {
            parameters.set(GLOBAL_RESOLUTION, true);
            parameters.set(RESOLUTION, 100);
            parameters.set(RESOLUTION0, 100);
            parameters.set(RESOLUTION1, 100);
            parameters.set(RESOLUTION2, 100);
            parameters.set(SHRINK_BOX, false);
            parameters.set(START_ROTATED, false);
        }
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }

    private void determineInitBox()
    {
        float[] coords = inField.getCurrentCoords().getData();
        if (coords != null) {
            float[] c = new float[3];
            float[] v0 = new float[3];
            float[] v1 = new float[3];
            float[] v2 = new float[3];
            for (int i = 0; i < c.length; i++)
                c[i] = 0;
            for (int i = 0; i < inField.getNNodes(); i++)
                for (int j = 0; j < c.length; j++)
                    c[j] += coords[3 * i + j];
            for (int i = 0; i < c.length; i++)
                c[i] /= inField.getNNodes();
            float maxD = 0;
            int i0 = 0, i1 = 0;
            for (int i = 0; i < inField.getNNodes(); i++) {
                float d = 0;
                for (int j = 0; j < c.length; j++)
                    d += (coords[3 * i + j] - c[j]) * (coords[3 * i + j] - c[j]);
                if (d > maxD) {
                    maxD = d;
                    i0 = i;
                }
            }
            for (int i = 0; i < 3; i++)
                c[i] = coords[3 * i0 + i];
            for (int i = 0; i < inField.getNNodes(); i++) {
                float d = 0;
                for (int j = 0; j < c.length; j++)
                    d += (coords[3 * i + j] - c[j]) * (coords[3 * i + j] - c[j]);
                if (d > maxD) {
                    maxD = d;
                    i1 = i;
                }
            }
            float vn = 0;
            for (int i = 0; i < 3; i++) {
                v0[i] = coords[3 * i1 + i] - coords[3 * i0 + i];
                vn += v0[i] * v0[i];
            }
            vn = (float) Math.sqrt(vn);
            float vm = Float.MAX_VALUE;
            int im = -1;
            for (int i = 0; i < 3; i++) {
                v0[i] /= vn;
                if (Math.abs(v0[i]) < vm) {
                    im = i;
                    vm = Math.abs(v0[i]);
                }
            }
            vn = 0;
            for (int i = 0; i < 3; i++) {
                v1[i] = -v0[im] * v0[i];
                if (i == im)
                    v1[i] += 1;
                vn += v1[i] * v1[i];
            }
            vn = (float) Math.sqrt(vn);
            for (int i = 0; i < 3; i++)
                v1[i] /= vn;
            v2[0] = v0[1] * v1[2] - v0[2] * v1[1];
            v2[1] = v0[2] * v1[0] - v0[0] * v1[2];
            v2[2] = v0[0] * v1[1] - v0[1] * v1[0];
            float[][] v = new float[3][];
            v[0] = v0;
            v[1] = v1;
            v[2] = v2;
            float[] dMin = new float[]{Float.MAX_VALUE,   Float.MAX_VALUE,  Float.MAX_VALUE};
            float[] dMax = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (int i = 0; i < inField.getNNodes(); i++) {
                float[] d = new float[]{0, 0, 0};
                for (int j = 0; j < 3; j++)
                    for (int k = 0; k < 3; k++) 
                       d[k] += coords[3 * i + j] * v[k][j];
                for (int j = 0; j < 3; j++) {
                    if (dMin[j] > d[j])
                        dMin[j] = d[j];
                    if (dMax[j] < d[j])
                        dMax[j] = d[j];
                }
            }
            for (int i = 0; i < 3; i++) {
                outBaseAffine[3][i] = 0;
                for (int j = 0; j < 3; j++) {
                    outBaseAffine[3][i] += .5f * (dMax[j] + dMin[j]) * v[j][i];
                    outBaseAffine[j][i] = .5f * (dMax[j] - dMin[j]) * v[j][i];
                }
            }
            for (int i = 0; i < outBaseAffine.length; i++) 
                System.arraycopy(outBaseAffine[i], 0, baseAffine[i], 0, 3);
        }
    }
    
    
    private void shrinkBox()
    {
        float[] coords = inField.getCurrentCoords().getData();
        float[] c = new float[3];
        float[][] v = new float[3][3];
        float[] p = new float[3];
        float mf = Float.MAX_VALUE;
        float[] minCmp = new float[]{ mf,  mf,  mf};
        float[] maxCmp = new float[]{-mf, -mf, -mf};
        for (int i = 0; i < 3; i++) {
            float t = 0;
            for (int j = 0; j < 3; j++) 
                t += outBaseAffine[i][j] * outBaseAffine[i][j];
            t = (float)Math.sqrt(t);
            for (int j = 0; j < 3; j++) 
                v[i][j] = outBaseAffine[i][j] / t;
        }
        System.arraycopy(outBaseAffine[3], 0, c, 0, c.length);
        for (int i = 0; i < inField.getNNodes(); i++) {
            for (int j = 0; j < 3; j++)
                p[j] = coords[3 * i + j] - c[j];
            for (int j = 0; j < 3; j++) {
                float t = 0;
                for (int k = 0; k < 3; k++) 
                    t += p[k] * v[j][k];
                if (t < minCmp[j])
                    minCmp[j] = t;
                if (t > maxCmp[j])
                    maxCmp[j] = t;
            }
        }
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                c[j] += .5f * (maxCmp[i] + minCmp[i]) * v[i][j];
                outBaseAffine[i][j] = .5f * (maxCmp[i] - minCmp[i]) * v[i][j];
            }
        }
        System.arraycopy(c, 0, outBaseAffine[3], 0, 3); 
    }

    @Override
    public void onActive()
    {
        if (getInputFirstValue("inField") == null) {
            outField = null;
            prepareOutputGeometry();
            show();
            setOutputValue("outField", null);
            return;
        }
        Parameters p = parameters.getReadOnlyClone();
        
        Field newField = ((VNField) getInputFirstValue("inField")).getField();
        boolean isNewField = !isFromVNA() && newField != inField;
        if (isNewField) {
            inField = newField;
            inCoords = inField.getCurrentCoords() == null ? null : inField.getCurrentCoords().getData();
            if (inCoords == null)
                inCoords = ((RegularField) inField).getCoordsFromAffine().getData();
            switch (inField.getTrueNSpace()) {
                case 2:
                    trueDim = 2;
                    break;
                case 3:
                    trueDim = 3;
                    break;
                default:
                    trueDim = 0;
                    break;
            }
            if (trueDim < 2)
                return;
            recomputedCoords = new float[trueDim * (int) inField.getNNodes()];
            synchronized (parameters) {
                validateParamsAndSetSmart(isNewField);
                p = parameters.getReadOnlyClone();
            }

            notifyGUIs(p, isFromVNA() || isNewField, isFromVNA() || isNewField);

            
            boxGlyph.setField(inField);
            outObj.clearAllGeometry();
            outObj.addNode(boxGlyph);
            setOutputValue("outField", null);
        }
        if (p != null && (runQueue > 0 || p.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)) {
            runQueue = Math.max(runQueue - 1, 0);
            if (trueDim < 2)
                return;
            RegularInterpolation interpolator = new RegularInterpolation(inField, RegularInterpolation.COMPUTE_OUTPUT);
            interpolator.setBoxVerts(boxGlyph.getBoxVerts(trueDim));
            if (parameters.get(GLOBAL_RESOLUTION))
                interpolator.setResolution(parameters.get(RESOLUTION));
            else {
                int[] res = new int[trueDim];
                res[0] = parameters.get(RESOLUTION0);
                if (trueDim > 1)
                    res[1] = parameters.get(RESOLUTION1);
                if (trueDim > 2)
                    res[2] = parameters.get(RESOLUTION2);
                interpolator.setResolution(res);
            }
            interpolator.prepareInterpolation();
            interpolator.update();
            outRegularField = interpolator.getOutRegularField();
            setOutputValue("outField", new VNRegularField(outRegularField));
            outField = outRegularField;
            prepareOutputGeometry();
            show();
            outObj.addNode(boxGlyph);
        }
    }
}
