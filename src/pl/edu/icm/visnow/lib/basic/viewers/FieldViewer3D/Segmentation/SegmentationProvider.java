/* VisNow
   Copyright (C) 2006-2014 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Segmentation;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.event.ChangeEvent;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayArithmetics;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jlargearrays.UnsignedByteLargeArray;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.utils.LargeArrayMath;
import pl.edu.icm.visnow.datamaps.colormap1d.RGBChannelColorMap1D;
import pl.edu.icm.visnow.lib.basic.filters.LocalOperations.LocalOps;
import pl.edu.icm.visnow.lib.basic.filters.LocalOperations.LocalOps3D;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.DataProvider.DataProvider;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.DataProvider.DataProviderParams;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.GlobalParams;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.field.FieldSmoothDown;
import pl.edu.icm.visnow.lib.utils.painting.PaintingDeviceListener;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 *
 * @author Piotr Regulski (regulski@icm.edu.pl)
 * <p>
 * Interdisciplinary Centre for Mathematical and Computational Modelling,
 * <p>
 * University of Warsaw Dental & Maxillofacial Radiology Dept. Medical University of Warsaw
 */
public class SegmentationProvider implements SegmentationProviderListener, PaintingDeviceListener
{
    private RegularField inField;
    private RegularField outField;
    private int[] dims;
    private DataProvider dataProvider;
    private DataProviderParams dataProviderParams;
    private SegmentationUI ui = null;
    private SegmentationProviderParams params = new SegmentationProviderParams();
    private ArrayList<RegularField> history = new ArrayList<>();
    private ArrayList<RegularField> historyRedo = new ArrayList<>();
//    private int currentHistoryIndex = 0;
    private int historyMax = 3;
//    private DataProviderParams params = new DataProviderParams();
    private GlobalParams globalParams;

    public SegmentationProvider()
    {
        this(null, null);
    }

    public SegmentationProvider(RegularField inField, DataProvider dp)
    {
        setDataProvider(dp);
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                ui = new SegmentationUI();
                ui.setSegmentationProvider(SegmentationProvider.this);
                params.addSegmentationProviderParamsListener(SegmentationProvider.this);
                params.getPaintingDevice().addChangeListener(SegmentationProvider.this);
                dp.getUI().getSendButton().addActionListener(new ActionListener()
                {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        sendOverlayLowUp();
                    }
                });
            }
        });
    }

    public SegmentationUI getUI()
    {
        return ui;
    }

    public void setInField(RegularField inField)
    {
        this.inField = inField;
        if (inField == null) {
            outField = null;
        } else if (inField.equals(outField)) {
            this.dims = inField.getDims();
            outField = inField.cloneDeep();
            ui.setField(outField, false);
        } else {
            this.dims = inField.getDims();
            outField = inField.cloneShallow();
            outField.removeComponents();
            ArrayList<DataArray> components = inField.getComponents();
            for (DataArray component : components) {
                if (component.getType() == DataArrayType.FIELD_DATA_BYTE)
                    outField.addComponent(component.cloneDeep());
            }
            float[] out = new float[(int) inField.getNNodes()];
            for (int i = 0; i < outField.getDimNum(); i++) {
                out[i] = i;

            }
            selectColor();
            ui.setField(outField, true);
        }
    }

    private void clearHistory()
    {
        if (history.size() > 0) {
            history.stream().forEach((h) -> {
                h.removeComponents();
            });
            history.clear();
        }
        if (historyRedo.size() > 0) {
            historyRedo.stream().forEach((h) -> {
                h.removeComponents();
            });
            historyRedo.clear();
        }
        params.setMetaHistoryCount(0);
        params.setMetaHistoryRedoCount(0);
    }

    private void addHistory(RegularField field)
    {
        if (history.size() < params.getHisotryMax()) {
            history.add(field.cloneDeep());
        } else {
            history.add(field.cloneDeep());
            history.get(0).removeComponents();
            history.remove(0);
        }
        historyRedo.stream().forEach((h) -> {
            h.removeComponents();
        });
        historyRedo.clear();
        params.setMetaHistoryCount(history.size());
        params.setMetaHistoryRedoCount(0);

    }

    private void undoHistory()
    {
        if (history.size() > 0) {
            historyRedo.add(outField.cloneDeep());
            if (!outField.equals(history.get(history.size() - 1)))
                outField.removeComponents();
            outField = history.get(history.size() - 1);
            history.remove(history.size() - 1);
//            historyRedo.remove(historyRedo.size() - 1);
            if (outField.getNComponents() > 0) {
                dataProvider.setOverlayField(outField);
                dataProvider.updateOrthosliceOverlays();
            }
        }
        params.setMetaHistoryCount(history.size());
        params.setMetaHistoryRedoCount(historyRedo.size());

    }

    private void redoHistory()
    {
        if (historyRedo.size() > 0) {
            history.add(outField.cloneDeep());
            outField = historyRedo.get(historyRedo.size() - 1);
            historyRedo.remove(historyRedo.size() - 1);
            if (outField.getNComponents() > 0) {
                dataProvider.setOverlayField(outField);
                dataProvider.updateOrthosliceOverlays();
            }
        }
        params.setMetaHistoryCount(history.size());
        params.setMetaHistoryRedoCount(historyRedo.size());
    }

    public RegularField getOutField()
    {
        RegularField out = inField.cloneShallow();
        out.removeComponents();
        outField.getComponents().stream().forEach((component) -> {
            out.addComponent(component.cloneDeep());
        });
        List<String> componentNames = Arrays.asList(outField.getComponentNames());
        for (DataArray component : inField.getComponents()) {
            if (!componentNames.contains(component.getName())) {
                out.addComponent(component.cloneDeep());
            }
        }
        return out;
    }

    public SegmentationProviderParams getParams()
    {
        return params;
    }

    public void setDataProvider(DataProvider dp)
    {
        this.dataProvider = dp;
        this.dataProviderParams = dataProvider.getParams();
    }

    public DataProvider getDataProvider()
    {
        return dataProvider;
    }

    @Override
    public void onComponentChanged(SegmentationProviderParamsEvent e)
    {
        selectComponent();
    }

    private void selectComponent()
    {
        clearHistory();
        if (params.getComponentName().equals("null")) {
            dataProvider.setOverlayField(null);
            dataProvider.updateOrthosliceOverlays();
        } else {
            params.setSilent(true);
            String[] cNames = outField.getComponentNames();
            int c = 0;
            boolean isNew = true;
            for (int i = 0; i < cNames.length; i++) {
                if (params.getComponentName().equals(cNames[i])) {
                    isNew = false;
                    c = i;
                    break;
                }
            }
            if (isNew) {
                if (!params.getPreviousComponentName().equals("null")) {
                    DataArray clone = outField.getComponent(params.getPreviousComponentName()).cloneDeep();
                    clone.setName(params.getComponentName());
                    outField.addComponent(clone);
                } else {
                    UnsignedByteLargeArray array = new UnsignedByteLargeArray(outField.getNNodes());
                    DataArray clone = DataArray.create(array, 1, params.getComponentName());
                    outField.addComponent(clone);
                }
                dataProvider.setOverlayField(outField);
            } else {
                dataProvider.setOverlayField(outField);

                dataProviderParams.setSimpleOverlayComponent(c);
                dataProviderParams.setOverlayComponent(c);
                float maxValue = (float) dataProvider.getOverlayField().getComponent(c).getMaxValue();
                float minValue = (float) dataProvider.getOverlayField().getComponent(c).getMinValue();
                dataProviderParams.setOverlayLowUp(minValue, maxValue);
            }
            byte max = new Double(outField.getComponent(params.getComponentName()).getMaxValue()).byteValue();
            byte min = new Double(outField.getComponent(params.getComponentName()).getMinValue()).byteValue();
            if (max != min) {
                params.setPaintingFieldColor(max);
                params.setPaintingFieldBgColor(min);
            } else {
                params.setDefaultPaintingFieldColors();
            }
            params.setSilent(false);
        }
    }

    @Override
    public void onOverlayColorChanged(SegmentationProviderParamsEvent e)
    {
        selectColor();
    }

    @Override
    public void onOverlayInvertChanged(SegmentationProviderParamsEvent e)
    {
        if (outField != null) {
            addHistory(outField);
            DataArray component = outField.getComponent(params.getComponentName());
            double minmax = component.getMinValue() + component.getMaxValue();
            LargeArray rawArray = component.getRawArray();
            for (long i = 0; i < rawArray.length(); i++) {
                rawArray.setDouble(i, minmax - rawArray.getDouble(i));
            }
        }
    }

    private void selectColor()
    {
        Color[] colors = {
            new Color(0, 0, 0), new Color(0, 0, 0), params.getOverlayColor(), params.getOverlayColor()
        };
        float[] pos = {
            0.f, 0.499f, 0.5f, 1.f
        };
        RGBChannelColorMap1D cm = new RGBChannelColorMap1D("test", false, pos, colors);
        dataProvider.getParams().setOverlayColorMap(cm);
        dataProvider.getParams().setOverlayLowUp(0.5f, 1f);
        if (params.getPaintingDevice() != null)
            params.getPaintingDevice().setColor(params.getOverlayColor());
    }

    @Override
    public void onPaintingDeviceParamsChanged(SegmentationProviderParamsEvent e)
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                if (params.isPaintingDevice())
                    params.getPaintingDevice().addChangeListener(SegmentationProvider.this);
            }
        });

    }

    @Override
    public void onPaintingDeviceStateChanged(ChangeEvent e)
    {
        addHistory(outField);
        calculateOut();
        dataProvider.setOverlayField(outField);
    }

    @Override
    public void onPaintingDeviceRepaintNeeded()
    {
    }

    @Override
    public void onHistoryChanged(SegmentationProviderParamsEvent e)
    {
//        if(params.getHisotryMax() != historyMax)
//            historyMax = params.getHisotryMax();
        if (params.isUndo())
            undoHistory();
        if (params.isRedo())
            redoHistory();
    }

    private void calculateOut()
    {
        BufferedImage outImg = params.getPaintingDevice().getOutImg();
        if (params.getPaintingDevice().getSliceNumber() < 0)
            return;
        if (outImg != null) {
            if (globalParams.getMode() == GlobalParams.MODE_INDEXEDSLICES)
                insertMaskImgIntoField(outImg, params.getPaintingDevice().getAxis(), params.getPaintingDevice().getSliceNumber());
            else if (globalParams.getMode() == GlobalParams.MODE_CUSTOMORTHOSLICES) {
                int axis = params.getPaintingDevice().getAxis();
                float[][] base = dataProviderParams.getCustomOrthoPlaneBaseInField(axis);
                float[] origin = dataProviderParams.getCustomOrthoPlaneOrigin(axis);
                Color c = params.getPaintingDevice().getColor();
                insertMaskImgIntoFieldCustomOrtho(outImg, base, origin, c);
            }
        }
    }

    private void insertMaskImgIntoFieldCustomOrtho(BufferedImage maskImg, float[][] base, float[] origin, Color color)
    {
        int x, y, z;
        float[] tmp = new float[3];
        tmp[0] = origin[0] + 0.5f;
        tmp[1] = origin[1] + 0.5f;
        tmp[2] = origin[2] + 0.5f;
        int w = maskImg.getWidth();
        int h = maskImg.getHeight();
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                x = (int) tmp[0];
                y = (int) tmp[1];
                z = (int) tmp[2];
                setMaskFieldXYZ(x, y, z, checkColor(i, j, maskImg.getRaster(), color));
                tmp[0] += base[0][0];
                tmp[1] += base[0][1];
                tmp[2] += base[0][2];
            }
            tmp[0] -= w * base[0][0];
            tmp[1] -= w * base[0][1];
            tmp[2] -= w * base[0][2];
            tmp[0] += base[1][0];
            tmp[1] += base[1][1];
            tmp[2] += base[1][2];
        }
    }

    private void insertMaskImgIntoField(BufferedImage maskImg, int axis, int s)
    {
        WritableRaster raster = maskImg.getRaster();
        Color color = params.getPaintingDevice().getColor();
        switch (axis) {
            case 2:
                for (int x = 0; x < maskImg.getWidth(); x++) {
                    for (int y = 0; y < maskImg.getHeight(); y++) {
                        setMaskFieldXYZ(x, y, s, checkColor(x, y, raster, color));
                    }
                }
                break;
            case 1:
                for (int x = 0; x < maskImg.getWidth(); x++) {
                    for (int y = 0; y < maskImg.getHeight(); y++) {
                        setMaskFieldXYZ(x, s, y, checkColor(x, y, raster, color));
                    }
                }
                break;
            case 0:
                for (int x = 0; x < maskImg.getWidth(); x++) {
                    for (int y = 0; y < maskImg.getHeight(); y++) {
                        setMaskFieldXYZ(s, x, y, checkColor(x, y, raster, color));
                    }
                }
                break;
        }
    }

    private int checkColor(int x, int y, WritableRaster raster, Color color)
    {
        int out = 0;
        Color bgTransparencyColor = params.getPaintingDevice().getBgTransparencyColor();
        if (raster.getSample(x, y, 0) == bgTransparencyColor.getRed() &&
                raster.getSample(x, y, 1) == bgTransparencyColor.getGreen() &&
                raster.getSample(x, y, 2) == bgTransparencyColor.getBlue())
            out = 0;
        else if (raster.getSample(x, y, 0) == color.getRed() &&
                raster.getSample(x, y, 1) == color.getGreen() &&
                raster.getSample(x, y, 2) == color.getBlue())
            out = 1;
        else if (raster.getSample(x, y, 0) == 0 &&
                raster.getSample(x, y, 1) == 0 &&
                raster.getSample(x, y, 2) == 0)
            out = 2;
        else
            System.err.println("invalid color action");
        return out;
    }

    private void setMaskFieldXYZ(int x, int y, int z, int value)
    {
        if (dims == null || outField == null || value == 0)
            return;
        if (x < 0 || x > dims[0] - 1)
            return;
        if (y < 0 || y > dims[1] - 1)
            return;
        if (z < 0 || z > dims[2] - 1)
            return;

        LargeArray rawArray = outField.getComponent(params.getComponentName()).getRawArray();
        rawArray.setByte(z * dims[0] * dims[1] + y * dims[0] + x, value == 1 ? params.getPaintingFieldColor() : params.getPaintingFieldBgColor());
    }

    public void copy(int axis, int state, int xSlice, int ySlice, int zSlice)
    {
//        maskDataUndo = new boolean[maskData.length];
//        maskDataRedo = null;
//        System.arraycopy(maskData, 0, maskDataUndo, 0, maskData.length);
        LargeArray maskData = outField.getComponent(params.getComponentName()).getRawArray();
        int[] maskDims = outField.getDims();
        int slice = 0;
        if (axis == 1)
            if (xSlice + state >= 0 && xSlice + state < maskDims[0])
                slice = ySlice + state;
            else
                return;
        else if (axis == 0)
            if (ySlice + state >= 0 && ySlice + state < maskDims[1])
                slice = xSlice + state;
            else
                return;
        else if (zSlice + state >= 0 && zSlice + state < maskDims[2])
            slice = zSlice + state;
        else
            return;
        switch (axis) {
            case 1://xz
                for (int i = 0; i < maskDims[0]; i++) {
                    for (int k = 0; k < maskDims[2]; k++) {
                        maskData.set(i + (slice - state) * maskDims[0] + k * maskDims[0] * maskDims[1], maskData.get(i + slice * maskDims[0] + k * maskDims[0] * maskDims[1]));
//                        System.out.println(i +"\tto\t" + i+"\t" + (slice - state) +"\tto\t"   + slice +"\t" + k +"\tto\t" + k);
                    }
                }
                break;

            case 0://yz
                for (int j = 0; j < maskDims[1]; j++) {
                    for (int k = 0; k < maskDims[2]; k++) {
                        maskData.set((slice - state) + j * maskDims[0] + k * maskDims[0] * maskDims[1], maskData.get(slice + j * maskDims[0] + k * maskDims[0] * maskDims[1]));
                    }
                }
                break;
            case 2://xy
                for (int i = 0; i < maskDims[0]; i++) {
                    for (int j = 0; j < maskDims[1]; j++) {
                        maskData.set(i + j * maskDims[0] + (slice - state) * maskDims[0] * maskDims[1], maskData.get(i + j * maskDims[0] + slice * maskDims[0] * maskDims[1]));
                    }
                }
                break;
        }
        dataProvider.updateAll();
//        lastModification = 3;
//        updateMaskImages(true, true, true);
//        fireStateChanged();

    }

    @Override
    public void onPaintingDeviceDataProviderChanged()
    {
        if (dataProvider != null) {
            dataProvider.updateOrthosliceOverlays();
            if (params.isMaskedData()) {
                dataProvider.updateAll();
            }
        }
    }

    public void setGlobalParams(GlobalParams params)
    {
        this.globalParams = params;
    }

    @Override
    public void onMaskedDataChanged(SegmentationProviderParamsEvent e)
    {
        if (params.isMaskedData()) {
//            dataProvider.setOverlayField(null);
            dataProvider.setInField(outField);
            dataProvider.updateAll();
        } else {
//            dataProvider.setOverlayField(outField);
            dataProvider.setInField(inField);
            dataProvider.updateAll();
        }
    }

    @Override
    public void onCopyChanged(SegmentationProviderParamsEvent e)
    {
        if (globalParams.getMode() == GlobalParams.MODE_INDEXEDSLICES) {
            addHistory(outField);
            copy(params.getCopyAxis(), params.getCopyState(), dataProviderParams.getOrthosliceNumber(0), dataProviderParams.getOrthosliceNumber(1), dataProviderParams.getOrthosliceNumber(2));
        }
    }

    @Override
    public void onCMorphologyChanged(SegmentationProviderMorphologyEvent e)
    {
        if (e.getSequence().equals("b")) {
            FloatLargeArray input = new FloatLargeArray(outField.getNNodes());
            double maxValue = outField.getComponent(params.getComponentName()).getMaxValue();
            double minValue = outField.getComponent(params.getComponentName()).getMinValue();
            for (int i = 0; i < outField.getNNodes(); i++) {
                if (outField.getComponent(params.getComponentName()).getRawArray().getByte(i) != maxValue)
                    input.set(i, 1.f);
            }
            FloatLargeArray blur = FieldSmoothDown.smoothDownArray(input, inField.getDims(), new int[]{1, 1, 1}, (float) e.getRadius(), VisNow.availableProcessors());
            normalize(blur, minValue, maxValue);
            for (int i = 0; i < blur.length(); i++) {
                if (blur.get(i) < 0.5)//0.67f/sigma)
                    outField.getComponent(params.getComponentName()).getRawArray().setDouble(i, maxValue);
                else
                    outField.getComponent(params.getComponentName()).getRawArray().setDouble(i, minValue);
//                    maskData[i] = false;
            }
        } else {

            LocalOps ops = new LocalOps3D();
            addHistory(outField);
            RegularField in = outField.cloneShallow();
            in.removeComponents();
            in.setComponent(outField.getComponent(params.getComponentName()).cloneDeep(), 0);

            outField = ops.compute(in, e.getRadius(), e.getSequence());
            for (DataArray component : history.get(history.size() - 1).getComponents()) {
                if (!component.getName().equals(params.getComponentName()))
                    outField.addComponent(component.cloneDeep());
            }

            params.setSilent(true);
            params.setComponentName(params.getComponentName() + e.getSequence());
            params.setSilent(false);
            ui.setField(outField, false);
        }
        dataProvider.setOverlayField(outField);
        dataProvider.updateAll();
    }

    public static void normalize(FloatLargeArray data, double min, double max)
    {
        for (int i = 0; i < data.length(); i++) {
            data.set(i, (data.get(i) - min) / (max - min));
        }
    }

    private void sendOverlayLowUp()
    {
        if (!params.getComponentName().equals("null")) {
            addHistory(outField);
            DataArray component = this.inField.getComponent(dataProviderParams.getSimpleOverlayComponent());
            float low = dataProviderParams.getSimpleOverlayLow();
            float up = dataProviderParams.getSimpleOverlayUp();
            LargeArray in = component.getRawArray();
            LargeArray out = outField.getComponent(params.getComponentName()).getRawArray();
            double maxValue = outField.getComponent(params.getComponentName()).getMaxValue() != 0 ? outField.getComponent(params.getComponentName()).getMaxValue() : 1;
            for (long i = 0; i < out.length(); i++) {
                if (in.getFloat(i) >= low && in.getFloat(i) <= up) {
                    out.setDouble(i, maxValue);
                }
            }
        }
        dataProvider.updateOrthosliceOverlays();
        dataProvider.updateCustomOrthoPlanesOverlays();
    }
}
