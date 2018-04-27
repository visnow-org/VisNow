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

import java.util.Collections;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.visnow.geometries.objects.generics.*;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEvent;
import pl.edu.icm.visnow.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position;
import static pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay.Position.*;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.MultiDisplay;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.ProbeDisplay;

/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class MultiSliceDisplay extends MultiDisplay
{
    protected IrregularField planeSliceField = null;
    protected RegularField interpolatedSliceField = null;
    protected RegularField planarInterpolatedSliceField = null;
    protected OpenBranchGroup slicesGroup  = new OpenBranchGroup();
    protected OpenBranchGroup parentSlicesGroup  = new OpenBranchGroup();
    protected DataMappingParams dataMappingParams;
    protected LocalToWindow ltw;
    protected boolean xSort = false;
    protected boolean pointerLine = true;
    protected int resolution = 300;
    private int lastIX = -1, lastIY = -1;
    
    protected RenderEventListener datamapListener = 
        new RenderEventListener() {
            @Override
            public void renderExtentChanged(RenderEvent e) {
                 updateDataMaps();
            }
        };
    
    public MultiSliceDisplay(BasicPlanarSliceParams parameters)
    {
        super();
    }
    
    public MultiSliceDisplay()
    {
        super();
    }

    public void setDataMappingParams(DataMappingParams dataMappingParams) {
        if (this.dataMappingParams != null)
            this.dataMappingParams.removeRenderEventListener(datamapListener);
        this.dataMappingParams = dataMappingParams;
        dataMappingParams.addRenderEventListener(datamapListener);
    }
    
    @Override
    public void addDisplay(IrregularField field)
    {
        
    }
    
    public void addDisplay(Field field, 
                           float[] planeCenter, float[] planeX, float[] planeY, 
                           float rX, float rY, boolean useRadius)
    {
        if (field != null) {
            SliceDisplay display;
            if (useRadius) 
                display = new SliceDisplay(field, dataMappingParams, 
                                           planeCenter, planeX, planeY, 
                                           rX, rY, resolution);
            else
                display = new SliceDisplay(field, dataMappingParams, 
                                           planeCenter, planeX, planeY, 
                                           Float.MAX_VALUE, Float.MAX_VALUE, resolution);
            display.setProbesPosition(probesPosition);
            display.setPointerLine(pointerLine);
            displays.add(display);
        }
        updateSlicesGroup();
        startTime = field.getStartTime();
        endTime   = field.getEndTime();
    }
    
    public void setTime(float time)
    {
        for (ProbeDisplay display : displays)
            ((SliceDisplay)display).setTime(time);
    }
    
    @Override
    public void removeDisplay(ProbeDisplay pickedGraph)
    {
        super.removeDisplay(pickedGraph);
        updateSlicesGroup();
    }
    
    @Override
    public void clearDisplays()
    {
        super.clearDisplays();
        updateSlicesGroup();
    }
    
    
    public SliceDisplay pickedDisplay(int ix, int iy)
    {
        for (ProbeDisplay pDisplay : displays) {
            SliceDisplay display = (SliceDisplay)pDisplay;
            if (display.isInside(ix, iy)) 
                return display;
        }
        return null;
    }
    
    public void showTooltip(int ix, int iy, int scrX, int scrY)
    {
        if (ix == lastIX && iy == lastIY)
            return;
        lastIX = ix;
        lastIY = iy;
        try {
            for (ProbeDisplay display : displays) {
                SliceDisplay sliceDisplay = (SliceDisplay)display;
                sliceDisplay.setTooltipLocation(ix, iy);
            }
        } catch (Exception e) {
        }
    }
    public static RegularField repositionInterpolatedPlane(RegularField planarInterpolatedSliceField,
                                                           float[] planeCenter, 
                                                           float[] planeX, float[] planeY)
    {
        RegularField interpolatedSliceField = planarInterpolatedSliceField.cloneShallow();
        float[][] planeAf = interpolatedSliceField.getAffine();
        float[][] outInterpolatedAf = new float[4][3];
        for (int i = 0; i < 3; i++) {
            for (float[] outInterpolatedAf1 : outInterpolatedAf)
                outInterpolatedAf1[i] = 0;
            outInterpolatedAf[0][i] += planeAf[0][0] * planeX[i];
            outInterpolatedAf[1][i] += planeAf[1][1] * planeY[i];
            outInterpolatedAf[3][i] += planeCenter[i] + planeAf[3][0] * planeX[i] + 
                                                        planeAf[3][1] * planeY[i];
        }
        interpolatedSliceField.setAffine(outInterpolatedAf);
        return interpolatedSliceField;
    }
    
    protected float slice2DScale = 1;
    protected int[] slice2DOffset = {30, 60};

    public void setSlice2DResolution(int resolution)
    {
        this.resolution = resolution;
        for (ProbeDisplay display : displays)
            ((SliceDisplay)display).setResolution(resolution);
    }
    
    public void setSlice2DScale(float slice2DScale)
    {
        this.slice2DScale = slice2DScale;
    }

    public void setPlanarSlicesPosition(Position position)
    {
        this.probesPosition = position;
    }

    public void setPointerLine(boolean pointerLine) {
        this.pointerLine = pointerLine;
    }
    
    public void setTitleFontSize(float s)
    {
        relativeFontHeight = s;
        for (ProbeDisplay display : displays) 
            display.setTitleFontSize(relativeFontHeight);
    }
    
    public void updateDataMaps()
    { 
        for (ProbeDisplay probeDisplay : displays) 
            ((SliceDisplay) probeDisplay).updateImage(dataMappingParams);
    }
    
    public void sort()
    {
        Collections.sort(displays);
    }
    
    protected int currentPosition = 0;
    
    public void draw2D(J3DGraphics2D gr, LocalToWindow ltw, int width, int height)
    {   
        windowWidth = width;
        windowHeight = height;
        int fontSize = (int)(relativeFontHeight * height);
        int wtot = 0, htot = 0;
        int n = displays.size();
        for (ProbeDisplay probeDisplay : displays) {
            int[] sDims = ((SliceDisplay)probeDisplay).getImageDims();
            wtot += sDims[0];
            htot += sDims[1];
        }
        float sw = (width - (n + 1) * 10f) / wtot;
        float sh = (height - (n + 1) * 10f) / htot;
        float s0 = Math.min(sh, sw);
        if (s0 > 1)
            s0 = 1;
        s0 *= slice2DScale;
        ltw.update();
        int ix = 10, iy = 10 + fontSize, index = 0;
        for (ProbeDisplay probeDisplay : displays) {
            SliceDisplay slice = (SliceDisplay)probeDisplay;
            slice.updateScreenCoords(ltw);
            int[] sDims = slice.getImageDims();
            int w = (int)(s0 * sDims[0]);
            int h = (int)(s0 * sDims[1]);
            switch (probesPosition) {
            case AT_POINT:
                slice.draw(gr, ltw, (int)(Math.sqrt(s0) * width), 
                                    (int)(Math.sqrt(s0) * height), slice.getTitle()); 
                break;
            case RIGHT:
                slice.drawOnMargin(gr, ltw, width, height, s0, index, width - w - 10, iy + h, slice.getTitle());
                iy += h + 10 + fontSize;
                break;
            case LEFT:
                slice.drawOnMargin(gr, ltw, width, height, s0, index, 10, iy + h, slice.getTitle());
                iy += h + 10 + fontSize;
                break;
            case BOTTOM:
                slice.drawOnMargin(gr, ltw, width, height, s0, index, ix, height - 10, slice.getTitle());
                ix += w + 10;
                break;
            case TOP:
                slice.drawOnMargin(gr, ltw, width, height, s0, index, ix, h + 10, slice.getTitle());
                ix += w + 10;
                break;
            }
        }
        xSort = probesPosition == TOP || probesPosition == BOTTOM;
    }
    
    void updateSlicesGroup()
    {
        slicesGroup.detach();
        slicesGroup.removeAllChildren();
        for (ProbeDisplay display : displays) 
            slicesGroup.addChild(((SliceDisplay)display).getSliceGroup());
        parentSlicesGroup.addChild(slicesGroup);
    }

    public OpenBranchGroup getParentSlicesGroup()
    {
        return parentSlicesGroup;
    }
    
    
}
