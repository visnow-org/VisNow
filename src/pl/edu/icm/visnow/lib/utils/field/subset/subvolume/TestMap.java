
package pl.edu.icm.visnow.lib.utils.field.subset.subvolume;

import java.util.LinkedHashMap;

/**
 *
 * @author know
 */


public class TestMap {
    
    public static void main(String[] args) {
        Runtime r = Runtime.getRuntime();
        long arr =  r.totalMemory()- r.freeMemory();
        LinkedHashMap<NewNode, NewNode>testMap = new LinkedHashMap();
        long t0 = System.currentTimeMillis();
        for (int i = 0; i < 20000000; i++) {
            long p0 = i % 10000000;
            long p1 = (i + 1) % 10000000;
            NewNode nn = new NewNode(p0, p1, 0);
            if (testMap.containsKey(nn))
                testMap.get(nn).setIndex(i);
            else
                testMap.put(nn, nn);
        }
        long t1 = System.currentTimeMillis();
        long used = r.totalMemory()- r.freeMemory() - arr;
        System.out.println("mem " + used/1000000. + " time " + (t1 - t0) / 1000.);
        Object[] res = testMap.values().toArray();
        for (int i = 0; i < 10; i++)
            System.out.println("" + ((NewNode)res[i]).getIndex());
    }
    
}
