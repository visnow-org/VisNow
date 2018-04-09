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
import java.util.Arrays;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.geometries.events.ColorEvent;
import pl.edu.icm.visnow.geometries.events.ColorListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.*;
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

    private int runQueue = 0;

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    protected GUI computeUI = null;
    protected boolean ignoreUI = false;

    protected Field inField = null;
    protected int trueDim;

    protected float[] inCoords = null;
//    protected float[] recomputedCoords = null;
    
    protected InteractiveGlyph glyph = new InteractiveGlyph(BOX);
    protected InteractiveGlyphParams glyphParams = glyph.getParams();
    protected InteractiveGlyphGUI glyphGUI = glyph.getComputeUI();
    
    public InterpolationToRegularField()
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
        glyphParams.addParameterChangelistener(new ParameterChangeListener() {
            @Override
            public void parameterChanged(String name) {
                if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startAction();
                else
                    computeUI.armRunButton();
            }
        });
        
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name == null || name.isEmpty())
                    return;
                switch (name){
                case RUNNING_MESSAGE_STRING:
                    if (parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                        runQueue++;
                        startAction();
                    } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                        startAction();
                    break;
                case RESET_BOX_STRING:
                    improveInitBox();
                    computeUI.armRunButton();
                    break;
                default:
                    computeUI.armRunButton();
                    break;
                }
            }
        });

        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                computeUI.addGlyphUI(glyphGUI);
                ui.addComputeGUI(computeUI);
                setPanel(ui);
                computeUI.setParameters(parameters);
            }
        });

        outObj.addNode(glyph);
    }

    @Override
    public Pick3DListener getPick3DListener() {
        return glyph.getPick3DListener();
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
            new Parameter<>(RESET_BOX, false),
            new Parameter<>(IS_OUTPUT, false),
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
        }
        parameters.setParameterActive(true);
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }

    
    private float boxVolume(float[] c, float[] v0, float[] v1, float[] v2, float[] coords)
    {
        float[] tmax = new float[3], tmin = new float[3];
        Arrays.fill(tmax, -Float.MAX_VALUE);
        Arrays.fill(tmin,  Float.MAX_VALUE);
        for (int i = 0; i < coords.length; i += 3) {
            float[] t = new float[3];
            for (int j = 0; j < 3; j++) {
                t[0] += v0[j] * (coords[i + j] - c[j]);
                t[1] += v1[j] * (coords[i + j] - c[j]);
                t[2] += v2[j] * (coords[i + j] - c[j]);
            }
            for (int j = 0; j < 3; j++) {
                if (t[j] > tmax[j])
                    tmax[j] = t[j];
                if (t[j] < tmin[j])
                    tmin[j] = t[j];
            }
        }
        float vol = 1;
        for (int i = 0; i < inField.getTrueNSpace(); i++)
            if (tmax[i] > tmin[i])
                vol *= (tmax[i] - tmin[i]);
        return vol;
    }

    private void improveInitBox()
    {
        float[] coords = inField.getCurrentCoords().getData();
        float baseVol = boxVolume(glyphParams.getCenter(), 
                                  glyphParams.getU(), glyphParams.getV(), glyphParams.getW(),
                                  coords);
        if (coords != null) {
            float[] c = new float[3];
            float[] d0 = new float[3];
            float[] v0 = new float[3];
            float[] v1 = new float[3];
            float[] v2 = new float[3];
            Arrays.fill(c, 0);
            for (int i = 0; i < inField.getNNodes(); i++)
                for (int j = 0; j < c.length; j++)
                    c[j] += coords[3 * i + j];
            for (int i = 0; i < c.length; i++)
                c[i] /= inField.getNNodes();         // c is center of inField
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
            }                                        // i0 is the index of the node farthest from c
            System.arraycopy(coords, 3 * i0, d0, 0, 3);  // d0 are coords of the vertex i0
            for (int i = 0; i < inField.getNNodes(); i++) {
                float d = 0;
                for (int j = 0; j < c.length; j++)
                    d += (coords[3 * i + j] - coords[3 * i0 + j]) * (coords[3 * i + j] - coords[3 * i0 + j]);
                if (d > maxD) {
                    maxD = d;
                    i1 = i;
                }
            }                                        // i1 is farthest from i0                 
            float vn = 0;
            if (inField.getTrueNSpace() < 3) {
                v0[2] = v1[2] = v2[0] = v2[1] = 0;
                v2[2] = 1;
                for (int i = 0; i < 2; i++) {
                    v0[i] = coords[3 * i1 + i] - coords[3 * i0 + i];
                    vn += v0[i] * v0[i];
                }                                                    // v0 is the longest axis of inField
                vn = (float) Math.sqrt(vn);   
                v0[0] = v2[1] = v0[0] / vn;
                v0[1] = v0[1] /vn;
                v2[0] = -v0[1];
                float vol = boxVolume(c, v0, v2, v1, coords);
                if (vol < baseVol)
                    glyph.getParams().setReper(c, v0, v2, v1);
                return;
            }
            for (int i = 0; i < 3; i++) {
                v0[i] = coords[3 * i1 + i] - coords[3 * i0 + i];
                vn += v0[i] * v0[i];
            }                                        // v0 is the longest axis of inField
            vn = (float) Math.sqrt(vn);
            float vm = Float.MAX_VALUE;
            int im = -1;
            for (int i = 0; i < 3; i++) {
                v0[i] /= vn;
                if (Math.abs(v0[i]) < vm) {
                    im = i;
                    vm = Math.abs(v0[i]);
                }
            }                                        // v0 is normalized, im is its biggest coord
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
            v2[2] = v0[0] * v1[1] - v0[1] * v1[0];    // v0, v1, v2 is an ortho basis with v0 as the approximate diameter direction
            float tMax1 = 1, tMax2 = 0;
            for (int i = 0; i < inField.getNNodes(); i++) {
                float t1 = 0, t2 = 0;
                for (int j = 0; j < 3; j++) {
                    t1 += (coords[3 * i + j] - c[j]) * v1[j];
                    t2 += (coords[3 * i + j] - c[j]) * v2[j];
                }
                float d = t1 * t1 + t2 * t2;
                if (d > vn) {
                    tMax1 = t1;
                    tMax2 = t2;
                }
            }
            vn = (float) Math.sqrt(tMax1 * tMax1 + tMax2 * tMax2); 
            float cos = tMax1 / vn;
            float sin = tMax2 / vn;
            for (int i = 0; i < 3; i++) {
                float t = cos * v1[i] + sin * v2[i];
                float u = cos * v2[i] - sin * v1[i];
                v1[i] = t;
                v2[i] = u;
            }
            float vol = boxVolume(c, v0, v1, v2, coords);
            if (vol < baseVol)
                glyph.getParams().setReper(c, v0, v2, v1);
            glyph.getParams().setReper(c, v0, v2, v1);
        }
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
                glyph.setType(RECTANGLE);
                break;
            case 3:
                trueDim = 3;
                glyph.setType(BOX);
                break;
            default:
                trueDim = 0;
                return;
            }
            synchronized (parameters) {
                validateParamsAndSetSmart(isNewField);
                p = parameters.getReadOnlyClone();
            }

            notifyGUIs(p, isFromVNA() || isNewField, isFromVNA() || isNewField);
            computeUI.armRunButton();
            glyph.setField(inField);
            outObj.clearAllGeometry();
            outObj.addNode(glyph);
            setOutputValue("outField", null);
        }
        if (p != null && (runQueue > 0 || p.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)) {
            runQueue = Math.max(runQueue - 1, 0);
            if (trueDim < 2)
                return;
            RegularInterpolation interpolator = new RegularInterpolation(inField, RegularInterpolation.COMPUTE_OUTPUT);
            interpolator.setBoxVerts(glyph.getBoxVerts(trueDim));
            if (parameters.get(GLOBAL_RESOLUTION))
                interpolator.setResolution(parameters.get(RESOLUTION));
            else switch (trueDim) {
                case 2:
                    interpolator.setResolution(new int[] {parameters.get(RESOLUTION0), 
                                                          parameters.get(RESOLUTION1)});
                case 3:
                    interpolator.setResolution(new int[] {parameters.get(RESOLUTION0), 
                                                          parameters.get(RESOLUTION1), 
                                                          parameters.get(RESOLUTION2)});
            }
            interpolator.prepareInterpolation();
            interpolator.update();
            outField = outRegularField = interpolator.getOutRegularField();
            setOutputValue("outField", new VNRegularField(outRegularField));
            prepareOutputGeometry();
            show();
            outObj.addNode(glyph);
            computeUI.disarmRunButton();
        }
    }
}
