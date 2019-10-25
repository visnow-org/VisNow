 //<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2014 University of Warsaw, ICM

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
package pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser;

import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import pl.edu.icm.jlargearrays.FloatLargeArray;

import pl.edu.icm.visnow.system.main.VisNow;

import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;

import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;

import pl.edu.icm.visnow.lib.types.VNRegularField;

import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.denoising.*;

import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;

import static pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.*;
import static pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.Method.*;
import static pl.edu.icm.visnow.lib.basic.filters.AnisotropicDenoiser.AnisotropicDenoiserShared.Resource.*;

import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.*;

/**
 * @author Krzysztof S. Nowinski (know@icm.edu.pl) Warsaw University,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 *
 * Modified by Szymon Jaranowski (s.jaranowski@icm.edu.pl), University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling,
 * revisions above 245.
 */
public class AnisotropicDenoiserTest extends OutFieldVisualizationModule
{
    private static final Logger LOGGER = Logger.getLogger(AnisotropicDenoiserTest.class);

    /**
     * Creates a new instance of AnisotropicDenoiser
     */
    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    protected GUI gui = null;

    protected RegularField inField = null;
    protected RegularField anisotropyField = null;
    //FIXME: temporal solution to properly set run button in pending state
    protected RegularField anisotropyInputField = null;

    protected AnisotropicDenoisingParams currentParameters;
    
    protected Map<String, AnisotropyComponent> anisotropies = new HashMap<>();

    protected AbstractAnisotropicWeightedMedianCompute  medianCompute = new AnisotropicWeightedMedianCompute();
    protected AbstractAnisotropicWeightedAverageCompute averageCompute = new AnisotropicWeightedAverageCompute();
    protected AbstractAnisotropicWeightedAverageCompute averageComputeWithCuda = new AnisotropicWeightedAverageComputeWithCuda();

    protected FloatLargeArray aniso = null;

    private int runQueue = 0;

    public AnisotropicDenoiserTest()
    {
        parameters.addParameterChangelistener(new ParameterChangeListener()
        {
            @Override
            public void parameterChanged(String name)
            {
                if (name != null && name.equals(RUNNING_MESSAGE.getName()) && parameters.get(RUNNING_MESSAGE) == RUN_ONCE) {
                    runQueue++;
                    startAction();
                } else if (parameters.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY)
                    startAction();
            }
        });

        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                gui = new GUI();
                gui.setParameterProxy(parameters);
                ui.addComputeGUI(gui);
                setPanel(ui);
            }
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(BY_SLICE, false),
            new Parameter<>(RESOURCE, VisNow.hasCudaDevice() ? GPU_CUDA : CPU),
            new Parameter<>(METHOD, AVERAGE),
            new Parameter<>(PRESMOOTH_METHOD, AVERAGE),
            new Parameter<>(PRESMOOTH_RADIUS, 5),
            new Parameter<>(RADIUS, 3),
            new Parameter<>(SLOPE, 3.0f),
            new Parameter<>(SLOPE1, 1.0f),
            new Parameter<>(ITERATIONS, 1),
            new Parameter<>(COMPONENTS, new String[][]{{"", ""}}),
            new Parameter<>(COMPUTE_WEIGHTS, false),
            new Parameter<>(COMPUTE_ONLY_WEIGHTS, false),
            new Parameter<>(RUNNING_MESSAGE, NO_RUN),
            new Parameter<>(META_INPUT_FIELD_COMPONENT_NAMES, new String[]{"component1"}),
            new Parameter<>(META_ANISOTROPY_FIELD_COMPONENT_NAMES, new String[]{"anisotropy1"}),
            new Parameter<>(META_COMPONENT_EXTENTS, new double[][]{{1.0, 0.0}})
        };
    }

    @Override
    public void onActive()
    {
        LOGGER.debug("FromVNA: " + isFromVNA());

        if (getInputFirstValue("inField") == null) {
            switchPanelToDummy();
            return;
        }
        
        switchPanelToGUI();
        inField = ((VNRegularField) getInputFirstValue("inField")).getField();
        DataArray da = inField.getComponent(0);

        float[] cellDims = new float[inField.getDims().length];
        float sigma = 0;
        for (int i = 0; i < cellDims.length; i++) {
            cellDims[i] = inField.getAffine()[i][i];
            sigma += cellDims[i];
        }
        anisotropies.put(da.getName(), new AnisotropyComponent(inField.getDims(), cellDims, 5, da.getVectorLength(), da.getRawArray(), AVERAGE, sigma));
        AnisotropyComponent anisoComp = anisotropies.get(da.getName());
        for (int i = 0; i < anisoComp.getnChunks(); i++) {
            float[] chunk = anisoComp.getChunk(i);
            System.out.println(""+i+" "+chunk[0]);
        }
    }
}
// AnisotropyComponent(int[] dims, float[] cellDims, int margin, int vlen, LargeArray data, Method type, float sigma)