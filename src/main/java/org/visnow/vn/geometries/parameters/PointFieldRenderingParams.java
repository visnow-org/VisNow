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

package org.visnow.vn.geometries.parameters;

import java.awt.Color;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import javax.swing.event.ChangeEvent;
import org.apache.commons.math3.util.FastMath;
import org.jogamp.vecmath.Color3f;
import org.visnow.jlargearrays.LogicLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.vn.geometries.gui.PointFieldRenderingGUI;
import org.visnow.vn.geometries.objects.generics.OpenAppearance;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.RenderEventListener;
import org.visnow.vn.lib.gui.ComponentBasedUI.subset.ComponentValueSubsetParams;
import org.visnow.vn.lib.gui.FieldBasedUI.DownsizeUI.DownsizeParams;
import static org.visnow.vn.lib.utils.field.subset.LogicSelectionFromComponent.*;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 * <p>
 * Parameters controlling the selection criteria (by index, by named subset or by component values range),
 * amount of displayed (sampled) points and geometric point size
 *
 * Contains reference to the GUI
 */
public class PointFieldRenderingParams
{
    public enum Selection
    {
        INDEX    ("index"),
        SUBSET   ("category/subset");

        private final String name;

        private Selection(String name)
        {
            this.name = name;
        }

        @Override
        public String toString()
        {
            return name;
        }
    };

    protected PointField        inField;

    protected long                 nFieldNodes          = 1000;
    protected double               displayRatio         = 1;
    protected int                  nNodes               = 0;


    protected Selection            selectBy             = Selection.INDEX;
    protected long                 nPreselectedNodes    = 1000;

    protected long                 from                 = 0;
    protected long                 to                   = 100;
    protected ComponentValueSubsetParams valSubset      = new ComponentValueSubsetParams();

    protected Selection            lastSelectBy         = Selection.INDEX;
    protected long                 lastFrom             = 0;
    protected long                 lastTo               = 100;
    protected int                  lastSubsetComponent  = 0;
    protected boolean[]            lastSubsetActive     = null;
    protected int                  lastComponent        = 0;
    protected float                lastLow              = 0;
    protected float                lastUp               = 100;
    protected long                 lastPreselectedNodes = 1000;

    protected boolean              outline              = false;

    protected String               name                 = "";

    protected OpenAppearance       appearance           = new OpenAppearance();
    protected Color                color                = null;

    protected boolean              active               = true;
    protected boolean              silent               = false;

    protected LogicLargeArray       preselection;
    protected long[]               preselectionIndices;
    protected int sampleStart                           = 0;
    protected long[]               selection;

    protected PointFieldRenderingGUI gui             = null;


    /**
     * Creates a new instance of RenderingParams
     */
    public PointFieldRenderingParams()
    {
        valSubset.addChangeListener((ChangeEvent e) -> {
            if (!silent)
                updatePreselection();
            fireStateChanged(RenderEvent.GEOMETRY);
        });
        appearance.getPointAttributes().setPointSize(1);
    }

    public PointField getInField()
    {
        return inField;
    }

    /**
     * sets data of  the displayed field
     * @param inField a point field to be displayed
     */
    public void setField(Field inField)
    {
        this.inField = (PointField)inField;
        nFieldNodes =  inField.getNNodes();
        preselection =    new LogicLargeArray(nFieldNodes, true);
        valSubset.setContainer(inField);
        nNodes = (int)Math.min(1e6, nFieldNodes);
        nPreselectedNodes = inField.getNNodes();
    }

    public long[] getSelection() {
        return selection;
    }


    private void updatePreselection()
    {
        switch (selectBy) {
        case INDEX:
            for (long i = 0; i < (from * nFieldNodes) / 100; i++)
                preselection.setBoolean(i, false);
            for (long i = (from * nFieldNodes) / 100; i < (to * nFieldNodes) / 100; i++)
                preselection.setBoolean(i, true);
            for (long i = (to * nFieldNodes) / 100; i < preselection.length(); i++)
                preselection.setBoolean(i, false);
            nPreselectedNodes = ((to - from) * nFieldNodes) / 100;
            break;
        case SUBSET:
            nPreselectedNodes = 0;
            preselection =  generateMask(valSubset, inField, preselection);
            for (long i = 0; i < nFieldNodes; i++)
                if (preselection.getBoolean(i))
                    nPreselectedNodes += 1;
            break;
        }
        if (gui != null)
            gui.showPreselection(nPreselectedNodes);
        preselectionIndices = DownsizeParams.sampleSubset(preselection, nPreselectedNodes, nNodes);
        updateSelection();
    }

    public void updateSelection()
    {
        selection = new long[FastMath.min(preselectionIndices.length, nNodes)];
        for (int i = 0, j = sampleStart; i < selection.length; i++, j++)
            selection[i] = preselectionIndices[j % preselectionIndices.length];
        fireStateChanged(RenderEvent.GEOMETRY);
    }

    public void restartSample()
    {
        sampleStart = (int)(FastMath.random() * preselectionIndices.length);
        updateSelection();
    }

    public void setSelectBy(Selection selectBy)
    {
        this.selectBy = selectBy;
        updatePreselection();
    }


    /**
     * setter for node index range
     * @param from lower index of displayed nodes (as per cent of field size
     * @param to   upper index of displayed nodes (as per cent of field size
     * generates new point selection and fires redisplay
     */
    public void setFromTo(int from, int to) {
        this.from = from;
        this.to = to;
        updatePreselection();
    }

    /**
     * called by the GUI when subset selection is updated
     * generates new point selection and fires redisplay
     */
    public void updateSubsetActive()
    {
        updatePreselection();
    }

    public ComponentValueSubsetParams getValSubset()
    {
        return valSubset;
    }


    public PointFieldRenderingGUI getGui()
    {
        return gui;
    }


    public void setGui(PointFieldRenderingGUI gui)
    {
        this.gui = gui;
    }

    @Override
    public String toString()
    {
        StringBuilder s = new StringBuilder();
        return s.toString();
    }

    /**
     * Getter for property color.
     * <p>
     * @return Value of property color.
     */
    public Color getColor()
    {
        if (color != null)
            return color;
        return Color.LIGHT_GRAY;
    }

    public Color3f getColor3f()
    {
        Color3f c = new Color3f();
        appearance.getColoringAttributes().getColor(c);
        return c;
    }

    /**
     *
     * @return true if the outline box is drawn
     */
    public boolean isOutline() {
        return outline;
    }

    /**
     * setter for outline box draw
     * fires redisplay
     * @param outline true if outline box is drawn
     */
    public void setOutline(boolean outline) {
        this.outline = outline;
        fireStateChanged(RenderEvent.GEOMETRY);
    }

    /**
     * getter for number of requested nodes
     * @return requested number of displayed nodes
     */
    public long getNNodes() {
        return nNodes;
    }

    /**
     * setting number of nodes selected by the user
     * @param nNodes
     */
    public void setNDisplayedNodes(int nNodes)
    {
        this.nNodes = nNodes;
        updateSelection();
        fireStateChanged(RenderEvent.GEOMETRY);
    }

    public Selection getSelectBy()
    {
        return selectBy;
    }

    public long getNPreselectedNodes()
    {
        return nPreselectedNodes;
    }

    public OpenAppearance getAppearance()
    {
        return appearance;
    }

    /**
     * Setter for property color.
     * <p>
     * @param color New value of property color.
     */

    public void setColor(Color color)
    {
        float[] fC = new float[3];
        color.getColorComponents(fC);
        this.color = color;
        Color3f color3f = new Color3f(fC);
        appearance.getColoringAttributes().setColor(color3f);
        fireStateChanged(RenderEvent.COLORS);
    }

    /**
     * getter of the point size (in pixels)
     * @return point size (in pixels)
     */
    public float getPointSize()
    {
        return appearance.getPointAttributes().getPointSize();
    }


    public void setPointSize(float pointSize)
    {
        appearance.getLineAttributes().setLineWidth(pointSize / 10f);
        appearance.getPointAttributes().setPointSize(pointSize / 10f);
        fireStateChanged(RenderEvent.APPEARANCE);
    }

    /**
     * Utility field holding list of RenderEventListeners.
     */
    private final ArrayList<RenderEventListener> renderEventListenerList
        = new ArrayList<>();

    /**
     * Registers RenderEventListener to receive events.
     * <p>
     * @param listener The listener to register.
     */

    public synchronized void addRenderEventListener(RenderEventListener listener)
    {
        if (!renderEventListenerList.contains(listener))
            renderEventListenerList.add(listener);
    }

    /**
     * Removes RenderEventListener from the list of listeners.
     * <p>
     * @param listener The listener to remove.
     */

    public synchronized void removeRenderEventListener(RenderEventListener listener)
    {
        renderEventListenerList.remove(listener);
    }

    /**
     * Notifies all registered listeners about the event.
     *
     * @param change
     */
    public final void fireStateChanged(int change)
    {
        if (!active)
            return;
        RenderEvent e = new RenderEvent(this, change);
        try {
            for (RenderEventListener renderEventListener : renderEventListenerList)
                renderEventListener.renderExtentChanged(e);
        } catch (ConcurrentModificationException exc) {
        }
    }

    public void setActive(boolean active)
    {
        this.active = active;
    }

    public String[] valuesToStringArray()
    {
        ArrayList<String> res = new ArrayList<>();
            res.add("pointSize: " + appearance.getLineAttributes().getLineWidth());

        String[] r = new String[res.size()];
        for (int i = 0; i < r.length; i++)
           r[i] = res.get(i);
        return r;
    }

    public void restoreValuesFrom(String[] saved)
    {
        for (String line : saved)
            if (line.trim().startsWith("pointSize:")) {
                try {
                    appearance.getLineAttributes().setLineWidth(Float.parseFloat(line.trim().split(" *:* +")[1]));
                }catch (Exception e) {}
            }
        if (gui != null)
            gui.updateDataValuesFromParams();
    }

}
