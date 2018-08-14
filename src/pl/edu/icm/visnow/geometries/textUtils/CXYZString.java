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

package pl.edu.icm.visnow.geometries.textUtils;

import java.awt.*;
import javax.media.j3d.J3DGraphics2D;
import pl.edu.icm.visnow.geometries.parameters.FontParams;
import static pl.edu.icm.visnow.geometries.textUtils.TextGlyph2DParams.Decoration.*;
import pl.edu.icm.visnow.geometries.textUtils.TextGlyph2DParams.Position;
import static pl.edu.icm.visnow.geometries.textUtils.TextGlyph2DParams.Position.RADIAL;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class CXYZString
{

    protected String[] text;
    protected int fontSize = 12;
    protected Font font = new Font("Dialog", Font.PLAIN, fontSize);
    protected float[] coords = new float[3];
    protected float[] sCoords = new float[3];
    protected float relativeHeight = .01f;

    /**
     * Creates a new instance of CXYZString
     */
    public CXYZString(String[] s, Color c, float[] coords, Font font, float relativeHeight)
    {
        this.coords = coords;
        this.font = font;
        this.relativeHeight = relativeHeight;
        this.text = s;
    }

    public CXYZString(String[] s, float[] coords, FontParams params)
    {
        this(s, params.getColor(), coords, params.getFont2D(), params.getSize());
    }

    public void update(pl.edu.icm.visnow.geometries.utils.transform.LocalToWindow ltw)
    {
        if (ltw == null)
            return;
        float depth = ltw.transformPt(coords, sCoords);
        sCoords[2] = 1 -Math.max(0, depth);
//        System.out.printf("%6.3f%n", depth);
    }

    @Override
    public String toString()
    {
        StringBuilder b = new StringBuilder();
        if (text.length > 1) b.append("[");
        for (int i = 0; i < text.length; i++) 
            b.append(text[i] + (i < text.length - 1 ? "," : text.length < 2 ? "" : "]" ));
        return text + " at(" + sCoords[0] + "," + sCoords[1] + ")";
    }

    public String[] getString()
    {
        return text;
    }

    public float[] getSCoords()
    {
        return sCoords;
    }

    /**
     *
     * @param vGraphics
     */
    public void draw(J3DGraphics2D vGraphics, int w, int h, TextGlyph2DParams params, Font ft, FontMetrics fm, int width, int height)
    {
        if (text == null || text.length == 0)
            return;
        String[][]texts = new String[text.length][];
        int effectiveTextsLength = 0;
        for (int i = 0; i < texts.length; i++) {
            texts[i] = text[i].split("_;_");
            for (int j = 0; j < texts[i].length; j++) 
                if (!texts[i][j].isEmpty())
                    effectiveTextsLength += 1;
        }
        String[] effectiveTexts = new String[effectiveTextsLength];
        for (int i = 0, k = 0; i < texts.length; i++)
            for (int j = 0; j < texts[i].length; j++)
                if (!texts[i][j].isEmpty()) {
                    effectiveTexts[k] = texts[i][j];
                    k += 1;
                }
        float depth = 1 - sCoords[2] / 2;
        if (depth <= .01)
            return;
        int textW = 0;
        for (int i = 0; i < effectiveTexts.length; i++) {
            int k = fm.stringWidth(effectiveTexts[i]);
            if (k > textW)
                textW = k;
        }
        textW += 8;
        int textH = effectiveTexts.length * (ft.getSize() + 1) + 8;
        float[] fc = new float[3];
        float[] bc = new float[3];
        params.getFgColor().getRGBColorComponents(fc);
        params.getBgColor().getRGBColorComponents(bc);
        int anchorX = (int)sCoords[0], anchorY = (int)sCoords[1];
        int glyphX, glyphY;
        int stemEndX, stemEndY;
        float shift = params.getShift();
        Position effectivePosition = params.getPosition();
        if (params.getPosition() == RADIAL) {
            effectivePosition = Position.getPosition(anchorX - width / 2,  height / 2 - anchorY);
            stemEndX = (int)(width  / 2 + (anchorX - width / 2) *  (1. + shift / 10));
            stemEndY = height - (int)(height / 2 - (anchorY - height / 2) * (1. + shift / 10));
        }
        else {
            stemEndX = (int)(anchorX + effectivePosition.getxShift() * shift * ft.getSize());
            stemEndY = (int)(anchorY - effectivePosition.getyShift() * shift * ft.getSize());
        }
        glyphX = stemEndX;
        glyphY = stemEndY + textH / 2;
        switch (effectivePosition) {
        case NW:
        case W:
        case SW:
            glyphX -= textW;
            break;
        case N:
        case S:
            glyphX -= textW / 2;
            break;
        default:
        }
        switch (effectivePosition) {
        case SE:
        case S:
        case SW:
            glyphY += textH / 2;
            break;
        case NE:
        case N:
        case NW:
            glyphY -= textH / 2;
            break;
        }
        vGraphics.setColor(new Color(bc[0], bc[1], bc[2], params.getOpacity()));
        vGraphics.fillRect(glyphX, glyphY - textH, textW, textH);
        vGraphics.setColor(new Color(depth * fc[0] + (1 - depth) * bc[0], 
                                     depth * fc[1] + (1 - depth) * bc[1], 
                                     depth * fc[2] + (1 - depth) * bc[2]));
        switch (params.getDecoration()) {
        case FRAME:
            vGraphics.drawRect(glyphX, glyphY - textH, textW, textH);
            break;
        case BASELINE:
            vGraphics.drawLine(glyphX, glyphY, glyphX + textW, glyphY);
            break;
        case EDGE:
            vGraphics.drawLine(glyphX, glyphY, glyphX + textW, glyphY);
            vGraphics.drawLine(glyphX, glyphY, glyphX,         glyphY - textH);
            break;
        default:
        }
        vGraphics.drawLine(anchorX, anchorY, stemEndX, stemEndY);
        
        for (int i = 0; i < effectiveTexts.length; i++) 
            vGraphics.drawString(effectiveTexts[i], glyphX + 4, glyphY - 4);
    }
    
}
