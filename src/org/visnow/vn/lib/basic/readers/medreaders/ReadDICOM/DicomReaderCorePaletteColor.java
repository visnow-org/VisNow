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

package org.visnow.vn.lib.basic.readers.medreaders.ReadDICOM;

import com.pixelmed.dicom.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.stream.FileImageInputStream;
import org.visnow.jscic.dataarrays.DataArray;
import static org.apache.commons.math3.util.FastMath.*;
import org.visnow.jlargearrays.IntLargeArray;

/**
 *
 * @author Bartosz Borucki (babor@icm.edu.pl)
 * University of Warsaw, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class DicomReaderCorePaletteColor extends DicomReaderCore
{

    public DicomReaderCorePaletteColor()
    {
    }

    @Override
    public DataArray[] readDicomDataArray(ArrayList<DICOMSortingEntry> entries, int readAs, int lowCrop, int highCrop, int[] dims, int[] downsize, boolean interpolateMissingSlices, boolean withProgress, float progressModifier) throws IOException, DicomException
    {
        if (entries == null || entries.size() < 1 || dims == null) {
            return null;
        }

        DataArray[] outDataArrays = new DataArray[3];

        String patientName = "dicom_data";

        AttributeList atl;
        Attribute att;
        int samplesPerPixel, width, height;
        String photometricInterpretation = null;

        atl = entries.get(0).getHeader();

        att = atl.get(TagFromName.PhotometricInterpretation);
        if (att == null) {
            return null;
        }
        photometricInterpretation = att.getSingleStringValueOrNull();
        if (photometricInterpretation == null || !photometricInterpretation.equals("PALETTE COLOR")) {
            return null;
        }

        att = atl.get(TagFromName.SamplesPerPixel);
        samplesPerPixel = att.getSingleIntegerValueOrDefault(1);

        if (samplesPerPixel != 1) {
            System.err.println("DICOM ERROR: Wrong SamplesPerPixel for " + photometricInterpretation + "!");
            return null;
        }

        att = atl.get(TagFromName.Columns);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return null;
        }
        width = att.getSingleIntegerValueOrDefault(0);
        if (width == 0) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return null;
        }

        att = atl.get(TagFromName.Rows);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return null;
        }
        height = att.getSingleIntegerValueOrDefault(0);
        if (height == 0) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return null;
        }

        if ((int) ceil((double) width / (double) downsize[0]) != dims[0] || (int) ceil((double) height / (double) downsize[1]) != dims[1]) {
            System.err.println("ERROR: DICOM file not compatible with selected set!");
            return null;
        }

        att = atl.get(TagFromName.PatientName);
        if (att != null) {
            patientName = att.getSingleStringValueOrDefault("dicom_data");
        }
        patientName = patientName.replaceAll("^", "");
        if (patientName.startsWith("0") ||
            patientName.startsWith("1") ||
            patientName.startsWith("2") ||
            patientName.startsWith("3") ||
            patientName.startsWith("4") ||
            patientName.startsWith("5") ||
            patientName.startsWith("6") ||
            patientName.startsWith("7") ||
            patientName.startsWith("8") ||
            patientName.startsWith("9")) {
            patientName = "_" + patientName;
        }

        long nSliceData = (long)dims[0] * (long)dims[1];
        int nSlices = 1;
        if (dims.length == 3) {
            nSlices = dims[2];
        }
        long nData = nSliceData * (long)nSlices;
        long offset;
        int bgValueGlobalR = 0;
        int bgValueGlobalG = 0;
        int bgValueGlobalB = 0;

        System.out.println("DICOM reader: reading " + nSlices + " slice(s) with auto data detection");
        IntLargeArray iDataRed = new IntLargeArray(nData);
        IntLargeArray iDataGreen = new IntLargeArray(nData);
        IntLargeArray iDataBlue = new IntLargeArray(nData);

        for (int i = 0, i2 = 0; i < entries.size(); i += downsize[2], i2++) {
            if (entries.get(i) == null) {
                continue;
            }
            offset = (long)i2 * nSliceData;

            if (!readDicomArrayOffset(entries.get(i), iDataRed, iDataGreen, iDataBlue, offset, dims, downsize)) {
                entries.set(i, null);
            }

            if (withProgress) {
                progress = (0.25f + (i + 1) * 0.75f / entries.size()) * progressModifier;
                fireProgressChanged();
            }
        }

        if (interpolateMissingSlices) {
            for (int i = 0, i2 = 0; i < entries.size(); i += downsize[2], i2++) {
                if (entries.get(i) != null) {
                    continue;
                }

                offset = (long)i2 * nSliceData;

                int prev = i;
                while (prev > 0) {
                    prev -= downsize[2];
                    if (entries.get(prev) != null) {
                        break;
                    }
                }

                int next = i;
                while (next < entries.size() - 1) {
                    next += downsize[2];
                    if (entries.get(next) != null) {
                        break;
                    }
                }

                if (prev < 0 || next >= entries.size()) {
                    for (long j = 0; j < nSliceData; j++) {
                        iDataRed.setInt(offset + j, bgValueGlobalR);
                        iDataGreen.setInt(offset + j, bgValueGlobalG);
                        iDataBlue.setInt(offset + j, bgValueGlobalB);
                    }
                    continue;
                }

                if (next == i + 1 && prev == i - 1) {
                    for (long j = 0; j < nSliceData; j++) {
                        iDataRed.setInt(offset + j, (int) round((iDataRed.getFloat(offset - nSliceData + j) + iDataRed.getFloat(offset + nSliceData + j)) / 2.0f));
                        iDataGreen.setInt(offset + j, (int) round((iDataGreen.getFloat(offset - nSliceData + j) + iDataGreen.getFloat(offset + nSliceData + j)) / 2.0f));
                        iDataBlue.setInt(offset + j, (int) round((iDataBlue.getFloat(offset - nSliceData + j) + iDataBlue.getFloat(offset + nSliceData + j)) / 2.0f));
                    }
                } else {
                    float prevW, nextW;
                    int prevStep = (i - prev) / downsize[2];
                    int nextStep = (next - i) / downsize[2];
                    prevW = 1.0f / (float) prevStep;
                    nextW = 1.0f / (float) nextStep;
                    for (long j = 0; j < nSliceData; j++) {
                        iDataRed.setInt(offset + j, (int) round((iDataRed.getFloat(offset - (long)prevStep * nSliceData + j) * prevW + iDataRed.getFloat(offset + (long)nextStep * nSliceData + j) * nextW) / (nextW + prevW)));
                        iDataGreen.setInt(offset + j, (int) round((iDataGreen.getFloat(offset - (long)prevStep * nSliceData + j) * prevW + iDataGreen.getFloat(offset + (long)nextStep * nSliceData + j) * nextW) / (nextW + prevW)));
                        iDataBlue.setInt(offset + j, (int) round((iDataBlue.getFloat(offset - (long)prevStep * nSliceData + j) * prevW + iDataBlue.getFloat(offset + (long)nextStep * nSliceData + j) * nextW) / (nextW + prevW)));
                    }
                }
            }
        } else {
            for (int i = 0, i2 = 0; i < entries.size(); i += downsize[2], i2++) {
                if (entries.get(i) != null) {
                    continue;
                }

                offset = (long)i2 * nSliceData;
                for (long j = 0; j < nSliceData; j++) {
                    iDataRed.setInt(offset + j, bgValueGlobalR);
                    iDataGreen.setInt(offset + j, bgValueGlobalG);
                    iDataBlue.setInt(offset + j, bgValueGlobalB);
                }
            }
        }

        outDataArrays[0] = DataArray.create(iDataRed, 1, patientName + "_red");
        outDataArrays[1] = DataArray.create(iDataGreen, 1, patientName + "_green");
        outDataArrays[2] = DataArray.create(iDataBlue, 1, patientName + "_blue");
        return outDataArrays;
    }

    @Override
    public DataArray[] readDicomDataArrayFrames(DICOMSortingEntry entry, int readAs, int lowCrop, int highCrop, int[] dims, int[] downsize, boolean withProgress, float progressModifier, boolean framesAsDim, int framesRangeLow, int framesRangeUp) throws IOException, DicomException
    {
        //        if(!framesAsDim) {
        //            System.err.println("ERROR: reading frames as timesteps in PaletteColor not supported!");
        //            return null;
        //        }

        if (entry == null || dims == null) {
            return null;
        }

        DataArray[] outDataArrays = new DataArray[3];

        String patientName = "dicom_data";

        AttributeList atl;
        Attribute att;
        int samplesPerPixel, width, height;
        String photometricInterpretation = null;

        atl = entry.getHeader();

        att = atl.get(TagFromName.PhotometricInterpretation);
        if (att == null) {
            return null;
        }
        photometricInterpretation = att.getSingleStringValueOrNull();
        if (photometricInterpretation == null || !photometricInterpretation.equals("PALETTE COLOR")) {
            return null;
        }

        att = atl.get(TagFromName.SamplesPerPixel);
        samplesPerPixel = att.getSingleIntegerValueOrDefault(1);

        if (samplesPerPixel != 1) {
            System.err.println("DICOM ERROR: Wrong SamplesPerPixel for " + photometricInterpretation + "!");
            return null;
        }

        att = atl.get(TagFromName.Columns);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return null;
        }
        width = att.getSingleIntegerValueOrDefault(0);
        if (width == 0) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return null;
        }

        att = atl.get(TagFromName.Rows);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return null;
        }
        height = att.getSingleIntegerValueOrDefault(0);
        if (height == 0) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return null;
        }

        att = atl.get(TagFromName.NumberOfFrames);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read NumberOfFrames value!");
            return null;
        }
        int nFrames = att.getSingleIntegerValueOrDefault(0);
        if (nFrames == 0) {
            System.err.println("DICOM ERROR: Cannot read NumberOfFrames value!");
            return null;
        }

        if ((int) ceil((double) width / (double) downsize[0]) != dims[0] || (int) ceil((double) height / (double) downsize[1]) != dims[1]) {
            System.err.println("ERROR: DICOM file not compatible with selected set!");
            return null;
        }

        att = atl.get(TagFromName.PatientName);
        if (att != null) {
            patientName = att.getSingleStringValueOrDefault("dicom_data");
        }
        patientName = patientName.replaceAll("^", "");
        if (patientName.startsWith("0") ||
            patientName.startsWith("1") ||
            patientName.startsWith("2") ||
            patientName.startsWith("3") ||
            patientName.startsWith("4") ||
            patientName.startsWith("5") ||
            patientName.startsWith("6") ||
            patientName.startsWith("7") ||
            patientName.startsWith("8") ||
            patientName.startsWith("9")) {
            patientName = "_" + patientName;
        }

        if (framesAsDim) {
            long nData = (long)dims[0] * (long)dims[1] * (long)dims[2];
            System.out.println("DICOM reader: reading volume with auto data detection");
            IntLargeArray iDataRed = new IntLargeArray(nData);
            IntLargeArray iDataGreen = new IntLargeArray(nData);
            IntLargeArray iDataBlue = new IntLargeArray(nData);

            if (!readDicomArrayFrames(entry, iDataRed, iDataGreen, iDataBlue, dims, downsize)) {
                return null;
            }

            if (withProgress) {
                progress = progressModifier;
                fireProgressChanged();
            }

            outDataArrays[0] = DataArray.create(iDataRed, 1, patientName + "_red");
            outDataArrays[1] = DataArray.create(iDataGreen, 1, patientName + "_green");
            outDataArrays[2] = DataArray.create(iDataBlue, 1, patientName + "_blue");

        } else {

            long nData = (long)dims[0] * (long)dims[1];
            int nFramesToRead = framesRangeUp - framesRangeLow + 1;
            System.out.println("DICOM reader: reading frames with auto data detection");
            IntLargeArray[] iDataRed = new IntLargeArray[nFramesToRead];
            IntLargeArray[] iDataGreen = new IntLargeArray[nFramesToRead];
            IntLargeArray[] iDataBlue = new IntLargeArray[nFramesToRead];
            for (int i = 0; i < nFramesToRead; i++) {
                iDataRed[i] = new IntLargeArray(nData);
                iDataGreen[i] = new IntLargeArray(nData);
                iDataBlue[i] = new IntLargeArray(nData);
                
            }

            if (!readDicomArrayFrames(entry, iDataRed, iDataGreen, iDataBlue, dims, downsize, framesRangeLow, framesRangeUp)) {
                return null;
            }

            if (withProgress) {
                progress = progressModifier;
                fireProgressChanged();
            }

            outDataArrays[0] = DataArray.create(iDataRed[0], 1, patientName + "_red");
            outDataArrays[0].getTimeData().clear();
            for (int n = 0; n < nFramesToRead; n++) {
                outDataArrays[0].addRawArray(iDataRed[n], n + framesRangeLow);
            }

            outDataArrays[1] = DataArray.create(iDataGreen[0], 1, patientName + "_green");
            outDataArrays[1].getTimeData().clear();
            for (int n = 0; n < nFramesToRead; n++) {
                outDataArrays[1].addRawArray(iDataGreen[n], n + framesRangeLow);
            }

            outDataArrays[2] = DataArray.create(iDataBlue[0], 1, patientName + "_blue");
            outDataArrays[2].getTimeData().clear();
            for (int n = 0; n < nFramesToRead; n++) {
                outDataArrays[2].addRawArray(iDataBlue[n], n + framesRangeLow);
            }

        }
        return outDataArrays;
    }

    private boolean readDicomArrayOffset(DICOMSortingEntry entry, IntLargeArray iDataRed, IntLargeArray iDataGreen, IntLargeArray iDataBlue, long offset, int[] dims, int[] downsize) throws DicomException
    {
        if (entry == null || iDataRed == null || iDataGreen == null || iDataBlue == null || dims == null || downsize == null) {
            return false;
        }

        if (offset >= iDataRed.length() || iDataRed.length() != iDataGreen.length() || iDataRed.length() != iDataBlue.length()) {
            return false;
        }

        AttributeList atl = null;
        try {
            DicomInputStream dis = new DicomInputStream(new File(entry.getFilePath()));
            atl = new AttributeList();
            atl.read(dis);
            dis.close();
        } catch (Exception ex) {
            System.err.println("ERROR: " + ex.getMessage());
            return false;
        }

        Attribute att = atl.get(TagFromName.PhotometricInterpretation);
        if (att == null) {
            System.err.println("DICOM ERROR: Wrong PhotometricInterpretation!");
            return false;
        }
        String photometricInterpretation = att.getSingleStringValueOrNull();
        if (photometricInterpretation == null || !photometricInterpretation.equals("PALETTE COLOR")) {
            System.err.println("DICOM ERROR: Wrong PhotometricInterpretation!");
            return false;
        }

        att = atl.get(TagFromName.SamplesPerPixel);
        int samplesPerPixel = att.getSingleIntegerValueOrDefault(1);

        if (samplesPerPixel != 1) {
            System.err.println("DICOM ERROR: Wrong SamplesPerPixel for " + photometricInterpretation + "!");
            return false;
        }

        // - read data
        att = atl.get(TagFromName.Columns);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return false;
        }
        int width = att.getSingleIntegerValueOrDefault(0);
        if (width == 0) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return false;
        }

        att = atl.get(TagFromName.Rows);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return false;
        }
        int height = att.getSingleIntegerValueOrDefault(0);
        if (height == 0) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return false;
        }

        if ((int) ceil((double) width / (double) downsize[0]) != dims[0] || (int) ceil((double) height / (double) downsize[1]) != dims[1]) {
            System.err.println("ERROR: DICOM file not compatible with selected set!");
            return false;
        }

        int nSliceData = width * height;

        att = atl.get(TagFromName.BitsAllocated);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read BitsAllocated!");
            return false;
        }
        int bitsAllocated = att.getSingleIntegerValueOrDefault(8);

        att = atl.get(TagFromName.PixelData);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read PixelData!");
            return false;
        }

        int[] redLUTDescriptor = new int[3];
        int[] greenLUTDescriptor = new int[3];
        int[] blueLUTDescriptor = new int[3];
        int depth, rOff, gOff, bOff;
        int N = 0;

        byte[] bRedLUT = null;
        byte[] bGreenLUT = null;
        byte[] bBlueLUT = null;

        short[] tmp = null;
        int[] iRedLUT = null;
        int[] iGreenLUT = null;
        int[] iBlueLUT = null;

        att = atl.get(TagFromName.RedPaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableDescriptor!");
            return false;
        }
        redLUTDescriptor = att.getIntegerValues();
        if (redLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableDescriptor!");
            return false;
        }

        att = atl.get(TagFromName.GreenPaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableDescriptor!");
            return false;
        }
        greenLUTDescriptor = att.getIntegerValues();
        if (greenLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableDescriptor!");
            return false;
        }

        att = atl.get(TagFromName.BluePaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableDescriptor!");
            return false;
        }
        blueLUTDescriptor = att.getIntegerValues();
        if (blueLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableDescriptor!");
            return false;
        }

        if (redLUTDescriptor.length != 3 || greenLUTDescriptor.length != 3 || blueLUTDescriptor.length != 3) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor!");
            return false;
        }

        if (!(redLUTDescriptor[0] == blueLUTDescriptor[0] && blueLUTDescriptor[0] == greenLUTDescriptor[0])) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor number of entries!");
            return false;
        }
        if (!(redLUTDescriptor[2] == blueLUTDescriptor[2] && blueLUTDescriptor[2] == greenLUTDescriptor[2])) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor bits for entry!");
            return false;
        }

        depth = redLUTDescriptor[2];
        rOff = redLUTDescriptor[1];
        gOff = greenLUTDescriptor[1];
        bOff = blueLUTDescriptor[1];

        if (depth != 16 && depth != 8) {
            System.err.println("DICOM ERROR: Wrong color depth for entry!");
            return false;
        }

        if (redLUTDescriptor[0] == 0) {
            N = 1 << 16;
        } else {
            N = redLUTDescriptor[0];
        }

        switch (depth) {
            case 8: // 8-bits per palette entry
                bRedLUT = new byte[N];
                bGreenLUT = new byte[N];
                bBlueLUT = new byte[N];

                att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }

                try {
                    bRedLUT = att.getByteValues();
                    if (bRedLUT == null || bRedLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }

                    att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }
                    bGreenLUT = att.getByteValues();
                    if (bGreenLUT == null || bGreenLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }

                    att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                    bBlueLUT = att.getByteValues();
                    if (bBlueLUT == null || bBlueLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                } catch (DicomException ex) {
                    att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bRedLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bRedLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iRedLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iRedLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }

                    att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bGreenLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bGreenLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iGreenLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iGreenLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }

                    att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bBlueLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bBlueLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iBlueLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iBlueLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }
                }
                break;
            case 16: // 16-bits per palette entry
                tmp = new short[N];
                iRedLUT = new int[N];
                iGreenLUT = new int[N];
                iBlueLUT = new int[N];

                att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iRedLUT[i] = tmp[i] & 0xFFFF;
                }

                att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iGreenLUT[i] = tmp[i] & 0xFFFF;
                }

                att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iBlueLUT[i] = tmp[i] & 0xFFFF;
                }

                break;
        }

        att = atl.get(TagFromName.PixelData);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read PixelData!");
            return false;
        }

        byte[] bSliceData = null;
        short[] sSliceData = null;
        int[] iSliceData = null;
        int v;

        switch (bitsAllocated) {
            case 8:
                try {
                    bSliceData = att.getByteValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (bSliceData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (bSliceData.length != nSliceData) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            case 16:
                try {
                    sSliceData = att.getShortValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (sSliceData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (sSliceData.length != nSliceData) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            case 32:
                try {
                    iSliceData = att.getIntegerValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (iSliceData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (iSliceData.length != nSliceData) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            default:
                System.err.println("DICOM ERROR: Unsupported bits allocated!");
                return false;
        }

        long lc;
        switch (depth) {
            case 8:
                switch (bitsAllocated) {
                    case 8:
                        lc = 0;
                        for (int y = 0; y < height; y += downsize[1]) {
                            for (int x = 0; x < width; x += downsize[0]) {
                                v = (int) (bSliceData[y * width + x] & 0xFF);
                                iDataRed.setInt(offset + lc, (int) (bRedLUT[v - rOff] & 0xff));
                                iDataGreen.setInt(offset + lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                iDataBlue.setInt(offset + lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                lc++;
                            }
                        }
                        break;
                    case 16:
                        lc = 0;
                        for (int y = 0; y < height; y += downsize[1]) {
                            for (int x = 0; x < width; x += downsize[0]) {
                                v = (int) (sSliceData[y * width + x] & 0xFFFF);
                                iDataRed.setInt(offset + lc, (int) (bRedLUT[v - rOff] & 0xff));
                                iDataGreen.setInt(offset + lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                iDataBlue.setInt(offset + lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                lc++;
                            }
                        }
                        break;
                    case 32:
                        lc = 0;
                        for (int y = 0; y < height; y += downsize[1]) {
                            for (int x = 0; x < width; x += downsize[0]) {
                                v = iSliceData[y * width + x];
                                iDataRed.setInt(offset + lc, (int) (bRedLUT[v - rOff] & 0xff));
                                iDataGreen.setInt(offset + lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                iDataBlue.setInt(offset + lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                lc++;
                            }
                        }
                        break;
                    default:
                        return false;
                }
                break;
            case 16:
                switch (bitsAllocated) {
                    case 8:
                        lc = 0;
                        for (int y = 0; y < height; y += downsize[1]) {
                            for (int x = 0; x < width; x += downsize[0]) {
                                v = (int) (bSliceData[y * width + x] & 0xFF);
                                iDataRed.setInt(offset + lc, iRedLUT[v - rOff]);
                                iDataGreen.setInt(offset + lc, iGreenLUT[v - gOff]);
                                iDataBlue.setInt(offset + lc, iBlueLUT[v - bOff]);
                                lc++;
                            }
                        }
                        break;
                    case 16:
                        lc = 0;
                        for (int y = 0; y < height; y += downsize[1]) {
                            for (int x = 0; x < width; x += downsize[0]) {
                                v = (int) (sSliceData[y * width + x] & 0xFFFF);
                                iDataRed.setInt(offset + lc, iRedLUT[v - rOff]);
                                iDataGreen.setInt(offset + lc, iGreenLUT[v - gOff]);
                                iDataBlue.setInt(offset + lc, iBlueLUT[v - bOff]);
                                lc++;
                            }
                        }
                        break;
                    case 32:
                        lc = 0;
                        for (int y = 0; y < height; y += downsize[1]) {
                            for (int x = 0; x < width; x += downsize[0]) {
                                v = iSliceData[y * width + x];
                                iDataRed.setInt(offset + lc, iRedLUT[v - rOff]);
                                iDataGreen.setInt(offset + lc, iGreenLUT[v - gOff]);
                                iDataBlue.setInt(offset + lc, iBlueLUT[v - bOff]);
                                lc++;
                            }
                        }
                        break;
                    default:
                        return false;
                }
                break;
            default:
                return false;
        }
        return true;
    }

    private boolean readDicomArrayFrames(DICOMSortingEntry entry, IntLargeArray iDataRed, IntLargeArray iDataGreen, IntLargeArray iDataBlue, int[] dims, int[] downsize) throws DicomException
    {
        if (entry == null || iDataRed == null || iDataGreen == null || iDataBlue == null || dims == null || downsize == null) {
            return false;
        }

        AttributeList atl = null;
        try {
            DicomInputStream dis = new DicomInputStream(new File(entry.getFilePath()));
            atl = new AttributeList();
            atl.read(dis);
            dis.close();
        } catch (Exception ex) {
            System.err.println("ERROR: " + ex.getMessage());
            return false;
        }

        Attribute att = atl.get(TagFromName.PhotometricInterpretation);
        if (att == null) {
            System.err.println("DICOM ERROR: Wrong PhotometricInterpretation!");
            return false;
        }
        String photometricInterpretation = att.getSingleStringValueOrNull();
        if (photometricInterpretation == null || !photometricInterpretation.equals("PALETTE COLOR")) {
            System.err.println("DICOM ERROR: Wrong PhotometricInterpretation!");
            return false;
        }

        att = atl.get(TagFromName.SamplesPerPixel);
        int samplesPerPixel = att.getSingleIntegerValueOrDefault(1);

        if (samplesPerPixel != 1) {
            System.err.println("DICOM ERROR: Wrong SamplesPerPixel for " + photometricInterpretation + "!");
            return false;
        }

        // - read data
        att = atl.get(TagFromName.Columns);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return false;
        }
        int width = att.getSingleIntegerValueOrDefault(0);
        if (width == 0) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return false;
        }

        att = atl.get(TagFromName.Rows);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return false;
        }
        int height = att.getSingleIntegerValueOrDefault(0);
        if (height == 0) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return false;
        }

        att = atl.get(TagFromName.NumberOfFrames);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read NumberOfFrames value!");
            return false;
        }
        int zdepth = att.getSingleIntegerValueOrDefault(0);
        if (zdepth == 0) {
            System.err.println("DICOM ERROR: Cannot read NumberOfFrames value!");
            return false;
        }

        if ((int) ceil((double) width / (double) downsize[0]) != dims[0] || (int) ceil((double) height / (double) downsize[1]) != dims[1] || (zdepth > 1 && (int) ceil((double) zdepth / (double) downsize[2]) != dims[2])) {
            System.err.println("ERROR: DICOM file not compatible with selected set!");
            return false;
        }

        int nData = width * height * zdepth;

        att = atl.get(TagFromName.BitsAllocated);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read BitsAllocated!");
            return false;
        }
        int bitsAllocated = att.getSingleIntegerValueOrDefault(8);

        att = atl.get(TagFromName.PixelData);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read PixelData!");
            return false;
        }

        int[] redLUTDescriptor = new int[3];
        int[] greenLUTDescriptor = new int[3];
        int[] blueLUTDescriptor = new int[3];
        int depth, rOff, gOff, bOff;
        int N = 0;

        byte[] bRedLUT = null;
        byte[] bGreenLUT = null;
        byte[] bBlueLUT = null;

        short[] tmp = null;
        int[] iRedLUT = null;
        int[] iGreenLUT = null;
        int[] iBlueLUT = null;

        att = atl.get(TagFromName.RedPaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableDescriptor!");
            return false;
        }
        redLUTDescriptor = att.getIntegerValues();
        if (redLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableDescriptor!");
            return false;
        }

        att = atl.get(TagFromName.GreenPaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableDescriptor!");
            return false;
        }
        greenLUTDescriptor = att.getIntegerValues();
        if (greenLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableDescriptor!");
            return false;
        }

        att = atl.get(TagFromName.BluePaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableDescriptor!");
            return false;
        }
        blueLUTDescriptor = att.getIntegerValues();
        if (blueLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableDescriptor!");
            return false;
        }

        if (redLUTDescriptor.length != 3 || greenLUTDescriptor.length != 3 || blueLUTDescriptor.length != 3) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor!");
            return false;
        }

        if (!(redLUTDescriptor[0] == blueLUTDescriptor[0] && blueLUTDescriptor[0] == greenLUTDescriptor[0])) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor number of entries!");
            return false;
        }
        if (!(redLUTDescriptor[2] == blueLUTDescriptor[2] && blueLUTDescriptor[2] == greenLUTDescriptor[2])) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor bits for entry!");
            return false;
        }

        depth = redLUTDescriptor[2];
        rOff = redLUTDescriptor[1];
        gOff = greenLUTDescriptor[1];
        bOff = blueLUTDescriptor[1];

        if (depth != 16 && depth != 8) {
            System.err.println("DICOM ERROR: Wrong color depth for entry!");
            return false;
        }

        if (redLUTDescriptor[0] == 0) {
            N = 1 << 16;
        } else {
            N = redLUTDescriptor[0];
        }

        switch (depth) {
            case 8: // 8-bits per palette entry
                bRedLUT = new byte[N];
                bGreenLUT = new byte[N];
                bBlueLUT = new byte[N];

                att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }

                try {
                    bRedLUT = att.getByteValues();
                    if (bRedLUT == null || bRedLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }

                    att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }
                    bGreenLUT = att.getByteValues();
                    if (bGreenLUT == null || bGreenLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }

                    att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                    bBlueLUT = att.getByteValues();
                    if (bBlueLUT == null || bBlueLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                } catch (DicomException ex) {
                    att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bRedLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bRedLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iRedLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iRedLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }

                    att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bGreenLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bGreenLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iGreenLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iGreenLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }

                    att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bBlueLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bBlueLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iBlueLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iBlueLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }
                }
                break;
            case 16: // 16-bits per palette entry
                tmp = new short[N];
                iRedLUT = new int[N];
                iGreenLUT = new int[N];
                iBlueLUT = new int[N];

                att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iRedLUT[i] = tmp[i] & 0xFFFF;
                }

                att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iGreenLUT[i] = tmp[i] & 0xFFFF;
                }

                att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iBlueLUT[i] = tmp[i] & 0xFFFF;
                }

                break;
        }

        att = atl.get(TagFromName.PixelData);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read PixelData!");
            return false;
        }

        byte[] bVolumeData = null;
        short[] sVolumeData = null;
        int[] iVolumeData = null;
        int v;

        switch (bitsAllocated) {
            case 8:
                try {
                    if (att instanceof OtherByteAttributeOnDisk) {
                        long off = ((OtherByteAttributeOnDisk) att).getByteOffset();
                        ((OtherByteAttributeOnDisk) att).removeValues();
                        File f = ((OtherByteAttributeOnDisk) att).getFile();
                        if (f == null) {
                            f = new File(entry.getFilePath());
                        }
                        FileImageInputStream in = new FileImageInputStream(f);
                        bVolumeData = new byte[nData];
                        in.seek(off);
                        in.readFully(bVolumeData, 0, nData);
                    } else {
                        bVolumeData = att.getByteValues();
                    }
                } catch (Exception dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (bVolumeData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (bVolumeData.length != nData) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            case 16:
                try {
                    sVolumeData = att.getShortValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (sVolumeData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (sVolumeData.length != nData) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            case 32:
                try {
                    iVolumeData = att.getIntegerValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (iVolumeData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (iVolumeData.length != nData) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            default:
                System.err.println("DICOM ERROR: Unsupported bits allocated!");
                return false;
        }

        long lc;
        switch (depth) {
            case 8:
                switch (bitsAllocated) {
                    case 8:
                        lc = 0;
                        for (int z = 0; z < zdepth; z += downsize[2]) {
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (bVolumeData[z * width * height + y * width + x] & 0xFF);
                                    iDataRed.setInt(lc, (int) (bRedLUT[v - rOff] & 0xff));
                                    iDataGreen.setInt(lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                    iDataBlue.setInt(lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 16:
                        lc = 0;
                        for (int z = 0; z < zdepth; z += downsize[2]) {
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (sVolumeData[z * width * height + y * width + x] & 0xFFFF);
                                    iDataRed.setInt(lc, (int) (bRedLUT[v - rOff] & 0xff));
                                    iDataGreen.setInt(lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                    iDataBlue.setInt(lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 32:
                        lc = 0;
                        for (int z = 0; z < zdepth; z += downsize[2]) {
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = iVolumeData[z * width * height + y * width + x];
                                    iDataRed.setInt(lc, (int) (bRedLUT[v - rOff] & 0xff));
                                    iDataGreen.setInt(lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                    iDataBlue.setInt(lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                    lc++;
                                }
                            }
                        }
                        break;
                    default:
                        return false;
                }
                break;
            case 16:
                switch (bitsAllocated) {
                    case 8:
                        lc = 0;
                        for (int z = 0; z < zdepth; z += downsize[2]) {
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (bVolumeData[z * width * height + y * width + x] & 0xFF);
                                    iDataRed.setInt(lc, iRedLUT[v - rOff]);
                                    iDataGreen.setInt(lc, iGreenLUT[v - gOff]);
                                    iDataBlue.setInt(lc, iBlueLUT[v - bOff]);
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 16:
                        lc = 0;
                        for (int z = 0; z < zdepth; z += downsize[2]) {
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (sVolumeData[z * width * height + y * width + x] & 0xFFFF);
                                    iDataRed.setInt(lc, iRedLUT[v - rOff]);
                                    iDataGreen.setInt(lc, iGreenLUT[v - gOff]);
                                    iDataBlue.setInt(lc, iBlueLUT[v - bOff]);
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 32:
                        lc = 0;
                        for (int z = 0; z < zdepth; z += downsize[2]) {
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = iVolumeData[z * width * height + y * width + x];
                                    iDataRed.setInt(lc, iRedLUT[v - rOff]);
                                    iDataGreen.setInt(lc, iGreenLUT[v - gOff]);
                                    iDataBlue.setInt(lc, iBlueLUT[v - bOff]);
                                    lc++;
                                }
                            }
                        }
                        break;
                    default:
                        return false;
                }
                break;
            default:
                return false;
        }
        return true;
    }

    private boolean readDicomArrayFrames(DICOMSortingEntry entry, IntLargeArray[] iDataRed, IntLargeArray[] iDataGreen, IntLargeArray[] iDataBlue, int[] dims, int[] downsize, int framesRangeLow, int framesRangeUp) throws DicomException
    {
        if (entry == null || iDataRed == null || iDataGreen == null || iDataBlue == null || dims == null || downsize == null) {
            return false;
        }

        AttributeList atl = null;
        try {
            DicomInputStream dis = new DicomInputStream(new File(entry.getFilePath()));
            atl = new AttributeList();
            atl.read(dis);
            dis.close();
        } catch (Exception ex) {
            System.err.println("ERROR: " + ex.getMessage());
            return false;
        }

        Attribute att = atl.get(TagFromName.PhotometricInterpretation);
        if (att == null) {
            System.err.println("DICOM ERROR: Wrong PhotometricInterpretation!");
            return false;
        }
        String photometricInterpretation = att.getSingleStringValueOrNull();
        if (photometricInterpretation == null || !photometricInterpretation.equals("PALETTE COLOR")) {
            System.err.println("DICOM ERROR: Wrong PhotometricInterpretation!");
            return false;
        }

        att = atl.get(TagFromName.SamplesPerPixel);
        int samplesPerPixel = att.getSingleIntegerValueOrDefault(1);

        if (samplesPerPixel != 1) {
            System.err.println("DICOM ERROR: Wrong SamplesPerPixel for " + photometricInterpretation + "!");
            return false;
        }

        // - read data
        att = atl.get(TagFromName.Columns);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return false;
        }
        int width = att.getSingleIntegerValueOrDefault(0);
        if (width == 0) {
            System.err.println("DICOM ERROR: Cannot read Columns value!");
            return false;
        }

        att = atl.get(TagFromName.Rows);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return false;
        }
        int height = att.getSingleIntegerValueOrDefault(0);
        if (height == 0) {
            System.err.println("DICOM ERROR: Cannot read Rows value!");
            return false;
        }

        att = atl.get(TagFromName.NumberOfFrames);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read NumberOfFrames value!");
            return false;
        }
        int nFrames = att.getSingleIntegerValueOrDefault(0);
        if (nFrames == 0) {
            System.err.println("DICOM ERROR: Cannot read NumberOfFrames value!");
            return false;
        }

        if ((int) ceil((double) width / (double) downsize[0]) != dims[0] || (int) ceil((double) height / (double) downsize[1]) != dims[1]) {
            System.err.println("ERROR: DICOM file not compatible with selected set!");
            return false;
        }

        int nData = width * height;
        int nFramesToRead = framesRangeUp - framesRangeLow + 1;

        att = atl.get(TagFromName.BitsAllocated);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read BitsAllocated!");
            return false;
        }
        int bitsAllocated = att.getSingleIntegerValueOrDefault(8);

        att = atl.get(TagFromName.PixelData);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read PixelData!");
            return false;
        }

        int[] redLUTDescriptor = new int[3];
        int[] greenLUTDescriptor = new int[3];
        int[] blueLUTDescriptor = new int[3];
        int depth, rOff, gOff, bOff;
        int N = 0;

        byte[] bRedLUT = null;
        byte[] bGreenLUT = null;
        byte[] bBlueLUT = null;

        short[] tmp = null;
        int[] iRedLUT = null;
        int[] iGreenLUT = null;
        int[] iBlueLUT = null;

        att = atl.get(TagFromName.RedPaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableDescriptor!");
            return false;
        }
        redLUTDescriptor = att.getIntegerValues();
        if (redLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableDescriptor!");
            return false;
        }

        att = atl.get(TagFromName.GreenPaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableDescriptor!");
            return false;
        }
        greenLUTDescriptor = att.getIntegerValues();
        if (greenLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableDescriptor!");
            return false;
        }

        att = atl.get(TagFromName.BluePaletteColorLookupTableDescriptor);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableDescriptor!");
            return false;
        }
        blueLUTDescriptor = att.getIntegerValues();
        if (blueLUTDescriptor == null) {
            System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableDescriptor!");
            return false;
        }

        if (redLUTDescriptor.length != 3 || greenLUTDescriptor.length != 3 || blueLUTDescriptor.length != 3) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor!");
            return false;
        }

        if (!(redLUTDescriptor[0] == blueLUTDescriptor[0] && blueLUTDescriptor[0] == greenLUTDescriptor[0])) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor number of entries!");
            return false;
        }
        if (!(redLUTDescriptor[2] == blueLUTDescriptor[2] && blueLUTDescriptor[2] == greenLUTDescriptor[2])) {
            System.err.println("DICOM ERROR: Wrong ColorLookupTableDescriptor bits for entry!");
            return false;
        }

        depth = redLUTDescriptor[2];
        rOff = redLUTDescriptor[1];
        gOff = greenLUTDescriptor[1];
        bOff = blueLUTDescriptor[1];

        if (depth != 16 && depth != 8) {
            System.err.println("DICOM ERROR: Wrong color depth for entry!");
            return false;
        }

        if (redLUTDescriptor[0] == 0) {
            N = 1 << 16;
        } else {
            N = redLUTDescriptor[0];
        }

        switch (depth) {
            case 8: // 8-bits per palette entry
                bRedLUT = new byte[N];
                bGreenLUT = new byte[N];
                bBlueLUT = new byte[N];

                att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }

                try {
                    bRedLUT = att.getByteValues();
                    if (bRedLUT == null || bRedLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }

                    att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }
                    bGreenLUT = att.getByteValues();
                    if (bGreenLUT == null || bGreenLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }

                    att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                    bBlueLUT = att.getByteValues();
                    if (bBlueLUT == null || bBlueLUT.length != N) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                } catch (DicomException ex) {
                    att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bRedLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bRedLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iRedLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iRedLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }

                    att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bGreenLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bGreenLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iGreenLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iGreenLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }

                    att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                    if (att == null) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }
                    tmp = att.getShortValues();
                    if (tmp == null || (tmp.length != N && tmp.length != N / 2)) {
                        System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                        return false;
                    }

                    if (tmp.length == N / 2) {
                        for (int i = 0; i < tmp.length; i++) {
                            bBlueLUT[2 * i] = (byte) ((int) (tmp[i] & 0xFF00) >> 8);
                            bBlueLUT[2 * i + 1] = (byte) (tmp[i] & 0x00FF);
                        }
                    } else {
                        depth = 16;
                        iBlueLUT = new int[N];
                        for (int i = 0; i < N; i++) {
                            iBlueLUT[i] = tmp[i] & 0xFFFF;
                        }
                    }
                }
                break;
            case 16: // 16-bits per palette entry
                tmp = new short[N];
                iRedLUT = new int[N];
                iGreenLUT = new int[N];
                iBlueLUT = new int[N];

                att = atl.get(TagFromName.RedPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read RedPaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iRedLUT[i] = tmp[i] & 0xFFFF;
                }

                att = atl.get(TagFromName.GreenPaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read GreenPaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iGreenLUT[i] = tmp[i] & 0xFFFF;
                }

                att = atl.get(TagFromName.BluePaletteColorLookupTableData);
                if (att == null) {
                    System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                    return false;
                }
                tmp = att.getShortValues();
                if (tmp == null || tmp.length != N) {
                    System.err.println("DICOM ERROR: Cannot read BluePaletteColorLookupTableData!");
                    return false;
                }
                for (int i = 0; i < N; i++) {
                    iBlueLUT[i] = tmp[i] & 0xFFFF;
                }

                break;
        }

        att = atl.get(TagFromName.PixelData);
        if (att == null) {
            System.err.println("DICOM ERROR: Cannot read PixelData!");
            return false;
        }

        byte[] bVolumeData = null;
        short[] sVolumeData = null;
        int[] iVolumeData = null;
        int v;

        switch (bitsAllocated) {
            case 8:
                try {
                    if (att instanceof OtherByteAttributeOnDisk) {
                        long off = ((OtherByteAttributeOnDisk) att).getByteOffset();
                        ((OtherByteAttributeOnDisk) att).removeValues();
                        File f = ((OtherByteAttributeOnDisk) att).getFile();
                        if (f == null) {
                            f = new File(entry.getFilePath());
                        }
                        FileImageInputStream in = new FileImageInputStream(f);
                        bVolumeData = new byte[nData * nFrames];
                        in.seek(off);
                        in.readFully(bVolumeData, 0, nData * nFrames);
                    } else {
                        bVolumeData = att.getByteValues();
                    }
                } catch (Exception dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (bVolumeData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (bVolumeData.length != nData * nFrames) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            case 16:
                try {
                    sVolumeData = att.getShortValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (sVolumeData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (sVolumeData.length != nData * nFrames) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            case 32:
                try {
                    iVolumeData = att.getIntegerValues();
                } catch (DicomException dex) {
                    System.err.println("ERROR: " + dex.getMessage());
                    return false;
                }

                if (iVolumeData == null) {
                    System.err.println("DICOM ERROR: Cannot read PixelData!");
                    return false;
                }
                if (iVolumeData.length != nData * nFrames) {
                    System.err.println("Wrong PixelData size!");
                    return false;
                }
                break;
            default:
                System.err.println("DICOM ERROR: Unsupported bits allocated!");
                return false;
        }

        long lc;
        switch (depth) {
            case 8:
                switch (bitsAllocated) {
                    case 8:
                        for (int n = 0; n < nFramesToRead; n++) {
                            lc = 0;
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (bVolumeData[(n + framesRangeLow) * nData + y * width + x] & 0xFF);
                                    iDataRed[n].setInt(lc, (int) (bRedLUT[v - rOff] & 0xff));
                                    iDataGreen[n].setInt(lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                    iDataBlue[n].setInt(lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 16:
                        for (int n = 0; n < nFramesToRead; n++) {
                            lc = 0;
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (sVolumeData[(n + framesRangeLow) * nData + y * width + x] & 0xFFFF);
                                    iDataRed[n].setInt(lc, (int) (bRedLUT[v - rOff] & 0xff));
                                    iDataGreen[n].setInt(lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                    iDataBlue[n].setInt(lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 32:
                        for (int n = 0; n < nFramesToRead; n++) {
                            lc = 0;
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = iVolumeData[(n + framesRangeLow) * nData + y * width + x];
                                    iDataRed[n].setInt(lc, (int) (bRedLUT[v - rOff] & 0xff));
                                    iDataGreen[n].setInt(lc, (int) (bGreenLUT[v - gOff] & 0xff));
                                    iDataBlue[n].setInt(lc, (int) (bBlueLUT[v - bOff] & 0xff));
                                    lc++;
                                }
                            }
                        }
                        break;
                    default:
                        return false;
                }
                break;
            case 16:
                switch (bitsAllocated) {
                    case 8:
                        for (int n = 0; n < nFramesToRead; n++) {
                            lc = 0;
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (bVolumeData[(n + framesRangeLow) * nData + y * width + x] & 0xFF);
                                    iDataRed[n].setInt(lc, iRedLUT[v - rOff]);
                                    iDataGreen[n].setInt(lc, iGreenLUT[v - gOff]);
                                    iDataBlue[n].setInt(lc, iBlueLUT[v - bOff]);
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 16:
                        for (int n = 0; n < nFramesToRead; n++) {
                            lc = 0;
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = (int) (sVolumeData[(n + framesRangeLow) * nData + y * width + x] & 0xFFFF);
                                    iDataRed[n].setInt(lc, iRedLUT[v - rOff]);
                                    iDataGreen[n].setInt(lc, iGreenLUT[v - gOff]);
                                    iDataBlue[n].setInt(lc, iBlueLUT[v - bOff]);
                                    lc++;
                                }
                            }
                        }
                        break;
                    case 32:
                        for (int n = 0; n < nFramesToRead; n++) {
                            lc = 0;
                            for (int y = 0; y < height; y += downsize[1]) {
                                for (int x = 0; x < width; x += downsize[0]) {
                                    v = iVolumeData[(n + framesRangeLow) * nData + y * width + x];
                                    iDataRed[n].setInt(lc, iRedLUT[v - rOff]);
                                    iDataGreen[n].setInt(lc, iGreenLUT[v - gOff]);
                                    iDataBlue[n].setInt(lc, iBlueLUT[v - bOff]);
                                    lc++;
                                }
                            }
                        }
                        break;
                    default:
                        return false;
                }
                break;
            default:
                return false;
        }
        return true;
    }

}
