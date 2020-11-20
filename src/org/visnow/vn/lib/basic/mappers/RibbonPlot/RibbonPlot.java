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

package org.visnow.vn.lib.basic.mappers.RibbonPlot;

import javax.swing.event.ChangeEvent;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.IrregularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.vn.geometries.parameters.RenderingParams;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static java.lang.Math.*;
import org.jogamp.vecmath.Color3f;
import org.visnow.jscic.utils.MatrixMath;
import org.visnow.jscic.utils.VectorMath;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.events.ColorEvent;
import static org.visnow.vn.lib.basic.mappers.RibbonPlot.RibbonPlotShared.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class RibbonPlot extends OutFieldVisualizationModule
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    protected RegularField inField;
    protected GUI computeUI = null;
    protected boolean ignoreUI = false;
    protected boolean fromUI = false;
    protected Params params = null;
    protected int[] inDims = null;
    protected float[] coords = null;
    protected int axis = -1;
    protected float scaleModifier = 1.0f;
    protected int iAxis = -1, jAxis = -1, kAxis = -1;
    protected float[] inNormalVector = new float[3];     // a versor orthogonal to the field plane
    protected float r = 1.0f;
    protected int[] cells = null;
    protected byte[] orientations = null;
    protected int[] edges = null;
    protected byte[] edgeOrientations = null;
    protected boolean ribbon = true;
    protected RegularField outBox = new RegularField(new int[]{2, 2, 2});

    public RibbonPlot()
    {
        params = new Params();
        outObj.setName("ribbon plot");
        renderingParams.setDisplayMode(RenderingParams.SURFACE | RenderingParams.SEGMENT_CELLS);
        params.addChangeListener((ChangeEvent evt) -> {
            fromUI = true;
            if (ignoreUI)
                return;
            if (computeUI.isAdjusting() &&
                irregularFieldGeometry != null) {
                updateCoords();
                irregularFieldGeometry.updateCoords();
            } else {
                axis   = params.getAxis();
                ribbon = params.isRibbon();
                startAction();
            }
        });
        backGroundColorListener = (ColorEvent e) -> {
            renderingParams.setColor(e.getSelectedColor());
            float[] clr = new float[4];
            e.getSelectedColor().getComponents(clr);
            Color3f bgrC = new Color3f(clr);
            renderingParams.setAmbientColor(bgrC);
            renderingParams.setDiffuseColor(bgrC);
        };

        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
        });
        computeUI.setParams(params);
        ui.addComputeGUI(computeUI);
        setPanel(ui);
    }

    void updateCells()
    {
        edges = new int[4 * inDims[1] * inDims[0]];
        edgeOrientations = new byte[2 * inDims[1] * inDims[0]];
        for (int i = 0; i < edgeOrientations.length; i++)
            edgeOrientations[i] = 1;
        if (axis == 0) {
            orientations = new byte[inDims[1] * (inDims[0] - 1)];
            for (int i = 0; i < orientations.length; i++)
                orientations[i] = 1;
            cells = new int[4 * inDims[1] * (inDims[0] - 1)];
            for (int i = 0, k = 0, l = 0; i < inDims[1]; i++, l += 2)
                for (int j = 0; j < inDims[0] - 1; j++, l += 2, k += 4) {
                    cells[k] = l;
                    cells[k + 1] = l + 1;
                    cells[k + 2] = l + 3;
                    cells[k + 3] = l + 2;
                }
            for (int i = 0, k = 0, l = 0; i < inDims[1]; i++, l += 2) {
                edges[k] = l;
                edges[k + 1] = l + 1;
                k += 2;
                for (int j = 0; j < inDims[0] - 1; j++, l += 2, k += 4) {
                    edges[k] = l;
                    edges[k + 1] = l + 2;
                    edges[k + 2] = l + 1;
                    edges[k + 3] = l + 3;
                }
                edges[k] = l;
                edges[k + 1] = l + 1;
                k += 2;
            }
        } else {
            orientations = new byte[inDims[0] * (inDims[1] - 1)];
            for (int i = 0; i < orientations.length; i++)
                orientations[i] = 1;
            cells = new int[4 * inDims[0] * (inDims[1] - 1)];
            for (int i = 0, k = 0; i < inDims[0]; i++)
                for (int j = 0, l = 2 * i; j < inDims[1] - 1; j++, l += 2 * inDims[0], k += 4) {
                    cells[k] = l;
                    cells[k + 1] = l + 1;
                    cells[k + 2] = l + 2 * inDims[0] + 1;
                    cells[k + 3] = l + 2 * inDims[0];
                }
            for (int i = 0, k = 0; i < inDims[0]; i++) {
                int l = 2 * i;
                edges[k] = l;
                edges[k + 1] = l + 1;
                k += 2;
                for (int j = 0; j < inDims[1] - 1; j++, l += 2 * inDims[0], k += 4) {
                    edges[k] = l;
                    edges[k + 1] = l + 2 * inDims[0];
                    edges[k + 2] = l + 1;
                    edges[k + 3] = l + 2 * inDims[0] + 1;
                }
                edges[k] = l;
                edges[k + 1] = l + 1;
                k += 2;
            }
        }
    }

    void updateCoords() {
        if(inField == null)
            return;
        float[] dataRow;
        float[] tCoords = new float[3 * inDims[0]];
        float[] baseCoords, uCoords = null;
        DataArray da = inField.getComponent(params.getComponent());
        float base = 0;
        if (ribbon)
            uCoords = new float[3 * inDims[0]];
        if (params.isZeroBased()) {
            base = (float) (da.getPreferredMinValue() -
                            da.getPreferredPhysMinValue() *
                           (da.getPreferredMaxValue()     - da.getPreferredMinValue()) /
                           (da.getPreferredPhysMaxValue() - da.getPreferredPhysMinValue()));
        }
        else
            base = (float) da.getPreferredMinValue();
        if (inField.getCurrentCoords() == null) {
            baseCoords = new float[3 * (int) inField.getNNodes()];
            float[][] affine = inField.getAffine();
            float[] normalVector = new float[3];
            for (int i = 0; i < normalVector.length; i++)
                normalVector[i] = inNormalVector[i] * scaleModifier * params.getScale() / r;
            float[] transverseDir;
            if (axis == 0)
                transverseDir = affine[1];
            else
                transverseDir = affine[0];

            for (int i = 0, m = 0; i < inDims[1]; i++) {
                dataRow = inField.getComponent(params.getComponent()).getCurrent1DFloatSlice(i * inDims[0], inDims[0], 1).getData();
                for (int j = 0, k = 0; j < inDims[0]; j++)
                    for (int l = 0; l < 3; l++, k++) {
                        baseCoords[k] = affine[3][l] + i * affine[1][l] + j * affine[0][l];
                        tCoords[k] = baseCoords[k] + normalVector[l] * (dataRow[j] - base);
                    }
                if (ribbon)
                    for (int j = 0, k = 0; j < inDims[0]; j++, m += 6)
                        for (int l = 0; l < 3; l++, k++) {
                            coords[m +     l] = tCoords[k] - .5f * transverseDir[l];
                            coords[m + 3 + l] = tCoords[k] + .5f * transverseDir[l];
                    }
                else
                    for (int j = 0, l = 0; j < inDims[0]; j++, m += 6, l += 3) {
                        System.arraycopy(baseCoords, l, coords, m,     3);
                        System.arraycopy(tCoords,    l, coords, m + 3, 3);
                    }
            }
        } else {
            baseCoords = inField.getCurrentCoords().getData();
            float[] normals = inField.getNormals().getData();
            int plusOff = 0, minusOff = 0;
            float scale = 1;
            for (int i = 0, k = 0, m = 0; i < inDims[1]; i++) {
                if (axis == 0) {
                    plusOff  =  3 * inDims[0];
                    minusOff = -3 * inDims[0];
                    scale = .5f;
                    if (i == 0) {
                        minusOff = 0;
                        scale = 1;
                    }
                    if (i == inDims[1] - 1) {
                        plusOff = 0;
                        scale = 1;
                    }
                }
                dataRow = inField.getComponent(params.getComponent()).getCurrent1DFloatSlice(i * inDims[0], inDims[0], 1).
                                  getData();
                for (int j = 0; j < inDims[0]; j++) {
                    if (axis == 1) {
                        plusOff = 3;
                        minusOff = -3;
                        scale = .5f;
                        if (j == 0) {
                            minusOff = 0;
                            scale = 1;
                        }
                        if (j == inDims[0] - 1) {
                            plusOff = 0;
                            scale = 1;
                        }
                    }
                    float s = scaleModifier * params.getScale() * (dataRow[j] - base);
                    for (int l = 0; l < 3; l++, k++) {
                        tCoords[3 * j + l] = baseCoords[k] + s * normals[k];
                        if (ribbon)
                            uCoords[3 * j + l] = scale * (baseCoords[k + plusOff] - baseCoords[k + minusOff] +
                                                     s *    (normals[k + plusOff] -    normals[k + minusOff]));
                    }
                }
                if (ribbon) {
                    for (int j = 0; j < 3 * inDims[0]; m += 6)
                        for (int l = 0; l < 3; l++, j++) {
                            coords[m +     l] = tCoords[j] - .5f * uCoords[j];
                            coords[m + 3 + l] = tCoords[j] + .5f * uCoords[j];
                        }
                } else
                    for (int j = 0, l = 0; j < inDims[0]; j++,  m += 6, l += 3)
                        System.arraycopy(tCoords, l, coords, m + 3, 3);

            }
            if (!ribbon)
                for (int i = 0; i < baseCoords.length; i += 3)
                    System.arraycopy(baseCoords, i, coords, 2 * i, 3);
        }
    }

    private void updateOrientation() {
        if(inField == null)
            return;

        kAxis = inField.getPlaneOrientationAxis();
        if(kAxis == -1) {
            iAxis = -1;
            jAxis = -1;
            scaleModifier = 1.0f;
            return;
        }
        switch(kAxis) {
            case 0:
                iAxis = 1;
                jAxis = 2;
                break;
            case 1:
                iAxis = 0;
                jAxis = 2;
                break;
            case 2:
                iAxis = 0;
                jAxis = 1;
                break;
        }
        float[][] affine = inField.getAffine();
        inNormalVector[0] = affine[0][1] * affine[1][2] - affine[0][2] * affine[1][1];
        inNormalVector[1] = affine[0][2] * affine[1][0] - affine[0][0] * affine[1][2];
        inNormalVector[2] = affine[0][0] * affine[1][1] - affine[0][1] * affine[1][0];
        r = (float) (sqrt(inNormalVector[0] * inNormalVector[0] +
                                inNormalVector[1] * inNormalVector[1] +
                                inNormalVector[2] * inNormalVector[2]));
        //test for orientation scale modifier
        float test = 1.0f;
        switch(kAxis) {
            case 0:
                test = VectorMath.dotProduct3(inNormalVector, new float[]{1.0f,0.0f,0.0f});
                break;
            case 1:
                test = VectorMath.dotProduct3(inNormalVector, new float[]{0.0f,1.0f,0.0f});
                break;
            case 2:
                test = VectorMath.dotProduct3(inNormalVector, new float[]{0.0f,0.0f,1.0f});
                break;
        }
        scaleModifier = (test>=0?1.0f:-1.0f);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(COMPONENT,    new ComponentFeature(true, false, false, false, false, true)),
            new Parameter<>(SCALE,        .2f),
            new Parameter<>(DIRECTION,    0),
            new Parameter<>(RIBBON,       true),
            new Parameter<>(GLOBAL_RANGE, false),
            new Parameter<>(ZERO_BASED,   true),
            new Parameter<>(ADJUSTING,    false),
            new Parameter<>(UPDATING,     false),
        };
    }

    @Override
    public void onActive()
    {
        if (!params.isActive())
            return;
        VNRegularField inFld = (VNRegularField) getInputFirstValue("inField");
        if (inFld == null)
            return;
        RegularField in = inFld.getField();
        if (in == null || in.getNComponents() < 1 ||
            in.getDims().length != 2 || in.getDims()[0] < 2 || in.getDims()[1] < 2)
            return;
        fromUI = false;
        if (in != inField || axis != params.getAxis()) {
            if (!in.isDataCompatibleWith(inField)) {
                parameters.get(COMPONENT).setContainerSchema(in.getSchema());
                ignoreUI = true;
                computeUI.setInField(in);
                ignoreUI = false;
            }
            inField = in;
            inDims = inField.getDims();
        }
        axis = parameters.get(DIRECTION);
        axis = params.getAxis();
        outIrregularField = new IrregularField(2 * (int) inField.getNNodes());
        coords = new float[3 * (int) outIrregularField.getNNodes()];
        updateOrientation();
        updateCoords();
        FloatLargeArray lCoords = new FloatLargeArray(coords);
        outIrregularField.setCurrentCoords(lCoords);
        updateCells();
        CellArray ribbons = new CellArray(CellType.QUAD, cells, orientations, null);
        CellArray ribbonEdges = new CellArray(CellType.SEGMENT, edges, edgeOrientations, null);
        CellSet cs = new CellSet();
        cs.setCellArray(ribbons);
        cs.setCellArray(ribbonEdges);
        cs.generateDisplayData(lCoords);
        outIrregularField.addCellSet(cs);
        for (DataArray dta : inField.getComponents()) {
            if (dta.isNumeric() && dta.getVectorLength() == 1) {
                LargeArray inDD = dta.getRawArray();
                LargeArray outDD = LargeArrayUtils.create(inDD.getType(), 2 * dta.getNElements(), false);
                for (long i = 0, j = 0; i < inDD.length(); i++, j += 2) {
                    outDD.set(j, inDD.get(i));
                    outDD.set(j + 1, inDD.get(i));
                }
                DataArray outDta = DataArray.create(outDD, 1, dta.getName(), dta.getUnit(), dta.getUserData());
                outDta.setPreferredRanges(dta.getPreferredMinValue(), dta.getPreferredMaxValue(), dta.getPreferredPhysMinValue(), dta.getPreferredPhysMaxValue());
                outIrregularField.addComponent(outDta);
            }
        }
        outField = outIrregularField;

        if(kAxis != -1) {
            float[][] extents = outField.getExtents();
            outBox.setAffine(MatrixMath.computeAffineFromExtents(outBox.getDims(), extents));
            double[][] physMap = inField.getPhysicalExtentsMappingCoefficients();
            float[][] physExtents = new float[2][3];
            String[] coordsUnits = new String[3];
            //set physical mapping on dim iAxis and jAxis from coords physical mapping
            for (int i = 0; i < 2; i++) {
                physExtents[i][iAxis] = (float) (physMap[iAxis][0] * extents[i][iAxis] + physMap[iAxis][1]);
                coordsUnits[iAxis] = inField.getCoordsUnit(iAxis);
                physExtents[i][jAxis] = (float) (physMap[jAxis][0] * extents[i][jAxis] + physMap[jAxis][1]);
                coordsUnits[jAxis] = inField.getCoordsUnit(jAxis);
            }
            //set physical mapping on dim kAxis from data
            if(params.getScale() >= 0) {
                physExtents[0][kAxis] = (float) inField.getComponent(params.getComponent()).getPhysMinValue();
                physExtents[1][kAxis] = (float) inField.getComponent(params.getComponent()).getPhysMaxValue();
            } else {
                physExtents[0][kAxis] = -(float) inField.getComponent(params.getComponent()).getPhysMaxValue();
                physExtents[1][kAxis] = -(float) inField.getComponent(params.getComponent()).getPhysMinValue();
            }
            coordsUnits[kAxis] = inField.getComponent(params.getComponent()).getUnit();
            outBox.setCoordsUnits(coordsUnits);
            outBox.setPreferredExtents(extents, physExtents);
            if (outBox.getNComponents() == 0) {
                outBox.addComponent(DataArray.create(new int[]{0, 1, 2, 3, 4, 5, 6, 7}, 1, "dummy"));
            }
            //set axes names
            String[] axesNames = new String[]{"x","y","z"};
            String[] inAxesNames = inField.getAxesNames();
            if(inAxesNames != null && inAxesNames.length > iAxis && inAxesNames.length > jAxis) {
                axesNames[iAxis] = inAxesNames[iAxis];
                axesNames[jAxis] = inAxesNames[jAxis];
            }
            axesNames[kAxis] = inField.getComponent(params.getComponent()).getName();
            outBox.setAxesNames(axesNames);

            setOutputValue("outField", new VNRegularField(outBox));
        } else {
            setOutputValue("outField", null);
        }

        prepareOutputGeometry();
        renderingParams.setShadingMode(params.isRibbon() ? RenderingParams.GOURAUD_SHADED : RenderingParams.BACKGROUND);
        show();
    }

}
