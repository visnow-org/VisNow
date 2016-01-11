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
package pl.edu.icm.visnow.lib.basic.readers.GoogleEarthReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.ArrayList;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.Cell;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.gui.widgets.FileErrorFrame;
import static pl.edu.icm.visnow.lib.basic.readers.GoogleEarthReader.GoogleEarthReaderShared.FILENAMES;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class GoogleEarthReader extends OutFieldVisualizationModule
{
    protected GUI computeUI = null;
    protected String lastFileName = " ";
    protected FileErrorFrame errorFrame = null;
    protected Cell[] stdCells = new Cell[Cell.getNProperCellTypes()];
    protected boolean ignoreUI = false;
    /**
     * Creates a new instance of CreateGrid
     */
    public GoogleEarthReader()
    {
        for (int i = 0; i < stdCells.length; i++)
            stdCells[i] = Cell.createCell(CellType.getType(i), 3, new int[CellType.getType(i).getNVertices()], (byte) 1);

        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                errorFrame = new FileErrorFrame();
                computeUI.setParameters(parameters);
                ui.addComputeGUI(computeUI);
                setPanel(ui);
            }
        });
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(FILENAMES, new File[]{})
        };
    }
    
    @Override
    public boolean isGenerator()
    {
        return true;
    }
    public static OutputEgg[] outputEggs = null;
    IrregularField field;
    @Override
    public void onActive()
    {
        Parameters params = parameters.getReadOnlyClone();
        notifyGUIs(params, isFromVNA(), false);
        String line;
        ArrayList<ArrayList<String[]>> contours = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        ArrayList<String[]> ccoords = new ArrayList<>();
        if (params.get(FILENAMES) != null && params.get(FILENAMES).length > 0) {
            File[] files = params.get(FILENAMES);
            try {
                for (File file : files) {
                    try (LineNumberReader reader = new LineNumberReader(new FileReader(file))) {
                        while ((line = reader.readLine()) != null) {
                            if (line.contains("NAME_ENGLISH") && !line.contains("type=")) {
                                String[] v = line.trim().split("[<>]+");
                                names.add(v[2]);
                                ccoords = new ArrayList<>();
                                contours.add(ccoords);
                                continue;
                            }
                            int cstart, cend;
                            if (line.contains("Polygon")) {
                                String[] v = line.trim().split("[<> ]+");
                                cstart = -1;
                                for (int i = 0; i < v.length; i++) {
                                    if (v[i].equalsIgnoreCase("coordinates"))
                                        cstart = i + 1;
                                    if (v[i].equalsIgnoreCase("/coordinates")) {
                                        cend = i;
                                        if (cstart == -1 || cend <= cstart)
                                            continue;
                                        String[] polycoords = new String[cend - cstart];
                                        System.arraycopy(v, cstart, polycoords, 0, cend - cstart);
                                        ccoords.add(polycoords);
                                        cstart = -1;
                                    }
                                }
                            }
                        }}
                }
                int nNodes = 0;
                int nPolys = 0;
                int[] nNodesInCountry = new int[contours.size()];
                for (int i = 0; i < contours.size(); i++) {
                    ArrayList<String[]> cnt = contours.get(i);
                    nNodesInCountry[i] = 0;
                    for (String[] c : cnt) {
                        nNodes += c.length;
                        nNodesInCountry[i] += c.length;
                    }
                    nPolys += cnt.size();
                }
                int[] startPolys = new int[nPolys + 1];
                startPolys[0] = 0;
                outIrregularField = new IrregularField(nNodes);
                float[] coords     = new float[3 * nNodes];
                int[] countryInd   = new int[nNodes];
                int[] contourInd  = new int[nNodes];
                int[] contourLen  = new int[nNodes];
                for (int i = 0, l = 0, p = 0; i < contours.size(); i++) {
                    ArrayList<String[]> cnt = contours.get(i);
                    System.out.println(names.get(i) + "   " + cnt.size() + " contour(s) " + nNodesInCountry[i] + " points");
                    CellSet cs = new CellSet(names.get(i));
                    int[] lines = new int[2 * nNodesInCountry[i]];
                    for (int j = 0, n = 0; j < cnt.size(); j++, p++) {
                        String[] c = cnt.get(j);
                        startPolys[p + 1] = startPolys[p] + c.length;
//                        System.out.println("cnt " + c.length);
                        for (int k = 0; k < c.length; k++, l++, n++) {
                            String[] cc = c[k].split(",");
                            if (cc.length < 2) continue;
                            coords[3 * l]     = (float)Double.parseDouble(cc[0]);
                            coords[3 * l + 1] = (float)Double.parseDouble(cc[1]);
                            coords[3 * l + 2] = 0;
                            countryInd[l] = i;
                            contourInd[l] = p;
                            contourLen[l] = c.length;
                            lines[2 * n] = l;
                            if (k < c.length - 1)
                                lines[2 * n + 1] = l + 1;
                            else
                                lines[2 * n + 1] = startPolys[p];
                        }
                    }
                    cs.addCells(new CellArray(CellType.SEGMENT, lines, null, null));
                    outIrregularField.addCellSet(cs);
                }
                outIrregularField.setCurrentCoords(new FloatLargeArray(coords));
                outIrregularField.addComponent(DataArray.create(countryInd, 1, "countries"));
                outIrregularField.addComponent(DataArray.create(contourInd, 1, "areas"));
                outIrregularField.addComponent(DataArray.create(contourLen, 1, "area_sizes"));
                setOutputValue("boundaries field", new VNIrregularField((IrregularField)outIrregularField));
                outField = outIrregularField;
                prepareOutputGeometry();
                show();
            } catch (IOException | NumberFormatException e) {
                e.printStackTrace();
            }
        }
    }
}

