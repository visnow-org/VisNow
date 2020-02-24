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
package pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField;

import org.apache.log4j.Logger;
import java.io.File;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.Vector;
import pl.edu.icm.jscic.PointField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jlargearrays.LogicLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.gui.widgets.FileErrorFrame;
import static pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.SectionModel.typeLengths;
import pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.utils.ComponentIOSchema;
import pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.utils.DataElementIOSchema;
import pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.utils.DataFileSchema;
import pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.utils.FilePartSchema;
import pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.utils.FileSectionSchema;
import pl.edu.icm.visnow.lib.basic.readers.ReadVisNowField.utils.PointFieldIOSchema;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class PointFieldHeaderParser extends HeaderParser
{
    private static final Logger LOGGER = Logger.getLogger(PointFieldHeaderParser.class);
    
    String[] axesNames = new String[]{"x", "y", "z"};

    //   private String line = "";
    protected PointField pointField;

    public PointFieldHeaderParser(LineNumberReader r, File headerFile, String fileName, FileErrorFrame errorFrame)
    {
        super(r, headerFile, fileName, errorFrame);
    }
    
    public PointFieldIOSchema parseHeader()
    {
        PointFieldIOSchema schema = null;
        Vector<String[]> res = new Vector<>();
        String name = "";
        try {
            line = nextLine();
            ParseResult result = processLine(line, new String[]{"field", "name"},
                                     new String[]{"c", "file"}, res);
            switch (result) {
                case ACCEPTED:
                    for (int i = 0; i < res.size(); i++) {
                        String[] strings = res.get(i);
                        if ((strings[0].startsWith("name") || strings[0].startsWith("field")) && strings.length > 1)
                            name = strings[1];
                        else if (strings[0].startsWith("nnodes")) {
                            if (strings.length < 2) {
                                outputError("no nodes count specified after \"nnodes\"", fileName, r.getLineNumber(), null);
                                return null;
                            }
                            int nnodes = 0;
                            try {
                                nnodes = Integer.parseInt(strings[1]);
                            } catch (NumberFormatException e) {
                                outputError(strings[1] + " is not integer ", fileName, r.getLineNumber(), null);
                                return null;
                            }
                            pointField = new PointField(nnodes);
                            pointField.setName(name);
                            pointField.setCurrentCoords(new FloatLargeArray(new float[3 * (int) pointField.getNNodes()]));
                        } else if (strings[0].startsWith("valid") || strings[0].startsWith("mask")) {
                            LogicLargeArray mask = new LogicLargeArray(pointField.getNNodes(), true);
                            pointField.setCurrentMask(mask);
                        } else  if (strings[0].startsWith("user:")) {
                            String[] userData = strings[0].substring(5).split(";");
                            for (int j = 0; j < userData.length; j++) {
                                if (userData[j].startsWith("__"))
                                    try {
                                        int k = Integer.parseInt(userData[j].substring(2));
                                        userData[j] = stringsInLine[k];
                                    } catch (NumberFormatException e) {
                                    }

                            }
                            pointField.setUserData(userData);
                        }
                    }
                    break;
                case EOF:
                    outputError("no field description line ", fileName, r.getLineNumber(), null);
                    return null;
                case ERROR:
                    outputError("bad field file ", fileName, r.getLineNumber(), null);
                    return null;
                case BREAK:
                    outputError("no field description line ", fileName, r.getLineNumber(), null);
                    return null;
                default:
                    break;
            }
            if (pointField.getNNodes() < 1) {
                outputError("no nodes count specified ", fileName, r.getLineNumber(), null);
                return null;
            }
            schema = new PointFieldIOSchema(pointField, headerFile, fileName);
            line = nextLine();
            if (processLine(line, new String[]{"time"}, new String[]{"c"}, res) == ParseResult.ACCEPTED) {
                if (res.get(0).length == 3 && res.get(0)[0].startsWith("time") && res.get(0)[1].startsWith("unit"))
                    pointField.setTimeUnit(res.get(0)[2]);
                LOGGER.info("time unit " + res.get(0)[2]);
                nextLine();
            }
            boolean isUserExtent = false;
            float[][] user_extents = new float[][]{{-1, -1, -1}, {1, 1, 1}};
            user_extent_loop:
            while (true) {
                result = processLine(line, axesNames, new String[]{"c", "f", "v", "r", "o", "t"}, res);
                switch (result) {
                    case ACCEPTED:
                        try {
                            for (int i = 0; i < 3; i++)
                                if (res.get(0).length >= 5 && res.get(0)[2].startsWith(axesNames[i])) {
                                    user_extents[0][i] = Float.parseFloat(res.get(0)[3]);
                                    user_extents[1][i] = Float.parseFloat(res.get(0)[4]);
                                    isUserExtent = true;
                                    break;
                                }
                        } catch (NumberFormatException e) {
                            outputError("invalid extents line ", fileName, r.getLineNumber(), null);
                        }
                        break;
                    case EOF:
                        outputError("no data section ", fileName, r.getLineNumber(), null);
                        return null;
                    case ERROR:
                        break user_extent_loop;
                    case BREAK:
                        break user_extent_loop;
                    default:
                        break;
                }
                line = nextLine();
            }
            if (isUserExtent)
                pointField.setPreferredExtents(pointField.getPreferredExtents(), user_extents);
            Vector<String> tNames = new Vector<>();
            Vector<DataArrayType> tTypes = new Vector<>();
            Vector<Integer> tVlens = new Vector<>();
            DataArray currentComponent = null;
            component_loop:
            while ((currentComponent = parseComponentEntry(line, (int) pointField.getNNodes(),
                                                           fileName, errorFrame, r.getLineNumber())) != null) {
                for (int i = 0; i < tNames.size(); i++)
                    if (currentComponent.getName().equalsIgnoreCase(tNames.get(i))) {
                        outputError("duplicate component name " + currentComponent.getName() +
                            ", only first one is valid", fileName, r.getLineNumber(), null);
                        line = nextLine();
                        continue component_loop;
                    }
                tNames.add(currentComponent.getName());
                tTypes.add(currentComponent.getType());
                tVlens.add(currentComponent.getVectorLength());
                pointField.addComponent(currentComponent);
                line = nextLine();
            }

            tNames.add("coord");
            tTypes.add(DataArrayType.FIELD_DATA_FLOAT);
            tVlens.add(3);

            tNames.add("mask");
            tTypes.add(DataArrayType.FIELD_DATA_LOGIC);
            tVlens.add(1);

            String[] specialNames = new String[]{"skip", "stride", "sep", "tile", "timestep", "repeat"};
            names = new String[tNames.size() + specialNames.length];
            for (int i = 0; i < tNames.size(); i++)
                names[i] = tNames.get(i);
            System.arraycopy(specialNames, 0, names, tNames.size(), specialNames.length);
            types = new DataArrayType[tTypes.size()];
            for (int i = 0; i < types.length; i++)
                types[i] = tTypes.get(i);
            vlens = new int[tVlens.size()];
            for (int i = 0; i < vlens.length; i++)
                vlens[i] = tVlens.get(i);
            DataFileSchema dataFileSchema;
            //         for (int i = 0; i < names.length; i++)
            //            LOGGER.info(names[i]);
            file_loop:
            while ((dataFileSchema = parseFileEntry()) != null)
                schema.addFileSchema(dataFileSchema);
            r.close();

        } catch (IOException e) {
            outputError("bad header file ", fileName, r.getLineNumber(), null);
            return null;
        }
        return schema;
    }

    @Override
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
                cOffset = parseComponentSchema(strings, fileType, compSchemas, cOffset);
        }
        if (stride == -1)
            stride = cOffset;
        FileSectionSchema secSchema;
        if (compSchemas.isEmpty())
            secSchema = new FileSectionSchema(stride, compSchemas, null, (fileType == DataFileSchema.BINARY || fileType == DataFileSchema.BIG_ENDIAN || fileType == DataFileSchema.LITTLE_ENDIAN));
        else
            secSchema = new FileSectionSchema(stride, compSchemas, vlens, (fileType == DataFileSchema.BINARY || fileType == DataFileSchema.BIG_ENDIAN || fileType == DataFileSchema.LITTLE_ENDIAN));
        if (tile != null)
            secSchema.setTile(tile);
        return secSchema;
    }

    @Override
    protected int parseComponentSchema(String[] strings, int fileType, Vector<DataElementIOSchema> compSchemas, int cOffset)
    {
        int crd = 0, cmp = -1;
        int[] offsets = {-1, -1};
        cOffset = parseOffset(strings, fileType, cOffset, offsets);
        String[] keyData = strings[0].split("\\.");
        if (keyData.length == 1)
            crd = -1;
        else {
            try {
                crd = Integer.parseInt(keyData[keyData.length - 1]);
            } catch (NumberFormatException e) {
                crd = -1;
            }
        }
        String elementName = keyData[0];
        for (int i = 0; i < pointField.getNComponents(); i++)
            if (elementName.equalsIgnoreCase(pointField.getComponent(i).getName())) {
                DataArray da = pointField.getComponent(i);
                cmp = i;
                ComponentIOSchema cmpSchema = new ComponentIOSchema(pointField, cmp, crd, da.getType(),
                                                                    da.getVectorLength(), (int) pointField.getNNodes(), offsets[0], offsets[1]);
                cmpSchema.setCmpName(da.getName());
                compSchemas.add(cmpSchema);
                int offUnit = 1;
                if (fileType == DataFileSchema.LITTLE_ENDIAN || fileType == DataFileSchema.BIG_ENDIAN)
                    offUnit = typeLengths[types[cmp].getValue()];
                if (crd == -1)
                    return cOffset + offUnit * vlens[cmp];
                else
                    return cOffset + offUnit;
            }
        if (elementName.startsWith("coord")) {
            cmp = pointField.getNComponents();
            ComponentIOSchema cmpSchema = new ComponentIOSchema(pointField, cmp, crd, DataArrayType.FIELD_DATA_FLOAT,
                                                                3, (int) pointField.getNNodes(), offsets[0], offsets[1]);
            cmpSchema.setCmpName("coords");
            compSchemas.add(cmpSchema);
            int offUnit = 1;
            if (fileType == DataFileSchema.LITTLE_ENDIAN || fileType == DataFileSchema.BIG_ENDIAN)
                offUnit = 4;
            if (crd == -1)
                return cOffset + 3 * offUnit;
            else
                return cOffset + offUnit;
        }
        if (pointField.hasMask() && elementName.startsWith("mask")) {
            cmp = pointField.getNComponents();
            ComponentIOSchema cmpSchema = new ComponentIOSchema(pointField, cmp, crd, DataArrayType.FIELD_DATA_LOGIC,
                                                                1, (int) pointField.getNNodes(), offsets[0], offsets[1]);
            cmpSchema.setCmpName("mask");
            compSchemas.add(cmpSchema);
            return cOffset + 1;
        }
        LOGGER.info("warning: no proper component name in line: ");
        return cOffset;
    }

    public static void main(String[] args)
    {
        boolean[] x = new boolean[]{true,false,true,false};
        LogicLargeArray xx = new LogicLargeArray(x);
        LOGGER.info("");
//        FileErrorFrame errorFrame = new FileErrorFrame();
//        try {
//            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
//            LOGGER.info("Enter path");
//            String fName = br.readLine();
//            Parser parser = new Parser(fName, false, errorFrame);
//            PointFieldIrregularFieldIOSchema schema = (PointFieldIrregularFieldIOSchema) parser.parseFieldHeader();
//            LOGGER.info("" + schema);
//        } catch (IOException ex) {
//            Logger.getLogger(IrregularFieldHeaderParser.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }
}
