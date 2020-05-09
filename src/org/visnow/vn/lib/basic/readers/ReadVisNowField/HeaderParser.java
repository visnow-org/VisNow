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

package org.visnow.vn.lib.basic.readers.ReadVisNowField;

import java.io.File;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.Vector;
import org.apache.log4j.Logger;
import org.visnow.jscic.DataContainer;
import org.visnow.jscic.Field;
import static org.visnow.jscic.dataarrays.DataArrayType.*;
import org.visnow.jscic.dataarrays.ByteDataArray;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.jscic.dataarrays.DataArraySchema.DataOutsideRangeAction;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.jscic.dataarrays.DoubleDataArray;
import org.visnow.jscic.dataarrays.FloatDataArray;
import org.visnow.jscic.dataarrays.IntDataArray;
import org.visnow.jscic.dataarrays.ShortDataArray;
import org.visnow.jscic.dataarrays.StringDataArray;
import org.visnow.vn.gui.widgets.FileErrorFrame;
import static org.visnow.vn.lib.basic.readers.ReadVisNowField.SectionModel.typeLengths;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.ComponentIOSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.DataElementIOSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.DataFileSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.ErrorMessage;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.FieldIOSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.FilePartSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.FileSectionSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.SkipSchema;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.TimestepSchema;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
abstract public class HeaderParser
{
    private static final Logger LOGGER = Logger.getLogger(HeaderParser.class);
    public static enum ParseResult {EMPTY, ACCEPTED, BREAK, UNKNOWN, EOF, ERROR};
    public static final DataArrayType[] ALLOWED_TYPES =  new DataArrayType[]{
            FIELD_DATA_LOGIC,
            FIELD_DATA_BYTE,
            FIELD_DATA_SHORT,
            FIELD_DATA_INT,
            FIELD_DATA_FLOAT,
            FIELD_DATA_DOUBLE,
            FIELD_DATA_COMPLEX,
            FIELD_DATA_STRING};
    protected String[] entries;
    protected String line;
    String[] stringsInLine;
    protected LineNumberReader r;
    protected Field field;
    protected String[] names;
    protected DataArrayType[] types;
    protected int[] vlens;
    protected String fileName;
    protected File headerFile;
    protected FileErrorFrame errorFrame = null;
    protected boolean parsingTimestep = false;
    protected boolean errorFlag = false;
    private boolean rangesSet = false;

    public HeaderParser(LineNumberReader r, File headerFile, String fileName, FileErrorFrame errorFrame)
    {
        this.r = r;
        this.headerFile = headerFile;
        this.fileName = fileName;
        this.errorFrame = errorFrame;
    }

    protected void outputError(String text, String fname, int lineNumber, Exception e)
    {
        ErrorMessage.outputError(errorFrame, text, fname, lineNumber, e);
    }

    protected String nextLine()
    {
        String lineIn = "";
        try {
            while (lineIn != null && (lineIn.isEmpty() || lineIn.startsWith("#")))
                lineIn = r.readLine();
        } catch (IOException ex) {
            outputError("line could not be read ", fileName, r.getLineNumber(), null);
            errorFlag = true;
        }
        return lineIn;
    }

    public ParseResult processLine(String lineIn, String[] acceptStrings, String[] endStrings, Vector<String[]> result)
    {
        if (result == null) {
            outputError("bad keyword in ", fileName, r.getLineNumber(), null);
            errorFlag = true;
            return ParseResult.ERROR;
        }
        if (lineIn == null)
            return ParseResult.EOF;
        if (lineIn.isEmpty() || lineIn.startsWith("#"))
            return ParseResult.EMPTY;
        for (String s : endStrings)
            if (lineIn.startsWith(s))
                return ParseResult.BREAK;
        Vector<String> substrings = new Vector<String>();
        lineIn = findSubstrings(lineIn.trim(), substrings).replaceFirst("#.*", "");
        stringsInLine = new String[substrings.size()];
        for (int i = 0; i < substrings.size(); i++)
            stringsInLine[i] = substrings.get(i);
        String ll = lineIn.replaceFirst("\"", "");
        for (String s : acceptStrings)
            if (DataArraySchema.correctDataArrayName(ll).toLowerCase().startsWith(s.toLowerCase())) {
                splitLine(ll, substrings, result);
                return ParseResult.ACCEPTED;
            }
        return ParseResult.UNKNOWN;
    }

    /**
     * finds all quote enclosed substrings in processedLine[0] and replaces each such
     * substring by __n, where n is its number
     * <p>
     * @param processedLine - size 1 array containing processed string; on exit,
     *                      processedLine[0] has all quota enclosed substring replaced by __0, __1,...
     * @param substrings    vector of substrings found in the processed string
     * <p>
     * @return processedLine after substitution
     */
    public static String findSubstrings(String processedLine, Vector<String> substrings)
    {
        String[] stringsInLine = processedLine.split("\"");
        substrings.clear();
        if (stringsInLine.length >= 2) {
            for (int i = 1; i < stringsInLine.length; i += 2) {
                substrings.add(stringsInLine[i]);
                processedLine = processedLine.replaceFirst("\"[^\"]*\"", "__" + (i / 2));
            }
        }
        return processedLine;
    }

    /**
     * splits line into comma separated sections and splits each section into space separated tokens
     * <p>
     * @param line       processed line
     * @param substrings vector of substrings substituted by __n in the string line
     * @param result     vector of line sections split into tokens
     */
    public static void splitLine(String line, Vector<String> substrings, Vector<String[]> result)
    {
        String[] entries = line.split("\\s*,\\s*");
        if (entries == null || entries.length < 1)
            return;
        result.clear();
        for (String entry : entries) {
            String[] res = entry.split("[=\\s]+");
//            res[0] = res[0].toLowerCase();
            for (int i = 0; i < res.length; i++)
                if (res[i].startsWith("__"))
                    try {
                        int k = Integer.parseInt(res[i].substring(2));
                        res[i] = substrings.get(k);
                    } catch (NumberFormatException e) {
                    }
            result.add(res);
        }
    }
    
    protected int getComponentIndex(DataContainer d, String s)
    {
        if (s == null || s.isEmpty() || d == null || d.isEmpty())
            return -1;
        for (int i = 0; i < d.getNComponents(); i++)
            if (s.equalsIgnoreCase(d.getComponent(i).getName()))
                return i;
        return -1;
    }
    
    public class FieldUnits
    {
        public final String[] geomUnits;
        public final String timeUnit;

        public FieldUnits(String[] geomUnits, String timeUnit) {
            this.geomUnits = geomUnits;
            this.timeUnit = timeUnit;
        }
    }
    
    protected FieldUnits parseUnitsEntry(String line)
    {
        if (!line.startsWith("unit"))
            return null;
        Vector<String> substrings = new Vector<>();
        Vector<String[]> result = new Vector<>();
        splitLine(line, substrings, result);
        String[] res0 = result.get(0);
        String[] res0s = new String[res0.length - 1];
        for (int i = 0; i < res0.length - 1; i++)
            res0s[i] = res0[i + 1];
        result.set(0, res0s);
        String timeUnit = "";
        String geomUnit = "";
        String xUnit = "", yUnit = "", zUnit = "";
        for (String[] res : result)
            if (res.length > 1) {
                if (res[0].startsWith("time"))
                    timeUnit = res[1];
                else if (res[0].startsWith("x"))
                    xUnit = res[1];  
                else if (res[0].startsWith("y"))
                    yUnit = res[1];  
                else if (res[0].startsWith("z"))
                    zUnit = res[1];  
                else if (res[0].startsWith("geom") || res[0].startsWith("coords") || res[0].startsWith("len") || res[0].startsWith("dist"))
                    geomUnit = res[1];  
            }
        if (!geomUnit.isEmpty())
            return new FieldUnits(new String[]{geomUnit, geomUnit, geomUnit}, timeUnit);
        else 
            return new FieldUnits(new String[]{xUnit, yUnit, zUnit}, timeUnit);
    }
    
    protected DataArray parseComponentEntry(String line, long nNodes, String fileName, FileErrorFrame errorFrame, int lineNumber)
    {
        Vector<String[]> res = new Vector<>();
        ParseResult result = processLine(line, new String[]{"comp", "cmp"}, new String[]{"file", "cell"}, res);
        if (result == ParseResult.ERROR) {
            outputError("bad keyword in ", fileName, r.getLineNumber(), null);
            errorFlag = true;
            return null;
        }
        if (result != ParseResult.ACCEPTED)
            return null;
        String name = res.get(0)[1];
        DataArrayType type = DataArrayType.FIELD_DATA_UNKNOWN;
        if (res.get(0).length > 2) {
            parse_type:
            for (DataArrayType allowed : ALLOWED_TYPES)
                for (String item : allowed.getNameAnalogies())
                    if (res.get(0)[2].startsWith(item)) {
                        type = allowed;
                        break parse_type;
                    }
        }
        if (type == DataArrayType.FIELD_DATA_UNKNOWN)  {
            outputError("data type specification missing ", fileName, lineNumber, null);
            errorFlag = true;
            return null;
        }
        String unit = "";
        int veclen = 1;
        int[] dims = new int[]{1};
        boolean symmetric = false;
        boolean isPreferredPhysMin = false, isPreferredPhysMax = false;
        double preferredPhysMin = 0, preferredPhysMax = 1;
        boolean isPreferredMin = false, isPreferredMax = false;
        double preferredMin = 0, preferredMax = 1;
        String[] userData = null;
        DataOutsideRangeAction dataOutsideRange = DataOutsideRangeAction.LEAVE;
        for (int i = 1; i < res.size(); i++) {
            String[] strings = res.get(i);
            dims[0] = -1;
            symmetric = true;
            try {
                if (strings[0].startsWith("vec") || strings[0].startsWith("vlen") && strings.length > 1)
                    veclen = Integer.parseInt(strings[1]);
                if (strings[0].startsWith("arr") && strings.length > 1) {
                    int d = strings.length - 1;
                    if (strings[1].startsWith("sym") && d >= 2) {
                        symmetric = true;
                        dims = new int[2];
                        dims[0] = dims[1] = Integer.parseInt(strings[2]);
                        veclen = (int) ((dims[0] * (dims[0] + 1)) / 2);
                    } else {
                        int vl = 1;
                        dims = new int[d];
                        for (int j = 0; j < d; j++) {
                            dims[j] = Integer.parseInt(strings[j + 1]);
                            vl *= dims[j];
                        }
                        veclen = vl;
                    }
                }

                if (strings[0].startsWith("unit") && strings.length > 1)
                    unit = strings[1].trim();
                if (strings[0].startsWith("type") && strings.length > 1) {
                    String val = strings[1].toLowerCase();
                    parse:
                    for (DataArrayType allowed : ALLOWED_TYPES)
                        for (String item : allowed.getNameAnalogies())
                            if (res.get(0)[2].startsWith(item)) {
                                type = allowed;
                                break parse;
                            }
                }
                if (strings[0].startsWith("user:")) {
                    userData = strings[0].substring(5).split(";");
                    for (int j = 0; j < userData.length; j++)
                        if (userData[j].startsWith("__"))
                            try {
                                int k = Integer.parseInt(userData[j].substring(2));
                                userData[j] = stringsInLine[k];
                            } catch (NumberFormatException e) {
                            }
                }
                if ((strings[0].startsWith("preferred_phys_min") || strings[0].startsWith("phys_min")) && strings.length > 1) {
                    isPreferredPhysMin = true;
                    preferredPhysMin = Double.parseDouble(strings[1]);
                }
                if ((strings[0].startsWith("preferred_phys_max") || strings[0].startsWith("phys_max")) && strings.length > 1) {
                    isPreferredPhysMax = true;
                    preferredPhysMax = Double.parseDouble(strings[1]);
                }
                if ((strings[0].startsWith("preferred_min") || strings[0].startsWith("min")) && strings.length > 1) {
                    isPreferredMin = true;
                    preferredMin = Double.parseDouble(strings[1]);
                }
                if ((strings[0].startsWith("preferred_max") || strings[0].startsWith("max"))&& strings.length > 1) {
                    isPreferredMax = true;
                    preferredMax = Double.parseDouble(strings[1]);
                }
            } catch (NumberFormatException e) {
                outputError("bad number in ", fileName, lineNumber, null);
                errorFlag = true;
                return null;
            }
        }

        DataArraySchema schema = new DataArraySchema(name, unit, userData, type, nNodes, veclen, false);
        rangesSet = false;
        if (isPreferredMin && isPreferredMax && isPreferredPhysMin && isPreferredPhysMax) {
            schema.setPreferredRanges(preferredMin, preferredMax, preferredPhysMin, preferredPhysMax);
            rangesSet = true;
        } else if (isPreferredMin && isPreferredMax) {
            schema.setPreferredRange(preferredMin, preferredMax);
            rangesSet = true;
        }
        schema.setMatrixProperties(dims, symmetric);
        return DataArray.create(schema);
    }

    protected SkipSchema parseSkipSection(String[] items)
    {
        try {
            int k = Integer.parseInt(items[1]);
            return new SkipSchema(k);
        } catch (NumberFormatException e) {
            if (items.length > 1)
                return new SkipSchema(items[1]);
        }
        return null;
    }

    protected TimestepSchema parseTimestepEntry(int fileType)
    {
        TimestepSchema timestep = null;
        Vector<String[]> res = new Vector<String[]>();
        ParseResult result = processLine(line, new String[]{"timestep"}, new String[]{"file", "end"}, res);
        switch (result) {
            case ACCEPTED:
                timestep = new TimestepSchema();
                if (res.get(0).length > 1)
                    try {
                        timestep.setTime(Float.parseFloat(res.get(0)[1]));
                    } catch (NumberFormatException e) {
                        outputError("time value format error", fileName, r.getLineNumber(), null);
                        return null;
                    }
                if (res.get(0).length > 2)
                    try {
                        timestep.setDt(Float.parseFloat(res.get(0)[2]));
                    } catch (NumberFormatException e) {
                        outputError("delta time format error", fileName, r.getLineNumber(), null);
                        return null;
                    }
                timestep_loop:
                while (true) {
                    line = nextLine();
                    Vector<String[]> tres = new Vector<String[]>();
                    result = processLine(line, names, new String[]{"file", "end"}, tres);
                    switch (result) {
                        case ACCEPTED:
                            if (tres.get(0)[0].equalsIgnoreCase("repeat")) {
                                try {
                                    timestep.setRepeat(Integer.parseInt(tres.get(0)[1]));
                                } catch (NumberFormatException e) {
                                }
                                break timestep_loop;
                            } else if (tres.get(0)[0].equalsIgnoreCase("skip"))
                                timestep.addSection(parseSkipSection(tres.get(0)));
                            else
                                timestep.addSection(parseFileSectionEntry(fileType, tres));
                            break;
                        case EOF:
                            break timestep_loop;
                        case ERROR:
                            outputError("bad component name", fileName, r.getLineNumber(), null);
                            errorFlag = true;
                            break timestep_loop;
                        case BREAK:
                            if (res.get(0)[0].startsWith("end"))
                                line = nextLine();
                            break timestep_loop;
                        default:
                            break;
                    }
                }
        }
        if (errorFlag)
            return null;
        return timestep;
    }
    
    // parseFileSectionEntry valid for Irrregular and PointFieldHeaderParser, overriden (tiles) for Regular 
    protected FilePartSchema parseFileSectionEntry(int fileType, Vector<String[]> tokens)
    {
        int stride = -1;
        int[][] tile = null;
        String separator = "";
        int cOffset = 0;
        Vector<DataElementIOSchema> compSchemas = new Vector<DataElementIOSchema>();

        for (int i = 0; i < tokens.size(); i++) {
            String[] strings = tokens.get(i); // parsing i-th item with file part description line
            if (strings[0].startsWith("stride") && strings.length > 1)
                stride = Integer.parseInt(strings[1]);
            else if (strings[0].startsWith("separator") && strings.length > 1)
                separator = strings[1];
            else
                cOffset = parseComponentSchema(field, strings, fileType, compSchemas, cOffset);
        }
        if (stride == -1)
            stride = cOffset;
        FileSectionSchema secSchema;
        if (compSchemas.isEmpty())
            secSchema = new FileSectionSchema(stride, compSchemas, null, (fileType == DataFileSchema.BINARY || 
                                                                          fileType == DataFileSchema.BIG_ENDIAN ||                              
                                                                          fileType == DataFileSchema.LITTLE_ENDIAN));
        else
            secSchema = new FileSectionSchema(stride, compSchemas, vlens, (fileType == DataFileSchema.BINARY || 
                                                                           fileType == DataFileSchema.BIG_ENDIAN || 
                                                                           fileType == DataFileSchema.LITTLE_ENDIAN));
        if (tile != null)
            secSchema.setTile(tile);
        return secSchema;
    }


    protected DataFileSchema parseFileEntry()
    {
        String[] fileTypeNames = new String[]{"bin", "asc"};
        int[][] fileTypeInd = new int[][]{{DataFileSchema.BIG_ENDIAN, DataFileSchema.LITTLE_ENDIAN}, 
                                          {DataFileSchema.ASCII, DataFileSchema.COLUMN, DataFileSchema.FIXED_COLUMN}};
        String[][] fileSubTypes = new String[][]{{"b", "l"}, 
                                                 {"???", "col", "fix"}};
        DataFileSchema fileSchema;
        String name = "";
        int type = DataFileSchema.COLUMN;
        String decimalSeparator = "";
        String entrySeparator = "";
        try {
            Vector<String[]> res = new Vector<String[]>();
            ParseResult result = processLine(line, new String[]{"file"}, new String[]{"end"}, res);
            switch (result) {
                case ACCEPTED:
                    if (res.get(0).length < 3) {
                        outputError("bad data file entry ", fileName, r.getLineNumber(), null);
                        return null;
                    }
                    String[] strings = res.get(0);
                    name = strings[1];
                    int baseType = -1;
                    for (int j = 0; j < fileTypeNames.length; j++)
                        if (strings[2].toLowerCase().startsWith(fileTypeNames[j]))
                            baseType = j;
                    type = fileTypeInd[baseType][0];
                    if (strings.length > 3)
                        for (int j = 0; j < fileSubTypes[baseType].length; j++)
                            if (strings[3].toLowerCase().startsWith(fileSubTypes[baseType][j]))
                                type = fileTypeInd[baseType][j];
                    if (baseType == 1) {
                        for (int i = 1; i < res.size(); i++) {
                            strings = res.get(i);
                            if (strings[0].startsWith("dec") && strings.length > 1)
                                decimalSeparator = strings[1];
                            if (strings[0].startsWith("sep") && strings.length > 1)
                                entrySeparator = strings[1];
                        }
                    }
                    break;
                case EOF:
                    return null;
                case ERROR:
                    return null;
                case BREAK:
                    outputError("bad data file entry ", fileName, r.getLineNumber(), null);
                    return null;
                case UNKNOWN:
                    outputError("bad data file entry ", fileName, r.getLineNumber(), null);
                    return null;
                default:
                    break;
            }
            fileSchema = new DataFileSchema(name, type, decimalSeparator, entrySeparator);
            fileSectionLoop:
            while (true) {
                line = nextLine();
                result = processLine(line, names, new String[]{"file", "end"}, res);
                switch (result) {
                    case ACCEPTED:
                        if (res.get(0)[0].equalsIgnoreCase("skip")) {
                            SkipSchema sSch = parseSkipSection(res.get(0));
                            if (sSch != null)
                                fileSchema.addSection(sSch);
                        } else if (res.get(0)[0].equalsIgnoreCase("timestep"))
                            fileSchema.addSection(parseTimestepEntry(type));
                        else
                            fileSchema.addSection(parseFileSectionEntry(type, res));
                        break;
                    case EOF:
                        return fileSchema;
                    case ERROR:
                        outputError("bad file section entry ", fileName, r.getLineNumber(), null);
                        return null;
                    case BREAK:
                        return fileSchema;
                    default:
                        break fileSectionLoop;
                }
            }
            return fileSchema;
        } catch (Exception e) {
            outputError("error parsing file entry ", fileName, r.getLineNumber(), null);
            return null;
        }

    }

    protected int parseOffset(String[] strings, int fileType, int cOffset, int[] offsets)
    {
        if (fileType == DataFileSchema.FIXED_COLUMN) {
            String[] keyData = strings[1].split("-");
            try {
                if (keyData[0].startsWith("+")) {
                    offsets[0] = cOffset + Integer.parseInt(keyData[0]);
                    offsets[1] = offsets[0] + Integer.parseInt(keyData[1]);
                } else {
                    offsets[0] = Integer.parseInt(keyData[0]);
                    offsets[1] = Integer.parseInt(keyData[1]);
                }
                cOffset = offsets[1];
            } catch (NumberFormatException e) {
                outputError(" error in fixed char columns offset ", fileName, r.getLineNumber(), null);
                return cOffset;
            }
        } else {
            if (strings.length > 1)
                try {
                    if (strings[1].startsWith("+"))
                        offsets[0] = cOffset + Integer.parseInt(strings[1]);
                    else {
                        offsets[0] = Integer.parseInt(strings[1]);
                        if (offsets[0] < 0) {
                            outputError(" error in columns offset ", fileName, r.getLineNumber(), null);
                            offsets[0] = cOffset;
                        }
                    }
                } catch (NumberFormatException e) {
                    outputError(" error in columns offset ", fileName, r.getLineNumber(), null);
                    offsets[0] = cOffset;
                }
            else
                offsets[0] = cOffset;
        }
        return cOffset;
    }

    protected int parseComponentSchema(DataContainer field, String[] strings, int fileType, Vector<DataElementIOSchema> compSchemas, int cOffset)
    {
        int crd = 0, cmp = -1;
        String[] keyData = strings[0].split("\\.");
        int nData = field.getNComponents();
        if (keyData.length == 1) {
            for (int j = 0; j < names.length; j++)
                if (DataArraySchema.correctDataArrayName(keyData[0]).equalsIgnoreCase(names[j]) || 
                                                         j >= nData && keyData[0].startsWith(names[j])) {
                    cmp = j;
                    crd = -1;
                    break;
                }
        } else {
            try {
                crd = Integer.parseInt(keyData[keyData.length - 1]);
            } catch (NumberFormatException e) {
                crd = -1;
            }
            String cmpName = keyData[keyData.length - 2];
            if (crd == -1)
                cmpName = keyData[keyData.length - 1];
            for (int j = 0; j < names.length; j++)
                if (DataArraySchema.correctDataArrayName(cmpName).equalsIgnoreCase(names[j])) {
                    cmp = j;
                    break;
                }
        }
        if (cmp == -1) {
            LOGGER.info("warning: no proper component name in line: " + r.getLineNumber());
            return cOffset;
        }
        int[] offsets = {-1, -1};
        cOffset = parseOffset(strings, fileType, cOffset, offsets);
        ComponentIOSchema cmpSchema;
        if (cmp < field.getNComponents()) {
            DataArray da = field.getComponent(cmp);
            cmpSchema = new ComponentIOSchema(field, cmp, crd, da.getType(),
                    da.getVectorLength(), (int) field.getNElements(), offsets[0], offsets[1]);
            cmpSchema.setCmpName(da.getName());
        } else if (cmp == field.getNComponents()) {
            cmpSchema = new ComponentIOSchema(field, cmp, crd, DataArrayType.FIELD_DATA_FLOAT,
                    3, (int) field.getNElements(), offsets[0], offsets[1]);
            cmpSchema.setCmpName(names[cmp]);
        } else {
            cmpSchema = new ComponentIOSchema(field, cmp, crd, DataArrayType.FIELD_DATA_LOGIC,
                    1, (int) field.getNElements(), offsets[0], offsets[1]);
            cmpSchema.setCmpName(names[cmp + 1]);
        }
        compSchemas.add(cmpSchema);
        int offUnit = 1;
        if (fileType == DataFileSchema.LITTLE_ENDIAN || fileType == DataFileSchema.BIG_ENDIAN)
            offUnit = typeLengths[types[cmp].getValue()];
        if (crd == -1)
            return cOffset + offUnit * vlens[cmp];
        else
            return cOffset + offUnit;
    }
   
    /**
     * @return the rangesSet
     */
    public boolean isRangesSet() {
        return rangesSet;
    }
    
    public static void main(String[] args)
    {
        try {
            Parser  headerParser = new Parser("/home/know/sample_data/VisNowFields/flow.vnf", false, null);
            FieldIOSchema schema = headerParser.parseFieldHeader();
            for (String string : schema.getDescription()) {
                System.out.println(string);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
