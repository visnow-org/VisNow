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

package org.visnow.vn.gui.widgets;

import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Level;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;
import org.visnow.vn.lib.utils.io.VNIOException;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw
        if (), ICM
 */
public class FileErrorFrame extends javax.swing.JFrame
{

    /**
     * Custom Highlight for highlighting a whole line, not just a word. Same
     * thing than DefaultHighlighter, except for the width of the highlight.
     *
     * @author VonC
     */
    public class MyHighlighter extends DefaultHighlighter
    {

        private JTextComponent component;

        /**
         * @see
         * javax.swing.text.DefaultHighlighter#install(javax.swing.text.JTextComponent)
         */
        @Override
        public final void install(final JTextComponent c)
        {
            super.install(c);
            this.component = c;
        }

        /**
         * @see
         * javax.swing.text.DefaultHighlighter#deinstall(javax.swing.text.JTextComponent)
         */
        @Override
        public final void deinstall(final JTextComponent c)
        {
            super.deinstall(c);
            this.component = null;
        }

        /**
         * Same algo, except width is not modified with the insets.
         *
         * @see javax.swing.text.DefaultHighlighter#paint(java.awt.Graphics)
         */
        @Override
        public final void paint(final Graphics g)
        {
            final Highlighter.Highlight[] highlights = getHighlights();
            final int len = highlights.length;
            for (int i = 0; i < len; i++) {
                Highlighter.Highlight info = highlights[i];
                if (info.getClass().getName().contains("LayeredHighlightInfo")) {
                    // Avoid allocing unless we need it.
                    final Rectangle a = this.component.getBounds();
                    final Insets insets = this.component.getInsets();
                    a.x = insets.left;
                    a.y = insets.top;
                    // a.width -= insets.left + insets.right + 100;
                    a.height -= insets.top + insets.bottom;
                    for (; i < len; i++) {
                        info = highlights[i];
                        if (info.getClass().getName().contains("LayeredHighlightInfo")) {
                            final Highlighter.HighlightPainter p = info.getPainter();
                            p.paint(g, info.getStartOffset(), info.getEndOffset(), a, this.component);
                        }
                    }
                }
            }
        }
    }

    private final String fname;
    private final int lineNumber;
    private String vnfName = null;
    private int vnfLineNumber = -1;
    private final Highlighter.HighlightPainter redPainter =
            new DefaultHighlighter.DefaultHighlightPainter(new Color(1.f, .5f, .5f, .5f));

    /**
     * Creates new form FileErrorFrame
     */
    private FileErrorFrame(String text, String fname, int lineNumber, Exception e)
    {
        initComponents();
        editPane.setLineWrap(false);
        errorLabel.setText(lineNumber < 0 ? text : text + " in " + fname + ", line " + lineNumber);
        this.fname = fname;
        this.lineNumber = lineNumber;
        if (e != null) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            exceptionTextArea.setText(sw.toString());
        }
        if (lineNumber >= 0)
            editFile(fname, lineNumber, editPane);
        setVisible(true);
        if (lineNumber >= 0)
           centerLineInScrollPane(editPane);
        badFilePane.setVisible(lineNumber >= 0);
        exceptionPane.setVisible(e != null);
    }

    /**
     * Creates new form FileErrorFrame
     */
    private FileErrorFrame(VNIOException e)
    {
        this.fname = e.fname;
        this.lineNumber = e.lineNumber;
        this.vnfName = e.vnfName;
        this.vnfLineNumber = e.vnfLineNumber;
        initComponents();
        editPane.setLineWrap(false);
        editPane1.setLineWrap(false);
        errorLabel.setText(e.lineNumber < 0    ? e.text :
                           e.vnfLineNumber < 0 ? e.text + " in " + fname + ", line " + lineNumber :
                                                 e.text + " in " + fname + ", line " + lineNumber + " from " + vnfName + ", line " + vnfLineNumber );
        if (e != null) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            exceptionTextArea.setText(sw.toString());
        }
        if (lineNumber >= 0)
            editFile(e.fname, lineNumber, editPane);
        if (vnfLineNumber >= 0)
            editFile(e.vnfName, vnfLineNumber, editPane1);
        setVisible(true);
        if (lineNumber >= 0)
            centerLineInScrollPane(editPane);
        if (vnfLineNumber >= 0)
            centerLineInScrollPane(editPane1);
        badFilePane.setVisible(lineNumber >= 0);
        vnfFilePane.setVisible(vnfLineNumber >= 0);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jScrollPane3 = new javax.swing.JScrollPane();
        fileLinesList = new javax.swing.JList();
        errorLabel = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        badFilePane = new javax.swing.JScrollPane();
        editPane = new javax.swing.JTextArea();
        vnfFilePane = new javax.swing.JScrollPane();
        editPane1 = new javax.swing.JTextArea();
        exceptionPane = new javax.swing.JScrollPane();
        exceptionTextArea = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        editButton = new javax.swing.JButton();
        okButton = new javax.swing.JButton();

        fileLinesList.setBackground(new java.awt.Color(231, 228, 228));
        fileLinesList.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        fileLinesList.setFont(new java.awt.Font("DialogInput", 0, 12)); // NOI18N
        fileLinesList.setModel(new javax.swing.AbstractListModel()
        {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public Object getElementAt(int i) { return strings[i]; }
        });
        fileLinesList.setFixedCellHeight(15);
        jScrollPane3.setViewportView(fileLinesList);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(805, 469));
        setSize(new java.awt.Dimension(805, 469));

        errorLabel.setFont(new java.awt.Font("Dialog", 1, 16)); // NOI18N
        errorLabel.setForeground(new java.awt.Color(153, 0, 51));
        errorLabel.setText("error");
        errorLabel.setMaximumSize(new java.awt.Dimension(30, 30));
        errorLabel.setMinimumSize(new java.awt.Dimension(30, 30));
        errorLabel.setPreferredSize(new java.awt.Dimension(30, 30));
        getContentPane().add(errorLabel, java.awt.BorderLayout.NORTH);

        editPane.setColumns(100);
        editPane.setFont(new java.awt.Font("DialogInput", 0, 14)); // NOI18N
        editPane.setRows(20);
        editPane.setCaretColor(new java.awt.Color(153, 0, 51));
        editPane.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        badFilePane.setViewportView(editPane);

        jTabbedPane1.addTab("offending file", badFilePane);

        vnfFilePane.setOpaque(false);

        editPane1.setColumns(100);
        editPane1.setFont(new java.awt.Font("DialogInput", 0, 14)); // NOI18N
        editPane1.setRows(20);
        editPane1.setCaretColor(new java.awt.Color(153, 0, 51));
        editPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        vnfFilePane.setViewportView(editPane1);

        jTabbedPane1.addTab(".vnf file", vnfFilePane);

        exceptionTextArea.setColumns(20);
        exceptionTextArea.setFont(new java.awt.Font("Dialog", 0, 16)); // NOI18N
        exceptionTextArea.setRows(5);
        exceptionPane.setViewportView(exceptionTextArea);

        jTabbedPane1.addTab("exception", exceptionPane);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.CENTER);
        jTabbedPane1.getAccessibleContext().setAccessibleName("file context");

        jPanel1.setLayout(new java.awt.GridLayout(1, 0));

        editButton.setText("save edits and close");
        editButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                editButtonActionPerformed(evt);
            }
        });
        jPanel1.add(editButton);

        okButton.setText("OK, close");
        okButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                okButtonActionPerformed(evt);
            }
        });
        jPanel1.add(okButton);

        getContentPane().add(jPanel1, java.awt.BorderLayout.SOUTH);

        setSize(new java.awt.Dimension(838, 471));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void okButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_okButtonActionPerformed
        setVisible(false);
    }//GEN-LAST:event_okButtonActionPerformed

    private int[] computeCaretPosition(String fname, int lineNumber)
    {
        int startSelection = 0, endSelection = 0;
        try {
            String line = "";
            BufferedReader r = new BufferedReader(new FileReader(fname));
            for (int i = 0; i < lineNumber - 1 && (line = r.readLine()) != null; i++)
                startSelection += line.length() + 1;
            if ((line = r.readLine()) != null)
                endSelection = startSelection + line.length();
            r.close();
        } catch (IOException ex) {
        }
        return new int[] {startSelection, endSelection};
    }

    /*
	 *  Attempt to center the line containing the caret at the center of the
	 *  scroll pane.
	 *
	 *  @param component the text component in the sroll pane
     */
    public static void centerLineInScrollPane(JTextComponent component)
    {
        Container container = SwingUtilities.getAncestorOfClass(JViewport.class, component);

        if (container == null)
            return;

        try {
            Rectangle r = component.modelToView(component.getCaretPosition());
            JViewport viewport = (JViewport) container;
            int extentHeight = viewport.getExtentSize().height;
            int viewHeight = viewport.getViewSize().height;

            int y = Math.max(0, r.y - ((extentHeight - r.height) / 2));
            y = Math.min(y, viewHeight - extentHeight);

            viewport.setViewPosition(new Point(0, y));
        } catch (BadLocationException ble) {
        }
    }

    private void editFile(String fname, int lineNumber, JTextArea editPane)
    {
        if (fname != null) {
            try {
                File inFile = new File(fname);
                FileReader in = new FileReader(inFile);
                char[] buffer = new char[(int)inFile.length()];
                int n = in.read(buffer);
                in.close();
                int[] sel = computeCaretPosition(fname, lineNumber);
                String txt = new String(buffer, 0, n);
                editPane.setText(txt);
                editPane.requestFocus();
		editPane.setHighlighter(new MyHighlighter());
		// The next line is important to avoid selection highlighting from interfering with custom paint
		editPane.setSelectionColor(new Color(1.0f, 1.0f, 1.0f, 0.0f));
		try
		{
                    editPane.getHighlighter().addHighlight(sel[0], sel[1], this.redPainter);
		} catch (BadLocationException ble)
		{
                    System.err.println("Ignored in this example");
		}
                editPane.setCaretPosition(sel[0]);
            } catch (Exception e) {
            }
        }
    }

    private void editButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_editButtonActionPerformed
    {//GEN-HEADEREND:event_editButtonActionPerformed
        try
        {
            PrintWriter w = new PrintWriter(fname);
            w.print(editPane.getText());
            w.close();
            if (vnfName != null) {
                w = new PrintWriter(vnfName);
                w.print(editPane1.getText());
                w.close();
            }
        } catch (FileNotFoundException ex)
        {
            java.util.logging.Logger.getLogger(FileErrorFrame.class.getName()).log(Level.SEVERE, vnfName + "not found", ex);
        }
        this.setVisible(false);
    }//GEN-LAST:event_editButtonActionPerformed


    public static void display(String text, String fname, int lineNumber, Exception e)
    {
        new FileErrorFrame(text, fname, lineNumber, e);
    }

    public static void display(VNIOException e)
    {
        new FileErrorFrame(e);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane badFilePane;
    private javax.swing.JButton editButton;
    private javax.swing.JTextArea editPane;
    private javax.swing.JTextArea editPane1;
    private javax.swing.JLabel errorLabel;
    private javax.swing.JScrollPane exceptionPane;
    private javax.swing.JTextArea exceptionTextArea;
    private javax.swing.JList fileLinesList;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JButton okButton;
    private javax.swing.JScrollPane vnfFilePane;
    // End of variables declaration//GEN-END:variables
}
