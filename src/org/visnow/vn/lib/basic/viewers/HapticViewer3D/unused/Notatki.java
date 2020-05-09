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

package org.visnow.vn.lib.basic.viewers.HapticViewer3D.unused;

//
//import org.jogamp.java3d.utils.behaviors.mouse.*;
//import org.jogamp.java3d.utils.behaviors.sensor.*;
//import org.jogamp.java3d.utils.behaviors.vp.*;
//import org.jogamp.java3d.utils.picking.*;
//import org.jogamp.java3d.InputDevice;

/*
 * Behaviors:
 * 
 *   -  KeyNavigatorBehavior
 *   -  setViewPlatformBehavior() allows only one behavior
 *   -  http://stackoverflow.com/questions/9857548/add-multiple-behavior-to-viewingplatform-java3d
 *   -  przykład aplikacji: http://fivedots.coe.psu.ac.th/~ad/jg/ch15/chap15.pdf
 *   -  
 */
/**
 *
 * @author Krzysztof Madejski <krzysztof@madejscy.pl> ICM, University of Warsaw
 */
public class Notatki
{

    /**
     * KARTA LPT
     *
     * You will need to enable this for your PCI parallel port card as well. The only PCI card that
     * works is the AXXON 534KB and it works only on Windows XP and XP 64.
     *
     * YES and please note that this card will work only on Windows XP and XP 64-bit OS. This card
     * will not work properly on Vista or Windows 7.
     * <p/>
     * http://www.softio.com/pcieppprinterportuniv.htm
     *
     *
     * Hi,
     * <p/>
     * It would be nice to see in future releases of API some functions for querying the configured
     * devices (names and maybe some additional properties)
     */
    /**
     * Estimating velocity
     *
     * // Get the time delta since the last update.
     * HDdouble instRate;
     * hdGetDoublev(HD_INSTANTANEOUS_UPDATE_RATE, &instRate);
     * HDdouble deltaT = 1.0 / instRate;
     * <p/>
     * // Get the current proxy position from the state cache.
     * // Note that the effect state cache is maintained in workspace coordinates,
     * // so we don't need to do any transformations in using the proxy
     * // position for computing forces.
     * hduVector3Dd proxyPos;
     * hlCacheGetDoublev(cache, HL_PROXY_POSITION, proxyPos);
     * <p/>
     * //Calculate velocity in mm/s
     * static hduVector3Dd proxyVelocity;
     * //Initialize lastCached position to be zero
     * //to get a proper first value for velocity
     * static hduVector3Dd lastCachedProxyPos(0,0,0);
     * proxyVelocity = (proxyPos - lastCachedProxyPos) / deltaT ;
     *
     *
     *
     */
    public void rozneLinki()
    {
        //        org.jogamp.java3d.utils.behaviors.sensor.SensorEventAgent a0;
        //        org.jogamp.java3d.utils.behaviors.sensor.Mouse6DPointerBehavior a1;
        //        org.jogamp.java3d.utils.behaviors.mouse.MouseRotate a2;
        //        org.jogamp.java3d.utils.behaviors.mouse.MouseTranslate a3;
        //        org.jogamp.java3d.utils.behaviors.mouse.MouseWheelZoom a4;
        //        org.jogamp.java3d.utils.behaviors.mouse.MouseBehavior a5;
        //        org.jogamp.java3d.utils.behaviors.vp.WandViewBehavior a7;
        //
        //        InputDevice id = null;
        //
        //        org.jogamp.java3d.WakeupOnAWTEvent a6;
    }

    public void logowanie_i_debuggowanie()
    {
        //        Thread.currentThread().getStackTrace();
        //        Thread.currentThread().getName();
        //        Thread.currentThread().toString();
    }

    public void konfiguracja()
    {
        //konfiguracja
        //        java.util.Properties trzymanie_konfiguracji;
        /**
         * Wartości parametru os.name
         * http://lopica.sourceforge.net/os.html
         */
        //obsluga jezykow
        //        java.util.PropertyResourceBundle czytanieRBzPliku;
        //        java.util.ResourceBundle abstrakcyjnaKlasaZasobu;
        /**
         * Większość standardowych tekstów mogłaby być trzymana w
         * NLS.java jakimś głównym (stałe oznaczające kody pól i static metody
         * do ładowania zasobów)
         * Na dodatek w pakietach każdy mógłby dodawać swoje, lub nadpisywać istniejące
         * (tylko lepiej, żeby były one trzymane w jednym katalogu,
         * albo w osobnej strukturze, żeby było łatwiej tym zawiadywać i tłumaczyć)
         */
        /**
         * Dear Sirs,
         * <p/>
         * We are using your Phantom Premium 6DOF device to enhance interaction with our
         * visualisation framework. After working for some time with it, I would like to bring your
         * attention to two topics.
         * <p/>
         * First, is the interface through which the device communicates. Parallel port is a dying
         * solution. It is not supported on current motherboards, forcing end-users to use device
         * with older hardware. We have tried to use LPT PCI card, but could not manage to establish
         * communication through it. Do you plan to change interface technology to serial ports in
         * future? USB seems to be the preferred solution.
         * <p/>
         * Second thing, which concerns us, is the construction of Phantom, particularly the
         * high-force model. While it should have a very solid construction, it has disassembled
         * himself a few times. Main point of weakness is the connection between the higher
         * horizontal arm (to which the cables are strapped) and the vertical part. We find it
         * unacceptable in a high-class expensive solution, to have one part stick into the other
         * without a one screw. To reassemble it, you have to press it inside with brute force,
         * using hand as a hammer. Most likely, it can limit lifetime of this device.
         * <p/>
         * I am looking forward to your reply,
         * Krzysztof Madejski
         */
    }
}
