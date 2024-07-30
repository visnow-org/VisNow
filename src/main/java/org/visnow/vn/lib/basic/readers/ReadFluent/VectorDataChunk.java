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

package org.visnow.vn.lib.basic.readers.ReadFluent;

import java.util.ArrayList;

/**
 *
 * @author babor
 */
public class VectorDataChunk
{

    private int subsectionId;
    private int zoneId;
    private double[] vectorData;
    private int veclen = 0;

    public VectorDataChunk()
    {
    }

    /**
     * @return the subsectionId
     */
    public int getSubsectionId()
    {
        return subsectionId;
    }

    /**
     * @param subsectionId the subsectionId to set
     */
    public void setSubsectionId(int subsectionId)
    {
        this.subsectionId = subsectionId;
    }

    /**
     * @return the zoneId
     */
    public int getZoneId()
    {
        return zoneId;
    }

    /**
     * @param zoneId the zoneId to set
     */
    public void setZoneId(int zoneId)
    {
        this.zoneId = zoneId;
    }

    /**
     * @return the vectorData
     */
    public double[] getVectorData()
    {
        return vectorData;
    }

    /**
     * @param vectorData the vectorData to set
     */
    public void setVectorData(double[] vectorData)
    {
        this.vectorData = vectorData;
    }

    /**
     * @return the veclen
     */
    public int getVectorLength()
    {
        return veclen;
    }

    /**
     * @param veclen the veclen to set
     */
    public void setVeclen(int veclen)
    {
        this.veclen = veclen;
    }

}
