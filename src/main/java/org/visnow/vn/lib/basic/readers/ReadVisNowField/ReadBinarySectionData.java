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

import java.io.EOFException;
import java.io.IOException;
import javax.imageio.stream.ImageInputStream;
import org.visnow.jlargearrays.ComplexFloatLargeArray;
import org.visnow.jscic.dataarrays.DataArrayType;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jlargearrays.UnsignedByteLargeArray;
import org.visnow.jlargearrays.DoubleLargeArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.IntLargeArray;
import org.visnow.jlargearrays.ShortLargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jlargearrays.LongLargeArray;
import org.visnow.vn.lib.basic.readers.ReadVisNowField.utils.FileSectionSchema;
import org.visnow.vn.lib.utils.io.VNIOException;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ReadBinarySectionData
{

    public static int readSectionData(SectionModel model, ImageInputStream inStream, String filePath) throws VNIOException
    {
        int nComps = model.nItems;
        long nNodes = model.nData;
        int[] offsets = model.offsets;
        DataArrayType[] types = model.types;
        int[] vlens = model.vlens;
        long[] ind = model.ind;
        LogicLargeArray[] boolArrs =        model.boolArrs;
        UnsignedByteLargeArray[] byteArrs = model.byteArrs;
        ShortLargeArray[] shortArrs =       model.shortArrs;
        IntLargeArray[] intArrs =           model.intArrs;
        LongLargeArray[] longArrs =         model.longArrs;
        FloatLargeArray[] floatArrs =       model.floatArrs;
        DoubleLargeArray[] dblArrs =        model.dblArrs;
        ComplexFloatLargeArray[] cplxArrs = model.cplxArrs;
        FileSectionSchema schema = model.sectionSchema;
        try {
            if (schema.getComponents().isEmpty())
                return 0;
            if (schema.getNComponents() == 1) {
                switch (types[0]) {
                    case FIELD_DATA_LOGIC: {
                        long dataLen = boolArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        byte[] buffer = new byte[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            int k = 0;
                            for (long j = i * bufferlen; j < i * bufferlen + length; j++) {
                                boolArrs[0].setByte(j, buffer[k++]);
                            }
                        }
                    }
                    break;
                    case FIELD_DATA_BYTE: {
                        long dataLen = byteArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        byte[] buffer = new byte[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, byteArrs[0], i * bufferlen, length);
                        }
                    }
                    break;
                    case FIELD_DATA_SHORT: {
                        long dataLen = shortArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        short[] buffer = new short[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) shortArrs[0].length() / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, shortArrs[0], i * bufferlen, length);
                        }
                    }
                    break;
                    case FIELD_DATA_INT: {
                        long dataLen = intArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        int[] buffer = new int[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, intArrs[0], i * bufferlen, length);
                        }
                    }
                    break;
                    case FIELD_DATA_LONG: {
                        long dataLen = longArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        long[] buffer = new long[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, longArrs[0], i * bufferlen, length);
                        }
                    }
                    break;
                    case FIELD_DATA_FLOAT: {
                        long dataLen = floatArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        float[] buffer = new float[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, floatArrs[0], i * bufferlen, length);
                        }
                    }
                    break;
                    case FIELD_DATA_DOUBLE: {
                        long dataLen = dblArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        double[] buffer = new double[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, dblArrs[0], i * bufferlen, length);
                        }
                    }
                    break;
                    case FIELD_DATA_COMPLEX: {
                        long dataLen = cplxArrs[0].length();
                        int bufferlen = (int) Math.min(dataLen, 1 << 27);
                        float[] buffer = new float[bufferlen];
                        long iters = dataLen <= bufferlen ? 1 : (int) Math.ceil((double) dataLen / (double) bufferlen);
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, cplxArrs[0].getRealArray(), i * bufferlen, length);
                        }
                        for (long i = 0; i < iters; i++) {
                            int length = i < iters - 1 ? bufferlen : (int) (dataLen - i * bufferlen);
                            inStream.readFully(buffer, 0, length);
                            LargeArrayUtils.arraycopy(buffer, 0, cplxArrs[0].getImaginaryArray(), i * bufferlen, length);
                        }
                    }
                    break;
                    default:
                }
                return 0;
            } else
                for (long k = 0; k < nNodes; k++) {
                    int cPos = 0;
                    for (int l = 0; l < nComps; l++) {
                        int ll = offsets[l] - cPos;
                        cPos = offsets[l] + types[l].getSize();
                        inStream.skipBytes(ll);
                        switch (types[l]) {
                            case FIELD_DATA_LOGIC:
                                boolArrs[l].setByte(ind[l], inStream.readByte());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_BYTE:
                                byteArrs[l].setByte(ind[l], inStream.readByte());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_SHORT:
                                shortArrs[l].setShort(ind[l], inStream.readShort());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_INT:
                                intArrs[l].setInt(ind[l], inStream.readInt());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_LONG:
                                longArrs[l].setLong(ind[l], inStream.readLong());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_FLOAT:
                                floatArrs[l].setFloat(ind[l], inStream.readFloat());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_DOUBLE:
                                dblArrs[l].setDouble(ind[l], inStream.readDouble());
                                ind[l] += vlens[l];
                                break;
                            case FIELD_DATA_COMPLEX:
                                cplxArrs[l].setComplexFloat(ind[l], new float[]{inStream.readFloat(), inStream.readFloat()});

                        }
                    }
                }
        } 
        catch (EOFException ex) {
            System.out.println("Premature end of file in " + filePath);
        }
        catch (IOException e) {
            throw new VNIOException("error in data file ", filePath, -1, schema.getHeaderFile(), schema.getHeaderLine(), e);
        }
        return 0;
    }
}
