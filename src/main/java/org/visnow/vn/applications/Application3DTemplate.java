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

package org.visnow.vn.applications;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import org.visnow.vn.application.application.Application;
import org.visnow.vn.engine.Engine;
import org.visnow.vn.engine.core.CoreName;
import org.visnow.vn.engine.core.Link;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.main.ModuleBox;
import org.visnow.vn.gui.widgets.VisNowFrame;
import org.visnow.vn.lib.basic.viewers.Viewer3D.Viewer3D;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
abstract public class Application3DTemplate
{
    protected JPanel guiPanel = new JPanel();
    protected JTabbedPane modulePane = new JTabbedPane();
    protected Application application = new Application("viewer");
    protected Engine engine = application.getEngine();

    protected final ModuleCore addModule(String name, String classDesc)
    {
        try {
            ModuleCore core = application.getLibraries().generateCore(new CoreName("internal", classDesc));
            core.setHideGUIwhenNoData(false);
            core.setApplication(application);
            ModuleBox mb = new ModuleBox(engine, name, core);
            engine.getModules().put(name, mb);
            mb.run();
            core.onInitFinished();
            return core;
        } catch (Exception e) {
            return null;
        }
    }

    protected final void newModule(String name, String classDesc)
    {
        modulePane.addTab(name, addModule(name, classDesc).getPanel());
    }

    protected final Link addLink(String source, String sourcePort, String target, String targetPort)
    {
        try {
            return new Link(engine.getModule(source).getOutput(sourcePort),
                                 engine.getModule(target).getInput(targetPort));
        } catch (Exception e) {
            return null;
        }
    }

    protected Application3DTemplate()
    {
        modulePane.setMinimumSize(new java.awt.Dimension(220, 500));
        modulePane.setPreferredSize(new java.awt.Dimension(240, 600));
        
        guiPanel.setMinimumSize(new java.awt.Dimension(220, 600));
        guiPanel.setLayout(new BorderLayout(5,5));
        guiPanel.add(modulePane, BorderLayout.CENTER);

        VisNowFrame frame = ((Viewer3D) addModule("viewer 3D", "org.visnow.vn.lib.basic.viewers.Viewer3D.Viewer3D")).getFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(guiPanel, BorderLayout.WEST);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    protected void addPanel(JPanel panel)
    {
        guiPanel.add(panel, BorderLayout.NORTH);
    }

}
