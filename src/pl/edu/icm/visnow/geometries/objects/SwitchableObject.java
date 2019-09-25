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

package pl.edu.icm.visnow.geometries.objects;

import org.apache.log4j.Logger;
import org.jogamp.java3d.MultipleParentException;
import org.jogamp.java3d.Switch;
import pl.edu.icm.visnow.geometries.events.TransformEvent;
import pl.edu.icm.visnow.geometries.events.TransformListener;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;

/**
 *
 * @author know
 */


public class SwitchableObject extends GeometryObject
{
    protected GeometryObject  baseObject        = new GeometryObject("local base root");
    protected GeometryObject  alternateObject   = new GeometryObject("local alternate root");
    protected OpenBranchGroup baseGeometry      = baseObject.getGeometryObj();
    protected OpenBranchGroup alternateGeometry = alternateObject.getGeometryObj();
    protected Switch objSwitch = new Switch();
    protected int currentSwitchPosition = 0;
    private static final Logger LOGGER = Logger.getLogger(SwitchableObject.class);
    /**
     * Creates a new instance of GeometryObject
     * <p>
     * @param name      object name
     * @param timestamp timestamp used for rendering synchronization
     */
    public SwitchableObject(String name, int timestamp)
    {
        id = timestamp;
        this.name = name + ":" + id;
        outObj.setUserData(this);
        objSwitch.addChild(baseGeometry);
        objSwitch.addChild(alternateGeometry);
        objSwitch.setWhichChild(0);
        transformObj.addChild(objSwitch);
        outObj.setName(name);
        outObj2DStruct.setName(name);

        currentTransformListener = new TransformListener()
        {
            @Override
            public void transformChanged(TransformEvent e)
            {
                updateExtents();
            }
        };
        currentTransform.addTransformListener(currentTransformListener);
    }

    public SwitchableObject(String name)
    {
        this(name, timeStamp);
        timeStamp += 1;
    }

    public SwitchableObject()
    {
        this("object");
    }
    
    

    public OpenBranchGroup getBaseGeometry() {
        return baseGeometry;
    }

    public OpenBranchGroup getAlternateGeometry() {
        return alternateGeometry;
    }

    public GeometryObject getBaseObject() {
        return baseObject;
    }

    public GeometryObject getAlternateObject() {
        return alternateObject;
    }

    public synchronized void addBaseChild(GeometryObject child)
    {
        boolean is = false;
        for (GeometryObject x : baseObject.geomChildren)
            if (x.getId() == child.getId())
                is = true;
        if (is)
            baseObject.removeChild(child);
        child.setParentGeom(baseObject);
        if (baseObject.geomChildren.add(child)) {
            child.consumeRenderingWindowInfo(renderingWindow, SCENE_TREE_BEING_ADDED);
            if (child.getGeometryObj().getParent() != null)
                child.getGeometryObj().detach();
            try {
                baseObject.geometryObj.addChild(child.getGeometryObj());
            } catch (MultipleParentException e) {
                System.out.println("dangling geometric reference");
            }
            updateExtents();
            child.consumeRenderingWindowInfo(renderingWindow, SCENE_ADDED);
        }
    }
    
    public synchronized void addAlternateChild(GeometryObject child)
    {
        boolean is = false;
        for (GeometryObject x : alternateObject.geomChildren)
            if (x.getId() == child.getId())
                is = true;
        if (is)
            alternateObject.removeChild(child);
        child.setParentGeom(alternateObject);
        if (alternateObject.geomChildren.add(child)) {
            child.consumeRenderingWindowInfo(renderingWindow, SCENE_TREE_BEING_ADDED);
            if (child.getGeometryObj().getParent() != null)
                child.getGeometryObj().detach();
            try {
                alternateObject.geometryObj.addChild(child.getGeometryObj());
            } catch (MultipleParentException e) {
                System.out.println("dangling geometric reference");
            }
            updateExtents();
            child.consumeRenderingWindowInfo(renderingWindow, SCENE_ADDED);
        }
    }
    
    @Override
    public void switchVisibleGeometry(int val)
    {
        if (val == currentSwitchPosition)
            return;
        if (val == 1 && alternateGeometry.numChildren() < 1)
            return;
        LOGGER.info("switching to " + (val == 0 ? "base" : "alternate"));
        geometryObj = val == 0 ? baseGeometry: alternateGeometry;
        objSwitch.setWhichChild(val);
        super.switchVisibleGeometry(val);
    }
    
}
