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

import java.util.HashMap;
import java.util.Map;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.vn.applications.Application3DTemplate;
import org.visnow.vn.engine.core.Link;
import org.visnow.vn.system.main.VisNow;

/**
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ExampleApplication3D extends Application3DTemplate
{
    private Map <String, Link> displayLinks = new HashMap<>();
    private ModuleActivationPanel modPanel  = new ModuleActivationPanel();
    
    public ExampleApplication3D()
    {
        super();

        newModule("VN fieldreader", "org.visnow.vn.lib.basic.readers.ReadVisNowField.ReadVisNowField");
        newModule("slice", "org.visnow.vn.lib.basic.mappers.RegularFieldSlice.RegularFieldSlice");
        newModule("isosurface", "org.visnow.vn.lib.basic.mappers.Isosurface.Isosurface");
        newModule("isolines", "org.visnow.vn.lib.basic.mappers.Isolines.Isolines");
        newModule("glyphs", "org.visnow.vn.lib.basic.mappers.Glyphs.Glyphs");

        addLink("VN fieldreader", "regularOutField", "slice", "inField");
        addLink("VN fieldreader", "regularOutField", "isosurface", "inField");
        addLink("VN fieldreader", "regularOutField", "glyphs", "inField");
        addLink("slice", "outField", "isolines", "inField");
        addLink("VN fieldreader", "outObj", "viewer 3D", "inObject");
        displayLinks.put("slice", addLink("slice", "outObj", "viewer 3D", "inObject"));
        displayLinks.put("isosurface", addLink("isosurface", "outObj", "viewer 3D", "inObject"));
        displayLinks.put("isolines", addLink("isolines", "outObj", "viewer 3D", "inObject"));
        displayLinks.put("glyphs", addLink("glyphs", "outObj", "viewer 3D", "inObject"));
        
        modPanel.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent e)
            {
                if (modPanel.showGlyphs() && !displayLinks.containsKey("glyphs")) 
                    displayLinks.put("glyphs", addLink("glyphs", "outObj", "viewer 3D", "inObject"));
                else if (!modPanel.showGlyphs() && displayLinks.containsKey("glyphs")) {
                    Link link = displayLinks.get("glyphs");
                    link.getInput().removeLink(link, true);
                    displayLinks.remove("glyphs");
                }
                if (modPanel.showIsosurface()&& !displayLinks.containsKey("isosurface")) 
                     displayLinks.put("isosurface", addLink("isosurface", "outObj", "viewer 3D", "inObject"));
                else if (!modPanel.showIsosurface() && displayLinks.containsKey("isosurface")) {
                    Link link = displayLinks.get("isosurface");
                    link.getInput().removeLink(link, true);
                    displayLinks.remove("isosurface");
                }
                if (modPanel.showSlice() && !displayLinks.containsKey("slice"))
                     displayLinks.put("slice", addLink("slice", "outObj", "viewer 3D", "inObject"));
                else if (!modPanel.showSlice() && displayLinks.containsKey("slice")) {
                    Link link = displayLinks.get("slice");
                    link.getInput().removeLink(link, true);
                    displayLinks.remove("slice");
                }
                if (modPanel.showIsolines() && !displayLinks.containsKey("isolines")) 
                     displayLinks.put("isolines", addLink("isolines", "outObj", "viewer 3D", "inObject"));
                else if (!modPanel.showIsolines() && displayLinks.containsKey("isolines")) {
                    Link link = displayLinks.get("isolines");
                    link.getInput().removeLink(link, true);
                    displayLinks.remove("isolines");
                }
                    
                    
            }
        });
        addPanel(modPanel);
    }

    /**
     * @param args the command line arguments
     */
    public static void main(final String args[])
    {
        VisNow.mainBlocking(args, false);
        ExampleApplication3D simpleViewer = new ExampleApplication3D();
    }
        
}
