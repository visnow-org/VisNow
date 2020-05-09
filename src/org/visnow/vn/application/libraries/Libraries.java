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

package org.visnow.vn.application.libraries;

import org.visnow.vn.engine.core.CoreName;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import org.visnow.vn.application.application.Application;
import org.visnow.vn.engine.core.ModuleCore;
import org.visnow.vn.engine.exception.VNException;
import org.visnow.vn.engine.library.LibraryRoot;
import org.visnow.vn.engine.main.DataCore;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 */
public class Libraries implements Iterable<LibraryRoot>
{

    public final static String DATA_LIBRARY = "data";
    private Application application;

    public ModuleCore generateCore(CoreName coreName) throws VNException
    {
        if (coreName.getLibraryName().equals(DATA_LIBRARY)) {
            return new DataCore(coreName.getClassName());
        }
        return libraries.get(coreName.getLibraryName()).loadCore(coreName.getClassName());
    }

    public Application getApplication()
    {
        return application;
    }

    private HashMap<String, LibraryRoot> libraries;

    public HashMap<String, LibraryRoot> getLibraries()
    {
        return libraries;
    }

    public LibraryRoot getLibrary(String name)
    {
        return libraries.get(name);
    }

    public void addLibrary(String name, LibraryRoot root)
    {
        libraries.put(name, root);
    }

    public void deleteLibrary(String name)
    {
        libraries.remove(name);
    }

    public Libraries(Application application)
    {
        this.libraries = new HashMap<String, LibraryRoot>();
        this.application = application;
        //libraries.put("internal", VisNow.get().getMainLibraries().getInternalLibrary());
        Vector<LibraryRoot> vnlibs = VisNow.get().getMainLibraries().getLibraries();
        for (int i = 0; i < vnlibs.size(); i++) {
            libraries.put(vnlibs.get(i).getName(), vnlibs.get(i));
        }

    }

    public Iterator<LibraryRoot> iterator()
    {
        return libraries.values().iterator();
    }

}
