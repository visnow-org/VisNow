//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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

package org.visnow.vn.lib.basic.viewers.Viewer3D;

import java.awt.Frame;
import java.util.Vector;
import javax.swing.JFrame;
import org.visnow.jscic.RegularField;
import org.visnow.vn.application.application.Application;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.LinkFace;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.geometries.viewer3d.Display3DFrame;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.geometries.viewer3d.controls.Display3DControlsPanel;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.types.VNRegularField;
import org.visnow.vn.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class Viewer3D extends ModuleCore
{

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private static org.apache.log4j.Logger LOGGER = org.apache.log4j.Logger.getLogger(Viewer3D.class);
    protected Display3DFrame window = null;
    protected Display3DPanel displayPanel = null;
    protected Display3DControlsPanel controlsPanel = null;
    protected GUI ui = null;
    protected boolean showFrameOnActive = true;

    /**
     * Creates a new instance of Viewer3D
     */
    public Viewer3D()
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                ui = new GUI();
                ui.setViewerModule(Viewer3D.this);
                window = new Display3DFrame();
                window.setTitle("Viewer3D");
                displayPanel = window.getDisplayPanel();
                controlsPanel = new Display3DControlsPanel(displayPanel);
                ui.setControlsPanel(controlsPanel);
                displayPanel.setControlsFrame(null);
                displayPanel.setControlsPanel(controlsPanel);
                window.setVisible(true);
                setPanel(ui);
            }
        });
    }

    @Override
    public void setApplication(Application application)
    {
        super.setApplication(application);
        displayPanel.setApplication(application);
    }

    @Override
    public boolean isViewer()
    {
        return true;
    }

    void showWindow()
    {
        window.setVisible(true);
        window.setExtendedState(Frame.NORMAL);
    }

    void setTransientControlsFrame(JFrame transientControlsFrame)
    {
        displayPanel.setTransientControlsFrame(transientControlsFrame);
    }

    @Override
    public void onDelete()
    {
        window.getDisplayPanel().clearAllGeometry();
        window.getDisplayPanel().clearCanvas();
        if (window.getDisplayPanel().getControlsFrame() != null) {
            window.getDisplayPanel().getControlsFrame().dispose();
        }
        if (window.getDisplayPanel().getTransientControlsFrame() != null) {
            window.getDisplayPanel().getTransientControlsFrame().dispose();
        }
        if (ui.getDetachedFrame() != null) {
            ui.getDetachedFrame().dispose();
        }
        window.removeAll();
        window.dispose();
        window = null;
        displayPanel = null;
        controlsPanel = null;
        ui = null;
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

    public void setShowFrameOnActive(boolean showFrameOnActive) {
        this.showFrameOnActive = showFrameOnActive;
    }

    @Override
    public void onActive()
    {
        window.getDisplayPanel().setPostRenderSilent(true);

        if (!window.isVisible() && !controlsPanel.isFullScreen() && showFrameOnActive)
            window.setVisible(true);

        window.getDisplayPanel().clearAllGeometry();
        Vector ins = getInputValues("inObject");
        for (Object obj : ins)
            if ((VNGeometryObject) obj != null &&
                ((VNGeometryObject) obj).getGeometryObject() != null)
                window.getDisplayPanel().addChild(
                    ((VNGeometryObject) obj).getGeometryObject());

        window.getDisplayPanel().setPostRenderSilent(false);
        //if(window.getDisplayPanel().isStoringFrames())
        if (window.getDisplayPanel().isWaitingForExternalTrigger())
            window.getDisplayPanel().forceRender();
        //window.repaint();
        window.getDisplayPanel().kick();
        
    }

    public Display3DFrame getWindow()
    {
        return window;
    }

    public Display3DPanel getDisplayPanel()
    {
        return displayPanel;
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
        if (displayPanel != null)
            displayPanel.setName(getName());

        if (window != null)
            window.setTitle("VisNow Viewer3D - " + this.getApplication().getTitle() + " - " + this.getName());
    }

}
