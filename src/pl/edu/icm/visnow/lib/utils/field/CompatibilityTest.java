package pl.edu.icm.visnow.lib.utils.field;

import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.FloatDataArray;
import pl.edu.icm.jscic.dataarrays.IntDataArray;
import pl.edu.icm.jscic.dataarrays.StringDataArray;
import static pl.edu.icm.visnow.lib.utils.field.DataArrayCompatCrt.*;

/**
 *
 * @author know
 */


public class CompatibilityTest
{
    public static void main(String[]  args)
    {
        DataArray[] da = new DataArray[] {
            new FloatDataArray(10000, 1),
            new FloatDataArray(10000, 1),
            new FloatDataArray(10000, 2),
            new IntDataArray(10000, 2),
            new IntDataArray(1000, 2),
            new StringDataArray(10000, 2),
            new StringDataArray(10000, 1)};

        for (int i = 0; i < 10; i++)
            da[0].addRawArray(new FloatLargeArray(10000), i);
        for (int i = 0; i < 5; i++)
            da[0].addRawArray(new FloatLargeArray(10000), i);

        DataArrayCompatCrt[][] criteria = new DataArrayCompatCrt[][]
           {{BOTH_NUMERIC, VECLEN_EQUAL, SIZE_EQUAL},
            {TYPE_EQUAL, VECLEN_EQUAL, SIZE_EQUAL},
            {BOTH_NUMERIC, SIZE_EQUAL},
            {TYPE_EQUAL, VECLEN_EQUAL},
            {TYPE_EQUAL, SAME_TIMESTEPS}};
        for (DataArrayCompatCrt[] cr : criteria) {
            System.out.println("");
            for (DataArray da1 : da) {
                for (DataArray da2 : da)
                    System.out.printf("%5b ", compatible(da1, da2, cr));
                System.out.println("");
            }
        }
    }
}
