/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.visnow.vn.lib.utils.field;

import java.util.ArrayList;
import org.visnow.jscic.TimeDataSchema;
import org.visnow.jscic.dataarrays.DataArrayType;
import static org.visnow.vn.system.swing.VNSwingUtils.currentTime;

/**
 *
 * @author Krzysztof S. Nowinski (know@icm.edu.pl), University of Warsaw ICM
 */
public class TimeDataChanged
{
    private static final boolean interpolableDataChanged(float[] times, float t0, float t1)
    {
        int n = times.length;
        return !(times.length == 1 ||                      // time independent data
                 t0 == t1 ||                               // time moments equal
                 t0 <= times[0]     && t1 <= times[0] ||   // both t0 and t1 before start time
                 t0 >= times[n - 1] && t1 >= times[n - 1]); // both t0 and t1 after end time
    }

    private static final  int nearest(float[] times, float t)
    {
        int n = times.length - 1;
        if (t <= times[0])
            return 0;
        if (t >= times[n])
            return n;
        int k = 0;
        for (int i = 1; i <= n; i++)
            if (t < times[i]) {
                k = i;
                break;
            }
        float u = (t - times[k - 1]) / (times[k] - times[k - 1]);
        return u <= .5 ? k - 1 : k;
    }

    /**
     * Checks if time data interpolation to two time moments gives different values
     * @param schema time data schema
     * @param t0     first (old) moment
     * @param t1     second (new) moment
     * @param isCategory category data are interpolated to the nearest neighbor
     * @return true if interpolated data will change
     */
    public static final boolean dataChanged(TimeDataSchema schema, float t0, float t1, boolean isCategory)
    {
        float[] times = schema.getTimesAsArray();
        if (times == null || times.length < 1)
            throw new IllegalArgumentException("Time data is empty");
        if (isCategory ||                                          // nearest neighbor interpolation
            schema.getType() == DataArrayType.FIELD_DATA_LOGIC ||  // data can remain unchanged
            schema.getType() == DataArrayType.FIELD_DATA_STRING || // even if time moments are different
            schema.getType() == DataArrayType.FIELD_DATA_OBJECT)
            return nearest(times, t0) == nearest(times, t1);
        else
            return interpolableDataChanged(times, t0, t1);
    }

    private TimeDataChanged()
    {
    }

    public static final void main(String[] args)
    {
        float[] moments = new float[] {0,1,4,9,16,25};
        ArrayList<Float> times = new ArrayList<>();
        for (float moment : moments)
            times.add(moment);
        TimeDataSchema schema = new TimeDataSchema(DataArrayType.FIELD_DATA_BYTE, times, 0);
        System.out.println("" + dataChanged(schema, -1, 0, false));
        System.out.println("" + dataChanged(schema, 1, 0, false));
        System.out.println("" + dataChanged(schema, 1, 2, false));
    }
}
