//</editor-fold>
package org.visnow.vn.geometries.objects.ColorLegends;

import java.awt.Font;
import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.parameters.LegendParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 *
 * @author know
 */
public abstract class Legend extends Geometry2D
{
    protected int fontSize;
    protected Font font;
    protected Font titleFont;
    protected String   title;
    protected LegendParams params;

    public LegendParams getParams()
    {
        return params;
    }

    public void setParams(LegendParams params)
    {
        this.params = params;
    }

    @Override
    public void draw2D(J3DGraphics2D g, LocalToWindow ltw, int windowWidth, int windowHeight)
    {
        fontSize = (params.getFontSize() * windowHeight) / 1000;
        int titleFontSize = (int) (1.25 * fontSize);
        font = new java.awt.Font("Dialog", 0, fontSize);
        titleFont = new java.awt.Font("Dialog", 0, titleFontSize);
    }
}
