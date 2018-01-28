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
package pl.edu.icm.visnow.lib.basic.mappers.SurfaceComponents;

//import pl.edu.icm.visnow.lib.basic.filters.SurfaceComponents.*;
import pl.edu.icm.visnow.engine.core.ParameterName;
import pl.edu.icm.visnow.gui.widgets.RunButton;

/**
 *
 * @author pregulski
 */


public class SurfaceComponentsShared
{
    public static final String MIN_COMPONENT_SIZE_STRING = "minComponentSize";
    public static final String SEPARATE_COMPONENTS_STRING = "separateComponents";
    public static final String MODIFIED_COMPONENT_STRING = "modifiedComponent";
    public static final String COMPONENT_NAMES_STRING = "CellSetComponentNames";
    public static final String MODIFIED_SELECTION_STRING = "modifiedSelected";
    public static final String GROUPS_STRING = "groups";
    public static final String BUILDING_GROUP_STRING = "building group";
    public static final String REMOVING_STRING = "removing";

    
    //Minimal component sizes
    static final ParameterName<Integer> MIN_COMPONENT_SIZE = new ParameterName(MIN_COMPONENT_SIZE_STRING);
    //Number of connected separate components
    static final ParameterName<Integer> SEPARATE_COMPONENTS = new ParameterName(SEPARATE_COMPONENTS_STRING);
    //Index of currently component
    static final ParameterName<Integer> MODIFIED_COMPONENT = new ParameterName(MODIFIED_COMPONENT_STRING);
    //Names of cellsets
    static final ParameterName<String[]> COMPONENT_NAMES = new ParameterName(COMPONENT_NAMES_STRING);
    //Selection of the modifiedSelection
    static final ParameterName<boolean[]> MODIFIED_SELECTION = new ParameterName(MODIFIED_SELECTION_STRING);
    //Selection of the modifiedSelection
    static final ParameterName<int[]> GROUPS = new ParameterName(GROUPS_STRING);
    //When on, picks add components to a group
    static final ParameterName<Boolean> BUILDING_GROUP = new ParameterName(BUILDING_GROUP_STRING);
    //When on, picked components are removed
    static final ParameterName<Boolean> REMOVING = new ParameterName(REMOVING_STRING);


    static final ParameterName<RunButton.RunState> RUNNING_MESSAGE = new ParameterName<>("Running message");
    //Number of nodes in every CelllSet
    static final ParameterName<int[]> META_CELLSET_COMPONENT_ACTIVE_N_NODES = new ParameterName("CellSetActiveNNodes");
    //Name of the CellSet currently selected
    static final ParameterName<String> META_CELLSET_MODIFIED_NAME = new ParameterName("modifiedName");
    // decides if jTable should be repainted
    static final ParameterName<Boolean> META_DIFFERENT_PARAMS = new ParameterName("differentParams");
}
