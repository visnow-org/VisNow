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

package org.visnow.vn.lib.utils.flowVisualizationUtils;

import java.util.Vector;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.LineStripArray;
import org.jogamp.java3d.TransparencyAttributes;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PolystripCellArray;
import org.visnow.jscic.cells.CellType;
import org.visnow.vn.geometries.objects.generics.ObjectCapabilities;
import org.visnow.vn.geometries.objects.generics.OpenAppearance;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.objects.generics.OpenLineAttributes;
import org.visnow.vn.geometries.objects.generics.OpenShape3D;
import org.visnow.vn.geometries.objects.generics.OpenTransparencyAttributes;
import org.visnow.vn.geometries.parameters.DataMappingParams;
import org.visnow.vn.geometries.utils.ColorMapper;
import org.visnow.vn.lib.utils.flowVisualizationUtils.AnimatedStreamParams.ANIMATION;

/**
 *
 * @author Krzysztof S. Nowinski
 */


public class AnimatedStreamCore
{
    private final OpenBranchGroup outGroup = new OpenBranchGroup();
    private OpenBranchGroup streamlineGroup;
    
    private final AnimatedStreamParams params;
    
    private IrregularField inField = null;
    private Vector<int[]> polylines;
    int maxSegLen = 0;
    private int nOutNodes = 0;
    
    private int segmentLength = 2;
    private int frame = 0;
    private int dir = 0;
    private boolean animating = false;
    private boolean renderDone = true;
    
    private float[] outCoords;
    private int[] steps;
    
    private byte[] outColors = null;
    
    private final DataMappingParams dataMappingParams;
    
    private LineStripArray lineStrips = null;
    private OpenShape3D lineShape = new OpenShape3D();
    private final OpenAppearance appearance = new OpenAppearance();
    private final OpenLineAttributes lineAttributes = new OpenLineAttributes(1.f, OpenLineAttributes.PATTERN_SOLID, true);
    private final OpenTransparencyAttributes trAttributes = new OpenTransparencyAttributes(TransparencyAttributes.NONE, 1.f);
    
    
    public AnimatedStreamCore(IrregularField inField, AnimatedStreamParams params, DataMappingParams dataMappingParams)
    {
        this.inField = inField;
        steps = inField.getComponent("steps").getRawIntArray().getData();
        polylines = ((PolystripCellArray)inField.getCellSet(0).getCellArray( CellType.SEGMENT)).
                                         getPolystrips();
        maxSegLen = 0;
        for (int[] polyline : polylines) 
            if (polyline.length > maxSegLen)
                maxSegLen = polyline.length;
        nOutNodes = (int)inField.getNNodes();
        this.params = params;
        this.dataMappingParams = dataMappingParams;
        params.addParameterChangelistener((String name) -> 
            animatedStreamParameterChanged(name));
        updateGeometry();
    }
    
    public void animatedStreamParameterChanged(String name)
    {
        switch (name) {
        case AnimatedStreamParams.SEGMENT_COUNT:
        case AnimatedStreamParams.SEGMENT_GAP:
            segmentLength = params.getSegmentCount();
            if (!animating)
                updateGeometry();
            break;
        case AnimatedStreamParams.LINE_WIDTH:
            lineAttributes.setLineWidth(params.getLineWidth());
            break;
        case AnimatedStreamParams.DELAY:
            break;
        case AnimatedStreamParams.ANIMATE:
            switch (params.getAnimate()) {
            case STOP:
                dir = 0;
                break;
            case FORWARD:
                dir = 1;
                if (!animating)
                    new Thread(new Animation()).start();
                break;
            case BACK:
                dir = -1;
                if (!animating)
                    new Thread(new Animation()).start();
                break;
            }
            break;
        }
    }
    
    private class Animation implements Runnable
    {
        @Override
        public synchronized void run()
        {
            if (animating)
                return;
            animating = true;
            while (dir != 0) {
                renderDone = false;
                frame = (frame + dir) % segmentLength;
                updateTransparency();
                try {
                    while (!renderDone) {
                        wait(10);
                    }
                    wait(params.getDelay() + 1);
                } catch (InterruptedException c) {
                    Thread.currentThread().interrupt();
                }
            }
            animating = false;
        }
    }
    
    public void stopAnimation()
    {
        params.setAnimate(ANIMATION.STOP);
    }
    
    public void setRenderDone(boolean renderDone)
    {
        this.renderDone = renderDone;
    }
    
    private void updateValues()
    {
        updateColors();
        lineAttributes.setLineWidth(params.getLineWidth());         
    }
    
    public void updateColors()
    {
        outColors = ColorMapper.map(inField, dataMappingParams, outColors);
        updateTransparency();
    }
    
    public void updateTransparency()
    {
        float gap = params.getGap();
        int l = 3;
        float s = 0;
        for(int[] polyline : polylines) 
            for (int i = 0; i < polyline.length; i++, l += 4) {
                s = ((i - frame) % segmentLength) / (float)segmentLength;
                s = Math.max(s - gap, 0) / (1 - gap);
                outColors[l] = (byte)(0xff & (int)(255 * s));
        }
                
        lineStrips.setColorRefByte(outColors);
    }
    
    public final void updateGeometry()
    {
        outGroup.removeAllChildren();
        streamlineGroup = new OpenBranchGroup();
        if (polylines.isEmpty())
            return;
        int[] lineLengths = new int[polylines.size()];
        for (int i = 0; i < polylines.size(); i++) {
            int k = polylines.get(i).length;
            lineLengths[i] = k;
        }
        
        lineShape  = new OpenShape3D();
        lineStrips = new LineStripArray(nOutNodes,
                                        GeometryArray.COORDINATES | GeometryArray.COLOR_4 | GeometryArray.BY_REFERENCE,
                                        lineLengths);    
        ObjectCapabilities.setStandardCapabilities(lineStrips);
        float [] inCoords = inField.getCoords(0).getData();
        outCoords = new float[3 * nOutNodes];
        System.arraycopy(inCoords, 0, outCoords, 0, inCoords.length);
        lineStrips.setCoordRefFloat(outCoords);
        dataMappingParams.setInDataSchemas(inField.getSchema(), null);
        lineShape.addGeometry(lineStrips);
        lineAttributes.setLineWidth(params.getLineWidth());
        trAttributes.setTransparencyMode(TransparencyAttributes.NICEST);    
        trAttributes.setTransparency(0);
        appearance.setLineAttributes(lineAttributes);
        appearance.setTransparencyAttributes(trAttributes);
        lineShape.setAppearance(appearance);
        streamlineGroup.addChild(lineShape);
        outGroup.addChild(streamlineGroup);
        updateValues();
    }

    public OpenBranchGroup getGeometry()
    {
        return outGroup;
    }
}
