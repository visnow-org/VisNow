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
 
package org.visnow.vn.lib.basic.viewers.MultiViewer3D;

import java.awt.Frame;
import java.util.Vector;
import javax.swing.JFrame;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.LinkFace;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.objects.GeometryObject;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.geometries.viewer3d.controls.Display3DControlsPanel;
import org.visnow.vn.gui.widgets.VisNowFrame;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.system.main.VisNow;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class MultiViewer3D extends ModuleCore
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private static org.apache.log4j.Logger log = org.apache.log4j.Logger.getLogger(MultiViewer3D.class);
    private VisNowFrame frame;
    private MultiviewInternalFrame internalFrame = null;
    private Display3DPanel displayPanel = null;
    private Display3DControlsPanel controlsPanel = null;
    private GUI ui = null;

    /**
     * Creates a new instance of Viewer3D
     */
    public MultiViewer3D()
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            public void run()
            {
                frame = new VisNowFrame();
                frame.setTitle("VisNow OrthoViewer3D");
                frame.setLocation(100, 100);
                internalFrame = new MultiviewInternalFrame();
                frame.add(internalFrame);
 
                ui = new GUI();
                ui.setViewerModule(MultiViewer3D.this);
                internalFrame.setBounds(VisNow.getOptimalViewerWindowBounds(VisNow.get().getMainWindow().getGraphicsConfiguration().getBounds(), VisNow.get().getMainWindow().getBounds()));
                //            displayPanel = internalFrame.getDisplayPanel();
                //            controlsPanel = new Display3DControlsPanel(displayPanel);
                //            ui.setControlsPanel(controlsPanel);
                //            displayPanel.setControlsFrame(null);
                //            displayPanel.setControlsPanel(controlsPanel);
                internalFrame.setVisible(true);
                
                frame.setSize(internalFrame.getSize());
                frame.setVisible(true);
            }
        });
        setPanel(ui);
    }
    
    public MultiviewInternalFrame getInternalFrame()
    {
        return this.internalFrame;
    }

    public VisNowFrame getFrame()
    {
        return this.frame;
    }

    @Override
    public boolean isViewer()
    {
        return true;
    }

    void showWindow()
    {
        frame.setVisible(true);
        frame.setExtendedState(Frame.NORMAL);
    }

    void setTransientControlsFrame(JFrame transientControlsFrame)
    {
        displayPanel.setTransientControlsFrame(transientControlsFrame);
    }

    @Override
    public void onDelete()
    {
        frame.dispose();
    }

    @Override
    public void onInputDetach(LinkFace link)
    {
        onActive();
    }

    @Override
    public void onInputAttach(LinkFace link)
    {
        onActive();
    }

    @Override
    public void onActive()
    {

        //      internalFrame.getDisplayPanel().setPostRenderSilent(true);
        if (!frame.isVisible())
            frame.setVisible(true);
        internalFrame.getUniBuilder().getScene().clearAllGeometry();
        Vector ins = getInputValues("inObject");
        for (Object obj : ins)
            if ((VNGeometryObject) obj != null) {
                GeometryObject geomObj = ((VNGeometryObject) obj).getGeometryObject();
                if (geomObj != null) {
                    geomObj.detach();
                    internalFrame.getUniBuilder().getScene().addGeomObject(geomObj);
                }
            }
        //      internalFrame.getDisplayPanel().setPostRenderSilent(false);
        //      //if(internalFrame.getDisplayPanel().isStoringFrames())
        //      if(internalFrame.getDisplayPanel().isWaitingForExternalTrigger())
        //          internalFrame.getDisplayPanel().forceRender();

        //window.repaint();
    }

    @Override
    public void onInitFinished()
    {
        updateFrameName();
    }

    @Override
    public void onNameChanged()
    {
        updateFrameName();
    }

    private void updateFrameName()
    {
        if (frame != null)
            frame.setTitle("VisNow OrthoViewer3D - " + this.getApplication().getTitle() + " - " + this.getName());
    }

}
