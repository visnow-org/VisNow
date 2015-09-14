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
package pl.edu.icm.visnow.lib.basic.filters.ComponentCalculator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.apache.log4j.Logger;
import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.IrregularField;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.utils.ConvertUtils;
import pl.edu.icm.jlargearrays.LongLargeArray;
import pl.edu.icm.visnow.engine.core.InputEgg;
import pl.edu.icm.visnow.engine.core.OutputEgg;
import pl.edu.icm.visnow.engine.core.Parameter;
import pl.edu.icm.visnow.engine.core.ParameterChangeListener;
import pl.edu.icm.visnow.engine.core.Parameters;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.NO_RUN;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.RUN_DYNAMICALLY;
import static pl.edu.icm.visnow.gui.widgets.RunButton.RunState.RUN_ONCE;
import static pl.edu.icm.visnow.lib.basic.filters.ComponentCalculator.ComponentCalculatorShared.*;
import pl.edu.icm.visnow.lib.templates.visualization.modules.OutFieldVisualizationModule;
import pl.edu.icm.visnow.lib.types.VNField;
import pl.edu.icm.visnow.lib.types.VNIrregularField;
import pl.edu.icm.visnow.lib.types.VNRegularField;
import pl.edu.icm.visnow.lib.utils.StringUtils;
import pl.edu.icm.visnow.lib.utils.SwingInstancer;
import pl.edu.icm.visnow.lib.utils.expressions.ArrayExpressionParser;
import pl.edu.icm.visnow.lib.utils.expressions.ExpressionOperators;
import pl.edu.icm.visnow.system.main.VisNow;
import pl.edu.icm.visnow.system.utils.usermessage.Level;

/**
 *
 ** @author Bartosz Borucki (babor@icm.edu.pl), University of Warsaw, ICM
 *
 */
public class ComponentCalculator extends OutFieldVisualizationModule
{
    private static final Logger LOGGER = Logger.getLogger(ComponentCalculator.class);

    private GUI computeUI = null;
    private Field inField = null;

    public static InputEgg[] inputEggs = null;
    public static OutputEgg[] outputEggs = null;

    private int runQueue = 0;

    public ComponentCalculator()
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
                    startIfNotInQueue();
            }
        });
        SwingInstancer.swingRunAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                computeUI = new GUI();
                computeUI.setParameterProxy(parameters);
                ui.addComputeGUI(computeUI);
                setPanel(ui);
            }
        });
    }

    @Override
    protected Parameter[] createDefaultParameters()
    {
        return new Parameter[]{
            new Parameter<>(EXPRESSION_LINES, new String[]{}),
            new Parameter<>(PRECISION, Precision.SINGLE),
            new Parameter<>(META_IS_GENERATOR, true),
            //
            new Parameter<>(INPUT_ALIASES, new String[]{}),
            new Parameter<>(RETAIN, false),
            //            new Parameter<>(META_FIELD_DIMENSION_LENGTHS, new int[]{2, 2}),
            new Parameter<>(META_COMPONENT_NAMES, new String[]{}),
            new Parameter<>(META_COMPONENT_VECLEN, new int[]{}),
            //
            new Parameter<>(GENERATOR_DIMENSION_LENGTHS, new int[]{50, 50, 50}),
            new Parameter<>(GENERATOR_EXTENTS, new float[][]{{-0.5f, -0.5f, -0.5f}, {0.5f, 0.5f, 0.5f}}),
            //
            new Parameter<>(RUNNING_MESSAGE, NO_RUN)
        };
    }

    @Override
    protected void notifySwingGUIs(pl.edu.icm.visnow.engine.core.ParameterProxy clonedParameterProxy, boolean resetFully, boolean setRunButtonPending)
    {
        computeUI.updateGUI(clonedParameterProxy, resetFully, setRunButtonPending);
    }

    private void validateParamsAndSetSmart(boolean resetParameters)
    {
        parameters.setParameterActive(false);

        if (parameters.get(RUNNING_MESSAGE) == RUN_ONCE) parameters.set(RUNNING_MESSAGE, NO_RUN);

        parameters.set(META_IS_GENERATOR, inField == null);

        if (parameters.get(META_IS_GENERATOR)) {
            //validate extents
            float[][] extents = parameters.get(GENERATOR_EXTENTS);
            for (int i = 0; i < extents[0].length; i++)
                if (extents[0][i] + 10000 * Math.ulp(extents[0][i]) > extents[1][i]) extents[1][i] = extents[0][i] + 10000 * Math.ulp(extents[0][i]);
            parameters.set(GENERATOR_EXTENTS, extents);
        } else {
            parameters.set(META_COMPONENT_NAMES, inField.getComponentNames());
            parameters.set(META_COMPONENT_VECLEN, inField.getComponentVectorLengths());
        }

        if (!parameters.get(META_IS_GENERATOR)) {
            String[] aliasesToValidate;

            if (resetParameters) //create new aliases
                aliasesToValidate = inField.getComponentNames();
            else //validate aliases
                aliasesToValidate = parameters.get(INPUT_ALIASES);

            Set<String> reservedAliases = new HashSet<String>();
            for (ExpressionOperators.Operator op : ExpressionOperators.Operator.values())
                reservedAliases.add(op.toString());

            for (int i = 0; i < aliasesToValidate.length; i++) {
                if (resetParameters || !isAliasValid(aliasesToValidate[i]) || reservedAliases.contains(aliasesToValidate[i])) {
                    String alias = findSmartAlias(reservedAliases, aliasesToValidate[i]);
                    aliasesToValidate[i] = alias;
                }
                reservedAliases.add(aliasesToValidate[i]);
            }

            parameters.set(INPUT_ALIASES, aliasesToValidate);
        }

        parameters.setParameterActive(true);
    }

    private boolean isAliasValid(String name)
    {
        return name.matches("[a-zA-Z][a-zA-Z0-9]*");
    }

    private String findSmartAlias(Set<String> reservedAliases, String name)
    {
        String[] wordsTrimmed3 = name.replaceAll("[^a-zA-Z0-9 ]", " ").split(" ");
        for (int i = 0; i < wordsTrimmed3.length; i++)
            wordsTrimmed3[i] = wordsTrimmed3[i].substring(0, Math.min(3, wordsTrimmed3[i].length()));

        String newName = StringUtils.join(wordsTrimmed3, "").replaceAll("^\\d+", "");
        if (newName.length() == 0) newName = "x";

        String name3 = newName.substring(0, Math.min(3, newName.length()));
        String name4 = newName.substring(0, Math.min(4, newName.length()));
        String name5 = newName.substring(0, Math.min(5, newName.length()));

        if (!reservedAliases.contains(name3)) return name3;
        else if (!reservedAliases.contains(name4)) return name4;
        else if (!reservedAliases.contains(name5)) return name5;
        else {
            int i = 2;
            while (reservedAliases.contains(name3 + i)) i++;
            return name3 + i;
        }
    }

    @Override
    public void onActive()
    {
        //FIXME: there is a problem because here we don't know if input port is empty or incorrect (empty) field is connected - which makes difference for
        //ComponentCalculator as it works in two modes as a calculator and as a generator
        
        LOGGER.debug(isFromVNA() + " inField: " + getInputFirstValue("inField") );

        boolean isDifferentField = false;
        boolean isNewField = false;
        if (getInputFirstValue("inField") != null) {
            Field newInField = ((VNField) getInputFirstValue("inField")).getField();
            isDifferentField = !isFromVNA() && (inField == null || !Arrays.equals(newInField.getComponentNames(), inField.getComponentNames()));
            isNewField = !isFromVNA() && (inField == null || newInField != inField);
            inField = newInField;
        } else
            inField = null;

        Parameters p;
        synchronized (parameters) {
            validateParamsAndSetSmart(isDifferentField);
            p = parameters.getReadOnlyClone();
        }

        notifyGUIs(p, isFromVNA() || isDifferentField, isFromVNA() || isNewField);

        if (runQueue > 0 || p.get(RUNNING_MESSAGE) == RUN_DYNAMICALLY) {
            runQueue = Math.max(runQueue - 1, 0); //can be run (-> decreased) in run dynamically mode on input attach or new inField data
            try {
                String[] tmpexpr = p.get(EXPRESSION_LINES);
                ArrayList<String> expressions = new ArrayList<>();
                for (String tmp : tmpexpr) {
                    tmp = tmp.trim().replaceAll(";$", "");
                    if (!tmp.isEmpty() && tmp.contains("="))
                        expressions.add(tmp);
                }

                outField = null;
                outRegularField = null;
                outIrregularField = null;

//                if (!expressions.isEmpty())
                if (inField == null) outField = generateOutField(expressions, p);
                else outField = calculateOutField(expressions, p);

                if (outField != null && outField instanceof RegularField) outRegularField = (RegularField) outField;
                else if (outField != null && outField instanceof IrregularField) outIrregularField = (IrregularField) outField;

                setOutputValue("outRegularField", outRegularField == null ? null : new VNRegularField(outRegularField));
                setOutputValue("outIrregularField", outIrregularField == null ? null : new VNIrregularField(outIrregularField));

                if (outField == null) VisNow.get().userMessageSend(this, "No data calculated", "", Level.INFO);
                else VisNow.get().userMessageSend(this, "Calculated " + outField.getNComponents() + " component(s)", "", Level.INFO);
            } catch (Exception ex) {
                LOGGER.warn("Exception while generating out field", ex);
                VisNow.get().userMessageSend(this, "Error in expression", "" + ex.getMessage(), Level.ERROR);
                setOutputValue("outRegularField", null);
                setOutputValue("outIrregularField", null);
            }

            prepareOutputGeometry();

            show();
        }
    }

    private Field generateOutField(ArrayList<String> expressions, Parameters p) throws Exception
    {
        if (expressions.isEmpty())
            return null;

        int[] dims = p.get(GENERATOR_DIMENSION_LENGTHS);
        if (dims == null) {
            return null;
        }

        int dim = dims.length;
        float[][] extents = p.get(GENERATOR_EXTENTS);
        if (extents == null) {
            return null;
        }

        RegularField out = new RegularField(dims);
        out.setName("Generated field");

        float[][] affine = new float[4][3];
        for (int i = 0; i < dim; i++) {
            affine[3][i] = extents[0][i];
            affine[i][i] = (extents[1][i] - extents[0][i]) / (dims[i] - 1);
        }
        out.setAffine(affine);
        int nNodes = (int) out.getNNodes();

        String[] exprNames = new String[expressions.size()];
        String[] exprExpr = new String[expressions.size()];
        for (int i = 0; i < expressions.size(); i++) {
//            String[] tmpsplit = expressions.get(i).split("=");
//            exprNames[i] = tmpsplit[0].trim();
//            exprExpr[i] = tmpsplit[1].trim();
            String tmp = expressions.get(i);
            int eqpos = tmp.indexOf("=");
            exprNames[i] = tmp.substring(0, eqpos).trim();
            exprExpr[i] = tmp.substring(eqpos + 1).trim();
        }

        String[] fieldVariables = listAllFieldVariables(out, null);
        String[] variablesInUse = ArrayExpressionParser.listVariablesInUse(fieldVariables, exprExpr);
        Map<String, Object> vars = prepareVariables(out, variablesInUse, p);

        for (int i = 0; i < expressions.size(); i++) {
            if (exprExpr[i] == null || exprNames[i] == null) {
                continue;
            }

            String name = exprNames[i];
            String expr = exprExpr[i];

            if (out.getComponent(name) != null) {
                throw new Exception("ERROR: wrong result variable name!");
            }
            ArrayExpressionParser parser = new ArrayExpressionParser(nNodes, vars);

            if (p.get(PRECISION) == Precision.SINGLE) {
                float[] result = parser.evaluateFloatExpr(expr);
                if (result != null) {
                    DataArray da = DataArray.create(result, result.length / nNodes, name);
                    out.addComponent(da);
                    vars.put(name, result);
                    if (da.getVectorLength() > 1) {
                        for (int j = 0; j < da.getVectorLength(); j++) {
                            vars.put(name + "."+j, result);                            
                        }
                    }
                }
            } else {
                double[] result = parser.evaluateDoubleExpr(expr);
                if (result != null) {
                    DataArray da = DataArray.create(result, result.length / nNodes, name);
                    out.addComponent(da);
                    vars.put(name, result);
                    if (da.getVectorLength() > 1) {
                        for (int j = 0; j < da.getVectorLength(); j++) {
                            vars.put(name + "."+j, result);                            
                        }
                    }
                }
            }
        }
        return out;
    }

    private Field calculateOutField(ArrayList<String> expressions, Parameters p) throws Exception
    {
        if (inField == null || expressions.isEmpty() && (inField.getNComponents() == 0 || !p.get(RETAIN)))
            return null;
        else {
            Field out = inField.cloneShallow();
            if (!p.get(RETAIN)) out.removeComponents();

            String[] exprNames = new String[expressions.size()];
            String[] exprExpr = new String[expressions.size()];
            for (int i = 0; i < expressions.size(); i++) {
//            String[] tmpsplit = expressions.get(i).split("=");
//            exprNames[i] = tmpsplit[0].trim();
//            exprExpr[i] = tmpsplit[1].trim();
                String tmp = expressions.get(i);
                int eqpos = tmp.indexOf("=");
                exprNames[i] = tmp.substring(0, eqpos).trim();
                exprExpr[i] = tmp.substring(eqpos + 1).trim();
            }

            int nNodes = (int) inField.getNNodes();
            String[] fieldVariables = listAllFieldVariables(inField, p.get(INPUT_ALIASES));
            String[] variablesInUse = ArrayExpressionParser.listVariablesInUse(fieldVariables, exprExpr);
            Map<String, Object> vars = prepareVariables(inField, variablesInUse, p);

            for (int i = 0; i < expressions.size(); i++) {
                if (exprExpr[i] == null || exprNames[i] == null) {
                    continue;
                }

                String name = exprNames[i];
                String expr = exprExpr[i];

                if (inField.getComponent(name) != null) {
                    throw new Exception("ERROR: wrong result variable name!");
                }
                ArrayExpressionParser parser = new ArrayExpressionParser(nNodes, vars);
                if (p.get(PRECISION) == Precision.SINGLE) {
                    float[] result = parser.evaluateFloatExpr(expr);
                    if (result != null) {
                        DataArray da = DataArray.create(result, result.length / nNodes, name);
                        out.addComponent(da);
                        vars.put(name, result);
                        if (da.getVectorLength() > 1) {
                            for (int j = 0; j < da.getVectorLength(); j++) {
                                vars.put(name + "."+j, result);                            
                            }
                        }
                    }
                } else {
                    double[] result = parser.evaluateDoubleExpr(expr);
                    if (result != null) {
                        DataArray da = DataArray.create(result, result.length / nNodes, name);
                        out.addComponent(da);
                        vars.put(name, result);
                        if (da.getVectorLength() > 1) {
                            for (int j = 0; j < da.getVectorLength(); j++) {
                                vars.put(name + "."+j, result);                            
                            }
                        }
                    }
                }
            }

            return out;
        }
    }

    private boolean isVariableInUse(String var, String[] variablesInUse)
    {
        for (int i = 0; i < variablesInUse.length; i++) {
            if (variablesInUse[i].equals(var) ||
                    (variablesInUse[i].contains(".") && variablesInUse[i].subSequence(0, variablesInUse[i].indexOf(".")).equals(var))) {
                return true;
            }
        }
        return false;
    }

    private Map<String, Object> prepareVariables(Field field, String[] variablesInUse, Parameters p)
    {
        Map<String, Object> vars = new HashMap<String, Object>();
//        String name, 
        String alias;
        int veclen;
        for (int i = 0; i < field.getNComponents(); i++) {
            alias = p.get(INPUT_ALIASES)[i];
            veclen = field.getComponent(i).getVectorLength();
            if (isVariableInUse(alias, variablesInUse) && !vars.containsKey(alias)) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put(alias, field.getComponent(i).getRawFloatArray().getData());
                } else {
                    vars.put(alias, field.getComponent(i).getRawDoubleArray().getData());
                }
                
                if (veclen > 1) {
                    for (int j = 0; j < veclen; j++) {
                        vars.put(alias + "."+j, vars.get(alias));                            
                    }
                }
                
            }
        }
        
        if(field.hasMask()) {
            if (isVariableInUse("mask", variablesInUse) && !vars.containsKey("mask")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    float[] mask = field.getCurrentMask().getFloatData();
                    vars.put("mask", mask);
                } else {
                    double[] mask = field.getCurrentMask().getDoubleData();
                    vars.put("mask", mask);
                }
            }
        }
        

        if (field instanceof RegularField) {

            //indices
            if (isVariableInUse("index", variablesInUse) && !vars.containsKey("index")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    int[] dims = ((RegularField)field).getDims();
                    float[] indices = new float[(int)field.getNNodes()*dims.length];
                    for (int i = 0; i < dims.length; i++) {
                        LongLargeArray ind = ((RegularField)field).getIndices(i);
                        for (int j = 0; j < (int)field.getNNodes(); j++) {                            
                            indices[dims.length*j + i] = (int)ind.getLong(j);
                        }
                    }                    
                    vars.put("index", indices);
                } else {
                    int[] dims = ((RegularField)field).getDims();
                    double[] indices = new double[(int)field.getNNodes()*dims.length];
                    for (int i = 0; i < dims.length; i++) {
                        LongLargeArray ind = ((RegularField)field).getIndices(i);
                        for (int j = 0; j < (int)field.getNNodes(); j++) {                            
                            indices[dims.length*j + i] = (double)ind.getLong(j);
                        }
                    }                    
                    vars.put("index", indices);
                }
            }
            if (isVariableInUse("index.0", variablesInUse) && !vars.containsKey("index.0")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("i"))
                        vars.put("index.0", vars.get("i"));
                    else
                        vars.put("index.0", field.getIndices(0).getFloatData());
                } else {
                    if (vars.containsKey("i"))
                        vars.put("index.0", vars.get("i"));
                    else
                        vars.put("index.0", field.getIndices(0).getDoubleData());
                }
            }
            if (isVariableInUse("i", variablesInUse) && !vars.containsKey("i")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("index.0"))
                        vars.put("i", vars.get("index.0"));
                    else
                        vars.put("i", field.getIndices(0).getFloatData());
                } else {
                    if (vars.containsKey("index.0"))
                        vars.put("i", vars.get("index.0"));
                    else
                        vars.put("i", field.getIndices(0).getDoubleData());
                }
            }

            if (isVariableInUse("index.1", variablesInUse) && !vars.containsKey("index.1")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("j"))
                        vars.put("index.1", vars.get("j"));
                    else
                        vars.put("index.1", field.getIndices(1).getFloatData());
                } else {
                    if (vars.containsKey("j"))
                        vars.put("index.1", vars.get("j"));
                    else
                        vars.put("index.1", field.getIndices(1).getDoubleData());
                }
            }

            if (isVariableInUse("j", variablesInUse) && !vars.containsKey("j")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("index.1"))
                        vars.put("j", vars.get("index.1"));
                    else
                        vars.put("j", field.getIndices(1).getFloatData());
                } else {
                    if (vars.containsKey("index.1"))
                        vars.put("j", vars.get("index.1"));
                    else
                        vars.put("j", field.getIndices(1).getDoubleData());
                }
            }

            if (isVariableInUse("index.2", variablesInUse) && !vars.containsKey("index.2")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("k"))
                        vars.put("index.2", vars.get("k"));
                    else
                        vars.put("index.2", field.getIndices(2).getFloatData());
                } else {
                    if (vars.containsKey("k"))
                        vars.put("index.2", vars.get("k"));
                    else
                        vars.put("index.2", field.getIndices(2).getDoubleData());
                }
            }

            if (isVariableInUse("k", variablesInUse) && !vars.containsKey("k")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("index.2"))
                        vars.put("k", vars.get("index.2"));
                    else
                        vars.put("k", field.getIndices(2).getFloatData());
                } else {
                    if (vars.containsKey("index.2"))
                        vars.put("k", vars.get("index.2"));
                    else
                        vars.put("k", field.getIndices(2).getDoubleData());
                }
            }

            //coords
            if ((isVariableInUse("coords", variablesInUse) ||
                    isVariableInUse("coords.0", variablesInUse) ||
                    isVariableInUse("coords.1", variablesInUse) ||
                    isVariableInUse("coords.2", variablesInUse)) ||
                    isVariableInUse("x", variablesInUse) ||
                    isVariableInUse("y", variablesInUse) ||
                    isVariableInUse("z", variablesInUse)) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (field.getCurrentCoords() == null) {
                        float[][] affine = ((RegularField) field).getAffine();
                        int[] dims = ((RegularField) field).getDims();

                        if (isVariableInUse("coords", variablesInUse) && !vars.containsKey("coords")) {
                            vars.put("coords", ((RegularField)field).getCoordsFromAffine().getData());
                        }
                        
                        if (isVariableInUse("coords.0", variablesInUse) && !vars.containsKey("coords.0")) {
                            if (vars.containsKey("x")) {
                                vars.put("coords.0", vars.get("x"));
                            } else {
                                float[] coordsx = new float[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsx[x] = affine[3][0] + x * affine[0][0];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0] + z * affine[2][0];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("coords.0", coordsx);
                            }
                        }

                        if (isVariableInUse("x", variablesInUse) && !vars.containsKey("x")) {
                            if (vars.containsKey("coords.0")) {
                                vars.put("x", vars.get("coords.0"));
                            } else {
                                float[] coordsx = new float[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsx[x] = affine[3][0] + x * affine[0][0];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0] + z * affine[2][0];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("x", coordsx);
                            }
                        }

                        if (field.getNSpace() > 1 && isVariableInUse("coords.1", variablesInUse) && !vars.containsKey("coords.1")) {
                            if (vars.containsKey("y")) {
                                vars.put("coords.1", vars.get("y"));
                            } else {
                                float[] coordsy = new float[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsy[x] = affine[3][1] + x * affine[0][1];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1] + z * affine[2][1];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("coords.1", coordsy);
                            }
                        }

                        if (field.getNSpace() > 1 && isVariableInUse("y", variablesInUse) && !vars.containsKey("y")) {
                            if (vars.containsKey("coords.1")) {
                                vars.put("y", vars.get("coords.1"));
                            } else {
                                float[] coordsy = new float[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsy[x] = affine[3][1] + x * affine[0][1];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1] + z * affine[2][1];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("y", coordsy);
                            }
                        }

                        if (field.getNSpace() > 2 && isVariableInUse("coords.2", variablesInUse) && !vars.containsKey("coords.2")) {
                            if (vars.containsKey("z")) {
                                vars.put("coords.2", vars.get("z"));
                            } else {
                                float[] coordsz = new float[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsz[x] = affine[3][2] + x * affine[0][2];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2] + z * affine[2][2];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("coords.2", coordsz);
                            }
                        }

                        if (field.getNSpace() > 2 && isVariableInUse("z", variablesInUse) && !vars.containsKey("z")) {
                            if (vars.containsKey("coords.2")) {
                                vars.put("z", vars.get("coords.2"));
                            } else {
                                float[] coordsz = new float[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsz[x] = affine[3][2] + x * affine[0][2];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2] + z * affine[2][2];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("z", coordsz);
                            }
                        }

                    } else {
                        if (isVariableInUse("coords", variablesInUse) && !vars.containsKey("coords"))
                            vars.put("coords", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                        if (isVariableInUse("coords.0", variablesInUse) && !vars.containsKey("coords.0"))
                            vars.put("coords.0", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                        if (isVariableInUse("x", variablesInUse) && !vars.containsKey("x"))
                            vars.put("x", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                        if (field.getNSpace() > 1 && isVariableInUse("coords.1", variablesInUse) && !vars.containsKey("coords.1"))
                            vars.put("coords.1", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                        if (field.getNSpace() > 1 && isVariableInUse("y", variablesInUse) && !vars.containsKey("y"))
                            vars.put("y", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                        if (field.getNSpace() > 2 && isVariableInUse("coords.2", variablesInUse) && !vars.containsKey("coords.2"))
                            vars.put("coords.2", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                        if (field.getNSpace() > 2 && isVariableInUse("z", variablesInUse) && !vars.containsKey("z"))
                            vars.put("z", field.getCurrentCoords() == null ? null : field.getCurrentCoords().getData());
                    }

                } else { //RF coords DP

                    if (field.getCurrentCoords() == null || field.getCurrentCoords().getData() == null) {
                        float[][] affine = ((RegularField) field).getAffine();
                        int[] dims = ((RegularField) field).getDims();
                        
                        if (isVariableInUse("coords", variablesInUse) && !vars.containsKey("coords")) {
                            vars.put("coords", ConvertUtils.convertToDoubleLargeArray(((RegularField)field).getCoordsFromAffine()).getData());
                        }                        
                        
                        if (isVariableInUse("coords.0", variablesInUse) && !vars.containsKey("coords.0")) {
                            if (vars.containsKey("x")) {
                                vars.put("coords.0", vars.get("x"));
                            } else {
                                double[] coordsx = new double[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsx[x] = affine[3][0] + x * affine[0][0];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0] + z * affine[2][0];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("coords.0", coordsx);
                            }
                        }

                        if (isVariableInUse("x", variablesInUse) && !vars.containsKey("x")) {
                            if (vars.containsKey("coords.0")) {
                                vars.put("x", vars.get("coords.0"));
                            } else {
                                double[] coordsx = new double[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsx[x] = affine[3][0] + x * affine[0][0];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsx[l] = affine[3][0] + x * affine[0][0] + y * affine[1][0] + z * affine[2][0];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("x", coordsx);
                            }
                        }

                        if (field.getNSpace() > 1 && isVariableInUse("coords.1", variablesInUse) && !vars.containsKey("coords.1")) {
                            if (vars.containsKey("y")) {
                                vars.put("coords.1", vars.get("y"));
                            } else {
                                double[] coordsy = new double[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsy[x] = affine[3][1] + x * affine[0][1];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1] + z * affine[2][1];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("coords.1", coordsy);
                            }
                        }

                        if (field.getNSpace() > 1 && isVariableInUse("y", variablesInUse) && !vars.containsKey("y")) {
                            if (vars.containsKey("coords.1")) {
                                vars.put("y", vars.get("coords.1"));
                            } else {
                                double[] coordsy = new double[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsy[x] = affine[3][1] + x * affine[0][1];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsy[l] = affine[3][1] + x * affine[0][1] + y * affine[1][1] + z * affine[2][1];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("y", coordsy);
                            }
                        }

                        if (field.getNSpace() > 2 && isVariableInUse("coords.2", variablesInUse) && !vars.containsKey("coords.2")) {
                            if (vars.containsKey("z")) {
                                vars.put("coords.2", vars.get("z"));
                            } else {
                                double[] coordsz = new double[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsz[x] = affine[3][2] + x * affine[0][2];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2] + z * affine[2][2];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("coords.2", coordsz);
                            }
                        }

                        if (field.getNSpace() > 2 && isVariableInUse("z", variablesInUse) && !vars.containsKey("z")) {
                            if (vars.containsKey("coords.2")) {
                                vars.put("z", vars.get("coords.2"));
                            } else {
                                double[] coordsz = new double[(int) field.getNNodes()];
                                switch (dims.length) {
                                    case 1:
                                        for (int x = 0; x < dims[0]; x++) {
                                            coordsz[x] = affine[3][2] + x * affine[0][2];
                                        }
                                        break;
                                    case 2:
                                        for (int y = 0, l = 0; y < dims[1]; y++) {
                                            for (int x = 0; x < dims[0]; x++, l++) {
                                                coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2];
                                            }
                                        }
                                        break;
                                    case 3:
                                        for (int z = 0, l = 0; z < dims[2]; z++) {
                                            for (int y = 0; y < dims[1]; y++) {
                                                for (int x = 0; x < dims[0]; x++, l++) {
                                                    coordsz[l] = affine[3][2] + x * affine[0][2] + y * affine[1][2] + z * affine[2][2];
                                                }
                                            }
                                        }
                                        break;
                                }
                                vars.put("z", coordsz);
                            }
                        }

                    } else {
                        if (isVariableInUse("coords", variablesInUse) && !vars.containsKey("coords")) {
                            vars.put("coords", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                        if (isVariableInUse("coords.0", variablesInUse) && !vars.containsKey("coords.0")) {
                            if (vars.containsKey("x"))
                                vars.put("coords.0", vars.get("x"));
                            else if (vars.containsKey("y"))
                                vars.put("coords.0", vars.get("y"));
                            else if (vars.containsKey("z"))
                                vars.put("coords.0", vars.get("z"));
                            else if (vars.containsKey("coords.1"))
                                vars.put("coords.0", vars.get("coords.1"));
                            else if (vars.containsKey("coords.2"))
                                vars.put("coords.0", vars.get("coords.2"));
                            else
                                vars.put("coords.0", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                        if (isVariableInUse("x", variablesInUse) && !vars.containsKey("x")) {
                            if (vars.containsKey("coords.0"))
                                vars.put("x", vars.get("coords.0"));
                            else if (vars.containsKey("y"))
                                vars.put("x", vars.get("y"));
                            else if (vars.containsKey("z"))
                                vars.put("x", vars.get("z"));
                            else if (vars.containsKey("coords.1"))
                                vars.put("x", vars.get("coords.1"));
                            else if (vars.containsKey("coords.2"))
                                vars.put("x", vars.get("coords.2"));
                            else
                                vars.put("x", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                        if (field.getNSpace() > 1 && isVariableInUse("coords.1", variablesInUse) && !vars.containsKey("coords.1")) {
                            if (vars.containsKey("x"))
                                vars.put("coords.1", vars.get("x"));
                            else if (vars.containsKey("y"))
                                vars.put("coords.1", vars.get("y"));
                            else if (vars.containsKey("z"))
                                vars.put("coords.1", vars.get("z"));
                            else if (vars.containsKey("coords.0"))
                                vars.put("coords.1", vars.get("coords.0"));
                            else if (vars.containsKey("coords.2"))
                                vars.put("coords.1", vars.get("coords.2"));
                            else
                                vars.put("coords.1", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                        if (isVariableInUse("y", variablesInUse) && !vars.containsKey("y")) {
                            if (vars.containsKey("coords.1"))
                                vars.put("y", vars.get("coords.1"));
                            else if (vars.containsKey("x"))
                                vars.put("y", vars.get("x"));
                            else if (vars.containsKey("z"))
                                vars.put("y", vars.get("z"));
                            else if (vars.containsKey("coords.0"))
                                vars.put("y", vars.get("coords.0"));
                            else if (vars.containsKey("coords.2"))
                                vars.put("y", vars.get("coords.2"));
                            else
                                vars.put("y", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                        if (field.getNSpace() > 2 && isVariableInUse("coords.2", variablesInUse) && !vars.containsKey("coords.2")) {
                            if (vars.containsKey("x"))
                                vars.put("coords.2", vars.get("x"));
                            else if (vars.containsKey("y"))
                                vars.put("coords.2", vars.get("y"));
                            else if (vars.containsKey("z"))
                                vars.put("coords.2", vars.get("z"));
                            else if (vars.containsKey("coords.0"))
                                vars.put("coords.2", vars.get("coords.0"));
                            else if (vars.containsKey("coords.1"))
                                vars.put("coords.2", vars.get("coords.1"));
                            else
                                vars.put("coords.2", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                        if (field.getNSpace() > 2 && isVariableInUse("z", variablesInUse) && !vars.containsKey("z")) {
                            if (vars.containsKey("coords.2"))
                                vars.put("z", vars.get("coords.2"));
                            else if (vars.containsKey("x"))
                                vars.put("z", vars.get("x"));
                            else if (vars.containsKey("y"))
                                vars.put("z", vars.get("y"));
                            else if (vars.containsKey("coords.0"))
                                vars.put("z", vars.get("coords.0"));
                            else if (vars.containsKey("coords.1"))
                                vars.put("z", vars.get("coords.1"));
                            else
                                vars.put("z", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                        }

                    }
                }
            }

        } //end regular field

        if (field instanceof IrregularField) {
            if (isVariableInUse("index", variablesInUse) && !vars.containsKey("index")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("i"))
                        vars.put("index", vars.get("i"));
                    else
                        vars.put("index", ConvertUtils.convertToFloatLargeArray(field.getIndices(0)).getData());
                } else {
                    if (vars.containsKey("i"))
                        vars.put("index", vars.get("i"));
                    else
                        vars.put("index", ConvertUtils.convertToDoubleLargeArray(field.getIndices(0)).getData());
                }
            }

            if (isVariableInUse("i", variablesInUse) && !vars.containsKey("i")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    if (vars.containsKey("index"))
                        vars.put("i", vars.get("index"));
                    else
                        vars.put("i", ConvertUtils.convertToFloatLargeArray(field.getIndices(0)).getData());
                } else {
                    if (vars.containsKey("index"))
                        vars.put("i", vars.get("index"));
                    else
                        vars.put("i", ConvertUtils.convertToDoubleLargeArray(field.getIndices(0)).getData());
                }
            }

            //coords
            if (isVariableInUse("coords", variablesInUse) && !vars.containsKey("coords")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("coords", field.getCurrentCoords().getData());
                } else {
                    vars.put("coords.0", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                }
            }
            
            if (isVariableInUse("coords.0", variablesInUse) && !vars.containsKey("coords.0")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("coords.0", field.getCurrentCoords().getData());
                } else {
                    if (vars.containsKey("coords.1")) {
                        vars.put("coords.0", vars.get("coords.1"));
                    } else if (vars.containsKey("coords.2")) {
                        vars.put("coords.0", vars.get("coords.2"));
                    } else if (vars.containsKey("x")) {
                        vars.put("coords.0", vars.get("x"));
                    } else if (vars.containsKey("y")) {
                        vars.put("coords.0", vars.get("y"));
                    } else if (vars.containsKey("z")) {
                        vars.put("coords.0", vars.get("z"));
                    } else {
                        vars.put("coords.0", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                    }
                }
            }

            if (isVariableInUse("x", variablesInUse) && !vars.containsKey("x")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("x", field.getCurrentCoords().getData());
                } else {
                    if (vars.containsKey("coords.0")) {
                        vars.put("x", vars.get("coords.0"));
                    } else if (vars.containsKey("coords.1")) {
                        vars.put("x", vars.get("coords.1"));
                    } else if (vars.containsKey("coords.2")) {
                        vars.put("x", vars.get("coords.2"));
                    } else if (vars.containsKey("y")) {
                        vars.put("x", vars.get("y"));
                    } else if (vars.containsKey("z")) {
                        vars.put("x", vars.get("z"));
                    } else {
                        vars.put("x", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                    }
                }
            }

            if (isVariableInUse("coords.1", variablesInUse) && !vars.containsKey("coords.1")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("coords.1", field.getCurrentCoords().getData());
                } else {
                    if (vars.containsKey("coords.0")) {
                        vars.put("coords.1", vars.get("coords.0"));
                    } else if (vars.containsKey("coords.2")) {
                        vars.put("coords.1", vars.get("coords.2"));
                    } else if (vars.containsKey("x")) {
                        vars.put("coords.1", vars.get("x"));
                    } else if (vars.containsKey("y")) {
                        vars.put("coords.1", vars.get("y"));
                    } else if (vars.containsKey("z")) {
                        vars.put("coords.1", vars.get("z"));
                    } else {
                        vars.put("coords.1", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                    }
                }
            }

            if (isVariableInUse("y", variablesInUse) && !vars.containsKey("y")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("y", field.getCurrentCoords().getData());
                } else {
                    if (vars.containsKey("coords.0")) {
                        vars.put("y", vars.get("coords.0"));
                    } else if (vars.containsKey("coords.1")) {
                        vars.put("y", vars.get("coords.1"));
                    } else if (vars.containsKey("coords.2")) {
                        vars.put("y", vars.get("coords.2"));
                    } else if (vars.containsKey("x")) {
                        vars.put("y", vars.get("x"));
                    } else if (vars.containsKey("z")) {
                        vars.put("y", vars.get("z"));
                    } else {
                        vars.put("y", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                    }
                }
            }

            if (isVariableInUse("coords.2", variablesInUse) && !vars.containsKey("coords.2")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("coords.2", field.getCurrentCoords().getData());
                } else {
                    if (vars.containsKey("coords.0")) {
                        vars.put("coords.2", vars.get("coords.0"));
                    } else if (vars.containsKey("coords.1")) {
                        vars.put("coords.2", vars.get("coords.1"));
                    } else if (vars.containsKey("x")) {
                        vars.put("coords.2", vars.get("x"));
                    } else if (vars.containsKey("y")) {
                        vars.put("coords.2", vars.get("y"));
                    } else if (vars.containsKey("z")) {
                        vars.put("coords.2", vars.get("z"));
                    } else {
                        vars.put("coords.2", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                    }
                }
            }

            if (isVariableInUse("z", variablesInUse) && !vars.containsKey("z")) {
                if (p.get(PRECISION) == Precision.SINGLE) {
                    vars.put("z", field.getCurrentCoords().getData());
                } else {
                    if (vars.containsKey("coords.0")) {
                        vars.put("z", vars.get("coords.0"));
                    } else if (vars.containsKey("coords.1")) {
                        vars.put("z", vars.get("coords.1"));
                    } else if (vars.containsKey("coords.2")) {
                        vars.put("z", vars.get("coords.2"));
                    } else if (vars.containsKey("x")) {
                        vars.put("z", vars.get("x"));
                    } else if (vars.containsKey("y")) {
                        vars.put("z", vars.get("y"));
                    } else {
                        vars.put("z", ConvertUtils.convertToDoubleLargeArray(field.getCurrentCoords()).getData());
                    }
                }
            }

        } //end irregular field

        return vars;
    }

    private static String[] listAllFieldVariables(Field field, String[] aliases)
    {
        if (field == null)
            return null;

        ArrayList<String> list = new ArrayList<String>();
        if (field instanceof RegularField) {
            switch (((RegularField) field).getDims().length) {
                case 3:
                    list.add("index.2");
                    list.add("k");
                case 2:
                    list.add("index.1");
                    list.add("j");
                case 1:
                    list.add("index.0");
                    list.add("i");
                    list.add("index");
            }
        } else if (field instanceof IrregularField) {
            list.add("index");
            list.add("i");
        }

        switch (field.getNSpace()) {
            case 3:
                list.add("coords.2");
                list.add("z");
            case 2:
                list.add("coords.1");
                list.add("y");
            case 1:
                list.add("coords.0");
                list.add("x");
                list.add("coords");
        }
        
        if(field.hasMask()) {
            list.add("mask");
        }

        for (int i = 0; i < field.getNComponents(); i++) {
            int veclen = field.getComponent(i).getVectorLength();
            String alias = aliases[i];
            list.add(alias);
            switch (veclen) {
                case 3:
                    list.add(alias + ".2");
                case 2:
                    list.add(alias + ".1");
                    list.add(alias + ".0");
            }
        }

        String[] out = new String[list.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = list.get(i);
        }
        return out;
    }
}
