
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


package org.visnow.vn.lib.basic.mappers.Ribbons;

import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterName;
import org.visnow.vn.lib.gui.ComponentBasedUI.scale.ComponentScale;


/**
 * @know
 *
 */

public class RibbonsShared
{
    public static enum RibbonShape 
    {
        CONSTANT("constant direction"), 
        FIELD("vector field ribbon"), 
        FRENET("Frenet ribbon");
        private final String name;
        RibbonShape(String name) 
        {
            this.name = name;
        }
        public String getName()
        {
            return name;
        }
        public static String[] allNames()
        {
            return new String[]{CONSTANT.name, FIELD.name, FRENET.name};
        }
        public static String[] geomNames()
        {
            return new String[]{CONSTANT.name, FRENET.name};
        }
        public static RibbonShape getFrom(String name)
        {
            switch(name) {
            case "constant direction":
                return CONSTANT;
            case "vector field ribbon":
                return FIELD;
            case "Frenet ribbon":
                return FRENET;
            }
            return CONSTANT;
        }
    };
    public static final String SCALE_STRING  = "scale";
    public static final String RIBBON_SHAPE_STRING  = "ribbon shape";
    public static final String CROSS_RIBBON_STRING  = "cross ribbon";

    public static final ParameterName<ComponentScale> SCALE =     new ParameterName<>(SCALE_STRING);
    public static final ParameterName<RibbonShape> RIBBON_SHAPE = new ParameterName<>(RIBBON_SHAPE_STRING);
    public static final ParameterName<Boolean> CROSS_RIBBON =     new ParameterName<>(CROSS_RIBBON_STRING);

    public static Parameter[] createDefaultParameters()
        {
        ComponentScale cs = new ComponentScale(schema -> schema.isNumeric(), true, true, true);
        cs.addNull();
        cs.prefereNull(true);
        return  new Parameter[]{
                new Parameter<>(SCALE, cs),
                new Parameter<>(RIBBON_SHAPE, RibbonShape.CONSTANT),
                new Parameter<>(CROSS_RIBBON, false),
        };
    }
}

