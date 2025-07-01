
//<editor-fold defaultstate="collapsed" desc=" license ">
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

package org.visnow.vn.application.application;

import java.util.Collections;
import java.util.Vector;

/**
 *
 * @author know
 */
public class Favorites<T>
{
    public class Favorite<T> implements Comparable
    {
        private static final long EXPIRE = 10 * 1000;
//        private static final long EXPIRE = 24 * 60 * 60 * 1000;
        
        T item;
        private final Vector<Long> timestamps = new Vector<>();
        double priority = 0;
        
        private void update()
        {
            priority = 0;
            long current = System.currentTimeMillis();
            for (Long timestamp : timestamps) {
                priority += (double)EXPIRE / (EXPIRE + current - timestamp);
            }
        }

        public Favorite(T item)
        {
            this.item = item;
            timestamps.add(System.currentTimeMillis());
        }

        @Override
        public int compareTo(Object t)
        {
            if (t instanceof Favorite)
                return -((Double)priority).compareTo(((Favorite)t).priority);
            return -1;
        }
    }
    
    private static final int MAX_ITEMS = 1000;
    private static final int MAX_SHOWN = 20;
    private final Vector<Favorite<T>> favorites = new Vector<>();
    
    public void wakeUp()
    {
        for (Favorite<T> favorite : favorites) 
            favorite.update();
        Collections.sort(favorites);
    }
    
    public Favorite[] show()
    {
        Favorite[] shown = new Favorite[Math.min(favorites.size(), MAX_SHOWN)];
        for (int i = 0; i < Math.min(favorites.size(), MAX_SHOWN); i++) 
            shown[i] = favorites.get(i);
        return shown;
    }
    
    public void addUsage(T item) 
    {boolean present = false;
        for (Favorite<T> favorite : favorites) 
            if (favorite.item.equals(item)) {
                favorite.timestamps.add(System.currentTimeMillis());
                present = true;
                break;
            }
        if (!present)
            favorites.add(new Favorite<>(item));
    }
    
    public static void main(String[] args)
    {
        Favorites<String> test = new Favorites<>();    
        for (int i = 0; i < 10; i++) {
            String arg = args[i];
            
        }
    }
}
