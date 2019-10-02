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

package pl.edu.icm.visnow.geometries.objects.generics;

import org.jogamp.java3d.Group;
import org.jogamp.java3d.Node;
import org.jogamp.java3d.Switch;


/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class OpenSwitch extends Switch implements Debuggable, Switchable
{

    /**
     * Creates a new instance of OpenShape3D
     */
    public OpenSwitch(String name)
    {
        super(0);
        setCapability(Switch.ALLOW_SWITCH_READ);
        setCapability(Switch.ALLOW_SWITCH_WRITE);
        setName(name);
    }

    /**
     * Creates a new instance of OpenShape3D
     */
    public OpenSwitch()
    {
        this("");
    }
    
    public void printDebugInfo(int level)
    {
        for (int i = 0; i < level; i++) 
            System.out.print("  ");
        int n = this.numChildren();
        for (int i = 0; i < level; i++) 
            System.out.print("  ");
        System.out.println(("" + this + ": " + n + " children, selected " + this.getWhichChild()).
                replaceFirst("pl.edu.icm.visnow.geometries.", ""));
        for (int i = 0; i < n; i++) {
            Node child = this.getChild(i);
            if (child instanceof Debuggable) 
                ((Debuggable) child).printDebugInfo(level + 1);
        }
    }

    public void printDebugInfo()
    {
        printDebugInfo(0);
    }
    
    public void setVisibleBase()
    {
        setWhichChild(0);
        for (int i = 0; i < numChildren(); i++)
            if (getChild(i) instanceof Switchable)
                ((Switchable)getChild(i)).setVisibleBase();
    }
    
    public void setVisibleAlternate()
    {
        if (numChildren() > 1 && getChild(1) instanceof Group && ((Group)getChild(1)).numChildren() > 0)
            setWhichChild(1);
        for (int i = 0; i < numChildren(); i++)
            if (getChild(i) instanceof Switchable)
                ((Switchable)getChild(i)).setVisibleAlternate();
    }
    
    public Node cloneNode(boolean forceDuplicate)
    {
        OpenSwitch openSwitch = new OpenSwitch();
        openSwitch.duplicateNode(this, forceDuplicate);
        return openSwitch;
    }
}
