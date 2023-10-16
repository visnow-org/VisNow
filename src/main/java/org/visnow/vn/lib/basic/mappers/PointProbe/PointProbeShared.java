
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


package org.visnow.vn.lib.basic.mappers.PointProbe;

import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.parameters.SubwindowsParams;
import org.visnow.vn.lib.gui.ComponentBasedUI.ComponentFeature;
import org.visnow.vn.lib.utils.TimeGraphsUtils.FieldDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphsUtils.TimeGraphData.NormalizationMode;

/**
 *
 * @author know
 */
public class PointProbeShared
{
    public static enum ProbeType {GEOMETRIC, INDEX};
    
    public static final String ADD_PROBE_STRING =            "add probe";
    public static final String CLEAR_PROBES_STRING =         "clear";
    public static final String OUTPUT_STRING =               "output";
    public static final String PROBE_TYPE_STRING =           "probe type";
    public static final String FONT_PARAMS_STRING =          "font params";
    public static final String GRAPH_PARAMS_STRING =         "graph params";
    public static final String FIELD_DISPLAY_PARAMS_STRING = "field display params";
    public static final String NORMALIZATION_STRING =        "normalization";
    public static final String COMMON_RANGE_STRING =         "common range";
    public static final String TITLE_DATA_STRING =           "title data";
    public static final String TIME_RANGE_STRING =           "time range";
    public static final String META_TIME_RANGE_STRING =      "field time range";

    public static final ParameterName<Boolean>            ADD_PROBE =            new ParameterName<>(ADD_PROBE_STRING);
    public static final ParameterName<Boolean>            CLEAR_PROBES =         new ParameterName<>(CLEAR_PROBES_STRING);
    public static final ParameterName<Boolean>            OUTPUT =               new ParameterName<>(OUTPUT_STRING);
    public static final ParameterName<ProbeType>          PROBE_TYPE =           new ParameterName<>(PROBE_TYPE_STRING);
    public static final ParameterName<FontParams>         FONT_PARAMS =          new ParameterName<>(FONT_PARAMS_STRING);
    public static final ParameterName<SubwindowsParams>   GRAPH_PARAMS =         new ParameterName<>(GRAPH_PARAMS_STRING);
    public static final ParameterName<FieldDisplayParams> FIELD_DISPLAY_PARAMS = new ParameterName<>(FIELD_DISPLAY_PARAMS_STRING);
    public static final ParameterName<NormalizationMode>  NORMALIZATION =        new ParameterName<>(NORMALIZATION_STRING);
    public static final ParameterName<Boolean>            COMMON_RANGE =         new ParameterName<>(COMMON_RANGE_STRING);
    public static final ParameterName<ComponentFeature>   TITLE_DATA =           new ParameterName<>(TITLE_DATA_STRING);
    public static final ParameterName<float[]>            TIME_RANGE =           new ParameterName<>(TIME_RANGE_STRING);
    public static final ParameterName<float[]>            META_TIME_RANGE =      new ParameterName<>(META_TIME_RANGE_STRING);
    
    public static Parameter[] createDefaultParameters()
        {
        return  new Parameter[]{
                new Parameter<>(ADD_PROBE,            false),
                new Parameter<>(CLEAR_PROBES,         false),
                new Parameter<>(OUTPUT,               false),
                new Parameter<>(PROBE_TYPE,           ProbeType.GEOMETRIC),
                new Parameter<>(FONT_PARAMS,          new FontParams()),
                new Parameter<>(GRAPH_PARAMS,         new SubwindowsParams()),
                new Parameter<>(FIELD_DISPLAY_PARAMS, null),
                new Parameter<>(NORMALIZATION,        NormalizationMode.PREFERRED),
                new Parameter<>(COMMON_RANGE,         false),
                new Parameter<>(TITLE_DATA,           new ComponentFeature(sch -> sch.getType() == DataArrayType.FIELD_DATA_STRING,
                                                                           true, true, false)),
                new Parameter<>(TIME_RANGE,           new float[] {0, 100}),
                new Parameter<>(META_TIME_RANGE,      new float[] {0, 100}),
        };
    }
    
}
