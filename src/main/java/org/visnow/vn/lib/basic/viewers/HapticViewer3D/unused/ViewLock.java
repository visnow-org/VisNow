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

package org.visnow.vn.lib.basic.viewers.HapticViewer3D.unused;

/**
 * Helper class used for synchronizing view modifications from various devices.
 *
 * @author Krzysztof Madejski <krzysztof@madejscy.pl> ICM, University of Warsaw
 */
public class ViewLock
{

    private Object currentOwner;

    /**
     * Return true if lock was succesful
     *
     * @param owner
     *              <p>
     * @return
     */
    public synchronized boolean lock(Object owner)
    {
        if (currentOwner != null && currentOwner != owner)
            return false;

        currentOwner = owner;
        return true;
    }

    /**
     * Checks if owner have the lock
     * <p/>
     * @param owner
     *              <p>
     * @return
     */
    public synchronized boolean ownLock(Object owner)
    {
        return owner == currentOwner;
    }

    /**
     * Release the lock
     * <p/>
     * @param owner
     *              <p>
     * @throws IllegalStateException if specified object doesn't own the lock
     */
    public synchronized void releease(Object owner)
    {
        if (currentOwner != owner)
            throw new IllegalStateException("Specified object doesn't own the lock");
        currentOwner = null;
    }
}
