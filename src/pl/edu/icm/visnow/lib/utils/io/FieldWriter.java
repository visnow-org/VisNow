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

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.util.Locale;
import javax.imageio.stream.FileImageOutputStream;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jscic.DataContainer;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.dataarrays.ComplexDataArray;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public abstract class FieldWriter
{

    protected Field inField = null;
    protected final File headerFile;
    protected final File dataFile;
    protected boolean overwrite;
    protected PrintWriter headerWriter;
    protected PrintWriter contentWriter;
    protected FileImageOutputStream contentOutput;
    protected MemoryMappedFileWriter largeContentOutput;

    /**
     * Creates a new instance of FieldWriter.
     *
     * @param field    field
     * @param headerFile header file
     * @param dataFile   data file
     * @param overwrite  if true, then existing header and data files will be overwritten
     *
     * @throws FileAlreadyExistsException if overwrite == false and output files already exist.
     * @throws FileSystemException        if cannot write to output files.
     */
    public FieldWriter(Field field, File headerFile, File dataFile, boolean overwrite) throws FileSystemException
    {
        this.inField = field;
        this.overwrite = overwrite;
        this.headerFile = headerFile;
        this.dataFile = dataFile;
        if (this.headerFile != null) {
            if (this.headerFile.isDirectory()) {
                throw new IllegalArgumentException("Expected file instead of directory.");
            }
            if (!this.headerFile.getParentFile().canWrite()) {
                throw new FileSystemException("cannot write to file " + this.headerFile.getAbsolutePath());
            }
            if (this.overwrite == false && this.headerFile.exists()) {
                throw new FileAlreadyExistsException(this.headerFile.getAbsolutePath());
            }

        }
        if (this.dataFile.isDirectory()) {
            throw new IllegalArgumentException("Expected file instead of directory.");
        }
        if (!this.dataFile.getParentFile().canWrite()) {
            throw new FileSystemException("cannot write to file " + this.dataFile.getAbsolutePath());
        }
        if (this.overwrite == false && this.dataFile.exists()) {
            throw new FileAlreadyExistsException(this.dataFile.getAbsolutePath());
        }
    }

    /**
     * Writes a field to file(s).
     *
     * @return true if the operation was successful, false otherwise
     */
    public abstract boolean writeField();
        
    protected static void writeAsciiData(PrintWriter contentWriter, int nRows, int nCols, LargeArray[] arrays, DataArrayType[] types, int[] ind, int[] vlens)
    {
        for (int k = 0; k < nRows; k++) {
            for (int l = 0; l < nCols; l++) {
                switch (types[l]) {
                    case FIELD_DATA_LOGIC:
                        contentWriter.print(arrays[l].getBoolean(ind[l]) ? "1\t" : "0\t");
                        break;
                    case FIELD_DATA_BYTE:
                        contentWriter.printf(Locale.US, "%3d\t", arrays[l].getUnsignedByte(ind[l]) & 0xff);
                        break;
                    case FIELD_DATA_SHORT:
                        contentWriter.printf(Locale.US, "%4d\t", arrays[l].getShort(ind[l]));
                        break;
                    case FIELD_DATA_INT:
                        contentWriter.printf(Locale.US, "%6d\t", arrays[l].getInt(ind[l]));
                        break;
                    case FIELD_DATA_LONG:
                        contentWriter.printf(Locale.US, "%6d\t", arrays[l].getLong(ind[l]));
                        break;
                    case FIELD_DATA_FLOAT:
                        contentWriter.printf(Locale.US, "%10.4e\t", arrays[l].getFloat(ind[l]));
                        break;
                    case FIELD_DATA_DOUBLE:
                        contentWriter.printf(Locale.US, "%13.6e\t", arrays[l].getDouble(ind[l]));
                        break;
                    case FIELD_DATA_COMPLEX:
                        contentWriter.printf(Locale.US, "%10.4e\t", arrays[l].getFloat(ind[l]));
                        contentWriter.printf(Locale.US, "%10.4ef\t", arrays[l + 1].getFloat(ind[l + 1]));
                        ind[l + 1] += vlens[l + 1];
                    default:
                }
                ind[l] += vlens[l];
            }
            contentWriter.println();
        }
    }
    
    protected static void writeAsciiTimestep(DataContainer container, PrintWriter headerWriter, PrintWriter contentWriter, float t)
    {
        headerWriter.println("skip 1");
        int nCols = 0;
        if (container instanceof Field) {
            Field field = (Field)container;
            if (field.isMaskTimestep(t)) {
                headerWriter.print("mask, ");
                contentWriter.printf(Locale.US, "mask");
                nCols += 1;
            }
            if (field.isCoordTimestep(t)) {
                headerWriter.print("coords, ");
                contentWriter.printf(Locale.US, "%" + (10 * 3 - 2) + "s  ", "coordinates");
                nCols += 3;
            }
        }
        int iOut = 0;
        for (int i = 0; i < container.getNComponents(); i++) {
            DataArray da = container.getComponent(i);
            if (!da.isNumeric() || !da.isTimestep(t))
                continue;
            if (da.getType() == DataArrayType.FIELD_DATA_COMPLEX)
                nCols += 2 * da.getVectorLength();
            else
                nCols += da.getVectorLength();
            if (iOut > 0)
                headerWriter.print(", ");
            headerWriter.print(da.getName().replace(' ', '_').replace('.', '_'));
            contentWriter.print("" + da.getName().replace(' ', '_').replace('.', '_') + "\t");
            iOut += 1;
        }
        contentWriter.println();
        headerWriter.println();
        LargeArray[]   arrays = new LargeArray[nCols];
        DataArrayType[] types = new DataArrayType[nCols];
        int[] vlens = new int[nCols];
        int[] ind   = new int[nCols];
        int iCol = 0;

        if (container instanceof Field) {
            Field field = (Field)container;
            if (field.isMaskTimestep(t)) {
                types[iCol] = DataArrayType.FIELD_DATA_LOGIC;
                ind[iCol] = 0;
                vlens[iCol] = 1;
                arrays[iCol] = field.getCurrentMask();
                iCol += 1;
            }
            if (field.isCoordTimestep(t))
                for (int j = 0; j < 3; j++, iCol++) {
                    types[iCol] = DataArrayType.FIELD_DATA_FLOAT;
                    ind[iCol] = j;
                    vlens[iCol] = 3;
                    arrays[iCol] = field.getCurrentCoords();
                }
        }
        for (int i = 0; i < container.getNComponents(); i++) {
            DataArray da = container.getComponent(i);
            if (!da.isNumeric() || !da.isTimestep(t))
                continue;
            for (int j = 0; j < da.getVectorLength(); j++) {
                if (da instanceof ComplexDataArray){
                    types[iCol] = types[iCol + 1] = DataArrayType.FIELD_DATA_FLOAT;
                    ind[iCol]   = ind[iCol + 1]   = j;
                    vlens[iCol] = vlens[iCol + 1] = da.getVectorLength();
                    arrays[iCol]     = ((ComplexDataArray)da).getFloatRealArray();
                    arrays[iCol + 1] = ((ComplexDataArray)da).getFloatImaginaryArray();
                    iCol += 2;
                }
                else {
                    types[iCol] = da.getType();
                    ind[iCol] = j;
                    vlens[iCol] = da.getVectorLength();
                    arrays[iCol]     = da.getRawArray();
                    iCol += 1;
                }    
            }
        }
        writeAsciiData(contentWriter, (int)container.getNElements(), nCols, arrays, types, ind, vlens);
    }
    
    protected static void writeAsciiDataSection(DataContainer container, PrintWriter headerWriter, 
                                                PrintWriter contentWriter)
              throws IOException
    {
        float[] timeSteps = container.getTimesteps();
        if (timeSteps.length == 1) 
            writeAsciiTimestep(container, headerWriter, contentWriter, timeSteps[0]);
        else
            for (int step = 0; step < timeSteps.length; step++) {
                float t = timeSteps[step];
                headerWriter.println("timestep " + t);
                writeAsciiTimestep(container, headerWriter, contentWriter, t);
                headerWriter.println("end");
            }
    }
     
    protected static void writeBinaryTimestep(DataContainer container, PrintWriter headerWriter, 
                                              MemoryMappedFileWriter contentWriter, float t)
              throws IOException
    {
        if (container instanceof Field) {
            Field field = (Field)container;
            if (field.isMaskTimestep(t)) {
                headerWriter.print("mask, ");
                LogicLargeArray mask = field.getCurrentMask();
                contentWriter.writeLogicLargeArray(mask, 0, mask.length());
            }
            if (field.isCoordTimestep(t)) {
                headerWriter.println("coords");
                FloatLargeArray coords = field.getCurrentCoords();
                contentWriter.writeFloatLargeArray(coords, 0, coords.length());
            }
            for (int i = 0; i < field.getNComponents(); i++) {
                DataArray da = field.getComponent(i);
                if (!da.isNumeric() || !da.isTimestep(t))
                    continue;
                headerWriter.println(da.getName().replace(' ', '_').replace('.', '_'));
                long length = da.getNElements() * da.getVectorLength();
                contentWriter.writeLargeArray(da.getRawArray(t), 0, length);
            }
        }
    }
    
    protected static void writeBinaryDataSection(DataContainer container, PrintWriter headerWriter, 
                                              MemoryMappedFileWriter contentWriter)
              throws IOException
    {
        float[] timeSteps = container.getTimesteps();
        if (timeSteps.length == 1) 
            writeBinaryTimestep(container, headerWriter, contentWriter, timeSteps[0]);
        else
            for (int step = 0; step < timeSteps.length; step++) {
                float t = timeSteps[step];
                headerWriter.println("timestep " + t);
                writeBinaryTimestep(container, headerWriter, contentWriter, t);
                headerWriter.println("end");
            }
    }
    
    protected static void writeExtentsToHeader(PrintWriter headerWriter, Field field)
    {
        float[][] userExtents = field.getPreferredPhysicalExtents();
        if (field.getCoordsUnits() != null && field.getCoordsUnits().length == 3) {
            String[] cu = field.getCoordsUnits();
            headerWriter.printf(Locale.US, "user extent x %10.4e %10.4e %s%n", userExtents[0][0], userExtents[1][0], cu[0]);
            headerWriter.printf(Locale.US, "user extent y %10.4e %10.4e %s%n", userExtents[0][1], userExtents[1][1], cu[1]);
            headerWriter.printf(Locale.US, "user extent z %10.4e %10.4e %s%n", userExtents[0][2], userExtents[1][2], cu[2]);
        } else {
            headerWriter.printf(Locale.US, "user extent x %10.4e %10.4e%n", userExtents[0][0], userExtents[1][0]);
            headerWriter.printf(Locale.US, "user extent y %10.4e %10.4e%n", userExtents[0][1], userExtents[1][1]);
            headerWriter.printf(Locale.US, "user extent z %10.4e %10.4e%n", userExtents[0][2], userExtents[1][2]);
        }
    }
    
    protected static int maxComponentNameLength(DataContainer container)
    {
        int maxCmpNameLen = 0;
        for (DataArray component : container.getComponents()) 
            if (component.isNumeric() && component.getName().length() > maxCmpNameLen)
                maxCmpNameLen = component.getName().length();
        return maxCmpNameLen;
    }

    protected static void writeDataArrayDescription(PrintWriter headerWriter, String prefix, int maxCmpNameLen, DataArray da)
    {
        headerWriter.printf(Locale.US, "component %" + (maxCmpNameLen + prefix.length()) + "s %7s",
                            prefix + da.getName().replaceAll("\\s", "_").replaceAll(",", "").replaceAll("\\.", "").replaceAll("=", "").replaceAll(":", ""),
                            da.getType().toString());
        if (da.getVectorLength() > 1) {
            if (da.getMatrixDims()[0] != da.getVectorLength()) {
                headerWriter.print(", array  " + da.getMatrixDims()[0]);
                if (da.isSymmetric())
                    headerWriter.print(", sym");
            } else
                headerWriter.print(", vector " + da.getVectorLength());
        }
        else 
            headerWriter.print("           ");
        if (da.getUnit() != null && !da.getUnit().isEmpty())
            headerWriter.printf(", unit %7s", da.getUnit());
        headerWriter.printf(", min %10.4e", da.getPreferredMinValue());
        headerWriter.printf(", max %10.4e", da.getPreferredMaxValue());
        headerWriter.printf(", phys_min %10.4e", da.getPreferredPhysMinValue());
        headerWriter.printf(", phys_max %10.4e", da.getPreferredPhysMaxValue());
        switch (da.getDataOutsideRangeAction()) {
            case LEAVE:
                break;
            case CLAMP:
                headerWriter.print(", out_of_range clamp");
                break;
            case MASK_OUT:
                headerWriter.print(", out_of_range mask_out");
                break;
        }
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

}
