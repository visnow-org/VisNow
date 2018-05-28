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

package pl.edu.icm.visnow.lib.basic.mappers.TextGlyphs;

import java.util.Arrays;
import java.util.IllegalFormatException;
import javax.media.j3d.*;
import org.apache.log4j.Logger;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.StringDataArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.geometries.objects.DataMappedGeometryObject;
import pl.edu.icm.visnow.geometries.objects.GeometryObject;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.parameters.FontParams;
import pl.edu.icm.visnow.geometries.utils.Texts2D;
import pl.edu.icm.visnow.geometries.utils.Texts3D;
import pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow;
import pl.edu.icm.visnow.geometries.viewer3d.Display3DPanel;
import pl.edu.icm.visnow.lib.utils.geometry2D.CXYZString;
import pl.edu.icm.visnow.system.main.VisNow;
import pl.edu.icm.visnow.system.utils.usermessage.Level;
import pl.edu.icm.visnow.system.utils.usermessage.UserMessage;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jlargearrays.ByteLargeArray;
import pl.edu.icm.jlargearrays.IntLargeArray;
import pl.edu.icm.jscic.dataarrays.ObjectDataArray;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class GlyphsObject extends DataMappedGeometryObject
{

    private static final Logger LOGGER = Logger.getLogger(GlyphsObject.class);

    private CXYZString[] glyphs = null;
    private Params params;
    private FontParams fontParams;
    private Field inField = null;
    private OpenBranchGroup outGroup = null;
    private DataArray glyphDataArray, thresholdDataArray;
    private float thr = -Float.MAX_VALUE;
    private float[] baseCoords = null;
    private long[] glyphIn = null;
    private int nGlyphs = 0;
    private TextGlyphs parent = null;

    //TODO: this should be accessible by sth like params.getFormat().getDefaultValue() or parameters.getDefaultValue("format");
    private String defaultTextFormat = Params.get_DEFAULT_FORMAT();

    public GlyphsObject()
    {
        name = "text glyphs";
    }

    private boolean isValid(long i)
    {
        double d = 0, t = 0;
        if (thresholdDataArray == null)
            return true;
        if (thresholdDataArray.getVectorLength() == 1)
            t = thresholdDataArray.getFloatElement(i)[0];
        else {
            float[] v = thresholdDataArray.getFloatElement(i);
            t = 0;
            for (int j = 0; j < v.length; j++)
                t += v[j] * v[j];
            t = sqrt(t);
        }
        return t > thr;
    }

    @Override
    public void drawLocal2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int width, int height)
    {
        if (ltw == null || params == null)
            return;
        if (glyphs != null) {
            for (int i = 0; i < glyphs.length; i++) {
                if (glyphs[i] != null) {
                    glyphs[i].update(ltw);
                    glyphs[i].draw(vGraphics, width, height);
                }
            }
        }
    }

    private void updateCoords()
    {
        if (nGlyphs <= 0)
            return;
        if (baseCoords == null ||
            baseCoords.length != 3 * nGlyphs)
            baseCoords = new float[3 * nGlyphs];
        for (int i = 0; i < baseCoords.length; i++)
            baseCoords[i] = 0;
        if (inField.getCurrentCoords() != null) {
            FloatLargeArray inCoords = inField.getCurrentCoords();
            float[] p = new float[3];
            for (int i = 0; i < nGlyphs; i++)
                System.arraycopy(inCoords.getFloatData(p, 3 * glyphIn[i], 3 * glyphIn[i] + 3, 1), 0, baseCoords, 3 * i, 3);
            //            for (int j = 0; j < nSp; j++)
            //               baseCoords[3 * i + j] = fldCoords[nSp * glyphIn[i] + j];
        } else if (inField instanceof RegularField) {
            float[][] inAff = ((RegularField) inField).getAffine();
            int[] dims = ((RegularField) inField).getDims();
            long i0 = 0, i1 = 0, i2 = 0;
            for (int i = 0; i < nGlyphs; i++) {
                long j = glyphIn[i];
                i0 = j % dims[0];
                if (dims.length > 1) {
                    j /= dims[0];
                    i1 = j % dims[1];
                    if (dims.length > 2)
                        i2 = j / dims[1];
                }
                for (int k = 0; k < 3; k++)
                    baseCoords[3 * i + k] = inAff[3][k] + i0 * inAff[0][k] + i1 * inAff[1][k] + i2 * inAff[2][k];
            }
        }
    }
    
    private float[][] centerCoords(IntLargeArray inData, int min, int max)
    {
        float[][] p = new float[max - min + 1][3];
        int[] n = new int[max - min + 1];
        Arrays.fill(n, 0);
        for (int i = 0; i < n.length; i++)
            Arrays.fill(p[i], 0);
        if (inField.getCurrentCoords() != null) {
            FloatLargeArray inCoords = inField.getCurrentCoords();
            for (long i = 0; i < inData.length(); i++) {
                int l = inData.get(i);
                for (int j = 0; j < 3; j++)
                    p[l][j] += inCoords.get(3 * i + j);
                n[l] += 1;
            }
        }
        else {
            float[][] inAff = ((RegularField) inField).getAffine();
            int[] dims = ((RegularField) inField).getDims();
            switch (dims.length) {
            case 1:
                for (int i0 = 0, l = 0; i0 < dims[0]; i0++, l++) {
                    int v = inData.get(l);
                    for (int j = 0; j < 3; j++)
                        p[v][j] += inAff[3][j] + i0 * inAff[0][j];
                    n[v] += 1;
                }
            case 2:
                for (int i1 = 0, l = 0; i1 < dims[1]; i1++)
                    for (int i0 = 00; i0 < dims[0]; i0++, l++) {
                        int v = inData.get(l);
                        for (int j = 0; j < 3; j++)
                            p[v][j] += inAff[3][j] + i0 * inAff[0][j] + i1 * inAff[1][j];
                        n[v] += 1;
                    }
            case 3:
                for (int i2 = 0, l = 0; i2 < dims[2]; i2++)
                    for (int i1 = 0; i1 < dims[1]; i1++)
                        for (int i0 = 00; i0 < dims[0]; i0++, l++) {
                            int v = inData.get(l);
                            for (int j = 0; j < 3; j++)
                                p[v][j] += inAff[3][j] + i0 * inAff[0][j] + i1 * inAff[1][j] + i2 * inAff[2][j];
                            n[v] += 1;
                        }
            }
        }
        for (int i = 0; i < n.length; i++) 
            if (n[i] > 0)
                for (int j = 0; j < 3; j++) 
                    p[i][j] /= n[i];
            else
                p[i] = null;
        return p;
    }
    
    private void createMapGlyphs()
    {
        String[] uData = glyphDataArray.getUserData();
        IntLargeArray inData = glyphDataArray.getRawIntArray();
        int low = (int)glyphDataArray.getMinValue();
        int up  = (int)glyphDataArray.getMaxValue();
        int k = 0;
        for (int i = 0; i < uData.length; i++) {
            String[] items = uData[i].split(":");
            if (items.length < 2 || 
                items[1].equalsIgnoreCase("unassigned") || 
                items[1].equalsIgnoreCase("background"))
                continue;
            try {
                k = Integer.parseInt(items[0]);
            } catch (NumberFormatException e) {
                continue;
            }
            if (k < low)
                low = k;
            if (k > up)
                up = k;
        }
        
        float[][] tmpCoords = centerCoords(inData, (int)glyphDataArray.getMinValue(), (int)glyphDataArray.getMaxValue());
        nGlyphs = 0;
        for (int i = 0; i < uData.length; i++) {
            String[] items = uData[i].split(":");
            if (items.length < 2 || 
                items[1].equalsIgnoreCase("unassigned") || 
                items[1].equalsIgnoreCase("background"))
                continue;
            try {
                k = Integer.parseInt(items[0]);
            } catch (NumberFormatException e) {
                continue;
            }
            if (k < tmpCoords.length && tmpCoords[k] != null)
                nGlyphs += 1;
        }
        String[] texts = new String[nGlyphs];
        baseCoords = new float[3 * nGlyphs];
        for (int i = 0, l = 0; i < uData.length; i++) { 
            String[] items = uData[i].split(":");
            if (items.length < 2 || 
                items[1].equalsIgnoreCase("unassigned") || 
                items[1].equalsIgnoreCase("background"))
                continue;
            try {
                k = Integer.parseInt(items[0]);
            } catch (NumberFormatException e) {
                continue;
            }
            if (k < tmpCoords.length && tmpCoords[k] != null) {
                System.arraycopy(tmpCoords[k], 0, baseCoords, 3 * l, 3);
                texts[l] = items[1];
                l += 1;
            }
        }
        if (outGroup != null)
            outGroup.detach();
        outGroup = null;
        if (fontParams.isThreeDimensional()) {
            glyphs = null;
            outGroup = new Texts3D(baseCoords, texts, fontParams);
            addNode(outGroup);
            setExtents(inField.getPreferredExtents());
        } else {
            Texts2D texts2D = new Texts2D(baseCoords, texts, fontParams);
            glyphs = texts2D.getGlyphs();
            geometryObj.getCurrentViewer().refresh();
        }
    }
    
    private void sampleMask(ByteLargeArray mask, int sampleSize)
    {
        long nNodes = mask.length(); 
        if (sampleSize >= nNodes) {
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)1);
            return;
        }
        long done = 0;
        if (sampleSize < nNodes) {
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)0);
            double rLimit = (double)sampleSize / nNodes;
            while (done < sampleSize)
                for (long i = 0; i < mask.length() && done < sampleSize; i++)
                    if (Math.random() < rLimit && mask.getByte(i) == 0) {
                        mask.setByte(i, (byte)1);
                        done += 1;
                    }
        }
        else {
            long sSize = nNodes - sampleSize;
            for (long i = 0; i < nNodes; i++)
                mask.setByte(i, (byte)1);
            double rLimit = (double)sSize / nNodes;
            while (done < sSize)
                for (long i = 0; i < mask.length() && done < sampleSize; i++)
                    if (Math.random() < rLimit && mask.getByte(i) == 1) {
                        mask.setByte(i, (byte)0);
                        done += 1;
                    }
        }
    }
    
    private void prepareGlyphCount()
    {
        nGlyphs = 0;
        
        thr = params.getThr();
        thresholdDataArray = null;
        if (params.getThrComponent() >= 0)
            thresholdDataArray = inField.getComponent(params.getThrComponent());
//        if (inField instanceof RegularField && !params.getSubsetParams().isRandom()) {
//            int[] subDims = params.getSubsetParams().getSubsetDims();
//            RegularField inRegularField = (RegularField) inField;
//            for (int i = 0; i < inRegularField.getDimNum(); i++)
//                maxNGlyphs *= subDims[i];
//            long[] dims = inRegularField.getLDims();
//            long l;
//            switch (dims.length) {
//                case 3:
//                    for (long i = 0; i < dims[0]; i += down[2])
//                        for (long j = 0; j < dims[1]; j += down[1]) {
//                            l = (dims[1] * i + j) * dims[0];
//                            for (long k = 0; k < dims[0]; k += down[0], l += down[0])
//                                if (isValid(l)) {
//                                    gl[nGlyphs] = l;
//                                    nGlyphs += 1;
//                                }
//                        }
//                    break;
//                case 2:
//                    for (long j = 0; j < dims[1]; j += down[1]) {
//                        l = j * dims[0];
//                        for (long k = 0; k < dims[0]; k += down[0], l += down[0])
//                            if (isValid(l)) {
//                                gl[nGlyphs] = l;
//                                nGlyphs += 1;
//                            }
//                    }
//                    break;
//                case 1:
//                    l = 0;
//                    for (long k = 0; k < dims[0]; k += down[0], l += down[0])
//                        if (isValid(l)) {
//                            gl[nGlyphs] = l;
//                            nGlyphs += 1;
//                        }
//                    break;
//            }
//        } else
        int maxNGlyphs = (int)Math.min(params.getSubsetParams().getSubsetSize(), inField.getNNodes());
        if (maxNGlyphs > 1000)
            maxNGlyphs = 1000;
        ByteLargeArray mask = new ByteLargeArray(inField.getNNodes());
        sampleMask(mask, maxNGlyphs);
        nGlyphs = 0;
        for (long i = 0; i < mask.length(); i++) 
            if (mask.getByte(i) != 0)
                nGlyphs += 1;
        glyphIn = new long[nGlyphs];
        int iGlyph = 0;
        for (long i = 0; i < mask.length(); i++) 
            if (mask.getByte(i) != 0) {
                glyphIn[iGlyph] = i;
                iGlyph += 1;
            }
                
        
//        }
    }
    
    private void dropToDefault(String format, String[] texts)
    {
        VisNow.get().userMessageSend(new UserMessage("", 
                "text glyphs", 
                "Incorrect text format",
                "Specified format is incorrect: " + format + "<br>" +
                "Dropping to default one: " + defaultTextFormat, Level.WARNING));
        for (int i = 0; i < texts.length; i++)
            texts[i] = String.format(defaultTextFormat, glyphDataArray.getFloatElement(glyphIn[i])[0]);
    }

    public void prepareGlyphs()
    {
        glyphDataArray = inField.getComponent(params.getComponent());
        if (glyphDataArray == null || glyphDataArray.getVectorLength() != 1 || nGlyphs < 1)
            return;
        String format = params.getFormat();
        if (outGroup != null)
            outGroup.detach();
        outGroup = null;
        String[] texts = new String[nGlyphs];
        if (null == glyphDataArray.getType()) {
            try {
                for (int i = 0; i < texts.length; i++)
                    texts[i] = String.format(format, glyphDataArray.getFloatElement(glyphIn[i])[0]);
            } catch (IllegalFormatException ex) { 
                dropToDefault(format,texts);
            }
        } else switch (glyphDataArray.getType()) {
            case FIELD_DATA_STRING:
                {
                    String[] sData = ((StringDataArray) glyphDataArray).getRawArray().getData();
                    if (sData == null)
                        return;
                    for (int i = 0; i < texts.length; i++)
                        texts[i] = sData[(int) glyphIn[i]];
                    break;
                }
            case FIELD_DATA_OBJECT:
                {
                    Object[] sData = ((ObjectDataArray) glyphDataArray).getRawArray().getData();
                    if (sData == null)
                        return;
                    for (int i = 0; i < texts.length; i++)
                        texts[i] = sData[(int) glyphIn[i]].toString();
                    break;
                }
            default:
                try {
                    for (int i = 0; i < texts.length; i++)
                        texts[i] = String.format(format, glyphDataArray.getFloatElement(glyphIn[i])[0]);
                } catch (IllegalFormatException ex) {
                    dropToDefault(format,texts);
                }   break;
        }
        if (fontParams.isThreeDimensional()) {
            glyphs = null;
            outGroup = new Texts3D(baseCoords, texts, fontParams);
            addNode(outGroup);
            setExtents(inField.getPreferredExtents());
        } else {
            Texts2D texts2D = new Texts2D(baseCoords, texts, fontParams);
            glyphs = texts2D.getGlyphs();
            geometryObj.getCurrentViewer().refresh();
        }
    }

    public void setParent(TextGlyphs parent)
    {
        this.parent = parent;
    }

    public void update(Field inField, Params params)
    {
        if (inField == null || params == null)
            return;
        this.inField = inField;
        this.params = params;
        if (defaultTextFormat == null)
            defaultTextFormat = params.getFormat();
        fontParams = params.getFontParams();
        if (localToWindow == null)
            localToWindow = getCurrentViewer().getLocToWin();
        if (getCurrentViewer() == null || localToWindow == null || fontParams == null)
            return;
        fontParams.createFontMetrics(localToWindow,
                                     getCurrentViewer().getWidth(),
                                     getCurrentViewer().getHeight());
        
        glyphDataArray = inField.getComponent(params.getComponent());
        if (glyphDataArray == null || (glyphDataArray.getVectorLength() != 3 && glyphDataArray.getVectorLength() != 1))
            return;
        if (glyphDataArray.getUserData() != null &&
                   glyphDataArray.getUserData().length > 1 &&
                   glyphDataArray.getUserData()[0].equalsIgnoreCase("map")) 
            createMapGlyphs();
        else {
            if (params.getChange() >= Params.COUNT_CHANGED) 
                prepareGlyphCount();
            if (nGlyphs < 1)
                return;
            if (params.getChange() >= Params.GLYPHS_CHANGED) {
                updateCoords();
                prepareGlyphs();
            }
        }
        params.setChange(0);
    }

    @Override
    public void setCurrentViewer(Display3DPanel panel)
    {
        this.myViewer = panel;
        outObj.setCurrentViewer(panel);

        for (GeometryObject child : geomChildren) {
            child.setCurrentViewer(panel);
        }
        update(inField, params);
    }

}
