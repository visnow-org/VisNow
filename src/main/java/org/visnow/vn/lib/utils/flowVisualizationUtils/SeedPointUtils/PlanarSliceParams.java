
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


package org.visnow.vn.lib.utils.flowVisualizationUtils.SeedPointUtils;

import org.visnow.vn.engine.utils.StringUpdatable;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class PlanarSliceParams  implements StringUpdatable
{
    
    private float[] origin = {0, 0, 0};
    private float[] v0 = {1, 0, 0};
    private float[] r0 = {-1, 1};
    private float[] v1 = {1, 0, 0};
    private float[] r1 = {-1, 1};
    

    public float[] getOrigin() {
        return origin;
    }

    public void setOrigin(float[] origin) {
        this.origin = origin;
    }

    public float[] getV0() {
        return v0;
    }

    public void setV0(float[] v0) {
        this.v0 = v0;
    }

    public float[] getR0() {
        return r0;
    }

    public void setR0(float[] r0) {
        this.r0 = r0;
    }

    public float[] getV1() {
        return v1;
    }

    public void setV1(float[] v1) {
        this.v1 = v1;
    }

    public float[] getR1() {
        return r1;
    }

    public void setR1(float[] r1) {
        this.r1 = r1;
    }


    @Override
    public String toString()
    {
        StringBuilder strB = new StringBuilder();
        strB.append(String.format("origin: %7.3f %7.3f %7.3f; ", origin[0], origin[1], origin[2]));
        strB.append(String.format("v0: %7.3f %7.3f %7.3f; ", v0[0], v0[1], v0[2]));
        strB.append(String.format("r0: %7.3f %7.3f; ",       r0[0], r0[1]));
        strB.append(String.format("v1: %7.3f %7.3f %7.3f; ", v1[0], v1[1], v1[2]));
        strB.append(String.format("r1: %7.3f %7.3f; ",       r1[0], r1[1]));
        return strB.toString();
    }
    
    @Override
    public void updateFromString(String s)
    {
        if (s == null || s.isEmpty() || s.trim().isEmpty()) 
            return;
        try {
            String[] valStrings = s.trim().split(" *;* X");
            for (String valString : valStrings) {
                String[] vStrs = valString.trim().split(" *:* X");
                String[] vs = vStrs[1].split(" +");
                switch (vStrs[0]) {
                case "origin":
                    for (int i = 0; i < Math.min(vs.length, 3); i++)
                        origin[i] = Float.parseFloat(vs[i]);
                    break;
                case "v0":
                    for (int i = 0; i < Math.min(vs.length, 3); i++)
                        v0[i] = Float.parseFloat(vs[i]);
                    break;
                case "r0":
                    for (int i = 0; i < Math.min(vs.length, 2); i++)
                        r0[i] = Float.parseFloat(vs[i]);
                    break;
                case "v1":
                    for (int i = 0; i < Math.min(vs.length, 3); i++)
                        v1[i] = Float.parseFloat(vs[i]);
                    break;
                case "r1":
                    for (int i = 0; i < Math.min(vs.length, 2); i++)
                        r1[i] = Float.parseFloat(vs[i]);
                    break;
                }
            }
        } catch (Exception e) {
        }
    }
    
}
