//</editor-fold>
package org.visnow.vn.lib.utils.SpecialDataArrays;

import org.visnow.jscic.dataarrays.DataArray;

/**
 *
 * @author know
 */
public interface AbstractCategoryData
{
    public CategoryDescription[] getItems();
    public int getNCategories();
    public int[] getValIndex();
    public DataArray getData();
}
