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

import java.io.IOException;
import java.io.LineNumberReader;
import java.util.Vector;
import org.visnow.jlargearrays.ComplexFloatLargeArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jlargearrays.UnsignedByteLargeArray;
import org.visnow.jlargearrays.DoubleLargeArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.IntLargeArray;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.jlargearrays.ShortLargeArray;
import org.visnow.jlargearrays.StringLargeArray;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.FileSectionSchema;
import org.visnow.vn.lib.utils.StringUtils;
import org.visnow.vn.lib.utils.io.FileIOUtils;
import org.visnow.vn.lib.utils.io.VNIOException;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ReadASCIIColumnSectionData
{

    public static int readSectionData(SectionModel model, LineNumberReader reader, String filePath, String decimalSep, String entrySep)
            throws VNIOException
    {
        
        int nComps =                        model.nItems;
        long nNodes =                       model.nData;
        int[] offsets =                     model.offsets;
        DataArrayType[] types =             model.types;
        int[] vlens =                       model.vlens;
        long[] ind =                        model.ind;
        LogicLargeArray[] boolArrs =        model.boolArrs;
        UnsignedByteLargeArray[] byteArrs = model.byteArrs;
        ShortLargeArray[] shortArrs =       model.shortArrs;
        IntLargeArray[] intArrs =           model.intArrs;
        LongLargeArray[] longArrs =         model.longArrs;
        FloatLargeArray[] floatArrs =       model.floatArrs;
        DoubleLargeArray[] dblArrs =        model.dblArrs;
        ComplexFloatLargeArray[] cplxArrs = model.cplxArrs;
        StringLargeArray[] strArrs =        model.strArrs;
        FileSectionSchema schema =          model.sectionSchema;
        
        try {

            String line;
            String sep = entrySep;
            if (sep == null || sep.isEmpty())
                sep = "\\s+";
            else
                sep = "\\s*" + sep + "\\s*";
            if (schema.getComponents().isEmpty())
                return 0;
            for (int k = 0; k < nNodes; k++) {
                line = FileIOUtils.nextLine(reader, false, false);
                if (line == null)throw new VNIOException("error in data file: too few lines: " + k + "<" + nNodes,
                                                 filePath, reader.getLineNumber(),
                                                 schema.getHeaderFile(), schema.getHeaderLine(), null);
                line = line.trim();
                Vector<String> substrings = new Vector<>();
                String[] items = StringUtils.findSubstrings(line, substrings).split(sep);
                for (int i = 0; i < items.length; i++)
                    if (items[i].startsWith("__"))
                        items[i] = substrings.get(Integer.parseInt(items[i].substring(2)));
                for (int l = 0; l < nComps; l++) {
                    int ll = offsets[l];

                    if (decimalSep != null && !decimalSep.isEmpty()) //decimalSep is null by default if not specified
                        items[ll] = items[ll].replaceAll(decimalSep, ".");
                    try {
                        switch (types[l]) {
                            case FIELD_DATA_LOGIC:
                                boolArrs[l].setBoolean(ind[l], items[ll].startsWith("1") || items[ll].startsWith("t"));
                                break;
                            case FIELD_DATA_BYTE:
                                byteArrs[l].setByte(ind[l], (byte) (0xff & Integer.parseInt(items[ll])));
                                break;
                            case FIELD_DATA_SHORT:
                                shortArrs[l].setShort(ind[l], Short.parseShort(items[ll]));
                                break;
                            case FIELD_DATA_INT:
                                intArrs[l].setInt(ind[l], Integer.parseInt(items[ll]));
                                break;
                            case FIELD_DATA_LONG:
                                longArrs[l].setLong(ind[l], Long.parseLong(items[ll]));
                                break;
                            case FIELD_DATA_FLOAT:
                                floatArrs[l].setFloat(ind[l], Float.parseFloat(items[ll]));
                                break;
                            case FIELD_DATA_DOUBLE:
                                dblArrs[l].setDouble(ind[l], Double.parseDouble(items[ll]));
                                break;
                            case FIELD_DATA_COMPLEX:
                                cplxArrs[l].setComplexFloat(ind[l], new float[] {Float.parseFloat(items[ll]), Float.parseFloat(items[ll + 1])});
                                break;
                            case FIELD_DATA_STRING:
                                strArrs[l].set(ind[l], items[ll].replaceAll("_;_", "\n"));
                                break;
                            case FIELD_DATA_OBJECT:
                            default:
                        }
                    } catch (NumberFormatException e) {
                         throw new VNIOException("error in data file: bad number format at item " + l + " " + model.schemas[l].getName() + " : " + items[ll] + "  ",
                                                 filePath, reader.getLineNumber(),
                                                 schema.getHeaderFile(), schema.getHeaderLine(), e);
                    }
                    catch (Exception e) {
                         throw new VNIOException("error in data file at item " + l + " " + model.schemas[l].getName() + " : " + items[ll] + "  ",
                                                 filePath, reader.getLineNumber(),
                                                 schema.getHeaderFile(), schema.getHeaderLine(), e);
                    }
                    ind[l] += vlens[l];
                }
            }
        
            return 0;
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new VNIOException("error in data file: line too short ", filePath, reader.getLineNumber(), schema.getHeaderFile(), schema.getHeaderLine(), e);
        } catch (IOException e) {
            throw new VNIOException("error in data file ", filePath, reader.getLineNumber(), schema.getHeaderFile(), schema.getHeaderLine(), e);
        }
    }
}
