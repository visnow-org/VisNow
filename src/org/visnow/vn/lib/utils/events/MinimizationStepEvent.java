//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
//</editor-fold>

package org.visnow.vn.lib.utils.events;

import java.util.*;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class MinimizationStepEvent extends EventObject
{

    protected static final long serialVersionUID = 3936955629015878704L;
    protected int stepNumber;
    protected double value;
    protected double gradientNorm;
    protected double avgStep;
    protected double maxStep;
    protected int nExtrapolations;
    protected int nBacksteps;
    protected int nInterpolations;
    protected String[] varNames;
    protected double[] variables;
    protected boolean forceRefresh = false;

    public MinimizationStepEvent(Object source,
                                 int stepNumber,
                                 double value, double gradientNorm,
                                 double avgStep, double maxStep,
                                 int nExtrapolations, int nBacksteps, int nInterpolations,
                                 String[] varNames, double[] variables,
                                 boolean forceRefresh)
    {
        super(source);
        this.stepNumber = stepNumber;
        this.value = value;
        this.gradientNorm = gradientNorm;
        this.avgStep = avgStep;
        this.maxStep = maxStep;
        this.nExtrapolations = nExtrapolations;
        this.nBacksteps = nBacksteps;
        this.nInterpolations = nInterpolations;
        this.varNames = varNames;
        this.variables = variables;
        this.forceRefresh = forceRefresh;
    }

    public MinimizationStepEvent(Object source,
                                 int stepNumber,
                                 double value, double gradientNorm,
                                 double avgStep, double maxStep,
                                 int nExtrapolations, int nBacksteps, int nInterpolations, boolean forceRefresh)
    {
        this(source, stepNumber,
             value, gradientNorm, avgStep, maxStep,
             nExtrapolations, nBacksteps, nInterpolations,
             null, null, forceRefresh);
    }

    public MinimizationStepEvent(Object source,
                                 int stepNumber,
                                 double value, double gradientNorm,
                                 double avgStep, double maxStep,
                                 int nExtrapolations, int nBacksteps, int nInterpolations,
                                 String[] varNames, double[] variables)
    {
        this(source, stepNumber,
             value, gradientNorm, avgStep, maxStep,
             nExtrapolations, nBacksteps, nInterpolations,
             varNames, variables, false);
    }

    public double getValue()
    {
        return value;
    }

    public double getGradientNorm()
    {
        return gradientNorm;
    }

    public int getNExtrapolations()
    {
        return nExtrapolations;
    }

    public int geNBacksteps()
    {
        return nBacksteps;
    }

    public int getNInterpolations()
    {
        return nInterpolations;
    }

    public int getStepNumber()
    {
        return stepNumber;
    }

    public double getAvgStep()
    {
        return avgStep;
    }

    public double getMaxStep()
    {
        return maxStep;
    }

    public String[] getVarNames()
    {
        return varNames;
    }

    public double[] getVariables()
    {
        return variables;
    }

    @Override
    public String toString()
    {
        return "MinimizationStepEvent step = " + stepNumber + " val = " + value + "   gradientNorm = " + gradientNorm;
    }

    public String toLongStringHeader()
    {
        return "step\tenergy\tavgGrad\tavgStep\tmaxStep\txt\tbk\tin";
    }

    public String toLongString()
    {
        return "" + stepNumber + "\t" + value + "\t" + gradientNorm + "\t" + avgStep + "\t" + maxStep + "\t" + nExtrapolations + "\t" + nBacksteps + "\t" + nInterpolations;
    }

    public String formatted()
    {
        return String.format("%4d %10.5e %10.5e %10.5f %10.5f %3d %3d%3d",
                             stepNumber, value, gradientNorm, avgStep, maxStep, nExtrapolations, nBacksteps, nInterpolations);
    }

    /**
     * @return the forceRefresh
     */
    public boolean isForceRefresh()
    {
        return forceRefresh;
    }

    /**
     * @param forceRefresh the forceRefresh to set
     */
    public void setForceRefresh(boolean forceRefresh)
    {
        this.forceRefresh = forceRefresh;
    }
}
