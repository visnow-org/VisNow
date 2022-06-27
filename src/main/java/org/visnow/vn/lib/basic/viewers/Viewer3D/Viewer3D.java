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

package org.visnow.vn.lib.basic.viewers.Viewer3D;

import java.awt.Frame;
import java.util.Vector;
import javax.swing.JFrame;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.vn.application.application.Application;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.LinkFace;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.viewer3d.Display3DInternalFrame;
import org.visnow.vn.geometries.viewer3d.Display3DPanel;
import org.visnow.vn.geometries.viewer3d.Viewer3DShared;
import static org.visnow.vn.geometries.viewer3d.Viewer3DShared.DISPLAY_DIMENSIONS;
import static org.visnow.vn.geometries.viewer3d.Viewer3DShared.DISPLAY_DIMENSIONS_STRING;
import org.visnow.vn.geometries.viewer3d.controls.Display3DControlsPanel;
import org.visnow.vn.gui.widgets.VisNowFrame;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.system.framework.MainWindow;
import org.visnow.vn.system.main.VisNow;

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
    private VisNowFrame frame;
    private Display3DInternalFrame internalFrame = null;
    private Display3DPanel displayPanel = null;
    private Display3DControlsPanel controlsPanel = null;
    private GUI ui = null;
    private boolean showFrameOnActive = true;
    private final ChangeListener changeListener = (ChangeEvent e) -> {
        if (internalFrame == null)
            return;
        internalFrame.getDisplayPanel().clearAllGeometry();
        Vector ins = getInputValues("inObject");
        for (Object obj : ins)
            if  (obj != null  && obj instanceof VNGeometryObject) {
                VNGeometryObject geomObj = (VNGeometryObject)obj;
                if (geomObj.getGeometryObject() != null)
                    internalFrame.getDisplayPanel().addChild(geomObj.getGeometryObject());
            }
    };

    /**
     * Creates a new instance of Viewer3D
     */
    public Viewer3D()
    {
        SwingInstancer.swingRunAndWait(() -> {
            ui = new GUI();
            ui.setViewerModule(Viewer3D.this);
            setPanel(ui);

            frame = new VisNowFrame();
            frame.setTitle("Viewer3D");
            internalFrame = new Display3DInternalFrame();
            frame.add(internalFrame);
            displayPanel = internalFrame.getDisplayPanel();
            controlsPanel = displayPanel.getControlsPanel();
            ui.setControlsPanel(controlsPanel);
            displayPanel.setControlsFrame(null);
            displayPanel.setControlsPanel(controlsPanel);
            displayPanel.setParameters(parameters);
            controlsPanel.setParameters(parameters);
            internalFrame.setVisible(true);
            MainWindow mainWindow = VisNow.get().getMainWindow();
            frame.setBounds(VisNow.getPreferredViewerWindowBounds(mainWindow.getGraphicsConfiguration().getBounds(),
                                                                  mainWindow.getBounds()));
            frame.setVisible(true);
            
            parameters.addParameterChangelistener((String paramName) -> {
                switch (paramName) {
                case DISPLAY_DIMENSIONS_STRING:
                    updateFrameDims();
                    break;
                }
            });
        });
    }

    @Override
    public void setApplication(Application application)
    {
        super.setApplication(application);
        displayPanel.setApplication(application);
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return Viewer3DShared.createDefaultParameters();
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
        internalFrame.getDisplayPanel().clearAllGeometry();
        internalFrame.getDisplayPanel().clearCanvas();
        if (internalFrame.getDisplayPanel().getControlsFrame() != null) {
            internalFrame.getDisplayPanel().getControlsFrame().dispose();
        }
        if (internalFrame.getDisplayPanel().getTransientControlsFrame() != null) {
            internalFrame.getDisplayPanel().getTransientControlsFrame().dispose();
        }
        if (ui.getDetachedFrame() != null) {
            ui.getDetachedFrame().dispose();
        }
        internalFrame.removeAll();
        frame.dispose();
        internalFrame = null;
        frame = null;
        displayPanel = null;
        controlsPanel = null;
        ui = null;
    }

    @Override
    public void onInputDetach(LinkFace link)
    {
        Object obj = link.getOutput().getValue();
        if(obj != null && obj instanceof VNGeometryObject)
            ((VNGeometryObject)obj).clearListener();        
        onActive();
    }

    @Override
    public void onInputAttach(LinkFace link)
    {
        onActive();
    }
    
    private void updateFrameDims()
    {
        int[] newDims = new int[4];
        String[] dimParams = parameters.get(DISPLAY_DIMENSIONS).split(" ");
        for (int i = 0; i < dimParams.length; i++)
            newDims[i] = Integer.parseInt(dimParams[i]);
        if (frame != null) {
            int hCorrection = frame.getWidth() - displayPanel.getWidth();
            int vCorrection = frame.getHeight() - displayPanel.getHeight();
            frame.setSize(newDims[2] + hCorrection, newDims[3] + vCorrection);
        }
    }

    public void setShowFrameOnActive(boolean showFrameOnActive) {
        this.showFrameOnActive = showFrameOnActive;
    }
    
    public void updateParameters()
    {
        if (displayPanel != null) {
            displayPanel.updateParams();
        }
    }
    
    public void updateFromParameters()
    {
        if (displayPanel != null) {
            updateFrameDims();
            displayPanel.updateFromParams();
        }
    }

    @Override
    public void onActive()
    {
        internalFrame.getDisplayPanel().setPostRenderSilent(true);

        if (!internalFrame.isVisible() && !controlsPanel.isFullScreen() && showFrameOnActive)
            internalFrame.setVisible(true);

        internalFrame.getDisplayPanel().clearAllGeometry();

        Vector ins = getInputValues("inObject");
        for (Object obj : ins)
            if  (obj != null  && obj instanceof VNGeometryObject) {
                VNGeometryObject geomObj = (VNGeometryObject)obj;
                geomObj.setListener(changeListener);
                if (geomObj.getGeometryObject() != null)
                    internalFrame.getDisplayPanel().
                            addChild(geomObj.getGeometryObject());
            }

        internalFrame.getDisplayPanel().setPostRenderSilent(false);
        //if(internalFrame.getDisplayPanel().isStoringFrames())
        if (internalFrame.getDisplayPanel().isWaitingForExternalTrigger())
            internalFrame.getDisplayPanel().forceRender();
        //window.repaint();
        internalFrame.getDisplayPanel().kick();

    }

    public Display3DInternalFrame getInternalFrame()
    {
        return internalFrame;
    }

    public VisNowFrame getFrame()
    {
        return frame;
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

        if (frame != null)
            frame.setTitle("VisNow Viewer3D - " + this.getApplication().getTitle() + " - " + this.getName());
    }

}
