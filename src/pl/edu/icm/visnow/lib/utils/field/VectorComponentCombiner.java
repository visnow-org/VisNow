//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version.
 */
//</editor-fold>
package pl.edu.icm.visnow.lib.utils.field;

import java.util.ArrayList;
import java.util.Arrays;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.DataContainer;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;

/**
 *
 * @author know
 */
public class VectorComponentCombiner
{

    private static char[][] vComponentNames = {{'X', 'Y', 'Z'}, {'x', 'y', 'z'},
                                               {'U', 'V', 'W'}, {'u', 'v', 'w'},
                                               {'0', '1', '2'}, {'1', '2', '3'}};

    private static class VectorComponentData
    {
        String name;
        int vLen;
        int[] scalars;

        public VectorComponentData(String name, int vLen, int[] scalars)
        {
            this.name = name;
            this.vLen = vLen;
            this.scalars = scalars;
        }

    }

    private static void checkAndCreateVectorComponent(DataContainer inData, VectorComponentData[] mergedData, boolean[] retain, int k)
    {
        DataArray da = inData.getComponent(k);
        String cName = da.getName();
        if (!da.isNumeric() || da.getVectorLength() != 1)
            return;
        int vLen = 1;
        int[] indices =new int[inData.getNComponents()];
        indices[0] = k;
        String[] names = inData.getComponentNames();
        int nNames = names.length;
        int nameLength = cName.length();
        String cmpName;
        for (char[] vCmpNames : vComponentNames) {
            if (cName.charAt(0) == vCmpNames[0]) {
                cmpName = cName.substring(1);
                for (int l = 1; l < vCmpNames.length; l++) {
                    for (int i = 0; i < nNames; i++) {
                        String nextName = names[i];
                        if (nextName.length() == nameLength &&
                            nextName.charAt(0) == vCmpNames[l] &&
                            cmpName.equals(nextName.substring(1)) &&
                            inData.getComponent(i).isFullyCompatibleWith(da, false)) {
                            indices[l] = i;
                            vLen = l + 1;
                            break;
                        }
                    }
                }
                if (vLen > 1) {
                    mergedData[k] = new VectorComponentData(
                        cmpName.replaceAll("^[\\W_]*","").replaceAll("[\\W_]*$",""),
                        vLen, Arrays.copyOf(indices, vLen));
                    for (int i = 0; i < vLen; i++) 
                        retain[indices[i]] = false;
                    return;
                }
            }
            if (cName.charAt(nameLength - 1) == vCmpNames[0]) {
                cmpName = cName.substring(0, nameLength - 1);
                for (int l = 1; l < vCmpNames.length; l++) {
                    for (int i = 1; i < nNames; i++) {
                        String nextName = names[i];
                        if (nextName.length() == nameLength &&
                            nextName.charAt(nameLength - 1) == vCmpNames[l] &&
                            cmpName.equals(nextName.substring(0, nameLength - 1)) &&
                            inData.getComponent(i).isFullyCompatibleWith(da, false)){
                            indices[vLen] = i;
                            vLen = l + 1;
                            break;
                        }
                    }
                }
                if (cmpName.isEmpty()) cmpName = "merged_cmp";
                if (vLen > 1) {
                    mergedData[k] = new VectorComponentData(
                        cmpName.replaceAll("^[\\W_]*","").replaceAll("[\\W_]*$",""),
                        vLen, Arrays.copyOf(indices, vLen));
                    for (int i = 0; i < vLen; i++) 
                        retain[indices[i]] = false;
                    return;
                }
            }
        }
    }
    
    private static void combineVectorsInContainer(DataContainer inData)
    {
        int nInData = inData.getNComponents();
        if(nInData < 2)
            return;
        long nElements = inData.getNElements();
        boolean[] retain = new boolean[nInData];
        Arrays.fill(retain, true);
        VectorComponentData[] mergedData = new VectorComponentData[nInData];
        for (int i = 0; i < mergedData.length; i++) 
            mergedData[i] = null;
        
        for (int k = 0; k < nInData; k++)
            if (retain[k])
                checkAndCreateVectorComponent(inData, mergedData, retain, k);
        ArrayList<DataArray> outComponents = new ArrayList<>();
        for (int k = 0; k < nInData; k++) 
            if (retain[k])
                outComponents.add(inData.getComponent(k));
            else if (mergedData[k] != null) {
                DataArray inDA = inData.getComponent(k);
                int vlen = mergedData[k].vLen;
                int nFrames = inDA.getNFrames();
                TimeData[] inTD = new TimeData[vlen];
                for (int i = 0; i < vlen; i++) 
                    inTD[i] = inData.getComponent(mergedData[k].scalars[i]).getTimeData();
                float[] timesteps = inDA.getTimeData().getTimesAsArray();
                TimeData outTD = new TimeData(inDA.getType());
                for (int i = 0; i < nFrames; i++) {
                    LargeArray out = LargeArrayUtils.create(inDA.getType().toLargeArrayType(), vlen * nElements);
                    for (int j = 0; j < vlen; j++) {
                        LargeArray in = inTD[j].getValue(timesteps[i]);
                        for (long l = 0; l < nElements; l++) 
                            out.set(vlen * l + j, in.get(l));
                    }
                    outTD.setValue(out, timesteps[i]);
                }
                outComponents.add(DataArray.create(outTD, vlen, mergedData[k].name, 
                                                   inDA.getUnit(), inDA.getUserData()));
            }
        inData.removeComponents();
        inData.setComponents(outComponents);
    }
    
    public static RegularField combineVectors(RegularField inField)
    {
        combineVectorsInContainer(inField);
        return inField;
    }
    
    public static IrregularField combineVectors(IrregularField inField)
    {
        combineVectorsInContainer(inField);
        for (CellSet cs : inField.getCellSets()) 
            combineVectorsInContainer(cs);
        return inField;
    }
}
