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

package pl.edu.icm.visnow.geometries.textUtils;

import java.awt.Color;
import java.util.ArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import static pl.edu.icm.visnow.geometries.textUtils.TextGlyph2DParams.Decoration.*;
import static pl.edu.icm.visnow.geometries.textUtils.TextGlyph2DParams.Position.*;

/**
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */

public class TextGlyph2DParams
{
    public enum Position 
    {
        AT_POINT( 0,  0, -1, -1), 
        RADIAL  ( 0,  0,  0,  0), 
        N       ( 0,  1, -1, -1), 
        NE      ( 1,  1, -1, -1), 
        E       ( 1,  0, -1,  0), 
        SE      ( 1, -1, -1,  1), 
        S       ( 0, -1, -1,  1), 
        SW      (-1, -1,  1,  1),
        W       (-1,  0,  1,  0), 
        NW      (-1,  1,  1, -1);
        private final int xShift;
        private final int yShift;
        private final int xFrameShift;
        private final int yFrameShift;

        private Position(int xShift, int yShift, int xFrameShift, int yFrameShift) {
            this.xShift = xShift;
            this.yShift = yShift;
            this.xFrameShift = xFrameShift;
            this.yFrameShift = yFrameShift;
        }

        public int getxShift() {
            return xShift;
        }

        public int getyShift() {
            return yShift;
        }

        public int getxFrameShift() {
            return xFrameShift;
        }

        public int getyFrameShift() {
            return yFrameShift;
        }
        
        public static Position getPosition(float x, float y)
        {
            double phi = Math.atan2(y, x) / Math.PI;
            if (phi < 0)
                phi += 2;
            int dir = (int)(4 * phi + .5);
            if (dir >= 8)
                dir = 0;
            switch (dir) {
                case 0:
                    return E;
                case 1:
                    return NE;
                case 2:
                    return N;
                case 3:
                    return NW;
                case 4:
                    return W;
                case 5:
                    return SW;
                case 6:
                    return S;
                default:
                    return SE;
            }
        }
    }
    public enum Decoration {NONE, BASELINE, EDGE, FRAME}
    
    private Position position = RADIAL;
    private Decoration decoration = FRAME;
    private float opacity = .5f;
    private float shift = .5f;
    private Color fgColor = Color.WHITE;
    private Color bgColor = Color.BLACK;

    private boolean active = true;

    /**
     * Set the value of active
     *
     * @param active new value of active
     */
    public void setActive(boolean active)
    {
        this.active = active;
    }

    /**
     * Get the value of position
     *
     * @return the value of position of text relative to anchor point
     */
    public Position getPosition()
    {
        return position;
    }

    /**
     * Set the value of position
     *
     * @param position new value of position
     */
    public void setPosition(Position position)
    {
        this.position = position;
        fireStateChanged();
    }
    
    /**
     * Get the value of decoration
     *
     * @return the value of decoration
     */
    public Decoration getDecoration()
    {
        return decoration;
    }

    /**
     * Set the value of decoration
     *
     * @param decoration new value of decoration
     */
    public void setDecoration(Decoration decoration)
    {
        this.decoration = decoration;
        fireStateChanged();
    }

    /**
     * Get the value of opacity
     *
     * @return the value of opacity
     */
    public float getOpacity()
    {
        return opacity;
    }

    /**
     * Set the value of opacity
     *
     * @param opacity new value of opacity
     */
    public void setOpacity(float opacity)
    {
        this.opacity = opacity;
        fireStateChanged();
    }

    /**
     * Get the value of shift
     *
     * @return the value of shift
     */
    public float getShift()
    {
        return shift;
    }

    /**
     * Set the value of shift
     *
     * @param shift new value of shift
     */
    public void setShift(float shift)
    {
        this.shift = shift;
        fireStateChanged();
    }

    /**
     * Get the value of fgColor
     *
     * @return the value of text and frame color
     */
    public Color getFgColor()
    {
        return fgColor;
    }

    /**
     * Set the value of fgColor
     *
     * @param fgColor new value of text color
     */
    public void setFgColor(Color fgColor)
    {
        this.fgColor = fgColor;
        fireStateChanged();
    }

    /**
     * Get the value of bgColor
     *
     * @return the value of transparent background color
     */
    public Color getBgColor()
    {
        return bgColor;
    }

    /**
     * Set the value of bgColor
     *
     * @param bgColor new value of bgColor
     */
    public void setBgColor(Color bgColor)
    {
        this.bgColor = bgColor;
        fireStateChanged();
    }
    
    /**
     * Utility field holding list of ChangeListeners.
     */
    private transient ArrayList<ChangeListener> listeners = new ArrayList<ChangeListener>();

    public void addChangeListener(ChangeListener l)
    {
        listeners.add(l);
    }

    public void removeChangeListener(ChangeListener l)
    {
        listeners.remove(l);
    }

    /**
     * Notifies all registered listeners about the event.
     *
     * @param object Parameter #1 of the <CODE>ChangeEvent<CODE> constructor.
     */
    private void fireStateChanged()
    {
        if (!active)
            return;
        ChangeEvent e = new ChangeEvent(this);
        for (ChangeListener l : listeners)
            l.stateChanged(e);
    }
    
}
