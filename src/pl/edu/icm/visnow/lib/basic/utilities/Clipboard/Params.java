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
package pl.edu.icm.visnow.lib.basic.utilities.Clipboard;

import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class Params extends Parameters
{
    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<String>("selected field", ParameterType.dependent, ""),
        new ParameterEgg<String>("selected directory", ParameterType.dependent, ""),
        new ParameterEgg<String[]>("selected fields", ParameterType.dependent, null),
        new ParameterEgg<Boolean>("remove", ParameterType.dependent, false),
        new ParameterEgg<Boolean>("clear", ParameterType.dependent, false),
        new ParameterEgg<Boolean>("show geom", ParameterType.dependent, true)
    };

    public Params()
    {
        super(eggs);
    }

    public String getFieldName()
    {
        return (String) getValue("selected field");
    }

    public void setFieldName(String name)
    {
        setValue("selected field", name);
    }

    public String[] getFieldNames()
    {
        return (String[]) getValue("selected fields");
    }

    public void setFieldNames(String[] names)
    {
        setValue("selected fields", names);
    }

    public String getDirName()
    {
        return (String) getValue("selected directory");
    }

    public void setDirName(String name)
    {
        setValue("selected directory", name);
    }

    public boolean remove()
    {
        return (Boolean) getValue("remove");
    }

    public void setRemove(boolean remove)
    {
        setValue("remove", remove);
    }

    public boolean clear()
    {
        return (Boolean) getValue("clear");
    }

    public void setClear(boolean clear)
    {
        setValue("clear", clear);
    }

    public boolean showGeom()
    {
        return (Boolean) getValue("show geom");
    }

    public void setShowGeom(boolean showGeom)
    {
        setValue("show geom", showGeom);
    }
}
