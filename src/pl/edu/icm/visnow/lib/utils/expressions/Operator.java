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

package pl.edu.icm.visnow.lib.utils.expressions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.function.BiPredicate;
import org.apache.commons.math3.util.FastMath;
import pl.edu.icm.jlargearrays.ComplexFloatLargeArray;
import pl.edu.icm.jlargearrays.ConcurrencyUtils;
import pl.edu.icm.jlargearrays.DoubleLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.LargeArrayType;
import pl.edu.icm.jlargearrays.LargeArrayUtils;
import pl.edu.icm.jscic.TimeData;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import pl.edu.icm.jscic.utils.DataArrayArithmetics;
import pl.edu.icm.jscic.utils.DataArrayStatistics;
import pl.edu.icm.jscic.utils.UnitUtils;

/**
 *
 * @author Bartosz Borucki (babor@icm.edu.pl), University of Warsaw, ICM 
 * based on:
 * http://www.technical-recipes.com/2011/a-mathematical-expression-parser-in-java-and-cpp
 * modified by:
 * Krzysztof Nowinski (know@icm.edu.pl, knowpl@gmail.com), University of Warsaw, ICM 
 * 
 */

public enum Operator {
//        symbol  precedence arguments associativity    tooltip
    SUM   ("+",            3,        2,            0,   "")
        //<editor-fold defaultstate="collapsed"> 
            {     
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) return DataArrayArithmetics.addD(args[1], args[0], ignoreUnits);
                    else                 return DataArrayArithmetics.addF(args[1], args[0], ignoreUnits);
                }       
            },
        //</editor-fold>
    DIFF  ("-",            3,        2,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {     
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) return DataArrayArithmetics.diffD(args[1], args[0], ignoreUnits);
                    else                 return DataArrayArithmetics.diffF(args[1], args[0], ignoreUnits);
                }       
           },
        //</editor-fold>
    MULT  ("*",            5,        2,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {     
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) return DataArrayArithmetics.multD(args[1], args[0], ignoreUnits);
                    else                 return DataArrayArithmetics.multF(args[1], args[0], ignoreUnits);
                }       
            },
        //</editor-fold>
    DIV   ("/",            5,        2,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {     
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) return DataArrayArithmetics.divD(args[1], args[0], ignoreUnits);
                    else                 return DataArrayArithmetics.divF(args[1], args[0], ignoreUnits);
                }       
            },
        //</editor-fold>
    POV   ("^",           10,        2,            1,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {     
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (args[0].isConstant() && args[0].getType() != DataArrayType.FIELD_DATA_COMPLEX && (ignoreUnits || args[0].isUnitless())) {
                        if (doublePrecision) return DataArrayArithmetics.powD(args[1], args[0].getDoubleElement(0)[0], ignoreUnits);
                        else                 return DataArrayArithmetics.powF(args[1], args[0].getFloatElement(0)[0], ignoreUnits);
                    } else {
                        if (doublePrecision) return DataArrayArithmetics.powD(args[1], args[0], ignoreUnits);
                        else                 return DataArrayArithmetics.powF(args[1], args[0], ignoreUnits);
                    }
                }       
            },
        //</editor-fold>
    NEG   ("~",            8,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.negD(args[0]);
                    } else {
                        return DataArrayArithmetics.negF(args[0]);
                    }
                }
           },
        //</editor-fold>
    SQRT  ("sqrt",        15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.sqrtD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.sqrtF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    LOG   ("log",         15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.logD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.logF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    LOG10 ("log10",       15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.log10D(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.log10F(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    EXP   ("exp",         15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.expD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.expF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    ABS   ("abs",         15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.absD(args[0]);
                    } else {
                        return DataArrayArithmetics.absF(args[0]);
                    }
                }
            },
        //</editor-fold>
    SIN   ("sin",         15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.sinD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.sinF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    COS   ("cos",         15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.cosD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.cosF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    TAN   ("tan",         15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.tanD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.tanF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    ASIN  ("asin",        15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.asinD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.asinF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    ACOS  ("acos",        15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.acosD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.acosF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    ATAN  ("atan",        15,        1,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    if (doublePrecision) {
                        return DataArrayArithmetics.atanD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.atanF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    ATAN2 ("atan2",       15,        2,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    Function<float[],  Float> floatFun = (in)-> (float)Math.atan2(in[0], in[1]);
                    Function<double[], Double>  dblFun = (in)-> Math.atan2(in[0], in[1]);
                    return evaluateVarArgFunction(args, doublePrecision, ignoreUnits, floatFun, dblFun);
                }
            },
        //</editor-fold>
    MIN   ("min",         15, Integer.MAX_VALUE,   0,   "<html>arbitrary number of arguments<p>only scalar, numeric, not complex argument</html>") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    Function<float[],  Float> floatFun = (in)-> {float y  = Float.MAX_VALUE;  for (float x : in)  y = x < y ? x : y;  return y;};
                    Function<double[], Double>  dblFun = (in)-> {double y = Double.MAX_VALUE; for (double x : in) y = x < y ? x : y;  return y;};
                    return evaluateVarArgFunction(args, doublePrecision, ignoreUnits, floatFun, dblFun);
                }
            },
        //</editor-fold>
    MAx   ("max",         15, Integer.MAX_VALUE,   0,   "<html>arbitrary number of arguments<p>only scalar, numeric, not complex argument</html>") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    Function<float[],  Float> floatFun = (in)-> {float y  = -Float.MAX_VALUE;  for (float x : in)  y = x > y ? x : y;  return y;};
                    Function<double[], Double>  dblFun = (in)-> {double y = -Double.MAX_VALUE; for (double x : in) y = x > y ? x : y;  return y;};
                    return evaluateVarArgFunction(args, doublePrecision, ignoreUnits, floatFun, dblFun);
                }
            },
        //</editor-fold>
    SIG   ("signum",      15,        1,            0,   "only numeric, not complex arguments") 
        //<editor-fold defaultstate="collapsed"> 
            {
            @Override
            public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
            {
                    if (doublePrecision) {
                        return DataArrayArithmetics.signumD(args[0], ignoreUnits);
                    } else {
                        return DataArrayArithmetics.signumF(args[0], ignoreUnits);
                    }
                }
            },
        //</editor-fold>
    LT    ("<",            2,        2,            0,   "only numeric, not complex arguments") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, final boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    BiPredicate<Float,  Float> cmpFloat  = (x,y) -> x < y;
                    BiPredicate<Double, Double>cmpDouble = (x,y) -> x < y;
                    return evaluateComparator(length, doublePrecision, ignoreUnits, args, cmpFloat, cmpDouble);
                }
            },
        //</editor-fold>
    GT    (">",            2,        2,            0,   "only numeric, not complex arguments") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, final boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    BiPredicate<Float,  Float> cmpFloat  = (x,y) -> x > y;
                    BiPredicate<Double, Double>cmpDouble = (x,y) -> x > y;
                    return evaluateComparator(length, doublePrecision, ignoreUnits, args, cmpFloat, cmpDouble);
                }
            },
        //</editor-fold> 
    LE    ("<=",           2,        2,            0,   "only numeric, not complex arguments") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, final boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    BiPredicate<Float,  Float> cmpFloat  = (x,y) -> x <= y;
                    BiPredicate<Double, Double>cmpDouble = (x,y) -> x <= y;
                    return evaluateComparator(length, doublePrecision, ignoreUnits, args, cmpFloat, cmpDouble);
                }
            },
        //</editor-fold>
    GE    (">=",           2,        2,            0,   "only numeric, not complex arguments") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, final boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    BiPredicate<Float,  Float> cmpFloat  = (x,y) -> x >= y;
                    BiPredicate<Double, Double>cmpDouble = (x,y) -> x >= y;
                    return evaluateComparator(length, doublePrecision, ignoreUnits, args, cmpFloat, cmpDouble);
                }
            },
        //</editor-fold>
    EQ    ("==",           2,        2,            0,   "")
        //<editor-fold defaultstate="collapsed"> 
             {
                @Override
                public DataArray evaluate(long length, final boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    BiPredicate<Float, Float>cmpFloat    = (x,y) -> x == y;
                    BiPredicate<Double, Double>cmpDouble = (x,y) -> x == y;
                    BiPredicate<float[], float[]>cmpComplex = (x,y) -> x[0] == y[0] && x[1] == y[1];
                    return evaluateEquality(length, doublePrecision, ignoreUnits, args, cmpFloat, cmpDouble, cmpComplex);
                }
            },
        //</editor-fold>
    NEQ   ("!=",           2,        2,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, final boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    BiPredicate<Float, Float>cmpFloat    = (x,y) -> x != y;
                    BiPredicate<Double, Double>cmpDouble = (x,y) -> x != y;
                    BiPredicate<float[], float[]>cmpComplex = (x,y) -> x[0] != y[0] || x[1] != y[1];
                    return evaluateEquality(length, doublePrecision, ignoreUnits, args, cmpFloat, cmpDouble, cmpComplex);
                }
            },
        //</editor-fold>
    AVG   ("avg",         15,        1,            0,   "generates constant component") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    double[][] avg = DataArrayStatistics.avg(args[0]);
                    ArrayList<Float> timeSeries = (ArrayList<Float>) args[0].getTimeData().getTimesAsList();
                    int size = timeSeries.size();
                    long len = args[0].getNElements();
                    int veclen = args[0].getVectorLength();
                    if (doublePrecision) {
                        ArrayList<LargeArray> timeValues = new ArrayList<>(size);
                        if (veclen == 1) {
                            for (int i = 0; i < size; i++) {
                                timeValues.add(i, new DoubleLargeArray(len, avg[i][0], true));
                            }
                        } else {
                            for (int i = 0; i < size; i++) {
                                DoubleLargeArray la = new DoubleLargeArray(len * veclen, false);
                                for (int j = 0; j < len; j++) {
                                    for (int v = 0; v < veclen; v++) {
                                        la.setDouble(j * veclen + v, avg[i][v]);
                                    }
                                }
                                timeValues.add(i, la);
                            }
                        }
                        return DataArray.create(new TimeData(timeSeries, timeValues, timeSeries.get(0)), veclen, "result");
                    } else {
                        ArrayList<LargeArray> timeValues = new ArrayList<>(size);
                        if (veclen == 1) {
                            for (int i = 0; i < size; i++) {
                                timeValues.add(i, new FloatLargeArray(len, (float) avg[i][0], true));
                            }
                        } else {
                            for (int i = 0; i < size; i++) {
                                FloatLargeArray la = new FloatLargeArray(len * veclen, false);
                                for (int j = 0; j < len; j++) {
                                    for (int v = 0; v < veclen; v++) {
                                        la.setFloat(j * veclen + v, (float) avg[i][v]);
                                    }
                                }
                                timeValues.add(i, la);
                            }
                        }
                        return DataArray.create(new TimeData(timeSeries, timeValues, timeSeries.get(0)), veclen, "result");
                    }
                }
            },
            //</editor-fold>
    STDDEV("stddev",      15,        1,            0,   "generates constant component") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    double[][] std = DataArrayStatistics.std(args[0]);
                    ArrayList<Float> timeSeries = (ArrayList<Float>) args[0].getTimeData().getTimesAsList();
                    int size = timeSeries.size();
                    long len = args[0].getNElements();
                    int veclen = args[0].getVectorLength();
                    if (doublePrecision) {
                        ArrayList<LargeArray> timeValues = new ArrayList<>(size);
                        if (veclen == 1) {
                            for (int i = 0; i < size; i++) {
                                timeValues.add(i, new DoubleLargeArray(len, std[i][0], true));
                            }
                        } else {
                            for (int i = 0; i < size; i++) {
                                DoubleLargeArray la = new DoubleLargeArray(len * veclen, false);
                                for (int j = 0; j < len; j++) {
                                    for (int v = 0; v < veclen; v++) {
                                        la.setDouble(j * veclen + v, std[i][v]);
                                    }
                                }
                                timeValues.add(i, la);
                            }
                        }
                        return DataArray.create(new TimeData(timeSeries, timeValues, timeSeries.get(0)), veclen, "result");
                    } else {
                        ArrayList<LargeArray> timeValues = new ArrayList<>(size);
                        if (veclen == 1) {
                            for (int i = 0; i < size; i++) {
                                timeValues.add(i, new FloatLargeArray(len, (float) std[i][0], true));
                            }
                        } else {
                            for (int i = 0; i < size; i++) {
                                FloatLargeArray la = new FloatLargeArray(len * veclen, false);
                                for (int j = 0; j < len; j++) {
                                    for (int v = 0; v < veclen; v++) {
                                        la.setFloat(j * veclen + v, (float) std[i][v]);
                                    }
                                }
                                timeValues.add(i, la);
                            }
                        }
                        return DataArray.create(new TimeData(timeSeries, timeValues, timeSeries.get(0)), veclen, "result");
                    }
                }
            },
        //</editor-fold>
    RAND  ("rand",        15,        0,            0,   "") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    LargeArray da;
                    if (doublePrecision) {
                        da = LargeArrayUtils.generateRandom(LargeArrayType.DOUBLE, length);
                    } else {
                        da = LargeArrayUtils.generateRandom(LargeArrayType.FLOAT, length);
                    }
                    return DataArray.create(da, 1, "result");
                }

            },
        //</editor-fold>
    VECT("vect",           1, Integer.MAX_VALUE,   0,   "<html>arbitrary number of arguments<p>only scalar, numeric, not complex argument</html>") 
        //<editor-fold defaultstate="collapsed"> 
            {
                @Override
                public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args)
                {
                    return createVector(args, doublePrecision, ignoreUnits);
                }
        //</editor-fold>
    };

    public static final int LEFT_ASSOC = 0;
    public static final int RIGHT_ASSOC = 1;
    public static final Map<String, Operator> operatorByName = new HashMap<>();
    static 
    {
        for (Operator value : Operator.values()) {
            operatorByName.put(value.toString(), value);
        }
    }

    private final String symbol;
    private final int precedence;
    private final int nArguments;
    private final int associativity; 
    private final String tooltip;

    abstract public DataArray evaluate(long length, boolean doublePrecision, boolean ignoreUnits, DataArray[] args);

    Operator(String symbol, int precedence, int nArguments, int associativity, String tooltip) {
        this.symbol        = symbol;
        this.precedence    = precedence;
        this.nArguments    = nArguments;
        this.associativity = associativity;
        this.tooltip       = tooltip;
    }

    @Override
    public String toString()
    {
        return symbol;
    }

    public String getTooltip()
    {
        return tooltip;
    }

    public int getPrecedence()
    {
        return precedence;
    }
    
    public int getNArguments()
    {
        return nArguments;
    }
    
    public static int getNArguments(String token)
    {
        if (isOperator(token))
            return getOperator(token).getNArguments();
        return -1;
    }

    public int getAssociativity()
    {
        return associativity;
    }

    public static boolean isAssociative(Operator op, int type)
    {
        return (op.getAssociativity() == type);
    }
        
    public static int cmpPrecedence(Operator op1, Operator op2)
    {
        return op1.getPrecedence() - op2.getPrecedence();
    }

    public static boolean isOperator(String token)
    {
        return (getOperator(token) != null);
    }

    public static Operator getOperator(String token)
    {
        return operatorByName.get(token);
    }


    public static boolean isAssociative(String token, int type)
    {
        Operator op = getOperator(token);
        if (op == null) 
            throw new IllegalArgumentException("Invalid token: " + token);
        return isAssociative(op, type);
    }

    public static int cmpPrecedence(String token1, String token2)
    {
        Operator op1 = getOperator(token1);
        Operator op2 = getOperator(token2);
        if (op1 == null || op2 == null) 
            throw new IllegalArgumentException("Invalid tokens: " + token1 + " " + token2);
        return cmpPrecedence(op1, op2);
    }

        //<editor-fold defaultstate="collapsed" desc=" FUNCTION template ">
        /*
         * How to implement new function
         * 
         FUNCTION ("name" , precedece, nArguments, associativity 0 or 1) {

                         @Override
                         public float[] evaluateFloat(long LEN, boolean doublePrecision, boolean ignoreUnits, float[][] args) throws Exception {
                             //returns sresult array of size LEN,
                             //first argument is data size
                             //second argument switches between float and double precision
                             //third argument checks if data physical units will be ignored (true) or correctly processed (false)
                             //input arguments is N x float[] where N = getNArguments
                             //use indexing of args[] arrays checking if length==1.
                             //trow operatorException when evaluation is not possible

                             float[] result = new float[LEN];
                             int dj = args[1].length == 1 ? 0 : 1;
                             int dk = args[0].length == 1 ? 0 : 1;
                             for (int i = 0, j = 0, k = 0; i < LEN; i++, j += dj, k += dk) {
                             result[i] = args[1][j] + args[0][k];
                             }
                             return result;
                         }

         },
         */

        //</editor-fold>

    private static DataArray evaluateComparator(long length, final boolean doublePrecision, boolean ignoreUnits, 
                                        DataArray[] args, BiPredicate<Float, Float>cmpFloat, BiPredicate<Double, Double>cmpDouble)
        //<editor-fold defaultstate="collapsed"> 
    {
        DataArray da1 = args[0], da2 = args[1];
        if (da1 == null || !da1.isNumeric() || da2 == null || !da2.isNumeric() || da1.getNElements() != da2.getNElements()) {
            throw new IllegalArgumentException("da1 == null || !da1.isNumeric() || da2 == null || !da2.isNumeric() || da1.getNElements() != da2.getNElements()");
        }
        TimeData td1, td2;
        LargeArrayType out_type = LargeArrayType.LOGIC;
        final int veclen1 = da1.getVectorLength();
        final int veclen2 = da2.getVectorLength();
        long len = da1.getNElements();
        double[] physMappingCoeffs1 = da1.getPhysicalMappingCoefficients();
        double[] physMappingCoeffs2 = da2.getPhysicalMappingCoefficients();

        if (da1.getType() == DataArrayType.FIELD_DATA_COMPLEX || da2.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
            throw new IllegalArgumentException("Cannot apply logic operation to complex arrays");
        } else {
            String outUnit = "1";
            if (!(ignoreUnits || (da1.isUnitless() && da2.isUnitless()))) {
                if (!da1.isUnitless() && !da2.isUnitless()) {
                    if (!UnitUtils.areValidAndCompatibleUnits(da1.getUnit(), da2.getUnit())) {
                        throw new IllegalArgumentException("Incompatible or invalid units: " + da1.getUnit() + " and " + da2.getUnit());
                    }
                } else if (da1.isUnitless() && !da2.isUnitless()) {
                    da1.setUnit(da2.getUnit());
                } else if (da2.isUnitless() && !da1.isUnitless()) {
                    da2.setUnit(da1.getUnit());
                }
                if (!(da1.isUnitless() && da2.isUnitless())) {
                    outUnit = UnitUtils.getDerivedUnit(da1.getUnit());
                    if (doublePrecision) {
                        da1 = UnitUtils.deepUnitConvertD(da1, outUnit);
                        da2 = UnitUtils.deepUnitConvertD(da2, outUnit);
                    } else {
                        da1 = UnitUtils.deepUnitConvertF(da1, outUnit);
                        da2 = UnitUtils.deepUnitConvertF(da2, outUnit);
                    }
                }
            }

            td1 = da1.getTimeData();
            td2 = da2.getTimeData();
        }
        ArrayList<Float> timeSeries1 = (ArrayList<Float>) td1.getTimesAsList().clone();
        ArrayList<Float> timeSeries2 = (ArrayList<Float>) td2.getTimesAsList().clone();
        timeSeries1.addAll(timeSeries2);
        ArrayList<Float> timeSeries = new ArrayList(new TreeSet<>(timeSeries1));
        ArrayList<LargeArray> dataSeries = new ArrayList<>(timeSeries.size());
        int nthreads = (int) FastMath.min(len, ConcurrencyUtils.getNumberOfThreads());
        if (veclen1 == veclen2) {
            for (Float time : timeSeries) {
                final LargeArray a = td1.getPhysicalValue(time, physMappingCoeffs1);
                final LargeArray b = td2.getPhysicalValue(time, physMappingCoeffs2);
                final LargeArray res = LargeArrayUtils.create(out_type, len * veclen1, false);
                if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                    if (doublePrecision) 
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen1; v++) 
                                res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i * veclen1 + v), a.getDouble(i * veclen1 + v)));
                    else 
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen1; v++) 
                                res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i * veclen1 + v), a.getFloat(i * veclen1 + v)));
                } else {
                    long k = len / nthreads;
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = j * k;
                        final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                if (doublePrecision) 
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen1; v++) 
                                            res.setBoolean(k * veclen1 + v, cmpDouble.test(b.getDouble(k * veclen1 + v), a.getDouble(k * veclen1 + v)));
                                else 
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen1; v++) 
                                            res.setBoolean(k * veclen1 + v, cmpFloat.test(b.getFloat(k * veclen1 + v), a.getFloat(k * veclen1 + v)));
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        if (doublePrecision) 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i * veclen1 + v), a.getDouble(i * veclen1 + v)));
                        else 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i * veclen1 + v), a.getFloat(i * veclen1 + v)));
                        }
                }
                dataSeries.add(res);
            }
        } else if (veclen1 == 1) {
            for (Float time : timeSeries) {
                final LargeArray a = td1.getPhysicalValue(time, physMappingCoeffs1);
                final LargeArray b = td2.getPhysicalValue(time, physMappingCoeffs2);
                final LargeArray res = LargeArrayUtils.create(out_type, len * veclen2, false);
                if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                    if (doublePrecision) 
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen2; v++) 
                                res.setBoolean(i * veclen2 + v, cmpDouble.test(b.getDouble(i * veclen2 + v), a.getDouble(i)));
                    else 
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen2; v++) 
                                res.setBoolean(i * veclen2 + v, cmpFloat.test(b.getFloat(i * veclen2 + v), a.getFloat(i)));
                } else {
                    long k = len / nthreads;
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = j * k;
                        final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                if (doublePrecision)
                                    for (long k = firstIdx; k < lastIdx; k++)
                                        for (int v = 0; v < veclen2; v++)
                                            res.setBoolean(k * veclen2 + v, cmpDouble.test(b.getDouble(k * veclen2 + v), a.getDouble(k)));
                                else
                                    for (long k = firstIdx; k < lastIdx; k++)
                                        for (int v = 0; v < veclen2; v++)
                                            res.setBoolean(k * veclen2 + v, cmpFloat.test(b.getFloat(k * veclen2 + v), a.getFloat(k)));
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        if (doublePrecision) 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen2; v++) 
                                    res.setBoolean(i * veclen2 + v, cmpDouble.test(b.getDouble(i * veclen2 + v), a.getDouble(i)));
                        else
                            for (long i = 0; i < len; i++)
                                for (int v = 0; v < veclen2; v++)
                                    res.setBoolean(i * veclen2 + v, cmpFloat.test(b.getFloat(i * veclen2 + v), a.getFloat(i)));
                    }
                }
                dataSeries.add(res);
            }

        } else if (veclen2 == 1) {
            for (Float time : timeSeries) {
                final LargeArray a = td1.getPhysicalValue(time, physMappingCoeffs1);
                final LargeArray b = td2.getPhysicalValue(time, physMappingCoeffs2);
                final LargeArray res = LargeArrayUtils.create(out_type, len * veclen1, false);
                if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                    if (doublePrecision)
                        for (long i = 0; i < len; i++)
                            for (int v = 0; v < veclen1; v++)
                                res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i), a.getDouble(i * veclen1 + v)));
                    else 
                        for (long i = 0; i < len; i++)
                            for (int v = 0; v < veclen1; v++)
                                res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i), a.getFloat(i * veclen1 + v)));
                } else {
                    long k = len / nthreads;
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = j * k;
                        final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                if (doublePrecision) 
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen1; v++) 
                                            res.setBoolean(k * veclen1 + v, cmpDouble.test(b.getDouble(k), a.getDouble(k * veclen1 + v)));
                                else
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen1; v++) 
                                            res.setBoolean(k * veclen1 + v, cmpFloat.test(b.getFloat(k), a.getFloat(k * veclen1 + v)));
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        if (doublePrecision) 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i), a.getDouble(i * veclen1 + v)));
                        else 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i), a.getFloat(i * veclen1 + v)));
                    }
                }
                dataSeries.add(res);
            }
        } else {
            throw new IllegalArgumentException("Cannot apply logic operation to vectors of different length");
        }
        return DataArray.create(new TimeData(timeSeries, dataSeries, timeSeries.get(0)), FastMath.max(veclen1, veclen2), "result", "1", null);
    }
        //</editor-fold>    
    
    private static DataArray evaluateEquality(long length, final boolean doublePrecision, boolean ignoreUnits, 
                                      DataArray[] args, BiPredicate<Float, Float>cmpFloat, BiPredicate<Double, Double>cmpDouble, 
                                      BiPredicate<float[], float[]>cmpComplex)
        //<editor-fold defaultstate="collapsed"> 
    {
        DataArray da1 = args[0], da2 = args[1];
        if (da1 == null || !da1.isNumeric() || da2 == null || !da2.isNumeric() || da1.getNElements() != da2.getNElements()) {
            throw new IllegalArgumentException("da1 == null || !da1.isNumeric() || da2 == null || !da2.isNumeric() || da1.getNElements() != da2.getNElements()");
        }
        TimeData td1, td2;
        LargeArrayType out_type = LargeArrayType.LOGIC;
        final int veclen1 = da1.getVectorLength();
        final int veclen2 = da2.getVectorLength();
        double[] physMappingCoeffs1 = da1.getPhysicalMappingCoefficients();
        double[] physMappingCoeffs2 = da2.getPhysicalMappingCoefficients();

        long len = da1.getNElements();
        String outUnit = "1";
        if (!(ignoreUnits || (da1.isUnitless() && da2.isUnitless()))) {
            if (!da1.isUnitless() && !da2.isUnitless()) {
                if (!UnitUtils.areValidAndCompatibleUnits(da1.getUnit(), da2.getUnit())) {
                    throw new IllegalArgumentException("Incompatible or invalid units: " + da1.getUnit() + " and " + da2.getUnit());
                }
            } else if (da1.isUnitless() && !da2.isUnitless()) {
                da1.setUnit(da2.getUnit());
            } else if (da2.isUnitless() && !da1.isUnitless()) {
                da2.setUnit(da1.getUnit());
            }
            if (!(da1.isUnitless() && da2.isUnitless())) {
                outUnit = UnitUtils.getDerivedUnit(da1.getUnit());
                if (doublePrecision) {
                    da1 = UnitUtils.deepUnitConvertD(da1, outUnit);
                    da2 = UnitUtils.deepUnitConvertD(da2, outUnit);
                } else {
                    da1 = UnitUtils.deepUnitConvertF(da1, outUnit);
                    da2 = UnitUtils.deepUnitConvertF(da2, outUnit);
                }
            }
        }

        if (da1.getType() == DataArrayType.FIELD_DATA_COMPLEX || da2.getType() == DataArrayType.FIELD_DATA_COMPLEX) {
            td1 = da1.getTimeData().convertToComplex();
            td2 = da2.getTimeData().convertToComplex();
        } else {
            td1 = da1.getTimeData();
            td2 = da2.getTimeData();
        }
        ArrayList<Float> timeSeries1 = (ArrayList<Float>) td1.getTimesAsList().clone();
        ArrayList<Float> timeSeries2 = (ArrayList<Float>) td2.getTimesAsList().clone();
        timeSeries1.addAll(timeSeries2);
        ArrayList<Float> timeSeries = new ArrayList(new TreeSet<>(timeSeries1));
        ArrayList<LargeArray> dataSeries = new ArrayList<>(timeSeries.size());
        int nthreads = (int) FastMath.min(len, ConcurrencyUtils.getNumberOfThreads());
        if (veclen1 == veclen2) {
            if (!(da1.getType() == DataArrayType.FIELD_DATA_COMPLEX || da2.getType() == DataArrayType.FIELD_DATA_COMPLEX)) {
                for (Float time : timeSeries) {
                    final LargeArray a = td1.getPhysicalValue(time, physMappingCoeffs1);
                    final LargeArray b = td2.getPhysicalValue(time, physMappingCoeffs2);
                    final LargeArray res = LargeArrayUtils.create(out_type, len * veclen1, false);
                    if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                        if (doublePrecision) 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i * veclen1 + v), a.getDouble(i * veclen1 + v)));
                        else
                            for (long i = 0; i < len; i++)
                                for (int v = 0; v < veclen1; v++)
                                    res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i * veclen1 + v), a.getFloat(i * veclen1 + v)));
                    } else {
                        long k = len / nthreads;
                        Future[] threads = new Future[nthreads];
                        for (int j = 0; j < nthreads; j++) {
                            final long firstIdx = j * k;
                            final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                            threads[j] = ConcurrencyUtils.submit(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    if (doublePrecision) 
                                        for (long k = firstIdx; k < lastIdx; k++) 
                                            for (int v = 0; v < veclen1; v++) 
                                                res.setBoolean(k * veclen1 + v, cmpDouble.test(b.getDouble(k * veclen1 + v), a.getDouble(k * veclen1 + v)));
                                    else
                                        for (long k = firstIdx; k < lastIdx; k++)
                                            for (int v = 0; v < veclen1; v++)
                                                res.setBoolean(k * veclen1 + v, cmpFloat.test(b.getFloat(k * veclen1 + v), a.getFloat(k * veclen1 + v)));
                                }
                            });
                        }
                        try {
                            ConcurrencyUtils.waitForCompletion(threads);
                        } catch (InterruptedException | ExecutionException ex) {
                            if (doublePrecision) 
                                for (long i = 0; i < len; i++) 
                                    for (int v = 0; v < veclen1; v++) 
                                        res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i * veclen1 + v), a.getDouble(i * veclen1 + v)));
                            else
                                for (long i = 0; i < len; i++) 
                                    for (int v = 0; v < veclen1; v++) 
                                        res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i * veclen1 + v), a.getFloat(i * veclen1 + v)));
                        }
                    }
                    dataSeries.add(res);
                }
            } else {
                for (Float time : timeSeries) {
                    final ComplexFloatLargeArray a = (ComplexFloatLargeArray) td1.getPhysicalValue(time, physMappingCoeffs1);
                    final ComplexFloatLargeArray b = (ComplexFloatLargeArray) td2.getPhysicalValue(time, physMappingCoeffs2);
                    final LargeArray res = LargeArrayUtils.create(out_type, len * veclen1, false);
                    if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen1; v++) 
                                res.setBoolean(i * veclen1 + v, cmpComplex.test(b.getComplexFloat(i * veclen1 + v), a.getComplexFloat(i * veclen1 + v)));
                    } else {
                        long k = len / nthreads;
                        Future[] threads = new Future[nthreads];
                        for (int j = 0; j < nthreads; j++) {
                            final long firstIdx = j * k;
                            final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                            threads[j] = ConcurrencyUtils.submit(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen1; v++) 
                                            res.setBoolean(k * veclen1 + v, cmpComplex.test(b.getComplexFloat(k * veclen1 + v), a.getComplexFloat(k * veclen1 + v)));
                                }
                            });
                        }
                        try {
                            ConcurrencyUtils.waitForCompletion(threads);
                        } catch (InterruptedException | ExecutionException ex) {
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpComplex.test(b.getComplexFloat(i * veclen1 + v), a.getComplexFloat(i * veclen1 + v)));
                        }
                    }
                    dataSeries.add(res);
                }
            }
        } else if (veclen1 == 1) {
            if (!(da1.getType() == DataArrayType.FIELD_DATA_COMPLEX || da2.getType() == DataArrayType.FIELD_DATA_COMPLEX)) {
                for (Float time : timeSeries) {
                    final LargeArray a = td1.getPhysicalValue(time, physMappingCoeffs1);
                    final LargeArray b = td2.getPhysicalValue(time, physMappingCoeffs2);
                    final LargeArray res = LargeArrayUtils.create(out_type, len * veclen2, false);
                    if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                        if (doublePrecision) 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen2; v++) 
                                    res.setBoolean(i * veclen2 + v, cmpDouble.test(b.getDouble(i * veclen2 + v), a.getDouble(i)));
                        else 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen2; v++) 
                                    res.setBoolean(i * veclen2 + v, cmpFloat.test(b.getFloat(i * veclen2 + v), a.getFloat(i)));
                    } else {
                        long k = len / nthreads;
                        Future[] threads = new Future[nthreads];
                        for (int j = 0; j < nthreads; j++) {
                            final long firstIdx = j * k;
                            final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                            threads[j] = ConcurrencyUtils.submit(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    if (doublePrecision) 
                                        for (long k = firstIdx; k < lastIdx; k++) 
                                            for (int v = 0; v < veclen2; v++) 
                                                res.setBoolean(k * veclen2 + v, cmpDouble.test(b.getDouble(k * veclen2 + v), a.getDouble(k)));
                                    else 
                                        for (long k = firstIdx; k < lastIdx; k++) 
                                            for (int v = 0; v < veclen2; v++) 
                                                res.setBoolean(k * veclen2 + v, cmpFloat.test(b.getFloat(k * veclen2 + v), a.getFloat(k)));
                                }
                            });
                        }
                        try {
                            ConcurrencyUtils.waitForCompletion(threads);
                        } catch (InterruptedException | ExecutionException ex) {
                            if (doublePrecision) 
                                for (long i = 0; i < len; i++) 
                                    for (int v = 0; v < veclen2; v++) 
                                        res.setBoolean(i * veclen2 + v, cmpDouble.test(b.getDouble(i * veclen2 + v), a.getDouble(i)));
                            else 
                                for (long i = 0; i < len; i++) 
                                    for (int v = 0; v < veclen2; v++) 
                                        res.setBoolean(i * veclen2 + v, cmpFloat.test(b.getFloat(i * veclen2 + v), a.getFloat(i)));
                        }
                    }
                    dataSeries.add(res);
                }
            } else {
                for (Float time : timeSeries) {
                    final ComplexFloatLargeArray a = (ComplexFloatLargeArray) td1.getPhysicalValue(time, physMappingCoeffs1);
                    final ComplexFloatLargeArray b = (ComplexFloatLargeArray) td2.getPhysicalValue(time, physMappingCoeffs2);
                    final LargeArray res = LargeArrayUtils.create(out_type, len * veclen2, false);
                    if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen2; v++) 
                                res.setBoolean(i * veclen2 + v, cmpComplex.test(b.getComplexFloat(i * veclen2 + v), a.getComplexFloat(i)));
                    } else {
                        long k = len / nthreads;
                        Future[] threads = new Future[nthreads];
                        for (int j = 0; j < nthreads; j++) {
                            final long firstIdx = j * k;
                            final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                            threads[j] = ConcurrencyUtils.submit(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen2; v++) 
                                            res.setBoolean(k * veclen2 + v, cmpComplex.test(b.getComplexFloat(k * veclen2 + v), a.getComplexFloat(k)));
                                }
                            });
                        }
                        try {
                            ConcurrencyUtils.waitForCompletion(threads);
                        } catch (InterruptedException | ExecutionException ex) {
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen2; v++) 
                                    res.setBoolean(i * veclen2 + v, cmpComplex.test(b.getComplexFloat(i * veclen2 + v), a.getComplexFloat(i)));
                        }
                    }
                    dataSeries.add(res);
                }
            }

        } else if (veclen2 == 1) {
            if (!(da1.getType() == DataArrayType.FIELD_DATA_COMPLEX || da2.getType() == DataArrayType.FIELD_DATA_COMPLEX)) {
                for (Float time : timeSeries) {
                    final LargeArray a = td1.getPhysicalValue(time, physMappingCoeffs1);
                    final LargeArray b = td2.getPhysicalValue(time, physMappingCoeffs2);
                    final LargeArray res = LargeArrayUtils.create(out_type, len * veclen1, false);
                    if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                        if (doublePrecision) 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i), a.getDouble(i * veclen1 + v)));
                        else 
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i), a.getFloat(i * veclen1 + v)));
                    } else {
                        long k = len / nthreads;
                        Future[] threads = new Future[nthreads];
                        for (int j = 0; j < nthreads; j++) {
                            final long firstIdx = j * k;
                            final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                            threads[j] = ConcurrencyUtils.submit(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    if (doublePrecision)
                                        for (long k = firstIdx; k < lastIdx; k++) 
                                            for (int v = 0; v < veclen1; v++) 
                                                res.setBoolean(k * veclen1 + v, cmpDouble.test(b.getDouble(k), a.getDouble(k * veclen1 + v)));
                                    else 
                                        for (long k = firstIdx; k < lastIdx; k++) 
                                            for (int v = 0; v < veclen1; v++) 
                                                res.setBoolean(k * veclen1 + v, cmpFloat.test(b.getFloat(k), a.getFloat(k * veclen1 + v)));
                                }
                            });
                        }
                        try {
                            ConcurrencyUtils.waitForCompletion(threads);
                        } catch (InterruptedException | ExecutionException ex) {
                            if (doublePrecision) 
                                for (long i = 0; i < len; i++) 
                                    for (int v = 0; v < veclen1; v++) 
                                        res.setBoolean(i * veclen1 + v, cmpDouble.test(b.getDouble(i), a.getDouble(i * veclen1 + v)));
                            else 
                                for (long i = 0; i < len; i++) 
                                    for (int v = 0; v < veclen1; v++) 
                                        res.setBoolean(i * veclen1 + v, cmpFloat.test(b.getFloat(i), a.getFloat(i * veclen1 + v)));
                        }
                    }
                    dataSeries.add(res);
                }
            } else {
                for (Float time : timeSeries) {
                    final ComplexFloatLargeArray a = (ComplexFloatLargeArray) td1.getPhysicalValue(time, physMappingCoeffs1);
                    final ComplexFloatLargeArray b = (ComplexFloatLargeArray) td2.getPhysicalValue(time, physMappingCoeffs2);
                    final LargeArray res = LargeArrayUtils.create(out_type, len * veclen1, false);
                    if (nthreads < 2 || length < ConcurrencyUtils.getConcurrentThreshold()) {
                        for (long i = 0; i < len; i++) 
                            for (int v = 0; v < veclen1; v++) 
                                res.setBoolean(i * veclen1 + v, cmpComplex.test(b.getComplexFloat(i), a.getComplexFloat(i * veclen1 + v)));
                    } else {
                        long k = len / nthreads;
                        Future[] threads = new Future[nthreads];
                        for (int j = 0; j < nthreads; j++) {
                            final long firstIdx = j * k;
                            final long lastIdx = (j == nthreads - 1) ? len : firstIdx + k;
                            threads[j] = ConcurrencyUtils.submit(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    for (long k = firstIdx; k < lastIdx; k++) 
                                        for (int v = 0; v < veclen1; v++) 
                                            res.setBoolean(k * veclen1 + v, cmpComplex.test(b.getComplexFloat(k), a.getComplexFloat(k * veclen1 + v)));
                                }
                            });
                        }
                        try {
                            ConcurrencyUtils.waitForCompletion(threads);
                        } catch (InterruptedException | ExecutionException ex) {
                            for (long i = 0; i < len; i++) 
                                for (int v = 0; v < veclen1; v++) 
                                    res.setBoolean(i * veclen1 + v, cmpComplex.test(b.getComplexFloat(i), a.getComplexFloat(i * veclen1 + v)));
                        }
                    }
                    dataSeries.add(res);
                }
            }
        } else {
            throw new IllegalArgumentException("Cannot apply logic operation to vectors of different length");
        }
        return DataArray.create(new TimeData(timeSeries, dataSeries, timeSeries.get(0)), FastMath.max(veclen1, veclen2), "result", "1", null);
    }
        //</editor-fold>
    
    private static DataArray createVector(DataArray[] dataArrays, boolean doublePrecision, boolean ignoreUnits)
        //<editor-fold defaultstate="collapsed">
    {
        if (dataArrays == null || dataArrays.length < 1)
            throw new IllegalArgumentException("no arguments");
        if (dataArrays.length == 1)
            return dataArrays[0];
        int nData = dataArrays.length;
        long nElements = dataArrays[0].getNElements();
        boolean unitless = dataArrays[0].isUnitless();
        String  unit     = dataArrays[0].getUnit();
        String  outUnit  = (!ignoreUnits && !unitless) ? UnitUtils.getDerivedUnit(unit) : null;
        for (DataArray dataArray : dataArrays) {
            if (dataArray == null || 
               !dataArray.isNumeric() || dataArray.getType() == DataArrayType.FIELD_DATA_COMPLEX || 
                dataArray.getNElements() != nElements || dataArray.getVectorLength() != 1) 
                throw new IllegalArgumentException("some input is null, non-numeric, complex, not scalar or has wrong number of elements");
            if (!ignoreUnits && (unitless != dataArray.isUnitless() ||
                                !unitless && !UnitUtils.areValidAndCompatibleUnits(unit, dataArray.getUnit()))) 
                throw new IllegalArgumentException("Incompatible or invalid units: " + unit + " and " + dataArray.getUnit());
        }

        ArrayList<Float> timeSeries = new ArrayList<Float>();
        for (DataArray dataArray : dataArrays) 
            timeSeries.addAll((ArrayList<Float>) dataArray.getTimeData().getTimesAsList().clone());
        ArrayList<Float> outTimeSeries = new ArrayList(new TreeSet<>(timeSeries));
        ArrayList<LargeArray> dataSeries = new ArrayList<>(outTimeSeries.size());
        
        
        double[][] physMappingCoeffs = new double[nData][];
        LargeArray[] dataVals = new LargeArray[nData];
        for (int i = 0; i < nData; i++) 
            physMappingCoeffs[i] = dataArrays[i].getPhysicalMappingCoefficients();
        
        for (Float time : timeSeries) {
            for (int i = 0; i < nData; i++) 
                dataVals[i] = dataArrays[i].getTimeData().getPhysicalValue(time, physMappingCoeffs[i]);
            LargeArray res = LargeArrayUtils.create(doublePrecision ? LargeArrayType.DOUBLE : LargeArrayType.FLOAT, nData * nElements, false);
            int nthreads = (int) FastMath.min(nElements, ConcurrencyUtils.getNumberOfThreads());
            if (doublePrecision) {
                if (nthreads < 2 || nElements < ConcurrencyUtils.getConcurrentThreshold()) 
                    for (long i = 0; i < nElements; i++) {
                        double[] args = new double[nData];
                        for (int v = 0; v < nData; v++)
                            args[nData - v - 1] = dataVals[v].getDouble(i);
                        LargeArrayUtils.arraycopy(args, 0, res, i * nData, nData);
                    }
                else {
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = (j       * nElements) / nthreads;
                        final long lastIdx  = ((j + 1) * nElements) / nthreads;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                for (long i = firstIdx; i < lastIdx; i++) {
                                    double[] args = new double[nData];
                                    for (int v = 0; v < nData; v++) 
                                        args[nData - v - 1] = dataVals[v].getDouble(i);
                                    LargeArrayUtils.arraycopy(args, 0, res, i * nData, nData);
                                }
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        for (long i = 0; i < nElements; i++) {
                            double[] args = new double[nData];
                            for (int v = 0; v < nData; v++)
                                args[nData - v - 1] = dataVals[v].getDouble(i);
                            LargeArrayUtils.arraycopy(args, 0, res, i * nData, nData);
                        }
                    }
                } 
            }
            else {
                if (nthreads < 2 || nElements < ConcurrencyUtils.getConcurrentThreshold()) 
                    for (long i = 0; i < nElements; i++) {
                        float[] args = new float[nData];
                        for (int v = 0; v < nData; v++)
                            args[nData - v - 1] = dataVals[v].getFloat(i);
                        LargeArrayUtils.arraycopy(args, 0, res, i * nData, nData);
                    }
                else {
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = (j       * nElements) / nthreads;
                        final long lastIdx  = ((j + 1) * nElements) / nthreads;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                for (long i = firstIdx; i < lastIdx; i++) {
                                    float[] args = new float[nData];
                                    for (int v = 0; v < nData; v++)
                                        args[nData - v - 1] = dataVals[v].getFloat(i);
                                    LargeArrayUtils.arraycopy(args, 0, res, i * nData, nData);
                                }
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        for (long i = 0; i < nElements; i++) {
                            float[] args = new float[nData];
                            for (int v = 0; v < nData; v++)
                                args[nData - v - 1] = dataVals[v].getFloat(i);
                            LargeArrayUtils.arraycopy(args, 0, res, i * nData, nData);
                        }
                    }
                }
            dataSeries.add(res);
            }
        }    
        return DataArray.create(new TimeData(timeSeries, dataSeries, timeSeries.get(0)), nData, "vect", outUnit, null);
    }
        //</editor-fold>

    private static DataArray evaluateVarArgFunction(DataArray[] dataArrays, boolean doublePrecision, boolean ignoreUnits, 
                                                   Function<float[],  Float> floatFun, Function<double[], Double>  dblFun)
        //<editor-fold defaultstate="collapsed"> 
    {
        if (dataArrays == null || dataArrays.length < 1)
            throw new IllegalArgumentException("no arguments");
        if (dataArrays.length == 1)
            return dataArrays[0];
        int nData = dataArrays.length;
        long nElements = dataArrays[0].getNElements();
        boolean unitless = dataArrays[0].isUnitless();
        String  unit     = dataArrays[0].getUnit();
        String  outUnit  = (!ignoreUnits && !unitless) ? UnitUtils.getDerivedUnit(unit) : null;
        for (DataArray dataArray : dataArrays) {
            if (dataArray == null || 
               !dataArray.isNumeric() || dataArray.getType() == DataArrayType.FIELD_DATA_COMPLEX || 
                dataArray.getNElements() != nElements || dataArray.getVectorLength() != 1) 
                throw new IllegalArgumentException("some input is null, non-numeric, complex, not scalar or has wrong number of elements");
            if (!ignoreUnits && (unitless != dataArray.isUnitless() ||
                                !unitless && !UnitUtils.areValidAndCompatibleUnits(unit, dataArray.getUnit()))) 
                throw new IllegalArgumentException("Incompatible or invalid units: " + unit + " and " + dataArray.getUnit());
        }

        ArrayList<Float> timeSeries = new ArrayList<>();
        for (DataArray dataArray : dataArrays) 
            timeSeries.addAll((ArrayList<Float>) dataArray.getTimeData().getTimesAsList().clone());
        ArrayList<Float> outTimeSeries = new ArrayList(new TreeSet<>(timeSeries));
        ArrayList<LargeArray> dataSeries = new ArrayList<>(outTimeSeries.size());
        
        
        double[][] physMappingCoeffs = new double[nData][];
        LargeArray[] dataVals = new LargeArray[nData];
        for (int i = 0; i < nData; i++) 
            physMappingCoeffs[i] = dataArrays[i].getPhysicalMappingCoefficients();
        
        for (Float time : timeSeries) {
            for (int i = 0; i < nData; i++) 
                dataVals[i] = dataArrays[i].getTimeData().getPhysicalValue(time, physMappingCoeffs[i]);
            LargeArray res = LargeArrayUtils.create(doublePrecision ? LargeArrayType.DOUBLE : LargeArrayType.FLOAT, nElements, false);
            int nthreads = (int) FastMath.min(nElements, ConcurrencyUtils.getNumberOfThreads());
            if (doublePrecision) {
                if (nthreads < 2 || nElements < ConcurrencyUtils.getConcurrentThreshold()) 
                    for (long i = 0; i < nElements; i++) {
                        double[] args = new double[nData];
                        for (int v = 0; v < nData; v++)
                            args[nData - v - 1] = dataVals[v].getDouble(i);
                        res.setDouble(i, dblFun.apply(args));
                    }
                else {
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = (j       * nElements) / nthreads;
                        final long lastIdx  = ((j + 1) * nElements) / nthreads;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                for (long i = firstIdx; i < lastIdx; i++) {
                                    double[] args = new double[nData];
                                    for (int v = 0; v < nData; v++) 
                                        args[nData - v - 1] = dataVals[v].getDouble(i);
                                    res.setDouble(i, dblFun.apply(args));
                                }
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        for (long i = 0; i < nElements; i++) {
                            double[] args = new double[nData];
                            for (int v = 0; v < nData; v++)
                                args[nData - v - 1] = dataVals[v].getDouble(i);
                            res.setDouble(i, dblFun.apply(args));
                        }
                    }
                } 
            }
            else {
                if (nthreads < 2 || nElements < ConcurrencyUtils.getConcurrentThreshold()) 
                    for (long i = 0; i < nElements; i++) {
                        float[] args = new float[nData];
                        for (int v = 0; v < nData; v++)
                            args[nData - v - 1] = dataVals[v].getFloat(i);
                        res.setFloat(i, floatFun.apply(args));
                    }
                else {
                    Future[] threads = new Future[nthreads];
                    for (int j = 0; j < nthreads; j++) {
                        final long firstIdx = (j       * nElements) / nthreads;
                        final long lastIdx  = ((j + 1) * nElements) / nthreads;
                        threads[j] = ConcurrencyUtils.submit(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                for (long i = firstIdx; i < lastIdx; i++) {
                                    float[] args = new float[nData];
                                    for (int v = 0; v < nData; v++)
                                        args[nData - v - 1] = dataVals[v].getFloat(i);
                                    res.setFloat(i, floatFun.apply(args));
                                }
                            }
                        });
                    }
                    try {
                        ConcurrencyUtils.waitForCompletion(threads);
                    } catch (InterruptedException | ExecutionException ex) {
                        for (long i = 0; i < nElements; i++) {
                            float[] args = new float[nData];
                            for (int v = 0; v < nData; v++)
                                args[nData - v - 1] = dataVals[v].getFloat(i);
                            res.setFloat(i, floatFun.apply(args));
                        }
                    }
                }
            dataSeries.add(res);
            }
        }    
        return DataArray.create(new TimeData(timeSeries, dataSeries, timeSeries.get(0)), 1, "max_data", outUnit, null);
    }
        //</editor-fold>
}
