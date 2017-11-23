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
import javax.media.j3d.IndexedLineArray;
import javax.media.j3d.J3DGraphics2D;
import javax.vecmath.Color3f;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.geometries.objects.generics.OpenAppearance;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenShape3D;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.ColorMapper;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.lib.basic.utilities.Clipboard.Clipboard;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay;
import pl.edu.icm.visnow.lib.utils.interpolation.RegularInterpolation;


/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */


public class SliceDisplay extends ProbeDisplay
{
    protected float[] planeCenter;
    protected float[] planeX;
    protected float[] planeY;
    
    protected int resolution = 300;
    protected DataMappingParams dataMappingParams;
    
    protected BufferedImage sliceImage;
    
    protected final OpenShape3D sliceRect      = new OpenShape3D();
    protected final OpenShape3D sliceRect1      = new OpenShape3D();
    protected final OpenBranchGroup sliceGroup = new OpenBranchGroup();
    protected IndexedLineArray sliceLines      = null;
    protected IndexedLineArray sliceLines1      = null;
    protected final OpenAppearance lineAppearance     = new OpenAppearance();
    protected final OpenAppearance lineAppearance1    = new OpenAppearance();
    protected float[][] tr       = new float[2][2];

    public SliceDisplay(IrregularField fld)
    {
        this.fld = fld;
        crds = fld.getCurrentCoords().getData();
        extremeCoords = new float[12];
    }
    
    public SliceDisplay(IrregularField fld, DataMappingParams dataMappingParams,
                        float[] planeCenter, float[] planeX, float[] planeY,
                        int resolution)
    {
        this(fld);
        this.dataMappingParams = dataMappingParams;
        this.planeCenter = planeCenter;
        this.planeX = planeX;
        this.planeY = planeY;
        this.resolution = resolution;
        sliceImage = updateImage(interpolatePlanarSlice(
                             computePlaneSlice(fld, planeCenter, planeX, planeY), 
                             resolution), dataMappingParams);
    }
    
    private IrregularField computePlaneSlice(IrregularField sliceField, 
                                             float[] planeCenter, 
                                             float[] planeX, float[] planeY)
    {            
        if (sliceField == null)
            return null;
        float xmin = Float.MAX_VALUE;
        float xmax = -Float.MAX_VALUE;
        float ymin = Float.MAX_VALUE;
        float ymax = -Float.MAX_VALUE;
        IrregularField planeSliceField = sliceField.cloneShallow();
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
            if (xmin > u) xmin = u;
            if (ymin > v) ymin = v;
            if (xmax < u) xmax = u;
            if (ymax < v) ymax = v;
        }
        
        for (int i = 0; i < 3; i++) {
            extremeCoords[i]     = extremeCoords[i + 3] = 
            extremeCoords[i + 6] = extremeCoords[i + 9] = planeCenter[i];
            extremeCoords[i]     += xmin * planeX[i] + ymin * planeY[i];
            extremeCoords[i + 3] += xmax * planeX[i] + ymin * planeY[i];
            extremeCoords[i + 6] += xmin * planeX[i] + ymax * planeY[i];
            extremeCoords[i + 9] += xmax * planeX[i] + ymax * planeY[i];
            
        }
        FloatLargeArray planeCoords = new FloatLargeArray(planeCrds);
        planeSliceField.setCoords(planeCoords, 0);
        planeSliceField.checkTrueNSpace();
        for (CellSet cs : planeSliceField.getCellSets()) 
            cs.addGeometryData(planeCoords);
        return planeSliceField;
    }
   
    private RegularField interpolatePlanarSlice(IrregularField planeSliceField, 
                                                      float resolution)
    {
        if (planeSliceField == null || !planeSliceField.hasCells2D())
            return null;
        float[][] planeSliceExtents = planeSliceField.getExtents();
        float aspect = (planeSliceExtents[1][0] - planeSliceExtents[0][0]) /
                       (planeSliceExtents[1][1] - planeSliceExtents[0][1]);
        float asp = (float)Math.sqrt(aspect);
        RegularInterpolation interpolator = new RegularInterpolation(planeSliceField);
        int[] res = new int[] {(int)(resolution * asp) + 1, (int)(resolution / asp) + 1};
        interpolator.setResolution(res);
        interpolator.prepareInterpolation();
        interpolator.updateOutField();
        RegularField planarInterpolatedSliceField = interpolator.getOutRegularField();
//        Clipboard.add("plane", planarInterpolatedSliceField);
        return planarInterpolatedSliceField;
    }
    
    private BufferedImage updateImage(RegularField interpolated, DataMappingParams dmp)
    {
        int[] dims = interpolated.getDims();
        int[] buffer = new int[dims[0] * dims[1]];
        ColorMapper.map(interpolated, dmp, new Color3f(0,0,0), buffer,
                        false, 0, buffer.length);
        int[] t = new int[dims[0]];
        for (int i = 0; i < dims[1] / 2; i++) {                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        
            System.arraycopy(buffer, i * dims[0], t, 0, dims[0]);
            System.arraycopy(buffer, (dims[1] - 1 - i) * dims[0], buffer, i * dims[0], dims[0]);
            System.arraycopy(t, 0, buffer, (dims[1] - 1 - i) * dims[0], dims[0]);
        }

        BufferedImage sliceImage = new BufferedImage(dims[0], dims[1], 
                                          BufferedImage.TYPE_INT_ARGB);
        sliceImage.setRGB(0, 0, dims[0], dims[1], buffer, 0, dims[0]);
        return sliceImage;
    }
    
    public void updateImage(DataMappingParams dataMappingParams)
    {
        sliceImage = updateImage(interpolatePlanarSlice(
                             computePlaneSlice(fld, planeCenter, planeX, planeY), 
                             resolution), dataMappingParams);
    }

    public int[] getImageDims()
    {
        return new int[] {sliceImage.getWidth(), sliceImage.getHeight()};
    }

    @Override
    public void draw(J3DGraphics2D gr, LocalToWindow ltw, int width, int height, 
                     boolean selected)
    {
        gr.setTransform(new AffineTransform());
        int w = (int)(probeScale * sliceImage.getWidth());
        int h = (int)(probeScale * sliceImage.getHeight());
        gr.setColor(Color.WHITE);
        gr.setStroke(new BasicStroke(2));
        int ix = screenHandle[0] + probeOffset[0];
        int iy = screenHandle[1] - probeOffset[1];
        gr.drawLine(ix, iy, screenHandle[0], screenHandle[1]);
        gr.drawImage(sliceImage, ix, iy - h, w, h, null);
        gr.setStroke(new BasicStroke(3));
        gr.setColor(Color.RED);
        gr.drawLine(ix - 2, iy + 2, ix + w + 2, iy + 2);
        gr.setColor(Color.BLUE);
        gr.drawLine(ix - 2, iy + 2, ix - 2, iy - h - 2);
        gr.setStroke(new BasicStroke(1));
        gr.setColor(Color.RED);
        gr.drawLine(ix - 2, iy - h - 2, ix + w + 2, iy - h - 2);
        gr.setColor(Color.BLUE);
        gr.drawLine(ix + w + 2, iy + 2, ix + w + 2, iy - h - 2);
    }

    public void drawOnMargin(J3DGraphics2D gr, LocalToWindow ltw, int width, int height, 
                             float scale, int index, int ix, int iy, boolean selected)
    {
        int w = (int)(scale * sliceImage.getWidth());
        int h = (int)(scale * sliceImage.getHeight());
        gr.setColor(Color.WHITE);
        gr.setStroke(new BasicStroke(2));
        gr.setColor(new Color(.6f, .6f, .8f));
        if (pointerLine)
            switch (probesPosition) {
            case TOP:
                gr.drawLine(ix + w / 2, iy, screenHandle[0], screenHandle[1]);
                break;
            case BOTTOM:
                gr.drawLine(ix + w / 2, iy - h - 2, screenHandle[0], screenHandle[1]);
                break;
            case LEFT:
                gr.drawLine(ix + w, iy - h / 2, screenHandle[0], screenHandle[1]);
                break;
            case RIGHT:
                gr.drawLine(ix, iy - h / 2, screenHandle[0], screenHandle[1]);
                break;
            }
        else {
            gr.setFont(new Font(Font.DIALOG, Font.BOLD, 16));
            gr.drawString(""+index, ix, iy+18);
            gr.drawString(""+index, screenHandle[0], screenHandle[1]);
        }
        gr.drawImage(sliceImage, ix, iy - h, w, h, null);
        gr.setStroke(new BasicStroke(3));
        gr.setColor(Color.RED);
        gr.drawLine(ix - 2, iy + 2, ix + w + 2, iy + 2);
        gr.setColor(Color.BLUE);
        gr.drawLine(ix - 2, iy + 2, ix - 2, iy - h - 2);
        gr.setStroke(new BasicStroke(1));
        gr.setColor(Color.RED);
        gr.drawLine(ix - 2, iy - h - 2, ix + w + 2, iy - h - 2);
        gr.setColor(Color.BLUE);
        gr.drawLine(ix + w + 2, iy + 2, ix + w + 2, iy - h - 2);
    }

    public void setResolution(int resolution)
    {
        this.resolution = resolution;
        sliceImage = updateImage(interpolatePlanarSlice(
                             computePlaneSlice(fld, planeCenter, planeX, planeY), 
                             resolution), dataMappingParams);
   
    }
    
}
