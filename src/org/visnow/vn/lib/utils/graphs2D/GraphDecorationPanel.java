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
package org.visnow.vn.lib.utils.graphs2D;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import org.visnow.vn.gui.widgets.MultistateButton;

/**
 *
 * @author know
 */
public class GraphDecorationPanel extends JPanel
{
    private static final String DIR = "/org/visnow/vn/lib/utils/graphs2D/DecorationIcons/";
    private static final Insets NULL_INSETS = new Insets(0,0,0,0);

    private static BufferedImage noTicks, ticks;
    private static BufferedImage argTickLabels, argRangeLabels, argNoLabels;
    private static BufferedImage valTickLabels, valRangeLabels, valNoLabels;
    private static BufferedImage argName, noArgName;

    static
    {
        try {
            noTicks =        ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "noTicks" + ".png"));
            ticks   =        ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "ticks" + ".png"));
            argTickLabels =  ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "argTickLabels" + ".png"));
            argRangeLabels = ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "argRangeLabels" + ".png"));
            argNoLabels =    ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "argNoLabels" + ".png"));
            valTickLabels =  ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "valTickLabels" + ".png"));
            valRangeLabels = ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "valRangeLabels" + ".png"));
            valNoLabels =    ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "valNoLabels" + ".png"));
            argName =        ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "argName" + ".png"));
            noArgName =      ImageIO.read(GraphDecorationPanel.class.getResource(DIR + "noArgName" + ".png"));

        } catch (Exception e) {
            System.out.println("no icon file");
        }
    }

    private final MultistateButton valAxisLabellingButton;
    private final MultistateButton gridButton;
    private final MultistateButton argAxisLabellingButton;
    private final MultistateButton argNameButton;


    public GraphDecorationPanel()
    {
        initComponents();
        setMinimumSize(new Dimension(valRangeLabels.getWidth()  + ticks.getWidth(),
                                     valRangeLabels.getHeight() + argRangeLabels.getHeight() + argName.getHeight()));
        setMaximumSize(new Dimension(valRangeLabels.getWidth()  + ticks.getWidth(),
                                     valRangeLabels.getHeight() + argRangeLabels.getHeight() + argName.getHeight()));
        setPreferredSize(new Dimension(valRangeLabels.getWidth()  + ticks.getWidth(),
                                       valRangeLabels.getHeight() + argRangeLabels.getHeight() + argName.getHeight()));
        valAxisLabellingButton = new MultistateButton(new ImageIcon[]
            { new ImageIcon(valTickLabels), new ImageIcon(valRangeLabels), new ImageIcon(valNoLabels)});
        valAxisLabellingButton.setMargin(NULL_INSETS);
        valAxisLabellingButton.setIconTextGap(0);
        add(valAxisLabellingButton);
        valAxisLabellingButton.setBounds(0, 0, valRangeLabels.getWidth(), valRangeLabels.getHeight());
        gridButton = new MultistateButton(new ImageIcon[]
            { new ImageIcon(ticks), new ImageIcon(noTicks) });
        gridButton.setMargin(NULL_INSETS);
        add(gridButton);
        gridButton.setBounds(valRangeLabels.getWidth(), 0, ticks.getWidth(), ticks.getHeight());
        argAxisLabellingButton = new MultistateButton(new ImageIcon[]
            { new ImageIcon(argTickLabels), new ImageIcon(argRangeLabels), new ImageIcon(argNoLabels)
        });
        argAxisLabellingButton.setMargin(NULL_INSETS);
        add(argAxisLabellingButton);
        argAxisLabellingButton.setBounds(valRangeLabels.getWidth(), valRangeLabels.getHeight(),
                                         argTickLabels.getWidth(), argTickLabels.getHeight());
        argNameButton = new MultistateButton(new ImageIcon[]
            { new ImageIcon(argName), new ImageIcon(noArgName) });
        argNameButton.setMargin(NULL_INSETS);
        add(argNameButton);
        argNameButton.setBounds(valRangeLabels.getWidth()  + argTickLabels.getWidth() - argName.getWidth(),
                             valRangeLabels.getHeight() + argTickLabels.getHeight(),
                             argName.getWidth(), argName.getHeight());
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        setBackground(new Color(187, 187, 187));
        setMaximumSize(null);
        setMinimumSize(null);
        setPreferredSize(null);
        setRequestFocusEnabled(false);
        setLayout(null);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
