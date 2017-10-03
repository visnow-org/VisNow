/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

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
 exception statement from your version. */
package pl.edu.icm.visnow.lib.basic.filters.MultiVolumeSegmentation;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.dataarrays.StringDataArray;
import pl.edu.icm.visnow.gui.events.FloatValueModificationEvent;
import pl.edu.icm.visnow.gui.events.FloatValueModificationListener;

/**
 *
 * @author Krzysztof S. Nowinski
 * <p>
 * University of Warsaw, ICM
 */
public class Segmentation
{

    protected static final int SEGLEN = 1000;
    protected Params params;
    protected RegularField inField;
    protected Field inPts;
    protected int[] dims;
    protected int nDims;
    protected int nData;
    protected int[] offsets;
    protected byte[] inAreas;
    protected float thr;
    protected byte[] data;
    protected Stack<int[]>[] queue = null;
    protected Stack<int[]> free = new Stack<>();
    protected short[] outd = null;
    protected float[][] af;
    protected float[][] ia;
    protected int[] off;
    protected int[] vols = new int[127];
    
    protected Map<String, Integer> labelMap = new HashMap<>();
    

    public Segmentation(Params params, RegularField inField, Field inPts)
    {
        this.params = params;
        this.inField = inField;
        this.inPts = inPts;
        labelMap.clear();
        dims = inField.getDims();
        nDims = dims.length;
        nData = (int) inField.getNNodes();
        inAreas = new byte[nData];
        data = new byte[nData];
        thr = params.getThreshold().getValue();
        af = inField.getAffine();
        ia = inField.getInvAffine();
        DataArray da = inField.getComponent(params.getComponent());
        float minv = (float)da.getPreferredMinValue();
        float dv = 255 / ((float)da.getPreferredMaxValue() - minv);
        switch (da.getType()) {
            case FIELD_DATA_BYTE:
                data = (byte[])da.getRawArray().getData();
                for (int i = 0; i < nData; i++)
                    inAreas[i] = (0xff & data[i]) < thr ? (byte) -128 : (byte) 127;
                break;
            case FIELD_DATA_SHORT:
            case FIELD_DATA_INT:
            case FIELD_DATA_FLOAT:
            case FIELD_DATA_DOUBLE:
                LargeArray dd = da.getRawArray();
                for (int i = 0; i < nData; i++) {
                    inAreas[i] = dd.getDouble(i) < thr ? (byte) -128 : (byte) 127;
                    data[i] = (byte) ((int) (dv * (dd.getDouble(i) - minv)) & 0xff);
                }
                break;
        }
        float[] startCoords = inPts.getCurrentCoords() == null ? null : inPts.getCurrentCoords().getData();
        if (inPts instanceof IrregularField && params.getLabelComponent() == -1) {
            IrregularField irrPts = (IrregularField)inPts;
            float[] x = new float[3];
            for (int iset = params.getMinLabel(); iset <= Math.min(params.getMaxLabel(), irrPts.getNCellSets() - 1); iset++) {
                CellSet cs = irrPts.getCellSet(iset);
                for (int iarr = 0; iarr < cs.getCellArrays().length; iarr++)
                    if (cs.getCellArray(CellType.getType(iarr)) != null) {
                        int[] nodes = cs.getCellArray(CellType.getType(iarr)).getNodes();
                        for (int n = 0; n < nodes.length; n++) {
                            int l = nodes[n];
                            System.arraycopy(startCoords, 3 * l, x, 0, 3);
                            if (nDims == 2)
                                update2D(x, iset);
                            else
                                update3D(x, iset);
                        }
                    }
                labelMap.put(cs.getName(), iset);
            }
        }
        else {
            float[] x = new float[3];
            DataArray labelDA = inPts.getComponent(params.getLabelComponent());
            if (labelDA.getType() == DataArrayType.FIELD_DATA_STRING) {
                labelMap.clear();
                for (int i = 0, l = 0; i < inPts.getNNodes(); i++) {
                    System.arraycopy(startCoords, 3 * i, x, 0, 3);
                    String s = ((StringDataArray) labelDA).getRawArray().get(i);
                    if (labelMap.containsKey(s)) {
                        if (nDims == 2) {
                            update2D(x, labelMap.get(s));
                        } else {
                            update3D(x, labelMap.get(s));
                        }
                    } else {
                        labelMap.put(s, l);
                        if (nDims == 2) 
                            update2D(x, l);
                        else
                            update3D(x, l);
                        l += 1;
                    }
                }
            } else {
                String[] uData = labelDA.getUserData();
                if (uData != null && uData[0].equalsIgnoreCase("MAP"))
                    for (int i = 0; i <= Math.min(params.getMaxLabel(), uData.length - 1); i++) {
                        if (uData[i] == null)
                            continue;
                        String[] items = uData[i].split(":");
                        if (items.length < 2) 
                            continue;
                        try {
                            labelMap.put(items[1], Integer.parseInt(items[0]));
                        } catch (NumberFormatException e) {
                        }
                    }
                else
                    for (int i = (int)labelDA.getMinValue(); i <= labelDA.getMaxValue(); i++)
                            labelMap.put("component_"+i, i);
                if (startCoords == null && inPts instanceof RegularField) {
                    startCoords = ((RegularField) inPts).getCoordsFromAffine().getData();
                }
                if (labelDA.isNumeric()) {
                    int[] labelData = labelDA.getRawIntArray().getData();
                    for (int i = 0; i < inPts.getNNodes(); i++) {
                        if (labelData[i] > 0) {
                            System.arraycopy(startCoords, 3 * i, x, 0, 3);
                            if (nDims == 2) 
                                update2D(x, labelData[i]);
                            else 
                                update3D(x, labelData[i]);
                        }
                    }
                }
            }
        }
    }
    
    protected final void update3D(float[] x, int iset)
    {
        float[] y = new float[3];
        float[] z = new float[3];
        off = inField.getPartNeighbOffsets();
        for (int j = 0; j < 3; j++)
            y[j] = x[j] - af[3][j];
        for (int j = 0; j < 3; j++) {
            z[j] = 0;
            for (int k = 0; k < z.length; k++)
                z[k] += ia[j][k] * y[k];
        }
        int ix = (int) z[0], iy = (int) z[1], iz = (int) z[2];
        if (ix <= 0 || ix >= dims[0] - 1 ||
            iy <= 0 || iy >= dims[1] - 1 ||
            iz <= 0 || iz >= dims[2] - 1)
            return;
        int m = (dims[1] * iz + iy) * dims[0] + ix;
        if (inAreas[m] == 127)
            inAreas[m] = (byte)(0xff & iset);
        for (int i = 0; i < off.length; i++)
            if (inAreas[m + off[i]] == 127)
                inAreas[m + off[i]] = (byte)(0xff & iset);
    }

    protected void extendMargins3D()
    {
        if (inAreas == null)
            return;
        int i, j, k, l, m;
        k = dims[0] * dims[1] * (dims[2] - 1);
        l = dims[0] * dims[1];
        m = dims[0] * dims[1] * dims[2];
        for (i = 0; i < l; i++)
            inAreas[i] = inAreas[i + k] = -128;
        k = dims[0] * (dims[1] - 1);
        for (i = 0; i < m; i += l)
            for (j = 0; j < dims[0]; j++)
                inAreas[i + j] = inAreas[i + j + k] = -128;
        k = dims[0] - 1;
        for (i = 0; i < m; i += l)
            for (j = 0; j < l; j += dims[0])
                inAreas[i + j] = inAreas[i + j + k] = -128;
    }

    protected final void update2D(float[] x, int iset)
    {
        float[] y = new float[3];
        float[] z = new float[2];
        off = inField.getPartNeighbOffsets();
        for (int j = 0; j < 2; j++)
            y[j] = x[j] - af[3][j];
        for (int j = 0; j < 2; j++) {
            z[j] = 0;
            for (int k = 0; k < 2; k++)
                z[k] += ia[j][k] * y[k];
        }
        int ix = (int) z[0], iy = (int) z[1];
        if (ix <= 0 || ix >= dims[0] - 1 ||
            iy <= 0 || iy >= dims[1] - 1)
            return;
        int m = iy * dims[0] + ix;
        if (inAreas[m] == 127)
            inAreas[m] = (byte)(0xff & iset);
        for (int i = 0; i < off.length; i++)
            if (inAreas[m + off[i]] == 127)
                inAreas[m + off[i]] = (byte)(0xff & iset);
    }

    protected void extendMargins2D()
    {
        if (inAreas == null)
            return;
        int k = dims[0] * (dims[1] - 1);
        for (int i = 0; i < dims[0]; i++)
            inAreas[i] = inAreas[i + k] = -128;
        for (int i = 0; i < dims[0] * dims[1]; i += dims[0])
            inAreas[i] = inAreas[i + dims[0] - 1] = -128;
    }

    public void compute()
    {
        short cd, d;
        outd = new short[nData];
        int[] qSegment;
        int[] qSeg = null;
        short tollerance = Short.MAX_VALUE;
        queue = new Stack[tollerance];
        for (int i = 0; i < tollerance; i++)
            queue[i] = new Stack<>();
        for (int i = 0; i < nData; i++)
            outd[i] = tollerance;
        //set outd to 0 on boundary 
        if (nDims == 3)
            extendMargins3D();
        else
            extendMargins2D();
        qSegment = new int[SEGLEN];
        //initializing queue to selected points and setting seed values at selected points        
        for (int k = 0, i = 0; k < inAreas.length; k++) {
            if (inAreas[k] < 0 || inAreas[k] == 127)
                continue;
            outd[k] = 0;
            if (i % SEGLEN == 0) {
                qSegment = new int[SEGLEN];
                queue[0].push(qSegment);
                for (int j = 0; j < SEGLEN; j++)
                    qSegment[j] = -1;
            }
            qSegment[i % SEGLEN] = k;
            i += 1;
        }
        for (int i = 0; i < tollerance; i++) {
            fireStatusChanged(i / (tollerance - 1.f));
            while (!queue[i].empty()) {
                qSegment = queue[i].pop();
                for (int k = 0; k < qSegment.length && qSegment[k] != -1; k++) {
                    int n = qSegment[k];
                    cd = outd[n];
                    for (int j = 0; j < off.length; j++) {
                        int of = off[j];
                        if (inAreas[n + of] < 0)
                            continue;
                        d = outd[n + of];
                        if (d < cd)
                            continue;
                        int dl = (0xFF & data[n + of]) - (0xFF & data[n]);
                        int l = cd + dl * dl;
                        if (l < d) {
                            outd[n + of] = (short) l;
                            inAreas[n + of] = inAreas[n];
                            if (l == i && qSegment[SEGLEN - 1] == -1)
                                qSeg = qSegment;
                            else {
                                qSeg = null;
                                if (!queue[l].empty())
                                    qSeg = queue[l].peek();
                                if (queue[l].empty() || qSeg[SEGLEN - 1] != -1) {
                                    if (free.empty())
                                        qSeg = new int[SEGLEN];
                                    else
                                        qSeg = free.pop();
                                    for (int ll = 0; ll < SEGLEN; ll++)
                                        qSeg[ll] = -1;
                                    queue[l].push(qSeg);
                                }
                            }
                            for (int ll = 0; ll < SEGLEN; ll++)
                                if (qSeg[ll] == -1) {
                                    qSeg[ll] = n + of;
                                    break;
                                }
                        }
                    }
                }
                free.push(qSegment);
            }
        }
        free.clear();
        Arrays.fill(vols, 0);
        for (int i = 0; i < inAreas.length; i++)
            if (inAreas[i] == -128 || inAreas[i] == 127)
                inAreas[i] = 0;
            else
                vols[inAreas[i] & 0xff] += 1;
    }

    public byte[] getBd()
    {
        return data;
    }

    public byte[] getAreas()
    {
        return inAreas;
    }

    public Map<String, Integer> getLabelMap()
    {
        return labelMap;
    }

    public int[] getVols()
    {
        return vols;
    }
    
    private transient FloatValueModificationListener statusListener = null;

    public void addFloatValueModificationListener(FloatValueModificationListener listener)
    {
        if (statusListener == null)
            this.statusListener = listener;
        else
            System.out.println("" + this + ": only one status listener can be added");
    }

    private void fireStatusChanged(float status)
    {
        FloatValueModificationEvent e = new FloatValueModificationEvent(this, status, true);
        if (statusListener != null)
            statusListener.floatValueChanged(e);
    }

    public static RegularField computeSegmentation(Params params, RegularField inField, Field pts)
    {
        RegularField outRegularField = inField.cloneShallow();
        outRegularField.removeComponents();
        Segmentation segmentation = new Segmentation(params, inField, pts);
        segmentation.compute();
        Map<String, Integer> labelMap = sortByValue(segmentation.getLabelMap());
        String[] tDataMap = new String[labelMap.size() + 2];
        int[] vols = segmentation.getVols();
        tDataMap[0] = "MAP";
        tDataMap[1] = "0:unassigned";
        int imapLen = 0;
        for (String string : labelMap.keySet()) {
            if (vols[labelMap.get(string)] == 0)
                continue;
            tDataMap[imapLen + 2] = "" + labelMap.get(string) + ":" + string;
            imapLen += 1;
        }
        String[] dataMap = new String[imapLen + 2];
        System.arraycopy(tDataMap, 0, dataMap, 0, dataMap.length);
        outRegularField.addComponent(DataArray.create(segmentation.getAreas(), 1, "areas")).
            preferredRange(0, imapLen).setUserData(dataMap);
        for (DataArray component : inField.getComponents())
            outRegularField.addComponent(component.cloneShallow());
        return outRegularField;
    }
    
    public static <K, V extends Comparable<? super V>> Map<K, V> 
        sortByValue(Map<K, V> map) {
        List<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        Collections.sort( list, new Comparator<Map.Entry<K, V>>() {
            public int compare(Map.Entry<K, V> o1, Map.Entry<K, V> o2) {
                return (o1.getValue()).compareTo( o2.getValue() );
            }
        });

        Map<K, V> result = new LinkedHashMap<K, V>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }
    
    public static <K, V extends Comparable<? super V>> Map<K, V> 
        sortByValue(Map<K, V> map, boolean increasing) {
        List<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        Collections.sort( list, new Comparator<Map.Entry<K, V>>() {
            public int compare(Map.Entry<K, V> o1, Map.Entry<K, V> o2) {
                int r = (o1.getValue()).compareTo(o2.getValue());
                return (increasing ? r : -r);
            }
        });

        Map<K, V> result = new LinkedHashMap<K, V>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

}
