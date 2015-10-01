/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pl.edu.icm.visnow.lib.utils.expressions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.math3.util.FastMath;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import pl.edu.icm.jlargearrays.ComplexFloatLargeArray;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;
import pl.edu.icm.jlargearrays.DoubleLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayArithmetics;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.utils.FloatingPointUtils;

/**
 *
 * @author Piotr Wendykier (p.wendykier@icm.edu.pl)
 */
@RunWith(value = Parameterized.class)
public class ArrayExpressionParserTest
{

    private static final float DELTA_F = 1E-4f;
    private static final double DELTA_D = 1E-13;
    private static final int N = 10;
    private static final float FLOAT_VAL = 0.5f;
    private static final double DOUBLE_VAL = 0.5;
    private static final float[] COMPLEX_VAL = new float[]{0.5f, 0.7f};
    private static final float[] VEC_FLOAT_VAL = new float[]{0.5f, 0.6f, 0.7f};
    private static final double[] VEC_DOUBLE_VAL = new double[]{0.5, 0.6, 0.7};
    private static final float[][] VEC_COMPLEX_VAL = new float[][]{{0.5f, 0.6f}, {0.7f, 0.8f}, {0.9f, 0.1f}};
    private final DataArray[] data;

    @Parameterized.Parameters
    public static Collection<Object[]> getParameters()
    {

        //scalar constant
        DataArray scalarConstantFloat = DataArray.createConstant(DataArrayType.FIELD_DATA_FLOAT, N, FLOAT_VAL);
        DataArray scalarConstantDouble = DataArray.createConstant(DataArrayType.FIELD_DATA_DOUBLE, N, DOUBLE_VAL);
        DataArray scalarConstantComplex = DataArray.createConstant(DataArrayType.FIELD_DATA_COMPLEX, N, COMPLEX_VAL);

        //scalar
        LargeArray laFloat = new FloatLargeArray(N, false);
        LargeArray laDouble = new DoubleLargeArray(N, false);
        ComplexFloatLargeArray laComplex = new ComplexFloatLargeArray(N, false);
        for (int i = 0; i < N; i++) {
            laFloat.setFloat(i, FLOAT_VAL);
            laDouble.setDouble(i, DOUBLE_VAL);
            laComplex.setComplexFloat(i, COMPLEX_VAL);
        }
        DataArray scalarFloat = DataArray.create(laFloat, 1, "float");
        DataArray scalarDouble = DataArray.create(laDouble, 1, "double");
        DataArray scalarComplex = DataArray.create(laComplex, 1, "complex");

        //scalar constant time data
        ArrayList<Float> timeSeries = new ArrayList<>(2);
        timeSeries.add(0.0f);
        timeSeries.add(1.0f);
        ArrayList<LargeArray> scalarConstantDataSeriesFloat = new ArrayList<>(2);
        scalarConstantDataSeriesFloat.add(scalarConstantFloat.getRawFloatArray());
        scalarConstantDataSeriesFloat.add(scalarConstantFloat.getRawFloatArray());
        TimeData constTdFloat = new TimeData(timeSeries, scalarConstantDataSeriesFloat, timeSeries.get(0));
        DataArray scalarConstantTimeDataFloat = DataArray.create(constTdFloat, 1, "data array");
        ArrayList<LargeArray> scalarConstantDataSeriesDouble = new ArrayList<>(2);
        scalarConstantDataSeriesDouble.add(scalarConstantDouble.getRawDoubleArray());
        scalarConstantDataSeriesDouble.add(scalarConstantDouble.getRawDoubleArray());
        TimeData constTdDouble = new TimeData(timeSeries, scalarConstantDataSeriesDouble, timeSeries.get(0));
        DataArray scalarConstantTimeDataDouble = DataArray.create(constTdDouble, 1, "data array");
        ArrayList<LargeArray> scalarConstantDataSeriesComplex = new ArrayList<>(2);
        scalarConstantDataSeriesComplex.add((LargeArray) scalarConstantComplex.getRawArray().clone());
        scalarConstantDataSeriesComplex.add((LargeArray) scalarConstantComplex.getRawArray().clone());
        TimeData constTdComplex = new TimeData(timeSeries, scalarConstantDataSeriesComplex, timeSeries.get(0));
        DataArray scalarConstantTimeDataComplex = DataArray.create(constTdComplex, 1, "data array");

        //scalar time data
        ArrayList<LargeArray> scalarDataSeriesFloat = new ArrayList<>(2);
        scalarDataSeriesFloat.add(scalarFloat.getRawFloatArray());
        scalarDataSeriesFloat.add(scalarFloat.getRawFloatArray());
        TimeData tdFloat = new TimeData(timeSeries, scalarDataSeriesFloat, timeSeries.get(0));
        DataArray scalarTimeDataFloat = DataArray.create(tdFloat, 1, "data array");
        ArrayList<LargeArray> scalarDataSeriesDouble = new ArrayList<>(2);
        scalarDataSeriesDouble.add(scalarDouble.getRawDoubleArray());
        scalarDataSeriesDouble.add(scalarDouble.getRawDoubleArray());
        TimeData tdDouble = new TimeData(timeSeries, scalarDataSeriesDouble, timeSeries.get(0));
        DataArray scalarTimeDataDouble = DataArray.create(tdDouble, 1, "data array");
        ArrayList<LargeArray> scalarDataSeriesComplex = new ArrayList<>(2);
        scalarDataSeriesComplex.add((LargeArray) scalarComplex.getRawArray().clone());
        scalarDataSeriesComplex.add((LargeArray) scalarComplex.getRawArray().clone());
        TimeData tdComplex = new TimeData(timeSeries, scalarDataSeriesComplex, timeSeries.get(0));
        DataArray scalarTimeDataComplex = DataArray.create(tdComplex, 1, "data array");

        //vector
        laFloat = new FloatLargeArray(3 * N, false);
        laDouble = new DoubleLargeArray(3 * N, false);
        laComplex = new ComplexFloatLargeArray(3 * N, false);
        for (int i = 0; i < N; i++) {
            for (int v = 0; v < 3; v++) {
                laFloat.setFloat(i * 3 + v, VEC_FLOAT_VAL[v]);
                laDouble.setDouble(i * 3 + v, VEC_DOUBLE_VAL[v]);
                laComplex.setComplexFloat(i * 3 + v, VEC_COMPLEX_VAL[v]);
            }
        }
        DataArray vectorFloat = DataArray.create(laFloat, 3, "float");
        DataArray vectorDouble = DataArray.create(laDouble, 3, "double");
        DataArray vectorComplex = DataArray.create(laComplex, 3, "complex");

        //vector time data
        ArrayList<LargeArray> vectorDataSeriesFloat = new ArrayList<>(2);
        vectorDataSeriesFloat.add(vectorFloat.getRawFloatArray());
        vectorDataSeriesFloat.add(vectorFloat.getRawFloatArray());
        TimeData vecTdFloat = new TimeData(timeSeries, vectorDataSeriesFloat, timeSeries.get(0));
        DataArray vectorTimeDataFloat = DataArray.create(vecTdFloat, 3, "data array");
        ArrayList<LargeArray> vectorDataSeriesDouble = new ArrayList<>(2);
        vectorDataSeriesDouble.add(vectorDouble.getRawDoubleArray());
        vectorDataSeriesDouble.add(vectorDouble.getRawDoubleArray());
        TimeData vecTdDouble = new TimeData(timeSeries, vectorDataSeriesDouble, timeSeries.get(0));
        DataArray vectorTimeDataDouble = DataArray.create(vecTdDouble, 3, "data array");
        ArrayList<LargeArray> vectorDataSeriesComplex = new ArrayList<>(2);
        vectorDataSeriesComplex.add((LargeArray) vectorComplex.getRawArray().clone());
        vectorDataSeriesComplex.add((LargeArray) vectorComplex.getRawArray().clone());
        TimeData vecTdComplex = new TimeData(timeSeries, vectorDataSeriesComplex, timeSeries.get(0));
        DataArray vectorTimeDataComplex = DataArray.create(vecTdComplex, 3, "data array");

        final DataArray[] inputs = new DataArray[]{scalarConstantFloat, scalarConstantDouble, scalarConstantComplex, scalarFloat, scalarDouble, scalarComplex,
                                                   scalarConstantTimeDataFloat, scalarConstantTimeDataDouble, scalarConstantTimeDataComplex, scalarTimeDataFloat, scalarTimeDataDouble, scalarTimeDataComplex,
                                                   vectorFloat, vectorDouble, vectorComplex, vectorTimeDataFloat, vectorTimeDataDouble, vectorTimeDataComplex};

        final ArrayList<Object[]> parameters = new ArrayList<>();
        for (int i = 0; i < inputs.length; i++) {
            parameters.add(new Object[]{inputs, 1});
            parameters.add(new Object[]{inputs, 7});
        }
        return parameters;
    }

    public ArrayExpressionParserTest(DataArray[] inputs, int nthreads)
    {
        data = inputs;
        ConcurrencyUtils.setNumberOfThreads(nthreads);
        if (nthreads > 1) {
            ConcurrencyUtils.setConcurrentThreshold(1);
        }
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

    private double processNaNs(double x)
    {
        return FloatingPointUtils.processNaNs(x, FloatingPointUtils.defaultNanAction, FloatingPointUtils.defaultInfinityAction);
    }

    private float[] processNaNs(float[] x)
    {
        float[] res = new float[x.length];
        for (int i = 0; i < x.length; i++) {
            res[i] = FloatingPointUtils.processNaNs(x[i], FloatingPointUtils.defaultNanAction, FloatingPointUtils.defaultInfinityAction);
        }
        return res;
    }

    private float processNaNs(float x)
    {
        return FloatingPointUtils.processNaNs(x, FloatingPointUtils.defaultNanAction, FloatingPointUtils.defaultInfinityAction);
    }

    @Test
    public void testSUM()
    {
        String expr = "a+b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_DOUBLE) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) + bb.getDouble(k * veclen_b + v % veclen_b), cc.getDouble(k * veclen + v), DELTA_D);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(LargeArrayArithmetics.complexAdd(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getFloat(k * veclen_a + v % veclen_a) + bb.getFloat(k * veclen_b + v % veclen_b), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(LargeArrayArithmetics.complexAdd(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testDIFF()
    {
        String expr = "a-b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_DOUBLE) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) - bb.getDouble(k * veclen_b + v % veclen_b), cc.getDouble(k * veclen + v), DELTA_D);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(LargeArrayArithmetics.complexDiff(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getFloat(k * veclen_a + v % veclen_a) - bb.getFloat(k * veclen_b + v % veclen_b), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(LargeArrayArithmetics.complexDiff(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testMULT()
    {
        String expr = "a*b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(veclen_a == veclen_b ? 1 : FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_DOUBLE) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        if (veclen_a == veclen_b) {
                            for (int k = 0; k < N; k++) {
                                double dot = 0;
                                for (int v = 0; v < veclen_a; v++) {
                                    dot += aa.getDouble(k * veclen_a + v) * bb.getDouble(k * veclen_b + v);
                                }
                                assertEquals(processNaNs(dot), cc.getDouble(k), DELTA_D);
                            }
                        } else {
                            for (int k = 0; k < N; k++) {
                                for (int v = 0; v < veclen; v++) {
                                    assertEquals(processNaNs(aa.getDouble(k * veclen_a + v % veclen_a) * bb.getDouble(k * veclen_b + v % veclen_b)), cc.getDouble(k * veclen + v), DELTA_D);
                                }
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        if (veclen_a == veclen_b) {
                            for (int k = 0; k < N; k++) {
                                float[] dot = new float[2];
                                for (int v = 0; v < veclen_a; v++) {
                                    dot = LargeArrayArithmetics.complexAdd(dot, LargeArrayArithmetics.complexMult(aa.getComplexFloat(k * veclen_a + v), bb.getComplexFloat(k * veclen_b + v)));
                                }
                                assertArrayEquals(processNaNs(dot), cc.getComplexFloat(k), DELTA_F);
                            }
                        } else {
                            for (int k = 0; k < N; k++) {
                                for (int v = 0; v < veclen; v++) {
                                    assertArrayEquals(processNaNs(LargeArrayArithmetics.complexMult(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b))), cc.getComplexFloat(k * veclen + v), DELTA_F);
                                }
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(veclen_a == veclen_b ? 1 : FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        if (veclen_a == veclen_b) {
                            for (int k = 0; k < N; k++) {
                                float dot = 0;
                                for (int v = 0; v < veclen_a; v++) {
                                    dot += aa.getFloat(k * veclen_a + v) * bb.getFloat(k * veclen_b + v);
                                }
                                assertEquals(processNaNs(dot), cc.getFloat(k), DELTA_F);
                            }
                        } else {
                            for (int k = 0; k < N; k++) {
                                for (int v = 0; v < veclen; v++) {
                                    assertEquals(processNaNs(aa.getFloat(k * veclen_a + v % veclen_a) * bb.getFloat(k * veclen_b + v % veclen_b)), cc.getFloat(k * veclen + v), DELTA_F);
                                }
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        if (veclen_a == veclen_b) {
                            for (int k = 0; k < N; k++) {
                                float[] dot = new float[2];
                                for (int v = 0; v < veclen_a; v++) {
                                    dot = LargeArrayArithmetics.complexAdd(dot, LargeArrayArithmetics.complexMult(aa.getComplexFloat(k * veclen_a + v), bb.getComplexFloat(k * veclen_b + v)));
                                }
                                assertArrayEquals(processNaNs(dot), cc.getComplexFloat(k), DELTA_F);
                            }
                        } else {
                            for (int k = 0; k < N; k++) {
                                for (int v = 0; v < veclen; v++) {
                                    assertArrayEquals(processNaNs(LargeArrayArithmetics.complexMult(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b))), cc.getComplexFloat(k * veclen + v), DELTA_F);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testDIV()
    {
        String expr = "a/b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_DOUBLE) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(processNaNs(aa.getDouble(k * veclen_a + v % veclen_a) / bb.getDouble(k * veclen_b + v % veclen_b)), cc.getDouble(k * veclen + v), DELTA_D);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(processNaNs(LargeArrayArithmetics.complexDiv(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b))), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(processNaNs(aa.getFloat(k * veclen_a + v % veclen_a) / bb.getFloat(k * veclen_b + v % veclen_b)), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(processNaNs(LargeArrayArithmetics.complexDiv(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b))), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testPOW()
    {
        String expr = "a^b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_DOUBLE) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(processNaNs(FastMath.pow(aa.getDouble(k * veclen_a + v % veclen_a), bb.getDouble(k * veclen_b + v % veclen_b))), cc.getDouble(k * veclen + v), DELTA_D);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(processNaNs(LargeArrayArithmetics.complexPow(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b))), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(processNaNs(FastMath.pow(aa.getFloat(k * veclen_a + v % veclen_a), bb.getFloat(k * veclen_b + v % veclen_b))), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        ComplexFloatLargeArray cc = (ComplexFloatLargeArray) td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertArrayEquals(processNaNs(LargeArrayArithmetics.complexPow(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b))), cc.getComplexFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testGT()
    {
        String expr = "a>b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            if (a.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                continue;
            }
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                if (b.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                    continue;
                }
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                TimeData td_a = a.getTimeData().convertToDouble();
                TimeData td_b = b.getTimeData().convertToDouble();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) > bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_D);
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                td_a = a.getTimeData().convertToFloat();
                td_b = b.getTimeData().convertToFloat();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) > bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_F);
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testLT()
    {
        String expr = "a<b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            if (a.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                continue;
            }
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                if (b.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                    continue;
                }
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                TimeData td_a = a.getTimeData().convertToDouble();
                TimeData td_b = b.getTimeData().convertToDouble();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) < bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_D);
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                td_a = a.getTimeData().convertToFloat();
                td_b = b.getTimeData().convertToFloat();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) < bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_F);
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testGET()
    {
        String expr = "a>=b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            if (a.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                continue;
            }
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                if (b.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                    continue;
                }
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                TimeData td_a = a.getTimeData().convertToDouble();
                TimeData td_b = b.getTimeData().convertToDouble();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) >= bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_D);
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                td_a = a.getTimeData().convertToFloat();
                td_b = b.getTimeData().convertToFloat();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) >= bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_F);
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testLET()
    {
        String expr = "a<=b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            if (a.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                continue;
            }
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                if (b.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
                    continue;
                }
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                TimeData td_a = a.getTimeData().convertToDouble();
                TimeData td_b = b.getTimeData().convertToDouble();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) <= bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_D);
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                td_a = a.getTimeData().convertToFloat();
                td_b = b.getTimeData().convertToFloat();
                for (Float time : timeSeries) {
                    LargeArray aa = td_a.getValue(time);
                    LargeArray bb = td_b.getValue(time);
                    LargeArray cc = td.getValue(time);
                    for (int k = 0; k < N; k++) {
                        for (int v = 0; v < veclen; v++) {
                            assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) <= bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_F);
                        }
                    }
                }
            }
        }
    }

    private static double compareComplex(float[] z1, float[] z2)
    {
        if (z1[0] == z2[0] && z1[1] == z2[1]) return 1.0;
        return 0.0;
    }

    @Test
    public void testEQ()
    {
        String expr = "a==b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (a.getType() != DataArrayType.FIELD_DATA_COMPLEX && b.getType() != DataArrayType.FIELD_DATA_COMPLEX) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) == bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_D);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(compareComplex(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (a.getType() != DataArrayType.FIELD_DATA_COMPLEX && b.getType() != DataArrayType.FIELD_DATA_COMPLEX) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getFloat(k * veclen_a + v % veclen_a) == bb.getFloat(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(compareComplex(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void testNEQ()
    {
        String expr = "a!=b";
        ArrayExpressionParser parser;
        Map<String, DataArray> vars = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            DataArray a = data[i];
            int veclen_a = a.getVectorLength();
            vars.put("a", a.name("a"));
            for (int j = 0; j < data.length; j++) {
                DataArray b = data[j];
                int veclen_b = b.getVectorLength();
                vars.put("b", b.name("b"));
                //double precision
                parser = new ArrayExpressionParser(N, true, vars);
                DataArray da = parser.evaluateExpr(expr);
                int veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_DOUBLE);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                ArrayList<Float> timeSeries = da.getTimeSeries();
                TimeData td = da.getTimeData();
                if (a.getType() != DataArrayType.FIELD_DATA_COMPLEX && b.getType() != DataArrayType.FIELD_DATA_COMPLEX) {
                    TimeData td_a = a.getTimeData().convertToDouble();
                    TimeData td_b = b.getTimeData().convertToDouble();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getDouble(k * veclen_a + v % veclen_a) != bb.getDouble(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getDouble(k * veclen + v), DELTA_D);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(1.0 - compareComplex(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
                //single precision
                parser = new ArrayExpressionParser(N, false, vars);
                da = parser.evaluateExpr(expr);
                veclen = da.getVectorLength();
                assertEquals(FastMath.max(veclen_a, veclen_b), veclen);
                assertTrue(da.getType() == DataArrayType.FIELD_DATA_FLOAT || da.getType() == DataArrayType.FIELD_DATA_COMPLEX);
                assertEquals(FastMath.max(a.getNFrames(), b.getNFrames()), da.getNFrames());
                timeSeries = da.getTimeSeries();
                td = da.getTimeData();
                if (a.getType() != DataArrayType.FIELD_DATA_COMPLEX && b.getType() != DataArrayType.FIELD_DATA_COMPLEX) {
                    TimeData td_a = a.getTimeData().convertToFloat();
                    TimeData td_b = b.getTimeData().convertToFloat();
                    for (Float time : timeSeries) {
                        LargeArray aa = td_a.getValue(time);
                        LargeArray bb = td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(aa.getFloat(k * veclen_a + v % veclen_a) != bb.getFloat(k * veclen_b + v % veclen_b) ? 1.0 : 0.0, cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                } else {
                    TimeData td_a = a.getTimeData().convertToComplex();
                    TimeData td_b = b.getTimeData().convertToComplex();
                    for (Float time : timeSeries) {
                        ComplexFloatLargeArray aa = (ComplexFloatLargeArray) td_a.getValue(time);
                        ComplexFloatLargeArray bb = (ComplexFloatLargeArray) td_b.getValue(time);
                        LargeArray cc = td.getValue(time);
                        for (int k = 0; k < N; k++) {
                            for (int v = 0; v < veclen; v++) {
                                assertEquals(1.0 - compareComplex(aa.getComplexFloat(k * veclen_a + v % veclen_a), bb.getComplexFloat(k * veclen_b + v % veclen_b)), cc.getFloat(k * veclen + v), DELTA_F);
                            }
                        }
                    }
                }
            }
        }
    }
}
