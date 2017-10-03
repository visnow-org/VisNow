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
 exception statement from your version. */
//</editor-fold>
package pl.edu.icm.visnow.lib.basic.filters.VolumeSegmentation;

import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.ModuleCore;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer.FieldPick.FieldPickEvent;
import pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer.FieldPick.FieldPickListener;
import pl.edu.icm.visnow.lib.basic.mappers.VolumeRenderer.VolumeRenderer;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.DataProvider.*;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.FieldDisplay3DFrame;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.GUI;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.CalculableParams;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.GeometryParams;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.GeometryUI;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Geometry.Glypher;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.ViewPanels.OrthosliceNumberChangedEvent;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import static pl.edu.icm.jscic.utils.CropDownUtils.*;
import pl.edu.icm.visnow.lib.basic.viewers.FieldViewer3D.Segmentation.SegmentationProvider;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static pl.edu.icm.visnow.lib.utils.denoising.AnisotropicDenoisingParams.*;
import pl.edu.icm.visnow.lib.utils.denoising.AbstractAnisotropicWeightedAverageCompute;
import pl.edu.icm.visnow.lib.utils.denoising.AnisotropicWeightedAverageCompute;
import pl.edu.icm.visnow.lib.utils.denoising.AnisotropicDenoisingParams;
import pl.edu.icm.visnow.lib.utils.field.FieldSmoothDown;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University, Interdisciplinary Centre for
 * Mathematical and Computational Modelling
 */
public class VolumeSegmentation extends ModuleCore
{

    public static final int FREE = 0;
    public static final int BACKGROUND = 1;
    protected FieldDisplay3DFrame display3DFrame = null;
    protected VolumeRenderer volRender = new VolumeRenderer(false);
    protected GUI ui = null;
    protected DataProvider segmentationProvider;
    protected SegmentationProvider roiProvider = null;
    protected GeometryParams gparams = new GeometryParams();
    protected CalculableParams cparams = new CalculableParams();
    protected GeometryUI geomUI = null;
    protected Glypher glypher = new Glypher();
    protected VolumeSegmentationUI segUI = new VolumeSegmentationUI();
    protected SegmentVolume segmentVolume;
    protected RegularField inField = null;
    protected RegularField workField = null;
    protected RegularField distField = null;
    protected RegularField outField = null;
    protected int[] dims = null;
    protected byte[] outData = null;
    protected int[] distData = null;
    protected boolean[] segData = null;
    protected int[] usedComponents = null;
    protected float[] weights = null;
    protected int segIndex = 0;
    protected int maxSegNumber = 1;
    protected boolean outputReady = false;
    protected ChangeListener segmentVolumeChangeListener = null;
    protected int tollerance = 100;
    protected float low = -1;
    protected float up = 256;
    protected int noiseLevel = 0;
    protected int contourLevel = 50;

    public VolumeSegmentation()
    {
        this(true);
    }

    public VolumeSegmentation(boolean expert)
    {        
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                ui = new GUI();
                display3DFrame = new FieldDisplay3DFrame();
                geomUI = new GeometryUI(display3DFrame);
                segmentationProvider = new DataProvider();
                segmentationProvider.setGeometryParams(gparams);
                display3DFrame.setLocation(100, 100);
                display3DFrame.setDataProvider(segmentationProvider);
                roiProvider = new SegmentationProvider(null, segmentationProvider);
                roiProvider.setGlobalParams(display3DFrame.getParams());
                geomUI.addChangeListener(display3DFrame.getManager());

                display3DFrame.setVisible(true);
                display3DFrame.getDisplay3DPanel().addChild(volRender.getOutObject());

                glypher.setParams(gparams);
                geomUI.setParams(gparams, cparams);
                display3DFrame.setGeometryParams(gparams);
                display3DFrame.getDisplay3DPanel().addChild(glypher.getGlyphsObject());display3DFrame.addUIPage(segUI, "Segmentation");
                display3DFrame.addUI(segmentationProvider.getUI(), "Slices");
                display3DFrame.addUI(volRender.getVolRenderUI(), "3D View");
                display3DFrame.setTitle("Segmentation");
                display3DFrame.addUI(roiProvider.getUI(), "ROI");
                display3DFrame.setSegmentationParams(roiProvider.getParams());
                segUI.setParentModule(VolumeSegmentation.this);
                glypher.addChangeListener(new ChangeListener()
                {
                    @Override
                    public void stateChanged(ChangeEvent e)
                    {
                        display3DFrame.getDisplay3DPanel().repaint();
                    }
                });

                volRender.addPick3DListener(new FieldPickListener()
                {
                    @Override
                    public void handlePick3D(FieldPickEvent e)
                    {
                        gparams.addPoint(e.getIndices());
                    }
                });

                ui.addChangeListener(new ChangeListener()
                {
                    @Override
                    public void stateChanged(ChangeEvent evt)
                    {
                        display3DFrame.setVisible(true);
                    }
                });
            }
        });
        setPanel(ui);

        segmentationProvider.getParams().addDataProviderParamsListener(new DataProviderParamsListener()
        {
            @Override
            public void onOrthosliceNumberChanged(OrthosliceNumberChangedEvent evt)
            {
            }

            @Override
            public void onOverlayChanged(DataProviderParamsEvent evt)
            {
                segUI.getBackgroundChangeListener().stateChanged(evt);
            }

            @Override
            public void onOverlayOpacityChanged(DataProviderParamsEvent evt)
            {
            }

            @Override
            public void onRgbComponentChanged(RgbComponentChangedEvent evt)
            {
            }

            @Override
            public void onRgbComponentWeightChanged(RgbComponentWeightChangedEvent evt)
            {
            }

            @Override
            public void onCustomPlaneChanged(CustomPlaneChangedEvent evt)
            {
            }

            @Override
            public void onIsolineThresholdChanged(IsolineThresholdChangedEvent evt)
            {
            }

            @Override
            public void onCustomOrthoPlaneChanged(CustomOrthoPlaneChangedEvent evt)
            {
            }

            @Override
            public void onColormapChanged(ColormapChangedEvent evt)
            {
            }
        });

    }

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    @Override
    public void onDelete()
    {
        display3DFrame.dispose();
        volRender = null;
        display3DFrame = null;
        segmentationProvider = null;
    }

    private void prepareWorkObjects()
    {
        segData = new boolean[dims[0] * dims[1] * dims[2]];
        distField = inField.cloneShallow();
        distField.removeComponents();
        distData = new int[dims[0] * dims[1] * dims[2]];
        distField.addComponent(DataArray.create(distData, 1, "distances"));
        workField = inField.cloneShallow();
        segUI.setInfield(workField);

        segmentationProvider.setInField(workField);
        segmentationProvider.setAuxField(distField);
        roiProvider.setInField(workField);

        segmentationProvider.resetCustomPlane();
        segmentationProvider.updateOrthosliceImages();
        segmentationProvider.updateCustomPlane();
        segmentationProvider.centerSlices();
        gparams.setInField(inField);
        gparams.setIntersectionPoint(segmentationProvider.getParams().getOrthosliceNumbers().clone());
        volRender.setInField(workField);

        outField = inField.cloneShallow();
        outField.removeComponents();
        outData = new byte[dims[0] * dims[1] * dims[2]];
        DataArray outDa = DataArray.create(outData, 1, "segmented data");
        outDa.setPreferredRanges(0, 255, 0, 10);
        outField.addComponent(outDa);
        segmentationProvider.setOverlayField(outField);

        segData = new boolean[dims[0] * dims[1] * dims[2]];
    }

    public FieldDisplay3DFrame getDisplay3DFrame()
    {
        return display3DFrame;
    }

    public RegularField getInField()
    {
        return inField;
    }

    public void setInField(RegularField in)
    {
        if (in == null) {
            inField = in;
            return;
        }

        dims = in.getDims();
        if (dims.length != 3 || dims[0] < 2 || dims[1] < 2 || dims[2] < 2 || in.getNComponents() < 1) {
            return;
        }

        if (segUI.presmooth() || segUI.presmoothSlices()) {

            // "Presmooth by slices" parameter was deleted, since it does not
            // work in "AnisotropicDenoiser" module, nor corresponding util.
            int radiusPresmooth = 4;
            int radius = 1;
            float slope = 2.0f;
            float slope1 = 4.0f;
            int[][] components = new int[][]{{0, 0}}; // Default value. 

            RegularField anisotropyField = FieldSmoothDown.smoothDownToFloat(in, 1, (float) radiusPresmooth, VisNow.availableProcessors());

            AbstractAnisotropicWeightedAverageCompute averageCompute = new AnisotropicWeightedAverageCompute();

            AnisotropicDenoisingParams currentParams = new AnisotropicDenoisingParams(
                AVERAGE,
                radius,
                slope,
                slope1,
                components
            );

            inField = averageCompute.compute(in, anisotropyField, currentParams);
            inField.getComponent(0).setPreferredRanges(in.getComponent(0).getPreferredMinValue(), in.getComponent(0).getPreferredMaxValue(), 
                                                       in.getComponent(0).getPreferredPhysMinValue(), in.getComponent(0).getPreferredPhysMaxValue());
        } else {
            inField = in;
        }
        reset();
    }

    @Override
    public void onActive()
    {
        if (!outputReady) {
            if (getInputFirstValue("inField") == null || ((VNRegularField) getInputFirstValue("inField")).getField() == null) {
                segmentationProvider.setInField(null);
                segmentationProvider.setAuxField(null);
                volRender.setInField(null);
                gparams.setInField(null);
                setInField(null);
                outField = null;
                return;
            }
            if (inField == ((VNRegularField) getInputFirstValue("inField")).getField()) {
                return;
            }
            setInField(((VNRegularField) getInputFirstValue("inField")).getField());
        } else {
            if (outField != null) {
                ArrayList<String> names = segUI.getAllowedNames();
                String[] dataMap = new String[names.size() + 1];
                dataMap[0] = "MAP";
                for (int i = 0; i < dataMap.length - 1; i++) {
                    dataMap[i + 1] = "" + i + ":" + names.get(i);
                }
                DataArray segDa = outField.getComponent(0);
                segDa.setUserData(dataMap);
                segDa.setPreferredRanges(0, dataMap.length - 1, 0, dataMap.length - 1);
                byte[] segData = (byte[])segDa.getRawArray().getData();
                extendMargins(segData);
                DataArray inDa = inField.getComponent(0);
                short[] inData = (short[])inDa.getRawShortArray().getData();
                short[] visData = new short[outData.length];
                double minVal = inDa.getPreferredMinValue();
                double maxVal = inDa.getPreferredMaxValue();
                double d = Short.MAX_VALUE / dataMap.length;
                double s = .8 * d / (maxVal - minVal);
                if (.8 * d > maxVal - minVal) {
                     d = (maxVal - minVal) / .8;
                     s = 1;
                }
                for (int i = 0; i < visData.length; i++) {
                    visData[i] = (short) (s * (inData[i] - minVal) + d * (0xff & segData[i])) ;
                }
                
                outField.addComponent(DataArray.create(visData, 1, "vis data"));
                setOutputValue("outField", new VNRegularField(outField));
            }
            outputReady = false;
        }
    }

    private void extendMargins(byte[] data)
    {
        // along x axis
        for (int i = 0; i < dims[2]; i++) {
            for (int j = 0; j < dims[1]; j++) {
                int k = (i * dims[1] + j) * dims[0];
                data[k] = data[k + 1];
                data[k + dims[0] - 1] = data[k + dims[0] - 2];
            }
        }
        // along y axis
        for (int i = 0; i < dims[2]; i++) {
            for (int j = 0; j < dims[0]; j++) {
                int k = i * dims[1] * dims[0] + j;
                data[k] = data[k + dims[0]];
                data[k + dims[0] * (dims[1] - 1)] = data[k + dims[0] * (dims[1] - 2)];
            }
        }
        // along z axis
        for (int i = 0; i < dims[1]; i++) {
            for (int j = 0; j < dims[0]; j++) {
                int k = i * dims[0] + j;
                data[k] = data[k + dims[0] * dims[1]];
                data[k + dims[0] * dims[1] * (dims[2] - 1)] = data[k + dims[0] * dims[1] * (dims[2] - 2)];
            }
        }
    }

    public void renderVolume(int vol)
    {
        switch (vol) {
            case 1:
                if (distField != null)
                    volRender.setInField(distField);
                break;
            case 2:
                if (outField != null)
                    volRender.setInField(outField);
                break;
            default:
                if (inField != null)
                    volRender.setInField(workField);
        }
    }

    public void setRange(float low, float up)
    {
        this.low = low;
        this.up = up;
        segmentationProvider.getParams().setIsolineThresholds(new float[]{low, up});
    }

    public void clearLastPoint()
    {
        if (gparams != null) {
            gparams.clearLastPoint();
        }
    }

    public void resetSelection()
    {
        if (inField == null || segmentVolume == null) {
            return;
        }
        if (gparams != null) {
            gparams.clearPoints();
        }
    }

    public void addSelection()
    {
        updateOutField(segmentationProvider.getParams().getIsolineThreshold());
        for (int i = 0; i < outData.length; i++) {
            if (segData[i]) {
                outData[i] = (byte) segIndex;
            }
        }
        outField.getComponent(0).setPreferredRange(0, maxSegNumber - 1);
        if (gparams != null) {
            gparams.clearPoints();
        }
        segmentationProvider.updateOrthosliceOverlays();
        segmentationProvider.updateCustomOrthoPlanesOverlays();
    }

    public void subtractSelection()
    {
        updateOutField(segmentationProvider.getParams().getIsolineThreshold());
        for (int i = 0; i < outData.length; i++) {
            if (segData[i] && outData[i] == segIndex) {
                outData[i] = 0;
            }
        }
        outField.getComponent(0).setPreferredRange(0, maxSegNumber);
        if (gparams != null) {
            gparams.clearPoints();
        }
        segmentationProvider.updateOrthosliceOverlays();
        segmentationProvider.updateCustomOrthoPlanesOverlays();
    }

    public int[] getVolumes()
    {
        int[] volumes = new int[256];
        for (int i = 0; i < volumes.length; i++) {
            volumes[i] = 0;
        }
        for (int i = 0; i < outData.length; i++) {
            volumes[outData[i] & 0xff] += 1;
        }
        return volumes;

    }

    public void reset()
    {
        if (inField == null) {
            return;
        }

        maxSegNumber = 1;

        if (outData != null)
            for (int i = 0; i < outData.length; i++) {
                outData[i] = 0;
            }

        if (outField != null) {
            outField.getComponent(0).setPreferredRange(0, maxSegNumber);
        }

        if (gparams != null) {
            gparams.clearPoints();
        }

        segmentationProvider.resetIsolines();
        segmentationProvider.resetOverlays();
        prepareWorkObjects();
    }

    public void setBackgroundThresholdRange(float low, float up, boolean invert)
    {
        if (inField == null)
            return;
        float[] data = inField.getComponent(0).getRawFloatArray().getData();
        if (invert)
            for (int i = 0; i < data.length; i++) {
                if (data[i] <= low || data[i] >= up)
                    outData[i] = BACKGROUND;
                else if (outData[i] == BACKGROUND)
                    outData[i] = FREE;
            }
        else
            for (int i = 0; i < data.length; i++) {
                if (data[i] > low && data[i] < up)
                    outData[i] = BACKGROUND;
                else if (outData[i] == BACKGROUND)
                    outData[i] = FREE;
            }
        outField.getComponent(0).setPreferredRange(0, maxSegNumber);

        if (segmentationProvider.getParams().isSimpleOverlay())
            segmentationProvider.getParams().setSimpleOverlay(false);
        segmentationProvider.updateOrthosliceOverlays();
        segmentationProvider.updateCustomOrthoPlanesOverlays();
    }

    public void setBackgroundThresholdRange(float low, float up)
    {
        setBackgroundThresholdRange(low, up, false);
    }

    public void setThreshold(int threshold)
    {
        if (inField == null || segmentVolume == null)
            return;
        float t = (threshold * tollerance) / 100.f;
        segmentationProvider.getParams().setIsolineThreshold(t);
    }

    private void updateOutField(float threshold)
    {
        int[] coeff
            = {
                1, 2, 1, 2, 4, 2, 1, 2, 1,
                2, 4, 2, 4, 8, 4, 2, 4, 2,
                1, 2, 1, 2, 4, 2, 1, 2, 1
            };
        int ndata = dims[0] * dims[1] * dims[2];
        int m, l;
        byte[] tData = new byte[ndata];
        m = dims[0] * dims[1];
        l = dims[0];
        int[] offsets = new int[]{
            -m - l - 1, -m - l, -m - l + 1,
            -m - 1, -m, -m + 1,
            -m + l - 1, -m + l, -m + l + 1,
            -l - 1, -l, -l + 1,
            -1, 0, 1,
            l - 1, l, l + 1,
            m - l - 1, m - l, m - l + 1,
            m - 1, m, m + 1,
            m + l - 1, m + l, m + l + 1
        };
        //threshold
        for (int i = 0; i < ndata; i++) {
            if (distData[i] < threshold) {
                tData[i] = 1;
            } else {
                tData[i] = 0;
            }
            segData[i] = false;
        }

        //smoothing out contour
        for (int i2 = 1; i2 < dims[2] - 1; i2++) {
            for (int i1 = 1; i1 < dims[1] - 1; i1++) {
                for (int i0 = 1, i = (dims[1] * i2 + i1) * dims[0] + 1; i0 < dims[0] - 1; i0++, i++) {
                    l = 0;
                    for (int j = 0; j < 27; j++) {
                        l += coeff[j] * tData[i + offsets[j]];
                    }
                    if (l > 32) {
                        segData[i] = true;
                    }
                }
            }
        }
    }

    void cropField()
    {
        int[] low = volRender.getVolRenderUI().getCropUI().getLow();
        int[] up = volRender.getVolRenderUI().getCropUI().getUp();
        int[] down = new int[dims.length];
        int[] outDims = new int[dims.length];
        for (int i = 0; i < outDims.length; i++) {
            if (low[i] < 0 || up[i] > dims[i]) {
                return;
            }
            outDims[i] = up[i] - low[i];
            down[i] = 1;
        }
        RegularField tmpField = new RegularField(outDims);
        if (inField.getCurrentCoords() != null) {
            tmpField.setCurrentCoords((FloatLargeArray)cropDownArray(inField.getCurrentCoords(), 3, dims, low, up, down));
        } else {
            float[][] outAffine = new float[4][3];
            float[][] affine = inField.getAffine();
            System.arraycopy(affine[3], 0, outAffine[3], 0, 3);
            for (int i = 0; i < outDims.length; i++) {
                for (int j = 0; j < 3; j++) {
                    outAffine[3][j] += low[i] * affine[i][j];
                    outAffine[i][j] = affine[i][j] * down[i];
                }
            }
            tmpField.setAffine(outAffine);
        }
        for (int i = 0; i < inField.getNComponents(); i++) {
            DataArray dta = inField.getComponent(i);
            tmpField.addComponent(DataArray.create(cropDownArray(dta.getRawArray(), dta.getVectorLength(), dims, low, up, down), dta.getVectorLength(), dta.getName()));
        }

        setInField(tmpField);
    }

    void computeSimilarityField(boolean[] allowed, ArrayList<Integer> indices, float[] weights, int noiseLevel, int contourLevel, int t)
    {
        if (segmentVolume != null && segmentVolumeChangeListener != null) {
            segmentVolume.removeChangeListener(segmentVolumeChangeListener);
        }
        this.tollerance = t;
        segmentVolume = new SimilaritySegmentVolume(inField, distField, outField);
        segmentVolumeChangeListener = new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent evt)
            {
                if (segmentVolume.getStatus() == SimilaritySegmentVolume.SIMILARITY_COMPUTED) //dp.updateOrthosliceImages();
                {
                    DataArray distDA = distField.getComponent(0);
                    distDA.setPreferredRange(0, segmentVolume.getLmax());
                    segmentationProvider.updateOrthosliceIsolines();
                }
            }
        };
        segmentVolume.addChangeListener(segmentVolumeChangeListener);
        segmentVolume.setIndices(indices);
        segmentVolume.setTollerance((short) tollerance);
        segmentVolume.setWeights(weights);
        segmentVolume.setRange((int) low, (int) up);
        segmentVolume.setNoiseLevel(noiseLevel);
        segmentVolume.setContourLevel(contourLevel);
        if (roiProvider != null &&
            roiProvider.getOutField() != null &&
            roiProvider.getOutField().getNComponents() > 1) {
            int cmp = roiProvider.getOutField().getNComponents() - 1;
            byte[] roi = roiProvider.getOutField().getComponent(cmp).getRawByteArray().getByteData();
            byte[] mask = (byte[])outField.getComponent(0).getRawArray().getData();
            for (int i = 0; i < roi.length; i++) 
                if (roi[i] != 0)
                    mask[i] = (byte)-1;
        }
        segmentVolume.computeDistance(gparams.getPoints(), allowed);
    }

    void computeDistanceField(boolean[] allowed, int component, int t)
    {
        if (segmentVolume != null && segmentVolumeChangeListener != null) {
            segmentVolume.removeChangeListener(segmentVolumeChangeListener);
        }

        segmentVolume = new RangeSegmentVolume(inField, distField, workField);
        segmentVolumeChangeListener = new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent evt)
            {
                if (segmentVolume.getStatus() == SimilaritySegmentVolume.SIMILARITY_COMPUTED) //dp.updateOrthosliceImages();
                {
                    DataArray distDA = distField.getComponent(0);
                    tollerance = segmentVolume.getLmax();
                    distDA.setPreferredRange(0, tollerance);
                    segmentationProvider.updateOrthosliceIsolines();
                }
            }
        };
        segmentVolume.addChangeListener(segmentVolumeChangeListener);
        segmentVolume.setComponent(component);
        segmentVolume.setRange((int) low, (int) up);
        
        segmentVolume.computeDistance(gparams.getPoints(), allowed);
    }

    public void setSegIndex(int n)
    {
        segIndex = n + 1;
    }

    public void setNoiseLevel(int noiseLevel) {
        this.noiseLevel = noiseLevel;
    }

    public void setContourLevel(int contourLevel) {
        this.contourLevel = contourLevel;
    }
    
    public void setMaxSegNumber(int maxSegNumber)
    {
        this.maxSegNumber = maxSegNumber;
    }

    void showDistFieldSlices(boolean showDist)
    {
        if (showDist && distField != null) {
            segmentationProvider.setInField(distField);
        } else {
            segmentationProvider.setInField(inField);
        }
    }

    void outputResultField()
    {
        outputReady = true;
        startAction();
    }

    public VolumeRenderer getVolRender()
    {
        return volRender;
    }

    public GeometryParams getGparams()
    {
        return gparams;
    }

    public DataProvider getDp()
    {
        return segmentationProvider;
    }

    public VolumeSegmentationUI getSegUI()
    {
        return segUI;
    }

}
