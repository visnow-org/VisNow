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

package org.visnow.vn.system;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM (knowpl@gmail.com)
 * 
 * Ordered pair of two elements of generic types
 * @param <E> (generic) type of the first item
 * @param <F> (generic) type of the second item
 */
public class Triple<E, F, G>
{

    public final E e;
    public final F f;
    public final G g;

/**
 * creates a new triple
 * @param e first item
 * @param f second item
 * @param g third item
 */
    public Triple(E e, F f, G g)
    {
        this.e = e;
        this.f = f;
        this.g = g;
    }

    public E getE()
    {
        return e;
    }

    public F getF()
    {
        return f;
    }

    public G getG()
    {
        return g;
    }
    
}
