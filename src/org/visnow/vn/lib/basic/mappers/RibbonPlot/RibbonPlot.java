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

import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.vn.geometries.parameters.RenderingParams;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.jogamp.vecmath.Color3f;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.geometries.events.ColorEvent;
import static org.visnow.vn.lib.basic.mappers.Graph3D.Graph3DShared.*;
import static org.visnow.vn.lib.basic.mappers.RibbonPlot.RibbonPlotShared.*;
import org.visnow.vn.lib.utils.graph3d.AbstractGraph3D;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class RibbonPlot extends AbstractGraph3D
{

    protected GUI computeUI = null;
    protected RegularField regularInField;
    protected int[] inDims = null;
    protected int axis = -1;
    protected float[] inNormalVector = new float[3];
    protected boolean ribbon = true;

    public RibbonPlot()
    {
        outObj.setName("ribbon plot");
        renderingParams.setDisplayMode(RenderingParams.SURFACE | RenderingParams.SEGMENT_CELLS);
        parameters.addParameterChangelistener(new ParameterChangeListener() {
            @Override
            public void parameterChanged(String name)
            {
                axis   = parameters.get(DIRECTION);
                ribbon = parameters.get(RIBBON);
                if (irregularFieldGeometry != null) {
                    if (name.equals(SCALE_STRING)) {
                        updateCoords();
                        irregularFieldGeometry.updateCoords();
                    } else {
                        updateCells();
                        prepareOutputGeometry();
                        show();
                    }
                }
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
            computeUI.setParameters(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
    }

    void updateCells()
    {
        int[] cells;
        byte[] orientations;
        int[] edges = new int[4 * inDims[1] * inDims[0]];
        byte[] edgeOrientations = new byte[2 * inDims[1] * inDims[0]];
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
        CellArray ribbons = new CellArray(CellType.QUAD, cells, orientations, null);
        CellArray ribbonEdges = new CellArray(CellType.SEGMENT, edges, edgeOrientations, null);
        outIrregularField.getCellSets().clear();
        CellSet cs = new CellSet();
        cs.setCellArray(ribbons);
        cs.setCellArray(ribbonEdges);
        cs.generateDisplayData(outIrregularField.getCurrentCoords());
        outIrregularField.addCellSet(cs);
    }

    @Override
    protected void updateCoords() {
        if(inField == null)
            return;
        float[] dataRow;
        float[] tCoords = new float[3 * inDims[0]];
        float[] baseCoords, uCoords = null;
        outCoords = new float[3 * (int) outIrregularField.getNNodes()];
        updateScale();
        if (ribbon)
            uCoords = new float[3 * inDims[0]];
        if (inField.getCurrentCoords() == null) {
            baseCoords = new float[3 * (int) inField.getNNodes()];
            float[][] affine = regularInField.getAffine();
            float[] normalVector = new float[3];
            normalVector[0] = affine[0][1] * affine[1][2] - affine[0][2] * affine[1][1];
            normalVector[1] = affine[0][2] * affine[1][0] - affine[0][0] * affine[1][2];
            normalVector[2] = affine[0][0] * affine[1][1] - affine[0][1] * affine[1][0];
            float r = (float)Math.sqrt(normalVector[0] * normalVector[0] +
                                       normalVector[1] * normalVector[1] +
                                       normalVector[2] * normalVector[2]);
            for (int i = 0; i < normalVector.length; i++)
                normalVector[i] *= scale / r;
            float[] transverseDir = (axis == 0) ? affine[1] : affine[0];
            for (int i = 0, m = 0; i < inDims[1]; i++) {
                dataRow = plotDataArray.getVectorLength() == 1 ?
                          plotDataArray.getCurrent1DFloatSlice(i * inDims[0], inDims[0], 1).getData() :
                          plotDataArray.getCurrent1DNormSlice(i * inDims[0], inDims[0], 1).getData();
                for (int j = 0, k = 0; j < inDims[0]; j++)
                    for (int l = 0; l < 3; l++, k++) {
                        baseCoords[k] = affine[3][l] + i * affine[1][l] + j * affine[0][l];
                        tCoords[k] = baseCoords[k] + normalVector[l] * (dataRow[j] - base);
                    }
                if (ribbon)
                    for (int j = 0, k = 0; j < inDims[0]; j++, m += 6)
                        for (int l = 0; l < 3; l++, k++) {
                            outCoords[m +     l] = tCoords[k] - .5f * transverseDir[l];
                            outCoords[m + 3 + l] = tCoords[k] + .5f * transverseDir[l];
                    }
                else
                    for (int j = 0, l = 0; j < inDims[0]; j++, m += 6, l += 3) {
                        System.arraycopy(baseCoords, l, outCoords, m,     3);
                        System.arraycopy(tCoords,    l, outCoords, m + 3, 3);
                    }
            }
        } else {
            baseCoords = inField.getCurrentCoords().getData();
            int plusOff = 0, minusOff = 0;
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
                dataRow = plotDataArray.getVectorLength() == 1 ?
                          plotDataArray.getCurrent1DFloatSlice(i * inDims[0], inDims[0], 1).getData() :
                          plotDataArray.getCurrent1DNormSlice(i * inDims[0], inDims[0], 1).getData();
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
                    float s = scale * (dataRow[j] - base);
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
                            outCoords[m +     l] = tCoords[j] - .5f * uCoords[j];
                            outCoords[m + 3 + l] = tCoords[j] + .5f * uCoords[j];
                        }
                } else
                    for (int j = 0, l = 0; j < inDims[0]; j++,  m += 6, l += 3)
                        System.arraycopy(tCoords, l, outCoords, m + 3, 3);

            }
            if (!ribbon)
                for (int i = 0; i < baseCoords.length; i += 3)
                    System.arraycopy(baseCoords, i, outCoords, 2 * i, 3);
        }
        outIrregularField.setCurrentCoords(new FloatLargeArray(outCoords));
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        Parameter[] generalParams = super.createDefaultParameters();
        Parameter[] currentParams = new Parameter[]{
            new Parameter<>(DIRECTION,    0),
            new Parameter<>(RIBBON,       true),
        };
        Parameter[] params = new Parameter[generalParams.length + currentParams.length];
        System.arraycopy(generalParams, 0, params, 0, generalParams.length);
        System.arraycopy(currentParams, 0, params, generalParams.length, currentParams.length);
        return params;
    }

    @Override
    protected void updateRenderingParams()
    {
        renderingParams.setShadingMode(parameters.get(RIBBON) ?
                                       RenderingParams.GOURAUD_SHADED :
                                       RenderingParams.BACKGROUND);
    }

    @Override
    public void createOutField()
    {
        regularInField = (RegularField)inField;
        inDims = regularInField.getDims();
        axis = parameters.get(DIRECTION);
        ribbon = parameters.get(RIBBON);
        outIrregularField = new IrregularField(2 * (int) inField.getNNodes());
        updateCoords();
        updateCells();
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
    }
}
