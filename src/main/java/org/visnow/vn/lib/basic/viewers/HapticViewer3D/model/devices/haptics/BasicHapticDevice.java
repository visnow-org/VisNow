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

package org.visnow.vn.lib.basic.viewers.HapticViewer3D.model.devices.haptics;

import org.visnow.vn.lib.basic.viewers.HapticViewer3D.model.haptic_forces.HapticListenerSupport;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.model.devices.BasicRegisteredDevice;
import org.visnow.vn.lib.basic.viewers.HapticViewer3D.model.devices.DeviceType;

/**
 * Abstract class representing a haptic device.
 *
 * @author Łukasz Czerwiński <czerwinskilukasz1 [#] gmail.com>, ICM, University of Warsaw, 2013
 */
public abstract class BasicHapticDevice
    extends BasicRegisteredDevice
    implements IHapticDevice
{

    public BasicHapticDevice(String deviceName_, String deviceFriendlyName_)
    {
        super(deviceName_, deviceFriendlyName_);
    }

    @Override
    public DeviceType getDeviceType()
    {
        return DeviceType.HAPTIC_DEVICE;
    }

    //
    /**
     * Helper object for managing listeners. To be used by subclasses to notify listeners.
     */
    protected HapticListenerSupport support = new HapticListenerSupport();

    @Override
    public void addHapticListener(IHapticListener listener)
    {
        support.addHapticListener(listener);
    }

    @Override
    public void removeHapticListener(IHapticListener listener)
    {
        support.removeHapticListener(listener);
    }
}
//revised.
