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

package org.visnow.vn.engine.exception;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 */
public class VNException extends Exception
{

    //    public VNException() {
    //    }
    //    
    //    public VNException(String message) {
    //        super(message);
    //    }
    //    
    //    public VNException(Throwable cause) {
    //        super(cause);
    //    }
    //    
    //    public VNException(String message, Throwable cause) {
    //        super(message, cause);
    //    }
    //    
    //    public VNException(long code, String message) {
    //        
    //    }
    //    
    //    public VNException(long code, String message, Throwable cause) {
    //        
    //    }
    private long code;
    private Object thrower;
    private Thread thread;
    private Object details;

    public VNException(
        long code,
        String message,
        Throwable cause,
        Object thrower,
        Thread thread)
    {
        super(message, cause);
        this.code = code;
        this.thrower = thrower;
        this.thread = thread;
    }

    public VNException(
        long code,
        String message,
        Throwable cause,
        Object thrower,
        Thread thread,
        Object details)
    {
        super(message, cause);
        this.code = code;
        this.thrower = thrower;
        this.thread = thread;
        this.details = details;
    }

    public long getCode()
    {
        return code;
    }

    public Object getThrower()
    {
        return thrower;
    }

    public Thread getThread()
    {
        return thread;
    }

    public Object getDetails()
    {
        return details;
    }

    @Override
    public String toString()
    {
        return "VNException [" + code + "]: " + getMessage();
    }

}
