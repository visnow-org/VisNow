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

package pl.edu.icm.visnow.lib.basic.mappers.Graph;

import pl.edu.icm.visnow.lib.utils.graphing.DisplayedData;
import pl.edu.icm.visnow.lib.utils.graphing.Params;
import java.awt.Color;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.VisualizationModule;
import pl.edu.icm.visnow.lib.types.VNGeometryObject;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.events.ColorEvent;
import pl.edu.icm.visnow.geometries.events.ColorListener;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.PickEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.pick.PickListener;

/**
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class GraphObject extends VisualizationModule

{
    protected pl.edu.icm.visnow.lib.utils.graphing.GraphWorld graphWorld;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI ui = null;
    protected Params params;
    
    protected RegularField inField = null;
    protected int dim;
    
    protected DataArray argData;
    
    protected int nComps;
    protected boolean fromInput = true;
    protected boolean fromParams = false;
    protected String[] axDesc = null;
    protected int fontHeight = 15;
    protected Color backgroundColor = Color.BLACK;
    protected String longestCmpName = "";
    
    protected PickListener pickListener = new PickListener(){
        @Override
        public void pickChanged(PickEvent e)
        {
            if (params.updateOrigin()) {
                graphWorld.setOrigShift(e.getScreenPickCoordinates()[0], 
                                        e.getScreenPickCoordinates()[1]);
                outObj.clearGeometries2D();
                outObj.getRenderingWindow().refresh();
//                ui.clearBottomLeftButton();
            }
            if (params.updateTop()) {
                graphWorld.setOrigShift(e.getScreenPickCoordinates()[0], 
                                        e.getScreenPickCoordinates()[1]);
                outObj.clearGeometries2D();
                outObj.getRenderingWindow().refresh();
                ui.clearTopRightButton();
            }
        }
    };

    public GraphObject()
    {
        parameters = params = new Params();
        graphWorld = new pl.edu.icm.visnow.lib.utils.graphing.GraphWorld(params);
        params.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (inField == null || dim <= 0)
                    return;
                switch (name) {
                case Params.ARGUMENT:
                    updateDisplayedArguments();
                    break;
                case Params.DATA:
                    updateDisplayedValues();
                    break;
                default:
                }
                outObj.clearGeometries2D();
                if (outObj.getRenderingWindow() != null) 
                    outObj.getRenderingWindow().refresh();
            }
        });
        
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                ui = new GUI();
                ui.setParams(params);
                setPanel(ui);
            }
        });
    }
    
    @Override
    public ColorListener getBackgroundColorListener()
    {
        return new ColorListener() {

            @Override
            public void colorChoosen(ColorEvent e) {
                backgroundColor = e.getSelectedColor();
            outObj.clearGeometries2D();
            if (outObj.getRenderingWindow() != null) 
                outObj.getRenderingWindow().refresh();
            }
        };
    }
    
    protected void updateDisplayedArguments()
    {
        float[] inCoords;
        float physXMin, physXMax;
        float xMin, xMax, d;
        if (inField == null || dim <= 0)
            return;
        float[] args = new float[dim];
        switch (params.getArgument()) {
        case "index":
            for (int i = 0; i < dim; i++) 
                args[i] = i;
            break;
        case "x":
            if (inField.hasCoords())
                inCoords = inField.getCoords(0).getData();
            else
                inCoords = inField.getCoordsFromAffine().getData();
            for (int i = 0; i < dim; i++) 
                args[i] = inCoords[3 * i];
            break;
        case "y":
            if (inField.hasCoords())
                inCoords = inField.getCoords(0).getData();
            else
                inCoords = inField.getCoordsFromAffine().getData();
            for (int i = 0; i < dim; i++) 
                args[i] = inCoords[3 * i + 1];
            break;
        case "z":
            if (inField.hasCoords())
                inCoords = inField.getCoords(0).getData();
            else
                inCoords = inField.getCoordsFromAffine().getData();
            for (int i = 0; i < dim; i++) 
                args[i] = inCoords[3 * i + 2];
            break;
        default:
            argData = inField.getComponent(params.getArgument());
            if (argData == null || !argData.isNumeric() || argData.getVectorLength() != 1)
                return;
            physXMin = (float)argData.getPreferredPhysMinValue();
            physXMax = (float)argData.getPreferredPhysMaxValue();
            xMin = (float)argData.getPreferredMinValue();
            xMax = (float)argData.getPreferredMaxValue();
            d = 1;
            if (xMax > xMin)
                d = (physXMax - physXMin) / (xMax - xMin);
            for (int i = 0; i < dim; i++) 
                args[i] = physXMin + d * (argData.getRawArray().getFloat(i) - xMin);
        }
        physXMin = physXMax = args[0];
        for (int i = 1; i < args.length; i++) {
            if (physXMax < args[i])
                physXMax = args[i];
            if (physXMin > args[i])
                physXMin = args[i];
        }
        graphWorld.setArgName(params.getArgument());
        graphWorld.setArgs(args);
        graphWorld.setPhysXExtents(physXMin, physXMax);
    }

    protected void updateDisplayedValues()
    {
        float yMin, yMax, d;
        float physYMin = Float.MAX_VALUE;
        float physYMax = -Float.MAX_VALUE;
        int maxCmpNameLen = 0;
        DisplayedData[] displayedData = params.getDisplayedData();
        int nData = 0;
        for (DisplayedData displayedData1 : displayedData)
            if (displayedData1.isDisplayed())
                nData += 1; 
        float[][] values = new float[nData][dim];
        float[] physMins = new float[nData];
        float[] physMaxs = new float[nData];
        String[] valueNames = new String[nData];
        Color[] graphColors = new Color[nData];
        for (int i = 0, j = 0; i < displayedData.length; i++) 
            if (displayedData[i].isDisplayed()) {
                
                argData = inField.getComponent(displayedData[i].getIndex());
                if (maxCmpNameLen < argData.getName().length()) {
                    maxCmpNameLen = argData.getName().length();
                    longestCmpName  = argData.getName();
                }
                graphColors[j] = displayedData[i].getColor();
                valueNames[j] = argData.getName();
                physMins[j] = (float)argData.getPreferredPhysMinValue();
                physMaxs[j] = (float)argData.getPreferredPhysMaxValue();
                yMin = (float)argData.getPreferredMinValue();
                yMax = (float)argData.getPreferredMaxValue();
                d = 1;
                if (yMax > yMin)
                    d = (physMaxs[j] - physMins[j]) / (yMax - yMin);
                if (argData.getVectorLength() == 1)
                    for (int k = 0; k < dim; k++) 
                        values[j][k] = physMins[j] + d * (argData.getRawArray().getFloat(k) - yMin);
                else
                    for (int k = 0; k < dim; k++) 
                        values[j][k] = physMins[j] + d * (argData.getVectorNorms().get(k) - yMin);
                if (physMins[j] < physYMin)
                    physYMin = physMins[j];
                if (physMaxs[j] > physYMax)
                    physYMax = physMaxs[j];
                j += 1;
            }
        graphWorld.setValues(values);
        graphWorld.setValueNames(valueNames);
        graphWorld.setPhysYExtents(physYMin, physYMax);
        graphWorld.setGraphColors(graphColors);
        outObj.clearGeometries2D();
        if (outObj.getRenderingWindow() != null)
            outObj.getRenderingWindow().refresh();
    }

    @Override
    public void onInitFinishedLocal()
    {
        outObj = graphWorld;
        outObj.addPickListener(pickListener);
        setOutputValue("outObj", new VNGeometryObject(outObj));
    }

    @Override
    public void onActive()
    {
        if (!fromParams) {
            fromInput = true;
            RegularField in;
            if (getInputFirstValue("inField") == null)
                return;
            in = ((VNRegularField) getInputFirstValue("inField")).getField();
            if (in == null || in.getDims() == null || in.getDims().length != 1)
                return;
            boolean updateUI = inField == null || !in.isDataCompatibleWith(inField);
            inField = in;
            dim = inField.getDims()[0];
            if (updateUI)
                ui.setInField(inField);
            fromInput = false;
        }
        fromParams = false;
        updateDisplayedArguments();
        updateDisplayedValues();
    }
}
