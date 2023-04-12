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

package org.visnow.vn.lib.basic.mappers.PointProbe;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.HashSet;
import java.util.Set;
import org.visnow.vn.lib.utils.TimeGraphs.MultigraphObject;
import javax.swing.event.ChangeEvent;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jscic.Field;
import org.visnow.jscic.PointField;
import org.visnow.jscic.RegularField;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.core.Parameter;
import org.visnow.vn.geometries.parameters.FontParams;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DEvent;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.Pick3DListener;
import org.visnow.vn.geometries.viewer3d.eventslisteners.pick.PickType;
import org.visnow.vn.lib.types.VNGeometryObject;
import org.visnow.vn.lib.types.VNPointField;
import org.visnow.vn.lib.utils.SwingInstancer;
import org.visnow.vn.lib.utils.TimeGraphs.ComponentDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphs.FieldDisplayParams;
import org.visnow.vn.lib.utils.TimeGraphs.GraphParams;
import org.visnow.vn.lib.utils.TimeGraphs.TimeGraphData;
import org.visnow.vn.lib.utils.TimeGraphs.TimeGraphWorld;
import org.visnow.vn.geometries.events.ColorEvent;
import org.visnow.vn.geometries.events.ColorListener;
import org.visnow.vn.geometries.events.ResizeListener;
import static org.visnow.vn.lib.basic.mappers.PointProbe.PointProbeShared.*;
import org.visnow.vn.lib.templates.visualization.modules.OutFieldVisualizationModule;
import org.visnow.vn.lib.templates.visualization.modules.VisualizationModule.ModuleIdData;
import org.visnow.vn.lib.types.VNField;
import org.visnow.vn.lib.utils.events.MouseRestingEvent;
import org.visnow.vn.lib.utils.events.MouseRestingListener;
import static org.visnow.vn.lib.utils.StringUtils.*;
import org.visnow.vn.lib.utils.field.FieldInterpolateToMesh;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class PointProbe extends OutFieldVisualizationModule
{
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;
    private Field inField = null;
    private FontParams fontParams;
    private GUI ui = null;
    private Pick3DEvent lastEvt = null;
    private MultigraphObject multiGraphObj;
    private GraphParams graphParams;
    private FieldDisplayParams fieldDisplayParams;
    private boolean fromGUI = false;
    private Set<String> usedAliases = new HashSet<>();
    private TimeGraphWorld currentGraph = null;
    
    public PointProbe()
    {
        parameters.addParameterChangelistener((String name) -> {
            fromGUI = true;
            switch (name) {
            case OUTPUT_STRING:
                if (!parameters.get(OUTPUT))
                    return;
                startAction();
                parameters.set(OUTPUT, false);
                break;
            case CLEAR_PROBES_STRING:
                if (!parameters.get(CLEAR_PROBES))
                    return;
                multiGraphObj.clear();
                outField = outPointField = null;
                parameters.set(CLEAR_PROBES, false);
                break;
            }
            if (outObj != null && outObj.getCurrentViewer() != null)
                outObj.getCurrentViewer().refresh();
        });
        fontParams = parameters.get(FONT_PARAMS);
        fontParams.setDecoration(FontParams.Decoration.NONE);
        fontParams.setPosition(FontParams.Position.N);
        multiGraphObj = new MultigraphObject(parameters);
        graphParams = parameters.get(GRAPH_PARAMS);
        SwingInstancer.swingRunAndWait(() -> {
            ui = new GUI();
            setPanel(ui);
            ui.setParams(parameters);
        });
        outObj.setName("time graphs");
        outObj.addChild(multiGraphObj);
        graphParams.addChangeListener(evt -> {
            if (multiGraphObj.getNGraphs() < 1)
                return;
            multiGraphObj.setValRanges();
            if (outObj != null && outObj.getCurrentViewer() != null)
                outObj.getCurrentViewer().refresh();});
    }
    
    protected MouseRestingListener toolTipListener = new MouseRestingListener()
    {
        @Override
        public void mouseResting(MouseRestingEvent e)
        {
            if (!isSelected() || multiGraphObj.getNGraphs() < 1)
                return;
            graphParams.setTooltipPosition(new int[]{e.getX(), e.getY()});
        }
        @Override
        public void stateChanged(ChangeEvent e)
        {
        }
    };
    
    @Override
    public ColorListener getBackgroundColorListener()
    {
        return (ColorEvent ce) -> {
            if (fieldDisplayParams == null)
                return;
            fieldDisplayParams.updateColors(GraphParams.isDark(ce.getSelectedColor()));
            parameters.get(GRAPH_PARAMS).setUserBgr(ce.getSelectedColor());
        };
    };

    private int lastW = -1, lastH = -1;
    @Override
    public ResizeListener getResizeListener()
    {
        return (e -> {
            if (e.getWidth() != lastW || e.getHeight() != lastH) {
                lastW = e.getWidth();
                lastH = e.getHeight();
                multiGraphObj.windowResized(lastW, lastH);
            }
        });
    }
    
    protected int lastXDrag = -1, lastYDrag = -1;
    
    protected MouseMotionListener dragListener = new MouseMotionListener()
    {
        @Override
        public void mouseDragged(MouseEvent e)
        {
            if (!isSelected() || currentGraph == null)
                return;
            currentGraph.setDrag(e.getX() - lastXDrag, e.getY() - lastYDrag);
            if (outObj != null && outObj.getCurrentViewer() != null)
                outObj.getCurrentViewer().refresh();
        }

        @Override
        public void mouseMoved(MouseEvent e)
        {
        }
    };
    
    protected int lastXClick = -1, lastYClick = -1;

    protected MouseListener mouseClickListener = new MouseListener()
    {
        @Override
        public void mouseClicked(MouseEvent e)
        {
            
            if (!isSelected() || multiGraphObj.getNGraphs() < 1)
                return;
            if (e.getButton() ==  MouseEvent.BUTTON1) {
                int iX = e.getX();
                int iY = e.getY();
                if (iX == lastXClick && iY == lastYClick)
                    return;
                multiGraphObj.selectAndRemove(iX, iY);
                if (multiGraphObj.xClicked(iX, iY))
                    multiGraphObj.clear();
                lastXClick = iX;
                lastYClick = iY;
                if (outObj != null && outObj.getCurrentViewer() != null)
                    outObj.getCurrentViewer().refresh();
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (!isSelected() || multiGraphObj.getNGraphs() < 1)
                return;
            int iX = e.getX();
            int iY = e.getY();
            currentGraph = multiGraphObj.selectPressed(iX, iY);
            lastXDrag = iX;
            lastYDrag = iY;
        }
        @Override
        public void mouseReleased(MouseEvent e) 
        {
            currentGraph = null;
        }
        @Override
        public void mouseEntered(MouseEvent e) {}
        @Override
        public void mouseExited(MouseEvent e) {}
    };

    @Override
    public MouseRestingListener getMouseRestingListener()
    {
        return toolTipListener;
    }

    @Override
    public MouseListener getMouseListener()
    {
        return mouseClickListener;
    }
    
    @Override
    public MouseMotionListener getMouseMotionListener()
    {
        return dragListener;
    }

    @Override
    public Pick3DListener getPick3DListener() {
        return new Pick3DListener(PickType.POINT)
        {
            @Override
            public void handlePick3D(Pick3DEvent e)
            {   
                String[] txt;
                if (isSelected() && e.getEvt().isShiftDown() && e != lastEvt) {
                    lastEvt = e;
                    float[] x = new float[3];
                    System.arraycopy(e.getPoint(), 0, x, 0, 3); // x will always be not-null
                    double d = Double.MAX_VALUE;
                    int s = 0;
                    if (inField.getTrueNSpace() == 2) {
                        x[2] = 0;
                    }
                    if (inField.getTrueNSpace() < 2) {
                        float[] crds = inField.hasCoords() ? 
                                       inField.getCurrentCoords().getData() :
                                       ((RegularField)inField).getCoordsFromAffine().getData();
                        for (int i = 0; i < inField.getNNodes(); i++) {
                            double t = (x[0] - crds[3 * i]) *     (x[0] - crds[3 * i]) +
                                       (x[1] - crds[3 * i + 1]) * (x[1] - crds[3 * i + 1]) +
                                       (x[2] - crds[3 * i + 2]) * (x[2] - crds[3 * i + 2]);
                            if (t < d) {
                                d = t;
                                s = i;
                            }
                        }
                        txt = new String[] {String.format("(%9.3f %9.3f %9.3f)", x[0], x[1], x[2]),
                                            "node " + s, 
                                            "val0 = " + inField.getComponent(0).getFloatElement(s)[0]};
                        
                        multiGraphObj.add(txt, new TimeGraphData(fieldDisplayParams, inField, s));
                    }
                    else {
                        txt = new String[] {String.format("(%9.3f %9.3f %9.3f)", x[0], x[1], x[2])};
                        Field probe = FieldInterpolateToMesh.interpolate(inField, x);
                        multiGraphObj.add(txt, new TimeGraphData(fieldDisplayParams, probe, 0));
                    }
                    if (outObj != null && outObj.getCurrentViewer() != null)
                        outObj.getCurrentViewer().refresh();
                }
            }
        };
    }
    
    @Override
    protected Parameter[] createDefaultParameters()
    {
       return PointProbeShared.createDefaultParameters();
    }
    
    @Override
    public void onInitFinishedLocal()
    {
        outObj = multiGraphObj;
        outObj.setCreator(this);
        outObj.getGeometryObj().setUserData(new ModuleIdData(this));
        outObj2DStruct.setParentModulePort(this.getName() + ".out.outObj");
        setOutputValue("outObj", new VNGeometryObject(outObj, outObj2DStruct));
    }

    @Override
    public void onActive()
    {
        if (!fromGUI) {
            VNField vnInField = (VNField) getInputFirstValue("inField");
            if (vnInField == null || vnInField.getField() == null) {
                inField = null;
                outField = null;
                outPointField = null;
                return;
            }
            Field newinField = vnInField.getField();
            if (inField == null || inField != newinField) {
                inField = newinField;
                fieldDisplayParams = new FieldDisplayParams(inField);
                parameters.set(DYNAMIC_DATA, fieldDisplayParams.dynamicParams);
                parameters.set(STATIC_DATA,  fieldDisplayParams.staticParams);
                usedAliases.clear();
                for (ComponentDisplayParams mode : fieldDisplayParams.dynamicParams) 
                    mode.setAlias(findSmartAlias(mode.name, usedAliases));
                for (ComponentDisplayParams mode : fieldDisplayParams.staticParams) 
                    mode.setAlias(findSmartAlias(mode.name, usedAliases));
                ui.updateField();
            }
            
            multiGraphObj.clear();
            return;
        }
        fromGUI = false;
        if (multiGraphObj.getNGraphs() > 0) {
            PointField tmpField = new PointField(multiGraphObj.getNGraphs());
            tmpField.setCurrentCoords(new FloatLargeArray(multiGraphObj.getCoords()));
            outField = outPointField = (PointField)FieldInterpolateToMesh.interpolate(inField, tmpField);
            if (outField == null) {
                setOutputValue("annotationsField", null);
                return;
            }
            setOutputValue("annotationsField", new VNPointField(outPointField));
            prepareOutputGeometry();
            outObj.getRenderingParams().setLineThickness(5);
            show();
        }
    }


}
