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

package org.visnow.vn.lib.utils.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InterruptedIOException;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class FileIOUtils
{

    public static String nextLine(BufferedReader r,
                                  boolean streamRead, boolean continuingRead)
        throws IOException, InterruptedIOException
    {
        int c = 0;
        int i;
        String l = null;
        if (streamRead) {
            char[] inLine = new char[1000];
            for (i = 0; c != '\n' && c != '\r';) {
                if (!continuingRead)
                    return null;
                c = r.read();
                if (c < 0) {
                    Thread.currentThread().yield();
                    continue;
                }
                inLine[i] = (char) c;
                i += 1;
            }
            l = new String(inLine);
        } else
            l = r.readLine();
        if (l == null)
            return l;
        return l.trim();
    }

}
