//</editor-fold>
package org.visnow.vn.geometries.objects.ColorLegends;

import org.jogamp.java3d.J3DGraphics2D;
import org.visnow.vn.geometries.objects.Geometry2D;
import org.visnow.vn.geometries.parameters.DataMappingParams;
import org.visnow.vn.geometries.parameters.LegendParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;

/**
 * Displays data mapping legend of a data mapped object as a Graphics2D object in the vieweer3D window
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */

public class Legend extends Geometry2D
{
    protected final DataMappingParams dataMappingParams;
    protected final LegendParams params;
    protected float[] thrTable = null;

    /**
     * creates new legend
     * @param dataMappingParams parameters of data mapping of the current object
     */
    public Legend(DataMappingParams dataMappingParams)
    {
        this.dataMappingParams = dataMappingParams;
        params = dataMappingParams.getColormapLegendParameters();
    }

    /**
     * For a discrete set of values (for isolines and multi-isosurfaces allows for discrete data legend (lines instead of rectangle)
     * @param thrTable Array of discrete data values (e.g. isolines thresholds)
     */
    public void setThrTable(float[] thrTable)
    {
        this.thrTable = thrTable;
    }

    @Override
    public void draw2D(J3DGraphics2D vGraphics, LocalToWindow ltw, int w, int h)
    {
        if (params.getPosition() != LegendParams.Position.NONE && params.isEnabled()) {
            if (dataMappingParams.isCategoryMapped())
                CategoryLegend.draw(vGraphics, w, h, dataMappingParams);
            else if (dataMappingParams.getColorMode() == DataMappingParams.COLORMAPPED &&
                     dataMappingParams.getColorMapModification() == DataMappingParams.NO_MAP_MODIFICATION)
                ColormapLegend.draw(vGraphics, dataMappingParams, thrTable, name, w, h);
            // further types of legend (blended data, textures etc.) can be inserted here
        }
    }
}
