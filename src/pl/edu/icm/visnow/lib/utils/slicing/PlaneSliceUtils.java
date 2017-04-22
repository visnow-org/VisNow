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

package pl.edu.icm.visnow.lib.utils.slicing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Vector;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.J3DGraphics2D;
import javax.vecmath.Color3f;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.visnow.geometries.objects.generics.*;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.utils.interpolation.RegularInterpolation;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice.PlanarSliceShared.PlanarSlicePosition;
import static pl.edu.icm.visnow.lib.basic.mappers.PlanarSlice.PlanarSliceShared.PlanarSlicePosition.*;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class PlaneSliceUtils extends BasicPlanarSlice {
    
    public class SliceDisplay2D implements Comparable
    {
        private final float[] colors = {1, .3f, .3f, .5f, 0, 0, .3f, .3f, 1, 0, 0, .5f};
        private final RegularField fld;
        private BufferedImage sliceImage;
        private final int[] screenHandle = new int[2];
        private final int[][] screenAxes = new int[2][2];
        private final OpenShape3D sliceRect                 = new OpenShape3D();
        private final OpenBranchGroup sliceGroup            = new OpenBranchGroup();
        private IndexedLineArray sliceLines           = null;
        private final float[] cornerCoords = new float[12];
        private float[][] tr = new float[2][2];
        private int graphWidth, graphHeight;

        public SliceDisplay2D()
        {
             fld = planarInterpolatedSliceField;
           updateImage(dataMappingParams);
            int[] d = interpolatedSliceField.getDims();
            float[][] af = interpolatedSliceField.getAffine();
            
            for (int i = 0; i < 3; i++) {
                float u = (d[0] - 1) * af[0][i];
                float v = (d[1] - 1) * af[1][i];
                cornerCoords[i]     = af[3][i];
                cornerCoords[i + 3] = af[3][i] + u;
                cornerCoords[i + 6] = af[3][i] +   + v;
                cornerCoords[i + 9] = af[3][i] + u + v;
            }
            sliceLines = new IndexedLineArray(4,  GeometryArray.COORDINATES | GeometryArray.COLOR_3, 8);
            sliceLines.setCoordinateIndices(0, new int[] {0, 1, 2, 3, 0, 2, 1, 3});
            sliceLines.setColorIndices(0, new int[] {0, 0, 1, 1, 2, 2, 3, 3});
            sliceLines.setCoordinates(0, cornerCoords);
            sliceLines.setColors(0, colors);
            sliceRect.addGeometry(sliceLines);
            sliceGroup.addChild(sliceRect);
        }


        @Override
        public int compareTo(Object obj)
        {
            SliceDisplay2D p = (SliceDisplay2D)obj;
            if (xSort)
                return p.screenHandle[0] > screenHandle[0] ? -1: 1;
            else
                return p.screenHandle[1] > screenHandle[1] ? -1: 1;
        }

        public final void updateImage(DataMappingParams dmp)
        {
            int[] dims = fld.getDims();
            int[] buffer = new int[dims[0] * dims[1]];
            ColorMapper.map(fld, dmp, new Color3f(0,0,0), buffer,
                            false, 0, buffer.length);
            int[] t = new int[dims[0]];
            for (int i = 0; i < dims[1] / 2; i++) {                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        
                System.arraycopy(buffer, i * dims[0], t, 0, dims[0]);
                System.arraycopy(buffer, (dims[1] - 1 - i) * dims[0], buffer, i * dims[0], dims[0]);
                System.arraycopy(t, 0, buffer, (dims[1] - 1 - i) * dims[0], dims[0]);
            }

            sliceImage = new BufferedImage(dims[0], dims[1], BufferedImage.TYPE_INT_ARGB);
            sliceImage.setRGB(0, 0, dims[0], dims[1], buffer, 0, dims[0]);
        }

        /**
         * Get the value of imageDims
         *
         * @return the value of imageDims
         */
        public int[] getImageDims()
        {
            return fld.getDims();
        }

        /**
         * Get the value of sliceImage
         *
         * @return the value of sliceImage
         */
        public BufferedImage getSliceImage()
        {
            return sliceImage;
        }

        public OpenBranchGroup getSliceGroup()
        {
            return sliceGroup;
        }
        
        public void updateScreenCoords(LocalToWindow ltw)
        {
            int[] screenOrigin = new int[2];
            int[] screenEndU = new int[2];
            int[] screenEndV = new int[2];
            float[] corner = new float[3];
            int[] tmp = new int[2];
            for (int i = 0; i < 4; i++) {
                System.arraycopy(cornerCoords, 3 * i, corner, 0, 3);
                ltw.transformPt(corner, tmp);
                switch (i) {
                    case 0:
                       System.arraycopy(tmp, 0, screenOrigin, 0, 2); 
                       System.arraycopy(tmp, 0, screenHandle, 0, 2); 
                    case 1:
                       System.arraycopy(tmp, 0, screenEndU, 0, 2); 
                    case 2:
                       System.arraycopy(tmp, 0, screenEndV, 0, 2); 
                }
                switch (planarSlicesPosition) {
                case TOP:
                case AT_POINT:
                    if (tmp[1] < screenHandle[1])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                case BOTTOM:
                    if (tmp[1] > screenHandle[1])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                case RIGHT:
                    if (tmp[0] > screenHandle[0])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                case LEFT:
                    if (tmp[0] < screenHandle[0])
                        System.arraycopy(tmp, 0, screenHandle, 0, 2);
                    break;
                }
            }
            for (int j = 0; j < 2; j++) {
                screenAxes[0][j] = screenEndU[j] - screenOrigin[j];
                screenAxes[1][j] = screenEndV[j] - screenOrigin[j];
            }
            int iMax = -1, jMax = -1;
            float lMax = -1;
            for (int i = 0; i < 2; i++) 
                for (int j = 0; j < 2; j++) 
                    if (Math.abs(screenAxes[i][j]) > lMax) {
                        lMax = Math.abs(screenAxes[i][j]);
                        iMax = i;
                        jMax = j;
                    }
            float s = Math.signum((float)screenAxes[0][0] * (float)screenAxes[1][1] - 
                                  (float)screenAxes[0][1] * (float)screenAxes[1][0]);
            
            float lc = Math.signum((float)screenAxes[iMax][jMax]);
            if (lc == 0 || s == 0) 
                tr = new float[][] {{1, 0},{0,-1}};
            else {
                switch (iMax) {
                case 0:
                    if (jMax == 0)
                        tr = new float[][] {{lc, 0},{0, lc * s}};
                    else
                        tr = new float[][] {{0, -lc * s},{ lc, 0}};
                    break;
                case 1:
                    if (jMax == 0)
                        tr = new float[][] {{0, lc},{lc * s, 0}};
                    else
                        tr = new float[][] {{-lc * s, 0},{0, lc}};
                    break;
                }
            }
        }
        
        public void draw(J3DGraphics2D gr, LocalToWindow ltw, float s0)
            {
            gr.setTransform(new AffineTransform());
            int[] sDims = fld.getDims();
            int w = (int)(s0 * slice2DScale * sDims[0]);
            int h = (int)(s0 * slice2DScale * sDims[1]);
            float[] src = {0, 0, w, 0, 0, h, w, h};
            float[] trg = new float[8];
            new AffineTransform(tr[0][0],  tr[1][0], 
                               -tr[0][1], -tr[1][1], 
                                      0 ,         0).transform(src, 0, trg, 0, 4);
            float dx = trg[0];
            float dy = trg[1];
            for (int i = 2; i < trg.length; i += 2) {
                if (trg[i]     < dx) dx = trg[i];
                if (trg[i + 1] > dy) dy = trg[i + 1];
            }
            gr.setColor(Color.WHITE);
            gr.setStroke(new BasicStroke(2));
            int ix = screenHandle[0] + slice2DOffset[0];
            int iy = screenHandle[1] - slice2DOffset[1];
            gr.drawLine(ix, iy, screenHandle[0], screenHandle[1]);
            gr.setTransform(new AffineTransform(tr[0][0],  tr[1][0], 
                                               -tr[0][1], -tr[1][1], 
                                                ix - dx ,  iy - dy));
            gr.setColor(Color.RED);
            gr.drawLine(0, h, w, h);
            gr.setColor(Color.BLUE);
            gr.drawLine(0, 0, 0, h);
            gr.setColor(Color.RED);
            gr.drawLine(0, h, w, h);
            gr.setColor(Color.BLUE);
            gr.drawLine(0, 0, 0, h);
            gr.drawImage(sliceImage, 0, 0, w, h, null);
            gr.setTransform(new AffineTransform());
        }

        public void drawOnMargin(J3DGraphics2D gr, LocalToWindow ltw, float s0, int width, int height, int index)
        {
            int[] sDims = fld.getDims();
            int w = (int)(s0 * slice2DScale * sDims[0]);
            int h = (int)(s0 * slice2DScale * sDims[1]);
            float[] src = {0, 0, w, 0, 0, h, w, h};
            float[] trg = new float[8];
            new AffineTransform(tr[0][0],  tr[1][0], 
                               -tr[0][1], -tr[1][1], 
                                      0 ,         0).transform(src, 0, trg, 0, 4);
            float dx = trg[0];
            float dy = trg[1];
            for (int i = 2; i < trg.length; i += 2) {
                if (trg[i]     < dx) dx = trg[i];
                if (trg[i + 1] > dy) dy = trg[i + 1];
            }
            if (tr[0][0] != 0) {
                graphWidth  = w + 10;
                graphHeight = h + 10;
            }
            else {
                graphWidth  = h + 10;
                graphHeight = w + 10;
            }
            int ix = 0, iy = 0;
            switch (planarSlicesPosition) {
                case TOP:
                    ix = currentPosition;
                    iy = graphHeight;
                    currentPosition += graphWidth;
                    break;
                case BOTTOM:
                    ix = currentPosition;
                    iy = height - 5;
                    currentPosition += graphWidth;
                    break;
                case LEFT:
                    ix = 5;
                    iy = currentPosition + graphHeight;
                    currentPosition += graphHeight;
                    break;
                case RIGHT:
                    ix = width - graphWidth - 5;
                    iy = currentPosition + graphHeight;
                    currentPosition += graphHeight;
                    break;
            }
            gr.setColor(Color.WHITE);
            gr.setStroke(new BasicStroke(2));
            gr.setColor(new Color(.6f, .6f, .8f));
            if (pointerLine)
                gr.drawLine(ix, iy, screenHandle[0], screenHandle[1]);
            else {
                gr.setFont(new Font(Font.DIALOG, Font.BOLD, 16));
                gr.drawString(""+index, ix, iy+18);
                gr.drawString(""+index, screenHandle[0], screenHandle[1]);
            }
            gr.setTransform(new AffineTransform(tr[0][0],  tr[1][0], 
                                               -tr[0][1], -tr[1][1], 
                                                ix - dx ,  iy - dy));
            gr.drawImage(sliceImage, 0, 0, w, h, null);
            gr.setStroke(new BasicStroke(2));
            gr.setColor(Color.RED);
            gr.drawLine(0, h, w, h);
            gr.setColor(Color.BLUE);
            gr.drawLine(0, 0, 0, h);
            gr.setStroke(new BasicStroke(1));
            gr.setColor(Color.RED);
            gr.drawLine(0, h, w, h);
            gr.setColor(Color.BLUE);
            gr.drawLine(0, 0, 0, h);
            gr.setTransform(new AffineTransform());
        }
    }
    
    public static enum SliceOperation {SLICE, BELOW, ABOVE};

    protected IrregularField planeSliceField = null;
    protected RegularField interpolatedSliceField = null;
    protected RegularField planarInterpolatedSliceField = null;
    protected OpenBranchGroup slicesGroup            = new OpenBranchGroup();
    protected DataMappingParams dataMappingParams;
    protected LocalToWindow ltw;
    protected Vector<SliceDisplay2D> slices2D = new Vector<>();
    protected boolean xSort = false;
    protected boolean pointerLine = true;
    protected PlanarSlicePosition planarSlicesPosition = RIGHT;
    
    protected RenderEventListener dataMappingListener = new RenderEventListener()
        {
            @Override
            public void renderExtentChanged(RenderEvent e)
            {
                updateSlices2DDataMaps();
            }
        };

    public PlaneSliceUtils(BasicPlanarSliceParams parameters)
    {
        super();
    }
    
    float[][] planeSliceExtents = new float[2][2];
    
    public void setDataMappingParams(DataMappingParams dataMappingParams)
    {
        if (this.dataMappingParams != null)
            dataMappingParams.removeRenderEventListener(dataMappingListener);
        this.dataMappingParams = dataMappingParams;
        dataMappingParams.addRenderEventListener(dataMappingListener);
    }
    
    public IrregularField computePlaneSlice()
    {            
        float[] planeCenter = glyphParams.getCenter();
        float[] planeX = glyphParams.getU();
        float[] planeY = glyphParams.getV();
        planeSliceExtents = new float[][] 
        {{Float.MAX_VALUE, Float.MAX_VALUE},{-Float.MAX_VALUE, -Float.MAX_VALUE}};
        if (sliceField == null)
            return null;
        planeSliceField = new IrregularField(sliceField.getNNodes());
        for (DataArray da : sliceField.getComponents()) 
            planeSliceField.addComponent(da.cloneShallow());
        for (CellSet cs : sliceField.getCellSets()) 
            planeSliceField.addCellSet(cs.cloneShallow());
        float[] crds = sliceField.getCurrentCoords().getData();
        float[] planeCrds = new float[crds.length];
        for (int i = 0; i < crds.length; i += 3) {
            float u = 0, v = 0;
            for (int j = 0; j < 3; j++) {
                u += planeX[j] * (crds[i + j] - planeCenter[j]);
                v += planeY[j] * (crds[i + j] - planeCenter[j]);
            }
            planeCrds[i]     = u;
            planeCrds[i + 1] = v;
            planeCrds[i + 2] = 0;
            if (u < planeSliceExtents[0][0])
                planeSliceExtents[0][0] = u;
            if (v < planeSliceExtents[0][1])
                planeSliceExtents[0][1] = v;
            if (u > planeSliceExtents[1][0])
                planeSliceExtents[1][0] = u;
            if (v > planeSliceExtents[1][1])
                planeSliceExtents[1][1] = v;
        }
        FloatLargeArray planeCoords = new FloatLargeArray(planeCrds);
        planeSliceField.setCoords(planeCoords, 0);
        planeSliceField.checkTrueNSpace();
        for (CellSet cs : planeSliceField.getCellSets()) 
            cs.addGeometryData(planeCoords);
        return planeSliceField;
    }
    
    public RegularField computeInterpolatedSlice(float resolution)
    {
        float[] planeCenter = glyphParams.getCenter();
        float[] planeX = glyphParams.getU();
        float[] planeY = glyphParams.getV();
        if (planeSliceField == null || !planeSliceField.hasCells2D())
            return null;
        RegularInterpolation interpolator = new RegularInterpolation(planeSliceField);
        int[] res = new int[] {(int)((planeSliceExtents[1][0] - planeSliceExtents[0][0]) / resolution) + 1,
                               (int)((planeSliceExtents[1][1] - planeSliceExtents[0][1]) / resolution) + 1};
        interpolator.setResolution(res);
        interpolator.prepareInterpolation();
        interpolator.updateOutField();
        planarInterpolatedSliceField = interpolator.getOutRegularField();
        interpolatedSliceField = planarInterpolatedSliceField.cloneShallow();
        float[][] planeAf = interpolatedSliceField.getAffine();
        float[][] outInterpolatedAf = new float[4][3];
        for (int i = 0; i < 3; i++) {
            for (float[] outInterpolatedAf1 : outInterpolatedAf)
                outInterpolatedAf1[i] = 0;
            outInterpolatedAf[0][i] += planeAf[0][0] * planeX[i];
            outInterpolatedAf[1][i] += planeAf[1][1] * planeY[i];
            outInterpolatedAf[3][i] += planeCenter[i] + planeAf[3][0] * planeX[i] + planeAf[3][1] * planeY[i];
        }
        interpolatedSliceField.setAffine(outInterpolatedAf);
        return interpolatedSliceField;
    }
    
    public static IrregularField remove(IrregularField accumulatedField, IrregularField removedField, boolean separate)
    {
        if (accumulatedField == null || removedField == null || accumulatedField.getNNodes() <= removedField.getNNodes())
            return null;
        long nNodes1 = removedField.getNNodes();
        long nNodes0 = accumulatedField.getNNodes();
        long nNodes = nNodes0 - nNodes1;
        FloatLargeArray coords = new FloatLargeArray(3 * nNodes);
        LargeArrayUtils.arraycopy(accumulatedField.getCurrentCoords(), 0, coords, 0, 3 * nNodes);
        IrregularField outField = new IrregularField(nNodes);
        outField.setCurrentCoords(coords);
        for (int i = 0; i < accumulatedField.getNComponents(); i++) {
            DataArray inDA = accumulatedField.getComponent(i);
            if (!inDA.isNumeric())
                continue;
            int vlen = inDA.getVectorLength();
            LargeArray outDA = LargeArrayUtils.create(inDA.getRawArray().getType(), vlen * nNodes, false);
            LargeArrayUtils.arraycopy(inDA.getRawArray(), 0, outDA, 0, vlen * nNodes);
            outField.addComponent(DataArray.create(outDA, vlen, inDA.getName(), inDA.getUnit(), inDA.getUserData()));
        }
        if (separate)
            for (CellSet cs : accumulatedField.getCellSets()) {
                boolean retain = true;
                for (CellArray ca : cs.getCellArrays())
                    if (ca != null && ca.getNodes()[0] >= nNodes) {
                        retain = false;
                        break;
                    }
                if (retain)
                    outField.addCellSet(cs);
            }
        else {
            for (CellSet cs : accumulatedField.getCellSets()) {
                CellSet ncs = cs;
                for (CellSet rcs : removedField.getCellSets()) 
                    if (cs.getName().equals(rcs.getName())) {
                        ncs = new CellSet(cs.getName());
                        for (int i = 0; i < cs.getCellArrays().length; i++) {
                            CellArray ca = cs.getCellArrays()[i];
                            if (ca != null) {
                                int nCells = ca.getNCells();
                                int nCellNodes = ca.getNCellNodes();
                                if (rcs.getCellArrays()[i] != null) 
                                    nCells -= rcs.getCellArrays()[i].getNCells();
                                int[] nodes = new int[nCells * nCellNodes];
                                System.arraycopy(ca.getNodes(), 0, nodes, 0, nodes.length);
                                int[] di = null;
                                if (ca.getDataIndices() != null) {
                                    di = new int[nCells];
                                    System.arraycopy(ca.getDataIndices(), 0, di, 0, nCells);
                                }
                                byte[] or = null;  
                                if (ca.getOrientations() != null) {
                                    or = new byte[nCells];
                                    System.arraycopy(ca.getOrientations(), 0, or, 0, nCells);
                                }
                                ncs.addCells(new CellArray(ca.getType(), nodes, or, di));
                            }
                        }
                    }
                outField.addCellSet(ncs);
                
            }
        }
        return outField;
    }
    
    @Override
    public void setInField(Field inField)
    {
        this.inField = inField;
        glyph.setField(inField);
        coords = inField.getCoords(0);
        if (inField instanceof RegularField) {
            regularInField = (RegularField)inField;
            dims = regularInField.getDims();
            regularInFieldHasCoords = regularInField.hasCoords();
            if (regularInFieldHasCoords)
                computeCellGeometryData();
            irregularInField = null;
        }
        else {
            irregularInField = (IrregularField)inField;
            regularInField = null;
        }
    }

    public void clearBillboards()
    {
        slices2D.clear();
        slicesGroup.removeAllChildren();
    }
    
    public void addBillboard()
    {
        if (planeSliceField.getTrueNSpace() < 2)
            return;
        SliceDisplay2D sliceDisplay2D  = new SliceDisplay2D();
        slices2D.add(sliceDisplay2D);
        slicesGroup.addChild(sliceDisplay2D.getSliceGroup());
    }

    public OpenBranchGroup getSlicesGroup()
    {
        return slicesGroup;
    }
    
    public void removeBillboard()
    {
        int k = slices2D.size() - 1;
        slices2D.remove(k);
    }
    
    protected float slice2DScale = 1;
    protected int[] slice2DOffset = {30, 60};

    public void setSlice2DScale(float slice2DScale)
    {
        this.slice2DScale = slice2DScale;
    }

    public void setPlanarSlicesPosition(PlanarSlicePosition planarSlicesPosition)
    {
        this.planarSlicesPosition = planarSlicesPosition;
    }

    public void setPointerLine(boolean pointerLine) {
        this.pointerLine = pointerLine;
    }
    
    public void updateSlices2DDataMaps()
    {
        for (SliceDisplay2D slice: slices2D)
            slice.updateImage(dataMappingParams);
    }
    
    public void sortSlices()
    {
        Collections.sort(slices2D);
    }
    
    protected int currentPosition = 0;
    
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
        int wmax = 0, hmax = 0;
        for (SliceDisplay2D slice: slices2D) {
            int[] sDims = slice.getImageDims();
            if (wmax < sDims[0]) wmax = sDims[0];
            if (hmax < sDims[1]) hmax = sDims[1];
        }
        float sw = (.2f * width) / wmax;
        float sh = (.2f * height) / hmax;
        float s0 = sw;
        if (s0 > sh) s0 = sh;
        ltw.update();
        if (planarSlicesPosition == AT_POINT)
            for (SliceDisplay2D slice: slices2D) {
                slice.updateScreenCoords(ltw);
                slice.draw(gr, ltw, s0);                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         
            }
        else {
            for (SliceDisplay2D slice: slices2D) 
                slice.updateScreenCoords(ltw);
            xSort = planarSlicesPosition == TOP || planarSlicesPosition == BOTTOM;
            currentPosition = 5;
            for (int i = 0; i < slices2D.size(); i++) 
                slices2D.get(i).drawOnMargin(gr, ltw, s0, width, height, i);  
        }
    }
}
