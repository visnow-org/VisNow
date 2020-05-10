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

package org.visnow.vn.gui.swingwrappers;

import java.util.EventObject;

/**
 * Event which:
 * 1) is fired on user action only; and
 * 2) is somehow related to value which is changed or otherwise submitted by user.
 * <p>
 * @author szpak
 */
public class UserEvent extends EventObject
{
    private final int eventType;
    private final Object eventData;
    
    
    //this event is equal to userChangeAction
    public final static int VALUE_CHANGED = 0x01;
    //this event is fired when user "confirms" value without changing it (presses enter in TextField for the second time, clicks already selected RadioButton)
    public final static int VALUE_CONFIRMED = 0x02;
    //this event is fired when user "adjusts" value which means that it keeps focus on the control, drags the slider or sth like that...
    public final static int ADJUSTING = 0x04;
    //XXX: add STOP_ADJUSTING ??

    private final int flags;

    public UserEvent(Object source)
    {
        super(source);
        flags = 0;
        eventType = 0;
        eventData = null;
    }

    public UserEvent(Object source, int eventType)
    {
        super(source);
        flags = 0;
        this.eventType = eventType;
        eventData = null;
    }

    public UserEvent(Object source, Object eventData)
    {
        super(source);
        flags = 0;
        eventType = 0;
        this.eventData = eventData;
    }

    public UserEvent(int flags, Object source)
    {
        super(source);
        this.flags = flags;
        eventType = 0;
        eventData = null;
    }

    public boolean isValueChanged()
    {
        return 0 != (flags & VALUE_CHANGED);
    }

    public boolean isValueConfirmed()
    {
        return 0 != (flags & VALUE_CONFIRMED);
    }

    public boolean isAdjusting()
    {
        return 0 != (flags & ADJUSTING);
    }

    public int getEventType()
    {
        return eventType;
    }

    public Object getEventData()
    {
        return eventData;
    }       
}
