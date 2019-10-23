//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.basic.readers.ReadCDM4;

import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.apache.log4j.Logger;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import ucar.nc2.Variable;
import ucar.nc2.NetcdfFile;

/**
 * Module providing an interface to NetCDF/HDF data files.
 * Or, more precisely, files compatible with the Common Data Model version 4
 * (abbreviated CDM4 here). The package is, more or less, an interface to
 * NetCDF-Java library, website
 * {@link http://www.unidata.ucar.edu/software/thredds/current/netcdf-java}.
 * 
 * @author Szymon Jaranowski (s.jaranowski@icm.edu.pl), Warsaw University, ICM
 */
public class ReadCDM4 extends OutFieldVisualizationModule
{
    
    private static final Logger LOGGER = Logger.getLogger(ReadCDM4.class);
    
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI;
    private Params params;

    public ReadCDM4()
    {
        parameters = params = new pl.edu.icm.visnow.lib.basic.readers.ReadCDM4.Params();
        params.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            {
                startAction();
            }
        });

        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new pl.edu.icm.visnow.lib.basic.readers.ReadCDM4.GUI();
                computeUI.setParams(params);
                
                ui.addComputeGUI(computeUI);
                
                setPanel(ui);
            }
        });
    }
    
    /**
     * The method extracts the name of variable from the String containing the
     * variable name along with dimensions.
     * The principle of operation is based on the fact, that NetCDF variable names
     * can't consist of "(" character; see:
     * {@link http://www.unidata.ucar.edu/software/netcdf/docs/netcdf/CDL-Syntax.html}.
     * <p>
     * Citation (as of 20th May 2014), for the record:
     * <i>In CDL, just as for netCDF, the names of dimensions, variables and attributes
     * (and, in netCDF-4 files, groups, user-defined types, compound member names, and
     * enumeration symbols) consist of arbitrary sequences of alphanumeric characters,
     * underscore '_', period '.', plus '+', hyphen '-', or at sign '@', but beginning
     * with a letter or underscore.</i>
     *
     * @param variableName Name of variable (escaped or unescaped, doesn't matter),
     * with dimensions.
     * 
     * @return The name of variable, without any dimension information.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */    
    private static String stripDimension(String variableName)
    {
        return variableName.split("\\(")[0];
    }
    
    private static int[] convertShapeToDims(int[] shape)
    {
        int len = 0;
        for (int i = 0; i < shape.length; ++i)
        {
            if (shape[i] > 1) {
                ++len;
            }
        }
        
        int[] dims = new int[len];
        int j = 0;
        for (int i = 0; i < shape.length; ++i)
        {
            if (shape[i] > 1) {
                dims[j] = shape[i];
                ++j;
            }
        }
        
        /* Also swap the first two spatial dimensions; to conform VisNow
         * way of storing data. */
        if (len > 1) {
            int tmp = dims[len - 2];
            dims[len - 2] = dims[len - 1];
            dims[len - 1] = tmp;
        }

        return dims;
    }
    
    static int[] getVariableShape(String filename, String variableName)
    {
        if (filename == null) {
            return null;
        }
        
        int[] shape = null;
        
        try {
            NetcdfFile dataFile;
            dataFile = NetcdfFile.open(filename, null);
            
            Variable variable = dataFile.findVariable(variableName);
            if (variable == null) {
                LOGGER.error("Could not find the variable \"" + variableName + "\"!");
                return null;
            }

            shape = variable.getShape();
            
            if (dataFile != null) {
                dataFile.close();
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
        
        return shape;
    }
    
    /**
     * The method gives the names of variables stored in given file.
     * These names are escaped, ie. with escape character "\" before some of the
     * special characters, like "." (dot). Most methods assume variable names
     * given to them as arguments are escaped. Example element of the output
     * array may look like this: <tt>MyGroup/MyDatasetVersion1\.2</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * 
     * @return The output array of strings consist of escaped names, without
     * any dimension information.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNames(String filename)
    {
        String[] out = getVariablesNamesAndDimensions(filename);
        
        for (int i = 0; i < out.length; ++i) {
            out[i] = stripDimension(out[i]);
        }

        return out;
    }
    
    /**
     * The method gives the names of variables of certain dimension (given shape),
     * stored in given file.
     * These names are escaped, ie. with escape character "\" before some of the
     * special characters, like "." (dot). Most methods assume variable names
     * given to them as arguments are escaped. Example element of the output
     * array may look like this: <tt>MyGroup/MyDatasetVersion1\.2</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * @param shape Required dimension (shape) of arrays stored in variables,
     * eg. <tt>new int[]{100, 100, 20}</tt>.
     * 
     * @return The output array of strings consist of escaped names, without
     * any dimension information.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNames(String filename, int[] shape)
    {
        String[] out = getVariablesNamesAndDimensions(filename, shape);
        
        for (int i = 0; out.length >= i; ++i) {
            out[i] = stripDimension(out[i]);
        }

        return out;
    }
    
    /**
     * The method gives the unescaped names of variables stored in given file.
     * Unescaped names are stripped from escape characters (which are usually
     * needed, when identifying variable by name - used by most methods), hence
     * more human-readable. Example element of the output array may look like this:
     * <tt>MyGroup/MyDatasetVersion1.2</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * 
     * @return The output array of strings consist of unescaped names, without
     * any dimension information.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNamesUnescaped(String filename)
    {
        String[] out = getVariablesNamesAndDimensionsUnescaped(filename);
        
        for (int i = 0; out.length >= i; ++i) {
            out[i] = stripDimension(out[i]);
        }
        
        return out;
    }
    
    /**
     * The method gives the unescaped names of variables of given dimension (certain
     * shape), stored in given file.
     * Unescaped names are stripped from escape characters (which are usually
     * needed, when identifying variable by name - used by most methods), hence
     * more human-readable. Example element of the output array may look like this:
     * <tt>MyGroup/MyDatasetVersion1.2</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * @param shape Required dimension (shape) of arrays stored in variables,
     * eg. <tt>new int[]{100, 100, 20}</tt>.
     * 
     * @return The output array of strings consist of unescaped names, without
     * any dimension information.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNamesUnescaped(String filename, int[] shape)
    {
        String[] out = getVariablesNamesAndDimensionsUnescaped(filename, shape);
        
        for (int i = 0; out.length >= i; ++i) {
            out[i] = stripDimension(out[i]);
        }
        
        return out;
    }
    
    /**
     * The method gives the names and dimensions of variables stored in given file.
     * The names are escaped, ie. with escape character "\" before some of the
     * special characters, like "." (dot). Most methods assume variable names
     * given to them as arguments are escaped. Example element of the output array
     * may look like this: <tt>MyGroup/MyDatasetVersion1\.2(Nx=100, Ny=100, Nz=20)</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * 
     * @return The output array of strings consist of escaped names and dimensions
     * of variables in file.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNamesAndDimensions(String filename)
    {
        return getVariablesNamesAndDimensions(filename, null);
    }

    /**
     * The method gives the names and dimensions of variables of certain dimension
     * (given shape), stored in given file.
     * The names are escaped, ie. with escape character "\" before some of the
     * special characters, like "." (dot). Most methods assume variable names
     * given to them as arguments are escaped. Example element of the output array
     * may look like this: <tt>MyGroup/MyDatasetVersion1\.2(Nx=100, Ny=100, Nz=20)</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * @param shape Required dimension (shape) of arrays stored in variables,
     * eg. <tt>new int[]{100, 100, 20}</tt>.
     * 
     * @return The output array of strings consist of escaped names and dimensions
     * of variables in file.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNamesAndDimensions(String filename, int[] shape)
    {
        if (filename == null) {
            return null;
        }
        try {
            NetcdfFile dataFile;
            dataFile = NetcdfFile.open(filename, null);

            ArrayList<String> variablesNamesAndDimensions = new ArrayList<String>();
            
            List<Variable> variablesList = dataFile.getVariables();
            
            if (shape != null) {
                for (Variable variable : variablesList) {
                    if (Arrays.equals(variable.getShape(), shape)) {
                        variablesNamesAndDimensions.add(variable.getNameAndDimensions());
                    }
                }
            } else { // FilterVariables
                for (Variable variable : variablesList) {
                    if (variable.getShape().length == 0) {
                        /* Meta-data, probably...? */
                        LOGGER.warn("Could not determine the shape of variable \"" + variable.getNameAndDimensions() + "\", seems an empty array!");
                        continue;
                    }
                    variablesNamesAndDimensions.add(variable.getNameAndDimensions());
                }
            }

            if (dataFile != null) {
                dataFile.close();
            }
            return variablesNamesAndDimensions.toArray(new String[variablesNamesAndDimensions.size()]);
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * The method gives unescaped names and dimensions of variables stored in given file.
     * Unescaped names are stripped from escape characters (which are usually
     * needed, when identifying variable by name - used by most methods), hence
     * more human-readable. Example element of the output array may look like this:
     * <tt>MyGroup/MyDatasetVersion1.2(Nx=100, Ny=100, Nz=20)</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * 
     * @return The output array of strings consist of unescaped names and dimensions
     * of variables in file.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNamesAndDimensionsUnescaped(String filename)
    {
        String[] out = getVariablesNamesAndDimensions(filename);
        
        for (int i = 0; i < out.length; ++i) {
            out[i] = NetcdfFile.makeNameUnescaped(out[i]);
        }

        return out;
    }
    
    /**
     * The method gives unescaped names and dimensions of variables of certain
     * dimension (given shape), stored in given file.
     * Unescaped names are stripped from escape characters (which are usually
     * needed, when identifying variable by name - used by most methods), hence
     * more human-readable. Example element of the output array may look like this:
     * <tt>MyGroup/MyDatasetVersion1.2(Nx=100, Ny=100, Nz=20)</tt>.
     * 
     * @param filename Name of CDM4 file (with system path).
     * @param shape Required dimension (shape) of arrays stored in variables,
     * eg. <tt>new int[]{100, 100, 20}</tt>.
     * 
     * @return The output array of strings consist of unescaped names and dimensions
     * of variables in file.
     * 
     * @see getVariablesNames
     * @see getVariablesNamesUnescaped
     * @see getVariablesNamesAndDimensions
     * @see getVariablesNamesAndDimensionsUnescaped
     */
    static String[] getVariablesNamesAndDimensionsUnescaped(String filename, int[] shape)
    {
        String[] out = getVariablesNamesAndDimensions(filename, shape);
        
        for (int i = 0; i < out.length; ++i) {
            out[i] = NetcdfFile.makeNameUnescaped(out[i]);
        }

        return out;
    }
    
    static Object createArray(String filename, String variableName)
    {
        if (filename == null) {
            return null;
        }
        try {
            NetcdfFile dataFile;
            dataFile = NetcdfFile.open(filename, null);
            
            Variable variable = dataFile.findVariable(variableName);
            
            if (variable == null) {
                LOGGER.error("Could not find variable \"" + variableName + "\"!");
                return null;
            }

            ucar.ma2.Array ucarArray = variable.read();

            Object array = ucarArray.get1DJavaArray(ucarArray.getElementType());

            if (dataFile != null) {
                dataFile.close();
            }
            return array;
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    static DataArray createDataArray(String filename, String variableName)
    {
        if (filename == null) {
            return null;
        }
        try {
            /* Code copying from "createArray" method; not nice, but prevents re-opening of the file. */
            NetcdfFile dataFile;
            dataFile = NetcdfFile.open(filename, null);
            
            Variable variable = dataFile.findVariable(variableName);
            
            if (variable == null) {
                LOGGER.error("Could not find variable \"" + variableName + "\"!");
                return null;
            }

            ucar.ma2.Array ucarArray = variable.read();

            Object array = ucarArray.get1DJavaArray(ucarArray.getElementType());

            if (dataFile != null) {
                dataFile.close();
            }
            return DataArray.create(array, 1, NetcdfFile.makeNameUnescaped(variableName));
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
    }
        
    /**
     *
     * @param filename
     * @param variablesNames
     * @return
     */
    public static Field create(String filename, String[] variablesNames)
    {
        if (filename == null) {
            return null;
        }
        try {
            /* Code copying from "createArray", "createDataArray" and "getVariableShape" methods;
             * not nice, but prevents re-opening of the file. */
            NetcdfFile dataFile;
            dataFile = NetcdfFile.open(filename, null);
            
            /* Only regular fields are supported at this time (according to NetCDF Java API ver. 4.3.20). */
            int[] dims = null;
            RegularField outField = null;

            for (int i = 0; i < variablesNames.length; ++i) {

                Variable variable = dataFile.findVariable(variablesNames[i]);

                if (variable == null) {
                    LOGGER.error("Could not find variable \"" + variablesNames[i] + "\"!");
                    return null;
                }

                int[] shape = variable.getShape();
                if (dims == null) {
                    dims = convertShapeToDims(shape);
                    outField = new RegularField(dims);
                }

                ucar.ma2.Array ucarArray = variable.read();

                Object array = ucarArray.get1DJavaArray(ucarArray.getElementType());

                outField.addComponent(DataArray.create(array, 1, NetcdfFile.makeNameUnescaped(variablesNames[i])));
            }
            
            if (dataFile != null) {
                dataFile.close();
            }
            return outField;
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Field create(Params params)
    {
        String   filename       = params.getFilename();
        String[] variablesNames = params.getVariablesNames();
        
        return create(filename, variablesNames);
    }

    public static Field createField(String filename, String[] variablesNames)
    {
        return create(filename, variablesNames);
    }

    public static Field createField(Params params)
    {
        String   filename       = params.getFilename();
        String[] variablesNames = params.getVariablesNames();
        
        return createField(filename, variablesNames);
    }
    
    public static RegularField createRegularField(String filename, String[] variablesNames)
    {
        return (RegularField) create(filename, variablesNames);
    }

    public static RegularField createRegularField(Params params)
    {
        String   filename       = params.getFilename();
        String[] variablesNames = params.getVariablesNames();
        
        return createRegularField(filename, variablesNames);
    }    
    
    
    @Override
    public void onActive()
    {
        setProgress(0.0f);
                
        outField = create(params);
        
        setProgress(1.0f);
        
        if(outField != null) {
            setOutputValue("outCDM4Datasets", new VNRegularField((RegularField) outField));
        }
        prepareOutputGeometry();
        show();
    }
    
    @Override
    public void onInitFinishedLocal()
    {
        if (isForceFlag()) {
            computeUI.activateOpenDialog();
        }
    }
}
