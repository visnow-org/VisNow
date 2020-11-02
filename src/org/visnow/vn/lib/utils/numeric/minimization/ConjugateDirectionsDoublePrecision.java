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
 
package org.visnow.vn.lib.utils.numeric.minimization;

import static org.apache.commons.math3.util.FastMath.*;
import java.util.ArrayList;
import java.util.Arrays;
import org.visnow.vn.lib.utils.events.MinimizationStepEvent;
import org.visnow.vn.lib.utils.events.MinimizationStepListener;


/**
 *
 * @author Bartosz Borucki (babor@icm.edu.pl) University of Warsaw, 
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 * 
 */
public class ConjugateDirectionsDoublePrecision
{

    private static final double GOLDEN_RATIO = (1.0 + Math.sqrt(5))/2.0;
    private int size;
    private double[] pta = null;
    private double[] ptb = null;
    private double[] ptc = null;
    private double[] ptd = null;
    private double[] ptm = null;
    private double[] ptFirstDirection = null;
    private double[][] directions = null;
    private int nextra, ninterp, nbackst;
    private int totalExtra, totalInterp, totalBackst, stepNumber;
    private boolean running = true;
    private boolean paused = false;
    private boolean oneStep = false;
    private ConjugateDirectionsParameters params = null;

    /**
     * Creates a new instance of ConjugateDirectionsDoublePrecision
     */
    public ConjugateDirectionsDoublePrecision()
    {
    }

    public ConjugateDirectionsDoublePrecision(int size)
    {
        this.size = size;
        directions = new double[size][size];
        pta = new double[size];
        ptb = new double[size];
        ptc = new double[size];
        ptd = new double[size];
        ptm = new double[size];
        ptFirstDirection = new double[size];
    }

    public ConjugateDirectionsDoublePrecision(double[] pt0)
    {
        this(pt0.length);
    }

    public ConjugateDirectionsDoublePrecision(ConjugateDirectionsParameters params)
    {
        this.params = params;
    }

    public ConjugateDirectionsDoublePrecision(ConjugateDirectionsParameters params, int size)
    {
        this.params = params;
        this.size = size;
        directions = new double[size][size];
        pta = new double[size];
        ptb = new double[size];
        ptc = new double[size];
        ptd = new double[size];
        ptm = new double[size];
        ptFirstDirection = new double[size];
    }

    public ConjugateDirectionsDoublePrecision(ConjugateDirectionsParameters params, double[] pt0)
    {
        this(params, pt0.length);
    }

    double[] linearCombination(double[] w, double a, double[] w1, double b, double[] w2)
    {
        if (w1.length != w2.length)
            return null;
        if (w == null || w.length != w1.length)
            w = new double[w1.length];
        for (int i = 0; i < w1.length; i++)
            w[i] = a * w1[i] + b * w2[i];
        return w;
    }

    double getNorm(double[] w)
    {
        double d, norm = 0;
        for (int i = 0; i < w.length; i++) {
            norm += w[i]*w[i];
        }
        return Math.sqrt(norm);
    }
    
    private void halfway(double[] dst, double[] p1, double[] p2)
    {
        for (int i = 0; i < dst.length; i++) {
            dst[i] = (p1[i]+p2[i])/2;
        }
    }

    double[] mv(double[] w1, double[] w2)
    {
        if (w1.length != w2.length)
            w1 = new double[w2.length];
        System.arraycopy(w2, 0, w1, 0, w2.length);
        return w1;
    }


    /**
     *
     * @param pt0           - starting point
     * @param v0            - value in the starting point
     * @param vseek         - direction of the seek
     * @param eps           - precision parameter
     * @param maxLinInterp  - maximum limit of iterations down
     * @param maxLinExtrap  - maximum limit of iterations up
     * @param h             - initial step
     * @param gradVal       - value function
     * <p>
     * @return 1 if minimum has been found 0 if minimum was approximated after maxLinInterp steps 
     * or -1 if maxLinExtrap steps was reached
     */
    int linearMinimization(double[] pt0, double[] v0, double[] vseek,
                           double eps, int maxLinInterp, int maxLinExtrap, double[] h,
                           GradValDP gradVal)
    {
        double new_coeff, wa, wb, wc, wd, baDist;
        new_coeff = h[0];
        wc = 0;
        nextra = ninterp = 1;
        nbackst = 0;
        mv(pta,pt0);
        
        linearCombination(ptb, 1.0, pt0, new_coeff, vseek);
        baDist = new_coeff;
        if(baDist < eps) {
            halfway(pt0, pta, ptb);
            v0[0] = gradVal.computeValGrad(pt0, null); 
            return 1;       
        }
        
        while(true) {
            linearCombination(ptc, 1.0, ptb, -baDist/GOLDEN_RATIO, vseek);
            linearCombination(ptd, 1.0, pta,  baDist/GOLDEN_RATIO, vseek);
            wa = gradVal.computeValGrad(pta, null);
            wb = gradVal.computeValGrad(ptb, null);
            wc = gradVal.computeValGrad(ptc, null);
            wd = gradVal.computeValGrad(ptd, null);

            if((wa < wc && wc < wd && wd < wb) || (wa < wc && wa < wd && wa < wb)) {
                //we're uphill no minimum in a,b
                //or wa is lowest but almost uphill
                mv(ptb,ptc);
                wb = wc;
                linearCombination(pta, 1.0, ptb, -new_coeff, vseek);
                baDist = new_coeff;
                nextra++;
            } else if((wa > wc && wc > wd && wd > wb) || (wb < wd && wb < wc && wb < wa)) {
                //we're downhill, no minimum in a,b
                //or wb is lowest but almost downhill
                mv(pta,ptd);
                wa = wd;
                linearCombination(ptb, 1.0, pta, new_coeff, vseek);
                baDist = new_coeff;
                nextra++;
            } else if(wc > wa && wd > wa && wc > wb && wd > wb) {
                //we're concave, maximum in a,b,, probably no minimum
                if(wc > wd) {
                    //move right
                    mv(pta, ptc);    
                    linearCombination(ptb, 1.0, ptb, new_coeff, vseek);
                } else {
                    //move left
                    mv(ptb, ptd);
                    linearCombination(pta, 1.0, pta, -new_coeff, vseek);        
                }
                baDist = baDist/GOLDEN_RATIO + new_coeff;
                nextra++;
            } else {
                //we're good
                break;
            }
            
            if(nextra > maxLinExtrap) {
                if(wa < wb) {
                    mv(pt0, pta);
                    v0[0] = wa;
                } else {
                    mv(pt0,ptb);
                    v0[0] = wb;
                }
                return -1;
            }
        }
        

        for (ninterp = 0; ninterp < maxLinInterp; ninterp++) {
            if(baDist < eps) {
                halfway(pt0, pta, ptb);
                v0[0] = gradVal.computeValGrad(pt0, null); 
                return 1;       
            }
            
            if(wc < wd) {
                mv(ptb, ptd);
                mv(ptd, ptc);
                wb = wd;
                wd = wc;
                baDist = baDist/GOLDEN_RATIO;
                linearCombination(ptc, 1.0, ptb, -baDist/GOLDEN_RATIO, vseek);
                wc = gradVal.computeValGrad(ptc, null);    
            } else {
                mv(pta, ptc);
                mv(ptc, ptd);
                wa = wc;
                wc = wd;
                baDist = baDist/GOLDEN_RATIO;
                linearCombination(ptd, 1.0, pta,  baDist/GOLDEN_RATIO, vseek);
                wd = gradVal.computeValGrad(ptd, null);                 
            }
        }
        
        System.out.println("max interpolations exceeded");
        halfway(pt0, ptc, ptd);
        v0[0] = gradVal.computeValGrad(pt0, null); 
        return 0;
    }

    public boolean minimum_cd(double[] point, double[] val, double[] h,
                              int[] restartSchedule, int maxLinInterp,
                              GradValDP gradVal)
    {
        if (params == null)
            return false;
        return minimum_cd(point, val,
                          params.getLinearMinimizationPrecision(),
                          params.getMaxCoordMoveToExit(),
                          h, restartSchedule, maxLinInterp, gradVal);
    }

    /**
     * @param point           starting point for minimization
     * @param val             on return, min value found
     * @param eps1            precision of linear minimization
     * @param eps2            success only if movement <lt>eps2 in last 5 steps
     * @param h               h[0] - initial search step in pt space
     * @param restartSchedule max number of restarts (direction resets) (not used yet)
     * @param maxLinInterp    max number of spline interpolations in linear search
     * @param gradVal         an object implementing GradValDP interface providing values
     *                        of minimized function
     * <p>
     * @return
     */
    public boolean minimum_cd(double[] point, double[] val,
                              double eps1, double eps2, double[] h,
                              int[] restartSchedule, int maxLinInterp, GradValDP gradVal)
    {
        return minimum_cd(point, val, eps1, eps2, 5, h, CD_DIRECTION.POWELL_MODIFIED, restartSchedule, maxLinInterp, gradVal);
    }
    
    public static enum CD_DIRECTION {POWELL_1964, POWELL_MODIFIED};
    
    /**
     * @param point                 starting point for minimization
     * @param val                   on return, min value found
     * @param eps1                  precision of linear minimization
     * @param eps2                  success only if movement <lt>eps2 in last nLast steps
     * @param nLast                 number of last steps validated across eps and eps2
     * @param h                     h[0] - initial search step in pt space
     * @param direction_algorithm   algorithm for new direction computation (original POWELL_1964, or POWELL_MODIFIED)
     * @param restartSchedule       max number of restarts (direction resets) (not used yet)
     * @param maxLinInterp          max number of spline interpolations in linear search
     * @param gradVal               an object implementing GradValDP interface providing values
     *                              of minimized function
     * <p>
     * @return
     */
    public boolean minimum_cd(double[] point, double[] val,
                              double eps1, double eps2, int nLast, double[] h, CD_DIRECTION direction_algorithm,
                              int[] restartSchedule, int maxLinInterp, GradValDP gradVal)
    {
        double[] w0 = new double[1];
        double[] lastMaxSteps = new double[nLast];
        double[] lastValues = new double[size+1];
        int exceeds = 0;
        double dis, maxDiff;
        boolean forceRefresh = false;
        totalExtra = totalInterp = totalBackst = 0;
        nextra = ninterp = nbackst = 0;
        for (int j = 0; j < lastMaxSteps.length; j++)
            lastMaxSteps[j] = Double.MAX_VALUE;
        for (int restarts = 0; restarts < restartSchedule.length && running; restarts++) {
            for (int j = 0; j < lastMaxSteps.length; j++)
                lastMaxSteps[j] = Double.MAX_VALUE;
            if (restartSchedule[restarts] <= 0)
                break;
            w0[0] = gradVal.computeValGrad(point, null);
            fireMinimizationStepChanged(0, w0[0], 0, 0, 0, 0, 0, 0, forceRefresh);
            //init directions
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    directions[i][j] = (i==j ? 1.0 : 0.0);
                }
            }
            mv(ptm, point);
            int currentDirection = 0;
            boolean newDirection = false;
            for (stepNumber = 1; stepNumber <= restartSchedule[restarts] && running; stepNumber++) {
                //System.out.println("step number = "+stepNumber+" rs = "+restartSchedule[restarts]);
                
                while (!oneStep && paused)
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ex) {
                    }
                if (oneStep)
                    forceRefresh = true;
                oneStep = false;

                
                if(currentDirection == 0) {
                    mv(ptFirstDirection, point);
                    Arrays.fill(lastValues, 0);
                    lastValues[0] = w0[0];
                }              
                
                int s = linearMinimization(ptm, w0, directions[currentDirection], eps1, maxLinInterp, maxLinInterp, h, gradVal);
                lastValues[currentDirection+1] = w0[0];
//              Do not delete this comment! To be decided if we shall leave it or not.                  
//                if (s != 1) {
//                    exceeds++;
//
//                    for (int j = 0; j < lastMaxSteps.length; j++)
//                        lastMaxSteps[j] = Double.MAX_VALUE;
//                    w0[0] = gradVal.computeValGrad(point, null);
//                    fireMinimizationStepChanged(0, w0[0], 0, 0, 0, 0, 0, 0, forceRefresh);
//                    if(s == 0)
//                        h[0] /= 10;
//                    else
//                        h[0] *= 10;
//                    for (int i = 0; i < size; i++) {
//                        for (int j = 0; j < size; j++) {
//                            directions[i][j] = (i==j ? 1.0 : 0.0);
//                        }
//                    }
//                    mv(ptm, point);
//
//                    if (exceeds > 3) {
//                        break;
//                    }
//                    continue;
//                }

                dis = maxDiff = 0;
                for (int i = 0; i < size; i++) {
                    dis += (ptm[i] - point[i]) * (ptm[i] - point[i]);
                    if (abs(ptm[i] - point[i]) > maxDiff)
                        maxDiff = abs(ptm[i] - point[i]);
                }
                mv(point, ptm);
                double avgStep = Math.sqrt(dis / size);
                for (int j = 0; j < lastMaxSteps.length - 1; j++) {
                    lastMaxSteps[j] = lastMaxSteps[j + 1];
                }
                lastMaxSteps[lastMaxSteps.length - 1] = maxDiff;
                boolean readyToExit = true;
                for (int j = 0; j < lastMaxSteps.length; j++)
                    if (lastMaxSteps[j] > eps2) 
                        readyToExit = false;

                fireMinimizationStepChanged(stepNumber, w0[0], 0,
                                            avgStep, maxDiff, nextra, nbackst, ninterp + 1, forceRefresh);
                totalExtra += nextra;
                totalBackst += nbackst;
                totalInterp += ninterp + 1;
                if (readyToExit) {
                    w0[0] = gradVal.computeValGrad(point, null);
                    val[0] = w0[0];
                    fireMinimizationStepChanged(stepNumber, w0[0], 0,
                                                avgStep, maxDiff, nextra, nbackst, ninterp + 1, true);
                    return true;
                }
                
                currentDirection++;
                if(currentDirection == directions.length) {
                    if(newDirection) {
                        //new direction done
                        newDirection = false;
                        currentDirection = 0;
                    } else {
                        //all directions done
                        switch(direction_algorithm) {
                            case POWELL_1964:
                                //new direction v1 - basic 1964 Powell's method
                                for (int i = 0; i < directions.length-1; i++) {
                                    //move directions and drop first direction
                                    System.arraycopy(directions[i+1], 0, directions[i], 0, directions[i].length);
                                }
                                //calculate new direction
                                for (int i = 0; i < size; i++) {
                                    directions[directions.length-1][i] = point[i]-ptFirstDirection[i];
                                }
                                currentDirection = directions.length-1;
                                newDirection = true;                                
                                break;
                            default:
                            case POWELL_MODIFIED:
                                //new direction v2 - modified 1964 Powell's method
                                //(ii)
                                double delta = 0;
                                int m = -1;
                                for (int i = 1; i < lastValues.length; i++) {
                                    double diff = lastValues[i-1]-lastValues[i];
                                    if(diff > delta) {
                                        delta = diff;
                                        m = i-1;
                                    }
                                }
                                //(iii), reuse pta array
                                linearCombination(pta, 2.0, point, -1, ptFirstDirection);
                                double f3 = gradVal.computeValGrad(pta, null); 
                                double f1 = lastValues[0];
                                double f2 = lastValues[lastValues.length-1];
                                //(iv)
                                if(f3 >= f1 || (f1 - 2*f2 + f3)*(f1-f2-delta)*(f1-f2-delta) >= delta*(f1-f3)*(f1-f3)/2) {
                                    //use old directions
                                    currentDirection = 0;
                                    newDirection = false;
                                } else {                            
                                    //create new direction v2
                                    //move directions and drop m-th direction (with largest gain)
                                    //keep directions from 0 to m-1
                                    //drop m-th
                                    for (int i = m; i < directions.length-1; i++) {  
                                        System.arraycopy(directions[i+1], 0, directions[i], 0, directions[i].length);
                                    }
                                    //calculate new direction
                                    for (int i = 0; i < size; i++) {
                                        directions[directions.length-1][i] = point[i]-ptFirstDirection[i];
                                    }
                                    currentDirection = directions.length-1;
                                    newDirection = true;
                                }                                
                                break;
                        }
                    }
                }
                forceRefresh = false;
            }
        }
        w0[0] = gradVal.computeValGrad(point, null);
        val[0] = w0[0];
        return false;
    }

    public int getStepNumber()
    {
        return stepNumber;
    }

    public void setRunning(boolean running)
    {
        this.running = running;
    }

    public void setPaused(boolean paused)
    {
        this.paused = paused;
    }

    public void setOneStep(boolean step)
    {
        this.oneStep = step;
    }

    public int getTotalBackst()
    {
        return totalBackst;
    }

    public int getTotalExtra()
    {
        return totalExtra;
    }

    public int getTotalInterp()
    {
        return totalInterp;
    }

    /**
     * Utility field holding list of ChangeListeners.
     */
    private transient ArrayList<MinimizationStepListener> MinimizationStepListenerList
        = new ArrayList<MinimizationStepListener>();

    /**
     * Registers MinimizationStepListener to receive events.
     *
     * @param listener The listener to register.
     */
    public synchronized void addMinimizationStepListener(MinimizationStepListener listener)
    {
        MinimizationStepListenerList.add(listener);
    }

    /**
     * Removes MinimizationStepListener from the list of listeners.
     *
     * @param listener The listener to remove.
     */
    public synchronized void removeMinimizationStepListener(MinimizationStepListener listener)
    {
        MinimizationStepListenerList.remove(listener);
    }

    /**
     * Notifies all registered listeners about the event.
     *
     * @param step
     * @param value
     * @param gradientNorm
     * @param avgStep
     * @param maxStep
     * @param nExtrapolations
     * @param nBacksteps
     * @param nInterpolations
     * @param forceRefresh
     */
    public void fireMinimizationStepChanged(int step,
                                            double value, double gradientNorm,
                                            double avgStep, double maxStep,
                                            int nExtrapolations, int nBacksteps, int nInterpolations, boolean forceRefresh)
    {
        MinimizationStepEvent e = new MinimizationStepEvent(this, step, value, gradientNorm,
                                                            avgStep, maxStep,
                                                            nExtrapolations, nBacksteps, nInterpolations, forceRefresh);
        for (MinimizationStepListener listener : MinimizationStepListenerList)
            listener.minimizationStepChanged(e);
    }


}
