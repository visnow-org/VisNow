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


package pl.edu.icm.visnow.lib.utils.flowVisualizationUtils;


import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.lib.gui.FieldBasedUI.SubsetGUI.SubsetParams;
import static pl.edu.icm.visnow.lib.gui.FieldBasedUI.SubsetGUI.SubsetParams.*;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class SeedPointParams extends Parameters 
{

    public enum SelectedFieldType {NULL, FIELD, REGULAR_FIELD};
    public enum SeedPointsSelection {WHOLE, 
                                     PLANE_SLICE, LINE_SLICE, 
                                     POINT, 
                                     LINEAR_SLICE,
                                     PLANAR_SLICE};

    public static final int PREFERRED_NUMBER_OF_START_POINTS = 100;
    
    public static final String SOURCE         = "source";
    public static final String DOWNSIZE       = "downsize";
    public static final String TYPE           = "type";
    public static final String TRUE_DIM       = "true dim";
    public static final String AXIS           = "axis";
    public static final String SLICE          = "slice";
    public static final String LINE_AXIS      = "line axis";
    public static final String COORDS         = "coords";
    public static final String LINE_COORDS    = "line coords";
    public static final String PICKED_NODE    = "picked node";
    public static final String PREFERRED_SIZE = "preferred size";
    
    protected static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Boolean>(SOURCE,           ParameterType.dependent, true),
        new ParameterEgg<SeedPointsSelection>(TYPE, ParameterType.dependent, SeedPointsSelection.WHOLE),
        new ParameterEgg<Integer>(AXIS,             ParameterType.independent, 0),
        new ParameterEgg<Integer>(TRUE_DIM,         ParameterType.independent, 3),
        new ParameterEgg<Float>(SLICE,              ParameterType.independent, 0.f),
        new ParameterEgg<Integer>(LINE_AXIS,        ParameterType.independent, 0),
        new ParameterEgg<Integer>(PICKED_NODE,      ParameterType.independent, -1),
        new ParameterEgg<Integer>(PREFERRED_SIZE,   ParameterType.independent, PREFERRED_NUMBER_OF_START_POINTS),
        new ParameterEgg<float[]>(COORDS,           ParameterType.dependent, new float[] {0, 0, 0}),
        new ParameterEgg<float[]>(LINE_COORDS,      ParameterType.dependent, new float[] {0, 0, 0})};
    
    protected Field inputField = null;
    protected Field auxField = null;
    protected SelectedFieldType selectedFieldType = SelectedFieldType.NULL;
    protected int selectedFieldTrueDim            = -1;
    protected int[] inputDims;
    protected int[] auxDims;
    protected int[] selDims;
    protected int[] rawSeedDims;
    protected long inputNNodes, auxNNodes, selNNodes, rawSeedNNodes;
    protected Field seedField = null;
    protected SubsetParams subsetParams = new SubsetParams(1, 10000, 100, true);
    protected SeedPointsGUI gui = null;
    
    public SeedPointParams()
    {
        super(eggs);
        setValue(COORDS, new float[]{0, 0, 0});
        setValue(LINE_COORDS, new float[]{0, 0, 0});
        subsetParams.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                switch (name) {
                case SUBSET_SIZE:
                    setPreferredSize(subsetParams.getSubsetSize());
                }
            }
        });
    }
    
    private void updateCrdsParams()
    {
        float[] crds = new float[selDims.length];
        float[] lcrds = new float[selDims.length];
        for (int i = 0; i < selDims.length; i++) 
            lcrds[i] = crds[i] = .5f * selDims[i];
        setParameterActive(false);
        setValue(COORDS, crds);
        setValue(LINE_COORDS, lcrds);
        updateSelectionParams();
        if (gui != null)
            gui.updateFromParams();
        setParameterActive(true);
    }
    
    public void setInputField(Field field)
    {
        active = false;
        parameterActive = false;
        inputField = field;
        if (inputField == null) {
            selectedFieldType = SelectedFieldType.NULL;
            selectedFieldTrueDim = -1;
            return;
        }
        if (inputField instanceof RegularField)
            inputDims = ((RegularField)inputField).getDims();
        else
            inputDims = null;
        inputNNodes = inputField.getNNodes();
        if (field !=null && (fromInputField() || auxField == null)) {
            setFromInputField(true);
            selectedFieldType = inputDims == null ? SelectedFieldType.FIELD : SelectedFieldType.REGULAR_FIELD;
            selectedFieldTrueDim = inputField.getTrueNSpace();
            setValue(TRUE_DIM, selectedFieldTrueDim);
            selNNodes = inputNNodes;
            if (inputField instanceof RegularField) {
                selDims   = inputDims;
                updateCrdsParams();
            }
            else
                updateSelectionParams();
        }
        active = true;
        parameterActive = true;
    }
    
    public void setAuxField(Field field)
    {
        active = false;
        auxField = field;
        if (auxField == null) {
            if (inputField == null) {
                selectedFieldType = SelectedFieldType.NULL;
                selectedFieldTrueDim = -1;
                return;
            }
            setFromInputField(true);
            selectedFieldType = inputDims == null ? SelectedFieldType.FIELD : SelectedFieldType.REGULAR_FIELD;
            selectedFieldTrueDim = inputField.getTrueNSpace();
            setValue(TRUE_DIM, selectedFieldTrueDim);
            selNNodes = inputNNodes;
            if (inputField instanceof RegularField) {
                selDims   = inputDims;
                updateCrdsParams();
            }
            else
                updateSelectionParams();
        }
        else {
            if (auxField instanceof RegularField)
                auxDims = ((RegularField)auxField).getDims();
            else
                auxDims = null;
            auxNNodes = auxField.getNNodes();
            if (auxField instanceof RegularField)
                auxDims = ((RegularField)auxField).getDims();
            else
                auxDims = null;
            auxNNodes = auxField.getNNodes();
            if (field !=null && !fromInputField())  {
                selectedFieldType = selDims == null ? SelectedFieldType.FIELD : SelectedFieldType.REGULAR_FIELD;
                selectedFieldTrueDim = auxField.getTrueNSpace();
                setValue(TRUE_DIM, selectedFieldTrueDim);
                selNNodes = auxNNodes;
                if (auxField instanceof RegularField) {
                    selDims   = auxDims;
                    updateCrdsParams();
                }
                else
                    updateSelectionParams();
            }
        }
        if (gui != null)
            gui.updateFromParams();
        active = true;
    }
    
    protected void updateSelectionParams() {
        if (selectedFieldType == SelectedFieldType.REGULAR_FIELD) {
            if (getSelectionType() == SeedPointsSelection.PLANE_SLICE && selDims.length < 3)
                setSeedPointsType(SeedPointsSelection.WHOLE);
            if (getSelectionType() == SeedPointsSelection.LINE_SLICE && selDims.length < 2)
                setSeedPointsType(SeedPointsSelection.WHOLE);
            setLineAxis(Math.min(getLineAxis(), selDims.length - 1));
            for (int i = 0; i < selDims.length; i++) {
                getCoords()[i] = Math.min(getCoords()[i], selDims[i] - 1);
                getLineCoords()[i] = Math.min(getLineCoords()[i], selDims[i] - 1);
            }
        }
        else if (selectedFieldType == SelectedFieldType.FIELD) {
            if (getSelectionType() != SeedPointsSelection.POINT)
                setSeedPointsType(SeedPointsSelection.WHOLE);
        }
        updateRawSet();
        fireParameterChanged(DOWNSIZE);
    }
    
    protected void updateRawSet()
    {
        
        switch (getSelectionType()) {
        case WHOLE:
            rawSeedDims = selDims;
            rawSeedNNodes = selNNodes;
            break;
        case PLANE_SLICE:
            rawSeedDims = new int[2];
            rawSeedNNodes = 1;
            for (int i = 0, j = 0; i < 3; i++) 
                if (i != getAxis()) {
                    rawSeedDims[j] = selDims[i];
                    rawSeedNNodes *= selDims[i];
                    j += 1;
                }
            break;
        case LINE_SLICE:
            rawSeedDims = new int[] {selDims[getLineAxis()]};
            rawSeedNNodes = selDims[getLineAxis()];
            break;
        case POINT:
            rawSeedDims = null;
            rawSeedNNodes = 1;
        }
        initDownsize();
    }
    
    private void initDownsize()
    {
        subsetParams.setFieldData(rawSeedNNodes, rawSeedDims);
        if (gui != null)
            gui.updateFromParams();
    }

    public SubsetParams getSubsetParams()
    {
        return subsetParams;
    }
    
    public boolean isAuxField()
    {
        return auxField != null;
    }
    
    public void setPick(int pickCoords)
    {
        if (pickCoords == -1 || !(seedField instanceof RegularField))
            return;
        active = false;
        int[] dims = ((RegularField)seedField).getDims();
        float[] coords = new float[] {pickCoords % dims[0], pickCoords / dims[0]};setParameterActive(false);
        if (dims.length == 2) {
            setValue(TYPE, SeedPointsSelection.POINT);
            float[] crds = getCoords();
            System.arraycopy(coords, 0, crds, 0, coords.length);
            setValue(COORDS, crds);
        }
        else {
            setValue(TYPE, SeedPointsSelection.LINE_SLICE);
            setValue(LINE_AXIS, 2);
            float[] crds = getLineCoords();
            System.arraycopy(coords, 0, crds, 0, coords.length);
            setValue(LINE_COORDS, crds);
        }
        updateRawSet();
        if (gui != null)
            gui.updateFromParams();
        active = true;
    }
    
    /**
     * indicates if seed points are defined by the input field or auxiliary
     * field
     *
     * @return true if seed points are defined by the input field, false if by
     * auxiliary field
     */
    public boolean fromInputField()
    {
        return seedField == inputField;
    }

    /**
     * sets seed points source
     *
     * @param val true if seed points are defined by the input field, false if
     * by auxiliary field
     */
    public void setFromInputField(boolean val)
    {
        active = false;
        parameterActive = false;
        boolean oldVal = (Boolean)getValue(SOURCE);
        boolean newVal = val || auxField == null;
        setValue(SOURCE, newVal);
        seedField = val || auxField == null ? inputField : auxField;
        if (oldVal != newVal)
            setValue(TYPE, SeedPointsSelection.WHOLE);
        selNNodes = seedField.getNNodes();
        selectedFieldTrueDim = seedField.getTrueNSpace();
        setValue(TRUE_DIM, selectedFieldTrueDim);
        selDims = (seedField instanceof RegularField) ? ((RegularField)seedField).getDims() : null;
        updateRawSet();
        active = true;
        parameterActive = true;
        fireStateChanged();
    }
    
    public int seedFieldType()
    {
        if (seedField != null && seedField instanceof RegularField)
            return ((RegularField)seedField).getDimNum();
        else if (seedField == null)
            return -1;
        else
            return 0;
    }
    
    public int[] seedFieldDims()
    {
        if (seedField != null && seedField instanceof RegularField)
            return ((RegularField)seedField).getDims();
        return null;
    }

    /**
     * defines seed points sampling: WHOLE for whole field, PLANE_SLICE,
     * LINE_SLICE, POINT if corresponding subsamples are requested
     *
     * @return enum item indicating requested sampling
     */
    public SeedPointsSelection getSelectionType()
    {
        return (SeedPointsSelection)getValue(TYPE);
    }
    
    /**
     * sets seed points sampling: WHOLE for whole field, PLANE_SLICE,
     * LINE_SLICE, POINT if corresponding subsamples are requested
     *
     * @param type requested sampling type
     */
    public void setSeedPointsType(SeedPointsSelection type)
    {
        boolean oldActive = active;
        parameterActive = false;
        active = false;
        if (seedField == null || 
            seedField instanceof IrregularField && 
            type != SeedPointsSelection.WHOLE && 
            type != SeedPointsSelection.LINEAR_SLICE && 
            type != SeedPointsSelection.PLANAR_SLICE && 
            type != SeedPointsSelection.POINT) {
            active = oldActive;
            return;
        }
        setValue(TYPE, type);
        updateRawSet();
        active = oldActive;
        parameterActive = true;
        fireParameterChanged(TYPE);
    }
    
    /**
     * axis perpendicular to planar slice in 3D case
     * @return axis (0, 1 or 2)
     */
    public int getAxis()
    {
        return (Integer)getValue(AXIS);
    }
    
    /**
     * axis perpendicular to planar slice in 3D case
     * @param val slice defining axis (0, 1 or 2)
     */
    public void setAxis(int val)
    {
        boolean oldActive = active;
        active = false;
        setValue(AXIS, val);
        initDownsize();
        active = oldActive;
        fireParameterChanged(AXIS);
    }
    
    /** 
     * slice index 
     * @return slice index (from the range 0..dim(axis))
     */
    public float getSlice()
    {
        return (Float)getValue(SLICE);
    }
    
    /** 
     * slice index 
     * @param val slice index (from the range 0..dim(axis))
     */
    public void setSlice(float val)
    {
        setValue(SLICE, val);
    }
    
    /**
     * preferred number of seed points (default 100)
     * @return preferred number of seed points
     */
    public int getPreferredSize()
    {
        return (Integer)getValue(PREFERRED_SIZE);
    }
    
    /**
     * set preferred number of seed points (default 100)
     * @param val preferred number of seed points
     */
    public void setPreferredSize(int val)
    {
        setValue(PREFERRED_SIZE, val);
    }
    
    
    /**
     * set preferred number of seed points (default 100)
     * @param val preferred number of seed points
     * @param min minimum allowed number of seed points
     * @param max maximum allowed number of seed points
     */
    public void setPreferredSizes(int min, int max, int val)
    {
        boolean oldActive = active;
        subsetParams.setSizes(min, max, val);
        initDownsize();
        active = oldActive;
    }
    
    
    
    /**
     * axis defining line slice (in 2D and 3D)
     * @return axis (0, 1 or 2)
     */
    public int getLineAxis()
    {
        return (Integer)getValue(LINE_AXIS);
    }
    
    /**
     * axis defining line slice (in 2D and 3D)
     * @param val axis (0, 1 or 2)
     */
    public void setLineAxis(int val)
    {
        boolean oldActive = active;
        active = false;
        setValue(LINE_AXIS, val);
        initDownsize();
        active = oldActive;
    }

    /**
     * indices of seed point; 
     * @return array indices of seed point
     */
    public float[] getCoords()
    {
        return (float[])getValue(COORDS);
    }

    /**
     * indices of line seed point; the line passing through this point is selected
     * @return array indices of seed point
     */
    public float[] getLineCoords()
    {
        return (float[])getValue(LINE_COORDS);
    }
    
    public void updatePointCoords()
    {
        fireParameterChanged(COORDS);
    }
    
    public void updateLineCoords()
    {
        fireParameterChanged(COORDS);
    }
    
    public void setGui(SeedPointsGUI gui)
    {
        this.gui = gui;
    }

    public Field getInputField()
    {
        return inputField;
    }

    public Field getAuxField()
    {
        return auxField;
    }
    
    public boolean isAdjusting()
    {
        return gui != null && gui.isAdjusting();
    }

}
