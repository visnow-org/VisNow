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

package org.visnow.vn.geometries.objects.generics;

import org.jogamp.java3d.Material;
import org.jogamp.vecmath.Color3f;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class OpenMaterial extends Material
{

    /**
     * Creates a new instance of OpenMaterial
     */
    public OpenMaterial()
    {
        setCapability(Material.ALLOW_COMPONENT_READ);
        setCapability(Material.ALLOW_COMPONENT_WRITE);
        setColorTarget(AMBIENT_AND_DIFFUSE);
        setSpecularColor(new Color3f(.2f, .2f, .2f));
    }

    public OpenMaterial(Color3f ambientColor, Color3f emissiveColor,
                        Color3f diffuseColor, Color3f specularColor,
                        float shininess, int colorTarget)
    {
        super(ambientColor, emissiveColor, diffuseColor, specularColor, shininess);
        setColorTarget(colorTarget);
        setCapability(Material.ALLOW_COMPONENT_READ);
        setCapability(Material.ALLOW_COMPONENT_WRITE);
    }

    @Override
    public OpenMaterial cloneNodeComponent(boolean forceDuplicate)
    {
        OpenMaterial openMaterial = new OpenMaterial();
        openMaterial.duplicateNodeComponent(this, forceDuplicate);
        return openMaterial;
    }
    
    public void copyValuesFrom(Material src)
    {
        Color3f ambientColor = new Color3f(), emissiveColor = new Color3f(), 
                diffuseColor = new Color3f(), specularColor = new Color3f();
        src.getAmbientColor(ambientColor);
        src.getEmissiveColor(emissiveColor);
        src.getDiffuseColor(diffuseColor);
        src.getSpecularColor(specularColor);
        setAmbientColor(ambientColor);
        setEmissiveColor(emissiveColor);
        setDiffuseColor(diffuseColor);
        setSpecularColor(specularColor);
        setColorTarget(src.getColorTarget());
        setShininess(src.getShininess());
    }
    
}
