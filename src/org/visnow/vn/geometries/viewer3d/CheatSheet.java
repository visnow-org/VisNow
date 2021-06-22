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
package org.visnow.vn.geometries.viewer3d;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

/**
 *
 * @author know
 */
public class CheatSheet extends javax.swing.JFrame
{

    /**
     * Creates new form CheatSheet
     */
    public CheatSheet()
    {
        initComponents();
        mouseActions.setText(
            "<html> <table> "  +
            "<tr valign=>" +
            "<td <p><b>Linux/Windows mouse actions</b></p>" +
            "</td>" +
            "<td <p><b>Apple Mac mouse actions</b></p>" +
            "</td>" +
            "<td <p><b>Action</b></p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>left mouse button click</p>" +
            "</td>" +
            "<td <p>left mouse button click</p>" +
            "</td>" +
            "<td <p>brings forward this window (depending on the operating system settings)</p>" +
            "</td>" +
            "</tr>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>LMB double click</p>" +
            "</td>" +
            "<td <p>LMB double click</p>" +
            "</td>" +
            "<td <p>resets scene rotation so that the x axis is horizontal, the y axis is" +
            "	vertical,  the current center is at the center of the window and" +
            "	the scale is normalized</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>ctrl-LMB click</p>" +
            "</td>" +
            "<td <p>ctrl-LMB click</p>" +
            "</td>" +
            "<td <p>brings forward GUI of the module that created the clicked object</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>ctrl-shift-LMB click</p>" +
            "</td>" +
            "<td <p>ctrl-shift-LMB click</p>" +
            "</td>" +
            "<td <p>if the3D annotation module is active and some object has been clicked  a" +
            "	new editable label is created at the clicked point</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>ctrl-alt-LMB click</p>" +
            "</td>" +
            "<td <p><br/>" +
            "	</p>" +
            "</td>" +
            "<td <p>if some object has been clicked the rotation and scaling center is" +
            "	set to the clicked point</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>LMB drag</p>" +
            "</td>" +
            "<td <p>LMB drag</p>" +
            "</td>" +
            "<td <p>rotates the scene (virtual ball) around the current center</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>right mouse button click</p>" +
            "</td>" +
            "<td <p>right mouse button click</p>" +
            "</td>" +
            "<td <p>displays the 3D window controls</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>RMB drag</p>" +
            "</td>" +
            "<td <p>RMB drag</p>" +
            "</td>" +
            "<td <p>translates the scene (the scene center is also translated)</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>middle mouse button click</p>" +
            "</td>" +
            "<td <p><br/>" +
            "	</p>" +
            "</td>" +
            "<td <p>resets scene rotation so that the x axis is horizontal, the y axis is" +
            "	vertical,  the current center is at the center of the window and" +
            "	the scale is normalized</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>ctrl-alt-MMB click</p>" +
            "</td>" +
            "<td <p><br/>" +
            "	</p>" +
            "</td>" +
            "<td <p>sets the center pooint to the geometric center of the scene and then" +
            "	resets the scene as on the MMB click</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>MMB drag</p>" +
            "</td>" +
            "<td <p><br/>" +
            "	</p>" +
            "</td>" +
            "<td <p>translates the scene in the z direction; the results are practically" +
            "	invisible (except from clipping and depth cueing) when the" +
            "	parallel projection is selected and are similar to scene scaling" +
            "	in the case of perspective projection</p>" +
            "</td>" +
            "</tr>" +
            "</table>" +
            "<p></p>" +
            "<p><b>Click-drag-click point selection</b></p>" +
            "<p>A 3D point can be picked for annotation or scene centering purpose at any place " +
            "	(inside or outside of displayed objects) using the \"click-drag-click\" trick.</p>" +
            "<p>To activate this mode, type '.' (period) in the 3D window or select the \"pick 3D active\" " +
            "	checkbox in the 3D window controls frame. The cursor changes its form to a crosshair.</p>" +
            "<p>Click the LMB in the desired point location and note a small green glyph under the cursor." +
            "	A ray (a straight line in the 3D scene) has been selected. "  +
            "<p>Rotate now the scene with the LMB drag and observe the selected ray as " +
            "	a blue line with two green glyphs at the ends."  +
            "       Locate the desired 3D point somewhere at this line "  +
            "       and ctrl-shift-LMB click to annotate or ctrl-alt-LMB click" +
            "	to set new scene center. (The window content will then snap to the starting position." +
            "	</p></html>");
        keyboardShortcuts.setText(
            "<html> <table> "  +
            "<tr valign=>" +
            "<td <p><b>Linux/Windows keyboard shortcuts</b></p>" +
            "</td>" +
            "<td <p><b>Apple Mac keyboard shortcuts</b></p>" +
            "</td>" +
            "<td <p><b>Action</b></p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>' ' (space bar)</p>" +
            "</td>" +
            "<td <p>' ' (space bar)</p>" +
            "</td>" +
            "<td <p>displays the 3D window controls</p>" +
            "</td>" +
            "</tr>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'c'</p>" +
            "</td>" +
            "<td <p>'c'</p>" +
            "</td>" +
            "<td <p>mouse and mouse wheel will control " +
            "camera position and rotation</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'o'</p>" +
            "</td>" +
            "<td <p>'o'</p>" +
            "</td>" +
            "<td <p>mouse and mouse wheel will control " +
            "scene (objects) position and rotation</p>"  +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'s'</p>" +
            "</td>" +
            "<td <p>'s'</p>" +
            "</td>" +
            "<td <p>toggles on/off stereo rendering (when available)</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'f'</p>" +
            "</td>" +
            "<td <p>'f'</p>" +
            "</td>" +
            "<td <p>toggles full screen display on/off</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'.'</p>" +
            "</td>" +
            "<td <p>'.'</p>" +
            "</td>" +
            "<td <p>toggles on/off the click-drag-click 3D point selection mode</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'m'</p>" +
            "</td>" +
            "<td <p>'m'</p>" +
            "</td>" +
            "<td <p>when an object is selected by ctrl-LMB click toggles scene  " +
            "transform mode to the selected object transform mode</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'ctrl-i'</p>" +
            "</td>" +
            "<td <p>'ctrl-i'</p>" +
            "</td>" +
            "<td <p>toggles on/of rendering information display </p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'ctrl-f'</p>" +
            "</td>" +
            "<td <p>'ctrl-f'</p>" +
            "</td>" +
            "<td <p>toggles on/of FPS display </p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>backspace</p>" +
            "</td>" +
            "<td <p>backspace</p>" +
            "</td>" +
            "<td <p>resets scene rotation so that the x axis is horizontal, the y axis is" +
            "vertical, the current center is at the center of the window and" +
            "the scale is normalized<</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>alt-backspace</p>" +
            "</td>" +
            "<td <p>alt-backspace<</p>" +
            "</td>" +
            "<td <p>sets the center pooint to the geometric center of the scene and then " +
            "resets the scene as on the MMB click; " +
            "use when some weird object positioning occured</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>'?'</p>" +
            "</td>" +
            "<td <p>'?'</p>" +
            "</td>" +
            "<td <p>displays this help (cheat sheet) page</p>" +
            "</td>" +
            "<tr valign=>" +
            "<td <p>cursor keys</p><p>Num keypad 2,4,6,8</p>" +
            "</td>" +
            "<td <p>cursor keys</p><p>Num keypad 2,4,6,8</p>" +
            "</td>" +
            "<td <p>rotate the scene in the numpad emulated cursor direction by 1&deg; increments</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>shift-cursor keys</p><p>shift-Num 2,4,6,8</p>" +
            "</td>" +
            "<td <p>shift-cursor keys</p><p>shift-Num 2,4,6,8</p>" +
            "</td>" +
            "<td <p>rotate the scene in the numpad emulated cursor direction by 30&deg; increments</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>ctrl-cursor keys</p><p>ctrl-Num 2,4,6,8</p>" +
            "</td>" +
            "<td <p>ctrl-cursor keys</p><p>ctrl-Num 2,4,6,8</p>" +
            "</td>" +
            "<td <p>rotate the scene in the numpad emulated cursor direction by 90&deg; increments</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>PgUp/PgDown</p><p>Num 3,9</p>" +
            "</td>" +
            "<td <p>PgUp/PgDown</p><p>Num 3,9</p>" +
            "</td>" +
            "<td <p>rotate the scene around Z axis by 1&deg; increments</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>shift-PgUp/PgDown</p><p>shift-Num 3,9</p>" +
            "</td>" +
            "<td <p>shift-PgUp/PgDown</p><p>shift-Num 3,9</p>" +
            "</td>" +
            "<td <p>rotate the scene around Z axis by 30&deg; increments</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>ctrl-PgUp/PgDown</p><p>ctrl-Num 3,9</p>" +
            "</td>" +
            "<td <p>ctrl-PgUp/PgDown</p><p>ctrl-Num 3,9</p>" +
            "</td>" +
            "<td <p>rotate the scene around Z axis by 90&deg; increments</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>Home/End</p><p>Num 1,7</p>" +
            "</td>" +
            "<td <p>Home/End</p><p>Num 1,7</p>" +
            "</td>" +
            "<td <p>rscale the scene up/down</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>Num keypad 5</p>" +
            "</td>" +
            "<td <p>Num keypad 5</p>" +
            "</td>" +
            "<td <p>resets the scene (as backspace key)</p>" +
            "</td>" +
            "</tr>" +
            "<tr valign=>" +
            "<td <p>alt-Num keypad 5</p>" +
            "</td>" +
            "<td <p>alt-Num keypad 5</p>" +
            "</td>" +
            "<td <p>fullyresets the scene (as alt-backspace key)</p>" +
            "</td>" +
            "</tr>" +
            "</table>");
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

        jTabbedPane1 = new JTabbedPane();
        jPanel1 = new JPanel();
        mouseActions = new JLabel();
        jPanel2 = new JPanel();
        keyboardShortcuts = new JLabel();

        jTabbedPane1.setPreferredSize(new Dimension(400, 300));

        jPanel1.setFocusable(false);
        jPanel1.setMinimumSize(new Dimension(300, 200));
        jPanel1.setLayout(new BorderLayout());

        mouseActions.setFont(new Font("Dialog", 0, 14)); // NOI18N
        mouseActions.setText("jLabel1");
        mouseActions.setVerticalAlignment(SwingConstants.TOP);
        jPanel1.add(mouseActions, BorderLayout.CENTER);

        jTabbedPane1.addTab("Mouse controls", jPanel1);

        jPanel2.setFocusable(false);
        jPanel2.setMinimumSize(new Dimension(300, 200));
        jPanel2.setLayout(new BorderLayout());

        keyboardShortcuts.setFont(new Font("Dialog", 0, 14)); // NOI18N
        keyboardShortcuts.setText("jLabel1");
        keyboardShortcuts.setVerticalAlignment(SwingConstants.TOP);
        jPanel2.add(keyboardShortcuts, BorderLayout.CENTER);

        jTabbedPane1.addTab("Keyboard shortcuts", jPanel2);

        getContentPane().add(jTabbedPane1, BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[])
    {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(CheatSheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CheatSheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CheatSheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CheatSheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable()
        {
            public void run()
            {
                new CheatSheet().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JTabbedPane jTabbedPane1;
    private JLabel keyboardShortcuts;
    private JLabel mouseActions;
    // End of variables declaration//GEN-END:variables
}
