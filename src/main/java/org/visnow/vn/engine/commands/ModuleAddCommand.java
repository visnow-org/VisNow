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

package org.visnow.vn.engine.commands;

import java.awt.Point;
import org.visnow.vn.engine.core.CoreName;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 */
public class ModuleAddCommand extends Command
{

    private String name;

    public String getName()
    {
        return name;
    }

    private CoreName coreName;

    public CoreName getCoreName()
    {
        return coreName;
    }

    private Point position;

    public Point getPosition()
    {
        return position;
    }

    private boolean forceFlag = false;

    public boolean getForceFlag()
    {
        return forceFlag;
    }

    public ModuleAddCommand(String name, CoreName coreName, Point position)
    {
        this(name, coreName, position, false, true);
    }

    public ModuleAddCommand(String name, CoreName coreName, Point position, boolean forceFlag) {
        this(name, coreName, position, forceFlag, true);
    }
    
    public ModuleAddCommand(String name, CoreName coreName, Point position, boolean forceFlag, boolean active)
    {
        super(Command.ADD_MODULE);
        //System.out.println("adding "+name+"    "+coreName+" "+position.getX()+" "+position.getY());
        this.name = name;
        this.coreName = coreName;
        this.position = position;
        this.reverse = new ModuleDeleteCommand(this);
        this.forceFlag = forceFlag;
        this.active = active;
    }

    public ModuleAddCommand(ModuleDeleteCommand reverse)
    {
        super(Command.ADD_MODULE);
        this.name = reverse.getName();
        this.coreName = reverse.getCoreName();
        this.reverse = reverse;
    }

}
