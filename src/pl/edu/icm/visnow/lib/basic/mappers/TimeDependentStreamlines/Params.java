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
package pl.edu.icm.visnow.lib.basic.mappers.TimeDependentStreamlines;

import pl.edu.icm.visnow.engine.core.ParameterEgg;
import pl.edu.icm.visnow.engine.core.ParameterType;
import pl.edu.icm.visnow.engine.core.Parameters;

/**
 *
 * @author Krzysztof S. Nowinski
 * University of Warsaw, ICM
 */
public class Params extends Parameters
{

    private boolean downsizeChanged = true;
    private boolean newTrajectoriesOnly = false;
    private static ParameterEgg[] eggs = new ParameterEgg[]{
        new ParameterEgg<Integer>("vectorComponent", ParameterType.dependent, -1),
        new ParameterEgg<int[]>("down", ParameterType.dependent, null),
        new ParameterEgg<Integer>("downsize", ParameterType.dependent, 100),
        new ParameterEgg<Float>("velocityCoeff", ParameterType.dependent, 1.f),
        new ParameterEgg<Float>("startTime", ParameterType.dependent, .0f),
        new ParameterEgg<Float>("startTrajectoriesTime", ParameterType.dependent, .0f),
        new ParameterEgg<Float>("endTime", ParameterType.dependent, 1.f),
        new ParameterEgg<Integer>("nTimeSteps", ParameterType.dependent, 100),
        new ParameterEgg<Integer>("nIntegrationSteps", ParameterType.dependent, 10)
    };

    public Params()
    {
        super(eggs);
        setValue("down", new int[]{5, 5, 5});
    }

    public int getDownsize()
    {
        return (Integer) getValue("downsize");
    }

    public void setDownsize(int downsize)
    {
        if (downsize != getDownsize())
            downsizeChanged = true;
        setValue("downsize", downsize);
    }

    public int[] getDown()
    {
        return (int[]) getValue("down");
    }

    public void setDown(int[] down)
    {
        int[] dwn = (int[]) getValue("down");
        for (int i = 0; i < dwn.length; i++)
            if (dwn[i] != down[i])
                downsizeChanged = true;
        setValue("down", down);
    }

    /**
     * Get velocity recomputation coefficient (geometry_unit/time_data_unit / vector_field_unit)
     *
     * @return the value of velocity recomputation coefficient
     */
    public float getVelocityCoeff()
    {
        return (Float) getValue("velocityCoeff");
    }

    /**
     * Set velocity recomputation coefficient
     *
     * @param velocityCoeff new velocity recomputation coefficient
     */
    public void setVelocityCoeff(float velocityCoeff)
    {
        setValue("velocityCoeff", velocityCoeff);
    }

    /**
     * Get start time
     *
     * @return the value of start time
     */
    public float getStartTime()
    {
        return (Float) getValue("startTime");
    }

    /**
     * Set start time
     *
     * @param startTime new start time
     */
    public void setStartTime(float startTime)
    {
        setValue("startTime", startTime);
    }

    /**
     * Get end time
     *
     * @return the value of end time
     */
    public float getEndTime()
    {
        return (Float) getValue("endTime");
    }

    /**
     * Set the value of end time
     *
     * @param endTime new value of end time
     */
    public void setEndTime(float endTime)
    {
        setValue("endTime", endTime);
    }

    /**
     * Get the number of start time steps
     *
     * @return the number of start time steps
     */
    public int getNTimeSteps()
    {
        return (Integer) getValue("nTimeSteps");
    }

    /**
     * Set the number of start time steps
     *
     * @param nTimeSteps new number of start time steps
     */
    public void setNTimeSteps(int nTimeSteps)
    {
        setValue("nTimeSteps", nTimeSteps);
    }

    /**
     * Get the number of integration steps
     *
     * @return the number of integration steps
     */
    public int getNIntegrationSteps()
    {
        return (Integer) getValue("nIntegrationSteps");
    }

    /**
     * Set the number of integration steps
     *
     * @param nIntegrationSteps new number of integration steps
     */
    public void setNIntegrationSteps(int nIntegrationSteps)
    {
        setValue("nIntegrationSteps", nIntegrationSteps);
    }

    /**
     * Get the value of vectorComponent
     *
     * @return the value of vectorComponent
     */
    public int getVectorComponent()
    {
        return (Integer) getValue("vectorComponent");
    }

    /**
     * Set the value of vectorComponent
     *
     * @param vectorComponent new value of vectorComponent
     */
    public void setVectorComponent(int vectorComponent)
    {
        setValue("vectorComponent", vectorComponent);
    }

    /**
     * Get start trajectories time
     *
     * @return the value of start time for trajectories
     */
    public float getStartTrajectoriesTime()
    {
        return (Float) getValue("startTrajectoriesTime");
    }

    /**
     * Set start time for trajectories
     *
     * @param startTrajectoriesTime new start time for trajectories
     */
    public void setStartTrajectoriesTime(float startTrajectoriesTime)
    {
        setValue("startTrajectoriesTime", startTrajectoriesTime);
        newTrajectoriesOnly = true;
        fireStateChanged();
    }

    public boolean isNewTrajectoriesOnly()
    {
        return newTrajectoriesOnly;
    }

    public void setNewTrajectoriesOnly(boolean newTrajectoriesOnly)
    {
        this.newTrajectoriesOnly = newTrajectoriesOnly;
    }

    public boolean isDowsizeChanged()
    {
        return downsizeChanged;
    }

    public void setDowsizeChanged(boolean dowsizeChanged)
    {
        this.downsizeChanged = dowsizeChanged;
    }

}
