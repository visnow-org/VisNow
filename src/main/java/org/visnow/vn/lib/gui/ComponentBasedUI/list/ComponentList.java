
//<editor-fold defaultstate="collapsed" desc=" license ">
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

package org.visnow.vn.lib.gui.ComponentBasedUI.list;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.visnow.jscic.DataContainer;
import org.visnow.jscic.DataContainerSchema;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jscic.dataarrays.DataArraySchema;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.utils.StringUpdatable;

public class ComponentList implements Cloneable, StringUpdatable
{

    public enum PreferredChangePolicy
    {
        ALWAYS_RESET,
        KEEP_ACCEPTABLE
    }

    protected DataContainerSchema containerSchema = null;
    protected String[] acceptableSchemaNames = null;
    protected String[] selectedSchemaNames = null;
    protected ComponentListUI ui = null;
    protected boolean active = true;
    protected boolean lastActive = true;

    protected Predicate<DataArraySchema> defaultSchemaAcceptor = daSchema -> true;
    protected Predicate<DataArraySchema> schemaAcceptor = defaultSchemaAcceptor;

    protected boolean acceptorOnly = false;
    
    protected Parameter parent = null;

    /**
     * indicates how the values are set when component preferredMinValue/preferredMaxValue change
     */
    protected PreferredChangePolicy preferredChangePolicy = PreferredChangePolicy.KEEP_ACCEPTABLE;
    
    protected boolean fireOnUpdate = true;
    /**
     * indicates if state change action is fired when a slider type widget is
     * moving
     */
    
    protected boolean oldComponentNameInvalid = true;
    
    protected String deferredParametersString = "";

    public ComponentList()
    {
    }
    
    /**
     * Standard constructor with all behavior definable
     * @param schemaAcceptor        lambda schema -> schema acceptable containing 
     * all component selection details
     * @param preferredChangePolicy subclass action taken if data daynamically change
     */
    public ComponentList(Predicate<DataArraySchema> schemaAcceptor,
                         PreferredChangePolicy preferredChangePolicy)
    {
        this.schemaAcceptor = schemaAcceptor;
        this.preferredChangePolicy = preferredChangePolicy;
    }

    public void setUI(ComponentListUI ui)
    {
        if (this.ui == ui)
            return;
        this.ui = ui;
        localUpdateUI();
    }
    
     /**
     * Simplified constructor with proper components, no null component allowed, no preferred names and default range reset behavior in subclasses
     * @param schemaAcceptor           lambda schema -> schema acceptable containing all component selection details
     * @param continuousUpdate         if true, sliders in subclasses will notify listeners dynamically 
     */
    public ComponentList(Predicate<DataArraySchema> schemaAcceptor)
    {
        this(schemaAcceptor, PreferredChangePolicy.KEEP_ACCEPTABLE);
    }

   /**
    * dynamically set component schema selection criteria
    * can be used e.g. for
    * schema -> schema.getVectorLength() == field.getTrueNSpace()
    * @param schemaAcceptor new lambda schema -> boolean accepted
    */
    public void setSchemaAcceptor(Predicate<DataArraySchema> schemaAcceptor) {
        this.schemaAcceptor = schemaAcceptor;
    }

    public void copyValuesFrom(ComponentList src)
    {
        setActive(false);
        schemaAcceptor = src.schemaAcceptor;
        containerSchema = src.containerSchema;
        acceptableSchemaNames = src.acceptableSchemaNames;
        selectedSchemaNames = src.selectedSchemaNames;
        if (ui != null)
            ui.update();
        restoreActive();
    }

    public void setParent(Parameter parent) {
        this.parent = parent;
    }

    public void setFireOnUpdate(boolean fireOnUpdate)
    {
        this.fireOnUpdate = fireOnUpdate;
    }

    public ComponentList fireOnUpdate(boolean fireOnUpdate)
    {
        this.fireOnUpdate = fireOnUpdate;
        return this;
    }

    public void setPolicy(PreferredChangePolicy policy)
    {
       this.preferredChangePolicy = policy;
    }

    public ComponentList policy(PreferredChangePolicy policy)
    {
       this.preferredChangePolicy = policy;
       return this;
    }

    public boolean isAcceptable(DataArray da)
    {
        return (da != null && schemaAcceptor.test(da.getSchema()));
    }

    public boolean isSchemaAcceptable(DataArraySchema daSchema)
    {
        return daSchema != null && schemaAcceptor.test(daSchema);
    }

    public DataContainerSchema getContainerSchema()
    {
        return containerSchema;
    }

    public void setContainerSchema(DataContainerSchema containerSchema)
    {
        if (containerSchema == null)
            return;
        this.containerSchema = containerSchema;
        List<String> tmp = new LinkedList<>();
        for (DataArraySchema cSch : containerSchema.getComponentSchemas())
            if (isSchemaAcceptable(cSch))
                tmp.add(cSch.getName());
        acceptableSchemaNames = new String[tmp.size()];
        acceptableSchemaNames = tmp.toArray(acceptableSchemaNames);
        tmp.clear();
        for (String selectedSchema : selectedSchemaNames) 
            for (String acceptableSchema : acceptableSchemaNames) 
                if (selectedSchema.equals(acceptableSchema))
                    tmp.add(acceptableSchema);
        selectedSchemaNames = new String[tmp.size()];
        selectedSchemaNames = tmp.toArray(selectedSchemaNames);
        if (ui != null) 
            ui.update();
    }

    public void setContainer(DataContainer container)
    {
        setContainerSchema(container.getSchema());
    }


    public String[] getSelectedSchemaNames()
    {
        return selectedSchemaNames;
    }

    public void setSelectedIndices(int[] ind)
    {
        selectedSchemaNames = new String[ind.length];
        for (int i : ind) 
            selectedSchemaNames[i] = acceptableSchemaNames[ind[i]];
    }

    public String[] getAcceptableSchemaNames()
    {
        return acceptableSchemaNames;
    }
    
    public DataArraySchema[] getSelectedSchemas()
    {
        DataArraySchema[] sch = new DataArraySchema[selectedSchemaNames.length];
        for (int i = 0; i < sch.length; i++) 
            sch[i] = containerSchema.getComponentSchema(selectedSchemaNames[i]);
        return sch;
    }

    protected void localUpdateUI()
    {
    }

    protected void localUpdateComponent()
    {
    }
    
    protected void reset()
    {

    }

    /**
     * Utility field holding list of ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> changeListenerList = new ArrayList<>();

    /**
     * Registers ChangeListener to receive events.
     *
     * @param listener The listener to register.
     */
    public synchronized void addChangeListener(ChangeListener listener)
    {
        changeListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     *
     * @param listener The listener to remove.
     */
    public synchronized void removeChangeListener(ChangeListener listener)
    {
        changeListenerList.remove(listener);
    }

    /**
     * Notifies all registered listeners about the event.
     * <p>
     */
    protected void fireStateChanged()
    {
        if (fireOnUpdate && active) {
            ChangeEvent e = new ChangeEvent(this);
            for (ChangeListener listener : changeListenerList)
                listener.stateChanged(e);
        }
    }

    /**
     * Utility field holding list of ChangeListeners.
     */
    protected transient ArrayList<ChangeListener> uiListenerList = new ArrayList<>();

    /**
     * Registers ChangeListener to receive events.
     *
     * @param listener The listener to register.
     */
    public synchronized void addUIChangeListener(ChangeListener listener)
    {
        uiListenerList.add(listener);
    }

    /**
     * Removes ChangeListener from the list of listeners.
     *
     * @param listener The listener to remove.
     */
    public synchronized void removeUIChangeListener(ChangeListener listener)
    {
        uiListenerList.remove(listener);
    }

    /**
     * Notifies all registered listeners about the event.
     * <p>
     */
    protected void updateUIs()
    {
        ChangeEvent e = new ChangeEvent(this);
        for (ChangeListener listener : uiListenerList)
            listener.stateChanged(e);
    }

    protected ChangeListener localListener = null;

    public void setActive(boolean active)
    {
        lastActive = this.active;
        this.active = active;
    }

    public void restoreActive()
    {
        active = lastActive;
    }

    @Override
    public String toString()
    {
        StringBuilder b = new StringBuilder();
        for (String selectedchema : selectedSchemaNames)
            b.append(selectedchema).append(" ");
        return b.toString();
    }

    @Override
    public void updateFromString(String s)
    {
        if (s == null || s.isEmpty())
            return;
        if (containerSchema != null) {
            String[] names = s.trim().split(" ");
            List<String> tmp = new LinkedList<>();
            for (String name : names)
                for (String acceptableSchema : acceptableSchemaNames) 
                    if (name.equals(acceptableSchema))
                        tmp.add(acceptableSchema);
            selectedSchemaNames = new String[tmp.size()];
            selectedSchemaNames = tmp.toArray(selectedSchemaNames);
            if (ui != null)
                ui.update();
        }
        else
            deferredParametersString = s;
    }

    @Override
    public ComponentList clone()
    {
        ComponentList cloned = new ComponentList();
        cloned.schemaAcceptor = schemaAcceptor;
        return cloned;
    }

}
