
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


package org.visnow.vn.lib.basic.filters.CompactPointFields;

import java.util.Arrays;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.PointField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.utils.sort.IndirectSort;

/**
 * @author  
 */
public class CompactPointField extends OutFieldVisualizationModule
   {
   public static InputEgg[] inputEggs = null;
   public static OutputEgg[] outputEggs = null;
   protected PointField inField;

    public CompactPointField() 
    {
        SwingInstancer.swingRunAndWait(() -> {
            setPanel(ui);
        });
        outObj.setName("compacted points");
    }

   
    @Override
    public void onActive() 
    {
        if (getInputFirstValue("inField") == null)
            return;
        inField = (PointField)((VNPointField) getInputFirstValue("inField")).getField();
        
        float[] crds = inField.getCurrentCoords().getFloatData();
        int[] ind = IndirectSort.indirectSort((int)inField.getNNodes(), 
                                              (int i, int j) -> 
                                               crds[3 * i] < crds[3 * j] ? 1 :
                                               crds[3 * i] > crds[3 * j] ? -1 :
                                               crds[3 * i + 1] < crds[3 * j + 1] ? 1 :
                                               crds[3 * i + 1] > crds[3 * j + 1] ? -1 :
                                               0);

        float[] cCoords = new float[3];
        float[] cCrds  = new float[3];
        
        int l = 0;
        Arrays.fill(cCoords, Float.MAX_VALUE);
        for (int i = 0; i < ind.length; i++) 
        {
            System.arraycopy(crds, 3 * ind[i], cCrds, 0, 3);
            if (!Arrays.equals(cCrds, cCoords)){
                l += 1;
                System.arraycopy(cCrds, 0, cCoords, 0, 3);
            }
        }
        System.out.println("compacted from " + (int)inField.getNNodes() + " to " + l + " nodes");
        
        Arrays.fill(cCoords, Float.MAX_VALUE);
        float[] outCrds = new float[3 * l];
        int[] outCounts = new int[l];
        outField = outPointField = new PointField(l);
        l = -1;
        for (int i = 0; i < ind.length; i++) 
        {
            System.arraycopy(crds, 3 * ind[i], cCrds, 0, 3);
            if (Arrays.equals(cCrds, cCoords))
                outCounts[l] += 1;
            else {
                l += 1;
                outCounts[l] = 1;
                System.arraycopy(cCrds, 0, cCoords, 0, 3);
                System.arraycopy(cCrds, 0, outCrds, 3 * l, 3);
            }
        }
        
        outPointField.setCurrentCoords(new FloatLargeArray(outCrds));
        outPointField.addComponent(DataArray.create(outCounts, 1, "counts"));
        
        setOutputValue("outField", outPointField == null ? null : new VNPointField(outPointField));
        
        prepareOutputGeometry();
        show();
    }
}
