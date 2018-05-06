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
 exception statement from your version.
 */
//</editor-fold>

package pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology;

import java.util.Arrays;
import java.util.Vector;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology.TopologyCore.Singularity;
import static pl.edu.icm.visnow.lib.basic.mappers.VectorFieldTopology.TopologyCore.Singularity.NONE;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class VectorFieldTopology extends OutFieldVisualizationModule
{
    protected Field inField;
    protected GUI computeUI = null;
    protected Params params;
    protected boolean fromGUI = false;
    protected RegularField inRegularField = null;
    protected IrregularField inIrregularField = null;
    protected float[] inCoords;
    protected float[] coords;
    protected boolean ignoreUI = false;
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    public VectorFieldTopology()
    {
        parameters = params = new Params();
        outObj.setName("displacement");
        params.addChangeListener(new ChangeListener()
        {
            @Override
            public void stateChanged(ChangeEvent evt)
            {
                if (ignoreUI || inField == null)
                    return;
                fromGUI = true;
                startAction();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
            }
        });
        computeUI.setParams(params);
        ui.addComputeGUI(computeUI);
        setPanel(ui);
        outObj.setName("topology picture");
    }

    @Override
    public void onActive()
    {
        if (!fromGUI) {
            if (getInputFirstValue("inField") != null) {
                Field newInField = ((VNField) getInputFirstValue("inField")).getField();
                if (inField != newInField && newInField != null) {
                    inField = newInField;
                    computeUI.setInData(inField);
                }
            }
            fromGUI = false;
        }
        if (inField instanceof RegularField) 
            inRegularField = (RegularField)inField;
        else
            return;
        int[] dims = inRegularField.getDims();
        if (dims.length != 2)
            return;
        DataArray vect = inField.getComponent(params.getVectorComponent());
        if (vect == null || vect.getVectorLength() != 2)
            return;
        Regular2DTopology topo = new Regular2DTopology(inRegularField, vect);
        Vector<float[]> out = new Vector<float[]>();
        switch (dims.length) {
        case 2:
            for (int i = 0; i < dims[1] - 1; i++)
                for (int j = 0; j < dims[0] - 1; j++) {
                    int k = i * dims[0] + j;
                    float[] zero = new float[2];
                    Singularity localSingularity = topo.localVectorFieldBehavior(k, false, zero, null, null);
                    if (localSingularity != NONE) {
                        System.out.printf("%7.3f %7.3f%n", j + zero[0], i  + zero[1]);
                        out.add(zero);
                    }
                    zero = new float[2];
                    localSingularity = topo.localVectorFieldBehavior(k, true, zero, null, null);
                    if (localSingularity != NONE) {
                        System.out.printf("%7.3f %7.3f%n", j + zero[0], i + zero[1]);
                        out.add(zero);
                    }
                }
            break;
        default:
        }
        outIrregularField = new IrregularField(out.size());
        float[] crds = new float[3 * out.size()];
        Arrays.fill(crds, 0);
        int[] ind = new int[out.size()];
        for (int i = 0; i < out.size(); i++) {
            System.arraycopy(out.get(i), 0, crds, 3 * i, 2);
            ind[i] = i;
        }
        outIrregularField.setCoords(new FloatLargeArray(crds), 0);
        outIrregularField.addComponent(DataArray.create(ind, 1, "ind"));
        CellSet cs = new CellSet("xx");
        cs.addCells(new CellArray(CellType.POINT, ind, null, null));
        outIrregularField.addCellSet(cs);
        outField = outIrregularField;
        prepareOutputGeometry();
        show();
    }
}
