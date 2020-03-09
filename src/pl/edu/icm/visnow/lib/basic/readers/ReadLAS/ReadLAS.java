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
package pl.edu.icm.visnow.lib.basic.readers.ReadLAS;

import com.github.mreutegg.laszip4j.LASPoint;
import com.github.mreutegg.laszip4j.LASReader;
import java.io.File;
import javax.swing.SwingUtilities;
import pl.edu.icm.jscic.CellArray;
import pl.edu.icm.jscic.CellSet;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.cells.CellType;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.IntLargeArray;
import pl.edu.icm.jlargearrays.UnsignedByteLargeArray;
import pl.edu.icm.jscic.PointField;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import pl.edu.icm.visnow.engine.core.ProgressAgent;
import static pl.edu.icm.visnow.lib.basic.readers.ReadLAS.ReadLASShared.*;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNPointField;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.system.main.VisNow;

/**
 * Reader for LAS/LAZ files from LiDAR.
 *
 * {@link https://en.wikipedia.org/wiki/Lidar}.
 *
 * @author Piotr Wendykier (p.wendykier@uksw.edu.pl)
 */
public class ReadLAS extends OutFieldVisualizationModule
{

    private static final org.apache.log4j.Logger LOGGER = org.apache.log4j.Logger.getLogger(ReadLAS.class);
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI;
    private PointField outPointField;

    public ReadLAS()
    {

        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                startIfNotInQueue();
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
    protected Parameter[] createDefaultParameters()
    {
        return ReadLASShared.getDefaultParameters();
    }

    @Override
    protected void notifySwingGUIs(final pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {

        ProgressAgent progressAgent = getProgressAgent(100);
        Parameters p;
        synchronized (parameters) {
            p = parameters.getReadOnlyClone();
        }
        notifyGUIs(p, false, false);
        progressAgent.setProgress(0.0);
        if (p.get(FILENAME).isEmpty()) {
            outField = null;
            progressAgent.setProgress(1.0);
            show();
            setOutputValue("outField", null);
        } else {
            outIrregularField = createLASGeometry(p.get(FILENAME), progressAgent);

            if (outIrregularField != null) {
                outPointField = new PointField(outIrregularField.getNNodes());
                outPointField.setCoords(outIrregularField.getCoords());
                for (DataArray component : outIrregularField.getComponents())
                    outPointField.addComponent(component.cloneShallow());
                outPointField.setCurrentTime(outIrregularField.getCurrentTime());
                setOutputValue("pointsField", new VNPointField(outPointField));
                setOutputValue("outField", new VNIrregularField(outIrregularField));
            } else {
                outPointField = null;
                setOutputValue("outField", null);
                setOutputValue("pointsField", null);
            }
            outField = outPointField;
            progressAgent.setProgress(0.9);
            prepareOutputGeometry();
            progressAgent.setProgress(1.0);
            show();
//            irregularFieldGeometry.getFieldDisplayParams().getRenderingParams().setShadingMode(RenderingParams.FLAT_SHADED);
//            show();
        }
    }

    public IrregularField createLASGeometry(String path, ProgressAgent progressAgent)
    {
        if (path == null) {
            LOGGER.info("path == null");
            return null;
        }

        LASReader reader = new LASReader(new File(path));

        long nNodes = reader.getHeader().getLegacyNumberOfPointRecords();
        IrregularField outFld = new IrregularField(nNodes);
        FloatLargeArray coord = new FloatLargeArray(nNodes * 3, false);
        int[] cells = new int[(int) nNodes];
        UnsignedByteLargeArray classifications = new UnsignedByteLargeArray(nNodes, false);
        IntLargeArray intensity = new IntLargeArray(nNodes, false);
        IntLargeArray red = null;
        IntLargeArray green = null;
        IntLargeArray blue = null;
        IntLargeArray nir = null;
        long idx = 0;
        boolean hasRGB = false;
        boolean hasNIR = false;
        for (LASPoint p : reader.getPoints()) {
            if(idx == 0) {
                if(p.hasRGB()) {
                    red = new IntLargeArray(nNodes, false);
                    green = new IntLargeArray(nNodes, false);
                    blue = new IntLargeArray(nNodes, false);
                    hasRGB = true;
                }
                if(p.hasNIR()) {
                    nir = new IntLargeArray(nNodes, false);
                    hasNIR = true;
                }
            }
            coord.setFloat(3 * idx, p.getX());
            coord.setFloat(3 * idx + 1, p.getY());
            coord.setFloat(3 * idx + 2, p.getZ());
            cells[(int) idx] = (int) idx;
            if(hasRGB) {
                red.setInt(idx, p.getRed());
                green.setInt(idx, p.getGreen());
                blue.setInt(idx, p.getBlue());
            }
            if(hasNIR) {
                nir.setInt(idx, p.getNIR());
            }
            intensity.setInt(idx, p.getIntensity());
            classifications.setUnsignedByte(idx++, p.getClassification());
            progressAgent.setProgress((idx / (double) nNodes) * 0.9);
        }
        outFld.setCurrentCoords(coord);
        CellArray ca = new CellArray(CellType.POINT, cells, null, null);
        CellSet cs = new CellSet("cells");
        cs.setCellArray(ca);
        cs.generateDisplayData(coord);
        outFld.addCellSet(cs);
        outFld.addComponent(DataArray.create(classifications, 1, "classifications"));
        outFld.addComponent(DataArray.create(intensity, 1, "intensity"));
        if (hasRGB) {
            outFld.addComponent(DataArray.create(red, 1, "red"));
            outFld.addComponent(DataArray.create(green, 1, "green"));
            outFld.addComponent(DataArray.create(blue, 1, "blue"));
        }
        if (hasNIR) {
            outFld.addComponent(DataArray.create(nir, 1, "nir"));
        }
        VisNow.get().userMessageSend(this, "File successfully loaded", "", pl.edu.icm.visnow.system.utils.usermessage.Level.INFO);
        return outFld;
    }

    @Override
    public void onInitFinishedLocal()
    {
        if (isForceFlag())
            SwingUtilities.invokeLater(new Runnable()
            {
                @Override
                public void run()
                {
                    computeUI.activateOpenDialog();
                }
            });
    }

    @Override
    public boolean isGenerator()
    {
        return true;
    }

}
