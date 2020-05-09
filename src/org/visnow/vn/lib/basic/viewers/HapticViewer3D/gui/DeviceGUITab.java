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

package org.visnow.vn.lib.basic.viewers.HapticViewer3D.gui;

import org.visnow.vn.lib.basic.viewers.HapticViewer3D.controller.InputDevicePointerController;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.model.devices.haptics.HapticException;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.controller.HapticPointerController;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.gui.haptics.HapticGUI;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.gui.tablet.TabletGUI;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.controller.TabletPointerController;

/**
 * Base class for device tabs. Tab shows parameters of a device like haptic, tablet etc. and allows
 * modifying some of them.
 * <p/>
 * @author Łukasz Czerwiński <czerwinskilukasz1 [#] gmail.com>, ICM, University of Warsaw, 2013
 */
public abstract class DeviceGUITab
    extends javax.swing.JPanel
{

    InputDevicePointerController pointerController;

    /**
     * Only for GUI Builder and constructors in children classes.
     * Developers should use only a static {@link #createDeviceTab} factory.
     *
     * @deprecated Only for GUI Builder and constructors in children classes.
     */
    public DeviceGUITab()
    {
    }

    /**
     * The only method to be used to create a new device tab. DO NOT use constructor instead.
     *
     * @param deviceController device controller to be used by this tab
     * <p>
     * @return created tab
     */
    public static DeviceGUITab createDeviceTab(InputDevicePointerController deviceController)
    {

        DeviceGUITab tab;

        if (deviceController instanceof HapticPointerController) {
            try {
                HapticGUI hapticTab = new HapticGUI(deviceController);
                tab = hapticTab;
            } catch (HapticException ex) {
                throw new RuntimeException(
                    "I'm sorry, I could not initialize haptic device.\n\n" +
                    "Error: \n" + ex.toString());
            }
        } else if (deviceController instanceof TabletPointerController) {
            TabletGUI tabletTab = new TabletGUI(deviceController);
            tab = tabletTab;
        } else {
            throw new IllegalArgumentException("Could not create a Device tab - " +
                "pointerController for device " + deviceController.getDevice().getDeviceFriendlyName() +
                " must be an object of a known pointer controller class");

        }
        return tab;
    }

    /**
     * On closing the tab.
     */
    public abstract void close();
}
// revised.
