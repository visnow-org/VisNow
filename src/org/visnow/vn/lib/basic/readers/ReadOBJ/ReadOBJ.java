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

package org.visnow.vn.lib.basic.readers.ReadOBJ;

import org.jogamp.java3d.loaders.IncorrectFormatException;
import org.jogamp.java3d.loaders.ParsingErrorException;
import org.jogamp.java3d.loaders.Scene;
import org.jogamp.java3d.loaders.objectfile.ObjectFile;
import org.jogamp.java3d.utils.geometry.GeometryInfo;
import java.io.FileNotFoundException;
import org.jogamp.java3d.GeometryArray;
import org.jogamp.java3d.IndexedTriangleArray;
import org.jogamp.java3d.Shape3D;
import javax.swing.SwingUtilities;
import org.jogamp.java3d.BranchGroup;
import static org.jogamp.java3d.GeometryArray.TEXTURE_COORDINATE_2;
import org.visnow.jscic.CellArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.dataarrays.DataArray;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.engine.core.ParameterChangeListener;
import org.visnow.vn.engine.core.Parameters;
import org.visnow.vn.geometries.parameters.RenderingParams;
import static org.visnow.vn.lib.basic.readers.ReadOBJ.ReadOBJShared.READOBJ_PATH;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.types.VNIrregularField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.system.main.VisNow;

/**
 * @author theki
 */
public class ReadOBJ extends OutFieldVisualizationModule
{
    private static final org.apache.log4j.Logger LOGGER = org.apache.log4j.Logger.getLogger(ReadOBJ.class);
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private GUI computeUI;

    /**
     * Creates a new instance of Convolution
     */
    public ReadOBJ()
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
        return ReadOBJShared.createDefaultParametersAsList().toArray(new Parameter[]{});
    }

    @Override
    protected void notifySwingGUIs(final org.visnow.vn.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy);
    }

    @Override
    public void onActive()
    {

        Parameters p = parameters.getReadOnlyClone();
        outIrregularField = createOBJGeometry(p.get(READOBJ_PATH));

        if (outIrregularField != null)
            setOutputValue("outField", new VNIrregularField(outIrregularField));
        else
            setOutputValue("outField", null);
        outField = outIrregularField;
        prepareOutputGeometry();
        irregularFieldGeometry.getFieldDisplayParams().getRenderingParams().setShadingMode(RenderingParams.FLAT_SHADED);
        show();

    }

    public IrregularField createOBJGeometry(String path)
    {
        if (path == null) {
            LOGGER.info("path == null");
            return null;
        }

        ObjectFile a = new ObjectFile();
        a.setFlags(ObjectFile.RESIZE | ObjectFile.TRIANGULATE | ObjectFile.STRIPIFY);

        Scene s = null;

        try {
            s = a.load(path);
        } catch (FileNotFoundException ex) {
            LOGGER.info("File " + path + " not found");
            VisNow.get().userMessageSend(this, "Error loading obj", "File " + path + " does not exist.", org.visnow.vn.system.utils.usermessage.Level.ERROR);
            return null;
        } catch (IncorrectFormatException ex) {
            LOGGER.info("Incorrect format of obj");
            VisNow.get().userMessageSend(this, "Incorrect format of obj", "Change format of: " + path + " ", org.visnow.vn.system.utils.usermessage.Level.ERROR);
            return null;
        } catch (ParsingErrorException ex) {
            LOGGER.info("Incorrect parsing format of obj");
            VisNow.get().userMessageSend(this, "Incorrect parsing format of obj", "Change format of: " + path + " ", org.visnow.vn.system.utils.usermessage.Level.ERROR);
            return null;
        }

        if (s == null) {
            VisNow.get().userMessageSend(this, "Incorrect format of obj", "Change format of: " + path + " ", org.visnow.vn.system.utils.usermessage.Level.ERROR);
            return null;
        }

        BranchGroup sceneGroup = s.getSceneGroup();
        int nNodes = 0;
        int nIndices = 0;
        boolean hasUV = false;
        for (int i = 0; i < sceneGroup.numChildren(); i++) {
            GeometryInfo geomInfo;
            try {
                geomInfo = new GeometryInfo((GeometryArray) ((Shape3D) s.getSceneGroup().getChild(i)).getGeometry());
            } catch (Exception ex) {
                LOGGER.info("Incorrect parsing format of obj");
                VisNow.get().userMessageSend(this, "Incorrect parsing format of obj", "Change format of: " + path + " ", org.visnow.vn.system.utils.usermessage.Level.ERROR);
                return null;
            }
            geomInfo.convertToIndexedTriangles();
            IndexedTriangleArray ita = (IndexedTriangleArray) geomInfo.getIndexedGeometryArray();
            hasUV = hasUV || ((ita.getVertexFormat() | TEXTURE_COORDINATE_2) != 0);
            nIndices += ita.getIndexCount();
            nNodes += ita.getVertexCount();
        }
        IrregularField outFld = new IrregularField(nNodes);
        float[] coords = new float[3 * nNodes];
        int[] indices =  new int[nIndices];
        float[] u = hasUV ? new float[nNodes] : null;
        float[] v = hasUV ? new float[nNodes] : null;

        int offset = 0;
        int indOffset = 0;
        for (int i = 0; i < sceneGroup.numChildren(); i++) {
            GeometryInfo geomInfo = new GeometryInfo((GeometryArray) ((Shape3D) s.getSceneGroup().getChild(i)).getGeometry());
            geomInfo.convertToIndexedTriangles();
            IndexedTriangleArray ita = (IndexedTriangleArray) geomInfo.getIndexedGeometryArray();
            boolean hasLocalUV = (ita.getVertexFormat() | TEXTURE_COORDINATE_2) != 0;
            int n = ita.getVertexCount();
            int count = ita.getIndexCount();
            int[] cells = new int[count];
            float[] coord = new float[n * 3];
            ita.getCoordinates(0, coord);
            ita.getCoordinateIndices(0, cells);
            System.arraycopy(coord, 0, coords, 3 * offset, coord.length);
            ita.getCoordinateIndices(0, cells);
            for (int j = 0; j < cells.length; j++)
                indices[indOffset + j] += cells[j] + offset;
            if (hasLocalUV) {
                float[] uvLocal = new float[2 * n];
                ita.getTextureCoordinates(0, 0, uvLocal);
                for (int j = 0; j < n; j++) {
                    u[offset + j] = uvLocal[2 * j];
                    v[offset + j] = uvLocal[2 * j + 1];
                }
            }
            offset += n;
            indOffset += count;
        }
        outFld.setCurrentCoords(new FloatLargeArray(coords));
        byte[] orientations = new byte[nIndices / 3];
        for (int j = 0; j < orientations.length; j++)
            orientations[j] = 1;
        CellArray ca = new CellArray(CellType.TRIANGLE, indices, orientations, null);
        CellSet cs = new CellSet("cells ");
        cs.setCellArray(ca);
        outFld.addCellSet(cs);
        float[] temp1 = new float[nNodes];
        for (int i = 0; i < nNodes; i++)
            temp1[i] = i;
        outFld.addComponent(DataArray.create(temp1, 1, "obj"));
        if (hasUV) {
            outFld.addComponent(DataArray.create(u, 1, "u"));
            outFld.addComponent(DataArray.create(v, 1, "v"));
        }
        VisNow.get().userMessageSend(this, "File successfully loaded", "", org.visnow.vn.system.utils.usermessage.Level.INFO);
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
