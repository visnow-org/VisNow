/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pl.edu.icm.visnow.lib.utils.expressions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import static org.apache.commons.math3.util.FastMath.log;
import static org.apache.commons.math3.util.FastMath.pow;
import static org.apache.commons.math3.util.FastMath.random;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayType;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;

/**
 *
 * @author Piotr Wendykier (p.wendykier@icm.edu.pl)
 */
public class ArrayExpressionParserTest
{

    private static final double DELTA_D = pow(2, -14);
    private static final float DELTA_F = (float)pow(2, -6);

    
    public ArrayExpressionParserTest()
    {
    }

    @BeforeClass
    public static void setUpClass()
    {
    }

    @AfterClass
    public static void tearDownClass()
    {
    }

    @Before
    public void setUp()
    {
    }

    @After
    public void tearDown()
    {
    }

    /**
     * Test of evaluateExpr method, of class ArrayExpressionParser.
     */
    @Test
    public void testEvaluateExpr()
    {
        //veclen = 1
        int N = 100;
        double[] a = new double[N];
        double[] b = new double[N];
        double[] c = new double[N];
        double[] resd = new double[N];
        float[] resf = new float[N];
        for (int i = 0; i < N; i++) {
            a[i] = random();
            b[i] = random();
            c[i] = random();
            resd[i] = -2 * log(c[i]) - (a[i] - (pow(b[i], -2)));
            resf[i] = (float)resd[i];
        }

        Map<String, DataArray> vars = new HashMap<>();
        vars.put("a", DataArray.create(a, 1, "a"));
        vars.put("b", DataArray.create(b, 1, "b"));
        vars.put("c", DataArray.create(c, 1, "c"));
        String expr = "-2*log(c)-(a-(b^-2))";

        ArrayExpressionParser parser = new ArrayExpressionParser(N, true, vars);
        DataArray da = parser.evaluateExpr(expr);
        assertEquals(DataArrayType.FIELD_DATA_DOUBLE, da.getType());
        double[] res2 = (double[]) da.getRawArray().getData();
        Assert.assertArrayEquals(resd, res2, DELTA_D);
        
        //veclen = 2
        vars.clear();
        vars.put("a", DataArray.create(a, 2, "a"));
        vars.put("b", DataArray.create(b, 2, "b"));
        vars.put("c", DataArray.create(c, 2, "c"));
        parser = new ArrayExpressionParser(N/2, false, vars);
        da = parser.evaluateExpr(expr);
        assertEquals(2, da.getVectorLength());
        assertEquals(DataArrayType.FIELD_DATA_FLOAT, da.getType());
        float[] res3 = (float[]) da.getRawArray().getData();
        Assert.assertArrayEquals(resf, res3, DELTA_F);
        
        //time steps > 1
        
        ArrayList<Float> timeSeries1 = new ArrayList<>(2);
        timeSeries1.add(0.0f);
        timeSeries1.add(1.0f);
        ArrayList<LargeArray> dataSeries1 = new ArrayList<>(2);
        dataSeries1.add(LargeArrayUtils.generateRandom(LargeArrayType.DOUBLE, N));
        dataSeries1.add(LargeArrayUtils.generateRandom(LargeArrayType.DOUBLE, N));
        TimeData td1 = new TimeData(timeSeries1, dataSeries1, timeSeries1.get(0));
        DataArray da1 = DataArray.create(td1, 1, "da1");

        ArrayList<Float> timeSeries2 = new ArrayList<>(2);
        timeSeries2.add(1.0f);
        timeSeries2.add(2.0f);
        ArrayList<LargeArray> dataSeries2 = new ArrayList<>(2);
        dataSeries2.add(LargeArrayUtils.generateRandom(LargeArrayType.INT, 2 * N));
        dataSeries2.add(LargeArrayUtils.generateRandom(LargeArrayType.INT, 2 * N));
        TimeData td2 = new TimeData(timeSeries2, dataSeries2, timeSeries2.get(0));
        DataArray da2 = DataArray.create(td2, 2, "da2");

        vars.clear();
        vars.put("a", da1);
        vars.put("b", da2);
        parser = new ArrayExpressionParser(N, false, vars);
        expr = "a+b";
        da = parser.evaluateExpr(expr);
        assertEquals(2, da.getVectorLength());
        assertEquals(DataArrayType.FIELD_DATA_FLOAT, da.getType());
        assertEquals(3, da.getNFrames());
        
        ArrayList<Float> timeSeries = da.getTimeSeries();
        TimeData td = da.getTimeData();
        td1 = td1.convertToFloat();
        td2 = td2.convertToFloat();
        for (Float time : timeSeries) {
            LargeArray aa = td1.getValue(time);
            LargeArray bb = td2.getValue(time);
            LargeArray cc = td.getValue(time);
            for (int i = 0; i < N; i++) {
                for (int v = 0; v < 2; v++) {
                    assertEquals(aa.getFloat(i) + bb.getFloat(i * 2 + v), cc.getFloat(i * 2 + v), DELTA_F);
                }
            }
        }
        
    }

}
