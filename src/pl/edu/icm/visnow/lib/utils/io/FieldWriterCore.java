//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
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
 exception statement from your version.
 */
//</editor-fold>
package pl.edu.icm.visnow.lib.utils.io;

import java.io.PrintWriter;
import javax.imageio.stream.FileImageOutputStream;
import org.apache.log4j.Logger;
import java.util.Locale;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.DataContainer;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.visnow.lib.basic.writers.FieldWriter.Params;
import pl.edu.icm.visnow.lib.utils.StringUtils;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public abstract class FieldWriterCore
{

    public static final String dataTypes[]
        = {
            "boolean", "byte", "short", "integer", "float", "double"
        };
    protected Params params = new Params();
    protected Field inField = null;
    protected String fileName;
    protected String genFileName;
    protected String outFileName;
    protected static final Logger LOGGER = Logger.getLogger(FieldWriterCore.class);
    protected PrintWriter headerWriter;
    protected PrintWriter contentWriter;
    protected FileImageOutputStream contentOutput;
    protected MemoryMappedFileWriter largeContentOutput;

    public FieldWriterCore()
    {
    }

    public FieldWriterCore(Field inField, Params params)
    {
        this.inField = inField;
        this.params = params;
        fileName = params.getFileName();
    }

    protected static void writeDataArrayDescription(String prefix, PrintWriter headerWriter, 
                                                    int maxCmpNameLen, DataArray da)
    {
        headerWriter.printf(Locale.US, "component %" + (maxCmpNameLen + prefix.length()) + "s %7s",
                            prefix + StringUtils.replaceSpecCharsBy_(da.getName()),
                            dataTypes[da.getType().getValue()]);
        if (da.getVectorLength() > 1) {
            if (da.getMatrixDims()[0] != da.getVectorLength()) {
                headerWriter.print(", array " + da.getMatrixDims()[0]);
                if (da.isSymmetric())
                    headerWriter.print(", sym");
            } else
                headerWriter.print(", vector " + da.getVectorLength());
        }
        if (da.getUnit() != null && !da.getUnit().isEmpty())
            headerWriter.print(", unit " + da.getUnit());
        headerWriter.printf(", min %10.3e, max  %10.3e, phys_min %10.3e, phys_max  %10.3e",
                            da.getPreferredMinValue(),    da.getPreferredMaxValue(),
                            da.getPreferredPhysMinValue(),da.getPreferredPhysMaxValue());
        if (da.getUserData() != null) {
            headerWriter.print(", user:");
            String[] udata = da.getUserData();
            for (int j = 0; j < udata.length; j++) {
                if (j > 0)
                    headerWriter.print(";");
                headerWriter.print("\"" + udata[j] + "\"");
            }
        }
        headerWriter.println();
    }
    
    public static void outputASCIITimestep(DataContainer container, 
                                           PrintWriter headerWriter, 
                                           PrintWriter contentWriter, 
                                           float t)
    {
        headerWriter.println("skip 1");
        headerWriter.println("timestep " + t);
        int nCols = 0;
        if (container instanceof Field) {
            Field inField = (Field)container;
            if (inField.isMaskTimestep(t)) {
                headerWriter.print("mask, ");
                contentWriter.printf("mask");
                nCols += 1;
            }
            if (inField.isCoordTimestep(t)) {
                headerWriter.print("coords, ");
                contentWriter.printf("%" + (10 * 3 - 2) + "s  ", "coordinates");
                nCols += 3;
            }
        }
        for (int i = 0, k = 0; i < container.getNComponents(); i++) {
            DataArray da = container.getComponent(i);
            if (da.isNumeric() && da.isTimestep(t)) {
                nCols += da.getVectorLength();
                if (k > 0)
                    headerWriter.print(", ");
                headerWriter.print(StringUtils.replaceSpecCharsBy_(da.getName()));
                contentWriter.print("" + da.getName() + "\t");
                k += 1;
            }
        }
        contentWriter.println();
        headerWriter.println();
        headerWriter.println("end");

        LogicLargeArray[] boolArrs = new LogicLargeArray[nCols];
        byte[][] byteArrs          = new byte[nCols][];
        short[][] shortArrs        = new short[nCols][];
        int[][] intArrs            = new int[nCols][];
        float[][] floatArrs        = new float[nCols][];
        double[][] dblArrs         = new double[nCols][];
        DataArrayType[] types      = new DataArrayType[nCols];
        int[] vlens                = new int[nCols];
        int[] ind                  = new int[nCols];
        int iCol = 0;
        
        if (container instanceof Field) {
            Field inField = (Field)container;
            if (inField.isMaskTimestep(t)) {
                types[iCol] = DataArrayType.FIELD_DATA_LOGIC;
                ind[iCol] = 0;
                vlens[iCol] = 1;
                iCol += 1;
                boolArrs[iCol] = inField.getMask(t);
            }
            if (inField.isCoordTimestep(t))
                for (int j = 0; j < 3; j++, iCol++) {
                    types[iCol] = DataArrayType.FIELD_DATA_FLOAT;
                    ind[iCol] = j;
                    vlens[iCol] = 3;
                    floatArrs[iCol] = inField.getCoords().getValue(t).getFloatData();
                }
        }
        prepareColumns(container, t, iCol, 
                       boolArrs, byteArrs, shortArrs, intArrs, floatArrs, dblArrs,
                       types, vlens, ind);
        for (int k = 0; k < container.getNElements(); k++)
            printColumns(contentWriter, nCols,
                         boolArrs, byteArrs, shortArrs, intArrs, floatArrs, dblArrs,
                         types, vlens, ind);
    }
    
    public static void prepareColumns(DataContainer container, float t, int iCol,
                                       LogicLargeArray[] boolArrs, byte[][] byteArrs,
                                       short[][] shortArrs, int[][] intArrs,
                                       float[][] floatArrs, double[][] dblArrs,
                                       DataArrayType[] types, int[] vlens, int[] ind)
    {
        for (int i = 0; i < container.getNComponents(); i++) {
            DataArray da = container.getComponent(i);
            if (!da.isNumeric() || !da.isTimestep(t))
                continue;
            for (int j = 0; j < da.getVectorLength(); j++, iCol++) {
                types[iCol] = da.getType();
                ind[iCol] = j;
                vlens[iCol] = da.getVectorLength();
                switch (types[iCol]) {
                    case FIELD_DATA_LOGIC:
                        boolArrs[iCol] = (LogicLargeArray) da.getTimeData().getValue(t);
                    case FIELD_DATA_BYTE:
                        byteArrs[iCol] = da.getTimeData().getValue(t).getByteData();
                        break;
                    case FIELD_DATA_SHORT:
                        shortArrs[iCol] = da.getTimeData().getValue(t).getShortData();
                        break;
                    case FIELD_DATA_INT:
                        intArrs[iCol] = da.getTimeData().getValue(t).getIntData();
                        break;
                    case FIELD_DATA_FLOAT:
                        floatArrs[iCol] = da.getTimeData().getValue(t).getFloatData();
                        break;
                    case FIELD_DATA_DOUBLE:
                        dblArrs[iCol] = da.getTimeData().getValue(t).getDoubleData();
                        break;
                }
            }
        }
    }

    public static void printColumns(PrintWriter outA, int nCols,
                              LogicLargeArray[] boolArrs, byte[][] byteArrs,
                              short[][] shortArrs, int[][] intArrs,
                              float[][] floatArrs, double[][] dblArrs,
                              DataArrayType[] types, int[] vlens, int[] ind)
    {
        for (int l = 0; l < nCols; l++) {
            switch (types[l]) {
                case FIELD_DATA_LOGIC:
                    outA.print(boolArrs[l].getBoolean(ind[l]) ? "  1 " : "  0 ");
                    ind[l] += vlens[l];
                    break;
                case FIELD_DATA_BYTE:
                    outA.printf(Locale.US, "%3d ", byteArrs[l][ind[l]] & 0xff);
                    ind[l] += vlens[l];
                    break;
                case FIELD_DATA_SHORT:
                    outA.printf(Locale.US, "%4d ", shortArrs[l][ind[l]]);
                    ind[l] += vlens[l];
                    break;
                case FIELD_DATA_INT:
                    outA.printf(Locale.US, "%6d ", intArrs[l][ind[l]]);
                    ind[l] += vlens[l];
                    break;
                case FIELD_DATA_FLOAT:
                    outA.printf(Locale.US, "%9.4f ", floatArrs[l][ind[l]]);
                    ind[l] += vlens[l];
                    break;
                case FIELD_DATA_DOUBLE:
                    outA.printf(Locale.US, "%13.6f ", dblArrs[l][ind[l]]);
                    ind[l] += vlens[l];
                    break;
            }
        }
        outA.println();
    }


    public abstract boolean writeField();

}
