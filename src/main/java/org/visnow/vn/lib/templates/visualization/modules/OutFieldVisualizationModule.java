/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.templates.visualization.modules;

import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import org.apache.commons.math3.util.FastMath;
import org.apache.log4j.Logger;
import org.visnow.jlargearrays.ConcurrencyUtils;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.CellSet;
import org.visnow.jscic.Field;
import org.visnow.jscic.FieldSchema;
import org.visnow.jscic.IrregularField;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.jscic.cells.CellType;
import org.visnow.jscic.utils.FieldUtils;
import org.visnow.vn.engine.core.Output;
import org.visnow.vn.engine.main.ModuleSaturation;
import org.visnow.vn.geometries.events.ProjectionEvent;
import org.visnow.vn.geometries.events.ProjectionListener;
import org.visnow.vn.geometries.objects.*;
import org.visnow.vn.geometries.objects.generics.OpenBranchGroup;
import org.visnow.vn.geometries.parameters.PresentationParams;
import org.visnow.vn.geometries.parameters.RenderingParams;
import org.visnow.vn.geometries.utils.transform.LocalToWindow;
import org.visnow.vn.lib.templates.visualization.guis.FieldVisualizationGUI;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.TimeStamper;
import org.visnow.vn.system.main.VisNow;
import org.visnow.vn.system.utils.usermessage.Level;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public abstract class OutFieldVisualizationModule extends VisualizationModule
{

    private static final Logger LOGGER = Logger.getLogger(OutFieldVisualizationModule.class);

    protected Field outField = null;
    protected FieldSchema lastOutFieldSchema = null;
    protected FieldGeometry fieldGeometry = null;
    protected RegularField outRegularField = null;
    protected RegularFieldGeometry regularFieldGeometry;
    protected IrregularField outIrregularField = null;
    protected IrregularFieldGeometry irregularFieldGeometry;
    protected PointField outPointField = null;
    protected PointFieldGeometry pointFieldGeometry;
    protected FieldVisualizationGUI ui;
    protected OpenBranchGroup outGroup = null;
    protected LocalToWindow locToWin = null;
    protected boolean geometryUpdatePending = false;


    /**
     * Creates a new instance of OutFieldVisualizationModule
     */
    public OutFieldVisualizationModule()
    {
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                ui = new FieldVisualizationGUI();
                ui.getPresentationGUI().setPresentationParams(presentationParams);
            }
        });
        presentationParams.getDataMappingParams().getColorMap0().getComponentRange().setPrefereNull(false);
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                setPanel(ui);
            }
        });
        irregularFieldGeometry = new IrregularFieldGeometry(presentationParams);
        timestamp = TimeStamper.getTimestamp();
        outObj.setName("object" + timestamp);

        projectionListener = new ProjectionListener()
        {
            @Override
            public void projectionChanged(ProjectionEvent e)
            {
                locToWin = e.getLocalToWindow();
                if (fieldGeometry != null && fieldGeometry instanceof RegularField3DGeometry)
                    ((RegularField3DGeometry) fieldGeometry).updateProjection(locToWin);
            }
        };
    }



    @Override
    protected void updatePendingGeometry()
    {
        if (geometryUpdatePending) {
            prepareOutputGeometry();
            show();
        }
    }

    protected synchronized void show()
    {
        if (!graphOutputActive) {
            geometryUpdatePending = true;
            return;
        }
        if (fieldGeometry == null)
            return;
        outObj.clearGeometries2D();
        if (outField == null) {
            outObj.clearAllGeometry();
            return;
        }
        fieldGeometry.updateGeometry();
        for (Geometry2D geom2D : fieldGeometry.getGeometries2D())
            outObj.addGeometry2D(geom2D);
        if (fieldGeometry instanceof IrregularFieldGeometry)
            for (CellSetGeometry csGeometry
                : ((IrregularFieldGeometry) fieldGeometry).getCellSetGeometries())
                outObj.addGeometry2D(csGeometry.getColormapLegend());
        outObj.setExtents(outField.getPreferredExtents());
    }

    protected synchronized void prepareOutputGeometry()
    {
        if (!graphOutputActive) {
            geometryUpdatePending = true;
            return;
        }
        outObj.clearAllGeometry();
        outObj.clearGeometries2D();
        fieldGeometry = null;
        boolean smallField = false;
        if (outField == null ||
            outField.getNNodes() > 100000000 && outField instanceof IrregularField ||
            (smallField = (outField instanceof RegularField && (FieldUtils.atLeastOneDimensionIsOne(((RegularField) outField).getLDims()))))) {
            if (smallField) {
                VisNow.get().userMessageSend(this, "At least one dimension of the output field is too small to create a geometry object", "", Level.WARNING);
            }
            SwingInstancer.swingRunLater(new Runnable()
            {
                @Override
                public void run()
                {
                    ui.hidePresentation();
                }
            });
            return;
        }
        presentationParams.setActive(false);
        presentationParams.setInField(outField);
        String presentationParamString = "";
        if (parameters.getParameter(PresentationParams.VNA_PARAMETER_NAME.getName()) != null)
            presentationParamString = parameters.get(PresentationParams.VNA_PARAMETER_NAME);
        if (irregularFieldGeometry != null)
            outObj.removeBgrColorListener(irregularFieldGeometry.getBackgroundColorListener());
        if (regularFieldGeometry != null)
            outObj.removeBgrColorListener(regularFieldGeometry.getBackgroundColorListener());
        if (outField instanceof IrregularField) {
            outIrregularField = (IrregularField) outField;
            outRegularField = null;
            outPointField = null;
            int nthreads = FastMath.min(outIrregularField.getNCellSets(), VisNow.availableProcessors());
            int k = outIrregularField.getNCellSets() / nthreads;
            final FloatLargeArray coords = outIrregularField.getCurrentCoords();
            final ArrayList<CellSet> cellSets = outIrregularField.getCellSets();
            Future[] threads = new Future[nthreads];
            for (int j = 0; j < nthreads; j++) {
                final int firstIdx = j * k;
                final int lastIdx = (j == nthreads - 1) ? outIrregularField.getNCellSets() : firstIdx + k;
                threads[j] = ConcurrencyUtils.submit(() -> {
                    for (int i = firstIdx; i < lastIdx; i++) {
                        cellSets.get(i).generateDisplayData(coords);
                    }
                });
            }
            try {
                ConcurrencyUtils.waitForCompletion(threads);
            } catch (InterruptedException | ExecutionException ex) {
                cellSets.forEach(cs -> {
                    cs.generateDisplayData(coords);
                });
            }
            irregularFieldGeometry.setIgnoreUpdate(true);
            irregularFieldGeometry.setData(outIrregularField, presentationParamString);
            irregularFieldGeometry.setIgnoreUpdate(false);
            fieldGeometry = irregularFieldGeometry;
        }

        if (outField instanceof RegularField) {
            boolean isVolumeRenderable = false;
            outPointField = null;
            outIrregularField = null;
            outRegularField = (RegularField) outField;
            int dimCount = outRegularField.getDimNum();
            if (dimCount == 3 && !outRegularField.hasCoords()) {
                dataMappingParams.getTransparencyParams().getComponentRange().setAddNull(false);
                isVolumeRenderable = true;
            }
            if (regularFieldGeometry == null || regularFieldGeometry.getDimension() != dimCount) {
                presentationParams.getRenderingParams().clearRenderEventListeners();
                presentationParams.getDataMappingParams().clearRenderEventListeners();
                regularFieldGeometry = RegularFieldGeometry.create(outRegularField, presentationParams);
            }
            regularFieldGeometry.setIgnoreUpdate(true);
            if (!presentationParamString.isEmpty())
                presentationParams.restorePassivelyValuesFrom(presentationParamString);
            regularFieldGeometry.setFieldDisplayParams(presentationParams);
            regularFieldGeometry.setField(outRegularField);
            regularFieldGeometry.setIgnoreUpdate(false);
            if (isVolumeRenderable && regularFieldGeometry instanceof RegularField3DGeometry)
                lightDirectionListener
                    = ((RegularField3DGeometry) regularFieldGeometry).getLightDirectionListener();
            fieldGeometry = regularFieldGeometry;
        }

        if (outField instanceof PointField) {
            outPointField = (PointField) outField;
            outIrregularField = null;
            outRegularField = null;
            pointFieldGeometry = new PointFieldGeometry("", presentationParams);
            pointFieldGeometry.setIgnoreUpdate(true);
            if (!presentationParamString.isEmpty())
                presentationParams.restorePassivelyValuesFrom(presentationParamString);
            pointFieldGeometry.setRenderingParams(renderingParams);
            presentationParams.setInField(outPointField);
            pointFieldGeometry.setField(outPointField);
            pointFieldGeometry.createGeometry(outPointField);
            fieldGeometry = pointFieldGeometry;
            ui.getPresentationGUI().getRenderingGUI().setPointFieldRenderingParams(presentationParams.getPointFieldParams());
            pointFieldGeometry.setIgnoreUpdate(false);
        }

        ui.getPresentationGUI().getDataMappingGUI().setTransparencyControlsVisible(!(outField instanceof PointField));
        SwingInstancer.swingRunLater(new Runnable()
        {
            @Override
            public void run()
            {
                ui.showPresentation();
            }
        });

        presentationParams.setActive(true);
        outGroup = fieldGeometry.getGeometry();
        outObj.addNode(outGroup);
        outObj2DStruct.addChild(fieldGeometry.getGeometryObj2DStruct());
        outObj.addBgrColorListener(fieldGeometry.getBackgroundColorListener());
        geometryUpdatePending = false;
    }

    protected void defaultDisplayParams()
    {
        if (outField == null)
            return;

        int mode = 0;
        dataMappingParams.getTransparencyParams().getComponentRange().setAddNull(true);
        if (outField instanceof IrregularField) {
            boolean renderSurface = false;
            for (int i = 0; i < outIrregularField.getNCellSets(); i++)
                if (outIrregularField.getCellSet(i).hasCells2D() ||
                    outIrregularField.getCellSet(i).hasCells3D()) {
                    renderSurface = true;
                    break;
                }
            if (renderSurface)
                presentationParams.getRenderingParams().setDisplayMode(mode | RenderingParams.SURFACE);

            boolean renderEdges = false;
            if (!renderSurface) {
                for (int i = 0; i < outIrregularField.getNCellSets(); i++)
                    if (outIrregularField.getCellSet(i).hasCells1D()) {
                        renderEdges = true;
                        break;
                    }

                if (renderEdges)
                    presentationParams.getRenderingParams().setDisplayMode(mode | RenderingParams.EDGES);
            }

            if (!renderSurface && !renderEdges) {
                boolean renderPoints = false;
                for (int i = 0; i < outIrregularField.getNCellSets(); i++)
                    if (outIrregularField.getCellSet(i).getCellArray(CellType.POINT) != null &&
                        outIrregularField.getCellSet(i).getCellArray(CellType.POINT).getNCells() > 0) {
                        renderPoints = true;
                        break;
                    }
                if (renderPoints)
                    presentationParams.getRenderingParams().setDisplayMode(mode | RenderingParams.POINT_CELLS);

                if (((IrregularField) outField).getNCellDims() == 0)
                    presentationParams.getChild(0).getRenderingParams().setLineThickness(5.0f);
            }
        } else if (outField instanceof RegularField) {
            int[] dims = outRegularField.getDims();
            switch (dims.length) {
                case 3:
                    presentationParams.getRenderingParams().setDisplayMode(mode | RenderingParams.SURFACE);
                    break;
                case 2:
                    presentationParams.getRenderingParams().setDisplayMode(RenderingParams.SURFACE | RenderingParams.IMAGE);
                    break;
                case 1:
                    presentationParams.getRenderingParams().setDisplayMode(RenderingParams.EDGES);
                    break;
            }
        } else if (outField instanceof PointField) {
            presentationParams.getRenderingParams().setDisplayMode(RenderingParams.NODES);
        }

    }

    @Override
    public void onLocalSaturationChange(ModuleSaturation mSaturation)
    {
        if (mSaturation == ModuleSaturation.wrongData || mSaturation == ModuleSaturation.noData || mSaturation == ModuleSaturation.notLinked) {
            for (Output output : this.getOutputs()) {
                if (output.getType() == VNGeometryObject.class) {
                    continue;
                }
                output.setValue(null);
            }

            outObj.clearAllGeometry();
            outField = null;
            outRegularField = null;
            outIrregularField = null;
            lastOutFieldSchema = null;
        }
    }

    @Override
    public void onDelete()
    {
        super.onDelete();
        if (parent != null) {
            parent.clearAllGeometry();
            parent = null;
        }
        if (presentationParams != null) {
            presentationParams.clearChildParams();
            presentationParams = null;
        }
        if (dataMappingParams != null) {
            dataMappingParams.clearRenderEventListeners();
            dataMappingParams = null;
        }
        renderingParams = null;
        textureImage = null;
        projectionListener = null;
        if (outObj != null) {
            outObj.clearAllGeometry();
            outObj.clearGeometries2D();
            outObj = null;
        }
        if (outObj2DStruct != null) {
            outObj2DStruct.setGeometryObject2D(null);
            outObj2DStruct.removeAllChildren();
            outObj2DStruct = null;
        }
        if (outField != null) {
            outField.removeComponents();
            outField = null;
        }
        lastOutFieldSchema = null;
        if (fieldGeometry != null) {
            fieldGeometry.clearAllGeometry();
            fieldGeometry.clearGeometries2D();
            fieldGeometry = null;
        }
        outRegularField = null;
        regularFieldGeometry = null;
        outIrregularField = null;
        irregularFieldGeometry = null;
        ui = null;
        if (outGroup != null) {
            outGroup.removeAllChildren();
            outGroup = null;
        }
        locToWin = null;
    }

}
