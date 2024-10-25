/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.basic.readers.ReadVisNowField;

import java.io.File;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import org.visnow.jscic.DataContainer;
import org.visnow.jscic.Field;
import static org.visnow.jscic.utils.FloatingPointUtils.*;
import static org.visnow.jscic.dataarrays.DataArrayType.*;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.jscic.utils.StringUtils;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.*;
import org.visnow.vn.lib.utils.io.VNIOException;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
abstract public class HeaderParser
{
    public static enum ParseResult {EMPTY, ACCEPTED, BREAK, UNKNOWN, EOF, ERROR};
    public static final DataArrayType[] ALLOWED_TYPES =  new DataArrayType[]{
            FIELD_DATA_LOGIC,
            FIELD_DATA_BYTE,
            FIELD_DATA_SHORT,
            FIELD_DATA_INT,
            FIELD_DATA_LONG,
            FIELD_DATA_FLOAT,
            FIELD_DATA_DOUBLE,
            FIELD_DATA_COMPLEX,
            FIELD_DATA_STRING};


    protected String[] entries;
    protected String line;
    protected Vector<String[]> res = new Vector<>();
    String[] stringsInLine;
    protected LineNumberReader r;
    protected Field field;
    protected Vector<String> tNames = new Vector<>();
    protected String[] names;
    protected DataArrayType[] types;
    protected int[] vlens;
    protected String fileName;
    protected File headerFile;
    protected boolean parsingTimestep = false;
    protected boolean errorFlag = false;
    private boolean rangesSet = false;
    protected FieldIOSchema parsedSchema;
    protected String[] axesNames = {"x", "y", "z"};
    protected float[][] preferredExtents = {{MAX_NUMBER_FLOAT, MAX_NUMBER_FLOAT, MAX_NUMBER_FLOAT},
                                            {MIN_NUMBER_FLOAT, MIN_NUMBER_FLOAT, MIN_NUMBER_FLOAT}};
    protected float[][] physicalExtents  = {{MAX_NUMBER_FLOAT, MAX_NUMBER_FLOAT, MAX_NUMBER_FLOAT},
                                            {MIN_NUMBER_FLOAT, MIN_NUMBER_FLOAT, MIN_NUMBER_FLOAT}};
    protected boolean updatePhysicalExtents = false;

    public HeaderParser(LineNumberReader r, File headerFile, String fileName)
    {
        this.r = r;
        this.headerFile = headerFile;
        this.fileName = fileName;
    }

    protected String nextLine()
            throws VNIOException
    {
        String lineIn = "";
        try {
            while (lineIn != null && (lineIn.isEmpty() || lineIn.startsWith("#")))
                lineIn = r.readLine();
        } catch (IOException ex) {
            throw new VNIOException("line could not be read ", fileName, r.getLineNumber());
        }
        return lineIn;
    }

    public ParseResult processLine(String lineIn, String[] acceptStrings, String[] endStrings, Vector<String[]> result)
            throws VNIOException
    {
        if (result == null)
            throw new VNIOException("invalid keyword ", fileName, r.getLineNumber());
        if (lineIn == null)
            return ParseResult.EOF;
        if (lineIn.isEmpty() || lineIn.startsWith("#"))
            return ParseResult.EMPTY;
        for (String s : endStrings)
            if (lineIn.toLowerCase().startsWith(s))
                return ParseResult.BREAK;
        Vector<String> substrings = new Vector<>();
        lineIn = findSubstrings(lineIn.trim(), substrings).replaceFirst("#.*", "");
        stringsInLine = new String[substrings.size()];
        for (int i = 0; i < substrings.size(); i++)
            stringsInLine[i] = substrings.get(i);
        String ll = lineIn.replaceFirst("\"", "").replaceAll("\\s", "_").toLowerCase();
        for (String s : acceptStrings)
            if (ll.startsWith(s.toLowerCase())) {
                splitLine(lineIn.replaceFirst("\"", ""), substrings, result);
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

    protected void parseAxesDescription(Field field)
            throws VNIOException
    {
        if (processLine(line, new String[]{"axes"},
                              new String[]{"c", "f", "v", "o", "x", "y", "z"}, res) == ParseResult.ACCEPTED) {
        String[] tokens = line.split("\\s+");
        for (int i = 1; i < Math.min(4, tokens.length); i++)
            axesNames[i - 1] = tokens[i];
                field.setAxesNames(axesNames);
                line = nextLine();
            }
        if (processLine(line, new String[]{"unit"},
                              new String[]{"c", "f", "v", "o", axesNames[0], axesNames[1], axesNames[2]}, res) == ParseResult.ACCEPTED) {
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
            for (String[] str : result)
                if (str.length > 1) {
                    if (str[0].startsWith("time"))
                        timeUnit = str[1];
                    else if (str[0].startsWith(axesNames[0]))
                        xUnit = str[1];
                    else if (str[0].startsWith(axesNames[1]))
                        yUnit = str[1];
                    else if (str[0].startsWith(axesNames[2]))
                        zUnit = str[1];
                    else if (str[0].startsWith("geom") ||
                             str[0].startsWith("coords") ||
                             str[0].startsWith("len") ||
                             str[0].startsWith("dist"))
                        geomUnit = str[1];
                }
            field.setTimeUnit(timeUnit);
            if (geomUnit.isEmpty())
                field.setCoordsUnits(new String[]{xUnit, yUnit, zUnit});
            else
                field.setCoordsUnit(geomUnit);
            line = nextLine();
        }
    }

    protected void parseExtentEntry(Field field)
            throws VNIOException
    {
        String errorString = "extent specification line:<p>preferred|physical axis_name low up<p>alternatively<p>user extent axis_name low up";
        Vector<String[]> res = new Vector<>();
        int preferredExtentsRead = 0, physicalExtentsRead = 0;
        user_extent_loop:
        while (true) {
            ParseResult result = processLine(line, new String[]{"pref", "phys", "user"},
                                                   new String[]{"c", "f", "v", "r", "o", "t"}, res);
            switch (result) {
                case ACCEPTED:
                    String[] tokens = line.trim().split("\\s+");
                    if (tokens.length < 4)
                        throw new VNIOException(errorString, fileName, r.getLineNumber());
                    float[][] xt = tokens[0].toLowerCase().startsWith("pref") ? preferredExtents :
                                  (tokens[0].toLowerCase().startsWith("user")||
                                   tokens[0].toLowerCase().startsWith("phys")) ? physicalExtents :
                                   null;
                    if (xt == null)
                        throw new VNIOException(errorString, fileName, r.getLineNumber());
                    int off = 1;
                    if (tokens[0].toLowerCase().startsWith("user") &&
                        tokens[1].toLowerCase().startsWith("ext"))
                        off = 2;
                    for (int i = 0; i < axesNames.length; i++)
                        if (tokens[off].equalsIgnoreCase(axesNames[i])) {
                            try {
                                float low = Float.parseFloat(tokens[off + 1]);
                                float up  = Float.parseFloat(tokens[off + 2]);
                                xt[0][i] = low;
                                xt[1][i] = up;
                                if (xt == preferredExtents)
                                    preferredExtentsRead += 1;
                                if (xt == physicalExtents)
                                    physicalExtentsRead += 1;
                            } catch (NumberFormatException e) {
                                throw new VNIOException(errorString + "low and up must be valid floats", fileName, r.getLineNumber());
                            }
                        break;
                        }
                    break;
                case EOF:
                    throw new VNIOException("no data section ", fileName, r.getLineNumber());
                case ERROR:
                    throw new VNIOException("invalid line ", fileName, r.getLineNumber());
                case BREAK:
                    break user_extent_loop;
                default:
                    break;
                }
                line = nextLine();
            }
        if (preferredExtentsRead == 3 && physicalExtentsRead == 3)
            field.setPreferredExtents(preferredExtents, physicalExtents);
        else if (preferredExtentsRead == 3)
            field.setPreferredExtents(preferredExtents, preferredExtents);
        else if (physicalExtentsRead == 3)
            updatePhysicalExtents = true;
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
    public static String cumulateSubstrings(String processedLine, Vector<String> substrings)
    {
        String[] stringsInLine = processedLine.split("\"");
        if (stringsInLine.length >= 2) {
            for (int i = 1; i < stringsInLine.length; i += 2) {
                substrings.add(stringsInLine[i]);
                processedLine = processedLine.replaceFirst("\"[^\"]*\"", "__" + (substrings.size() - 1));
            }
        }
        return processedLine;
    }
    
    protected static String getBracketedContent(String s)
    {
        String t = s.substring(s.indexOf('{'));
        int depth = 0;
        for (int i = 0; i < t.length(); i++) {
            if (t.charAt(i) == '{')
                depth += 1;
            if (t.charAt(i) == '}') {
                depth -= 1;
                if (depth == 0)
                    return t.substring(0, i + 1);
            }
        }
        return t + " ";
    }
    
    protected String getFullBracketedContent(String s, Vector<String> substrings) throws Exception 
    {
        
        String t = cumulateSubstrings(getBracketedContent(s), substrings);
        if (t.endsWith("}"))
            return t;
        while (!t.endsWith("}")) {
            line = nextLine();
            t  = getBracketedContent(t + ";" + cumulateSubstrings(line, substrings));
        }
        return t;
    }
    
    protected Map<String, String[]> parseUserData(String data)
    {
        Map<String, String[]> userData = new HashMap<>();
        if (data.contains("{")) {
            try {
                Vector<String> substrings = new Vector<>();
                String tData = getFullBracketedContent(data, substrings).replaceAll("\\{\\s*;", "{").
                               substring(1).trim().replaceAll(" +", " ").replaceAll("\\n", ";"); 
                String[] userDataElements = tData.split("\\s*}\\s*");
                for (String s : userDataElements) {
                    String[] parts = s.split("\\{");
                    if (parts.length != 2)
                        continue;
                    String key = parts[0].trim().replaceAll (":", "").replaceAll (";", "");
                    for (int j = substrings.size() - 1; j >= 0; j--) 
                        key = key.replace("__" + j, substrings.get(j));
                    String[] vals = parts[1].split("\\s*;\\s*");
                    for (int i = 0; i < vals.length; i++) {
                        for (int j = substrings.size() - 1; j >= 0; j--)
                            vals[i] = vals[i].replace("__" + j, substrings.get(j));
                    }
                    userData.put(key.toLowerCase().trim(), vals);
                }
            } catch (Exception e) {
                System.out.println("invalid user data entry");
            }
        }
        else {
            int s = data.indexOf(":");
            String[] uData = data.substring(s + 1).split(";");
            for (int j = 0; j < uData.length; j++) {
                if (uData[j].startsWith("__"))
                    try {
                        int k = Integer.parseInt(uData[j].substring(2));
                        uData[j] = stringsInLine[k];
                    } catch (NumberFormatException e) {
                    }
                uData[j] = uData[j].replaceAll("\"", "");
            }
            userData.put("USER_DATA", uData);
        }
        return userData;
    }

    protected DataArray parseComponentEntry(String line, long nNodes, String fileName, int lineNumber)
            throws VNIOException
    {
        Vector<String[]> res = new Vector<>();
        ParseResult result = processLine(line, new String[]{"comp", "cmp"},
                                               new String[]{"file", "cell"}, res);
        if (result == ParseResult.ERROR)
            throw new VNIOException("invalid keyword", fileName, r.getLineNumber());
        if (result != ParseResult.ACCEPTED)
            return null;
        if (nNodes < 0)
            throw new VNIOException("cannot create component with empty data; <p>it seems that the cell set ndata description is missing", fileName, r.getLineNumber());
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
        if (type == DataArrayType.FIELD_DATA_UNKNOWN)
            throw new VNIOException("data type specification missing", fileName, lineNumber);
        String unit = "";
        int veclen = 1;
        int[] dims = new int[]{1};
        boolean symmetric = false;
        boolean isPreferredPhysMin = false, isPreferredPhysMax = false;
        double preferredPhysMin = 0, preferredPhysMax = 1;
        boolean isPreferredMin = false, isPreferredMax = false;
        double preferredMin = 0, preferredMax = 1;
        Map<String, String[]> userData = null;
        for (int i = 1; i < res.size(); i++) {
            String[] strings = res.get(i);
            dims[0] = -1;
            symmetric = true;
            try {
                if (strings[0].startsWith("vec") || strings[0].startsWith("vlen") && strings.length > 1) {
                    veclen = Integer.parseInt(strings[1]);
                    continue;
                }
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
                    continue;
                }

                if (strings[0].startsWith("unit") && strings.length > 1) {
                    unit = strings[1].trim();
                    continue;
                }
                if (strings[0].startsWith("type") && strings.length > 1) {
                    String val = res.get(0)[2].toLowerCase();
                    type = FIELD_DATA_UNKNOWN;
                    parse:
                    for (DataArrayType allowed : ALLOWED_TYPES)
                        for (String item : allowed.getNameAnalogies())
                            if (val.startsWith(item)) {
                                type = allowed;
                                break parse;
                    }
                    if (type == FIELD_DATA_UNKNOWN)
                        throw new VNIOException("invalid component type", fileName, lineNumber);
                }
                if ((strings[0].startsWith("preferred_phys_min") || strings[0].startsWith("phys_min")) && strings.length > 1) {
                    isPreferredPhysMin = true;
                    preferredPhysMin = Double.parseDouble(strings[1]);
                    continue;
                }
                if ((strings[0].startsWith("preferred_phys_max") || strings[0].startsWith("phys_max")) && strings.length > 1) {
                    isPreferredPhysMax = true;
                    preferredPhysMax = Double.parseDouble(strings[1]);
                    continue;
                }
                if ((strings[0].startsWith("preferred_min") || strings[0].startsWith("min")) && strings.length > 1) {
                    isPreferredMin = true;
                    preferredMin = Double.parseDouble(strings[1]);
                    continue;
                }
                if ((strings[0].startsWith("preferred_max") || strings[0].startsWith("max"))&& strings.length > 1) {
                    isPreferredMax = true;
                    preferredMax = Double.parseDouble(strings[1]);
                    continue;
                }
                if (strings[0].startsWith("user")) {
                    userData = parseUserData(line.substring(line.indexOf("user")));
                    continue;
                }
                throw new VNIOException("invalid keyword", fileName, lineNumber);
            } catch (NumberFormatException e) {
                throw new VNIOException("invalid number", fileName, lineNumber);
            }
        }

        DataArraySchema schema = new DataArraySchema(name, unit, userData, type, nNodes, veclen, false);
        rangesSet = false;
        if (isPreferredMin && isPreferredMax && isPreferredPhysMin && isPreferredPhysMax) {
            if (preferredMin >= preferredMax)
                throw new VNIOException("preferredMin > preferredMax", fileName, lineNumber);
            if (preferredPhysMin >= preferredPhysMax)
                throw new VNIOException("preferredPhysMin > preferredPhysMax", fileName, lineNumber);
            schema.setPreferredRanges(preferredMin, preferredMax, preferredPhysMin, preferredPhysMax);
            rangesSet = true;
        } else if (isPreferredMin && isPreferredMax) {
            schema.setPreferredRange(preferredMin, preferredMax);
            rangesSet = true;
        }
        schema.setMatrixProperties(dims, symmetric);
        return DataArray.create(schema);
    }

    protected void createReservedNames()
    {
        String[] specialNames = new String[]{",", ">", "skip", "stride", "tile", "timestep", "repeat"};
        names = new String[tNames.size() + specialNames.length];
        for (int i = 0; i < tNames.size(); i++)
            names[i] = tNames.get(i);
        System.arraycopy(specialNames, 0, names, tNames.size(), specialNames.length);
    }

    protected void parseDataItems(Field field) throws VNIOException
    {

        Vector<DataArrayType> tTypes = new Vector<>();
        Vector<Integer> tVlens = new Vector<>();
        DataArray currentComponent;
        component_loop:
        while ((currentComponent = parseComponentEntry(line, field.getNNodes(),
                                                       fileName, r.getLineNumber())) != null) {
            for (int i = 0; i < tNames.size(); i++)
                if (currentComponent.getName().equalsIgnoreCase(tNames.get(i)))
                    throw new VNIOException("duplicate component name " + currentComponent.getName(), fileName, r.getLineNumber());
            tNames.add(currentComponent.getName());
            tTypes.add(currentComponent.getType());
            tVlens.add(currentComponent.getVectorLength());
            field.addComponent(currentComponent);
            line = nextLine();
        }

        tNames.add("coord");
        tTypes.add(DataArrayType.FIELD_DATA_FLOAT);
        tVlens.add(3);

        tNames.add("mask");
        tTypes.add(DataArrayType.FIELD_DATA_LOGIC);
        tVlens.add(1);

        createReservedNames();
        types = new DataArrayType[tTypes.size()];
        for (int i = 0; i < types.length; i++)
            types[i] = tTypes.get(i);
        vlens = new int[tVlens.size()];
        for (int i = 0; i < vlens.length; i++)
            vlens[i] = tVlens.get(i);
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

    protected TimestepSchema parseTimestepEntry(FileType fileType)
            throws VNIOException
    {
        TimestepSchema timestep = null;
        Vector<String[]> res = new Vector<>();
        ParseResult result = processLine(line, new String[]{"timestep"}, new String[]{"file", "end"}, res);
        switch (result) {
            case ACCEPTED:
                timestep = new TimestepSchema();
                if (res.get(0).length > 1)
                    try {
                        timestep.setTime(Float.parseFloat(res.get(0)[1]));
                    } catch (NumberFormatException e) {
                        throw new VNIOException("time value format error", fileName, r.getLineNumber());
                    }
                if (res.get(0).length > 2)
                    try {
                        timestep.setDt(Float.parseFloat(res.get(0)[2]));
                    } catch (NumberFormatException e) {
                        throw new VNIOException("delta time format error", fileName, r.getLineNumber());
                    }
                timestep_loop:
                while (true) {
                    line = nextLine();
                    Vector<String[]> tres = new Vector<>();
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
                            else {
                                FilePartSchema sch = parseFileSectionEntry(fileType, tres);
                                if (sch != null)
                                    timestep.addSection(sch);
                                else
                                    return null;
                            }
                            break;
                        case EOF:
                            break timestep_loop;
                        case ERROR:
                            throw new VNIOException("invalid component name or keyword", fileName, r.getLineNumber());
                        case BREAK:
                            if (res.get(0)[0].startsWith("end"))
                                line = nextLine();
                            break timestep_loop;
                        case UNKNOWN:
                            throw new VNIOException("invalid component name or keyword", fileName, r.getLineNumber());
                    }
                }
        }
        if (errorFlag)
            throw new VNIOException("invalid time step entry ", fileName, r.getLineNumber());
        return timestep;
    }

    // parseFileSectionEntry valid for Irrregular and PointFieldHeaderParser, overriden (tiles) for Regular
    protected FilePartSchema parseFileSectionEntry(FileType fileType, Vector<String[]> tokens)
            throws VNIOException
    {
        int stride = -1;
        int cOffset = 0;
        Vector<DataElementIOSchema> compSchemas = new Vector<>();

        for (int i = 0; i < tokens.size(); i++) {
            String[] strings = tokens.get(i); // parsing i-th item with file part description line
            if (strings[0].startsWith("stride") && strings.length > 1)
                stride = Integer.parseInt(strings[1]);
            else
                cOffset = parseComponentSchema(field, strings, fileType, compSchemas, cOffset);
            if (cOffset == -1)
                throw new VNIOException("invalid file section entry ", fileName, r.getLineNumber());
        }
        if (stride == -1)
            stride = cOffset;
        FileSectionSchema secSchema = new FileSectionSchema(fileName, r.getLineNumber(), stride, compSchemas,
                                                            compSchemas.isEmpty() ? null : vlens,
                                                            fileType.isBinary());
        return secSchema;
    }


    protected DataFileSchema parseFileEntry()
            throws VNIOException
    {
        FileType type = FileType.UNKNOWN;
        DataFileSchema fileSchema;
        String name = "";
        String decimalSeparator = "";
        String entrySeparator = "";
        try {
            Vector<String[]> res = new Vector<>();
            ParseResult result = processLine(line, new String[]{"file"}, new String[]{"end"}, res);
            switch (result) {
                case ACCEPTED:
                    if (res.get(0).length < 3)
                        throw new VNIOException("invalid data file entry: no file type specified ", fileName, r.getLineNumber());
                    String[] strings = res.get(0);
                    name = strings[1];
                    if (strings.length > 3)
                        type = FileType.getType(strings[2], strings[3]);
                    else
                        type = FileType.getType(strings[2], null);
                    if (type == FileType.UNKNOWN)
                        throw new VNIOException("invalid data file entry: unknown file type specified ", fileName, r.getLineNumber());
                    if (strings.length > 4) {
                        int startSeparatorEntry = FileType.isSubprefix(strings[3]) ? 4 : 3;
                        if (strings.length > startSeparatorEntry + 2) {
                            if (strings[startSeparatorEntry].toLowerCase().startsWith("sep"))
                                entrySeparator = strings[startSeparatorEntry + 1];
                            if (strings[startSeparatorEntry].toLowerCase().startsWith("dec"))
                                decimalSeparator = strings[startSeparatorEntry + 1];
                            startSeparatorEntry += 2;
                            if (strings.length > startSeparatorEntry + 2) {
                                if (strings[startSeparatorEntry].toLowerCase().startsWith("sep"))
                                    entrySeparator = strings[startSeparatorEntry + 1];
                                if (strings[startSeparatorEntry].toLowerCase().startsWith("dec"))
                                    decimalSeparator = strings[startSeparatorEntry + 1];
                            }
                        }
                    }
                    try {
                        String filePath = new File(name).isAbsolute() ? name :
                                          headerFile.getParent() + File.separator + name;
                        File f = new File(filePath);
                        if (!f.exists()) {
                            throw new VNIOException("file does not exist: ", fileName, r.getLineNumber());
                        }
                        if (f.isDirectory()) {
                            throw new VNIOException("file is a directory: ", fileName, r.getLineNumber());
                        }
                        if (!f.canRead())  {
                            throw new VNIOException("can not read file: ", fileName, r.getLineNumber());
                        }
                    } catch (VNIOException e) {
                        throw new VNIOException("file error ", fileName, r.getLineNumber());
                    }
                    break;
                case EOF:
                    return null;
                case ERROR:
                     throw new VNIOException("invalid keyword ", fileName, r.getLineNumber());
                case BREAK:
                    throw new VNIOException("invalid data file entry ", fileName, r.getLineNumber());
                case UNKNOWN:
                    throw new VNIOException("invalid data file entry ", fileName, r.getLineNumber());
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
                        throw new VNIOException("bad file section entry ", fileName, r.getLineNumber());
                    case BREAK:
                        return fileSchema;
                    case UNKNOWN:
                        throw new VNIOException("bad data file entry ", fileName, r.getLineNumber());
                    default:
                        break fileSectionLoop;
                }
            }
            return fileSchema;
        } catch (VNIOException e) {
            if (e instanceof VNIOException)
                throw e;
            throw new VNIOException("error parsing file entry ", fileName, r.getLineNumber(), e);
        }

    }

    protected int parseOffset(String[] strings, FileType fileType, int cOffset, int[] offsets)
            throws VNIOException
    {
        if (fileType == FileType.ASCII_FIXED_COLUMN) {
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
                throw new VNIOException(" error in fixed char columns offset ", fileName, r.getLineNumber());
            }
        } else {
            if (strings.length > 1)
                try {
                    if (strings[1].startsWith("+"))
                        offsets[0] = cOffset + Integer.parseInt(strings[1]);
                    else {
                        offsets[0] = Integer.parseInt(strings[1]);
                        if (offsets[0] < 0) {
                            throw new VNIOException(" error in columns offset ", fileName, r.getLineNumber());
                        }
                    }
                } catch (NumberFormatException e) {
                    throw new VNIOException(" error in columns offset ", fileName, r.getLineNumber());
                }
            else
                offsets[0] = cOffset;
        }
        return cOffset;
    }

    protected int parseComponentSchema(DataContainer field, String[] strings, FileType fileType, Vector<DataElementIOSchema> compSchemas, int cOffset)
            throws VNIOException
    {
        if (strings == null ||
            strings.length < 1 ||
            strings.length == 1 && (strings[0] == null || strings[0].isEmpty()))
            return cOffset + 1;
        if (strings[0].startsWith(">"))
            try {
                return cOffset + Integer.parseInt(strings[0].substring(1));
            } catch (NumberFormatException e) {
                throw new VNIOException("invalid skip item", fileName, r.getLineNumber());
            }
        int crd = 0, cmp = -1, offUnitMult = 1;
        String[] keyData = strings[0].split("\\.");
        int nData = field.getNComponents();
        if (keyData.length == 1) {
            for (int j = 0; j < names.length; j++)
                if (keyData[0].replaceAll("\\W", "_").equalsIgnoreCase(names[j]) ||
                    j >= nData && keyData[0].startsWith(names[j])) {
                    cmp = j;
                    if (cmp < field.getNComponents() && field.getComponent(cmp).getType() == FIELD_DATA_COMPLEX)
                        offUnitMult = 2;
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
                if (StringUtils.canonicalizeName(cmpName).equalsIgnoreCase(names[j])) {
                    cmp = j;
                    break;
                }
        }
        if (cmp == -1)
            throw new VNIOException("invalid data item name", fileName, r.getLineNumber());

        int[] offsets = {-1, -1};
        cOffset = parseOffset(strings, fileType, cOffset, offsets);
        ComponentIOSchema cmpSchema;
        if (cmp < field.getNComponents()) {
            DataArray da = field.getComponent(cmp);
            cmpSchema = new ComponentIOSchema(field, cmp, crd, da.getType(),
                    da.getVectorLength(), (int) field.getNElements(), offsets[0], offsets[1]);
            cmpSchema.setCmpName(da.getName());
            parsedSchema.dataElementFound(da.getName());
        } else if (cmp == field.getNComponents()) {
            cmpSchema = new ComponentIOSchema(field, cmp, crd, DataArrayType.FIELD_DATA_FLOAT,
                    3, (int) field.getNElements(), offsets[0], offsets[1]);
            parsedSchema.dataElementFound("coords");
            cmpSchema.setCmpName(names[cmp]);
        } else {
            cmpSchema = new ComponentIOSchema(field, cmp, crd, DataArrayType.FIELD_DATA_LOGIC,
                    1, (int) field.getNElements(), offsets[0], offsets[1]);
            cmpSchema.setCmpName(names[cmp + 1]);
            parsedSchema.dataElementFound("mask");
        }
        compSchemas.add(cmpSchema);
        int offUnit = 1;
        if (fileType.isBinary())
            offUnit = types[cmp].getSize();
        if (crd == -1)
            return cOffset + offUnitMult * offUnit * vlens[cmp];
        else
            return cOffset + offUnitMult * offUnit;
    }

    /**
     * @return the rangesSet
     */
    public boolean isRangesSet() {
        return rangesSet;
    }

    public float[][] getPhysicalExtents()
    {
        return physicalExtents;
    }

    public boolean isUpdatePhysicalExtents()
    {
        return updatePhysicalExtents;
    }

    public static void main(String[] args)
    {
        try {
            Parser  parser = new Parser("/home/know/Desktop/testVNdata/voivodship_map.vnf", false, null);
            FieldIOSchema schema = parser.parseFieldHeader();
            for (String string : schema.getDescription()) {
                System.out.println(string);
            }
        } catch (Exception e) {
        }
    }
}
