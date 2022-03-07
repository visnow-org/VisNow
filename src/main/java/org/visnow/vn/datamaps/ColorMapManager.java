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

package org.visnow.vn.datamaps;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.util.Random;
import java.util.Vector;
import org.visnow.vn.datamaps.colormap1d.DefaultColorMap1D;
import org.visnow.vn.datamaps.colormap1d.RGBChannelColorMap1D;
import org.visnow.vn.datamaps.colormap2d.ChannelColorMap2D;
import org.visnow.vn.datamaps.colormap2d.ColorMap2D;

/**
 * @author Michał Łyczek (lyczek@icm.edu.pl)
 * University of Warsaw, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class ColorMapManager
{

    public static final int COLORMAP1D_RAINBOW = 0;
    public static final int COLORMAP1D_GRAY = 1;
    public static final int COLORMAP1D_HOT = 2;
    public static final int COLORMAP1D_BICOLOR = 3;
    public static final int COLORMAP1D_TRICOLOR = 4;
    public static final int COLORMAP1D_COOL_WARM = 5;
    public static final int COLORMAP1D_HOT_1 = 6;
    public static final int COLORMAP1D_BLUE_WHITE_RED = 7;
    public static final int COLORMAP1D_BLUE_BLACK_RED = 8;
    public static final int COLORMAP1D_MEDICAL_CT = 9;
    public static final int COLORMAP1D_GEOGRAPHICAL_LAND = 10;
    public static final int COLORMAP1D_GEOGRAPHICAL_LAND1 = 11;
    public static final int COLORMAP1D_GEOGRAPHICAL = 12;
    public static final int COLORMAP1D_BLUE_RED_YELLOW = 13;
    public static final int COLORMAP1D_FULLRAINBOW = 14;
    public static final int COLORMAP1D_RGB = 15;
    public static final int COLORMAP1D_RANDOM_GRAY = 16;
    public static final int COLORMAP1D_RANDOM = 17;
    public static final int COLORMAP1D_BLACK_RED = 15;
    public static final int COLORMAP1D_BLACK_GREEN = 16;
    public static final int COLORMAP1D_BLACK_BLUE = 17;
    public static final int COLORMAP1D_MEDICAL = 18;
    public static final int CAT_MAP_ESRI0 = 18;
    public static final int CAT_MAP_ESRI1 = 19;
    public static final int CAT_MAP_ESRI2 = 20;
    public static final int CAT_MAP_ESRI3 = 21;
    public static final int CAT_MAP_ESRI4 = 22;
    public static final int CAT_MAP_ESRI5 = 23;
    public static final int CAT_MAP_ESRI6 = 24;
    public static final int CAT_MAP_ESRI7 = 25;
    public final static int PREVIEW_SIZE = 32;
    public final static int SAMPLING_TABLE = 256;
    public final static int SAMPLING = SAMPLING_TABLE - 1;
    private static ColorMapManager singleton;
    private final Vector<DefaultColorMap1D> colorMaps1D;
    private final Vector<ColorMap2D> colorMaps2D;
    final public PropertyChangeSupport propertyChangeSupport;

    private void initStandardColormaps1D()
    {
        // rainbow
        {
            float[] pos = {
                .0f, .25f, .5f, .75f, 1.f
            };
            Color[] colors = {
                new Color(0.f, 0.f, 1.f),
                new Color(0.f, 1.f, 1.f),
                new Color(0.f, 1.f, 0.f),
                new Color(1.f, 1.f, 0.f),
                new Color(1.f, 0.f, 0.f),};
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Rainbow", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // gray
        {
            float[] pos = {
                .0f, 1.f
            };
            Color[] colors = {
                new Color(0.f, 0.f, 0.f),
                new Color(1.f, 1.f, 1.f),};
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Gray", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // hot
        {
            Color[] colors
                = {new Color(0.42f, 0.00f, 0.00f),
                   new Color(1.00f, 0.40f, 0.11f),
                   new Color(0.98f, 0.92f, 0.50f),
                   new Color(0.91f, 0.90f, 0.90f),
                   new Color(0.61f, 0.63f, 1.00f)
                };
            float[] pos = {
                0.00f, 0.35f, 0.57f, 0.76f, 1.00f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Hot", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // gray
        {
            float[] pos = {
                .0f, 1.f
            };
            Color[] colors = {
                new Color(0.f, 0.f, 0.f),
                new Color(1.f, 1.f, 1.f),};
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("bicolor", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(0.f, 0.f, 1.f),
                new Color(1.f, 1.f, 1.f),
                new Color(1.f, 0.f, 0.f)
            };
            float[] pos = {
                0.f, .5f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("tricolor", true, pos, colors).symmetric(true);
            colorMaps1D.addElement(cm);
        }
        // hot 1
        {
            Color[] colors = {
                new Color(0.229801f, 0.298711f, 0.753689f),
                new Color(0.229801f, 0.298711f, 0.753689f),
                new Color(0.303868f, 0.406531f, 0.844953f),
                new Color(0.383017f, 0.509422f, 0.917388f),
                new Color(0.466667f, 0.604562f, 0.968154f),
                new Color(0.552956f, 0.688930f, 0.995377f),
                new Color(0.639170f, 0.759594f, 0.998154f),
                new Color(0.722194f, 0.813947f, 0.976577f),
                new Color(0.798688f, 0.849790f, 0.931685f),
                new Color(0.865400f, 0.865415f, 0.8654f),
                new Color(0.924132f, 0.827390f, 0.774502f),
                new Color(0.958846f, 0.769772f, 0.678004f),
                new Color(0.969955f, 0.694270f, 0.57937f),
                new Color(0.958007f, 0.602838f, 0.481773f),
                new Color(0.923949f, 0.497307f, 0.387976f),
                new Color(0.869184f, 0.378317f, 0.300267f),
                new Color(0.795636f, 0.241291f, 0.220523f),
                new Color(0.705669f, 0.015549f, 0.15024f)
            };
            float[] pos = new float[17];
            for (int i = 0; i < pos.length; i++)
                pos[i] = (float) i / 16f;
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("cool-warm", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // hot 1
        {
            Color[] colors = {
                new Color(0.5f, 0.f, 0.f),
                new Color(1.f, 0.f, 0.f),
                new Color(1.f, 1.f, 0.f),
                new Color(1.f, 1.f, 1.f),
                new Color(.5f, .5f, 1.f)
            };
            float[] pos = {
                0.f, .2f, .4f, .7f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Hot 1", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // blue - white - red:
        {
            Color[] colors = {
                new Color(0.f, 0.f, 1.f),
                new Color(.5f, .5f, 1.f),
                new Color(1.f, 1.f, 1.f),
                new Color(1.f, .5f, .5f),
                new Color(1.f, 0.f, 0.f)
            };
            float[] pos = {
                0.f, .4f, .5f, .6f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Blue - White - Red", true, pos, colors).symmetric(true);
            colorMaps1D.addElement(cm);
        }
        // blue - black - red
        {
            Color[] colors = {
                new Color(0.f, 0.f, 1.f),
                new Color(0.f, 0.f, .5f),
                new Color(0.f, 0.f, 0.f),
                new Color(.5f, 0.f, 0.f),
                new Color(1.f, 0.f, 0.f)
            };
            float[] pos = {
                0.f, .4f, .5f, .6f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Blue - Black - Red", true, pos, colors).symmetric(true);
            colorMaps1D.addElement(cm);
        }
        // CT
        {

            Color[] colors = {
                new Color(  0,   0,   0),
                new Color(194, 105,  85),
                new Color(194, 105,  85),
                new Color(194, 166, 115),
                new Color(194, 166, 115),
                new Color(102,   0,   0),
                new Color(153,   0,   0),
                new Color(255, 255, 255),
            };
            float[] pos = {
                0.f, .143372f, .203787f, .302976f, .344454f, .366096f, .461677f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Medical", true, pos, colors);
            colorMaps1D.addElement(cm);
        }



        // geographical saturated
        {
            Color[] colors = {
                new Color(153, 182, 235),
                new Color(8, 99, 68),
                new Color(20, 119, 51),
                new Color(230, 213, 127),
                new Color(160, 71, 7),
                new Color(123, 34, 31),
                new Color(112, 110, 111),
                new Color(255, 255, 255),
                new Color(255, 255, 255)};

            float[] pos = {0f, 1/256.0f, 0.104587f, 0.282569f, 0.420183f, 0.572477f, 0.691743f, 0.858716f, 1.000000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Geo, 0-based", true, pos, colors).
                                              defaultRange(true).defaultLow(0).defaultUp(8000);
            colorMaps1D.addElement(cm);
        }

        // geographical land
        {
            Color[] colors = {new Color(0.33f, 0.55f, 0.26f),
                              new Color(0.44f, 0.80f, 0.00f),
                              new Color(0.71f, 1.00f, 0.36f),
                              new Color(0.81f, 0.81f, 0.29f),
                              new Color(0.90f, 0.78f, 0.20f),
                              new Color(0.96f, 0.71f, 0.43f),
                              new Color(0.59f, 0.59f, 0.59f),
                              new Color(1.00f, 1.00f, 1.00f),};
            float[] pos = {0.00f, 0.17f, 0.31f, 0.44f, 0.53f, 0.62f, 0.77f, 1.00f};

            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Geographical - land", true, pos, colors).
                                              defaultRange(true).defaultLow(0).defaultUp(8000);
            colorMaps1D.addElement(cm);
        }
        // geographical full
        {
            Color[] colors = {
                new Color(50, 100, 200), new Color(50, 150, 255), new Color(50, 255, 255), new Color(255, 255, 255),
                new Color(85, 140, 66), new Color(113, 205, 0), new Color(180, 255, 93),
                new Color(255, 255, 0), new Color(232, 198, 0), new Color(244, 195, 110),
                new Color(151, 151, 151), new Color(255, 255, 255),};
            float[] pos = {0.f, .1f, .25f, .45f,
                           .5f, .548f, .592f, .657f, .74f, .828f, .918f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Geographical", true, pos, colors).
                    symmetric(true).defaultRange(true).defaultLow(-8000).defaultUp(8000);
            colorMaps1D.addElement(cm);
        }

        // cmpl blue-red-yellow
        {
            float[] pos = {
                .0f, .33f, .67f, 1.f
            };
            Color[] colors = {
                new Color(0.f, 0.f, 1.f),
                new Color(1.f, 0.f, 1.f),
                new Color(1.f, 0.f, 0.f),
                new Color(1.f, 1.f, 0.f),};
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("blue-red-yellow", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // full rainbow
        {
            float[] pos = {
                .0f, .167f, .333f, .5f, .667f, .833f, 1.f
            };
            Color[] colors = {
                new Color(1.f, 0.f, 1.f),
                new Color(0.f, 0.f, 1.f),
                new Color(0.f, 1.f, 1.f),
                new Color(0.f, 1.f, 0.f),
                new Color(1.f, 1.f, 0.f),
                new Color(1.f, 0.f, 0.f),
                new Color(1.f, 0.f, 1.f),};
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Full rainbow", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // red-green-blue
        {
            Color[] colors = {
                new Color(1.f, 0.f, 0.f),
                new Color(1.f, 0.f, 0.f),
                new Color(0.f, 1.f, 0.f),
                new Color(0.f, 1.f, 0.f),
                new Color(0.f, 0.f, 1.f),
                new Color(0.f, 0.f, 1.f)
            };
            float[] pos = {
                0.f, .33f, .34f, .66f, .67f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("RGB", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // random grayscale map
        {
            Color[] colors = new Color[256];
            float[] pos = new float[256];
            Random r = new Random(1);
            for (int i = 0; i < pos.length; i++) {
                int g = Math.round(r.nextFloat()* 255);
                colors[i] = new Color(g, g, g);
                pos[i] = (float)i / 255;
            }
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Random grayscale", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // random color map
        {
            Color[] colors = new Color[256];
            float[] pos = new float[256];
            Random r = new Random(1);
            for (int i = 0; i < pos.length; i++) {
//                int g = Math.round(r.nextFloat()* 255);
                colors[i] = new Color(Math.round(r.nextFloat()* 255), Math.round(r.nextFloat()* 255), Math.round(r.nextFloat()* 255));
                pos[i] = (float)i / 255;
            }
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Random colormap", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(0, 0, 0), new Color(255, 0, 0)
            };
            float[] pos = {
                0.f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Black-red", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(0, 0, 0), new Color(0, 255, 0)
            };
            float[] pos = {
                0.f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Black-green", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(0, 0, 0), new Color(0, 0, 255)
            };
            float[] pos = {
                0.f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Black-blue", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        // medical
        {

            Color[] colors = {
                new Color(0.f, 0.f, 0.f),
                new Color(.48f, .125f, .125f),
                new Color(1.f, .7f, .3f),
                new Color(1.f, 1.f, 1.f)
            };
            float[] pos = {
                0.f, .33f, .66f, 1.f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Medical", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(230,   0,  73),
                new Color( 11, 180, 255),
                new Color( 80, 233, 145),
                new Color(230, 216,   0),
                new Color(155,  25, 245),
                new Color(255, 163,   0),
                new Color(220,  10, 180),
                new Color(179, 212, 255),
                new Color(  0, 191, 160),
                new Color(240, 204, 204),
            };
            float[] pos = {
                0.000f, 0.111f, 0.222f, 0.333f, 0.444f, 0.556f, 0.667f, 0.778f, 0.889f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri0", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color( 30, 133,  83),
                new Color(196,  66, 150),
                new Color(217, 191,  13),
                new Color(217, 127,   0),
                new Color(  0, 182, 241),
                new Color(153,  51, 204),
                new Color( 58, 191, 102),
                new Color(185, 160, 135),
                new Color(150, 174, 220),
                new Color(128, 123, 113),
            };
            float[] pos = {
                0.000f, 0.111f, 0.222f, 0.333f, 0.444f, 0.556f, 0.667f, 0.778f, 0.889f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri1", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(  0,  64, 191),
                new Color(163, 204,  82),
                new Color(185, 160, 135),
                new Color(160,  31, 204),
                new Color( 91, 182, 152),
                new Color( 94, 133,  30),
                new Color(209, 148,  63),
                new Color(150, 174, 220),
                new Color( 98, 158, 217),
                new Color(138, 100, 179),
            };
            float[] pos = {
                0.000f, 0.111f, 0.222f, 0.333f, 0.444f, 0.556f, 0.667f, 0.778f, 0.889f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri2", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(237,  81,  81),
                new Color( 20, 158, 206),
                new Color(167, 198,  54),
                new Color(158,  85, 156),
                new Color(252, 146,  31),
                new Color(255, 222,  62),
                new Color(247, 137, 216),
                new Color(183, 129,  74),
                new Color( 60, 175, 153),
                new Color(107, 107, 214),
                new Color(181,  71, 121),
                new Color(127, 127, 127),
            };
            float[] pos = {
                0.000f, 0.091f, 0.182f, 0.273f, 0.364f, 0.455f, 0.545f, 0.636f, 0.727f, 0.818f, 0.909f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri3", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(160,  53,   0),
                new Color(217, 180,   0),
                new Color( 50, 100, 200),
                new Color(114, 179, 142),
                new Color(152, 107, 161),
                new Color(185, 160, 135),
                new Color( 76, 145, 191),
                new Color(165, 210,  54),
                new Color(150, 174, 220),
                new Color(173, 133,  22),
            };
            float[] pos = {
                0.000f, 0.111f, 0.222f, 0.333f, 0.444f, 0.556f, 0.667f, 0.778f, 0.889f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri4", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(  0, 182, 241),
                new Color(217, 191,  13),
                new Color(196,  66,  69),
                new Color(106,  40, 199),
                new Color(185, 160, 135),
                new Color(171,  87, 157),
                new Color(120, 174, 160),
                new Color( 30, 133,  83),
                new Color(173, 160,  22),
                new Color(  0, 148, 191),
            };
            float[] pos = {
                0.000f, 0.111f, 0.222f, 0.333f, 0.444f, 0.556f, 0.667f, 0.778f, 0.889f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri5", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(196,  53,  65),
                new Color( 17,  73,  92),
                new Color(135, 176,  81),
                new Color(219, 182,  88),
                new Color(155, 224, 192),
                new Color(143, 143, 130),
                new Color( 25,  25,  33),
                new Color(120, 177, 194),
                new Color( 69,  79,  75),
                new Color(247, 236, 136),
                new Color(235, 220, 193),
                new Color(117,  53,  30),
            };
            float[] pos = {
                0.000f, 0.091f, 0.182f, 0.273f, 0.364f, 0.455f, 0.545f, 0.636f, 0.727f, 0.818f, 0.909f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri6", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color( 67, 122, 117),
                new Color(217, 215, 140),
                new Color(191, 120,  96),
                new Color(114,  35,  31),
                new Color(175, 191, 162),
                new Color( 90, 155, 200),
                new Color(137, 166, 166),
                new Color(153, 144,  92),
                new Color( 65,  75, 140),
                new Color(166, 100, 160),
            };
            float[] pos = {
                0.000f, 0.111f, 0.222f, 0.333f, 0.444f, 0.556f, 0.667f, 0.778f, 0.889f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Category_esri7", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(194, 197, 161),
                new Color(149, 156, 115),
                new Color(127, 140,  98),
                new Color(106, 125,  80),
                new Color( 84, 109,  63),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri1", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(255, 230, 241),
                new Color(181, 194, 217),
                new Color(107, 157, 192),
                new Color( 54,  98, 114),
                new Color(  0,  38,  36),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri2", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(239, 243, 255),
                new Color(189, 215, 231),
                new Color(107, 174, 214),
                new Color( 49, 130, 189),
                new Color(  8,  81, 156),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri3", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(255, 255, 204),
                new Color(161, 218, 180),
                new Color( 65, 182, 196),
                new Color( 44, 127, 184),
                new Color( 37,  52, 148),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri4", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(233, 215, 184),
                new Color(232, 201, 179),
                new Color(197, 156, 164),
                new Color(164, 141, 158),
                new Color( 96, 109, 148),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri5", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color( 58,  77, 107),
                new Color( 61, 109, 162),
                new Color(121, 154, 150),
                new Color(204, 190, 106),
                new Color(255, 236, 153),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri6", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(  0,  83,  83),
                new Color(  0, 123, 123),
                new Color(  0, 164, 164),
                new Color(  0, 204, 204),
                new Color(  0, 255, 255),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri7", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color( 57,  38, 153),
                new Color( 76,  51, 204),
                new Color( 96,  64, 255),
                new Color(118,  92, 255),
                new Color(131, 120, 255),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri8", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color( 39,  56,  89),
                new Color( 74,  93, 131),
                new Color(109, 129, 172),
                new Color(143, 165, 214),
                new Color(178, 202, 255),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri9", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(107,  38,   0),
                new Color(181, 146, 115),
                new Color(255, 254, 230),
                new Color(128, 146, 152),
                new Color(  0,  38,  73),
        };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri10", true, pos, colors);
            colorMaps1D.addElement(cm);
            }
        {
            Color[] colors = {
                new Color( 25, 132, 255),
                new Color( 14,  79, 153),
                new Color( 63,  66,  69),
                new Color(115, 108,  97),
                new Color(204, 193, 172),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri11", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(255, 179,  57),
                new Color(153, 115,  54),
                new Color( 51,  51,  51),
                new Color( 84, 145, 136),
                new Color(117, 239, 221),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri12", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(191,  91,  29),
                new Color(228, 128,  67),
                new Color(214, 205, 205),
                new Color(132, 167, 196),
                new Color( 84, 122, 153),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri13", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(102,   0,  22),
                new Color(179, 128, 139),
                new Color(255, 255, 255),
                new Color(136, 152, 175),
                new Color( 16,  48,  94),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri14", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(215,  25,  28),
                new Color(253, 174,  97),
                new Color(255, 255, 191),
                new Color(171, 221, 164),
                new Color( 43, 131, 186),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri15", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color( 64,  49,  45),
                new Color(109,  80,  72),
                new Color(153, 111,  99),
                new Color(204, 163, 145),
                new Color(255, 215, 190),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri16", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(168,  40,  30),
                new Color(240, 112,  98),
                new Color(255, 214, 204),
                new Color(185, 131, 195),
                new Color(115,  55, 126),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri17", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
        {
            Color[] colors = {
                new Color(219, 137, 126),
                new Color(237, 202, 178),
                new Color(236, 242, 205),
                new Color(216, 189, 230),
                new Color(181, 146, 196),
            };
            float[] pos = {
                0.000f, 0.250f, 0.500f, 0.750f, 1.000f
            };
            RGBChannelColorMap1D cm = new RGBChannelColorMap1D("Esri18", true, pos, colors);
            colorMaps1D.addElement(cm);
        }
    }

    private void initStandardColormaps2D()
    {
        colorMaps2D.addElement(new ChannelColorMap2D("Black & White"));
    }

    protected ColorMapManager()
    {
        this.colorMaps1D = new Vector<>();
        this.colorMaps2D = new Vector<>();
        this.propertyChangeSupport = new PropertyChangeSupport(this);

        initStandardColormaps1D();
        initStandardColormaps2D();
    }

    public static ColorMapManager getInstance()
    {
        if (singleton == null) {
            singleton = new ColorMapManager();
        }
        return singleton;
    }

    public void registerColorMap(ColorMap cm)
    {
        if (cm instanceof DefaultColorMap1D) {
            colorMaps1D.addElement((DefaultColorMap1D) cm);
        } else if (cm instanceof ColorMap2D) {
            colorMaps2D.addElement((ColorMap2D) cm);
        }
        propertyChangeSupport.firePropertyChange("ColorMaps", null, cm);
    }

    public void unregisterColorMap(ColorMap cm)
    {
        if (cm instanceof DefaultColorMap1D) {
            colorMaps1D.removeElement((DefaultColorMap1D) cm);
        } else if (cm instanceof ColorMap2D) {
            colorMaps2D.removeElement((ColorMap2D) cm);
        }
        propertyChangeSupport.firePropertyChange("ColorMaps", null, cm);
    }

    public ColorMapComboboxModel getColorMap2DListModel()
    {
        ColorMapComboboxModel colorMapComboboxModel = new ColorMapComboboxModel(2);
        return colorMapComboboxModel;
    }

    public ColorMapComboboxModel getColorMap1DListModel()
    {
        return new ColorMapComboboxModel(1);
    }

    public DefaultColorMap1D getColorMap1D(int index)
    {
        return colorMaps1D.get(index);
    }

    public ColorMap2D getColorMap2D(int index)
    {
        return colorMaps2D.get(index);
    }

    public int getColorMap1DIndex(DefaultColorMap1D colorMap1D)
    {
        return colorMaps1D.indexOf(colorMap1D);
    }

    public int getColorMap2DIndex(ColorMap2D colorMap2D)
    {
        return colorMaps2D.indexOf(colorMap2D);
    }

    public int getColorMap1DCount()
    {
        return colorMaps1D.size();
    }

    public int getColorMap2DCount()
    {
        return colorMaps2D.size();
    }
}
