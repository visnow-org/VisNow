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

package org.visnow.vn.autohelp;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.swing.JFrame;
import org.visnow.vn.application.area.widgets.ModulePanel;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.core.ModuleXMLReader;
import org.visnow.vn.engine.main.ModuleBox;

/**
 *
 * @author Bartosz Borucki (babor@icm.edu.pl) University of Warsaw, ICM
 * <p>
 */
public class ModuleImageGenerator
{

    public static BufferedImage createModuleImage(String srcDir, String module)
    {

        String moduleName = null;
        String moduleClass = null;
        ModuleCore mc = null;

        try {
            String moduleXmlPath = srcDir + File.separator + module.replace(".", File.separator) + File.separator + "module.xml";

            File moduleXmlFile = new File(moduleXmlPath);
            InputStream is = new FileInputStream(moduleXmlFile);
            if (is == null) {
                System.err.println("Error reading module.xml for module: " + module);
                return null;
            }
            String[] moduleInfo = ModuleXMLReader.getModuleInfoFromStream(module, is, null);
            is.close();
            moduleName = moduleInfo[0];
            moduleClass = moduleInfo[1];
            if (moduleName == null || moduleClass == null) {
                return null;
            }

            ClassLoader loader = ClassLoader.getSystemClassLoader();
            Class coreClass = loader.loadClass(moduleClass);
            mc = (ModuleCore) coreClass.getConstructor().newInstance();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }

        if (mc == null)
            return null;

        ModuleBox mb = new ModuleBox(null, moduleName + " [0]", mc);
        ModulePanel p = new ModulePanel(null, mb);
        Rectangle bnds = p.getBounds();

        JFrame frame = new JFrame();
        frame.setLayout(new BorderLayout());
        frame.add(p, BorderLayout.CENTER);
        frame.setBounds(0, 0, bnds.width + 100, bnds.height + 100);
        frame.setVisible(true);
        try {
            Thread.sleep(100);
        } catch (InterruptedException ex) {
        }

        BufferedImage img = new BufferedImage((int) bnds.getWidth(), (int) bnds.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics g = img.getGraphics();
        p.paint(g);

        frame.setVisible(false);
        return img;
    }
}
