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

package pl.edu.icm.visnow.lib.basic.filters.ComponentOperations;

import pl.edu.icm.jscic.Field;
import pl.edu.icm.jscic.RegularField;
import pl.edu.icm.jscic.dataarrays.DataArray;
import pl.edu.icm.jscic.dataarrays.DataArrayType;
import static org.apache.commons.math3.util.FastMath.*;
import pl.edu.icm.jlargearrays.UnsignedByteLargeArray;
import pl.edu.icm.jlargearrays.DoubleLargeArray;
import pl.edu.icm.jlargearrays.FloatLargeArray;
import pl.edu.icm.jlargearrays.IntLargeArray;
import pl.edu.icm.jlargearrays.LargeArray;
import pl.edu.icm.jlargearrays.ShortLargeArray;
import pl.edu.icm.visnow.engine.core.Parameters;
import static pl.edu.icm.visnow.lib.basic.filters.ComponentOperations.ComponentOperationsShared.*;

/**
 *
 * @author Bartosz Borucki (babor@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class ComponentSelectorCore
{

    private Parameters params = null;
    private Field inField = null;
    protected RegularField outRegularField = null;
    protected Field outField = null;

    public ComponentSelectorCore()
    {
    }

    public void setData(Field inField, Field outField, Parameters p)
    {
        this.inField = inField;
        this.outField = outField;
        this.params = p;
    }

    void update()
    {
        if (inField == null || params == null) {
            outField = null;
            return;
        }
        int[] actions = params.get(ACTIONS);
        double[] clampPhysMin = params.get(MIN); //physical min
        double[] clampPhysMax = params.get(MAX); //physical max

        //TODO: looks like "add index component" functionality is implemented in CoordsFromDataCore 
        //but maybe it should be additionally processed somehow in here? - Double check it with know
        for (int iData = 0; iData < inField.getNumericComponentNames().length; iData++) {
            if (params.get(RETAIN)[iData]) {
                outField.addComponent(inField.getComponent(inField.getNumericComponentNames()[iData]).cloneShallow());
            }
        }

        for (int iData = 0; iData < actions.length; iData++) {
            DataArray da = inField.getComponent(iData);
            //this is not tested against null time data - assuming that time data cannot be null! (double check with babor on DataArray concept)
            //TODO: resolve problem with time data and complex data array
            if (!da.isNumeric())// || da.getTimeData() == null)
                continue;
            if (actions[iData] == ComponentOperationsShared.NOOP &&
                clampPhysMin[iData] <= da.getPreferredPhysMinValue() && clampPhysMax[iData] >= da.getPreferredPhysMaxValue()) {
                //only change the preffered min/max if not byte component
                if(outField.getComponent(da.getName()) != null && outField.getComponent(da.getName()).getType() != DataArrayType.FIELD_DATA_BYTE) {
                    DataArray outDa = outField.getComponent(da.getName());
                    outDa.setPreferredRanges(da.getSchema().dataPhysToRaw(clampPhysMin[iData]), da.getSchema().dataPhysToRaw(clampPhysMax[iData]), clampPhysMin[iData], clampPhysMax[iData]);
                }
                continue;
            }
            //data type changed, update the preffered min/max 
            if (clampPhysMin[iData] <= da.getPreferredPhysMinValue() && clampPhysMax[iData] >= da.getPreferredPhysMaxValue()) {
                DataArray outDa = null;
                for (int timeStep = 0; timeStep < da.getNFrames(); timeStep++) {
                    float time = da.getTime(timeStep);
                    da.setCurrentTime(time);
                    double minv = da.getSchema().dataPhysToRaw(clampPhysMin[iData]);
                    double maxv = da.getSchema().dataPhysToRaw(clampPhysMax[iData]);
                    double d = 255 / (maxv - minv);
                    if (actions[iData] == ComponentOperationsShared.BYTE) {
                        UnsignedByteLargeArray outb = da.getRawByteArray();
                        if (timeStep == 0) {
                            outDa = DataArray.create(outb, da.getVectorLength(), da.getName() + "_B", da.getUnit(), da.getUserData());
                            outDa.setPreferredRanges(0, 255, da.getSchema().dataRawToPhys(0), da.getSchema().dataRawToPhys(255));
                            outField.addComponent(outDa);
                        } else 
                            outDa.addRawArray(outb, time);
                    } else if (actions[iData] == ComponentOperationsShared.BYTE_NORMALIZED) {
                        UnsignedByteLargeArray outbd = null;
                        switch (da.getType()) {
                            case FIELD_DATA_LOGIC:
                                UnsignedByteLargeArray bd2 = da.getRawByteArray();
                                outbd = new UnsignedByteLargeArray(bd2.length());
                                for (long j = 0; j < outbd.length(); j++) {
                                    outbd.setUnsignedByte(j, bd2.getByte(j) == 0 ? (byte)0 : (byte)255);
                                }
                                break;
                            case FIELD_DATA_BYTE:
                            case FIELD_DATA_SHORT:
                            case FIELD_DATA_INT:
                            case FIELD_DATA_FLOAT:
                            case FIELD_DATA_DOUBLE:
                                LargeArray dd = da.getRawArray();
                                outbd =new UnsignedByteLargeArray(dd.length());
                                for (long j = 0; j < outbd.length(); j++) {
                                    outbd.setUnsignedByte(j, (byte)(0xff & (int) ((dd.getDouble(j) - minv) * d)));
                                }
                                break;
                            default:
                                throw new IllegalArgumentException("Unsuported array type.");
                            //TODOL: 0...255 should be used or UnsignedByte type should be created
                        }
                        if (timeStep == 0) {
                            outDa = DataArray.create(outbd, da.getVectorLength(), da.getName() + "_B", da.getUnit(), da.getUserData()).
                                    preferredRanges(0, 255, minv, maxv);
                            outField.addComponent(outDa);
                        } else {
                            outDa.addRawArray(outbd, time);
                        }
                    } else if (actions[iData] == ComponentOperationsShared.SHORT) {
                        ShortLargeArray outs = da.getRawShortArray();
                        if (timeStep == 0) {
                            outDa = DataArray.create(outs, da.getVectorLength(), da.getName() + "_S", da.getUnit(), da.getUserData());
                            outDa.setPreferredRanges(minv, maxv, clampPhysMin[iData], clampPhysMax[iData]);
                            outField.addComponent(outDa);
                        } else {
                            outDa.addRawArray(outs, time);
                        }
                    } else if (actions[iData] == ComponentOperationsShared.SHORT_NORMALIZED) {
                        d = ((double) Short.MAX_VALUE - Short.MIN_VALUE) / (maxv - minv);
                        ShortLargeArray outsd = null;
                        switch (da.getType()) {
                            case FIELD_DATA_LOGIC:
                                UnsignedByteLargeArray bd2 = da.getRawByteArray();
                                outsd = new ShortLargeArray(bd2.length());
                                for (long j = 0; j < outsd.length(); j++) {
                                    outsd.setShort(j, bd2.get(j) == 0 ? Short.MIN_VALUE : Short.MAX_VALUE);
                                }
                                break;
                            case FIELD_DATA_BYTE:
                                UnsignedByteLargeArray bd = da.getRawByteArray();
                                outsd = new ShortLargeArray(bd.length());
                                for (long j = 0; j < outsd.length(); j++) {
                                    outsd.setShort(j, (short) (((int) bd.get(j) - minv) * d));
                                }
                                break;
                            case FIELD_DATA_SHORT:
                            case FIELD_DATA_INT:
                            case FIELD_DATA_FLOAT:
                            case FIELD_DATA_DOUBLE:
                                LargeArray dd = da.getRawArray();
                                outsd = new ShortLargeArray(dd.length());
                                for (long j = 0; j < outsd.length(); j++) {
                                    outsd.set(j, (short) ((dd.getDouble(j) - minv) * d + Short.MIN_VALUE));
                                }
                                break;
                            default:
                                throw new IllegalArgumentException("Unsuported array type.");
                        }
                        if (timeStep == 0) {
                            outDa = DataArray.create(outsd, da.getVectorLength(), da.getName() + "_S", da.getUnit(), da.getUserData());
                            outDa.setPreferredRanges(minv, maxv, clampPhysMin[iData], clampPhysMax[iData]);
                            outField.addComponent(outDa);
                        } else {
                            outDa.addRawArray(outsd, time);
                        }
                    } else if (actions[iData] == ComponentOperationsShared.INT) {
                        IntLargeArray outi = da.getRawIntArray();
                        if (timeStep == 0) {
                            outDa = DataArray.create(outi, da.getVectorLength(), da.getName() + "_I", da.getUnit(), da.getUserData());
                            outDa.setPreferredRanges(minv, maxv, clampPhysMin[iData], clampPhysMax[iData]);
                            outField.addComponent(outDa);
                        } else {
                            outDa.addRawArray(outi, time);
                        }
                    } else if (actions[iData] == ComponentOperationsShared.FLOAT) {
                        FloatLargeArray outf = da.getRawFloatArray();
                        if (timeStep == 0) {
                            outDa = DataArray.create(outf, da.getVectorLength(), da.getName() + "_F", da.getUnit(), da.getUserData());
                            outDa.setPreferredRanges(minv, maxv, clampPhysMin[iData], clampPhysMax[iData]);
                            outField.addComponent(outDa);
                        } else {
                            outDa.addRawArray(outf, time);
                        }
                    } else if (actions[iData] == ComponentOperationsShared.DOUBLE) {
                        DoubleLargeArray outdo = da.getRawDoubleArray();
                        if (timeStep == 0) {
                            outDa = DataArray.create(outdo, da.getVectorLength(), da.getName() + "_D", da.getUnit(), da.getUserData());
                            outDa.setPreferredRanges(minv, maxv, clampPhysMin[iData], clampPhysMax[iData]);
                            outField.addComponent(outDa);
                        } else {
                            outDa.addRawArray(outdo, time);
                        }
                    } else if (actions[iData] == ComponentOperationsShared.LOG) {
                        if (da.getVectorLength() == 1) {
                           FloatLargeArray outd = da.getRawFloatArray();
                            if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                                outd = outd.clone();
                            }
                            for (long j = 0; j < outd.length(); j++) {
                                outd.set(j, (float) log(outd.get(j)));
                            }
                            outField.addComponent(DataArray.create(outd, 1, "log_" + da.getName()));
                        }
                    } else if (actions[iData] == ComponentOperationsShared.ATAN) {
                        if (da.getVectorLength() == 1) {
                            FloatLargeArray outd = da.getRawFloatArray();
                            double md = max(abs(da.getMinValue()), abs(da.getMaxValue())) / 10;
                            if (da.getType() == DataArrayType.FIELD_DATA_FLOAT) {
                                outd = outd.clone();
                            }
                            for (long j = 0; j < outd.length(); j++) {
                                outd.set(j, (float) atan(outd.get(j) / md));
                            }
                            outField.addComponent(DataArray.create(outd, 1, "atan_" + da.getName()));
                        }
                    }
                }
            }
            
            if (actions[iData] == ComponentOperationsShared.NOOP &&
                (clampPhysMin[iData] > da.getPreferredPhysMinValue() || clampPhysMax[iData] < da.getPreferredPhysMaxValue())) {
                DataArray outDa = null;

                for (int timeStep = 0; timeStep < da.getNFrames(); timeStep++) {
                    float time = da.getTime(timeStep);
                    da.setCurrentTime(time);
                    int vlen = da.getVectorLength();
                    int n = (int) da.getNElements();
                    double cm = da.getSchema().dataPhysToRaw(clampPhysMin[iData]);
                    double cx = da.getSchema().dataPhysToRaw(clampPhysMax[iData]);
                    // clamping data         
                    switch (da.getType()) {
                        case FIELD_DATA_BYTE:
                            UnsignedByteLargeArray outbd = da.getRawByteArray();
                            if (da.getType().getValue() == actions[iData]) 
                                outbd = outbd.clone();
                            for (long j = 0; j < outbd.length(); j++) {
                                int k = outbd.get(j) & 0xff;
                                k = (k > cx ? (int) cx : (k < cm ? (int) cm : k));
                                outbd.set(j, k & 0xff);
                            }
                            if (timeStep == 0) {
                                outDa = DataArray.create(outbd, da.getVectorLength(), da.getName() + "_B", da.getUnit(), da.getUserData());
                                outDa.setPreferredRanges(0, 255, da.getSchema().dataRawToPhys(0), da.getSchema().dataRawToPhys(255));
                                outField.addComponent(outDa);
                            } else 
                                outDa.addRawArray(outbd, time);
                            break;
                        case FIELD_DATA_SHORT:
                            ShortLargeArray outsd = da.getRawShortArray();
                            if (da.getType().getValue() == actions[iData]) 
                                outsd = outsd.clone();
                            for (long j = 0; j < outsd.length(); j++) {
                                short k = outsd.get(j);
                                outsd.set(j, k > cx ? (short) cx : k < cm ? (short) cm : k);
                            }
                            if (timeStep == 0) {
                                outDa = DataArray.create(outsd, da.getVectorLength(), da.getName() + "_S", da.getUnit(), da.getUserData());
                                outDa.setPreferredRanges(cm, cx, clampPhysMin[iData], clampPhysMax[iData]);
                                outField.addComponent(outDa);
                            } else 
                                outDa.addRawArray(outsd, time);
                            break;
                        case FIELD_DATA_INT:
                            IntLargeArray outid = da.getRawIntArray();
                            if (da.getType().getValue() == actions[iData]) 
                                outid = outid.clone();
                            if (vlen == 1) {
                                for (long j = 0; j < outid.length(); j++) {
                                    int k = outid.get(j);
                                    outid.set(j, k > cx ? (int) cx : (k < cm ? (int) cm : k));
                                }
                            } else {
                                for (long j = 0; j < n; j++) {
                                    double t = 0;
                                    for (long k = 0, l = vlen * k; k < vlen; k++, l++)
                                        t += outid.get(l) * outid.get(l);
                                    if (t <= cx * cx)
                                        continue;
                                    t = cx / sqrt(t);
                                    for (long k = 0, l = vlen * k; k < vlen; k++, l++)
                                        outid.set(l, (int) (t * outid.get(l)));
                                }
                            }
                            if (timeStep == 0) {
                                outDa = DataArray.create(outid, da.getVectorLength(), da.getName() + "_I", da.getUnit(), da.getUserData());
                                outDa.setPreferredRanges(cm, cx, clampPhysMin[iData], clampPhysMax[iData]);
                                outField.addComponent(outDa);
                            } else 
                                outDa.addRawArray(outid, time);
                            break;
                        case FIELD_DATA_FLOAT:
                            FloatLargeArray outfd = da.getRawFloatArray();
                            if (da.getType().getValue() == actions[iData]) {
                                outfd = outfd.clone();
                            }
                            if (vlen == 1) {
                                for (long j = 0; j < outfd.length(); j++) {
                                    float k = outfd.get(j);
                                    outfd.set(j, k > (float)cx ? (float)cx : k < (float)cm ? (float)cm : k);
                                }
                            } else {
                                for (long j = 0; j < n; j++) {
                                    double t = 0;
                                    for (long k = 0, l = vlen * j; k < vlen; k++, l++) 
                                        t += outfd.get(l) * outfd.get(l);
                                    if (t <= cx * cx) 
                                        continue;
                                    t = cx / sqrt(t);
                                    for (long k = 0, l = vlen * j; k < vlen; k++, l++) 
                                        outfd.set(l, (float) (t * outfd.get(l)));
                                }
                            }
                            if (timeStep == 0) {
                                outDa = DataArray.create(outfd, da.getVectorLength(), da.getName() + "_F", da.getUnit(), da.getUserData());
                                outDa.setPreferredRanges(cm, cx, clampPhysMin[iData], clampPhysMax[iData]);
                                outField.addComponent(outDa);
                            } else 
                                outDa.addRawArray(outfd, time);
                            break;
                        case FIELD_DATA_DOUBLE:
                            DoubleLargeArray outdd = da.getRawDoubleArray();
                            if (da.getType().getValue() == actions[iData]) 
                                outdd = outdd.clone();
                            if (vlen == 1) {
                                for (long j = 0; j < outdd.length(); j++) {
                                    double k = outdd.get(j);
                                    outdd.set(j, k > cx ? cx : k < cm ? cm : k);
                                }
                            } else {
                                for (long j = 0; j < n; j++) {
                                    double t = 0;
                                    for (long k = 0, l = vlen * k; k < vlen; k++, l++) 
                                        t += outdd.get(l) * outdd.get(l);
                                    if (t <= cx * cx) 
                                        continue;
                                    t = cx / sqrt(t);
                                    for (long k = 0, l = vlen * k; k < vlen; k++, l++) 
                                        outdd.set(l, t * outdd.get(l));
                                }
                            }
                            if (timeStep == 0) {
                                outDa = DataArray.create(outdd, da.getVectorLength(), da.getName() + "_D", da.getUnit(), da.getUserData());
                                outDa.setPreferredRanges(cm, cx, clampPhysMin[iData], clampPhysMax[iData]);
                                outField.addComponent(outDa);
                            } else 
                                outDa.addRawArray(outdd, time);
                            break;
                    }
                }
            }
        }
    }

    Field getOutField()
    {
        return outField;
    }
}
