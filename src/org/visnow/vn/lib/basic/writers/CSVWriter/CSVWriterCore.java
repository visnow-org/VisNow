/* VisNow
   Copyright (C) 2006-2019 University of Warsaw, ICM
   Copyright (C) 2020 onward visnow.org
   All rights reserved. 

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
package org.visnow.vn.lib.basic.writers.CSVWriter;

import java.io.File;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.dataarrays.DataArray;
import com.univocity.parsers.csv.CsvWriter;
import com.univocity.parsers.csv.CsvWriterSettings;
import com.univocity.parsers.tsv.TsvWriter;
import com.univocity.parsers.tsv.TsvWriterSettings;
import java.util.ArrayList;
import java.util.List;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.TimeData;
import org.visnow.jscic.dataarrays.DataArrayType;

/**
 * Static methods for writing CSV files.
 *
 * @author Piotr Wendykier (p.wendykier@uksw.edu.pl)
 */
public class CSVWriterCore
{

    private static CsvWriterSettings generateCsvSettings(String fieldDelimiter, String nullValue, String emptyValue)
    {
        CsvWriterSettings writerSettings = new CsvWriterSettings();
        if (!(fieldDelimiter == null || fieldDelimiter.isEmpty())) {
            writerSettings.getFormat().setDelimiter(fieldDelimiter);
        }
        if (nullValue != null && !nullValue.isEmpty()) {
            writerSettings.setNullValue(nullValue);
        }
        if (emptyValue != null && !emptyValue.isEmpty()) {
            writerSettings.setEmptyValue(emptyValue);
        }
        return writerSettings;
    }

    private static TsvWriterSettings generateTsvSettings(String nullValue, String emptyValue)
    {
        TsvWriterSettings writerSettings = new TsvWriterSettings();
        if (nullValue != null && !nullValue.isEmpty()) {
            writerSettings.setNullValue(nullValue);
        }
        if (emptyValue != null && !emptyValue.isEmpty()) {
            writerSettings.setEmptyValue(emptyValue);
        }
        return writerSettings;
    }

    /**
     * Writes RegualarField to a CSV or TSV file.
     * Only 1D and 2D fields without explicit corrdinates are supported.
     * Only the current time value is stored in a file.
     *
     * @param field          field
     * @param columnLabels   column labels, can be null
     * @param rowLabels      row labels, can be null
     * @param componentIndex index of the field component that will be written to a file
     * @param path           output file path
     * @param fieldDelimiter field delimeter, if null, then CSV file is created
     *
     * @return true, if the operation was successful, false otherwise
     *
     */
    public static boolean writeField(RegularField field, RegularField columnLabels, RegularField rowLabels, int componentIndex, String path, String fieldDelimiter)
    {
        if (field == null || field.getDimNum() > 2 || componentIndex < 0 || componentIndex >= field.getNComponents() || path == null || path.isEmpty()) {
            return false;
        }
        DataArray da = field.getComponent(componentIndex);
        DataArray columnLabelsDa = columnLabels != null ? columnLabels.getComponent(0) : null;
        DataArray rowLabelsDa = rowLabels != null ? rowLabels.getComponent(0) : null;
        return writeDataArray(da, field.getLDims(), columnLabelsDa, rowLabelsDa, path, fieldDelimiter);
    }

    /**
     * Writes DataArray to a CSV or TSV file.
     * ObjectDataArray is not supported.
     * Only the current time value is stored in a file. *
     *
     * @param da             data array
     * @param fieldDims      field dimensions, must be of length 1 or 2
     * @param columnLabels   column labels, can be null
     * @param rowLabels      row labels, can be null
     * @param path           output file path
     * @param fieldDelimiter field delimeter, if null, then CSV file is created
     *
     * @return true, if the operation was successful, false otherwise
     *
     */
    public static boolean writeDataArray(DataArray da, long[] fieldDims, DataArray columnLabels, DataArray rowLabels, String path, String fieldDelimiter)
    {
        if (da == null || da.getType() == DataArrayType.FIELD_DATA_OBJECT || da.getVectorLength() > 1 || fieldDims == null || fieldDims.length < 1 || fieldDims.length > 2 || path == null || path.isEmpty()) {
            return false;
        }
        if (fieldDelimiter != null && fieldDelimiter.equals("\\t")) {
            return writeTsvDataArray(da, fieldDims, columnLabels, rowLabels, path);
        } else {
            return writeCsvDataArray(da, fieldDims, columnLabels, rowLabels, path, fieldDelimiter);
        }
    }

    /**
     * Writes DataArray to a CSV file.
     * ObjectDataArray is not supported.
     * Only the current time value is stored in a file.
     *
     * @param da             data array
     * @param fieldDims      field dimensions, must be of length 1 or 2
     * @param columnLabels   column labels, can be null
     * @param rowLabels      row labels, can be null
     * @param path           output file path
     * @param fieldDelimiter field delimeter, can be null
     *
     * @return true, if the operation was successful, false otherwise
     *
     */
    public static boolean writeCsvDataArray(DataArray da, long[] fieldDims, DataArray columnLabels, DataArray rowLabels, String path, String fieldDelimiter)
    {
        if (da == null || da.getType() == DataArrayType.FIELD_DATA_OBJECT || da.getVectorLength() > 1 || fieldDims == null || fieldDims.length < 1 || fieldDims.length > 2 || path == null || path.isEmpty()) {
            return false;
        }
        CsvWriter writer = null;
        try {
            CsvWriterSettings settings = generateCsvSettings(fieldDelimiter, null, null);
            writer = new CsvWriter(new File(path), settings);
            String[] columnLabelsStr = null;
            String[] rowLabelsStr = null;
            int rows, columns;
            TimeData timeData = da.getTimeData();
            ArrayList<Float> timeSeries = timeData.getTimesAsList();
            int timeColumn = timeSeries.size() > 1 ? 1 : 0;
            if (fieldDims.length == 2) {
                columns = (int) fieldDims[0];
                rows = (int) fieldDims[1];
            } else {
                columns = 1;
                rows = (int) fieldDims[0];
            }

            if (rowLabels != null && rowLabels.getVectorLength() == 1 && rowLabels.getNElements() == rows) {
                rowLabelsStr = new String[rows];
                LargeArray la = rowLabels.getRawArray();
                for (int j = 0; j < rows; j++) {
                    rowLabelsStr[j] = la.get(j).toString();
                }
            }
            int rowLabelsColumn = rowLabelsStr != null ? 1 : 0;
            if (columnLabels != null && columnLabels.getVectorLength() == 1 && columnLabels.getNElements() == columns) {
                columnLabelsStr = new String[columns + timeColumn + rowLabelsColumn];
                LargeArray la = columnLabels.getRawArray();
                if(rowLabelsColumn == 1) {
                    columnLabelsStr[0] = "";    
                }
                for (int j = rowLabelsColumn; j < rowLabelsColumn + columns; j++) {
                    columnLabelsStr[j] = la.get(j - rowLabelsColumn).toString();
                }
                if (timeColumn == 1) {
                    columnLabelsStr[rowLabelsColumn + columns] = "Time";
                }
                writer.writeHeaders(columnLabelsStr);
            }

            
            for (Float time : timeSeries) {
                LargeArray data = timeData.getValue(time);
                if (da.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                    for (int i = 0; i < rows; i++) {
                        if (rowLabelsStr != null) {
                            writer.addValue(rowLabelsStr[i]);
                        }
                        for (int j = 0; j < columns; j++) {
                            float[] elem = (float[]) data.get(i * columns + j);
                            writer.addValue(complexToString(elem));
                        }
                        if (timeColumn == 1) {
                            writer.addValue(time);
                        }
                        writer.writeValuesToRow();
                    }
                } else {
                    for (int i = 0; i < rows; i++) {
                        if (rowLabelsStr != null) {
                            writer.addValue(rowLabelsStr[i]);
                        }
                        for (int j = 0; j < columns; j++) {
                            Object elem = data.get(i * columns + j);
                            writer.addValue(elem);
                        }
                        if (timeColumn == 1) {
                            writer.addValue(time);
                        }
                        writer.writeValuesToRow();
                    }
                }
            }
            writer.close();
            return true;
        } catch (Exception ex) {
            if (writer != null) {
                writer.close();
            }
            return false;
        }
    }

    /**
     * Writes DataArray to a TSV file.
     * ObjectDataArray is not supported.
     * Only the current time value is stored in a file.
     *
     * @param da           data array
     * @param fieldDims    field dimensions, must be of length 1 or 2
     * @param columnLabels column labels, can be null
     * @param rowLabels    row labels, can be null
     * @param path         output file path
     *
     * @return true, if the operation was successful, false otherwise
     *
     */
    public static boolean writeTsvDataArray(DataArray da, long[] fieldDims, DataArray columnLabels, DataArray rowLabels, String path)
    {
        if (da == null || da.getType() == DataArrayType.FIELD_DATA_OBJECT || da.getVectorLength() > 1 || fieldDims == null || fieldDims.length < 1 || fieldDims.length > 2 || path == null || path.isEmpty()) {
            return false;
        }
        TsvWriter writer = null;
        try {
            TsvWriterSettings settings = generateTsvSettings(null, null);
            writer = new TsvWriter(new File(path), settings);
            String[] columnLabelsStr = null;
            String[] rowLabelsStr = null;
            int rows, columns;
            TimeData timeData = da.getTimeData();
            ArrayList<Float> timeSeries = timeData.getTimesAsList();
            int timeColumn = timeSeries.size() > 1 ? 1 : 0;
            if (fieldDims.length == 2) {
                columns = (int) fieldDims[0];
                rows = (int) fieldDims[1];
            } else {
                columns = 1;
                rows = (int) fieldDims[0];
            }

            if (columnLabels != null && columnLabels.getVectorLength() == 1 && columnLabels.getNElements() == columns) {
                columnLabelsStr = new String[columns + timeColumn];
                LargeArray la = columnLabels.getRawArray();
                for (int j = 0; j < columns; j++) {
                    columnLabelsStr[j] = la.get(j).toString();
                }
                if (timeColumn == 1) {
                    columnLabelsStr[columns] = "Time";
                }
                writer.writeHeaders(columnLabelsStr);
            }

            if (rowLabels != null && rowLabels.getVectorLength() == 1 && rowLabels.getNElements() == rows) {
                rowLabelsStr = new String[rows];
                LargeArray la = rowLabels.getRawArray();
                for (int j = 0; j < rows; j++) {
                    rowLabelsStr[j] = la.get(j).toString();
                }
            }

            for (Float time : timeSeries) {
                LargeArray data = timeData.getValue(time);
                if (da.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                    for (int i = 0; i < rows; i++) {
                        if (rowLabelsStr != null) {
                            writer.addValue(rowLabelsStr[i]);
                        }
                        for (int j = 0; j < columns; j++) {
                            float[] elem = (float[]) data.get(i * columns + j);
                            writer.addValue(complexToString(elem));
                        }
                        if (timeColumn == 1) {
                            writer.addValue(time);
                        }
                        writer.writeValuesToRow();
                    }
                } else {
                    for (int i = 0; i < rows; i++) {
                        if (rowLabelsStr != null) {
                            writer.addValue(rowLabelsStr[i]);
                        }
                        for (int j = 0; j < columns; j++) {
                            Object elem = data.get(i * columns + j);
                            writer.addValue(elem);
                        }
                        if (timeColumn == 1) {
                            writer.addValue(time);
                        }
                        writer.writeValuesToRow();
                    }
                }
            }
            writer.close();
            return true;
        } catch (Exception ex) {
            if (writer != null) {
                writer.close();
            }
            return false;
        }
    }

    private static String complexToString(float[] c)
    {
        StringBuilder sb = new StringBuilder(Float.toString(c[0]));
        if (c[1] >= 0) {
            sb.append("+");
        }
        sb.append(Float.toString(c[1]));
        sb.append("I");
        return sb.toString();
    }
}
