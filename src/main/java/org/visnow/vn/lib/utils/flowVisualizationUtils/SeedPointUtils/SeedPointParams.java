
//<editor-fold defaultstate="collapsed" desc=" license ">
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
//</editor-fold>


package org.visnow.vn.lib.utils.flowVisualizationUtils.SeedPointUtils;


import java.util.EnumSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.FieldSchema;
import org.visnow.jscic.RegularFieldSchema;
import org.visnow.vn.engine.utils.StringUpdatable;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;
import org.visnow.vn.lib.gui.FieldBasedUI.IndexSliceUI.IndexSliceParams;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class SeedPointParams implements StringUpdatable
{

    public enum SelectedFieldType {NULL, FIELD, REGULAR_FIELD};

    public enum SeedPointsSelection {INDEX_BOX, 
                                     PLANE_SLICE, 
                                     LINE_SLICE,
                                     LINEAR_SLICE,
                                     GEOM_BOX,
                                     PLANAR_SLICE,
                                     AUX_FIELD,
                                     POINT,
                                     NULL};

    public static final int PREFERRED_NUMBER_OF_START_POINTS = 100;

    public static final String SOURCE         = "source";
    public static final String DOWNSIZE       = "downsize";
    public static final String TYPE           = "type";
    public static final String TRUE_DIM       = "true dim";
    public static final String COORDS         = "coords";
    public static final String PICKED_NODE    = "picked node";
    public static final String PREFERRED_SIZE = "preferred size";
    
    SeedPointsGUI gui = new SeedPointsGUI();
    SeedPoints core   = null;
    
    protected boolean active = false;

    FieldSchema inputFieldSchema = null;
    FieldSchema auxFieldSchema = null;
    boolean auxSourceActive = false;
    SeedPointsSelection selectionType = SeedPointsSelection.INDEX_BOX;
    SelectedFieldType selectedFieldType = SelectedFieldType.NULL;
    int selectedFieldTrueDim            = -1;
    int[]   inputDims,     auxDims,   selDims,   rawSeedDims;
    long  inputNNodes,   auxNNodes, selNNodes, rawSeedNNodes;
    int inputTrueNSpace;
    PlanarSliceParams planarSliceParams;
    LinearProbeParams linearProbeParams;
    IndexSliceParams  indexSliceParams = new IndexSliceParams();
    DownsizeParams    downsizeParams   = new DownsizeParams(1, 10000, 100, true);
    
    EnumSet<SeedPointsSelection> allowedSelections = EnumSet.of (SeedPointsSelection.INDEX_BOX, SeedPointsSelection.POINT);

    public  IndexSliceParams.Type getIndexedType()
    {
        if (selectedFieldTrueDim < 0)
            return IndexSliceParams.Type.UNDEFINED;
        switch (selectionType) {
        case INDEX_BOX:
            return IndexSliceParams.Type.WHOLE;
        case PLANE_SLICE:
            return IndexSliceParams.Type.PLANE;
        case LINE_SLICE:
            return IndexSliceParams.Type.LINE;
        case POINT:
            return IndexSliceParams.Type.POINT;
        }
        return IndexSliceParams.Type.UNDEFINED;
    }

    public SeedPointParams()
    {
        gui.setSeedParams(this);
    }

    private void updateCrdsParams()
    {
        float[] crds = new float[selDims.length];
        float[] lcrds = new float[selDims.length];
        for (int i = 0; i < selDims.length; i++)
            lcrds[i] = crds[i] = .5f * selDims[i];
        updateSelectionParams();
        if (gui != null)
            gui.updateFromParams();
    }

    public void setInputField(Field field)
    {
        active = false;
        inputFieldSchema = field.getSchema();
        inputNNodes = field.getNNodes();
        inputTrueNSpace = field.getTrueNSpace();
        if (inputFieldSchema == null) {
            selectedFieldType = SelectedFieldType.NULL;
            selectedFieldTrueDim = -1;
            return;
        }
        if (inputFieldSchema instanceof RegularFieldSchema) {
            long[] lDims = ((RegularFieldSchema)inputFieldSchema).getDims();
            inputDims = new int[lDims.length];
            for (int i = 0; i < lDims.length; i++)
                inputDims[i] = (int)lDims[i];
            switch (inputTrueNSpace) {
            case 3:
                allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX,  
                                    SeedPointsSelection.PLANE_SLICE, SeedPointsSelection.LINE_SLICE,
                                    SeedPointsSelection.POINT,
                                    SeedPointsSelection.GEOM_BOX,
                                    SeedPointsSelection.PLANAR_SLICE, SeedPointsSelection.LINEAR_SLICE);
                break;
            case 2:
                allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX, SeedPointsSelection.LINE_SLICE,
                                    SeedPointsSelection.POINT, SeedPointsSelection.LINEAR_SLICE,
                                    SeedPointsSelection.GEOM_BOX);
                break;
            case 1:
                allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX, SeedPointsSelection.POINT,
                                    SeedPointsSelection.GEOM_BOX);
                break;
            case -1:
                switch (inputDims.length) {
                case 3:
                    allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX,
                                    SeedPointsSelection.PLANE_SLICE, SeedPointsSelection.LINE_SLICE,
                                    SeedPointsSelection.POINT,
                                    SeedPointsSelection.PLANAR_SLICE, SeedPointsSelection.LINEAR_SLICE,
                                    SeedPointsSelection.GEOM_BOX);
                    break;
                case 2:
                    allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX, SeedPointsSelection.LINE_SLICE,
                                    SeedPointsSelection.POINT,
                                    SeedPointsSelection.GEOM_BOX);
                    break;
                case 1:
                    allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX, SeedPointsSelection.POINT,
                                    SeedPointsSelection.GEOM_BOX);
                    break;
                } 
            }
            indexSliceParams.setFieldSchema((RegularFieldSchema)inputFieldSchema);
        }
        else {
            inputDims = null;
            switch (inputTrueNSpace) {
            case 3:
                allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX,        SeedPointsSelection.POINT,
                                    SeedPointsSelection.PLANAR_SLICE, SeedPointsSelection.LINEAR_SLICE,
                                    SeedPointsSelection.GEOM_BOX);
                break;
            case 2:
                allowedSelections = 
                        EnumSet.of (SeedPointsSelection.INDEX_BOX,
                                    SeedPointsSelection.POINT, SeedPointsSelection.LINEAR_SLICE,
                                    SeedPointsSelection.GEOM_BOX);
                break;
            case 1:
                allowedSelections = 
                        EnumSet.of (SeedPointsSelection.GEOM_BOX, SeedPointsSelection.POINT);
                break;
            case -1:
                allowedSelections = EnumSet.noneOf(SeedPointsSelection.class);
                break;
            }
        }
        if (gui != null)
            gui.updateFromParams();
        active = true;
    }

    public void setAuxSourceActive(boolean auxSourceActive) {
        this.auxSourceActive = auxSourceActive;
        
        if (auxSourceActive)
            selectedFieldType = SelectedFieldType.NULL;
        else
            selectedFieldType = inputFieldSchema instanceof RegularFieldSchema ? 
                                SelectedFieldType.REGULAR_FIELD : 
                                SelectedFieldType.FIELD;
    }

    public void setSelectionType(SeedPointsSelection selectionType) {
        this.selectionType = selectionType;
        switch (selectionType) {
        case INDEX_BOX:
            indexSliceParams.setType(IndexSliceParams.Type.WHOLE, false);
            break;
        case PLANE_SLICE:
            indexSliceParams.setType(IndexSliceParams.Type.PLANE, false);
            break;
        case LINE_SLICE:
            indexSliceParams.setType(IndexSliceParams.Type.LINE, false);
            break;
        case POINT:
            indexSliceParams.setType(IndexSliceParams.Type.POINT, false);
            break;
        }
        gui.updateUI();
        core.updateSelection();
    }
    
    void setSeedPointsType(SeedPointsSelection type)
    {
        if (allowedSelections.contains(type)) {
            selectionType = type;
//            if (gui != null)
//                gui.selectorPanelUpdate();
        }
    }

    public void setAuxField(Field field)
    {
        active = false;
        if (field == null) {
            auxFieldSchema = null;
            auxSourceActive = false;
            auxNNodes = 0;
        }
        else {
            auxFieldSchema = field.getSchema();
            auxNNodes = field.getNNodes();
            allowedSelections.add(SeedPointsSelection.AUX_FIELD);
            auxSourceActive = true;
        }
        if (gui != null)
            gui.updateFromParams();
        active = true;
    }

    protected void updateSelectionParams() {
        if (selectedFieldType == SelectedFieldType.REGULAR_FIELD) {
            if (selectionType == SeedPointsSelection.PLANE_SLICE && selDims.length < 3)
                selectionType = SeedPointsSelection.INDEX_BOX;
            if (selectionType == SeedPointsSelection.LINE_SLICE && selDims.length < 2)
                selectionType = SeedPointsSelection.INDEX_BOX;
        }
        else if (selectedFieldType == SelectedFieldType.FIELD) {
            if (selectionType != SeedPointsSelection.POINT)
                selectionType = SeedPointsSelection.INDEX_BOX;
        }
        updateRawSet();
    }

    protected void updateRawSet()
    {
        switch (selectionType) {
        case AUX_FIELD:
            rawSeedDims   = selDims   = auxDims;
            rawSeedNNodes = selNNodes = auxNNodes;
            break;
        case INDEX_BOX:
            rawSeedDims = selDims;
            rawSeedNNodes = selNNodes;
            break;
        case PLANE_SLICE:
            rawSeedDims = new int[2];
            rawSeedNNodes = 1;
            for (int i = 0, j = 0; i < 3; i++)
                if (!indexSliceParams.getFixed()[i]) {
                    rawSeedDims[j] = selDims[i];
                    rawSeedNNodes *= selDims[i];
                    j += 1;
                }
            break;
        case LINE_SLICE:
            rawSeedDims = new int[1];
            for (int i = 0, j = 0; i < 3; i++)
                if (!indexSliceParams.getFixed()[i]){
                    rawSeedDims[j] = selDims[i];
                    rawSeedNNodes *= selDims[i];
                    j += 1;
                }
            break;
        case POINT:
            rawSeedDims = null;
            rawSeedNNodes = 1;
        }
        initDownsize();
    }

    void initDownsize()
    {
        downsizeParams.setFieldData(rawSeedNNodes, rawSeedDims);
    }

    public DownsizeParams getDownsizeParams()
    {
        return downsizeParams;
    }

    public IndexSliceParams getIndexSliceParams()
    {
        return indexSliceParams;
    }

    public boolean isAuxField()
    {
        return auxFieldSchema != null;
    }
    
    public void setCore(SeedPoints core)
    {
        this.core = core;
    }

    public void setGui(SeedPointsGUI gui) {
        this.gui = gui;
    }

    
    @Override
    public String toString()
    {
        StringBuilder strB = new StringBuilder();
        return strB.toString();
    }

    @Override
    public void updateFromString(String s) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }

}
