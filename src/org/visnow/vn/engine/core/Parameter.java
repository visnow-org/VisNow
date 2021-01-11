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

package org.visnow.vn.engine.core;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import static org.visnow.vn.lib.utils.jackson.CollectionToArray.toPrimitiveArray;
import org.visnow.vn.lib.utils.jackson.Hidable;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 */
public class Parameter<E> implements Cloneable, Hidable
{

    @JsonIgnore
    protected String name = "";

    protected E value = null;

    @JsonIgnore
    protected ParameterType type = null;
    @JsonIgnore
    protected boolean modified = false;

    public String getName()
    {
        return name;
    }

    public ParameterType getType()
    {
        return type;
    }

    public Parameter(String name, E value)
    {
        this(name, value, ParameterType.independent);
    }

    public Parameter()
    {
    }

    //TODO: this constructor should be removed to avoid setting valueClass to null
    public Parameter(String name, E value, ParameterType type)
    {
        this.name = name;
        this.value = value;
        this.type = type;
    }

    public Parameter(ParameterName<E> signature, E value)
    {
        this.name = signature.getName();
        this.value = value;
        this.type = ParameterType.independent;
    }

    public E getValue()
    {
        return value;
    }

    private Object convertArrayListOfWrappedPrimitives(ArrayList inValue)
    {
        if (inValue == null || inValue.isEmpty())
            return null;
        Object c = inValue.get(0);
        if (c instanceof Byte)
            return toPrimitiveArray(inValue, byte[].class);
        else if (c instanceof Short)
            return toPrimitiveArray(inValue, short[].class);
        else if (c instanceof Integer)
            return toPrimitiveArray(inValue, int[].class);
        else if (c instanceof Long)
            return toPrimitiveArray(inValue, long[].class);
        else if (c instanceof Float)
            return toPrimitiveArray(inValue, float[].class);
        else if (c instanceof Double)
            return toPrimitiveArray(inValue, double[].class);
        else if (c instanceof Boolean)
            return toPrimitiveArray(inValue, boolean[].class);
        else if (c instanceof Character)
            return toPrimitiveArray(inValue, char[].class);
        return null;
    }
/**
 * A duct tape solution to a jackson problem:
 * when deserializing some array data to an array hidden as a generic parameter,
 * jackson tries to set an ArrayList instead to an array. The method tries to convert to the proper (array) type.
 * @param inValue a raw jackson deserialized data array
 * @return
 */
    private boolean tryToConvert(ArrayList inValue)
    {
        if (!value.getClass().isArray() || inValue.isEmpty())
            return false;
        if (value.getClass().getComponentType().isPrimitive()) {
            setValue((E)convertArrayListOfWrappedPrimitives(inValue));
            return true;
        }
        else if ((inValue.get(0) instanceof String)) {
            setValue((E)(inValue.toArray(new String[]{})));
            return true;
        }
        else if ((inValue.get(0) instanceof ArrayList)) {
            int n = inValue.size();
            if (value instanceof byte[][]) {
                byte[][] outVal = new byte[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), byte[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof short[][]) {
                short[][] outVal = new short[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), short[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof int[][]) {
                int[][] outVal = new int[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), int[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof long[][]) {
                long[][] outVal = new long[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), long[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof float[][]) {
                float[][] outVal = new float[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), float[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof double[][]) {
                double[][] outVal = new double[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), double[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof boolean[][]) {
                boolean[][] outVal = new boolean[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), boolean[].class);
                setValue((E)outVal);
                return true;
            }
            if (value instanceof char[][]) {
                char[][] outVal = new char[n][];
                for (int i = 0; i < n; i++)
                    outVal[i] = toPrimitiveArray((ArrayList)(inValue.get(i)), char[].class);;
                setValue((E)outVal);
                return true;
            }
            return false;
        }
        return false;
    }

    public void setValue(E value)
    {
        if (this.value != null && value != null &&
            this.value.getClass().isArray() && value instanceof ArrayList) {
            if (tryToConvert((ArrayList)value)) {
                modified = true;
                return;
            }
        }
        this.value = value;
        modified = true;
    }

    /**
     * Clone arrays but not array elements
     */
    public static <T> T cloneValue(T val)
    {
        if (val == null) return null;
        else {
            if (val.getClass().isArray()) {
                Class c = val.getClass().getComponentType();
                if (c.isPrimitive()) {
                    if (c == Byte.TYPE) return (T) ((byte[]) val).clone();
                    if (c == Short.TYPE) return (T) ((short[]) val).clone();
                    if (c == Integer.TYPE) return (T) ((int[]) val).clone();
                    if (c == Long.TYPE) return (T) ((long[]) val).clone();
                    if (c == Float.TYPE) return (T) ((float[]) val).clone();
                    if (c == Double.TYPE) return (T) ((double[]) val).clone();
                    if (c == Boolean.TYPE) return (T) ((boolean[]) val).clone();
                    if (c == Character.TYPE) return (T) ((char[]) val).clone();
                    else throw new IllegalStateException("There should be no other primitives.");
                } else {
                    Object[] clonedArray = ((Object[]) val).clone();
                    for (int i = 0; i < clonedArray.length; i++)
                        clonedArray[i] = cloneValue(((Object[]) val)[i]);
                    return (T) clonedArray;
                }
            } else {
                return val;
            }
        }
    }

    @Override
    public Parameter<E> clone()
    {
        try {
            Parameter<E> p = (Parameter<E>) super.clone();
            //FIXME: there should be no null parameters
            if (p.value != null)
                p.value = cloneValue(p.value);
            return p;
        } catch (CloneNotSupportedException ex) {
            throw new IllegalStateException("Should never occur");
        }
    }

    @Override
    public boolean isHidden()
    {
        return !modified;
    }

    public void unmodified()
    {
        modified = false;
    }

    public void modified()
    {
        modified = true;
    }
}
