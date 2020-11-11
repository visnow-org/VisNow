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

package org.visnow.vn.lib.basic.mappers.CityPlot;

import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.IrregularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.utils.MatrixMath;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.geometries.parameters.RenderingParams;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import static org.visnow.vn.lib.basic.mappers.CityPlot.CityPlotShared.*;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class CityPlot extends OutFieldVisualizationModule
{
    protected RegularField inField;
    protected GUI computeUI = null;
    protected boolean ignoreUI = false;
    protected boolean fromUI = false;
    protected int[] inDims = null;
    protected float[] coords = null;
    protected float[] xtCoords = null;
    protected float[] normals = null;
    protected int axis = 0, lastAxis = 0;
    protected int[] cells = null;
    protected byte[] orientations = null;
    protected int[] edges = null;
    protected boolean[] edgeOrientations = null;
    protected boolean ribbon = true;
    protected float[][] extents = new float[2][3];
    protected float[][] physExtents = new float[2][3];
    protected RegularField outBox = new RegularField(new int[]{2, 2, 2});
    protected DataArray boxHeightDataArray;

    public CityPlot()
    {
        outObj.setName("city plot");
        parameters.addParameterChangelistener((String name) -> {
            if (parameters.get(ADJUSTING) &&
                    irregularFieldGeometry != null) {
                updateCoords();
                irregularFieldGeometry.updateCoords();
            } else
                startAction();
        });
        parameters.get(COMPONENT).addChangeListener((e) -> {
            startAction();
        });
        parameters.get(X_COMPONENT).addChangeListener((e) -> {
            startAction();
        });
        parameters.get(Y_COMPONENT).addChangeListener((e) -> {
            startAction();
        });
        SwingInstancer.swingRunAndWait(() -> {
            computeUI = new GUI();
            computeUI.setParameters(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
    }

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    void updateCells()
    {
        cells = new int[8 * inDims[1] * inDims[0]];
        for (int i = 0; i < cells.length; i++)
            cells[i] = i;
        orientations = new byte[inDims[1] * inDims[0]];
        for (int i = 0; i < orientations.length; i++)
            orientations[i] = 1;
    }

    void updateCoords()
    {
        boxHeightDataArray = inField.getComponent(parameters.get(COMPONENT).getComponentName());
        float scale = (float)(parameters.get(SCALE) * inField.getDiameter() /
                             (boxHeightDataArray.getPreferredMaxValue()     - boxHeightDataArray.getPreferredMinValue()));
        float[] vals = boxHeightDataArray.getVectorLength() == 1 ?
                       boxHeightDataArray.getRawFloatArray().getData() :
                       boxHeightDataArray.getVectorNorms().getData();
        float base = 0;
        if (parameters.get(ZERO_BASED)) {
            base = (float) (boxHeightDataArray.getPreferredMinValue() -
                            boxHeightDataArray.getPreferredPhysMinValue() *
                           (boxHeightDataArray.getPreferredMaxValue()     - boxHeightDataArray.getPreferredMinValue()) /
                           (boxHeightDataArray.getPreferredPhysMaxValue() - boxHeightDataArray.getPreferredPhysMinValue()));
        }
        else
            base = (float) boxHeightDataArray.getPreferredMinValue();
        float[][] xt = inField.getExtents();
        for (int i = 0; i < xt.length; i++)
            System.arraycopy(xt[i], 0, extents[i], 0, 2);
        if (scale > 0) {
            extents[0][2] = (float) boxHeightDataArray.getPreferredMinValue() * scale;
            extents[1][2] = (float) boxHeightDataArray.getPreferredMaxValue() * scale;
        }
        else {
            extents[0][2] = (float) boxHeightDataArray.getPreferredMaxValue() * scale;
            extents[1][2] = (float) boxHeightDataArray.getPreferredMinValue() * scale;
        }
        physExtents[0][0] = 0;
        physExtents[0][1] = 0;
        if (parameters.get(ZERO_BASED) && boxHeightDataArray.getPreferredMinValue() > 0)
            physExtents[0][2] = 0;
        else
            physExtents[0][2] = (float)boxHeightDataArray.getPreferredMinValue();
        physExtents[1][0] = inDims[0];
        physExtents[1][1] = inDims[1];
        physExtents[1][2] = (float)boxHeightDataArray.getPreferredMaxValue();
        float xLow = parameters.get(X_RANGE)[0];
        float xUp =  parameters.get(X_RANGE)[1];
        float yLow = parameters.get(Y_RANGE)[0];
        float yUp =  parameters.get(Y_RANGE)[1];
        float[] xVals = null;
        float xValMin = 0, dx = 0;
        float[] yVals = null;
        float yValMin = 0, dy = 0;
        DataArray xDA = inField.getComponent(parameters.get(X_COMPONENT).getComponentName());
        if (xDA != null) {
            xVals = xDA.getVectorLength() == 1 ? xDA.getRawFloatArray().getData() : xDA.getVectorNorms().getData();
            xValMin = (float)xDA.getPreferredMinValue();
            dx = (xUp - xLow) / (float)(xDA.getPreferredMaxValue() - xValMin);
        }
        DataArray yDA = inField.getComponent(parameters.get(X_COMPONENT).getComponentName());
        if (yDA != null) {
            yVals = yDA.getVectorLength() == 1 ? yDA.getRawFloatArray().getData() : yDA.getVectorNorms().getData();
            yValMin = (float)yDA.getPreferredMinValue();;
            dy = (yUp - yLow) / (float)(yDA.getPreferredMaxValue() - yValMin);
        }

        for (int i = 0, k = 0; i < inDims[1]; i++)
            for (int j = 0; j < inDims[0]; j++, k += 24) {
                int dp = inDims[0] + 1;
                int p = i * dp + j;
                float v = scale * (vals[inDims[0] * i + j] - base);
                float dx0 = xVals == null ? xUp - xLow : dx * (xVals[inDims[0] * i + j] - xValMin);
                float dy0 = yVals == null ? yUp - yLow : dy * (yVals[inDims[0] * i + j] - yValMin);
                for (int l = 0; l < 3; l++) {
                    float x = xLow, y = yLow;
                    coords[k + l] =
                            y  * (x * xtCoords[3 * (p + dp + 1) + l] + (1-x) * xtCoords[3 * (p + dp) + l]) +
                       (1 - y) * (x * xtCoords[3 * (p      + 1) + l] + (1-x) * xtCoords[3 *  p       + l]);
                    coords[k + 12 + l] = coords[k + l] +
                            v * (y  * (x * normals[3 * (p + dp + 1) + l] + (1-x) * normals[3 * (p + dp) + l]) +
                            (1 - y) * (x * normals[3 * (p      + 1) + l] + (1-x) * normals[3 *  p       + l]));
                    x = xLow + dx0;
                    y = yLow;
                    coords[k + 3 + l] =
                            y  * (x * xtCoords[3 * (p + dp + 1) + l] + (1-x) * xtCoords[3 * (p + dp) + l]) +
                       (1 - y) * (x * xtCoords[3 * (p      + 1) + l] + (1-x) * xtCoords[3 *  p +       l]);
                    coords[k + 15 + l] = coords[k + 3 + l] +
                            v * (y  * (x * normals[3 * (p + dp + 1) + l] + (1-x) * normals[3 * (p + dp) + l]) +
                            (1 - y) * (x * normals[3 * (p      + 1) + l] + (1-x) * normals[3 *  p +       l]));
                    x = xLow + dx0;
                    y = yLow + dy0;
                    coords[k + 6 + l] =
                            y  * (x * xtCoords[3 * (p + dp + 1) + l] + (1-x) * xtCoords[3 * (p + dp) + l]) +
                       (1 - y) * (x * xtCoords[3 * (p      + 1) + l] + (1-x) * xtCoords[3 *  p       + l]);
                    coords[k + 18 + l] = coords[k + 6 + l] +
                            v * (y  * (x * normals[3 * (p + dp + 1) + l] + (1-x) * normals[3 * (p + dp) + l]) +
                            (1 - y) * (x * normals[3 * (p      + 1) + l] + (1-x) * normals[3 *  p       + l]));
                    x = xLow;
                    y = yLow+ dy0;
                    coords[k + 9 + l] =
                            y  * (x * xtCoords[3 * (p + dp + 1) + l] + (1-x) * xtCoords[3 * (p + dp) + l]) +
                       (1 - y) * (x * xtCoords[3 * (p      + 1) + l] + (1-x) * xtCoords[3 *  p       + l]);
                    coords[k + 21 + l] = coords[k + 9 + l] +
                            v * (y  * (x * normals[3 * (p + dp + 1) + l] + (1-x) * normals[3 * (p + dp) + l]) +
                            (1 - y) * (x * normals[3 * (p      + 1) + l] + (1-x) * normals[3 *  p       + l]));

                }
            }
        outIrregularField.setCoords(new FloatLargeArray(coords), 0);
        outIrregularField.updatePreferredExtents();
        outIrregularField.setPreferredExtents(extents, physExtents);
    }

    private static float[] createNormals(int[] d, float[] crd)
    {
        float[] norm = new float[crd.length];
        float[] p0 = new float[3], u =  new float[3], v =  new float[3], w  = new float[3];
        for (int i = 0, l = 0; i < d[1]; i++)
            for (int j = 0; j < d[0]; j++, l += 3) {
                System.arraycopy(crd, l, p0, 0, 3);
                if (j < d[0] - 1)
                    for (int k = 0; k < 3; k++)
                        u[k] = crd[l + 3 + k] - p0[k];
                else
                    for (int k = 0; k < 3; k++)
                        u[k] = p0[k] - crd[l - 3 + k];
                if (i < d[1] - 1)
                    for (int k = 0; k < 3; k++)
                        v[k] = crd[l + 3 * d[0] + k] - p0[k];
                else
                    for (int k = 0; k < 3; k++)
                        v[k] = p0[k] - crd[l - 3 * d[0] + k];
                w[0] = u[1] * v[2] - u[2] * v[1];
                w[1] = u[2] * v[0] - u[0] * v[2];
                w[2] = u[0] * v[1] - u[1] * v[0];
                float r = (float)Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
                for (int k = 0; k < 3; k++)
                    norm[l + k] = w[k] / r;
            }
        return norm;
    }

    private static float[] createDualMesh(int[] d, float[][] af)
    {
        float[] xcrd = new float[3 * (d[0] + 1) * (d[1] + 1)];
        for (int i = 0, l = 0; i <= d[1]; i++)
            for (int j = 0; j <= d[0]; j++, l += 3)
                for (int k = 0; k < 3; k++)
                    xcrd[l + k] = af[3][k] + (i - .5f) * af[1][k] + (j - .5f) * af[0][k];
        return xcrd;
    }

    private static float[] createDualMesh(int[] d, float[] crd)
    {
        float[] xcrd = new float[3 * (d[0] + 1) * (d[1] + 1)];
        int[] off = new int[] {0, 3, 3 * d[0], 3 * d[0] + 3};
        for (int i = 0; i < d[1] - 1; i++) {
            // internal nodes - cell centers
            for (int j = 0, l = 3 * i * d[0], m = 3 * (i + 1) * (d[0] + 1) + 3; j < d[0] - 1; j++, l += 3, m += 3) {
                for (int k = 0; k < 3; k++) {
                    xcrd[m + k] = 0;
                    for (int p = 0; p < off.length; p++)
                       xcrd[m + k] += crd[l + off[p] + k] ;
                    xcrd[m + k] /= 4;
                 }
            }
            // 0 column nodes
            int m = 3 * (i + 1) * (d[0] + 1);
            int p = 3 * i * d[0];
            for (int k = 0; k < 3; k++)
                xcrd[m + k] = (3 * crd[p            + k] - crd[p            + 3 + k] +
                               3 * crd[p + 3 * d[0] + k] - crd[p + 3 * d[0] + 3 + k]) / 4;
            // d[0] column nodes
            m = 3 * ((i + 1) * (d[0] + 1) + d[0]);
            p = 3 * (i * d[0] + d[0] - 1);
            for (int k = 0; k < 3; k++)
                xcrd[m + k] = (3 * crd[p            + k] - crd[p            - 3 + k] +
                               3 * crd[p + 3 * d[0] + k] - crd[p + 3 * d[0] - 3 + k]) / 4;
        }
        for (int j = 0, m = 3, n = 3 * d[1] * (d[0] + 1) + 3, p = 0, q = 3 * (d[1] - 1) * d[0];
             j < d[0] - 1; j++, m += 3, n += 3, p += 3, q += 3) {
            // 0 row nodes
            for (int k = 0; k < 3; k++)
                xcrd[m + k] = (3 * crd[p     + k] - crd[p + 3 * d[0]     + k] +
                               3 * crd[p + 3 + k] - crd[p + 3 * d[0] + 3 + k]) / 4;
            // d[1] row nodes
            for (int k = 0; k < 3; k++)
                xcrd[n + k] = (3 * crd[q     + k] - crd[q - 3 * d[0]     + k] +
                               3 * crd[q + 3 + k] - crd[q - 3 * d[0] + 3 + k]) / 4;
        }
        int d1 = 3 * (d[0] + 1);
        for (int k = 0; k < 3; k++) {
            xcrd[k]     = (2 * xcrd[    3 + k] - xcrd[    6 + k] + 2 * xcrd[    d1 + k] - xcrd[    2 * d1 + k]) / 2;
            int l = 3 * d[0];
            xcrd[l + k] = (2 * xcrd[l - 3 + k] - xcrd[l - 6 + k] + 2 * xcrd[l + d1 + k] - xcrd[l + 2 * d1 + k]) / 2;
            l = 3 * d[1] * (d[0] + 1);
            xcrd[l + k] = (2 * xcrd[l + 3 + k] - xcrd[l + 6 + k] + 2 * xcrd[l - d1 + k] - xcrd[l - 2 * d1 + k]) / 2;
            l = 3 * (d[1] * (d[0] + 1) + d[0]);
            xcrd[l + k] = (2 * xcrd[l - 3 + k] - xcrd[l - 6 + k] + 2 * xcrd[l - d1 + k] - xcrd[l - 2 * d1 + k]) / 2;
        }
        return xcrd;
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(COMPONENT,   new ComponentFeature(true, false, false, false, false, true)),
            new Parameter<>(SCALE,       .2f),
            new Parameter<>(X_COMPONENT, new ComponentFeature(true, false, false, true, true, true)),
            new Parameter<>(X_RANGE,     new float[]{0, 1}),
            new Parameter<>(Y_COMPONENT, new ComponentFeature(true, false, false, true, true, true)),
            new Parameter<>(Y_RANGE,     new float[]{0, 1}),
            new Parameter<>(ZERO_BASED,  false),
            new Parameter<>(ADJUSTING,   false),
            new Parameter<>(UPDATING,    false),

            new Parameter<>(META_FIELD_SCHEMA, null)
        };
    }

    @Override
    protected void notifySwingGUIs(org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully);
    }

    @Override
    public void onActive()
    {
        boolean newField = false;
        if (!parameters.isActive())
            return;
        VNRegularField inFld = (VNRegularField) getInputFirstValue("inField");
        if (inFld != null) {
            RegularField in = inFld.getField();
            if (in == null || in.getNComponents() < 1 ||
                in.getDims().length != 2 || in.getDims()[0] < 2 || in.getDims()[1] < 2)
                return;
            fromUI = false;
            if (in != inField) {
                if (!in.isDataCompatibleWith(inField))
                    newField = true;
                if (!in.isStructureCompatibleWith(inField))
                    newField = true;
                inField = in;
                inDims = inField.getDims();

                if (newField) {
                    parameters.get(COMPONENT).setContainerSchema(inField.getSchema());
                    parameters.get(X_COMPONENT).setContainerSchema(inField.getSchema());
                    parameters.get(Y_COMPONENT).setContainerSchema(inField.getSchema());
                    if (inField.hasCoords())
                        xtCoords = createDualMesh(inDims, inField.getCurrentCoords().getData());
                    else
                        xtCoords = createDualMesh(inDims, inField.getAffine());
                    if (inField.getTrueNSpace() == 2) {
                        normals = new float[xtCoords.length];
                        for (int i = 0; i < normals.length; i += 3) {
                            normals[i] = normals[i + 1] = 0;
                            normals[i + 2] = 1;
                        }
                    }
                    else
                        normals = createNormals(new int[] {inDims[0] + 1, inDims[1] + 1}, xtCoords);
                    outIrregularField = new IrregularField(8 * (int) inField.getNNodes());
                    coords = new float[3 * (int) outIrregularField.getNNodes()];
                    updateCoords();
                    outIrregularField.setCurrentCoords(new FloatLargeArray(coords));
                    updateCells();
                    CellArray boxes = new CellArray(CellType.HEXAHEDRON, cells, orientations, null);
                    CellSet cs = new CellSet();
                    cs.setCellArray(boxes);
                    cs.generateExternFaces();
                    outIrregularField.addCellSet(cs);
                    outIrregularField.updatePreferredExtents();
                    for (DataArray dta : inField.getComponents()) {
                        if (dta.isNumeric() && dta.getVectorLength() == 1) {
                            LargeArray inDB = dta.getRawArray();
                            LargeArray outDB = LargeArrayUtils.create(inDB.getType(), 8 * dta.getNElements());
                            for (long i = 0; i < outDB.length(); i++)
                                outDB.set(i, inDB.get(i / 8));
                            outIrregularField.addComponent(DataArray.create(outDB, 1, dta.getName()).
                                                           preferredRanges(dta.getPreferredMinValue(),   dta.getPreferredMaxValue(),
                                                                           dta.getPreferredPhysMinValue(),dta.getPreferredPhysMaxValue()));
                        }
                    }
                }
            }
            outField = outIrregularField;
            ignoreUI = false;
        }

        if (outField == null)
            return;
        updateCoords();
        outField.setCurrentCoords(new FloatLargeArray(coords));
        float[][] extents = outField.getExtents();
        outBox.setAffine(MatrixMath.computeAffineFromExtents(outBox.getDims(), extents));
        double[][] physMap = inField.getPhysicalExtentsMappingCoefficients();
        float[][] physExtents = new float[2][3];
        String[] coordsUnits = new String[3];
        //set physical mapping on dim 0 and 1 from coords physical mapping
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                physExtents[i][j] = (float) (physMap[j][0] * extents[i][j] + physMap[j][1]);
                coordsUnits[j] = inField.getCoordsUnit(j);
            }
        }
        //set physical mapping on dim 2 from data
        physExtents[0][2] = (float)boxHeightDataArray.getPhysMinValue();
        physExtents[1][2] = (float)boxHeightDataArray.getPhysMaxValue();
        coordsUnits[2] = boxHeightDataArray.getUnit();
        outBox.setCoordsUnits(coordsUnits);
        outBox.setPreferredExtents(extents, physExtents);
        if (outBox.getNComponents() == 0) {
            outBox.addComponent(DataArray.create(new int[]{0, 1, 2, 3, 4, 5, 6, 7}, 1, "dummy"));
        }
        //set axes names
        String[] axesNames = new String[]{"x","y","z"};
        String[] inAxesNames = inField.getAxesNames();
        if(inAxesNames != null) {
            for (int i = 0; i < inAxesNames.length; i++) {
                axesNames[i] = inAxesNames[i];
            }
        }
        axesNames[2] = parameters.get(COMPONENT).getComponentName();
        outBox.setAxesNames(axesNames);

        setOutputValue("outField", new VNRegularField(outBox));
        prepareOutputGeometry();
        outObj.setExtents(extents);
        renderingParams.setShadingMode(RenderingParams.FLAT_SHADED);
        show();
    }

}
