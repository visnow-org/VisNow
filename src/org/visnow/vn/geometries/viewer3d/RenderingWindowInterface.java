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

package org.visnow.vn.geometries.viewer3d;

import org.jogamp.java3d.Canvas3D;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.ExtentsListener;
import org.visnow.vn.geometries.events.LightDirectionListener;
import org.visnow.vn.geometries.events.ProjectionListener;
import org.visnow.vn.geometries.events.ResizeListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickTypeListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.render.FrameRenderedListener;
import org.visnow.vn.lib.utils.events.MouseRestingListener;

/**
 * Interface implemented by Display3DPanel.
 * <p>
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public interface RenderingWindowInterface
{

    void addBgrColorListener(ColorListener l);

    void addFrameRenderedListener(FrameRenderedListener l);

    void addProjectionListener(ProjectionListener listener);

    void addExtentsListener(ExtentsListener listener);

    void addPick3DListener(Pick3DListener listener);

    void addLightDirectionListener(LightDirectionListener l);

    void addMouseRestingListener(MouseRestingListener listener);

    void addResizeListener(ResizeListener listener);

    void removeBgrColorListener(ColorListener l);

    void removeLightDirectionListener(LightDirectionListener l);

    void removeFrameRenderedListener(FrameRenderedListener l);

    void removeProjectionListener(ProjectionListener listener);

    void removeExtentsListener(ExtentsListener listener);

    void removePick3DListener(Pick3DListener listener);

    void removeMouseRestingListener(MouseRestingListener listener);

    void removeResizeListener(ResizeListener listener);

    Canvas3D getCanvas();

    int getWidth();

    int getHeight();

    void refresh();

    PickTypeListener getPickTypeListener();
}
