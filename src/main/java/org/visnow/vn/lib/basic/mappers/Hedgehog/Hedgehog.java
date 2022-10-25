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

package org.visnow.vn.lib.basic.mappers.Hedgehog;

import javax.swing.event.ChangeEvent;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.parameters.PresentationParams;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.graph3d.AbstractGraph3D;
import org.visnow.vn.lib.utils.graph3d.GenericGraph3DGUI;
import static org.visnow.vn.lib.utils.graph3d.GenericGraph3DShared.ADJUSTING;
import static org.visnow.vn.lib.utils.graph3d.GenericGraph3DShared.COMPONENT;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Hedgehog extends AbstractGraph3D
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    protected int vlen = 1;
    protected boolean stats = false;
    protected int minPos = -1;
    protected int maxPos = -1;
    protected int avgPos = -1;
    protected int sigmaPos = -1;
    protected int q1Pos = -1;
    protected int medPos = -1;
    protected int q3Pos = -1;

    GenericGraph3DGUI computeUI;
    public Hedgehog()
    {
        outObj.setName("graph3D");
        parameters.addParameterChangelistener((String name) -> {
            if (parameters.get(ADJUSTING)) {
                newOutFieldStructure = false;
                updateCoords();
                if (irregularFieldGeometry != null)
                    irregularFieldGeometry.updateCoords();
                if (regularFieldGeometry != null)
                    regularFieldGeometry.updateCoords();
            } else {
                newOutFieldStructure = true;
                startAction();
            }
        });
        parameters.get(COMPONENT).addChangeListener((ChangeEvent e) -> {
                newOutFieldStructure = true;
                startAction();
        });
        SwingInstancer.swingRunAndWait(() -> {
            genericGUI = computeUI = new GenericGraph3DGUI();
            computeUI.setParameters(parameters);
            ui.addComputeGUI(computeUI);
            setPanel(ui);
        });
    }

    @Override
    protected void updateCoords()
    {
        updateScale();

        int l = 0;
        if (stats) {
            for (int i = 0, m = 0; i < inField.getNNodes(); i++, l += 6, m+= 3) {
                float v = scale * (vals[i * vlen] - base);
                for (int j = 0; j < 3; j++) {
                    outCoords[l + j]     = inCoords[m + j];
                    outCoords[l + j + 3] = inCoords[m + j] + v * normals[m + j];
                }
            }
            if (minPos >= 0 && maxPos >= 0) {
                for (int i = 0, m = 0; i < inField.getNNodes(); i++, l += 6, m+= 3) {
                    float u = scale * (vals[i * vlen + minPos] - base);
                    float v = scale * (vals[i * vlen + maxPos] - base);
                    for (int j = 0; j < 3; j++) {
                        outCoords[l + j]     = inCoords[m + j] + u * normals[m + j];
                        outCoords[l + j + 3] = inCoords[m + j] + v * normals[m + j];
                    }
                }
            }
            if (q1Pos >= 0 && q3Pos >= 0) {
                for (int i = 0, m = 0; i < inField.getNNodes(); i++, l += 6, m+= 3) {
                    float u = scale * (vals[i * vlen + q1Pos] - base);
                    float v = scale * (vals[i * vlen + q3Pos] - base);
                    for (int j = 0; j < 3; j++) {
                        outCoords[l + j]     = inCoords[m + j] + u * normals[m + j];
                        outCoords[l + j + 3] = inCoords[m + j] + v * normals[m + j];
                    }
                }
            }
            else if (avgPos >= 0 && sigmaPos >= 0) {
                for (int i = 0, m = 0; i < inField.getNNodes(); i++, l += 6, m+= 3) {
                    float u = scale * (vals[i * vlen + avgPos] - vals[i * vlen + sigmaPos] - base);
                    float v = scale * (vals[i * vlen + avgPos] - vals[i + vlen + sigmaPos] - base);
                    for (int j = 0; j < 3; j++) {
                        outCoords[l + j]     = inCoords[m + j] + u * normals[m + j];
                        outCoords[l + j + 3] = inCoords[m + j] + v * normals[m + j];
                    }
                }
            }
            int centrPos = -1;
            if (medPos >= 0)
                centrPos = medPos;
            else if (avgPos >= 0)
                centrPos = avgPos;
            if (centrPos >= 0)
                for (int i = 0, m = 0; i < inField.getNNodes(); i++, l += 6, m+= 3) {
                    float u = vals[i * vlen + centrPos] - base;
                    float v = sigmaPos >= 0 ?
                                  .05f * vals[i * vlen + sigmaPos]:
                                  q1Pos >= 0 && q3Pos >= 0 ?
                                      .03f * (vals[i * vlen + q3Pos]  - vals[i * vlen + q1Pos]):
                                      .01f * (vals[i * vlen + maxPos] - vals[i * vlen + minPos]);
                    u = scale * (u - v);
                    v = scale * (u + v);
                    for (int j = 0; j < 3; j++) {
                        outCoords[l + j]     = inCoords[m + j] + (u - v) * normals[m + j];
                        outCoords[l + j + 3] = inCoords[m + j] + (u + v) * normals[m + j];
                }
            }
        }
        else
        {
            for (int i = 0, m = 0; i < inField.getNNodes(); i++, l += 6, m+= 3) {
                float v = scale * (vals[i] - base);
                for (int j = 0; j < 3; j++) {
                    outCoords[l + j]     = inCoords[m + j];
                    outCoords[l + j + 3] = inCoords[m + j] + v * normals[m + j];
                }
            }
        }
        outIrregularField.setCurrentCoords(new FloatLargeArray(outCoords));
    }

    @Override
    protected void updateOutputData()
    {
        outIrregularField.getComponents().clear();
        byte[] dummy = new byte[(int)outIrregularField.getNNodes()];
        for (int i = 0; i < dummy.length; i++)
            dummy[i] = (byte)(i%100);
        outIrregularField.addComponent(DataArray.create(dummy, 1, "dummy"));
    }

    @Override
    protected void createGraph3DData()
    {
        super.createGraph3DData();
        minPos = maxPos = -1;
        avgPos = sigmaPos = -1;
        q1Pos = medPos = q3Pos = -1;
        vlen = plotDataArray.getVectorLength();
        if (vlen > 1  &&
            plotDataArray.getUserData()!= null &&
            plotDataArray.getUserData().length > 2 &&
            plotDataArray.getUserData()[0].startsWith("statistics")) {
            String[] uData = plotDataArray.getUserData();
            for (int i = 1; i < uData.length; i++)
                switch (uData[i]) {
                    case "min":
                        minPos   = i - 1;
                        break;
                    case "max":
                        maxPos   = i - 1;
                        break;
                    case "avg":
                        avgPos   = i - 1;
                        break;
                    case "sigma":
                        sigmaPos = i - 1;
                        break;
                    case "q1":
                        q1Pos    = i - 1;
                        break;
                    case "med":
                        medPos   = i - 1;
                        break;
                    case "q3":
                        q3Pos    = i - 1;
                        break;
                }
            vals = plotDataArray.getRawFloatArray().getData();
            stats = true;
        }
        else {
            vals = vlen == 1 ?
                   plotDataArray.getRawFloatArray().getData() :
                   plotDataArray.getVectorNorms().getData();
            stats = false;
        }
    }

    void updateCells()
    {
        int nCells = (int)inField.getNNodes();
        int[] baseCells = new int[2 * nCells];
        for (int i = 0; i < baseCells.length; i++)
            baseCells[i] = i;
        CellSet base = new CellSet("base");
        CellArray baseSeg = new CellArray(CellType.SEGMENT, baseCells, null, null);
        base.addCells(baseSeg);
        outIrregularField.addCellSet(base);
        int offset = 2 * nCells;
        if (minPos >= 0 && maxPos >= 0) {
            int[] minMaxCells = new int[2 * nCells];
            for (int i = 0; i < baseCells.length; i++)
                minMaxCells[i] = offset + i;
            CellSet minMax = new CellSet("minMax");
            CellArray minMaxSeg = new CellArray(CellType.SEGMENT, minMaxCells, null, null);
            minMax.addCells(minMaxSeg);
            outIrregularField.addCellSet(minMax);
            offset += 2 * nCells;
        }
        if (avgPos >= 0 && sigmaPos >= 0 || q1Pos >= 0 && q3Pos >= 0){
            int[] centralCells = new int[2 * nCells];
            for (int i = 0; i < baseCells.length; i++)
                centralCells[i] = offset + i;
            CellSet central = new CellSet("central");
            CellArray centralSeg = new CellArray(CellType.SEGMENT, centralCells, null, null);
            central.addCells(centralSeg);
            outIrregularField.addCellSet(central);
            offset += 2 * nCells;
        }
        if (avgPos >= 0 || medPos >= 0){
            int[] centreCells = new int[4 * nCells];
            for (int i = 0; i < baseCells.length; i++)
                centreCells[i] = offset + i;
            CellSet centre = new CellSet("centre");
            CellArray centreSeg = new CellArray(CellType.SEGMENT, centreCells, null, null);
            centre.addCells(centreSeg);
            outIrregularField.addCellSet(centre);
            offset += 4 * nCells;
        }

    }

    @Override
    public void createOutField()
    {
        updateInputCoords();
        createGraph3DData();
        int nSeg = 1;
        if (minPos >= 0 && maxPos >= 0)
            nSeg += 1;
        if (avgPos >= 0 && sigmaPos >= 0 || q1Pos >= 0 && q3Pos >= 0)
            nSeg += 1;
        if (avgPos >= 0 || medPos >= 0)
            nSeg += 2;
        outIrregularField = new IrregularField(2 * nSeg * (int)inField.getNNodes());
//        if (inField.hasMask()) {
//            LogicLargeArray outMask = new LogicLargeArray(8 * (int) regularInField.getNNodes());
//            for (long i = 0, l = 0; i < regularInField.getNNodes(); i++)
//                for (int j = 0; j < 8; j++, l++)
//                    outMask.setBoolean(l, inField.getCurrentMask().getBoolean(i));
//            outIrregularField.setCurrentMask(outMask);
//        }
        outCoords = new float[3 * (int) outIrregularField.getNNodes()];
        updateCoords();
        outIrregularField.setCurrentCoords(new FloatLargeArray(outCoords));
        updateCells();
        outField = outIrregularField;
    }

    @Override
    protected void updateRenderingParams()
    {
        for (PresentationParams lineParams : presentationParams.getChildrenParams()) {
            String objectName = lineParams.getName();
            switch (objectName) {
                case "minMax":
                    lineParams.getRenderingParams().setLineThickness(20);
                    break;
                case "central":
                    lineParams.getRenderingParams().setLineThickness(8);
                    break;
                case "centre":
                    lineParams.getRenderingParams().setLineThickness(3);
                    break;
            }
        }
    }

    @Override
    public void onActive()
    {
        super.onActive();
        if (outField == null) {
            setOutputValue("irregularGraphField", null);
            setOutputValue("regularGraphField", null);
            return;
        }
        else {
            setOutputValue("irregularGraphField", new VNIrregularField((IrregularField)outField));
            setOutputValue("regularGraphField", null);
        }
    }

}
