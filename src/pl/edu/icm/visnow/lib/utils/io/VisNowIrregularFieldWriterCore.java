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

import pl.edu.icm.jscic.dataarrays.DataArray;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.JOptionPane;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.visnow.lib.basic.writers.FieldWriter.Params;
import pl.edu.icm.visnow.lib.utils.StringUtils;

/**
 * @author Krzysztof Nowinski (know@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class VisNowIrregularFieldWriterCore extends FieldWriterCore
{

    public static final int MAXLEN = 268435455; //2^28 - 1;
    IrregularField irregularInField;

    public VisNowIrregularFieldWriterCore(IrregularField irregularInField, Params params)
    {
        super(irregularInField, params);
        this.irregularInField = irregularInField;
    }

    private void writeBinary(IrregularField irregularInField, String genFileName, PrintWriter headerWriter)
    {
        try {
            File outFile = new File(genFileName + ".vnd");
            System.out.println("writing " + outFile.getName());
            headerWriter.println("file \"" + outFile.getName() + "\" binary");
            DataOutputStream outBinary = new DataOutputStream(new FileOutputStream(outFile));
            float[] timeSteps = irregularInField.getTimesteps();
            if (timeSteps.length == 1) {
                if (irregularInField.getCurrentMask() != null) {
                    headerWriter.println("mask");
                    LogicLargeArray mask = irregularInField.getCurrentMask();
                    for (int i = 0; i < mask.length(); i++)
                        outBinary.writeBoolean(mask.getBoolean(i));
                }
                headerWriter.println("coords");
                float[] coords = irregularInField.getCurrentCoords() == null ? null : irregularInField.getCurrentCoords().getData();
                for (int i = 0; i < coords.length; i++)
                    outBinary.writeFloat(coords[i]);
                for (int i = 0; i < irregularInField.getNComponents(); i++) {
                    DataArray da = irregularInField.getComponent(i);
                    if (!da.isNumeric()) {
                        continue;
                    }
                    headerWriter.println(StringUtils.replaceSpecCharsBy_(da.getName()));
                    switch (da.getType()) {
                        case FIELD_DATA_BYTE:
                            outBinary.write((byte[]) da.getRawArray().getData(), 0, ((byte[]) da.getRawArray().getData()).length);
                            break;
                        case FIELD_DATA_SHORT:
                            short[] sdata = (short[]) da.getRawArray().getData();
                            for (int j = 0; j < sdata.length; j++)
                                outBinary.writeShort(sdata[j]);
                            break;
                        case FIELD_DATA_INT:
                            int[] idata = (int[]) da.getRawArray().getData();
                            for (int j = 0; j < idata.length; j++)
                                outBinary.writeInt(idata[j]);
                            break;
                        case FIELD_DATA_FLOAT:
                            float[] fdata = (float[]) da.getRawArray().getData();
                            for (int j = 0; j < fdata.length; j++)
                                outBinary.writeFloat(fdata[j]);
                            break;
                        case FIELD_DATA_DOUBLE:
                            double[] ddata = (double[]) da.getRawArray().getData();
                            for (int j = 0; j < ddata.length; j++)
                                outBinary.writeDouble(ddata[j]);
                            break;
                    }

                }
            } else {
                for (int step = 0; step < timeSteps.length; step++) {
                    float t = timeSteps[step];
                    headerWriter.println("timestep " + t);
                    if (irregularInField.isMaskTimestep(t)) {
                        headerWriter.println("mask");
                        LogicLargeArray mask = irregularInField.getMask(t);
                        for (int i = 0; i < mask.length(); i++) {
                            outBinary.writeBoolean(mask.getBoolean(i));
                        }
                    }
                    if (irregularInField.isCoordTimestep(t)) {
                        headerWriter.println("coords");
                        float[] coords = irregularInField.getCoords(t).getData();
                        for (int i = 0; i < coords.length; i++)
                            outBinary.writeFloat(coords[i]);
                    }
                    for (int i = 0; i < irregularInField.getNComponents(); i++) {
                        DataArray da = irregularInField.getComponent(i);
                        if (!da.isNumeric() || !da.isTimestep(t)) {
                            continue;
                        }
                        switch (da.getType()) {
                            case FIELD_DATA_BYTE:
                                outBinary.write((byte[]) da.getRawArray(t).getData(), 0, ((short[]) da.getRawArray(t).getData()).length);
                                break;
                            case FIELD_DATA_SHORT:
                                short[] sdata = (short[]) da.getRawArray(t).getData();
                                for (int j = 0; j < sdata.length; j++)
                                    outBinary.writeShort(sdata[j]);
                                break;
                            case FIELD_DATA_INT:
                                int[] idata = (int[]) da.getRawArray(t).getData();
                                for (int j = 0; j < idata.length; j++)
                                    outBinary.writeInt(idata[j]);
                                break;
                            case FIELD_DATA_FLOAT:
                                float[] fdata = (float[]) da.getRawArray(t).getData();
                                for (int j = 0; j < fdata.length; j++)
                                    outBinary.writeFloat(fdata[j]);
                                break;
                            case FIELD_DATA_DOUBLE:
                                double[] ddata = (double[]) da.getRawArray(t).getData();
                                for (int j = 0; j < ddata.length; j++)
                                    outBinary.writeDouble(ddata[j]);
                                break;
                        }
                        headerWriter.println(StringUtils.replaceSpecCharsBy_(da.getName()));
                    }
                    headerWriter.println("end");
                }
            }
            for (CellSet cellSet : irregularInField.getCellSets()) {
                String setName = StringUtils.replaceSpecCharsBy_(cellSet.getName());
                System.out.println("writing description of " + setName);
                CellType[] cellTypes = Cell.getProperCellTypes();
                for (CellType cellType : cellTypes) {
                    if (cellSet.getCellArray(cellType) != null) {
                        CellArray cellArray = cellSet.getCellArray(cellType);
                        headerWriter.println(setName + ":" + cellType.getPluralName() + ":nodes");
                        int[] nodes = cellArray.getNodes();
                        for (int i = 0; i < nodes.length; i++)
                            outBinary.writeInt(nodes[i]);
                        if (cellArray.getDataIndices() != null) {
                            headerWriter.println(setName + ":" + cellType.getPluralName() + ":indices");
                            nodes = cellArray.getDataIndices();
                            for (int i = 0; i < nodes.length; i++)
                                outBinary.writeInt(nodes[i]);
                        }
                        if (cellArray.getOrientations() != null) {
                            byte[] b = cellArray.getOrientations();
                            headerWriter.println(setName + ":" + cellType.getPluralName() + ":orientations");
                            outBinary.write(b);
                        }
                    }
                }
                for (int i = 0; i < cellSet.getNComponents(); i++) {
                    DataArray da = cellSet.getComponent(i);
                    if (da.isNumeric()) {
                        headerWriter.println(setName + ":" + StringUtils.replaceSpecCharsBy_(da.getName()));
                        float[] fdata = da.getRawFloatArray().getData();
                        for (int j = 0; j < fdata.length; j++)
                            outBinary.writeFloat(fdata[j]);
                    }
                }
            }
            outBinary.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeASCII(IrregularField irregularInField, String genFileName, PrintWriter headerWriter)
    {
        try {
            File outFile = new File(genFileName + ".txt");
            System.out.println("writing " + outFile.getName());
            headerWriter.println("file \"" + outFile.getName() + "\" ascii col");
            PrintWriter outA = new PrintWriter(new FileOutputStream(outFile));
            float[] timeSteps = irregularInField.getTimesteps();
            for (int step = 0; step < timeSteps.length; step++)
                outputASCIITimestep(irregularInField, headerWriter, outA, timeSteps[step]);
            for (CellSet cellSet : irregularInField.getCellSets()) {
                String setName = StringUtils.replaceSpecCharsBy_(cellSet.getName());
                headerWriter.println("skip 1");
                outA.println(setName);
                CellType[] cellTypes = Cell.getProperCellTypes();
                for (CellType cellType : cellTypes) {
                    if (cellSet.getCellArray(cellType) != null) {
                        headerWriter.println("skip 2");
                        CellArray cellArray = cellSet.getCellArray(cellType);
                        outA.println(cellType.getPluralName());
                        CellArray ca = cellSet.getCellArray(cellType);
                        int[] nodes = ca.getNodes();
                        int nn = cellType.getNVertices();
                        headerWriter.print(setName + ":" + cellType.getPluralName() + ":nodes, ");
                        outA.printf("%" + (11 * nn) + "s  ", "nodes     ");
                        if (cellArray.getDataIndices() != null) {
                            headerWriter.print(setName + ":" + cellType.getPluralName() + ":indices, ");
                            outA.print("   indices");
                        }
                        if (cellArray.getOrientations() != null) {
                            headerWriter.print(setName + ":" + cellType.getPluralName() + ":orientations, ");
                            outA.print(" orientations");
                        }
                        outA.println();
                        headerWriter.println();
                        for (int i = 0; i < ca.getNCells(); i++) {
                            for (int j = 0; j < nn; j++)
                                outA.printf("%10d ", nodes[nn * i + j]);
                            if (cellArray.getDataIndices() != null)
                                outA.printf("%10d ", cellArray.getDataIndices()[i]);
                            if (cellArray.getOrientations() != null)
                                outA.print(cellArray.getOrientations()[i] == 1 ? "         1" : "         0");
                            outA.println();
                        }
                    }
                }
                if (cellSet.getNComponents() != 0) {
                    Set<Float> tSteps = new HashSet<>();
                    for (DataArray cellDA : cellSet.getComponents()) {
                        for (Float t : cellDA.getTimeSeries()) {
                            tSteps.add(t);
                        }
                    }
                    float[] cellSetTimeSteps = new float[tSteps.size()];
                    int i = 0;
                    for (Float t : tSteps) {
                        cellSetTimeSteps[i] = t;
                        i += 1;
                    }
                    Arrays.sort(cellSetTimeSteps);
                    for (int step = 0; step < cellSetTimeSteps.length; step++)
                        outputASCIITimestep(cellSet, headerWriter, outA, cellSetTimeSteps[step]);
                }
            }
            outA.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean writeField()
    {
        return writeField(irregularInField, params.getFileName(), params.isAscii(), params.isSingleFile());
    }

    public boolean writeField(IrregularField irregularInField, String fileName, boolean ascii, boolean single)
    {
        if (irregularInField == null)
            return false;
        outFileName = fileName;
        genFileName = fileName;
        DataArray da;

        if (outFileName.endsWith(".vnf"))
            genFileName = outFileName.substring(0, outFileName.lastIndexOf(".vnf"));
        else
            outFileName = genFileName + ".vnf";
        File outFile = new File(outFileName);
        
        if (!outFile.getParentFile().canWrite()) {
            JOptionPane.showMessageDialog(null, "Cannot write file (check write permissions)");
            return false;
        }       
        if (outFile.exists()) {
            Object ans = JOptionPane.showConfirmDialog(null, "File "+outFile.getName()+" exists.\nOwerwrite?", "", 
                                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ans instanceof Integer && (Integer) ans != JOptionPane.YES_OPTION)
                return false;
        }
        
        File outDataFile;
        if (ascii) {
            outDataFile = new File(genFileName + ".txt");
        } else {
            outDataFile = new File(genFileName + ".vnd");
        }
        if (outDataFile.exists()) {
            Object ans = JOptionPane.showConfirmDialog(null, 
                               "Data file " + outDataFile.getName() +
                               " exists in the selected target directory\n" +
                               "and may be referenced by other VNF files.\n" + 
                               "This operation will overwrite this data file.\nContinue?", "", 
                               JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ans instanceof Integer && (Integer) ans != JOptionPane.YES_OPTION)
                return false;
        }   
        

        try {
            headerWriter = new PrintWriter(new FileOutputStream(outFile));
            headerWriter.println("#VisNow irregular field");
            if (irregularInField.getName() != null)
                headerWriter.print("field \"" + irregularInField.getName() + "\"");
            headerWriter.print(", nnodes = " + irregularInField.getNNodes());
            if (irregularInField.hasMask())
                headerWriter.print(", mask");
            if (irregularInField.getUserData() != null) {
                headerWriter.print(", user:");
                String[] udata = irregularInField.getUserData();
                for (int j = 0; j < udata.length; j++) {
                    if (j > 0)
                        headerWriter.print(";");
                    headerWriter.print("\"" + udata[j] + "\"");
                }
            }
            headerWriter.println();
            float[][] userExtents = irregularInField.getPreferredPhysicalExtents();
            String[] cu = inField.getCoordsUnits();
            if (cu == null || cu.length != 3)
                cu = new String[]{"", "", ""};
            headerWriter.printf(Locale.US, "user extent x %10.4e %10.4e %s%n", userExtents[0][0], userExtents[1][0], cu[0]);
            headerWriter.printf(Locale.US, "user extent y %10.4e %10.4e %s%n", userExtents[0][1], userExtents[1][1], cu[1]);
            headerWriter.printf(Locale.US, "user extent z %10.4e %10.4e %s%n", userExtents[0][2], userExtents[1][2], cu[2]);
            int maxCmpNameLen = 0;
            for (int i = 0; i < irregularInField.getNComponents(); i++)
                if (irregularInField.getComponent(i).isNumeric() &&
                     irregularInField.getComponent(i).getName().length() > maxCmpNameLen)
                    maxCmpNameLen = irregularInField.getComponent(i).getName().length();
            for (int i = 0; i < irregularInField.getNComponents(); i++) {
                da = irregularInField.getComponent(i);
                if (da.isNumeric())
                    writeDataArrayDescription("", headerWriter, maxCmpNameLen, da);
            }
            for (CellSet cellSet : irregularInField.getCellSets()) {
                maxCmpNameLen = 0;
                int nData = 0;
                for (int i = 0; i < cellSet.getNComponents(); i++)
                    if (cellSet.getComponent(i).isNumeric()) {
                        nData += 1;
                        if (cellSet.getComponent(i).getName().length() > maxCmpNameLen)
                            maxCmpNameLen = cellSet.getComponent(i).getName().length();
                    }
                headerWriter.print("CellSet " + StringUtils.replaceSpecCharsBy_(cellSet.getName()));
                if (nData > 0)
                    headerWriter.println(", nData " + cellSet.getComponent(0).getNElements());
                else
                    headerWriter.println();
                String filler = "             ";
                CellType[] cellTypes = Cell.getProperCellTypes();
                for (CellType cellType : cellTypes) {
                    if (cellSet.getCellArray(cellType) != null) {
                        CellArray cellArray = cellSet.getCellArray(cellType);
                        if (cellArray.getNCells() > 1)
                            headerWriter.printf("%s%s%7d%n", cellType.getPluralName(),
                                                filler.substring(0, 12 - cellType.getPluralName().length()),
                                                cellArray.getNCells());
                        else
                            headerWriter.printf("%s%s%7d%n", cellType.getName(),
                                                filler.substring(0, 12 - cellType.getName().length()),
                                                cellArray.getNCells());
                    }
                }
                for (int i = 0; i < cellSet.getNComponents(); i++) {
                    da = cellSet.getComponent(i);
                    if (da.isNumeric())
                        writeDataArrayDescription("", headerWriter, maxCmpNameLen, da);
                }
            }
            String sName = outFile.getName();
            if (irregularInField.getNNodes() < 500 || ascii)
                writeASCII(irregularInField, genFileName, headerWriter);
            else
                writeBinary(irregularInField, genFileName, headerWriter);
            headerWriter.close();
            return true;
        } catch (FileNotFoundException e) {
            LOGGER.error("Error writing field", e);
            return false;
        }
    }

}
