//</editor-fold>
package org.visnow.vn.geometries.objects.ColorLegends;

import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.parameters.ColormapLegendParameters;

/**
 *
 * @author know
 */
public abstract class Legend extends Geometry2D
{
    public static final int EAST = 3;
    public static final int NONE = 0;
    public static final int NORTH = 1;
    public static final int SOUTH = 2;
    public static final int WEST = 4;


    protected ColormapLegendParameters params;

    public ColormapLegendParameters getParams()
    {
        return params;
    }

    public void setParams(ColormapLegendParameters params)
    {
        this.params = params;
    }
}
