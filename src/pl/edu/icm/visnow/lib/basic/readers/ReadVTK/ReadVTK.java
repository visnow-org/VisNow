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
package pl.edu.icm.visnow.lib.basic.readers.ReadVTK;

import java.io.File;
import java.nio.ByteOrder;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import pl.edu.icm.visnow.geometries.parameters.PresentationParams;
import pl.edu.icm.visnow.geometries.parameters.RenderingParams;
import static pl.edu.icm.visnow.lib.basic.readers.ReadVTK.ReadVTKShared.*;
import pl.edu.icm.visnow.lib.grid.gridftp.GridFTPException;
import pl.edu.icm.visnow.lib.grid.gridftp.GridFTPLocalUtils;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import static pl.edu.icm.visnow.lib.utils.field.CellToNode.convertCellDataToNodeData;
import pl.edu.icm.visnow.lib.utils.field.GeometricOrientation;
import pl.edu.icm.visnow.lib.utils.field.VectorComponentCombiner;
import pl.edu.icm.visnow.lib.utils.vtk.VTKCore;
import pl.edu.icm.visnow.system.main.VisNow;
import pl.edu.icm.visnow.system.utils.usermessage.Level;

/**
 * @author creed Interdisciplinary Centre for Mathematical and Computational
 * Modelling
 */
public class ReadVTK extends OutFieldVisualizationModule
{
    private static final org.apache.log4j.Logger LOGGER = org.apache.log4j.Logger.getLogger(ReadVTK.class);

    private GUI computeUI = null;
    private VTKCore core;

    public ReadVTK()
    {
        core = VTKCore.loadVTKLibrary();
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
                ui.addComputeGUI(computeUI);
                setPanel(ui);
                computeUI.setParameters(parameters);
            }
        });
    }

    @Override
    public void onInitFinishedLocal()
    {
        if (!VisNow.isNativeLibraryLoaded("vtk")) {
            VisNow.get().userMessageSend(this, "Native VTK library is not loaded.", "Only legacy VTK files can be imported", Level.WARNING);
        }
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(FILENAME, ""),
            new Parameter<>(BIG_ENDIAN, false),
            new Parameter<>(CELL_TO_NODE, true),
            new Parameter<>(DROP_CELL_DATA, true)};
    }

    @Override
    protected void notifySwingGUIs(final pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    public static OutputEgg[] outputEggs = null;

    @Override
    public void onActive()
    {
        Parameters p = parameters.getReadOnlyClone();

        notifyGUIs(p, false, false);
        if (p.get(FILENAME).equals("")) {
            outField = null;
            show();
            setOutputValue("outRegularField", null);
            setOutputValue("outIrregularField", null);
        } else {
            ProgressAgent progressAgent = getProgressAgent(140); //20 for download from gsiftp, 100 for read, 20 for geometry
            File f;
            try {
                f = GridFTPLocalUtils.getFileOrLocalGSIFTPCopy(p.get(FILENAME), progressAgent.getSubAgent(20));
                outField = core.readVTK(f, p.get(BIG_ENDIAN) == true ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
                if (outField == null) {
                    VisNow.get().userMessageSend(this, "Error loading file.", "Cannot read file " + p.get(FILENAME), Level.ERROR);
                }

                if (outField != null && outField instanceof RegularField) {
                    outRegularField = (RegularField) outField;
                    VectorComponentCombiner.combineVectors(outRegularField);
                    outField = outRegularField;
                    outIrregularField = null;
                    setOutputValue("outRegularField", new VNRegularField(outRegularField));
                    setOutputValue("outIrregularField", null);
                } else if (outField != null && outField instanceof IrregularField) {
                    outRegularField = null;
                    IrregularField tmpField = (IrregularField) outField;            
                    GeometricOrientation.recomputeOrientations(tmpField);
                    IrregularField transientField = tmpField.cloneShallow();
                    if (parameters.get(CELL_TO_NODE)) 
                        convertCellDataToNodeData(parameters.get(DROP_CELL_DATA), tmpField, transientField);
                    outIrregularField = transientField.cloneShallow();
                    outIrregularField.removeComponents();
                    for (DataArray component : transientField.getComponents()) {
                        double min = component.getPreferredMinValue();
                        double max = component.getPreferredMaxValue();
                        if ((1e6 * (max- min)) > Math.abs(max) + Math.abs(min))
                            outIrregularField.addComponent(component.cloneShallow());
                    }
                    outField = outIrregularField;
                    VectorComponentCombiner.combineVectors(outIrregularField);
                    setOutputValue("outRegularField", null);
                    setOutputValue("outIrregularField", new VNIrregularField(outIrregularField));
                    VisNow.get().userMessageSend(this, "<html>File successfully loaded.", outIrregularField.toMultilineString(), Level.INFO);
                } else {
                    outRegularField = null;
                    outIrregularField = null;
                    setOutputValue("outRegularField", null);
                    setOutputValue("outIrregularField", null);
                }
            } catch (GridFTPException ex) {
                outRegularField = null;
                outIrregularField = null;
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", null);
                VisNow.get().userMessageSend(this, "Error loading file " + p.get(FILENAME), "See log for details", Level.ERROR);
                LOGGER.error("Error while loading file " + p.get(FILENAME), ex);
            }
            computeUI.setFieldDescription(outField.description());
            progressAgent.setProgressStep(120);
            prepareOutputGeometry();
            renderingParams.setShadingMode(RenderingParams.FLAT_SHADED);
            for (PresentationParams csParams : presentationParams.getChildrenParams()) 
                csParams.getRenderingParams().setShadingMode(RenderingParams.FLAT_SHADED);
            show();
        }
    }
}
