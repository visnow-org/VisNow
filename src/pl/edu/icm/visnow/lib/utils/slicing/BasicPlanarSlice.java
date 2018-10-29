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

import java.util.Arrays;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import static org.apache.commons.math3.util.FastMath.sqrt;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph;
import static pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyph.GlyphType.PLANE;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphGUI;
import pl.edu.icm.visnow.geometries.interactiveGlyphs.InteractiveGlyphParams;
import pl.edu.icm.visnow.geometries.objects.IrregularFieldGeometry;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.DataMappingParams;
import pl.edu.icm.visnow.geometries.parameters.PresentationParams;
import pl.edu.icm.visnow.geometries.parameters.RenderingParams;
import pl.edu.icm.visnow.lib.basic.utilities.Clipboard.Clipboard;
import pl.edu.icm.visnow.lib.utils.field.GeometricOrientation;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.IrregularFieldSplitter;
import pl.edu.icm.visnow.lib.utils.field.subset.subvolume.RegularFieldSplitter;
import pl.edu.icm.visnow.lib.utils.probeInterfaces.Probe;
/**
 *
 * @author know (Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling)
 */
public class BasicPlanarSlice  extends Probe {
    
    protected boolean fastMode = false;
    protected Field inField = null;
    protected RegularField regularInField = null;
    protected IrregularField irregularInField = null;
    protected int[] dims;
    protected int nCells;
    protected float[] cellRadii;
    protected float[] cellCenters;
    protected boolean regularInFieldHasCoords = true;
    protected IrregularField sliceAreaField = null;
    protected float time = 0;
    
    protected int lastAxis = 2;
    protected FloatLargeArray coords;
    
    protected InteractiveGlyph       glyph       = new InteractiveGlyph(PLANE, false);
    protected InteractiveGlyphParams glyphParams = glyph.getParams();
    protected InteractiveGlyphGUI    glyphGUI    = glyph.getComputeUI();
    protected float[]                center      = glyphParams.getCenter(); 
    protected float[]                coeffs      = glyphParams.getW();
    
    protected float[] centerShiftBounds = new float[] {-1, 1};
    
    protected PresentationParams presentationParams = new PresentationParams();
    protected IrregularFieldGeometry sliceGeometry;
    
    protected OpenBranchGroup probeGroup = new OpenBranchGroup();
    protected OpenBranchGroup probeParentGroup = new OpenBranchGroup();
    
    protected boolean createFullGeometry = false;
    protected RenderingParams renderingParams;
    protected IrregularField sliceField;
    
    public BasicPlanarSlice(PresentationParams presentationParams)
    {
        glyph.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                updateSlice();
                show();
            }
        });
        sliceGeometry = new IrregularFieldGeometry(presentationParams);
        createFullGeometry = true;
        probeGroup.setName("probeGroup");
        probeParentGroup.setName("probeParentGroup");
        glyph.setName("probeGlyph");
        glyph.addGeometry(probeParentGroup);
    }
    
    public BasicPlanarSlice(PresentationParams presentationParams, boolean fastMode)
    {
        this(presentationParams);
        this.fastMode = fastMode;
    }

    protected final void updateSlice()
    {
        if (inField instanceof IrregularField) 
            sliceField = IrregularFieldSplitter.sliceField(
                         irregularInField, 
                         dirComponent(coords.getData(), glyphParams.getCenter(), glyphParams.getW()), 
                         1, 0, glyphParams.getW());
        else  if (regularInField.hasCoords())
            sliceField = RegularFieldSplitter.sliceField(
                         regularInField, 
                         largeDirComponent(coords.getData(), glyphParams.getCenter(), glyphParams.getW()), 
                         1, 0);
        else
            sliceField = RegularFieldSplitter.sliceField(
                         regularInField, 
                         largeDirComponent(regularInField.getDims(), regularInField.getAffine(),
                                           glyphParams.getCenter(), glyphParams.getW()), 
                         1, 0);
        fireStateChanged(glyph.isAdjusting());
    }

    @Override
    public OpenBranchGroup getGlyphGeometry()
    {
        return glyph;
    }

    @Override
    public void hide()
    {
        glyph.hide();
    }

    @Override
    public void show()
    {
         updateCurrentProbeGeometry();
         glyph.show();
    }
    
    private class ComputeGeometryData implements Runnable {

        int nThreads = 1;
        int iThread = 0;
        FloatLargeArray coords;

        public ComputeGeometryData(int nThreads, int iThread, FloatLargeArray coords) {
            this.nThreads = nThreads;
            this.iThread = iThread;
            this.coords = coords;
        }

        @Override
        public void run() {
            float[] d = new float[7];
            int off0 = 3 * dims[0];
            int off1 = 3 * dims[1] * dims[0];
            for (int i = (iThread  * (dims[2] - 1)) / nThreads, p = i * (dims[1] - 1) * (dims[0] - 1); 
                     i < ((iThread + 1) * (dims[2] - 1)) / nThreads; 
                     i++) 
                for (int j = 0; j < dims[1] - 1; j++) 
                    for (int k = 0; k < dims[0] - 1; k++, p++) {
                        int l = 3 * ((i * dims[1] + j) * dims[0] + k);
                        Arrays.fill(d, 0);
                        try {
                            for (int m = 0; m < 3; m++) {
                            float v = coords.getFloat(l +                   m);
                            d[0]  += (coords.getFloat(l +               3 + m) - v) * 
                                     (coords.getFloat(l +               3 + m) - v);
                            d[1]  += (coords.getFloat(l +        off0 +     m) - v) * 
                                     (coords.getFloat(l +        off0 +     m) - v);
                            d[2]  += (coords.getFloat(l +        off0 + 3 + m) - v) * 
                                     (coords.getFloat(l +        off0 + 3 + m) - v);
                            d[3]  += (coords.getFloat(l + off1 +            m) - v) * 
                                     (coords.getFloat(l + off1 +            m) - v);
                            d[4]  += (coords.getFloat(l + off1 +        3 + m) - v) * 
                                     (coords.getFloat(l + off1 +        3 + m) - v);
                            d[5]  += (coords.getFloat(l + off1 + off0 +     m) - v) * 
                                     (coords.getFloat(l + off1 + off0 +     m) - v);
                            d[6]  += (coords.getFloat(l + off1 + off0 + 3 + m) - v) * 
                                     (coords.getFloat(l + off1 + off0 + 3 + m) - v);
                            } 
                            float r = 0;
                            for (int m = 0; m < d.length; m++) 
                                if (r < d[m])
                                    r = d[m];
                            cellRadii[p] = (float) sqrt(r);
                        } catch (Exception e) {
                        }
                    }
        }
    }
    
/**
 * computes array of diameters of cells
 * Slicer uses these diameters to test if a cell can be nontrivially sliced
 */    
    public void computeCellGeometryData() {
        dims = regularInField.getDims();
        if (!regularInFieldHasCoords)
            return;
        coords = regularInField.getCoords(0);
        nCells = 1;
        for (int i = 0; i < dims.length; i++) 
            nCells *= dims[i] - 1;
        cellRadii = new float[nCells];
        int nThreads = pl.edu.icm.visnow.system.main.VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++) {
            workThreads[iThread] = new Thread(new ComputeGeometryData(nThreads, iThread, coords));
            workThreads[iThread].start();
        }
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
    }
    
    protected float[] dirComponent(float[] coords, float[] center, float[] direction)
    {
        float[] var = new float[coords.length / 3];
        for (int i = 0; i < var.length; i++) {
            float v = 0;
            for (int j = 0; j < 3; j++) 
                v += direction[j] * (coords[3 * i + j] - center[j]);
            var[i] = v;
        }
        return var;
    }
    
    protected FloatLargeArray largeDirComponent(float[] coords, float[] center, float[] direction)
    {
        FloatLargeArray var = new FloatLargeArray(coords.length / 3);
        for (int i = 0; i < var.length(); i++) {
            float v = 0;
            for (int j = 0; j < 3; j++) 
                v += direction[j] * (coords[3 * i + j] - center[j]);
            var.setFloat(i, v);
        }
        return var;
    }
    
    protected float[] dirComponent(int[] dims, float[][] affine, float[] center, float[] direction)
    {
        if (dims == null || dims.length < 3)
            return null;
      
        float[] var = new float[dims[0] * dims[1] * dims[2]];
        for (int k = 0, l = 0; k < dims[2]; k++)
            for (int j = 0; j < dims[1]; j++)
                for (int i = 0; i < dims[0]; i++, l++) {
                    var[l] = 0;
                    for (int m = 0; m < 3; m++) 
                        var[l] += (affine[3][m] - center[m] + i * affine[0][m] +
                                                              j * affine[1][m] +
                                                              k * affine[2][m]) * direction[m];
                }
        return var;
    }
    protected FloatLargeArray largeDirComponent(int[] dims, float[][] affine, float[] center, float[] direction)
    {
        if (dims == null || dims.length < 3)
            return null;
      
        FloatLargeArray var = new FloatLargeArray(dims[0] * dims[1] * dims[2]);
        for (int k = 0, l = 0; k < dims[2]; k++)
            for (int j = 0; j < dims[1]; j++)
                for (int i = 0; i < dims[0]; i++, l++) {
                    float v = 0;
                    for (int m = 0; m < 3; m++) 
                        v += (affine[3][m] - center[m] + i * affine[0][m] +
                                                         j * affine[1][m] +
                                                         k * affine[2][m]) * direction[m];
                    var.setFloat(l, v);
                }
        return var;
    }
    
    protected IrregularField clip(IrregularField sliceField) 
    {
        IrregularField tmp = sliceField.cloneShallow();
        Clipboard.add("t0", tmp);
        FloatLargeArray isoComp = new FloatLargeArray(dirComponent(tmp.getCurrentCoords().getData(), glyphParams.getCenter(), glyphParams.getU()));
        tmp = IrregularFieldSplitter.splitField(tmp, isoComp, 1,  glyphParams.getuRange()[1], false);
        isoComp = new FloatLargeArray(dirComponent(tmp.getCurrentCoords().getData(), glyphParams.getCenter(), glyphParams.getU()));
        tmp = IrregularFieldSplitter.splitField(tmp, isoComp, 1, -glyphParams.getuRange()[0],  true);
        Clipboard.add("t1", tmp);
        isoComp = new FloatLargeArray(dirComponent(tmp.getCurrentCoords().getData(), glyphParams.getCenter(), glyphParams.getV()));
        tmp = IrregularFieldSplitter.splitField(tmp, isoComp, 1,  glyphParams.getvRange()[1], false);
        isoComp = new FloatLargeArray(dirComponent(tmp.getCurrentCoords().getData(), glyphParams.getCenter(), glyphParams.getV()));
        tmp = IrregularFieldSplitter.splitField(tmp, isoComp, 1, -glyphParams.getvRange()[0],  true);
        Clipboard.add("t1", tmp);
        GeometricOrientation.recomputeOrientations(tmp, glyphParams.getW());
        return tmp;
    }
        
    
    @Override
    public void setInData(Field inField, DataMappingParams dataMappingParams)
    {
        if (this.inField == inField)
            return;
        this.inField = inField;
        coords = null;
        if (inField instanceof RegularField) {
            regularInField = (RegularField)inField;
            dims = regularInField.getDims();
            regularInFieldHasCoords = regularInField.hasCoords();
            if (regularInFieldHasCoords) {
                computeCellGeometryData();
                coords = inField.getCoords(0);
            }
            irregularInField = null;
        }
        else {
            irregularInField = (IrregularField)inField;
            coords = inField.getCoords(0);
            regularInField = null;
        }
        glyph.setField(inField);
        glyph.getParams().setAxis(2);
    }
    
    @Override
    public void setDataMappingParams(DataMappingParams dataMappingParams)
    {
        
    }
    
    public void centerGlyph()
    {
        if (sliceAreaField == null || sliceAreaField.getNNodes() == 0)
            return;
        float[] cnt = new float[3];
        Arrays.fill(cnt, 0);
        float[] crds = sliceAreaField.getCurrentCoords().getData();
        for (int i = 0; i < crds.length; i += 3) 
            for (int j = 0; j < 3; j++) 
                cnt[j] += crds[i + j];
        for (int i = 0; i < 3; i++)
            cnt[i] /= sliceAreaField.getNNodes();
        glyphParams.setCenter(cnt);
    }
    
    public void setTime(float time)
    {
        this.time = time;
        sliceAreaField.setCurrentTime(time);
        sliceGeometry.updateColors();
    }
    
    private void updateCurrentProbeGeometry()
    {
        if (sliceAreaField == null)
            return;
        sliceGeometry.setField(sliceAreaField);
        if (probeGroup != null) {
            probeGroup.detach();
            probeGroup.removeAllChildren();
            probeGroup.addChild(sliceGeometry.getGeometry());
            probeParentGroup.addChild(probeGroup);
        }
    }

    @Override
    public IrregularField getSliceField()
    {
        return sliceField;
    }

    @Override
    public IrregularField getSliceAreaField()
    {
        return sliceAreaField;
    }
    
    public float[] getCoeffs()
    {
        return glyphParams.getW();
    }

    @Override
    public float[] getPlaneCenter()
    {
        return glyphParams.getCenter();
    }
    
    @Override
    public float[] getPlaneX()
    {
        return glyphParams.getU();
    }

    @Override
    public float[] getPlaneY()
    {
        return glyphParams.getV();
    }
    
    @Override
    public float getRX()
    {
        return  .5f * (glyphParams.getuRange()[1] - glyphParams.getuRange()[0]);
    }
    
    @Override
    public float getRY()
    {
        return .5f * (glyphParams.getvRange()[1] - glyphParams.getvRange()[0]);
    }
    
    public float[] getCenterShiftBounds()
    {
        return centerShiftBounds;
    }

    @Override
    public InteractiveGlyphGUI getGlyphGUI()
    {
        return glyphGUI;
    }

    public InteractiveGlyph getGlyph()
    {
        return glyph;
    }

    public OpenBranchGroup getProbeParentGroup()
    {
        return probeParentGroup;
    }
    
}
