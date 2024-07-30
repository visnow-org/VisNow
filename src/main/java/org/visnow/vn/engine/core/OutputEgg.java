/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.engine.core;

import org.visnow.vn.lib.types.VNDataSchema;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 */
public class OutputEgg
{

    public static final int HIDDEN = 4;

    protected Class type;
    protected String name;
    protected VNDataSchema[] schemas = null;
    protected String description = null;
    protected int maxConnections = -1;

    public String getName()
    {
        return name;
    }

    public Class getType()
    {
        return type;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String desc)
    {
        this.description = desc;
    }

    public OutputEgg(String name, Class type)
    {
        this.name = name;
        this.type = type;
    }

    public OutputEgg(String name, Class type, int maxConnections)
    {
        this.name = name;
        this.type = type;
        this.maxConnections = maxConnections;
    }

    public OutputEgg(String name, Class type, String description, VNDataSchema[] schemas)
    {
        this.name = name;
        this.type = type;
        this.schemas = schemas;
        this.description = description;
    }

    public OutputEgg(String name, Class type, int maxConnections, String description, VNDataSchema[] schemas)
    {
        this.name = name;
        this.type = type;
        this.schemas = schemas;
        this.description = description;
        this.maxConnections = maxConnections;
    }

    public VNDataSchema[] getVNDataSchemas()
    {
        return this.schemas;
    }

    public int getMaxConnections()
    {
        return this.maxConnections;
    }
}
