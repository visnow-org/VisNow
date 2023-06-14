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

package org.visnow.vn.applications.sampleApplication;

import org.visnow.vn.applications.DefaultApplication3DTemplate;
import org.visnow.vn.system.main.VisNow;

/**
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ExampleApplication3D extends DefaultApplication3DTemplate
{
    
    public ExampleApplication3D()
    {
        super();

        newModule("VN fieldreader", "org.visnow.vn.lib.basic.readers.ReadVisNowField.ReadVisNowField");
        newModule("slice",          "org.visnow.vn.lib.basic.mappers.RegularFieldSlice.RegularFieldSlice");
        newModule("isosurface",     "org.visnow.vn.lib.basic.mappers.Isosurface.Isosurface");
        newModule("isosurface1",    "org.visnow.vn.lib.basic.mappers.Isosurface.Isosurface");
        newModule("isolines",       "org.visnow.vn.lib.basic.mappers.Isolines.Isolines");
        newModule("flow vis",       "org.visnow.vn.lib.basic.mappers.FlowVisualization.FlowVisualization");

        addLink("VN fieldreader", "regularOutField",   "slice",       "inField");
        addLink("VN fieldreader", "regularOutField",   "isosurface",  "inField");
        addLink("VN fieldreader", "irregularOutField", "isosurface1", "inField");
        addLink("VN fieldreader", "irregularOutField", "flow vis",    "inField");
        addLink("slice",          "outField",          "isolines",    "inField");
        
        addLink("VN fieldreader", "outObj", "viewer 3D", "inObject");
        addLink("isosurface",     "outObj", "viewer 3D", "inObject");
        addLink("isosurface1",    "outObj", "viewer 3D", "inObject");
        addLink("isolines",       "outObj", "viewer 3D", "inObject");
        addLink("slice",          "outObj", "viewer 3D", "inObject");
        addLink("flow vis",       "outObj", "viewer 3D", "inObject");
    }

    /**
     * @param args the command line arguments
     */
    public static void main(final String args[])
    {
        VisNow.mainBlocking(args, false);
        ExampleApplication3D simpleViewer = new ExampleApplication3D();
        simpleViewer.setVisible(true);
    }
}
